package com.example.mob2041_assignment.DAO;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.mob2041_assignment.database.DBHelper;
import com.example.mob2041_assignment.model.Cart;

import java.util.ArrayList;

public class CartDAO {
    private SQLiteDatabase db;

    public CartDAO(Context context) {
        DBHelper dbHelper = new DBHelper(context);
        db = dbHelper.getWritableDatabase();
    }

    // Thêm sản phẩm vào giỏ hàng
    public boolean insertCart(Cart cart) {
        // Kiểm tra sản phẩm đã có trong giỏ chưa
        Cursor cursor = db.rawQuery("SELECT Quantity FROM Cart WHERE ProductId = ?", new String[]{cart.getProductId()});
        if (cursor.moveToFirst()) {
            // Đã có => tăng số lượng lên 1
            int currentQuantity = cursor.getInt(cursor.getColumnIndexOrThrow("Quantity"));
            ContentValues values = new ContentValues();
            values.put("Quantity", currentQuantity + 1);

            int result = db.update("Cart", values, "ProductId = ?", new String[]{cart.getProductId()});
            cursor.close();
            return result > 0;
        } else {
            // Chưa có => insert mới
            ContentValues values = new ContentValues();
            values.put("ProductId", cart.getProductId());
            values.put("Quantity", cart.getQuantity());

            long result = db.insert("Cart", null, values);
            cursor.close();
            return result != -1;
        }
    }

    // Cập nhật số lượng sản phẩm
    public boolean updateCart(Cart cart) {
        ContentValues values = new ContentValues();
        values.put("Quantity", cart.getQuantity());

        int result = db.update("Cart", values, "ProductId = ?", new String[]{cart.getProductId()});
        return result > 0;
    }

    // Xóa sản phẩm khỏi giỏ hàng
    public boolean deleteCart(String productId) {
        int result = db.delete("Cart", "ProductId = ?", new String[]{productId});
        return result > 0;
    }

    // Kiểm tra sản phẩm đã có trong giỏ hàng chưa
    public boolean isProductInCart(String productId) {
        Cursor cursor = db.rawQuery("SELECT * FROM Cart WHERE ProductId = ?", new String[]{productId});
        boolean exists = cursor.moveToFirst();
        cursor.close();
        return exists;
    }

    // Xóa toàn bộ giỏ hàng
    public boolean clearCart() {
        int result = db.delete("Cart", null, null);
        return result > 0;
    }

    public ArrayList<Cart> getAll() {
        ArrayList<Cart> list = new ArrayList<>();
        Cursor cursor = db.rawQuery("SELECT * FROM Cart", null);
        if (cursor.moveToFirst()) {
            do {
                String productId = cursor.getString(cursor.getColumnIndexOrThrow("ProductId"));
                int quantity = cursor.getInt(cursor.getColumnIndexOrThrow("Quantity"));

                list.add(new Cart(productId, quantity));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public Cart getCartByProductId(String productId) {
        Cart cart = null;

        Cursor cursor = db.rawQuery("SELECT * FROM Cart WHERE ProductId = ?", new String[]{productId});
        if (cursor != null && cursor.moveToFirst()) {
            int quantity = cursor.getInt(cursor.getColumnIndexOrThrow("Quantity"));
            cart = new Cart(productId, quantity);
            cursor.close();
        }

        return cart;
    }
}
