package com.dbtraining.reconx.model;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class TradeToStringTest {

    @Test
    void equityTrade_toString_excludesCounterpartyId() {
        EquityTrade trade = EquityTrade.builder()
                .tradeRef(TradeRef.of("EQU-20260603-0001"))
                .instrumentSymbol("AAPL")
                .quantity(new BigDecimal("100"))
                .price(new BigDecimal("150"))
                .currency("USD")
                .side(Side.BUY)
                .tradeDate(LocalDate.of(2026, 6, 3))
                .counterpartyId(99999L) // Sensitive PII
                .build();

        String str = trade.toString();
        assertThat(str).doesNotContain("99999");
        assertThat(str).contains("EQU-20260603-0001");
        assertThat(str).contains("AAPL");
    }
}
