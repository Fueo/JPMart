package com.example.mob2041_assignment.DAO;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.mob2041_assignment.database.DBHelper;
import com.example.mob2041_assignment.model.Customer;
import com.example.mob2041_assignment.model.Employee;
import com.example.mob2041_assignment.model.Receipt;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class ReceiptDAO {
    private SQLiteDatabase db;
    CustomerDAO customerDAO;
    EmployeeDAO employeeDAO;

    public ReceiptDAO(Context context) {
        DBHelper dbHelper = new DBHelper(context);
        db = dbHelper.getWritableDatabase();
        customerDAO = new CustomerDAO(context);
        employeeDAO = new EmployeeDAO(context);
    }

    public boolean insertReceipt(Receipt receipt) {
        ContentValues values = new ContentValues();
        values.put("EmployeeId", receipt.getEmployee().getEmployeeId()); // assuming AccountId is the primary key
        values.put("CustomerId", receipt.getCustomer().getId()); // assuming CustomerId is the primary key
        values.put("CreateAt", receipt.getCreateAt());
        values.put("Sum", receipt.getSum());

        long rowId = db.insert("Receipt", null, values);
        if (rowId == -1) return false;

        @SuppressLint
                ("DefaultLocale") String receiptId = "HD" + String.format("%03d", rowId);

        ContentValues updateValues = new ContentValues();
        updateValues.put("ReceiptId", receiptId);
        int update = db.update("Receipt", updateValues, "Id = ?", new String[]{String.valueOf(rowId)});

        receipt.setId(receiptId);
        return update > 0;
    }

    public ArrayList<Receipt> getAllReceipts() {
        ArrayList<Receipt> list = new ArrayList<>();
        Cursor cursor = db.rawQuery("SELECT * FROM Receipt", null);
        if (cursor.moveToFirst()) {
            do {
                String receiptId = cursor.getString(cursor.getColumnIndexOrThrow("ReceiptId"));
                String employeeId = cursor.getString(cursor.getColumnIndexOrThrow("EmployeeId"));
                String customerId = cursor.getString(cursor.getColumnIndexOrThrow("CustomerId"));
                String createAt = cursor.getString(cursor.getColumnIndexOrThrow("CreateAt"));
                double sum = cursor.getDouble(cursor.getColumnIndexOrThrow("Sum"));

                // Tìm employee và customer tương ứng từ DAO
                Employee employee = employeeDAO.getByAccountId(employeeId);
                Customer customer = customerDAO.getByCustomerId(customerId);

                Receipt receipt = new Receipt();
                receipt.setId(receiptId);
                receipt.setCreateAt(createAt);
                receipt.setSum(sum);
                receipt.setEmployee(employee);
                receipt.setCustomer(customer);

                list.add(receipt);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public ArrayList<Receipt> getReceiptsByCustomerId(String customerId) {
        ArrayList<Receipt> list = new ArrayList<>();

        Cursor cursor = db.rawQuery("SELECT * FROM Receipt WHERE CustomerId = ?", new String[]{customerId});

        if (cursor != null && cursor.moveToFirst()) {
            do {
                String receiptId = cursor.getString(cursor.getColumnIndexOrThrow("ReceiptId"));
                String employeeId = cursor.getString(cursor.getColumnIndexOrThrow("EmployeeId"));
                String createAt = cursor.getString(cursor.getColumnIndexOrThrow("CreateAt"));
                double sum = cursor.getDouble(cursor.getColumnIndexOrThrow("Sum"));

                // Lấy đối tượng Employee và Customer từ DAO
                Employee employee = employeeDAO.getByAccountId(employeeId);
                Customer customer = customerDAO.getByCustomerId(customerId);

                Receipt receipt = new Receipt(receiptId, createAt, sum, employee, customer);
                list.add(receipt);
            } while (cursor.moveToNext());
            cursor.close();
        }

        return list;
    }

    public Receipt getReceiptById(String receiptId) {
        Receipt receipt = null;
        Cursor cursor = db.rawQuery("SELECT * FROM Receipt WHERE ReceiptId = ?", new String[]{receiptId});
        if (cursor.moveToFirst()) {
            String employeeId = cursor.getString(cursor.getColumnIndexOrThrow("EmployeeId"));
            String customerId = cursor.getString(cursor.getColumnIndexOrThrow("CustomerId"));
            String createAt = cursor.getString(cursor.getColumnIndexOrThrow("CreateAt"));
            double sum = cursor.getDouble(cursor.getColumnIndexOrThrow("Sum"));

            // Lấy đối tượng Employee và Customer từ DAO
            Employee employee = employeeDAO.getByAccountId(employeeId);
            Customer customer = customerDAO.getByCustomerId(customerId);

            receipt = new Receipt();
            receipt.setId(receiptId);
            receipt.setCreateAt(createAt);
            receipt.setSum(sum);
            receipt.setEmployee(employee);
            receipt.setCustomer(customer);
        }
        cursor.close();
        return receipt;
    }

    public double getTotalBetweenDates(String startDate, String endDate) {
        double total = 0;

        // SQL: Chuyển dd/MM/yyyy thành yyyy-MM-dd để so sánh
        String query = "SELECT * FROM Receipt " +
                "WHERE date(substr(createAt, 7, 4) || '-' || substr(createAt, 4, 2) || '-' || substr(createAt, 1, 2)) " +
                "BETWEEN date(?) AND date(?)";

        Cursor cursor = db.rawQuery(query, new String[]{
                convertToISODate(startDate), convertToISODate(endDate)
        });

        if (cursor != null && cursor.moveToFirst()) {
            do {
                double sum = cursor.getDouble(cursor.getColumnIndexOrThrow("Sum"));
                total += sum;

            } while (cursor.moveToNext());
            cursor.close();
        }

        return total;
    }

    public boolean deleteReceiptById(String receiptId) {
        int result = db.delete("Receipt", "ReceiptId = ?", new String[]{receiptId});
        return result > 0;
    }

    public ArrayList<String> getTopCustomersBySpending(String startDate, String endDate, int limit) {
        ArrayList<String> topCustomers = new ArrayList<>();

        String sql = "SELECT CustomerId " +
                "FROM Receipt " +
                "WHERE CreateAt BETWEEN ? AND ? " +
                "GROUP BY CustomerId " +
                "ORDER BY SUM(Sum) DESC " +
                "LIMIT ?";

        Cursor cursor = db.rawQuery(sql, new String[]{startDate, endDate, String.valueOf(limit)});

        if (cursor != null) {
            while (cursor.moveToNext()) {
                String customerId = cursor.getString(0);
                topCustomers.add(customerId);
            }
            cursor.close();
        }

        return topCustomers;
    }

    private String convertToISODate(String dateStr) {
        try {
            SimpleDateFormat sdfInput = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            SimpleDateFormat sdfOutput = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            Date date = sdfInput.parse(dateStr);
            return sdfOutput.format(date);
        } catch (ParseException e) {
            e.printStackTrace();
            return "";
        }
    }
}
