package com.wattwise.model;

/**
 * Represents an appliance used by the user.
 * This class is intentionally mutable so that the user can edit appliance details.
 */
public class Appliance {

    private long id;
    private long userId;
    private String name;
    private double watts;
    private double hoursPerDay;
    private int quantity;
    private int daysPerMonth;

    public Appliance() {
    }

    public Appliance(long id, long userId, String name, double watts,
                     double hoursPerDay, int quantity, int daysPerMonth) {
        this.id = id;
        this.userId = userId;
        this.name = name;
        this.watts = watts;
        this.hoursPerDay = hoursPerDay;
        this.quantity = quantity;
        this.daysPerMonth = daysPerMonth;
    }

    /**
     * Calculates monthly energy consumption in kWh.
     * Formula: watts × hours per day × quantity × days ÷ 1000
     */
    public double getMonthlyKwh() {
        return (watts * hoursPerDay * quantity * daysPerMonth) / 1000.0;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getWatts() {
        return watts;
    }

    public void setWatts(double watts) {
        this.watts = watts;
    }

    public double getHoursPerDay() {
        return hoursPerDay;
    }

    public void setHoursPerDay(double hoursPerDay) {
        this.hoursPerDay = hoursPerDay;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public int getDaysPerMonth() {
        return daysPerMonth;
    }

    public void setDaysPerMonth(int daysPerMonth) {
        this.daysPerMonth = daysPerMonth;
    }
}