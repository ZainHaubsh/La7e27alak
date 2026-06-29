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
import java.util.Objects;

public class Customer_EditProfile extends AppCompatActivity {

    static final int PICK_IMAGE_REQUEST = 1;
    private String customerName;
    private String customerEmail;
    private int userId;

    private EditText usernameEditText, emailEditText, phoneNumberEditText, addressEditText;
    private EditText currentPasswordEditText, newPasswordEditText, confirmPasswordEditText;
    private ImageView profileImageView;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.customer_edit_profile);

        dbHelper = new DatabaseHelper(this);

        profileImageView = findViewById(R.id.profileImageView);
        usernameEditText = findViewById(R.id.customerNameInput);
        emailEditText = findViewById(R.id.customerEmailInput);
        phoneNumberEditText = findViewById(R.id.phoneNumberInput);
        addressEditText = findViewById(R.id.addressInput);
        currentPasswordEditText = findViewById(R.id.oldPasswordInput);
        newPasswordEditText = findViewById(R.id.newPasswordInput);

        Button selectImageButton = findViewById(R.id.selectImageButton);
        Button saveButton = findViewById(R.id.saveChangesButton);
        Button backButton = findViewById(R.id.backButton);

        loadCustomerData();
        loadDetails();

        saveButton.setOnClickListener(v -> saveProfileChanges());
        selectImageButton.setOnClickListener(v -> openImageSelector());
        backButton.setOnClickListener(v -> goToProfilePage());
    }

    private void loadCustomerData() {
        customerName = getIntent().getStringExtra("customerName");
        customerEmail = getIntent().getStringExtra("customerEmail");
        userId = Integer.parseInt(Objects.requireNonNull(getIntent().getStringExtra("customerID")));
    }

    private void loadDetails() {
        Cursor cursor = dbHelper.getUserById(userId);
        if (cursor != null && cursor.moveToFirst()) {
            String userName = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USERNAME));
            String userEmail = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_EMAIL));
            String phoneNumber = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PHONE));
            String address = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ADDRESS));
            byte[] profilePicture = cursor.getBlob(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PROFILE_PICTURE));

            usernameEditText.setText(userName);
            emailEditText.setText(userEmail);
            phoneNumberEditText.setText(phoneNumber != null ? phoneNumber : "");
            addressEditText.setText(address != null ? address : "");

            if (profilePicture != null) {
                Bitmap bitmap = BitmapFactory.decodeByteArray(profilePicture, 0, profilePicture.length);
                profileImageView.setImageBitmap(bitmap);
            }

            cursor.close();
        } else {
            Toast.makeText(this, "Error loading user details.", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void saveProfileChanges() {
        String updatedUsername = usernameEditText.getText().toString().trim();
        String updatedEmail = emailEditText.getText().toString().trim();
        String updatedPhoneNumber = phoneNumberEditText.getText().toString().trim();
        String updatedAddress = addressEditText.getText().toString().trim();
        String currentPassword = currentPasswordEditText.getText().toString().trim();
        String newPassword = newPasswordEditText.getText().toString().trim();

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(updatedEmail).matches()) {
            Toast.makeText(this, "Invalid email format.", Toast.LENGTH_SHORT).show();
            return;
        }

        Cursor cursor = dbHelper.getUserById(userId);
        if (cursor != null && cursor.moveToFirst()) {
            String storedPassword = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PASSWORD));
            cursor.close();

            if (!currentPassword.isEmpty()) {
                if (!currentPassword.equals(storedPassword)) {
                    Toast.makeText(this, "Incorrect current password.", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (!newPassword.isEmpty() && newPassword.length() < 5) {
                    Toast.makeText(this, "New password is too short.", Toast.LENGTH_SHORT).show();
                    return;
                }
            } else {
                if (!newPassword.isEmpty()) {
                    Toast.makeText(this, "Please provide the current password to set a new password.", Toast.LENGTH_SHORT).show();
                    return;
                }
                newPassword = storedPassword;
            }
        }

        boolean updateSuccess = dbHelper.updateUserProfile(userId, updatedUsername, updatedEmail, updatedPhoneNumber, updatedAddress, newPassword);

        if (updateSuccess) {
            Toast.makeText(this, "Profile updated successfully.", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Error updating profile.", Toast.LENGTH_SHORT).show();
        }
    }
    private void goToProfilePage() {
        Intent intent = new Intent(this, Customer_EditProfile.class);
        intent.putExtra("customerName", customerName);
        intent.putExtra("customerEmail", customerEmail);
        intent.putExtra("customerID", userId);
        startActivity(intent);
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
                dbHelper.updateProfilePicture(userId, profilePicture);

                Toast.makeText(this, "Profile picture updated successfully!", Toast.LENGTH_SHORT).show();
            } catch (IOException e) {
                e.printStackTrace();
                Toast.makeText(this, "Failed to load image.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private byte[] getBitmapAsByteArray(Bitmap bitmap) {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 85, outputStream);
        return outputStream.toByteArray();
    }
}
