CREATE TABLE batch_job_history (
    id BIGSERIAL PRIMARY KEY,
    job_name VARCHAR(100) NOT NULL,
    draw_no INTEGER NULL,
    status VARCHAR(30) NOT NULL,
    attempt_no INTEGER NOT NULL DEFAULT 1,
    forced BOOLEAN NOT NULL DEFAULT FALSE,
    started_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    finished_at TIMESTAMPTZ NULL,
    error_message TEXT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_batch_job_history_status
        CHECK (status IN ('RUNNING', 'SUCCESS', 'FAILED', 'SKIPPED')),

    CONSTRAINT chk_batch_job_history_attempt
        CHECK (attempt_no >= 1)
);

CREATE INDEX idx_batch_job_history_job_draw
    ON batch_job_history (job_name, draw_no);

CREATE INDEX idx_batch_job_history_status
    ON batch_job_history (status);

CREATE UNIQUE INDEX ux_batch_job_history_success
    ON batch_job_history (job_name, draw_no)
    WHERE status = 'SUCCESS' AND forced = FALSE;
