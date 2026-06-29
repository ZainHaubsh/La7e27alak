package com.example.la7e27alak;

import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class Customer_Profile extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private TextView usernameTextView, emailTextView, phoneNumberTextView, addressTextView;
    private Button favouritesButton, ratingButton;
    private String customerName, customerEmail, customerID;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.customer_profile);

        initializeViews();
        dbHelper = new DatabaseHelper(this);

        loadCustomerData();
        displayCustomerData();

        setupNavigationButtons();
        setupActionButtons();
    }

    private void initializeViews() {
        usernameTextView = findViewById(R.id.UserNameEditTextProfilePage);
        emailTextView = findViewById(R.id.EmailEditTextProfilePage);
        phoneNumberTextView = findViewById(R.id.PhoneEditTextProfilePage);
        addressTextView = findViewById(R.id.AddressEditTextProfilePage);
        favouritesButton = findViewById(R.id.FavouritesButton);
        ratingButton = findViewById(R.id.RatingButton);
    }

    private void loadCustomerData() {
        customerName = getIntent().getStringExtra("customerName");
        customerEmail = getIntent().getStringExtra("customerEmail");
        customerID = getIntent().getStringExtra("customerID");
    }

    private void displayCustomerData() {
        if (customerName != null) usernameTextView.setText(customerName);
        if (customerEmail != null) emailTextView.setText(customerEmail);

        try {
            Cursor cursor = dbHelper.getUserById(Integer.parseInt(customerID));
            if (cursor != null && cursor.moveToFirst()) {
                String phoneNumber = cursor.getString(cursor.getColumnIndexOrThrow("phone_number"));
                String address = cursor.getString(cursor.getColumnIndexOrThrow("address"));
                byte[] profilePicture = cursor.getBlob(cursor.getColumnIndexOrThrow("profile_picture"));

                phoneNumberTextView.setText(phoneNumber != null ? phoneNumber : "No phone number");
                addressTextView.setText(address != null ? address : "No address saved");

                ImageView profileImageView = findViewById(R.id.ProfilePagePicture);
                if (profilePicture != null && profilePicture.length > 0) {
                    Bitmap bitmap = BitmapFactory.decodeByteArray(profilePicture, 0, profilePicture.length);
                    profileImageView.setImageBitmap(bitmap);
                } else {
                    profileImageView.setImageResource(R.drawable.baseline_person_24); // Default picture
                }

                cursor.close();
            } else {
                Toast.makeText(this, "No customer data found for ID: " + customerID, Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error loading customer data.", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }

    private void setupNavigationButtons() {
        findViewById(R.id.settingsIcon).setOnClickListener(v -> navigateToSettings());
        findViewById(R.id.userIcon).setOnClickListener(v -> navigateToProfile());
        findViewById(R.id.homeIcon).setOnClickListener(v -> navigateToHome());
        findViewById(R.id.chattingIcon).setOnClickListener(v -> navigateToChatting());
    }

    private void setupActionButtons() {
        findViewById(R.id.EditProfileButton).setOnClickListener(this::goToEditProfilePage);
        favouritesButton.setOnClickListener(v -> navigateToFavourites());
        ratingButton.setOnClickListener(v -> navigateToRatings());
    }

    private void goToEditProfilePage(View v) {
        Intent intent = new Intent(this, Customer_EditProfile.class);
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

    private void navigateToFavourites() {
        Intent intent = new Intent(this, Customer_Favourites.class);
        intent.putExtra("customerName", customerName);
        intent.putExtra("customerEmail", customerEmail);
        intent.putExtra("customerID", customerID);
        startActivity(intent);
    }

    private void navigateToRatings() {
        Intent intent = new Intent(this, Customer_Ratings.class);
        intent.putExtra("customerName", customerName);
        intent.putExtra("customerEmail", customerEmail);
        intent.putExtra("customerID", customerID);
        startActivity(intent);
    }
}
