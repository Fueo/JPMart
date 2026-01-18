package com.example.mob2041_assignment;

import android.app.AlertDialog;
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
import com.example.mob2041_assignment.DAO.ReceiptDAO;
import com.example.mob2041_assignment.adapter.EmployeeAdapter;
import com.example.mob2041_assignment.adapter.ReceiptAdapter;
import com.example.mob2041_assignment.model.Employee;
import com.example.mob2041_assignment.model.Receipt;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

public class ReceiptActivity extends AppCompatActivity {
    RecyclerView rvReceipt;
    ReceiptDAO receiptDAO;
    TextView tvEmpty;
    CardView cardViewSearch;
    ImageView ivBack, ivSearch;
    EditText edtSearch;
    Spinner spinnerSearch, spinnerSort, spinnerOrderBy;
    ReceiptAdapter receiptAdapter;
    ArrayList<Receipt> listReceipt = new ArrayList<>();
    ArrayList<Receipt> listReceiptFull = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_receipt);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        mapping();
        refreshData();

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
                this, R.array.receipt_search_array, android.R.layout.simple_spinner_item);
        searchAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSearch.setAdapter(searchAdapter);

        ArrayAdapter<CharSequence> sortAdapter = ArrayAdapter.createFromResource(
                this, R.array.receipt_sort_array, android.R.layout.simple_spinner_item);
        sortAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSort.setAdapter(sortAdapter);

        ArrayAdapter<CharSequence> orderByAdapter = ArrayAdapter.createFromResource(
                this, R.array.orderby_array, android.R.layout.simple_spinner_item);
        orderByAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerOrderBy.setAdapter(orderByAdapter);

        rvReceipt.setLayoutManager(new LinearLayoutManager(this));
        receiptAdapter = new ReceiptAdapter(this, listReceipt);
        receiptAdapter.setListener(new ReceiptAdapter.onReceiptListener() {
            @Override
            public void onAction(Receipt receipt) {
                showDeleteConfirmDialog(receipt);
            }
        });
        rvReceipt.setAdapter(receiptAdapter);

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
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshData();
    }

    private void mapping() {
        rvReceipt = findViewById(R.id.rvReceipt);
        ivBack = findViewById(R.id.ivBack);
        cardViewSearch = findViewById(R.id.cardViewSearch);
        edtSearch = findViewById(R.id.edtSearch);
        ivSearch = findViewById(R.id.ivSearch);
        tvEmpty = findViewById(R.id.tvEmpty);
        spinnerSearch = findViewById(R.id.spinnerSearch);
        spinnerSort = findViewById(R.id.spinnerSort);
        spinnerOrderBy = findViewById(R.id.spinnerOrderBy);
        receiptDAO = new ReceiptDAO(this);
    }

    private void refreshData() {
        rvReceipt.post(() -> {
            listReceipt.clear();
            listReceiptFull.clear();
            listReceipt.addAll(receiptDAO.getAllReceipts());
            listReceiptFull.addAll(receiptDAO.getAllReceipts());
            receiptAdapter.notifyDataSetChanged();

            if (!listReceipt.isEmpty()) {
                tvEmpty.setVisibility(View.GONE);
                rvReceipt.setVisibility(View.VISIBLE);
            } else {
                tvEmpty.setVisibility(View.VISIBLE);
                rvReceipt.setVisibility(View.GONE);
            }
        });
    }

    private void showDeleteConfirmDialog(Receipt receipt) {
        String message = getString(R.string.dialog_msg_delete_receipt, receipt.getId());

        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_title_delete_receipt)
                .setMessage(message)
                .setPositiveButton(R.string.confirm, (dialog, which) -> {

                    boolean success = receiptDAO.deleteReceiptById(receipt.getId());
                    String resultMsg = success
                            ? getString(R.string.delete_success, receipt.getId())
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

        sortReceipt(listReceipt, sortBy, ascending);

        // Gọi adapter cập nhật nếu có dùng ListView hoặc RecyclerView
        // adapterList.notifyDataSetChanged();
    }

    private void sortReceipt(ArrayList<Receipt> list, int sortBy, boolean ascending) {
        Comparator<Receipt> comparator = null;

        switch (sortBy) {
            case 0:
                comparator = Comparator.comparing(Receipt::getId);
                break;
            case 1:
                comparator = Comparator.comparing(Receipt::getCreateAt);
                break;
            case 2:
                comparator = Comparator.comparingDouble(Receipt::getSum);
                break;
        }

        if (comparator != null) {
            if (!ascending) {
                comparator = comparator.reversed();
            }
            Collections.sort(list, comparator);
        }

        receiptAdapter.notifyDataSetChanged();
    }

    private void filterList(String keyword) {
        int selectedIndex = spinnerSearch.getSelectedItemPosition();
        ArrayList<Receipt> filteredList = new ArrayList<>();

        if (keyword.trim().isEmpty()) {
            // Khôi phục toàn bộ danh sách nếu không có từ khóa
            filteredList.addAll(listReceiptFull);
        }
        else {
            for (Receipt receipt : listReceiptFull) {
                if (selectedIndex == 0) { // Theo mã HD
                    if (receipt.getId().toLowerCase().contains(keyword.toLowerCase())) {
                        filteredList.add(receipt);
                    }
                }
                else if (selectedIndex == 1) { // Theo tên KH
                    if (receipt.getCustomer().getName().toLowerCase().contains(keyword.toLowerCase())) {
                        filteredList.add(receipt);
                    }
                }
                else if (selectedIndex == 2) { // Theo tên NV
                    if (receipt.getEmployee().getName().toLowerCase().contains(keyword.toLowerCase())) {
                        filteredList.add(receipt);
                    }
                }
            }
        }

        // Cập nhật adapter
        receiptAdapter.updateList(filteredList);
    }
}