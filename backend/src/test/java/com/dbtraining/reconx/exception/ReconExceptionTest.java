package com.dbtraining.reconx.exception;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class ReconExceptionTest {

    @Test
    void inheritance_allExtendReconException() {
        assertThat(new InvalidTradeException("test")).isInstanceOf(ReconException.class);
        assertThat(new TradeNotFoundException("T1")).isInstanceOf(ReconException.class);
        assertThat(new DuplicateTradeRefException("T1")).isInstanceOf(ReconException.class);
        assertThat(new ReconciliationMismatchException("test")).isInstanceOf(ReconException.class);
    }

    @Test
    void constructors_preserveMessageAndCause() {
        Throwable cause = new RuntimeException("root cause");
        InvalidTradeException ex = new InvalidTradeException("bad trade", cause);
        
        assertThat(ex.getMessage()).isEqualTo("bad trade");
        assertThat(ex.getCause()).isSameAs(cause);
    }
}
