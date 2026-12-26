-- *********************************************
-- * Cyberopoli Database DDL (PostgreSQL 15, Supabase)
-- *********************************************
--
-- The whole database of the app as it is in production (checked on 2026-12-25): tables, view, functions,
-- triggers, row level security, permissions, realtime and scheduled jobs. The scripts in docs/db/ are the
-- steps that led here: they don't have to be run again on a database created with this file.
--
-- To create the backend on a new, empty Supabase project:
--   supabase db query --remote=<project ref> -f docs/Cyberopoli.ddl
-- It drops nothing: on a database that already has these tables it fails and changes nothing.
--
-- Left out, because nothing uses them: the type lobby_status and the functions cleanup_old_guests,
-- get_games_history and update_timestamp_column, which are still in production.

BEGIN;

CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE EXTENSION IF NOT EXISTS pg_cron;

-- Tables -------------------------------------------------------------------------

-- Players, registered or guests. The email is kept only in auth.users, where the other players can't read it.
CREATE TABLE public.users (
    id            UUID        NOT NULL DEFAULT auth.uid(),
    name          TEXT,
    surname       TEXT,
    username      TEXT        NOT NULL,
    is_guest      BOOLEAN     NOT NULL DEFAULT FALSE,
    avatar_url    TEXT                 DEFAULT 'avatar_male_1',
    level         INTEGER     NOT NULL DEFAULT 1,
    total_score   INTEGER     NOT NULL DEFAULT 0,
    total_games   INTEGER     NOT NULL DEFAULT 0,
    total_wins    INTEGER     NOT NULL DEFAULT 0,
    created_at    TIMESTAMP   NOT NULL DEFAULT NOW(),
    CONSTRAINT users_pkey PRIMARY KEY (id),
    CONSTRAINT users_username_key UNIQUE (username)
);

-- Lobbies. The id comes from the six-character code, so the same code can come back on another day:
-- a lobby is its id and the time it was created, and every table below carries both.
CREATE TABLE public.lobbies (
    id            UUID        NOT NULL DEFAULT uuid_generate_v4(),
    host_id       UUID        NOT NULL,
    status        TEXT        NOT NULL, -- waiting, in_progress or finished
    created_at    TIMESTAMP   NOT NULL DEFAULT NOW(),
    CONSTRAINT lobbies_pkey PRIMARY KEY (id, created_at),
    CONSTRAINT lobbies_host_id_fkey FOREIGN KEY (host_id) REFERENCES public.users (id) ON DELETE CASCADE
);

-- Who is in a lobby. in_app and last_seen tell who left the app: after a minute they are taken out.
CREATE TABLE public.lobby_members (
    lobby_id          UUID         NOT NULL,
    user_id           UUID         NOT NULL,
    ready             BOOLEAN               DEFAULT FALSE,
    joined_at         TIMESTAMP    NOT NULL DEFAULT NOW(),
    last_seen         TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    in_app            BOOLEAN      NOT NULL DEFAULT TRUE,
    lobby_created_at  TIMESTAMP    NOT NULL,
    CONSTRAINT lobby_members_pkey PRIMARY KEY (lobby_id, user_id, lobby_created_at),
    CONSTRAINT lobby_members_lobby_fkey FOREIGN KEY (lobby_id, lobby_created_at)
        REFERENCES public.lobbies (id, created_at) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT lobby_members_user_id_fkey FOREIGN KEY (user_id) REFERENCES public.users (id) ON DELETE CASCADE
);

-- Matches. turn is the id of the player whose turn it is.
CREATE TABLE public.games (
    lobby_id          UUID        NOT NULL,
    id                UUID        NOT NULL DEFAULT uuid_generate_v4(),
    turn              TEXT        NOT NULL,
    lobby_created_at  TIMESTAMP   NOT NULL,
    CONSTRAINT games_pkey PRIMARY KEY (lobby_id, id, lobby_created_at),
    CONSTRAINT games_lobby_fkey FOREIGN KEY (lobby_id, lobby_created_at)
        REFERENCES public.lobbies (id, created_at) ON UPDATE CASCADE ON DELETE CASCADE
);

-- The players of a match. winner stays empty until the match ends.
CREATE TABLE public.game_players (
    lobby_id          UUID        NOT NULL,
    game_id           UUID        NOT NULL,
    user_id           UUID        NOT NULL,
    score             INTEGER     NOT NULL DEFAULT 50,
    cell_position     SMALLINT             DEFAULT 0,
    round             SMALLINT             DEFAULT 1,
    winner            BOOLEAN,
    lobby_created_at  TIMESTAMP   NOT NULL,
    CONSTRAINT game_players_pkey PRIMARY KEY (lobby_id, game_id, user_id, lobby_created_at),
    CONSTRAINT game_players_lobby_fkey FOREIGN KEY (lobby_id, lobby_created_at)
        REFERENCES public.lobbies (id, created_at) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_gp_users FOREIGN KEY (user_id) REFERENCES public.users (id) ON DELETE CASCADE
);

-- What a cell did during a match: a block sent to another player, or the VPN taken for oneself.
CREATE TABLE public.game_events (
    lobby_id           UUID        NOT NULL,
    game_id            UUID        NOT NULL,
    sender_user_id     UUID        NOT NULL,
    recipient_user_id  UUID,
    event_type         TEXT        NOT NULL,
    value              INTEGER,
    created_at         TIMESTAMP   NOT NULL DEFAULT NOW(),
    lobby_created_at   TIMESTAMP   NOT NULL,
    CONSTRAINT game_events_pkey
        PRIMARY KEY (lobby_id, game_id, sender_user_id, event_type, created_at, lobby_created_at),
    CONSTRAINT game_events_lobby_fkey FOREIGN KEY (lobby_id, lobby_created_at)
        REFERENCES public.lobbies (id, created_at) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT game_events_sender_user_id_fkey FOREIGN KEY (sender_user_id)
        REFERENCES public.users (id) ON DELETE CASCADE
);

-- Content published on a social cell, from one round to another.
CREATE TABLE public.game_assets (
    lobby_id          UUID        NOT NULL,
    game_id           UUID        NOT NULL,
    cell_id           INTEGER     NOT NULL,
    owner_id          UUID        NOT NULL,
    placed_at_round   SMALLINT    NOT NULL,
    expires_at_round  SMALLINT    NOT NULL,
    lobby_created_at  TIMESTAMP   NOT NULL,
    CONSTRAINT game_assets_pkey PRIMARY KEY (lobby_id, game_id, cell_id, lobby_created_at),
    CONSTRAINT game_assets_lobby_fkey FOREIGN KEY (lobby_id, lobby_created_at)
        REFERENCES public.lobbies (id, created_at) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT game_assets_owner_id_fkey FOREIGN KEY (owner_id) REFERENCES public.users (id) ON DELETE CASCADE
);

-- The match history of the Home. security_invoker: each player reads it with their own permissions.
CREATE VIEW public.v_games_history WITH (security_invoker = on) AS
SELECT l.id         AS lobby_id,
       l.created_at AS lobby_created_at,
       g.id         AS game_id,
       gp.user_id,
       gp.score,
       gp.winner
  FROM public.lobbies l
  JOIN public.games g
    ON l.id = g.lobby_id AND l.created_at = g.lobby_created_at
  JOIN public.game_players gp
    ON g.lobby_id = gp.lobby_id AND g.id = gp.game_id AND g.lobby_created_at = gp.lobby_created_at
 WHERE l.status = 'finished'
 ORDER BY l.created_at DESC, g.id DESC;

-- Functions ----------------------------------------------------------------------

-- The checks of the sign-up and guest forms, which run before there is a session.
CREATE FUNCTION public.is_username_taken(p_username text) RETURNS boolean
LANGUAGE sql STABLE SECURITY DEFINER SET search_path TO '' AS $function$
  select exists (select 1 from public.users u where lower(u.username) = lower(trim(p_username)));
$function$;

CREATE FUNCTION public.is_email_taken(p_email text) RETURNS boolean
LANGUAGE sql STABLE SECURITY DEFINER SET search_path TO '' AS $function$
  select exists (select 1 from auth.users u where lower(u.email) = lower(trim(p_email)));
$function$;

-- Used by the policies: is the signed-in user in this lobby?
CREATE FUNCTION public.is_lobby_member(p_lobby_id uuid, p_lobby_created_at timestamp) RETURNS boolean
LANGUAGE sql STABLE SECURITY DEFINER SET search_path TO '' AS $function$
  select exists (
    select 1 from public.lobby_members m
     where m.lobby_id = p_lobby_id
       and m.lobby_created_at = p_lobby_created_at
       and m.user_id = (select auth.uid())
  );
$function$;

-- Email sign-ups have no session until the address is confirmed: the database creates their profile.
CREATE FUNCTION public.create_profile_for_email_sign_up() RETURNS trigger
LANGUAGE plpgsql SECURITY DEFINER SET search_path TO '' AS $function$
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
$function$;

CREATE FUNCTION public.update_last_seen_trigger() RETURNS trigger
LANGUAGE plpgsql SET search_path TO 'public' AS $function$
BEGIN
  NEW.last_seen := NOW();
  RETURN NEW;
END;
$function$;

-- When the last one leaves, the match and the lobby go too.
CREATE FUNCTION public.remove_empty_game() RETURNS trigger
LANGUAGE plpgsql SECURITY DEFINER SET search_path TO 'public' AS $function$
BEGIN
  IF NOT EXISTS (
    SELECT 1
    FROM public.game_players
    WHERE lobby_id = OLD.lobby_id
      AND game_id  = OLD.game_id
  ) THEN
    DELETE FROM public.games
    WHERE lobby_id = OLD.lobby_id
      AND id       = OLD.game_id;
  END IF;

  RETURN NULL;
END;
$function$;

CREATE FUNCTION public.remove_empty_lobby() RETURNS trigger
LANGUAGE plpgsql SECURITY DEFINER SET search_path TO 'public' AS $function$
BEGIN
  IF NOT EXISTS (
    SELECT 1
    FROM public.lobby_members
    WHERE lobby_id = OLD.lobby_id
      AND lobby_created_at = OLD.lobby_created_at
  ) THEN
    DELETE FROM public.lobbies
    WHERE id = OLD.lobby_id
      AND created_at = OLD.lobby_created_at
      AND status <> 'finished';
  END IF;

  RETURN NULL;
END;
$function$;

-- Scheduled: takes out who has left the app for more than a minute.
CREATE FUNCTION public.purge_stale_lobby_members() RETURNS void
LANGUAGE plpgsql SET search_path TO 'public' AS $function$
BEGIN
  -- 1) from the match, unless it is finished: its results stay
  DELETE FROM public.game_players gp
  USING public.lobby_members lm, public.lobbies l
  WHERE gp.lobby_id = lm.lobby_id
    AND gp.lobby_created_at = lm.lobby_created_at
    AND gp.user_id  = lm.user_id
    AND l.id = gp.lobby_id
    AND l.created_at = gp.lobby_created_at
    AND l.status <> 'finished'
    AND lm.in_app = FALSE
    AND lm.last_seen < NOW() - INTERVAL '60 seconds';

  -- 2) then from the lobby
  DELETE FROM public.lobby_members
  WHERE in_app = FALSE
    AND last_seen < NOW() - INTERVAL '60 seconds';
END;
$function$;

-- Scheduled: deletes old guests with everything they did.
CREATE FUNCTION public.delete_expired_guests(interval_text text) RETURNS void
LANGUAGE plpgsql SECURITY DEFINER SET search_path TO '' AS $function$
declare
  cutoff timestamptz := now() - interval_text::interval;
begin
  -- Finished matches they hosted go to another player, or they would be deleted with their host
  update public.lobbies l
     set host_id = heir.user_id
    from (
      select distinct on (f.id, f.created_at) f.id, f.created_at, gp.user_id
        from public.lobbies f
        join public.users host on host.id = f.host_id and host.is_guest and host.created_at <= cutoff
        join public.game_players gp on gp.lobby_id = f.id and gp.lobby_created_at = f.created_at
        join public.users pu on pu.id = gp.user_id and not (pu.is_guest and pu.created_at <= cutoff)
       where f.status = 'finished'
       order by f.id, f.created_at, pu.is_guest
    ) heir
   where l.id = heir.id and l.created_at = heir.created_at;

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
$function$;

-- Triggers -----------------------------------------------------------------------

CREATE TRIGGER create_profile_after_email_sign_up AFTER INSERT ON auth.users
    FOR EACH ROW EXECUTE FUNCTION public.create_profile_for_email_sign_up();

CREATE TRIGGER trg_update_last_seen BEFORE UPDATE OF in_app ON public.lobby_members
    FOR EACH ROW WHEN (OLD.in_app IS DISTINCT FROM NEW.in_app)
    EXECUTE FUNCTION public.update_last_seen_trigger();

CREATE TRIGGER trg_remove_empty_lobby AFTER DELETE ON public.lobby_members
    FOR EACH ROW EXECUTE FUNCTION public.remove_empty_lobby();

CREATE TRIGGER trg_remove_empty_game AFTER DELETE ON public.game_players
    FOR EACH ROW EXECUTE FUNCTION public.remove_empty_game();

-- Row level security ---------------------------------------------------------------
-- Every signed-in user, guests included, sees profiles, lobbies, members and matches; what happens inside a
-- match belongs to the members of its lobby. Each user writes only their own rows. The one exception is
-- game_players: landing on someone's content pays its owner from the payer's phone.

ALTER TABLE public.users         ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.lobbies       ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.lobby_members ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.games         ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.game_players  ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.game_events   ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.game_assets   ENABLE ROW LEVEL SECURITY;

CREATE POLICY "users: signed-in users read profiles" ON public.users
    FOR SELECT TO authenticated USING (true);
CREATE POLICY "users: create own profile" ON public.users
    FOR INSERT TO authenticated WITH CHECK (id = (SELECT auth.uid()));
CREATE POLICY "users: update own profile" ON public.users
    FOR UPDATE TO authenticated USING (id = (SELECT auth.uid())) WITH CHECK (id = (SELECT auth.uid()));

CREATE POLICY "lobbies: signed-in users read lobbies" ON public.lobbies
    FOR SELECT TO authenticated USING (true);
CREATE POLICY "lobbies: create as host" ON public.lobbies
    FOR INSERT TO authenticated WITH CHECK (host_id = (SELECT auth.uid()));
CREATE POLICY "lobbies: members update" ON public.lobbies
    FOR UPDATE TO authenticated
    USING (public.is_lobby_member(id, created_at)) WITH CHECK (public.is_lobby_member(id, created_at));
CREATE POLICY "lobbies: host deletes" ON public.lobbies
    FOR DELETE TO authenticated USING (host_id = (SELECT auth.uid()) AND status <> 'finished');

CREATE POLICY "lobby_members: signed-in users read members" ON public.lobby_members
    FOR SELECT TO authenticated USING (true);
CREATE POLICY "lobby_members: join as yourself" ON public.lobby_members
    FOR INSERT TO authenticated WITH CHECK (user_id = (SELECT auth.uid()));
CREATE POLICY "lobby_members: update own membership" ON public.lobby_members
    FOR UPDATE TO authenticated USING (user_id = (SELECT auth.uid())) WITH CHECK (user_id = (SELECT auth.uid()));
CREATE POLICY "lobby_members: leave" ON public.lobby_members
    FOR DELETE TO authenticated USING (user_id = (SELECT auth.uid()));

CREATE POLICY "games: signed-in users read games" ON public.games
    FOR SELECT TO authenticated USING (true);
CREATE POLICY "games: members create" ON public.games
    FOR INSERT TO authenticated WITH CHECK (public.is_lobby_member(lobby_id, lobby_created_at));
CREATE POLICY "games: members update" ON public.games
    FOR UPDATE TO authenticated
    USING (public.is_lobby_member(lobby_id, lobby_created_at))
    WITH CHECK (public.is_lobby_member(lobby_id, lobby_created_at));

CREATE POLICY "game_players: own results and lobby members" ON public.game_players
    FOR SELECT TO authenticated
    USING (user_id = (SELECT auth.uid()) OR public.is_lobby_member(lobby_id, lobby_created_at));
CREATE POLICY "game_players: join as yourself" ON public.game_players
    FOR INSERT TO authenticated
    WITH CHECK (user_id = (SELECT auth.uid()) AND public.is_lobby_member(lobby_id, lobby_created_at));
CREATE POLICY "game_players: members update" ON public.game_players
    FOR UPDATE TO authenticated
    USING (public.is_lobby_member(lobby_id, lobby_created_at))
    WITH CHECK (public.is_lobby_member(lobby_id, lobby_created_at));
CREATE POLICY "game_players: leave" ON public.game_players
    FOR DELETE TO authenticated USING (user_id = (SELECT auth.uid()) AND NOT EXISTS (
        SELECT 1 FROM public.lobbies l
         WHERE l.id = game_players.lobby_id AND l.created_at = game_players.lobby_created_at AND l.status = 'finished'));

CREATE POLICY "game_events: members read" ON public.game_events
    FOR SELECT TO authenticated USING (public.is_lobby_member(lobby_id, lobby_created_at));
CREATE POLICY "game_events: send as yourself" ON public.game_events
    FOR INSERT TO authenticated
    WITH CHECK (sender_user_id = (SELECT auth.uid()) AND public.is_lobby_member(lobby_id, lobby_created_at));
CREATE POLICY "game_events: remove own" ON public.game_events
    FOR DELETE TO authenticated USING (sender_user_id = (SELECT auth.uid()));

CREATE POLICY "game_assets: members read" ON public.game_assets
    FOR SELECT TO authenticated USING (public.is_lobby_member(lobby_id, lobby_created_at));
CREATE POLICY "game_assets: publish as yourself" ON public.game_assets
    FOR INSERT TO authenticated
    WITH CHECK (owner_id = (SELECT auth.uid()) AND public.is_lobby_member(lobby_id, lobby_created_at));
CREATE POLICY "game_assets: update own" ON public.game_assets
    FOR UPDATE TO authenticated USING (owner_id = (SELECT auth.uid())) WITH CHECK (owner_id = (SELECT auth.uid()));
CREATE POLICY "game_assets: remove own" ON public.game_assets
    FOR DELETE TO authenticated USING (owner_id = (SELECT auth.uid()));

-- Permissions --------------------------------------------------------------------
-- Without a session (anon) only the two checks of the sign-up forms can be called. Supabase opens every new
-- table and function to anon by default: that stops here too.

GRANT ALL ON ALL TABLES IN SCHEMA public TO authenticated, service_role;
REVOKE ALL ON ALL TABLES IN SCHEMA public FROM anon;
REVOKE DELETE, TRUNCATE ON public.users FROM authenticated;

REVOKE EXECUTE ON FUNCTION
    public.create_profile_for_email_sign_up(),
    public.remove_empty_game(),
    public.remove_empty_lobby(),
    public.purge_stale_lobby_members(),
    public.delete_expired_guests(text)
    FROM PUBLIC, anon, authenticated;
REVOKE EXECUTE ON FUNCTION
    public.is_username_taken(text),
    public.is_email_taken(text),
    public.is_lobby_member(uuid, timestamp)
    FROM PUBLIC, anon;
GRANT EXECUTE ON FUNCTION public.is_username_taken(text), public.is_email_taken(text) TO anon, authenticated;
GRANT EXECUTE ON FUNCTION public.is_lobby_member(uuid, timestamp) TO authenticated;

ALTER DEFAULT PRIVILEGES IN SCHEMA public REVOKE ALL ON TABLES FROM anon;
ALTER DEFAULT PRIVILEGES IN SCHEMA public REVOKE ALL ON FUNCTIONS FROM anon;

-- Realtime -----------------------------------------------------------------------
-- The changes the phones of a lobby listen to.

ALTER PUBLICATION supabase_realtime ADD TABLE
    public.lobbies, public.lobby_members, public.games, public.game_players, public.game_events, public.game_assets;

-- Scheduled jobs -----------------------------------------------------------------

SELECT cron.schedule('purge_stale_lobby_members', '*/1 * * * *', 'SELECT public.purge_stale_lobby_members();');
SELECT cron.schedule('cleanup_guests_every_10min', '*/10 * * * *',
    $job$ select delete_expired_guests('5 hours'); $job$);
-- Matches cut short would stay in progress for good, and their code could not be used again.
SELECT cron.schedule('delete_abandoned_lobbies', '5 * * * *',
    $job$delete from public.lobbies where status <> 'finished' and created_at < now() - interval '5 hours'$job$);
-- pg_cron never cleans its own log, which once filled the database.
SELECT cron.schedule('trim_cron_history', '0 3 * * *',
    $job$delete from cron.job_run_details where end_time < now() - interval '7 days'$job$);

COMMIT;
