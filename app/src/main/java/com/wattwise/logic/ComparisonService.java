package com.wattwise.logic;

/**
 * Compares current month's usage with the previous month.
 */
public class ComparisonService {

    /**
     * Returns the percentage difference between current and previous units.
     * Positive means higher usage than last month, negative means lower.
     */
    public double percentDifference(double currentUnits, double previousUnits) {
        if (previousUnits <= 0) {
            return 0;
        }
        return ((currentUnits - previousUnits) / previousUnits) * 100.0;
    }
}