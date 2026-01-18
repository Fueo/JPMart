package com.example.mob2041_assignment;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.mob2041_assignment.DAO.ReceiptDAO;
import com.example.mob2041_assignment.model.Receipt;

import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class IncomeFragment extends Fragment {
    EditText edtDateStart, edtDateEnd;
    Button btnReset, btnStatistic;
    TextView tvStatisticResult;
    ReceiptDAO receiptDAO;
    View view;
    ArrayList<Receipt> listReceipt = new ArrayList();

    public IncomeFragment() {

    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.fragment_income, container, false);
        mapping();

        tvStatisticResult.setVisibility(View.INVISIBLE);

        btnStatistic.setOnClickListener(v -> {
            if (validateDate()) {
                tvStatisticResult.setVisibility(View.VISIBLE);

                String startDateStr = edtDateStart.getText().toString().trim();
                String endDateStr = edtDateEnd.getText().toString().trim();
                double sum = receiptDAO.getTotalBetweenDates(startDateStr, endDateStr);

                if (sum > 0) {
                    String result = view.getResources().getString(R.string.revenue_report_range, startDateStr, endDateStr, formatCurrency(sum));
                    tvStatisticResult.setText(result);
                }
                else {
                    tvStatisticResult.setText(view.getResources().getString(R.string.empty_data));
                }

            }
            else {
                tvStatisticResult.setVisibility(View.INVISIBLE);
            }

        });
        btnReset.setOnClickListener(v -> {
            edtDateStart.setText(null);
            edtDateEnd.setText(null);
            tvStatisticResult.setVisibility(View.INVISIBLE);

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
        tvStatisticResult = view.findViewById(R.id.tvStatisticResult);
        receiptDAO = new ReceiptDAO(view.getContext());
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
