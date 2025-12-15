package com.example.vestrajava;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "Vestra.db";
    // 1. Version increased to 4 for Source column update
    private static final int DATABASE_VERSION = 4;

    // --- Users Table ---
    private static final String TABLE_USERS = "users";
    private static final String COL_ID = "id";
    private static final String COL_EMAIL = "email";
    private static final String COL_NAME = "name";
    private static final String COL_PASSWORD = "password";

    // --- Goals Table ---
    private static final String TABLE_GOALS = "goals";
    private static final String COL_GOAL_ID = "goal_id";
    private static final String COL_GOAL_NAME = "goal_name";
    private static final String COL_GOAL_TARGET = "goal_target";
    private static final String COL_GOAL_SAVED = "goal_saved";

    // --- Cash Flow Table ---
    private static final String TABLE_CASHFLOW = "cashflow";
    private static final String COL_CF_ID = "cf_id";
    private static final String COL_CF_AMOUNT = "cf_amount";
    private static final String COL_CF_TYPE = "cf_type"; // Stores "IN" or "OUT"
    private static final String COL_CF_SOURCE = "cf_source"; // NEW: Stores "Salary", "Rent", etc.

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create User Table
        String createUserTable = "CREATE TABLE " + TABLE_USERS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_EMAIL + " TEXT, " +
                COL_NAME + " TEXT, " +
                COL_PASSWORD + " TEXT)";
        db.execSQL(createUserTable);

        // Create Goals Table
        String createGoalTable = "CREATE TABLE " + TABLE_GOALS + " (" +
                COL_GOAL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_GOAL_NAME + " TEXT, " +
                COL_GOAL_TARGET + " REAL, " +
                COL_GOAL_SAVED + " REAL)";
        db.execSQL(createGoalTable);

        // 2. Create Cash Flow Table (Updated with Source column)
        String createCashFlowTable = "CREATE TABLE " + TABLE_CASHFLOW + " (" +
                COL_CF_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_CF_AMOUNT + " REAL, " +
                COL_CF_TYPE + " TEXT, " +
                COL_CF_SOURCE + " TEXT)";
        db.execSQL(createCashFlowTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Version 2 Update (Goals)
        if (oldVersion < 2) {
            String createGoalTable = "CREATE TABLE " + TABLE_GOALS + " (" +
                    COL_GOAL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_GOAL_NAME + " TEXT, " +
                    COL_GOAL_TARGET + " REAL, " +
                    COL_GOAL_SAVED + " REAL)";
            db.execSQL(createGoalTable);
        }

        // Version 3 Update (Cash Flow basic)
        if (oldVersion < 3) {
            String createCashFlowTable = "CREATE TABLE " + TABLE_CASHFLOW + " (" +
                    COL_CF_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_CF_AMOUNT + " REAL, " +
                    COL_CF_TYPE + " TEXT)";
            db.execSQL(createCashFlowTable);
        }

        // 3. Version 4 Update (Add Source Column)
        if (oldVersion < 4) {
            try {
                // Add the new column to the existing table
                db.execSQL("ALTER TABLE " + TABLE_CASHFLOW + " ADD COLUMN " + COL_CF_SOURCE + " TEXT");
            } catch (Exception e) {
                // Column might already exist, safe to ignore
            }
        }
    }

    // --- User Methods ---
    public boolean addUser(String email, String name, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_EMAIL, email);
        values.put(COL_NAME, name);
        values.put(COL_PASSWORD, password);
        long result = db.insert(TABLE_USERS, null, values);
        return result != -1;
    }

    public boolean checkUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_USERS + " WHERE " + COL_EMAIL + "=? AND " + COL_PASSWORD + "=?", new String[]{email, password});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    public String getUserName(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + COL_NAME + " FROM " + TABLE_USERS + " WHERE " + COL_EMAIL + "=?", new String[]{email});
        if (cursor.moveToFirst()) {
            String name = cursor.getString(0);
            cursor.close();
            return name;
        }
        cursor.close();
        return "User";
    }

    // --- Goal Methods ---
    public boolean addGoal(String name, double target) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_GOAL_NAME, name);
        values.put(COL_GOAL_TARGET, target);
        values.put(COL_GOAL_SAVED, 0.0);
        long result = db.insert(TABLE_GOALS, null, values);
        return result != -1;
    }

    public void updateGoalAmount(int id, double newAmount) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_GOAL_SAVED, newAmount);
        db.update(TABLE_GOALS, values, COL_GOAL_ID + "=?", new String[]{String.valueOf(id)});
    }

    public double getTotalSaved() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT SUM(" + COL_GOAL_SAVED + ") FROM " + TABLE_GOALS, null);
        double total = 0;
        if (cursor.moveToFirst()) {
            total = cursor.getDouble(0);
        }
        cursor.close();
        return total;
    }

    public List<Goal> getAllGoals() {
        List<Goal> goalList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_GOALS, null);
        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(0);
                String name = cursor.getString(1);
                double target = cursor.getDouble(2);
                double saved = cursor.getDouble(3);
                goalList.add(new Goal(id, name, target, saved));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return goalList;
    }

    // --- NEW: Cash Flow Methods ---

    // 4. Updated Add Method: Accepts Source
    public void addCashFlow(double amount, String type, String source) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_CF_AMOUNT, amount);
        values.put(COL_CF_TYPE, type);
        values.put(COL_CF_SOURCE, source); // Now saves source!
        db.insert(TABLE_CASHFLOW, null, values);
    }

    // 5. Overloaded Method: For backward compatibility with NetFlowActivity
    // This allows calls with just 2 arguments to still work!
    public void addCashFlow(double amount, String type) {
        addCashFlow(amount, type, "General"); // Default to "General"
    }

    public double getTotalInflow() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT SUM(" + COL_CF_AMOUNT + ") FROM " + TABLE_CASHFLOW + " WHERE " + COL_CF_TYPE + "='IN'", null);
        double total = 0;
        if (cursor.moveToFirst()) {
            total = cursor.getDouble(0);
        }
        cursor.close();
        return total;
    }

    public double getTotalOutflow() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT SUM(" + COL_CF_AMOUNT + ") FROM " + TABLE_CASHFLOW + " WHERE " + COL_CF_TYPE + "='OUT'", null);
        double total = 0;
        if (cursor.moveToFirst()) {
            total = cursor.getDouble(0);
        }
        cursor.close();
        return total;
    }

    // 6. Get All Income Transactions (for IncomeActivity List)
    public List<CashFlow> getAllIncomeTransactions() {
        List<CashFlow> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        // Get all transactions where type is 'IN'
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_CASHFLOW + " WHERE " + COL_CF_TYPE + "='IN'", null);

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(0);
                double amount = cursor.getDouble(1);
                String type = cursor.getString(2);

                // Check if source column exists (it's index 3 if created fresh, but safer to check)
                String source = "General";
                if(cursor.getColumnCount() > 3) {
                    source = cursor.getString(3);
                }

                list.add(new CashFlow(id, amount, type, source));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }
}