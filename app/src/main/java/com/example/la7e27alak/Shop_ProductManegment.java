package com.example.la7e27alak;

import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class Shop_ProductManegment extends AppCompatActivity{
        private Spinner productSpinner;
        private DatabaseHelper dbHelper;
        private String shopId, shopName, shopEmail;

        @Override
        protected void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            setContentView(R.layout.shop_product_manegment);

            productSpinner = findViewById(R.id.productSpinner);
            Button addProductButton = findViewById(R.id.addProductButton);
            Button deleteProductButton = findViewById(R.id.deleteProductButton);
            ImageView settingsButton = findViewById(R.id.settingsIcon);
            ImageView profileButton = findViewById(R.id.userIcon);
            ImageView chattingButton = findViewById(R.id.chattingIcon);

            dbHelper = new DatabaseHelper(this);

            loadShopData();
            loadProductsForShop();

            addProductButton.setOnClickListener(v -> navigateToAddProduct());
            deleteProductButton.setOnClickListener(v -> deleteSelectedProduct());
            settingsButton.setOnClickListener(v -> navigateToSettings());
            profileButton.setOnClickListener(v -> navigateToProfile());
            chattingButton.setOnClickListener(v -> navigateToChatting());
        }

        private void loadShopData() {
            Intent intent = getIntent();
            shopName = intent.getStringExtra("shopName");
            shopId = intent.getStringExtra("shopID");
            shopEmail = intent.getStringExtra("shopEmail");

            if (shopName == null || shopId == null || shopEmail == null) {
                Toast.makeText(this, "Error: Shop data is missing!", Toast.LENGTH_SHORT).show();
                finish();
            }
        }

        private void loadProductsForShop() {
            Cursor cursor = dbHelper.getProductsByShopId(Integer.parseInt(shopId));
            List<String> productDescriptions = new ArrayList<>();
            productDescriptions.add("Do Not Delete Any Product");

            if (cursor != null && cursor.moveToFirst()) {
                do {
                    int productId = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PRODUCT_ID));
                    String name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PRODUCT_NAME));
                    String description = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PRODUCT_DESCRIPTION));
                    String price = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PRODUCT_PRICE));

                    productDescriptions.add(productId + ": " + name + " - " + description + " ($" + price + ")");
                } while (cursor.moveToNext());
                cursor.close();
            } else {
                Toast.makeText(this, "No products found for this shop.", Toast.LENGTH_SHORT).show();
            }

            ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, R.layout.spinner_item, productDescriptions) {
                @Override
                public View getView(int position, View convertView, ViewGroup parent) {
                    View view = super.getView(position, convertView, parent);
                    TextView textView = (TextView) view;
                    textView.setTextColor(Color.RED);
                    return view;
                }

                @Override
                public View getDropDownView(int position, View convertView, ViewGroup parent) {
                    View view = super.getDropDownView(position, convertView, parent);
                    TextView textView = (TextView) view;
                    textView.setTextColor(Color.WHITE);
                    return view;
                }
            };

            adapter.setDropDownViewResource(R.layout.spinner_item);
            productSpinner.setAdapter(adapter);
        }

        private void navigateToAddProduct() {
            Intent intent = new Intent(this, Shop_AddProduct.class);
            intent.putExtra("shopName", shopName);
            intent.putExtra("shopEmail", shopEmail);
            intent.putExtra("shopID", shopId);
            startActivity(intent);
        }

        private void deleteSelectedProduct() {
            String selectedProduct = (String) productSpinner.getSelectedItem();

            if ("Do Not Delete Any Product".equals(selectedProduct)) {
                Toast.makeText(this, "Cannot delete this placeholder item.", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                int productId = Integer.parseInt(selectedProduct.split(":")[0].trim());
                boolean isDeleted = dbHelper.deleteProductById(productId);

                if (isDeleted) {
                    Toast.makeText(this, "Product deleted successfully!", Toast.LENGTH_SHORT).show();
                    loadProductsForShop();
                } else {
                    Toast.makeText(this, "Failed to delete product. Please try again.", Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                Toast.makeText(this, "Error: Unable to parse product ID.", Toast.LENGTH_SHORT).show();
            }
        }

        private void navigateToSettings() {
            Intent intent = new Intent(this, Shop_Settings.class);
            intent.putExtra("shopName", shopName);
            intent.putExtra("shopEmail", shopEmail);
            intent.putExtra("shopID", shopId);
            startActivity(intent);
        }

        private void navigateToProfile() {
            Intent intent = new Intent(this, Shop_Profile.class);
            intent.putExtra("shopName", shopName);
            intent.putExtra("shopEmail", shopEmail);
            intent.putExtra("shopID", shopId);
            startActivity(intent);
        }

        private void navigateToChatting() {
            Intent intent = new Intent(this, Shop_MainChatting.class);
            intent.putExtra("shopName", shopName);
            intent.putExtra("shopEmail", shopEmail);
            intent.putExtra("shopID", shopId);
            startActivity(intent);
        }
    }
