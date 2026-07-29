package com.dbtraining.reconx.service;

import com.dbtraining.reconx.model.Counterparty;
import com.dbtraining.reconx.model.EquityTrade;
import com.dbtraining.reconx.model.Side;
import com.dbtraining.reconx.model.TradeRef;
import com.dbtraining.reconx.repository.CounterpartyRepository;
import com.dbtraining.reconx.repository.TradeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.NoSuchElementException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

class TradeLookupServiceTest {

    private TradeRepository tradeRepo;
    private CounterpartyRepository cpRepo;
    private TradeLookupService lookupService;

    @BeforeEach
    void setUp() {
        tradeRepo = Mockito.mock(TradeRepository.class);
        cpRepo = Mockito.mock(CounterpartyRepository.class);
        lookupService = new TradeLookupService(tradeRepo, cpRepo);
    }

    @Test
    void counterpartyForTradeRef_found_returnsCounterparty() {
        String refVal = "EQU-20260603-0001";
        EquityTrade trade = EquityTrade.builder()
                .tradeRef(TradeRef.of(refVal))
                .instrumentSymbol("AAPL")
                .quantity(new BigDecimal("100"))
                .price(new BigDecimal("150"))
                .currency("USD")
                .side(Side.BUY)
                .tradeDate(LocalDate.now())
                .counterpartyId(101L)
                .build();

        Counterparty cp = new Counterparty(101L, "Acme Corp");

        when(tradeRepo.findByRef(refVal)).thenReturn(Optional.of(trade));
        when(cpRepo.findById(101L)).thenReturn(Optional.of(cp));

        Counterparty result = lookupService.counterpartyForTradeRef(refVal);

        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo(101L);
        assertThat(result.name()).isEqualTo("Acme Corp");
    }

    @Test
    void counterpartyForTradeRef_missingTrade_throwsNoSuchElementException() {
        String refVal = "MISSING-REF";
        when(tradeRepo.findByRef(refVal)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> lookupService.counterpartyForTradeRef(refVal))
                .isInstanceOf(NoSuchElementException.class)
                .hasMessageContaining(refVal);
    }
}
