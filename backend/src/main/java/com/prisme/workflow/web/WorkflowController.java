package com.prisme.workflow.web;

import com.prisme.identity.CurrentUserProvider;
import com.prisme.identity.SecurityExpressions;
import com.prisme.workflow.application.WorkflowUseCases;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/claims/{claimId}")
@Tag(name = "Workflow")
class WorkflowController {

    private final WorkflowUseCases workflow;
    private final CurrentUserProvider currentUserProvider;
    private final WorkflowWebMapper mapper;

    WorkflowController(WorkflowUseCases workflow, CurrentUserProvider currentUserProvider, WorkflowWebMapper mapper) {
        this.workflow = workflow;
        this.currentUserProvider = currentUserProvider;
        this.mapper = mapper;
    }

    @GetMapping("/workflow")
    @PreAuthorize(SecurityExpressions.IS_CUSTOMER_OR_HANDLER)
    @Operation(summary = "Current workflow state, history and the transitions available to the current user")
    WorkflowResponse workflow(@PathVariable UUID claimId) {
        return mapper.toResponse(workflow.view(claimId, currentUserProvider.currentUser()));
    }

    @PostMapping("/transitions")
    @PreAuthorize(SecurityExpressions.IS_HANDLER)
    @Operation(summary = "Moves the claim to another status, validated by the workflow rules")
    WorkflowResponse transition(@PathVariable UUID claimId, @Valid @RequestBody TransitionRequestBody body) {
        return mapper.toResponse(
                workflow.transition(claimId, mapper.toRequest(body), currentUserProvider.currentUser()));
    }
}
