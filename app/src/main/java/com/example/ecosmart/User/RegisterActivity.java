
package com.example.ecosmart.User;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import com.example.ecosmart.Comman.URLS;
import com.example.ecosmart.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    // Header
    TextView tvRegisterAppName, tvRegisterTagline;

    // Registration fields
    EditText etFullName, etMobileNumber, etEmail;
    TextInputEditText etPassword, etConfirmPassword;

    // Password layouts
    TextInputLayout tilRegisterPassword, tilConfirmPassword;

    // Location fields
    EditText etState, etCity, etAddress;

    // Buttons and navigation
    MaterialButton btnRegister;
    TextView tvAlreadyHaveAccount, tvLogin;

    // Request Queue
    RequestQueue requestQueue;

    // Change this URL according to your XAMPP server
    private static final String REGISTER_URL = URLS.register_User;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        AppCompatDelegate.setDefaultNightMode(
                AppCompatDelegate.MODE_NIGHT_NO
        );

        setContentView(R.layout.activity_register);

        // White status and navigation bars
        getWindow().setStatusBarColor(Color.WHITE);
        getWindow().setNavigationBarColor(Color.WHITE);

        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR |
                        View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        );

        initializeViews();

        requestQueue = Volley.newRequestQueue(this);

        initializeClicks();
    }


    // Initialize XML Views
    private void initializeViews() {

        // Header
        tvRegisterAppName = findViewById(R.id.tvRegisterAppName);
        tvRegisterTagline = findViewById(R.id.tvRegisterTagline);

        // Personal information
        etFullName = findViewById(R.id.etFullName);
        etMobileNumber = findViewById(R.id.etMobileNumber);
        etEmail = findViewById(R.id.etEmail);

        // Password
        tilRegisterPassword = findViewById(R.id.tilRegisterPassword);
        etPassword = findViewById(R.id.etPassword);

        tilConfirmPassword = findViewById(R.id.tilConfirmPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);

        // Location
        etState = findViewById(R.id.etState);
        etCity = findViewById(R.id.etCity);
        etAddress = findViewById(R.id.etAddress);

        // Buttons
        btnRegister = findViewById(R.id.btnRegister);

        tvAlreadyHaveAccount =
                findViewById(R.id.tvAlreadyHaveAccount);

        tvLogin = findViewById(R.id.tvLogin);
    }


    // Click Events
    private void initializeClicks() {

        btnRegister.setOnClickListener(v -> validateRegistration());

        tvLogin.setOnClickListener(v -> {
            Intent intent = new Intent(
                    RegisterActivity.this,
                    LoginActivity.class
            );

            startActivity(intent);
            finish();
        });
    }


    // Validate Registration Form
    private void validateRegistration() {

        String fullName = etFullName.getText().toString().trim();
        String mobile = etMobileNumber.getText().toString().trim();
        String email = etEmail.getText().toString().trim();

        String password = etPassword.getText().toString();
        String confirmPassword =
                etConfirmPassword.getText().toString();

        String state = etState.getText().toString().trim();
        String city = etCity.getText().toString().trim();
        String address = etAddress.getText().toString().trim();


        // Empty field validation
        if (fullName.isEmpty()) {
            etFullName.setError("Enter your full name");
            etFullName.requestFocus();
            return;
        }

        if (mobile.isEmpty()) {
            etMobileNumber.setError("Enter mobile number");
            etMobileNumber.requestFocus();
            return;
        }

        if (mobile.length() != 10 ||
                !mobile.matches("[0-9]{10}")) {

            etMobileNumber.setError(
                    "Enter valid 10 digit mobile number"
            );

            etMobileNumber.requestFocus();
            return;
        }

        if (email.isEmpty()) {
            etEmail.setError("Enter email address");
            etEmail.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Enter valid email address");
            etEmail.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            etPassword.setError("Create your password");
            etPassword.requestFocus();
            return;
        }

        if (password.length() < 8) {
            etPassword.setError(
                    "Password must contain at least 8 characters"
            );

            etPassword.requestFocus();
            return;
        }

        if (confirmPassword.isEmpty()) {
            etConfirmPassword.setError(
                    "Confirm your password"
            );

            etConfirmPassword.requestFocus();
            return;
        }

        if (!password.equals(confirmPassword)) {
            etConfirmPassword.setError(
                    "Passwords do not match"
            );

            etConfirmPassword.requestFocus();
            return;
        }

        if (state.isEmpty()) {
            etState.setError("Enter your state");
            etState.requestFocus();
            return;
        }

        if (city.isEmpty()) {
            etCity.setError("Enter your city");
            etCity.requestFocus();
            return;
        }

        // All validations passed
        registerUser(
                fullName,
                mobile,
                email,
                password,
                confirmPassword,
                state,
                city,
                address
        );
    }


    // Register User API
    private void registerUser(
            String fullName,
            String mobile,
            String email,
            String password,
            String confirmPassword,
            String state,
            String city,
            String address
    ) {

        btnRegister.setEnabled(false);
        btnRegister.setText("Creating Account...");

        StringRequest stringRequest = new StringRequest(
                Request.Method.POST,
                REGISTER_URL,

                response -> {

                    btnRegister.setEnabled(true);
                    btnRegister.setText("Create Account");

                    try {

                        JSONObject jsonObject =
                                new JSONObject(response);

                        boolean status =
                                jsonObject.getBoolean("status");

                        String message =
                                jsonObject.getString("message");

                        if (status) {

                            Toast.makeText(
                                    RegisterActivity.this,
                                    message,
                                    Toast.LENGTH_LONG
                            ).show();

                            // Navigate to Login
                            Intent intent = new Intent(
                                    RegisterActivity.this,
                                    LoginActivity.class
                            );

                            intent.setFlags(
                                    Intent.FLAG_ACTIVITY_CLEAR_TOP |
                                            Intent.FLAG_ACTIVITY_SINGLE_TOP
                            );

                            startActivity(intent);
                            finish();

                        } else {

                            Toast.makeText(
                                    RegisterActivity.this,
                                    message,
                                    Toast.LENGTH_LONG
                            ).show();
                        }

                    } catch (Exception e) {

                        Toast.makeText(
                                RegisterActivity.this,
                                "Invalid server response",
                                Toast.LENGTH_LONG
                        ).show();

                        android.util.Log.e(
                                "REGISTER_ERROR",
                                "JSON Error: " + response,
                                e
                        );
                    }
                },

                error -> {

                    btnRegister.setEnabled(true);
                    btnRegister.setText("Create Account");

                    String errorMessage =
                            "Unable to connect to server";

                    if (error.networkResponse != null) {
                        errorMessage += " (HTTP " +
                                error.networkResponse.statusCode + ")";
                    }

                    Toast.makeText(
                            RegisterActivity.this,
                            errorMessage,
                            Toast.LENGTH_LONG
                    ).show();

                    android.util.Log.e(
                            "REGISTER_ERROR",
                            "Volley Error: " + error.toString()
                    );
                }

        ) {

            @Override
            protected Map<String, String> getParams() {

                Map<String, String> params =
                        new HashMap<>();

                params.put("full_name", fullName);
                params.put("mobile", mobile);
                params.put("email", email);
                params.put("password", password);
                params.put("confirm_password", confirmPassword);
                params.put("state", state);
                params.put("city", city);
                params.put("address", address);

                return params;
            }
        };

        requestQueue.add(stringRequest);
    }
}
