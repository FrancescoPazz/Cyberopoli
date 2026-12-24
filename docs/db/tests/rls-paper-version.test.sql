-- Tests (pgTAP) of what 2026-12-11-rls-paper-version.sql does differently from 2026-12-04-rls-2-policies.sql, which
-- rls.test.sql covers. Run against a local stack with the production schema and that script:  supabase test db
begin;
select plan(27);

\set A '''aaaaaaaa-0000-0000-0000-000000000001'''
\set N '''bbbbbbbb-0000-0000-0000-000000000002'''
\set G '''99999999-0000-0000-0000-000000000003'''
\set X '''00000000-0000-0000-0000-0000000000f0'''
\set L '''11111111-0000-0000-0000-000000000001'''
\set GM '''44444444-0000-0000-0000-000000000004'''
\set T '''2026-12-11 10:00:00'''

-- Alice is registered and hosts a match. Nina has just signed up from the app on main. Guesty is a guest, outside it.
insert into auth.users (id, aud, role, email, email_confirmed_at, confirmation_sent_at, raw_app_meta_data, raw_user_meta_data, is_anonymous, created_at, updated_at)
values
  (:A, 'authenticated', 'authenticated', 'alice@test.it', now(), null, '{"provider":"email"}', '{"username":"alice"}', false, now(), now()),
  (:N, 'authenticated', 'authenticated', 'nina@test.it', null, now(), '{"provider":"email"}', '{}', false, now(), now()),
  (:G, 'authenticated', 'authenticated', null, null, null, '{}', '{}', true, now(), now());
insert into public.users (id, username, is_guest) values (:G, 'guesty', true);
insert into public.lobbies (id, host_id, status, created_at) values (:L, :A, 'in_progress', :T);
insert into public.lobby_members (lobby_id, lobby_created_at, user_id) values (:L, :T, :A);
insert into public.games (lobby_id, lobby_created_at, id, turn) values (:L, :T, :GM, :A::text);
insert into public.game_players (lobby_id, lobby_created_at, game_id, user_id, score, cell_position, round, winner)
values (:L, :T, :GM, :A, 50, 8, 1, false);
insert into public.game_events (lobby_id, lobby_created_at, game_id, sender_user_id, event_type) values (:L, :T, :GM, :A, 'VPN');
insert into public.game_assets (lobby_id, lobby_created_at, game_id, cell_id, owner_id, placed_at_round, expires_at_round)
values (:L, :T, :GM, 9, :A, 1, 2);

select is(
  (select array_agg(c.relname::text) from pg_class c where c.relnamespace = 'public'::regnamespace and c.relkind = 'r' and not c.relrowsecurity),
  null, 'every table has row level security');

-- Without a session: what main does to sign up ------------------------------------
set local role anon;
select set_config('request.jwt.claims', '{"role":"anon"}', true);
select is((select count(*)::int from public.users where username ilike 'ALICE'), 1, 'main sees that a username is taken');
select is((select count(*)::int from public.users where email ilike 'alice@test.it'), 0, 'no email can be read');
select lives_ok(
  format($$insert into public.users (id, username, email) values (%L, 'nina', 'nina@test.it')
           on conflict (id) do update set username = excluded.username, email = excluded.email$$, :N),
  'main saves the profile of a new account');
select lives_ok(
  format($$insert into public.users (id, username, email) values (%L, 'nina2', 'nina@test.it')
           on conflict (id) do update set username = excluded.username, email = excluded.email$$, :N),
  'and saves it again if the sign-up is repeated');
select is((select username from public.users where id = :N), 'nina2', 'with the last username');
select ok((select email is null from public.users where id = :N), 'the email stays out of the profile');

-- Without a session: what nobody should do -----------------------------------------
select throws_ok(format($$insert into public.users (id, username) values (%L, 'ghost')$$, :X), '42501', null, 'no profile without an account');
select throws_ok(
  format($$insert into public.users (id, username, email) values (%L, 'ghost', 'ALICE@test.it')$$, :X),
  'P0001', 'Already registered email', 'nor one with the email of someone else');
update public.users set username = 'hacked', total_score = 9999 where id = :A;
select throws_ok($$delete from public.users$$, '42501', null, 'no profile can be deleted');
select throws_ok('select * from public.lobbies', '42501', null, 'lobbies need a session');
select throws_ok('select * from public.game_players', '42501', null, 'and so do matches');
reset role;
select is((select username from public.users where id = :A), 'alice', 'nor changed, once the account is confirmed');

update auth.users set created_at = now() - interval '11 minutes', confirmation_sent_at = now() - interval '11 minutes' where id = :N;
set local role anon;
update public.users set username = 'hacked' where id = :N;
reset role;
select is((select username from public.users where id = :N), 'nina2', 'nor some minutes after the sign-up');

-- A guest, who is nobody in the match: what the alert was about -------------------
set local role authenticated;
select set_config('request.jwt.claims', json_build_object('sub', :G, 'role', 'authenticated')::text, true);
select is((select count(*)::int from public.game_players), 0, 'guests don''t see the players of someone else''s match');
select is((select count(*)::int from public.game_events), 0, 'nor its events');
select is((select count(*)::int from public.game_assets), 0, 'nor its content');
select is((select count(*)::int from public.lobby_members), 1, 'but they see who is in its lobby');
delete from public.lobbies;
delete from public.games;
delete from public.game_players;
delete from public.lobby_members;
update public.lobbies set status = 'finished', host_id = :G;
update public.users set username = 'hacked' where id = :A;
insert into public.users (id, username, is_guest) values (:G, 'guesty', true)
  on conflict (id) do update set avatar_url = 'avatar_male_2';
select is((select avatar_url from public.users where id = :G), 'avatar_male_2', 'guests change their own profile');
select lives_ok(format($$update public.users set email = 'guesty@test.it' where id = %L$$, :G), 'even with an email');
reset role;
select is((select count(*)::int from public.lobbies where id = :L and status = 'in_progress' and host_id = :A), 1, 'they can''t touch its lobby');
select is((select count(*)::int from public.games where id = :GM), 1, 'nor the match');
select is((select count(*)::int from public.game_players where user_id = :A), 1, 'nor its players');
select is((select count(*)::int from public.lobby_members where user_id = :A), 1, 'nor its members');
select is((select username from public.users where id = :A), 'alice', 'nor someone else''s profile');
select ok((select email is null from public.users where id = :G), 'and the email is not kept');

-- Members that come and go as in main: the last one leaving deletes the lobby ------
set local role authenticated;
select set_config('request.jwt.claims', json_build_object('sub', :A, 'role', 'authenticated')::text, true);
delete from public.lobby_members where lobby_id = :L and user_id = :A;
reset role;
select is((select count(*)::int from public.lobbies where id = :L), 0, 'the lobby goes away with its last member');

select * from finish();
rollback;
