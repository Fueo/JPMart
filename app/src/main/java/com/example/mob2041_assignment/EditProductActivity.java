package com.example.mob2041_assignment;

import android.content.Intent;
import android.os.Bundle;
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
import com.example.mob2041_assignment.DAO.ProductDAO;
import com.example.mob2041_assignment.model.Category;
import com.example.mob2041_assignment.model.Product;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class EditProductActivity extends AppCompatActivity {
    EditText edtProdName, edtProdUnit, edtProdQuantity, edtProdPrice;
    Spinner spinnerCate;
    ImageView ivBack;
    Product product;
    Bundle bundleProduct;
    Button btnCancel, btnSave;
    ProductDAO productDAO;
    CategoryDAO categoryDAO;
    ArrayList<Category> listCategory = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_edit_product);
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
        displayInfo();
        btnSave.setOnClickListener(v -> editProduct(product));
        ivBack.setOnClickListener(v -> finish());
        btnCancel.setOnClickListener(v -> finish());
    }

    private void displayInfo() {
        int index = 0;
        DecimalFormat formatter = new DecimalFormat("#,###");
        Intent intent = getIntent();
        bundleProduct = intent.getExtras();
        product = (Product) bundleProduct.get("Product");
        edtProdName.setText(product.getName());
        edtProdUnit.setText(product.getUnit());
        edtProdQuantity.setText(String.valueOf(product.getQuantity()));
        String price = formatter.format(product.getPrice()) + "đ";
        edtProdPrice.setText(price);

        for (Category cate : listCategory) {
            if (cate.getId().equals(product.getCategory().getId())) break;
            index++;
        }
        spinnerCate.setSelection(index);
    }

    private void editProduct(Product product) {
        if (validateData()) {
            String prodName = edtProdName.getText().toString().trim();
            String prodUnit = edtProdUnit.getText().toString().trim();
            String prodQuantity = edtProdQuantity.getText().toString().trim();
            double prodPrice = Double.parseDouble(edtProdPrice.getText().toString().replaceAll("[^\\d]", ""));
            Category category = listCategory.get(spinnerCate.getSelectedItemPosition());

            Product newProduct = new Product(product.getId(),prodName, prodUnit, product.getDate(), R.drawable.product_icon, Integer.parseInt(prodQuantity), prodPrice, category);
            boolean check = productDAO.updateProduct(newProduct);
            if (check) {
                Toast.makeText(this, getString(R.string.edit_product_success), Toast.LENGTH_SHORT).show();
                finish();
            }
            else {
                Toast.makeText(this, getString(R.string.edit_product_failed), Toast.LENGTH_SHORT).show();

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
        String cleaned = prodPrice.replaceAll("[^\\d]", "");

        if (isEmptyAndFocus(prodName, edtProdName, getString(R.string.err_empty_name))) return false;
        if (isEmptyAndFocus(prodUnit, edtProdUnit, getString(R.string.err_empty_produnit))) return false;
        if (isEmptyAndFocus(prodQuantity, edtProdPrice, getString(R.string.err_empty_prodquantity))) return false;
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
            price = Double.parseDouble(cleaned);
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
        for (Category cate : listCategory) {
            listCategoryName.add(cate.getName());
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, listCategoryName);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCate.setAdapter(adapter);
    }


}