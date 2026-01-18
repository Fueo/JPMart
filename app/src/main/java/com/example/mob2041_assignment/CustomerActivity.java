package com.example.mob2041_assignment;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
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

import com.example.mob2041_assignment.DAO.CustomerDAO;
import com.example.mob2041_assignment.DAO.EmployeeDAO;
import com.example.mob2041_assignment.adapter.CustomerAdapter;
import com.example.mob2041_assignment.model.Customer;
import com.example.mob2041_assignment.model.Employee;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

public class CustomerActivity extends AppCompatActivity {
    RecyclerView recyclerView;
    CustomerDAO customerDAO;
    TextView tvEmpty, btnAdd;
    CardView cardViewSearch;
    ImageView ivBack, ivSearch;
    Bundle bundleCustomer;
    EditText edtSearch;
    Spinner spinnerSearch, spinnerSort, spinnerOrderBy;
    CustomerAdapter customerAdapter;
    ArrayList<Customer> listCustomer = new ArrayList<>();
    ArrayList<Customer> listCustomerFull = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_customer);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        customerDAO = new CustomerDAO(this);

        mapping();
        refreshData();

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
                this, R.array.customer_sort_array, android.R.layout.simple_spinner_item);
        sortAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSort.setAdapter(sortAdapter);

        ArrayAdapter<CharSequence> orderByAdapter = ArrayAdapter.createFromResource(
                this, R.array.orderby_array, android.R.layout.simple_spinner_item);
        orderByAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerOrderBy.setAdapter(orderByAdapter);

        btnAdd.setOnClickListener(v -> {
            startActivity(new Intent(this, AddCustomerActivity.class));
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

        customerAdapter = new CustomerAdapter(this, listCustomer);

        customerAdapter.setOnCustomerActionListener((customer, action) -> {
            Bundle bundleAccount = new Bundle();
            switch (action) {
                case DELETE:
                    showDeleteConfirmDialog(customer);
                    break;
                case EDIT:
                    Intent editIntent = new Intent(this, EditCustomerActivity.class);
                    bundleCustomer = new Bundle();
                    bundleCustomer.putSerializable("Customer", customer);
                    editIntent.putExtras(bundleCustomer);
                    startActivity(editIntent);
                    break;
            }
        });
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(customerAdapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshData();
    }

    private void mapping() {
        recyclerView = findViewById(R.id.rvCustomer);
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

    private void showDeleteConfirmDialog(Customer customer) {
        String message = getString(R.string.dialog_msg_delete_customer, customer.getId());

        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_title_delete_customer)
                .setMessage(message)
                .setPositiveButton(R.string.confirm, (dialog, which) -> {

                    boolean success = customerDAO.delete(customer.getId());
                    String resultMsg = success
                            ? getString(R.string.delete_success, customer.getId())
                            : getString(R.string.delete_failed);
                    Toast.makeText(this, resultMsg, Toast.LENGTH_SHORT).show();
                    if (success) {
                        refreshData();
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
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

        sortCustomers(listCustomer, sortBy, ascending);

        // Gọi adapter cập nhật nếu có dùng ListView hoặc RecyclerView
        // adapterList.notifyDataSetChanged();
    }

    private void sortCustomers(ArrayList<Customer> list, int sortBy, boolean ascending) {
        Comparator<Customer> comparator = null;

        switch (sortBy) {
            case 0:
                comparator = Comparator.comparing(Customer::getId);
                break;
            case 1:
                comparator = Comparator.comparing(Customer::getName);
                break;
        }

        if (comparator != null) {
            if (!ascending) {
                comparator = comparator.reversed();
            }
            Collections.sort(list, comparator);
        }

        customerAdapter.notifyDataSetChanged();
    }

    private void filterList(String keyword) {
        int selectedIndex = spinnerSearch.getSelectedItemPosition();
        ArrayList<Customer> filteredList = new ArrayList<>();

        if (keyword.trim().isEmpty()) {
            // Khôi phục toàn bộ danh sách nếu không có từ khóa
            filteredList.addAll(listCustomerFull);
        } else {
            for (Customer cus : listCustomer) {
                if (selectedIndex == 0) { // Theo mã NV
                    if (cus.getId().toLowerCase().contains(keyword.toLowerCase())) {
                        filteredList.add(cus);
                    }
                } else if (selectedIndex == 1) { // Theo tên
                    if (cus.getName().toLowerCase().contains(keyword.toLowerCase())) {
                        filteredList.add(cus);
                    }
                }
            }
        }

        customerAdapter.updateList(filteredList);
    }

    private void refreshData() {
        recyclerView.post(() -> {
            listCustomer.clear();
            listCustomerFull.clear();
            listCustomer.addAll(customerDAO.getAll());
            listCustomerFull.addAll(customerDAO.getAll());
            customerAdapter.notifyDataSetChanged();

            if (!listCustomer.isEmpty()) {
                tvEmpty.setVisibility(View.GONE);
                recyclerView.setVisibility(View.VISIBLE);
            } else {
                tvEmpty.setVisibility(View.VISIBLE);
                recyclerView.setVisibility(View.GONE);
            }
        });
    }


}