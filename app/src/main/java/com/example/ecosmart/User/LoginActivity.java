
package com.example.ecosmart.User;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import com.example.ecosmart.Comman.URLS;
import com.example.ecosmart.R;
import com.example.ecosmart.Service.ServiceLoginActivity;
import com.example.ecosmart.Admin.AdminDashboardActivity;

import com.google.android.material.textfield.TextInputLayout;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class LoginActivity extends AppCompatActivity {

    private static final String TAG = "EcoSmartLogin";

    private static final String LOGIN_URL = URLS.Login_user;

    private static final String PREF_NAME = "EcoSmartPrefs";

    // Special login credentials
    private static final String SPECIAL_MOBILE = "1234567890";
    private static final String SERVICE_PASSWORD = "Service@123";
    private static final String ADMIN_PASSWORD = "admin@123";

    // Header
    TextView tvHeaderAppName, tvHeaderTagline;

    // Welcome
    TextView tvWelcomeTitle, tvWelcomeSubtitle;

    // Login fields
    TextView tvMobileLabel, tvCountryCodePrefix;
    EditText etMobileNumber;

    TextView tvPasswordLabel;
    TextInputLayout tilPassword;
    EditText etPassword;

    // Buttons and navigation
    TextView tvForgotPassword;
    Button btnLogin;
    TextView tvNoAccountPrompt, tvCreateAccount;

    // Bottom
    TextView tvBottomEcoMessage;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        AppCompatDelegate.setDefaultNightMode(
                AppCompatDelegate.MODE_NIGHT_NO
        );

        setContentView(R.layout.activity_login);

        // White status and navigation bars
        getWindow().setStatusBarColor(Color.WHITE);
        getWindow().setNavigationBarColor(Color.WHITE);

        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR |
                        View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        );

        initializeViews();

        // Check existing login session
        if (isUserLoggedIn()) {
            openSavedRoleScreen();
            return;
        }

        initializeClicks();
    }




    // Initialize XML views
    private void initializeViews() {

        tvHeaderAppName = findViewById(R.id.tvHeaderAppName);
        tvHeaderTagline = findViewById(R.id.tvHeaderTagline);

        tvWelcomeTitle = findViewById(R.id.tvWelcomeTitle);
        tvWelcomeSubtitle = findViewById(R.id.tvWelcomeSubtitle);

        tvMobileLabel = findViewById(R.id.tvMobileLabel);
        tvCountryCodePrefix = findViewById(R.id.tvCountryCodePrefix);
        etMobileNumber = findViewById(R.id.etMobileNumber);

        tvPasswordLabel = findViewById(R.id.tvPasswordLabel);
        tilPassword = findViewById(R.id.tilPassword);
        etPassword = findViewById(R.id.etPassword);

        tvForgotPassword = findViewById(R.id.tvForgotPassword);
        btnLogin = findViewById(R.id.btnLogin);

        tvNoAccountPrompt = findViewById(R.id.tvNoAccountPrompt);
        tvCreateAccount = findViewById(R.id.tvCreateAccount);

        tvBottomEcoMessage = findViewById(R.id.tvBottomEcoMessage);
    }


    // Click listeners
    private void initializeClicks() {

        btnLogin.setOnClickListener(v -> validateLogin());

        // Register page
        tvCreateAccount.setOnClickListener(v -> {

            Intent intent = new Intent(
                    LoginActivity.this,
                    RegisterActivity.class
            );

            startActivity(intent);
        });

        // Forgot password page
        tvForgotPassword.setOnClickListener(v -> {

            Intent intent = new Intent(
                    LoginActivity.this,
                    ForgotPasswordActivity.class
            );

            startActivity(intent);
        });
    }


    // Check whether a session exists
    private boolean isUserLoggedIn() {

        SharedPreferences preferences =
                getSharedPreferences(PREF_NAME, MODE_PRIVATE);

        return preferences.getBoolean("isLoggedIn", false);
    }


    // Navigate according to saved role
    private void openSavedRoleScreen() {

        SharedPreferences preferences =
                getSharedPreferences(PREF_NAME, MODE_PRIVATE);

        String role = preferences.getString("userRole", "");

        switch (role) {

            case "USER":
                openDashboard();
                break;

            case "SERVICE":
                openServiceLoginPage();
                break;

            case "ADMIN":
                openAdminDashboard();
                break;

            default:
                preferences.edit().clear().apply();
                initializeClicks();
                break;
        }
    }


    // Validate login
    private void validateLogin() {

        String mobile = etMobileNumber.getText()
                .toString().trim();

        String password = etPassword.getText()
                .toString().trim();

        if (mobile.isEmpty()) {
            etMobileNumber.setError("Enter mobile number");
            etMobileNumber.requestFocus();
            return;
        }

        if (!mobile.matches("^[0-9]{10}$")) {
            etMobileNumber.setError("Enter valid 10 digit mobile number");
            etMobileNumber.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            etPassword.setError("Enter password");
            etPassword.requestFocus();
            return;
        }


        // SERVICE LOGIN
        if (mobile.equals(SPECIAL_MOBILE) &&
                password.equals(SERVICE_PASSWORD)) {

            saveSpecialLogin("SERVICE");

            Toast.makeText(
                    this,
                    "Service login successful",
                    Toast.LENGTH_SHORT
            ).show();

            openServiceLoginPage();
            return;
        }


        // ADMIN LOGIN
        if (mobile.equals(SPECIAL_MOBILE) &&
                password.equals(ADMIN_PASSWORD)) {

            saveSpecialLogin("ADMIN");

            Toast.makeText(
                    this,
                    "Admin login successful",
                    Toast.LENGTH_SHORT
            ).show();

            openAdminDashboard();
            return;
        }


        // NORMAL USER LOGIN THROUGH PHP API
        loginUser(mobile, password);
    }


    // Save SERVICE or ADMIN session
    private void saveSpecialLogin(String role) {

        SharedPreferences preferences =
                getSharedPreferences(PREF_NAME, MODE_PRIVATE);

        preferences.edit()
                .clear()
                .putBoolean("isLoggedIn", true)
                .putString("userRole", role)
                .putString("mobile", SPECIAL_MOBILE)
                .apply();
    }


    // PHP API login for normal users
    private void loginUser(String mobile, String password) {

        btnLogin.setEnabled(false);
        btnLogin.setText("Please wait...");

        StringRequest request = new StringRequest(
                Request.Method.POST,
                LOGIN_URL,

                response -> {

                    btnLogin.setEnabled(true);
                    btnLogin.setText("Login");

                    try {

                        Log.d(TAG, "Login Response: " + response);

                        JSONObject jsonObject =
                                new JSONObject(response);

                        boolean status =
                                jsonObject.getBoolean("status");

                        String message =
                                jsonObject.getString("message");

                        if (status) {

                            JSONObject user =
                                    jsonObject.getJSONObject("user");

                            int userId = user.optInt("id");

                            String fullName =
                                    user.optString("full_name", "");

                            String userMobile =
                                    user.optString("mobile", "");

                            String email =
                                    user.optString("email", "");

                            String profilePhoto =
                                    user.isNull("profile_photo")
                                            ? ""
                                            : user.optString("profile_photo", "");

                            String state =
                                    user.optString("state", "");

                            String city =
                                    user.optString("city", "");

                            String address =
                                    user.isNull("address")
                                            ? ""
                                            : user.optString("address", "");

                            String userType =
                                    user.optString("user_type", "citizen");

                            String accountStatus =
                                    user.optString("account_status", "");

                            String createdAt =
                                    user.optString("created_at", "");

                            String updatedAt =
                                    user.optString("updated_at", "");

                            // Save USER session
                            saveUserSession(
                                    userId,
                                    fullName,
                                    userMobile,
                                    email,
                                    profilePhoto,
                                    state,
                                    city,
                                    address,
                                    userType,
                                    accountStatus,
                                    createdAt,
                                    updatedAt
                            );

                            Toast.makeText(
                                    LoginActivity.this,
                                    "Welcome " + fullName,
                                    Toast.LENGTH_SHORT
                            ).show();

                            openDashboard();

                        } else {

                            Toast.makeText(
                                    LoginActivity.this,
                                    message,
                                    Toast.LENGTH_LONG
                            ).show();
                        }

                    } catch (Exception e) {

                        Log.e(TAG, "JSON Error: ", e);

                        Toast.makeText(
                                LoginActivity.this,
                                "Invalid server response",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                },

                error -> {

                    btnLogin.setEnabled(true);
                    btnLogin.setText("Login");

                    Log.e(TAG, "Volley Error: " + error.toString());

                    Toast.makeText(
                            LoginActivity.this,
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


    // Save normal USER session
    private void saveUserSession(
            int userId,
            String fullName,
            String mobile,
            String email,
            String profilePhoto,
            String state,
            String city,
            String address,
            String userType,
            String accountStatus,
            String createdAt,
            String updatedAt
    ) {

        SharedPreferences preferences =
                getSharedPreferences(PREF_NAME, MODE_PRIVATE);

        SharedPreferences.Editor editor = preferences.edit();

        editor.clear();

        editor.putBoolean("isLoggedIn", true);

        editor.putInt("userId", userId);

        editor.putString("full_name", fullName);
        editor.putString("mobile", mobile);
        editor.putString("email", email);
        editor.putString("profile_photo", profilePhoto);

        editor.putString("state", state);
        editor.putString("city", city);
        editor.putString("address", address);

        // App role
        editor.putString("userRole", "USER");

        // Database role
        editor.putString("user_type", userType);

        editor.putString("account_status", accountStatus);

        editor.putString("created_at", createdAt);
        editor.putString("updated_at", updatedAt);

        editor.apply();
    }


    // Open USER dashboard
    private void openDashboard() {

        Intent intent = new Intent(
                LoginActivity.this,
                UserDashboardActivity.class
        );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }


    // Open SERVICE page
    private void openServiceLoginPage() {

        Intent intent = new Intent(
                LoginActivity.this,
                ServiceLoginActivity.class
        );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }


    // Open ADMIN dashboard
    private void openAdminDashboard() {

        Intent intent = new Intent(
                LoginActivity.this,
                AdminDashboardActivity.class
        );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }
}
