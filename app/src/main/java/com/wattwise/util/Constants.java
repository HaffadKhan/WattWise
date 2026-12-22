package com.wattwise.util;

/**
 * Central place for all application-wide constants.
 * Keeping constants here avoids magic numbers and supports good code practices.
 */
public final class Constants {

    private Constants() {
        // Prevent instantiation
    }

    // SharedPreferences
    public static final String PREF_NAME = "wattwise_prefs";
    public static final String KEY_USER_ID = "user_id";
    public static final String KEY_REMEMBER_ME = "remember_me";
    public static final String KEY_LOGGED_IN = "logged_in";
    public static final String KEY_THEME_MODE = "theme_mode";

    // Database
    public static final String DB_NAME = "wattwise.db";
    public static final int DB_VERSION = 1;

    // Defaults
    public static final int DEFAULT_BILLING_DAY = 13;
    public static final double DEFAULT_MONTHLY_BUDGET = 10000.0;
    public static final double DEFAULT_ALERT_THRESHOLD_PCT = 20.0;
    public static final double DEFAULT_SANCTIONED_LOAD_KW = 1.0;
    public static final String DEFAULT_CITY = "Karachi";
    public static final String DEFAULT_TARIFF_TYPE = "A1-R";

    // Slab defaults (Rs per unit)
    public static final double SLAB_1_RATE = 22.44;   // 1 to 100
    public static final double SLAB_2_RATE = 28.91;   // 101 to 200
    public static final double SLAB_3_RATE = 33.10;   // 201 to 300
    public static final double SLAB_4_RATE = 37.99;   // 301 to 400
    public static final double SLAB_5_RATE = 40.22;   // 401 to 500
    public static final double SLAB_6_RATE = 41.62;   // 501 to 600
    public static final double SLAB_7_RATE = 42.76;   // 601 to 700

    // Default charge configuration
    public static final double DEFAULT_FIXED_PER_KW = 350.00;
    public static final double DEFAULT_UQA_RATE = 0.5194;
    public static final double DEFAULT_FCA_RATE = 2.3673;
    public static final double DEFAULT_PHL_RATE = 3.23;
    public static final double DEFAULT_DUTY_PCT = 1.5;
    public static final double DEFAULT_SALES_TAX_PCT = 18.0;
    public static final double DEFAULT_MUCT = 40.00;

    // Budget ring thresholds
    public static final double BUDGET_GREEN_MAX = 70.0;
    public static final double BUDGET_AMBER_MAX = 90.0;

    // Alert monitor thread
    public static final long ALERT_POLL_INTERVAL_MS = 5000L; // 5 seconds

    // Password hashing
    public static final String HASH_ALGORITHM = "SHA-256";
    public static final int SALT_LENGTH_BYTES = 16;

    // Streak
    public static final int STREAK_CHIP_DAYS = 5;
}