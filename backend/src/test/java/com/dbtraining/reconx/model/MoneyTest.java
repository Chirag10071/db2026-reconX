package com.dbtraining.reconx.model;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MoneyTest {

    @Test
    void plus_sameCurrency_addsAmounts() {
        Money m1 = Money.of("100", "USD");
        Money m2 = Money.of("50", "USD");
        Money result = m1.plus(m2);
        
        assertThat(result.amount()).isEqualByComparingTo(new BigDecimal("150"));
        assertThat(result.currency().getCurrencyCode()).isEqualTo("USD");
    }

    @Test
    void plus_differentCurrency_throwsException() {
        Money m1 = Money.of("100", "USD");
        Money m2 = Money.of("50", "EUR");
        
        assertThatThrownBy(() -> m1.plus(m2))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("currency mismatch");
    }

    @Test
    void equals_sameValue_isTrue() {
        Money m1 = Money.of("100", "USD");
        Money m2 = Money.of("100", "USD");
        assertThat(m1).isEqualTo(m2);
    }
}
