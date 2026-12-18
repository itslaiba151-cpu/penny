package com.example.pennywise;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "PennyWise.db";
    private static final int DATABASE_VERSION = 1;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String createTransactions =
                "CREATE TABLE transactions (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "title TEXT NOT NULL, " +
                        "amount REAL NOT NULL, " +
                        "type TEXT NOT NULL, " +
                        "category TEXT, " +
                        "date TEXT NOT NULL, " +
                        "note TEXT)";

        db.execSQL(createTransactions);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db,
                          int oldVersion, int newVersion) {
        // Preserve existing transactions during upgrades.
    }

    public boolean addTransaction(String title, double amount,
                                  String type, String category,
                                  String date, String note) {

        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put("title", title);
        values.put("amount", amount);
        values.put("type", type);
        values.put("category", category);
        values.put("date", date);
        values.put("note", note);

        return db.insert("transactions", null, values) != -1;
    }

    public double getTotalIncome() {
        return getTotal("INCOME");
    }

    public double getTotalExpenses() {
        return getTotal("EXPENSE");
    }

    private double getTotal(String type) {

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT SUM(amount) FROM transactions WHERE type=?",
                new String[]{type}
        );

        double total = 0;

        if (cursor.moveToFirst() && !cursor.isNull(0)) {
            total = cursor.getDouble(0);
        }

        cursor.close();
        return total;
    }

    public double getBalance() {
        return getTotalIncome() - getTotalExpenses();
    }

    // Clear all transactions for a fresh start
    public boolean clearAllTransactions() {

        SQLiteDatabase db = getWritableDatabase();

        return db.delete("transactions", null, null) >= 0;
    }
}
