package com.wattwise.exception;

/**
 * Thrown when tariff configuration is invalid or missing.
 */
public class TariffConfigException extends Exception {

    public TariffConfigException(String message) {
        super(message);
    }
}