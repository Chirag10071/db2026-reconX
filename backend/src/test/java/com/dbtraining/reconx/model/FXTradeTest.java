package com.dbtraining.reconx.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FXTradeTest {

    @Test
    void builder_buildsWhenAllRequiredPresent() {
        FXTrade trade = FXTrade.builder()
                .tradeRef(TradeRef.of("FXT-20260603-0001"))
                .ccy1("EUR")
                .ccy2("USD")
                .notionalCcy1(new BigDecimal("1000"))
                .fxRate(new BigDecimal("1.10"))
                .side(Side.BUY)
                .tradeDate(LocalDate.of(2026, 6, 3))
                .counterpartyId(1L)
                .build();

        assertThat(trade.assetClass()).isEqualTo(TradeType.AssetClass.FX);
        // Notional rolls up into ccy2
        assertThat(trade.notional().amount()).isEqualByComparingTo(new BigDecimal("1100"));
        assertThat(trade.notional().currency().getCurrencyCode()).isEqualTo("USD");
    }

    @Test
    void builder_badIsoCode_throwsAtBoundary() {
        // The exception should happen immediately when setting the currency, not at build()
        assertThatThrownBy(() -> FXTrade.builder().ccy1("EURR"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void builder_equalCurrencies_throws() {
        FXTrade.Builder builder = FXTrade.builder()
                .tradeRef(TradeRef.of("FXT-20260603-0002"))
                .ccy1("EUR")
                .ccy2("EUR")
                .notionalCcy1(new BigDecimal("1000"))
                .fxRate(new BigDecimal("1.0"))
                .side(Side.BUY)
                .tradeDate(LocalDate.of(2026, 6, 3))
                .counterpartyId(1L);

        assertThatThrownBy(() -> builder.build())
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("must differ");
    }

    @Test
    void equality_byTradeRef() {
        // TICKET-ADV028 placeholder
        org.junit.jupiter.api.Assertions.fail("TICKET-ADV028 not implemented yet");
    }
}