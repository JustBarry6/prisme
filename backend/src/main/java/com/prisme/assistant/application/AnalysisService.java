package com.prisme.assistant.application;

import com.prisme.assistant.application.ClaimAnalyzer.AnalysisOutcome;
import com.prisme.assistant.domain.ClaimAnalysis;
import com.prisme.assistant.domain.ClaimAnalysisRepository;
import com.prisme.assistant.domain.ExtractedFields;
import com.prisme.claims.ClaimCategorization;
import com.prisme.claims.ClaimLookup;
import com.prisme.claims.ClaimType;
import com.prisme.identity.CurrentUser;
import com.prisme.shared.domain.ResourceNotFoundException;
import java.time.Clock;
import java.util.Optional;
import java.util.UUID;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
class AnalysisService implements AnalysisUseCases {

    static final int MAX_SUMMARY_LENGTH = 4000;
    static final int MAX_FAILURE_REASON_LENGTH = 1000;
    private static final String CLAIM_RESOURCE = "Sinistre";
    private static final String ANALYSIS_RESOURCE = "Analyse";

    private final ClaimAnalysisRepository repository;
    private final ClaimLookup claimLookup;
    private final ClaimCategorization claimCategorization;
    private final ApplicationEventPublisher events;
    private final Clock clock;

    AnalysisService(
            ClaimAnalysisRepository repository,
            ClaimLookup claimLookup,
            ClaimCategorization claimCategorization,
            ApplicationEventPublisher events,
            Clock clock) {
        this.repository = repository;
        this.claimLookup = claimLookup;
        this.claimCategorization = claimCategorization;
        this.events = events;
        this.clock = clock;
    }

    @Override
    @Transactional
    public ClaimAnalysis requestAnalysis(UUID claimId, CurrentUser handler) {
        claimLookup.findDetails(claimId).orElseThrow(() -> new ResourceNotFoundException(CLAIM_RESOURCE, claimId));
        Optional<ClaimAnalysis> running =
                repository.findFirstByClaimIdOrderByRequestedAtDesc(claimId).filter(ClaimAnalysis::isPending);
        if (running.isPresent()) {
            return running.get();
        }
        ClaimAnalysis analysis = repository.save(ClaimAnalysis.request(claimId, handler.id(), clock.instant()));
        events.publishEvent(new AnalysisRequestedEvent(analysis.getId(), claimId));
        return analysis;
    }

    @Override
    public Optional<ClaimAnalysis> latestAnalysis(UUID claimId) {
        return repository.findFirstByClaimIdOrderByRequestedAtDesc(claimId);
    }

    @Override
    @Transactional
    public ClaimAnalysis accept(UUID analysisId, ClaimType category, CurrentUser handler) {
        ClaimAnalysis analysis = find(analysisId);
        analysis.accept(category, handler.id(), clock.instant());
        claimCategorization.confirmCategory(analysis.getClaimId(), category);
        return analysis;
    }

    @Override
    @Transactional
    public ClaimAnalysis dismiss(UUID analysisId, CurrentUser handler) {
        ClaimAnalysis analysis = find(analysisId);
        analysis.dismiss(handler.id(), clock.instant());
        return analysis;
    }

    @Transactional
    void complete(UUID analysisId, AnalysisOutcome outcome) {
        var result = outcome.result();
        find(analysisId)
                .complete(
                        truncate(result.summary(), MAX_SUMMARY_LENGTH),
                        new ExtractedFields(result.incidentDate(), result.amount(), result.damageType()),
                        result.suggestedCategory(),
                        outcome.modelName(),
                        clock.instant());
    }

    @Transactional
    void fail(UUID analysisId, String reason) {
        find(analysisId).fail(truncate(reason, MAX_FAILURE_REASON_LENGTH), clock.instant());
    }

    private ClaimAnalysis find(UUID analysisId) {
        return repository
                .findById(analysisId)
                .orElseThrow(() -> new ResourceNotFoundException(ANALYSIS_RESOURCE, analysisId));
    }

    private static String truncate(String text, int maxLength) {
        if (text == null || text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, maxLength);
    }
}
