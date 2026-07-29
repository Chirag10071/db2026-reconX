package com.dbtraining.reconx.model;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.Objects;

/**
 * ============================================================================
 * Immutable value object: Money
 * 
 * WHAT:    Record bundling a {@link BigDecimal} amount with a {@link Currency}.
 *          Used everywhere a monetary value crosses a boundary (DTO, event, metric).
 * HOW:     Compact constructor enforces: non-null amount, non-null currency,
 *          non-negative amount. {@link BigDecimal} prevents accumulating
 *          floating-point rounding errors during financial aggregation.
 * WHY:     Passing raw BigDecimal loses currency context. Money makes currency
 *          mismatches fail at the type level: {@link #plus(Money)} throws if currencies differ.
 * ============================================================================
 * 
 * @param amount   the numerical monetary value, guaranteed non-negative
 * @param currency the ISO-4211 currency instance
 */
public record Money(BigDecimal amount, Currency currency) {

    /**
     * Compact constructor validating monetary invariants.
     * 
     * @throws NullPointerException     if amount or currency is null
     * @throws IllegalArgumentException if amount is negative
     */
    public Money {
        Objects.requireNonNull(amount, "amount");
        Objects.requireNonNull(currency, "currency");
        if (amount.signum() < 0) {
            throw new IllegalArgumentException("Money amount cannot be negative: " + amount);
        }
    }

    /**
     * Factory method creating a Money instance from string amount and currency code.
     * 
     * @param amount       the string representation of the decimal amount
     * @param currencyCode the three-letter ISO currency code (e.g., "USD")
     * @return a new validated {@code Money} instance
     */
    public static Money of(String amount, String currencyCode) {
        return new Money(new BigDecimal(amount), Currency.getInstance(currencyCode));
    }

    /**
     * Factory method creating a Money instance from BigDecimal amount and currency code.
     * 
     * @param amount       the BigDecimal amount
     * @param currencyCode the three-letter ISO currency code (e.g., "USD")
     * @return a new validated {@code Money} instance
     */
    public static Money of(BigDecimal amount, String currencyCode) {
        return new Money(amount, Currency.getInstance(currencyCode));
    }

    /**
     * Adds another Money amount of the exact same currency.
     * 
     * @param other the other Money instance to add
     * @return a new {@code Money} representing the summed total
     * @throws IllegalArgumentException if the currencies do not match
     */
    public Money plus(Money other) {
        if (!this.currency.equals(other.currency())) {
            throw new IllegalArgumentException(
                    "Cannot add %s to %s — currency mismatch".formatted(other.currency(), this.currency));
        }
        return new Money(this.amount.add(other.amount()), this.currency);
    }

    /**
     * Multiplies the monetary amount by the given factor.
     * 
     * @param multiplier the scaling factor
     * @return a new scaled {@code Money} instance
     */
    public Money times(BigDecimal multiplier) {
        return new Money(this.amount.multiply(multiplier), this.currency);
    }
}
