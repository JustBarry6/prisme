package com.prisme.claims.domain;

import com.prisme.claims.ClaimType;
import com.prisme.shared.domain.BusinessRuleViolationException;
import com.prisme.shared.domain.Ids;
import com.prisme.shared.domain.Money;
import com.prisme.workflow.ClaimStatus;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Aggregate root of the claims context: what happened, where, when and for how much.
 * The status is a read only projection of the workflow, kept here so that claims can be searched by status.
 */
@Entity
@Table(name = "claim", schema = "claims")
public class Claim {

    public static final String INCIDENT_DATE_IN_FUTURE_CODE = "INCIDENT_DATE_IN_FUTURE";

    @Id
    private UUID id;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "claim_number", nullable = false, unique = true))
    private ClaimNumber claimNumber;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "policy_number", nullable = false))
    private PolicyNumber policyNumber;

    @Column(nullable = false)
    private UUID customerId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ClaimType type;

    @Enumerated(EnumType.STRING)
    private ClaimType confirmedCategory;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ClaimStatus status;

    @Column(nullable = false)
    private LocalDate incidentDate;

    @Column(nullable = false)
    private Instant submittedAt;

    @Column(nullable = false)
    private String description;

    @Embedded
    private IncidentLocation location;

    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name = "amount", column = @Column(name = "claimed_amount", nullable = false)),
        @AttributeOverride(name = "currency", column = @Column(name = "currency", nullable = false))
    })
    private Money claimedAmount;

    @Version
    private Long version;

    protected Claim() {}

    public static Claim submit(
            ClaimNumber claimNumber,
            PolicyNumber policyNumber,
            UUID customerId,
            ClaimType type,
            LocalDate incidentDate,
            IncidentLocation location,
            String description,
            Money claimedAmount,
            Instant submittedAt) {
        if (incidentDate.isAfter(LocalDate.ofInstant(submittedAt, ZoneOffset.UTC))) {
            throw new BusinessRuleViolationException(
                    INCIDENT_DATE_IN_FUTURE_CODE, "La date du sinistre ne peut pas être dans le futur");
        }
        Claim claim = new Claim();
        claim.id = Ids.newId();
        claim.claimNumber = Objects.requireNonNull(claimNumber);
        claim.policyNumber = Objects.requireNonNull(policyNumber);
        claim.customerId = Objects.requireNonNull(customerId);
        claim.type = Objects.requireNonNull(type);
        claim.incidentDate = incidentDate;
        claim.location = Objects.requireNonNull(location);
        claim.description = Objects.requireNonNull(description);
        claim.claimedAmount = Objects.requireNonNull(claimedAmount);
        claim.submittedAt = Objects.requireNonNull(submittedAt);
        claim.status = ClaimStatus.SUBMITTED;
        return claim;
    }

    /** Updates the status projection; the workflow module is the source of truth. */
    public void updateStatus(ClaimStatus status) {
        this.status = Objects.requireNonNull(status);
    }

    public void confirmCategory(ClaimType category) {
        this.confirmedCategory = Objects.requireNonNull(category);
    }

    public boolean belongsTo(UUID userId) {
        return customerId.equals(userId);
    }

    public UUID getId() {
        return id;
    }

    public ClaimNumber getClaimNumber() {
        return claimNumber;
    }

    public PolicyNumber getPolicyNumber() {
        return policyNumber;
    }

    public UUID getCustomerId() {
        return customerId;
    }

    public ClaimType getType() {
        return type;
    }

    public Optional<ClaimType> getConfirmedCategory() {
        return Optional.ofNullable(confirmedCategory);
    }

    public ClaimStatus getStatus() {
        return status;
    }

    public LocalDate getIncidentDate() {
        return incidentDate;
    }

    public Instant getSubmittedAt() {
        return submittedAt;
    }

    public String getDescription() {
        return description;
    }

    public IncidentLocation getLocation() {
        return location;
    }

    public Money getClaimedAmount() {
        return claimedAmount;
    }
}
