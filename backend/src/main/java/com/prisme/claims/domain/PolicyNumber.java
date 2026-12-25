package com.prisme.claims.domain;

import jakarta.persistence.Embeddable;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Number of the insurance policy the claim refers to, for example {@code POL-12345678}.
 */
@Embeddable
public record PolicyNumber(String value) {

    public static final String FORMAT = "^[A-Z]{2,5}-\\d{6,10}$";
    private static final Pattern PATTERN = Pattern.compile(FORMAT);

    public PolicyNumber {
        Objects.requireNonNull(value, "policy number must not be null");
        if (!PATTERN.matcher(value).matches()) {
            throw new IllegalArgumentException("Invalid policy number: " + value);
        }
    }

    @Override
    public String toString() {
        return value;
    }
}
