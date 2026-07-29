package com.dbtraining.reconx.exception;

/**
 * ============================================================================
 * Root of the domain exception hierarchy
 * 
 * WHAT:    Abstract parent for every domain-level exception raised by the
 *          reconciliation service.
 * HOW:     Extends {@link RuntimeException} to avoid checked-exception noise
 *          on controller signatures. All domain subclasses reside in this package.
 * WHY:     A single root enables a centralized {@code @RestControllerAdvice} to
 *          catch {@code ReconException} and map every domain subtype to an
 *          RFC-7807 ProblemDetail without requiring individual handlers.
 * ============================================================================
 */
public abstract class ReconException extends RuntimeException {
    
    /**
     * Constructs a new reconciliation exception with the specified detail message.
     * 
     * @param message the detail message explaining the cause of the exception
     */
    protected ReconException(String message) { 
        super(message); 
    }
    
    /**
     * Constructs a new reconciliation exception with the specified detail message and cause.
     * 
     * @param message the detail message explaining the cause of the exception
     * @param cause   the underlying root cause throwable
     */
    protected ReconException(String message, Throwable cause) { 
        super(message, cause); 
    }
}
