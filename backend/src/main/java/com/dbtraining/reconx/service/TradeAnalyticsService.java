package com.dbtraining.reconx.service;

import com.dbtraining.reconx.model.EquityTrade;
import com.dbtraining.reconx.model.Side;
import com.dbtraining.reconx.model.TradeType;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * ============================================================================
 * Trade Analytics Service
 * 
 * WHAT:    Provides single-pass aggregated analytics on trade collections
 *          grouped by counterparty, instrument, and P&L using Streams and Collectors.
 * ============================================================================
 */
@Service
public class TradeAnalyticsService {

    /**
     * Computes trade count and total notional per counterparty.
     * 
     * @param trades the list of trades to analyze
     * @return a map keyed by counterparty ID containing notional summaries
     */
    public Map<Long, NotionalSummary> notionalByCounterparty(List<? extends TradeType> trades) {
        if (trades == null || trades.isEmpty()) {
            return Map.of();
        }
        return trades.stream().collect(Collectors.groupingBy(
                this::counterpartyIdOf,
                Collectors.collectingAndThen(
                        Collectors.toList(),
                        list -> new NotionalSummary(
                                list.size(),
                                list.stream()
                                    .map(t -> t.notional().amount())
                                    .reduce(BigDecimal.ZERO, BigDecimal::add))
                )));
    }

    /**
     * Computes the Volume-Weighted Average Price (VWAP) per instrument symbol
     * for a list of equity trades using {@link VwapCollector}.
     * 
     * @param equityTrades the list of equity trades
     * @return a map keyed by instrument symbol containing the calculated VWAP
     */
    public Map<String, BigDecimal> vwapByInstrument(List<EquityTrade> equityTrades) {
        if (equityTrades == null || equityTrades.isEmpty()) {
            return Map.of();
        }
        Map<String, List<EquityTrade>> bySymbol = equityTrades.stream()
                .collect(Collectors.groupingBy(EquityTrade::instrumentSymbol));

        return bySymbol.entrySet().stream().collect(Collectors.toMap(
                Map.Entry::getKey,
                e -> e.getValue().stream().collect(new VwapCollector())
        ));
    }

    /**
     * Computes summed P&L per instrument symbol from a list of equity trades.
     * 
     * @param equityTrades the list of equity trades
     * @return a map keyed by instrument symbol containing summed P&L
     */
    public Map<String, BigDecimal> pnlByInstrument(List<EquityTrade> equityTrades) {
        if (equityTrades == null || equityTrades.isEmpty()) {
            return Map.of();
        }
        return equityTrades.stream().collect(Collectors.groupingBy(
                EquityTrade::instrumentSymbol,
                Collectors.mapping(this::pnl,
                        Collectors.reducing(BigDecimal.ZERO, BigDecimal::add))
        ));
    }

    private BigDecimal pnl(EquityTrade t) {
        BigDecimal abs = t.price().multiply(t.quantity());
        return t.side() == Side.SELL ? abs : abs.negate();
    }

    private long counterpartyIdOf(TradeType t) {
        return switch (t) {
            case EquityTrade e                                 -> e.counterpartyId();
            case com.dbtraining.reconx.model.FXTrade fx        -> fx.counterpartyId();
            case com.dbtraining.reconx.model.BondTrade b       -> b.counterpartyId();
            case com.dbtraining.reconx.model.DerivativeTrade d -> d.counterpartyId();
        };
    }

    /**
     * Immutable record holding counterparty trade statistics.
     * 
     * @param count total number of trades for the counterparty
     * @param total cumulative notional amount with exact BigDecimal precision
     */
    public record NotionalSummary(long count, BigDecimal total) {}
}
