package com.example.mob2041_assignment;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mob2041_assignment.DAO.CartDAO;
import com.example.mob2041_assignment.DAO.CustomerDAO;
import com.example.mob2041_assignment.DAO.EmployeeDAO;
import com.example.mob2041_assignment.DAO.NotificationDAO;
import com.example.mob2041_assignment.DAO.NotificationEmployeeDAO;
import com.example.mob2041_assignment.DAO.ProductDAO;
import com.example.mob2041_assignment.DAO.ReceiptDAO;
import com.example.mob2041_assignment.DAO.ReceiptDetailDAO;
import com.example.mob2041_assignment.adapter.CartAdapter;
import com.example.mob2041_assignment.model.Cart;
import com.example.mob2041_assignment.model.Category;
import com.example.mob2041_assignment.model.Customer;
import com.example.mob2041_assignment.model.Employee;
import com.example.mob2041_assignment.model.Notification;
import com.example.mob2041_assignment.model.Product;
import com.example.mob2041_assignment.model.Receipt;
import com.example.mob2041_assignment.model.ReceiptDetail;

import java.lang.reflect.Array;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class CartActivity extends AppCompatActivity {
    RecyclerView recyclerView;
    CartDAO cartDAO;
    CustomerDAO customerDAO;
    ReceiptDAO receiptDAO;
    ReceiptDetailDAO receiptDetailDAO;
    NotificationDAO notificationDAO;
    NotificationEmployeeDAO notificationEmployeeDAO;
    ProductDAO productDAO;
    EmployeeDAO employeeDAO;
    ImageView ivBack, ivClearAll;
    ArrayList<Customer> listCustomer = new ArrayList<>();
    ArrayList<String> listCustomerSpinner = new ArrayList<>();
    Spinner spinnerCustomer;
    TextView tvEmpty, tvSum, tvCheckout;
    ArrayList<Cart> cartList = new ArrayList<>();
    CartAdapter cartAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_cart);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        mapping();
        refreshData();

        cartAdapter = new CartAdapter(this, cartList, () -> {
            refreshData();
            // callback khi giỏ hàng thay đổi (ví dụ cập nhật tổng tiền)
            tvSum.setText(formatPrice(cartAdapter.getAllSum()));
        });


        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(cartAdapter);

        tvCheckout.setOnClickListener(v -> {
            showDialogCheckout();
        });

        ivBack.setOnClickListener(v -> {
            finish();
        });

        ivClearAll.setOnClickListener(v -> {
            showDeleteAllConfirmDialog();
        });
        setupCustomerSpinner();
    }

    private void showDialogCheckout() {
        String message = getString(R.string.dialog_msg_checkout);

        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_title_checkout)
                .setMessage(message)
                .setPositiveButton(R.string.confirm, (dialog, which) -> {
                    SharedPreferences prefs = getSharedPreferences("USER_LOGGED", MODE_PRIVATE);
                    String userId = prefs.getString("accountId", "NV001");

                    String createAt = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());
                    double sum = cartAdapter.getAllSum();
                    Employee employee = employeeDAO.getByAccountId(userId);
                    Customer customer;
                    if (!listCustomer.isEmpty()) {
                        customer = listCustomer.get(spinnerCustomer.getSelectedItemPosition());
                    }
                    else {
                        Toast.makeText(this, R.string.err_empty_customer, Toast.LENGTH_SHORT).show();
                        return;
                    }

                    Receipt receipt = new Receipt(createAt, sum, employee, customer);
                    boolean success = receiptDAO.insertReceipt(receipt);
                    if (!success) {
                        Toast.makeText(this, R.string.add_receipt_failed, Toast.LENGTH_SHORT).show();
                        return;
                    }
                    for (Cart cart : cartList) {
                        Product product = productDAO.getProductById(cart.getProductId());
                        ReceiptDetail detail = new ReceiptDetail();
                        detail.setReceiptId(receipt.getId());
                        detail.setProductId(cart.getProductId());
                        detail.setQuantity(cart.getQuantity());
                        int newQuantity = product.getQuantity() - cart.getQuantity();
                        if (newQuantity == 0) {
                            ArrayList<String> listEmpID = new ArrayList<>();
                            for (Employee emp : employeeDAO.getAll()) {
                                listEmpID.add(emp.getEmployeeId());
                            }
                            boolean check = notificationDAO.insertNotification(1, product.getName(), createAt, listEmpID);
                        }
                        productDAO.updateQuantity(product.getId(),newQuantity);
                        detail.setPrice(cart.getQuantity() * product.getPrice());
                        boolean detailInserted = receiptDetailDAO.insertReceiptDetail(detail);

                        if (!detailInserted) {
                            Toast.makeText(this, R.string.add_receipt_failed, Toast.LENGTH_SHORT    ).show();
                            return;
                        }
                    }

                    Toast.makeText(this, R.string.add_receipt_success, Toast.LENGTH_SHORT).show();
                    cartDAO.clearCart();
                    finish();
                    return;
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void setupCustomerSpinner() {
        listCustomer.addAll(customerDAO.getAll());
        if (listCustomer.isEmpty()) {
            listCustomerSpinner.add(getString(R.string.empty));
        } else {
            for (Customer cus : listCustomer) {
                listCustomerSpinner.add(cus.getName() + " - " + cus.getNumber());
            }
        }


        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, listCustomerSpinner);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCustomer.setAdapter(adapter);
    }

    private void mapping() {
        recyclerView = findViewById(R.id.rvCart);
        cartDAO = new CartDAO(this);
        customerDAO = new CustomerDAO(this);
        receiptDAO = new ReceiptDAO(this);
        receiptDetailDAO = new ReceiptDetailDAO(this);
        productDAO = new ProductDAO(this);
        employeeDAO = new EmployeeDAO(this);
        notificationEmployeeDAO = new NotificationEmployeeDAO(this);
        notificationDAO = new NotificationDAO(this);
        tvEmpty = findViewById(R.id.tvEmpty);
        tvSum = findViewById(R.id.tvSum);
        ivBack = findViewById(R.id.ivBack);
        tvCheckout = findViewById(R.id.tvCheckout);
        ivClearAll = findViewById(R.id.ivClearAll);
        spinnerCustomer = findViewById(R.id.spinnerCustomer);
    }

    private void refreshData() {
        recyclerView.post(() -> {
            cartList.clear();
            cartList.addAll(cartDAO.getAll());
            tvSum.setText(formatPrice(cartAdapter.getAllSum()));
            cartAdapter.notifyDataSetChanged();

            if (!cartList.isEmpty()) {
                recyclerView.setVisibility(View.VISIBLE);
                tvEmpty.setVisibility(View.GONE);
            } else {
                tvEmpty.setVisibility(View.VISIBLE);
                recyclerView.setVisibility(View.GONE);
            }
        });
    }

    private String formatPrice(double price) {
        return new DecimalFormat("#,###").format(price) + "đ";
    }

    private void showDeleteAllConfirmDialog() {
        String message = getString(R.string.dialog_msg_delete_allcart);

        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_title_delete_allcart)
                .setMessage(message)
                .setPositiveButton(R.string.confirm, (dialog, which) -> {
                    boolean success = cartDAO.clearCart();
                    String resultMsg = success
                            ? getString(R.string.delete_allcart_success)
                            : getString(R.string.delete_failed);
                    Toast.makeText(this, resultMsg, Toast.LENGTH_SHORT).show();
                    if (success) {
                        refreshData();
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}