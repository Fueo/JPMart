package com.example.mob2041_assignment;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;
import com.example.mob2041_assignment.model.Employee;

import java.text.DecimalFormat;

public class ViewEmployeeActivity extends AppCompatActivity {
    TextView tvName, tvRole, tvUsername, tvSalary, tvAccountId, tvPassword, tvPhone, tvEmail, tvAddress, tvDate;
    ImageView ivShowpassword, ivBack, ivAvatar;
    Employee employee;
    boolean isShowPassword = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_view_employee);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        mapping();
        displayInfo();
        ivShowpassword.setOnClickListener(v -> {
            ivShowpassword.setImageResource(isShowPassword ? R.drawable.ic_showpassword : R.drawable.ic_notshowpassword);
            tvPassword.setText(isShowPassword ? maskPassword(employee.getPassword()) : employee.getPassword());
            isShowPassword = !isShowPassword;
        });

        ivBack.setOnClickListener(v -> {
            finish();
        });
    }

    private void mapping() {
        tvName = findViewById(R.id.tvName);
        tvRole = findViewById(R.id.tvRole);
        tvUsername = findViewById(R.id.tvUsername);
        tvSalary = findViewById(R.id.tvSalary);
        tvAccountId = findViewById(R.id.tvAccountId);
        tvPassword = findViewById(R.id.tvPassword);
        tvPhone = findViewById(R.id.tvPhone);
        tvEmail = findViewById(R.id.tvEmail);
        tvAddress = findViewById(R.id.tvAddress);
        tvDate = findViewById(R.id.tvDate);
        ivShowpassword = findViewById(R.id.ivShowpassword);
        ivBack = findViewById(R.id.ivBack);
        ivAvatar = findViewById(R.id.ivAvatar);
    }

    private void displayInfo() {
        DecimalFormat formatter = new DecimalFormat("#,###");
        Intent intentEdit = getIntent();
        Bundle bundleAccount = intentEdit.getExtras();
        employee = (Employee) bundleAccount.get("Account");

        String salary = formatter.format(employee.getSalary()) + "đ";
        int avatarRes = employee.getAvatar();
        if (avatarRes == 0 || avatarRes == 0xFFFFFFFF) {
            ivAvatar.setImageResource(R.drawable.avatar);
        } else {
            ivAvatar.setImageResource(avatarRes);
        }
        tvAccountId.setText(employee.getEmployeeId());
        tvUsername.setText(employee.getUsername());
        tvPassword.setText(maskPassword(employee.getPassword()));
        tvName.setText(employee.getName());
        tvSalary.setText(salary);
        tvRole.setText(employee.getRole() == 1 ? getString(R.string.manager) : getString(R.string.employee));
        tvDate.setText(employee.getCreateAt());

        tvEmail.setText(getValidOrEmpty(employee.getEmail()));
        tvPhone.setText(getValidOrEmpty(employee.getPhone()));
        tvAddress.setText(getValidOrEmpty(employee.getAddress()));

        Glide.with(this)
                .load(ivAvatar.getDrawable())
                .circleCrop() // Nếu muốn bo tròn
                .into(ivAvatar);
    }

    public String maskPassword(String password) {
        if (password == null) return "";
        return "*".repeat(password.length());
    }


    private String getValidOrEmpty(String value) {
        return (value == null || value.trim().isEmpty()) ? getString(R.string.empty) : value;
    }
}