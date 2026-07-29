package com.dbtraining.reconx.model;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TradeRefTest {

    @Test
    void of_validFormat_createsInstance() {
        TradeRef ref = TradeRef.of("EQU-20260602-0001");
        assertThat(ref.value()).isEqualTo("EQU-20260602-0001");
        assertThat(ref.toString()).isEqualTo("EQU-20260602-0001");
    }

    @Test
    void of_invalidFormat_throwsException() {
        assertThatThrownBy(() -> TradeRef.of("foo"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("expected AAA-YYYYMMDD-NNNN");
    }
    
    @Test
    void of_null_throwsException() {
        assertThatThrownBy(() -> TradeRef.of(null))
                .isInstanceOf(NullPointerException.class);
    }
}
