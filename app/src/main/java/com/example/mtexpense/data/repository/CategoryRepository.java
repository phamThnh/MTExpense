package com.example.mtexpense.data.repository;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.mtexpense.data.local.DatabaseHelper;
import com.example.mtexpense.data.model.Category;

import java.util.ArrayList;
import java.util.List;

public class CategoryRepository {
    private final DatabaseHelper dbHelper;

    public CategoryRepository(Context context) {
        this.dbHelper = DatabaseHelper.getInstance(context);
    }

    //Lấy toàn bộ danh mục.
    public List<Category> getAllCategories() {
        List<Category> categories = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT * FROM catagories";
        try (Cursor cursor = db.rawQuery(sql,null)) {
            while (cursor.moveToNext()) {
                //lấy dữ liệu
                int catagoryId = cursor.getInt(0);
                String name = cursor.getString(1);
                String typeStr = cursor.getString(2);
                Category.Type type = Category.Type.valueOf(typeStr);
                String iconName = cursor.getString(3);

                categories.add( new Category(catagoryId,name,type,iconName));
            }
        }
        return categories;
    }
    //Lấy danh mục theo loại INCOME hoặc EXPENSE
    public List<Category> getCategoriesByType(String typeC) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT * FROM catagories WHERE type = ?";
        String[] arg = {typeC};
        List<Category> categories = new ArrayList<>();
        try (Cursor cursor = db.rawQuery(sql,arg)) {
            while (cursor.moveToNext()) {
                //lấy dữ liệu
                int catagoryId = cursor.getInt(0);
                String name = cursor.getString(1);
                String typeStr = cursor.getString(2);
                Category.Type type = Category.Type.valueOf(typeStr);
                String iconName = cursor.getString(3);

                categories.add( new Category(catagoryId,name,type,iconName));
            }
        }
        return categories;
    }
}
