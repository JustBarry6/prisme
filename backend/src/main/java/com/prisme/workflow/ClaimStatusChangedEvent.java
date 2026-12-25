package com.prisme.workflow;

import java.time.Instant;
import java.util.UUID;

/**
 * Published after every successful status transition. Consumed by other modules to update their own read models.
 */
public record ClaimStatusChangedEvent(
        UUID claimId, ClaimStatus previousStatus, ClaimStatus newStatus, Instant occurredAt) {}
