package com.example.mob2041_assignment.DAO;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.mob2041_assignment.database.DBHelper;
import com.example.mob2041_assignment.model.Customer;
import com.example.mob2041_assignment.model.Customer;

import java.util.ArrayList;

public class CustomerDAO {
    private SQLiteDatabase db;

    public CustomerDAO(Context context) {
        DBHelper dbHelper = new DBHelper(context);
        db = dbHelper.getWritableDatabase();
    }

    public boolean insert(Customer cus) {
        ContentValues values = new ContentValues();
        values.put("Name", cus.getName());
        values.put("Address", cus.getAddress());
        values.put("Email", cus.getEmail());
        values.put("Number", cus.getNumber());

        long rowId = db.insert("Customer", null, values);
        if (rowId == -1) return false;

        @SuppressLint
                ("DefaultLocale") String customerId = "KH" + String.format("%03d", rowId);

        ContentValues updateValues = new ContentValues();
        updateValues.put("CustomerId", customerId);
        int update = db.update("Customer", updateValues, "Id = ?", new String[]{String.valueOf(rowId)});

        cus.setId(customerId);
        return update > 0;
    }

    public boolean update(Customer cus) {
        ContentValues values = new ContentValues();
        values.put("Name", cus.getName());
        values.put("Address", cus.getAddress());
        values.put("Email", cus.getEmail());
        values.put("Number", cus.getNumber());


        int result = db.update("Customer", values, "CustomerId = ?", new String[]{cus.getId()});
        return result > 0;
    }

    public boolean delete(String customerId) {
        int result = db.delete("Customer", "CustomerId = ?", new String[]{customerId});
        return result > 0;
    }

    public ArrayList<Customer> getAll() {
        ArrayList<Customer> list = new ArrayList<>();
        Cursor cursor = db.rawQuery("SELECT * FROM Customer", null);
        if (cursor.moveToFirst()) {
            do {
                Customer cus = new Customer();
                cus.setId(cursor.getString(cursor.getColumnIndexOrThrow("CustomerId")));
                cus.setName(cursor.getString(cursor.getColumnIndexOrThrow("Name")));
                cus.setAddress(cursor.getString(cursor.getColumnIndexOrThrow("Address")));
                cus.setEmail(cursor.getString(cursor.getColumnIndexOrThrow("Email")));
                cus.setNumber(cursor.getString(cursor.getColumnIndexOrThrow("Number")));
                list.add(cus);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public Customer getByCustomerId(String customerId) {
        Cursor cursor = db.rawQuery("SELECT * FROM Customer WHERE CustomerId = ?", new String[]{customerId});
        if (cursor.moveToFirst()) {
            Customer cus = new Customer();
            cus.setId(cursor.getString(cursor.getColumnIndexOrThrow("CustomerId")));
            cus.setName(cursor.getString(cursor.getColumnIndexOrThrow("Name")));
            cus.setAddress(cursor.getString(cursor.getColumnIndexOrThrow("Address")));
            cus.setEmail(cursor.getString(cursor.getColumnIndexOrThrow("Email")));
            cus.setNumber(cursor.getString(cursor.getColumnIndexOrThrow("Number")));
            cursor.close();
            return cus;
        }
        cursor.close();
        return null;
    }
}
