package com.wattwise;

import static org.junit.Assert.assertEquals;

import com.wattwise.logic.ComparisonService;

import org.junit.Test;

/**
 * Tests for ComparisonService.
 */
public class ComparisonServiceTest {

    @Test
    public void percentDifference_higherUsage_returnsPositive() {
        ComparisonService service = new ComparisonService();
        assertEquals(17.0, service.percentDifference(227, 194), 0.5);
    }

    @Test
    public void percentDifference_lowerUsage_returnsNegative() {
        ComparisonService service = new ComparisonService();
        assertEquals(-10.0, service.percentDifference(90, 100), 0.01);
    }

    @Test
    public void percentDifference_zeroPrevious_returnsZero() {
        ComparisonService service = new ComparisonService();
        assertEquals(0.0, service.percentDifference(100, 0), 0.01);
    }
}