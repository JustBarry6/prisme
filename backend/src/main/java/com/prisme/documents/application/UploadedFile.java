package com.prisme.documents.application;

/**
 * A file received from a client, independent of the web framework's multipart type.
 */
public record UploadedFile(String originalFileName, byte[] content) {}
