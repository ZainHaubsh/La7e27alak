package com.example.la7e27alak;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class SignupActivity extends AppCompatActivity {

    @SuppressLint("UseSwitchCompatOrMaterialCode")
    private Switch accountTypeSwitch;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.signup);

        dbHelper = new DatabaseHelper(this);

        accountTypeSwitch = findViewById(R.id.switch1);
        Button signUpButton = findViewById(R.id.SignUpBtn);

        accountTypeSwitch.setText(accountTypeSwitch.isChecked() ? "Shop" : "Customer");
        accountTypeSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> accountTypeSwitch.setText(isChecked ? "Shop" : "Customer"));

        signUpButton.setOnClickListener(v -> registerUser());
    }

    private void registerUser() {
        EditText fullNameInput = findViewById(R.id.FullNameEnter);
        EditText emailInput = findViewById(R.id.EmailEnter);
        EditText passwordInput = findViewById(R.id.PasswordEnter);
        EditText confirmPasswordInput = findViewById(R.id.ConfirmPassEnter);

        String fullName = fullNameInput.getText().toString().trim();
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();
        String confirmPassword = confirmPasswordInput.getText().toString().trim();

        if (fullName.isEmpty() || email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, "Invalid email format", Toast.LENGTH_SHORT).show();
            return;
        }
        if ( password.length() < 5 ) {
            Toast.makeText(this, "Password is too short.", Toast.LENGTH_SHORT).show();
            return;
        }
        if ( fullName.length() < 5 ) {
            Toast.makeText(this, "Name is too short.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!password.equals(confirmPassword)) {
            Toast.makeText(this, "Passwords do not match!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (dbHelper.doesEmailExist(email)) {
            Toast.makeText(this, "Email already exists. Please use a different email.", Toast.LENGTH_SHORT).show();
            return;
        }

        String accountType = accountTypeSwitch.isChecked() ? "Shop" : "Customer";
        dbHelper.addUser(fullName, email, password, accountType);
        Toast.makeText(this, accountType + " registered successfully!", Toast.LENGTH_SHORT).show();

        clearFields(fullNameInput, emailInput, passwordInput, confirmPasswordInput);
    }

    private void clearFields(EditText fullNameInput, EditText emailInput, EditText passwordInput, EditText confirmPasswordInput) {
        fullNameInput.setText("");
        emailInput.setText("");
        passwordInput.setText("");
        confirmPasswordInput.setText("");
    }
}
