package com.prisme.workflow.domain.rules;

import com.prisme.identity.Role;
import com.prisme.workflow.ClaimStatus;
import com.prisme.workflow.domain.Actor;
import com.prisme.workflow.domain.ClaimWorkflow;

/**
 * Only claim handlers can move a claim through the workflow. Senior handlers hold the handler role as well.
 */
public final class HandlerRoleGuard implements TransitionGuard {

    @Override
    public boolean permits(ClaimWorkflow workflow, Actor actor, ClaimStatus target) {
        return actor.has(Role.HANDLER);
    }

    @Override
    public String denialMessage() {
        return "Seuls les gestionnaires peuvent changer le statut d’un sinistre";
    }
}
