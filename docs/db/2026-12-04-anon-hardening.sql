-- Narrows what can be done without a session while row level security part 2 is rolled back, keeping
-- the app on main (the version of the TEI 2027 paper) working: before signing in it only reads users
-- (username and email checks) and saves the profile of a new email account (upsert on users).
-- Lobbies, games and match history are used only after signing in, as a guest or with an account.
-- Undo:   docs/db/2026-12-04-anon-hardening-rollback.sql
-- Apply:  supabase db query --remote=yptaguzpvdprmhxrleni -f docs/db/2026-12-04-anon-hardening.sql

begin;

-- Game tables and the match history: signed-in users only.
revoke all on public.lobbies, public.lobby_members, public.games, public.game_players,
  public.game_events, public.game_assets, public.v_games_history from anon;

-- Profiles: nobody deletes or empties them from the app (expired guests are removed by a scheduled job).
revoke delete, truncate, references, trigger on public.users from anon;
revoke delete, truncate on public.users from authenticated;

-- Maintenance functions are for the scheduled jobs only.
revoke execute on function public.cleanup_old_guests(), public.get_games_history(),
  public.purge_stale_lobby_members() from public, anon, authenticated;

-- New tables and functions are no longer open to anon by default.
alter default privileges for role postgres in schema public revoke all on tables from anon;
alter default privileges for role postgres in schema public revoke all on functions from anon;

commit;
