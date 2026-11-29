
package com.example.ecosmart.Admin.AdminUser;

import static android.content.Context.MODE_PRIVATE;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.ecosmart.Admin.AddStaff.AdminUserAdapter;

import com.example.ecosmart.Admin.AddStaff.AdminUserModel;
import com.example.ecosmart.Admin.AdminDashboardActivity;
import com.example.ecosmart.Comman.URLS;
import com.example.ecosmart.R;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class AdminUsersFragment extends Fragment {

    private RecyclerView rvUsers;
    private TextView tvTotalUsers, tvNoUsers;
    private ProgressBar progressUsers;

    private ArrayList<AdminUserModel> userList;
    private AdminUserAdapter adapter;
    private ImageView ivLogout;

    public AdminUsersFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {

        return inflater.inflate(
                R.layout.fragment_admin_users,
                container,
                false
        );
    }

    @Override
    public void onViewCreated(@NonNull View view,
                              @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        rvUsers = view.findViewById(R.id.rvUsers);
        tvTotalUsers = view.findViewById(R.id.tvTotalUsers);
        tvNoUsers = view.findViewById(R.id.tvNoUsers);
        progressUsers = view.findViewById(R.id.progressUsers);
        ivLogout = view.findViewById(R.id.ivLogout);

        ivLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                logoutAdmin();
            }
        });

        userList = new ArrayList<>();

        rvUsers.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvUsers.setHasFixedSize(true);

        adapter = new AdminUserAdapter(userList, this::confirmRemoveUser);
        rvUsers.setAdapter(adapter);

        loadAllUsers();
    }

    private void logoutAdmin() {

        new androidx.appcompat.app.AlertDialog.Builder(getContext())
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout from Admin Panel?")
                .setIcon(android.R.drawable.ic_lock_power_off)
                .setPositiveButton("Logout", (dialog, which) -> {

                    // Clear admin session
                    SharedPreferences preferences =
                            requireContext().getSharedPreferences("EcoSmartPrefs", MODE_PRIVATE);

                    preferences.edit().clear().apply();

                    // Navigate to LoginActivity
                    Intent intent = new Intent(
                            getContext(),
                            com.example.ecosmart.User.LoginActivity.class
                    );

                    intent.setFlags(
                            Intent.FLAG_ACTIVITY_NEW_TASK |
                                    Intent.FLAG_ACTIVITY_CLEAR_TASK
                    );

                    startActivity(intent);


                    Toast.makeText(
                            getContext(),
                            "Admin logged out successfully",
                            Toast.LENGTH_SHORT
                    ).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void loadAllUsers() {

        progressUsers.setVisibility(View.VISIBLE);
        rvUsers.setVisibility(View.GONE);
        tvNoUsers.setVisibility(View.GONE);

        StringRequest request = new StringRequest(
                Request.Method.POST,
                URLS.getAllUser,

                response -> {
                    if (!isAdded()) return;

                    progressUsers.setVisibility(View.GONE);

                    try {
                        JSONObject jsonObject = new JSONObject(response);

                        boolean status = jsonObject.getBoolean("status");

                        if (status) {

                            JSONObject data = jsonObject.getJSONObject("data");

                            int total = data.optInt("total_users", 0);
                            tvTotalUsers.setText(String.valueOf(total));

                            JSONArray usersArray = data.optJSONArray("users");

                            userList.clear();

                            if (usersArray != null) {

                                for (int i = 0; i < usersArray.length(); i++) {

                                    JSONObject obj = usersArray.getJSONObject(i);

                                    AdminUserModel user = new AdminUserModel(
                                            obj.optInt("id"),
                                            obj.optString("full_name"),
                                            obj.optString("mobile"),
                                            obj.optString("email"),
                                            obj.optString("profile_photo"),
                                            obj.optString("state"),
                                            obj.optString("city"),
                                            obj.optString("address"),
                                            obj.optString("user_type"),
                                            obj.optString("account_status"),
                                            obj.optString("created_at")
                                    );

                                    userList.add(user);
                                }
                            }

                            adapter.notifyDataSetChanged();

                            if (userList.isEmpty()) {
                                rvUsers.setVisibility(View.GONE);
                                tvNoUsers.setVisibility(View.VISIBLE);
                                tvNoUsers.setText("No registered users found.");
                            } else {
                                rvUsers.setVisibility(View.VISIBLE);
                                tvNoUsers.setVisibility(View.GONE);
                            }

                        } else {
                            tvTotalUsers.setText("0");
                            userList.clear();
                            adapter.notifyDataSetChanged();

                            rvUsers.setVisibility(View.GONE);
                            tvNoUsers.setVisibility(View.VISIBLE);
                            tvNoUsers.setText(jsonObject.optString(
                                    "message", "Unable to fetch users"
                            ));
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                        showError("Invalid server response");
                    }
                },

                error -> {
                    if (!isAdded()) return;

                    progressUsers.setVisibility(View.GONE);
                    showError("Network error. Please check your connection.");
                }
        );

        Volley.newRequestQueue(requireContext()).add(request);
    }

    private void confirmRemoveUser(AdminUserModel user) {

        new AlertDialog.Builder(requireContext())
                .setTitle("Remove User")
                .setMessage(
                        "Are you sure you want to remove " +
                                user.getFullName() +
                                "?\n\nThis will block the user's account."
                )
                .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                .setPositiveButton("Remove", (dialog, which) -> {
                    blockUser(user);
                })
                .show();
    }

    private void blockUser(AdminUserModel user) {

        progressUsers.setVisibility(View.VISIBLE);

        StringRequest request = new StringRequest(
                Request.Method.POST,
                URLS.block_user,

                response -> {
                    if (!isAdded()) return;

                    progressUsers.setVisibility(View.GONE);

                    try {
                        JSONObject jsonObject = new JSONObject(response);

                        boolean status = jsonObject.getBoolean("status");
                        String message = jsonObject.optString("message");

                        Toast.makeText(
                                requireContext(),
                                message,
                                Toast.LENGTH_SHORT
                        ).show();

                        if (status) {
                            // Remove the blocked account from the current list.
                            adapter.removeUser(user);

                            tvTotalUsers.setText(
                                    String.valueOf(userList.size())
                            );

                            if (userList.isEmpty()) {
                                rvUsers.setVisibility(View.GONE);
                                tvNoUsers.setVisibility(View.VISIBLE);
                                tvNoUsers.setText("No active users found.");
                            }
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

                    progressUsers.setVisibility(View.GONE);

                    Toast.makeText(
                            requireContext(),
                            "Unable to remove user. Check your connection.",
                            Toast.LENGTH_SHORT
                    ).show();
                }
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("user_id", String.valueOf(user.getId()));
                return params;
            }
        };

        Volley.newRequestQueue(requireContext()).add(request);
    }

    private void showError(String message) {
        if (!isAdded()) return;

        progressUsers.setVisibility(View.GONE);
        rvUsers.setVisibility(View.GONE);
        tvNoUsers.setVisibility(View.VISIBLE);
        tvNoUsers.setText(message);

        Toast.makeText(
                requireContext(),
                message,
                Toast.LENGTH_SHORT
        ).show();
    }
}
