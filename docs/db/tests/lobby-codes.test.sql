-- A lobby code can be used again (pgTAP). Run like rls.test.sql, against a local stack with the schema of
-- docs/Cyberopoli.ddl:  supabase test db
-- Two registered users, A and B.
begin;
select plan(11);

\set A '''aaaaaaaa-0000-0000-0000-000000000001'''
\set B '''bbbbbbbb-0000-0000-0000-000000000002'''
\set OLD '''2026-12-01 10:00:00'''
-- AGAIN was played on OLD and is being played again now, ABANDONED and FORGOTTEN never ended.
\set AGAIN '''11111111-0000-0000-0000-000000000001'''
\set ABANDONED '''22222222-0000-0000-0000-000000000002'''
\set FORGOTTEN '''33333333-0000-0000-0000-000000000003'''
\set RUNNING '''44444444-0000-0000-0000-000000000004'''

insert into auth.users (id, aud, role, email, raw_app_meta_data, raw_user_meta_data, is_anonymous, created_at, updated_at)
values
  (:A, 'authenticated', 'authenticated', 'alice@test.it', '{"provider":"email"}', '{"username":"alice"}', false, now(), now()),
  (:B, 'authenticated', 'authenticated', 'bob@test.it', '{"provider":"email"}', '{"username":"bob"}', false, now(), now());

insert into public.lobbies (id, host_id, status, created_at) values
  (:AGAIN, :A, 'finished', :OLD), (:AGAIN, :A, 'in_progress', now()),
  (:ABANDONED, :A, 'in_progress', now() - interval '6 hours'), (:FORGOTTEN, :A, 'waiting', now() - interval '6 hours'),
  (:RUNNING, :A, 'in_progress', now() - interval '4 hours');
insert into public.lobby_members (lobby_id, lobby_created_at, user_id) select id, created_at, :A from public.lobbies;
insert into public.lobby_members (lobby_id, lobby_created_at, user_id) values (:AGAIN, now(), :B);
insert into public.games (lobby_id, lobby_created_at, turn) select id, created_at, :A from public.lobbies where status <> 'waiting';
insert into public.game_players (lobby_id, lobby_created_at, game_id, user_id)
  select m.lobby_id, m.lobby_created_at, g.id, m.user_id
    from public.lobby_members m join public.games g using (lobby_id, lobby_created_at);

-- Alice is away from the old lobby, not from the match she is playing now with the same code ----------
update public.lobby_members set in_app = false where lobby_id = :AGAIN and lobby_created_at = :OLD;
alter table public.lobby_members disable trigger trg_update_last_seen;
update public.lobby_members set last_seen = now() - interval '5 minutes' where lobby_id = :AGAIN and lobby_created_at = :OLD;
alter table public.lobby_members enable trigger trg_update_last_seen;
select lives_ok('select public.purge_stale_lobby_members()', 'the cleanup of who left the app runs');
select is((select count(*)::int from public.game_players where lobby_id = :AGAIN and lobby_created_at = now()::timestamp), 2,
  'leaving an old lobby doesn''t take anyone out of a new match with the same code');

-- Everyone leaves the new lobby while somebody is still a member of the old one ------------------------
insert into public.lobby_members (lobby_id, lobby_created_at, user_id) values (:AGAIN, :OLD, :B);
delete from public.lobby_members where lobby_id = :AGAIN and lobby_created_at = now()::timestamp;
select is((select count(*)::int from public.lobbies where id = :AGAIN and status = 'in_progress'), 0,
  'an empty lobby is deleted even if the same code has an older one');
select is((select count(*)::int from public.v_games_history where lobby_id = :AGAIN), 1, 'the finished match with that code stays');

-- Matches that never ended -------------------------------------------------------------------------
select is((select count(*)::int from cron.job where jobname = 'delete_abandoned_lobbies' and active), 1, 'the cleanup of abandoned lobbies is scheduled');
select lives_ok(coalesce((select command from cron.job where jobname = 'delete_abandoned_lobbies'), 'select no_such_job()'), 'it runs');
select is((select count(*)::int from public.lobbies where id = :ABANDONED), 0, 'a match that never ended frees its code after five hours');
select is((select count(*)::int from public.lobbies where id = :FORGOTTEN), 0, 'and so does a lobby that never started');
select is((select count(*)::int from public.game_players where lobby_id = :ABANDONED), 0, 'its players go with it');
select is((select count(*)::int from public.game_players where lobby_id = :RUNNING), 1, 'a recent match goes on');
select is((select count(*)::int from public.v_games_history where user_id = :A), 1, 'finished matches stay, however old');

select * from finish();
rollback;
