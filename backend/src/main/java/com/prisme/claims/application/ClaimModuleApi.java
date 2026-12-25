package com.prisme.claims.application;

import com.prisme.claims.ClaimCategorization;
import com.prisme.claims.ClaimLookup;
import com.prisme.claims.ClaimType;
import com.prisme.claims.domain.Claim;
import com.prisme.claims.domain.ClaimRepository;
import com.prisme.shared.domain.ResourceNotFoundException;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implements the public interfaces other modules use. Other modules never see the {@link Claim} entity.
 */
@Service
@Transactional(readOnly = true)
class ClaimModuleApi implements ClaimLookup, ClaimCategorization {

    private final ClaimRepository repository;

    ClaimModuleApi(ClaimRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<ClaimDetails> findDetails(UUID claimId) {
        return repository.findById(claimId).map(ClaimModuleApi::toDetails);
    }

    @Override
    @Transactional
    public void confirmCategory(UUID claimId, ClaimType category) {
        repository
                .findById(claimId)
                .orElseThrow(() -> new ResourceNotFoundException(ClaimService.RESOURCE, claimId))
                .confirmCategory(category);
    }

    private static ClaimDetails toDetails(Claim claim) {
        return new ClaimDetails(
                claim.getId(),
                claim.getClaimNumber().value(),
                claim.getCustomerId(),
                claim.getType(),
                claim.getIncidentDate(),
                claim.getDescription(),
                claim.getClaimedAmount());
    }
}
