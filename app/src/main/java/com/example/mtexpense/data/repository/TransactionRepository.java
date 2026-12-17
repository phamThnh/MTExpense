package com.example.mtexpense.data.repository;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.mtexpense.data.local.DatabaseHelper;
import com.example.mtexpense.data.model.Category;
import com.example.mtexpense.data.model.Transaction;
import com.example.mtexpense.data.model.TransactionWithCategory;
import com.example.mtexpense.utils.DateUtils;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TransactionRepository {
    private final DatabaseHelper dbHelper;

    public TransactionRepository(Context context) {
        this.dbHelper = DatabaseHelper.getInstance(context);
    }
    //Thêm khoản thu/chi mới (chuyển LocalDate sang chuỗi bằng
    // DateUtils.formatDateForDb(), trả về ID dòng vừa thêm hoặc -1).
    public long insertTransaction(Transaction transaction) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("userId", transaction.getUserId());
        values.put("categoryId", transaction.getCategoryId());
        values.put("amount", transaction.getAmount());
        values.put("note", transaction.getNote());

        LocalDate date = (transaction.getTransactionDate() != null)
                ? transaction.getTransactionDate()
                : LocalDate.now();
        values.put("transactionDate", DateUtils.formatDateForDb(date));

        return db.insert("transactions",null,values);
    }

    //Cập nhật khoản thu/chi theo transactionId
    // (trả về số dòng bị ảnh hưởng).
    public int updateTransaction(Transaction transaction) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("amount",transaction.getAmount());
        values.put("note", transaction.getNote());
        LocalDate date = (transaction.getTransactionDate() != null)
                ? transaction.getTransactionDate()
                : LocalDate.now();
        values.put("transactionDate", DateUtils.formatDateForDb(date));
        values.put("categoryId", transaction.getCategoryId());

        String where = "transactionId = ?";
        String[] whereArg = {String.valueOf(transaction.getTransactionId())};

        return db.update("transactions",values,where,whereArg);
    }

    //Xóa khoản thu/chi (trả về số dòng đã xóa).
    public int deleteTransaction(int transactionId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        String where = "transactionId = ?";
        String[] whereArg = {String.valueOf(transactionId)};
        return db.delete("transactions",where,whereArg);
    }

    //Lấy toàn bộ giao dịch của người dùng (JOIN với bảng categories
    // và chuyển chuỗi ngày từ DB về LocalDate).
    ///Để hiển thị ra màn hình
    public List<TransactionWithCategory> getTransactionsByUser(int userId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        List<TransactionWithCategory> transactions = new ArrayList<>();
        String sql = """
            SELECT t.transactionId,
                   t.userId,
                   t.categoryId,
                   c.name AS categoryName,
                   c.type AS categoryType,
                   t.amount,
                   t.note,
                   t.transactionDate
            FROM transactions t
            INNER JOIN categories c ON t.categoryId = c.categoryId
            WHERE t.userId = ?
            ORDER BY t.transactionDate DESC, t.transactionId DESC
            """;
        String[] arg = {String.valueOf(userId)};
        try (Cursor cursor = db.rawQuery(sql,arg)) {
            while (cursor.moveToNext()) {
                transactions.add(mapCursorToTransactionWithCatagory(cursor));
            }
        }
        return transactions;

    }

    private TransactionWithCategory mapCursorToTransactionWithCatagory(Cursor cursor) {
        int transactionId = cursor.getInt(cursor.getColumnIndexOrThrow("transactionId"));
        int userId = cursor.getInt(cursor.getColumnIndexOrThrow("userId"));
        int categoryId = cursor.getInt(cursor.getColumnIndexOrThrow("categoryId"));
        String categoryName = cursor.getString(cursor.getColumnIndexOrThrow("categoryName"));
        String type = cursor.getString(cursor.getColumnIndexOrThrow("categoryType"));
        Category.Type categoryType = Category.Type.valueOf(type);
        double amount = cursor.getDouble(cursor.getColumnIndexOrThrow("amount"));
        String note = cursor.getString(cursor.getColumnIndexOrThrow("note"));

        String dateStr = cursor.getString(cursor.getColumnIndexOrThrow("transactionDate"));
        LocalDate transactionDate = LocalDate.parse(dateStr); // Hoặc DateUtils.parseDateFromDb(dateStr)

        return new TransactionWithCategory(
                transactionId,
                userId,
                categoryId,
                categoryName,
                categoryType,
                amount,
                note,
                transactionDate
        );
    }

    //Lọc giao dịch theo khoảng ngày
    // (dùng cho thống kê tuần/tháng và xuất báo cáo).
    public List<TransactionWithCategory> getTransactionsByDateRange(int userId, LocalDate startDate, LocalDate endDate) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        List<TransactionWithCategory> transactions = new ArrayList<>();
        String sql = """
            SELECT t.transactionId,
                   t.userId,
                   t.categoryId,
                   c.name AS categoryName,
                   c.type AS categoryType,
                   t.amount,
                   t.note,
                   t.transactionDate
            FROM transactions t
            INNER JOIN categories c ON t.categoryId = c.categoryId
            WHERE t.userId = ? AND t.transactionDate BETWEEN ? AND ?
            ORDER BY t.transactionDate DESC, t.transactionId DESC
            """;
        String[] args = {
                String.valueOf(userId),
                DateUtils.formatDateForDb(startDate),
                DateUtils.formatDateForDb(endDate)
        };
        try (Cursor cursor = db.rawQuery(sql, args)) {
            while (cursor.moveToNext()) {
                transactions.add(mapCursorToTransactionWithCatagory(cursor));
            }
        }
        return transactions;
    }

    //Tính tổng thu hoặc tổng chi trong một khoảng thời gian.
    public double getTotalAmountByTypeAndRange(int userId, String type, LocalDate startDate, LocalDate endDate) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = """
            SELECT COALESCE(SUM(t.amount), 0) FROM transactions t
            INNER JOIN categories c ON t.categoryId = c.categoryId
            WHERE t.userId = ?
            AND c.type = ?
            AND t.transactionDate BETWEEN ? AND ?
            """;

        String[] args = {
                String.valueOf(userId),
                type,
                DateUtils.formatDateForDb(startDate),
                DateUtils.formatDateForDb(endDate)
        };
        try (Cursor cursor = db.rawQuery(sql, args)) {
            if (cursor.moveToFirst()) return cursor.getDouble(0);
        }
        return 0.0;
    }
}
