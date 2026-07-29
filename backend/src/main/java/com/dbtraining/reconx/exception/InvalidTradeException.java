package com.dbtraining.reconx.exception;

/**
 * 400 Bad Request: raised when a trade fails business validation rules.
 */
public class InvalidTradeException extends ReconException {
    
    /**
     * Constructs an exception with the specified error message.
     * 
     * @param message the detail message explaining the validation failure
     */
    public InvalidTradeException(String message) { 
        super(message); 
    }

    /**
     * Constructs an exception with the specified message and cause.
     * 
     * @param message the detail message explaining the validation failure
     * @param cause   the underlying root cause throwable
     */
    public InvalidTradeException(String message, Throwable cause) { 
        super(message, cause); 
    }
}
