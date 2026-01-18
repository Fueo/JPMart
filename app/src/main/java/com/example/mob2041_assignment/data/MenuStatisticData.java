package com.example.mob2041_assignment.data;

import android.content.Context;

import com.example.mob2041_assignment.R;
import com.example.mob2041_assignment.model.MenuItem;

import java.util.ArrayList;
import java.util.List;

public class MenuStatisticData {

    public static ArrayList<MenuItem> getListMenuStatistic(Context context) {
        ArrayList<MenuItem> listMenuStatistic = new ArrayList<>();
        listMenuStatistic.add(new MenuItem(R.drawable.ic_topincome, context.getString(R.string.menu_revenue)));
        listMenuStatistic.add(new MenuItem(R.drawable.ic_topproduct, context.getString(R.string.menu_top_product)));
        listMenuStatistic.add(new MenuItem(R.drawable.ic_topcustomer, context.getString(R.string.menu_top_customer)));

        return listMenuStatistic;
    }

}
