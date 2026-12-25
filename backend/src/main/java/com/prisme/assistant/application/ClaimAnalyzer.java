package com.prisme.assistant.application;

import com.prisme.claims.ClaimLookup.ClaimDetails;
import com.prisme.claims.ClaimType;
import com.prisme.documents.DocumentTextProvider.DocumentText;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Port to the language model. The use cases do not know which provider or library produces the analysis.
 */
public interface ClaimAnalyzer {

    AnalysisOutcome analyze(AnalysisInput input);

    record AnalysisInput(ClaimDetails claim, List<DocumentText> documents) {}

    /** Structured answer expected from the model. Fields the model cannot determine are null. */
    record AnalysisResult(
            String summary,
            LocalDate incidentDate,
            BigDecimal amount,
            String damageType,
            ClaimType suggestedCategory) {}

    record AnalysisOutcome(AnalysisResult result, String modelName) {}
}
