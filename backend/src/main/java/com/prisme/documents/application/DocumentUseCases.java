package com.prisme.documents.application;

import com.prisme.documents.domain.Document;
import com.prisme.identity.CurrentUser;
import java.util.List;
import java.util.UUID;

/**
 * Inbound port of the documents module, used by the REST adapter.
 */
public interface DocumentUseCases {

    Document upload(UUID claimId, UploadedFile file, CurrentUser user);

    List<Document> list(UUID claimId, CurrentUser user);

    DocumentContent download(UUID documentId, CurrentUser user);
}
