package com.prisme.shared.config;

import jakarta.validation.constraints.NotNull;
import java.util.Currency;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Currency in which the platform handles all claim amounts.
 */
@Validated
@ConfigurationProperties("app.money")
public record MoneyProperties(@NotNull Currency currency) {}
