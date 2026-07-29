package com.dbtraining.reconx.model;

import java.time.LocalDate;
import java.util.Comparator;

/**
 * ============================================================================
 * Sealed interface TradeType
 * 
 * WHAT:    Sealed root of the trade hierarchy. Only the four named permitted
 *          concrete classes can implement it. Any new asset class requires an
 *          explicit code modification here — by design.
 * HOW:     {@code sealed interface ... permits ...} in Java.
 * WHY:     Sealing turns the reconciliation engine's pattern-matching switch
 *          expressions into exhaustive checks enforced by the compiler.
 * ============================================================================
 * 
 * Comparable natural ordering (most-recent trade first), with equality and
 * hashing based on {@code tradeRef}.
 */
public sealed interface TradeType
        extends Comparable<TradeType>
        permits EquityTrade, FXTrade, BondTrade, DerivativeTrade {

    /**
     * Returns the stable natural key for the trade.
     * 
     * @return the {@code TradeRef} instance
     */
    TradeRef tradeRef();

    /**
     * Calculates the monetary notional value of the trade.
     * 
     * @return the calculated {@code Money} notional
     */
    Money notional();

    /**
     * Returns the trade execution date.
     * 
     * @return the {@code LocalDate} trade date
     */
    LocalDate tradeDate();

    /**
     * Returns the asset class discriminator.
     * 
     * @return the {@code AssetClass} enum value
     */
    AssetClass assetClass();

    /**
     * Natural comparator ordering trades by trade date descending (newest first),
     * breaking ties by ascending trade reference string.
     */
    Comparator<TradeType> NATURAL = Comparator
            .comparing(TradeType::tradeDate).reversed()
            .thenComparing(t -> t.tradeRef().value());

    /**
     * Compares this trade with another for natural ordering.
     * 
     * @param other the other trade to compare against
     * @return negative, zero, or positive integer as this trade is less than, equal to, or greater than the specified trade
     */
    @Override
    default int compareTo(TradeType other) {
        return NATURAL.compare(this, other);
    }

    /** Closed enumeration of supported asset classes. */
    enum AssetClass { EQUITY, FX, BOND, DERIVATIVE }
}
