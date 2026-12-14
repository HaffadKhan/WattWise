package com.wattwise.data;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.wattwise.util.Constants;

/**
 * SQLiteOpenHelper that creates and manages all WattWise database tables.
 * All user data is stored locally and separated by user_id.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    // Table names
    public static final String TABLE_USERS = "users";
    public static final String TABLE_PROFILES = "profiles";
    public static final String TABLE_READINGS = "readings";
    public static final String TABLE_APPLIANCES = "appliances";
    public static final String TABLE_TARIFF_SLABS = "tariff_slabs";
    public static final String TABLE_CHARGE_CONFIG = "charge_config";

    // Users columns
    public static final String COL_USER_ID = "id";
    public static final String COL_USER_NAME = "name";
    public static final String COL_USER_EMAIL = "email";
    public static final String COL_USER_PASSWORD_HASH = "password_hash";
    public static final String COL_USER_SALT = "salt";
    public static final String COL_USER_CREATED_AT = "created_at";

    // Profiles columns
    public static final String COL_PROFILE_USER_ID = "user_id";
    public static final String COL_PROFILE_CONSUMER_NO = "consumer_no";
    public static final String COL_PROFILE_METER_NO = "meter_no";
    public static final String COL_PROFILE_CITY = "city";
    public static final String COL_PROFILE_TARIFF_TYPE = "tariff_type";
    public static final String COL_PROFILE_SANCTIONED_LOAD = "sanctioned_load_kw";
    public static final String COL_PROFILE_BILLING_DAY = "billing_day";
    public static final String COL_PROFILE_MONTHLY_BUDGET = "monthly_budget";
    public static final String COL_PROFILE_ALERT_THRESHOLD = "alert_threshold_pct";

    // Readings columns
    public static final String COL_READING_ID = "id";
    public static final String COL_READING_USER_ID = "user_id";
    public static final String COL_READING_DATE = "date";
    public static final String COL_READING_VALUE = "reading";
    public static final String COL_READING_UNITS_SINCE_LAST = "units_since_last";

    // Appliances columns
    public static final String COL_APPLIANCE_ID = "id";
    public static final String COL_APPLIANCE_USER_ID = "user_id";
    public static final String COL_APPLIANCE_NAME = "name";
    public static final String COL_APPLIANCE_WATTS = "watts";
    public static final String COL_APPLIANCE_HOURS = "hours_per_day";
    public static final String COL_APPLIANCE_QUANTITY = "quantity";
    public static final String COL_APPLIANCE_DAYS = "days_per_month";

    // Tariff slabs columns
    public static final String COL_SLAB_ID = "id";
    public static final String COL_SLAB_USER_ID = "user_id";
    public static final String COL_SLAB_FROM = "from_units";
    public static final String COL_SLAB_TO = "to_units";
    public static final String COL_SLAB_RATE = "rate";

    // Charge config columns
    public static final String COL_CONFIG_USER_ID = "user_id";
    public static final String COL_CONFIG_FIXED_PER_KW = "fixed_per_kw";
    public static final String COL_CONFIG_UQA_RATE = "uqa_rate";
    public static final String COL_CONFIG_FCA_MONTH = "fca_month";
    public static final String COL_CONFIG_FCA_RATE = "fca_rate";
    public static final String COL_CONFIG_PHL_RATE = "phl_rate";
    public static final String COL_CONFIG_DUTY_PCT = "duty_pct";
    public static final String COL_CONFIG_SALES_TAX_PCT = "sales_tax_pct";
    public static final String COL_CONFIG_MUCT = "muct";

    // Create table statements
    private static final String CREATE_TABLE_USERS =
            "CREATE TABLE " + TABLE_USERS + " (" +
                    COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_USER_NAME + " TEXT NOT NULL, " +
                    COL_USER_EMAIL + " TEXT NOT NULL UNIQUE, " +
                    COL_USER_PASSWORD_HASH + " TEXT NOT NULL, " +
                    COL_USER_SALT + " TEXT NOT NULL, " +
                    COL_USER_CREATED_AT + " INTEGER NOT NULL" +
                    ")";

    private static final String CREATE_TABLE_PROFILES =
            "CREATE TABLE " + TABLE_PROFILES + " (" +
                    COL_PROFILE_USER_ID + " INTEGER PRIMARY KEY, " +
                    COL_PROFILE_CONSUMER_NO + " TEXT, " +
                    COL_PROFILE_METER_NO + " TEXT, " +
                    COL_PROFILE_CITY + " TEXT, " +
                    COL_PROFILE_TARIFF_TYPE + " TEXT, " +
                    COL_PROFILE_SANCTIONED_LOAD + " REAL, " +
                    COL_PROFILE_BILLING_DAY + " INTEGER, " +
                    COL_PROFILE_MONTHLY_BUDGET + " REAL, " +
                    COL_PROFILE_ALERT_THRESHOLD + " REAL" +
                    ")";

    private static final String CREATE_TABLE_READINGS =
            "CREATE TABLE " + TABLE_READINGS + " (" +
                    COL_READING_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_READING_USER_ID + " INTEGER NOT NULL, " +
                    COL_READING_DATE + " TEXT NOT NULL, " +
                    COL_READING_VALUE + " REAL NOT NULL, " +
                    COL_READING_UNITS_SINCE_LAST + " REAL NOT NULL" +
                    ")";

    private static final String CREATE_TABLE_APPLIANCES =
            "CREATE TABLE " + TABLE_APPLIANCES + " (" +
                    COL_APPLIANCE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_APPLIANCE_USER_ID + " INTEGER NOT NULL, " +
                    COL_APPLIANCE_NAME + " TEXT NOT NULL, " +
                    COL_APPLIANCE_WATTS + " REAL NOT NULL, " +
                    COL_APPLIANCE_HOURS + " REAL NOT NULL, " +
                    COL_APPLIANCE_QUANTITY + " INTEGER NOT NULL, " +
                    COL_APPLIANCE_DAYS + " INTEGER NOT NULL" +
                    ")";

    private static final String CREATE_TABLE_TARIFF_SLABS =
            "CREATE TABLE " + TABLE_TARIFF_SLABS + " (" +
                    COL_SLAB_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_SLAB_USER_ID + " INTEGER NOT NULL, " +
                    COL_SLAB_FROM + " INTEGER NOT NULL, " +
                    COL_SLAB_TO + " INTEGER NOT NULL, " +
                    COL_SLAB_RATE + " REAL NOT NULL" +
                    ")";

    private static final String CREATE_TABLE_CHARGE_CONFIG =
            "CREATE TABLE " + TABLE_CHARGE_CONFIG + " (" +
                    COL_CONFIG_USER_ID + " INTEGER PRIMARY KEY, " +
                    COL_CONFIG_FIXED_PER_KW + " REAL NOT NULL, " +
                    COL_CONFIG_UQA_RATE + " REAL NOT NULL, " +
                    COL_CONFIG_FCA_MONTH + " TEXT, " +
                    COL_CONFIG_FCA_RATE + " REAL NOT NULL, " +
                    COL_CONFIG_PHL_RATE + " REAL NOT NULL, " +
                    COL_CONFIG_DUTY_PCT + " REAL NOT NULL, " +
                    COL_CONFIG_SALES_TAX_PCT + " REAL NOT NULL, " +
                    COL_CONFIG_MUCT + " REAL NOT NULL" +
                    ")";

    public DatabaseHelper(Context context) {
        super(context, Constants.DB_NAME, null, Constants.DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_USERS);
        db.execSQL(CREATE_TABLE_PROFILES);
        db.execSQL(CREATE_TABLE_READINGS);
        db.execSQL(CREATE_TABLE_APPLIANCES);
        db.execSQL(CREATE_TABLE_TARIFF_SLABS);
        db.execSQL(CREATE_TABLE_CHARGE_CONFIG);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Simple migration: drop and recreate for development.
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CHARGE_CONFIG);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TARIFF_SLABS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_APPLIANCES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_READINGS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PROFILES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }
}