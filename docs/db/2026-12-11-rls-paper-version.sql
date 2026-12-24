-- Cyberopoli: row level security that the app on main (the version of the TEI 2027 paper) can live with
-- (2026-12-11). It answers Supabase's "rls_disabled_in_public" alert.
--
-- Since 2026-12-05 nothing but users can be reached without a session, but anyone can get one as a guest, and
-- a guest could read, change and delete every match. These are the policies of 2026-12-04-rls-2-policies.sql
-- for the game tables, with a looser reading of lobby_members, and looser ones for users: main reads it and
-- creates the profile of a new email account before there is a session.
--
-- Once the new version of the app is on main: 2026-12-11-rls-close-anon.sql.
-- Undo:   docs/db/2026-12-11-rls-paper-version-rollback.sql
-- Apply:  supabase db query --remote=yptaguzpvdprmhxrleni -f docs/db/2026-12-11-rls-paper-version.sql

begin;

-- Cleanup triggers must delete empty lobbies and games whoever leaves last.
alter function public.remove_empty_lobby() security definer;
alter function public.remove_empty_game() security definer;
revoke execute on function public.remove_empty_lobby(), public.remove_empty_game() from public, anon, authenticated;

-- 1. users ------------------------------------------------------------------------
-- Main checks the new username against this table, and saves the profile of an email account that is still to be
-- confirmed: for anon a profile can be written only in the minutes after its sign-up.
create function public.has_just_signed_up(p_user_id uuid)
returns boolean
language sql
stable
security definer
set search_path = ''
as $$
  select exists (
    select 1 from auth.users u
     where u.id = p_user_id
       and not u.is_anonymous
       and u.email_confirmed_at is null
       and greatest(u.created_at, u.confirmation_sent_at) > now() - interval '10 minutes'
  );
$$;

revoke execute on function public.has_just_signed_up(uuid) from public, authenticated;
grant execute on function public.has_just_signed_up(uuid) to anon;

-- Main saves the email next to the profile, where every player could read it. It is kept only in auth.users, so
-- main can't find it here any more when someone signs up again with the same one: the check is done here.
create function public.protect_email()
returns trigger
language plpgsql
security definer
set search_path = ''
as $$
begin
  if new.email is not null and exists (
    select 1 from auth.users u where u.id <> new.id and lower(u.email) = lower(new.email)
  ) then
    raise exception 'Already registered email';
  end if;
  new.email := null;
  return new;
end;
$$;

revoke execute on function public.protect_email() from public, anon, authenticated;

create trigger protect_email
  before insert or update on public.users
  for each row execute function public.protect_email();

update public.users set email = null where email is not null;

alter table public.users enable row level security;
drop policy "Enable ALL to users" on public.users;

create policy "users: everyone reads profiles" on public.users
  for select to anon, authenticated using (true);
create policy "users: create own profile" on public.users
  for insert to authenticated with check (id = (select auth.uid()));
create policy "users: update own profile" on public.users
  for update to authenticated
  using (id = (select auth.uid())) with check (id = (select auth.uid()));
create policy "users: create the profile of a new account" on public.users
  for insert to anon with check (public.has_just_signed_up(id));
create policy "users: complete the profile of a new account" on public.users
  for update to anon
  using (public.has_just_signed_up(id)) with check (public.has_just_signed_up(id));

-- 2. lobbies ----------------------------------------------------------------------
-- Readable by everyone signed in: joining starts from the code, before being a member.
alter table public.lobbies enable row level security;

create policy "lobbies: signed-in users read lobbies" on public.lobbies
  for select to authenticated using (true);
create policy "lobbies: create as host" on public.lobbies
  for insert to authenticated with check (host_id = (select auth.uid()));
create policy "lobbies: members update" on public.lobbies
  for update to authenticated
  using (public.is_lobby_member(id, created_at)) with check (public.is_lobby_member(id, created_at));
create policy "lobbies: host deletes" on public.lobbies
  for delete to authenticated using (host_id = (select auth.uid()));

-- 3. lobby_members ----------------------------------------------------------------
-- Readable by everyone signed in: the app asks who is in a lobby while it is still joining it, and with the members
-- alone as readers it could miss who was there before.
drop policy if exists "Enable all command for my user" on public.lobby_members;
drop policy if exists "Enable read access for all users" on public.lobby_members;

create policy "lobby_members: signed-in users read members" on public.lobby_members
  for select to authenticated using (true);
create policy "lobby_members: join as yourself" on public.lobby_members
  for insert to authenticated with check (user_id = (select auth.uid()));
create policy "lobby_members: update own membership" on public.lobby_members
  for update to authenticated
  using (user_id = (select auth.uid())) with check (user_id = (select auth.uid()));
create policy "lobby_members: leave" on public.lobby_members
  for delete to authenticated using (user_id = (select auth.uid()));

-- 4. games ------------------------------------------------------------------------
-- Readable by everyone signed in so a finished match stays in the match history after leaving.
alter table public.games enable row level security;

create policy "games: signed-in users read games" on public.games
  for select to authenticated using (true);
create policy "games: members create" on public.games
  for insert to authenticated with check (public.is_lobby_member(lobby_id, lobby_created_at));
create policy "games: members update" on public.games
  for update to authenticated
  using (public.is_lobby_member(lobby_id, lobby_created_at))
  with check (public.is_lobby_member(lobby_id, lobby_created_at));

-- 5. game_players -----------------------------------------------------------------
alter table public.game_players enable row level security;

create policy "game_players: own results and lobby members" on public.game_players
  for select to authenticated
  using (user_id = (select auth.uid()) or public.is_lobby_member(lobby_id, lobby_created_at));
create policy "game_players: join as yourself" on public.game_players
  for insert to authenticated
  with check (user_id = (select auth.uid()) and public.is_lobby_member(lobby_id, lobby_created_at));
create policy "game_players: members update" on public.game_players
  for update to authenticated
  using (public.is_lobby_member(lobby_id, lobby_created_at))
  with check (public.is_lobby_member(lobby_id, lobby_created_at));
create policy "game_players: leave" on public.game_players
  for delete to authenticated using (user_id = (select auth.uid()));

-- 6. game_events ------------------------------------------------------------------
alter table public.game_events enable row level security;

create policy "game_events: members read" on public.game_events
  for select to authenticated using (public.is_lobby_member(lobby_id, lobby_created_at));
create policy "game_events: send as yourself" on public.game_events
  for insert to authenticated
  with check (sender_user_id = (select auth.uid()) and public.is_lobby_member(lobby_id, lobby_created_at));
create policy "game_events: remove own" on public.game_events
  for delete to authenticated using (sender_user_id = (select auth.uid()));

-- 7. game_assets ------------------------------------------------------------------
alter table public.game_assets enable row level security;

create policy "game_assets: members read" on public.game_assets
  for select to authenticated using (public.is_lobby_member(lobby_id, lobby_created_at));
create policy "game_assets: publish as yourself" on public.game_assets
  for insert to authenticated
  with check (owner_id = (select auth.uid()) and public.is_lobby_member(lobby_id, lobby_created_at));
create policy "game_assets: update own" on public.game_assets
  for update to authenticated
  using (owner_id = (select auth.uid())) with check (owner_id = (select auth.uid()));
create policy "game_assets: remove own" on public.game_assets
  for delete to authenticated using (owner_id = (select auth.uid()));

commit;
