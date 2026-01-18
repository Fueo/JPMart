package com.example.mob2041_assignment.adapter;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.example.mob2041_assignment.IncomeFragment;
import com.example.mob2041_assignment.TopCustomerFragment;
import com.example.mob2041_assignment.TopProductFragment;

import java.util.ArrayList;

public class StatisticAdapter extends FragmentStateAdapter {
    private ArrayList<String> listString;

    public StatisticAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0:
                return new IncomeFragment();
            case 1:
                return new TopProductFragment();
            case 2:
                return new TopCustomerFragment();
            default:
                return new IncomeFragment();
        }
    }

    @Override
    public int getItemCount() {
        return 3; // số lượng fragment
    }
}
