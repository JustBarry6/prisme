package com.prisme.workflow.application;

import com.prisme.workflow.ClaimStatus;
import java.math.BigDecimal;

public record TransitionRequest(ClaimStatus targetStatus, String comment, BigDecimal approvedAmount) {}
