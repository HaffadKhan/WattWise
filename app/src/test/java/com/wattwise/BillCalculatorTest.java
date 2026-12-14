package com.wattwise;

import static org.junit.Assert.assertEquals;

import com.wattwise.logic.BillCalculator;
import com.wattwise.model.BillSummary;
import com.wattwise.model.ChargeConfig;
import com.wattwise.model.Tariff;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

/**
 * TDD tests for BillCalculator using the real K-Electric bill case (Nov-2026, A1-R).
 */
public class BillCalculatorTest {

    private ChargeConfig createRealConfig() {
        return new ChargeConfig(
                350.00,
                0.5194,
                "Sep-26",
                2.3673,
                3.23,
                1.5,
                18.0,
                40.00
        );
    }

    private List<Tariff> createSlabs() {
        List<Tariff> slabs = new ArrayList<>();
        slabs.add(new Tariff(1, 100, 22.44));
        slabs.add(new Tariff(101, 200, 28.91));
        slabs.add(new Tariff(201, 300, 33.10));
        slabs.add(new Tariff(301, 400, 37.99));
        return slabs;
    }

    @Test
    public void realBillCase_227Units_shouldMatchKElectric() {
        BillCalculator calculator = new BillCalculator();
        ChargeConfig config = createRealConfig();
        List<Tariff> slabs = createSlabs();

        BillSummary summary = calculator.calculate(
                227, 1.0, 194, slabs, config);

        assertEquals(7_513.70, summary.getEnergyCharges(), 0.01);
        assertEquals(117.90, summary.getUqaCharges(), 0.01);
        assertEquals(459.26, summary.getFcaCharges(), 0.01);
        assertEquals(733.21, summary.getPhlCharges(), 0.01);
        assertEquals(9_174.07, summary.getElectricityCharges(), 0.01);
        assertEquals(132.36, summary.getDuty(), 0.01);
        assertEquals(1_675.16, summary.getSalesTax(), 0.01);
        assertEquals(40.00, summary.getMuct(), 0.01);
        assertEquals(11_021.59, summary.getTotal(), 0.01);
        assertEquals(458.70, summary.getLateFeeFivePercent(), 0.01);
        assertEquals(917.41, summary.getLateFeeTenPercent(), 0.01);
        assertEquals(11_022.0, summary.getPayableAmount(), 0.01);
    }
}