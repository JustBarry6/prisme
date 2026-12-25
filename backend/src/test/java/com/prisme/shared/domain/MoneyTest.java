package com.prisme.shared.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import java.math.BigDecimal;
import java.util.Currency;
import org.junit.jupiter.api.Test;

class MoneyTest {

    private static final Currency EUR = Currency.getInstance("EUR");
    private static final Currency USD = Currency.getInstance("USD");

    @Test
    void roundsToTheMinorUnitOfTheCurrency() {
        assertThat(Money.of(new BigDecimal("10.005"), EUR).amount()).isEqualByComparingTo("10.00");
        assertThat(Money.of(new BigDecimal("10.015"), EUR).amount()).isEqualByComparingTo("10.02");
    }

    @Test
    void rejectsNegativeAmounts() {
        assertThatIllegalArgumentException().isThrownBy(() -> Money.of(new BigDecimal("-1"), EUR));
    }

    @Test
    void comparesAmountsOfTheSameCurrency() {
        assertThat(Money.of(BigDecimal.TEN, EUR).isGreaterThan(Money.of(BigDecimal.ONE, EUR)))
                .isTrue();
        assertThat(Money.of(BigDecimal.ONE, EUR).isGreaterThan(Money.of(BigDecimal.ONE, EUR)))
                .isFalse();
    }

    @Test
    void refusesToCompareDifferentCurrencies() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> Money.of(BigDecimal.TEN, EUR).isGreaterThan(Money.of(BigDecimal.ONE, USD)));
    }

    @Test
    void equalAmountsWithDifferentScaleAreEqual() {
        assertThat(Money.of(new BigDecimal("5"), EUR)).isEqualTo(Money.of(new BigDecimal("5.00"), EUR));
    }
}
