package com.example.myelectricitybill;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DBHelper extends SQLiteOpenHelper {

    // Database info
    private static final String DATABASE_NAME = "electricitybill.db";
    private static final int DATABASE_VERSION = 1;

    // Table name
    public static final String TABLE_BILLS = "bills";

    // Column names
    public static final String COL_ID      = "id";
    public static final String COL_MONTH   = "month";
    public static final String COL_UNITS   = "units";
    public static final String COL_TOTAL   = "total_charges";
    public static final String COL_REBATE  = "rebate";
    public static final String COL_FINAL   = "final_cost";

    // Create table SQL
    private static final String CREATE_TABLE =
            "CREATE TABLE " + TABLE_BILLS + " (" +
                    COL_ID     + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_MONTH  + " TEXT, " +
                    COL_UNITS  + " REAL, " +
                    COL_TOTAL  + " REAL, " +
                    COL_REBATE + " REAL, " +
                    COL_FINAL  + " REAL" +
                    ")";

    public DBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BILLS);
        onCreate(db);
    }

    // INSERT a new bill record
    public long insertBill(String month, double units, double total, double rebate, double finalCost) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_MONTH,  month);
        values.put(COL_UNITS,  units);
        values.put(COL_TOTAL,  total);
        values.put(COL_REBATE, rebate);
        values.put(COL_FINAL,  finalCost);
        long result = db.insert(TABLE_BILLS, null, values);
        db.close();
        return result;
    }

    // GET all bill records
    public Cursor getAllBills() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_BILLS + " ORDER BY id DESC", null);
    }

    // GET single bill record by ID
    public Cursor getBillById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_BILLS +
                " WHERE " + COL_ID + " = ?", new String[]{String.valueOf(id)});
    }

    // UPDATE a bill record
    public boolean updateBill(int id, String month, double units, double total, double rebate, double finalCost) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_MONTH,  month);
        values.put(COL_UNITS,  units);
        values.put(COL_TOTAL,  total);
        values.put(COL_REBATE, rebate);
        values.put(COL_FINAL,  finalCost);
        int result = db.update(TABLE_BILLS, values, COL_ID + " = ?",
                new String[]{String.valueOf(id)});
        db.close();
        return result > 0;
    }

    // DELETE a bill record
    public boolean deleteBill(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_BILLS, COL_ID + " = ?",
                new String[]{String.valueOf(id)});
        db.close();
        return result > 0;
    }
}