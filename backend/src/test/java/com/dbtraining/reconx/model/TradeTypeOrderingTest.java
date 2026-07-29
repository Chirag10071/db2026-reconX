package com.dbtraining.reconx.model;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.TreeSet;

import static org.assertj.core.api.Assertions.assertThat;

class TradeTypeOrderingTest {

    @Test
    void treeSet_sortsNewestFirstThenByTradeRef() {
        EquityTrade t1 = EquityTrade.builder()
                .tradeRef(TradeRef.of("EQU-20260601-0001"))
                .instrumentSymbol("SAP.DE")
                .quantity(new BigDecimal("100"))
                .price(new BigDecimal("50"))
                .currency("EUR")
                .side(Side.BUY)
                .tradeDate(LocalDate.of(2026, 6, 1))
                .counterpartyId(1L)
                .build();

        EquityTrade t2 = EquityTrade.builder()
                .tradeRef(TradeRef.of("EQU-20260603-0001"))
                .instrumentSymbol("SAP.DE")
                .quantity(new BigDecimal("100"))
                .price(new BigDecimal("50"))
                .currency("EUR")
                .side(Side.BUY)
                .tradeDate(LocalDate.of(2026, 6, 3)) // Newer date
                .counterpartyId(1L)
                .build();

        TreeSet<TradeType> set = new TreeSet<>();
        set.add(t1);
        set.add(t2);

        // Newest should come first because of .reversed()
        assertThat(set.iterator().next()).isEqualTo(t2);
    }
}
