-- Undoes docs/db/2026-12-11-rls-close-anon.sql, back to the state after 2026-12-11-rls-paper-version.sql: for when
-- the version of the TEI 2027 paper (tag tei-2027) has to sign up new accounts again.
-- Apply:  supabase db query --remote=yptaguzpvdprmhxrleni -f docs/db/2026-12-11-rls-close-anon-rollback.sql

begin;

alter table public.users add column email text;
alter table public.users add constraint users_email_key unique (email);

create function public.has_just_signed_up(p_user_id uuid)
returns boolean
language sql
stable
security definer
set search_path = ''
as $$
  select exists (
    select 1 from auth.users u
     where u.id = p_user_id
       and not u.is_anonymous
       and u.email_confirmed_at is null
       and greatest(u.created_at, u.confirmation_sent_at) > now() - interval '10 minutes'
  );
$$;

revoke execute on function public.has_just_signed_up(uuid) from public, authenticated;
grant execute on function public.has_just_signed_up(uuid) to anon;

-- Main saves the email next to the profile, where every player could read it. It is kept only in auth.users, so
-- main can't find it here any more when someone signs up again with the same one: the check is done here.
create function public.protect_email()
returns trigger
language plpgsql
security definer
set search_path = ''
as $$
begin
  if new.email is not null and exists (
    select 1 from auth.users u where u.id <> new.id and lower(u.email) = lower(new.email)
  ) then
    raise exception 'Already registered email';
  end if;
  new.email := null;
  return new;
end;
$$;

revoke execute on function public.protect_email() from public, anon, authenticated;

create trigger protect_email
  before insert or update on public.users
  for each row execute function public.protect_email();

grant select, insert, update on public.users to anon;
drop policy "users: signed-in users read profiles" on public.users;
create policy "users: everyone reads profiles" on public.users
  for select to anon, authenticated using (true);
create policy "users: create the profile of a new account" on public.users
  for insert to anon with check (public.has_just_signed_up(id));
create policy "users: complete the profile of a new account" on public.users
  for update to anon
  using (public.has_just_signed_up(id)) with check (public.has_just_signed_up(id));

commit;
