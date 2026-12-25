/**
 * Claim workflow: the state machine, its business rules and the audit history of every status change.
 * Public API: {@link com.prisme.workflow.WorkflowLauncher}, {@link com.prisme.workflow.ClaimStatus}
 * and {@link com.prisme.workflow.ClaimStatusChangedEvent}.
 */
@ApplicationModule(displayName = "Workflow")
package com.prisme.workflow;

import org.springframework.modulith.ApplicationModule;
