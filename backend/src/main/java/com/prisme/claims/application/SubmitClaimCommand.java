package com.prisme.claims.application;

import com.prisme.claims.ClaimType;
import com.prisme.claims.domain.IncidentLocation;
import java.math.BigDecimal;
import java.time.LocalDate;

public record SubmitClaimCommand(
        String policyNumber,
        ClaimType type,
        LocalDate incidentDate,
        IncidentLocation location,
        String description,
        BigDecimal claimedAmount) {}
