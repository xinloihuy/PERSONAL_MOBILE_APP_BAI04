package com.example.baitap04;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

public class DatabaseHandler extends SQLiteOpenHelper {

    // Khai báo các hằng số CSDL và Cột tại đây
    private static final int DATABASE_VERSION = 1;
    private static final String DATABASE_NAME = "notes.sqlite";

    public static final String TABLE_NOTES = "Notes";
    public static final String KEY_ID = "Id";
    public static final String KEY_NAME_NOTE = "NameNotes"; // Tên cột chính

    // Sử dụng constructor đơn giản
    public DatabaseHandler(@Nullable Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // Truy vấn không trả kết quả
    public void QueryData(String sql) {
        SQLiteDatabase database = getWritableDatabase();
        database.execSQL(sql);
        // Không cần đóng DB ở đây, Helper tự quản lý
    }

    // Truy vấn có trả kết quả Select
    public Cursor GetData(String sql) {
        SQLiteDatabase database = getReadableDatabase();
        return database.rawQuery(sql, null);
    }

    // Thêm phương thức INSERT an toàn bằng ContentValues
    public void addNote(String noteContent) {
        SQLiteDatabase db = this.getWritableDatabase();

        // ContentValues giúp ngăn lỗi SQL và xử lý ký tự đặc biệt
        ContentValues values = new ContentValues();
        values.put(KEY_NAME_NOTE, noteContent);

        db.insert(TABLE_NOTES, null, values);
        db.close();
    }

    public void updateNote(int id, String name) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_NAME_NOTE, name);
        db.update(TABLE_NOTES, values, KEY_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
    }

    // Delete a note
    public void deleteNote(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_NOTES, KEY_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
    }

    @Override
    public void onCreate(SQLiteDatabase sqliteDatabase) {
        // Tạo bảng:
        String createTableSQL = "CREATE TABLE IF NOT EXISTS " + TABLE_NOTES + " (" +
                KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                KEY_NAME_NOTE + " VARCHAR(200))";
        sqliteDatabase.execSQL(createTableSQL);
    }

    @Override
    public void onUpgrade(SQLiteDatabase sqliteDatabase, int oldVersion, int newVersion) {
        onCreate(sqliteDatabase);
    }
}