
package com.example.ecosmart.User.ProfileFargment;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.ecosmart.Comman.URLS;
import com.example.ecosmart.R;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class UpdateUserProfileActivity extends AppCompatActivity {

    private static final String TAG = "UpdateUserProfile";

    private EditText etFullName, etMobile, etEmail;
    private EditText etState, etCity, etAddress;

    private Button btnSaveProfile;
    private ImageView back;

    private SharedPreferences preferences;
    private int userId;

    private RequestQueue requestQueue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_update_user_profile);

        // Status and navigation bars
        getWindow().setStatusBarColor(Color.WHITE);
        getWindow().setNavigationBarColor(Color.WHITE);
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR |
                        View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        );

        // SharedPreferences
        preferences = getSharedPreferences("EcoSmartPrefs", MODE_PRIVATE);

        // Get logged-in user ID
        userId = preferences.getInt("userId", 0);

        requestQueue = Volley.newRequestQueue(this);

        // Initialize views
        initializeViews();

        // Back button
        back.setOnClickListener(v -> finish());

        // Check user ID
        if (userId <= 0) {
            Toast.makeText(this,
                    "User session not found. Please login again.",
                    Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // Fetch existing user details
        getUserProfile();

        // Update profile button
        btnSaveProfile.setOnClickListener(v -> updateUserProfile());
    }

    private void initializeViews() {

        back = findViewById(R.id.back);

        etFullName = findViewById(R.id.etFullName);
        etMobile = findViewById(R.id.etMobile);
        etEmail = findViewById(R.id.etEmail);

        etState = findViewById(R.id.etState);
        etCity = findViewById(R.id.etCity);
        etAddress = findViewById(R.id.etAddress);

        btnSaveProfile = findViewById(R.id.btnSaveProfile);
    }

    // -----------------------------------------
    // FETCH USER PROFILE
    // -----------------------------------------

    private void getUserProfile() {

        StringRequest request = new StringRequest(
                Request.Method.POST,
                URLS.get_user_data,

                response -> {
                    try {
                        Log.d(TAG, "Profile Response: " + response);

                        JSONObject jsonObject = new JSONObject(response);

                        boolean status = jsonObject.optBoolean("status", false);

                        if (status) {

                            JSONObject userObject =
                                    jsonObject.getJSONObject("user");

                            // Fill EditText fields
                            etFullName.setText(
                                    userObject.optString("full_name", "")
                            );

                            etMobile.setText(
                                    userObject.optString("mobile", "")
                            );

                            etEmail.setText(
                                    userObject.optString("email", "")
                            );

                            etState.setText(
                                    userObject.optString("state", "")
                            );

                            etCity.setText(
                                    userObject.optString("city", "")
                            );

                            etAddress.setText(
                                    userObject.optString("address", "")
                            );

                        } else {

                            String message = jsonObject.optString(
                                    "message",
                                    "Unable to fetch profile"
                            );

                            Toast.makeText(
                                    this,
                                    message,
                                    Toast.LENGTH_SHORT
                            ).show();
                        }

                    } catch (Exception e) {

                        Log.e(TAG, "Profile Parsing Error: ", e);

                        Toast.makeText(
                                this,
                                "Invalid server response",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                },

                error -> {
                    Log.e(TAG, "Profile Fetch Error: " + error.toString());

                    Toast.makeText(
                            this,
                            "Network error while loading profile",
                            Toast.LENGTH_SHORT
                    ).show();
                }
        ) {
            @Override
            protected Map<String, String> getParams() {

                Map<String, String> params = new HashMap<>();

                params.put("user_id", String.valueOf(userId));

                return params;
            }
        };

        requestQueue.add(request);
    }

    // -----------------------------------------
    // UPDATE USER PROFILE
    // -----------------------------------------

    private void updateUserProfile() {

        String fullName = etFullName.getText().toString().trim();
        String mobile = etMobile.getText().toString().trim();
        String email = etEmail.getText().toString().trim();

        String state = etState.getText().toString().trim();
        String city = etCity.getText().toString().trim();
        String address = etAddress.getText().toString().trim();

        // Validation
        if (TextUtils.isEmpty(fullName)) {
            etFullName.setError("Enter your full name");
            etFullName.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(mobile)) {
            etMobile.setError("Enter mobile number");
            etMobile.requestFocus();
            return;
        }

        if (!mobile.matches("^[0-9]{10}$")) {
            etMobile.setError("Enter a valid 10-digit mobile number");
            etMobile.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Enter email address");
            etEmail.requestFocus();
            return;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Enter a valid email address");
            etEmail.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(state)) {
            etState.setError("Enter state");
            etState.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(city)) {
            etCity.setError("Enter city");
            etCity.requestFocus();
            return;
        }

        // Prevent multiple clicks
        btnSaveProfile.setEnabled(false);
        btnSaveProfile.setText("Updating...");

        StringRequest request = new StringRequest(
                Request.Method.POST,
                URLS.update_user,

                response -> {

                    try {
                        Log.d(TAG, "Update Response: " + response);

                        JSONObject jsonObject = new JSONObject(response);

                        boolean status = jsonObject.optBoolean("status", false);

                        String message = jsonObject.optString(
                                "message",
                                "Something went wrong"
                        );

                        if (status) {

                            // Get updated user data
                            JSONObject userObject =
                                    jsonObject.getJSONObject("user");

                            // Save updated details in SharedPreferences
                            saveUserData(userObject);

                            Toast.makeText(
                                    this,
                                    "Profile updated successfully",
                                    Toast.LENGTH_SHORT
                            ).show();

                            // Return to previous screen
                            finish();

                        } else {

                            Toast.makeText(
                                    this,
                                    message,
                                    Toast.LENGTH_LONG
                            ).show();
                        }

                    } catch (Exception e) {

                        Log.e(TAG, "Update Parsing Error: ", e);

                        Toast.makeText(
                                this,
                                "Invalid server response",
                                Toast.LENGTH_SHORT
                        ).show();

                    } finally {

                        btnSaveProfile.setEnabled(true);
                        btnSaveProfile.setText("Update Profile");
                    }
                },

                error -> {

                    Log.e(TAG, "Update Error: " + error.toString());

                    Toast.makeText(
                            this,
                            "Network error. Please try again.",
                            Toast.LENGTH_SHORT
                    ).show();

                    btnSaveProfile.setEnabled(true);
                    btnSaveProfile.setText("Update Profile");
                }
        ) {
            @Override
            protected Map<String, String> getParams() {

                Map<String, String> params = new HashMap<>();

                params.put("user_id", String.valueOf(userId));
                params.put("full_name", fullName);
                params.put("mobile", mobile);
                params.put("email", email);
                params.put("state", state);
                params.put("city", city);
                params.put("address", address);

                return params;
            }
        };

        requestQueue.add(request);
    }

    // -----------------------------------------
    // SAVE UPDATED DATA IN SHAREDPREFERENCES
    // -----------------------------------------

    private void saveUserData(JSONObject userObject) {

        SharedPreferences.Editor editor = preferences.edit();

        editor.putInt("userId", userObject.optInt("id", userId));

        editor.putString(
                "full_name",
                userObject.optString("full_name", "")
        );

        editor.putString(
                "mobile",
                userObject.optString("mobile", "")
        );

        editor.putString(
                "email",
                userObject.optString("email", "")
        );

        editor.putString(
                "state",
                userObject.optString("state", "")
        );

        editor.putString(
                "city",
                userObject.optString("city", "")
        );

        editor.putString(
                "address",
                userObject.optString("address", "")
        );

        editor.putString(
                "profile_photo",
                userObject.optString("profile_photo", "")
        );

        editor.putString(
                "user_type",
                userObject.optString("user_type", "citizen")
        );

        editor.putString(
                "account_status",
                userObject.optString("account_status", "Active")
        );

        editor.putString(
                "created_at",
                userObject.optString("created_at", "")
        );

        editor.putString(
                "updated_at",
                userObject.optString("updated_at", "")
        );

        editor.apply();
    }
}
