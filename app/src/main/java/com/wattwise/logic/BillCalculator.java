package com.wattwise.logic;

import com.wattwise.model.BillSummary;
import com.wattwise.model.ChargeConfig;
import com.wattwise.model.Tariff;

import java.util.List;

/**
 * Calculates electricity bills using the real K-Electric structure.
 * All formulas are verified against a real bill (Nov-2026, A1-R, 227 units).
 */
public class BillCalculator {

    /**
     * Finds the applicable slab rate for the given units.
     * The slab rate applies to ALL units (non-incremental).
     */
    public double findSlabRate(double units, List<Tariff> slabs) {
        for (Tariff slab : slabs) {
            if (slab.matches(units)) {
                return slab.getRate();
            }
        }
        // If units exceed the last defined slab, use the last slab's rate
        if (!slabs.isEmpty()) {
            return slabs.get(slabs.size() - 1).getRate();
        }
        return 0.0;
    }

    /**
     * Calculates the full bill summary.
     *
     * @param units           total units consumed in this cycle
     * @param sanctionedLoad  sanctioned load in kW
     * @param fcaUnits        units from the FCA month (taken from history)
     * @param slabs           tariff slabs configured for the user
     * @param config          charge configuration
     * @return immutable BillSummary with all components
     */
    public BillSummary calculate(double units, double sanctionedLoad, double fcaUnits,
                                 List<Tariff> slabs, ChargeConfig config) {

        // 1. Fixed charges = sanctioned load × fixed per kW
        double fixed = sanctionedLoad * config.getFixedPerKw();

        // 2. Energy charges = units × slab rate (applies to ALL units)
        double slabRate = findSlabRate(units, slabs);
        double energy = units * slabRate;

        // 3. Uniform Quarterly Adjustment = units × UQA rate
        double uqa = units * config.getUqaRate();

        // 4. FCA = FCA month units × FCA rate
        double fca = fcaUnits * config.getFcaRate();

        // 5. PHL surcharge = units × PHL rate
        double phl = units * config.getPhlRate();

        // 6. Electricity charges = sum of the five lines above
        double electricityCharges = fixed + energy + uqa + fca + phl;

        // 7. Electricity duty = duty% × (electricity charges − fixed charges)
        double duty = (config.getDutyPct() / 100.0) * (electricityCharges - fixed);

        // 8. Sales tax = salesTax% × (electricity charges + duty)
        double salesTax = (config.getSalesTaxPct() / 100.0) * (electricityCharges + duty);

        // 9. MUCT (KMC) = flat amount
        double muct = config.getMuct();

        // 10. Total = electricity charges + duty + sales tax + MUCT
        double total = electricityCharges + duty + salesTax + muct;

        // 11. Late payment surcharge = 5% / 10% of electricity charges
        double lateFeeFive = 0.05 * electricityCharges;
        double lateFeeTen = 0.10 * electricityCharges;

        // 12. Payable amount rounded to nearest rupee
        double payable = Math.round(total);

        return new BillSummary(
                units, fixed, energy, uqa, fca, phl,
                electricityCharges, duty, salesTax, muct,
                total, lateFeeFive, lateFeeTen, payable);
    }
}