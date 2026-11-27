
package com.example.ecosmart.User;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.ecosmart.R;
import com.example.ecosmart.User.AiFargment.UserAiFragment;
import com.example.ecosmart.User.HomeFargment.UserHomeFragment;
import com.example.ecosmart.User.ProfileFargment.UserProfileFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;



public class UserDashboardActivity extends AppCompatActivity {

    BottomNavigationView bottomNavigation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_dashboard);

        bottomNavigation = findViewById(R.id.bottomNavigation);

        // Open Home fragment by default
        if (savedInstanceState == null) {
            loadFragment(new UserHomeFragment());
            bottomNavigation.setSelectedItemId(R.id.nav_home);
        }

        // Bottom navigation click listener
        bottomNavigation.setOnItemSelectedListener(item -> {

            Fragment selectedFragment = null;

            int itemId = item.getItemId();

            if (itemId == R.id.nav_home) {

                selectedFragment = new UserHomeFragment();

            } else if (itemId == R.id.nav_ai) {

                selectedFragment = new UserAiFragment();

            } else if (itemId == R.id.nav_profile) {

                selectedFragment = new UserProfileFragment();

            }

            if (selectedFragment != null) {
                loadFragment(selectedFragment);
                return true;
            }

            return false;
        });
    }

    private void loadFragment(Fragment fragment) {

        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.userFragmentContainer, fragment)
                .commit();
    }
}
