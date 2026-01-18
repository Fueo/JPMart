package com.example.mob2041_assignment;

import static com.example.mob2041_assignment.data.MenuManagerData.getListMenuManager;
import static com.example.mob2041_assignment.data.MenuStatisticData.getListMenuStatistic;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.bumptech.glide.Glide;
import com.example.mob2041_assignment.DAO.EmployeeDAO;
import com.example.mob2041_assignment.DAO.NotificationDAO;
import com.example.mob2041_assignment.adapter.BannerHomeAdapter;
import com.example.mob2041_assignment.adapter.MenuManagerAdapter;
import com.example.mob2041_assignment.model.Employee;
import com.example.mob2041_assignment.model.MenuItem;
import com.example.mob2041_assignment.model.Notification;

import java.util.ArrayList;
import java.util.Locale;

public class HomeActivity extends AppCompatActivity {
    ArrayList<MenuItem> listMenuManager;
    ImageView ivAvatar;
    TextView tvName, tvRole, txt_cart_badge;
    FrameLayout cart_container, setting_container;
    RecyclerView recyclerView, recyclerViewMenuStatistic;
    LinearLayout layoutDots, layoutStatistic;
    ViewPager2 viewPagerBanner;
    Employee user;
    Handler handler = new Handler();
    ArrayList<Integer> bannerList = new ArrayList<>();
    int currentPage = 0;
    EmployeeDAO employeeDAO;
    String userId;
    private long backPressedTime = 0;
    private Toast backToast;

    @SuppressLint("NonConstantResourceId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        mapping();
        autoSlide();
        displayInfo();

        Glide.with(this)
                .load(ivAvatar.getDrawable())
                .circleCrop() // Nếu muốn bo tròn
                .into(ivAvatar);

        bannerList.add(R.drawable.banner_home1);
        bannerList.add(R.drawable.banner_home2);
        bannerList.add(R.drawable.banner_home3);

        ivAvatar.setOnClickListener(v -> {
            startActivity(new Intent(this, ProfileActivity.class));
        });

        cart_container.setOnClickListener(v -> {
            startActivity(new Intent(this, NotificationActivity.class));
        });

        recyclerView = findViewById(R.id.recyclerViewMenu);
        recyclerViewMenuStatistic = findViewById(R.id.recyclerViewMenuStatistic);
        GridLayoutManager gridLayoutManager1 = new GridLayoutManager(this, 4) {
            @Override
            public boolean canScrollVertically() {
                return false;
            }
        };


        GridLayoutManager gridLayoutManager2 = new GridLayoutManager(this, 4) {
            @Override
            public boolean canScrollVertically() {
                return false;
            }
        };

        recyclerView.setLayoutManager(gridLayoutManager1); // 4 cột
        recyclerViewMenuStatistic.setLayoutManager(gridLayoutManager2); // 4 cột

        MenuManagerAdapter adapter = new MenuManagerAdapter(this, listMenuManager, position -> {
            switch (position) {
                case 0:
                    startActivity(new Intent(this, CategoryActivity.class));
                    break;
                case 1:
                    startActivity(new Intent(this, ProductActivity.class));
                    break;
                case 2:
                    startActivity(new Intent(this, CustomerActivity.class));
                    break;
                case 3:
                    if (user.getRole() == 0) {
                        startActivity(new Intent(this, ReceiptActivity.class));
                    }
                    else {
                        startActivity(new Intent(this, EmployeeActivity.class));
                    }
                    break;
                case 4:
                    startActivity(new Intent(this, ReceiptActivity.class));
                    break;
            }
        });

        MenuManagerAdapter adapter2 = new MenuManagerAdapter(this, getListMenuStatistic(this), position -> {
            Intent intent = new Intent(HomeActivity.this, StatisticActivity.class);
            switch (position) {
                case 0:
                    intent.putExtra("tab_index", 0);
                    break;
                case 1:
                    intent.putExtra("tab_index", 1);
                    break;
                case 2:
                    intent.putExtra("tab_index", 2);
                    break;
            }
            startActivity(intent);
        });

        BannerHomeAdapter adapter3 = new BannerHomeAdapter(this, bannerList);
        recyclerView.setAdapter(adapter);
        recyclerViewMenuStatistic.setAdapter(adapter2);
        viewPagerBanner.setAdapter(adapter3);
        viewPagerBanner.post(() -> addDotsIndicator(0));

        viewPagerBanner.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                addDotsIndicator(position);
                currentPage = position;
            }
        });

        setting_container.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(this, v);
            popup.getMenuInflater().inflate(R.menu.option_menu, popup.getMenu());

            popup.setOnMenuItemClickListener(item -> {
                int id = item.getItemId();
                if (id == R.id.option1) {
                    showLanguageDialog();
                    return true;
                } else if (id == R.id.option2) {
                    finish();
                    return true;
                }
                return false;
            });

            popup.show();
        });
    }

    private void mapping() {
        cart_container = findViewById(R.id.cart_container);
        setting_container = findViewById(R.id.setting_container);
        ivAvatar = findViewById(R.id.ivAvatar);
        viewPagerBanner = findViewById(R.id.viewPagerBanner);
        layoutDots = findViewById(R.id.layoutDots);
        layoutStatistic = findViewById(R.id.layoutStatistic);
        tvName = findViewById(R.id.tvName);
        tvRole = findViewById(R.id.tvRole);
        txt_cart_badge = findViewById(R.id.txt_cart_badge);
        tvRole = findViewById(R.id.tvRole);
        listMenuManager = getListMenuManager(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        displayInfo();
    }

    private void displayInfo() {
        SharedPreferences sharedPreferences = getSharedPreferences("USER_LOGGED", MODE_PRIVATE);
        userId = sharedPreferences.getString("accountId", "NV001");
        employeeDAO = new EmployeeDAO(this);
        user = employeeDAO.getByAccountId(userId);

        if (user != null) {
            int avatarRes = user.getAvatar();
            if (avatarRes == 0 || avatarRes == 0xFFFFFFFF) {
                ivAvatar.setImageResource(R.drawable.avatar);
            } else {
                ivAvatar.setImageResource(avatarRes);
            }
            tvName.setText(user.getName());
            tvRole.setText(getRoleName(user.getRole()));

            if (user.getRole() == 0) {
                layoutStatistic.setVisibility(View.GONE);
                if (listMenuManager.size() >= 5) {
                    listMenuManager.remove(listMenuManager.get(3));
                }
            }

            int badgeNum = 0;
            NotificationDAO notificationDAO = new NotificationDAO(this);
            ArrayList<Notification> listNoti = notificationDAO.getByEmployeeId(userId);
            for (Notification noti: listNoti) {
                if (noti.getSeen() == 0) {
                    badgeNum++;
                }
            }
            if (badgeNum == 0) {
                txt_cart_badge.setVisibility(View.GONE);
            }
            else {
                txt_cart_badge.setVisibility(View.VISIBLE);
                txt_cart_badge.setText(String.valueOf(badgeNum));
            }
        }
    }

    private void addDotsIndicator(int position) {
        layoutDots.removeAllViews();
        for (int i = 0; i < bannerList.size(); i++) {
            TextView dot = new TextView(this);
            dot.setText("•"); // dấu chấm
            dot.setTextSize(30);
            dot.setTextColor(i == position ? getResources().getColor(R.color.blue) : getResources().getColor(R.color.light_blue));
            layoutDots.addView(dot);
        }
    }

    private void autoSlide() {
        Runnable runnable = new Runnable() {
            @Override
            public void run() {
                if (currentPage == bannerList.size()) {
                    currentPage = 0;
                }
                viewPagerBanner.setCurrentItem(currentPage++, true);
                handler.postDelayed(this, 3000); // 3 giây đổi ảnh
            }
        };
        handler.postDelayed(runnable, 3000);
    }

    private String getRoleName(int role) {
        switch (role) {
            case 0:
                return getString(R.string.employee);
            case 1:
                return getString(R.string.manager);
            default:
                return getString(R.string.undefined);
        }
    }



    @Override
    public void onBackPressed() {
        if (backPressedTime + 2000 > System.currentTimeMillis()) {
            if (backToast != null) backToast.cancel();
            super.onBackPressed(); // Thoát activity
            return;
        } else {
            backToast = Toast.makeText(this, R.string.press_again_to_exit, Toast.LENGTH_SHORT);
            backToast.show();
        }

        backPressedTime = System.currentTimeMillis();
    }

    private void showLanguageDialog() {
        final String[] languages = {"Tiếng Việt", "English"};

        // Đọc ngôn ngữ hiện tại từ SharedPreferences
        SharedPreferences prefs = getSharedPreferences("APP_SETTINGS", MODE_PRIVATE);
        String currentLang = prefs.getString("language", "vi"); // mặc định "vi"

        int checkedItem = currentLang.equals("vi") ? 0 : 1;

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(getString(R.string.language));
        builder.setSingleChoiceItems(languages, checkedItem, (dialog, which) -> {
            String selectedLang = (which == 0) ? "vi" : "en";

            // Lưu vào SharedPreferences
            SharedPreferences.Editor editor = prefs.edit();
            editor.putString("language", selectedLang);
            editor.apply();

            // Áp dụng ngôn ngữ ngay (reload Activity)
            setLocale(selectedLang);

            dialog.dismiss();
        });
        builder.setNegativeButton(getString(R.string.cancel), null);
        builder.show();
    }

    private void setLocale(String langCode) {
        Locale locale = new Locale(langCode);
        Locale.setDefault(locale);
        Configuration config = new Configuration();
        config.setLocale(locale);
        getResources().updateConfiguration(config, getResources().getDisplayMetrics());

        // Reload Activity để áp dụng ngôn ngữ
        recreate();
    }
}