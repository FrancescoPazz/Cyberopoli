-- Cyberopoli: row level security, part 1 of 2 — functions (2026-12-04)
--
-- Only adds things: the current app keeps working. Apply BEFORE installing the app version that
-- uses these functions, then apply part 2.
-- Apply:  supabase db query --remote -f docs/db/2026-12-04-rls-1-functions.sql

begin;

-- Checks the sign-up and guest forms run before there is a session (role anon).
-- They answer yes or no without giving anon access to the users table.
create or replace function public.is_username_taken(p_username text)
returns boolean
language sql
stable
security definer
set search_path = ''
as $$
  select exists (select 1 from public.users u where lower(u.username) = lower(trim(p_username)));
$$;

create or replace function public.is_email_taken(p_email text)
returns boolean
language sql
stable
security definer
set search_path = ''
as $$
  select exists (select 1 from auth.users u where lower(u.email) = lower(trim(p_email)));
$$;

revoke execute on function public.is_username_taken(text), public.is_email_taken(text) from public;
grant execute on function public.is_username_taken(text), public.is_email_taken(text) to anon, authenticated;

-- Used by the policies in part 2: is the signed-in user a member of this lobby?
-- SECURITY DEFINER so that reading lobby_members here doesn't go through its own policies again.
create or replace function public.is_lobby_member(p_lobby_id uuid, p_lobby_created_at timestamp)
returns boolean
language sql
stable
security definer
set search_path = ''
as $$
  select exists (
    select 1 from public.lobby_members m
     where m.lobby_id = p_lobby_id
       and m.lobby_created_at = p_lobby_created_at
       and m.user_id = (select auth.uid())
  );
$$;

revoke execute on function public.is_lobby_member(uuid, timestamp) from public, anon;
grant execute on function public.is_lobby_member(uuid, timestamp) to authenticated;

-- Email sign-ups have no session until the address is confirmed, so the app can't create the
-- profile itself once anon loses access. The database creates it from the sign-up metadata
-- (username, name, surname). Guests and Google users have a session and keep creating theirs.
create or replace function public.create_profile_for_email_sign_up()
returns trigger
language plpgsql
security definer
set search_path = ''
as $$
begin
  if new.is_anonymous or coalesce(new.raw_app_meta_data ->> 'provider', '') <> 'email' then
    return new;
  end if;

  insert into public.users (id, username, name, surname)
  values (
    new.id,
    coalesce(nullif(trim(new.raw_user_meta_data ->> 'username'), ''), split_part(new.email, '@', 1)),
    nullif(trim(new.raw_user_meta_data ->> 'name'), ''),
    nullif(trim(new.raw_user_meta_data ->> 'surname'), '')
  )
  on conflict (id) do nothing;
  return new;
end;
$$;

revoke execute on function public.create_profile_for_email_sign_up() from public, anon, authenticated;

drop trigger if exists create_profile_after_email_sign_up on auth.users;
create trigger create_profile_after_email_sign_up
  after insert on auth.users
  for each row execute function public.create_profile_for_email_sign_up();

commit;
