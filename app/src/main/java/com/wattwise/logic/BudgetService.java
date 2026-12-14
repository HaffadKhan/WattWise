package com.wattwise.logic;

import com.wattwise.util.Constants;

/**
 * Handles budget ring percent and status colour thresholds.
 */
public class BudgetService {

    /**
     * Budget ring percent = estimated bill ÷ monthly budget × 100.
     */
    public double budgetPercent(double estimatedBill, double monthlyBudget) {
        if (monthlyBudget <= 0) {
            return 0;
        }
        return (estimatedBill / monthlyBudget) * 100.0;
    }

    /**
     * Returns status colour category based on percent used.
     * 0 = green (<= 70%), 1 = amber (70–90%), 2 = red (> 90%).
     */
    public int budgetStatus(double percent) {
        if (percent <= Constants.BUDGET_GREEN_MAX) {
            return 0;
        } else if (percent <= Constants.BUDGET_AMBER_MAX) {
            return 1;
        } else {
            return 2;
        }
    }
}