package com.example.la7e27alak;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;


public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "UserData.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_Users = "users";
    public static final String TABLE_PRODUCTS = "products";
    public static final String TABLE_RATINGS = "ratings";
    public static final String TABLE_FAVORITES = "favorites";
    public static final String TABLE_MESSAGES = "messages";

    public static final String COLUMN_ID = "id";
    public static final String COLUMN_EMAIL = "email";
    public static final String COLUMN_PASSWORD = "password";
    public static final String COLUMN_USERNAME = "username";
    public static final String COLUMN_TYPE = "type";
    public static final String COLUMN_PHONE = "phone_number";
    public static final String COLUMN_ADDRESS = "address";
    public static final String COLUMN_PROFILE_PICTURE = "profile_picture";
    public static final String COLUMN_WEBSITE = "website";
    public static final String COLUMN_LOCATION = "location";

    public static final String COLUMN_PRODUCT_ID = "id";
    public static final String COLUMN_PRODUCT_NAME = "name";
    public static final String COLUMN_PRODUCT_DESCRIPTION = "description";
    public static final String COLUMN_PRODUCT_PRICE = "price";
    public static final String COLUMN_SHOP_ID = "shop_id";
    public static final String COLUMN_PRODUCT_PICTURE = "picture";

    public static final String COLUMN_RATING_ID = "rating_id";
    public static final String COLUMN_RATING_VALUE = "rating_value";
    public static final String COLUMN_CUSTOMER_ID = "customer_id";
    public static final String COLUMN_RATING_SHOP_ID = "shop_id";

    public static final String COLUMN_FAVORITE_CUSTOMER_ID = "customer_id";
    public static final String COLUMN_FAVORITE_SHOP_ID = "shop_id";

    public static final String COLUMN_MESSAGE_ID = "message_id";
    public static final String COLUMN_SENDER_ID = "sender_id";
    public static final String COLUMN_RECEIVER_ID = "receiver_id";
    public static final String COLUMN_MESSAGE_TEXT = "message_text";
    public static final String COLUMN_TIMESTAMP = "timestamp";

    private static final String CREATE_CUSTOMERS_TABLE = "CREATE TABLE " + TABLE_Users + " (" +
            COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COLUMN_USERNAME + " TEXT NOT NULL, " +
            COLUMN_EMAIL + " TEXT UNIQUE NOT NULL, " +
            COLUMN_PASSWORD + " TEXT NOT NULL, " +
            COLUMN_TYPE + " TEXT NOT NULL, " +
            COLUMN_PHONE + " TEXT, " +
            COLUMN_ADDRESS + " TEXT, " +
            COLUMN_PROFILE_PICTURE + " BLOB, " +
            COLUMN_WEBSITE + " TEXT, " +
            COLUMN_LOCATION + " TEXT)";

    private static final String CREATE_PRODUCTS_TABLE = "CREATE TABLE " + TABLE_PRODUCTS + " (" +
            COLUMN_PRODUCT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COLUMN_SHOP_ID + " INTEGER NOT NULL, " +
            COLUMN_PRODUCT_NAME + " TEXT NOT NULL, " +
            COLUMN_PRODUCT_DESCRIPTION + " TEXT, " +
            COLUMN_PRODUCT_PRICE + " REAL NOT NULL, " +
            COLUMN_PRODUCT_PICTURE + " BLOB, " +
            "FOREIGN KEY(" + COLUMN_SHOP_ID + ") REFERENCES " + TABLE_Users + "(" + COLUMN_ID + "))";

    private static final String CREATE_RATINGS_TABLE = "CREATE TABLE " + TABLE_RATINGS + " (" +
            COLUMN_RATING_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COLUMN_CUSTOMER_ID + " INTEGER NOT NULL, " +
            COLUMN_RATING_SHOP_ID + " INTEGER NOT NULL, " +
            COLUMN_RATING_VALUE + " REAL NOT NULL, " +
            "FOREIGN KEY(" + COLUMN_CUSTOMER_ID + ") REFERENCES " + TABLE_Users + "(" + COLUMN_ID + "), " +
            "FOREIGN KEY(" + COLUMN_RATING_SHOP_ID + ") REFERENCES " + TABLE_Users + "(" + COLUMN_ID + "))";

    private static final String CREATE_FAVORITES_TABLE = "CREATE TABLE " + TABLE_FAVORITES + " (" +
            COLUMN_FAVORITE_CUSTOMER_ID + " INTEGER NOT NULL, " +
            COLUMN_FAVORITE_SHOP_ID + " INTEGER NOT NULL, " +
            "PRIMARY KEY (" + COLUMN_FAVORITE_CUSTOMER_ID + ", " + COLUMN_FAVORITE_SHOP_ID + "), " +
            "FOREIGN KEY(" + COLUMN_FAVORITE_CUSTOMER_ID + ") REFERENCES " + TABLE_Users + "(" + COLUMN_ID + "), " +
            "FOREIGN KEY(" + COLUMN_FAVORITE_SHOP_ID + ") REFERENCES " + TABLE_Users + "(" + COLUMN_ID + "))";

    private static final String CREATE_MESSAGES_TABLE = "CREATE TABLE " + TABLE_MESSAGES + " (" +
            COLUMN_MESSAGE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COLUMN_SENDER_ID + " INTEGER NOT NULL, " +
            COLUMN_RECEIVER_ID + " INTEGER NOT NULL, " +
            COLUMN_MESSAGE_TEXT + " TEXT NOT NULL, " +
            COLUMN_TIMESTAMP + " DATETIME DEFAULT CURRENT_TIMESTAMP, " +
            "FOREIGN KEY(" + COLUMN_SENDER_ID + ") REFERENCES " + TABLE_Users + "(" + COLUMN_ID + "), " +
            "FOREIGN KEY(" + COLUMN_RECEIVER_ID + ") REFERENCES " + TABLE_Users + "(" + COLUMN_ID + "))";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_CUSTOMERS_TABLE);
        db.execSQL(CREATE_PRODUCTS_TABLE);
        db.execSQL(CREATE_RATINGS_TABLE);
        db.execSQL(CREATE_FAVORITES_TABLE);
        db.execSQL(CREATE_MESSAGES_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_Users);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PRODUCTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_RATINGS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_FAVORITES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MESSAGES);
        onCreate(db);
    }

    public long addFavorite(int customerId, int shopId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_FAVORITE_CUSTOMER_ID, customerId);
        values.put(COLUMN_FAVORITE_SHOP_ID, shopId);
        long result = db.insert(TABLE_FAVORITES, null, values);
        db.close();
        return result;
    }

    public boolean isShopLocationSaved(int shopId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_Users,
                new String[]{COLUMN_LOCATION},
                COLUMN_ID + " = ?",
                new String[]{String.valueOf(shopId)},
                null,
                null,
                null
        );
        if (cursor != null && cursor.moveToFirst()) {
            @SuppressLint("Range") String location = cursor.getString(cursor.getColumnIndex(COLUMN_LOCATION));
            cursor.close();
            db.close();
            return location != null && !location.isEmpty();
        }
        if (cursor != null) cursor.close();
        db.close();
        return false;
    }

    public boolean updateShopLocation(int shopId, String location) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_LOCATION, location);
        int rowsUpdated = db.update(
                TABLE_Users,
                values,
                COLUMN_ID + " = ?",
                new String[]{String.valueOf(shopId)}
        );
        db.close();
        return rowsUpdated > 0;
    }

    public boolean isLocationSaved(int customerId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_Users,
                new String[]{COLUMN_LOCATION},
                COLUMN_ID + " = ?",
                new String[]{String.valueOf(customerId)},
                null,
                null,
                null
        );
        if (cursor != null && cursor.moveToFirst()) {
            @SuppressLint("Range") String location = cursor.getString(cursor.getColumnIndex(COLUMN_LOCATION));
            cursor.close();
            db.close();
            return location != null && !location.isEmpty();
        }
        if (cursor != null) cursor.close();
        db.close();
        return false;
    }

    public boolean updateLocation(int customerId, String location) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_LOCATION, location);
        int rowsUpdated = db.update(
                TABLE_Users,
                values,
                COLUMN_ID + " = ?",
                new String[]{String.valueOf(customerId)}
        );
        db.close();
        return rowsUpdated > 0;
    }

    public Cursor getFavoritesByCustomerId(int customerId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(
                TABLE_FAVORITES,
                null,
                COLUMN_FAVORITE_CUSTOMER_ID + " = ?",
                new String[]{String.valueOf(customerId)},
                null,
                null,
                null
        );
    }

    public boolean removeFavorite(int customerId, int shopId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rowsDeleted = db.delete(TABLE_FAVORITES,
                COLUMN_FAVORITE_CUSTOMER_ID + " = ? AND " + COLUMN_FAVORITE_SHOP_ID + " = ?",
                new String[]{String.valueOf(customerId), String.valueOf(shopId)});
        db.close();
        return rowsDeleted > 0;
    }

    public long addProduct(String name, String description, String price, byte[] image, int shopId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_PRODUCT_NAME, name);
        values.put(COLUMN_PRODUCT_DESCRIPTION, description);
        values.put(COLUMN_PRODUCT_PRICE, price);
        values.put(COLUMN_PRODUCT_PICTURE, image);
        values.put(COLUMN_SHOP_ID, shopId);
        long result = db.insert(TABLE_PRODUCTS, null, values);
        db.close();
        return result;
    }

    public Cursor getProductsByShopId(int shopId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(
                TABLE_PRODUCTS,
                null,
                COLUMN_SHOP_ID + " = ?",
                new String[]{String.valueOf(shopId)},
                null,
                null,
                null
        );
    }

    public Cursor getRatings() {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT rating_id, customer_id, shop_id, rating_value FROM ratings";
        return db.rawQuery(query, null);
    }

    public boolean addRating(int customerId, float ratingValue, int shopId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(COLUMN_CUSTOMER_ID, customerId);
        contentValues.put(COLUMN_RATING_VALUE, ratingValue);
        contentValues.put(COLUMN_RATING_SHOP_ID, shopId);
        long result = db.insert(TABLE_RATINGS, null, contentValues);
        db.close();
        return result != -1;
    }

    public void addUser(String username, String email, String password, String type) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USERNAME, username);
        values.put(COLUMN_EMAIL, email);
        values.put(COLUMN_PASSWORD, password);
        values.put(COLUMN_TYPE, type);
        db.insert(TABLE_Users, null, values);
        db.close();
    }

    public boolean doesEmailExist(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        try {
            String query = "SELECT 1 FROM " + TABLE_Users + " WHERE " + COLUMN_EMAIL + " = ?";
            cursor = db.rawQuery(query, new String[]{email});
            return cursor.moveToFirst();
        } finally {
            if (cursor != null) cursor.close();
            db.close();
        }
    }

    public Cursor getUserById(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(
                TABLE_Users,
                null,
                COLUMN_ID + " = ?",
                new String[]{String.valueOf(userId)},
                null,
                null,
                null
        );
    }

    public boolean updateUserProfile(int userId, String username, String email, String phoneNumber, String address, String newPassword) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        if (username != null) values.put(COLUMN_USERNAME, username);
        if (email != null) values.put(COLUMN_EMAIL, email);
        if (phoneNumber != null) values.put(COLUMN_PHONE, phoneNumber);
        if (address != null) values.put(COLUMN_ADDRESS, address);
        if (newPassword != null) values.put(COLUMN_PASSWORD, newPassword);
        int rowsAffected = db.update(
                TABLE_Users,
                values,
                COLUMN_ID + " = ?",
                new String[]{String.valueOf(userId)}
        );
        db.close();
        return rowsAffected > 0;
    }

    public boolean updateProfilePicture(int userId, byte[] profilePicture) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_PROFILE_PICTURE, profilePicture);
        int rowsUpdated = db.update(TABLE_Users, values, COLUMN_ID + " = ?", new String[]{String.valueOf(userId)});
        db.close();
        return rowsUpdated > 0;
    }
    public boolean updateShopProfile(int shopId, String shopName, String shopEmail, String shopPhone, String shopAddress, String shopPassword, String shopWebsite) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        if (shopName != null && !shopName.isEmpty()) {
            values.put(COLUMN_USERNAME, shopName);
        }
        if (shopEmail != null && !shopEmail.isEmpty()) {
            values.put(COLUMN_EMAIL, shopEmail);
        }
        if (shopPhone != null && !shopPhone.isEmpty()) {
            values.put(COLUMN_PHONE, shopPhone);
        }
        if (shopAddress != null && !shopAddress.isEmpty()) {
            values.put(COLUMN_ADDRESS, shopAddress);
        }
        if (shopPassword != null && !shopPassword.isEmpty()) {
            values.put(COLUMN_PASSWORD, shopPassword);
        }
        if (shopWebsite != null && !shopWebsite.isEmpty()) {
            values.put(COLUMN_WEBSITE, shopWebsite);
        }

        int rowsAffected = db.update(
                TABLE_Users,
                values,
                COLUMN_ID + " = ?",
                new String[]{String.valueOf(shopId)}
        );

        db.close();
        return rowsAffected > 0;
    }

    public Cursor getAllRatings() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(
                TABLE_RATINGS,
                null,
                null,
                null,
                null,
                null,
                null
        );
    }

    public boolean deleteProductById(int productId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rowsDeleted = db.delete(
                TABLE_PRODUCTS,
                COLUMN_PRODUCT_ID + " = ?",
                new String[]{String.valueOf(productId)}
        );
        db.close();
        return rowsDeleted > 0;
    }

    public Cursor getCustomerByEmail(String email) {
        SQLiteDatabase db = this.getReadableDatabase();

        try {
            return db.query(
                    TABLE_Users,
                    null,
                    COLUMN_EMAIL + " = ?",
                    new String[]{email},
                    null,
                    null,
                    null
            );
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public Cursor getProductsByLocationAndSearchQuery(String location, String searchQuery) {
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT products.* FROM products INNER JOIN users ON products.shop_id = users.id WHERE users.location = ?";
        String[] args = new String[]{location};

        if (searchQuery != null && !searchQuery.isEmpty()) {
            query += " AND products.name LIKE ?";
            args = new String[]{location, "%" + searchQuery + "%"};
        }

        return db.rawQuery(query, args);
    }

    public String getShopIdByProductId(String productId) {
        String shopId = null;
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT shop_id FROM products WHERE id = ?", new String[]{productId});

        if (cursor != null && cursor.moveToFirst()) {
            shopId = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SHOP_ID));
            cursor.close();
        } else {
            Log.e("DatabaseHelper", "Error: Shop ID not found for productId " + productId);
        }

        db.close();
        return shopId;
    }

    public String getUserNameById(String userId) {
        String query = "SELECT " + COLUMN_USERNAME + " FROM " + TABLE_Users + " WHERE " + COLUMN_ID + " = ?";
        Cursor cursor = getReadableDatabase().rawQuery(query, new String[]{userId});
        if (cursor != null && cursor.moveToFirst()) {
            @SuppressLint("Range") String username = cursor.getString(cursor.getColumnIndex(COLUMN_USERNAME));
            cursor.close();
            return username;
        }
        return null;
    }

    public void addMessage(int senderId, int receiverId, String messageText) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_SENDER_ID, senderId);
        values.put(COLUMN_RECEIVER_ID, receiverId);
        values.put(COLUMN_MESSAGE_TEXT, messageText);
        values.put(COLUMN_TIMESTAMP, System.currentTimeMillis());

        db.insert(TABLE_MESSAGES, null, values);
        db.close();
    }

    public String getUserLocation(int customerId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_Users,
                new String[]{COLUMN_LOCATION},
                COLUMN_ID + " = ?",
                new String[]{String.valueOf(customerId)},
                null,
                null,
                null
        );
        String location = null;
        if (cursor != null && cursor.moveToFirst()) {
            location = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LOCATION));
            cursor.close();
        }
        db.close();
        return location;
    }
}
