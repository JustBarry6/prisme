package com.prisme.workflow.application;

import com.prisme.identity.CurrentUser;
import com.prisme.shared.config.MoneyProperties;
import com.prisme.shared.domain.Money;
import com.prisme.shared.domain.ResourceNotFoundException;
import com.prisme.workflow.ClaimStatus;
import com.prisme.workflow.ClaimStatusChangedEvent;
import com.prisme.workflow.WorkflowLauncher;
import com.prisme.workflow.domain.Actor;
import com.prisme.workflow.domain.ClaimWorkflow;
import com.prisme.workflow.domain.ClaimWorkflowRepository;
import com.prisme.workflow.domain.StatusTransition;
import com.prisme.workflow.domain.TransitionCommand;
import com.prisme.workflow.domain.TransitionPolicy;
import com.prisme.workflow.domain.rules.SeniorApprovalRule;
import java.time.Clock;
import java.util.Set;
import java.util.UUID;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Use cases of the workflow: start, inspect and advance the workflow of a claim.
 */
@Service
@Transactional(readOnly = true)
class WorkflowService implements WorkflowLauncher, WorkflowUseCases {

    private static final String RESOURCE = "Suivi du sinistre";

    private final ClaimWorkflowRepository repository;
    private final TransitionPolicy policy;
    private final SeniorApprovalRule seniorApprovalRule;
    private final MoneyProperties moneyProperties;
    private final ApplicationEventPublisher events;
    private final Clock clock;

    WorkflowService(
            ClaimWorkflowRepository repository,
            TransitionPolicy policy,
            SeniorApprovalRule seniorApprovalRule,
            MoneyProperties moneyProperties,
            ApplicationEventPublisher events,
            Clock clock) {
        this.repository = repository;
        this.policy = policy;
        this.seniorApprovalRule = seniorApprovalRule;
        this.moneyProperties = moneyProperties;
        this.events = events;
        this.clock = clock;
    }

    @Override
    @Transactional
    public void startWorkflow(NewClaimWorkflow newWorkflow) {
        repository.save(ClaimWorkflow.start(
                newWorkflow.claimId(),
                newWorkflow.customerId(),
                newWorkflow.customerName(),
                newWorkflow.claimedAmount(),
                newWorkflow.submittedAt()));
    }

    @Override
    public WorkflowView view(UUID claimId, CurrentUser user) {
        ClaimWorkflow workflow = findVisible(claimId, user);
        return toView(workflow, user);
    }

    @Override
    @Transactional
    public WorkflowView transition(UUID claimId, TransitionRequest request, CurrentUser user) {
        ClaimWorkflow workflow = findVisible(claimId, user);
        Money approvedAmount = request.approvedAmount() == null
                ? null
                : Money.of(request.approvedAmount(), moneyProperties.currency());
        TransitionCommand command =
                new TransitionCommand(request.targetStatus(), Actor.from(user), request.comment(), approvedAmount);

        StatusTransition transition = workflow.transition(command, policy, clock.instant());

        events.publishEvent(new ClaimStatusChangedEvent(
                claimId, transition.getFromStatus(), transition.getToStatus(), transition.getOccurredAt()));
        return toView(workflow, user);
    }

    private WorkflowView toView(ClaimWorkflow workflow, CurrentUser user) {
        Set<ClaimStatus> available = policy.availableTargets(workflow, Actor.from(user));
        return new WorkflowView(workflow, available, seniorApprovalRule.threshold());
    }

    private ClaimWorkflow findVisible(UUID claimId, CurrentUser user) {
        return repository
                .findWithHistoryByClaimId(claimId)
                .filter(workflow -> user.isHandler() || workflow.belongsTo(user.id()))
                .orElseThrow(() -> new ResourceNotFoundException(RESOURCE, claimId));
    }
}
