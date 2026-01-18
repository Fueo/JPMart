package com.example.mob2041_assignment;

import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.mob2041_assignment.DAO.CategoryDAO;
import com.example.mob2041_assignment.DAO.CustomerDAO;
import com.example.mob2041_assignment.DAO.ProductDAO;
import com.example.mob2041_assignment.model.Category;
import com.example.mob2041_assignment.model.Product;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class AddProductActivity extends AppCompatActivity {
    EditText edtProdName, edtProdUnit, edtProdQuantity, edtProdPrice;
    Spinner spinnerCate;
    ImageView ivBack;
    Button btnCancel, btnSave;
    ProductDAO productDAO;
    CategoryDAO categoryDAO;
    ArrayList<Category> listCategory = new ArrayList<>();


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_product);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        mapping();
        productDAO = new ProductDAO(this);
        categoryDAO = new CategoryDAO(this);
        listCategory = categoryDAO.getAll();
        setupCategorySpinner();
        btnSave.setOnClickListener(v -> addProduct());
        ivBack.setOnClickListener(v -> finish());
        btnCancel.setOnClickListener(v -> finish());
    }

    private void addProduct() {
        if (validateData()) {
            String prodName = edtProdName.getText().toString().trim();
            String prodUnit = edtProdUnit.getText().toString().trim();
            String prodQuantity = edtProdQuantity.getText().toString().trim();
            String priceText = edtProdPrice.getText().toString().replaceAll("[^\\d.,]", "").replace(",", "").replace(".", "");
            double prodPrice = Double.parseDouble(priceText);
            String createAt = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());
            if (listCategory.isEmpty()) {
                Toast.makeText(this, getString(R.string.err_empty_category), Toast.LENGTH_SHORT).show();
                return;
            }
            Category category = listCategory.get(spinnerCate.getSelectedItemPosition());

            Log.d("Test", spinnerCate.getSelectedItemPosition()+"");

            Product product = new Product(prodName, prodUnit, createAt, R.drawable.product_icon, Integer.parseInt(prodQuantity), prodPrice, category);
            boolean check = productDAO.insertProduct(product);
            if (check) {
                Toast.makeText(this, getString(R.string.add_product_success), Toast.LENGTH_SHORT).show();
                finish();
            }
            else {
                Toast.makeText(this, getString(R.string.add_product_failed), Toast.LENGTH_SHORT).show();

            }
        }
    }

    private void mapping() {
        edtProdName = findViewById(R.id.edtProdName);
        edtProdUnit = findViewById(R.id.edtProdUnit);
        edtProdQuantity = findViewById(R.id.edtProdQuantity);
        edtProdPrice = findViewById(R.id.edtProdPrice);
        spinnerCate = findViewById(R.id.spinnerCate);
        ivBack = findViewById(R.id.ivBack);
        btnCancel = findViewById(R.id.btnCancel);
        btnSave = findViewById(R.id.btnSave);
    }

    private boolean validateData() {
        String prodName = edtProdName.getText().toString().trim();
        String prodUnit = edtProdUnit.getText().toString().trim();
        String prodQuantity = edtProdQuantity.getText().toString().trim();
        String prodPrice = edtProdPrice.getText().toString().trim();

        if (isEmptyAndFocus(prodName, edtProdName, getString(R.string.err_empty_name))) return false;
        if (isEmptyAndFocus(prodUnit, edtProdUnit, getString(R.string.err_empty_produnit))) return false;
        if (isEmptyAndFocus(prodQuantity, edtProdQuantity, getString(R.string.err_empty_prodquantity))) return false;
        if (isEmptyAndFocus(prodPrice, edtProdPrice, getString(R.string.err_empty_prodprice))) return false;

        int quantity;
        try {
            quantity = Integer.parseInt(prodQuantity.trim());
            if (quantity < 0) {
                Toast.makeText(this, getString(R.string.err_prodquantity_invalid), Toast.LENGTH_SHORT).show();
                return false;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, getString(R.string.err_prodquantity_invalid), Toast.LENGTH_SHORT).show();
            return false;
        }

        // Kiểm tra đơn giá: phải là số thực ≥ 0
        double price;
        try {
            price = Double.parseDouble(prodPrice.trim().replace(",", ""));
            if (price < 0) {
                Toast.makeText(this, getString(R.string.err_prodprice_invalid), Toast.LENGTH_SHORT).show();
                return false;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, getString(R.string.err_prodprice_invalid), Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }

    private boolean isEmptyAndFocus(String value, EditText field, String message) {
        if (value.isEmpty()) {
            showError(message, field);
            return true;
        }
        return false;
    }

    private void showError(String message, EditText field) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        field.requestFocus();
    }

    private void setupCategorySpinner() {
        ArrayList<String> listCategoryName = new ArrayList<>();
        if (!listCategory.isEmpty()) {
            for (Category cate : listCategory) {
                listCategoryName.add(cate.getName());
            }
        }
        else {
            listCategoryName.add(getString(R.string.empty));
        }


        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, listCategoryName);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCate.setAdapter(adapter);
    }
}