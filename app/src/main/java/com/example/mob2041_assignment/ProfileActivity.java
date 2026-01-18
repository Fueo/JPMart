package com.example.mob2041_assignment;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;
import com.example.mob2041_assignment.DAO.EmployeeDAO;
import com.example.mob2041_assignment.model.Employee;

import java.text.DecimalFormat;

public class ProfileActivity extends AppCompatActivity {
    ImageView ivBack, ivAvatar, ivShowpassword, ivChangeName, ivChangeEmail, ivChangePhone, ivChangeAddress, ivChangePassword;
    Employee employee;
    TextView tvName, tvRole, tvUsername, tvSalary, tvAccountId, tvPassword, tvPhone, tvEmail, tvAddress, tvDate;
    boolean isShowPassword = false;
    EmployeeDAO employeeDAO;
    String userId;
    Employee user;
    String emailPattern = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$";
    String phonePattern = "^(0|\\+84)(3|5|7|8|9)\\d{8}$";
    String userPattern = "^[a-zA-Z0-9]+$";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_profile);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        mapping();
        displayInfo();
        ivBack.setOnClickListener(v -> {
            finish();
        });

        ivShowpassword.setOnClickListener(v -> {
            ivShowpassword.setImageResource(isShowPassword ? R.drawable.ic_showpassword : R.drawable.ic_notshowpassword);
            tvPassword.setText(isShowPassword ? maskPassword(user.getPassword()) : user.getPassword());
            isShowPassword = !isShowPassword;
        });

        ivChangeAddress.setOnClickListener(v -> {
            showEditDialog("address");
        });
        ivChangeEmail.setOnClickListener(v -> {
            showEditDialog("email");
        });
        ivChangePhone.setOnClickListener(v -> {
            showEditDialog("phone");
        });
        ivChangeName.setOnClickListener(v -> {
            showEditDialog("name");
        });
        ivChangePassword.setOnClickListener(v -> {
            showEditDialog("password");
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
        ivChangeName = findViewById(R.id.ivChangeName);
        ivChangeEmail = findViewById(R.id.ivChangeEmail);
        ivChangePhone = findViewById(R.id.ivChangePhone);
        ivChangeAddress = findViewById(R.id.ivChangeAddress);
        ivChangePassword = findViewById(R.id.ivChangePassword);
    }

    private void displayInfo() {
        isShowPassword = false;
        DecimalFormat formatter = new DecimalFormat("#,###");

        SharedPreferences prefs = getSharedPreferences("USER_LOGGED", MODE_PRIVATE);
        userId = prefs.getString("accountId", "NV001");

        employeeDAO = new EmployeeDAO(this);
        user = employeeDAO.getByAccountId(userId);

        String salary = formatter.format(user.getSalary()) + "đ";
        int avatarRes = user.getAvatar();

        ivAvatar.setImageResource((avatarRes == 0 || avatarRes == 0xFFFFFFFF) ? R.drawable.avatar : avatarRes);

        tvAccountId.setText(user.getEmployeeId());
        tvUsername.setText(user.getUsername());
        tvPassword.setText(maskPassword(user.getPassword()));
        tvName.setText(user.getName());
        tvSalary.setText(salary);
        tvRole.setText(getString(user.getRole() == 1 ? R.string.manager : R.string.employee));
        tvDate.setText(user.getCreateAt());

        tvEmail.setText(getValidOrEmpty(user.getEmail()));
        tvPhone.setText(getValidOrEmpty(user.getPhone()));
        tvAddress.setText(getValidOrEmpty(user.getAddress()));

        Glide.with(this)
                .load(ivAvatar.getDrawable())
                .circleCrop()
                .into(ivAvatar);
    }

    public String maskPassword(String password) {
        if (password == null) return "";
        return "*".repeat(password.length());
    }

    private void showEditDialog(String type) {
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = null;
        EditText edt = null, edtOldPass = null, edtNewPass = null, edtConfirm = null;
        String title = "";

        switch (type) {
            case "address":
                dialogView = inflater.inflate(R.layout.dialog_edit_address, null);
                edt = dialogView.findViewById(R.id.edtAddress);
                edt.setText((user.getAddress() == null || user.getAddress().trim().isEmpty()) ? null : user.getAddress());
                title = getString(R.string.titleChangeAddress);
                break;

            case "email":
                dialogView = inflater.inflate(R.layout.dialog_edit_email, null);
                edt = dialogView.findViewById(R.id.edtEmail);
                edt.setText((user.getEmail() == null || user.getEmail().trim().isEmpty()) ? null : user.getEmail());
                title = getString(R.string.titleChangeEmail);
                break;

            case "phone":
                dialogView = inflater.inflate(R.layout.dialog_edit_phone, null);
                edt = dialogView.findViewById(R.id.edtPhone);
                edt.setText((user.getPhone() == null || user.getPhone().trim().isEmpty()) ? null : user.getPhone());
                title = getString(R.string.titleChangePhone);
                break;

            case "name":
                dialogView = inflater.inflate(R.layout.dialog_edit_name, null);
                edt = dialogView.findViewById(R.id.edtName);
                edt.setText(user.getName());
                title = getString(R.string.titleChangeName);
                break;

            case "password":
                dialogView = inflater.inflate(R.layout.dialog_changepassword, null);
                edtOldPass = dialogView.findViewById(R.id.edtOldPass);
                edtNewPass = dialogView.findViewById(R.id.edtPass);
                edtConfirm = dialogView.findViewById(R.id.edtConfirmPass);
                title = getString(R.string.titleChangePassword);
                break;

            default:
                return;
        }

        EditText finalEdt = edt;
        EditText finalEdtOldPass = edtOldPass;
        EditText finalEdtNewPass = edtNewPass;
        EditText finalEdtConfirm = edtConfirm;

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .setTitle(title)
                .setPositiveButton(R.string.save, null)
                .setNegativeButton(R.string.cancel, (d, w) -> d.dismiss())
                .create();


        dialog.setOnShowListener(dlg -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {

                switch (type) {
                    case "address":
                    case "name":
                    case "email":
                    case "phone": {
                        String input = finalEdt.getText().toString().trim();

                        if (input.isEmpty()) {
                            int msgId = R.string.err_empty_field;
                            if (type.equals("address")) msgId = R.string.err_empty_address;
                            else if (type.equals("name")) msgId = R.string.err_empty_name;
                            Toast.makeText(this, msgId, Toast.LENGTH_SHORT).show();
                            return;
                        }

                        if (type.equals("email") && !input.matches(emailPattern)) {
                            Toast.makeText(this, R.string.err_email_invalid, Toast.LENGTH_SHORT).show();
                            return;
                        }

                        if (type.equals("phone") && !input.matches(phonePattern)) {
                            Toast.makeText(this, R.string.err_phone_invalid, Toast.LENGTH_SHORT).show();
                            return;
                        }

                        boolean success = false;
                        switch (type) {
                            case "address":
                                success = employeeDAO.updateAddress(userId, input);
                                break;
                            case "name":
                                success = employeeDAO.updateName(userId, input);
                                break;
                            case "email":
                                success = employeeDAO.updateEmail(userId, input);
                                break;
                            case "phone":
                                success = employeeDAO.updatePhone(userId, input);
                                break;
                        }

                        if (success) {
                            Toast.makeText(this, R.string.edit_profile_success, Toast.LENGTH_SHORT).show();
                            dialog.dismiss();
                            displayInfo();
                        } else {
                            Toast.makeText(this, R.string.edit_profile_failed, Toast.LENGTH_SHORT).show();
                        }
                        break;
                    }

                    case "password": {
                        String oldPass = finalEdtOldPass.getText().toString();
                        String newPass = finalEdtNewPass.getText().toString();
                        String confirm = finalEdtConfirm.getText().toString();

                        if (oldPass.isEmpty() || newPass.isEmpty() || confirm.isEmpty()) {
                            Toast.makeText(this, R.string.err_empty_field, Toast.LENGTH_SHORT).show();
                            return;
                        }

                        if (!oldPass.equals(user.getPassword())) {
                            Toast.makeText(this, R.string.err_oldpassword_incorrect, Toast.LENGTH_SHORT).show();
                            return;
                        }

                        if (!newPass.equals(confirm)) {
                            Toast.makeText(this, R.string.err_password_notmatch, Toast.LENGTH_SHORT).show();
                            return;
                        }

                        if (!newPass.matches(userPattern)) {
                            Toast.makeText(this, R.string.err_password_invalid, Toast.LENGTH_SHORT).show();
                            return;
                        }

                        if (employeeDAO.updatePassword(userId, newPass)) {
                            Toast.makeText(this, R.string.edit_profile_success, Toast.LENGTH_SHORT).show();
                            dialog.dismiss();
                            displayInfo();
                        } else {
                            Toast.makeText(this, R.string.edit_profile_failed, Toast.LENGTH_SHORT).show();
                        }
                        break;
                    }
                }

            });
        });

        dialog.show();
    }

    private String getValidOrEmpty(String value) {
        return (value == null || value.trim().isEmpty()) ? getString(R.string.empty) : value;
    }
}