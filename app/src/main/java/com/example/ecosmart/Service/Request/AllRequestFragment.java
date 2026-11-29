
package com.example.ecosmart.Service.Request;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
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

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class AllRequestFragment extends Fragment {

    private TextView tvTotalRequests;
    private TextView tvPendingRequests;
    private TextView tvCompletedRequests;
    private TextView tvRequestCity;

    private RecyclerView rvAllRequests;
    private ProgressBar progressRequests;
    private View layoutNoRequests;

    private ArrayList<ServiceRequestModel> requestList;
    private ServiceRequestAdapter adapter;

    private RequestQueue requestQueue;

    private SharedPreferences preferences;

    private int staffId;
    private String staffCity;

    public AllRequestFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(
            LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState
    ) {
        return inflater.inflate(
                R.layout.fragment_all_request,
                container,
                false
        );
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState
    ) {
        super.onViewCreated(view, savedInstanceState);

        initializeViews(view);

        preferences = requireContext().getSharedPreferences(
                "EcoSmartPrefs",
                android.content.Context.MODE_PRIVATE
        );

        staffId = preferences.getInt("staffId", 0);
        staffCity = preferences.getString("city", "");

        requestQueue = Volley.newRequestQueue(requireContext());

        requestList = new ArrayList<>();

        adapter = new ServiceRequestAdapter(
                requestList,
                this::showCollectedConfirmation
        );

        rvAllRequests.setLayoutManager(
                new LinearLayoutManager(requireContext())
        );

        rvAllRequests.setAdapter(adapter);
        rvAllRequests.setNestedScrollingEnabled(false);

        tvRequestCity.setText(
                staffCity == null || staffCity.trim().isEmpty()
                        ? "City not available"
                        : "Requests in " + staffCity
        );

        if (staffId <= 0 || staffCity == null || staffCity.trim().isEmpty()) {
            Toast.makeText(
                    requireContext(),
                    "Staff session or city not found. Please login again.",
                    Toast.LENGTH_LONG
            ).show();

            showEmptyState();
            return;
        }

        loadCityRequests();
    }

    private void initializeViews(View view) {

        tvTotalRequests = view.findViewById(R.id.tvTotalRequests);
        tvPendingRequests = view.findViewById(R.id.tvPendingRequests);
        tvCompletedRequests = view.findViewById(R.id.tvCompletedRequests);
        tvRequestCity = view.findViewById(R.id.tvRequestCity);

        rvAllRequests = view.findViewById(R.id.rvAllRequests);
        progressRequests = view.findViewById(R.id.progressRequests);
        layoutNoRequests = view.findViewById(R.id.layoutNoRequests);
    }

    // --------------------------------------------------
    // FETCH CITY REQUESTS
    // --------------------------------------------------

    private void loadCityRequests() {

        if (!isAdded()) return;

        progressRequests.setVisibility(View.VISIBLE);
        layoutNoRequests.setVisibility(View.GONE);

        StringRequest request = new StringRequest(
                Request.Method.POST,
                URLS.get_service,

                response -> {

                    if (!isAdded()) return;

                    progressRequests.setVisibility(View.GONE);

                    try {
                        JSONObject jsonObject = new JSONObject(response);

                        boolean status = jsonObject.optBoolean(
                                "status", false
                        );

                        String message = jsonObject.optString(
                                "message", "Unable to fetch requests"
                        );

                        if (!status) {
                            requestList.clear();
                            adapter.notifyDataSetChanged();
                            updateCounts(0, 0, 0);
                            showEmptyState();

                            Toast.makeText(
                                    requireContext(),
                                    message,
                                    Toast.LENGTH_SHORT
                            ).show();

                            return;
                        }

                        JSONObject data = jsonObject.getJSONObject("data");

                        JSONArray requests = data.optJSONArray("requests");

                        requestList.clear();

                        int pendingCount = 0;
                        int collectedCount = 0;

                        if (requests != null) {

                            for (int i = 0; i < requests.length(); i++) {

                                JSONObject obj = requests.getJSONObject(i);

                                ServiceRequestModel model =
                                        new ServiceRequestModel(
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
                                                obj.optString("status")
                                        );

                                requestList.add(model);

                                if ("Pending".equalsIgnoreCase(model.getStatus())) {
                                    pendingCount++;
                                } else if ("Collected".equalsIgnoreCase(model.getStatus())) {
                                    collectedCount++;
                                }
                            }
                        }

                        adapter.notifyDataSetChanged();

                        updateCounts(
                                requestList.size(),
                                pendingCount,
                                collectedCount
                        );

                        if (requestList.isEmpty()) {
                            showEmptyState();
                        } else {
                            layoutNoRequests.setVisibility(View.GONE);
                            rvAllRequests.setVisibility(View.VISIBLE);
                        }

                    } catch (Exception e) {

                        e.printStackTrace();

                        Toast.makeText(
                                requireContext(),
                                "Invalid server response",
                                Toast.LENGTH_SHORT
                        ).show();

                        showEmptyState();
                    }
                },

                error -> {

                    if (!isAdded()) return;

                    progressRequests.setVisibility(View.GONE);

                    Toast.makeText(
                            requireContext(),
                            "Network error: " + error.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();

                    showEmptyState();
                }
        ) {
            @Override
            protected Map<String, String> getParams() {

                Map<String, String> params = new HashMap<>();

                params.put("staff_id", String.valueOf(staffId));
                params.put("city", staffCity);

                return params;
            }
        };

        requestQueue.add(request);
    }

    // --------------------------------------------------
    // SHOW COLLECTION CONFIRMATION
    // --------------------------------------------------

    private void showCollectedConfirmation(ServiceRequestModel request) {

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Collect Garbage")
                .setMessage(
                        "Are you sure you want to mark Request #"
                                + request.getId()
                                + " as Collected?"
                )
                .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                .setPositiveButton("Yes, Collect", (dialog, which) -> {

                    updateRequestStatus(request);

                })
                .show();
    }

    // --------------------------------------------------
    // UPDATE STATUS API
    // --------------------------------------------------

    private void updateRequestStatus(ServiceRequestModel request) {

        if (!isAdded()) return;

        StringRequest updateRequest = new StringRequest(
                Request.Method.POST,
                URLS.update_status,

                response -> {

                    if (!isAdded()) return;

                    try {

                        JSONObject jsonObject = new JSONObject(response);

                        boolean success = jsonObject.optBoolean(
                                "status", false
                        );

                        String message = jsonObject.optString(
                                "message", "Unable to update status"
                        );

                        Toast.makeText(
                                requireContext(),
                                message,
                                Toast.LENGTH_SHORT
                        ).show();

                        if (success) {
                            loadCityRequests();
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
                            "Network error while updating status",
                            Toast.LENGTH_SHORT
                    ).show();
                }
        ) {
            @Override
            protected Map<String, String> getParams() {

                Map<String, String> params = new HashMap<>();

                params.put(
                        "request_id",
                        String.valueOf(request.getId())
                );

                params.put(
                        "staff_id",
                        String.valueOf(staffId)
                );

                return params;
            }
        };

        requestQueue.add(updateRequest);
    }

    // --------------------------------------------------
    // UPDATE COUNTS
    // --------------------------------------------------

    private void updateCounts(
            int total,
            int pending,
            int collected
    ) {
        tvTotalRequests.setText(String.valueOf(total));
        tvPendingRequests.setText(String.valueOf(pending));
        tvCompletedRequests.setText(String.valueOf(collected));
    }

    // --------------------------------------------------
    // EMPTY STATE
    // --------------------------------------------------

    private void showEmptyState() {

        if (rvAllRequests != null) {
            rvAllRequests.setVisibility(View.GONE);
        }

        if (layoutNoRequests != null) {
            layoutNoRequests.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void onResume() {
        super.onResume();

        if (requestList != null && staffId > 0) {
            loadCityRequests();
        }
    }
}
