CREATE TABLE fundamentals_snapshots (
    request_key text PRIMARY KEY,
    content_type text NOT NULL,
    payload bytea NOT NULL,
    fetched_at timestamptz NOT NULL
);
