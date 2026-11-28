
package com.example.ecosmart.User.HomeFargment;

import android.Manifest;
import android.app.DatePickerDialog;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.IntentSenderRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.app.ActivityCompat;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.ecosmart.Comman.URLS;
import com.example.ecosmart.R;

import com.google.android.gms.common.api.ResolvableApiException;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.LocationSettingsRequest;
import com.google.android.gms.location.Priority;
import com.google.android.gms.location.SettingsClient;
import com.google.android.gms.tasks.CancellationTokenSource;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class AddGarbageActivity extends AppCompatActivity {

    private static final String TAG = "AddGarbageActivity";
    private static final int LOCATION_PERMISSION_REQUEST = 100;

    // Your existing API URL constant
    private static final String API_URL = URLS.add_gar;

    private int userId = -1;

    // GPS
    private FusedLocationProviderClient fusedLocationClient;

    private ActivityResultLauncher<IntentSenderRequest>
            locationSettingsLauncher;

    // Views
    private ChipGroup chipGroupWaste;

    private TextInputEditText etQuantity;
    private MaterialAutoCompleteTextView actvQuantityUnit;

    private TextInputEditText etPickupDate;
    private MaterialAutoCompleteTextView actvPickupTime;

    private TextInputEditText etAddress;
    private TextInputEditText etCity;
    private TextInputEditText etPincode;
    private TextInputEditText etLandmark;

    private TextInputEditText etLatitude;
    private TextInputEditText etLongitude;

    private TextInputEditText etInstructions;

    private View btnGetLocation;
    private TextView tvLocationStatus;

    private MaterialButton btnSubmitRequest;

    private RequestQueue requestQueue;

    // ---------------------------------------------------------
    // ON CREATE
    // ---------------------------------------------------------

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_garbage);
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


        initializeViews();

        fusedLocationClient =
                LocationServices.getFusedLocationProviderClient(this);

        requestQueue = Volley.newRequestQueue(getApplicationContext());

        loadUserId();

        setupDropdowns();
        setupDatePicker();

        // Register GPS settings result launcher
        locationSettingsLauncher = registerForActivityResult(
                new ActivityResultContracts.StartIntentSenderForResult(),
                result -> {

                    if (result.getResultCode() == RESULT_OK) {

                        // User enabled GPS. Get location now.
                        checkLocationPermission();

                    } else {

                        setLocationStatus("GPS is disabled");

                        Toast.makeText(
                                this,
                                "Please enable GPS to get your current location.",
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );

        setupClickListeners();
    }

    // ---------------------------------------------------------
    // INITIALIZE VIEWS
    // ---------------------------------------------------------

    private void initializeViews() {

        ImageView btnBack = findViewById(R.id.btnBack);

        chipGroupWaste = findViewById(R.id.chipGroupWaste);

        etQuantity = findViewById(R.id.etQuantity);
        actvQuantityUnit = findViewById(R.id.actvQuantityUnit);

        etPickupDate = findViewById(R.id.etPickupDate);
        actvPickupTime = findViewById(R.id.actvPickupTime);

        etAddress = findViewById(R.id.etAddress);
        etCity = findViewById(R.id.etCity);
        etPincode = findViewById(R.id.etPincode);
        etLandmark = findViewById(R.id.etLandmark);

        etLatitude = findViewById(R.id.etLatitude);
        etLongitude = findViewById(R.id.etLongitude);

        etInstructions = findViewById(R.id.etInstructions);

        btnGetLocation = findViewById(R.id.btnGetLocation);
        tvLocationStatus = findViewById(R.id.tvLocationStatus);

        btnSubmitRequest = findViewById(R.id.btnSubmitRequest);

        btnBack.setOnClickListener(v -> finish());
    }

    // ---------------------------------------------------------
    // GET USER ID
    // ---------------------------------------------------------

    private void loadUserId() {

        SharedPreferences preferences =
                getSharedPreferences("EcoSmartPrefs", MODE_PRIVATE);

        try {

            userId = preferences.getInt("userId", -1);

        } catch (ClassCastException e) {

            // Supports userId saved as String
            String savedId = preferences.getString("userId", "");

            try {
                userId = Integer.parseInt(savedId);
            } catch (NumberFormatException ignored) {
                userId = -1;
            }
        }

        if (userId == -1) {

            Toast.makeText(
                    this,
                    "User session not found. Please login again.",
                    Toast.LENGTH_LONG
            ).show();

            btnSubmitRequest.setEnabled(false);
        }
    }

    // ---------------------------------------------------------
    // DROPDOWNS
    // ---------------------------------------------------------

    private void setupDropdowns() {

        String[] units = {
                "Kg",
                "Bags",
                "Pieces"
        };

        ArrayAdapter<String> unitAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                units
        );

        actvQuantityUnit.setAdapter(unitAdapter);
        actvQuantityUnit.setText("Kg", false);

        String[] timeSlots = {
                "Morning (8 AM - 12 PM)",
                "Afternoon (12 PM - 4 PM)",
                "Evening (4 PM - 7 PM)"
        };

        ArrayAdapter<String> timeAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                timeSlots
        );

        actvPickupTime.setAdapter(timeAdapter);
    }

    // ---------------------------------------------------------
    // DATE PICKER
    // ---------------------------------------------------------

    private void setupDatePicker() {

        etPickupDate.setOnClickListener(v -> {

            Calendar calendar = Calendar.getInstance();

            DatePickerDialog datePickerDialog =
                    new DatePickerDialog(
                            AddGarbageActivity.this,

                            (view, year, month, dayOfMonth) -> {

                                Calendar selectedDate =
                                        Calendar.getInstance();

                                selectedDate.set(
                                        year,
                                        month,
                                        dayOfMonth
                                );

                                SimpleDateFormat dateFormat =
                                        new SimpleDateFormat(
                                                "yyyy-MM-dd",
                                                Locale.US
                                        );

                                etPickupDate.setText(
                                        dateFormat.format(
                                                selectedDate.getTime()
                                        )
                                );
                            },

                            calendar.get(Calendar.YEAR),
                            calendar.get(Calendar.MONTH),
                            calendar.get(Calendar.DAY_OF_MONTH)
                    );

            // Do not allow past dates
            datePickerDialog.getDatePicker().setMinDate(
                    System.currentTimeMillis() - 1000
            );

            datePickerDialog.show();
        });
    }

    // ---------------------------------------------------------
    // CLICK LISTENERS
    // ---------------------------------------------------------

    private void setupClickListeners() {

        btnGetLocation.setOnClickListener(
                v -> checkLocationPermission()
        );

        btnSubmitRequest.setOnClickListener(
                v -> validateAndSubmit()
        );
    }

    // ---------------------------------------------------------
    // LOCATION PERMISSION
    // ---------------------------------------------------------

    private void checkLocationPermission() {

        boolean fineGranted =
                ActivityCompat.checkSelfPermission(
                        this,
                        Manifest.permission.ACCESS_FINE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED;

        boolean coarseGranted =
                ActivityCompat.checkSelfPermission(
                        this,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED;

        if (!fineGranted && !coarseGranted) {

            ActivityCompat.requestPermissions(
                    this,
                    new String[]{
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                    },
                    LOCATION_PERMISSION_REQUEST
            );

            return;
        }

        // Permission granted. Check GPS.
        checkGPSStatus();
    }

    // ---------------------------------------------------------
    // CHECK GPS STATUS AND ASK USER TO ENABLE GPS
    // ---------------------------------------------------------

    private void checkGPSStatus() {

        LocationRequest locationRequest =
                new LocationRequest.Builder(
                        Priority.PRIORITY_HIGH_ACCURACY,
                        10000
                ).build();

        LocationSettingsRequest settingsRequest =
                new LocationSettingsRequest.Builder()
                        .addLocationRequest(locationRequest)
                        .setAlwaysShow(true)
                        .build();

        SettingsClient settingsClient =
                LocationServices.getSettingsClient(this);

        settingsClient.checkLocationSettings(settingsRequest)

                .addOnSuccessListener(response -> {

                    // GPS is enabled
                    getCurrentLocation();

                })

                .addOnFailureListener(exception -> {

                    if (exception instanceof ResolvableApiException) {

                        try {

                            ResolvableApiException resolvable =
                                    (ResolvableApiException) exception;

                            IntentSenderRequest request =
                                    new IntentSenderRequest.Builder(
                                            resolvable.getResolution()
                                    ).build();

                            // Show Android's enable GPS dialog
                            locationSettingsLauncher.launch(request);

                        } catch (Exception e) {

                            Log.e(
                                    TAG,
                                    "GPS settings dialog error",
                                    e
                            );

                            setLocationStatus(
                                    "Unable to open GPS settings"
                            );

                            Toast.makeText(
                                    this,
                                    "Unable to open GPS settings.",
                                    Toast.LENGTH_LONG
                            ).show();
                        }

                    } else {

                        Log.e(
                                TAG,
                                "GPS settings error",
                                exception
                        );

                        setLocationStatus(
                                "Please enable location services"
                        );

                        Toast.makeText(
                                this,
                                "Please enable location services in phone settings.",
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
    }

    // ---------------------------------------------------------
    // GET CURRENT LOCATION
    // ---------------------------------------------------------

    private void getCurrentLocation() {

        boolean fineGranted =
                ActivityCompat.checkSelfPermission(
                        this,
                        Manifest.permission.ACCESS_FINE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED;

        boolean coarseGranted =
                ActivityCompat.checkSelfPermission(
                        this,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED;

        if (!fineGranted && !coarseGranted) {
            return;
        }

        setLocationStatus("Getting your current location...");

        Toast.makeText(
                this,
                "Getting your current location...",
                Toast.LENGTH_SHORT
        ).show();

        CancellationTokenSource cancellationTokenSource =
                new CancellationTokenSource();

        fusedLocationClient.getCurrentLocation(
                        Priority.PRIORITY_HIGH_ACCURACY,
                        cancellationTokenSource.getToken()
                )

                .addOnSuccessListener(location -> {

                    if (location != null) {

                        double latitude = location.getLatitude();
                        double longitude = location.getLongitude();

                        etLatitude.setText(
                                String.valueOf(latitude)
                        );

                        etLongitude.setText(
                                String.valueOf(longitude)
                        );

                        setLocationStatus(
                                "Location captured successfully"
                        );

                        Toast.makeText(
                                this,
                                "Location captured successfully.",
                                Toast.LENGTH_SHORT
                        ).show();

                    } else {

                        setLocationStatus(
                                "Location unavailable. Try again."
                        );

                        Toast.makeText(
                                this,
                                "Unable to get location. Please try again.",
                                Toast.LENGTH_LONG
                        ).show();
                    }
                })

                .addOnFailureListener(e -> {

                    Log.e(TAG, "Location error", e);

                    setLocationStatus("Location failed");

                    Toast.makeText(
                            this,
                            "Unable to get location: " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }

    // ---------------------------------------------------------
    // LOCATION STATUS
    // ---------------------------------------------------------

    private void setLocationStatus(String message) {

        if (tvLocationStatus != null) {
            tvLocationStatus.setText(message);
        }
    }

    // ---------------------------------------------------------
    // PERMISSION RESULT
    // ---------------------------------------------------------

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            @NonNull String[] permissions,
            @NonNull int[] grantResults) {

        super.onRequestPermissionsResult(
                requestCode,
                permissions,
                grantResults
        );

        if (requestCode == LOCATION_PERMISSION_REQUEST) {

            boolean granted = false;

            for (int result : grantResults) {

                if (result == PackageManager.PERMISSION_GRANTED) {
                    granted = true;
                    break;
                }
            }

            if (granted) {

                // Important: check GPS after permission is granted
                checkGPSStatus();

            } else {

                setLocationStatus("Location permission denied");

                Toast.makeText(
                        this,
                        "Location permission denied. You can enter the address manually.",
                        Toast.LENGTH_LONG
                ).show();
            }
        }
    }

    // ---------------------------------------------------------
    // FORM VALIDATION
    // ---------------------------------------------------------

    private void validateAndSubmit() {

        if (userId == -1) {

            Toast.makeText(
                    this,
                    "Please login again.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        ArrayList<String> selectedCategories =
                getSelectedWasteCategories();

        if (selectedCategories.isEmpty()) {

            Toast.makeText(
                    this,
                    "Please select at least one waste category.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        String quantity = getText(etQuantity);

        String quantityUnit =
                actvQuantityUnit.getText().toString().trim();

        String pickupDate = getText(etPickupDate);

        String pickupTime =
                actvPickupTime.getText().toString().trim();

        String address = getText(etAddress);
        String city = getText(etCity);
        String pincode = getText(etPincode);
        String landmark = getText(etLandmark);

        String latitude = getText(etLatitude);
        String longitude = getText(etLongitude);

        String instructions = getText(etInstructions);

        // Quantity validation
        if (TextUtils.isEmpty(quantity)) {

            etQuantity.setError("Enter quantity");
            etQuantity.requestFocus();
            return;
        }

        try {

            double quantityValue =
                    Double.parseDouble(quantity);

            if (quantityValue <= 0) {

                etQuantity.setError(
                        "Quantity must be greater than zero"
                );

                etQuantity.requestFocus();
                return;
            }

        } catch (NumberFormatException e) {

            etQuantity.setError("Enter a valid quantity");
            etQuantity.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(quantityUnit)) {

            Toast.makeText(
                    this,
                    "Please select quantity unit.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        if (TextUtils.isEmpty(pickupDate)) {

            etPickupDate.setError("Select pickup date");
            etPickupDate.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(pickupTime)) {

            actvPickupTime.setError("Select pickup time");
            actvPickupTime.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(address)) {

            etAddress.setError("Enter pickup address");
            etAddress.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(city)) {

            etCity.setError("Enter city");
            etCity.requestFocus();
            return;
        }

        if (!pincode.matches("\\d{6}")) {

            etPincode.setError("Enter a valid 6-digit pincode");
            etPincode.requestFocus();
            return;
        }

        // Latitude and longitude must be provided together
        if (latitude.isEmpty() != longitude.isEmpty()) {

            Toast.makeText(
                    this,
                    "Please capture both latitude and longitude.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        // Validate coordinate ranges when provided
        if (!latitude.isEmpty()) {

            try {

                double lat = Double.parseDouble(latitude);
                double lng = Double.parseDouble(longitude);

                if (lat < -90 || lat > 90 ||
                        lng < -180 || lng > 180) {

                    Toast.makeText(
                            this,
                            "Invalid GPS coordinates.",
                            Toast.LENGTH_SHORT
                    ).show();

                    return;
                }

            } catch (NumberFormatException e) {

                Toast.makeText(
                        this,
                        "Invalid GPS coordinates.",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }
        }

        btnSubmitRequest.setEnabled(false);
        btnSubmitRequest.setText("Submitting...");

        submitRequest(
                TextUtils.join(",", selectedCategories),
                quantity,
                quantityUnit,
                pickupDate,
                pickupTime,
                address,
                city,
                pincode,
                landmark,
                latitude,
                longitude,
                instructions
        );
    }

    // ---------------------------------------------------------
    // GET SELECTED WASTE CATEGORIES
    // ---------------------------------------------------------

    private ArrayList<String> getSelectedWasteCategories() {

        ArrayList<String> categories = new ArrayList<>();

        for (int chipId : chipGroupWaste.getCheckedChipIds()) {

            Chip chip = findViewById(chipId);

            if (chip != null) {

                categories.add(
                        chip.getText().toString().trim()
                );
            }
        }

        return categories;
    }

    // ---------------------------------------------------------
    // GET EDITTEXT VALUE
    // ---------------------------------------------------------

    private String getText(TextInputEditText editText) {

        if (editText.getText() == null) {
            return "";
        }

        return editText.getText().toString().trim();
    }

    // ---------------------------------------------------------
    // SUBMIT REQUEST TO PHP API
    // ---------------------------------------------------------

    private void submitRequest(
            String wasteCategories,
            String quantity,
            String quantityUnit,
            String pickupDate,
            String pickupTime,
            String address,
            String city,
            String pincode,
            String landmark,
            String latitude,
            String longitude,
            String instructions) {

        StringRequest request = new StringRequest(
                Request.Method.POST,
                API_URL,

                response -> {

                    Log.d(TAG, "API Response: " + response);

                    btnSubmitRequest.setEnabled(true);
                    btnSubmitRequest.setText(
                            "Submit Pickup Request"
                    );

                    try {

                        JSONObject jsonObject =
                                new JSONObject(response);

                        boolean status =
                                jsonObject.optBoolean("status", false);

                        String message =
                                jsonObject.optString(
                                        "message",
                                        "Something went wrong"
                                );

                        if (status) {

                            JSONObject data =
                                    jsonObject.optJSONObject("data");

                            int requestId = -1;

                            if (data != null) {
                                requestId = data.optInt(
                                        "request_id",
                                        -1
                                );
                            }

                            Toast.makeText(
                                    AddGarbageActivity.this,
                                    "Request submitted successfully! Request ID: "
                                            + requestId,
                                    Toast.LENGTH_LONG
                            ).show();

                            finish();

                        } else {

                            Toast.makeText(
                                    AddGarbageActivity.this,
                                    message,
                                    Toast.LENGTH_LONG
                            ).show();
                        }

                    } catch (Exception e) {

                        Log.e(TAG, "JSON parsing error", e);

                        Toast.makeText(
                                AddGarbageActivity.this,
                                "Invalid server response. Check Logcat.",
                                Toast.LENGTH_LONG
                        ).show();
                    }
                },

                error -> {

                    btnSubmitRequest.setEnabled(true);
                    btnSubmitRequest.setText(
                            "Submit Pickup Request"
                    );

                    Log.e(TAG, "Volley error", error);

                    String errorMessage =
                            "Unable to connect to server.";

                    if (error.networkResponse != null) {

                        errorMessage += " HTTP "
                                + error.networkResponse.statusCode;
                    }

                    Toast.makeText(
                            AddGarbageActivity.this,
                            errorMessage,
                            Toast.LENGTH_LONG
                    ).show();
                }
        ) {

            @Override
            protected Map<String, String> getParams() {

                Map<String, String> params = new HashMap<>();

                params.put("user_id", String.valueOf(userId));

                params.put(
                        "waste_categories",
                        wasteCategories
                );

                params.put("quantity", quantity);
                params.put("quantity_unit", quantityUnit);

                params.put("pickup_date", pickupDate);
                params.put("pickup_time", pickupTime);

                params.put("address", address);
                params.put("city", city);
                params.put("pincode", pincode);
                params.put("landmark", landmark);

                params.put("latitude", latitude);
                params.put("longitude", longitude);

                params.put("instructions", instructions);

                return params;
            }
        };

        requestQueue.add(request);
    }
}
