package com.prisme.documents.application;

import java.io.InputStream;

/**
 * Port for reading plain text from a document format.
 */
public interface TextExtractor {

    boolean supports(String contentType);

    String extract(InputStream content);
}
