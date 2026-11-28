
package com.example.ecosmart.User.HomeFargment;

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
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import com.example.ecosmart.Comman.URLS;
import com.example.ecosmart.R;

import com.google.android.material.button.MaterialButton;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class UserHomeFragment extends Fragment {

    private MaterialButton btnAddPickup;

    private TextView tvNoRequests;

    private RecyclerView rvActiveRequests;

    private SharedPreferences preferences;

    private int userId = -1;

    private ArrayList<GarbageRequestModel> requestList;

    private GarbageRequestAdapter adapter;

    private RequestQueue requestQueue;

    public UserHomeFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {

        View view = inflater.inflate(
                R.layout.fragment_user_home,
                container,
                false
        );

        // SharedPreferences
        preferences = requireActivity().getSharedPreferences(
                "EcoSmartPrefs",
                Context.MODE_PRIVATE
        );

        // Get logged-in user ID
        userId = getLoggedInUserId();

        // Initialize views
        btnAddPickup = view.findViewById(R.id.btnAddPickup);

        tvNoRequests = view.findViewById(R.id.tvNoRequests);

        rvActiveRequests = view.findViewById(R.id.rvActiveRequests);

        // Initialize RecyclerView
        requestList = new ArrayList<>();

        adapter = new GarbageRequestAdapter(requestList);

        rvActiveRequests.setLayoutManager(
                new LinearLayoutManager(requireContext())
        );

        rvActiveRequests.setAdapter(adapter);

        rvActiveRequests.setNestedScrollingEnabled(false);

        // Volley request queue
        requestQueue = Volley.newRequestQueue(requireContext());

        // Add pickup button
        btnAddPickup.setOnClickListener(v -> openAddGarbageActivity());

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();

        // Refresh requests whenever user returns to Home Fragment
        if (isAdded() && getView() != null) {
            loadGarbageRequests();
        }
    }

    // --------------------------------------------------
    // GET USER ID FROM SHAREDPREFERENCES
    // --------------------------------------------------

    private int getLoggedInUserId() {

        try {
            return preferences.getInt("userId", -1);

        } catch (ClassCastException e) {

            String id = preferences.getString("userId", "-1");

            try {
                return Integer.parseInt(id);
            } catch (Exception ex) {
                return -1;
            }
        }
    }

    // --------------------------------------------------
    // OPEN ADD GARBAGE ACTIVITY
    // --------------------------------------------------

    private void openAddGarbageActivity() {

        boolean isLoggedIn = preferences.getBoolean(
                "isLoggedIn",
                false
        );

        if (!isLoggedIn || userId == -1) {

            Toast.makeText(
                    requireContext(),
                    "Please login again to continue",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        Intent intent = new Intent(
                requireActivity(),
                AddGarbageActivity.class
        );

        intent.putExtra("userId", userId);

        startActivity(intent);
    }

    // --------------------------------------------------
    // FETCH GARBAGE REQUESTS FROM PHP API
    // --------------------------------------------------

    private void loadGarbageRequests() {

        if (userId <= 0) {

            showNoRequests("Please login to view your pickup requests.");

            return;
        }

        tvNoRequests.setVisibility(View.VISIBLE);
        tvNoRequests.setText("Loading your pickup requests...");

        rvActiveRequests.setVisibility(View.GONE);

        StringRequest request = new StringRequest(
                Request.Method.POST,
                URLS.get_userid,

                response -> {

                    try {

                        JSONObject jsonObject = new JSONObject(response);

                        boolean status = jsonObject.optBoolean(
                                "status",
                                false
                        );

                        if (!status) {

                            String message = jsonObject.optString(
                                    "message",
                                    "Unable to fetch requests"
                            );

                            showNoRequests(message);

                            return;
                        }

                        JSONObject dataObject = jsonObject.optJSONObject("data");

                        if (dataObject == null) {

                            showNoRequests("No pickup requests found.");

                            return;
                        }

                        JSONArray requestsArray = dataObject.optJSONArray("requests");

                        requestList.clear();

                        if (requestsArray != null) {

                            for (int i = 0; i < requestsArray.length(); i++) {

                                JSONObject obj = requestsArray.getJSONObject(i);

                                GarbageRequestModel model =
                                        new GarbageRequestModel(

                                                obj.optInt("id"),
                                                obj.optInt("user_id"),

                                                obj.optString("waste_categories"),
                                                obj.optString("quantity"),
                                                obj.optString("quantity_unit"),

                                                obj.optString("pickup_date"),
                                                obj.optString("pickup_time"),

                                                obj.optString("address"),
                                                obj.optString("city"),
                                                obj.optString("pincode"),
                                                obj.optString("landmark"),

                                                obj.optString("latitude"),
                                                obj.optString("longitude"),

                                                obj.optString("instructions"),
                                                obj.optString("garbage_photo"),

                                                obj.optString("status"),

                                                obj.optString("created_at"),
                                                obj.optString("updated_at")
                                        );

                                requestList.add(model);
                            }
                        }

                        adapter.notifyDataSetChanged();

                        // Show RecyclerView if requests exist
                        if (requestList.size() > 0) {

                            rvActiveRequests.setVisibility(View.VISIBLE);

                            tvNoRequests.setVisibility(View.GONE);

                        } else {

                            showNoRequests(
                                    "No active pickup requests yet.\nAdd a request to get started!"
                            );
                        }

                    } catch (Exception e) {

                        e.printStackTrace();

                        showNoRequests("Unable to process server response.");
                    }
                },

                error -> {

                    String errorMessage = "Unable to load pickup requests.";

                    if (error.networkResponse != null) {
                        errorMessage += " Server error: "
                                + error.networkResponse.statusCode;
                    }

                    showNoRequests(errorMessage);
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

    // --------------------------------------------------
    // SHOW EMPTY / ERROR TEXT
    // --------------------------------------------------

    private void showNoRequests(String message) {

        if (!isAdded() || getView() == null) {
            return;
        }

        rvActiveRequests.setVisibility(View.GONE);

        tvNoRequests.setVisibility(View.VISIBLE);

        tvNoRequests.setText(message);

        requestList.clear();

        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }
}
