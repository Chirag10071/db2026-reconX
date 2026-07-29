package com.dbtraining.reconx.exception;

/**
 * 422 Unprocessable: raised when internal and external trades fail reconciliation tolerances.
 */
public class ReconciliationMismatchException extends ReconException {
    
    /**
     * Constructs an exception with the specified reconciliation mismatch description.
     * 
     * @param message the detail message explaining the mismatch
     */
    public ReconciliationMismatchException(String message) { 
        super(message); 
    }

    /**
     * Constructs an exception with the specified message and cause.
     * 
     * @param message the detail message explaining the mismatch
     * @param cause   the underlying root cause throwable
     */
    public ReconciliationMismatchException(String message, Throwable cause) { 
        super(message, cause); 
    }
}
