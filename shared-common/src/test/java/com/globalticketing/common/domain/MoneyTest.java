package com.globalticketing.common.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

class MoneyTest {

    @Test
    void normalizesCurrencyCode() {
        Money money = Money.of(new BigDecimal("125.50"), "usd");

        assertThat(money.amount()).isEqualByComparingTo("125.50");
        assertThat(money.currency()).isEqualTo("USD");
    }

    @Test
    void rejectsNegativeAmount() {
        assertThatThrownBy(() -> Money.of(new BigDecimal("-0.01"), "USD"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("amount");
    }
}
