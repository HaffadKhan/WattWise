package com.wattwise.logic;

import com.wattwise.exception.InvalidReadingException;

/**
 * Validates daily meter readings before saving.
 */
public class ReadingValidator {

    /**
     * Validates that the new reading is not lower than the previous reading.
     *
     * @param previousReading previous meter reading (0 if none)
     * @param newReading      new meter reading entered by the user
     * @throws InvalidReadingException if the new reading is invalid
     */
    public void validate(double previousReading, double newReading)
            throws InvalidReadingException {
        if (newReading < 0) {
            throw new InvalidReadingException("Reading cannot be negative.");
        }
        if (previousReading > 0 && newReading < previousReading) {
            throw new InvalidReadingException(
                    "New reading cannot be lower than the previous reading ("
                            + previousReading + " kWh).");
        }
    }
}