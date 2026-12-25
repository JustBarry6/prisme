package com.prisme.assistant.application;

import java.util.UUID;

/** Internal event of the assistant module: an analysis was requested and must be processed. */
record AnalysisRequestedEvent(UUID analysisId, UUID claimId) {}
