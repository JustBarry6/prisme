package com.prisme.claims.application;

import com.prisme.claims.domain.ClaimRepository;
import com.prisme.workflow.ClaimStatusChangedEvent;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

/**
 * Keeps the status column of the claims table in sync with the workflow, so the claim list can filter by status
 * without querying another module. Runs asynchronously after the workflow transaction has committed.
 */
@Component
class ClaimStatusProjection {

    private final ClaimRepository repository;

    ClaimStatusProjection(ClaimRepository repository) {
        this.repository = repository;
    }

    @ApplicationModuleListener
    void on(ClaimStatusChangedEvent event) {
        repository.findById(event.claimId()).ifPresent(claim -> claim.updateStatus(event.newStatus()));
    }
}
