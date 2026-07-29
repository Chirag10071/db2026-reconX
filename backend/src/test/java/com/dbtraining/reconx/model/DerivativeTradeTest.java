package com.dbtraining.reconx.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DerivativeTradeTest {

    @Test
    void builder_buildsWhenAllRequiredPresent() {
        DerivativeTrade trade = DerivativeTrade.builder()
                .tradeRef(TradeRef.of("DER-20260603-0001"))
                .underlying("AAPL")
                .strike(new BigDecimal("150"))
                .quantity(new BigDecimal("100"))
                .expiry(LocalDate.of(2026, 7, 15))
                .optionType(DerivativeTrade.OptionType.CALL)
                .currency("USD")
                .side(Side.BUY)
                .tradeDate(LocalDate.of(2026, 6, 3))
                .counterpartyId(1L)
                .build();

        assertThat(trade.assetClass()).isEqualTo(TradeType.AssetClass.DERIVATIVE);
        assertThat(trade.notional().amount()).isEqualByComparingTo(new BigDecimal("15000"));
    }

    @Test
    void builder_expiryBeforeTradeDate_throws() {
        DerivativeTrade.Builder builder = DerivativeTrade.builder()
                .tradeRef(TradeRef.of("DER-20260603-0002"))
                .underlying("AAPL")
                .strike(new BigDecimal("150"))
                .quantity(new BigDecimal("100"))
                .expiry(LocalDate.of(2025, 6, 3)) // Past expiry relative to tradeDate
                .optionType(DerivativeTrade.OptionType.PUT)
                .currency("USD")
                .side(Side.SELL)
                .tradeDate(LocalDate.of(2026, 6, 3))
                .counterpartyId(1L);

        assertThatThrownBy(() -> builder.build())
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("expiry cannot be before tradeDate");
    }

    @Test
    void equality_byTradeRef() {
        org.junit.jupiter.api.Assertions.fail("TICKET-ADV028 not implemented yet");
    }
}