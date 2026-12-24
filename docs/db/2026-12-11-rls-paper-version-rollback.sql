-- Undoes docs/db/2026-12-11-rls-paper-version.sql, back to the state after 2026-12-04-anon-hardening.sql.
-- Apply:  supabase db query --remote=yptaguzpvdprmhxrleni -f docs/db/2026-12-11-rls-paper-version-rollback.sql

begin;

-- Every policy on these tables comes from that script.
do $$
declare p record;
begin
  for p in select policyname, tablename from pg_policies
            where schemaname = 'public'
              and tablename in ('users', 'lobbies', 'lobby_members', 'games', 'game_players', 'game_events', 'game_assets')
  loop
    execute format('drop policy %I on public.%I', p.policyname, p.tablename);
  end loop;
end;
$$;

alter table public.lobbies disable row level security;
alter table public.games disable row level security;
alter table public.game_players disable row level security;
alter table public.game_events disable row level security;
alter table public.game_assets disable row level security;

create policy "Enable ALL to users" on public.users using (true);
create policy "Enable all command for my user" on public.lobby_members
  using (true) with check ((select auth.uid()) = user_id);
create policy "Enable read access for all users" on public.lobby_members for select using (true);

drop trigger protect_email on public.users;
drop function public.protect_email();
drop function public.has_just_signed_up(uuid);

alter function public.remove_empty_lobby() security invoker;
alter function public.remove_empty_game() security invoker;
grant execute on function public.remove_empty_lobby(), public.remove_empty_game() to public, anon, authenticated;

commit;
