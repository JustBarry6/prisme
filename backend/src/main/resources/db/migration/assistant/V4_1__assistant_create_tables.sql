-- Assistant module. Owns the "assistant" schema.

CREATE TABLE assistant.claim_analysis
(
    id                      UUID           NOT NULL,
    claim_id                UUID           NOT NULL,
    status                  VARCHAR(32)    NOT NULL,
    summary                 VARCHAR(4000),
    extracted_incident_date DATE,
    extracted_amount        NUMERIC(15, 2),
    extracted_damage_type   VARCHAR(255),
    suggested_category      VARCHAR(32),
    accepted_category       VARCHAR(32),
    model_name              VARCHAR(255),
    failure_reason          VARCHAR(1000),
    requested_by            UUID           NOT NULL,
    requested_at            TIMESTAMPTZ    NOT NULL,
    completed_at            TIMESTAMPTZ,
    reviewed_by             UUID,
    reviewed_at             TIMESTAMPTZ,
    version                 BIGINT         NOT NULL,

    CONSTRAINT pk_claim_analysis PRIMARY KEY (id),
    CONSTRAINT ck_claim_analysis_status CHECK (status IN ('PENDING', 'COMPLETED', 'FAILED', 'ACCEPTED', 'DISMISSED')),
    CONSTRAINT ck_claim_analysis_suggested_category CHECK (suggested_category IN
        ('WATER_DAMAGE', 'CAR_ACCIDENT', 'THEFT', 'FIRE', 'STORM', 'LIABILITY', 'OTHER')),
    CONSTRAINT ck_claim_analysis_accepted_category CHECK (accepted_category IN
        ('WATER_DAMAGE', 'CAR_ACCIDENT', 'THEFT', 'FIRE', 'STORM', 'LIABILITY', 'OTHER')),
    CONSTRAINT ck_claim_analysis_extracted_amount CHECK (extracted_amount IS NULL OR extracted_amount >= 0),
    -- a finished analysis has a completion time, a pending one does not
    CONSTRAINT ck_claim_analysis_completed CHECK ((status = 'PENDING') = (completed_at IS NULL)),
    CONSTRAINT ck_claim_analysis_failure CHECK ((status = 'FAILED') = (failure_reason IS NOT NULL)),
    -- the handler decision is recorded completely, and only for accepted or dismissed analyses
    CONSTRAINT ck_claim_analysis_review CHECK (
        (status IN ('ACCEPTED', 'DISMISSED')) = (reviewed_by IS NOT NULL AND reviewed_at IS NOT NULL)),
    CONSTRAINT ck_claim_analysis_accepted CHECK ((status = 'ACCEPTED') = (accepted_category IS NOT NULL)),
    CONSTRAINT ck_claim_analysis_chronology CHECK (completed_at IS NULL OR completed_at >= requested_at)
);

COMMENT ON TABLE assistant.claim_analysis IS 'Assistant suggestions per claim and the handler decision about them';

-- Latest analysis of a claim
CREATE INDEX idx_claim_analysis_claim_requested ON assistant.claim_analysis (claim_id, requested_at DESC);

-- At most one running analysis per claim, also under concurrent requests (partial unique index)
CREATE UNIQUE INDEX uq_claim_analysis_one_pending ON assistant.claim_analysis (claim_id) WHERE status = 'PENDING';
