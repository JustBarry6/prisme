package com.prisme.assistant.application;

import com.prisme.assistant.application.ClaimAnalyzer.AnalysisInput;
import com.prisme.claims.ClaimLookup;
import com.prisme.documents.DocumentTextProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Runs requested analyses in the background. The model call happens outside of any database transaction, because it
 * can take many seconds; the result is stored in a short transaction afterwards.
 */
@Component
class AnalysisWorker {

    private static final Logger LOG = LoggerFactory.getLogger(AnalysisWorker.class);

    /** Shown to the handler; the technical cause is only written to the log. */
    private static final String FAILURE_REASON =
            "le modèle d’IA n’a pas pu répondre. Réessayez plus tard ou contactez un administrateur.";

    private final AnalysisService analysisService;
    private final ClaimAnalyzer analyzer;
    private final ClaimLookup claimLookup;
    private final DocumentTextProvider documentTexts;

    AnalysisWorker(
            AnalysisService analysisService,
            ClaimAnalyzer analyzer,
            ClaimLookup claimLookup,
            DocumentTextProvider documentTexts) {
        this.analysisService = analysisService;
        this.analyzer = analyzer;
        this.claimLookup = claimLookup;
        this.documentTexts = documentTexts;
    }

    @Async
    @TransactionalEventListener
    void on(AnalysisRequestedEvent event) {
        try {
            var claim = claimLookup.findDetails(event.claimId()).orElseThrow();
            var outcome = analyzer.analyze(new AnalysisInput(claim, documentTexts.extractTexts(event.claimId())));
            analysisService.complete(event.analysisId(), outcome);
        } catch (RuntimeException exception) {
            LOG.warn("Analysis {} of claim {} failed", event.analysisId(), event.claimId(), exception);
            analysisService.fail(event.analysisId(), FAILURE_REASON);
        }
    }
}
