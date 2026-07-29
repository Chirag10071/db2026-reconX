package com.dbtraining.reconx.model;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.assertj.core.api.Assertions.assertThat;

class ReconciliationRuleTest {

    @Test
    void matches_exact_returnsTrueForExactMatch() {
        boolean result = ReconciliationRule.EXACT.matches(
            new BigDecimal("100"), new BigDecimal("10"),
            new BigDecimal("100"), new BigDecimal("10")
        );
        assertThat(result).isTrue();
    }
    
    @Test
    void matches_exact_returnsFalseForMismatch() {
        boolean result = ReconciliationRule.EXACT.matches(
            new BigDecimal("100"), new BigDecimal("10"),
            new BigDecimal("100.01"), new BigDecimal("10")
        );
        assertThat(result).isFalse();
    }

    @Test
    void matches_priceTolerance1Pct_returnsTrueWithinTolerance() {
        boolean result = ReconciliationRule.PRICE_TOLERANCE_1PCT.matches(
            new BigDecimal("100"), new BigDecimal("10"),
            new BigDecimal("100.5"), new BigDecimal("10") // 0.5% diff
        );
        assertThat(result).isTrue();
        
        boolean resultFalse = ReconciliationRule.PRICE_TOLERANCE_1PCT.matches(
            new BigDecimal("100"), new BigDecimal("10"),
            new BigDecimal("102"), new BigDecimal("10") // 2% diff
        );
        assertThat(resultFalse).isFalse();
    }
    
    @Test
    void matches_qtyTolerance5Units_returnsTrueWithinTolerance() {
        boolean result = ReconciliationRule.QTY_TOLERANCE_5UNITS.matches(
            new BigDecimal("100"), new BigDecimal("10"),
            new BigDecimal("100"), new BigDecimal("14") 
        );
        assertThat(result).isTrue();
        
        boolean resultFalse = ReconciliationRule.QTY_TOLERANCE_5UNITS.matches(
            new BigDecimal("100"), new BigDecimal("10"),
            new BigDecimal("100"), new BigDecimal("16") 
        );
        assertThat(resultFalse).isFalse();
    }
}
