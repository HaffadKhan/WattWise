package com.wattwise.util;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

/**
 * Helper for billing cycle date calculations.
 */
public final class CycleHelper {

    private CycleHelper() {
    }

    /**
     * Returns ISO date string (yyyy-MM-dd) for today.
     */
    public static String todayIso() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Calendar.getInstance().getTime());
    }

    /**
     * Returns a friendly display date like "27 November 2026".
     */
    public static String todayFriendly() {
        return new SimpleDateFormat("dd MMMM yyyy", Locale.US).format(Calendar.getInstance().getTime());
    }

    /**
     * Returns the start date (ISO) of the current billing cycle.
     * If today's day-of-month is >= billingDay, cycle started this month;
     * otherwise it started last month.
     */
    public static String cycleStartIso(int billingDay) {
        Calendar cal = Calendar.getInstance();
        int today = cal.get(Calendar.DAY_OF_MONTH);
        if (today < billingDay) {
            cal.add(Calendar.MONTH, -1);
        }
        cal.set(Calendar.DAY_OF_MONTH, Math.min(billingDay, cal.getActualMaximum(Calendar.DAY_OF_MONTH)));
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.getTime());
    }

    /**
     * Days elapsed in the current cycle (at least 1).
     */
    public static int daysElapsedInCycle(int billingDay) {
        Calendar start = Calendar.getInstance();
        try {
            start.setTime(new SimpleDateFormat("yyyy-MM-dd", Locale.US)
                    .parse(cycleStartIso(billingDay)));
        } catch (Exception e) {
            return 1;
        }
        Calendar today = Calendar.getInstance();
        long diffMs = today.getTimeInMillis() - start.getTimeInMillis();
        int days = (int) (diffMs / (1000 * 60 * 60 * 24)) + 1;
        return Math.max(1, days);
    }

    /**
     * Total days in the current billing cycle.
     */
    public static int cycleDays(int billingDay) {
        Calendar start = Calendar.getInstance();
        try {
            start.setTime(new SimpleDateFormat("yyyy-MM-dd", Locale.US)
                    .parse(cycleStartIso(billingDay)));
        } catch (Exception e) {
            return 30;
        }
        Calendar next = (Calendar) start.clone();
        next.add(Calendar.MONTH, 1);
        long diffMs = next.getTimeInMillis() - start.getTimeInMillis();
        return (int) (diffMs / (1000 * 60 * 60 * 24));
    }
}