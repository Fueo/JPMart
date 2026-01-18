package com.example.mob2041_assignment;

import android.os.Bundle;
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

import com.example.mob2041_assignment.DAO.CustomerDAO;
import com.example.mob2041_assignment.DAO.EmployeeDAO;
import com.example.mob2041_assignment.model.Customer;
import com.example.mob2041_assignment.model.Employee;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AddCustomerActivity extends AppCompatActivity {
    EditText edtAddress, edtPhone, edtEmail, edtName;
    Button btnSave, btnCancel;
    ImageView ivBack;
    CustomerDAO customerDAO;
    String emailPattern = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$";
    String phonePattern = "^(0|\\+84)(3|5|7|8|9)\\d{8}$";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_customer);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        mapping();
        customerDAO = new CustomerDAO(this);
        btnSave.setOnClickListener(v -> addCustomer());
        ivBack.setOnClickListener(v -> finish());
        btnCancel.setOnClickListener(v -> finish());
    }

    private void mapping() {
        edtName = findViewById(R.id.edtName);
        edtAddress = findViewById(R.id.edtAddress);
        edtPhone = findViewById(R.id.edtPhone);
        edtEmail = findViewById(R.id.edtEmail);
        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);
        ivBack = findViewById(R.id.ivBack);
    }

    private void addCustomer() {
        if (validateData()) {
            String name = edtName.getText().toString().trim();
            String address = edtAddress.getText().toString().trim();
            String number = edtPhone.getText().toString().trim();
            String email = edtEmail.getText().toString().trim();

            Customer cus = new Customer(name, email, number, address);
            boolean success = customerDAO.insert(cus);

            if (success) {
                Toast.makeText(this, getString(R.string.add_customer_success), Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, getString(R.string.add_customer_failed), Toast.LENGTH_SHORT).show();
            }
        }
    }

    private boolean validateData() {
        String name = edtName.getText().toString().trim();
        String email = edtEmail.getText().toString().trim();
        String address = edtAddress.getText().toString().trim();
        String phone = edtPhone.getText().toString().trim();

        if (isEmptyAndFocus(name, edtName, getString(R.string.err_empty_name))) return false;

        if (phone.isEmpty() || !phone.matches(phonePattern)) {
            showError(getString(R.string.err_phone_invalid), edtPhone);
            return false;
        }

        if (address.isEmpty()) {
            showError(getString(R.string.err_empty_address), edtAddress);
            return false;
        }

        if (!email.isEmpty() && !email.matches(emailPattern)) {
            showError(getString(R.string.err_email_invalid), edtEmail);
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