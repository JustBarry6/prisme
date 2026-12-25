package com.prisme.reporting.application;

import com.prisme.claims.ClaimSubmittedEvent;
import com.prisme.reporting.domain.ClaimReportEntry;
import com.prisme.reporting.domain.ClaimReportRepository;
import com.prisme.workflow.ClaimStatusChangedEvent;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

/**
 * Builds the reporting read model from domain events (CQRS style read side).
 */
@Component
class ReportingProjection {

    private final ClaimReportRepository repository;

    ReportingProjection(ClaimReportRepository repository) {
        this.repository = repository;
    }

    @ApplicationModuleListener
    void on(ClaimSubmittedEvent event) {
        repository.save(ClaimReportEntry.submitted(
                event.claimId(), event.type(), event.claimedAmount().amount(), event.submittedAt()));
    }

    @ApplicationModuleListener
    void on(ClaimStatusChangedEvent event) {
        repository
                .findById(event.claimId())
                .ifPresent(entry -> entry.statusChanged(event.newStatus(), event.occurredAt()));
    }
}
