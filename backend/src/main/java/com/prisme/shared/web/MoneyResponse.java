package com.prisme.shared.web;

import com.prisme.shared.domain.Money;
import java.math.BigDecimal;

public record MoneyResponse(BigDecimal amount, String currency) {

    public static MoneyResponse from(Money money) {
        return money == null
                ? null
                : new MoneyResponse(money.amount(), money.currency().getCurrencyCode());
    }
}
