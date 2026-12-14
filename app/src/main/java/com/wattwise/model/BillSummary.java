package com.wattwise.model;

/**
 * Immutable summary of a calculated electricity bill.
 * Demonstrates immutability: final fields, no setters.
 */
public final class BillSummary {

    private final double units;
    private final double fixedCharges;
    private final double energyCharges;
    private final double uqaCharges;
    private final double fcaCharges;
    private final double phlCharges;
    private final double electricityCharges;
    private final double duty;
    private final double salesTax;
    private final double muct;
    private final double total;
    private final double lateFeeFivePercent;
    private final double lateFeeTenPercent;
    private final double payableAmount;

    public BillSummary(double units, double fixedCharges, double energyCharges,
                       double uqaCharges, double fcaCharges, double phlCharges,
                       double electricityCharges, double duty, double salesTax,
                       double muct, double total, double lateFeeFivePercent,
                       double lateFeeTenPercent, double payableAmount) {
        this.units = units;
        this.fixedCharges = fixedCharges;
        this.energyCharges = energyCharges;
        this.uqaCharges = uqaCharges;
        this.fcaCharges = fcaCharges;
        this.phlCharges = phlCharges;
        this.electricityCharges = electricityCharges;
        this.duty = duty;
        this.salesTax = salesTax;
        this.muct = muct;
        this.total = total;
        this.lateFeeFivePercent = lateFeeFivePercent;
        this.lateFeeTenPercent = lateFeeTenPercent;
        this.payableAmount = payableAmount;
    }

    public double getUnits() {
        return units;
    }

    public double getFixedCharges() {
        return fixedCharges;
    }

    public double getEnergyCharges() {
        return energyCharges;
    }

    public double getUqaCharges() {
        return uqaCharges;
    }

    public double getFcaCharges() {
        return fcaCharges;
    }

    public double getPhlCharges() {
        return phlCharges;
    }

    public double getElectricityCharges() {
        return electricityCharges;
    }

    public double getDuty() {
        return duty;
    }

    public double getSalesTax() {
        return salesTax;
    }

    public double getMuct() {
        return muct;
    }

    public double getTotal() {
        return total;
    }

    public double getLateFeeFivePercent() {
        return lateFeeFivePercent;
    }

    public double getLateFeeTenPercent() {
        return lateFeeTenPercent;
    }

    public double getPayableAmount() {
        return payableAmount;
    }
}