package com.example.mob2041_assignment.DAO;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.database.Cursor;
import android.util.Log;

import com.example.mob2041_assignment.database.DBHelper;
import com.example.mob2041_assignment.model.Notification;

import java.util.ArrayList;

public class NotificationDAO {
    private SQLiteDatabase db;
    private Context context;

    public NotificationDAO(Context context) {
        this.context = context;
        DBHelper dbHelper = new DBHelper(context);
        db = dbHelper.getWritableDatabase();
    }

    // Thêm thông báo và gán cho nhiều nhân viên
    public boolean insertNotification(int type, String entityKey, String createAt, ArrayList<String> employeeIds) {
        db.beginTransaction();
        try {
            // B1: Thêm vào bảng Notification
            ContentValues notiValues = new ContentValues();
            notiValues.put("Type", type);
            notiValues.put("EntityKey", entityKey);
            notiValues.put("CreateAt", createAt);

            long notiId = db.insert("Notification", null, notiValues);
            if (notiId == -1) {
                return false;
            }

            // B2: Gán thông báo cho từng nhân viên trong bảng NotificationEmployee
            for (String empId : employeeIds) {
                ContentValues neValues = new ContentValues();
                neValues.put("NotificationId", notiId);
                neValues.put("EmployeeId", empId);
                neValues.put("Seen", 0); // mặc định chưa xem

                long result = db.insert("NotificationEmployee", null, neValues);
                if (result == -1) {
                    return false;
                }
            }

            db.setTransactionSuccessful();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            db.endTransaction();
        }
    }

    // Cập nhật trạng thái Seen của 1 nhân viên cho 1 thông báo
    public boolean updateSeen(int notificationId, String employeeId, int seen) {
        ContentValues values = new ContentValues();
        values.put("Seen", seen);

        int result = db.update(
                "NotificationEmployee",
                values,
                "NotificationId = ? AND EmployeeId = ?",
                new String[]{String.valueOf(notificationId), String.valueOf(employeeId)}
        );
        return result > 0;
    }

    // Xóa 1 thông báo (tự động xóa ở NotificationEmployee nhờ ON DELETE CASCADE)
    public boolean deleteNotification(int notificationId) {
        int result = db.delete("Notification", "NotificationId = ?", new String[]{String.valueOf(notificationId)});
        return result > 0;
    }

    // Lấy tất cả thông báo (không liên quan employee)
    public ArrayList<Notification> getAll() {
        ArrayList<Notification> list = new ArrayList<>();
        Cursor cursor = db.rawQuery("SELECT * FROM Notification ORDER BY CreateAt DESC", null);
        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("NotificationId"));
                int type = cursor.getInt(cursor.getColumnIndexOrThrow("Type"));
                String entityKey = cursor.getString(cursor.getColumnIndexOrThrow("EntityKey"));
                String createAt = cursor.getString(cursor.getColumnIndexOrThrow("CreateAt"));

                list.add(new Notification(id, type, entityKey, createAt));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    // Lấy thông báo của một nhân viên, có trạng thái Seen từ NotificationEmployee
    public ArrayList<Notification> getByEmployeeId(String employeeId) {
        ArrayList<Notification> list = new ArrayList<>();

        String sql = "SELECT n.NotificationId, n.Type, n.EntityKey, n.CreateAt, ne.Seen " +
                "FROM Notification n " +
                "JOIN NotificationEmployee ne ON n.NotificationId = ne.NotificationId " +
                "WHERE ne.EmployeeId = ? " +
                "ORDER BY n.CreateAt DESC";

        Cursor cursor = db.rawQuery(sql, new String[]{employeeId});
        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("NotificationId"));
                int type = cursor.getInt(cursor.getColumnIndexOrThrow("Type"));
                String entityKey = cursor.getString(cursor.getColumnIndexOrThrow("EntityKey"));
                String createAt = cursor.getString(cursor.getColumnIndexOrThrow("CreateAt"));
                int seen = cursor.getInt(cursor.getColumnIndexOrThrow("Seen")); // lấy từ bảng NotificationEmployee

                Notification noti = new Notification(id, type, entityKey, createAt);
                noti.setSeen(seen);

                list.add(noti);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }


}
