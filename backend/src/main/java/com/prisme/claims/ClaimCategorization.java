package com.prisme.claims;

import java.util.UUID;

/**
 * Lets a handler confirm the category of a claim, for example after reviewing a suggestion of the assistant.
 */
public interface ClaimCategorization {

    void confirmCategory(UUID claimId, ClaimType category);
}
