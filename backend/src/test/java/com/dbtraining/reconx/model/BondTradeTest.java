package com.dbtraining.reconx.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BondTradeTest {

    @Test
    void builder_buildsWhenAllRequiredPresent() {
        BondTrade trade = BondTrade.builder()
                .tradeRef(TradeRef.of("BND-20260603-0001"))
                .isin("US912828F622")
                .faceValue(new BigDecimal("1000000"))
                .couponRate(new BigDecimal("0.05"))
                .maturityDate(LocalDate.of(2036, 6, 3))
                .currency("USD")
                .side(Side.BUY)
                .tradeDate(LocalDate.of(2026, 6, 3))
                .counterpartyId(1L)
                .build();

        assertThat(trade.assetClass()).isEqualTo(TradeType.AssetClass.BOND);
        assertThat(trade.notional().amount()).isEqualByComparingTo(new BigDecimal("1000000"));
        assertThat(trade.notional().currency().getCurrencyCode()).isEqualTo("USD");
    }

    @Test
    void builder_maturityBeforeTradeDate_throws() {
        BondTrade.Builder builder = BondTrade.builder()
                .tradeRef(TradeRef.of("BND-20260603-0002"))
                .isin("US912828F622")
                .faceValue(new BigDecimal("1000000"))
                .couponRate(new BigDecimal("0.05"))
                .maturityDate(LocalDate.of(2025, 6, 3)) // Past maturity!
                .currency("USD")
                .side(Side.BUY)
                .tradeDate(LocalDate.of(2026, 6, 3))
                .counterpartyId(1L);

        assertThatThrownBy(() -> builder.build())
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("maturityDate cannot be before tradeDate");
    }

    @Test
    void equality_byTradeRef() {
        // TICKET-ADV028 placeholder
        org.junit.jupiter.api.Assertions.fail("TICKET-ADV028 not implemented yet");
    }
}