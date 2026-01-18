package com.example.mob2041_assignment.data;

import android.content.Context;

import com.example.mob2041_assignment.R;
import com.example.mob2041_assignment.model.MenuItem;

import java.util.ArrayList;

public class MenuManagerData {

    public static ArrayList<MenuItem> getListMenuManager(Context context) {
        ArrayList<MenuItem> listMenuManager = new ArrayList<>();
        listMenuManager.add(new MenuItem(R.drawable.ic_category, context.getString(R.string.menu_category)));
        listMenuManager.add(new MenuItem(R.drawable.ic_product, context.getString(R.string.menu_product)));
        listMenuManager.add(new MenuItem(R.drawable.ic_customer, context.getString(R.string.menu_customer)));
        listMenuManager.add(new MenuItem(R.drawable.ic_employee, context.getString(R.string.menu_employee)));
        listMenuManager.add(new MenuItem(R.drawable.ic_receipt, context.getString(R.string.menu_invoice)));
        return listMenuManager;
    }

}
