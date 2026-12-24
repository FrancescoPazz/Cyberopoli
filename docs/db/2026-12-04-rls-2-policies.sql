-- Cyberopoli: row level security, part 2 of 2 — policies (2026-12-04)
--
-- Apply AFTER part 1 and AFTER installing the app version that uses is_username_taken /
-- is_email_taken and no longer writes users.email: older app versions can't sign up once this runs.
-- Apply:  supabase db query --remote -f docs/db/2026-12-04-rls-2-policies.sql
--
-- Rules, in short:
--   * Without a session (anon) nothing in public is readable or writable; only the two checks of part 1.
--   * Every signed-in user (guests included) sees profiles, lobbies and games, and their own results.
--   * What happens inside a match is visible to, and changeable by, the members of that lobby only.
--   * Each user writes only their own profile, membership, events and content. The one exception is
--     game_players: a member may update another member's row, because landing on someone's content
--     pays its owner from the payer's phone.
--   * Scheduled jobs and cleanup triggers run as postgres, which bypasses row level security.

begin;

-- 1. No access without a session -------------------------------------------------
revoke all on all tables in schema public from anon;
alter default privileges for role postgres in schema public revoke all on tables from anon;
alter default privileges for role postgres in schema public revoke all on functions from anon;

-- Maintenance functions are for the scheduled jobs only (delete_expired_guests repeats the urgent fix,
-- so the migration is safe on a database rebuilt from a schema dump).
revoke execute on function public.delete_expired_guests(text) from public, anon, authenticated;
revoke execute on function public.cleanup_old_guests() from public, anon, authenticated;
revoke execute on function public.get_games_history() from public, anon, authenticated;
revoke execute on function public.purge_stale_lobby_members() from public, anon, authenticated;

-- Cleanup triggers must delete empty lobbies and games whoever leaves last.
alter function public.remove_empty_lobby() security definer;
alter function public.remove_empty_game() security definer;

-- 2. users ------------------------------------------------------------------------
-- The email already lives in auth.users and the app never reads this copy: drop it.
alter table public.users drop column email;

alter table public.users enable row level security;
drop policy if exists "Enable ALL to users" on public.users;

create policy "users: signed-in users read profiles" on public.users
  for select to authenticated using (true);
create policy "users: create own profile" on public.users
  for insert to authenticated with check (id = (select auth.uid()));
create policy "users: update own profile" on public.users
  for update to authenticated
  using (id = (select auth.uid())) with check (id = (select auth.uid()));

-- 3. lobbies ----------------------------------------------------------------------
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

-- 4. lobby_members ----------------------------------------------------------------
drop policy if exists "Enable all command for my user" on public.lobby_members;
drop policy if exists "Enable read access for all users" on public.lobby_members;

create policy "lobby_members: members read their lobby" on public.lobby_members
  for select to authenticated
  using (user_id = (select auth.uid()) or public.is_lobby_member(lobby_id, lobby_created_at));
create policy "lobby_members: join as yourself" on public.lobby_members
  for insert to authenticated with check (user_id = (select auth.uid()));
create policy "lobby_members: update own membership" on public.lobby_members
  for update to authenticated
  using (user_id = (select auth.uid())) with check (user_id = (select auth.uid()));
create policy "lobby_members: leave" on public.lobby_members
  for delete to authenticated using (user_id = (select auth.uid()));

-- 5. games ------------------------------------------------------------------------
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

-- 6. game_players -----------------------------------------------------------------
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

-- 7. game_events ------------------------------------------------------------------
alter table public.game_events enable row level security;

create policy "game_events: members read" on public.game_events
  for select to authenticated using (public.is_lobby_member(lobby_id, lobby_created_at));
create policy "game_events: send as yourself" on public.game_events
  for insert to authenticated
  with check (sender_user_id = (select auth.uid()) and public.is_lobby_member(lobby_id, lobby_created_at));
create policy "game_events: remove own" on public.game_events
  for delete to authenticated using (sender_user_id = (select auth.uid()));

-- 8. game_assets ------------------------------------------------------------------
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
