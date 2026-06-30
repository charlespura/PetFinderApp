package com.example.petfinder;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "petfinder.db";
    private static final int DATABASE_VERSION = 1;

    // User Table
    private static final String CREATE_USER_TABLE = "CREATE TABLE users (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "name TEXT, " +
            "email TEXT UNIQUE, " +
            "password TEXT)";

    // Pet Table
    private static final String CREATE_PET_TABLE = "CREATE TABLE pets (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "user_id INTEGER, " +
            "name TEXT, " +
            "breed TEXT, " +
            "age TEXT, " +
            "owner_contact TEXT, " +
            "owner_address TEXT, " +
            "FOREIGN KEY(user_id) REFERENCES users(id))";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_USER_TABLE);
        db.execSQL(CREATE_PET_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS users");
        db.execSQL("DROP TABLE IF EXISTS pets");
        onCreate(db);
    }

    // ✅ Register a User
    public boolean registerUser(String username, String email, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", username);
        values.put("email", email);
        values.put("password", password);
        long result = db.insert("users", null, values);
        return result != -1;
    }

    // ✅ Check if User Exists (Using Email)
    public boolean checkUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM users WHERE email=? AND password=?",
                new String[]{email, password});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    // ✅ Add a Pet
    public boolean addPet(String name, String breed, String age, String contact, String address, int userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("breed", breed);
        values.put("age", age);
        values.put("owner_contact", contact);
        values.put("owner_address", address);
        values.put("user_id", userId);
        long result = db.insert("pets", null, values);
        return result != -1;
    }

    // ✅ Get the latest pet ID for a given user
    public int getLatestPetId(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT id FROM pets WHERE user_id = ? ORDER BY id DESC LIMIT 1",
                new String[]{String.valueOf(userId)});

        if (cursor != null && cursor.moveToFirst()) {
            int petId = cursor.getInt(0);
            cursor.close();
            return petId;
        }

        if (cursor != null) {
            cursor.close();
        }

        return -1; // No pet found
    }


    // ✅ Get Pet Details by Pet ID
    public Cursor getPetDetails(int petId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM pets WHERE id = ?", new String[]{String.valueOf(petId)});
    }
    public int getUserIdByEmail(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT id FROM users WHERE email = ?", new String[]{email});
        if (cursor.moveToFirst()) {
            int userId = cursor.getInt(0);
            cursor.close();
            return userId;
        }
        cursor.close();
        return -1; // Return -1 if user not found
    }
    // ✅ Fetch Latest Pet for a User
    public Cursor getLatestPet(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM pets WHERE user_id = ? ORDER BY id DESC LIMIT 1", new String[]{String.valueOf(userId)});
    }
    public Cursor getAllPets(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM pets WHERE user_id = ?";
        return db.rawQuery(query, new String[]{String.valueOf(userId)});
    }
    public Cursor getPetById(int petId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query("pets", null, "id = ?", new String[]{String.valueOf(petId)}, null, null, null);
    }


}
