package com.prisme.assistant.application;

import com.prisme.assistant.domain.ClaimAnalysis;
import com.prisme.claims.ClaimType;
import com.prisme.identity.CurrentUser;
import java.util.Optional;
import java.util.UUID;

/**
 * Inbound port of the assistant module, used by the REST adapter.
 */
public interface AnalysisUseCases {

    /** Starts an analysis, or returns the running one. The analysis itself runs asynchronously. */
    ClaimAnalysis requestAnalysis(UUID claimId, CurrentUser handler);

    Optional<ClaimAnalysis> latestAnalysis(UUID claimId);

    ClaimAnalysis accept(UUID analysisId, ClaimType category, CurrentUser handler);

    ClaimAnalysis dismiss(UUID analysisId, CurrentUser handler);
}
