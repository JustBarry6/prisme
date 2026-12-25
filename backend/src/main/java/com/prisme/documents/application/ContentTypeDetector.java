package com.prisme.documents.application;

import java.util.Arrays;
import java.util.Map;
import java.util.Optional;

/**
 * Detects the real file format from the first bytes ("magic numbers") instead of trusting the file name or the
 * content type sent by the browser.
 */
final class ContentTypeDetector {

    private static final Map<String, byte[]> SIGNATURES = Map.of(
            "application/pdf", new byte[] {0x25, 0x50, 0x44, 0x46},
            "image/png", new byte[] {(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A},
            "image/jpeg", new byte[] {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF});

    private ContentTypeDetector() {}

    static Optional<String> detect(byte[] content) {
        return SIGNATURES.entrySet().stream()
                .filter(signature -> startsWith(content, signature.getValue()))
                .map(Map.Entry::getKey)
                .findFirst();
    }

    private static boolean startsWith(byte[] content, byte[] prefix) {
        return content.length >= prefix.length && Arrays.equals(content, 0, prefix.length, prefix, 0, prefix.length);
    }
}
