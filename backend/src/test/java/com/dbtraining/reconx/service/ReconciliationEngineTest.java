package com.dbtraining.reconx.service;

import com.dbtraining.reconx.dto.ReconResult;
import com.dbtraining.reconx.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import static org.assertj.core.api.Assertions.assertThat;

class ReconciliationEngineTest {

    private ReconciliationEngine engine;

    @BeforeEach
    void setUp() {
        engine = new ReconciliationEngine();
    }

    @Test
    void testReconcile_exactMatch_returnsMatched() {
        TradeRef ref = TradeRef.of("EQU-20260603-0001");
        EquityTrade internal = EquityTrade.builder()
                .tradeRef(ref)
                .instrumentSymbol("AAPL")
                .quantity(new BigDecimal("100"))
                .price(new BigDecimal("150"))
                .currency("USD")
                .side(Side.BUY)
                .tradeDate(LocalDate.now())
                .counterpartyId(1L)
                .build();

        EquityTrade external = EquityTrade.builder()
                .tradeRef(ref)
                .instrumentSymbol("AAPL")
                .quantity(new BigDecimal("100"))
                .price(new BigDecimal("150"))
                .currency("USD")
                .side(Side.BUY)
                .tradeDate(LocalDate.now())
                .counterpartyId(1L)
                .build();

        List<ReconResult> results = engine.reconcile(List.of(internal), List.of(external), ReconciliationRule.EXACT);

        assertThat(results).hasSize(1);
        assertThat(results.get(0).status().toString()).isEqualTo("MATCHED");
        assertThat(results.get(0).tradeRef()).isEqualTo(ref.value());
    }

    @Test
    void testReconcile_priceTolerance_withinThreshold() {
        TradeRef ref = TradeRef.of("EQU-20260603-0002");
        EquityTrade internal = EquityTrade.builder()
                .tradeRef(ref)
                .instrumentSymbol("AAPL")
                .quantity(new BigDecimal("100"))
                .price(new BigDecimal("100"))
                .currency("USD")
                .side(Side.BUY)
                .tradeDate(LocalDate.now())
                .counterpartyId(1L)
                .build();

        EquityTrade external = EquityTrade.builder()
                .tradeRef(ref)
                .instrumentSymbol("AAPL")
                .quantity(new BigDecimal("100"))
                .price(new BigDecimal("100.50")) // Within 1% tolerance
                .currency("USD")
                .side(Side.BUY)
                .tradeDate(LocalDate.now())
                .counterpartyId(1L)
                .build();

        List<ReconResult> results = engine.reconcile(List.of(internal), List.of(external), ReconciliationRule.PRICE_TOLERANCE_1PCT);

        assertThat(results).hasSize(1);
        assertThat(results.get(0).status().toString()).isEqualTo("MATCHED");
    }

    @Test
    void testReconcile_missingCounterpartyTrade_returnsBreak() {
        TradeRef ref = TradeRef.of("EQU-20260603-0003");
        EquityTrade internal = EquityTrade.builder()
                .tradeRef(ref)
                .instrumentSymbol("AAPL")
                .quantity(new BigDecimal("100"))
                .price(new BigDecimal("150"))
                .currency("USD")
                .side(Side.BUY)
                .tradeDate(LocalDate.now())
                .counterpartyId(1L)
                .build();

        List<ReconResult> results = engine.reconcile(List.of(internal), List.of(), ReconciliationRule.EXACT);

        assertThat(results).hasSize(1);
        assertThat(results.get(0).status().toString()).isEqualTo("BREAK");
        assertThat(results.get(0).discrepancyType()).isEqualTo("MISSING_EXTERNAL");
    }

    @Test
    void testReconcile_emptyInternal_returnsEmpty() {
        List<ReconResult> results = engine.reconcile(List.of(), List.of(), ReconciliationRule.EXACT);
        assertThat(results).isEmpty();
    }

    @Test
    void testReconcileByCounterparty_asyncMerge_success() throws Exception {
        TradeRef ref1 = TradeRef.of("EQU-20260603-0101");
        EquityTrade internal1 = EquityTrade.builder()
                .tradeRef(ref1)
                .instrumentSymbol("AAPL")
                .quantity(new BigDecimal("100"))
                .price(new BigDecimal("150"))
                .currency("USD")
                .side(Side.BUY)
                .tradeDate(LocalDate.now())
                .counterpartyId(10L)
                .build();

        Map<Long, List<TradeType>> internalMap = Map.of(10L, List.of(internal1));
        Map<Long, List<TradeType>> externalMap = Map.of(10L, List.of(internal1));

        CompletableFuture<List<ReconResult>> future = engine.reconcileByCounterparty(internalMap, externalMap, ReconciliationRule.EXACT);
        List<ReconResult> results = future.get();

        assertThat(results).hasSize(1);
        assertThat(results.get(0).status().toString()).isEqualTo("MATCHED");
    }
}
