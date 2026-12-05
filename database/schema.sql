--
-- PostgreSQL database dump
--

\restrict 7cp9nPOLtoruCwSsndT87oqHpHh9dQu5iKCSrw8kBHSxNhgfNC9NfylCoQBkCWk

-- Dumped from database version 18.4
-- Dumped by pg_dump version 18.4

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET transaction_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

--
-- Name: pgcrypto; Type: EXTENSION; Schema: -; Owner: -
--

CREATE EXTENSION IF NOT EXISTS pgcrypto WITH SCHEMA public;


--
-- Name: EXTENSION pgcrypto; Type: COMMENT; Schema: -; Owner: -
--

COMMENT ON EXTENSION pgcrypto IS 'cryptographic functions';


SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- Name: ai_personalities; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.ai_personalities (
    id integer NOT NULL,
    key character varying(30) NOT NULL,
    name character varying(50) NOT NULL,
    description text,
    prompt text NOT NULL,
    is_default boolean DEFAULT false,
    created_at timestamp with time zone DEFAULT now()
);


--
-- Name: ai_personalities_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.ai_personalities_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: ai_personalities_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.ai_personalities_id_seq OWNED BY public.ai_personalities.id;


--
-- Name: bank_accounts; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.bank_accounts (
    id bigint NOT NULL,
    user_id bigint NOT NULL,
    account_uuid uuid DEFAULT gen_random_uuid() NOT NULL,
    account_name character varying(120) DEFAULT 'Cuenta principal'::character varying NOT NULL,
    account_type character varying(20) DEFAULT 'checking'::character varying NOT NULL,
    bank_name character varying(120) DEFAULT 'Banco Demo'::character varying NOT NULL,
    currency character(3) DEFAULT 'MXN'::bpchar NOT NULL,
    opening_balance numeric(12,2) DEFAULT 0 NOT NULL,
    current_balance numeric(12,2) DEFAULT 0 NOT NULL,
    available_balance numeric(12,2) DEFAULT 0 NOT NULL,
    opened_at date DEFAULT CURRENT_DATE NOT NULL,
    last_synced_at timestamp with time zone,
    status character varying(20) DEFAULT 'active'::character varying NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    account_number character varying(20),
    clabe character varying(18),
    ledger_balance numeric(12,2) DEFAULT 0,
    institution_code character varying(20)
);


--
-- Name: bank_accounts_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.bank_accounts_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: bank_accounts_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.bank_accounts_id_seq OWNED BY public.bank_accounts.id;


--
-- Name: bank_transactions; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.bank_transactions (
    id bigint NOT NULL,
    bank_account_id bigint NOT NULL,
    transaction_uuid uuid DEFAULT gen_random_uuid() NOT NULL,
    transaction_date date NOT NULL,
    amount numeric(12,2) NOT NULL,
    direction character varying(10) NOT NULL,
    description character varying(255) NOT NULL,
    merchant_name character varying(255),
    category character varying(80) NOT NULL,
    status character varying(20) DEFAULT 'posted'::character varying NOT NULL,
    source character varying(20) DEFAULT 'seeded'::character varying NOT NULL,
    balance_after numeric(12,2),
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    CONSTRAINT bank_transactions_direction_check CHECK (((direction)::text = ANY ((ARRAY['credit'::character varying, 'debit'::character varying])::text[])))
);


--
-- Name: bank_transactions_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.bank_transactions_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: bank_transactions_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.bank_transactions_id_seq OWNED BY public.bank_transactions.id;


--
-- Name: cash_transactions; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.cash_transactions (
    id bigint NOT NULL,
    user_id bigint NOT NULL,
    transaction_uuid uuid DEFAULT gen_random_uuid() NOT NULL,
    transaction_date date NOT NULL,
    amount numeric(12,2) NOT NULL,
    description character varying(255) NOT NULL,
    categoria character varying(50) DEFAULT 'otros'::character varying NOT NULL,
    tipo_movimiento character varying(10) NOT NULL,
    notas text,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    CONSTRAINT cash_transactions_tipo_movimiento_check CHECK (((tipo_movimiento)::text = ANY ((ARRAY['gasto'::character varying, 'ingreso'::character varying])::text[])))
);


--
-- Name: cash_transactions_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.cash_transactions_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: cash_transactions_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.cash_transactions_id_seq OWNED BY public.cash_transactions.id;


--
-- Name: credit_card_transactions; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.credit_card_transactions (
    id bigint NOT NULL,
    credit_card_id bigint NOT NULL,
    transaction_uuid uuid DEFAULT gen_random_uuid() NOT NULL,
    transaction_date date NOT NULL,
    amount numeric(12,2) NOT NULL,
    direction character varying(15) NOT NULL,
    description character varying(255) NOT NULL,
    merchant_name character varying(255),
    category character varying(80) NOT NULL,
    status character varying(20) DEFAULT 'posted'::character varying NOT NULL,
    source character varying(20) DEFAULT 'seeded'::character varying NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    CONSTRAINT credit_card_transactions_direction_check CHECK (((direction)::text = ANY ((ARRAY['charge'::character varying, 'payment'::character varying, 'refund'::character varying])::text[])))
);


--
-- Name: credit_card_transactions_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.credit_card_transactions_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: credit_card_transactions_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.credit_card_transactions_id_seq OWNED BY public.credit_card_transactions.id;


--
-- Name: credit_cards; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.credit_cards (
    id bigint NOT NULL,
    user_id bigint NOT NULL,
    card_uuid uuid DEFAULT gen_random_uuid() NOT NULL,
    card_name character varying(120) DEFAULT 'Tarjeta principal'::character varying NOT NULL,
    issuer character varying(120) DEFAULT 'Banco Demo'::character varying NOT NULL,
    currency character(3) DEFAULT 'MXN'::bpchar NOT NULL,
    credit_limit numeric(12,2) DEFAULT 0 NOT NULL,
    opening_balance numeric(12,2) DEFAULT 0 NOT NULL,
    current_balance numeric(12,2) DEFAULT 0 NOT NULL,
    statement_balance numeric(12,2) DEFAULT 0 NOT NULL,
    available_credit numeric(12,2) DEFAULT 0 NOT NULL,
    minimum_payment numeric(12,2) DEFAULT 0 NOT NULL,
    statement_close_date date NOT NULL,
    due_date date NOT NULL,
    apr numeric(5,4) DEFAULT 0.4500 NOT NULL,
    status character varying(20) DEFAULT 'active'::character varying NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL
);


--
-- Name: credit_cards_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.credit_cards_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: credit_cards_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.credit_cards_id_seq OWNED BY public.credit_cards.id;


--
-- Name: financial_profiles; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.financial_profiles (
    id bigint NOT NULL,
    user_id bigint NOT NULL,
    profile_type character varying(20) NOT NULL,
    seed text NOT NULL,
    monthly_income numeric(12,2) DEFAULT 0 NOT NULL,
    spending_style character varying(20) DEFAULT 'medium'::character varying NOT NULL,
    risk_level character varying(20) DEFAULT 'medium'::character varying NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    CONSTRAINT financial_profiles_profile_type_check CHECK (((profile_type)::text = ANY ((ARRAY['student'::character varying, 'godin'::character varying, 'saver'::character varying, 'spender'::character varying, 'freelancer'::character varying])::text[])))
);


--
-- Name: financial_profiles_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.financial_profiles_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: financial_profiles_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.financial_profiles_id_seq OWNED BY public.financial_profiles.id;


--
-- Name: memoria_ai; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.memoria_ai (
    id integer NOT NULL,
    session_id character varying(255) NOT NULL,
    message jsonb NOT NULL
);


--
-- Name: memoria_ai_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.memoria_ai_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: memoria_ai_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.memoria_ai_id_seq OWNED BY public.memoria_ai.id;


--
-- Name: reminders; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.reminders (
    id bigint NOT NULL,
    user_id bigint NOT NULL,
    reminder_uuid uuid DEFAULT gen_random_uuid() NOT NULL,
    title character varying(120) NOT NULL,
    description text,
    amount numeric(12,2),
    currency character(3) DEFAULT 'MXN'::bpchar NOT NULL,
    category character varying(50) DEFAULT 'otros'::character varying NOT NULL,
    frequency character varying(20) DEFAULT 'monthly'::character varying NOT NULL,
    reminder_date date NOT NULL,
    next_reminder_date date,
    is_active boolean DEFAULT true NOT NULL,
    is_paid boolean DEFAULT false NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL
);


--
-- Name: reminders_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.reminders_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: reminders_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.reminders_id_seq OWNED BY public.reminders.id;


--
-- Name: statement_bank_accounts; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.statement_bank_accounts (
    id bigint NOT NULL,
    user_id bigint NOT NULL,
    account_uuid uuid DEFAULT gen_random_uuid() NOT NULL,
    banco character varying(50) NOT NULL,
    titular character varying(200),
    account_number character varying(50),
    clabe character varying(18),
    currency character(3) DEFAULT 'MXN'::bpchar NOT NULL,
    periodo character varying(50),
    fecha_corte character varying(20),
    saldo_inicial numeric(12,2),
    saldo_final numeric(12,2),
    total_cargos numeric(12,2),
    total_abonos numeric(12,2),
    created_at timestamp with time zone DEFAULT now() NOT NULL
);


--
-- Name: statement_bank_accounts_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.statement_bank_accounts_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: statement_bank_accounts_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.statement_bank_accounts_id_seq OWNED BY public.statement_bank_accounts.id;


--
-- Name: statement_bank_transactions; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.statement_bank_transactions (
    id bigint NOT NULL,
    statement_account_id bigint NOT NULL,
    transaction_uuid uuid DEFAULT gen_random_uuid() NOT NULL,
    transaction_date date NOT NULL,
    amount numeric(12,2) NOT NULL,
    direction character varying(10) NOT NULL,
    description character varying(255) NOT NULL,
    referencia character varying(100),
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    CONSTRAINT statement_bank_transactions_direction_check CHECK (((direction)::text = ANY ((ARRAY['credit'::character varying, 'debit'::character varying])::text[])))
);


--
-- Name: statement_bank_transactions_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.statement_bank_transactions_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: statement_bank_transactions_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.statement_bank_transactions_id_seq OWNED BY public.statement_bank_transactions.id;


--
-- Name: statement_credit_card_transactions; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.statement_credit_card_transactions (
    id bigint NOT NULL,
    statement_card_id bigint NOT NULL,
    transaction_uuid uuid DEFAULT gen_random_uuid() NOT NULL,
    transaction_date date NOT NULL,
    amount numeric(12,2) NOT NULL,
    direction character varying(10) NOT NULL,
    description character varying(255) NOT NULL,
    referencia character varying(100),
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    CONSTRAINT statement_credit_card_transactions_direction_check CHECK (((direction)::text = ANY ((ARRAY['charge'::character varying, 'payment'::character varying, 'refund'::character varying])::text[])))
);


--
-- Name: statement_credit_card_transactions_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.statement_credit_card_transactions_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: statement_credit_card_transactions_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.statement_credit_card_transactions_id_seq OWNED BY public.statement_credit_card_transactions.id;


--
-- Name: statement_credit_cards; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.statement_credit_cards (
    id bigint NOT NULL,
    user_id bigint NOT NULL,
    card_uuid uuid DEFAULT gen_random_uuid() NOT NULL,
    banco character varying(50) NOT NULL,
    titular character varying(200),
    card_number_last4 character(4),
    currency character(3) DEFAULT 'MXN'::bpchar NOT NULL,
    periodo character varying(50),
    fecha_corte character varying(20),
    credit_limit numeric(12,2),
    available_credit numeric(12,2),
    minimum_payment numeric(12,2),
    payment_no_interest numeric(12,2),
    total_cargos numeric(12,2),
    total_abonos numeric(12,2),
    created_at timestamp with time zone DEFAULT now() NOT NULL
);


--
-- Name: statement_credit_cards_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.statement_credit_cards_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: statement_credit_cards_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.statement_credit_cards_id_seq OWNED BY public.statement_credit_cards.id;


--
-- Name: stmt_bank_accounts; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.stmt_bank_accounts (
    id bigint NOT NULL,
    user_id bigint NOT NULL,
    account_uuid uuid DEFAULT gen_random_uuid() NOT NULL,
    banco character varying(50) NOT NULL,
    titular character varying(200),
    account_number character varying(50),
    clabe character varying(18),
    currency character(3) DEFAULT 'MXN'::bpchar NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL
);


--
-- Name: stmt_bank_accounts_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.stmt_bank_accounts_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: stmt_bank_accounts_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.stmt_bank_accounts_id_seq OWNED BY public.stmt_bank_accounts.id;


--
-- Name: stmt_bank_periods; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.stmt_bank_periods (
    id bigint NOT NULL,
    account_id bigint NOT NULL,
    period_uuid uuid DEFAULT gen_random_uuid() NOT NULL,
    periodo character varying(50),
    fecha_corte character varying(20),
    saldo_inicial numeric(12,2),
    saldo_final numeric(12,2),
    total_cargos numeric(12,2),
    total_abonos numeric(12,2),
    created_at timestamp with time zone DEFAULT now() NOT NULL
);


--
-- Name: stmt_bank_periods_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.stmt_bank_periods_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: stmt_bank_periods_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.stmt_bank_periods_id_seq OWNED BY public.stmt_bank_periods.id;


--
-- Name: stmt_bank_transactions; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.stmt_bank_transactions (
    id bigint NOT NULL,
    period_id bigint NOT NULL,
    transaction_uuid uuid DEFAULT gen_random_uuid() NOT NULL,
    transaction_date date NOT NULL,
    amount numeric(12,2) NOT NULL,
    direction character varying(10) NOT NULL,
    description character varying(255) NOT NULL,
    referencia character varying(100),
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    tipo_movimiento character varying(10),
    categoria character varying(50) DEFAULT 'otros'::character varying,
    CONSTRAINT stmt_bank_transactions_direction_check CHECK (((direction)::text = ANY ((ARRAY['credit'::character varying, 'debit'::character varying])::text[]))),
    CONSTRAINT stmt_bank_transactions_tipo_movimiento_check CHECK (((tipo_movimiento)::text = ANY ((ARRAY['gasto'::character varying, 'ingreso'::character varying])::text[])))
);


--
-- Name: stmt_bank_transactions_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.stmt_bank_transactions_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: stmt_bank_transactions_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.stmt_bank_transactions_id_seq OWNED BY public.stmt_bank_transactions.id;


--
-- Name: stmt_credit_cards; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.stmt_credit_cards (
    id bigint NOT NULL,
    user_id bigint NOT NULL,
    card_uuid uuid DEFAULT gen_random_uuid() NOT NULL,
    banco character varying(50) NOT NULL,
    titular character varying(200),
    card_number_last4 character(4),
    currency character(3) DEFAULT 'MXN'::bpchar NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL
);


--
-- Name: stmt_credit_cards_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.stmt_credit_cards_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: stmt_credit_cards_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.stmt_credit_cards_id_seq OWNED BY public.stmt_credit_cards.id;


--
-- Name: stmt_credit_periods; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.stmt_credit_periods (
    id bigint NOT NULL,
    card_id bigint NOT NULL,
    period_uuid uuid DEFAULT gen_random_uuid() NOT NULL,
    periodo character varying(50),
    fecha_corte character varying(20),
    credit_limit numeric(12,2),
    available_credit numeric(12,2),
    minimum_payment numeric(12,2),
    payment_no_interest numeric(12,2),
    total_cargos numeric(12,2),
    total_abonos numeric(12,2),
    created_at timestamp with time zone DEFAULT now() NOT NULL
);


--
-- Name: stmt_credit_periods_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.stmt_credit_periods_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: stmt_credit_periods_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.stmt_credit_periods_id_seq OWNED BY public.stmt_credit_periods.id;


--
-- Name: stmt_credit_transactions; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.stmt_credit_transactions (
    id bigint NOT NULL,
    period_id bigint NOT NULL,
    transaction_uuid uuid DEFAULT gen_random_uuid() NOT NULL,
    transaction_date date NOT NULL,
    amount numeric(12,2) NOT NULL,
    direction character varying(10) NOT NULL,
    description character varying(255) NOT NULL,
    referencia character varying(100),
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    tipo_movimiento character varying(10),
    categoria character varying(50) DEFAULT 'otros'::character varying,
    CONSTRAINT stmt_credit_transactions_direction_check CHECK (((direction)::text = ANY ((ARRAY['charge'::character varying, 'payment'::character varying, 'refund'::character varying])::text[]))),
    CONSTRAINT stmt_credit_transactions_tipo_movimiento_check CHECK (((tipo_movimiento)::text = ANY ((ARRAY['gasto'::character varying, 'ingreso'::character varying])::text[])))
);


--
-- Name: stmt_credit_transactions_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.stmt_credit_transactions_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: stmt_credit_transactions_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.stmt_credit_transactions_id_seq OWNED BY public.stmt_credit_transactions.id;


--
-- Name: subscriptions; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.subscriptions (
    id bigint NOT NULL,
    user_id bigint NOT NULL,
    subscription_uuid uuid DEFAULT gen_random_uuid() NOT NULL,
    name character varying(120) NOT NULL,
    amount numeric(12,2) NOT NULL,
    currency character(3) DEFAULT 'MXN'::bpchar NOT NULL,
    category character varying(50) DEFAULT 'suscripciones'::character varying NOT NULL,
    frequency character varying(20) DEFAULT 'monthly'::character varying NOT NULL,
    next_billing_date date NOT NULL,
    last_billed_date date,
    payment_method character varying(20) DEFAULT 'card'::character varying,
    is_active boolean DEFAULT true NOT NULL,
    notes text,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL
);


--
-- Name: subscriptions_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.subscriptions_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: subscriptions_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.subscriptions_id_seq OWNED BY public.subscriptions.id;


--
-- Name: users; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.users (
    id bigint NOT NULL,
    uuid uuid DEFAULT gen_random_uuid() NOT NULL,
    name character varying(120) NOT NULL,
    last_name character varying(120) NOT NULL,
    email character varying(190) NOT NULL,
    password_hash character varying(255) NOT NULL,
    status character varying(20) DEFAULT 'active'::character varying NOT NULL,
    id_ai_personality integer,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL
);


--
-- Name: users_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.users_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: users_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.users_id_seq OWNED BY public.users.id;


--
-- Name: ai_personalities id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ai_personalities ALTER COLUMN id SET DEFAULT nextval('public.ai_personalities_id_seq'::regclass);


--
-- Name: bank_accounts id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.bank_accounts ALTER COLUMN id SET DEFAULT nextval('public.bank_accounts_id_seq'::regclass);


--
-- Name: bank_transactions id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.bank_transactions ALTER COLUMN id SET DEFAULT nextval('public.bank_transactions_id_seq'::regclass);


--
-- Name: cash_transactions id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.cash_transactions ALTER COLUMN id SET DEFAULT nextval('public.cash_transactions_id_seq'::regclass);


--
-- Name: credit_card_transactions id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.credit_card_transactions ALTER COLUMN id SET DEFAULT nextval('public.credit_card_transactions_id_seq'::regclass);


--
-- Name: credit_cards id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.credit_cards ALTER COLUMN id SET DEFAULT nextval('public.credit_cards_id_seq'::regclass);


--
-- Name: financial_profiles id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.financial_profiles ALTER COLUMN id SET DEFAULT nextval('public.financial_profiles_id_seq'::regclass);


--
-- Name: memoria_ai id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.memoria_ai ALTER COLUMN id SET DEFAULT nextval('public.memoria_ai_id_seq'::regclass);


--
-- Name: reminders id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.reminders ALTER COLUMN id SET DEFAULT nextval('public.reminders_id_seq'::regclass);


--
-- Name: statement_bank_accounts id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.statement_bank_accounts ALTER COLUMN id SET DEFAULT nextval('public.statement_bank_accounts_id_seq'::regclass);


--
-- Name: statement_bank_transactions id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.statement_bank_transactions ALTER COLUMN id SET DEFAULT nextval('public.statement_bank_transactions_id_seq'::regclass);


--
-- Name: statement_credit_card_transactions id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.statement_credit_card_transactions ALTER COLUMN id SET DEFAULT nextval('public.statement_credit_card_transactions_id_seq'::regclass);


--
-- Name: statement_credit_cards id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.statement_credit_cards ALTER COLUMN id SET DEFAULT nextval('public.statement_credit_cards_id_seq'::regclass);


--
-- Name: stmt_bank_accounts id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.stmt_bank_accounts ALTER COLUMN id SET DEFAULT nextval('public.stmt_bank_accounts_id_seq'::regclass);


--
-- Name: stmt_bank_periods id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.stmt_bank_periods ALTER COLUMN id SET DEFAULT nextval('public.stmt_bank_periods_id_seq'::regclass);


--
-- Name: stmt_bank_transactions id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.stmt_bank_transactions ALTER COLUMN id SET DEFAULT nextval('public.stmt_bank_transactions_id_seq'::regclass);


--
-- Name: stmt_credit_cards id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.stmt_credit_cards ALTER COLUMN id SET DEFAULT nextval('public.stmt_credit_cards_id_seq'::regclass);


--
-- Name: stmt_credit_periods id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.stmt_credit_periods ALTER COLUMN id SET DEFAULT nextval('public.stmt_credit_periods_id_seq'::regclass);


--
-- Name: stmt_credit_transactions id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.stmt_credit_transactions ALTER COLUMN id SET DEFAULT nextval('public.stmt_credit_transactions_id_seq'::regclass);


--
-- Name: subscriptions id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.subscriptions ALTER COLUMN id SET DEFAULT nextval('public.subscriptions_id_seq'::regclass);


--
-- Name: users id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.users ALTER COLUMN id SET DEFAULT nextval('public.users_id_seq'::regclass);


--
-- Name: ai_personalities ai_personalities_key_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ai_personalities
    ADD CONSTRAINT ai_personalities_key_key UNIQUE (key);


--
-- Name: ai_personalities ai_personalities_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ai_personalities
    ADD CONSTRAINT ai_personalities_pkey PRIMARY KEY (id);


--
-- Name: bank_accounts bank_accounts_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.bank_accounts
    ADD CONSTRAINT bank_accounts_pkey PRIMARY KEY (id);


--
-- Name: bank_transactions bank_transactions_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.bank_transactions
    ADD CONSTRAINT bank_transactions_pkey PRIMARY KEY (id);


--
-- Name: cash_transactions cash_transactions_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.cash_transactions
    ADD CONSTRAINT cash_transactions_pkey PRIMARY KEY (id);


--
-- Name: credit_card_transactions credit_card_transactions_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.credit_card_transactions
    ADD CONSTRAINT credit_card_transactions_pkey PRIMARY KEY (id);


--
-- Name: credit_cards credit_cards_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.credit_cards
    ADD CONSTRAINT credit_cards_pkey PRIMARY KEY (id);


--
-- Name: financial_profiles financial_profiles_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.financial_profiles
    ADD CONSTRAINT financial_profiles_pkey PRIMARY KEY (id);


--
-- Name: financial_profiles financial_profiles_user_id_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.financial_profiles
    ADD CONSTRAINT financial_profiles_user_id_key UNIQUE (user_id);


--
-- Name: memoria_ai memoria_ai_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.memoria_ai
    ADD CONSTRAINT memoria_ai_pkey PRIMARY KEY (id);


--
-- Name: reminders reminders_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.reminders
    ADD CONSTRAINT reminders_pkey PRIMARY KEY (id);


--
-- Name: statement_bank_accounts statement_bank_accounts_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.statement_bank_accounts
    ADD CONSTRAINT statement_bank_accounts_pkey PRIMARY KEY (id);


--
-- Name: statement_bank_transactions statement_bank_transactions_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.statement_bank_transactions
    ADD CONSTRAINT statement_bank_transactions_pkey PRIMARY KEY (id);


--
-- Name: statement_credit_card_transactions statement_credit_card_transactions_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.statement_credit_card_transactions
    ADD CONSTRAINT statement_credit_card_transactions_pkey PRIMARY KEY (id);


--
-- Name: statement_credit_cards statement_credit_cards_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.statement_credit_cards
    ADD CONSTRAINT statement_credit_cards_pkey PRIMARY KEY (id);


--
-- Name: stmt_bank_accounts stmt_bank_accounts_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.stmt_bank_accounts
    ADD CONSTRAINT stmt_bank_accounts_pkey PRIMARY KEY (id);


--
-- Name: stmt_bank_accounts stmt_bank_accounts_user_id_account_number_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.stmt_bank_accounts
    ADD CONSTRAINT stmt_bank_accounts_user_id_account_number_key UNIQUE (user_id, account_number);


--
-- Name: stmt_bank_periods stmt_bank_periods_account_id_fecha_corte_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.stmt_bank_periods
    ADD CONSTRAINT stmt_bank_periods_account_id_fecha_corte_key UNIQUE (account_id, fecha_corte);


--
-- Name: stmt_bank_periods stmt_bank_periods_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.stmt_bank_periods
    ADD CONSTRAINT stmt_bank_periods_pkey PRIMARY KEY (id);


--
-- Name: stmt_bank_transactions stmt_bank_transactions_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.stmt_bank_transactions
    ADD CONSTRAINT stmt_bank_transactions_pkey PRIMARY KEY (id);


--
-- Name: stmt_credit_cards stmt_credit_cards_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.stmt_credit_cards
    ADD CONSTRAINT stmt_credit_cards_pkey PRIMARY KEY (id);


--
-- Name: stmt_credit_cards stmt_credit_cards_user_id_card_number_last4_banco_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.stmt_credit_cards
    ADD CONSTRAINT stmt_credit_cards_user_id_card_number_last4_banco_key UNIQUE (user_id, card_number_last4, banco);


--
-- Name: stmt_credit_periods stmt_credit_periods_card_id_fecha_corte_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.stmt_credit_periods
    ADD CONSTRAINT stmt_credit_periods_card_id_fecha_corte_key UNIQUE (card_id, fecha_corte);


--
-- Name: stmt_credit_periods stmt_credit_periods_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.stmt_credit_periods
    ADD CONSTRAINT stmt_credit_periods_pkey PRIMARY KEY (id);


--
-- Name: stmt_credit_transactions stmt_credit_transactions_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.stmt_credit_transactions
    ADD CONSTRAINT stmt_credit_transactions_pkey PRIMARY KEY (id);


--
-- Name: subscriptions subscriptions_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.subscriptions
    ADD CONSTRAINT subscriptions_pkey PRIMARY KEY (id);


--
-- Name: users users_email_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT users_email_key UNIQUE (email);


--
-- Name: users users_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT users_pkey PRIMARY KEY (id);


--
-- Name: idx_bank_transactions_account_date; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_bank_transactions_account_date ON public.bank_transactions USING btree (bank_account_id, transaction_date);


--
-- Name: idx_cash_transactions_user_date; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_cash_transactions_user_date ON public.cash_transactions USING btree (user_id, transaction_date);


--
-- Name: idx_cc_transactions_card_date; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_cc_transactions_card_date ON public.credit_card_transactions USING btree (credit_card_id, transaction_date);


--
-- Name: idx_reminders_user_active; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_reminders_user_active ON public.reminders USING btree (user_id, is_active);


--
-- Name: idx_reminders_user_date; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_reminders_user_date ON public.reminders USING btree (user_id, reminder_date);


--
-- Name: idx_stmt_bank_periods_account; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_stmt_bank_periods_account ON public.stmt_bank_periods USING btree (account_id, fecha_corte);


--
-- Name: idx_stmt_bank_tx_account_date; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_stmt_bank_tx_account_date ON public.statement_bank_transactions USING btree (statement_account_id, transaction_date);


--
-- Name: idx_stmt_bank_tx_period; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_stmt_bank_tx_period ON public.stmt_bank_transactions USING btree (period_id, transaction_date);


--
-- Name: idx_stmt_cc_tx_card_date; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_stmt_cc_tx_card_date ON public.statement_credit_card_transactions USING btree (statement_card_id, transaction_date);


--
-- Name: idx_stmt_credit_periods_card; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_stmt_credit_periods_card ON public.stmt_credit_periods USING btree (card_id, fecha_corte);


--
-- Name: idx_stmt_credit_tx_period; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_stmt_credit_tx_period ON public.stmt_credit_transactions USING btree (period_id, transaction_date);


--
-- Name: idx_subscriptions_user; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_subscriptions_user ON public.subscriptions USING btree (user_id, next_billing_date);


--
-- Name: bank_accounts bank_accounts_user_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.bank_accounts
    ADD CONSTRAINT bank_accounts_user_id_fkey FOREIGN KEY (user_id) REFERENCES public.users(id) ON DELETE CASCADE;


--
-- Name: bank_transactions bank_transactions_bank_account_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.bank_transactions
    ADD CONSTRAINT bank_transactions_bank_account_id_fkey FOREIGN KEY (bank_account_id) REFERENCES public.bank_accounts(id) ON DELETE CASCADE;


--
-- Name: cash_transactions cash_transactions_user_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.cash_transactions
    ADD CONSTRAINT cash_transactions_user_id_fkey FOREIGN KEY (user_id) REFERENCES public.users(id) ON DELETE CASCADE;


--
-- Name: credit_card_transactions credit_card_transactions_credit_card_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.credit_card_transactions
    ADD CONSTRAINT credit_card_transactions_credit_card_id_fkey FOREIGN KEY (credit_card_id) REFERENCES public.credit_cards(id) ON DELETE CASCADE;


--
-- Name: credit_cards credit_cards_user_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.credit_cards
    ADD CONSTRAINT credit_cards_user_id_fkey FOREIGN KEY (user_id) REFERENCES public.users(id) ON DELETE CASCADE;


--
-- Name: financial_profiles financial_profiles_user_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.financial_profiles
    ADD CONSTRAINT financial_profiles_user_id_fkey FOREIGN KEY (user_id) REFERENCES public.users(id) ON DELETE CASCADE;


--
-- Name: reminders reminders_user_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.reminders
    ADD CONSTRAINT reminders_user_id_fkey FOREIGN KEY (user_id) REFERENCES public.users(id) ON DELETE CASCADE;


--
-- Name: statement_bank_accounts statement_bank_accounts_user_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.statement_bank_accounts
    ADD CONSTRAINT statement_bank_accounts_user_id_fkey FOREIGN KEY (user_id) REFERENCES public.users(id) ON DELETE CASCADE;


--
-- Name: statement_bank_transactions statement_bank_transactions_statement_account_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.statement_bank_transactions
    ADD CONSTRAINT statement_bank_transactions_statement_account_id_fkey FOREIGN KEY (statement_account_id) REFERENCES public.statement_bank_accounts(id) ON DELETE CASCADE;


--
-- Name: statement_credit_card_transactions statement_credit_card_transactions_statement_card_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.statement_credit_card_transactions
    ADD CONSTRAINT statement_credit_card_transactions_statement_card_id_fkey FOREIGN KEY (statement_card_id) REFERENCES public.statement_credit_cards(id) ON DELETE CASCADE;


--
-- Name: statement_credit_cards statement_credit_cards_user_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.statement_credit_cards
    ADD CONSTRAINT statement_credit_cards_user_id_fkey FOREIGN KEY (user_id) REFERENCES public.users(id) ON DELETE CASCADE;


--
-- Name: stmt_bank_accounts stmt_bank_accounts_user_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.stmt_bank_accounts
    ADD CONSTRAINT stmt_bank_accounts_user_id_fkey FOREIGN KEY (user_id) REFERENCES public.users(id) ON DELETE CASCADE;


--
-- Name: stmt_bank_periods stmt_bank_periods_account_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.stmt_bank_periods
    ADD CONSTRAINT stmt_bank_periods_account_id_fkey FOREIGN KEY (account_id) REFERENCES public.stmt_bank_accounts(id) ON DELETE CASCADE;


--
-- Name: stmt_bank_transactions stmt_bank_transactions_period_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.stmt_bank_transactions
    ADD CONSTRAINT stmt_bank_transactions_period_id_fkey FOREIGN KEY (period_id) REFERENCES public.stmt_bank_periods(id) ON DELETE CASCADE;


--
-- Name: stmt_credit_cards stmt_credit_cards_user_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.stmt_credit_cards
    ADD CONSTRAINT stmt_credit_cards_user_id_fkey FOREIGN KEY (user_id) REFERENCES public.users(id) ON DELETE CASCADE;


--
-- Name: stmt_credit_periods stmt_credit_periods_card_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.stmt_credit_periods
    ADD CONSTRAINT stmt_credit_periods_card_id_fkey FOREIGN KEY (card_id) REFERENCES public.stmt_credit_cards(id) ON DELETE CASCADE;


--
-- Name: stmt_credit_transactions stmt_credit_transactions_period_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.stmt_credit_transactions
    ADD CONSTRAINT stmt_credit_transactions_period_id_fkey FOREIGN KEY (period_id) REFERENCES public.stmt_credit_periods(id) ON DELETE CASCADE;


--
-- Name: subscriptions subscriptions_user_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.subscriptions
    ADD CONSTRAINT subscriptions_user_id_fkey FOREIGN KEY (user_id) REFERENCES public.users(id) ON DELETE CASCADE;


--
-- Name: users users_id_ai_personality_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT users_id_ai_personality_fkey FOREIGN KEY (id_ai_personality) REFERENCES public.ai_personalities(id) ON DELETE SET NULL;


--
-- PostgreSQL database dump complete
--

\unrestrict 7cp9nPOLtoruCwSsndT87oqHpHh9dQu5iKCSrw8kBHSxNhgfNC9NfylCoQBkCWk

