-- Undoes docs/db/2026-12-04-rls-2-policies.sql, back to the state after part 1.
-- users.email comes back empty: the addresses are still in auth.users.
-- The urgent fix stays: delete_expired_guests remains unavailable to anon and authenticated.
-- Apply:  supabase db query --remote -f docs/db/2026-12-04-rls-2-rollback.sql

begin;

-- Policies added by part 2
drop policy if exists "users: signed-in users read profiles" on public.users;
drop policy if exists "users: create own profile" on public.users;
drop policy if exists "users: update own profile" on public.users;
drop policy if exists "lobbies: signed-in users read lobbies" on public.lobbies;
drop policy if exists "lobbies: create as host" on public.lobbies;
drop policy if exists "lobbies: members update" on public.lobbies;
drop policy if exists "lobbies: host deletes" on public.lobbies;
drop policy if exists "lobby_members: members read their lobby" on public.lobby_members;
drop policy if exists "lobby_members: join as yourself" on public.lobby_members;
drop policy if exists "lobby_members: update own membership" on public.lobby_members;
drop policy if exists "lobby_members: leave" on public.lobby_members;
drop policy if exists "games: signed-in users read games" on public.games;
drop policy if exists "games: members create" on public.games;
drop policy if exists "games: members update" on public.games;
drop policy if exists "game_players: own results and lobby members" on public.game_players;
drop policy if exists "game_players: join as yourself" on public.game_players;
drop policy if exists "game_players: members update" on public.game_players;
drop policy if exists "game_players: leave" on public.game_players;
drop policy if exists "game_events: members read" on public.game_events;
drop policy if exists "game_events: send as yourself" on public.game_events;
drop policy if exists "game_events: remove own" on public.game_events;
drop policy if exists "game_assets: members read" on public.game_assets;
drop policy if exists "game_assets: publish as yourself" on public.game_assets;
drop policy if exists "game_assets: update own" on public.game_assets;
drop policy if exists "game_assets: remove own" on public.game_assets;

-- Row level security as it was: off on the game tables, the old permissive policies elsewhere.
alter table public.lobbies disable row level security;
alter table public.games disable row level security;
alter table public.game_players disable row level security;
alter table public.game_events disable row level security;
alter table public.game_assets disable row level security;
create policy "Enable ALL to users" on public.users using (true);
create policy "Enable all command for my user" on public.lobby_members
  using (true) with check ((select auth.uid()) = user_id);
create policy "Enable read access for all users" on public.lobby_members for select using (true);

alter table public.users add column if not exists email text unique;

-- Privileges as they were
grant all on all tables in schema public to anon;
alter default privileges for role postgres in schema public grant all on tables to anon;
alter default privileges for role postgres in schema public grant all on functions to anon;
grant execute on function public.cleanup_old_guests(), public.get_games_history(), public.purge_stale_lobby_members()
  to public, anon, authenticated;
alter function public.remove_empty_lobby() security invoker;
alter function public.remove_empty_game() security invoker;

commit;
