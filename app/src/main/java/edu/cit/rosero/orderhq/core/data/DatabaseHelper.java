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
    import edu.cit.rosero.orderhq.core.model.User;

    public class DatabaseHelper extends SQLiteOpenHelper {
        public static final String DATABASE_NAME = "OrderHQ.db";

        // user_table constants
        public static final String TABLE_NAME = "user_table";
        public static final String COL_1 = "USER_ID";
        public static final String COL_2 = "FIRST_NAME";
        public static final String COL_3 = "LAST_NAME";
        public static final String COL_4 = "EMAIL_ADDRESS";
        public static final String COL_5 = "MOBILE_NUMBER";
        public static final String COL_6 = "BUSINESS_NAME";
        public static final String COL_7 = "PASSWORD";

        public DatabaseHelper(@Nullable Context context) {
            super(context, DATABASE_NAME, null, 4);
        }

        @Override
        public void onCreate(SQLiteDatabase db) {
            db.execSQL("CREATE TABLE " + TABLE_NAME + " (" +
                    "USER_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "FIRST_NAME TEXT, LAST_NAME TEXT, " +
                    "EMAIL_ADDRESS TEXT, MOBILE_NUMBER TEXT, " +
                    "BUSINESS_NAME TEXT, PASSWORD TEXT)");

            db.execSQL("CREATE TABLE orders_table (" +
                    "ORDER_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "ORDER_NAME TEXT, CLIENT_NAME TEXT, " +
                    "DATE_ORDERED TEXT, DATE_TO_DELIVER TEXT, " +
                    "AMOUNT REAL, NOTE TEXT, STATUS TEXT, " +
                    "CONTACT_NUMBER TEXT, DELIVERY_ADDRESS TEXT, " +
                    "USER_ID INTEGER DEFAULT 0)");

            db.execSQL("CREATE TABLE products_table (" +
                    "PRODUCT_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "NAME TEXT, AMOUNT REAL, IMAGE TEXT, " +
                    "USER_ID INTEGER DEFAULT 0)");
        }

        @Override
        public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
            if (oldVersion < 2) {
                // Safe migration: add USER_ID to orders; DEFAULT 0 covers existing rows
                db.execSQL("ALTER TABLE orders_table ADD COLUMN USER_ID INTEGER DEFAULT 0");
            }
            if (oldVersion < 3) {
                // Add CONTACT_NUMBER and DELIVERY_ADDRESS columns
                try {
                    db.execSQL("ALTER TABLE orders_table ADD COLUMN CONTACT_NUMBER TEXT");
                    db.execSQL("ALTER TABLE orders_table ADD COLUMN DELIVERY_ADDRESS TEXT");
                } catch (SQLiteException e) {
                    e.printStackTrace();
                    // Columns might already exist, ignore error
                }
            }
            if (oldVersion < 4) {
                db.execSQL("CREATE TABLE products_table (" +
                        "PRODUCT_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "NAME TEXT, AMOUNT REAL, IMAGE TEXT, " +
                        "USER_ID INTEGER DEFAULT 0)");
            }
        }

        // -------------------------------------------------------------------------
        // USER — Registration & Authentication
        // -------------------------------------------------------------------------

        /**
         * Registers a new user. Returns the new USER_ID, or -1 on failure.
         */
        public long registerUser(String firstName, String lastName, String email,
                                  String mobileNumber, String businessName, String password) {
            SQLiteDatabase db = this.getWritableDatabase();
            ContentValues cv = new ContentValues();
            cv.put(COL_2, firstName);
            cv.put(COL_3, lastName);
            cv.put(COL_4, email);
            cv.put(COL_5, mobileNumber);
            cv.put(COL_6, businessName);
            cv.put(COL_7, password);
            return db.insert(TABLE_NAME, null, cv);
        }

        /**
         * Validates login credentials. Returns the matching User, or null if not found.
         */
        public User getUserByEmailAndPassword(String email, String password) {
            SQLiteDatabase db = this.getReadableDatabase();
            Cursor cursor = null;
            try {
                cursor = db.rawQuery(
                        "SELECT * FROM " + TABLE_NAME +
                        " WHERE " + COL_4 + " = ? AND " + COL_7 + " = ?",
                        new String[]{email, password}
                );
                if (cursor.moveToFirst()) {
                    return cursorToUser(cursor);
                }
                return null;
            } catch (SQLiteException e) {
                e.printStackTrace();
                return null;
            } finally {
                if (cursor != null) cursor.close();
            }
        }

        /**
         * Loads a user by their primary key (used for auto-login and profile display).
         */
        public User getUserById(int userId) {
            SQLiteDatabase db = this.getReadableDatabase();
            Cursor cursor = null;
            try {
                cursor = db.rawQuery(
                        "SELECT * FROM " + TABLE_NAME + " WHERE USER_ID = ?",
                        new String[]{String.valueOf(userId)}
                );
                if (cursor.moveToFirst()) {
                    return cursorToUser(cursor);
                }
                return null;
            } catch (SQLiteException e) {
                e.printStackTrace();
                return null;
            } finally {
                if (cursor != null) cursor.close();
            }
        }

        /**
         * Updates editable profile fields for a user. Email is not changeable (it's the identifier).
         * Returns true if the update succeeded.
         */
        public boolean updateUser(int userId, String firstName, String lastName,
                                   String mobileNumber, String businessName, String password) {
            SQLiteDatabase db = this.getWritableDatabase();
            ContentValues cv = new ContentValues();
            cv.put(COL_2, firstName);
            cv.put(COL_3, lastName);
            cv.put(COL_5, mobileNumber);
            cv.put(COL_6, businessName);
            cv.put(COL_7, password);
            int rows = db.update(TABLE_NAME, cv, "USER_ID = ?", new String[]{String.valueOf(userId)});
            return rows > 0;
        }

        /**
         * Checks whether an email is already registered. Used during registration.
         */
        public boolean emailExists(String emailAddress) {
            SQLiteDatabase db = this.getReadableDatabase();
            Cursor cursor = null;
            try {
                cursor = db.rawQuery(
                        "SELECT USER_ID FROM " + TABLE_NAME + " WHERE " + COL_4 + " = ?",
                        new String[]{emailAddress}
                );
                return cursor.getCount() > 0;
            } catch (SQLiteException e) {
                e.printStackTrace();
                return false;
            } finally {
                if (cursor != null) cursor.close();
            }
        }

        // -------------------------------------------------------------------------
        // ORDERS — per-user CRUD
        // -------------------------------------------------------------------------

        /**
         * Inserts a new order for the given user. Returns true on success.
         */
        public boolean insertOrder(int userId, String orderName, String clientName,
                                    String dateOrdered, String dateToDeliver,
                                    double amount, String note, String status, String contactNumber, String deliveryAddress) {
            SQLiteDatabase db = this.getWritableDatabase();
            ContentValues cv = new ContentValues();
            cv.put("USER_ID",         userId);
            cv.put("ORDER_NAME",      orderName);
            cv.put("CLIENT_NAME",     clientName);
            cv.put("DATE_ORDERED",    dateOrdered);
            cv.put("DATE_TO_DELIVER", dateToDeliver);
            cv.put("AMOUNT",          amount);
            cv.put("NOTE",            note);
            cv.put("STATUS",          status);
            cv.put("CONTACT_NUMBER", contactNumber);
            cv.put("DELIVERY_ADDRESS", deliveryAddress);
            long result = db.insert("orders_table", null, cv);
            return result != -1;
        }

        /**
         * Returns all orders for a user that match any of the given statuses,
         * newest first.
         */
        public List<Order> getOrdersByStatus(int userId, String... statuses) {
            SQLiteDatabase db = this.getReadableDatabase();
            List<Order> orders = new ArrayList<>();
            StringBuilder placeholders = new StringBuilder();
            for (int i = 0; i < statuses.length; i++) {
                placeholders.append(i == 0 ? "?" : ",?");
            }
            // Combine status args + userId arg
            String[] args = new String[statuses.length + 1];
            System.arraycopy(statuses, 0, args, 0, statuses.length);
            args[statuses.length] = String.valueOf(userId);

            Cursor cursor = db.rawQuery(
                    "SELECT * FROM orders_table WHERE STATUS IN (" + placeholders +
                    ") AND USER_ID = ? ORDER BY ORDER_ID DESC",
                    args
            );
            if (cursor.moveToFirst()) {
                do {
                    orders.add(cursorToOrder(cursor));
                } while (cursor.moveToNext());
            }
            cursor.close();
            return orders;
        }

        /**
         * Returns all orders for a user, newest first.
         */
        public List<Order> getAllOrders(int userId) {
            SQLiteDatabase db = this.getReadableDatabase();
            List<Order> orders = new ArrayList<>();
            Cursor cursor = db.rawQuery(
                    "SELECT * FROM orders_table WHERE USER_ID = ? ORDER BY ORDER_ID DESC",
                    new String[]{String.valueOf(userId)}
            );
            if (cursor.moveToFirst()) {
                do {
                    orders.add(cursorToOrder(cursor));
                } while (cursor.moveToNext());
            }
            cursor.close();
            return orders;
        }

        /**
         * Updates the status of an order by its ID.
         */
        public boolean updateOrderStatus(int id, String newStatus) {
            SQLiteDatabase db = this.getWritableDatabase();
            ContentValues cv = new ContentValues();
            cv.put("STATUS", newStatus);
            int rows = db.update("orders_table", cv, "ORDER_ID = ?", new String[]{String.valueOf(id)});
            return rows > 0;
        }

        /**
         * Updates all editable fields of an order. Status and USER_ID are unchanged.
         * Returns true if the update succeeded.
         */
        public boolean updateOrder(int orderId, String orderName, String clientName,
                                    String dateOrdered, String dateToDeliver,
                                    double amount, String note, String contactNumber, String deliveryAddress) {
            SQLiteDatabase db = this.getWritableDatabase();
            ContentValues cv = new ContentValues();
            cv.put("ORDER_NAME",      orderName);
            cv.put("CLIENT_NAME",     clientName);
            cv.put("DATE_ORDERED",    dateOrdered);
            cv.put("DATE_TO_DELIVER", dateToDeliver);
            cv.put("AMOUNT",          amount);
            cv.put("NOTE",            note);
            cv.put("CONTACT_NUMBER", contactNumber);
            cv.put("DELIVERY_ADDRESS", deliveryAddress);
            int rows = db.update("orders_table", cv, "ORDER_ID = ?",
                                 new String[]{String.valueOf(orderId)});
            return rows > 0;
        }

        /**
         * Deletes an order by its primary key. Returns true if a row was removed.
         */
        public boolean deleteOrder(int orderId) {
            SQLiteDatabase db = this.getWritableDatabase();
            int rows = db.delete("orders_table", "ORDER_ID = ?",
                                 new String[]{String.valueOf(orderId)});
            return rows > 0;
        }

        // -------------------------------------------------------------------------
        // PRODUCTS
        // -------------------------------------------------------------------------

        public boolean insertProduct(int userId, String name, double amount, String image) {
            SQLiteDatabase db = this.getWritableDatabase();
            ContentValues cv = new ContentValues();
            cv.put("USER_ID", userId);
            cv.put("NAME",    name);
            cv.put("AMOUNT",  amount);
            cv.put("IMAGE",   image);
            long result = db.insert("products_table", null, cv);
            return result != -1;
        }

        public List<edu.cit.rosero.orderhq.core.model.Product> getAllProducts(int userId) {
            SQLiteDatabase db = this.getReadableDatabase();
            List<edu.cit.rosero.orderhq.core.model.Product> products = new ArrayList<>();
            Cursor cursor = db.rawQuery(
                    "SELECT * FROM products_table WHERE USER_ID = ? ORDER BY PRODUCT_ID DESC",
                    new String[]{String.valueOf(userId)}
            );
            if (cursor.moveToFirst()) {
                do {
                    products.add(cursorToProduct(cursor));
                } while (cursor.moveToNext());
            }
            cursor.close();
            return products;
        }

        public List<edu.cit.rosero.orderhq.core.model.Product> searchProducts(int userId, String query) {
            SQLiteDatabase db = this.getReadableDatabase();
            List<edu.cit.rosero.orderhq.core.model.Product> products = new ArrayList<>();
            Cursor cursor = db.rawQuery(
                    "SELECT * FROM products_table WHERE USER_ID = ? AND NAME LIKE ? ORDER BY PRODUCT_ID DESC",
                    new String[]{String.valueOf(userId), "%" + query + "%"}
            );
            if (cursor.moveToFirst()) {
                do {
                    products.add(cursorToProduct(cursor));
                } while (cursor.moveToNext());
            }
            cursor.close();
            return products;
        }

        public boolean updateProduct(int productId, String name, double amount, String image) {
            SQLiteDatabase db = this.getWritableDatabase();
            ContentValues cv = new ContentValues();
            cv.put("NAME",   name);
            cv.put("AMOUNT", amount);
            cv.put("IMAGE",  image);
            int rows = db.update("products_table", cv, "PRODUCT_ID = ?", new String[]{String.valueOf(productId)});
            return rows > 0;
        }

        public boolean deleteProduct(int productId) {
            SQLiteDatabase db = this.getWritableDatabase();
            int rows = db.delete("products_table", "PRODUCT_ID = ?", new String[]{String.valueOf(productId)});
            return rows > 0;
        }

        // -------------------------------------------------------------------------
        // Private helpers
        // -------------------------------------------------------------------------

        private User cursorToUser(Cursor cursor) {
            return new User(
                    cursor.getInt(cursor.getColumnIndexOrThrow("USER_ID")),
                    cursor.getString(cursor.getColumnIndexOrThrow("FIRST_NAME")),
                    cursor.getString(cursor.getColumnIndexOrThrow("LAST_NAME")),
                    cursor.getString(cursor.getColumnIndexOrThrow("EMAIL_ADDRESS")),
                    cursor.getString(cursor.getColumnIndexOrThrow("MOBILE_NUMBER")),
                    cursor.getString(cursor.getColumnIndexOrThrow("BUSINESS_NAME")),
                    cursor.getString(cursor.getColumnIndexOrThrow("PASSWORD"))
            );
        }

        private Order cursorToOrder(Cursor cursor) {
            return new Order(
                    cursor.getInt(cursor.getColumnIndexOrThrow("ORDER_ID")),
                    cursor.getString(cursor.getColumnIndexOrThrow("CLIENT_NAME")),
                    cursor.getString(cursor.getColumnIndexOrThrow("CONTACT_NUMBER")),
                    cursor.getString(cursor.getColumnIndexOrThrow("DELIVERY_ADDRESS")),
                    cursor.getString(cursor.getColumnIndexOrThrow("ORDER_NAME")),
                    cursor.getDouble(cursor.getColumnIndexOrThrow("AMOUNT")),
                    cursor.getString(cursor.getColumnIndexOrThrow("DATE_ORDERED")),
                    cursor.getString(cursor.getColumnIndexOrThrow("DATE_TO_DELIVER")),
                    cursor.getString(cursor.getColumnIndexOrThrow("NOTE")),
                    cursor.getString(cursor.getColumnIndexOrThrow("STATUS"))
            );
        }

        private edu.cit.rosero.orderhq.core.model.Product cursorToProduct(Cursor cursor) {
            return new edu.cit.rosero.orderhq.core.model.Product(
                    String.valueOf(cursor.getInt(cursor.getColumnIndexOrThrow("PRODUCT_ID"))),
                    cursor.getString(cursor.getColumnIndexOrThrow("NAME")),
                    cursor.getDouble(cursor.getColumnIndexOrThrow("AMOUNT")),
                    cursor.getString(cursor.getColumnIndexOrThrow("IMAGE"))
            );
        }
    }
