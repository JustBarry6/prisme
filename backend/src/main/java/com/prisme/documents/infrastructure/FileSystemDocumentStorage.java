package com.prisme.documents.infrastructure;

import com.prisme.documents.application.DocumentProperties;
import com.prisme.documents.application.DocumentStorage;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.springframework.stereotype.Component;

/**
 * Stores document contents as files in a configurable directory, one file per storage key.
 */
@Component
class FileSystemDocumentStorage implements DocumentStorage {

    private final Path root;

    FileSystemDocumentStorage(DocumentProperties properties) {
        this.root = properties.storagePath().toAbsolutePath().normalize();
    }

    @Override
    public void store(String key, byte[] content) {
        try {
            Files.createDirectories(root);
            Files.write(resolve(key), content);
        } catch (IOException exception) {
            throw new UncheckedIOException("Could not store document " + key, exception);
        }
    }

    @Override
    public InputStream load(String key) {
        try {
            return Files.newInputStream(resolve(key));
        } catch (IOException exception) {
            throw new UncheckedIOException("Could not read document " + key, exception);
        }
    }

    private Path resolve(String key) {
        Path file = root.resolve(key).normalize();
        if (!file.startsWith(root)) {
            throw new IllegalArgumentException("Invalid storage key " + key);
        }
        return file;
    }
}
