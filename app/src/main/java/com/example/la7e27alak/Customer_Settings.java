package com.example.la7e27alak;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class Customer_Settings extends AppCompatActivity {

    private String customerName;
    private String customerID;
    private String customerEmail = "";
    private boolean notification = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.customer_settings);

        loadCustomerData();

        LinearLayout notificationSection = findViewById(R.id.notificationSection);
        LinearLayout helpSection = findViewById(R.id.helpSection);
        LinearLayout logoutSection = findViewById(R.id.logout_section);
        LinearLayout deleteAccountSection = findViewById(R.id.deleteAccountSection);
        LinearLayout updateLocationSection = findViewById(R.id.updateLocationSection);

        View homeIcon = findViewById(R.id.homeIcon);
        View settingsIcon = findViewById(R.id.settingsIcon);
        View userIcon = findViewById(R.id.userIcon);
        View chattingIcon = findViewById(R.id.chattingIcon);

        notificationSection.setOnClickListener(v -> toggleNotifications());
        helpSection.setOnClickListener(v -> showHelp());
        logoutSection.setOnClickListener(v -> showLogoutConfirmation());
        deleteAccountSection.setOnClickListener(v -> showDeleteAccountConfirmation());
        updateLocationSection.setOnClickListener(v -> showUpdateLocationDialog());

        homeIcon.setOnClickListener(v -> navigateToHome());
        settingsIcon.setOnClickListener(v -> Toast.makeText(this, "You are already on Settings", Toast.LENGTH_SHORT).show());
        userIcon.setOnClickListener(v -> navigateToProfile());
        chattingIcon.setOnClickListener(v -> navigateToChatting());
    }

    private void loadCustomerData() {
        customerName = getIntent().getStringExtra("customerName");
        customerEmail = getIntent().getStringExtra("customerEmail");
        customerID = getIntent().getStringExtra("customerID");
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

    private void showLogoutConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to log out?")
                .setPositiveButton("Yes", (dialog, which) -> performLogout())
                .setNegativeButton("No", null)
                .show();
    }

    private void performLogout() {
        Toast.makeText(this, "Logging out...", Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void showDeleteAccountConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Account")
                .setMessage("Are you sure you want to delete your account? This action cannot be undone.")
                .setPositiveButton("Yes", (dialog, which) -> deleteAccount())
                .setNegativeButton("No", null)
                .show();
    }

    private void deleteAccount() {
        Toast.makeText(this, "Account deleted successfully!", Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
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

    private void showUpdateLocationDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Select Your New Location");

        final String[] locations = {"Abu Nseir", "Marj Al-Hamam", "Sahab", "Jubeiha", "Other"};
        final int[] selectedIndex = {0};

        builder.setSingleChoiceItems(locations, 0, (dialog, which) -> selectedIndex[0] = which);

        builder.setPositiveButton("Save", (dialog, which) -> {
            String selectedLocation = locations[selectedIndex[0]];
            DatabaseHelper dbHelper = new DatabaseHelper(this);
            boolean success = dbHelper.updateLocation(Integer.parseInt(customerID), selectedLocation);
            Toast.makeText(this, success ? "Location updated to " + selectedLocation : "Failed to update location.", Toast.LENGTH_SHORT).show();
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());
        builder.create().show();
    }
}
