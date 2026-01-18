package com.example.mob2041_assignment;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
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

import com.example.mob2041_assignment.DAO.CartDAO;
import com.example.mob2041_assignment.DAO.CustomerDAO;
import com.example.mob2041_assignment.DAO.ProductDAO;
import com.example.mob2041_assignment.adapter.CustomerAdapter;
import com.example.mob2041_assignment.adapter.ProductAdapter;
import com.example.mob2041_assignment.model.Cart;
import com.example.mob2041_assignment.model.Customer;
import com.example.mob2041_assignment.model.Product;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

public class ProductActivity extends AppCompatActivity {
    RecyclerView recyclerView;
    ProductDAO productDAO;
    CartDAO cartDAO;
    TextView tvEmpty, btnAdd, tvCartBadge;
    LinearLayout layoutCart;
    CardView cardViewSearch;
    ImageView ivBack, ivSearch;
    Bundle bundleProduct;
    EditText edtSearch;
    Spinner spinnerSearch, spinnerSort, spinnerOrderBy;
    ProductAdapter productAdapter;
    ArrayList<Product> listProduct = new ArrayList<>();
    ArrayList<Product> listProductFull = new ArrayList<>();
    ArrayList<Cart> listCart = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_product);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        productDAO = new ProductDAO(this);
        cartDAO = new CartDAO(this);


        mapping();
        refreshData();
        updateBadge();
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

        productAdapter = new ProductAdapter(this, listProduct);

        productAdapter.setListener((product, action) -> {
            bundleProduct = new Bundle();
            switch (action) {
                case DELETE:
                    showDeleteConfirmDialog(product);
                    break;
                case EDIT:
                    Intent editIntent = new Intent(this, EditProductActivity.class);
                    bundleProduct = new Bundle();
                    bundleProduct.putSerializable("Product", product);
                    editIntent.putExtras(bundleProduct);
                    startActivity(editIntent);
                    break;
                case CART: {
                    Cart cart = new Cart(product.getId(), 1);

                    if (cartDAO.isProductInCart(product.getId())) {
                        if (cartDAO.getCartByProductId(product.getId()).getQuantity() >= product.getQuantity()) {
                            Toast.makeText(this, getString(R.string.err_maximum_quantity), Toast.LENGTH_SHORT).show();
                            return;
                        }
                    }

                    boolean check = cartDAO.insertCart(cart);
                    if (check) {
                        updateBadge();
                        Toast.makeText(this, getString(R.string.add_cart_success), Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, getString(R.string.add_cart_failed), Toast.LENGTH_SHORT).show();
                    }

                }
            }
        });
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(productAdapter);

        ArrayAdapter<CharSequence> searchAdapter = ArrayAdapter.createFromResource(
                this, R.array.product_search_array, android.R.layout.simple_spinner_item);
        searchAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSearch.setAdapter(searchAdapter);

        ArrayAdapter<CharSequence> sortAdapter = ArrayAdapter.createFromResource(
                this, R.array.product_sort_array, android.R.layout.simple_spinner_item);
        sortAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSort.setAdapter(sortAdapter);

        ArrayAdapter<CharSequence> orderByAdapter = ArrayAdapter.createFromResource(
                this, R.array.orderby_array, android.R.layout.simple_spinner_item);
        orderByAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerOrderBy.setAdapter(orderByAdapter);

        btnAdd.setOnClickListener(v -> {
            startActivity(new Intent(this, AddProductActivity.class));
        });

        ivBack.setOnClickListener(v -> {
            finish();
        });

        layoutCart.setOnClickListener(v -> {
            startActivity(new Intent(this, CartActivity.class));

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

    private void updateBadge() {
        listCart.clear();
        listCart.addAll(cartDAO.getAll());
        if (listCart.isEmpty()) {
            tvCartBadge.setVisibility(View.GONE);
        } else {
            tvCartBadge.setVisibility(View.VISIBLE);
            tvCartBadge.setText(String.valueOf(listCart.size()));
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshData();
        updateBadge();
    }

    private void mapping() {
        recyclerView = findViewById(R.id.rvProduct);
        btnAdd = findViewById(R.id.btnAdd);
        ivBack = findViewById(R.id.ivBack);
        cardViewSearch = findViewById(R.id.cardViewSearch);
        edtSearch = findViewById(R.id.edtSearch);
        ivSearch = findViewById(R.id.ivSearch);
        tvEmpty = findViewById(R.id.tvEmpty);
        spinnerSearch = findViewById(R.id.spinnerSearch);
        spinnerSort = findViewById(R.id.spinnerSort);
        spinnerOrderBy = findViewById(R.id.spinnerOrderBy);
        tvCartBadge = findViewById(R.id.tvCartBadge);
        layoutCart = findViewById(R.id.layoutCart);
    }

    private void refreshData() {
        recyclerView.post(() -> {
            listProduct.clear();
            listProductFull.clear();
            listProduct.addAll(productDAO.getAllProducts());
            listProductFull.addAll(productDAO.getAllProducts());
            productAdapter.notifyDataSetChanged();

            if (!listProduct.isEmpty()) {
                tvEmpty.setVisibility(View.GONE);
                recyclerView.setVisibility(View.VISIBLE);
            } else {
                tvEmpty.setVisibility(View.VISIBLE);
                recyclerView.setVisibility(View.GONE);
            }
        });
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

        sortProducts(listProduct, sortBy, ascending);

        // Gọi adapter cập nhật nếu có dùng ListView hoặc RecyclerView
        // adapterList.notifyDataSetChanged();
    }

    private void sortProducts(ArrayList<Product> list, int sortBy, boolean ascending) {
        Comparator<Product> comparator = null;

        switch (sortBy) {
            case 0:
                comparator = Comparator.comparing(Product::getId);
                break;
            case 1:
                comparator = Comparator.comparing(Product::getName);
                break;
            case 2:
                comparator = Comparator.comparing(product -> product.getCategory().getId());
                break;
        }

        if (comparator != null) {
            if (!ascending) {
                comparator = comparator.reversed();
            }
            Collections.sort(list, comparator);
        }

        productAdapter.notifyDataSetChanged();
    }

    private void filterList(String keyword) {
        int selectedIndex = spinnerSearch.getSelectedItemPosition();
        ArrayList<Product> filteredList = new ArrayList<>();

        if (keyword.trim().isEmpty()) {
            // Khôi phục toàn bộ danh sách nếu không có từ khóa
            filteredList.addAll(listProductFull);
        } else {
            for (Product prod : listProductFull) {
                if (selectedIndex == 0) { // Theo mã NV
                    if (prod.getId().toLowerCase().contains(keyword.toLowerCase())) {
                        filteredList.add(prod);
                    }
                } else if (selectedIndex == 1) { // Theo tên
                    if (prod.getName().toLowerCase().contains(keyword.toLowerCase())) {
                        filteredList.add(prod);
                    }
                } else if (selectedIndex == 2) { // Theo danh mục
                    if (prod.getCategory().getName().toLowerCase().contains(keyword.toLowerCase())) {
                        filteredList.add(prod);
                    }
                }
            }
        }

        productAdapter.updateList(filteredList);
    }

    private void showDeleteConfirmDialog(Product product) {
        String message = getString(R.string.dialog_msg_delete_customer, product.getId());

        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_title_delete_product)
                .setMessage(message)
                .setPositiveButton(R.string.confirm, (dialog, which) -> {

                    boolean success = productDAO.deleteProduct(product.getId());
                    String resultMsg = success
                            ? getString(R.string.delete_success, product.getId())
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