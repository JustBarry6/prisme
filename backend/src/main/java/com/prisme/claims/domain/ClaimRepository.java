package com.prisme.claims.domain;

import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

public interface ClaimRepository extends JpaRepository<Claim, UUID>, JpaSpecificationExecutor<Claim> {

    Page<Claim> findByCustomerId(UUID customerId, Pageable pageable);

    @Query(value = "SELECT nextval('claims.claim_number_seq')", nativeQuery = true)
    long nextClaimNumberSequence();
}
