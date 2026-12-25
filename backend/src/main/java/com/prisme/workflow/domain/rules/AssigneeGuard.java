package com.prisme.workflow.domain.rules;

import com.prisme.identity.Role;
import com.prisme.workflow.ClaimStatus;
import com.prisme.workflow.domain.Actor;
import com.prisme.workflow.domain.ClaimWorkflow;
import java.util.Set;

/**
 * While a claim is being reviewed or assessed, only its assigned handler can act on it. Senior handlers can take
 * over, for example to approve a claim above the approval threshold.
 */
public final class AssigneeGuard implements TransitionGuard {

    private static final Set<ClaimStatus> ASSIGNED_STATES = Set.of(ClaimStatus.IN_REVIEW, ClaimStatus.ASSESSMENT);

    @Override
    public boolean permits(ClaimWorkflow workflow, Actor actor, ClaimStatus target) {
        if (!ASSIGNED_STATES.contains(workflow.getStatus())) {
            return true;
        }
        return actor.has(Role.SENIOR_HANDLER) || workflow.isAssignedTo(actor.id());
    }

    @Override
    public String denialMessage() {
        return "Seul le gestionnaire attribué ou un gestionnaire senior peut traiter ce sinistre";
    }
}
