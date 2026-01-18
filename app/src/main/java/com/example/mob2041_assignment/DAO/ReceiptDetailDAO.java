package com.example.mob2041_assignment.DAO;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.mob2041_assignment.database.DBHelper;
import com.example.mob2041_assignment.model.ReceiptDetail;

import java.util.ArrayList;

public class ReceiptDetailDAO {
    private SQLiteDatabase db;

    public ReceiptDetailDAO(Context context) {
        DBHelper dbHelper = new DBHelper(context);
        db = dbHelper.getWritableDatabase();
    }

    // Thêm chi tiết hóa đơn
    public boolean insertReceiptDetail(ReceiptDetail detail) {
        ContentValues values = new ContentValues();
        values.put("ReceiptId", detail.getReceiptId());
        values.put("ProductId", detail.getProductId());
        values.put("Quantity", detail.getQuantity());
        values.put("Price", detail.getPrice());

        long result = db.insert("ReceiptDetail", null, values);
        return result != -1;
    }

    // Lấy danh sách chi tiết hóa đơn theo ReceiptId
    public ArrayList<ReceiptDetail> getDetailsByReceiptId(String receiptId) {
        ArrayList<ReceiptDetail> list = new ArrayList<>();
        Cursor cursor = db.rawQuery("SELECT * FROM ReceiptDetail WHERE ReceiptId = ?", new String[]{receiptId});
        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("Id"));
                String productId = cursor.getString(cursor.getColumnIndexOrThrow("ProductId"));
                int quantity = cursor.getInt(cursor.getColumnIndexOrThrow("Quantity"));
                double price = cursor.getDouble(cursor.getColumnIndexOrThrow("Price"));

                ReceiptDetail detail = new ReceiptDetail();
                detail.setId(id);
                detail.setReceiptId(receiptId);
                detail.setProductId(productId);
                detail.setQuantity(quantity);
                detail.setPrice(price);

                list.add(detail);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    // Xóa chi tiết hóa đơn theo ID dòng
    public boolean deleteDetailById(int id) {
        int result = db.delete("ReceiptDetail", "Id = ?", new String[]{String.valueOf(id)});
        return result > 0;
    }

    // Xóa tất cả chi tiết theo ReceiptId
    public boolean deleteDetailsByReceiptId(String receiptId) {
        int result = db.delete("ReceiptDetail", "ReceiptId = ?", new String[]{receiptId});
        return result > 0;
    }

    public int getTotalSoldByProductId(String productId) {
        int totalSold = 0;
        String sql = "SELECT SUM(Quantity) AS total_sold " +
                "FROM ReceiptDetail " +
                "WHERE ProductId = ?";

        Cursor cursor = db.rawQuery(sql, new String[]{productId});
        if (cursor.moveToFirst()) {
            if (!cursor.isNull(cursor.getColumnIndexOrThrow("total_sold"))) {
                totalSold = cursor.getInt(cursor.getColumnIndexOrThrow("total_sold"));
            }
        }
        cursor.close();
        return totalSold;
    }

    public ArrayList<String> getTopProducts(String startDate, String endDate, int limit) {
        ArrayList<String> topProducts = new ArrayList<>();

        String sql = "SELECT rd.ProductId, SUM(rd.Quantity) AS total_sold " +
                "FROM ReceiptDetail rd " +
                "JOIN Receipt r ON rd.ReceiptId = r.ReceiptId " +
                "WHERE r.CreateAt >= ? AND r.CreateAt <= ?" +
                "GROUP BY rd.ProductId " +
                "ORDER BY total_sold DESC " +
                "LIMIT ?";

        Cursor cursor = db.rawQuery(sql, new String[]{startDate, endDate, String.valueOf(limit)});
        if (cursor.moveToFirst()) {
            do {
                String productId = cursor.getString(cursor.getColumnIndexOrThrow("ProductId"));
                topProducts.add(productId);
            } while (cursor.moveToNext());
        }
        cursor.close();

        return topProducts;
    }
}