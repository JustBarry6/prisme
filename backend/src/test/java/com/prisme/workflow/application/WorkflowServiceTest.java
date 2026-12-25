package com.prisme.workflow.application;

import static com.prisme.workflow.domain.WorkflowFixtures.NOW;
import static com.prisme.workflow.domain.WorkflowFixtures.euros;
import static com.prisme.workflow.domain.WorkflowFixtures.submittedWorkflow;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.prisme.identity.CurrentUser;
import com.prisme.identity.Role;
import com.prisme.shared.config.MoneyProperties;
import com.prisme.shared.domain.BusinessRuleViolationException;
import com.prisme.shared.domain.ResourceNotFoundException;
import com.prisme.workflow.ClaimStatus;
import com.prisme.workflow.ClaimStatusChangedEvent;
import com.prisme.workflow.domain.ClaimWorkflow;
import com.prisme.workflow.domain.ClaimWorkflowRepository;
import com.prisme.workflow.domain.WorkflowFixtures;
import com.prisme.workflow.domain.rules.SeniorApprovalRule;
import java.time.Clock;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

@ExtendWith(MockitoExtension.class)
class WorkflowServiceTest {

    @Mock
    private ClaimWorkflowRepository repository;

    @Mock
    private ApplicationEventPublisher events;

    private WorkflowService service;
    private ClaimWorkflow workflow;

    @BeforeEach
    void setUp() {
        service = new WorkflowService(
                repository,
                WorkflowFixtures.policy(),
                new SeniorApprovalRule(WorkflowFixtures.THRESHOLD),
                new MoneyProperties(WorkflowFixtures.EUR),
                events,
                Clock.fixed(NOW, ZoneOffset.UTC));
        workflow = submittedWorkflow(euros("1000"));
    }

    @Test
    void transitionPublishesAStatusChangedEvent() {
        when(repository.findWithHistoryByClaimId(workflow.getClaimId())).thenReturn(Optional.of(workflow));

        WorkflowView view = service.transition(
                workflow.getClaimId(), new TransitionRequest(ClaimStatus.IN_REVIEW, null, null), handler());

        ArgumentCaptor<ClaimStatusChangedEvent> event = ArgumentCaptor.forClass(ClaimStatusChangedEvent.class);
        verify(events).publishEvent(event.capture());
        assertThat(event.getValue().previousStatus()).isEqualTo(ClaimStatus.SUBMITTED);
        assertThat(event.getValue().newStatus()).isEqualTo(ClaimStatus.IN_REVIEW);
        assertThat(event.getValue().occurredAt()).isEqualTo(NOW);
        assertThat(view.availableTransitions()).containsExactlyInAnyOrder(ClaimStatus.ASSESSMENT, ClaimStatus.REJECTED);
    }

    @Test
    void failedTransitionsPublishNoEvent() {
        when(repository.findWithHistoryByClaimId(workflow.getClaimId())).thenReturn(Optional.of(workflow));

        assertThatThrownBy(() -> service.transition(
                        workflow.getClaimId(), new TransitionRequest(ClaimStatus.PAID, null, null), handler()))
                .isInstanceOf(BusinessRuleViolationException.class);
        verify(events, never()).publishEvent(any());
    }

    @Test
    void customersSeeOnlyTheirOwnWorkflows() {
        when(repository.findWithHistoryByClaimId(workflow.getClaimId())).thenReturn(Optional.of(workflow));
        CurrentUser otherCustomer = new CurrentUser(UUID.randomUUID(), "other", "Other", Set.of(Role.CUSTOMER));

        assertThatThrownBy(() -> service.view(workflow.getClaimId(), otherCustomer))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void theOwnerSeesTheWorkflowWithoutActions() {
        when(repository.findWithHistoryByClaimId(workflow.getClaimId())).thenReturn(Optional.of(workflow));
        CurrentUser owner = new CurrentUser(
                workflow.getCustomerId(), "customer", WorkflowFixtures.CUSTOMER.name(), Set.of(Role.CUSTOMER));

        WorkflowView view = service.view(workflow.getClaimId(), owner);

        assertThat(view.availableTransitions()).isEmpty();
        assertThat(view.workflow().getStatus()).isEqualTo(ClaimStatus.SUBMITTED);
    }

    private static CurrentUser handler() {
        return new CurrentUser(UUID.randomUUID(), "handler", "Demo Handler", Set.of(Role.HANDLER));
    }
}
