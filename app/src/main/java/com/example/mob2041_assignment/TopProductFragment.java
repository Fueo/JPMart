package com.example.mob2041_assignment;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.InputType;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mob2041_assignment.DAO.CustomerDAO;
import com.example.mob2041_assignment.DAO.ProductDAO;
import com.example.mob2041_assignment.DAO.ReceiptDAO;
import com.example.mob2041_assignment.DAO.ReceiptDetailDAO;
import com.example.mob2041_assignment.adapter.TopCustomerAdapter;
import com.example.mob2041_assignment.adapter.TopProductAdapter;
import com.example.mob2041_assignment.model.Customer;
import com.example.mob2041_assignment.model.Product;
import com.example.mob2041_assignment.model.Receipt;

import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class TopProductFragment extends Fragment {
    EditText edtDateStart, edtDateEnd;
    Button btnReset, btnStatistic;
    TextView tvResult;
    Spinner spnNumber;
    ReceiptDetailDAO receiptDetailDAO;
    ReceiptDAO receiptDAO;
    ProductDAO productDAO;
    TopProductAdapter topProductAdapter;
    RecyclerView rvResults;
    View view;
    ArrayList<Receipt> listReceipt = new ArrayList();
    ArrayList<String> listTopProductId = new ArrayList();


    public TopProductFragment() {

    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.fragment_topcustomer, container, false);
        mapping();

        tvResult.setVisibility(View.INVISIBLE);
        rvResults.setVisibility(View.INVISIBLE);
        ArrayList<Integer> quantityList = new ArrayList<>();
        for (int i = 1; i <= productDAO.getAllProducts().size(); i++) {
            quantityList.add(i);
        }
        ArrayAdapter<Integer> adapter = new ArrayAdapter<>(
                view.getContext(),
                android.R.layout.simple_spinner_item,
                quantityList
        );

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        spnNumber.setAdapter(adapter);

        btnStatistic.setOnClickListener(v -> {
            if (validateDate()) {
                tvResult.setVisibility(View.GONE);

                String startDateStr = edtDateStart.getText().toString().trim();
                String endDateStr = edtDateEnd.getText().toString().trim();
                int limit = spnNumber.getSelectedItemPosition() + 1;

                listTopProductId = receiptDetailDAO.getTopProducts(startDateStr, endDateStr, limit);
                if (!listTopProductId.isEmpty()) {
                    tvResult.setVisibility(View.GONE);
                    rvResults.setVisibility(View.VISIBLE);
                    ArrayList<Product> listProduct = new ArrayList<>();

                    for (String productId : listTopProductId) {
                        listProduct.add(productDAO.getProductById(productId));
                    }

                    topProductAdapter = new TopProductAdapter(getContext(), listProduct);
                    rvResults.setLayoutManager(new LinearLayoutManager(getContext()));
                    rvResults.setAdapter(topProductAdapter);
                }
                else {
                    tvResult.setVisibility(View.VISIBLE);
                    rvResults.setVisibility(View.GONE);
                }
            }
            else {
                tvResult.setVisibility(View.INVISIBLE);
                rvResults.setVisibility(View.INVISIBLE);
            }

        });
        btnReset.setOnClickListener(v -> {
            edtDateStart.setText(null);
            edtDateEnd.setText(null);
            tvResult.setVisibility(View.INVISIBLE);
            rvResults.setVisibility(View.INVISIBLE);
        });

        setupDatePickerForEditText(edtDateStart);
        setupDatePickerForEditText(edtDateEnd);

        return view;
    }

    private boolean validateDate() {
        String startDateStr = edtDateStart.getText().toString().trim();
        String endDateStr = edtDateEnd.getText().toString().trim();

        if (startDateStr.isEmpty() || endDateStr.isEmpty()) {
            Toast.makeText(edtDateStart.getContext(), view.getResources().getString(R.string.err_empty_date), Toast.LENGTH_SHORT).show();
            return false;
        }

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        try {
            Date startDate = sdf.parse(startDateStr);
            Date endDate = sdf.parse(endDateStr);

            if (endDate.before(startDate)) {
                Toast.makeText(edtDateStart.getContext(), view.getResources().getString(R.string.err_end_before_start), Toast.LENGTH_SHORT).show();
                return false;
            }

        } catch (ParseException e) {
            Toast.makeText(edtDateStart.getContext(), view.getResources().getString(R.string.err_invalid_date_format), Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }

    private void mapping() {
        edtDateStart = view.findViewById(R.id.edtDateStart);
        edtDateEnd = view.findViewById(R.id.edtDateEnd);
        btnReset = view.findViewById(R.id.btnReset);
        btnStatistic = view.findViewById(R.id.btnStatistic);
        tvResult = view.findViewById(R.id.tvResult);
        rvResults = view.findViewById(R.id.rvResults);
        spnNumber = view.findViewById(R.id.spnNumber);
        receiptDAO = new ReceiptDAO(view.getContext());
        productDAO = new ProductDAO(view.getContext());
        receiptDetailDAO = new ReceiptDetailDAO(view.getContext());
    }

    private void setupDatePickerForEditText(EditText editText) {
        editText.setInputType(InputType.TYPE_NULL); // Tắt bàn phím
        editText.setFocusable(false); // Không cho nhập trực tiếp

        editText.setOnClickListener(v -> {
            final Calendar calendar = Calendar.getInstance();
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(
                    v.getContext(), // context của view
                    (view, selectedYear, selectedMonth, selectedDay) -> {
                        String date = String.format(Locale.getDefault(), "%02d/%02d/%d",
                                selectedDay, selectedMonth + 1, selectedYear);
                        editText.setText(date);
                    },
                    year, month, day
            );

            datePickerDialog.show();
        });
    }

    public static String formatCurrency(double amount) {
        DecimalFormat formatter = new DecimalFormat("#,###");
        return formatter.format(amount);
    }
}
