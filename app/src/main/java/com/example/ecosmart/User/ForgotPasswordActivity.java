
package com.example.ecosmart.User;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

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

public class ForgotPasswordActivity extends AppCompatActivity {

    private static final String TAG = "ForgotPassword";

    // Android Emulator API URL
    private static final String RESET_URL =
            URLS.reset_pass;

    // For a real phone, replace 10.0.2.2 with your PC's IPv4 address.

    private ImageView ivBack;

    private TextInputEditText etForgotMobile;
    private TextInputEditText etNewPassword;
    private TextInputEditText etConfirmNewPassword;

    private TextInputLayout tilForgotMobile;
    private TextInputLayout tilNewPassword;
    private TextInputLayout tilConfirmNewPassword;

    private MaterialButton btnResetPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        // Light status and navigation bars
        getWindow().setStatusBarColor(Color.WHITE);
        getWindow().setNavigationBarColor(Color.WHITE);

        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR |
                        View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        );

        initializeViews();
        setClickListeners();
    }

    private void initializeViews() {

        ivBack = findViewById(R.id.ivBack);

        etForgotMobile = findViewById(R.id.etForgotMobile);
        etNewPassword = findViewById(R.id.etNewPassword);
        etConfirmNewPassword = findViewById(R.id.etConfirmNewPassword);

        tilForgotMobile = findViewById(R.id.tilForgotMobile);
        tilNewPassword = findViewById(R.id.tilNewPassword);
        tilConfirmNewPassword = findViewById(R.id.tilConfirmNewPassword);

        btnResetPassword = findViewById(R.id.btnResetPassword);
    }

    private void setClickListeners() {

        // Back button
        ivBack.setOnClickListener(v -> {
            finish();
        });

        // Reset password button
        btnResetPassword.setOnClickListener(v -> resetPassword());
    }

    private void resetPassword() {

        String mobile = getText(etForgotMobile);
        String newPassword = getText(etNewPassword);
        String confirmPassword = getText(etConfirmNewPassword);

        // Clear previous errors
        tilForgotMobile.setError(null);
        tilNewPassword.setError(null);
        tilConfirmNewPassword.setError(null);

        // Validate mobile
        if (mobile.isEmpty()) {
            tilForgotMobile.setError("Enter mobile number");
            etForgotMobile.requestFocus();
            return;
        }

        if (!mobile.matches("^[0-9]{10}$")) {
            tilForgotMobile.setError("Enter valid 10-digit mobile number");
            etForgotMobile.requestFocus();
            return;
        }

        // Validate new password
        if (newPassword.isEmpty()) {
            tilNewPassword.setError("Enter new password");
            etNewPassword.requestFocus();
            return;
        }

        if (newPassword.length() < 8) {
            tilNewPassword.setError("Password must contain at least 8 characters");
            etNewPassword.requestFocus();
            return;
        }

        // Validate confirm password
        if (confirmPassword.isEmpty()) {
            tilConfirmNewPassword.setError("Confirm your password");
            etConfirmNewPassword.requestFocus();
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            tilConfirmNewPassword.setError("Passwords do not match");
            etConfirmNewPassword.requestFocus();
            return;
        }

        // Send request to PHP API
        sendResetRequest(mobile, newPassword, confirmPassword);
    }

    private void sendResetRequest(
            String mobile,
            String newPassword,
            String confirmPassword
    ) {

        btnResetPassword.setEnabled(false);
        btnResetPassword.setText("Updating Password...");

        StringRequest request = new StringRequest(
                Request.Method.POST,
                RESET_URL,

                response -> {

                    btnResetPassword.setEnabled(true);
                    btnResetPassword.setText("Reset Password");

                    try {

                        Log.d(TAG, "API Response: " + response);

                        JSONObject jsonObject = new JSONObject(response);

                        boolean status = jsonObject.optBoolean("status", false);
                        String message = jsonObject.optString(
                                "message",
                                "Something went wrong"
                        );

                        Toast.makeText(
                                ForgotPasswordActivity.this,
                                message,
                                Toast.LENGTH_LONG
                        ).show();

                        if (status) {

                            // Redirect to Login Activity
                            Intent intent = new Intent(
                                    ForgotPasswordActivity.this,
                                    LoginActivity.class
                            );

                            intent.setFlags(
                                    Intent.FLAG_ACTIVITY_CLEAR_TOP |
                                            Intent.FLAG_ACTIVITY_NEW_TASK |
                                            Intent.FLAG_ACTIVITY_CLEAR_TASK
                            );

                            startActivity(intent);
                            finish();
                        }

                    } catch (Exception e) {

                        Log.e(TAG, "JSON Parsing Error: ", e);

                        Toast.makeText(
                                ForgotPasswordActivity.this,
                                "Invalid server response",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                },

                error -> {

                    btnResetPassword.setEnabled(true);
                    btnResetPassword.setText("Reset Password");

                    Log.e(TAG, "Volley Error: ", error);

                    String errorMessage = "Unable to connect to server";

                    if (error.networkResponse != null) {
                        errorMessage = "Server error: "
                                + error.networkResponse.statusCode;
                    }

                    Toast.makeText(
                            ForgotPasswordActivity.this,
                            errorMessage,
                            Toast.LENGTH_LONG
                    ).show();
                }
        ) {

            @Override
            protected Map<String, String> getParams() {

                Map<String, String> params = new HashMap<>();

                params.put("mobile", mobile);
                params.put("new_password", newPassword);
                params.put("confirm_password", confirmPassword);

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

    private String getText(TextInputEditText editText) {

        if (editText.getText() == null) {
            return "";
        }

        return editText.getText().toString().trim();
    }
}
