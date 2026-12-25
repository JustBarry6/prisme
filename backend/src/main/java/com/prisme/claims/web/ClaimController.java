package com.prisme.claims.web;

import com.prisme.claims.ClaimType;
import com.prisme.claims.application.ClaimSearchCriteria;
import com.prisme.claims.application.ClaimUseCases;
import com.prisme.identity.CurrentUserProvider;
import com.prisme.identity.SecurityExpressions;
import com.prisme.shared.web.PageResponse;
import com.prisme.shared.web.SortMapping;
import com.prisme.workflow.ClaimStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.net.URI;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Claims")
class ClaimController {

    /** Sort properties offered by the API, mapped to entity properties. */
    static final SortMapping SORTING = SortMapping.of(Map.of(
            "claimNumber", "claimNumber.value",
            "type", "type",
            "status", "status",
            "incidentDate", "incidentDate",
            "submittedAt", "submittedAt",
            "claimedAmount", "claimedAmount.amount"));

    private final ClaimUseCases claims;
    private final CurrentUserProvider currentUserProvider;
    private final ClaimWebMapper mapper;

    ClaimController(ClaimUseCases claims, CurrentUserProvider currentUserProvider, ClaimWebMapper mapper) {
        this.claims = claims;
        this.currentUserProvider = currentUserProvider;
        this.mapper = mapper;
    }

    @PostMapping("/claims")
    @PreAuthorize(SecurityExpressions.IS_CUSTOMER)
    @Operation(summary = "Submits a new claim")
    ResponseEntity<ClaimResponse> submit(@Valid @RequestBody SubmitClaimRequest request) {
        var claim = claims.submit(mapper.toCommand(request), currentUserProvider.currentUser());
        return ResponseEntity.created(URI.create("/api/v1/claims/" + claim.getId()))
                .body(mapper.toResponse(claim));
    }

    @GetMapping("/claims")
    @PreAuthorize(SecurityExpressions.IS_HANDLER)
    @Operation(summary = "Searches all claims with server side pagination, sorting and filtering")
    PageResponse<ClaimSummaryResponse> search(
            @RequestParam(required = false) ClaimStatus status,
            @RequestParam(required = false) ClaimType type,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate submittedFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate submittedTo,
            @RequestParam(required = false) BigDecimal minAmount,
            @RequestParam(required = false) BigDecimal maxAmount,
            @PageableDefault(sort = "submittedAt", direction = Sort.Direction.DESC) Pageable pageable) {
        var criteria = new ClaimSearchCriteria(status, type, submittedFrom, submittedTo, minAmount, maxAmount);
        return PageResponse.of(claims.search(criteria, SORTING.translate(pageable)), mapper::toSummary);
    }

    @GetMapping("/my/claims")
    @PreAuthorize(SecurityExpressions.IS_CUSTOMER)
    @Operation(summary = "Lists the claims of the authenticated customer")
    PageResponse<ClaimSummaryResponse> ownClaims(
            @PageableDefault(sort = "submittedAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return PageResponse.of(
                claims.findOwnClaims(currentUserProvider.currentUser(), SORTING.translate(pageable)),
                mapper::toSummary);
    }

    @GetMapping("/claims/{claimId}")
    @PreAuthorize(SecurityExpressions.IS_CUSTOMER_OR_HANDLER)
    @Operation(summary = "Returns a claim visible to the current user")
    ClaimResponse claim(@PathVariable UUID claimId) {
        return mapper.toResponse(claims.findVisibleClaim(claimId, currentUserProvider.currentUser()));
    }
}
