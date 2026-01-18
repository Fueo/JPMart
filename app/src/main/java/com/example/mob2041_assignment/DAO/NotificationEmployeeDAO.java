package com.example.mob2041_assignment.DAO;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.mob2041_assignment.database.DBHelper;
import com.example.mob2041_assignment.model.NotificationEmployee;

import java.util.ArrayList;

public class NotificationEmployeeDAO {
    private SQLiteDatabase db;

    public NotificationEmployeeDAO(Context context) {
        DBHelper dbHelper = new DBHelper(context);
        db = dbHelper.getWritableDatabase();
    }

    // Thêm 1 bản ghi NotificationEmployee
    public boolean insert(int notificationId, String employeeId, int seen) {
        ContentValues values = new ContentValues();
        values.put("NotificationId", notificationId);
        values.put("EmployeeId", employeeId);
        values.put("Seen", seen);

        long result = db.insert("NotificationEmployee", null, values);
        return result != -1;
    }

    // Cập nhật trạng thái Seen
    public boolean updateSeen(int notificationId, String employeeId, int seen) {
        ContentValues values = new ContentValues();
        values.put("Seen", seen);

        int result = db.update(
                "NotificationEmployee",
                values,
                "NotificationId = ? AND EmployeeId = ?",
                new String[]{String.valueOf(notificationId), employeeId}
        );
        return result > 0;
    }

    // Xóa 1 bản ghi
    public boolean delete(int notificationId, String employeeId) {
        int result = db.delete(
                "NotificationEmployee",
                "NotificationId = ? AND EmployeeId = ?",
                new String[]{String.valueOf(notificationId), employeeId}
        );

        // 2. Kiểm tra còn ai nhận thông báo này không
        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM NotificationEmployee WHERE NotificationId = ?",
                new String[]{String.valueOf(notificationId)}
        );
        if (cursor.moveToFirst()) {
            int count = cursor.getInt(0);
            if (count == 0) {
                // Không còn ai nhận => xóa luôn thông báo
                db.delete("Notification", "NotificationId = ?", new String[]{String.valueOf(notificationId)});
            }
        }

        cursor.close();
        return result > 0;
    }

    // Lấy tất cả bản ghi
    public ArrayList<NotificationEmployee> getAll() {
        ArrayList<NotificationEmployee> list = new ArrayList<>();
        Cursor cursor = db.rawQuery("SELECT * FROM NotificationEmployee", null);
        if (cursor.moveToFirst()) {
            do {
                int notificationId = cursor.getInt(cursor.getColumnIndexOrThrow("NotificationId"));
                String employeeId = cursor.getString(cursor.getColumnIndexOrThrow("EmployeeId"));
                int seen = cursor.getInt(cursor.getColumnIndexOrThrow("Seen"));

                list.add(new NotificationEmployee(notificationId, employeeId, seen));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    // Lấy theo NotificationId
    public ArrayList<NotificationEmployee> getByNotificationId(int notificationId) {
        ArrayList<NotificationEmployee> list = new ArrayList<>();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM NotificationEmployee WHERE NotificationId = ?",
                new String[]{String.valueOf(notificationId)}
        );
        if (cursor.moveToFirst()) {
            do {
                String employeeId = cursor.getString(cursor.getColumnIndexOrThrow("EmployeeId"));
                int seen = cursor.getInt(cursor.getColumnIndexOrThrow("Seen"));

                list.add(new NotificationEmployee(notificationId, employeeId, seen));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    // Lấy theo EmployeeId
    public ArrayList<NotificationEmployee> getByEmployeeId(String employeeId) {
        ArrayList<NotificationEmployee> list = new ArrayList<>();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM NotificationEmployee WHERE EmployeeId = ?",
                new String[]{employeeId}
        );
        if (cursor.moveToFirst()) {
            do {
                int notificationId = cursor.getInt(cursor.getColumnIndexOrThrow("NotificationId"));
                int seen = cursor.getInt(cursor.getColumnIndexOrThrow("Seen"));

                list.add(new NotificationEmployee(notificationId, employeeId, seen));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public boolean clearNoti(String employeeId) {
        int result = db.delete(
                "NotificationEmployee",
                "EmployeeId = ?",
                new String[]{employeeId}
        );
        return result > 0; // true nếu có ít nhất 1 dòng bị xóa
    }
}
