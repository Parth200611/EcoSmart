
package com.example.ecosmart.Service.History;

import android.content.Context;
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

public class History extends Fragment {

    private TextView tvTotalCompleted;


    private RecyclerView rvCompletedRequests;

    private ProgressBar progressHistory;
    private View layoutHistoryEmpty;

    private ArrayList<CompletedRequestModel> requestList;
    private CompletedRequestAdapter adapter;

    private RequestQueue requestQueue;

    private SharedPreferences preferences;

    private int staffId;
    private String staffCity;

    private static final String REQUEST_TAG = "completed_history";

    public History() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(
            LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState
    ) {

        return inflater.inflate(
                R.layout.fragment_history,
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
                Context.MODE_PRIVATE
        );

        staffId = preferences.getInt("staffId", 0);
        staffCity = preferences.getString("city", "");

        requestQueue = Volley.newRequestQueue(requireContext());

        requestList = new ArrayList<>();

        adapter = new CompletedRequestAdapter(requestList);

        rvCompletedRequests.setLayoutManager(
                new LinearLayoutManager(requireContext())
        );

        rvCompletedRequests.setAdapter(adapter);

        rvCompletedRequests.setNestedScrollingEnabled(false);



        if (staffId <= 0 || staffCity == null || staffCity.trim().isEmpty()) {

            Toast.makeText(
                    requireContext(),
                    "Staff session or city not found. Please login again.",
                    Toast.LENGTH_LONG
            ).show();

            showEmptyState();
        }
    }

    private void initializeViews(View view) {

        tvTotalCompleted = view.findViewById(
                R.id.tvTotalCompleted
        );



        rvCompletedRequests = view.findViewById(
                R.id.rvCompletedRequests
        );

        progressHistory = view.findViewById(
                R.id.progressHistory
        );

        layoutHistoryEmpty = view.findViewById(
                R.id.layoutHistoryEmpty
        );
    }

    // Fetch whenever History becomes visible
    @Override
    public void onResume() {
        super.onResume();

        if (requestList != null && staffId > 0) {
            loadCompletedRequests();
        }
    }

    // -----------------------------------------
    // FETCH COMPLETED REQUESTS
    // -----------------------------------------

    private void loadCompletedRequests() {

        if (!isAdded()) return;

        progressHistory.setVisibility(View.VISIBLE);
        layoutHistoryEmpty.setVisibility(View.GONE);

        StringRequest request = new StringRequest(
                Request.Method.POST,
                URLS.get_coom,

                response -> {

                    if (!isAdded()) return;

                    progressHistory.setVisibility(View.GONE);

                    try {

                        JSONObject jsonObject = new JSONObject(response);

                        boolean success = jsonObject.optBoolean(
                                "status", false
                        );

                        String message = jsonObject.optString(
                                "message",
                                "Unable to fetch completed requests"
                        );

                        if (!success) {

                            requestList.clear();
                            adapter.notifyDataSetChanged();

                            tvTotalCompleted.setText("0");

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

                        int totalCompleted = data.optInt(
                                "total_completed", 0
                        );

                        String city = data.optString(
                                "staff_city", staffCity
                        );



                        requestList.clear();

                        if (requests != null) {

                            for (int i = 0; i < requests.length(); i++) {

                                JSONObject obj = requests.getJSONObject(i);

                                CompletedRequestModel model =
                                        new CompletedRequestModel(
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
                            }
                        }

                        tvTotalCompleted.setText(
                                String.valueOf(totalCompleted)
                        );

                        adapter.notifyDataSetChanged();

                        if (requestList.isEmpty()) {
                            showEmptyState();
                        } else {
                            layoutHistoryEmpty.setVisibility(View.GONE);
                            rvCompletedRequests.setVisibility(View.VISIBLE);
                        }

                    } catch (Exception e) {

                        e.printStackTrace();

                        Toast.makeText(
                                requireContext(),
                                "Error parsing completed requests",
                                Toast.LENGTH_SHORT
                        ).show();

                        showEmptyState();
                    }
                },

                error -> {

                    if (!isAdded()) return;

                    progressHistory.setVisibility(View.GONE);

                    Toast.makeText(
                            requireContext(),
                            "Network error while loading history",
                            Toast.LENGTH_SHORT
                    ).show();

                    showEmptyState();
                }
        ) {

            @Override
            protected Map<String, String> getParams() {

                Map<String, String> params = new HashMap<>();

                params.put(
                        "staff_id",
                        String.valueOf(staffId)
                );

                return params;
            }
        };

        request.setTag(REQUEST_TAG);
        requestQueue.add(request);
    }

    // -----------------------------------------
    // EMPTY STATE
    // -----------------------------------------

    private void showEmptyState() {

        rvCompletedRequests.setVisibility(View.GONE);
        layoutHistoryEmpty.setVisibility(View.VISIBLE);
    }

    @Override
    public void onDestroyView() {

        if (requestQueue != null) {
            requestQueue.cancelAll(REQUEST_TAG);
        }

        super.onDestroyView();
    }
}
