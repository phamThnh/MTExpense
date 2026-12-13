package com.example.mtexpense.data.repository;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.mtexpense.data.local.DatabaseHelper;
import com.example.mtexpense.data.model.Budget;

public class BudgetRepository {
    private final DatabaseHelper dbHelper;

    public BudgetRepository(Context context) {
        this.dbHelper = DatabaseHelper.getInstance(context);
    }

    //Thiết lập hoặc cập nhật hạn mức cho một tháng cụ thể
    // (trả về true nếu thành công).
    public boolean setOrUpdateBudget(Budget budget) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("userId",String.valueOf(budget.getUserId()));
        values.put("monthYear",budget.getMonthYear());
        values.put("limitAmount",budget.getLimitAmount());

        return db.insertWithOnConflict(
                "budgets",
                null,
                values,
                SQLiteDatabase.CONFLICT_REPLACE) > 0;
    }
    //Lấy hạn mức ngân sách của người dùng theo tháng
    // (trả về null nếu chưa thiết lập).
    public Budget getBudgetByMonth(int userId, String monthYear) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = """
                SELECT * FROM budgets 
                WHERE userId = ?
                AND monthYear = ?
                """;
        String[] arg = {String.valueOf(userId),monthYear};
        try (Cursor cursor = db.rawQuery(sql,arg)) {
            if(cursor.moveToFirst()) {
                int budgetId = cursor.getInt(0);
                double limitAmount = cursor.getDouble(3);
                return new Budget(budgetId,userId,monthYear,limitAmount);
            }
        }
        return null;
    }
}
