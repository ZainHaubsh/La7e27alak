package com.example.la7e27alak;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class Customer_Ratings extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private LinearLayout ratingsContainer;
    private String customerID;
    private String customerName;
    private String customerEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.customer_ratings);

        dbHelper = new DatabaseHelper(this);
        ratingsContainer = findViewById(R.id.ratingsContainer);

        loadCustomerData();

        if (customerID == null || customerID.isEmpty()) {
            Toast.makeText(this, "Invalid customer ID. Please try again.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadRatings();
        setupBottomNavigation();
    }

    private void loadCustomerData() {
        customerName = getIntent().getStringExtra("customerName");
        customerEmail = getIntent().getStringExtra("customerEmail");
        customerID = getIntent().getStringExtra("customerID");
    }

    private void loadRatings() {
        Cursor cursor = dbHelper.getRatings();

        if (cursor != null && cursor.moveToFirst()) {
            ratingsContainer.removeAllViews();
            do {
                int ratingId = cursor.getInt(cursor.getColumnIndexOrThrow("rating_id"));
                int customerId = cursor.getInt(cursor.getColumnIndexOrThrow("customer_id"));
                int shopId = cursor.getInt(cursor.getColumnIndexOrThrow("shop_id"));
                float ratingValue = cursor.getFloat(cursor.getColumnIndexOrThrow("rating_value"));

                View ratingView = LayoutInflater.from(this).inflate(R.layout.rating_item, ratingsContainer, false);
                TextView shopNameText = ratingView.findViewById(R.id.shopName);
                TextView ratingValueText = ratingView.findViewById(R.id.ratingValue);

                shopNameText.setText(getShopName(String.valueOf(shopId)));
                ratingValueText.setText(String.format("Rating: %.1f", ratingValue));

                ratingsContainer.addView(ratingView);

            } while (cursor.moveToNext());
            cursor.close();
        } else {
            TextView noRatingsMessage = new TextView(this);
            noRatingsMessage.setText("No ratings available.");
            noRatingsMessage.setTextSize(16);
            noRatingsMessage.setTextColor(getResources().getColor(android.R.color.black));
            ratingsContainer.addView(noRatingsMessage);
        }
    }

    private String getShopName(String shopId) {
        Cursor shopCursor = dbHelper.getUserById(Integer.parseInt(shopId));
        if (shopCursor != null && shopCursor.moveToFirst()) {
            String shopName = shopCursor.getString(shopCursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USERNAME));
            shopCursor.close();
            return shopName;
        }
        return "Unknown Shop";
    }

    private void setupBottomNavigation() {
        ImageView homeIcon = findViewById(R.id.homeIcon);
        ImageView settingsIcon = findViewById(R.id.settingsIcon);
        ImageView userIcon = findViewById(R.id.userIcon);
        ImageView chattingIcon = findViewById(R.id.chattingIcon);

        homeIcon.setOnClickListener(v -> navigateToHome());
        settingsIcon.setOnClickListener(v -> navigateToSettings());
        userIcon.setOnClickListener(v -> navigateToProfile());
        chattingIcon.setOnClickListener(v -> navigateToChatting());
    }

    private void navigateToHome() {
        Intent intent = new Intent(this, Customer_Home.class);
        intent.putExtra("customerName", customerName);
        intent.putExtra("customerEmail", customerEmail);
        intent.putExtra("customerID", customerID);
        startActivity(intent);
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

    private void navigateToChatting() {
        Intent intent = new Intent(this, Customer_MainChatting.class);
        intent.putExtra("customerName", customerName);
        intent.putExtra("customerEmail", customerEmail);
        intent.putExtra("customerID", customerID);
        startActivity(intent);
    }
}
