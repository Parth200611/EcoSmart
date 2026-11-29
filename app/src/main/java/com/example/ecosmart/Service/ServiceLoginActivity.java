
package com.example.ecosmart.Service;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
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

public class ServiceLoginActivity extends AppCompatActivity {

    private static final String TAG = "StaffLogin";
    private static final String PREF_NAME = "EcoSmartPrefs";

    private TextInputLayout tilStaffMobile, tilStaffPassword;

    private TextInputEditText etStaffMobile, etStaffPassword;

    private MaterialButton btnStaffLogin;

    private ProgressBar progressStaffLogin;

    private ImageView ivBack;

    // --------------------------------------------------
    // ON CREATE
    // --------------------------------------------------

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        AppCompatDelegate.setDefaultNightMode(
                AppCompatDelegate.MODE_NIGHT_NO
        );

        setContentView(R.layout.activity_service_login);

        // White status and navigation bars
        getWindow().setStatusBarColor(Color.WHITE);
        getWindow().setNavigationBarColor(Color.WHITE);

        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR |
                        View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        );

        // Check existing staff session FIRST
        if (checkExistingSession()) {
            return;
        }

        initializeViews();
        initializeClicks();
    }

    // --------------------------------------------------
    // CHECK EXISTING LOGIN SESSION
    // --------------------------------------------------

    private boolean checkExistingSession() {

        SharedPreferences preferences =
                getSharedPreferences(PREF_NAME, MODE_PRIVATE);

        boolean isLoggedIn =
                preferences.getBoolean("isLoggedIn", false);

        String role =
                preferences.getString("userRole", "");

        int staffId =
                preferences.getInt("staffId", 0);

        if (isLoggedIn &&
                "SERVICE".equals(role) &&
                staffId > 0) {

            Log.d(TAG, "Existing staff session found");

            openStaffDashboard();

            return true;
        }

        return false;
    }

    // --------------------------------------------------
    // INITIALIZE VIEWS
    // --------------------------------------------------

    private void initializeViews() {

        tilStaffMobile = findViewById(R.id.tilStaffMobile);
        tilStaffPassword = findViewById(R.id.tilStaffPassword);

        etStaffMobile = findViewById(R.id.etStaffMobile);
        etStaffPassword = findViewById(R.id.etStaffPassword);

        btnStaffLogin = findViewById(R.id.btnStaffLogin);

        progressStaffLogin = findViewById(R.id.progressStaffLogin);

        ivBack = findViewById(R.id.ivBack);
    }

    // --------------------------------------------------
    // CLICK LISTENERS
    // --------------------------------------------------

    private void initializeClicks() {

        btnStaffLogin.setOnClickListener(v -> validateLogin());

        ivBack.setOnClickListener(v -> finish());
    }

    // --------------------------------------------------
    // VALIDATE LOGIN
    // --------------------------------------------------

    private void validateLogin() {

        String mobile = etStaffMobile.getText() == null
                ? ""
                : etStaffMobile.getText().toString().trim();

        String password = etStaffPassword.getText() == null
                ? ""
                : etStaffPassword.getText().toString();

        tilStaffMobile.setError(null);
        tilStaffPassword.setError(null);

        if (TextUtils.isEmpty(mobile)) {

            tilStaffMobile.setError("Enter mobile number");
            etStaffMobile.requestFocus();
            return;
        }

        if (!mobile.matches("^[0-9]{10,15}$")) {

            tilStaffMobile.setError("Enter valid mobile number");
            etStaffMobile.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(password)) {

            tilStaffPassword.setError("Enter password");
            etStaffPassword.requestFocus();
            return;
        }

        if (password.length() < 6) {

            tilStaffPassword.setError(
                    "Password must contain at least 6 characters"
            );

            etStaffPassword.requestFocus();
            return;
        }

        staffLogin(mobile, password);
    }

    // --------------------------------------------------
    // STAFF LOGIN API
    // --------------------------------------------------

    private void staffLogin(String mobile, String password) {

        setLoading(true);

        StringRequest request = new StringRequest(
                Request.Method.POST,
                URLS.get_staff,

                response -> {

                    setLoading(false);

                    try {

                        Log.d(TAG, "Login Response: " + response);

                        JSONObject jsonObject =
                                new JSONObject(response);

                        boolean status =
                                jsonObject.optBoolean("status", false);

                        String message =
                                jsonObject.optString(
                                        "message",
                                        "Something went wrong"
                                );

                        if (status) {

                            JSONObject data =
                                    jsonObject.getJSONObject("data");

                            JSONObject staff =
                                    data.getJSONObject("staff");

                            // Get staff details
                            int staffId = staff.optInt("id", 0);

                            String fullName =
                                    staff.optString("full_name", "");

                            String staffMobile =
                                    staff.optString("mobile", "");

                            String email =
                                    staff.optString("email", "");

                            String profilePhoto =
                                    staff.optString("profile_photo", "");

                            String gender =
                                    staff.optString("gender", "");

                            String dateOfBirth =
                                    staff.optString("date_of_birth", "");

                            String state =
                                    staff.optString("state", "");

                            String city =
                                    staff.optString("city", "");

                            String address =
                                    staff.optString("address", "");

                            String employeeId =
                                    staff.optString("employee_id", "");

                            String joiningDate =
                                    staff.optString("joining_date", "");

                            String accountStatus =
                                    staff.optString("account_status", "");

                            String createdAt =
                                    staff.optString("created_at", "");

                            String updatedAt =
                                    staff.optString("updated_at", "");

                            // Verify returned staff data
                            if (staffId <= 0 ||
                                    !"Active".equals(accountStatus)) {

                                Toast.makeText(
                                        ServiceLoginActivity.this,
                                        "Unable to verify staff account",
                                        Toast.LENGTH_LONG
                                ).show();

                                return;
                            }

                            // Save staff session
                            saveStaffSession(
                                    staffId,
                                    fullName,
                                    staffMobile,
                                    email,
                                    profilePhoto,
                                    gender,
                                    dateOfBirth,
                                    state,
                                    city,
                                    address,
                                    employeeId,
                                    joiningDate,
                                    accountStatus,
                                    createdAt,
                                    updatedAt
                            );

                            Toast.makeText(
                                    ServiceLoginActivity.this,
                                    "Welcome " + fullName,
                                    Toast.LENGTH_SHORT
                            ).show();

                            openStaffDashboard();

                        } else {

                            Toast.makeText(
                                    ServiceLoginActivity.this,
                                    message,
                                    Toast.LENGTH_LONG
                            ).show();
                        }

                    } catch (Exception e) {

                        Log.e(TAG, "JSON Parsing Error: ", e);

                        Toast.makeText(
                                ServiceLoginActivity.this,
                                "Invalid server response",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                },

                error -> {

                    setLoading(false);

                    Log.e(TAG, "Volley Error: " + error.toString());

                    Toast.makeText(
                            ServiceLoginActivity.this,
                            "Unable to connect to server. Check your API URL.",
                            Toast.LENGTH_LONG
                    ).show();
                }

        ) {

            @Override
            protected Map<String, String> getParams() {

                Map<String, String> params = new HashMap<>();

                params.put("mobile", mobile);
                params.put("password", password);

                return params;
            }
        };

        request.setRetryPolicy(new DefaultRetryPolicy(
                15000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        ));

        Volley.newRequestQueue(this).add(request);
    }

    // --------------------------------------------------
    // SAVE STAFF SESSION
    // --------------------------------------------------

    private void saveStaffSession(
            int staffId,
            String fullName,
            String mobile,
            String email,
            String profilePhoto,
            String gender,
            String dateOfBirth,
            String state,
            String city,
            String address,
            String employeeId,
            String joiningDate,
            String accountStatus,
            String createdAt,
            String updatedAt
    ) {

        SharedPreferences preferences =
                getSharedPreferences(PREF_NAME, MODE_PRIVATE);

        SharedPreferences.Editor editor = preferences.edit();

        // Clear previous account session
        editor.clear();

        // Login status
        editor.putBoolean("isLoggedIn", true);

        // Application role
        editor.putString("userRole", "SERVICE");

        // Staff identity
        editor.putInt("staffId", staffId);

        editor.putString("full_name", fullName);
        editor.putString("mobile", mobile);
        editor.putString("email", email);
        editor.putString("profile_photo", profilePhoto);

        // Personal details
        editor.putString("gender", gender);
        editor.putString("date_of_birth", dateOfBirth);

        editor.putString("state", state);
        editor.putString("city", city);
        editor.putString("address", address);

        // Employee details
        editor.putString("employee_id", employeeId);
        editor.putString("joining_date", joiningDate);

        editor.putString("account_status", accountStatus);

        editor.putString("created_at", createdAt);
        editor.putString("updated_at", updatedAt);

        editor.apply();

        Log.d(TAG, "Staff session saved successfully");
    }

    // --------------------------------------------------
    // OPEN STAFF DASHBOARD
    // --------------------------------------------------

    private void openStaffDashboard() {

        Intent intent = new Intent(
                ServiceLoginActivity.this,
                ServiceDashboardActivity.class
        );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);

        finish();
    }

    // --------------------------------------------------
    // LOADING STATE
    // --------------------------------------------------

    private void setLoading(boolean loading) {

        if (loading) {

            btnStaffLogin.setEnabled(false);
            btnStaffLogin.setText("Please wait...");

            progressStaffLogin.setVisibility(View.VISIBLE);

        } else {

            btnStaffLogin.setEnabled(true);
            btnStaffLogin.setText("Login to Staff Account");

            progressStaffLogin.setVisibility(View.GONE);
        }
    }
}
