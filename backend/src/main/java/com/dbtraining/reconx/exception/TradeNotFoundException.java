package com.dbtraining.reconx.exception;

/**
 * 404 Not Found: raised when the specified trade reference does not exist in the repository.
 */
public class TradeNotFoundException extends ReconException {
    
    /**
     * Constructs an exception for the missing trade reference.
     * 
     * @param tradeRef the missing trade reference string
     */
    public TradeNotFoundException(String tradeRef) {
        super("Trade not found: " + tradeRef);
    }

    /**
     * Constructs an exception for the missing trade reference with a chained cause.
     * 
     * @param tradeRef the missing trade reference string
     * @param cause    the underlying root cause throwable
     */
    public TradeNotFoundException(String tradeRef, Throwable cause) {
        super("Trade not found: " + tradeRef, cause);
    }
}
