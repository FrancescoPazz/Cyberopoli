-- Row level security tests (pgTAP). Run against a local stack with the production schema plus
-- docs/db/2026-12-11-rls-paper-version.sql and 2026-12-11-rls-close-anon.sql applied:  supabase test db
-- Four users: A (registered, host), B (registered, member), G (guest, member), O (signed in, outsider).
begin;
select plan(36);

-- Fixtures, created as postgres --------------------------------------------------
\set A '''aaaaaaaa-0000-0000-0000-000000000001'''
\set B '''bbbbbbbb-0000-0000-0000-000000000002'''
\set G '''99999999-0000-0000-0000-000000000003'''
\set O '''00000000-0000-0000-0000-0000000000f0'''
\set M '''55555555-0000-0000-0000-000000000005'''
\set L '''11111111-0000-0000-0000-000000000001'''
\set L2 '''22222222-0000-0000-0000-000000000002'''
\set L3 '''33333333-0000-0000-0000-000000000003'''
\set GM '''44444444-0000-0000-0000-000000000004'''
\set T '''2026-12-04 10:00:00'''

-- Registered users sign up by email: the trigger of part 1 creates their profile.
insert into auth.users (id, aud, role, email, raw_app_meta_data, raw_user_meta_data, is_anonymous, created_at, updated_at)
values
  (:A, 'authenticated', 'authenticated', 'alice@test.it', '{"provider":"email"}', '{"username":"alice","name":"Alice"}', false, now(), now()),
  (:B, 'authenticated', 'authenticated', 'bob@test.it', '{"provider":"email"}', '{"username":"bob"}', false, now(), now()),
  (:G, 'authenticated', 'authenticated', null, '{}', '{"name":"Guesty"}', true, now(), now()),
  (:O, 'authenticated', 'authenticated', 'otto@test.it', '{"provider":"email"}', '{"username":"otto"}', false, now(), now()),
  -- The app on main sends no username: its email starts like Alice's username, and the sign-up must still work.
  (:M, 'authenticated', 'authenticated', 'alice@other.it', '{"provider":"email"}', '{}', false, now(), now());
-- Guests create their own profile from the app.
insert into public.users (id, username, is_guest) values (:G, 'guesty', true);

insert into public.lobbies (id, host_id, status, created_at) values
  (:L, :A, 'in_progress', :T), (:L2, :O, 'waiting', :T), (:L3, :A, 'waiting', :T);
insert into public.lobby_members (lobby_id, lobby_created_at, user_id) values
  (:L, :T, :A), (:L, :T, :B), (:L, :T, :G), (:L2, :T, :O), (:L3, :T, :G);
insert into public.games (lobby_id, lobby_created_at, id, turn) values (:L, :T, :GM, :A::text);
insert into public.game_players (lobby_id, lobby_created_at, game_id, user_id, score, cell_position, round, winner) values
  (:L, :T, :GM, :A, 50, 8, 1, false), (:L, :T, :GM, :B, 50, 8, 1, false);
insert into public.game_events (lobby_id, lobby_created_at, game_id, sender_user_id, event_type) values (:L, :T, :GM, :A, 'VPN');
insert into public.game_assets (lobby_id, lobby_created_at, game_id, cell_id, owner_id, placed_at_round, expires_at_round)
values (:L, :T, :GM, 9, :B, 1, 2);

-- Profiles created by the sign-up trigger
select is((select username from public.users where id = :A), 'alice', 'email sign-up creates the profile from its metadata');
select is((select name from public.users where id = :A), 'Alice', 'the profile keeps the name');
select is((select count(*)::int from public.users where id = :G), 1, 'anonymous sign-ups get no automatic profile');
select is((select count(*)::int from public.users where id = :M), 0, 'sign-ups without a username leave the profile to the app');
select hasnt_column('public', 'users', 'email', 'users no longer stores emails');

-- Without a session -------------------------------------------------------------
set local role anon;
select set_config('request.jwt.claims', '{"role":"anon"}', true);
select throws_ok('select * from public.users', '42501', null, 'anon cannot read users');
select throws_ok('select * from public.lobbies', '42501', null, 'anon cannot read lobbies');
select throws_ok($$delete from public.game_players$$, '42501', null, 'anon cannot delete game data');
select ok(public.is_username_taken('ALICE'), 'anon can check a taken username, ignoring case');
select ok(not public.is_username_taken('nobody'), 'a free username is reported free');
select ok(public.is_email_taken('bob@test.it'), 'anon can check a taken email');
select throws_ok($$select public.delete_expired_guests('0 seconds')$$, '42501', null, 'anon cannot run the guest cleanup');
select throws_ok($$select public.is_lobby_member(gen_random_uuid(), now()::timestamp)$$, '42501', null, 'anon cannot call is_lobby_member');

-- Alice: registered host of lobby L ------------------------------------------------
set local role authenticated;
select set_config('request.jwt.claims', json_build_object('sub', :A, 'role', 'authenticated')::text, true);
select is((select count(*)::int from public.users where id in (:A, :B, :G, :O)), 4, 'signed-in users read every profile');
select is((select count(*)::int from public.lobbies where id in (:L, :L2, :L3)), 3, 'signed-in users read every lobby');
select is((select count(*)::int from public.lobby_members where lobby_id = :L), 3, 'members see the members of their lobby');
select is((select count(*)::int from public.lobby_members where lobby_id = :L2), 1, 'and those of other lobbies');
select is((select count(*)::int from public.game_events), 1, 'members see the events of their match');

update public.users set username = 'hacked' where id = :B;
update public.users set level = 2 where id = :A;
update public.game_players set score = score + 10 where user_id = :B and game_id = :GM;
delete from public.game_assets where owner_id = :B;
reset role;
select is((select username from public.users where id = :B), 'bob', 'nobody can change someone else''s profile');
select is((select level from public.users where id = :A), 2, 'users can change their own profile');
select is((select score from public.game_players where user_id = :B), 60, 'a member can pay another member (score update)');
select is((select count(*)::int from public.game_assets where owner_id = :B), 1, 'nobody can remove someone else''s content');

-- Otto: signed in, not in lobby L --------------------------------------------------
set local role authenticated;
select set_config('request.jwt.claims', json_build_object('sub', :O, 'role', 'authenticated')::text, true);
select is((select count(*)::int from public.game_players where lobby_id = :L), 0, 'outsiders don''t see the players of a match');
select is((select count(*)::int from public.game_assets), 0, 'outsiders don''t see the content of a match');
select throws_ok(
  format('insert into public.game_players (lobby_id, lobby_created_at, game_id, user_id, score, cell_position, round, winner) values (%L, %L, %L, %L, 60, 8, 1, false)', :L, :T, :GM, :O),
  '42501', null, 'outsiders cannot join a match without joining its lobby');
select throws_ok(
  format('insert into public.lobby_members (lobby_id, lobby_created_at, user_id) values (%L, %L, %L)', :L, :T, :A),
  '42501', null, 'nobody can add someone else to a lobby');
update public.lobbies set status = 'finished' where id = :L;
update public.game_players set score = 0 where lobby_id = :L;
reset role;
select is((select status from public.lobbies where id = :L), 'in_progress', 'outsiders cannot change a lobby');
select is((select score from public.game_players where user_id = :A), 50, 'outsiders cannot change scores');

-- Bob: leaves lobby L after the match ----------------------------------------------
update public.lobbies set status = 'finished' where id = :L;
set local role authenticated;
select set_config('request.jwt.claims', json_build_object('sub', :B, 'role', 'authenticated')::text, true);
delete from public.game_assets where owner_id = :B;
delete from public.lobby_members where lobby_id = :L and user_id = :B;
select is((select count(*)::int from public.game_assets), 0, 'owners can remove their content');
select is((select count(*)::int from public.lobby_members where lobby_id = :L), 2, 'after leaving you still see who is in the lobby');
select is((select count(*)::int from public.v_games_history where user_id = :B), 1, 'a finished match stays in your history after leaving');
select is((select count(*)::int from public.game_players where user_id = :A), 0, 'after leaving you no longer see the other players');
reset role;
select is((select count(*)::int from public.lobby_members where lobby_id = :L), 2, 'leaving removes only your own membership');

-- Guesty: last member of lobby L3, which Alice hosts ------------------------------
set local role authenticated;
select set_config('request.jwt.claims', json_build_object('sub', :G, 'role', 'authenticated')::text, true);
delete from public.lobby_members where lobby_id = :L3 and user_id = :G;
reset role;
select is((select count(*)::int from public.lobbies where id = :L3), 0, 'the last one leaving deletes the empty lobby, even if not its host');

-- Scheduled cleanup still works (runs as postgres) ---------------------------------
update public.users set created_at = now() - interval '6 hours' where id = :G;
select lives_ok($$select public.delete_expired_guests('5 hours')$$, 'the guest cleanup runs');
select is((select count(*)::int from auth.users where id = :G), 0, 'expired guests are deleted with their account');

select * from finish();
rollback;
