-- Reporting module. Owns the "reporting" schema: a denormalized read model fed by domain events.

CREATE TABLE reporting.claim_report_entry
(
    claim_id       UUID           NOT NULL,
    type           VARCHAR(32)    NOT NULL,
    status         VARCHAR(32)    NOT NULL,
    claimed_amount NUMERIC(15, 2) NOT NULL,
    submitted_at   TIMESTAMPTZ    NOT NULL,
    closed_at      TIMESTAMPTZ,
    version        BIGINT         NOT NULL,

    CONSTRAINT pk_claim_report_entry PRIMARY KEY (claim_id),
    CONSTRAINT ck_claim_report_entry_type CHECK (type IN
        ('WATER_DAMAGE', 'CAR_ACCIDENT', 'THEFT', 'FIRE', 'STORM', 'LIABILITY', 'OTHER')),
    CONSTRAINT ck_claim_report_entry_status CHECK (status IN
        ('SUBMITTED', 'IN_REVIEW', 'ASSESSMENT', 'APPROVED', 'REJECTED', 'PAID')),
    CONSTRAINT ck_claim_report_entry_amount CHECK (claimed_amount > 0),
    -- closed exactly when the status is terminal, never before submission
    CONSTRAINT ck_claim_report_entry_closed CHECK ((closed_at IS NOT NULL) = (status IN ('REJECTED', 'PAID'))),
    CONSTRAINT ck_claim_report_entry_chronology CHECK (closed_at IS NULL OR closed_at >= submitted_at)
);

COMMENT ON TABLE reporting.claim_report_entry IS 'Read model for dashboard key figures, one row per claim';

-- Aggregations by status (open claims, claims by status)
CREATE INDEX idx_claim_report_entry_status ON reporting.claim_report_entry (status);
-- Average processing time only considers closed claims
CREATE INDEX idx_claim_report_entry_closed ON reporting.claim_report_entry (closed_at) WHERE closed_at IS NOT NULL;
