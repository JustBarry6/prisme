package com.prisme.shared.domain;

/**
 * Thrown when a request is well formed but violates a business rule. Mapped to HTTP 422.
 * The code is a stable, machine readable identifier the frontend can rely on.
 */
public class BusinessRuleViolationException extends RuntimeException {

    private final String code;

    public BusinessRuleViolationException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
