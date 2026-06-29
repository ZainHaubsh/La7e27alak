package com.example.la7e27alak;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);

        TextView forgotPasswordTextView = findViewById(R.id.ForgetPass);
        forgotPasswordTextView.setOnClickListener(v ->
                Toast.makeText(this, "An email will be sent to your email soon", Toast.LENGTH_SHORT).show()
        );
    }

    public void goToSignupPage(View v) {
        Intent intent = new Intent(this, SignupActivity.class);
        startActivity(intent);
    }

    public void checkLogin(View v) {
        EditText loginName = findViewById(R.id.emailText);
        EditText loginPassword = findViewById(R.id.TextPassword);

        String email = loginName.getText().toString().trim();
        String password = loginPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!validateLogin(email, password)) {
            Toast.makeText(this, "Invalid email or password!", Toast.LENGTH_SHORT).show();
        }
    }

    private boolean validateLogin(String email, String password) {
        try (Cursor customerCursor = dbHelper.getCustomerByEmail(email)) {
            if (customerCursor != null && customerCursor.moveToFirst()) {
                String storedPassword = customerCursor.getString(customerCursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PASSWORD));
                String name = customerCursor.getString(customerCursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USERNAME));
                String type = customerCursor.getString(customerCursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TYPE));
                String loggedId = customerCursor.getString(customerCursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ID));

                if (storedPassword.equals(password)) {
                    if ("Customer".equalsIgnoreCase(type)) {
                        Toast.makeText(this, "Welcome, " + name + "!", Toast.LENGTH_SHORT).show();
                        goToHomePage(name, email, loggedId);
                    } else if ("Shop".equalsIgnoreCase(type)) {
                        Toast.makeText(this, "Welcome, Shop " + name + "!", Toast.LENGTH_SHORT).show();
                        goToShopProfilePage(name, email, loggedId);
                    } else {
                        Toast.makeText(this, "Unknown user type!", Toast.LENGTH_SHORT).show();
                    }
                    return true;
                } else {
                    Toast.makeText(this, "Incorrect password!", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "No user found with this email!", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Log.e(TAG, "Error validating login: ", e);
            Toast.makeText(this, "An error occurred!", Toast.LENGTH_SHORT).show();
        }
        return false;
    }

    private void goToHomePage(String customerName, String customerEmail, String loggedId) {
        Intent intent = new Intent(this, Customer_Home.class);
        intent.putExtra("customerName", customerName);
        intent.putExtra("customerEmail", customerEmail);
        intent.putExtra("customerID", loggedId);
        startActivity(intent);
    }

    private void goToShopProfilePage(String shopName, String shopEmail, String loggedId) {
        Intent intent = new Intent(this, Shop_Profile.class);
        intent.putExtra("shopName", shopName);
        intent.putExtra("shopEmail", shopEmail);
        intent.putExtra("shopID", loggedId);
        startActivity(intent);
    }
}
