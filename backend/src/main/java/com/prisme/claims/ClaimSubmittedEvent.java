package com.prisme.claims;

import com.prisme.shared.domain.Money;
import java.time.Instant;
import java.util.UUID;

/**
 * Published when a customer has submitted a new claim.
 */
public record ClaimSubmittedEvent(
        UUID claimId, String claimNumber, ClaimType type, Money claimedAmount, Instant submittedAt) {}
