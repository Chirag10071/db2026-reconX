package com.dbtraining.reconx.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Currency;
import java.util.Objects;

/**
 * ============================================================================
 * Concrete domain model: EquityTrade
 * 
 * WHAT:    Represents an equity stock transaction in the platform.
 * HOW:     Immutable final class implementing {@link TradeType}, constructed 
 *          exclusively via its nested {@link Builder}.
 * WHY:     Enforces strict invariant validation at construction time.
 * ============================================================================
 */
public final class EquityTrade implements TradeType {

    private final TradeRef tradeRef;
    private final String instrumentSymbol;
    private final BigDecimal quantity;
    private final BigDecimal price;
    private final Currency currency;
    private final Side side;
    private final LocalDate tradeDate;
    private final long counterpartyId;

    private EquityTrade(Builder b) {
        this.tradeRef       = b.tradeRef;
        this.instrumentSymbol = b.instrumentSymbol;
        this.quantity       = b.quantity;
        this.price          = b.price;
        this.currency       = b.currency;
        this.side           = b.side;
        this.tradeDate      = b.tradeDate;
        this.counterpartyId = b.counterpartyId;
    }

    /**
     * Creates a new builder for constructing an {@code EquityTrade}.
     * 
     * @return a new {@link Builder} instance
     */
    public static Builder builder() { return new Builder(); }

    @Override public TradeRef tradeRef()     { return tradeRef; }
    @Override public LocalDate tradeDate()   { return tradeDate; }
    @Override public AssetClass assetClass() { return AssetClass.EQUITY; }
    @Override public Money notional()        { return new Money(price.multiply(quantity), currency); }

    /** Returns the equity instrument ticker symbol. */
    public String instrumentSymbol() { return instrumentSymbol; }
    /** Returns the number of shares traded. */
    public BigDecimal quantity()     { return quantity; }
    /** Returns the execution price per share. */
    public BigDecimal price()        { return price; }
    /** Returns the settlement currency. */
    public Currency currency()       { return currency; }
    /** Returns the transaction side (BUY or SELL). */
    public Side side()               { return side; }
    /** Returns the database counterparty identifier. */
    public long counterpartyId()     { return counterpartyId; }

    @Override
    public boolean equals(Object o) {
        
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        EquityTrade that = (EquityTrade) o;
        return Objects.equals(tradeRef, that.tradeRef);
    }

    @Override
    public int hashCode() {
        return Objects.hash(tradeRef);
    }

    @Override
    public String toString() {
        // NOTE: counterpartyId is intentionally omitted to prevent PII leaks in log files.
        return "EquityTrade[ref=%s, symbol=%s, qty=%s, price=%s %s, side=%s]"
                .formatted(tradeRef, instrumentSymbol, quantity.toPlainString(), 
                           price.toPlainString(), currency.getCurrencyCode(), side);
    }

    /**
     * Fluent builder for {@link EquityTrade}.
     */
    public static final class Builder {
        private TradeRef tradeRef;
        private String instrumentSymbol;
        private BigDecimal quantity, price;
        private Currency currency;
        private Side side;
        private LocalDate tradeDate;
        private long counterpartyId;

        /** Sets the trade reference. */
        public Builder tradeRef(TradeRef v)        { this.tradeRef = v; return this; }
        /** Sets the instrument symbol. */
        public Builder instrumentSymbol(String v)  { this.instrumentSymbol = v; return this; }
        /** Sets the quantity. */
        public Builder quantity(BigDecimal v)      { this.quantity = v; return this; }
        /** Sets the price. */
        public Builder price(BigDecimal v)         { this.price = v; return this; }
        /** Sets the currency code. */
        public Builder currency(String code)       { this.currency = Currency.getInstance(code); return this; }
        /** Sets the side. */
        public Builder side(Side v)                { this.side = v; return this; }
        /** Sets the trade date. */
        public Builder tradeDate(LocalDate v)      { this.tradeDate = v; return this; }
        /** Sets the counterparty ID. */
        public Builder counterpartyId(long v)      { this.counterpartyId = v; return this; }

        /**
         * Validates all required fields and invariants, returning a new {@link EquityTrade}.
         * 
         * @return a fully validated {@code EquityTrade} instance
         * @throws NullPointerException  if any required field is null
         */
        public EquityTrade build() {
            Objects.requireNonNull(tradeRef,         "tradeRef");
            Objects.requireNonNull(instrumentSymbol, "instrumentSymbol");
            Objects.requireNonNull(quantity,         "quantity");
            Objects.requireNonNull(price,            "price");
            Objects.requireNonNull(currency,         "currency");
            Objects.requireNonNull(side,             "side");
            Objects.requireNonNull(tradeDate,        "tradeDate");
            return new EquityTrade(this);
        }
    }
}
