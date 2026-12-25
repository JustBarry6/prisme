package com.prisme.workflow.domain.rules;

import com.prisme.workflow.ClaimStatus;
import com.prisme.workflow.domain.Actor;
import com.prisme.workflow.domain.ClaimWorkflow;

/**
 * Decides who may perform a transition. Guards only look at the actor and the workflow, never at the request input,
 * so they can also be used to compute which actions the user interface should offer.
 */
public interface TransitionGuard {

    boolean permits(ClaimWorkflow workflow, Actor actor, ClaimStatus target);

    String denialMessage();
}
