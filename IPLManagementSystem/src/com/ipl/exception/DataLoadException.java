package com.ipl.exception;

/**
 * Thrown when loading or parsing external CSV tournament data fails.
 */
public class DataLoadException extends IPLException {
    public DataLoadException(String message) {
        super(message);
    }

    public DataLoadException(String message, Throwable cause) {
        super(message, cause);
    }
}
