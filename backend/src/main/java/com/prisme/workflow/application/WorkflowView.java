package com.prisme.workflow.application;

import com.prisme.shared.domain.Money;
import com.prisme.workflow.ClaimStatus;
import com.prisme.workflow.domain.ClaimWorkflow;
import java.util.Set;

/**
 * The workflow as seen by one user: its state plus the transitions this user may perform.
 */
public record WorkflowView(
        ClaimWorkflow workflow, Set<ClaimStatus> availableTransitions, Money seniorApprovalThreshold) {}
