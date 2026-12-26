-- Undoes docs/db/2026-12-25-lobby-codes.sql: abandoned lobbies stay again, and the cleanups look at the code only.
-- Apply:  supabase db query --remote=yptaguzpvdprmhxrleni -f docs/db/2026-12-25-lobby-codes-rollback.sql

begin;

select cron.unschedule('delete_abandoned_lobbies');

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

commit;
