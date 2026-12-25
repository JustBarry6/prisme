package com.prisme.workflow.domain;

import com.prisme.identity.Role;
import com.prisme.shared.domain.Money;
import com.prisme.workflow.ClaimStatus;
import com.prisme.workflow.domain.rules.ApprovedAmountRule;
import com.prisme.workflow.domain.rules.AssigneeGuard;
import com.prisme.workflow.domain.rules.HandlerRoleGuard;
import com.prisme.workflow.domain.rules.RejectionReasonRule;
import com.prisme.workflow.domain.rules.SeniorApprovalRule;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Currency;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Test data builders for the workflow domain.
 */
public final class WorkflowFixtures {

    public static final Currency EUR = Currency.getInstance("EUR");
    public static final Money THRESHOLD = euros("10000");
    public static final Instant NOW = Instant.parse("2026-11-20T10:00:00Z");

    public static final Actor CUSTOMER = actor("Demo Customer", Role.CUSTOMER);
    public static final Actor HANDLER = actor("Demo Handler", Role.HANDLER);
    public static final Actor OTHER_HANDLER = actor("Other Handler", Role.HANDLER);
    public static final Actor SENIOR = actor("Demo Senior", Role.HANDLER, Role.SENIOR_HANDLER);
    public static final Actor ADMIN = actor("Demo Admin", Role.ADMIN);

    private WorkflowFixtures() {}

    public static Money euros(String amount) {
        return Money.of(new BigDecimal(amount), EUR);
    }

    public static Actor actor(String name, Role... roles) {
        return new Actor(UUID.randomUUID(), name, Set.of(roles));
    }

    public static TransitionPolicy policy() {
        return new TransitionPolicy(
                List.of(new HandlerRoleGuard(), new AssigneeGuard()),
                List.of(new RejectionReasonRule(), new ApprovedAmountRule(), new SeniorApprovalRule(THRESHOLD)));
    }

    public static ClaimWorkflow submittedWorkflow(Money claimedAmount) {
        return ClaimWorkflow.start(UUID.randomUUID(), CUSTOMER.id(), CUSTOMER.name(), claimedAmount, NOW);
    }

    /** Workflow moved to the given status along the happy path, assigned to {@link #HANDLER}. */
    public static ClaimWorkflow workflowIn(ClaimStatus status, Money claimedAmount) {
        ClaimWorkflow workflow = submittedWorkflow(claimedAmount);
        TransitionPolicy policy = policy();
        List<ClaimStatus> path =
                List.of(ClaimStatus.IN_REVIEW, ClaimStatus.ASSESSMENT, ClaimStatus.APPROVED, ClaimStatus.PAID);
        for (ClaimStatus step : path) {
            if (workflow.getStatus() == status) {
                break;
            }
            Actor actor = step == ClaimStatus.APPROVED && claimedAmount.isGreaterThan(THRESHOLD) ? SENIOR : HANDLER;
            Money approved = step == ClaimStatus.APPROVED ? claimedAmount : null;
            workflow.transition(new TransitionCommand(step, actor, null, approved), policy, NOW);
        }
        return workflow;
    }
}
