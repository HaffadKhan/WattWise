package com.wattwise;

import org.junit.runner.RunWith;
import org.junit.runners.Suite;

/**
 * Test Suite that groups all JUnit test cases (LIS Topic 11).
 */
@RunWith(Suite.class)
@Suite.SuiteClasses({
        BillCalculatorTest.class,
        ForecastEngineTest.class,
        ReadingValidatorTest.class,
        SlabAdvisorTest.class,
        BudgetServiceTest.class,
        ComparisonServiceTest.class,
        TipsProviderTest.class,
        GenericUtilsTest.class,
        ReadingStackTest.class,
        LinkedReadingQueueTest.class
})
public class AllTestsSuite {
}