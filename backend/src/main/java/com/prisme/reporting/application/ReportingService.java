package com.prisme.reporting.application;

import com.prisme.claims.ClaimType;
import com.prisme.reporting.domain.ClaimReportRepository;
import com.prisme.workflow.ClaimStatus;
import java.time.Duration;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ReportingService {

    private static final double SECONDS_PER_HOUR = Duration.ofHours(1).toSeconds();
    private static final Set<ClaimStatus> CLOSED_STATUSES =
            Arrays.stream(ClaimStatus.values()).filter(ClaimStatus::isTerminal).collect(Collectors.toUnmodifiableSet());

    private final ClaimReportRepository repository;

    ReportingService(ClaimReportRepository repository) {
        this.repository = repository;
    }

    public ReportSummary summary() {
        Map<ClaimStatus, Long> byStatus = new EnumMap<>(ClaimStatus.class);
        Arrays.stream(ClaimStatus.values()).forEach(status -> byStatus.put(status, 0L));
        repository.countByStatus().forEach(row -> byStatus.put(row.getStatus(), row.getCount()));

        Map<ClaimType, Long> byType = new EnumMap<>(ClaimType.class);
        Arrays.stream(ClaimType.values()).forEach(type -> byType.put(type, 0L));
        repository.countByType().forEach(row -> byType.put(row.getType(), row.getCount()));

        Double averageHours = Optional.ofNullable(repository.averageProcessingSeconds())
                .map(seconds -> seconds / SECONDS_PER_HOUR)
                .orElse(null);
        long openClaims = repository.countByStatusNotIn(CLOSED_STATUSES);
        long totalClaims = repository.count();
        return new ReportSummary(totalClaims, openClaims, averageHours, byStatus, byType);
    }

    /**
     * @param averageProcessingHours null as long as no claim has been closed
     */
    public record ReportSummary(
            long totalClaims,
            long openClaims,
            Double averageProcessingHours,
            Map<ClaimStatus, Long> claimsByStatus,
            Map<ClaimType, Long> claimsByType) {}
}
