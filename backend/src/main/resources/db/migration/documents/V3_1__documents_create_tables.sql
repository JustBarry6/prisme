-- Documents module. Owns the "documents" schema. Contents are stored outside the database (see DocumentStorage);
-- the table holds metadata only, which keeps the database small and backups fast.

CREATE TABLE documents.document
(
    id                 UUID         NOT NULL,
    claim_id           UUID         NOT NULL,
    original_file_name VARCHAR(255) NOT NULL,
    content_type       VARCHAR(100) NOT NULL,
    size_bytes         BIGINT       NOT NULL,
    checksum           VARCHAR(64)  NOT NULL,
    storage_key        VARCHAR(64)  NOT NULL,
    uploaded_by        UUID         NOT NULL,
    uploaded_at        TIMESTAMPTZ  NOT NULL,
    version            BIGINT       NOT NULL,

    CONSTRAINT pk_document PRIMARY KEY (id),
    CONSTRAINT uq_document_storage_key UNIQUE (storage_key),
    CONSTRAINT ck_document_size CHECK (size_bytes > 0),
    CONSTRAINT ck_document_checksum CHECK (checksum ~ '^[0-9a-f]{64}$'),
    CONSTRAINT ck_document_file_name CHECK (length(trim(original_file_name)) > 0)
);

COMMENT ON TABLE documents.document IS 'Metadata of files attached to claims';
COMMENT ON COLUMN documents.document.claim_id IS 'Claim of the claims module, no foreign key across module schemas by design';
COMMENT ON COLUMN documents.document.checksum IS 'SHA-256 of the content, hex encoded';

-- Documents of a claim in upload order
CREATE INDEX idx_document_claim_uploaded ON documents.document (claim_id, uploaded_at);
