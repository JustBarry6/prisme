package com.prisme.workflow.domain.rules;

import com.prisme.workflow.domain.ClaimWorkflow;
import com.prisme.workflow.domain.TransitionCommand;

/**
 * Business rule that validates the input of a transition (reason, amounts, approval limits).
 * Implementations throw a {@link com.prisme.shared.domain.BusinessRuleViolationException} when violated.
 */
public interface TransitionRule {

    void check(ClaimWorkflow workflow, TransitionCommand command);
}
