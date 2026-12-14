package com.wattwise.model;

/**
 * Represents a single daily meter reading entry.
 */
public class MeterReading {

    private long id;
    private long userId;
    private String date;          // ISO format: yyyy-MM-dd
    private double reading;       // Meter reading value in kWh
    private double unitsSinceLast; // Units consumed since previous reading

    public MeterReading() {
    }

    public MeterReading(long id, long userId, String date, double reading, double unitsSinceLast) {
        this.id = id;
        this.userId = userId;
        this.date = date;
        this.reading = reading;
        this.unitsSinceLast = unitsSinceLast;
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

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public double getReading() {
        return reading;
    }

    public void setReading(double reading) {
        this.reading = reading;
    }

    public double getUnitsSinceLast() {
        return unitsSinceLast;
    }

    public void setUnitsSinceLast(double unitsSinceLast) {
        this.unitsSinceLast = unitsSinceLast;
    }
}