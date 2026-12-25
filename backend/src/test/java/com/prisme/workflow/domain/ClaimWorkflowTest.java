package com.prisme.workflow.domain;

import static com.prisme.workflow.domain.WorkflowFixtures.ADMIN;
import static com.prisme.workflow.domain.WorkflowFixtures.CUSTOMER;
import static com.prisme.workflow.domain.WorkflowFixtures.HANDLER;
import static com.prisme.workflow.domain.WorkflowFixtures.NOW;
import static com.prisme.workflow.domain.WorkflowFixtures.OTHER_HANDLER;
import static com.prisme.workflow.domain.WorkflowFixtures.SENIOR;
import static com.prisme.workflow.domain.WorkflowFixtures.euros;
import static com.prisme.workflow.domain.WorkflowFixtures.policy;
import static com.prisme.workflow.domain.WorkflowFixtures.submittedWorkflow;
import static com.prisme.workflow.domain.WorkflowFixtures.workflowIn;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.prisme.shared.domain.BusinessRuleViolationException;
import com.prisme.shared.domain.Money;
import com.prisme.shared.domain.OperationNotPermittedException;
import com.prisme.workflow.ClaimStatus;
import com.prisme.workflow.domain.rules.ApprovedAmountRule;
import com.prisme.workflow.domain.rules.RejectionReasonRule;
import com.prisme.workflow.domain.rules.SeniorApprovalRule;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class ClaimWorkflowTest {

    private static final Money SMALL_CLAIM = euros("2500");
    private static final Money LARGE_CLAIM = euros("25000");

    private final TransitionPolicy policy = policy();

    @Test
    void startsInSubmittedWithTheSubmissionAsFirstHistoryEntry() {
        ClaimWorkflow workflow = submittedWorkflow(SMALL_CLAIM);

        assertThat(workflow.getStatus()).isEqualTo(ClaimStatus.SUBMITTED);
        assertThat(workflow.getHistory()).singleElement().satisfies(entry -> {
            assertThat(entry.getFromStatus()).isNull();
            assertThat(entry.getToStatus()).isEqualTo(ClaimStatus.SUBMITTED);
            assertThat(entry.getActorName()).isEqualTo(CUSTOMER.name());
        });
    }

    @Test
    void takingAClaimIntoReviewAssignsTheHandler() {
        ClaimWorkflow workflow = submittedWorkflow(SMALL_CLAIM);

        workflow.transition(command(ClaimStatus.IN_REVIEW, HANDLER), policy, NOW);

        assertThat(workflow.getStatus()).isEqualTo(ClaimStatus.IN_REVIEW);
        assertThat(workflow.isAssignedTo(HANDLER.id())).isTrue();
        assertThat(workflow.getAssigneeName()).isEqualTo(HANDLER.name());
    }

    @Test
    void recordsEveryTransitionInTheHistory() {
        ClaimWorkflow workflow = workflowIn(ClaimStatus.PAID, SMALL_CLAIM);

        assertThat(workflow.getHistory())
                .extracting(StatusTransition::getToStatus)
                .containsExactly(
                        ClaimStatus.SUBMITTED,
                        ClaimStatus.IN_REVIEW,
                        ClaimStatus.ASSESSMENT,
                        ClaimStatus.APPROVED,
                        ClaimStatus.PAID);
    }

    @Nested
    class StateMachine {

        @Test
        void paidIsOnlyPossibleAfterApproval() {
            ClaimWorkflow workflow = workflowIn(ClaimStatus.ASSESSMENT, SMALL_CLAIM);

            assertThatThrownBy(() -> workflow.transition(command(ClaimStatus.PAID, HANDLER), policy, NOW))
                    .isInstanceOf(BusinessRuleViolationException.class)
                    .extracting("code")
                    .isEqualTo(TransitionPolicy.INVALID_TRANSITION_CODE);
        }

        @Test
        void stepsCannotBeSkipped() {
            ClaimWorkflow workflow = submittedWorkflow(SMALL_CLAIM);

            assertThatThrownBy(() -> workflow.transition(approve(HANDLER, SMALL_CLAIM), policy, NOW))
                    .isInstanceOf(BusinessRuleViolationException.class);
        }

        @ParameterizedTest
        @EnumSource(
                value = ClaimStatus.class,
                names = {"REJECTED", "PAID"})
        void terminalStatesHaveNoTransitions(ClaimStatus terminal) {
            assertThat(terminal.isTerminal()).isTrue();
            assertThat(terminal.allowedTargets()).isEmpty();
        }
    }

    @Nested
    class Guards {

        @Test
        void customersCannotChangeTheStatus() {
            ClaimWorkflow workflow = submittedWorkflow(SMALL_CLAIM);

            assertThatThrownBy(() -> workflow.transition(command(ClaimStatus.IN_REVIEW, CUSTOMER), policy, NOW))
                    .isInstanceOf(OperationNotPermittedException.class);
        }

        @Test
        void administratorsCannotChangeTheStatus() {
            ClaimWorkflow workflow = submittedWorkflow(SMALL_CLAIM);

            assertThatThrownBy(() -> workflow.transition(command(ClaimStatus.IN_REVIEW, ADMIN), policy, NOW))
                    .isInstanceOf(OperationNotPermittedException.class);
        }

        @Test
        void onlyTheAssigneeCanAdvanceAClaimInReview() {
            ClaimWorkflow workflow = workflowIn(ClaimStatus.IN_REVIEW, SMALL_CLAIM);

            assertThatThrownBy(() -> workflow.transition(command(ClaimStatus.ASSESSMENT, OTHER_HANDLER), policy, NOW))
                    .isInstanceOf(OperationNotPermittedException.class);
        }

        @Test
        void seniorHandlersCanTakeOverAssignedClaims() {
            ClaimWorkflow workflow = workflowIn(ClaimStatus.IN_REVIEW, SMALL_CLAIM);

            workflow.transition(command(ClaimStatus.ASSESSMENT, SENIOR), policy, NOW);

            assertThat(workflow.getStatus()).isEqualTo(ClaimStatus.ASSESSMENT);
        }

        @Test
        void availableTransitionsDependOnTheActor() {
            ClaimWorkflow workflow = workflowIn(ClaimStatus.ASSESSMENT, SMALL_CLAIM);

            assertThat(policy.availableTargets(workflow, HANDLER))
                    .containsExactlyInAnyOrder(ClaimStatus.APPROVED, ClaimStatus.REJECTED);
            assertThat(policy.availableTargets(workflow, OTHER_HANDLER)).isEmpty();
            assertThat(policy.availableTargets(workflow, CUSTOMER)).isEmpty();
        }
    }

    @Nested
    class Rules {

        @Test
        void rejectionRequiresAReason() {
            ClaimWorkflow workflow = workflowIn(ClaimStatus.IN_REVIEW, SMALL_CLAIM);

            assertThatThrownBy(() -> workflow.transition(
                            new TransitionCommand(ClaimStatus.REJECTED, HANDLER, "   ", null), policy, NOW))
                    .isInstanceOf(BusinessRuleViolationException.class)
                    .extracting("code")
                    .isEqualTo(RejectionReasonRule.CODE);
        }

        @Test
        void rejectionStoresTheReason() {
            ClaimWorkflow workflow = workflowIn(ClaimStatus.IN_REVIEW, SMALL_CLAIM);

            workflow.transition(
                    new TransitionCommand(ClaimStatus.REJECTED, HANDLER, " Not covered by the policy ", null),
                    policy,
                    NOW);

            assertThat(workflow.getHistory().getLast().getComment()).isEqualTo("Not covered by the policy");
        }

        @Test
        void approvalRequiresAnAmount() {
            ClaimWorkflow workflow = workflowIn(ClaimStatus.ASSESSMENT, SMALL_CLAIM);

            assertThatThrownBy(() -> workflow.transition(command(ClaimStatus.APPROVED, HANDLER), policy, NOW))
                    .extracting("code")
                    .isEqualTo(ApprovedAmountRule.CODE_REQUIRED);
        }

        @Test
        void approvedAmountCannotExceedTheClaimedAmount() {
            ClaimWorkflow workflow = workflowIn(ClaimStatus.ASSESSMENT, SMALL_CLAIM);

            assertThatThrownBy(() -> workflow.transition(approve(HANDLER, euros("2500.01")), policy, NOW))
                    .extracting("code")
                    .isEqualTo(ApprovedAmountRule.CODE_EXCEEDS_CLAIM);
        }

        @Test
        void approvalAboveTheThresholdNeedsASeniorHandler() {
            ClaimWorkflow workflow = workflowIn(ClaimStatus.ASSESSMENT, LARGE_CLAIM);

            assertThatThrownBy(() -> workflow.transition(approve(HANDLER, euros("10000.01")), policy, NOW))
                    .extracting("code")
                    .isEqualTo(SeniorApprovalRule.CODE);
        }

        @Test
        void approvalExactlyAtTheThresholdIsAllowedForHandlers() {
            ClaimWorkflow workflow = workflowIn(ClaimStatus.ASSESSMENT, LARGE_CLAIM);

            workflow.transition(approve(HANDLER, euros("10000")), policy, NOW);

            assertThat(workflow.getStatus()).isEqualTo(ClaimStatus.APPROVED);
            assertThat(workflow.getApprovedAmount()).isEqualTo(euros("10000"));
        }

        @Test
        void seniorHandlersCanApproveAboveTheThreshold() {
            ClaimWorkflow workflow = workflowIn(ClaimStatus.ASSESSMENT, LARGE_CLAIM);

            workflow.transition(approve(SENIOR, LARGE_CLAIM), policy, NOW);

            assertThat(workflow.getStatus()).isEqualTo(ClaimStatus.APPROVED);
        }
    }

    private static TransitionCommand command(ClaimStatus target, Actor actor) {
        return new TransitionCommand(target, actor, null, null);
    }

    private static TransitionCommand approve(Actor actor, Money amount) {
        return new TransitionCommand(ClaimStatus.APPROVED, actor, null, amount);
    }
}
