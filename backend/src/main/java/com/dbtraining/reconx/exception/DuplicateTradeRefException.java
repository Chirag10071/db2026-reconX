package com.dbtraining.reconx.exception;

/**
 * 409 Conflict: raised when attempting to ingest a trade reference that already exists.
 */
public class DuplicateTradeRefException extends ReconException {
    
    /**
     * Constructs an exception for the duplicate trade reference.
     * 
     * @param tradeRef the duplicated trade reference string
     */
    public DuplicateTradeRefException(String tradeRef) {
        super("Duplicate tradeRef: " + tradeRef);
    }

    /**
     * Constructs an exception for the duplicate trade reference with a chained cause.
     * 
     * @param tradeRef the duplicated trade reference string
     * @param cause    the underlying root cause throwable
     */
    public DuplicateTradeRefException(String tradeRef, Throwable cause) {
        super("Duplicate tradeRef: " + tradeRef, cause);
    }
}
