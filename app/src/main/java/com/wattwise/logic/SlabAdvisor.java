package com.wattwise.logic;

import com.wattwise.model.Tariff;

import java.util.List;

/**
 * Advises the user about distance to the next tariff slab boundary.
 */
public class SlabAdvisor {

    /**
     * Returns the number of units remaining to reach the next slab boundary.
     * Returns 0 if already in the last slab.
     */
    public int unitsToNextSlab(double currentUnits, List<Tariff> slabs) {
        for (Tariff slab : slabs) {
            if (currentUnits <= slab.getToUnits()) {
                return (int) Math.max(0, slab.getToUnits() - currentUnits);
            }
        }
        return 0;
    }

    /**
     * Returns true if the forecast crosses into a higher slab.
     */
    public boolean forecastCrossesNextSlab(double forecastUnits, List<Tariff> slabs) {
        if (slabs.isEmpty()) {
            return false;
        }
        return forecastUnits > slabs.get(0).getToUnits();
    }
}