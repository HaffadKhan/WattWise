package com.wattwise.exception;

/**
 * Thrown when a meter reading is invalid (e.g., lower than previous reading).
 */
public class InvalidReadingException extends Exception {

    public InvalidReadingException(String message) {
        super(message);
    }
}