-- The last step of row level security, for when the new version of the app is on main: it signs up without reading
-- or writing users before there is a session. With it the database is as after 2026-12-04-rls-2-policies.sql, which
-- can't run on top of 2026-12-11-rls-paper-version.sql, but for the members of a lobby, readable by everyone signed in.
-- Applied to production on 2026-12-24. With it the version of the paper (tag tei-2027) can no longer sign up by
-- email or log in with Google; its guests and the email accounts that already exist still work.
-- Undo:   docs/db/2026-12-11-rls-close-anon-rollback.sql
-- Apply:  supabase db query --remote=yptaguzpvdprmhxrleni -f docs/db/2026-12-11-rls-close-anon.sql

begin;

revoke all on public.users from anon;
drop policy "users: create the profile of a new account" on public.users;
drop policy "users: complete the profile of a new account" on public.users;
drop policy "users: everyone reads profiles" on public.users;
create policy "users: signed-in users read profiles" on public.users
  for select to authenticated using (true);

drop trigger protect_email on public.users;
drop function public.protect_email();
drop function public.has_just_signed_up(uuid);
alter table public.users drop column email;

commit;
