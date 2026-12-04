-- The sign-up trigger of part 1 took the username from the email when the app sent none.
-- The app on main (the version of the TEI 2027 paper) sends no username and saves the profile itself
-- after signing up, so a sign-up whose email starts like an existing username failed on the unique key.
-- Now the trigger only creates the profile when the app sends the username (the new app always does).
-- Apply:  supabase db query --remote -f docs/db/2026-12-04-profile-trigger-fix.sql

begin;

create or replace function public.create_profile_for_email_sign_up()
returns trigger
language plpgsql
security definer
set search_path = ''
as $$
begin
  if new.is_anonymous
     or coalesce(new.raw_app_meta_data ->> 'provider', '') <> 'email'
     or nullif(trim(new.raw_user_meta_data ->> 'username'), '') is null then
    return new;
  end if;

  insert into public.users (id, username, name, surname)
  values (
    new.id,
    trim(new.raw_user_meta_data ->> 'username'),
    nullif(trim(new.raw_user_meta_data ->> 'name'), ''),
    nullif(trim(new.raw_user_meta_data ->> 'surname'), '')
  )
  on conflict (id) do nothing;
  return new;
end;
$$;

commit;
