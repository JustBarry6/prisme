package com.prisme.documents.web;

import com.prisme.documents.application.DocumentContent;
import com.prisme.documents.application.DocumentUseCases;
import com.prisme.documents.application.UploadedFile;
import com.prisme.documents.domain.Document;
import com.prisme.identity.CurrentUserProvider;
import com.prisme.identity.SecurityExpressions;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Documents")
class DocumentController {

    private final DocumentUseCases documents;
    private final CurrentUserProvider currentUserProvider;

    DocumentController(DocumentUseCases documents, CurrentUserProvider currentUserProvider) {
        this.documents = documents;
        this.currentUserProvider = currentUserProvider;
    }

    @PostMapping(path = "/claims/{claimId}/documents", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize(SecurityExpressions.IS_CUSTOMER_OR_HANDLER)
    @Operation(summary = "Attaches a document (PDF, PNG or JPEG) to a claim")
    ResponseEntity<DocumentResponse> upload(@PathVariable UUID claimId, @RequestParam("file") MultipartFile file)
            throws IOException {
        Document document = documents.upload(
                claimId,
                new UploadedFile(file.getOriginalFilename(), file.getBytes()),
                currentUserProvider.currentUser());
        return ResponseEntity.created(URI.create("/api/v1/documents/" + document.getId() + "/content"))
                .body(DocumentResponse.from(document));
    }

    @GetMapping("/claims/{claimId}/documents")
    @PreAuthorize(SecurityExpressions.IS_CUSTOMER_OR_HANDLER)
    @Operation(summary = "Lists the documents of a claim")
    List<DocumentResponse> list(@PathVariable UUID claimId) {
        return documents.list(claimId, currentUserProvider.currentUser()).stream()
                .map(DocumentResponse::from)
                .toList();
    }

    @GetMapping("/documents/{documentId}/content")
    @PreAuthorize(SecurityExpressions.IS_CUSTOMER_OR_HANDLER)
    @Operation(summary = "Downloads the content of a document")
    ResponseEntity<InputStreamResource> download(@PathVariable UUID documentId) {
        DocumentContent content = documents.download(documentId, currentUserProvider.currentUser());
        Document document = content.document();
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(document.getContentType()))
                .contentLength(document.getSizeBytes())
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment()
                                .filename(document.getOriginalFileName(), StandardCharsets.UTF_8)
                                .build()
                                .toString())
                .body(new InputStreamResource(content.content()));
    }

    record DocumentResponse(UUID id, String fileName, String contentType, long sizeBytes, Instant uploadedAt) {

        static DocumentResponse from(Document document) {
            return new DocumentResponse(
                    document.getId(),
                    document.getOriginalFileName(),
                    document.getContentType(),
                    document.getSizeBytes(),
                    document.getUploadedAt());
        }
    }
}
