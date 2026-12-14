package com.wattwise;

import org.junit.runner.RunWith;
import org.junit.runners.Suite;

/**
 * Test Suite that groups all JUnit test cases.
 * Demonstrates grouping multiple test cases (LIS Topic 11).
 */
@RunWith(Suite.class)
@Suite.SuiteClasses({
        BillCalculatorTest.class,
        ForecastEngineTest.class,
        ReadingValidatorTest.class,
        SlabAdvisorTest.class
})
public class AllTestsSuite {
    // Empty class; used only as a suite holder
}