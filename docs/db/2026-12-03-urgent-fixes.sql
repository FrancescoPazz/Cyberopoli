-- Cyberopoli: urgent database fixes (2026-12-03)
--
-- Why: the database is over the 500 MB free-plan limit because of pg_cron's run history,
-- two scheduled jobs have been failing for over a year, and one cleanup function can be
-- called by anyone with the public anon key.
--
-- Everything runs in one transaction: if a statement fails, nothing is changed.
-- Apply:  supabase db query --remote -f docs/db/2026-12-03-urgent-fixes.sql
-- App behaviour is unchanged: no table the app reads or writes changes shape or permissions.

begin;

-- 1. Storage -------------------------------------------------------------------
-- cron.job_run_details holds 1.7M rows (489 MB of 505 MB), almost all errors of the jobs fixed below.
-- It only contains job logs. TRUNCATE gives the disk space back at once (DELETE would not).
truncate cron.job_run_details;

-- From now on keep one week of job history.
select cron.schedule(
  'trim_cron_history',
  '0 3 * * *',
  $$delete from cron.job_run_details where end_time < now() - interval '7 days'$$
);

-- 2. Broken scheduled jobs -------------------------------------------------------
-- 2a. Runs every minute and calls cleanup_stale_lobbies(), which no longer exists (failing since 2025-05-25).
--     Empty lobbies are already deleted by the trg_remove_empty_lobby trigger.
select cron.unschedule('cleanup_lobbies_job');

-- 2b. The guest cleanup (every 10 minutes) has failed since 2025-07-01: a guest who hosted a lobby
--     can't be deleted because of lobbies_host_id_fkey, so the whole cleanup rolls back.
--     With ON DELETE CASCADE an expired guest takes their lobbies with them; games, players, events
--     and assets of those lobbies already cascade. On first run this removes 7 old lobbies, including
--     one match in a registered user's history (their total score, games and wins are kept).
alter table public.lobbies
  drop constraint lobbies_host_id_fkey,
  add constraint lobbies_host_id_fkey
    foreign key (host_id) references public.users (id) on delete cascade;

-- 2c. Same cleanup, now also removing anonymous accounts whose profile row was never created
--     (guest sign-ins that failed half-way: 13 today). search_path is fixed for SECURITY DEFINER.
create or replace function public.delete_expired_guests(interval_text text)
returns void
language plpgsql
security definer
set search_path = ''
as $$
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
$$;

-- 3. Security quick fixes -------------------------------------------------------
-- 3a. Anyone with the anon key could call this with any interval and delete every guest.
--     Only its owner (postgres, which runs the scheduled job) can call it now.
revoke execute on function public.delete_expired_guests(text) from public, anon, authenticated;

-- 3b. The match-history view ran with its creator's rights, bypassing row level security.
--     It now runs with the caller's rights; today this returns exactly the same rows.
alter view public.v_games_history set (security_invoker = on);

-- 3c. Fixed search_path for the other functions (database linter warning 0011).
alter function public.cleanup_old_guests() set search_path = public;
alter function public.get_games_history() set search_path = public;
alter function public.purge_stale_lobby_members() set search_path = public;
alter function public.remove_empty_game() set search_path = public;
alter function public.remove_empty_lobby() set search_path = public;
alter function public.update_last_seen_trigger() set search_path = public;
alter function public.update_timestamp_column() set search_path = public;

commit;

-- Check afterwards (read-only):
--   select pg_size_pretty(pg_database_size(current_database()));                 -- a few MB
--   select jobname, schedule, active from cron.job order by jobid;              -- no cleanup_lobbies_job, new trim_cron_history
--   select jobname, status, return_message from cron.job_run_details order by start_time desc limit 5;
--   select has_function_privilege('anon', 'public.delete_expired_guests(text)', 'EXECUTE');  -- false
