package com.wattwise.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.wattwise.model.MeterReading;

import java.util.ArrayList;
import java.util.List;

/**
 * Repository for daily meter readings.
 * Implements Repository<MeterReading> for generic CRUD.
 */
public class ReadingRepository implements Repository<MeterReading> {

    private final DatabaseHelper dbHelper;

    public ReadingRepository(Context context) {
        this.dbHelper = new DatabaseHelper(context);
    }

    @Override
    public long insert(MeterReading reading) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_READING_USER_ID, reading.getUserId());
        values.put(DatabaseHelper.COL_READING_DATE, reading.getDate());
        values.put(DatabaseHelper.COL_READING_VALUE, reading.getReading());
        values.put(DatabaseHelper.COL_READING_UNITS_SINCE_LAST, reading.getUnitsSinceLast());
        return db.insert(DatabaseHelper.TABLE_READINGS, null, values);
    }

    @Override
    public int update(MeterReading reading) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_READING_DATE, reading.getDate());
        values.put(DatabaseHelper.COL_READING_VALUE, reading.getReading());
        values.put(DatabaseHelper.COL_READING_UNITS_SINCE_LAST, reading.getUnitsSinceLast());
        return db.update(DatabaseHelper.TABLE_READINGS, values,
                DatabaseHelper.COL_READING_ID + " = ?",
                new String[]{String.valueOf(reading.getId())});
    }

    @Override
    public int delete(long id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.delete(DatabaseHelper.TABLE_READINGS,
                DatabaseHelper.COL_READING_ID + " = ?",
                new String[]{String.valueOf(id)});
    }

    @Override
    public MeterReading findById(long id) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(DatabaseHelper.TABLE_READINGS, null,
                DatabaseHelper.COL_READING_ID + " = ?",
                new String[]{String.valueOf(id)}, null, null, null);
        MeterReading reading = null;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                reading = cursorToReading(cursor);
            }
            cursor.close();
        }
        return reading;
    }

    @Override
    public List<MeterReading> findAll(long userId) {
        List<MeterReading> readings = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(DatabaseHelper.TABLE_READINGS, null,
                DatabaseHelper.COL_READING_USER_ID + " = ?",
                new String[]{String.valueOf(userId)}, null, null,
                DatabaseHelper.COL_READING_DATE + " DESC, " + DatabaseHelper.COL_READING_ID + " DESC");
        if (cursor != null) {
            while (cursor.moveToNext()) {
                readings.add(cursorToReading(cursor));
            }
            cursor.close();
        }
        return readings;
    }

    /**
     * Returns the most recent reading for a user (or null if none).
     */
    public MeterReading findLatest(long userId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(DatabaseHelper.TABLE_READINGS, null,
                DatabaseHelper.COL_READING_USER_ID + " = ?",
                new String[]{String.valueOf(userId)}, null, null,
                DatabaseHelper.COL_READING_DATE + " DESC, " + DatabaseHelper.COL_READING_ID + " DESC",
                "1");
        MeterReading latest = null;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                latest = cursorToReading(cursor);
            }
            cursor.close();
        }
        return latest;
    }

    /**
     * Returns the most recent reading for a user strictly before the given ISO date.
     * Used when inserting a back-dated reading.
     */
    public MeterReading findLatestBefore(long userId, String dateIso) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(DatabaseHelper.TABLE_READINGS, null,
                DatabaseHelper.COL_READING_USER_ID + " = ? AND "
                        + DatabaseHelper.COL_READING_DATE + " < ?",
                new String[]{String.valueOf(userId), dateIso}, null, null,
                DatabaseHelper.COL_READING_DATE + " DESC, " + DatabaseHelper.COL_READING_ID + " DESC",
                "1");
        MeterReading latest = null;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                latest = cursorToReading(cursor);
            }
            cursor.close();
        }
        return latest;
    }

    /**
     * Returns all readings for a user within a date range (inclusive).
     */
    public List<MeterReading> findByDateRange(long userId, String startDate, String endDate) {
        List<MeterReading> readings = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(DatabaseHelper.TABLE_READINGS, null,
                DatabaseHelper.COL_READING_USER_ID + " = ? AND "
                        + DatabaseHelper.COL_READING_DATE + " >= ? AND "
                        + DatabaseHelper.COL_READING_DATE + " <= ?",
                new String[]{String.valueOf(userId), startDate, endDate},
                null, null, DatabaseHelper.COL_READING_DATE + " ASC");
        if (cursor != null) {
            while (cursor.moveToNext()) {
                readings.add(cursorToReading(cursor));
            }
            cursor.close();
        }
        return readings;
    }

    /**
     * Deletes the most recent reading for a user (Undo last reading).
     */
    public boolean deleteLatest(long userId) {
        MeterReading latest = findLatest(userId);
        if (latest == null) {
            return false;
        }
        return delete(latest.getId()) > 0;
    }

    private MeterReading cursorToReading(Cursor cursor) {
        MeterReading r = new MeterReading();
        r.setId(cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_READING_ID)));
        r.setUserId(cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_READING_USER_ID)));
        r.setDate(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_READING_DATE)));
        r.setReading(cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_READING_VALUE)));
        r.setUnitsSinceLast(cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_READING_UNITS_SINCE_LAST)));
        return r;
    }
}