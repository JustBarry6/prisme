package com.prisme.documents.domain;

import com.prisme.shared.domain.Ids;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Metadata of a file attached to a claim. The content itself lives in the document storage under {@link #storageKey}.
 */
@Entity
@Table(name = "document", schema = "documents")
public class Document {

    @Id
    private UUID id;

    @Column(nullable = false)
    private UUID claimId;

    @Column(nullable = false)
    private String originalFileName;

    @Column(nullable = false)
    private String contentType;

    @Column(nullable = false)
    private long sizeBytes;

    @Column(nullable = false)
    private String checksum;

    @Column(nullable = false)
    private String storageKey;

    @Column(nullable = false)
    private UUID uploadedBy;

    @Column(nullable = false)
    private Instant uploadedAt;

    /** Null until the first insert; lets Spring Data persist new documents without a preceding select. */
    @Version
    private Long version;

    protected Document() {}

    public static Document create(
            UUID claimId,
            String originalFileName,
            String contentType,
            long sizeBytes,
            String checksum,
            UUID uploadedBy,
            Instant uploadedAt) {
        Document document = new Document();
        document.id = Ids.newId();
        document.claimId = Objects.requireNonNull(claimId);
        document.originalFileName = Objects.requireNonNull(originalFileName);
        document.contentType = Objects.requireNonNull(contentType);
        document.sizeBytes = sizeBytes;
        document.checksum = Objects.requireNonNull(checksum);
        // The storage key never contains user input, which rules out path traversal in the storage
        document.storageKey = document.id.toString();
        document.uploadedBy = Objects.requireNonNull(uploadedBy);
        document.uploadedAt = Objects.requireNonNull(uploadedAt);
        return document;
    }

    public UUID getId() {
        return id;
    }

    public UUID getClaimId() {
        return claimId;
    }

    public String getOriginalFileName() {
        return originalFileName;
    }

    public String getContentType() {
        return contentType;
    }

    public long getSizeBytes() {
        return sizeBytes;
    }

    public String getChecksum() {
        return checksum;
    }

    public String getStorageKey() {
        return storageKey;
    }

    public UUID getUploadedBy() {
        return uploadedBy;
    }

    public Instant getUploadedAt() {
        return uploadedAt;
    }
}
