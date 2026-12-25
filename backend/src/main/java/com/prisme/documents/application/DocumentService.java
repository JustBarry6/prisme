package com.prisme.documents.application;

import com.prisme.claims.ClaimLookup;
import com.prisme.documents.domain.Document;
import com.prisme.documents.domain.DocumentRepository;
import com.prisme.identity.CurrentUser;
import com.prisme.shared.domain.BusinessRuleViolationException;
import com.prisme.shared.domain.ResourceNotFoundException;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Clock;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
class DocumentService implements DocumentUseCases {

    static final String EMPTY_FILE_CODE = "EMPTY_FILE";
    static final String UNSUPPORTED_TYPE_CODE = "UNSUPPORTED_FILE_TYPE";
    private static final String CLAIM_RESOURCE = "Sinistre";
    private static final String DOCUMENT_RESOURCE = "Document";
    private static final String CHECKSUM_ALGORITHM = "SHA-256";
    private static final int MAX_FILE_NAME_LENGTH = 255;
    private static final String DEFAULT_FILE_NAME = "document";

    private final DocumentRepository repository;
    private final DocumentStorage storage;
    private final ClaimLookup claimLookup;
    private final DocumentProperties properties;
    private final Clock clock;

    DocumentService(
            DocumentRepository repository,
            DocumentStorage storage,
            ClaimLookup claimLookup,
            DocumentProperties properties,
            Clock clock) {
        this.repository = repository;
        this.storage = storage;
        this.claimLookup = claimLookup;
        this.properties = properties;
        this.clock = clock;
    }

    @Override
    @Transactional
    public Document upload(UUID claimId, UploadedFile file, CurrentUser user) {
        requireClaimAccess(claimId, user);
        byte[] content = file.content();
        if (content.length == 0) {
            throw new BusinessRuleViolationException(EMPTY_FILE_CODE, "Le fichier envoyé est vide");
        }
        String contentType = ContentTypeDetector.detect(content)
                .filter(properties.allowedContentTypes()::contains)
                .orElseThrow(() -> new BusinessRuleViolationException(
                        UNSUPPORTED_TYPE_CODE,
                        "Seuls ces types de fichiers sont acceptés : " + properties.allowedContentTypes()));

        Document document = Document.create(
                claimId,
                sanitizeFileName(file.originalFileName()),
                contentType,
                content.length,
                checksum(content),
                user.id(),
                clock.instant());
        storage.store(document.getStorageKey(), content);
        return repository.save(document);
    }

    @Override
    public List<Document> list(UUID claimId, CurrentUser user) {
        requireClaimAccess(claimId, user);
        return repository.findByClaimIdOrderByUploadedAtAsc(claimId);
    }

    @Override
    public DocumentContent download(UUID documentId, CurrentUser user) {
        Document document = repository
                .findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException(DOCUMENT_RESOURCE, documentId));
        try {
            requireClaimAccess(document.getClaimId(), user);
        } catch (ResourceNotFoundException hidden) {
            throw new ResourceNotFoundException(DOCUMENT_RESOURCE, documentId);
        }
        return new DocumentContent(document, storage.load(document.getStorageKey()));
    }

    private void requireClaimAccess(UUID claimId, CurrentUser user) {
        claimLookup
                .findDetails(claimId)
                .filter(claim -> user.isHandler() || claim.customerId().equals(user.id()))
                .orElseThrow(() -> new ResourceNotFoundException(CLAIM_RESOURCE, claimId));
    }

    /** Keeps only the file name (no client side path) and limits its length. */
    private static String sanitizeFileName(String originalFileName) {
        String name = originalFileName == null || originalFileName.isBlank()
                ? DEFAULT_FILE_NAME
                : Path.of(originalFileName.replace('\\', '/')).getFileName().toString();
        return name.length() > MAX_FILE_NAME_LENGTH ? name.substring(0, MAX_FILE_NAME_LENGTH) : name;
    }

    private static String checksum(byte[] content) {
        try {
            return HexFormat.of()
                    .formatHex(MessageDigest.getInstance(CHECKSUM_ALGORITHM).digest(content));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(CHECKSUM_ALGORITHM + " is not available", exception);
        }
    }
}
