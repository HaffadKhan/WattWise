package com.wattwise.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.wattwise.model.ChargeConfig;
import com.wattwise.model.Tariff;
import com.wattwise.util.Constants;

import java.util.ArrayList;
import java.util.List;

/**
 * Repository for user profile, tariff slabs, and charge configuration.
 * All settings are stored per user_id.
 */
public class SettingsRepository {

    private final DatabaseHelper dbHelper;

    public SettingsRepository(Context context) {
        this.dbHelper = new DatabaseHelper(context);
    }

    // ---------- Profile ----------

    public void saveProfile(long userId, String consumerNo, String meterNo, String city,
                            String tariffType, double sanctionedLoadKw, int billingDay,
                            double monthlyBudget, double alertThresholdPct) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_PROFILE_USER_ID, userId);
        values.put(DatabaseHelper.COL_PROFILE_CONSUMER_NO, consumerNo);
        values.put(DatabaseHelper.COL_PROFILE_METER_NO, meterNo);
        values.put(DatabaseHelper.COL_PROFILE_CITY, city);
        values.put(DatabaseHelper.COL_PROFILE_TARIFF_TYPE, tariffType);
        values.put(DatabaseHelper.COL_PROFILE_SANCTIONED_LOAD, sanctionedLoadKw);
        values.put(DatabaseHelper.COL_PROFILE_BILLING_DAY, billingDay);
        values.put(DatabaseHelper.COL_PROFILE_MONTHLY_BUDGET, monthlyBudget);
        values.put(DatabaseHelper.COL_PROFILE_ALERT_THRESHOLD, alertThresholdPct);

        db.insertWithOnConflict(DatabaseHelper.TABLE_PROFILES, null, values,
                SQLiteDatabase.CONFLICT_REPLACE);
    }

    public boolean hasProfile(long userId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(DatabaseHelper.TABLE_PROFILES,
                new String[]{DatabaseHelper.COL_PROFILE_USER_ID},
                DatabaseHelper.COL_PROFILE_USER_ID + " = ?",
                new String[]{String.valueOf(userId)}, null, null, null);
        boolean exists = cursor != null && cursor.moveToFirst();
        if (cursor != null) cursor.close();
        return exists;
    }

    public String getCity(long userId) {
        return getStringValue(userId, DatabaseHelper.COL_PROFILE_CITY, Constants.DEFAULT_CITY);
    }

    public String getTariffType(long userId) {
        return getStringValue(userId, DatabaseHelper.COL_PROFILE_TARIFF_TYPE, Constants.DEFAULT_TARIFF_TYPE);
    }

    public String getConsumerNo(long userId) {
        return getStringValue(userId, DatabaseHelper.COL_PROFILE_CONSUMER_NO, "");
    }

    public String getMeterNo(long userId) {
        return getStringValue(userId, DatabaseHelper.COL_PROFILE_METER_NO, "");
    }

    public double getSanctionedLoad(long userId) {
        return getDoubleValue(userId, DatabaseHelper.COL_PROFILE_SANCTIONED_LOAD, Constants.DEFAULT_SANCTIONED_LOAD_KW);
    }

    public int getBillingDay(long userId) {
        return (int) getDoubleValue(userId, DatabaseHelper.COL_PROFILE_BILLING_DAY, Constants.DEFAULT_BILLING_DAY);
    }

    public double getMonthlyBudget(long userId) {
        return getDoubleValue(userId, DatabaseHelper.COL_PROFILE_MONTHLY_BUDGET, Constants.DEFAULT_MONTHLY_BUDGET);
    }

    public double getAlertThresholdPct(long userId) {
        return getDoubleValue(userId, DatabaseHelper.COL_PROFILE_ALERT_THRESHOLD, Constants.DEFAULT_ALERT_THRESHOLD_PCT);
    }

    private String getStringValue(long userId, String column, String defaultValue) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(DatabaseHelper.TABLE_PROFILES, new String[]{column},
                DatabaseHelper.COL_PROFILE_USER_ID + " = ?",
                new String[]{String.valueOf(userId)}, null, null, null);
        String result = defaultValue;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                result = cursor.getString(0);
            }
            cursor.close();
        }
        return result;
    }

    private double getDoubleValue(long userId, String column, double defaultValue) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(DatabaseHelper.TABLE_PROFILES, new String[]{column},
                DatabaseHelper.COL_PROFILE_USER_ID + " = ?",
                new String[]{String.valueOf(userId)}, null, null, null);
        double result = defaultValue;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                result = cursor.getDouble(0);
            }
            cursor.close();
        }
        return result;
    }

    // ---------- Tariff Slabs ----------

    /**
     * Inserts default slabs only if none exist for the user, then cleans duplicates.
     */
    public void saveDefaultSlabsForUser(long userId) {
        List<Tariff> existing = getSlabs(userId);
        if (existing.isEmpty()) {
            saveSlab(userId, 1, 100, Constants.SLAB_1_RATE);
            saveSlab(userId, 101, 200, Constants.SLAB_2_RATE);
            saveSlab(userId, 201, 300, Constants.SLAB_3_RATE);
            saveSlab(userId, 301, 400, Constants.SLAB_4_RATE);
            saveSlab(userId, 401, 500, Constants.SLAB_5_RATE);
            saveSlab(userId, 501, 600, Constants.SLAB_6_RATE);
            saveSlab(userId, 601, 700, Constants.SLAB_7_RATE);
        } else {
            // Remove duplicates if any exist
            deduplicateSlabs(userId);
        }
    }

    /**
     * Removes duplicate tariff slab rows for a user, keeping only one row per
     * (from_units, to_units) pair.
     */
    private void deduplicateSlabs(long userId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        Cursor cursor = db.query(DatabaseHelper.TABLE_TARIFF_SLABS,
                new String[]{DatabaseHelper.COL_SLAB_ID,
                        DatabaseHelper.COL_SLAB_FROM,
                        DatabaseHelper.COL_SLAB_TO},
                DatabaseHelper.COL_SLAB_USER_ID + " = ?",
                new String[]{String.valueOf(userId)},
                null, null,
                DatabaseHelper.COL_SLAB_ID + " ASC");

        if (cursor == null) return;

        java.util.Set<String> seen = new java.util.HashSet<>();
        List<Long> idsToDelete = new ArrayList<>();

        while (cursor.moveToNext()) {
            long id = cursor.getLong(0);
            int from = cursor.getInt(1);
            int to = cursor.getInt(2);
            String key = from + "-" + to;
            if (seen.contains(key)) {
                idsToDelete.add(id);
            } else {
                seen.add(key);
            }
        }
        cursor.close();

        for (long id : idsToDelete) {
            db.delete(DatabaseHelper.TABLE_TARIFF_SLABS,
                    DatabaseHelper.COL_SLAB_ID + " = ?",
                    new String[]{String.valueOf(id)});
        }
    }

    public void saveSlab(long userId, int from, int to, double rate) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_SLAB_USER_ID, userId);
        values.put(DatabaseHelper.COL_SLAB_FROM, from);
        values.put(DatabaseHelper.COL_SLAB_TO, to);
        values.put(DatabaseHelper.COL_SLAB_RATE, rate);
        db.insert(DatabaseHelper.TABLE_TARIFF_SLABS, null, values);
    }

    public List<Tariff> getSlabs(long userId) {
        List<Tariff> slabs = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(DatabaseHelper.TABLE_TARIFF_SLABS, null,
                DatabaseHelper.COL_SLAB_USER_ID + " = ?",
                new String[]{String.valueOf(userId)}, null, null,
                DatabaseHelper.COL_SLAB_FROM + " ASC");
        if (cursor != null) {
            while (cursor.moveToNext()) {
                int from = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_SLAB_FROM));
                int to = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_SLAB_TO));
                double rate = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_SLAB_RATE));
                slabs.add(new Tariff(from, to, rate));
            }
            cursor.close();
        }
        return slabs;
    }

    // ---------- Charge Config ----------

    public void saveDefaultChargeConfig(long userId) {
        saveChargeConfig(userId, new ChargeConfig(
                Constants.DEFAULT_FIXED_PER_KW,
                Constants.DEFAULT_UQA_RATE,
                "Sep-26",
                Constants.DEFAULT_FCA_RATE,
                Constants.DEFAULT_PHL_RATE,
                Constants.DEFAULT_DUTY_PCT,
                Constants.DEFAULT_SALES_TAX_PCT,
                Constants.DEFAULT_MUCT));
    }

    public void saveChargeConfig(long userId, ChargeConfig config) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_CONFIG_USER_ID, userId);
        values.put(DatabaseHelper.COL_CONFIG_FIXED_PER_KW, config.getFixedPerKw());
        values.put(DatabaseHelper.COL_CONFIG_UQA_RATE, config.getUqaRate());
        values.put(DatabaseHelper.COL_CONFIG_FCA_MONTH, config.getFcaMonth());
        values.put(DatabaseHelper.COL_CONFIG_FCA_RATE, config.getFcaRate());
        values.put(DatabaseHelper.COL_CONFIG_PHL_RATE, config.getPhlRate());
        values.put(DatabaseHelper.COL_CONFIG_DUTY_PCT, config.getDutyPct());
        values.put(DatabaseHelper.COL_CONFIG_SALES_TAX_PCT, config.getSalesTaxPct());
        values.put(DatabaseHelper.COL_CONFIG_MUCT, config.getMuct());
        db.insertWithOnConflict(DatabaseHelper.TABLE_CHARGE_CONFIG, null, values,
                SQLiteDatabase.CONFLICT_REPLACE);
    }

    public ChargeConfig getChargeConfig(long userId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(DatabaseHelper.TABLE_CHARGE_CONFIG, null,
                DatabaseHelper.COL_CONFIG_USER_ID + " = ?",
                new String[]{String.valueOf(userId)}, null, null, null);
        ChargeConfig config = null;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                config = new ChargeConfig(
                        cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_CONFIG_FIXED_PER_KW)),
                        cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_CONFIG_UQA_RATE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_CONFIG_FCA_MONTH)),
                        cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_CONFIG_FCA_RATE)),
                        cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_CONFIG_PHL_RATE)),
                        cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_CONFIG_DUTY_PCT)),
                        cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_CONFIG_SALES_TAX_PCT)),
                        cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_CONFIG_MUCT)));
            }
            cursor.close();
        }
        if (config == null) {
            config = new ChargeConfig(
                    Constants.DEFAULT_FIXED_PER_KW,
                    Constants.DEFAULT_UQA_RATE,
                    "Sep-26",
                    Constants.DEFAULT_FCA_RATE,
                    Constants.DEFAULT_PHL_RATE,
                    Constants.DEFAULT_DUTY_PCT,
                    Constants.DEFAULT_SALES_TAX_PCT,
                    Constants.DEFAULT_MUCT);
        }
        return config;
    }
}