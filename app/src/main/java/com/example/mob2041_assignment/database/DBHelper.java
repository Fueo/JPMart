package com.example.mob2041_assignment.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

public class DBHelper extends SQLiteOpenHelper {
    public DBHelper(@Nullable Context context) {
        super(context, "JPMartDatabase", null, 1);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE Employee (" +
                "Id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "AccountId TEXT UNIQUE," +
                "Username TEXT NOT NULL UNIQUE," +
                "Name TEXT," +
                "Password TEXT NOT NULL," +
                "Role INTEGER NOT NULL," +
                "Salary REAL NOT NULL," +
                "Avatar INTEGER," +
                "Phone TEXT," +
                "Email TEXT," +
                "CreateAt TEXT NOT NULL," +
                "Address TEXT)");

        db.execSQL("INSERT INTO Employee (Id, AccountId, Username, Name, Password, Avatar, Role, Salary, CreateAt) values (" +
                "1,'NV001','admin','Admin','admin123',-1, 1, 15000000, '8/7/2025')");

        db.execSQL("CREATE TABLE Customer (" +
                "Id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "CustomerId TEXT UNIQUE," +
                "Name TEXT NOT NULL," +
                "Email TEXT," +
                "Number TEXT NOT NULL," +
                "Address TEXT NOT NULL)");

        db.execSQL("CREATE TABLE Category (" +

                "Id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "CategoryId TEXT UNIQUE," +
                "CategoryName TEXT NOT NULL)");

        db.execSQL("CREATE TABLE Product (" +
                "Id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "ProductId TEXT UNIQUE," +
                "CategoryId TEXT NOT NULL," +
                "ProductName TEXT NOT NULL," +
                "Unit TEXT NOT NULL," +
                "Price REAL NOT NULL," +
                "Date TEXT NOT NULL," +
                "Quantity INTEGER NOT NULL," +
                "Image INTEGER," +
                "FOREIGN KEY (CategoryId) REFERENCES Category(CategoryId) ON DELETE CASCADE)");

        db.execSQL("CREATE TABLE Receipt (" +
                "Id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "ReceiptId TEXT UNIQUE," +
                "EmployeeId TEXT," +
                "CustomerId TEXT," +
                "CreateAt TEXT NOT NULL," +
                "Sum REAL," +
                "FOREIGN KEY (EmployeeId) REFERENCES Employee(AccountId) ON DELETE RESTRICT," +
                "FOREIGN KEY (CustomerId) REFERENCES Customer(CustomerId) ON DELETE RESTRICT)");

        db.execSQL("CREATE TABLE ReceiptDetail (" +
                "Id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "ReceiptId TEXT," +
                "ProductId TEXT," +
                "Quantity INTEGER NOT NULL," +
                "Price REAL NOT NULL," +
                "FOREIGN KEY (ReceiptId) REFERENCES Receipt(ReceiptId) ON DELETE CASCADE," +
                "FOREIGN KEY (ProductId) REFERENCES Product(ProductId) ON DELETE RESTRICT)");

        // Bảng Notification
        db.execSQL("CREATE TABLE Notification (" +
                "NotificationId INTEGER PRIMARY KEY AUTOINCREMENT," +
                "Type INTEGER NOT NULL," +
                "EntityKey TEXT NOT NULL," +
                "CreateAt TEXT NOT NULL)");

        db.execSQL("CREATE TABLE NotificationEmployee (" +
                "NotificationId INTEGER NOT NULL," +
                "EmployeeId TEXT NOT NULL," +
                "Seen INTEGER NOT NULL," +
                "PRIMARY KEY (NotificationId, EmployeeId)," +
                "FOREIGN KEY (NotificationId) REFERENCES Notification(NotificationId) ON DELETE CASCADE," +
                "FOREIGN KEY (EmployeeId) REFERENCES Employee(AccountId) ON DELETE CASCADE" +
                ")");

        // Bảng Cart
        db.execSQL("CREATE TABLE Cart (" +
                "ProductId TEXT PRIMARY KEY," +
                "Quantity INTEGER NOT NULL," +
                "FOREIGN KEY (ProductId) REFERENCES Product(ProductId) ON DELETE CASCADE)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (newVersion != oldVersion) {
            db.execSQL("DROP TABLE IF EXISTS Cart");
            db.execSQL("DROP TABLE IF EXISTS ReceiptDetail");
            db.execSQL("DROP TABLE IF EXISTS Receipt");
            db.execSQL("DROP TABLE IF EXISTS Product");
            db.execSQL("DROP TABLE IF EXISTS Category");
            db.execSQL("DROP TABLE IF EXISTS Customer");
            db.execSQL("DROP TABLE IF EXISTS Employee");
            db.execSQL("DROP TABLE IF EXISTS Notification");

            onCreate(db);
        }
    }
}
