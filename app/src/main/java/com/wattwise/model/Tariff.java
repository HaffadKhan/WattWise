package com.wattwise.model;

/**
 * Immutable tariff slab configuration.
 * Once created, its values cannot be changed — this demonstrates immutability.
 */
public final class Tariff {

    private final int fromUnits;
    private final int toUnits;
    private final double rate;

    public Tariff(int fromUnits, int toUnits, double rate) {
        this.fromUnits = fromUnits;
        this.toUnits = toUnits;
        this.rate = rate;
    }

    public int getFromUnits() {
        return fromUnits;
    }

    public int getToUnits() {
        return toUnits;
    }

    public double getRate() {
        return rate;
    }

    /**
     * Returns true if the given units fall within this slab.
     */
    public boolean matches(double units) {
        return units >= fromUnits && units <= toUnits;
    }
}