package com.prisme.assistant.application;

import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.core.io.Resource;
import org.springframework.validation.annotation.Validated;

/**
 * @param systemPrompt instructions for the model, kept in a resource file so they can be reviewed like code
 */
@Validated
@ConfigurationProperties("app.assistant")
public record AssistantProperties(@NotNull Resource systemPrompt) {}
