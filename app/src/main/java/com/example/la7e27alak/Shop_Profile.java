package com.example.la7e27alak;

import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class Shop_Profile extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private TextView shopNameText;
    private LinearLayout shopItemsContainer;
    private TextView shopEmailText;
    private RatingBar shopRatingBar;
    private String shopName, shopEmail, shopID;
    private ImageView profileImageView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.shop_profile);

        dbHelper = new DatabaseHelper(this);
        initializeViews();

        loadShopData();
        loadShopDetails();
        setupNavigationButtons();
        loadProductsFromDatabase();
        calculateAndSetAverageRating();

        if (!dbHelper.isShopLocationSaved(Integer.parseInt(shopID))) {
            showLocationDialog();
        }
    }

    private void initializeViews() {
        shopNameText = findViewById(R.id.shopName);
        shopEmailText = findViewById(R.id.shopEmail);
        shopItemsContainer = findViewById(R.id.shopItemsContainer);
        shopRatingBar = findViewById(R.id.shopRatingBar);
        profileImageView = findViewById(R.id.ShopProfilePagePicture);
    }

    private void loadShopData() {
        Intent intent = getIntent();
        shopName = intent.getStringExtra("shopName");
        shopEmail = intent.getStringExtra("shopEmail");
        shopID = intent.getStringExtra("shopID");

        if (shopName == null || shopEmail == null || shopID == null || shopID.isEmpty()) {
            Toast.makeText(this, "Error: Shop data is missing!", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            shopNameText.setText(shopName);
            shopEmailText.setText(shopEmail);
        }
    }

    private void loadShopDetails() {
        Cursor cursor = dbHelper.getUserById(Integer.parseInt(shopID));
        if (cursor != null && cursor.moveToFirst()) {
            shopName = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USERNAME));
            shopEmail = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_EMAIL));
            shopNameText.setText(shopName);
            shopEmailText.setText(shopEmail);

            byte[] profilePicture = cursor.getBlob(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PROFILE_PICTURE));
            if (profilePicture != null) {
                Bitmap bitmap = BitmapFactory.decodeByteArray(profilePicture, 0, profilePicture.length);
                profileImageView.setImageBitmap(bitmap);
            } else {
                profileImageView.setImageResource(R.drawable.shop);
            }
            cursor.close();
        } else {
            Toast.makeText(this, "Error loading shop details.", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void setupNavigationButtons() {
        findViewById(R.id.settingsIcon).setOnClickListener(v -> navigateToSettings());
        findViewById(R.id.userIcon).setOnClickListener(v -> navigateToProfile());
        findViewById(R.id.chattingIcon).setOnClickListener(v -> navigateToChatting());
    }

    private void loadProductsFromDatabase() {
        Cursor cursor = dbHelper.getProductsByShopId(Integer.parseInt(shopID));
        shopItemsContainer.removeAllViews();

        if (cursor != null && cursor.moveToFirst()) {
            do {
                addProductToContainer(cursor);
            } while (cursor.moveToNext());
            cursor.close();
        } else {
            addNoProductsMessage();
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


    private void addNoProductsMessage() {
        TextView noProductsMessage = new TextView(this);
        noProductsMessage.setText("No products available.");
        noProductsMessage.setTextSize(16);
        noProductsMessage.setPadding(16, 16, 16, 16);
        noProductsMessage.setTextColor(Color.BLACK);
        shopItemsContainer.addView(noProductsMessage);
    }

    private void calculateAndSetAverageRating() {
        Cursor cursor = dbHelper.getAllRatings();
        float totalRating = 0;
        int ratingCount = 0;

        if (cursor != null && cursor.moveToFirst()) {
            do {
                float rating = cursor.getFloat(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_RATING_VALUE));
                totalRating += rating;
                ratingCount++;
            } while (cursor.moveToNext());
            cursor.close();
        }

        float averageRating = (ratingCount > 0) ? (totalRating / ratingCount) : 3.0f;
        shopRatingBar.setRating(averageRating);
    }

    private void navigateToSettings() {
        Intent intent = new Intent(this, Shop_Settings.class);
        intent.putExtra("shopName", shopName);
        intent.putExtra("shopEmail", shopEmail);
        intent.putExtra("shopID", shopID);
        startActivity(intent);
    }

    private void navigateToProfile() {
        Intent intent = new Intent(this, Shop_Profile.class);
        intent.putExtra("shopName", shopName);
        intent.putExtra("shopEmail", shopEmail);
        intent.putExtra("shopID", shopID);
        startActivity(intent);
    }

    private void navigateToChatting() {
        Intent intent = new Intent(this, Shop_MainChatting.class);
        intent.putExtra("shopName", shopName);
        intent.putExtra("shopEmail", shopEmail);
        intent.putExtra("shopID", shopID);
        startActivity(intent);
    }

    private void showLocationDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Select Your Shop's Location");

        String[] locations = {"Abu Nseir", "Marj Al-Hamam", "Sahab", "Jubeiha", "Other"};
        int[] selectedIndex = {0};

        builder.setSingleChoiceItems(locations, 0, (dialog, which) -> selectedIndex[0] = which);
        builder.setPositiveButton("Save", (dialog, which) -> {
            String selectedLocation = locations[selectedIndex[0]];
            boolean success = dbHelper.updateShopLocation(Integer.parseInt(shopID), selectedLocation);
            if (success) {
                Toast.makeText(this, "Shop location saved successfully!", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Failed to save shop location.", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());
        builder.create().show();
    }
}
