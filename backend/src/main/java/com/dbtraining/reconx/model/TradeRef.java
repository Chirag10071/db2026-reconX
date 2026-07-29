package com.dbtraining.reconx.model;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * ============================================================================
 * Immutable value object: TradeRef (natural business key for a trade)
 * 
 * WHAT:    Strongly-typed wrapper around the trade reference string. Format:
 *          AAA-YYYYMMDD-NNNN (3 letters, 8-digit date, 4 digits).
 * HOW:     Compact constructor validates against the regex pattern; null and
 *          malformed strings fail immediately at construction.
 * WHY:     A bare String trade reference can be easily confused with counterparty
 *          names or instrument symbols. TradeRef as a distinct type turns such
 *          mix-ups into compile errors.
 * ============================================================================
 * 
 * @param value the validated trade reference string conforming to AAA-YYYYMMDD-NNNN
 */
public record TradeRef(String value) {

    private static final Pattern PATTERN = Pattern.compile("^[A-Z]{3}-\\d{8}-\\d{4}$");

    /**
     * Compact constructor validating the trade reference pattern format.
     * 
     * @throws NullPointerException     if the value is null
     * @throws IllegalArgumentException if the value fails regex pattern matching
     */
    public TradeRef {
        Objects.requireNonNull(value, "tradeRef value");
        if (!PATTERN.matcher(value).matches()) {
            throw new IllegalArgumentException(
                    "Invalid tradeRef format '%s' — expected AAA-YYYYMMDD-NNNN".formatted(value));
        }
    }

    /**
     * Static factory method to instantiate a TradeRef.
     * 
     * @param value the raw trade reference string
     * @return a validated {@code TradeRef} instance
     */
    public static TradeRef of(String value) {
        return new TradeRef(value);
    }

    /**
     * Returns the underlying string value of the trade reference.
     * 
     * @return the trade reference string
     */
    @Override
    public String toString() {
        return value;
    }
}
