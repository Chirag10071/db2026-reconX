package com.dbtraining.reconx.service;

import com.dbtraining.reconx.model.EquityTrade;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collections;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collector;

/**
 * ============================================================================
 * Custom Collector: VwapCollector
 * 
 * WHAT:    Computes Volume-Weighted Average Price (VWAP) across a stream of equity trades.
 * HOW:     Accumulates total traded value (price * quantity) and total quantity separately,
 *          then divides them in the finisher with scale 4 and RoundingMode.HALF_UP.
 * ============================================================================
 */
public class VwapCollector implements Collector<EquityTrade, VwapCollector.Accumulator, BigDecimal> {

    /** Mutable accumulator carrying partial sums of trade value and quantity. */
    public static class Accumulator {
        private BigDecimal totalValue = BigDecimal.ZERO;
        private BigDecimal totalQuantity = BigDecimal.ZERO;

        /** Accumulates a single equity trade into the running totals. */
        public void accumulate(EquityTrade trade) {
            if (trade != null && trade.price() != null && trade.quantity() != null) {
                BigDecimal tradeValue = trade.price().multiply(trade.quantity());
                this.totalValue = this.totalValue.add(tradeValue);
                this.totalQuantity = this.totalQuantity.add(trade.quantity());
            }
        }
    }

    @Override
    public Supplier<Accumulator> supplier() {
        return Accumulator::new;
    }

    @Override
    public BiConsumer<Accumulator, EquityTrade> accumulator() {
        return Accumulator::accumulate;
    }

    @Override
    public BinaryOperator<Accumulator> combiner() {
        return (a1, a2) -> {
            Accumulator combined = new Accumulator();
            combined.totalValue = a1.totalValue.add(a2.totalValue);
            combined.totalQuantity = a1.totalQuantity.add(a2.totalQuantity);
            return combined;
        };
    }

    @Override
    public Function<Accumulator, BigDecimal> finisher() {
        return acc -> {
            if (acc.totalQuantity.signum() == 0) {
                return BigDecimal.ZERO;
            }
            return acc.totalValue.divide(acc.totalQuantity, 4, RoundingMode.HALF_UP);
        };
    }

    @Override
    public Set<Characteristics> characteristics() {
        return Collections.singleton(Characteristics.UNORDERED);
    }
}
