-- Finished matches stay in the history of who played them (pgTAP). Run like rls.test.sql, against a local stack
-- with the schema of docs/Cyberopoli.ddl:  supabase test db
-- Three users: A and B (registered), G (a guest whose six hours are over).
begin;
select plan(13);

\set A '''aaaaaaaa-0000-0000-0000-000000000001'''
\set B '''bbbbbbbb-0000-0000-0000-000000000002'''
\set G '''99999999-0000-0000-0000-000000000003'''
\set T '''2026-12-04 10:00:00'''
-- Lobbies: ALONE, STALE, GUESTHOST and GUESTONLY are finished, PLAYING and LEFT are still being played.
\set ALONE '''11111111-0000-0000-0000-000000000001'''
\set STALE '''22222222-0000-0000-0000-000000000002'''
\set GUESTHOST '''33333333-0000-0000-0000-000000000003'''
\set GUESTONLY '''44444444-0000-0000-0000-000000000004'''
\set PLAYING '''55555555-0000-0000-0000-000000000005'''
\set LEFT '''66666666-0000-0000-0000-000000000006'''

insert into auth.users (id, aud, role, email, raw_app_meta_data, raw_user_meta_data, is_anonymous, created_at, updated_at)
values
  (:A, 'authenticated', 'authenticated', 'alice@test.it', '{"provider":"email"}', '{"username":"alice"}', false, now(), now()),
  (:B, 'authenticated', 'authenticated', 'bob@test.it', '{"provider":"email"}', '{"username":"bob"}', false, now(), now()),
  (:G, 'authenticated', 'authenticated', null, '{}', '{"name":"Guesty"}', true, now() - interval '6 hours', now());
insert into public.users (id, username, is_guest, created_at) values (:G, 'guesty', true, now() - interval '6 hours');

insert into public.lobbies (id, host_id, status, created_at) values
  (:ALONE, :A, 'finished', :T), (:STALE, :A, 'finished', :T), (:GUESTHOST, :G, 'finished', :T),
  (:GUESTONLY, :G, 'finished', :T), (:PLAYING, :A, 'in_progress', :T), (:LEFT, :A, 'in_progress', :T);
insert into public.lobby_members (lobby_id, lobby_created_at, user_id, in_app, last_seen) values
  (:ALONE, :T, :A, true, now()),
  (:STALE, :T, :A, false, now() - interval '5 minutes'), (:STALE, :T, :B, false, now() - interval '5 minutes'),
  (:GUESTHOST, :T, :G, true, now()), (:GUESTHOST, :T, :A, true, now()),
  (:GUESTONLY, :T, :G, true, now()),
  (:PLAYING, :T, :A, true, now()), (:PLAYING, :T, :B, false, now() - interval '5 minutes'),
  (:LEFT, :T, :A, true, now());
insert into public.games (lobby_id, lobby_created_at, id, turn)
  select id, created_at, id, :A from public.lobbies;
insert into public.game_players (lobby_id, lobby_created_at, game_id, user_id, winner)
  select lobby_id, lobby_created_at, lobby_id, user_id, user_id = :A from public.lobby_members;

-- Alice leaves two lobbies where she is alone, with the same requests as the app ---------------------
set local role authenticated;
select set_config('request.jwt.claims', json_build_object('sub', :A, 'role', 'authenticated')::text, true);
delete from public.lobbies where id in (:ALONE, :LEFT);
delete from public.lobby_members where lobby_id in (:ALONE, :LEFT) and user_id = :A;
delete from public.game_players where lobby_id in (:ALONE, :LEFT) and user_id = :A;
select is((select count(*)::int from public.v_games_history where lobby_id = :ALONE and user_id = :A), 1,
  'a finished match stays in the history when its host leaves last');
reset role;
select is((select count(*)::int from public.lobby_members where lobby_id = :ALONE), 0, 'who leaves a finished match is no longer a member');
select is((select count(*)::int from public.lobbies where id = :LEFT), 0, 'leaving a match that is still being played deletes it');

-- Who leaves the app for more than a minute ---------------------------------------------------------
select lives_ok('select public.purge_stale_lobby_members()', 'the cleanup of who left the app runs');
select is((select count(*)::int from public.v_games_history where lobby_id = :STALE), 2,
  'a finished match stays in the history of everyone who left the app');
select is((select count(*)::int from public.lobby_members where lobby_id = :STALE), 0, 'they are no longer members');
select is((select count(*)::int from public.game_players where lobby_id = :PLAYING and user_id = :B), 0,
  'who leaves the app during a match is taken out of it');
select is((select count(*)::int from public.game_players where lobby_id = :PLAYING and user_id = :A), 1, 'the others keep playing');

-- Guests are deleted after five hours ---------------------------------------------------------------
select lives_ok($$select public.delete_expired_guests('5 hours')$$, 'the guest cleanup runs');
select is((select count(*)::int from public.users where id = :G), 0, 'the guest is deleted');
select is((select count(*)::int from public.v_games_history where lobby_id = :GUESTHOST and user_id = :A), 1,
  'a finished match stays in the history of the others when the guest who hosted it is deleted');
select is((select host_id from public.lobbies where id = :GUESTHOST), :A::uuid, 'one of them becomes its host');
select is((select count(*)::int from public.lobbies where id = :GUESTONLY), 0, 'a match played by the guest alone is deleted');

select * from finish();
rollback;
