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
import android.widget.Button;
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

import com.example.mob2041_assignment.DAO.EmployeeDAO;
import com.example.mob2041_assignment.adapter.EmployeeAdapter;
import com.example.mob2041_assignment.model.Category;
import com.example.mob2041_assignment.model.Employee;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

public class EmployeeActivity extends AppCompatActivity {
    RecyclerView recyclerView;
    EmployeeDAO employeeDAO;
    TextView tvEmpty, btnAdd;
    CardView cardViewSearch;
    ImageView ivBack, ivSearch;
    EditText edtSearch;
    Spinner spinnerSearch, spinnerSort, spinnerOrderBy;
    EmployeeAdapter employeeAdapter;
    ArrayList<Employee> listEmployee = new ArrayList<>();
    ArrayList<Employee> listEmployeeFull = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_employee);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        employeeDAO = new EmployeeDAO(this);
        listEmployee.addAll(employeeDAO.getAll());
        listEmployeeFull.addAll(employeeDAO.getAll());

        mapping();

        cardViewSearch.setVisibility(View.GONE);

        spinnerSort.setOnItemSelectedListener(onSortChange);
        spinnerOrderBy.setOnItemSelectedListener(onSortChange);

        edtSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override public void afterTextChanged(Editable s) {
                filterList(s.toString());
            }
        });

        ArrayAdapter<CharSequence> searchAdapter = ArrayAdapter.createFromResource(
                this, R.array.search_array, android.R.layout.simple_spinner_item);
        searchAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSearch.setAdapter(searchAdapter);

        ArrayAdapter<CharSequence> sortAdapter = ArrayAdapter.createFromResource(
                this, R.array.employee_sort_array, android.R.layout.simple_spinner_item);
        sortAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSort.setAdapter(sortAdapter);

        ArrayAdapter<CharSequence> orderByAdapter = ArrayAdapter.createFromResource(
                this, R.array.orderby_array, android.R.layout.simple_spinner_item);
        orderByAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerOrderBy.setAdapter(orderByAdapter);

        btnAdd.setOnClickListener(v -> {
            startActivity(new Intent(this, AddEmployeeActivity.class));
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

        employeeAdapter = new EmployeeAdapter(this, listEmployee);

        employeeAdapter.setOnEmployeeActionListener((employee, action) -> {
            Bundle bundleAccount = new Bundle();
            switch (action) {
                case DELETE:
                    showDeleteConfirmDialog(employee);
                    break;
                case EDIT:
                    Intent editIntent = new Intent(this, EditEmployeeActivity.class);
                    bundleAccount = new Bundle();
                    bundleAccount.putSerializable("Account", employee);
                    editIntent.putExtras(bundleAccount);
                    startActivity(editIntent);
                    break;
                case VIEW:
                    Intent viewIntent = new Intent(this, ViewEmployeeActivity.class);
                    bundleAccount = new Bundle();
                    bundleAccount.putSerializable("Account", employee);
                    viewIntent.putExtras(bundleAccount);
                    startActivity(viewIntent);
                    break;
            }
        });
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(employeeAdapter);
    }

    private void mapping() {
        recyclerView = findViewById(R.id.rvEmployees);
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

    private void showDeleteConfirmDialog(Employee employee) {
        String message = getString(R.string.dialog_msg_delete, employee.getEmployeeId());

        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_title_delete)
                .setMessage(message)
                .setPositiveButton(R.string.confirm, (dialog, which) -> {
                    SharedPreferences sharedPreferences = getSharedPreferences("USER_LOGGED", MODE_PRIVATE);
                    String userId = sharedPreferences.getString("accountId", "NV001");
                    if (!userId.equals(employee.getEmployeeId())) {
                        boolean success = employeeDAO.delete(employee.getEmployeeId());
                        String resultMsg = success
                                ? getString(R.string.delete_success, employee.getEmployeeId())
                                : getString(R.string.delete_failed);
                        Toast.makeText(this, resultMsg, Toast.LENGTH_SHORT).show();
                        if (success) {
                            refreshData();
                        }
                    }
                    else {
                        Toast.makeText(this, R.string.err_delete_youraccount, Toast.LENGTH_SHORT).show();
                        return;
                    }

                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshData();
    }

    private void refreshData() {
        recyclerView.post(() -> {
            listEmployee.clear();
            listEmployeeFull.clear();
            listEmployee.addAll(employeeDAO.getAll());
            listEmployeeFull.addAll(employeeDAO.getAll());
            employeeAdapter.notifyDataSetChanged();

            if (!listEmployee.isEmpty()) {
                tvEmpty.setVisibility(View.GONE);
                recyclerView.setVisibility(View.VISIBLE);
            } else {
                tvEmpty.setVisibility(View.VISIBLE);
                recyclerView.setVisibility(View.GONE);
            }
        });
    }

    private void applySort() {
        int sortBy = spinnerSort.getSelectedItemPosition();
        boolean ascending = spinnerOrderBy.getSelectedItemPosition() == 0;

        sortEmployees(listEmployee, sortBy, ascending);

        // Gọi adapter cập nhật nếu có dùng ListView hoặc RecyclerView
        // adapterList.notifyDataSetChanged();
    }

    private void sortEmployees(ArrayList<Employee> list, int sortBy, boolean ascending) {
        Comparator<Employee> comparator = null;

        switch (sortBy) {
            case 0:
                comparator = Comparator.comparing(Employee::getEmployeeId);
                break;
            case 1:
                comparator = Comparator.comparing(Employee::getName);
                break;
            case 2:
                comparator = Comparator.comparingDouble(Employee::getSalary);
                break;
            case 3:
                comparator = Comparator.comparingInt(Employee::getRole);
                break;
        }

        if (comparator != null) {
            if (!ascending) {
                comparator = comparator.reversed();
            }
            Collections.sort(list, comparator);
        }

        employeeAdapter.notifyDataSetChanged();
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

    private void filterList(String keyword) {
        int selectedIndex = spinnerSearch.getSelectedItemPosition();
        ArrayList<Employee> filteredList = new ArrayList<>();

        if (keyword.trim().isEmpty()) {
            // Khôi phục toàn bộ danh sách nếu không có từ khóa
            filteredList.addAll(listEmployeeFull);
        }
        else {
            for (Employee emp : listEmployee) {
                if (selectedIndex == 0) { // Theo mã NV
                    if (emp.getEmployeeId().toLowerCase().contains(keyword.toLowerCase())) {
                        filteredList.add(emp);
                    }
                } else if (selectedIndex == 1) { // Theo tên
                    if (emp.getName().toLowerCase().contains(keyword.toLowerCase())) {
                        filteredList.add(emp);
                    }
                }
            }
        }

        // Cập nhật adapter
        employeeAdapter.updateList(filteredList);
    }
}