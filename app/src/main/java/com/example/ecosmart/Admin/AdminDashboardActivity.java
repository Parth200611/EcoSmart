
package com.example.ecosmart.Admin;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;

import com.example.ecosmart.Admin.AddStaff.AddStaffFragment;
import com.example.ecosmart.Admin.AdminUser.AdminUsersFragment;
import com.example.ecosmart.Admin.ViewStaff.AllStaffFragment;
import com.example.ecosmart.R;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class AdminDashboardActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        AppCompatDelegate.setDefaultNightMode(
                AppCompatDelegate.MODE_NIGHT_NO
        );


        // White status and navigation bars
        getWindow().setStatusBarColor(Color.WHITE);
        getWindow().setNavigationBarColor(Color.WHITE);

        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR |
                        View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        );


        // Initialize Bottom Navigation
        bottomNavigation = findViewById(R.id.bottomNavigation);

        // Open default fragment only when Activity is first created
        if (savedInstanceState == null) {

            bottomNavigation.setSelectedItemId(R.id.menu_users);

            loadFragment(new AdminUsersFragment());
        }

        // Bottom Navigation Click Listener
        bottomNavigation.setOnItemSelectedListener(item -> {

            Fragment selectedFragment = null;

            int itemId = item.getItemId();

            if (itemId == R.id.menu_users) {

                selectedFragment = new AdminUsersFragment();

            } else if (itemId == R.id.menu_add_staff) {

                selectedFragment = new AddStaffFragment();

            } else if (itemId == R.id.menu_all_staff) {

                selectedFragment = new AllStaffFragment();
            }

            if (selectedFragment != null) {
                loadFragment(selectedFragment);
                return true;
            }

            return false;
        });
    }

    // Load Fragment
    private void loadFragment(Fragment fragment) {

        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.userFragmentContainer, fragment)
                .commit();
    }
}
