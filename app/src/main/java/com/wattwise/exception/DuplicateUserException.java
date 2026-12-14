package com.wattwise.exception;

/**
 * Thrown when trying to register with an email that already exists.
 */
public class DuplicateUserException extends Exception {

    public DuplicateUserException(String message) {
        super(message);
    }
}