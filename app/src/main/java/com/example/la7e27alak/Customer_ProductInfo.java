package com.example.la7e27alak;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class Customer_ProductInfo extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private TextView shopNameText, shopEmailText, shopPhoneText, shopLocationText, shopWebsiteText;
    private TextView productNameText, productDescriptionText;
    private ImageView shopPhoto;
    private RatingBar customerRatingBar;
    private ImageButton favoritesButton;
    private Button rateButton, chatButton;
    private LinearLayout shopItemsContainer;
    private String shopID, productID, customerID, customerName, customerEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.customer_product_info);

        initializeViews();
        dbHelper = new DatabaseHelper(this);
        retrieveIntentData();

        if (validateIntentData()) {
            loadShopData();
            loadProductData();
            updateFavoriteButton();
            setupListeners();
        }
    }

    private void initializeViews() {
        shopNameText = findViewById(R.id.shopName);
        shopEmailText = findViewById(R.id.shopEmail);
        shopPhoneText = findViewById(R.id.shopPhone);
        shopLocationText = findViewById(R.id.shopLocation);
        shopWebsiteText = findViewById(R.id.shopWebsite);
        shopPhoto = findViewById(R.id.shopPhoto);
        customerRatingBar = findViewById(R.id.customerRatingBar);
        favoritesButton = findViewById(R.id.favoritesButton);
        chatButton = findViewById(R.id.chatButton);
        rateButton = findViewById(R.id.rateButton);
        shopItemsContainer = findViewById(R.id.shopItemsContainer);
        productNameText = findViewById(R.id.productName);
        productDescriptionText = findViewById(R.id.productDescription);
    }

    private void retrieveIntentData() {
        shopID = getIntent().getStringExtra("shopId");
        productID = getIntent().getStringExtra("productId");
        customerID = getIntent().getStringExtra("customerID");
        customerName = getIntent().getStringExtra("customerName");
        customerEmail = getIntent().getStringExtra("customerEmail");
        if (shopID == null) shopID = dbHelper.getShopIdByProductId(productID);
    }

    private boolean validateIntentData() {
        if (productID == null || shopID == null || customerID == null) {
            Toast.makeText(this, "Error: Missing essential data!", Toast.LENGTH_SHORT).show();
            finish();
            return false;
        }
        return true;
    }

    private void setupListeners() {
        favoritesButton.setOnClickListener(v -> toggleFavorite());
        rateButton.setOnClickListener(v -> submitRating());
        chatButton.setOnClickListener(v -> navigateToChat());
        findViewById(R.id.settingsIcon).setOnClickListener(v -> navigateToSettings());
        findViewById(R.id.userIcon).setOnClickListener(v -> navigateToProfile());
        findViewById(R.id.homeIcon).setOnClickListener(v -> navigateToHome());
        findViewById(R.id.chattingIcon).setOnClickListener(v -> navigateToChatting());
    }

    private void loadShopData() {
        Cursor cursor = dbHelper.getUserById(Integer.parseInt(shopID));
        if (cursor != null && cursor.moveToFirst()) {
            shopNameText.setText(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USERNAME)));
            shopEmailText.setText(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_EMAIL)));
            shopPhoneText.setText(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PHONE)));
            shopLocationText.setText(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ADDRESS)));
            shopWebsiteText.setText(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_WEBSITE)));
            byte[] shopPhotoBytes = cursor.getBlob(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PROFILE_PICTURE));
            if (shopPhotoBytes != null) {
                Bitmap bitmap = BitmapFactory.decodeByteArray(shopPhotoBytes, 0, shopPhotoBytes.length);
                shopPhoto.setImageBitmap(bitmap);
            }
            cursor.close();
        }
    }

    private void loadProductData() {
        Cursor cursor = dbHelper.getProductsByShopId(Integer.parseInt(shopID));
        shopItemsContainer.removeAllViews();

        if (cursor != null && cursor.moveToFirst()) {
            do {
                addProductToContainer(cursor);
            } while (cursor.moveToNext());
            cursor.close();
        } else {
            showNoProductsMessage();
        }
    }

    private void toggleFavorite() {
        int customerId = Integer.parseInt(customerID);
        int shopId = Integer.parseInt(shopID);
        if (isFavorite(customerId, shopId)) {
            if (dbHelper.removeFavorite(customerId, shopId)) {
                Toast.makeText(this, "Shop removed from favorites.", Toast.LENGTH_SHORT).show();
            }
        } else {
            if (dbHelper.addFavorite(customerId, shopId) > 0) {
                Toast.makeText(this, "Shop added to favorites!", Toast.LENGTH_SHORT).show();
            }
        }
        updateFavoriteButton();
    }

    private void updateFavoriteButton() {
        if (isFavorite(Integer.parseInt(customerID), Integer.parseInt(shopID))) {
            favoritesButton.setImageResource(R.drawable.fav1);
        } else {
            favoritesButton.setImageResource(R.drawable.fav);
        }
    }

    private boolean isFavorite(int customerId, int shopId) {
        Cursor cursor = dbHelper.getFavoritesByCustomerId(customerId);
        if (cursor != null && cursor.moveToFirst()) {
            do {
                if (cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_FAVORITE_SHOP_ID)) == shopId) {
                    cursor.close();
                    return true;
                }
            } while (cursor.moveToNext());
            cursor.close();
        }
        return false;
    }

    private void submitRating() {
        float ratingValue = customerRatingBar.getRating();
        if (dbHelper.addRating(Integer.parseInt(customerID), ratingValue, Integer.parseInt(shopID))) {
            Toast.makeText(this, "Rating submitted successfully!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Failed to submit rating.", Toast.LENGTH_SHORT).show();
        }
    }

    private void addProductToContainer(Cursor cursor) {
        String name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PRODUCT_NAME));
        String description = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PRODUCT_DESCRIPTION));
        String price = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PRODUCT_PRICE));
        byte[] imageBytes = cursor.getBlob(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PRODUCT_PICTURE));

        View productView = LayoutInflater.from(this).inflate(R.layout.product_item, shopItemsContainer, false);

        ImageView productImage = productView.findViewById(R.id.productImage);
        TextView productName = productView.findViewById(R.id.productName);
        TextView productDescription = productView.findViewById(R.id.productDescription);
        TextView productPrice = productView.findViewById(R.id.productPrice);

        if (imageBytes != null) {
            Bitmap bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length);
            productImage.setImageBitmap(bitmap);
        } else {
            productImage.setImageResource(R.drawable.help);
        }

        productName.setText(name);
        productDescription.setText(description);
        productPrice.setText("Price: " + price);

        shopItemsContainer.addView(productView);
    }

    private void showNoProductsMessage() {
        TextView noProductsMessage = new TextView(this);
        noProductsMessage.setText("No products available.");
        shopItemsContainer.addView(noProductsMessage);
    }

    private void navigateToChat() {
        Intent intent = new Intent(this, Customer_ChatTo.class);
        intent.putExtra("shopID", shopID);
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

    private void navigateToHome() {
        Intent intent = new Intent(this, Customer_Home.class);
        intent.putExtra("customerName", customerName);
        intent.putExtra("customerEmail", customerEmail);
        intent.putExtra("customerID", customerID);
        startActivity(intent);
    }

    private void  navigateToChatting() {
        Intent intent = new Intent(this, Customer_MainChatting.class);
        intent.putExtra("customerName", customerName);
        intent.putExtra("customerEmail", customerEmail);
        intent.putExtra("customerID", customerID);
        startActivity(intent);
    }
}
