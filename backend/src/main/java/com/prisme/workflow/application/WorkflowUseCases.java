package com.prisme.workflow.application;

import com.prisme.identity.CurrentUser;
import java.util.UUID;

/**
 * Inbound port of the workflow module, used by the REST adapter.
 */
public interface WorkflowUseCases {

    WorkflowView view(UUID claimId, CurrentUser user);

    WorkflowView transition(UUID claimId, TransitionRequest request, CurrentUser user);
}
