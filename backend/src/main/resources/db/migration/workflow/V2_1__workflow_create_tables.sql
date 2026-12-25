-- Workflow module. Owns the "workflow" schema.

CREATE TABLE workflow.claim_workflow
(
    claim_id          UUID           NOT NULL,
    customer_id       UUID           NOT NULL,
    status            VARCHAR(32)    NOT NULL,
    assignee_id       UUID,
    assignee_name     VARCHAR(255),
    claimed_amount    NUMERIC(15, 2) NOT NULL,
    claimed_currency  VARCHAR(3)     NOT NULL,
    approved_amount   NUMERIC(15, 2),
    approved_currency VARCHAR(3),
    version           BIGINT         NOT NULL,

    CONSTRAINT pk_claim_workflow PRIMARY KEY (claim_id),
    CONSTRAINT ck_claim_workflow_status CHECK (status IN
        ('SUBMITTED', 'IN_REVIEW', 'ASSESSMENT', 'APPROVED', 'REJECTED', 'PAID')),
    -- assignee id and name always change together
    CONSTRAINT ck_claim_workflow_assignee CHECK ((assignee_id IS NULL) = (assignee_name IS NULL)),
    -- every status after SUBMITTED has an assigned handler
    CONSTRAINT ck_claim_workflow_assigned CHECK (status = 'SUBMITTED' OR assignee_id IS NOT NULL),
    CONSTRAINT ck_claim_workflow_claimed_amount CHECK (claimed_amount > 0),
    CONSTRAINT ck_claim_workflow_claimed_currency CHECK (claimed_currency ~ '^[A-Z]{3}$'),
    -- an approved amount is complete (amount and currency), in the claim currency and never above the claimed amount
    CONSTRAINT ck_claim_workflow_approved_complete CHECK ((approved_amount IS NULL) = (approved_currency IS NULL)),
    CONSTRAINT ck_claim_workflow_approved_currency CHECK (approved_currency IS NULL OR approved_currency = claimed_currency),
    CONSTRAINT ck_claim_workflow_approved_range CHECK (approved_amount IS NULL
        OR (approved_amount > 0 AND approved_amount <= claimed_amount)),
    -- approved, paid and only those states carry an approved amount (rejected claims never do)
    CONSTRAINT ck_claim_workflow_approved_state CHECK ((approved_amount IS NOT NULL) = (status IN ('APPROVED', 'PAID')))
);

COMMENT ON TABLE workflow.claim_workflow IS 'Current workflow state of each claim, source of truth for the claim status';

CREATE TABLE workflow.status_transition
(
    id          UUID          NOT NULL,
    claim_id    UUID          NOT NULL,
    from_status VARCHAR(32),
    to_status   VARCHAR(32)   NOT NULL,
    actor_id    UUID          NOT NULL,
    actor_name  VARCHAR(255)  NOT NULL,
    comment     VARCHAR(2000),
    occurred_at TIMESTAMPTZ   NOT NULL,

    CONSTRAINT pk_status_transition PRIMARY KEY (id),
    CONSTRAINT fk_status_transition_workflow FOREIGN KEY (claim_id)
        REFERENCES workflow.claim_workflow (claim_id) ON DELETE RESTRICT,
    CONSTRAINT ck_status_transition_from_status CHECK (from_status IN
        ('SUBMITTED', 'IN_REVIEW', 'ASSESSMENT', 'APPROVED', 'REJECTED', 'PAID')),
    CONSTRAINT ck_status_transition_to_status CHECK (to_status IN
        ('SUBMITTED', 'IN_REVIEW', 'ASSESSMENT', 'APPROVED', 'REJECTED', 'PAID')),
    -- only the initial submission has no previous status
    CONSTRAINT ck_status_transition_initial CHECK ((from_status IS NULL) = (to_status = 'SUBMITTED')),
    CONSTRAINT ck_status_transition_changes_status CHECK (from_status IS DISTINCT FROM to_status),
    CONSTRAINT ck_status_transition_rejection_reason CHECK (to_status <> 'REJECTED' OR length(trim(comment)) > 0)
);

COMMENT ON TABLE workflow.status_transition IS 'Append-only audit history of all status changes';

-- History of one claim in chronological order; also serves the foreign key
CREATE INDEX idx_status_transition_claim_occurred ON workflow.status_transition (claim_id, occurred_at);

-- The audit history is immutable: rows can be inserted, never changed or deleted.
CREATE FUNCTION workflow.prevent_history_change() RETURNS TRIGGER
    LANGUAGE plpgsql AS
$$
BEGIN
    RAISE EXCEPTION 'workflow.status_transition is append-only (% is not allowed)', TG_OP;
END;
$$;

CREATE TRIGGER trg_status_transition_append_only
    BEFORE UPDATE OR DELETE ON workflow.status_transition
    FOR EACH ROW EXECUTE FUNCTION workflow.prevent_history_change();
