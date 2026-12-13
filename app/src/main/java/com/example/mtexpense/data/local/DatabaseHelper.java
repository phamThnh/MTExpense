package com.example.mtexpense.data.local;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "mtexpense.db";
    private static final int DATABASE_VERSION = 1;

    ///áp dụng singleton
    private static volatile DatabaseHelper instance;

    public DatabaseHelper(Context context) {
        super(context,DATABASE_NAME,null, DATABASE_VERSION);
    }

    public static DatabaseHelper getInstance(Context context) {
        if(instance == null) {
            synchronized (DatabaseHelper.class) {
                instance = new DatabaseHelper(context.getApplicationContext());
            }
        }
        return instance;
    }

    //bật kiểm tra khóa ngoại trong SQLite
    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    ///tạo các table
    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_TABLE_users = """
                CREATE TABLE users (
                    userId INTEGER PRIMARY KEY AUTOINCREMENT,
                    username TEXT NOT NULL,
                    email TEXT NOT NULL UNIQUE,
                    passwordHash TEXT NOT NULL,
                    createdAt TEXT NOT NULL
                );
                """;

        String CREATE_TABLE_catogories = """
                CREATE TABLE categories (
                    categoryId INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL,
                    type TEXT NOT NULL,
                    iconName TEXT NOT NULL
                );
                """;

        String CREATE_TABLE_transactions = """
            CREATE TABLE transactions (
                transactionId INTEGER PRIMARY KEY AUTOINCREMENT,
                userId INTEGER NOT NULL,
                categoryId INTEGER NOT NULL,
                amount REAL NOT NULL,
                note TEXT,
                transactionDate TEXT NOT NULL,
                FOREIGN KEY (userId) REFERENCES users(userId) ON DELETE CASCADE,
                FOREIGN KEY (categoryId) REFERENCES categories(categoryId)
            );
            """;

        String CREATE_TABLE_budgets = """
            CREATE TABLE budgets (
                budgetId INTEGER PRIMARY KEY AUTOINCREMENT,
                userId INTEGER NOT NULL,
                monthYear TEXT NOT NULL,
                limitAmount REAL NOT NULL,
                FOREIGN KEY (userId) REFERENCES users(userId) ON DELETE CASCADE,
                UNIQUE(userId, monthYear)
            );
            """;
        db.execSQL(CREATE_TABLE_users);
        db.execSQL(CREATE_TABLE_catogories);
        db.execSQL(CREATE_TABLE_transactions);
        db.execSQL(CREATE_TABLE_budgets);

        seedDefaultCategories(db);
        }

    private void seedDefaultCategories(SQLiteDatabase db) {
        String[][] defaultCategories = {
                {"Ăn uống", "EXPENSE", "ic_food"},
                {"Di chuyển", "EXPENSE", "ic_transport"},
                {"Mua sắm", "EXPENSE", "ic_shopping"},
                {"Tiền lương", "INCOME", "ic_salary"},
                {"Thưởng", "INCOME", "ic_bonus"}
        };

        for (String[] item : defaultCategories) {
            android.content.ContentValues values = new android.content.ContentValues();
            values.put("name", item[0]);
            values.put("type", item[1]);
            values.put("iconName", item[2]);
            db.insert("categories", null, values);
        }
    }


    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS transactions");
        db.execSQL("DROP TABLE IF EXISTS budgets");

        // 2. Xóa bảng cha sau
        db.execSQL("DROP TABLE IF EXISTS categories");
        db.execSQL("DROP TABLE IF EXISTS users");

        // 3. Tạo lại toàn bộ database và nạp lại dữ liệu mẫu
        onCreate(db);
    }
}
