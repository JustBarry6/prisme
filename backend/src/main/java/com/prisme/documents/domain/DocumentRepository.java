package com.prisme.documents.domain;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DocumentRepository extends JpaRepository<Document, UUID> {

    List<Document> findByClaimIdOrderByUploadedAtAsc(UUID claimId);
}
