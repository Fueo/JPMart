package com.example.mob2041_assignment;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mob2041_assignment.DAO.CategoryDAO;
import com.example.mob2041_assignment.DAO.EmployeeDAO;
import com.example.mob2041_assignment.DAO.ProductDAO;
import com.example.mob2041_assignment.adapter.CategoryAdapter;
import com.example.mob2041_assignment.adapter.EmployeeAdapter;
import com.example.mob2041_assignment.model.Category;
import com.example.mob2041_assignment.model.Employee;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

public class CategoryActivity extends AppCompatActivity {
    RecyclerView recyclerView;
    CategoryDAO categoryDAO;
    ProductDAO productDAO;
    TextView tvEmpty, btnAdd;
    CardView cardViewSearch;
    ImageView ivBack, ivSearch;
    EditText edtSearch;
    Spinner spinnerSearch, spinnerSort, spinnerOrderBy;
    CategoryAdapter categoryAdapter;
    ArrayList<Category> listCategory = new ArrayList<>();
    ArrayList<Category> listCategoryFull = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_category);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        mapping();

        categoryDAO = new CategoryDAO(this);
        productDAO = new ProductDAO(this);
        listCategory.addAll(categoryDAO.getAll());
        listCategoryFull.addAll(categoryDAO.getAll());
        categoryAdapter = new CategoryAdapter(this, listCategory);

        cardViewSearch.setVisibility(View.GONE);

        spinnerSort.setOnItemSelectedListener(onSortChange);
        spinnerOrderBy.setOnItemSelectedListener(onSortChange);

        edtSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                filterList(s.toString());
            }
        });

        ArrayAdapter<CharSequence> searchAdapter = ArrayAdapter.createFromResource(
                this, R.array.search_array, android.R.layout.simple_spinner_item);
        searchAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSearch.setAdapter(searchAdapter);

        ArrayAdapter<CharSequence> sortAdapter = ArrayAdapter.createFromResource(
                this, R.array.category_sort_array, android.R.layout.simple_spinner_item);
        sortAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSort.setAdapter(sortAdapter);

        ArrayAdapter<CharSequence> orderByAdapter = ArrayAdapter.createFromResource(
                this, R.array.orderby_array, android.R.layout.simple_spinner_item);
        orderByAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerOrderBy.setAdapter(orderByAdapter);

        btnAdd.setOnClickListener(v -> {
            Category category = new Category();
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            LayoutInflater inflater = getLayoutInflater();
            View dialogView = inflater.inflate(R.layout.dialog_action_catogory, null);
            builder.setView(dialogView);

            AlertDialog dialog = new AlertDialog.Builder(this)
                    .setView(dialogView)
                    .setTitle(R.string.dialog_title_add_category)
                    .setPositiveButton(R.string.save, null)
                    .setNegativeButton(R.string.cancel, (d, w) -> d.dismiss())
                    .create();

            EditText edtCateName = dialogView.findViewById(R.id.edtCateName);

            dialog.setOnShowListener(dlg -> {
                dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(view -> {
                    if (edtCateName.getText().toString().isEmpty()) {
                        Toast.makeText(this, R.string.err_empty_field, Toast.LENGTH_SHORT).show();
                        edtCateName.requestFocus();
                        return;
                    }
                    category.setName(edtCateName.getText().toString());
                    // Gọi hàm thêm vào database
                    boolean check = categoryDAO.insert(category);
                    if (check) {
                        Toast.makeText(this, R.string.add_category_success, Toast.LENGTH_SHORT).show();
                        refreshData();
                        dialog.dismiss();
                    } else {
                        Toast.makeText(this, R.string.add_category_failed, Toast.LENGTH_SHORT).show();
                    }
                });
            });

            dialog.show();
        });

        ivBack.setOnClickListener(v -> {
            finish();
        });

        ivSearch.setOnClickListener(v -> {
            if (cardViewSearch.getVisibility() == View.VISIBLE) {
                cardViewSearch.setVisibility(View.GONE);
                ivSearch.setImageResource(R.drawable.ic_search);
                filterList("");
            } else {
                cardViewSearch.setVisibility(View.VISIBLE);
                ivSearch.setImageResource(R.drawable.ic_close);
            }
        });

        categoryAdapter.setOnCategoryActionListener((category, action) -> {
            Bundle bundleAccount = new Bundle();
            switch (action) {
                case DELETE:
                    showDeleteConfirmDialog(category);
                    break;
                case EDIT:
                    showEditCategoryDialog(category);

            }
        });
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(categoryAdapter);

        refreshData();
    }

    private void showEditCategoryDialog(Category category) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_action_catogory, null);
        builder.setView(dialogView);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .setTitle(R.string.dialog_title_edit_category)
                .setPositiveButton(R.string.save, null)
                .setNegativeButton(R.string.cancel, (d, w) -> d.dismiss())
                .create();

        EditText edtCateName = dialogView.findViewById(R.id.edtCateName);
        edtCateName.setText(category.getName());

        dialog.setOnShowListener(dlg -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(view -> {
                if (edtCateName.getText().toString().isEmpty()) {
                    Toast.makeText(this, R.string.err_empty_field, Toast.LENGTH_SHORT).show();
                    edtCateName.requestFocus();
                    return;
                }
                category.setName(edtCateName.getText().toString());
                // Gọi hàm thêm vào database
                boolean check = categoryDAO.update(category);
                if (check) {
                    Toast.makeText(this, R.string.edit_category_success, Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                    refreshData();
                } else {
                    Toast.makeText(this, R.string.edit_category_failed, Toast.LENGTH_SHORT).show();
                }
            });
        });

        dialog.show();
    }

    private void mapping() {
        recyclerView = findViewById(R.id.rvCategory);
        btnAdd = findViewById(R.id.btnAdd);
        ivBack = findViewById(R.id.ivBack);
        cardViewSearch = findViewById(R.id.cardViewSearch);
        edtSearch = findViewById(R.id.edtSearch);
        ivSearch = findViewById(R.id.ivSearch);
        tvEmpty = findViewById(R.id.tvEmpty);
        spinnerSearch = findViewById(R.id.spinnerSearch);
        spinnerSort = findViewById(R.id.spinnerSort);
        spinnerOrderBy = findViewById(R.id.spinnerOrderBy);
    }


    private void filterList(String keyword) {
        int selectedIndex = spinnerSearch.getSelectedItemPosition();
        ArrayList<Category> filteredList = new ArrayList<>();

        if (keyword.trim().isEmpty()) {
            filteredList.addAll(listCategoryFull);
        } else {
            for (Category cate : listCategory) {
                if (selectedIndex == 0) { // Theo mã NV
                    if (cate.getId().toLowerCase().contains(keyword.toLowerCase())) {
                        filteredList.add(cate);
                    }
                } else if (selectedIndex == 1) { // Theo tên
                    if (cate.getName().toLowerCase().contains(keyword.toLowerCase())) {
                        filteredList.add(cate);
                    }
                }
            }
        }

        // Cập nhật adapter
        categoryAdapter.updateList(filteredList);
    }

    AdapterView.OnItemSelectedListener onSortChange = new AdapterView.OnItemSelectedListener() {
        @Override
        public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
            applySort();
        }

        @Override
        public void onNothingSelected(AdapterView<?> parent) {
        }
    };

    private void applySort() {
        int sortBy = spinnerSort.getSelectedItemPosition();
        boolean ascending = spinnerOrderBy.getSelectedItemPosition() == 0;

        sortCategory(listCategory, sortBy, ascending);

        // Gọi adapter cập nhật nếu có dùng ListView hoặc RecyclerView
        // adapterList.notifyDataSetChanged();
    }

    private void sortCategory(ArrayList<Category> list, int sortBy, boolean ascending) {
        Comparator<Category> comparator = null;

        switch (sortBy) {
            case 0:
                comparator = Comparator.comparing(Category::getId);
                break;
            case 1:
                comparator = Comparator.comparing(Category::getName);
                break;
        }

        if (comparator != null) {
            if (!ascending) {
                comparator = comparator.reversed();
            }
            Collections.sort(list, comparator);
        }

        categoryAdapter.notifyDataSetChanged();
    }

    private void showDeleteConfirmDialog(Category category) {
        String message = getString(R.string.dialog_msg_delete_category, category.getId()) + "\n\n";
        if(!productDAO.getProductsByCategoryId(category.getId()).isEmpty()) message += getString(R.string.dialog_msg_delete_category_notempty);
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_title_delete_category)
                .setMessage(message)
                .setPositiveButton(R.string.confirm, (dialog, which) -> {
                    boolean success = categoryDAO.delete(category.getId());
                    String resultMsg = success
                            ? getString(R.string.delete_success, category.getId())
                            : getString(R.string.delete_failed);
                    Toast.makeText(this, resultMsg, Toast.LENGTH_SHORT).show();
                    if (success) {
                        refreshData();
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }


    private void refreshData() {
        recyclerView.post(() -> {
            listCategory.clear();
            listCategoryFull.clear();
            listCategory.addAll(categoryDAO.getAll());
            listCategoryFull.addAll(categoryDAO.getAll());
            categoryAdapter.notifyDataSetChanged();

            if (!listCategory.isEmpty()) {
                tvEmpty.setVisibility(View.GONE);
                recyclerView.setVisibility(View.VISIBLE);
            } else {
                tvEmpty.setVisibility(View.VISIBLE);
                recyclerView.setVisibility(View.GONE);
            }
        });
    }
}