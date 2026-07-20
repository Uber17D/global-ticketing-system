package com.globalticketing.common.domain;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.Locale;

import com.globalticketing.common.validation.ValidationUtils;

public record Money(BigDecimal amount, String currency) {

    public Money {
        amount = ValidationUtils.requireNonNegative(amount, "amount");
        currency = normalizeCurrency(currency);
    }

    public static Money of(BigDecimal amount, String currency) {
        return new Money(amount, currency);
    }

    private static String normalizeCurrency(String currency) {
        String normalized = ValidationUtils.requireNonBlank(currency, "currency").toUpperCase(Locale.ROOT);
        Currency.getInstance(normalized);
        return normalized;
    }
}
