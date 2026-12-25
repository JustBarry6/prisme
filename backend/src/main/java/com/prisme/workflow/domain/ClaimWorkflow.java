package com.prisme.workflow.domain;

import com.prisme.shared.domain.Money;
import com.prisme.workflow.ClaimStatus;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Aggregate root of the workflow context: current status, assignment, decision data and the audit history.
 * The status can only change through {@link #transition}, which enforces the {@link TransitionPolicy}.
 */
@Entity
@Table(name = "claim_workflow", schema = "workflow")
public class ClaimWorkflow {

    @Id
    private UUID claimId;

    @Column(nullable = false)
    private UUID customerId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ClaimStatus status;

    private UUID assigneeId;

    private String assigneeName;

    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name = "amount", column = @Column(name = "claimed_amount", nullable = false)),
        @AttributeOverride(name = "currency", column = @Column(name = "claimed_currency", nullable = false))
    })
    private Money claimedAmount;

    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name = "amount", column = @Column(name = "approved_amount")),
        @AttributeOverride(name = "currency", column = @Column(name = "approved_currency"))
    })
    private Money approvedAmount;

    @OneToMany(mappedBy = "workflow", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("occurredAt ASC")
    private List<StatusTransition> history = new ArrayList<>();

    @Version
    private Long version;

    protected ClaimWorkflow() {}

    private ClaimWorkflow(UUID claimId, UUID customerId, Money claimedAmount) {
        this.claimId = Objects.requireNonNull(claimId);
        this.customerId = Objects.requireNonNull(customerId);
        this.claimedAmount = Objects.requireNonNull(claimedAmount);
    }

    /** Creates the workflow of a newly submitted claim; the submission is the first entry of the history. */
    public static ClaimWorkflow start(
            UUID claimId, UUID customerId, String customerName, Money claimedAmount, Instant submittedAt) {
        ClaimWorkflow workflow = new ClaimWorkflow(claimId, customerId, claimedAmount);
        workflow.status = ClaimStatus.SUBMITTED;
        workflow.history.add(StatusTransition.record(
                workflow, null, ClaimStatus.SUBMITTED, customerId, customerName, null, submittedAt));
        return workflow;
    }

    public StatusTransition transition(TransitionCommand command, TransitionPolicy policy, Instant now) {
        policy.verify(this, command);
        ClaimStatus previous = status;
        if (command.target() == ClaimStatus.IN_REVIEW) {
            assigneeId = command.actor().id();
            assigneeName = command.actor().name();
        }
        if (command.target() == ClaimStatus.APPROVED) {
            approvedAmount = command.approvedAmount();
        }
        status = command.target();
        StatusTransition transition = StatusTransition.record(
                this,
                previous,
                status,
                command.actor().id(),
                command.actor().name(),
                command.commentText().orElse(null),
                now);
        history.add(transition);
        return transition;
    }

    public boolean isAssignedTo(UUID userId) {
        return userId.equals(assigneeId);
    }

    public boolean belongsTo(UUID userId) {
        return customerId.equals(userId);
    }

    public UUID getClaimId() {
        return claimId;
    }

    public UUID getCustomerId() {
        return customerId;
    }

    public ClaimStatus getStatus() {
        return status;
    }

    public UUID getAssigneeId() {
        return assigneeId;
    }

    public String getAssigneeName() {
        return assigneeName;
    }

    public Money getClaimedAmount() {
        return claimedAmount;
    }

    public Money getApprovedAmount() {
        return approvedAmount;
    }

    public List<StatusTransition> getHistory() {
        return Collections.unmodifiableList(history);
    }
}
