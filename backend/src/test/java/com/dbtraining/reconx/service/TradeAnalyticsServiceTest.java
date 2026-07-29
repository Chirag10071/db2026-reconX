package com.dbtraining.reconx.service;

import com.dbtraining.reconx.model.EquityTrade;
import com.dbtraining.reconx.model.Side;
import com.dbtraining.reconx.model.TradeRef;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class TradeAnalyticsServiceTest {

    private TradeAnalyticsService analyticsService;

    @BeforeEach
    void setUp() {
        analyticsService = new TradeAnalyticsService();
    }

    @Test
    void notionalByCounterparty_groupsAndSumsCorrectly() {
        EquityTrade t1 = EquityTrade.builder()
                .tradeRef(TradeRef.of("EQU-20260603-0001"))
                .instrumentSymbol("AAPL")
                .quantity(new BigDecimal("100"))
                .price(new BigDecimal("150"))
                .currency("USD")
                .side(Side.BUY)
                .tradeDate(LocalDate.now())
                .counterpartyId(101L)
                .build();

        EquityTrade t2 = EquityTrade.builder()
                .tradeRef(TradeRef.of("EQU-20260603-0002"))
                .instrumentSymbol("MSFT")
                .quantity(new BigDecimal("200"))
                .price(new BigDecimal("100"))
                .currency("USD")
                .side(Side.BUY)
                .tradeDate(LocalDate.now())
                .counterpartyId(101L)
                .build();

        EquityTrade t3 = EquityTrade.builder()
                .tradeRef(TradeRef.of("EQU-20260603-0003"))
                .instrumentSymbol("GOOG")
                .quantity(new BigDecimal("50"))
                .price(new BigDecimal("200"))
                .currency("USD")
                .side(Side.BUY)
                .tradeDate(LocalDate.now())
                .counterpartyId(102L)
                .build();

        Map<Long, TradeAnalyticsService.NotionalSummary> summaryMap = 
                analyticsService.notionalByCounterparty(List.of(t1, t2, t3));

        assertThat(summaryMap).hasSize(2);
        assertThat(summaryMap.get(101L).count()).isEqualTo(2);
        assertThat(summaryMap.get(101L).total()).isEqualByComparingTo(new BigDecimal("35000"));
        assertThat(summaryMap.get(102L).count()).isEqualTo(1);
        assertThat(summaryMap.get(102L).total()).isEqualByComparingTo(new BigDecimal("10000"));
    }

    @Test
    void vwapByInstrument_calculatesCorrectlyAndSafely() {
        EquityTrade t1 = EquityTrade.builder()
                .tradeRef(TradeRef.of("EQU-20260603-0010"))
                .instrumentSymbol("AAPL")
                .quantity(new BigDecimal("100"))
                .price(new BigDecimal("100"))
                .currency("USD")
                .side(Side.BUY)
                .tradeDate(LocalDate.now())
                .counterpartyId(1L)
                .build();

        EquityTrade t2 = EquityTrade.builder()
                .tradeRef(TradeRef.of("EQU-20260603-0011"))
                .instrumentSymbol("AAPL")
                .quantity(new BigDecimal("300"))
                .price(new BigDecimal("200"))
                .currency("USD")
                .side(Side.BUY)
                .tradeDate(LocalDate.now())
                .counterpartyId(1L)
                .build();

        Map<String, BigDecimal> vwapMap = analyticsService.vwapByInstrument(List.of(t1, t2));

        assertThat(vwapMap).hasSize(1);
        assertThat(vwapMap.get("AAPL")).isEqualByComparingTo(new BigDecimal("175.0000"));
    }

    @Test
    void pnlByInstrument_calculatesMixedPnlCorrectly() {
        EquityTrade t1 = EquityTrade.builder()
                .tradeRef(TradeRef.of("EQU-20260603-0020"))
                .instrumentSymbol("AAPL")
                .quantity(new BigDecimal("100"))
                .price(new BigDecimal("150"))
                .currency("USD")
                .side(Side.BUY)
                .tradeDate(LocalDate.now())
                .counterpartyId(1L)
                .build();

        EquityTrade t2 = EquityTrade.builder()
                .tradeRef(TradeRef.of("EQU-20260603-0021"))
                .instrumentSymbol("AAPL")
                .quantity(new BigDecimal("50"))
                .price(new BigDecimal("160"))
                .currency("USD")
                .side(Side.SELL)
                .tradeDate(LocalDate.now())
                .counterpartyId(1L)
                .build();

        Map<String, BigDecimal> pnlMap = analyticsService.pnlByInstrument(List.of(t1, t2));

        assertThat(pnlMap).hasSize(1);
        assertThat(pnlMap.get("AAPL")).isEqualByComparingTo(new BigDecimal("-7000"));
    }
}
