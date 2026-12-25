package com.prisme.workflow.web;

import com.prisme.shared.web.MoneyResponse;
import com.prisme.workflow.ClaimStatus;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

record WorkflowResponse(
        UUID claimId,
        ClaimStatus status,
        UUID assigneeId,
        String assigneeName,
        MoneyResponse claimedAmount,
        MoneyResponse approvedAmount,
        MoneyResponse seniorApprovalThreshold,
        Set<ClaimStatus> availableTransitions,
        List<HistoryEntry> history) {

    record HistoryEntry(
            UUID id,
            ClaimStatus fromStatus,
            ClaimStatus toStatus,
            String actorName,
            String comment,
            Instant occurredAt) {}
}
