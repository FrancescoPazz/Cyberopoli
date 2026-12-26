-- A lobby code can be used again. A lobby is its code and the time it was created, but the cleanups looked at the
-- code only: leaving an old lobby took the player out of a new match with the same code, and a new lobby was not
-- deleted when it emptied. And a match cut short, for instance by a crash, stayed in progress for good and its
-- code was refused as already started: now it is deleted after five hours, like the guests.
-- The first run deletes the lobbies abandoned until now, with their unfinished matches. Finished matches stay.
-- It goes after docs/db/2026-12-25-keep-finished-matches.sql.
-- Undo:   docs/db/2026-12-25-lobby-codes-rollback.sql (the lobbies deleted don't come back)
-- Tests:  docs/db/tests/lobby-codes.test.sql
-- Apply:  supabase db query --remote=yptaguzpvdprmhxrleni -f docs/db/2026-12-25-lobby-codes.sql

begin;

create or replace function public.remove_empty_lobby() returns trigger
language plpgsql security definer set search_path to 'public' as $function$
BEGIN
  IF NOT EXISTS (
    SELECT 1
    FROM public.lobby_members
    WHERE lobby_id = OLD.lobby_id
      AND lobby_created_at = OLD.lobby_created_at
  ) THEN
    DELETE FROM public.lobbies
    WHERE id = OLD.lobby_id
      AND created_at = OLD.lobby_created_at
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
    AND gp.lobby_created_at = lm.lobby_created_at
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

select cron.schedule('delete_abandoned_lobbies', '5 * * * *',
  $job$delete from public.lobbies where status <> 'finished' and created_at < now() - interval '5 hours'$job$);

commit;
