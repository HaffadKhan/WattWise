package com.wattwise.model;

/**
 * Stores the charge configuration for bill calculation.
 */
public class ChargeConfig {

    private double fixedPerKw;
    private double uqaRate;
    private String fcaMonth;
    private double fcaRate;
    private double phlRate;
    private double dutyPct;
    private double salesTaxPct;
    private double muct;

    public ChargeConfig() {
    }

    public ChargeConfig(double fixedPerKw, double uqaRate, String fcaMonth, double fcaRate,
                        double phlRate, double dutyPct, double salesTaxPct, double muct) {
        this.fixedPerKw = fixedPerKw;
        this.uqaRate = uqaRate;
        this.fcaMonth = fcaMonth;
        this.fcaRate = fcaRate;
        this.phlRate = phlRate;
        this.dutyPct = dutyPct;
        this.salesTaxPct = salesTaxPct;
        this.muct = muct;
    }

    public double getFixedPerKw() {
        return fixedPerKw;
    }

    public void setFixedPerKw(double fixedPerKw) {
        this.fixedPerKw = fixedPerKw;
    }

    public double getUqaRate() {
        return uqaRate;
    }

    public void setUqaRate(double uqaRate) {
        this.uqaRate = uqaRate;
    }

    public String getFcaMonth() {
        return fcaMonth;
    }

    public void setFcaMonth(String fcaMonth) {
        this.fcaMonth = fcaMonth;
    }

    public double getFcaRate() {
        return fcaRate;
    }

    public void setFcaRate(double fcaRate) {
        this.fcaRate = fcaRate;
    }

    public double getPhlRate() {
        return phlRate;
    }

    public void setPhlRate(double phlRate) {
        this.phlRate = phlRate;
    }

    public double getDutyPct() {
        return dutyPct;
    }

    public void setDutyPct(double dutyPct) {
        this.dutyPct = dutyPct;
    }

    public double getSalesTaxPct() {
        return salesTaxPct;
    }

    public void setSalesTaxPct(double salesTaxPct) {
        this.salesTaxPct = salesTaxPct;
    }

    public double getMuct() {
        return muct;
    }

    public void setMuct(double muct) {
        this.muct = muct;
    }
}