package com.prisme.workflow.application;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * @param seniorApprovalThreshold approved amounts above this value require a senior handler
 */
@Validated
@ConfigurationProperties("app.workflow")
public record WorkflowProperties(@NotNull @PositiveOrZero BigDecimal seniorApprovalThreshold) {}
