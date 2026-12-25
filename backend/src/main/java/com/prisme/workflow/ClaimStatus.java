package com.prisme.workflow;

import java.util.Set;

/**
 * Lifecycle states of a claim. The allowed transitions form the state machine of the workflow.
 */
public enum ClaimStatus {
    SUBMITTED("Déclaré"),
    IN_REVIEW("En examen"),
    ASSESSMENT("En expertise"),
    APPROVED("Accepté"),
    REJECTED("Refusé"),
    PAID("Payé");

    private final String label;

    ClaimStatus(String label) {
        this.label = label;
    }

    /** French name shown to users, identical to the labels of the frontend. */
    public String label() {
        return label;
    }

    /** States reachable from this state, independent of who performs the transition. */
    public Set<ClaimStatus> allowedTargets() {
        return switch (this) {
            case SUBMITTED -> Set.of(IN_REVIEW);
            case IN_REVIEW -> Set.of(ASSESSMENT, REJECTED);
            case ASSESSMENT -> Set.of(APPROVED, REJECTED);
            case APPROVED -> Set.of(PAID);
            case REJECTED, PAID -> Set.of();
        };
    }

    public boolean canTransitionTo(ClaimStatus target) {
        return allowedTargets().contains(target);
    }

    public boolean isTerminal() {
        return allowedTargets().isEmpty();
    }
}
