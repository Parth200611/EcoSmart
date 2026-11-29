
package com.example.ecosmart.Service;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;

import com.example.ecosmart.R;

import com.example.ecosmart.Service.History.History;
import com.example.ecosmart.Service.Proffilrr.ServiceProfileFragment;
import com.example.ecosmart.Service.Request.AllRequestFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class ServiceDashboardActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_service_dashboard);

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

        bottomNavigation = findViewById(R.id.bottomNavigation);

        bottomNavigation.setOnItemSelectedListener(item -> {

            int itemId = item.getItemId();

            if (itemId == R.id.menu_rquest) {
                loadFragment(new AllRequestFragment());
                return true;

            } else if (itemId == R.id.menu_history) {
                loadFragment(new History());
                return true;

            } else if (itemId == R.id.menu_profile) {
                loadFragment(new ServiceProfileFragment());
                return true;
            }

            return false;
        });

        // Open All Request fragment when dashboard starts
        if (savedInstanceState == null) {
            bottomNavigation.setSelectedItemId(R.id.menu_rquest);
        }
    }

    private void loadFragment(Fragment fragment) {

        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.userFragmentContainer, fragment)
                .commit();
    }
}
