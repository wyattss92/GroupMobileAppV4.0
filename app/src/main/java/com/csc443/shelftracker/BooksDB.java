package com.csc443.shelftracker;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class BooksDB extends SQLiteOpenHelper {

    private static final String DB_NAME = "shelftracker.db";
    private static final int DB_VERSION = 1;

    public BooksDB(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE books_owned (" +
                "_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "title TEXT, " +
                "author TEXT, " +
                "genre TEXT)");

        db.execSQL("CREATE TABLE books_read (" +
                "_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "title TEXT, " +
                "author TEXT, " +
                "date_completed TEXT)");

        db.execSQL("CREATE TABLE books_to_read (" +
                "_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "title TEXT, " +
                "author TEXT, " +
                "genre TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS books_owned");
        db.execSQL("DROP TABLE IF EXISTS books_read");
        db.execSQL("DROP TABLE IF EXISTS books_to_read");
        onCreate(db);
    }

    // -------------------- INSERT METHODS --------------------

    public void insertOwnedBook(String title, String author, String genre) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("title", title);
        values.put("author", author);
        values.put("genre", genre);
        db.insert("books_owned", null, values);
    }

    public void insertReadBook(String title, String author, String dateCompleted) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("title", title);
        values.put("author", author);
        values.put("date_completed", dateCompleted);
        db.insert("books_read", null, values);
    }

    public void insertToReadBook(String title, String author, String genre) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("title", title);
        values.put("author", author);
        values.put("genre", genre);
        db.insert("books_to_read", null, values);
    }

    // -------------------- GET METHODS --------------------

    public Cursor getAllOwnedBooks() {
        return getReadableDatabase().query("books_owned", null, null, null, null, null, "_id DESC");
    }

    public Cursor getAllReadBooks() {
        return getReadableDatabase().query("books_read", null, null, null, null, null, "_id DESC");
    }

    public Cursor getAllToReadBooks() {
        return getReadableDatabase().query("books_to_read", null, null, null, null, null, "_id DESC");
    }

    // -------------------- UPDATE METHODS --------------------

    public boolean updateOwnedBook(int id, String title, String author, String genre) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("title", title);
        values.put("author", author);
        values.put("genre", genre);
        int result = db.update("books_owned", values, "_id = ?", new String[]{String.valueOf(id)});
        return result > 0;
    }

    public boolean updateReadBook(int id, String title, String author, String dateCompleted) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("title", title);
        values.put("author", author);
        values.put("date_completed", dateCompleted);
        int result = db.update("books_read", values, "_id = ?", new String[]{String.valueOf(id)});
        return result > 0;
    }

    public boolean updateToReadBook(int id, String title, String author, String genre) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("title", title);
        values.put("author", author);
        values.put("genre", genre);
        int result = db.update("books_to_read", values, "_id = ?", new String[]{String.valueOf(id)});
        return result > 0;
    }

    // -------------------- GENERIC UPDATE METHOD (Optional) --------------------

    public boolean updateBook(int id, String title, String author, String extraInfo) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("title", title);
        values.put("author", author);

        // Try each table based on format of extraInfo
        if (extraInfo.matches("\\d{4}-\\d{2}-\\d{2}") || extraInfo.contains("202")) {
            values.put("date_completed", extraInfo);
            return db.update("books_read", values, "_id = ?", new String[]{String.valueOf(id)}) > 0;
        } else {
            values.put("genre", extraInfo);
            boolean updated = db.update("books_to_read", values, "_id = ?", new String[]{String.valueOf(id)}) > 0;
            if (!updated) {
                updated = db.update("books_owned", values, "_id = ?", new String[]{String.valueOf(id)}) > 0;
            }
            return updated;
        }
    }
}

