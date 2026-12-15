package com.wattwise;

import static org.junit.Assert.assertEquals;

import com.wattwise.logic.BudgetService;

import org.junit.Test;

/**
 * Tests for BudgetService.
 */
public class BudgetServiceTest {

    @Test
    public void budgetPercent_halfBudget_returns50() {
        BudgetService service = new BudgetService();
        assertEquals(50.0, service.budgetPercent(5000, 10000), 0.01);
    }

    @Test
    public void budgetPercent_zeroBudget_returns0() {
        BudgetService service = new BudgetService();
        assertEquals(0.0, service.budgetPercent(5000, 0), 0.01);
    }

    @Test
    public void budgetStatus_greenAmberRed() {
        BudgetService service = new BudgetService();
        assertEquals(0, service.budgetStatus(55.0));   // green <= 70
        assertEquals(1, service.budgetStatus(80.0));   // amber 70-90
        assertEquals(2, service.budgetStatus(95.0));   // red > 90
    }
}