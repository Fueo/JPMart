package com.example.mob2041_assignment.DAO;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.example.mob2041_assignment.database.DBHelper;
import com.example.mob2041_assignment.model.Category;
import com.example.mob2041_assignment.model.Product;

import java.util.ArrayList;

public class ProductDAO {
    private SQLiteDatabase db;
    private Context context;

    public ProductDAO(Context context) {
        this.context = context;
        DBHelper dbHelper = new DBHelper(context);
        db = dbHelper.getWritableDatabase();
    }

    // Thêm sản phẩm
    public boolean insertProduct(Product product) {
        ContentValues values = new ContentValues();
        values.put("CategoryId", product.getCategory().getId());
        values.put("ProductName", product.getName());
        values.put("Unit", product.getUnit());
        values.put("Price", product.getPrice());
        values.put("Date", product.getDate());
        values.put("Quantity", product.getQuantity());
        values.put("Image", product.getImage());

        Log.d("INSERT_PRODUCT", "Category ID = " + product.getCategory().getId());
        long rowId = db.insert("Product", null, values);
        Log.d("INSERT_PRODUCT", "rowId = " + rowId);
        if (rowId == -1) {
            Log.e("INSERT_PRODUCT", "Insert failed!");
            return false;
        }

        @SuppressLint
                ("DefaultLocale") String productId = "SP" + String.format("%03d", rowId);

        ContentValues updateValues = new ContentValues();
        updateValues.put("ProductId", productId);
        Log.d("INSERT_PRODUCT", "Generated ProductId = " + productId);
        int update = db.update("Product", updateValues, "Id = ?", new String[]{String.valueOf(rowId)});
        Log.d("INSERT_PRODUCT", "Update result = " + update);

        product.setId(productId);
        return update > 0;
    }

    // Sửa sản phẩm theo ProductId
    public boolean updateProduct(Product product) {
        ContentValues values = new ContentValues();
        values.put("CategoryId", product.getCategory().getId());
        values.put("ProductName", product.getName());
        values.put("Unit", product.getUnit());
        values.put("Price", product.getPrice());
        values.put("Date", product.getDate());
        values.put("Quantity", product.getQuantity());
        values.put("Image", product.getImage());

        int result = db.update("Product", values, "ProductId = ?", new String[]{product.getId()});
        return result > 0;
    }

    // Xoá sản phẩm theo ProductId
    public boolean deleteProduct(String productId) {
        int result = db.delete("Product", "ProductId = ?", new String[]{productId});
        return result > 0;
    }

    // Lấy tất cả sản phẩm
    public ArrayList<Product> getAllProducts() {
        ArrayList<Product> list = new ArrayList<>();
        Cursor cursor = db.rawQuery("SELECT * FROM Product", null);
        if (cursor != null && cursor.moveToFirst()) {
            do {
                String id = cursor.getString(cursor.getColumnIndexOrThrow("ProductId"));
                String name = cursor.getString(cursor.getColumnIndexOrThrow("ProductName"));
                String unit = cursor.getString(cursor.getColumnIndexOrThrow("Unit"));
                String date = cursor.getString(cursor.getColumnIndexOrThrow("Date"));
                double price = cursor.getInt(cursor.getColumnIndexOrThrow("Price"));
                int quantity = cursor.getInt(cursor.getColumnIndexOrThrow("Quantity"));
                int image = cursor.getInt(cursor.getColumnIndexOrThrow("Image"));
                String categoryId = cursor.getString(cursor.getColumnIndexOrThrow("CategoryId"));

                // Giả sử bạn có hàm lấy category theo id
                CategoryDAO categoryDAO = new CategoryDAO(context);
                Category category = categoryDAO.getByCategoryId(categoryId);

                Product product = new Product(id, name, unit, date, image, quantity, price, category);
                list.add(product);
            } while (cursor.moveToNext());
            cursor.close();
        }
        return list;
    }

    // Lấy 1 sản phẩm theo ProductId
    public Product getProductById(String productId) {
        Cursor cursor = db.rawQuery("SELECT * FROM Product WHERE ProductId = ?", new String[]{productId});
        if (cursor != null && cursor.moveToFirst()) {
            String id = cursor.getString(cursor.getColumnIndexOrThrow("ProductId"));
            String name = cursor.getString(cursor.getColumnIndexOrThrow("ProductName"));
            String unit = cursor.getString(cursor.getColumnIndexOrThrow("Unit"));
            String date = cursor.getString(cursor.getColumnIndexOrThrow("Date"));
            double price = cursor.getInt(cursor.getColumnIndexOrThrow("Price"));
            int quantity = cursor.getInt(cursor.getColumnIndexOrThrow("Quantity"));
            int image = cursor.getInt(cursor.getColumnIndexOrThrow("Image"));
            String categoryId = cursor.getString(cursor.getColumnIndexOrThrow("CategoryId"));

            CategoryDAO categoryDAO = new CategoryDAO(context);
            Category category = categoryDAO.getByCategoryId(categoryId);
            cursor.close();

            return new Product(id, name, unit, date, image, quantity, price, category);
        }
        return null;
    }

    // Lấy danh sách sản phẩm theo CategoryId
    public ArrayList<Product> getProductsByCategoryId(String categoryId) {
        ArrayList<Product> list = new ArrayList<>();
        Cursor cursor = db.rawQuery("SELECT * FROM Product WHERE CategoryId = ?", new String[]{categoryId});

        if (cursor != null && cursor.moveToFirst()) {
            do {
                String id = cursor.getString(cursor.getColumnIndexOrThrow("ProductId"));
                String name = cursor.getString(cursor.getColumnIndexOrThrow("ProductName"));
                String unit = cursor.getString(cursor.getColumnIndexOrThrow("Unit"));
                String date = cursor.getString(cursor.getColumnIndexOrThrow("Date"));
                double price = cursor.getInt(cursor.getColumnIndexOrThrow("Price"));
                int quantity = cursor.getInt(cursor.getColumnIndexOrThrow("Quantity"));
                int image = cursor.getInt(cursor.getColumnIndexOrThrow("Image"));

                // Dùng lại category đã biết
                CategoryDAO categoryDAO = new CategoryDAO(context);
                Category category = categoryDAO.getByCategoryId(categoryId);

                Product product = new Product(id, name, unit, date, image, quantity, price, category);
                list.add(product);
            } while (cursor.moveToNext());
            cursor.close();
        }

        return list;
    }

    public boolean updateQuantity(String productId, int newQuantity) {
        ContentValues values = new ContentValues();
        values.put("Quantity", newQuantity);

        int rows = db.update(
                "Product",
                values,
                "ProductId = ?",
                new String[]{productId}
        );

        return rows > 0;
    }
}
