package com.prisme.assistant.domain;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClaimAnalysisRepository extends JpaRepository<ClaimAnalysis, UUID> {

    Optional<ClaimAnalysis> findFirstByClaimIdOrderByRequestedAtDesc(UUID claimId);
}
