package com.example.mob2041_assignment.DAO;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.mob2041_assignment.database.DBHelper;
import com.example.mob2041_assignment.model.Employee;

import java.util.ArrayList;
import java.util.List;

public class EmployeeDAO {
    private SQLiteDatabase db;

    public EmployeeDAO(Context context) {
        DBHelper dbHelper = new DBHelper(context);
        db = dbHelper.getWritableDatabase();
    }

    // Thêm nhân viên
    public boolean insert(Employee emp) {
        ContentValues values = new ContentValues();
        values.put("Username", emp.getUsername());
        values.put("Name", emp.getName());
        values.put("Password", emp.getPassword());
        values.put("Role", emp.getRole());
        values.put("Salary", emp.getSalary());
        values.put("Avatar", emp.getAvatar());
        values.put("CreateAt", emp.getCreateAt());
        values.put("Address", emp.getAddress());
        values.put("Email", emp.getEmail());
        values.put("Phone", emp.getPhone());

        long rowId = db.insert("Employee", null, values);
        if (rowId == -1) return false;

        @SuppressLint
                ("DefaultLocale") String accountId = "NV" + String.format("%03d", rowId);

        ContentValues updateValues = new ContentValues();
        updateValues.put("AccountId", accountId);
        int update = db.update("Employee", updateValues, "Id = ?", new String[]{String.valueOf(rowId)});

        emp.setEmployeeId(accountId);
        return update > 0;
    }

    public boolean update(Employee emp) {
        ContentValues values = new ContentValues();
        values.put("Username", emp.getUsername());
        values.put("Name", emp.getName());
        values.put("Password", emp.getPassword());
        values.put("Role", emp.getRole());
        values.put("Salary", emp.getSalary());
        values.put("Avatar", emp.getAvatar());
        values.put("CreateAt", emp.getCreateAt());
        values.put("Address", emp.getAddress());
        values.put("Email", emp.getEmail());
        values.put("Phone", emp.getPhone());


        int result = db.update("Employee", values, "AccountId = ?", new String[]{emp.getEmployeeId()});
        return result > 0;
    }

    public boolean delete(String accountId) {
        int result = db.delete("Employee", "AccountId = ?", new String[]{accountId});
        return result > 0;
    }

    public ArrayList<Employee> getAll() {
        ArrayList<Employee> list = new ArrayList<>();
        Cursor cursor = db.rawQuery("SELECT * FROM Employee", null);
        if (cursor.moveToFirst()) {
            do {
                Employee emp = new Employee();
                emp.setEmployeeId(cursor.getString(cursor.getColumnIndexOrThrow("AccountId")));
                emp.setUsername(cursor.getString(cursor.getColumnIndexOrThrow("Username")));
                emp.setName(cursor.getString(cursor.getColumnIndexOrThrow("Name")));
                emp.setPassword(cursor.getString(cursor.getColumnIndexOrThrow("Password")));
                emp.setRole(cursor.getInt(cursor.getColumnIndexOrThrow("Role")));
                emp.setSalary(cursor.getDouble(cursor.getColumnIndexOrThrow("Salary")));
                emp.setAvatar(cursor.getInt(cursor.getColumnIndexOrThrow("Avatar")));
                emp.setCreateAt(cursor.getString(cursor.getColumnIndexOrThrow("CreateAt")));
                emp.setAddress(cursor.getString(cursor.getColumnIndexOrThrow("Address")));
                emp.setEmail(cursor.getString(cursor.getColumnIndexOrThrow("Email")));
                emp.setPhone(cursor.getString(cursor.getColumnIndexOrThrow("Phone")));
                list.add(emp);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public Employee getByAccountId(String accountId) {
        Cursor cursor = db.rawQuery("SELECT * FROM Employee WHERE AccountId = ?", new String[]{accountId});
        if (cursor.moveToFirst()) {
            Employee emp = new Employee();
            emp.setEmployeeId(cursor.getString(cursor.getColumnIndexOrThrow("AccountId")));
            emp.setUsername(cursor.getString(cursor.getColumnIndexOrThrow("Username")));
            emp.setName(cursor.getString(cursor.getColumnIndexOrThrow("Name")));
            emp.setPassword(cursor.getString(cursor.getColumnIndexOrThrow("Password")));
            emp.setRole(cursor.getInt(cursor.getColumnIndexOrThrow("Role")));
            emp.setSalary(cursor.getDouble(cursor.getColumnIndexOrThrow("Salary")));
            emp.setAvatar(cursor.getInt(cursor.getColumnIndexOrThrow("Avatar")));
            emp.setCreateAt(cursor.getString(cursor.getColumnIndexOrThrow("CreateAt")));
            emp.setAddress(cursor.getString(cursor.getColumnIndexOrThrow("Address")));
            emp.setEmail(cursor.getString(cursor.getColumnIndexOrThrow("Email")));
            emp.setPhone(cursor.getString(cursor.getColumnIndexOrThrow("Phone")));
            cursor.close();
            return emp;
        }
        cursor.close();
        return null;
    }

    public Employee getByUsername(String username) {
        Cursor cursor = db.rawQuery("SELECT * FROM Employee WHERE Username = ?", new String[]{username});
        if (cursor.moveToFirst()) {
            Employee emp = new Employee();
            emp.setEmployeeId(cursor.getString(cursor.getColumnIndexOrThrow("AccountId")));
            emp.setUsername(cursor.getString(cursor.getColumnIndexOrThrow("Username")));
            emp.setName(cursor.getString(cursor.getColumnIndexOrThrow("Name")));
            emp.setPassword(cursor.getString(cursor.getColumnIndexOrThrow("Password")));
            emp.setRole(cursor.getInt(cursor.getColumnIndexOrThrow("Role")));
            emp.setSalary(cursor.getDouble(cursor.getColumnIndexOrThrow("Salary")));
            emp.setAvatar(cursor.getInt(cursor.getColumnIndexOrThrow("Avatar")));
            emp.setCreateAt(cursor.getString(cursor.getColumnIndexOrThrow("CreateAt")));
            emp.setAddress(cursor.getString(cursor.getColumnIndexOrThrow("Address")));
            emp.setEmail(cursor.getString(cursor.getColumnIndexOrThrow("Email")));
            emp.setPhone(cursor.getString(cursor.getColumnIndexOrThrow("Phone")));
            cursor.close();
            return emp;
        }
        cursor.close();
        return null;
    }

    // Cập nhật tên nhân viên
    public boolean updateName(String accountId, String name) {
        ContentValues values = new ContentValues();
        values.put("Name", name);
        int result = db.update("Employee", values, "AccountId = ?", new String[]{accountId});
        return result > 0;
    }

    // Cập nhật mật khẩu
    public boolean updatePassword(String accountId, String password) {
        ContentValues values = new ContentValues();
        values.put("Password", password);
        int result = db.update("Employee", values, "AccountId = ?", new String[]{accountId});
        return result > 0;
    }

    // Cập nhật vai trò
    public boolean updateRole(String accountId, int role) {
        ContentValues values = new ContentValues();
        values.put("Role", role);
        int result = db.update("Employee", values, "AccountId = ?", new String[]{accountId});
        return result > 0;
    }

    // Cập nhật lương
    public boolean updateSalary(String accountId, double salary) {
        ContentValues values = new ContentValues();
        values.put("Salary", salary);
        int result = db.update("Employee", values, "AccountId = ?", new String[]{accountId});
        return result > 0;
    }

    // Cập nhật địa chỉ
    public boolean updateAddress(String accountId, String address) {
        ContentValues values = new ContentValues();
        values.put("Address", address);
        int result = db.update("Employee", values, "AccountId = ?", new String[]{accountId});
        return result > 0;
    }

    // Cập nhật email
    public boolean updateEmail(String accountId, String email) {
        ContentValues values = new ContentValues();
        values.put("Email", email);
        int result = db.update("Employee", values, "AccountId = ?", new String[]{accountId});
        return result > 0;
    }

    // Cập nhật số điện thoại
    public boolean updatePhone(String accountId, String phone) {
        ContentValues values = new ContentValues();
        values.put("Phone", phone);
        int result = db.update("Employee", values, "AccountId = ?", new String[]{accountId});
        return result > 0;
    }


}
