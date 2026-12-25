package com.prisme.reporting.domain;

import com.prisme.claims.ClaimType;
import com.prisme.workflow.ClaimStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Denormalized row of the reporting read model, one per claim.
 */
@Entity
@Table(name = "claim_report_entry", schema = "reporting")
public class ClaimReportEntry {

    @Id
    private UUID claimId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ClaimType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ClaimStatus status;

    @Column(nullable = false)
    private BigDecimal claimedAmount;

    @Column(nullable = false)
    private Instant submittedAt;

    private Instant closedAt;

    /** Null until the first insert; lets Spring Data persist new entries without a preceding select. */
    @Version
    private Long version;

    protected ClaimReportEntry() {}

    public static ClaimReportEntry submitted(
            UUID claimId, ClaimType type, BigDecimal claimedAmount, Instant submittedAt) {
        ClaimReportEntry entry = new ClaimReportEntry();
        entry.claimId = claimId;
        entry.type = type;
        entry.status = ClaimStatus.SUBMITTED;
        entry.claimedAmount = claimedAmount;
        entry.submittedAt = submittedAt;
        return entry;
    }

    public void statusChanged(ClaimStatus newStatus, Instant occurredAt) {
        this.status = newStatus;
        this.closedAt = newStatus.isTerminal() ? occurredAt : null;
    }
}
