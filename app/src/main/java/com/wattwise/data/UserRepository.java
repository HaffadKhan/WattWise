package com.wattwise.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.wattwise.exception.AuthException;
import com.wattwise.exception.DuplicateUserException;
import com.wattwise.model.User;
import com.wattwise.util.PasswordHasher;

import java.util.ArrayList;
import java.util.List;

/**
 * Repository for managing users and authentication.
 * Implements Repository<User> for generic CRUD and adds auth-specific operations.
 */
public class UserRepository implements Repository<User> {

    private final DatabaseHelper dbHelper;

    public UserRepository(Context context) {
        this.dbHelper = new DatabaseHelper(context);
    }

    @Override
    public long insert(User user) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_USER_NAME, user.getName());
        values.put(DatabaseHelper.COL_USER_EMAIL, user.getEmail());
        values.put(DatabaseHelper.COL_USER_PASSWORD_HASH, user.getPasswordHash());
        values.put(DatabaseHelper.COL_USER_SALT, user.getSalt());
        values.put(DatabaseHelper.COL_USER_CREATED_AT, user.getCreatedAt());
        return db.insert(DatabaseHelper.TABLE_USERS, null, values);
    }

    /**
     * Registers a new user. Throws DuplicateUserException if email already exists.
     */
    public User register(String name, String email, String plainPassword)
            throws DuplicateUserException {
        if (findByEmail(email) != null) {
            throw new DuplicateUserException("An account with this email already exists.");
        }
        String salt = PasswordHasher.generateSalt();
        String hash = PasswordHasher.hashPassword(plainPassword, salt);
        long now = System.currentTimeMillis();

        User user = new User(0, name, email, hash, salt, now);
        long id = insert(user);
        user.setId(id);
        return user;
    }

    /**
     * Authenticates a user. Throws AuthException if credentials are invalid.
     */
    public User login(String email, String plainPassword) throws AuthException {
        User user = findByEmail(email);
        if (user == null) {
            throw new AuthException("No account found for this email.");
        }
        boolean valid = PasswordHasher.verifyPassword(
                plainPassword, user.getSalt(), user.getPasswordHash());
        if (!valid) {
            throw new AuthException("Incorrect password. Please try again.");
        }
        return user;
    }

    /**
     * Local-only password reset: updates password hash for the given email.
     */
    public boolean resetPassword(String email, String newPlainPassword) {
        User user = findByEmail(email);
        if (user == null) {
            return false;
        }
        String salt = PasswordHasher.generateSalt();
        String hash = PasswordHasher.hashPassword(newPlainPassword, salt);

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_USER_PASSWORD_HASH, hash);
        values.put(DatabaseHelper.COL_USER_SALT, salt);

        int rows = db.update(DatabaseHelper.TABLE_USERS, values,
                DatabaseHelper.COL_USER_EMAIL + " = ?", new String[]{email});
        return rows > 0;
    }

    public User findByEmail(String email) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(DatabaseHelper.TABLE_USERS, null,
                DatabaseHelper.COL_USER_EMAIL + " = ?", new String[]{email},
                null, null, null);
        User user = null;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                user = cursorToUser(cursor);
            }
            cursor.close();
        }
        return user;
    }

    @Override
    public int update(User user) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_USER_NAME, user.getName());
        values.put(DatabaseHelper.COL_USER_EMAIL, user.getEmail());
        values.put(DatabaseHelper.COL_USER_PASSWORD_HASH, user.getPasswordHash());
        values.put(DatabaseHelper.COL_USER_SALT, user.getSalt());
        return db.update(DatabaseHelper.TABLE_USERS, values,
                DatabaseHelper.COL_USER_ID + " = ?", new String[]{String.valueOf(user.getId())});
    }

    @Override
    public int delete(long id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.delete(DatabaseHelper.TABLE_USERS,
                DatabaseHelper.COL_USER_ID + " = ?", new String[]{String.valueOf(id)});
    }

    @Override
    public User findById(long id) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(DatabaseHelper.TABLE_USERS, null,
                DatabaseHelper.COL_USER_ID + " = ?", new String[]{String.valueOf(id)},
                null, null, null);
        User user = null;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                user = cursorToUser(cursor);
            }
            cursor.close();
        }
        return user;
    }

    @Override
    public List<User> findAll(long userId) {
        List<User> users = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(DatabaseHelper.TABLE_USERS, null,
                null, null, null, null, null);
        if (cursor != null) {
            while (cursor.moveToNext()) {
                users.add(cursorToUser(cursor));
            }
            cursor.close();
        }
        return users;
    }

    private User cursorToUser(Cursor cursor) {
        User user = new User();
        user.setId(cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USER_ID)));
        user.setName(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USER_NAME)));
        user.setEmail(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USER_EMAIL)));
        user.setPasswordHash(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USER_PASSWORD_HASH)));
        user.setSalt(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USER_SALT)));
        user.setCreatedAt(cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USER_CREATED_AT)));
        return user;
    }
}