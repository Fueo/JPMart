package com.example.mob2041_assignment.DAO;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.mob2041_assignment.database.DBHelper;
import com.example.mob2041_assignment.model.Category;

import java.util.ArrayList;

public class CategoryDAO {
    private SQLiteDatabase db;

    public CategoryDAO(Context context) {
        DBHelper dbHelper = new DBHelper(context);
        db = dbHelper.getWritableDatabase();
    }

    // Thêm category mới
    public boolean insert(Category category) {
        ContentValues values = new ContentValues();
        values.put("CategoryName", category.getName());

        long rowId = db.insert("Category", null, values);
        if (rowId == -1) return false;

        @SuppressLint
                ("DefaultLocale") String categoryId = "DM" + String.format("%03d", rowId);

        ContentValues updateValues = new ContentValues();
        updateValues.put("CategoryId", categoryId);
        int update = db.update("Category", updateValues, "Id = ?", new String[]{String.valueOf(rowId)});

        category.setId(categoryId);
        return update > 0;
    }

    // Cập nhật category theo CategoryId
    public boolean update(Category category) {
        ContentValues values = new ContentValues();
        values.put("CategoryName", category.getName());
        int result = db.update("Category", values, "CategoryId = ?", new String[]{category.getId()});
        return result > 0;
    }

    // Xóa category theo CategoryId
    public boolean delete(String categoryId) {
        int result = db.delete("Category", "CategoryId = ?", new String[]{categoryId});
        return result > 0;
    }

    // Lấy toàn bộ danh sách category
    public ArrayList<Category> getAll() {
        ArrayList<Category> list = new ArrayList<>();
        Cursor cursor = db.rawQuery("SELECT * FROM Category", null);
        if (cursor.moveToFirst()) {
            do {
                Category category = new Category();
                category.setId(cursor.getString(cursor.getColumnIndexOrThrow("CategoryId")));
                category.setName(cursor.getString(cursor.getColumnIndexOrThrow("CategoryName")));
                list.add(category);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    // Lấy category theo CategoryId
    public Category getByCategoryId(String categoryId) {
        Cursor cursor = db.rawQuery("SELECT * FROM Category WHERE CategoryId = ?", new String[]{categoryId});
        if (cursor.moveToFirst()) {
            Category category = new Category();
            category.setId(cursor.getString(cursor.getColumnIndexOrThrow("CategoryId")));
            category.setName(cursor.getString(cursor.getColumnIndexOrThrow("CategoryName")));
            cursor.close();
            return category;
        }
        cursor.close();
        return null;
    }
}
