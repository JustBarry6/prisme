package com.prisme.workflow.domain.rules;

import com.prisme.shared.domain.BusinessRuleViolationException;
import com.prisme.workflow.ClaimStatus;
import com.prisme.workflow.domain.ClaimWorkflow;
import com.prisme.workflow.domain.TransitionCommand;

/**
 * A rejection must always be explained to the customer.
 */
public final class RejectionReasonRule implements TransitionRule {

    public static final String CODE = "REJECTION_REASON_REQUIRED";

    @Override
    public void check(ClaimWorkflow workflow, TransitionCommand command) {
        if (command.target() == ClaimStatus.REJECTED && command.commentText().isEmpty()) {
            throw new BusinessRuleViolationException(CODE, "Un motif est requis pour refuser un sinistre");
        }
    }
}
