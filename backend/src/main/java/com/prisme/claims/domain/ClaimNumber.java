package com.prisme.claims.domain;

import jakarta.persistence.Embeddable;
import java.util.Objects;

/**
 * Human readable claim identifier, for example {@code CLM-2026-000042}: prefix, year of submission and a sequence.
 */
@Embeddable
public record ClaimNumber(String value) {

    static final int SEQUENCE_DIGITS = 6;
    private static final String FORMAT = "%s-%d-%0" + SEQUENCE_DIGITS + "d";

    public ClaimNumber {
        Objects.requireNonNull(value, "claim number must not be null");
    }

    public static ClaimNumber of(String prefix, int year, long sequence) {
        return new ClaimNumber(FORMAT.formatted(prefix, year, sequence));
    }

    @Override
    public String toString() {
        return value;
    }
}
