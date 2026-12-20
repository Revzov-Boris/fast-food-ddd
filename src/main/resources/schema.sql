CREATE TABLE IF NOT EXISTS aggregates (kind text NOT NULL, id text NOT NULL, body jsonb NOT NULL, PRIMARY KEY(kind,id));
CREATE TABLE IF NOT EXISTS outbox (id uuid PRIMARY KEY, order_id uuid NOT NULL, completed_at timestamptz NOT NULL, amount numeric(15,2) NOT NULL, processed_at timestamptz, attempts integer NOT NULL DEFAULT 0, last_error text);
