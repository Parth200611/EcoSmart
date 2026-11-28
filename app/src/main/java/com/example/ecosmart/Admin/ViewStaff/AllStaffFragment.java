
package com.example.ecosmart.Admin.ViewStaff;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.ecosmart.Comman.URLS;
import com.example.ecosmart.R;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class AllStaffFragment extends Fragment {

    private TextView tvTotalStaff, tvActiveStaff, tvBlockedStaff;
    private TextInputEditText etSearchStaff;
    private ChipGroup chipGroupStaffFilter;
    private RecyclerView rvAllStaff;
    private ProgressBar progressStaff;
    private LinearLayout layoutNoStaff;

    private StaffAdapter adapter;

    private final List<StaffModel> staffList = new ArrayList<>();

    private String currentSearch = "";
    private String currentFilter = "All";

    public AllStaffFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(
            LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState
    ) {
        return inflater.inflate(
                R.layout.fragment_all_staff,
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
        setupRecyclerView();
        setupSearch();
        setupFilters();

        loadAllStaff();
    }

    private void initializeViews(View view) {

        tvTotalStaff = view.findViewById(R.id.tvTotalStaff);
        tvActiveStaff = view.findViewById(R.id.tvActiveStaff);
        tvBlockedStaff = view.findViewById(R.id.tvBlockedStaff);

        etSearchStaff = view.findViewById(R.id.etSearchStaff);

        chipGroupStaffFilter =
                view.findViewById(R.id.chipGroupStaffFilter);

        rvAllStaff = view.findViewById(R.id.rvAllStaff);

        progressStaff = view.findViewById(R.id.progressStaff);

        layoutNoStaff = view.findViewById(R.id.layoutNoStaff);
    }

    private void setupRecyclerView() {

        rvAllStaff.setLayoutManager(
                new LinearLayoutManager(requireContext())
        );

        rvAllStaff.setNestedScrollingEnabled(false);

        adapter = new StaffAdapter(
                requireContext(),
                new ArrayList<>(),
                this::showRemoveConfirmation
        );

        rvAllStaff.setAdapter(adapter);
    }

    // ---------------- LOAD STAFF API ----------------

    private void loadAllStaff() {

        if (!isAdded()) return;

        progressStaff.setVisibility(View.VISIBLE);
        layoutNoStaff.setVisibility(View.GONE);

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                URLS.get_allStff,
                null,

                response -> {

                    if (!isAdded()) return;

                    progressStaff.setVisibility(View.GONE);

                    try {

                        boolean status = response.optBoolean(
                                "status", false
                        );

                        String message = response.optString(
                                "message", "Something went wrong"
                        );

                        if (!status) {
                            staffList.clear();
                            updateSummary();
                            applySearchAndFilter();

                            Toast.makeText(
                                    requireContext(),
                                    message,
                                    Toast.LENGTH_SHORT
                            ).show();

                            return;
                        }

                        JSONObject data =
                                response.optJSONObject("data");

                        JSONArray array = data != null
                                ? data.optJSONArray("staff_list")
                                : null;

                        staffList.clear();

                        if (array != null) {

                            for (int i = 0; i < array.length(); i++) {

                                JSONObject obj = array.optJSONObject(i);

                                if (obj == null) continue;

                                StaffModel staff = new StaffModel(

                                        obj.optString("id", ""),
                                        obj.optString("full_name", ""),
                                        obj.optString("mobile", ""),
                                        obj.optString("email", ""),
                                        obj.optString("profile_photo", ""),
                                        obj.optString("gender", ""),
                                        obj.optString("date_of_birth", ""),
                                        obj.optString("state", ""),
                                        obj.optString("city", ""),
                                        obj.optString("address", ""),
                                        obj.optString("employee_id", ""),
                                        obj.optString("joining_date", ""),
                                        obj.optString("account_status", "Active")
                                );

                                staffList.add(staff);
                            }
                        }

                        updateSummary();
                        applySearchAndFilter();

                    } catch (Exception e) {

                        Toast.makeText(
                                requireContext(),
                                "Error parsing staff data: " + e.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                },

                error -> {

                    if (!isAdded()) return;

                    progressStaff.setVisibility(View.GONE);

                    String errorMessage = error.getMessage() != null
                            ? error.getMessage()
                            : "Please check your server connection";

                    Toast.makeText(
                            requireContext(),
                            "Network error: " + errorMessage,
                            Toast.LENGTH_LONG
                    ).show();
                }
        );

        Volley.newRequestQueue(requireContext()).add(request);
    }

    // ---------------- SUMMARY COUNTS ----------------

    private void updateSummary() {

        int total = staffList.size();
        int active = 0;
        int blocked = 0;

        for (StaffModel staff : staffList) {

            if ("Blocked".equalsIgnoreCase(staff.getAccountStatus())) {
                blocked++;
            } else {
                active++;
            }
        }

        tvTotalStaff.setText(String.valueOf(total));
        tvActiveStaff.setText(String.valueOf(active));
        tvBlockedStaff.setText(String.valueOf(blocked));
    }

    // ---------------- SEARCH ----------------

    private void setupSearch() {

        etSearchStaff.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s,
                    int start,
                    int count,
                    int after
            ) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s,
                    int start,
                    int before,
                    int count
            ) {
                currentSearch = s.toString().trim();
                applySearchAndFilter();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    // ---------------- FILTERS ----------------

    private void setupFilters() {

        chipGroupStaffFilter.setOnCheckedChangeListener(
                (group, checkedId) -> {

                    if (checkedId == R.id.chipActiveStaff) {
                        currentFilter = "Active";

                    } else if (checkedId == R.id.chipBlockedStaff) {
                        currentFilter = "Blocked";

                    } else {
                        currentFilter = "All";
                    }

                    applySearchAndFilter();
                }
        );
    }

    // ---------------- APPLY SEARCH AND FILTER ----------------

    private void applySearchAndFilter() {

        List<StaffModel> filteredList = new ArrayList<>();

        for (StaffModel staff : staffList) {

            boolean matchesSearch =
                    staff.getFullName().toLowerCase().contains(
                            currentSearch.toLowerCase()
                    )
                            ||
                            staff.getMobile().toLowerCase().contains(
                                    currentSearch.toLowerCase()
                            );

            boolean matchesFilter =
                    currentFilter.equals("All")
                            ||
                            staff.getAccountStatus().equalsIgnoreCase(
                                    currentFilter
                            );

            if (matchesSearch && matchesFilter) {
                filteredList.add(staff);
            }
        }

        adapter.updateList(filteredList);

        if (filteredList.isEmpty()) {

            layoutNoStaff.setVisibility(View.VISIBLE);
            rvAllStaff.setVisibility(View.GONE);

        } else {

            layoutNoStaff.setVisibility(View.GONE);
            rvAllStaff.setVisibility(View.VISIBLE);
        }
    }

    // ---------------- REMOVE CONFIRMATION ----------------

    private void showRemoveConfirmation(StaffModel staff) {

        new AlertDialog.Builder(requireContext())
                .setTitle("Remove Staff?")
                .setMessage(
                        "Are you sure you want to permanently remove "
                                + staff.getFullName()
                                + "?\n\nThis action cannot be undone."
                )
                .setPositiveButton("Remove", (dialog, which) -> {
                    removeStaff(staff);
                })
                .setNegativeButton("Cancel", (dialog, which) ->
                        dialog.dismiss()
                )
                .show();
    }

    // ---------------- REMOVE STAFF API ----------------

    private void removeStaff(StaffModel staff) {

        if (!isAdded()) return;

        progressStaff.setVisibility(View.VISIBLE);

        StringRequest request = new StringRequest(
                Request.Method.POST,
                URLS.remove_staff,

                response -> {

                    if (!isAdded()) return;

                    progressStaff.setVisibility(View.GONE);

                    try {

                        JSONObject json = new JSONObject(response);

                        boolean status = json.optBoolean(
                                "status", false
                        );

                        String message = json.optString(
                                "message", "Something went wrong"
                        );

                        Toast.makeText(
                                requireContext(),
                                message,
                                Toast.LENGTH_SHORT
                        ).show();

                        if (status) {
                            loadAllStaff();
                        }

                    } catch (Exception e) {

                        Toast.makeText(
                                requireContext(),
                                "Invalid server response",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                },

                error -> {

                    if (!isAdded()) return;

                    progressStaff.setVisibility(View.GONE);

                    Toast.makeText(
                            requireContext(),
                            "Unable to remove staff. Check connection.",
                            Toast.LENGTH_LONG
                    ).show();
                }
        ) {
            @Override
            protected java.util.Map<String, String> getParams() {

                java.util.Map<String, String> params =
                        new java.util.HashMap<>();

                params.put("id", staff.getId());

                return params;
            }
        };

        Volley.newRequestQueue(requireContext()).add(request);
    }
}
