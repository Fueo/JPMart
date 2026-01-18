package com.example.mob2041_assignment;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mob2041_assignment.DAO.NotificationDAO;
import com.example.mob2041_assignment.DAO.NotificationEmployeeDAO;
import com.example.mob2041_assignment.adapter.NotificationAdapter;
import com.example.mob2041_assignment.model.Notification;
import com.example.mob2041_assignment.model.NotificationEmployee;

import java.util.ArrayList;

public class NotificationActivity extends AppCompatActivity {
    String userId;
    ImageView ivBack, ivClearAll;
    TextView tvEmpty;
    RecyclerView rvNoti;
    ArrayList<Notification> listNotification = new ArrayList<>();
    ArrayList<NotificationEmployee> listNotificationEmployee = new ArrayList<>();
    NotificationDAO notificationDAO;
    NotificationEmployeeDAO notificationEmployeeDAO;
    NotificationAdapter notificationAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_notification);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });


        mapping();
        refreshData();

        notificationAdapter = new NotificationAdapter(this, listNotification, new NotificationAdapter.OnItemClickListener() {
            @Override
            public void onDeleteClick(Notification notification, int position) {
                boolean check = notificationEmployeeDAO.delete(notification.getId(), userId);
                if (check) {
                    Toast.makeText(NotificationActivity.this, getString(R.string.delete_noti_success), Toast.LENGTH_SHORT).show();
                    refreshData();
                    return;
                } else {
                    Toast.makeText(NotificationActivity.this, getString(R.string.delete_failed), Toast.LENGTH_SHORT).show();
                    return;
                }
            }

            @Override
            public void onItemClick(Notification notification) {

            }
        });
        rvNoti.setLayoutManager(new LinearLayoutManager(this));
        rvNoti.setAdapter(notificationAdapter);


        ivBack.setOnClickListener(v -> {
            finish();
        });

        ivClearAll.setOnClickListener(v -> {
            SharedPreferences sharedPreferences = getSharedPreferences("USER_LOGGED", MODE_PRIVATE);
            userId = sharedPreferences.getString("accountId", "NV001");
            showDeleteAllConfirmDialog(userId);
        });

    }

    private void mapping() {
        ivBack = findViewById(R.id.ivBack);
        ivClearAll = findViewById(R.id.ivClearAll);
        tvEmpty = findViewById(R.id.tvEmpty);
        rvNoti = findViewById(R.id.rvNoti);
        notificationDAO = new NotificationDAO(this);
        notificationEmployeeDAO = new NotificationEmployeeDAO(this);
    }

    private void refreshData() {
        rvNoti.post(() -> {
            SharedPreferences sharedPreferences = getSharedPreferences("USER_LOGGED", MODE_PRIVATE);
            userId = sharedPreferences.getString("accountId", "NV001");
            listNotification.clear();
            listNotification.addAll(notificationDAO.getByEmployeeId(userId));
            if (listNotification.isEmpty()) {
                rvNoti.setVisibility(View.GONE);
                tvEmpty.setVisibility(View.VISIBLE);
            }
            else {
                rvNoti.setVisibility(View.VISIBLE);
                tvEmpty.setVisibility(View.GONE);
                for (Notification noti : listNotification) {
                    notificationDAO.updateSeen(noti.getId(), userId, 1);
                }
            }
            notificationAdapter.notifyDataSetChanged();
        });
    }

    private void showDeleteAllConfirmDialog(String userId) {
        String message = getString(R.string.dialog_msg_delete_allnoti);

        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_title_delete_allnoti)
                .setMessage(message)
                .setPositiveButton(R.string.confirm, (dialog, which) -> {

                    boolean success = notificationEmployeeDAO.clearNoti(userId);
                    String resultMsg = success
                            ? getString(R.string.delete_allnoti_success)
                            : getString(R.string.delete_failed);
                    Toast.makeText(this, resultMsg, Toast.LENGTH_SHORT).show();
                    if (success) {
                        refreshData();
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}