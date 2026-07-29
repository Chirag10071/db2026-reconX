package com.dbtraining.reconx.service;

import com.dbtraining.reconx.model.EquityTrade;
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
 *          grouped by counterparty using Streams and Collectors.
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
