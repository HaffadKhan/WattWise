package com.wattwise.logic;

import com.wattwise.model.BillSummary;
import com.wattwise.model.ChargeConfig;
import com.wattwise.model.Tariff;

import java.util.List;

/**
 * Forecasts cycle-end units and bill based on usage so far.
 */
public class ForecastEngine {

    /**
     * Forecast units = (units so far ÷ days elapsed in cycle) × cycle days.
     */
    public double forecastUnits(double unitsSoFar, int daysElapsed, int cycleDays) {
        if (daysElapsed <= 0) {
            return 0;
        }
        return (unitsSoFar / daysElapsed) * cycleDays;
    }

    /**
     * Forecast bill using BillCalculator on the forecast units.
     */
    public BillSummary forecastBill(double unitsSoFar, int daysElapsed, int cycleDays,
                                    double sanctionedLoad, double fcaUnits,
                                    List<Tariff> slabs, ChargeConfig config) {
        double forecast = forecastUnits(unitsSoFar, daysElapsed, cycleDays);
        BillCalculator calculator = new BillCalculator();
        return calculator.calculate(forecast, sanctionedLoad, fcaUnits, slabs, config);
    }

    /**
     * Daily average = units so far ÷ days elapsed.
     */
    public double dailyAverage(double unitsSoFar, int daysElapsed) {
        if (daysElapsed <= 0) {
            return 0;
        }
        return unitsSoFar / daysElapsed;
    }
}