package edu.cit.rosero.orderhq;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

public class DatabaseHelper extends SQLiteOpenHelper {
    public static final String DATABASE_NAME = "OrderHQ.db";
    public static final String TABLE_NAME = "user_table";
    public static final String COL_1 = "ID";
    public static final String COL_2 = "FIRST_NAME";
    public static final String COL_3 = "LAST_NAME";
    public static final String COL_4 = "EMAIL_ADDRESS";
    public static final String COL_5 = "MOBILE_NUMBER";
    public static final String COL_6 = "BUSINESS_NAME";
    public static final String COL_7 = "PASSWORD";

    public DatabaseHelper(@Nullable Context context) {
        super(context, DATABASE_NAME, null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("create table " + TABLE_NAME +" (" +
                "ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "FIRST_NAME TEXT, " +
                "LAST_NAME TEXT, " +
                "EMAIL_ADDRESS TEXT, " +
                "MOBILE_NUMBER TEXT, " +
                "BUSINESS_NAME TEXT, " +
                "PASSWORD TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS "+TABLE_NAME);
        onCreate(db);
    }

     public boolean insertData(String firstName, String lastName, String emailAddress, String mobileNumber, String businessName, String password){
         SQLiteDatabase db = this.getWritableDatabase();
         ContentValues contentValues = new ContentValues();
         contentValues.put(COL_2, firstName);
         contentValues.put(COL_3, lastName);
         contentValues.put(COL_4, emailAddress);
         contentValues.put(COL_5, mobileNumber);
         contentValues.put(COL_6, businessName);
         contentValues.put(COL_7, password);
         long result = db.insert(TABLE_NAME, null, contentValues);
         if(result == -1){
             return false;
         }else{
             return true;
         }
     }

     public Cursor getAllData(){
         SQLiteDatabase db = this.getWritableDatabase();
         Cursor res = db.rawQuery("select * from "+TABLE_NAME, null);
         return res;
     }

    public boolean emailExists(String emailAddress) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;

        try {
            // Query to check if email exists
            String query = "SELECT * FROM user_table WHERE EMAIL_ADDRESS = ?";
            cursor = db.rawQuery(query, new String[]{emailAddress});

            // Return true if cursor has at least one row
            return cursor.getCount() > 0;

        } catch (SQLiteException e) {
            e.printStackTrace();
            return false;
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
    }

    public boolean validateEmailAndPassword(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;

        try {
            String query = "SELECT * FROM " + TABLE_NAME + " WHERE " + COL_4 + " = ? AND " + COL_7 + " = ?";
            cursor = db.rawQuery(query, new String[]{email, password});

            // Return true if at least one row matches
            return cursor.getCount() > 0;

        } catch (SQLiteException e) {
            e.printStackTrace();
            return false;
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
    }
}
