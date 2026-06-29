package com.example.la7e27alak;

import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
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

public class Shop_EditProfile extends AppCompatActivity {

    private static final int PICK_IMAGE_REQUEST = 1;
    private DatabaseHelper dbHelper;
    private EditText shopNameInput, shopEmailInput, phoneInput, addressInput, websiteInput, passwordInput;
    private ImageView profileImageView;
    private String shopId, shopName, shopEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.shop_edit_profile);

        shopNameInput = findViewById(R.id.customerNameInput);
        shopEmailInput = findViewById(R.id.customerEmailInput);
        phoneInput = findViewById(R.id.phoneNumberInput);
        addressInput = findViewById(R.id.addressInput);
        websiteInput = findViewById(R.id.websiteInput);
        passwordInput = findViewById(R.id.passwordInput);
        profileImageView = findViewById(R.id.profileImageView);

        Button saveChangesButton = findViewById(R.id.saveChangesButton);
        Button selectImageButton = findViewById(R.id.selectImageButton);

        ImageView settingsButton = findViewById(R.id.settingsIcon);
        ImageView profileButton = findViewById(R.id.userIcon);
        ImageView chattingButton = findViewById(R.id.chattingIcon);

        dbHelper = new DatabaseHelper(this);

        loadShopData();
        loadShopDetails();

        saveChangesButton.setOnClickListener(v -> saveChanges());
        selectImageButton.setOnClickListener(v -> openImageSelector());

        settingsButton.setOnClickListener(v -> navigateToSettings());
        profileButton.setOnClickListener(v -> navigateToProfile());
        chattingButton.setOnClickListener(v -> navigateToChatting());
    }
    private void saveChanges() {
        String updatedShopName = shopNameInput.getText().toString().trim();
        String updatedShopEmail = shopEmailInput.getText().toString().trim();
        String updatedPhone = phoneInput.getText().toString().trim();
        String updatedAddress = addressInput.getText().toString().trim();
        String updatedWebsite = websiteInput.getText().toString().trim();
        String updatedPassword = passwordInput.getText().toString().trim();

        // Ensure the shop name and email are not empty
        if (updatedShopName.isEmpty() || updatedShopEmail.isEmpty()) {
            Toast.makeText(this, "Shop name and email cannot be empty", Toast.LENGTH_SHORT).show();
            return;
        }

        // Validate shopId is valid
        if (shopId == null || shopId.isEmpty()) {
            Toast.makeText(this, "Invalid shop ID", Toast.LENGTH_SHORT).show();
            return;
        }

        // Parse the shopId and handle invalid number format
        int parsedShopId;
        try {
            parsedShopId = Integer.parseInt(shopId);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid shop ID format", Toast.LENGTH_SHORT).show();
            return;
        }

        // Update the shop profile in the database
        boolean isUpdated = dbHelper.updateShopProfile(
                parsedShopId,
                updatedShopName,
                updatedShopEmail,
                updatedPhone.isEmpty() ? null : updatedPhone,
                updatedAddress.isEmpty() ? null : updatedAddress,
                updatedPassword.isEmpty() ? null : updatedPassword,
                updatedWebsite.isEmpty() ? null : updatedWebsite
        );

        // Provide feedback based on the result of the update
        if (isUpdated) {
            Toast.makeText(this, "Shop details updated successfully!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Failed to update shop details. Try again.", Toast.LENGTH_SHORT).show();
        }
    }


    private void loadShopDetails() {
        Cursor cursor = dbHelper.getUserById(Integer.parseInt(shopId));
        if (cursor != null && cursor.moveToFirst()) {
            shopName = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USERNAME));
            shopEmail = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_EMAIL));

            shopNameInput.setText(shopName);
            shopEmailInput.setText(shopEmail);

            String phoneNumber = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PHONE));
            if (phoneNumber != null && !phoneNumber.isEmpty()) {
                phoneInput.setText(phoneNumber);
            } else {
                phoneInput.setHint("Phone Number");
            }

            String address = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ADDRESS));
            if (address != null && !address.isEmpty()) {
                addressInput.setText(address);
            } else {
                addressInput.setHint("Address");
            }

            String website = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_WEBSITE));
            if (website != null && !website.isEmpty()) {
                websiteInput.setText(website);
            } else {
                websiteInput.setHint("Website");
            }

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
                Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), imageUri);
                profileImageView.setImageBitmap(bitmap);

                byte[] profilePicture = getBitmapAsByteArray(bitmap);
                boolean isUpdated = dbHelper.updateProfilePicture(Integer.parseInt(shopId), profilePicture);

                if (isUpdated) {
                    Toast.makeText(this, "Profile picture updated successfully!", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Failed to update profile picture.", Toast.LENGTH_SHORT).show();
                }
            } catch (IOException e) {
                Toast.makeText(this, "Failed to load image.", Toast.LENGTH_SHORT).show();
                e.printStackTrace();
            }
        }
    }

    private byte[] getBitmapAsByteArray(Bitmap bitmap) {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 85, outputStream);
        return outputStream.toByteArray();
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
