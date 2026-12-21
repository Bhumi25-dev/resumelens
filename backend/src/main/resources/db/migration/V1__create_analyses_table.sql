CREATE TABLE analyses (
    id              UUID PRIMARY KEY,
    input_hash      VARCHAR(64) NOT NULL UNIQUE,
    resume_text     TEXT NOT NULL,
    job_description TEXT NOT NULL,
    fit_score       INTEGER NOT NULL CHECK (fit_score BETWEEN 0 AND 100),
    result_json     JSONB NOT NULL,
    model_name      VARCHAR(100) NOT NULL,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_analyses_created_at ON analyses (created_at DESC);