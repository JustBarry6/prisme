package com.prisme.shared.domain;

import java.util.UUID;

/**
 * Thrown when a resource does not exist or is not visible to the current user. Mapped to HTTP 404.
 * Using 404 for foreign resources avoids leaking which identifiers exist.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String resource, UUID id) {
        super("%s introuvable : %s".formatted(resource, id));
    }
}
