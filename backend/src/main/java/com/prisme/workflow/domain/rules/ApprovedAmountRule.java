package com.prisme.workflow.domain.rules;

import com.prisme.shared.domain.BusinessRuleViolationException;
import com.prisme.shared.domain.Money;
import com.prisme.workflow.ClaimStatus;
import com.prisme.workflow.domain.ClaimWorkflow;
import com.prisme.workflow.domain.TransitionCommand;

/**
 * An approval needs a positive approved amount that does not exceed the claimed amount.
 */
public final class ApprovedAmountRule implements TransitionRule {

    public static final String CODE_REQUIRED = "APPROVED_AMOUNT_REQUIRED";
    public static final String CODE_EXCEEDS_CLAIM = "APPROVED_AMOUNT_EXCEEDS_CLAIM";

    @Override
    public void check(ClaimWorkflow workflow, TransitionCommand command) {
        if (command.target() != ClaimStatus.APPROVED) {
            return;
        }
        Money approved = command.approvedAmountValue()
                .filter(amount -> !amount.isZero())
                .orElseThrow(() -> new BusinessRuleViolationException(
                        CODE_REQUIRED, "Un montant accordé positif est requis pour accepter un sinistre"));
        if (approved.isGreaterThan(workflow.getClaimedAmount())) {
            throw new BusinessRuleViolationException(
                    CODE_EXCEEDS_CLAIM, "Le montant accordé ne doit pas dépasser le montant réclamé");
        }
    }
}
