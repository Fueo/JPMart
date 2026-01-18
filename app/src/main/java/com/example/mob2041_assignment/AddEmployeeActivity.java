package com.example.mob2041_assignment;

import android.os.Bundle;
import android.os.Handler;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.mob2041_assignment.DAO.EmployeeDAO;
import com.example.mob2041_assignment.model.Employee;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AddEmployeeActivity extends AppCompatActivity {
    EditText edtUsername, edtPassword, edtSalary, edtAddress, edtPhone, edtEmail, edtName;
    Spinner spinnerRole;
    Button btnSave, btnCancel;
    ImageView ivBack;
    EmployeeDAO employeeDAO;
    String emailPattern = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$";
    String phonePattern = "^(0|\\+84)(3|5|7|8|9)\\d{8}$";
    String userPattern = "^[a-zA-Z0-9]+$";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_employee);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        edtUsername = findViewById(R.id.edtUsername);
        edtName = findViewById(R.id.edtName);
        edtPassword = findViewById(R.id.edtPassword);
        edtSalary = findViewById(R.id.edtSalary);
        edtAddress = findViewById(R.id.edtAddress);
        edtPhone = findViewById(R.id.edtPhone);
        edtEmail = findViewById(R.id.edtEmail);
        spinnerRole = findViewById(R.id.spinnerRole);
        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);
        ivBack = findViewById(R.id.ivBack);

        employeeDAO = new EmployeeDAO(this);
        setupRoleSpinner();

        btnSave.setOnClickListener(v -> addEmployee());
        ivBack.setOnClickListener(v -> finish());
        btnCancel.setOnClickListener(v -> finish());

    }

    private void setupRoleSpinner() {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, R.array.role_array, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerRole.setAdapter(adapter);
    }

    private void addEmployee() {
        if (validateData()) {
            String username = edtUsername.getText().toString().trim();
            String name = edtName.getText().toString().trim();
            String password = edtPassword.getText().toString().trim();
            String address = edtAddress.getText().toString().trim();
            String phone = edtPhone.getText().toString().trim();
            String email = edtEmail.getText().toString().trim();
            double salary = Double.parseDouble(edtSalary.getText().toString().trim());
            String createAt = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());

            int role = spinnerRole.getSelectedItemPosition() == 1 ? 1 : 0; // 1 = Quản lý, 0 = Nhân viên
            Employee emp = new Employee(username, name, password, createAt, address, role, salary, R.drawable.avatar, phone, email);
            boolean success = employeeDAO.insert(emp);

            if (success) {
                Toast.makeText(this, getString(R.string.add_employee_success), Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, getString(R.string.add_employee_failed), Toast.LENGTH_SHORT).show();
            }
        }
    }

    private boolean validateData() {
        String username = edtUsername.getText().toString().trim();
        String password = edtPassword.getText().toString().trim();
        String name = edtName.getText().toString().trim();
        String salaryStr = edtSalary.getText().toString().trim();
        String email = edtEmail.getText().toString().trim();
        String phone = edtPhone.getText().toString().trim();
        String cleaned = salaryStr.replaceAll("[^\\d.]", "");

        if (isEmptyAndFocus(username, edtUsername, getString(R.string.err_empty_username))) return false;
        if (isEmptyAndFocus(password, edtPassword, getString(R.string.err_empty_password))) return false;
        if (isEmptyAndFocus(name, edtName, getString(R.string.err_empty_name))) return false;
        if (isEmptyAndFocus(salaryStr, edtSalary, getString(R.string.err_empty_salary))) return false;

        try {
            double salary = Double.parseDouble(cleaned);
            if (salary <= 0) {
                showError(getString(R.string.err_salary_positive), edtSalary);
                return false;
            }
        } catch (NumberFormatException e) {
            showError(getString(R.string.err_salary_invalid), edtSalary);
            return false;
        }

        if (!email.equals(getString(R.string.empty))) {
            if (!email.isEmpty() && !email.matches(emailPattern)) {
                showError(getString(R.string.err_email_invalid), edtEmail);
                return false;
            }
        }
        if (!phone.equals(getString(R.string.empty))) {
            if (!phone.isEmpty() && !phone.matches(phonePattern)) {
                showError(getString(R.string.err_phone_invalid), edtPhone);
                return false;
            }
        }

        if (!username.matches(userPattern)) {
            showError(getString(R.string.err_username_invalid), edtUsername);
            return false;
        }

        if (!password.matches(userPattern)) {
            showError(getString(R.string.err_password_invalid), edtPassword);
            return false;
        }


        return true;
    }


    private boolean isEmptyAndFocus(String value, EditText field, String message) {
        if (value.isEmpty()) {
            showError(message, field);
            return true;
        }
        return false;
    }

    private void showError(String message, EditText field) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        field.requestFocus();
    }
}