package com.prisme.reporting.domain;

import com.prisme.claims.ClaimType;
import com.prisme.workflow.ClaimStatus;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ClaimReportRepository extends JpaRepository<ClaimReportEntry, UUID> {

    long countByStatusNotIn(Collection<ClaimStatus> statuses);

    @Query("SELECT e.status AS status, COUNT(e) AS count FROM ClaimReportEntry e GROUP BY e.status")
    List<StatusCount> countByStatus();

    @Query("SELECT e.type AS type, COUNT(e) AS count FROM ClaimReportEntry e GROUP BY e.type")
    List<TypeCount> countByType();

    /** Average time between submission and closing (paid or rejected), in seconds. */
    @Query(
            value = "SELECT AVG(EXTRACT(EPOCH FROM (closed_at - submitted_at))) FROM reporting.claim_report_entry"
                    + " WHERE closed_at IS NOT NULL",
            nativeQuery = true)
    Double averageProcessingSeconds();

    interface StatusCount {
        ClaimStatus getStatus();

        long getCount();
    }

    interface TypeCount {
        ClaimType getType();

        long getCount();
    }
}
