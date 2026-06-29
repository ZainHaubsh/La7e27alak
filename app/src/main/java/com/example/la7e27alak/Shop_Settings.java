package com.example.la7e27alak;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class Shop_Settings extends AppCompatActivity {

    private String shopName;
    private String shopID;
    private String shopEmail;
    private String currentPage = "Settings";
    private boolean notification = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.shop_settings);

        loadShopData();
        initializeSections();
        setupNavigationButtons();
    }

    private void loadShopData() {
        Intent intent = getIntent();
        shopName = intent.getStringExtra("shopName");
        shopID = intent.getStringExtra("shopID");
        shopEmail = intent.getStringExtra("shopEmail");

        if (shopName == null || shopID == null || shopEmail == null) {
            Toast.makeText(this, "Error: Shop data is missing!", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void initializeSections() {
        findViewById(R.id.notificationSection).setOnClickListener(v -> toggleNotifications());
        findViewById(R.id.helpSection).setOnClickListener(v -> showHelp());
        findViewById(R.id.manage_profile_section).setOnClickListener(v -> navigateToProfileManager());
        findViewById(R.id.logout_section).setOnClickListener(v -> performLogout());
        findViewById(R.id.manageProductsSection).setOnClickListener(v -> navigateToManageProducts());
        findViewById(R.id.updateLocationSection).setOnClickListener(v -> showUpdateLocationDialog());
    }

    private void setupNavigationButtons() {
        findViewById(R.id.settingsIcon).setOnClickListener(v -> showCurrentPageMessage());
        findViewById(R.id.userIcon).setOnClickListener(v -> navigateToProfile());
        findViewById(R.id.chattingIcon).setOnClickListener(v -> navigateToChatting());
    }

    private void toggleNotifications() {
        notification = !notification;
        Toast.makeText(this, notification ? "Notifications are on" : "Notifications are off", Toast.LENGTH_SHORT).show();
    }

    private void showHelp() {
        new AlertDialog.Builder(this)
                .setTitle("Help")
                .setMessage("Here you can find assistance and support for using the app.")
                .setPositiveButton("OK", null)
                .show();
    }

    private void performLogout() {
        Toast.makeText(this, "Logging out...", Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }

    private void navigateToProfile() {
        currentPage = "profile page";
        Intent intent = new Intent(this, Shop_Profile.class);
        intent.putExtra("shopName", shopName);
        intent.putExtra("shopEmail", shopEmail);
        intent.putExtra("shopID", shopID);
        startActivity(intent);
    }

    private void navigateToChatting() {
        currentPage = "chatting";
        Intent intent = new Intent(this, Shop_MainChatting.class);
        intent.putExtra("shopName", shopName);
        intent.putExtra("shopEmail", shopEmail);
        intent.putExtra("shopID", shopID);
        startActivity(intent);
    }

    private void navigateToProfileManager() {
        currentPage = "manage profile page";
        Intent intent = new Intent(this, Shop_EditProfile.class);
        intent.putExtra("shopName", shopName);
        intent.putExtra("shopEmail", shopEmail);
        intent.putExtra("shopID", shopID);
        startActivity(intent);
    }

    private void navigateToManageProducts() {
        currentPage = "manage products page";
        Intent intent = new Intent(this, Shop_ProductManegment.class);
        intent.putExtra("shopName", shopName);
        intent.putExtra("shopEmail", shopEmail);
        intent.putExtra("shopID", shopID);
        startActivity(intent);
    }

    private void showCurrentPageMessage() {
        if ("Settings".equals(currentPage)) {
            Toast.makeText(this, "You are already on the Settings page", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Navigating to Settings...", Toast.LENGTH_SHORT).show();
            currentPage = "Settings";
            Intent intent = new Intent(this, Shop_Settings.class);
            intent.putExtra("shopName", shopName);
            intent.putExtra("shopEmail", shopEmail);
            intent.putExtra("shopID", shopID);
            startActivity(intent);
        }
    }

    private void showUpdateLocationDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Select Your Shop's New Location");

        final String[] locations = {"Abu Nseir", "Marj Al-Hamam", "Sahab", "Jubeiha", "Other"};
        final int[] selectedIndex = {0};

        builder.setSingleChoiceItems(locations, 0, (dialog, which) -> selectedIndex[0] = which);
        builder.setPositiveButton("Save", (dialog, which) -> {
            String selectedLocation = locations[selectedIndex[0]];
            DatabaseHelper dbHelper = new DatabaseHelper(this);
            boolean success = dbHelper.updateShopLocation(Integer.parseInt(shopID), selectedLocation);
            Toast.makeText(this, success ? "Location updated to " + selectedLocation : "Failed to update location.", Toast.LENGTH_SHORT).show();
        });
        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());
        builder.create().show();
    }
}
