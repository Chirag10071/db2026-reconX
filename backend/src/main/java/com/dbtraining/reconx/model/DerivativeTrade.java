package com.dbtraining.reconx.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Currency;
import java.util.Objects;

/**
 * ============================================================================
 * Concrete domain model: DerivativeTrade
 * 
 * WHAT:    Represents an options or derivatives transaction.
 * HOW:     Immutable final class implementing {@link TradeType}, constructed
 *          exclusively via its nested {@link Builder}.
 * WHY:     Enforces strike price, option type, and expiration invariants.
 * ============================================================================
 */
public final class DerivativeTrade implements TradeType {

    /** Option style classification. */
    public enum OptionType { 
        /** Call option contract. */
        CALL, 
        /** Put option contract. */
        PUT 
    }

    private final TradeRef tradeRef;
    private final String underlying;
    private final BigDecimal strike;
    private final BigDecimal quantity;
    private final LocalDate expiry;
    private final OptionType optionType;
    private final Currency currency;
    private final Side side;
    private final LocalDate tradeDate;
    private final long counterpartyId;

    private DerivativeTrade(Builder b) {
        this.tradeRef       = b.tradeRef;
        this.underlying     = b.underlying;
        this.strike         = b.strike;
        this.quantity       = b.quantity;
        this.expiry         = b.expiry;
        this.optionType     = b.optionType;
        this.currency       = b.currency;
        this.side           = b.side;
        this.tradeDate      = b.tradeDate;
        this.counterpartyId = b.counterpartyId;
    }

    /**
     * Creates a new builder for constructing a {@code DerivativeTrade}.
     * 
     * @return a new {@link Builder} instance
     */
    public static Builder builder() { return new Builder(); }

    @Override public TradeRef tradeRef()     { return tradeRef; }
    @Override public LocalDate tradeDate()   { return tradeDate; }
    @Override public AssetClass assetClass() { return AssetClass.DERIVATIVE; }
    @Override public Money notional()        { return new Money(strike.multiply(quantity), currency); }

    /** Returns underlying asset identifier. */
    public String underlying()       { return underlying; }
    /** Returns option strike price. */
    public BigDecimal strike()       { return strike; }
    /** Returns contract quantity. */
    public BigDecimal quantity()     { return quantity; }
    /** Returns expiration date. */
    public LocalDate expiry()        { return expiry; }
    /** Returns option type (CALL/PUT). */
    public OptionType optionType()   { return optionType; }
    /** Returns settlement currency. */
    public Currency currency()       { return currency; }
    /** Returns execution side. */
    public Side side()               { return side; }
    /** Returns counterparty ID. */
    public long counterpartyId()     { return counterpartyId; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DerivativeTrade that)) return false;
        return Objects.equals(tradeRef, that.tradeRef);
    }

    @Override
    public int hashCode() {
        return Objects.hash(tradeRef);
    }

    @Override
    public String toString() {
        // NOTE: counterpartyId is intentionally omitted to prevent PII leaks in log files.
        return "DerivativeTrade[ref=%s, %s %s on %s, strike=%s %s, qty=%s, expiry=%s, side=%s]"
                .formatted(tradeRef, optionType, underlying, tradeDate, 
                           strike.toPlainString(), currency.getCurrencyCode(), 
                           quantity.toPlainString(), expiry, side);
    }

    /**
     * Fluent builder for {@link DerivativeTrade}.
     */
    public static final class Builder {
        private TradeRef tradeRef;
        private String underlying;
        private BigDecimal strike, quantity;
        private LocalDate expiry, tradeDate;
        private OptionType optionType;
        private Currency currency;
        private Side side;
        private long counterpartyId;

        /** Sets trade reference. */
        public Builder tradeRef(TradeRef v)        { this.tradeRef = v; return this; }
        /** Sets underlying asset. */
        public Builder underlying(String v)        { this.underlying = v; return this; }
        /** Sets strike price. */
        public Builder strike(BigDecimal v)        { this.strike = v; return this; }
        /** Sets quantity. */
        public Builder quantity(BigDecimal v)      { this.quantity = v; return this; }
        /** Sets expiration date. */
        public Builder expiry(LocalDate v)         { this.expiry = v; return this; }
        /** Sets option type. */
        public Builder optionType(OptionType v)    { this.optionType = v; return this; }
        /** Sets currency code. */
        public Builder currency(String code)       { this.currency = Currency.getInstance(code); return this; }
        /** Sets execution side. */
        public Builder side(Side v)                { this.side = v; return this; }
        /** Sets trade date. */
        public Builder tradeDate(LocalDate v)      { this.tradeDate = v; return this; }
        /** Sets counterparty ID. */
        public Builder counterpartyId(long v)      { this.counterpartyId = v; return this; }

        /**
         * Validates all invariants and returns a new {@link DerivativeTrade}.
         * 
         * @return a validated {@code DerivativeTrade} instance
         * @throws NullPointerException if any required field is null
         * @throws IllegalStateException if strike/quantity are non-positive or expiry precedes trade date
         */
        public DerivativeTrade build() {
            Objects.requireNonNull(tradeRef,   "tradeRef");
            Objects.requireNonNull(underlying, "underlying");
            Objects.requireNonNull(strike,     "strike");
            Objects.requireNonNull(quantity,   "quantity");
            Objects.requireNonNull(expiry,     "expiry");
            Objects.requireNonNull(optionType, "optionType");
            Objects.requireNonNull(currency,   "currency");
            Objects.requireNonNull(side,       "side");
            Objects.requireNonNull(tradeDate,  "tradeDate");
            
            if (strike.signum() <= 0)   throw new IllegalStateException("strike must be > 0");
            if (quantity.signum() <= 0) throw new IllegalStateException("quantity must be > 0");
            if (expiry.isBefore(tradeDate))
                throw new IllegalStateException("expiry cannot be before tradeDate");
                
            return new DerivativeTrade(this);
        }
    }
}
