package com.ipl.exception;

/**
 * Thrown when attempting to create a team, player, or match with an existing ID or name.
 */
public class DuplicateRecordException extends IPLException {
    public DuplicateRecordException(String message) {
        super(message);
    }
}
