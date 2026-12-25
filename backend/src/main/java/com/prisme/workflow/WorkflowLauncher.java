package com.prisme.workflow;

import com.prisme.shared.domain.Money;
import java.time.Instant;
import java.util.UUID;

/**
 * Starts the workflow of a newly submitted claim. Called synchronously so that a claim never exists without its
 * workflow. In a distributed setup this call would become a "ClaimSubmitted" message.
 */
public interface WorkflowLauncher {

    void startWorkflow(NewClaimWorkflow newWorkflow);

    record NewClaimWorkflow(
            UUID claimId, UUID customerId, String customerName, Money claimedAmount, Instant submittedAt) {}
}
