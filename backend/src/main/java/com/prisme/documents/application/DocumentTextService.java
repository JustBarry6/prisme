package com.prisme.documents.application;

import com.prisme.documents.DocumentTextProvider;
import com.prisme.documents.domain.Document;
import com.prisme.documents.domain.DocumentRepository;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
class DocumentTextService implements DocumentTextProvider {

    private final DocumentRepository repository;
    private final DocumentStorage storage;
    private final List<TextExtractor> extractors;
    private final DocumentProperties properties;

    DocumentTextService(
            DocumentRepository repository,
            DocumentStorage storage,
            List<TextExtractor> extractors,
            DocumentProperties properties) {
        this.repository = repository;
        this.storage = storage;
        this.extractors = extractors;
        this.properties = properties;
    }

    @Override
    public List<DocumentText> extractTexts(UUID claimId) {
        return repository.findByClaimIdOrderByUploadedAtAsc(claimId).stream()
                .map(this::extractText)
                .flatMap(Optional::stream)
                .toList();
    }

    private Optional<DocumentText> extractText(Document document) {
        return extractors.stream()
                .filter(extractor -> extractor.supports(document.getContentType()))
                .findFirst()
                .map(extractor -> new DocumentText(document.getOriginalFileName(), read(document, extractor)));
    }

    private String read(Document document, TextExtractor extractor) {
        try (InputStream content = storage.load(document.getStorageKey())) {
            String text = extractor.extract(content).strip();
            int limit = properties.maxExtractedCharacters();
            return text.length() > limit ? text.substring(0, limit) : text;
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }
}
