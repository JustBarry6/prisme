package com.prisme.claims.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatNoException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ClaimValueObjectsTest {

    @Test
    void claimNumbersContainPrefixYearAndPaddedSequence() {
        assertThat(ClaimNumber.of("CLM", 2026, 42).value()).isEqualTo("CLM-2026-000042");
    }

    @ParameterizedTest
    @ValueSource(strings = {"POL-123456", "HOME-1234567890", "AB-000001"})
    void acceptsValidPolicyNumbers(String value) {
        assertThatNoException().isThrownBy(() -> new PolicyNumber(value));
    }

    @ParameterizedTest
    @ValueSource(strings = {"pol-123456", "POL123456", "POL-12345", "TOOLONG-123456", ""})
    void rejectsInvalidPolicyNumbers(String value) {
        assertThatIllegalArgumentException().isThrownBy(() -> new PolicyNumber(value));
    }
}
