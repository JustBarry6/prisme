package com.prisme.claims.web;

import com.prisme.claims.ClaimType;
import com.prisme.shared.web.MoneyResponse;
import com.prisme.workflow.ClaimStatus;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

record ClaimResponse(
        UUID id,
        String claimNumber,
        String policyNumber,
        ClaimType type,
        ClaimType confirmedCategory,
        ClaimStatus status,
        LocalDate incidentDate,
        Instant submittedAt,
        String description,
        LocationResponse location,
        MoneyResponse claimedAmount) {

    record LocationResponse(String street, String postalCode, String city, String country) {}
}
