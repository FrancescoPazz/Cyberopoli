-- Undoes docs/db/2026-12-04-anon-hardening.sql.
-- Apply:  supabase db query --remote=yptaguzpvdprmhxrleni -f docs/db/2026-12-04-anon-hardening-rollback.sql

begin;

grant all on public.lobbies, public.lobby_members, public.games, public.game_players,
  public.game_events, public.game_assets, public.v_games_history to anon;
grant delete, truncate, references, trigger on public.users to anon;
grant delete, truncate on public.users to authenticated;
grant execute on function public.cleanup_old_guests(), public.get_games_history(),
  public.purge_stale_lobby_members() to public, anon, authenticated;
alter default privileges for role postgres in schema public grant all on tables to anon;
alter default privileges for role postgres in schema public grant all on functions to anon;

commit;
