package edu.cit.rosero.orderhq.core.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

import androidx.annotation.Nullable;

import edu.cit.rosero.orderhq.core.model.Order;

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
        //CURRENTLY NOT IN USED (USING SHAREDPREFERENCES AT THE MOMENT)
        db.execSQL("create table " + TABLE_NAME + " (" +
                "USER_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "FIRST_NAME TEXT, LAST_NAME TEXT, " +
                "EMAIL_ADDRESS TEXT, MOBILE_NUMBER TEXT, " +
                "BUSINESS_NAME TEXT, PASSWORD TEXT)");

        //USED FOR ORDERS
        db.execSQL("create table orders_table (" +
                "ORDER_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "ORDER_NAME TEXT, CLIENT_NAME TEXT, " +
                "DATE_ORDERED TEXT, DATE_TO_DELIVER TEXT, " +
                "AMOUNT REAL, NOTE TEXT, STATUS TEXT)");
    }


    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        db.execSQL("DROP TABLE IF EXISTS orders_table");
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
    public Cursor getUserByEmail(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_NAME + " WHERE " + COL_4 + " = ?", new String[]{email});
    }

    public boolean insertOrder(String orderName, String clientName, String dateOrdered,
                               String dateToDeliver, double amount, String note, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("ORDER_NAME", orderName);
        cv.put("CLIENT_NAME", clientName);
        cv.put("DATE_ORDERED", dateOrdered);
        cv.put("DATE_TO_DELIVER", dateToDeliver);
        cv.put("AMOUNT", amount);
        cv.put("NOTE", note);
        cv.put("STATUS", status);
        long result = db.insert("orders_table", null, cv);
        return result != -1;
    }

    public List<Order> getOrdersByStatus(String... statuses) {
        SQLiteDatabase db = this.getReadableDatabase();
        List<Order> orders = new ArrayList<>();
        StringBuilder placeholders = new StringBuilder();
        for (int i = 0; i < statuses.length; i++) {
            placeholders.append(i == 0 ? "?" : ",?");
        }
        Cursor cursor = db.rawQuery(
                "SELECT * FROM orders_table WHERE STATUS IN (" + placeholders + ") ORDER BY ORDER_ID DESC",  // Changed from ID to ORDER_ID
                statuses
        );
        if (cursor.moveToFirst()) {
            do {
                orders.add(new Order(
                        cursor.getInt(0),
                        cursor.getString(1), cursor.getString(2),
                        cursor.getString(3), cursor.getString(4),
                        cursor.getDouble(5), cursor.getString(6),
                        cursor.getString(7)
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return orders;
    }

    public List<Order> getAllOrders() {
        SQLiteDatabase db = this.getReadableDatabase();
        List<Order> orders = new ArrayList<>();
        Cursor cursor = db.rawQuery("SELECT * FROM orders_table ORDER BY ORDER_ID DESC", null);  // Changed from ID to ORDER_ID
        if (cursor.moveToFirst()) {
            do {
                orders.add(new Order(
                        cursor.getInt(0),
                        cursor.getString(1), cursor.getString(2),
                        cursor.getString(3), cursor.getString(4),
                        cursor.getDouble(5), cursor.getString(6),
                        cursor.getString(7)
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return orders;
    }

    public boolean updateOrderStatus(int id, String newStatus) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("STATUS", newStatus);
        int rows = db.update("orders_table", cv, "ORDER_ID = ?", new String[]{String.valueOf(id)});  // Changed from ID to ORDER_ID
        return rows > 0;
    }

}
