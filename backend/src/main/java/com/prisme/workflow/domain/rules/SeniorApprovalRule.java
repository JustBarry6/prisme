package com.prisme.workflow.domain.rules;

import com.prisme.identity.Role;
import com.prisme.shared.domain.BusinessRuleViolationException;
import com.prisme.shared.domain.Money;
import com.prisme.workflow.ClaimStatus;
import com.prisme.workflow.domain.ClaimWorkflow;
import com.prisme.workflow.domain.TransitionCommand;
import java.util.Objects;

/**
 * Approvals above the configured threshold need a senior handler (four eyes principle for large amounts).
 */
public final class SeniorApprovalRule implements TransitionRule {

    public static final String CODE = "SENIOR_APPROVAL_REQUIRED";

    private final Money threshold;

    public SeniorApprovalRule(Money threshold) {
        this.threshold = Objects.requireNonNull(threshold);
    }

    @Override
    public void check(ClaimWorkflow workflow, TransitionCommand command) {
        if (command.target() != ClaimStatus.APPROVED || command.actor().has(Role.SENIOR_HANDLER)) {
            return;
        }
        boolean aboveThreshold = command.approvedAmountValue()
                .map(amount -> amount.isGreaterThan(threshold))
                .orElse(false);
        if (aboveThreshold) {
            throw new BusinessRuleViolationException(
                    CODE,
                    "Au-delà de %s %s, l’accord d’un gestionnaire senior est requis"
                            .formatted(threshold.amount(), threshold.currency().getCurrencyCode()));
        }
    }

    public Money threshold() {
        return threshold;
    }
}
