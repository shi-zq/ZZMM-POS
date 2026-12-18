-- Run in zzmm_pos as the application role.
BEGIN;

DO $$
BEGIN
    IF current_database() <> 'zzmm_pos' OR current_user <> 'zzmm_pos' THEN
        RAISE EXCEPTION 'Connect with \c zzmm_pos zzmm_pos first';
    END IF;
END
$$;

CREATE TABLE IF NOT EXISTS public.pos_account (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE CHECK (username ~ '[^[:space:]]'),
    role VARCHAR(10) NOT NULL CHECK (role IN ('MANAGER', 'EMPLOYEE'))
);

INSERT INTO public.pos_account (username, role)
VALUES ('admin', 'MANAGER')
ON CONFLICT (username) DO NOTHING;

COMMIT;

SELECT id, username, role FROM public.pos_account WHERE username = 'admin';
