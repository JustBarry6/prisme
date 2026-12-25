package com.prisme.claims.application;

import com.prisme.claims.domain.Claim;
import com.prisme.identity.CurrentUser;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Inbound port of the claims module, used by the REST adapter.
 */
public interface ClaimUseCases {

    Claim submit(SubmitClaimCommand command, CurrentUser customer);

    Page<Claim> search(ClaimSearchCriteria criteria, Pageable pageable);

    Page<Claim> findOwnClaims(CurrentUser customer, Pageable pageable);

    Claim findVisibleClaim(UUID claimId, CurrentUser user);
}
