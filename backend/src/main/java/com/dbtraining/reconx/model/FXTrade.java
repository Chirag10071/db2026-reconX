package com.dbtraining.reconx.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Currency;
import java.util.Objects;

/**
 * ============================================================================
 * Concrete domain model: FXTrade
 * 
 * WHAT:    Represents a Foreign Exchange currency transaction.
 * HOW:     Immutable final class implementing {@link TradeType}, constructed
 *          exclusively via its nested {@link Builder}.
 * WHY:     Enforces distinct currency pairing and positive notional invariants.
 * ============================================================================
 */
public final class FXTrade implements TradeType {

    private final TradeRef tradeRef;
    private final Currency ccy1;
    private final Currency ccy2;
    private final BigDecimal notionalCcy1;
    private final BigDecimal fxRate;
    private final Side side;
    private final LocalDate tradeDate;
    private final long counterpartyId;

    private FXTrade(Builder b) {
        this.tradeRef       = b.tradeRef;
        this.ccy1           = b.ccy1;
        this.ccy2           = b.ccy2;
        this.notionalCcy1   = b.notionalCcy1;
        this.fxRate         = b.fxRate;
        this.side           = b.side;
        this.tradeDate      = b.tradeDate;
        this.counterpartyId = b.counterpartyId;
    }

    /**
     * Creates a new builder for constructing an {@code FXTrade}.
     * 
     * @return a new {@link Builder} instance
     */
    public static Builder builder() { return new Builder(); }

    @Override public TradeRef tradeRef()     { return tradeRef; }
    @Override public LocalDate tradeDate()   { return tradeDate; }
    @Override public AssetClass assetClass() { return AssetClass.FX; }
    @Override public Money notional()        { return new Money(notionalCcy1.multiply(fxRate), ccy2); }

    /** Returns base currency 1. */
    public Currency ccy1()           { return ccy1; }
    /** Returns quote currency 2. */
    public Currency ccy2()           { return ccy2; }
    /** Returns notional amount in currency 1. */
    public BigDecimal notionalCcy1() { return notionalCcy1; }
    /** Returns exchange rate. */
    public BigDecimal fxRate()       { return fxRate; }
    /** Returns transaction side. */
    public Side side()               { return side; }
    /** Returns counterparty ID. */
    public long counterpartyId()     { return counterpartyId; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof FXTrade that)) return false;
        return Objects.equals(tradeRef, that.tradeRef);
    }

    @Override
    public int hashCode() {
        return Objects.hash(tradeRef);
    }

    @Override
    public String toString() {
        // NOTE: counterpartyId is intentionally omitted to prevent PII leaks in log files.
        return "FXTrade[ref=%s, %s/%s, notional=%s %s, rate=%s, side=%s]"
                .formatted(tradeRef, ccy1.getCurrencyCode(), ccy2.getCurrencyCode(),
                           notionalCcy1.toPlainString(), ccy1.getCurrencyCode(), 
                           fxRate.toPlainString(), side);
    }

    /**
     * Fluent builder for {@link FXTrade}.
     */
    public static final class Builder {
        private TradeRef tradeRef;
        private Currency ccy1, ccy2;
        private BigDecimal notionalCcy1, fxRate;
        private Side side;
        private LocalDate tradeDate;
        private long counterpartyId;

        /** Sets trade reference. */
        public Builder tradeRef(TradeRef v)        { this.tradeRef = v; return this; }
        /** Sets currency 1. */
        public Builder ccy1(String code)           { this.ccy1 = Currency.getInstance(code); return this; }
        /** Sets currency 2. */
        public Builder ccy2(String code)           { this.ccy2 = Currency.getInstance(code); return this; }
        /** Sets notional amount in currency 1. */
        public Builder notionalCcy1(BigDecimal v)  { this.notionalCcy1 = v; return this; }
        /** Sets FX exchange rate. */
        public Builder fxRate(BigDecimal v)        { this.fxRate = v; return this; }
        /** Sets execution side. */
        public Builder side(Side v)                { this.side = v; return this; }
        /** Sets trade date. */
        public Builder tradeDate(LocalDate v)      { this.tradeDate = v; return this; }
        /** Sets counterparty ID. */
        public Builder counterpartyId(long v)      { this.counterpartyId = v; return this; }

        /**
         * Validates all invariants and returns a new {@link FXTrade}.
         * 
         * @return a validated {@code FXTrade} instance
         * @throws NullPointerException if any required field is null
         * @throws IllegalStateException if currencies match or values are non-positive
         */
        public FXTrade build() {
            Objects.requireNonNull(tradeRef,     "tradeRef");
            Objects.requireNonNull(ccy1,         "ccy1");
            Objects.requireNonNull(ccy2,         "ccy2");
            Objects.requireNonNull(notionalCcy1, "notionalCcy1");
            Objects.requireNonNull(fxRate,       "fxRate");
            Objects.requireNonNull(side,         "side");
            Objects.requireNonNull(tradeDate,    "tradeDate");
            
            if (ccy1.equals(ccy2)) throw new IllegalStateException("ccy1 and ccy2 must differ");
            if (notionalCcy1.signum() <= 0) throw new IllegalStateException("notionalCcy1 must be > 0");
            if (fxRate.signum() <= 0) throw new IllegalStateException("fxRate must be > 0");
            
            return new FXTrade(this);
        }
    }
}
