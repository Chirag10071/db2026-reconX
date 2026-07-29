package com.dbtraining.reconx.dto;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import jakarta.validation.ConstraintViolation;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class TradeRequestValidationTest {

    private static Validator validator;

    @BeforeAll
    static void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void validRequest_hasNoViolations() {
        TradeRequest request = new TradeRequest(
                "EQU-20260603-0001",
                1L,
                1L,
                "EQUITY",
                "BUY",
                new BigDecimal("100"),
                new BigDecimal("50"),
                LocalDate.now()
        );

        Set<ConstraintViolation<TradeRequest>> violations = validator.validate(request);
        assertThat(violations).isEmpty();
    }

    @Test
    void invalidQuantity_triggersViolation() {
        TradeRequest request = new TradeRequest(
                "EQU-20260603-0001",
                1L,
                1L,
                "EQUITY",
                "BUY",
                new BigDecimal("-1"), // Invalid: negative quantity
                new BigDecimal("50"),
                LocalDate.now()
        );

        Set<ConstraintViolation<TradeRequest>> violations = validator.validate(request);
        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getPropertyPath().toString()).isEqualTo("quantity");
    }

    @Test
    void invalidTradeRef_triggersPatternViolation() {
        TradeRequest request = new TradeRequest(
                "foo", // Invalid format
                1L,
                1L,
                "EQUITY",
                "BUY",
                new BigDecimal("100"),
                new BigDecimal("50"),
                LocalDate.now()
        );

        Set<ConstraintViolation<TradeRequest>> violations = validator.validate(request);
        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getMessage()).contains("tradeRef must match AAA-YYYYMMDD-NNNN");
    }
}
