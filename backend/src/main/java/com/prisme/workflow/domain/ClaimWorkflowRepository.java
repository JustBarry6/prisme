package com.prisme.workflow.domain;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClaimWorkflowRepository extends JpaRepository<ClaimWorkflow, UUID> {

    /** Loads the workflow together with its history in a single query instead of one query per collection. */
    @EntityGraph(attributePaths = "history")
    Optional<ClaimWorkflow> findWithHistoryByClaimId(UUID claimId);
}
