
package com.example.ecosmart.Admin.AddStaff;

import android.app.DatePickerDialog;
import android.content.ContentResolver;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.android.volley.Request;
import com.android.volley.toolbox.Volley;
import com.example.ecosmart.Comman.URLS;
import com.example.ecosmart.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class AddStaffFragment extends Fragment {

    private TextInputEditText etStaffName, etStaffMobile, etStaffEmail;
    private TextInputEditText etStaffDob, etStaffAddress;
    private TextInputEditText etStaffCity, etStaffState;
    private TextInputEditText etEmployeeId, etJoiningDate;
    private TextInputEditText etStaffPassword, etConfirmStaffPassword;

    private AutoCompleteTextView actvStaffGender;

    private ImageView ivStaffPhoto;
    private MaterialButton btnChoosePhoto, btnCreateStaff;

    private Uri selectedImageUri = null;

    private ActivityResultLauncher<String> imagePickerLauncher;

    private boolean isSubmitting = false;

    public AddStaffFragment() {
        // Required empty constructor
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        selectedImageUri = uri;
                        ivStaffPhoto.setImageURI(uri);
                    }
                }
        );
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState) {

        return inflater.inflate(
                R.layout.fragment_add_staff,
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
        setupGenderDropdown();
        setupDatePickers();
        setupImagePicker();

        btnCreateStaff.setOnClickListener(v -> validateAndSubmit());
    }

    private void initializeViews(View view) {

        ivStaffPhoto = view.findViewById(R.id.ivStaffPhoto);
        btnChoosePhoto = view.findViewById(R.id.btnChoosePhoto);
        btnCreateStaff = view.findViewById(R.id.btnCreateStaff);

        etStaffName = view.findViewById(R.id.etStaffName);
        etStaffMobile = view.findViewById(R.id.etStaffMobile);
        etStaffEmail = view.findViewById(R.id.etStaffEmail);

        actvStaffGender = view.findViewById(R.id.actvStaffGender);

        etStaffDob = view.findViewById(R.id.etStaffDob);
        etStaffAddress = view.findViewById(R.id.etStaffAddress);

        etStaffCity = view.findViewById(R.id.etStaffCity);
        etStaffState = view.findViewById(R.id.etStaffState);

        etEmployeeId = view.findViewById(R.id.etEmployeeId);
        etJoiningDate = view.findViewById(R.id.etJoiningDate);

        etStaffPassword = view.findViewById(R.id.etStaffPassword);
        etConfirmStaffPassword =
                view.findViewById(R.id.etConfirmStaffPassword);
    }

    // ---------------- GENDER DROPDOWN ----------------

    private void setupGenderDropdown() {

        String[] genders = {
                "Male",
                "Female",
                "Other"
        };

        ArrayAdapter<String> genderAdapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_dropdown_item_1line,
                genders
        );

        actvStaffGender.setAdapter(genderAdapter);

        actvStaffGender.setOnClickListener(v ->
                actvStaffGender.showDropDown()
        );
    }

    // ---------------- DATE PICKERS ----------------

    private void setupDatePickers() {

        etStaffDob.setOnClickListener(v ->
                showDatePicker(etStaffDob, true)
        );

        etJoiningDate.setOnClickListener(v ->
                showDatePicker(etJoiningDate, false)
        );
    }

    private void showDatePicker(
            TextInputEditText editText,
            boolean isDob) {

        Calendar calendar = Calendar.getInstance();

        DatePickerDialog dialog = new DatePickerDialog(
                requireContext(),
                (datePicker, year, month, day) -> {

                    Calendar selected = Calendar.getInstance();

                    selected.set(year, month, day);

                    SimpleDateFormat sdf = new SimpleDateFormat(
                            "yyyy-MM-dd",
                            Locale.getDefault()
                    );

                    editText.setText(sdf.format(selected.getTime()));
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        // DOB cannot be in the future
        if (isDob) {
            dialog.getDatePicker().setMaxDate(
                    System.currentTimeMillis()
            );
        }

        dialog.show();
    }

    // ---------------- IMAGE PICKER ----------------

    private void setupImagePicker() {

        btnChoosePhoto.setOnClickListener(v ->
                imagePickerLauncher.launch("image/*")
        );
    }

    // ---------------- VALIDATION ----------------

    private void validateAndSubmit() {

        String fullName = getText(etStaffName);
        String mobile = getText(etStaffMobile);
        String email = getText(etStaffEmail);

        String gender = actvStaffGender.getText().toString().trim();

        String dob = getText(etStaffDob);
        String address = getText(etStaffAddress);

        String city = getText(etStaffCity);
        String state = getText(etStaffState);

        String joiningDate = getText(etJoiningDate);

        String password = getText(etStaffPassword);
        String confirmPassword = getText(etConfirmStaffPassword);

        if (fullName.isEmpty()) {
            etStaffName.setError("Enter full name");
            etStaffName.requestFocus();
            return;
        }

        if (mobile.isEmpty()) {
            etStaffMobile.setError("Enter mobile number");
            etStaffMobile.requestFocus();
            return;
        }

        if (!mobile.matches("[0-9]{10,15}")) {
            etStaffMobile.setError("Enter a valid mobile number");
            etStaffMobile.requestFocus();
            return;
        }

        if (!email.isEmpty() &&
                !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etStaffEmail.setError("Enter a valid email address");
            etStaffEmail.requestFocus();
            return;
        }

        if (address.isEmpty()) {
            etStaffAddress.setError("Enter complete address");
            etStaffAddress.requestFocus();
            return;
        }

        if (city.isEmpty()) {
            etStaffCity.setError("Enter city");
            etStaffCity.requestFocus();
            return;
        }

        if (state.isEmpty()) {
            etStaffState.setError("Enter state");
            etStaffState.requestFocus();
            return;
        }

        if (joiningDate.isEmpty()) {
            etJoiningDate.setError("Select joining date");
            etJoiningDate.requestFocus();
            return;
        }

        if (password.length() < 6) {
            etStaffPassword.setError(
                    "Password must contain at least 6 characters"
            );
            etStaffPassword.requestFocus();
            return;
        }

        if (!password.equals(confirmPassword)) {
            etConfirmStaffPassword.setError("Passwords do not match");
            etConfirmStaffPassword.requestFocus();
            return;
        }

        submitStaff(
                fullName,
                mobile,
                email,
                password,
                gender,
                dob,
                state,
                city,
                address,
                joiningDate
        );
    }

    private String getText(TextInputEditText editText) {
        return editText.getText() == null
                ? ""
                : editText.getText().toString().trim();
    }

    // ---------------- API INTEGRATION ----------------

    private void submitStaff(
            String fullName,
            String mobile,
            String email,
            String password,
            String gender,
            String dob,
            String state,
            String city,
            String address,
            String joiningDate) {

        if (isSubmitting) return;

        isSubmitting = true;

        btnCreateStaff.setEnabled(false);
        btnCreateStaff.setText("Creating Staff...");

        Map<String, String> params = new HashMap<>();

        params.put("full_name", fullName);
        params.put("mobile", mobile);
        params.put("email", email);
        params.put("password", password);

        params.put("gender", gender);
        params.put("date_of_birth", dob);

        params.put("state", state);
        params.put("city", city);
        params.put("address", address);

        // PHP generates employee_id automatically
        params.put("joining_date", joiningDate);

        byte[] imageBytes = null;

        try {
            if (selectedImageUri != null) {
                imageBytes = readImageBytes(selectedImageUri);
            }
        } catch (Exception e) {
            e.printStackTrace();
            resetSubmitButton();
            showToast("Unable to read selected photo");
            return;
        }

        MultipartRequest request = new MultipartRequest(
                URLS.add_staff,
                params,
                imageBytes,
                "staff_photo.jpg",

                response -> {

                    if (!isAdded()) return;

                    resetSubmitButton();

                    try {
                        JSONObject jsonObject = new JSONObject(response);

                        boolean status = jsonObject.optBoolean(
                                "status",
                                false
                        );

                        String message = jsonObject.optString(
                                "message",
                                "Unknown server response"
                        );

                        if (status) {

                            JSONObject data = jsonObject.optJSONObject("data");

                            String employeeId = "";

                            if (data != null) {
                                employeeId = data.optString("employee_id");
                            }

                            showToast(
                                    message +
                                            (employeeId.isEmpty()
                                                    ? ""
                                                    : "\nEmployee ID: " + employeeId)
                            );

                            clearForm();

                        } else {
                            showToast(message);
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                        showToast("Invalid server response");
                    }
                },

                error -> {

                    if (!isAdded()) return;

                    resetSubmitButton();

                    String errorMessage = "Network error. Please try again.";

                    if (error.networkResponse != null) {
                        errorMessage += " HTTP " +
                                error.networkResponse.statusCode;
                    }

                    showToast(errorMessage);
                }
        );

        request.setShouldCache(false);

        Volley.newRequestQueue(requireContext()).add(request);
    }

    // ---------------- READ IMAGE ----------------

    private byte[] readImageBytes(Uri uri) throws Exception {

        ContentResolver resolver =
                requireContext().getContentResolver();

        try (InputStream inputStream =
                     resolver.openInputStream(uri);
             ByteArrayOutputStream outputStream =
                     new ByteArrayOutputStream()) {

            if (inputStream == null) {
                throw new Exception("Unable to open image");
            }

            byte[] buffer = new byte[4096];
            int length;

            while ((length = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, length);
            }

            byte[] image = outputStream.toByteArray();

            if (image.length > 5 * 1024 * 1024) {
                throw new Exception("Photo must be smaller than 5 MB");
            }

            return image;
        }
    }

    // ---------------- RESET FORM ----------------

    private void clearForm() {

        etStaffName.setText("");
        etStaffMobile.setText("");
        etStaffEmail.setText("");

        actvStaffGender.setText("", false);

        etStaffDob.setText("");
        etStaffAddress.setText("");

        etStaffCity.setText("");
        etStaffState.setText("");

        etEmployeeId.setText("Auto Generated");
        etJoiningDate.setText("");

        etStaffPassword.setText("");
        etConfirmStaffPassword.setText("");

        selectedImageUri = null;

        ivStaffPhoto.setImageResource(
                R.drawable.baseline_person_24
        );
    }

    private void resetSubmitButton() {

        isSubmitting = false;

        if (btnCreateStaff != null) {
            btnCreateStaff.setEnabled(true);
            btnCreateStaff.setText("Create Staff Account");
        }
    }

    private void showToast(String message) {

        if (isAdded()) {
            Toast.makeText(
                    requireContext(),
                    message,
                    Toast.LENGTH_LONG
            ).show();
        }
    }
}
