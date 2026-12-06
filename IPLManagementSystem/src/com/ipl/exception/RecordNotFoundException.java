package com.ipl.exception;

/**
 * Thrown when a requested team, player, or match cannot be found.
 */
public class RecordNotFoundException extends IPLException {
    public RecordNotFoundException(String message) {
        super(message);
    }
}
