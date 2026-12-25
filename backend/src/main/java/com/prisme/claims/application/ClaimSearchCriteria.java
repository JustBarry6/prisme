package com.prisme.claims.application;

import com.prisme.claims.ClaimType;
import com.prisme.workflow.ClaimStatus;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Optional filters of the handler claim list. A null value means "no filter".
 * Submission dates are interpreted in UTC.
 */
public record ClaimSearchCriteria(
        ClaimStatus status,
        ClaimType type,
        LocalDate submittedFrom,
        LocalDate submittedTo,
        BigDecimal minAmount,
        BigDecimal maxAmount) {}
