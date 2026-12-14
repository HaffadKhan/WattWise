package com.wattwise.exception;

/**
 * Thrown when login authentication fails.
 */
public class AuthException extends Exception {

    public AuthException(String message) {
        super(message);
    }
}