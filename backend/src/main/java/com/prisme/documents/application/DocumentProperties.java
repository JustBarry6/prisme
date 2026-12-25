package com.prisme.documents.application;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.nio.file.Path;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.util.unit.DataSize;
import org.springframework.validation.annotation.Validated;

/**
 * @param storagePath directory of the file system document storage
 * @param maxFileSize largest accepted upload
 * @param allowedContentTypes accepted file formats, detected from the file content
 * @param maxExtractedCharacters upper limit of extracted text per document, keeps assistant prompts small
 */
@Validated
@ConfigurationProperties("app.documents")
public record DocumentProperties(
        @NotNull Path storagePath,
        @NotNull DataSize maxFileSize,
        @NotEmpty List<String> allowedContentTypes,
        @Positive int maxExtractedCharacters) {}
