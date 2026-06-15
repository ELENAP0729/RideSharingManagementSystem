-- Table: app.refresh_token

-- DROP TABLE IF EXISTS app.refresh_token;

CREATE TABLE IF NOT EXISTS app.refresh_token
(
    id uuid NOT NULL,
    token_id character varying(36) COLLATE pg_catalog."default" NOT NULL,
    email character varying(255) COLLATE pg_catalog."default" NOT NULL,
    CONSTRAINT refresh_token_pkey PRIMARY KEY (id)
)

TABLESPACE pg_default;

ALTER TABLE IF EXISTS app.refresh_token
    OWNER to rideshare_owner;

CREATE TABLE IF NOT EXISTS app.rides
(
    id bigint NOT NULL DEFAULT nextval('app.rides_id_seq'::regclass),
    rider_email character varying(255) COLLATE pg_catalog."default" NOT NULL,
    driver_email character varying(255) COLLATE pg_catalog."default",
    pickup_location character(4) COLLATE pg_catalog."default" NOT NULL,
    dropoff_location character(4) COLLATE pg_catalog."default" NOT NULL,
    fare numeric(10,2),
    ride_status integer NOT NULL,
    requested_date date NOT NULL DEFAULT CURRENT_DATE,
    requested_time time without time zone NOT NULL DEFAULT CURRENT_TIME,
    day_of_week character varying(20) COLLATE pg_catalog."default" NOT NULL,
    CONSTRAINT rides_pkey PRIMARY KEY (id)
)

TABLESPACE pg_default;

ALTER TABLE IF EXISTS app.rides
    OWNER to rideshare_owner;

-- Table: app.schedule

-- DROP TABLE IF EXISTS app.schedule;

CREATE TABLE IF NOT EXISTS app.schedule
(
    id integer NOT NULL DEFAULT nextval('app.schedule_id_seq'::regclass),
    user_id integer NOT NULL,
    start_time time without time zone NOT NULL,
    end_time time without time zone NOT NULL,
    weekday character varying(20) COLLATE pg_catalog."default" NOT NULL,
    CONSTRAINT schedule_pkey PRIMARY KEY (id),
    CONSTRAINT schedule_user_id_fkey FOREIGN KEY (user_id)
        REFERENCES app.users (id) MATCH SIMPLE
        ON UPDATE NO ACTION
        ON DELETE NO ACTION,
    CONSTRAINT schedule_weekday_check CHECK (weekday::text = ANY (ARRAY['MONDAY'::character varying, 'TUESDAY'::character varying, 'WEDNESDAY'::character varying, 'THURSDAY'::character varying, 'FRIDAY'::character varying, 'SATURDAY'::character varying, 'SUNDAY'::character varying]::text[]))
)

TABLESPACE pg_default;

ALTER TABLE IF EXISTS app.schedule
    OWNER to rideshare_owner;

-- Table: app.users

-- DROP TABLE IF EXISTS app.users;

CREATE TABLE IF NOT EXISTS app.users
(
    id integer NOT NULL DEFAULT nextval('app.users_id_seq'::regclass),
    first_name character varying(255) COLLATE pg_catalog."default" NOT NULL,
    last_name character varying(255) COLLATE pg_catalog."default" NOT NULL,
    email character varying(255) COLLATE pg_catalog."default" NOT NULL,
    password character varying(255) COLLATE pg_catalog."default" NOT NULL,
    role_type character varying(20) COLLATE pg_catalog."default" NOT NULL,
    CONSTRAINT users_pkey PRIMARY KEY (id),
    CONSTRAINT users_email_key UNIQUE (email),
    CONSTRAINT users_role_type_check CHECK (role_type::text = ANY (ARRAY['rider'::character varying, 'driver'::character varying]::text[]))
)

TABLESPACE pg_default;

ALTER TABLE IF EXISTS app.users
    OWNER to rideshare_owner;

-- Table: app.wallet

-- DROP TABLE IF EXISTS app.wallet;

CREATE TABLE IF NOT EXISTS app.wallet
(
    wallet_id integer NOT NULL DEFAULT nextval('app.wallet_wallet_id_seq'::regclass),
    user_email character varying(255) COLLATE pg_catalog."default" NOT NULL,
    balance numeric(12,2) NOT NULL DEFAULT 0.00,
    CONSTRAINT wallet_pkey PRIMARY KEY (wallet_id),
    CONSTRAINT wallet_user_email_key UNIQUE (user_email)
)

TABLESPACE pg_default;

ALTER TABLE IF EXISTS app.wallet
    OWNER to rideshare_owner;

