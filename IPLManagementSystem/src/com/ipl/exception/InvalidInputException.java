package com.ipl.exception;

/**
 * Thrown when user-supplied data or entity state fails validation rules.
 */
public class InvalidInputException extends IPLException {
    public InvalidInputException(String message) {
        super(message);
    }
}
