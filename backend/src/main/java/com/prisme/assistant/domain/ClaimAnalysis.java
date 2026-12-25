package com.prisme.assistant.domain;

import com.prisme.claims.ClaimType;
import com.prisme.shared.domain.BusinessRuleViolationException;
import com.prisme.shared.domain.Ids;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * One analysis run of the assistant for a claim, including the handler's decision about it.
 */
@Entity
@Table(name = "claim_analysis", schema = "assistant")
public class ClaimAnalysis {

    public static final String NOT_REVIEWABLE_CODE = "ANALYSIS_NOT_REVIEWABLE";

    @Id
    private UUID id;

    @Column(nullable = false)
    private UUID claimId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AnalysisStatus status;

    private String summary;

    @Embedded
    private ExtractedFields extractedFields;

    @Enumerated(EnumType.STRING)
    private ClaimType suggestedCategory;

    @Enumerated(EnumType.STRING)
    private ClaimType acceptedCategory;

    private String modelName;

    private String failureReason;

    @Column(nullable = false)
    private UUID requestedBy;

    @Column(nullable = false)
    private Instant requestedAt;

    private Instant completedAt;

    private UUID reviewedBy;

    private Instant reviewedAt;

    @Version
    private Long version;

    protected ClaimAnalysis() {}

    public static ClaimAnalysis request(UUID claimId, UUID requestedBy, Instant requestedAt) {
        ClaimAnalysis analysis = new ClaimAnalysis();
        analysis.id = Ids.newId();
        analysis.claimId = Objects.requireNonNull(claimId);
        analysis.requestedBy = Objects.requireNonNull(requestedBy);
        analysis.requestedAt = Objects.requireNonNull(requestedAt);
        analysis.status = AnalysisStatus.PENDING;
        return analysis;
    }

    public void complete(
            String summary, ExtractedFields fields, ClaimType suggestedCategory, String modelName, Instant now) {
        requireStatus(AnalysisStatus.PENDING);
        this.summary = summary;
        this.extractedFields = fields;
        this.suggestedCategory = suggestedCategory;
        this.modelName = modelName;
        this.completedAt = now;
        this.status = AnalysisStatus.COMPLETED;
    }

    public void fail(String reason, Instant now) {
        requireStatus(AnalysisStatus.PENDING);
        this.failureReason = reason;
        this.completedAt = now;
        this.status = AnalysisStatus.FAILED;
    }

    /** The handler confirms the suggestion; the category may differ from the suggested one. */
    public void accept(ClaimType category, UUID reviewer, Instant now) {
        requireStatus(AnalysisStatus.COMPLETED);
        this.acceptedCategory = Objects.requireNonNull(category);
        this.reviewedBy = reviewer;
        this.reviewedAt = now;
        this.status = AnalysisStatus.ACCEPTED;
    }

    public void dismiss(UUID reviewer, Instant now) {
        requireStatus(AnalysisStatus.COMPLETED);
        this.reviewedBy = reviewer;
        this.reviewedAt = now;
        this.status = AnalysisStatus.DISMISSED;
    }

    public boolean isPending() {
        return status == AnalysisStatus.PENDING;
    }

    private void requireStatus(AnalysisStatus expected) {
        if (status != expected) {
            throw new BusinessRuleViolationException(
                    NOT_REVIEWABLE_CODE, "Cette action n’est pas possible dans l’état actuel de l’analyse");
        }
    }

    public UUID getId() {
        return id;
    }

    public UUID getClaimId() {
        return claimId;
    }

    public AnalysisStatus getStatus() {
        return status;
    }

    public String getSummary() {
        return summary;
    }

    public ExtractedFields getExtractedFields() {
        return extractedFields;
    }

    public ClaimType getSuggestedCategory() {
        return suggestedCategory;
    }

    public ClaimType getAcceptedCategory() {
        return acceptedCategory;
    }

    public String getModelName() {
        return modelName;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public Instant getRequestedAt() {
        return requestedAt;
    }

    public Instant getCompletedAt() {
        return completedAt;
    }

    public Instant getReviewedAt() {
        return reviewedAt;
    }
}
