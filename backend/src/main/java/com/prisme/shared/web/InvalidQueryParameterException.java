package com.prisme.shared.web;

/**
 * Thrown when a query parameter (for example a sort property) is not supported. Mapped to HTTP 400.
 */
public class InvalidQueryParameterException extends RuntimeException {

    public InvalidQueryParameterException(String message) {
        super(message);
    }
}
