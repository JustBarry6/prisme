package com.prisme.documents;

import java.util.List;
import java.util.UUID;

/**
 * Text content of the documents attached to a claim, for documents whose format supports text extraction.
 */
public interface DocumentTextProvider {

    List<DocumentText> extractTexts(UUID claimId);

    record DocumentText(String fileName, String text) {}
}
