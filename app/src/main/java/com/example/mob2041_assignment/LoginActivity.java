package com.example.mob2041_assignment;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.mob2041_assignment.DAO.EmployeeDAO;
import com.example.mob2041_assignment.model.Employee;

public class LoginActivity extends AppCompatActivity {
    Button btnLogin;
    EditText edtUsername, edtPassword;
    CheckBox chkRemember;
    EmployeeDAO employeeDAO;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        btnLogin = findViewById(R.id.btnLogin);
        edtUsername = findViewById(R.id.edtUsername);
        edtPassword = findViewById(R.id.edtPassword);
        chkRemember = findViewById(R.id.chkRemember);
        employeeDAO = new EmployeeDAO(this);

        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (validateData()) {
                    String username = edtUsername.getText().toString().trim();
                    String password = edtPassword.getText().toString().trim();
                    Employee emp = employeeDAO.getByUsername(username);
                    if (emp != null) {
                        if (username.equals(emp.getUsername()) && password.equals(emp.getPassword())) {
                            SharedPreferences sharedPreferences = getSharedPreferences("USER_LOGGED", MODE_PRIVATE);
                            if (chkRemember.isChecked()) {
                                SharedPreferences pref = getSharedPreferences("USER_FILE", MODE_PRIVATE);
                                SharedPreferences.Editor editor = pref.edit();
                                editor.putString("username", username);
                                editor.putString("password", password);
                                editor.putBoolean("remember", true);
                                editor.apply();
                            } else {
                                sharedPreferences.edit().clear().apply(); // Xóa nếu không ghi nhớ
                            }

                            SharedPreferences.Editor editor = sharedPreferences.edit();
                            editor.putString("accountId", emp.getEmployeeId());
                            editor.apply();

                            Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
                            startActivity(intent);
                            finish();
                        }
                        else {
                            Toast.makeText(LoginActivity.this, getString(R.string.login_failed), Toast.LENGTH_SHORT).show();
                        }
                    }
                    else {
                        Toast.makeText(LoginActivity.this, getString(R.string.login_failed), Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });

        SharedPreferences pref = getSharedPreferences("USER_FILE", MODE_PRIVATE);
        boolean isRemember = pref.getBoolean("remember", false);
        if (isRemember) {
            edtUsername.setText(pref.getString("username", ""));
            edtPassword.setText(pref.getString("password", ""));
            chkRemember.setChecked(true);
        }
    }

    private boolean validateData() {
        if (edtUsername.getText().toString().isEmpty()) {
            edtUsername.setError(getString(R.string.empty_username));
            edtUsername.requestFocus();
            return false;
        }

        if (edtPassword.getText().toString().isEmpty()) {
            edtPassword.setError(getString(R.string.empty_password));
            edtPassword.requestFocus();
            return false;
        }

        return true;
    }
}