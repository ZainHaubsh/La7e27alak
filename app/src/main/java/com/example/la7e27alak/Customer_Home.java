package com.example.la7e27alak;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SearchView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class Customer_Home extends AppCompatActivity {

    private String customerName;
    private String customerEmail;
    private String customerID;
    private LinearLayout shopItemsContainer;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.customer_home);

        dbHelper = new DatabaseHelper(this);
        shopItemsContainer = findViewById(R.id.shopItemsContainer);

        ImageView settingsButton = findViewById(R.id.settingsIcon);
        ImageView profileButton = findViewById(R.id.userIcon);
        ImageView chattingButton = findViewById(R.id.chattingIcon);
        ImageView homeButton = findViewById(R.id.homeIcon);
        SearchView productSearchBar = findViewById(R.id.productSearchBar);
        TextView welcomeMessage = findViewById(R.id.welcomeText);

        loadCustomerData();
        welcomeMessage.setText(customerName != null && !customerName.isEmpty() ? "Welcome, " + customerName + "!" : "Welcome!");

        loadProducts(null);
        if (!dbHelper.isLocationSaved(Integer.parseInt(customerID))) {
            showLocationDialog();
        }

        settingsButton.setOnClickListener(v -> navigateToSettings());
        profileButton.setOnClickListener(v -> navigateToProfile());
        homeButton.setOnClickListener(v -> navigateToHome());
        chattingButton.setOnClickListener(v -> navigateToChatting());

        productSearchBar.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                loadProducts(query);
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                loadProducts(newText);
                return false;
            }
        });
    }

    private void loadCustomerData() {
        customerName = getIntent().getStringExtra("customerName");
        customerEmail = getIntent().getStringExtra("customerEmail");
        customerID = getIntent().getStringExtra("customerID");
    }

    private void navigateToSettings() {
        Intent intent = new Intent(this, Customer_Settings.class);
        intent.putExtra("customerName", customerName);
        intent.putExtra("customerEmail", customerEmail);
        intent.putExtra("customerID", customerID);
        startActivity(intent);
    }

    private void navigateToProfile() {
        Intent intent = new Intent(this, Customer_Profile.class);
        intent.putExtra("customerName", customerName);
        intent.putExtra("customerEmail", customerEmail);
        intent.putExtra("customerID", customerID);
        startActivity(intent);
    }

    private void navigateToHome() {
        Intent intent = new Intent(this, Customer_Home.class);
        intent.putExtra("customerName", customerName);
        intent.putExtra("customerEmail", customerEmail);
        intent.putExtra("customerID", customerID);
        startActivity(intent);
    }

    private void navigateToChatting() {
        Intent intent = new Intent(this, Customer_MainChatting.class);
        intent.putExtra("customerName", customerName);
        intent.putExtra("customerEmail", customerEmail);
        intent.putExtra("customerID", customerID);
        startActivity(intent);
    }

    @SuppressLint("Range")
    private void loadProducts(String searchQuery) {
        String customerLocation = null;
        Cursor cursor = dbHelper.getUserById(Integer.parseInt(customerID));
        if (cursor != null && cursor.moveToFirst()) {
            customerLocation = cursor.getString(cursor.getColumnIndex(DatabaseHelper.COLUMN_LOCATION));
            cursor.close();
        }

        if (customerLocation == null || customerLocation.isEmpty()) {
            Toast.makeText(this, "No location set. Please set your location.", Toast.LENGTH_SHORT).show();
            return;
        }

        Cursor productCursor = dbHelper.getProductsByLocationAndSearchQuery(customerLocation, searchQuery);
        shopItemsContainer.removeAllViews();

        if (productCursor != null && productCursor.moveToFirst()) {
            do {
                String productId = productCursor.getString(productCursor.getColumnIndex("id"));
                String productName = productCursor.getString(productCursor.getColumnIndex("name"));
                String productDescription = productCursor.getString(productCursor.getColumnIndex("description"));
                double productPrice = productCursor.getDouble(productCursor.getColumnIndex("price"));
                byte[] productImage = productCursor.getBlob(productCursor.getColumnIndex("picture"));

                View cardView = LayoutInflater.from(this).inflate(R.layout.product_item, shopItemsContainer, false);

                TextView nameTextView = cardView.findViewById(R.id.productName);
                TextView descriptionTextView = cardView.findViewById(R.id.productDescription);
                TextView priceTextView = cardView.findViewById(R.id.productPrice);
                ImageView productImageView = cardView.findViewById(R.id.productImage);

                nameTextView.setText(productName);
                descriptionTextView.setText(productDescription);
                priceTextView.setText("Price: $" + productPrice);

                if (productImage != null) {
                    Bitmap bitmap = BitmapFactory.decodeByteArray(productImage, 0, productImage.length);
                    productImageView.setImageBitmap(bitmap);
                } else {
                    productImageView.setImageResource(R.drawable.help);
                }

                cardView.setOnClickListener(v -> {
                    Intent intent = new Intent(this, Customer_ProductInfo.class);
                    intent.putExtra("productId", productId);
                    intent.putExtra("customerID", customerID);
                    intent.putExtra("customerName", customerName);
                    intent.putExtra("customerEmail", customerEmail);
                    startActivity(intent);
                });

                shopItemsContainer.addView(cardView);

            } while (productCursor.moveToNext());
            productCursor.close();
        } else {
            TextView noProductsMessage = new TextView(this);
            noProductsMessage.setText("No products found.");
            noProductsMessage.setTextSize(16);
            noProductsMessage.setTextColor(getResources().getColor(android.R.color.black));
            shopItemsContainer.addView(noProductsMessage);
        }
    }

    private void showLocationDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Select Your Location");

        final String[] locations = {"Abu Nseir", "Marj Al-Hamam", "Sahab", "Jubeiha", "Other"};
        final int[] selectedIndex = {0};

        builder.setSingleChoiceItems(locations, 0, (dialog, which) -> selectedIndex[0] = which);
        builder.setPositiveButton("Save", (dialog, which) -> {
            String selectedLocation = locations[selectedIndex[0]];
            boolean success = dbHelper.updateLocation(Integer.parseInt(customerID), selectedLocation);
            if (success) {
                Toast.makeText(this, "Location saved successfully!", Toast.LENGTH_SHORT).show();
                loadProducts(null);
            } else {
                Toast.makeText(this, "Failed to save location.", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());
        builder.create().show();
    }
}
