package com.wattwise.logic;

import com.wattwise.model.Appliance;
import com.wattwise.model.Tariff;

import java.util.ArrayList;
import java.util.List;

/**
 * Generates personalised and general energy-saving tips using rules.
 */
public class TipsProvider {

    public String slabTip(double unitsSoFar, double forecastUnits, List<Tariff> slabs) {
        SlabAdvisor advisor = new SlabAdvisor();
        int remaining = advisor.unitsToNextSlab(unitsSoFar, slabs);
        if (remaining > 0) {
            return "You are " + remaining + " units away from the next slab. "
                    + "Crossing it raises the rate on all your units.";
        }
        return "You are already in the highest configured slab. Focus on reducing overall usage.";
    }

    public String topApplianceTip(List<Appliance> appliances, double totalUnits) {
        if (appliances.isEmpty() || totalUnits <= 0) {
            return "Add your appliances to get personalised saving tips.";
        }
        Appliance top = appliances.get(0);
        for (Appliance a : appliances) {
            if (a.getMonthlyKwh() > top.getMonthlyKwh()) {
                top = a;
            }
        }
        double share = (top.getMonthlyKwh() / totalUnits) * 100.0;
        return top.getName() + " uses " + Math.round(share)
                + "% of your units. Consider reducing its usage.";
    }

    public List<String> generalTips() {
        List<String> tips = new ArrayList<>();
        tips.add("Switch to LED bulbs");
        tips.add("Unplug chargers when idle");
        tips.add("Clean AC filters monthly");
        return tips;
    }
}