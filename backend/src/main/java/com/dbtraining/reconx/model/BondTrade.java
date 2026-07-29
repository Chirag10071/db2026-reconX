package com.dbtraining.reconx.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Currency;
import java.util.Objects;

/**
 * ============================================================================
 * Concrete domain model: BondTrade
 * 
 * WHAT:    Represents a fixed-income bond transaction.
 * HOW:     Immutable final class implementing {@link TradeType}, constructed
 *          exclusively via its nested {@link Builder}.
 * WHY:     Enforces ISIN validation and maturity date constraints.
 * ============================================================================
 */
public final class BondTrade implements TradeType {

    private final TradeRef tradeRef;
    private final String isin;
    private final BigDecimal faceValue;
    private final BigDecimal couponRate;
    private final LocalDate maturityDate;
    private final Currency currency;
    private final Side side;
    private final LocalDate tradeDate;
    private final long counterpartyId;

    private BondTrade(Builder b) {
        this.tradeRef       = b.tradeRef;
        this.isin           = b.isin;
        this.faceValue      = b.faceValue;
        this.couponRate     = b.couponRate;
        this.maturityDate   = b.maturityDate;
        this.currency       = b.currency;
        this.side           = b.side;
        this.tradeDate      = b.tradeDate;
        this.counterpartyId = b.counterpartyId;
    }

    /**
     * Creates a new builder for constructing a {@code BondTrade}.
     * 
     * @return a new {@link Builder} instance
     */
    public static Builder builder() { return new Builder(); }

    @Override public TradeRef tradeRef()     { return tradeRef; }
    @Override public LocalDate tradeDate()   { return tradeDate; }
    @Override public AssetClass assetClass() { return AssetClass.BOND; }
    @Override public Money notional()        { return new Money(faceValue, currency); }

    /** Returns the 12-character ISIN. */
    public String isin()              { return isin; }
    /** Returns bond face value. */
    public BigDecimal faceValue()     { return faceValue; }
    /** Returns coupon rate percentage. */
    public BigDecimal couponRate()    { return couponRate; }
    /** Returns maturity date. */
    public LocalDate maturityDate()   { return maturityDate; }
    /** Returns settlement currency. */
    public Currency currency()        { return currency; }
    /** Returns execution side. */
    public Side side()                { return side; }
    /** Returns counterparty ID. */
    public long counterpartyId()      { return counterpartyId; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BondTrade that)) return false;
        return Objects.equals(tradeRef, that.tradeRef);
    }

    @Override
    public int hashCode() {
        return Objects.hash(tradeRef);
    }

    @Override
    public String toString() {
        // NOTE: counterpartyId is intentionally omitted to prevent PII leaks in log files.
        return "BondTrade[ref=%s, isin=%s, face=%s %s, coupon=%s, maturity=%s, side=%s]"
                .formatted(tradeRef, isin, faceValue.toPlainString(), currency.getCurrencyCode(),
                           couponRate.toPlainString(), maturityDate, side);
    }

    /**
     * Fluent builder for {@link BondTrade}.
     */
    public static final class Builder {
        private TradeRef tradeRef;
        private String isin;
        private BigDecimal faceValue, couponRate;
        private LocalDate maturityDate, tradeDate;
        private Currency currency;
        private Side side;
        private long counterpartyId;

        /** Sets trade reference. */
        public Builder tradeRef(TradeRef v)        { this.tradeRef = v; return this; }
        /** Sets ISIN code. */
        public Builder isin(String v)              { this.isin = v; return this; }
        /** Sets face value. */
        public Builder faceValue(BigDecimal v)     { this.faceValue = v; return this; }
        /** Sets coupon rate. */
        public Builder couponRate(BigDecimal v)    { this.couponRate = v; return this; }
        /** Sets maturity date. */
        public Builder maturityDate(LocalDate v)   { this.maturityDate = v; return this; }
        /** Sets currency code. */
        public Builder currency(String code)       { this.currency = Currency.getInstance(code); return this; }
        /** Sets execution side. */
        public Builder side(Side v)                { this.side = v; return this; }
        /** Sets trade date. */
        public Builder tradeDate(LocalDate v)      { this.tradeDate = v; return this; }
        /** Sets counterparty ID. */
        public Builder counterpartyId(long v)      { this.counterpartyId = v; return this; }

        /**
         * Validates all invariants and returns a new {@link BondTrade}.
         * 
         * @return a validated {@code BondTrade} instance
         * @throws NullPointerException if any required field is null
         * @throws IllegalStateException if ISIN length is invalid or maturity is before trade date
         */
        public BondTrade build() {
            Objects.requireNonNull(tradeRef,     "tradeRef");
            Objects.requireNonNull(isin,         "isin");
            Objects.requireNonNull(faceValue,    "faceValue");
            Objects.requireNonNull(couponRate,   "couponRate");
            Objects.requireNonNull(maturityDate, "maturityDate");
            Objects.requireNonNull(currency,     "currency");
            Objects.requireNonNull(side,         "side");
            Objects.requireNonNull(tradeDate,    "tradeDate");
            
            if (isin.length() != 12) {
                throw new IllegalStateException("ISIN must be exactly 12 characters");
            }
            if (!maturityDate.isAfter(tradeDate)) {
                throw new IllegalStateException("maturityDate cannot be before tradeDate");
            }
            if (faceValue.signum() <= 0) {
                throw new IllegalStateException("faceValue must be > 0");
            }
            if (couponRate.signum() < 0) {
                throw new IllegalStateException("couponRate cannot be negative");
            }
            
            return new BondTrade(this);
        }
    }
}
