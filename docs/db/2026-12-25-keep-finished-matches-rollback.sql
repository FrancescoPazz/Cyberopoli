-- Undoes docs/db/2026-12-25-keep-finished-matches.sql: finished matches are deleted again when their lobby empties.
-- Apply:  supabase db query --remote=yptaguzpvdprmhxrleni -f docs/db/2026-12-25-keep-finished-matches-rollback.sql

begin;

alter policy "lobbies: host deletes" on public.lobbies using (host_id = (select auth.uid()));
alter policy "game_players: leave" on public.game_players using (user_id = (select auth.uid()));

create or replace function public.remove_empty_lobby() returns trigger
language plpgsql security definer set search_path to 'public' as $function$
BEGIN
  IF NOT EXISTS (
    SELECT 1
    FROM public.lobby_members
    WHERE lobby_id = OLD.lobby_id
  ) THEN
    DELETE FROM public.lobbies
    WHERE id = OLD.lobby_id;
  END IF;

  RETURN NULL;
END;
$function$;

create or replace function public.purge_stale_lobby_members() returns void
language plpgsql set search_path to 'public' as $function$
BEGIN
  -- 1) from the match
  DELETE FROM public.game_players gp
  USING public.lobby_members lm
  WHERE gp.lobby_id = lm.lobby_id
    AND gp.user_id  = lm.user_id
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
