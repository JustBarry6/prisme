package com.prisme.workflow.web;

import com.prisme.workflow.ClaimStatus;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

record TransitionRequestBody(
        @NotNull ClaimStatus targetStatus,
        @Size(max = 2000) String comment,
        @Positive @Digits(integer = 13, fraction = 2) BigDecimal approvedAmount) {}
