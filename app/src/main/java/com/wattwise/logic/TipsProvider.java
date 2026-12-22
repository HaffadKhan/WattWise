package com.wattwise.logic;

import com.wattwise.model.Appliance;
import com.wattwise.model.Tariff;

import java.util.ArrayList;
import java.util.List;

/**
 * Generates personalised and dynamic energy-saving tips using rules.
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

    /**
     * Returns dynamic general tips based on the user's highest-consuming appliance.
     */
    public List<String> generalTips(List<Appliance> appliances) {
        List<String> tips = new ArrayList<>();

        if (appliances == null || appliances.isEmpty()) {
            tips.add("Switch to LED bulbs");
            tips.add("Unplug chargers when idle");
            tips.add("Clean AC filters monthly");
            return tips;
        }

        // Find the highest consuming appliance
        Appliance top = appliances.get(0);
        for (Appliance a : appliances) {
            if (a.getMonthlyKwh() > top.getMonthlyKwh()) {
                top = a;
            }
        }

        String topName = top.getName().toLowerCase();

        if (topName.contains("ac") || topName.contains("air")) {
            tips.add("Set AC temperature to 24–26°C to save energy");
            tips.add("Clean AC filters monthly for better efficiency");
            tips.add("Use AC timer or sleep mode at night");
        } else if (topName.contains("fridge") || topName.contains("refrigerator")) {
            tips.add("Keep the refrigerator door closed as much as possible");
            tips.add("Set refrigerator temperature to 3–5°C");
            tips.add("Defrost the freezer regularly to avoid ice buildup");
        } else if (topName.contains("fan")) {
            tips.add("Use energy-efficient BLDC fans if possible");
            tips.add("Turn off fans when no one is in the room");
            tips.add("Use ceiling fans with speed regulators");
        } else if (topName.contains("tv")) {
            tips.add("Turn off the TV completely instead of standby mode");
            tips.add("Reduce TV brightness to save power");
            tips.add("Unplug the TV when not in use for long periods");
        } else if (topName.contains("light") || topName.contains("led")) {
            tips.add("Switch to LED bulbs and tube lights");
            tips.add("Turn off lights when leaving a room");
            tips.add("Use natural daylight whenever possible");
        } else {
            tips.add("Unplug chargers and devices when idle");
            tips.add("Use power strips to switch off multiple devices");
            tips.add("Consider energy-efficient appliances for high usage");
        }

        return tips;
    }
}