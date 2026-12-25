-- Claims module. Owns the "claims" schema; no other module reads or writes these tables.
-- Naming: pk_ primary key, uq_ unique, ck_ check, fk_ foreign key, idx_ index.

CREATE SEQUENCE claims.claim_number_seq AS BIGINT START WITH 1 INCREMENT BY 1;

CREATE TABLE claims.claim
(
    id                 UUID           NOT NULL,
    claim_number       VARCHAR(32)    NOT NULL,
    policy_number      VARCHAR(32)    NOT NULL,
    customer_id        UUID           NOT NULL,
    type               VARCHAR(32)    NOT NULL,
    confirmed_category VARCHAR(32),
    status             VARCHAR(32)    NOT NULL,
    incident_date      DATE           NOT NULL,
    submitted_at       TIMESTAMPTZ    NOT NULL,
    description        VARCHAR(4000)  NOT NULL,
    street             VARCHAR(255),
    postal_code        VARCHAR(20)    NOT NULL,
    city               VARCHAR(100)   NOT NULL,
    country            VARCHAR(2)     NOT NULL,
    claimed_amount     NUMERIC(15, 2) NOT NULL,
    currency           VARCHAR(3)     NOT NULL,
    version            BIGINT         NOT NULL,

    CONSTRAINT pk_claim PRIMARY KEY (id),
    CONSTRAINT uq_claim_claim_number UNIQUE (claim_number),
    CONSTRAINT ck_claim_type CHECK (type IN
        ('WATER_DAMAGE', 'CAR_ACCIDENT', 'THEFT', 'FIRE', 'STORM', 'LIABILITY', 'OTHER')),
    CONSTRAINT ck_claim_confirmed_category CHECK (confirmed_category IN
        ('WATER_DAMAGE', 'CAR_ACCIDENT', 'THEFT', 'FIRE', 'STORM', 'LIABILITY', 'OTHER')),
    CONSTRAINT ck_claim_status CHECK (status IN
        ('SUBMITTED', 'IN_REVIEW', 'ASSESSMENT', 'APPROVED', 'REJECTED', 'PAID')),
    CONSTRAINT ck_claim_policy_number CHECK (policy_number ~ '^[A-Z]{2,5}-[0-9]{6,10}$'),
    CONSTRAINT ck_claim_incident_not_future CHECK (incident_date <= (submitted_at AT TIME ZONE 'UTC')::DATE),
    CONSTRAINT ck_claim_country CHECK (country ~ '^[A-Z]{2}$'),
    CONSTRAINT ck_claim_currency CHECK (currency ~ '^[A-Z]{3}$'),
    CONSTRAINT ck_claim_claimed_amount CHECK (claimed_amount > 0)
);

COMMENT ON TABLE claims.claim IS 'Claims reported by customers';
COMMENT ON COLUMN claims.claim.status IS 'Projection of the workflow status, updated from ClaimStatusChangedEvent';
COMMENT ON COLUMN claims.claim.customer_id IS 'Keycloak subject of the customer, no foreign key by design';

-- Indexes follow the access paths of the API:
-- "my claims" of a customer, newest first
CREATE INDEX idx_claim_customer_submitted ON claims.claim (customer_id, submitted_at DESC);
-- handler list: default sort by submission date, most common filters status and type
CREATE INDEX idx_claim_submitted ON claims.claim (submitted_at DESC);
CREATE INDEX idx_claim_status_submitted ON claims.claim (status, submitted_at DESC);
CREATE INDEX idx_claim_type_submitted ON claims.claim (type, submitted_at DESC);
