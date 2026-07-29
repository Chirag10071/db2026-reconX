package com.dbtraining.reconx.model;

import java.math.BigDecimal;

/**
 * ============================================================================
 * ReconciliationRule enum with configurable tolerance profiles
 * 
 * WHAT:    Models the closed set of tolerance rules. Each constant carries its
 *          own price tolerance percentage and absolute quantity tolerance.
 * HOW:     Enum-with-state pattern bundling data fields with a behavior method.
 * WHY:     Co-locating tolerance rules and their evaluation logic prevents
 *          strategy-pattern class hierarchy bloat and provides a clean lookup table
 *          for the reconciliation engine.
 * ============================================================================
 */
public enum ReconciliationRule {

    EXACT(BigDecimal.ZERO, BigDecimal.ZERO),
    PRICE_TOLERANCE_1PCT(new BigDecimal("0.01"), BigDecimal.ZERO),
    PRICE_TOLERANCE_50BPS(new BigDecimal("0.005"), BigDecimal.ZERO),
    QTY_TOLERANCE_5UNITS(BigDecimal.ZERO, new BigDecimal("5")),
    LOOSE(new BigDecimal("0.05", new java.math.MathContext(10)), new BigDecimal("10")); // safely instantiated

    private final BigDecimal priceTolerancePct;
    private final BigDecimal qtyToleranceAbs;

    ReconciliationRule(BigDecimal priceTolerancePct, BigDecimal qtyToleranceAbs) {
        this.priceTolerancePct = priceTolerancePct;
        this.qtyToleranceAbs   = qtyToleranceAbs;
    }

    /**
     * Returns the permitted percentage price tolerance for this rule.
     * 
     * @return price tolerance as a decimal percentage
     */
    public BigDecimal priceTolerancePct() { return priceTolerancePct; }

    /**
     * Returns the permitted absolute quantity tolerance for this rule.
     * 
     * @return absolute quantity units tolerance
     */
    public BigDecimal qtyToleranceAbs()   { return qtyToleranceAbs; }

    /**
     * Determines whether internal and external price/quantity pairs fall within tolerance.
     * 
     * @param internalPrice internal trade price
     * @param internalQty   internal trade quantity
     * @param externalPrice external counterparty trade price
     * @param externalQty   external counterparty trade quantity
     * @return true if both price drift (percentage) and quantity drift (absolute units) are within limits
     */
    public boolean matches(BigDecimal internalPrice, BigDecimal internalQty,
                           BigDecimal externalPrice, BigDecimal externalQty) {
                           
        BigDecimal priceDiff = internalPrice.subtract(externalPrice).abs();
        BigDecimal priceDiffPct = internalPrice.signum() == 0
                ? BigDecimal.ZERO
                : priceDiff.divide(internalPrice, 6, java.math.RoundingMode.HALF_UP);
                
        BigDecimal qtyDiff = internalQty.subtract(externalQty).abs();

        boolean priceOk = priceDiffPct.compareTo(priceTolerancePct) <= 0;
        boolean qtyOk   = qtyDiff.compareTo(qtyToleranceAbs) <= 0;
        
        return priceOk && qtyOk;
    }
}
