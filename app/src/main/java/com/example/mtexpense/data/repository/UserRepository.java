package com.example.mtexpense.data.repository;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.mtexpense.data.local.DatabaseHelper;
import com.example.mtexpense.data.model.User;
import com.example.mtexpense.utils.DateUtils;

import java.time.LocalDateTime;

public class UserRepository {
    private final DatabaseHelper dbHelper;

    //lấy singleTon db
    public UserRepository(Context context) {
        this.dbHelper = DatabaseHelper.getInstance(context);
    }

    //hêm người dùng mới vào bảng users dùng DateUtils.formatDateTimeForDb()
    // cho createdAt, trả về long là ID mới hoặc -1 nếu lỗi).
    public long registerUser(User user) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put("username", user.getUsername());
        values.put("email",user.getEmail());
        values.put("passwordHash",user.getPasswordHash());
        values.put("createAt", DateUtils.formatDateTimeForDB(LocalDateTime.now()));

        return db.insert("users",null,values);
    }

    //Kiểm tra thông tin đăng nhập, trả về đối tượng User
    // nếu đúng (hoặc null nếu sai).
    public User loginUser(String email, String passwordHash) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String[] arg = {email, passwordHash};
        String sql = "SELECT * FROM users WHERE email = ? AND passwordHash = ?";
        try (Cursor cursor = db.rawQuery(sql,arg)) {
            if(cursor.moveToFirst()) return mapCursorToUser(cursor);
        }
        return null;
    }
    //hàm hổ trợ chuyển Cursor thành User
    private User mapCursorToUser(Cursor cursor) {
        int userId = cursor.getInt(0);
        String username = cursor.getString(cursor.getColumnIndexOrThrow("username"));
        String email = cursor.getString(cursor.getColumnIndexOrThrow("email"));
        String passwordHash = cursor.getString(cursor.getColumnIndexOrThrow("passwordHash"));
        LocalDateTime createAt = LocalDateTime.parse(cursor.getString(cursor.getColumnIndexOrThrow("createAt")));

        return new User(userId,username,email,passwordHash,createAt);
    }

    //Kiểm tra email đã tồn tại trong DB chưa.
    public boolean isEmailExists(String email) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT * FROM users WHERE email = ?";
        String[] arg = {email};
        try (Cursor cursor = db.rawQuery(sql,arg)) {
            if(cursor.moveToFirst()) return true;
        }
        return false;
    }
}
