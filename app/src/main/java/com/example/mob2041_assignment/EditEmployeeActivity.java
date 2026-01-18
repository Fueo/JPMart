package com.example.mob2041_assignment;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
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
import com.example.mob2041_assignment.DAO.NotificationDAO;
import com.example.mob2041_assignment.model.Employee;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class EditEmployeeActivity extends AppCompatActivity {
    EditText edtUsername, edtPassword, edtSalary, edtAddress, edtPhone, edtEmail, edtName;
    Spinner spinnerRole;
    Employee employee;
    Button btnSave, btnCancel;
    ImageView ivBack;
    EmployeeDAO employeeDAO;
    NotificationDAO notificationDAO;
    String emailPattern = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$";
    String phonePattern = "^(0|\\+84)(3|5|7|8|9)\\d{8}$";
    String userPattern = "^[a-zA-Z0-9]+$";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_edit_employee);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        mapping();



        setupRoleSpinner();
        displayInfo();

        btnSave.setOnClickListener(v -> updateEmployee());
        edtUsername.setEnabled(false);
        ivBack.setOnClickListener(v -> finish());
        btnCancel.setOnClickListener(v -> finish());
    }

    private void mapping() {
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
        notificationDAO = new NotificationDAO(this);

    }


    private void updateEmployee() {
        if (validateData()) {
            String username = edtUsername.getText().toString().trim();
            String name = edtName.getText().toString().trim();
            String password = edtPassword.getText().toString().trim();
            String address = edtAddress.getText().toString().trim().equals(getString(R.string.empty)) ? "" : edtAddress.getText().toString().trim();
            String phone = edtPhone.getText().toString().trim().equals(getString(R.string.empty)) ? "" : edtPhone.getText().toString().trim();
            String email = edtEmail.getText().toString().trim().equals(getString(R.string.empty)) ? "" : edtEmail.getText().toString().trim();
            double salary = Double.parseDouble(edtSalary.getText().toString().replaceAll("[^\\d]", ""));
            String createAt = employee.getCreateAt();

            int role = spinnerRole.getSelectedItemPosition() == 1 ? 1 : 0; // 1 = Quản lý, 0 = Nhân viên
            Employee emp = new Employee(employee.getEmployeeId(), username, name, password, createAt, address, role, salary, R.drawable.avatar, phone, email);
            boolean success = employeeDAO.update(emp);

            if (success) {
                Toast.makeText(this, getString(R.string.edit_employee_success), Toast.LENGTH_SHORT).show();
                SharedPreferences sharedPreferences = getSharedPreferences("USER_LOGGED", MODE_PRIVATE);
                String userId = sharedPreferences.getString("accountId", "NV001");
                String nameNoti = employeeDAO.getByAccountId(userId).getName();
                String createAtNoti = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());
                ArrayList<String> listID = new ArrayList<>();
                listID.add(employee.getEmployeeId());

                notificationDAO.insertNotification(2, nameNoti, createAtNoti, listID);
                finish();
            } else {
                Toast.makeText(this, getString(R.string.edit_employee_failed), Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void displayInfo() {
        DecimalFormat formatter = new DecimalFormat("#,###");
        Intent intentEdit = getIntent();
        Bundle bundleAccount = intentEdit.getExtras();
        employee = (Employee) bundleAccount.get("Account");
        String salary = formatter.format(employee.getSalary()) + "đ";

        edtUsername.setText(employee.getUsername());
        edtPassword.setText(employee.getPassword());
        edtName.setText(employee.getName());
        edtSalary.setText(salary);
        spinnerRole.setSelection(employee.getRole());

        if (employee.getEmail() != null && employee.getPhone() != null && employee.getAddress() != null) {
            edtEmail.setText(employee.getEmail().isEmpty() ? getString(R.string.empty) : employee.getEmail());
            edtPhone.setText(employee.getPhone().isEmpty() ? getString(R.string.empty) : employee.getPhone());
            edtAddress.setText(employee.getAddress().isEmpty() ? getString(R.string.empty) : employee.getAddress());
        }
    }

    private void setupRoleSpinner() {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, R.array.role_array, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerRole.setAdapter(adapter);
    }

    private boolean validateData() {
        String username = edtUsername.getText().toString().trim();
        String password = edtPassword.getText().toString().trim();
        String name = edtName.getText().toString().trim();
        String salaryStr = edtSalary.getText().toString();
        String email = edtEmail.getText().toString().trim();
        String phone = edtPhone.getText().toString().trim();
        String cleaned = salaryStr.replaceAll("[^\\d]", "");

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