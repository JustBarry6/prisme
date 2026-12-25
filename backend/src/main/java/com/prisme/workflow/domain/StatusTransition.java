package com.prisme.workflow.domain;

import com.prisme.shared.domain.Ids;
import com.prisme.workflow.ClaimStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

/**
 * Audit entry for one status change: who changed the status, when, from which state to which state and why.
 * Entries are immutable; the actor name is stored as it was at the time of the change.
 */
@Entity
@Table(name = "status_transition", schema = "workflow")
public class StatusTransition {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "claim_id")
    private ClaimWorkflow workflow;

    @Enumerated(EnumType.STRING)
    private ClaimStatus fromStatus;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ClaimStatus toStatus;

    @Column(nullable = false)
    private UUID actorId;

    @Column(nullable = false)
    private String actorName;

    private String comment;

    @Column(nullable = false)
    private Instant occurredAt;

    protected StatusTransition() {}

    static StatusTransition record(
            ClaimWorkflow workflow,
            ClaimStatus fromStatus,
            ClaimStatus toStatus,
            UUID actorId,
            String actorName,
            String comment,
            Instant occurredAt) {
        StatusTransition transition = new StatusTransition();
        transition.id = Ids.newId();
        transition.workflow = workflow;
        transition.fromStatus = fromStatus;
        transition.toStatus = toStatus;
        transition.actorId = actorId;
        transition.actorName = actorName;
        transition.comment = comment;
        transition.occurredAt = occurredAt;
        return transition;
    }

    public UUID getId() {
        return id;
    }

    public ClaimStatus getFromStatus() {
        return fromStatus;
    }

    public ClaimStatus getToStatus() {
        return toStatus;
    }

    public UUID getActorId() {
        return actorId;
    }

    public String getActorName() {
        return actorName;
    }

    public String getComment() {
        return comment;
    }

    public Instant getOccurredAt() {
        return occurredAt;
    }
}
