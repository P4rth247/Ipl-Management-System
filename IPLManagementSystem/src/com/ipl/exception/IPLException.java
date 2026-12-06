package com.ipl.exception;

/**
 * Base checked exception for all IPL Management System domain errors.
 */
public class IPLException extends Exception {
    public IPLException(String message) {
        super(message);
    }

    public IPLException(String message, Throwable cause) {
        super(message, cause);
    }
}
