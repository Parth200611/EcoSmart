
package com.example.ecosmart.Service.Proffilrr;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.example.ecosmart.Comman.URLS;
import com.example.ecosmart.R;
import com.example.ecosmart.Service.ServiceLoginActivity;
import com.google.android.material.button.MaterialButton;

import de.hdodenhof.circleimageview.CircleImageView;

public class ServiceProfileFragment extends Fragment {

    private static final String PREF_NAME = "EcoSmartPrefs";

    private TextView tvProfileName, tvEmployeeId, tvAccountStatus;
    private TextView tvProfileMobile, tvProfileEmail;
    private TextView tvProfileGender, tvProfileDob;
    private TextView tvProfileJoiningDate, tvProfileCity;
    private TextView tvProfileState, tvProfileAddress;

    CircleImageView ivStaffProfile;

    private MaterialButton btnStaffLogout;

    public ServiceProfileFragment() {
        // Required empty constructor
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState) {

        return inflater.inflate(
                R.layout.fragment_service_profile,
                container,
                false
        );
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        initializeViews(view);
        loadStaffProfile();

        btnStaffLogout.setOnClickListener(v -> showLogoutDialog());
    }

    // Initialize XML views
    private void initializeViews(View view) {

        tvProfileName = view.findViewById(R.id.tvProfileName);
        tvEmployeeId = view.findViewById(R.id.tvEmployeeId);
        tvAccountStatus = view.findViewById(R.id.tvAccountStatus);
        ivStaffProfile = view.findViewById(R.id.ivStaffProfile);

        tvProfileMobile = view.findViewById(R.id.tvProfileMobile);
        tvProfileEmail = view.findViewById(R.id.tvProfileEmail);
        tvProfileGender = view.findViewById(R.id.tvProfileGender);
        tvProfileDob = view.findViewById(R.id.tvProfileDob);

        tvProfileJoiningDate = view.findViewById(R.id.tvProfileJoiningDate);
        tvProfileCity = view.findViewById(R.id.tvProfileCity);
        tvProfileState = view.findViewById(R.id.tvProfileState);
        tvProfileAddress = view.findViewById(R.id.tvProfileAddress);

        btnStaffLogout = view.findViewById(R.id.btnStaffLogout);
    }

    // Get staff details from the session saved during login
    private void loadStaffProfile() {

        SharedPreferences preferences =
                requireActivity().getSharedPreferences(
                        PREF_NAME,
                        Context.MODE_PRIVATE
                );

        // Load staff profile photo
        String profilePhoto = preferences.getString("profile_photo", "");

        loadProfileImage(profilePhoto);
        // Verify staff session
        boolean isLoggedIn =
                preferences.getBoolean("isLoggedIn", false);

        String role =
                preferences.getString("userRole", "");

        int staffId =
                preferences.getInt("staffId", 0);

        if (!isLoggedIn || !"SERVICE".equals(role) || staffId <= 0) {
            Toast.makeText(
                    requireContext(),
                    "Staff session expired. Please login again.",
                    Toast.LENGTH_SHORT
            ).show();

            logoutWithoutConfirmation();
            return;
        }

        // Identity
        tvProfileName.setText(getValue(preferences, "full_name"));
        tvEmployeeId.setText(
                "Employee ID: " + getValue(preferences, "employee_id")
        );

        // Personal details
        tvProfileMobile.setText(getValue(preferences, "mobile"));
        tvProfileEmail.setText(getValue(preferences, "email"));
        tvProfileGender.setText(getValue(preferences, "gender"));
        tvProfileDob.setText(getValue(preferences, "date_of_birth"));

        // Work details
        tvProfileJoiningDate.setText(
                getValue(preferences, "joining_date")
        );

        tvProfileCity.setText(getValue(preferences, "city"));
        tvProfileState.setText(getValue(preferences, "state"));
        tvProfileAddress.setText(getValue(preferences, "address"));

        // Account status
        tvAccountStatus.setText(
                getValue(preferences, "account_status")
        );
    }

    // Handle null or empty values
    private String getValue(
            SharedPreferences preferences,
            String key) {

        String value = preferences.getString(key, "");

        if (value == null || value.trim().isEmpty()) {
            return "Not provided";
        }

        return value;
    }

    // Logout confirmation
    private void showLogoutDialog() {

        new AlertDialog.Builder(requireContext())
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout from your staff account?")
                .setPositiveButton("Yes, Logout", (dialog, which) -> {
                    logoutStaff();
                })
                .setNegativeButton("Cancel", (dialog, which) -> {
                    dialog.dismiss();
                })
                .show();
    }

    // Clear staff session and navigate to login
    private void logoutStaff() {

        SharedPreferences preferences =
                requireActivity().getSharedPreferences(
                        PREF_NAME,
                        Context.MODE_PRIVATE
                );

        preferences.edit()
                .remove("isLoggedIn")
                .remove("userRole")
                .remove("staffId")
                .remove("full_name")
                .remove("mobile")
                .remove("email")
                .remove("profile_photo")
                .remove("gender")
                .remove("date_of_birth")
                .remove("state")
                .remove("city")
                .remove("address")
                .remove("employee_id")
                .remove("joining_date")
                .remove("account_status")
                .remove("created_at")
                .remove("updated_at")
                .apply();

        Toast.makeText(
                requireContext(),
                "Logged out successfully",
                Toast.LENGTH_SHORT
        ).show();

        navigateToLogin();
    }

    // Logout directly when session is invalid
    private void logoutWithoutConfirmation() {

        SharedPreferences preferences =
                requireActivity().getSharedPreferences(
                        PREF_NAME,
                        Context.MODE_PRIVATE
                );

        preferences.edit()
                .remove("isLoggedIn")
                .remove("userRole")
                .remove("staffId")
                .remove("full_name")
                .remove("mobile")
                .remove("email")
                .remove("profile_photo")
                .remove("gender")
                .remove("date_of_birth")
                .remove("state")
                .remove("city")
                .remove("address")
                .remove("employee_id")
                .remove("joining_date")
                .remove("account_status")
                .remove("created_at")
                .remove("updated_at")
                .apply();

        navigateToLogin();
    }


    private void loadProfileImage(String profilePhoto) {

        if (profilePhoto == null || profilePhoto.trim().isEmpty()) {

            ivStaffProfile.setImageResource(R.drawable.baseline_person_24);
            return;
        }

        String imageUrl;

        // If PHP returns a complete URL, use it directly.
        if (profilePhoto.startsWith("http://") ||
                profilePhoto.startsWith("https://")) {

            imageUrl = profilePhoto;

        } else {

            // Otherwise build URL using your API base URL.
            imageUrl = URLS.urls + profilePhoto;
        }

        Glide.with(this)
                .load(imageUrl)
                .placeholder(R.drawable.baseline_person_24)
                .error(R.drawable.baseline_person_24)
                .centerCrop()
                .into(ivStaffProfile);
    }

    private void navigateToLogin() {

        if (!isAdded()) return;

        Intent intent = new Intent(
                requireActivity(),
                ServiceLoginActivity.class
        );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        requireActivity().finish();
    }
}
