package com.prisme.claims.application;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * @param numberPrefix prefix of generated claim numbers
 */
@Validated
@ConfigurationProperties("app.claims")
public record ClaimsProperties(@NotBlank String numberPrefix) {}
