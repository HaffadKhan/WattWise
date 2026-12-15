package com.wattwise.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.wattwise.model.Appliance;

import java.util.ArrayList;
import java.util.List;

/**
 * Repository for user appliances. Implements Repository<Appliance>.
 */
public class ApplianceRepository implements Repository<Appliance> {

    private final DatabaseHelper dbHelper;

    public ApplianceRepository(Context context) {
        this.dbHelper = new DatabaseHelper(context);
    }

    @Override
    public long insert(Appliance appliance) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_APPLIANCE_USER_ID, appliance.getUserId());
        values.put(DatabaseHelper.COL_APPLIANCE_NAME, appliance.getName());
        values.put(DatabaseHelper.COL_APPLIANCE_WATTS, appliance.getWatts());
        values.put(DatabaseHelper.COL_APPLIANCE_HOURS, appliance.getHoursPerDay());
        values.put(DatabaseHelper.COL_APPLIANCE_QUANTITY, appliance.getQuantity());
        values.put(DatabaseHelper.COL_APPLIANCE_DAYS, appliance.getDaysPerMonth());
        return db.insert(DatabaseHelper.TABLE_APPLIANCES, null, values);
    }

    @Override
    public int update(Appliance appliance) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_APPLIANCE_NAME, appliance.getName());
        values.put(DatabaseHelper.COL_APPLIANCE_WATTS, appliance.getWatts());
        values.put(DatabaseHelper.COL_APPLIANCE_HOURS, appliance.getHoursPerDay());
        values.put(DatabaseHelper.COL_APPLIANCE_QUANTITY, appliance.getQuantity());
        values.put(DatabaseHelper.COL_APPLIANCE_DAYS, appliance.getDaysPerMonth());
        return db.update(DatabaseHelper.TABLE_APPLIANCES, values,
                DatabaseHelper.COL_APPLIANCE_ID + " = ?",
                new String[]{String.valueOf(appliance.getId())});
    }

    @Override
    public int delete(long id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.delete(DatabaseHelper.TABLE_APPLIANCES,
                DatabaseHelper.COL_APPLIANCE_ID + " = ?",
                new String[]{String.valueOf(id)});
    }

    @Override
    public Appliance findById(long id) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(DatabaseHelper.TABLE_APPLIANCES, null,
                DatabaseHelper.COL_APPLIANCE_ID + " = ?",
                new String[]{String.valueOf(id)}, null, null, null);
        Appliance appliance = null;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                appliance = cursorToAppliance(cursor);
            }
            cursor.close();
        }
        return appliance;
    }

    @Override
    public List<Appliance> findAll(long userId) {
        List<Appliance> appliances = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(DatabaseHelper.TABLE_APPLIANCES, null,
                DatabaseHelper.COL_APPLIANCE_USER_ID + " = ?",
                new String[]{String.valueOf(userId)}, null, null,
                DatabaseHelper.COL_APPLIANCE_ID + " ASC");
        if (cursor != null) {
            while (cursor.moveToNext()) {
                appliances.add(cursorToAppliance(cursor));
            }
            cursor.close();
        }
        return appliances;
    }

    /**
     * Inserts the sample appliances for a new user if they don't have any yet.
     */
    public void seedSampleAppliances(long userId) {
        if (!findAll(userId).isEmpty()) {
            return;
        }
        insert(new Appliance(0, userId, "Inverter AC", 900, 4, 1, 30));
        insert(new Appliance(0, userId, "Fans", 70, 10, 3, 30));
        insert(new Appliance(0, userId, "Refrigerator", 60, 24, 1, 30));
        insert(new Appliance(0, userId, "TV", 100, 4, 1, 30));
        insert(new Appliance(0, userId, "LED lights", 10, 6, 6, 30));
    }

    private Appliance cursorToAppliance(Cursor cursor) {
        Appliance a = new Appliance();
        a.setId(cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_APPLIANCE_ID)));
        a.setUserId(cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_APPLIANCE_USER_ID)));
        a.setName(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_APPLIANCE_NAME)));
        a.setWatts(cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_APPLIANCE_WATTS)));
        a.setHoursPerDay(cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_APPLIANCE_HOURS)));
        a.setQuantity(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_APPLIANCE_QUANTITY)));
        a.setDaysPerMonth(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_APPLIANCE_DAYS)));
        return a;
    }
}