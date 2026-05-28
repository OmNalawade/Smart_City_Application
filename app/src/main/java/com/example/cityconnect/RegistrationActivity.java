package com.example.cityconnect;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.cityconnect.LoginActivity;

public class RegistrationActivity extends AppCompatActivity {

    EditText etFullName, etUsername, etEmail, etPhone, etPassword, etConfirmPassword;
    Button btnRegister;
    TextView tvLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registration);  // link to your XML file

        // Initialize views
        etFullName = findViewById(R.id.etFullName);
        etUsername = findViewById(R.id.etUsername);
        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        btnRegister = findViewById(R.id.btnRegister);
        tvLogin = findViewById(R.id.tvLogin);

        // Register button click
        btnRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                registerUser();
            }
        });

        // Go to Login screen
        tvLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(RegistrationActivity.this, LoginActivity.class);
                startActivity(intent);
                finish();
            }
        });
    }

    private void registerUser() {
        String fullName = etFullName.getText().toString().trim();
        String username = etUsername.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();


        if (TextUtils.isEmpty(fullName)) {
            etFullName.setError("Full Name required");
            return;
        } else if (fullName.length() < 3) {
            etFullName.setError("Name must be at least 3 characters");
            return;
        } else if (!fullName.matches("[a-zA-Z ]+")) {
            etFullName.setError("Name should only contain letters");
            return;
        }


        if (TextUtils.isEmpty(username)) {
            etUsername.setError("Username required");
            return;
        } else if (username.length() < 5) {
            etUsername.setError("Username must be at least 5 characters");
            return;
        } else if (!username.matches("^[a-zA-Z0-9_]+$")) {
            etUsername.setError("Only letters, numbers, and _ allowed");
            return;
        }


        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Email required");
            return;
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Enter valid email");
            return;
        }


        if (TextUtils.isEmpty(phone)) {
            etPhone.setError("Phone required");
            return;
        } else if (phone.length() != 10) {
            etPhone.setError("Phone must be 10 digits");
            return;
        } else if (!phone.matches("[0-9]+")) {
            etPhone.setError("Only numbers allowed");
            return;
        }


        if (TextUtils.isEmpty(password)) {
            etPassword.setError("Password required");
            return;
        } else if (password.length() < 6) {
            etPassword.setError("Password must be at least 6 characters");
            return;
        } else if (!password.matches(".*[A-Z].*")) {
            etPassword.setError("Must contain 1 uppercase letter");
            return;
        } else if (!password.matches(".*[a-z].*")) {
            etPassword.setError("Must contain 1 lowercase letter");
            return;
        } else if (!password.matches(".*[0-9].*")) {
            etPassword.setError("Must contain 1 digit");
            return;
        } else if (!password.matches(".*[@#$%^&+=!].*")) {
            etPassword.setError("Must contain 1 special character");
            return;
        }


        if (TextUtils.isEmpty(confirmPassword)) {
            etConfirmPassword.setError("Confirm your password");
            return;
        } else if (!password.equals(confirmPassword)) {
            etConfirmPassword.setError("Passwords do not match");
            return;
        }

        Toast.makeText(this, "Registration Successful!", Toast.LENGTH_SHORT).show();


        Intent intent = new Intent(RegistrationActivity.this, LoginActivity.class);
        startActivity(intent);
        finish();
    }
}