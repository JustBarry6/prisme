package com.prisme.documents.application;

import java.io.InputStream;

/**
 * Port to the binary storage of document contents. The file system adapter can be replaced by an object storage
 * (for example S3) without touching the use cases.
 */
public interface DocumentStorage {

    void store(String key, byte[] content);

    InputStream load(String key);
}
