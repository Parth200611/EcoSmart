package com.example.ecosmart;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.example.ecosmart.User.LoginActivity;
import com.example.ecosmart.User.UserDashboardActivity;
import com.example.ecosmart.Admin.AdminDashboardActivity;
import com.example.ecosmart.Service.ServiceLoginActivity;

public class MainActivity extends AppCompatActivity {

    private static final String PREF_NAME = "EcoSmartPrefs";
    private static final int SPLASH_DELAY = 3000;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        AppCompatDelegate.setDefaultNightMode(
                AppCompatDelegate.MODE_NIGHT_NO
        );

        setContentView(R.layout.activity_main);

        // White status and navigation bars
        getWindow().setStatusBarColor(Color.WHITE);
        getWindow().setNavigationBarColor(Color.WHITE);

        // Dark icons
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR |
                        View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        );

        // Check login session after splash screen
        new Handler().postDelayed(() -> {
            checkLoginSession();
        }, SPLASH_DELAY);
    }

    private void checkLoginSession() {

        SharedPreferences preferences =
                getSharedPreferences(PREF_NAME, MODE_PRIVATE);

        boolean isLoggedIn =
                preferences.getBoolean("isLoggedIn", false);

        String userRole =
                preferences.getString("userRole", "");

        if (!isLoggedIn) {
            openLoginPage();
            return;
        }

        switch (userRole) {

            case "USER":
                openUserDashboard();
                break;

            case "ADMIN":
                openAdminDashboard();
                break;

            case "SERVICE":
                openServiceLoginPage();
                break;

            default:
                // Invalid or missing role: clear session
                preferences.edit().clear().apply();
                openLoginPage();
                break;
        }
    }

    private void openLoginPage() {
        navigateTo(LoginActivity.class);
    }

    private void openUserDashboard() {
        navigateTo(UserDashboardActivity.class);
    }

    private void openAdminDashboard() {
        navigateTo(AdminDashboardActivity.class);
    }

    private void openServiceLoginPage() {
        navigateTo(ServiceLoginActivity.class);
    }

    private void navigateTo(Class<?> destination) {

        Intent intent = new Intent(MainActivity.this, destination);

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }
}
