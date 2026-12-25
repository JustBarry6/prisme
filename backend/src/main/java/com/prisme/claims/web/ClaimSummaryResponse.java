package com.prisme.claims.web;

import com.prisme.claims.ClaimType;
import com.prisme.shared.web.MoneyResponse;
import com.prisme.workflow.ClaimStatus;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/** Row of the claim lists. */
record ClaimSummaryResponse(
        UUID id,
        String claimNumber,
        ClaimType type,
        ClaimStatus status,
        LocalDate incidentDate,
        Instant submittedAt,
        MoneyResponse claimedAmount) {}
