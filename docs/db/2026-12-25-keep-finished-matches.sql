-- Finished matches stay in the history of who played them. Until now they were deleted when the last player left
-- the lobby, when a player left the app for a minute with the outcome still open, and when the guest who hosted
-- them was deleted after five hours. Matches that are still being played are deleted as before.
-- It needs no new version of the app: the ones already installed ask for the same deletions, which now find nothing.
-- It doesn't bring back the matches deleted before.
-- Undo:   docs/db/2026-12-25-keep-finished-matches-rollback.sql
-- Tests:  docs/db/tests/match-history.test.sql
-- Apply:  supabase db query --remote=yptaguzpvdprmhxrleni -f docs/db/2026-12-25-keep-finished-matches.sql

begin;

-- Leaving a finished match takes the player out of the lobby, not out of the results.
alter policy "lobbies: host deletes" on public.lobbies
  using (host_id = (select auth.uid()) and status <> 'finished');
alter policy "game_players: leave" on public.game_players
  using (user_id = (select auth.uid()) and not exists (
    select 1 from public.lobbies l
     where l.id = game_players.lobby_id and l.created_at = game_players.lobby_created_at and l.status = 'finished'));

create or replace function public.remove_empty_lobby() returns trigger
language plpgsql security definer set search_path to 'public' as $function$
BEGIN
  IF NOT EXISTS (
    SELECT 1
    FROM public.lobby_members
    WHERE lobby_id = OLD.lobby_id
  ) THEN
    DELETE FROM public.lobbies
    WHERE id = OLD.lobby_id
      AND status <> 'finished';
  END IF;

  RETURN NULL;
END;
$function$;

create or replace function public.purge_stale_lobby_members() returns void
language plpgsql set search_path to 'public' as $function$
BEGIN
  -- 1) from the match, unless it is finished: its results stay
  DELETE FROM public.game_players gp
  USING public.lobby_members lm, public.lobbies l
  WHERE gp.lobby_id = lm.lobby_id
    AND gp.user_id  = lm.user_id
    AND l.id = gp.lobby_id
    AND l.created_at = gp.lobby_created_at
    AND l.status <> 'finished'
    AND lm.in_app = FALSE
    AND lm.last_seen < NOW() - INTERVAL '60 seconds';

  -- 2) then from the lobby
  DELETE FROM public.lobby_members
  WHERE in_app = FALSE
    AND last_seen < NOW() - INTERVAL '60 seconds';
END;
$function$;

create or replace function public.delete_expired_guests(interval_text text) returns void
language plpgsql security definer set search_path to '' as $function$
declare
  cutoff timestamptz := now() - interval_text::interval;
begin
  -- Finished matches they hosted go to another player, or they would be deleted with their host
  update public.lobbies l
     set host_id = heir.user_id
    from (
      select distinct on (f.id, f.created_at) f.id, f.created_at, gp.user_id
        from public.lobbies f
        join public.users host on host.id = f.host_id and host.is_guest and host.created_at <= cutoff
        join public.game_players gp on gp.lobby_id = f.id and gp.lobby_created_at = f.created_at
        join public.users pu on pu.id = gp.user_id and not (pu.is_guest and pu.created_at <= cutoff)
       where f.status = 'finished'
       order by f.id, f.created_at, pu.is_guest
    ) heir
   where l.id = heir.id and l.created_at = heir.created_at;

  -- Auth accounts of expired guests
  delete from auth.users u
   using public.users pu
   where u.id = pu.id
     and pu.is_guest
     and pu.created_at <= cutoff;

  -- Their profiles (lobby rows, memberships and game rows follow by cascade)
  delete from public.users pu
   where pu.is_guest
     and pu.created_at <= cutoff;

  -- Anonymous accounts that never got a profile
  delete from auth.users u
   where u.is_anonymous
     and u.created_at <= cutoff
     and not exists (select 1 from public.users pu where pu.id = u.id);
end;
$function$;

commit;
