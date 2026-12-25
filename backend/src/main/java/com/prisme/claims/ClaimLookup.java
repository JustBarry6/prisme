package com.prisme.claims;

import com.prisme.shared.domain.Money;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

/**
 * Read access to claims for other modules. Returns a copy of the data, never the entity itself.
 */
public interface ClaimLookup {

    Optional<ClaimDetails> findDetails(UUID claimId);

    record ClaimDetails(
            UUID claimId,
            String claimNumber,
            UUID customerId,
            ClaimType type,
            LocalDate incidentDate,
            String description,
            Money claimedAmount) {}
}
