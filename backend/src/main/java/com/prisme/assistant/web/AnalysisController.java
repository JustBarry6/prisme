package com.prisme.assistant.web;

import com.prisme.assistant.application.AnalysisUseCases;
import com.prisme.assistant.domain.AnalysisStatus;
import com.prisme.assistant.domain.ClaimAnalysis;
import com.prisme.claims.ClaimType;
import com.prisme.identity.CurrentUserProvider;
import com.prisme.identity.SecurityExpressions;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Assistant")
@PreAuthorize(SecurityExpressions.IS_HANDLER)
class AnalysisController {

    private final AnalysisUseCases analyses;
    private final CurrentUserProvider currentUserProvider;

    AnalysisController(AnalysisUseCases analyses, CurrentUserProvider currentUserProvider) {
        this.analyses = analyses;
        this.currentUserProvider = currentUserProvider;
    }

    @PostMapping("/claims/{claimId}/analyses")
    @Operation(summary = "Requests an analysis of the claim; it runs in the background")
    ResponseEntity<AnalysisResponse> request(@PathVariable UUID claimId) {
        ClaimAnalysis analysis = analyses.requestAnalysis(claimId, currentUserProvider.currentUser());
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(AnalysisResponse.from(analysis));
    }

    @GetMapping("/claims/{claimId}/analyses/latest")
    @Operation(summary = "Returns the latest analysis of the claim")
    ResponseEntity<AnalysisResponse> latest(@PathVariable UUID claimId) {
        return analyses.latestAnalysis(claimId)
                .map(AnalysisResponse::from)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    @PostMapping("/analyses/{analysisId}/accept")
    @Operation(summary = "Accepts the suggestion and confirms the claim category")
    AnalysisResponse accept(@PathVariable UUID analysisId, @Valid @RequestBody AcceptRequest request) {
        return AnalysisResponse.from(
                analyses.accept(analysisId, request.category(), currentUserProvider.currentUser()));
    }

    @PostMapping("/analyses/{analysisId}/dismiss")
    @Operation(summary = "Dismisses the suggestion")
    AnalysisResponse dismiss(@PathVariable UUID analysisId) {
        return AnalysisResponse.from(analyses.dismiss(analysisId, currentUserProvider.currentUser()));
    }

    record AcceptRequest(@NotNull ClaimType category) {}

    record AnalysisResponse(
            UUID id,
            UUID claimId,
            AnalysisStatus status,
            String summary,
            LocalDate extractedIncidentDate,
            BigDecimal extractedAmount,
            String extractedDamageType,
            ClaimType suggestedCategory,
            ClaimType acceptedCategory,
            String modelName,
            String failureReason,
            Instant requestedAt,
            Instant completedAt) {

        static AnalysisResponse from(ClaimAnalysis analysis) {
            var fields = analysis.getExtractedFields();
            return new AnalysisResponse(
                    analysis.getId(),
                    analysis.getClaimId(),
                    analysis.getStatus(),
                    analysis.getSummary(),
                    fields == null ? null : fields.incidentDate(),
                    fields == null ? null : fields.amount(),
                    fields == null ? null : fields.damageType(),
                    analysis.getSuggestedCategory(),
                    analysis.getAcceptedCategory(),
                    analysis.getModelName(),
                    analysis.getFailureReason(),
                    analysis.getRequestedAt(),
                    analysis.getCompletedAt());
        }
    }
}
