
package com.example.ecosmart.User.ProfileFargment;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;
import com.example.ecosmart.Comman.URLS;
import com.example.ecosmart.R;
import com.example.ecosmart.User.LoginActivity;
import com.google.android.material.button.MaterialButton;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

public class UserProfileFragment extends Fragment {

    private ImageView ivUserProfile;

    private TextView tvProfileName, tvProfileRole, tvAccountStatus;
    private TextView tvFullName, tvMobile, tvEmail;
    private TextView tvState, tvCity, tvAddress, tvMemberSince;

    private MaterialButton btnUpdateProfile, btnLogout;

    private SharedPreferences preferences;

    private ActivityResultLauncher<String> imagePicker;

    private int userId;

    private String currentProfilePhoto = "";

    private static final int MAX_IMAGE_SIZE = 5 * 1024 * 1024;

    public UserProfileFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Register image picker
        imagePicker = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null && isAdded() && ivUserProfile != null) {

                        // Show selected image immediately
                        Glide.with(this)
                                .load(uri)
                                .circleCrop()
                                .placeholder(R.drawable.applogo)
                                .error(R.drawable.applogo)
                                .into(ivUserProfile);

                        // Upload image to server
                        uploadProfileImage(uri);
                    }
                }
        );
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(
                R.layout.fragment_user_profile,
                container,
                false
        );

        initializeViews(view);

        preferences = requireActivity().getSharedPreferences(
                "EcoSmartPrefs",
                Context.MODE_PRIVATE
        );

        userId = preferences.getInt("userId", 0);

        if (userId <= 0) {
            Toast.makeText(
                    requireContext(),
                    "User session not found. Please login again.",
                    Toast.LENGTH_LONG
            ).show();

            logoutUser();
            return view;
        }

        // Click profile photo to select another image
        ivUserProfile.setOnClickListener(v -> {
            if (imagePicker != null) {
                imagePicker.launch("image/*");
            }
        });

        // Update Profile button
        btnUpdateProfile.setOnClickListener(v -> openUpdateProfile());

        // Logout button
        btnLogout.setOnClickListener(v -> logoutUser());

        return view;
    }

    private void initializeViews(View view) {

        ivUserProfile = view.findViewById(R.id.ivUserProfile);

        tvProfileName = view.findViewById(R.id.tvProfileName);
        tvProfileRole = view.findViewById(R.id.tvProfileRole);
        tvAccountStatus = view.findViewById(R.id.tvAccountStatus);

        tvFullName = view.findViewById(R.id.tvFullName);
        tvMobile = view.findViewById(R.id.tvMobile);
        tvEmail = view.findViewById(R.id.tvEmail);

        tvState = view.findViewById(R.id.tvState);
        tvCity = view.findViewById(R.id.tvCity);
        tvAddress = view.findViewById(R.id.tvAddress);
        tvMemberSince = view.findViewById(R.id.tvMemberSince);

        btnUpdateProfile = view.findViewById(R.id.btnUpdateProfile);
        btnLogout = view.findViewById(R.id.btnLogout);
    }

    @Override
    public void onResume() {
        super.onResume();

        // Fetch profile when opening this fragment
        // and refresh it after returning from Update Profile
        if (preferences != null && userId > 0) {
            getUserProfile();
        }
    }

    // ---------------------------------------------------------
    // GET USER PROFILE
    // ---------------------------------------------------------

    private void getUserProfile() {

        if (!isAdded()) return;

        StringRequest request = new StringRequest(
                Request.Method.POST,
                URLS.get_user_data,

                response -> {
                    if (!isAdded()) return;

                    try {
                        JSONObject jsonObject = new JSONObject(response);

                        boolean status = jsonObject.optBoolean("status", false);

                        if (status) {

                            JSONObject user = jsonObject.getJSONObject("user");

                            String fullName = user.optString("full_name", "");
                            String mobile = user.optString("mobile", "");
                            String email = user.optString("email", "");
                            String state = user.optString("state", "");
                            String city = user.optString("city", "");
                            String address = user.optString("address", "");
                            String userType = user.optString("user_type", "citizen");
                            String accountStatus = user.optString("account_status", "");
                            String createdAt = user.optString("created_at", "");
                            String profilePhoto = user.optString("profile_photo", "");

                            if ("null".equalsIgnoreCase(profilePhoto)) {
                                profilePhoto = "";
                            }

                            // Display profile information
                            tvProfileName.setText(fullName);
                            tvFullName.setText(fullName);
                            tvMobile.setText(mobile);
                            tvEmail.setText(email);
                            tvState.setText(state);
                            tvCity.setText(city);

                            tvAddress.setText(
                                    TextUtils.isEmpty(address) ||
                                            "null".equalsIgnoreCase(address)
                                            ? "Address not added"
                                            : address
                            );

                            tvProfileRole.setText("EcoSmart Citizen");
                            tvAccountStatus.setText(accountStatus);

                            tvMemberSince.setText(
                                    TextUtils.isEmpty(createdAt)
                                            ? "Not available"
                                            : createdAt
                            );

                            // Save current photo path
                            currentProfilePhoto = profilePhoto;

                            // Load profile photo from server
                            loadProfileImage(profilePhoto);

                            // Save latest profile data locally
                            preferences.edit()
                                    .putString("full_name", fullName)
                                    .putString("mobile", mobile)
                                    .putString("email", email)
                                    .putString("state", state)
                                    .putString("city", city)
                                    .putString("address", address)
                                    .putString("user_type", userType)
                                    .putString("account_status", accountStatus)
                                    .putString("created_at", createdAt)
                                    .putString("updated_at",
                                            user.optString("updated_at", ""))
                                    .putString("profile_photo", profilePhoto)
                                    .apply();

                        } else {
                            Toast.makeText(
                                    requireContext(),
                                    jsonObject.optString(
                                            "message",
                                            "Unable to load profile"
                                    ),
                                    Toast.LENGTH_SHORT
                            ).show();
                        }

                    } catch (Exception e) {
                        e.printStackTrace();

                        Toast.makeText(
                                requireContext(),
                                "Invalid server response",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                },

                error -> {
                    if (!isAdded()) return;

                    Toast.makeText(
                            requireContext(),
                            "Network error while loading profile",
                            Toast.LENGTH_LONG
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

        Volley.newRequestQueue(requireContext()).add(request);
    }

    // ---------------------------------------------------------
    // LOAD PROFILE IMAGE
    // ---------------------------------------------------------

    private void loadProfileImage(String imagePath) {

        if (!isAdded() || ivUserProfile == null) return;

        if (TextUtils.isEmpty(imagePath) ||
                "null".equalsIgnoreCase(imagePath)) {

            Glide.with(this)
                    .load(R.drawable.applogo)
                    .circleCrop()
                    .into(ivUserProfile);

            return;
        }

        String imageUrl;

        if (imagePath.startsWith("http://") ||
                imagePath.startsWith("https://")) {

            imageUrl = imagePath;

        } else {

            imageUrl = URLS.urls + imagePath;
        }

        Glide.with(this)
                .load(imageUrl)
                .circleCrop()
                .placeholder(R.drawable.applogo)
                .error(R.drawable.applogo)
                .into(ivUserProfile);
    }

    // ---------------------------------------------------------
    // UPLOAD PROFILE IMAGE
    // ---------------------------------------------------------

    private void uploadProfileImage(Uri imageUri) {

        if (!isAdded()) return;

        try {

            Context context = requireContext();

            // Get image MIME type
            String mimeType = context.getContentResolver()
                    .getType(imageUri);

            if (mimeType == null) {
                mimeType = "image/jpeg";
            }

            // Accept only supported image types
            if (!mimeType.equals("image/jpeg") &&
                    !mimeType.equals("image/png") &&
                    !mimeType.equals("image/webp")) {

                Toast.makeText(
                        context,
                        "Please select JPG, PNG or WEBP image",
                        Toast.LENGTH_LONG
                ).show();

                loadProfileImage(currentProfilePhoto);
                return;
            }

            // Read image bytes
            InputStream inputStream = context.getContentResolver()
                    .openInputStream(imageUri);

            if (inputStream == null) {
                Toast.makeText(
                        context,
                        "Unable to read selected image",
                        Toast.LENGTH_SHORT
                ).show();

                loadProfileImage(currentProfilePhoto);
                return;
            }

            ByteArrayOutputStream byteArrayOutputStream =
                    new ByteArrayOutputStream();

            byte[] buffer = new byte[4096];
            int bytesRead;
            int totalSize = 0;

            while ((bytesRead = inputStream.read(buffer)) != -1) {

                totalSize += bytesRead;

                if (totalSize > MAX_IMAGE_SIZE) {
                    inputStream.close();

                    Toast.makeText(
                            context,
                            "Image size must be less than 5 MB",
                            Toast.LENGTH_LONG
                    ).show();

                    loadProfileImage(currentProfilePhoto);
                    return;
                }

                byteArrayOutputStream.write(buffer, 0, bytesRead);
            }

            inputStream.close();

            byte[] imageBytes = byteArrayOutputStream.toByteArray();

            if (imageBytes.length == 0) {
                Toast.makeText(
                        context,
                        "Selected image is empty",
                        Toast.LENGTH_SHORT
                ).show();

                loadProfileImage(currentProfilePhoto);
                return;
            }

            // Generate filename
            String extension = "jpg";

            if (mimeType.equals("image/png")) {
                extension = "png";
            } else if (mimeType.equals("image/webp")) {
                extension = "webp";
            }

            String fileName = "user_" + userId + "." + extension;

            Toast.makeText(
                    context,
                    "Uploading profile photo...",
                    Toast.LENGTH_SHORT
            ).show();

            // Create multipart request
            VolleyMultipartRequest request =
                    new VolleyMultipartRequest(
                            Request.Method.POST,
                            URLS.add_image,
                            userId,
                            imageBytes,
                            fileName,
                            mimeType,

                            response -> {

                                if (!isAdded()) return;

                                try {
                                    JSONObject jsonObject =
                                            new JSONObject(response);

                                    boolean status =
                                            jsonObject.optBoolean("status", false);

                                    if (status) {

                                        String imagePath =
                                                jsonObject.optString("image_path", "");

                                        if (!TextUtils.isEmpty(imagePath)) {

                                            currentProfilePhoto = imagePath;

                                            // Save image path locally
                                            preferences.edit()
                                                    .putString("profile_photo", imagePath)
                                                    .apply();

                                            // Load uploaded image from server
                                            loadProfileImage(imagePath);

                                            Toast.makeText(
                                                    requireContext(),
                                                    "Profile photo updated successfully",
                                                    Toast.LENGTH_LONG
                                            ).show();

                                        } else {
                                            loadProfileImage(currentProfilePhoto);

                                            Toast.makeText(
                                                    requireContext(),
                                                    "Image uploaded but path was not returned",
                                                    Toast.LENGTH_LONG
                                            ).show();
                                        }

                                    } else {

                                        loadProfileImage(currentProfilePhoto);

                                        Toast.makeText(
                                                requireContext(),
                                                jsonObject.optString(
                                                        "message",
                                                        "Image upload failed"
                                                ),
                                                Toast.LENGTH_LONG
                                        ).show();
                                    }

                                } catch (Exception e) {
                                    e.printStackTrace();

                                    loadProfileImage(currentProfilePhoto);

                                    Toast.makeText(
                                            requireContext(),
                                            "Invalid upload response",
                                            Toast.LENGTH_SHORT
                                    ).show();
                                }
                            },

                            error -> {

                                if (!isAdded()) return;

                                loadProfileImage(currentProfilePhoto);

                                Toast.makeText(
                                        requireContext(),
                                        "Image upload failed. Check your connection and API URL.",
                                        Toast.LENGTH_LONG
                                ).show();
                            }
                    );

            // Add request to Volley queue
            Volley.newRequestQueue(context).add(request);

        } catch (Exception e) {

            e.printStackTrace();

            if (isAdded()) {
                loadProfileImage(currentProfilePhoto);

                Toast.makeText(
                        requireContext(),
                        "Unable to process selected image",
                        Toast.LENGTH_LONG
                ).show();
            }
        }
    }

    // ---------------------------------------------------------
    // OPEN UPDATE PROFILE ACTIVITY
    // ---------------------------------------------------------

    private void openUpdateProfile() {

        Intent intent = new Intent(
                requireActivity(),
                UpdateUserProfileActivity.class
        );

        intent.putExtra("userId", userId);

        startActivity(intent);
    }

    // ---------------------------------------------------------
    // LOGOUT USER
    // ---------------------------------------------------------

    private void logoutUser() {

        if (preferences != null) {
            preferences.edit().clear().apply();
        }

        Intent intent = new Intent(
                requireActivity(),
                LoginActivity.class
        );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);

        requireActivity().finish();
    }
}
