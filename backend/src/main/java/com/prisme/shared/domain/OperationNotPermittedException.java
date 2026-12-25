package com.prisme.shared.domain;

/**
 * Thrown when the current user is authenticated but may not perform a domain operation. Mapped to HTTP 403.
 */
public class OperationNotPermittedException extends RuntimeException {

    public OperationNotPermittedException(String message) {
        super(message);
    }
}
