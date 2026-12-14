package com.wattwise;

import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.wattwise.exception.InvalidReadingException;
import com.wattwise.logic.ReadingValidator;

import org.junit.Test;

/**
 * Tests for ReadingValidator exception handling.
 */
public class ReadingValidatorTest {

    @Test
    public void validReading_doesNotThrow() throws InvalidReadingException {
        ReadingValidator validator = new ReadingValidator();
        validator.validate(31400, 31410);
        assertTrue(true);
    }

    @Test
    public void lowerReading_throwsInvalidReadingException() {
        ReadingValidator validator = new ReadingValidator();
        try {
            validator.validate(31400, 31390);
            fail("Expected InvalidReadingException");
        } catch (InvalidReadingException e) {
            assertTrue(e.getMessage().contains("lower"));
        }
    }

    @Test
    public void negativeReading_throwsInvalidReadingException() {
        ReadingValidator validator = new ReadingValidator();
        try {
            validator.validate(0, -5);
            fail("Expected InvalidReadingException");
        } catch (InvalidReadingException e) {
            assertTrue(e.getMessage().contains("negative"));
        }
    }
}