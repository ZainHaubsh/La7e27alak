package com.example.la7e27alak;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

public class Shop_AddProduct extends AppCompatActivity {
    private static final int PICK_IMAGE_REQUEST = 1;
    private EditText productNameInput, productDescriptionInput, productPriceInput;
    private ImageView productImageView;
    private Bitmap productImageBitmap;
    private DatabaseHelper dbHelper;
    private String shopId, shopName, shopEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.shop_add_product);

        dbHelper = new DatabaseHelper(this);
        productNameInput = findViewById(R.id.productNameInput);
        productDescriptionInput = findViewById(R.id.productDescriptionInput);
        productPriceInput = findViewById(R.id.productPriceInput);
        productImageView = findViewById(R.id.productImageView);

        Button addProductButton = findViewById(R.id.addProductButton);
        Button cancelButton = findViewById(R.id.cancelButton);
        Button selectImageButton = findViewById(R.id.selectImageButton);

        loadShopData();

        selectImageButton.setOnClickListener(v -> openImageSelector());
        addProductButton.setOnClickListener(v -> addProduct());
        cancelButton.setOnClickListener(v -> cancelAddProduct());
    }

    private void openImageSelector() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri imageUri = data.getData();
            try {
                productImageBitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), imageUri);
                productImageView.setImageBitmap(productImageBitmap);
            } catch (IOException e) {
                Toast.makeText(this, "Failed to load image.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void addProduct() {
        String productName = productNameInput.getText().toString().trim();
        String productDescription = productDescriptionInput.getText().toString().trim();
        String productPrice = productPriceInput.getText().toString().trim();

        if (productName.isEmpty()) {
            productNameInput.setError("Product name cannot be empty");
            return;
        }
        if (productDescription.isEmpty()) {
            productDescriptionInput.setError("Product description cannot be empty");
            return;
        }
        if (productPrice.isEmpty()) {
            productPriceInput.setError("Product price cannot be empty");
            return;
        }
        if (!productPrice.matches("\\d+(\\.\\d{1,2})?")) {
            productPriceInput.setError("Enter a valid price (e.g., 10 or 10.99)");
            return;
        }
        if (productImageBitmap == null) {
            Toast.makeText(this, "Please select a product image", Toast.LENGTH_SHORT).show();
            return;
        }

        int parsedShopId;
        try {
            parsedShopId = Integer.parseInt(shopId);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid Shop ID!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        byte[] productImageBytes = getBitmapAsByteArray(productImageBitmap);
        long result = dbHelper.addProduct(productName, productDescription, productPrice, productImageBytes, parsedShopId);

        if (result > 0) {
            Toast.makeText(this, "Product added successfully!", Toast.LENGTH_SHORT).show();
            clearInputFields();
        } else {
            Toast.makeText(this, "Failed to add product. Try again.", Toast.LENGTH_SHORT).show();
        }
    }

    private byte[] getBitmapAsByteArray(Bitmap bitmap) {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 85, outputStream);
        return outputStream.toByteArray();
    }

    private void clearInputFields() {
        productNameInput.setText("");
        productDescriptionInput.setText("");
        productPriceInput.setText("");
        productImageView.setImageResource(android.R.color.transparent);
        productImageBitmap = null;
    }

    private void cancelAddProduct() {
        Intent intent = new Intent(this, Shop_Profile.class);
        intent.putExtra("shopName", shopName);
        intent.putExtra("shopEmail", shopEmail);
        intent.putExtra("shopID", shopId);
        startActivity(intent);
        finish();
    }

    private void loadShopData() {
        Intent intent = getIntent();
        shopName = intent.getStringExtra("shopName");
        shopId = intent.getStringExtra("shopID");
        shopEmail = intent.getStringExtra("shopEmail");

        if (shopName == null || shopId == null || shopEmail == null || shopId.isEmpty()) {
            Toast.makeText(this, "Error: Shop data is missing!", Toast.LENGTH_SHORT).show();
            finish();
        }
    }
}
