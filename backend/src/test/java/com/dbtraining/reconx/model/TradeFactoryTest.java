package com.dbtraining.reconx.model;

import org.junit.jupiter.api.Test;
import java.util.HashMap;
import java.util.Map;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TradeFactoryTest {

    @Test
    void create_validEquityMap_returnsEquityTrade() {
        Map<String, Object> map = new HashMap<>();
        map.put("tradeRef", "EQU-20260603-0001");
        map.put("symbol", "SAP.DE");
        map.put("quantity", 100);
        map.put("price", 50);
        map.put("currency", "EUR");
        map.put("side", "BUY");
        map.put("tradeDate", "2026-06-03");
        map.put("counterpartyId", 1L);

        TradeType trade = TradeFactory.create("EQUITY", map);
        
        assertThat(trade).isInstanceOf(EquityTrade.class);
        assertThat(trade.tradeRef().value()).isEqualTo("EQU-20260603-0001");
    }

    @Test
    void create_unknownAssetClass_throwsIllegalArgumentException() {
        Map<String, Object> map = new HashMap<>();
        assertThatThrownBy(() -> TradeFactory.create("FOO", map))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void create_missingKey_throwsNullPointerException() {
        Map<String, Object> map = new HashMap<>();
        map.put("tradeRef", "EQU-20260603-0001");
        // Missing all other keys

        assertThatThrownBy(() -> TradeFactory.create("EQUITY", map))
                .isInstanceOf(NullPointerException.class);
    }
}
