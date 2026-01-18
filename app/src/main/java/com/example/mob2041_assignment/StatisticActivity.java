package com.example.mob2041_assignment;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.viewpager2.widget.ViewPager2;

import com.example.mob2041_assignment.adapter.StatisticAdapter;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class StatisticActivity extends AppCompatActivity {
    ViewPager2 viewPager2;
    TabLayout tabLayout;
    ImageView ivBack;
    TextView tvTitle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_statistic);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        viewPager2 = findViewById(R.id.ViewPager);
        tabLayout = findViewById(R.id.TabLayout);
        ivBack = findViewById(R.id.ivBack);
        tvTitle = findViewById(R.id.tvTitle);

        ivBack.setOnClickListener(v -> {
            finish();
        });


        // Set Adapter cho ViewPager
        StatisticAdapter adapter = new StatisticAdapter(this);
        viewPager2.setAdapter(adapter);

        // Liên kết TabLayout với ViewPager
        new TabLayoutMediator(tabLayout, viewPager2, (tab, position) -> {
            switch (position) {
                case 0:
                    tab.setText(getString(R.string.tvIncome));
                    break;
                case 1:
                    tab.setText(getString(R.string.tvTopProduct));
                    break;
                case 2:
                    tab.setText(getString(R.string.tvTopCustomer));
                    break;
            }
        }).attach();

        viewPager2.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                switch (position) {
                    case 0:
                        tvTitle.setText(getString(R.string.tvIncome));
                        break;
                    case 1:
                        tvTitle.setText(getString(R.string.tvTopProduct));
                        break;
                    case 2:
                        tvTitle.setText(getString(R.string.tvTopCustomer));
                        break;
                }
            }
        });

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                int position = tab.getPosition();
                switch (position) {
                    case 0:
                        tvTitle.setText(getString(R.string.tvIncome));
                        break;
                    case 1:
                        tvTitle.setText(getString(R.string.tvTopProduct));
                        break;
                    case 2:
                        tvTitle.setText(getString(R.string.tvTopCustomer));
                        break;
                }
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {

            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {

            }
        });

        int tabIndex = getIntent().getIntExtra("tab_index", 0);
        viewPager2.setCurrentItem(tabIndex, false);
    }
}