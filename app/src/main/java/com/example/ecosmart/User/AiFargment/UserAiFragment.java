package com.example.ecosmart.User.AiFargment;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.RequestQueue;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.Volley;
import com.example.ecosmart.Comman.MultipartRequest;
import com.example.ecosmart.Comman.URLS;
import com.example.ecosmart.R;
import com.google.android.material.button.MaterialButton;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class UserAiFragment extends Fragment {


    private static final int MAX_IMAGE_DIMENSION = 1600;

    private ImageView ivWastePreview;
    private View layoutPreviewPlaceholder;

    private MaterialButton btnCamera;
    private MaterialButton btnGallery;
    private MaterialButton btnAnalyzeWaste;
    private MaterialButton btnScanAnother;

    private View cardAnalysisLoading;
    private View cardClassificationResult;
    private View cardWasteGuidance;

    private TextView tvAnalysisStatus;
    private TextView tvPredictedCategory;
    private TextView tvConfidence;
    private TextView tvLowConfidence;

    private TextView tvPrediction1;
    private TextView tvPredictionPercent1;
    private TextView tvPrediction2;
    private TextView tvPredictionPercent2;
    private TextView tvPrediction3;
    private TextView tvPredictionPercent3;

    private ProgressBar progressConfidence;
    private ProgressBar progressPrediction1;
    private ProgressBar progressPrediction2;
    private ProgressBar progressPrediction3;

    private TextView tvWasteDescription;
    private TextView tvDisposalBin;
    private TextView tvRecyclingInstructions;
    private TextView tvReuseIdeas;

    private Uri selectedImageUri;
    private Uri cameraImageUri;

    private ActivityResultLauncher<String> cameraPermissionLauncher;
    private ActivityResultLauncher<Uri> cameraLauncher;
    private ActivityResultLauncher<PickVisualMediaRequest> galleryLauncher;

    private RequestQueue requestQueue;
    private ExecutorService imageExecutor;

    private boolean isAnalyzing = false;

    private static final String ANALYZE_API =
            "https://ai-waste-railway-production.up.railway.app/predict";

    private static final int MAX_IMAGE_SIZE = 10 * 1024 * 1024;

    private static final String PREF_NAME = "EcoSmartCameraPrefs";
    private static final String KEY_PERMISSION_ASKED =
            "camera_permission_asked";

    public UserAiFragment() {
        // Required empty constructor
    }

    // --------------------------------------------------
    // ON CREATE
    // --------------------------------------------------

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        cameraPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                isGranted -> {

                    if (isGranted) {
                        launchCamera();

                    } else if (isAdded()) {

                        boolean previouslyAsked = requireContext()
                                .getSharedPreferences(PREF_NAME, 0)
                                .getBoolean(KEY_PERMISSION_ASKED, false);

                        Toast.makeText(
                                requireContext(),
                                "Camera permission is required to capture waste images.",
                                Toast.LENGTH_LONG
                        ).show();

                        if (previouslyAsked &&
                                !shouldShowRequestPermissionRationale(
                                        Manifest.permission.CAMERA)) {
                            showCameraPermissionSettingsDialog();
                        }
                    }
                }
        );

        cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.TakePicture(),
                success -> {

                    if (success && cameraImageUri != null) {
                        displaySelectedImage(cameraImageUri);

                    } else if (isAdded()) {

                        Toast.makeText(
                                requireContext(),
                                "Camera capture cancelled.",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                }
        );

        galleryLauncher = registerForActivityResult(
                new ActivityResultContracts.PickVisualMedia(),
                uri -> {
                    if (uri != null) {
                        displaySelectedImage(uri);
                    }
                }
        );
    }

    // --------------------------------------------------
    // CREATE VIEW
    // --------------------------------------------------

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        return inflater.inflate(
                R.layout.fragment_user_ai,
                container,
                false
        );
    }

    // --------------------------------------------------
    // VIEW CREATED
    // --------------------------------------------------

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState
    ) {
        super.onViewCreated(view, savedInstanceState);

        initializeViews(view);

        requestQueue = Volley.newRequestQueue(requireContext());

        imageExecutor = Executors.newSingleThreadExecutor();

        setupClickListeners();

        if (savedInstanceState != null) {

            String savedUri = savedInstanceState.getString(
                    "selected_image_uri"
            );

            if (savedUri != null) {

                Uri restoredUri = Uri.parse(savedUri);

                if (isImageUriAvailable(restoredUri)) {
                    displaySelectedImage(restoredUri);
                }
            }
        }
    }

    // --------------------------------------------------
    // INITIALIZE VIEWS
    // --------------------------------------------------

    private void initializeViews(View view) {

        ivWastePreview = view.findViewById(R.id.ivWastePreview);
        layoutPreviewPlaceholder =
                view.findViewById(R.id.layoutPreviewPlaceholder);

        btnCamera = view.findViewById(R.id.btnCamera);
        btnGallery = view.findViewById(R.id.btnGallery);
        btnAnalyzeWaste = view.findViewById(R.id.btnAnalyzeWaste);
        btnScanAnother = view.findViewById(R.id.btnScanAnother);

        cardAnalysisLoading =
                view.findViewById(R.id.cardAnalysisLoading);

        cardClassificationResult =
                view.findViewById(R.id.cardClassificationResult);

        cardWasteGuidance =
                view.findViewById(R.id.cardWasteGuidance);

        tvAnalysisStatus = view.findViewById(R.id.tvAnalysisStatus);
        tvPredictedCategory =
                view.findViewById(R.id.tvPredictedCategory);

        tvConfidence = view.findViewById(R.id.tvConfidence);
        tvLowConfidence = view.findViewById(R.id.tvLowConfidence);

        progressConfidence =
                view.findViewById(R.id.progressConfidence);

        tvPrediction1 = view.findViewById(R.id.tvPrediction1);
        tvPredictionPercent1 =
                view.findViewById(R.id.tvPredictionPercent1);
        progressPrediction1 =
                view.findViewById(R.id.progressPrediction1);

        tvPrediction2 = view.findViewById(R.id.tvPrediction2);
        tvPredictionPercent2 =
                view.findViewById(R.id.tvPredictionPercent2);
        progressPrediction2 =
                view.findViewById(R.id.progressPrediction2);

        tvPrediction3 = view.findViewById(R.id.tvPrediction3);
        tvPredictionPercent3 =
                view.findViewById(R.id.tvPredictionPercent3);
        progressPrediction3 =
                view.findViewById(R.id.progressPrediction3);

        tvWasteDescription = view.findViewById(R.id.tvWasteDescription);
        tvDisposalBin = view.findViewById(R.id.tvDisposalBin);

        tvRecyclingInstructions =
                view.findViewById(R.id.tvRecyclingInstructions);

        tvReuseIdeas = view.findViewById(R.id.tvReuseIdeas);

        btnAnalyzeWaste.setEnabled(false);
        btnAnalyzeWaste.setAlpha(0.5f);

        cardAnalysisLoading.setVisibility(View.GONE);
        cardClassificationResult.setVisibility(View.GONE);
        cardWasteGuidance.setVisibility(View.GONE);
        tvLowConfidence.setVisibility(View.GONE);
        btnScanAnother.setVisibility(View.GONE);
    }

    // --------------------------------------------------
    // CLICK LISTENERS
    // --------------------------------------------------

    private void setupClickListeners() {

        btnCamera.setOnClickListener(v -> openCamera());

        btnGallery.setOnClickListener(v -> openGallery());

        btnScanAnother.setOnClickListener(v -> resetScanner());

        btnAnalyzeWaste.setOnClickListener(v -> {

            if (selectedImageUri == null) {

                Toast.makeText(
                        requireContext(),
                        "Please select an image first.",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            analyzeWasteImage();
        });
    }

    // --------------------------------------------------
    // CAMERA PERMISSION
    // --------------------------------------------------

    private void openCamera() {

        if (!isAdded() || isAnalyzing) return;

        if (ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED) {

            launchCamera();

        } else {

            requireContext()
                    .getSharedPreferences(PREF_NAME, 0)
                    .edit()
                    .putBoolean(KEY_PERMISSION_ASKED, true)
                    .apply();

            cameraPermissionLauncher.launch(
                    Manifest.permission.CAMERA
            );
        }
    }

    // --------------------------------------------------
    // LAUNCH CAMERA
    // --------------------------------------------------

    private void launchCamera() {

        if (!isAdded()) return;

        try {

            File imageFile = createCameraImageFile();

            cameraImageUri = FileProvider.getUriForFile(
                    requireContext(),
                    requireContext().getPackageName() + ".fileprovider",
                    imageFile
            );

            cameraLauncher.launch(cameraImageUri);

        } catch (Exception e) {

            e.printStackTrace();

            Toast.makeText(
                    requireContext(),
                    "Unable to open camera. Please try again.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    private File createCameraImageFile() throws IOException {

        File storageDirectory = new File(
                requireContext().getCacheDir(),
                "camera_images"
        );

        if (!storageDirectory.exists() && !storageDirectory.mkdirs()) {
            throw new IOException("Unable to create camera directory");
        }

        return File.createTempFile(
                "ECOSMART_WASTE_",
                ".jpg",
                storageDirectory
        );
    }

    // --------------------------------------------------
    // CAMERA SETTINGS
    // --------------------------------------------------

    private void showCameraPermissionSettingsDialog() {

        if (!isAdded()) return;

        new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle("Camera Permission Required")
                .setMessage(
                        "Camera permission has been denied. " +
                                "Please enable it from App Settings to capture waste images."
                )
                .setPositiveButton("Settings", (dialog, which) -> {

                    Intent intent = new Intent(
                            Settings.ACTION_APPLICATION_DETAILS_SETTINGS
                    );

                    intent.setData(
                            Uri.fromParts(
                                    "package",
                                    requireContext().getPackageName(),
                                    null
                            )
                    );

                    startActivity(intent);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // --------------------------------------------------
    // GALLERY
    // --------------------------------------------------

    private void openGallery() {

        if (isAnalyzing) return;

        galleryLauncher.launch(
                new PickVisualMediaRequest.Builder()
                        .setMediaType(
                                ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE
                        )
                        .build()
        );
    }

    // --------------------------------------------------
    // DISPLAY SELECTED IMAGE
    // --------------------------------------------------

    private void displaySelectedImage(Uri imageUri) {

        if (!isAdded() || getView() == null) return;

        try {

            if (!isImageUriAvailable(imageUri)) {
                throw new IOException("Unable to read selected image");
            }

            selectedImageUri = imageUri;

            ivWastePreview.setImageURI(null);
            ivWastePreview.setImageURI(selectedImageUri);

            layoutPreviewPlaceholder.setVisibility(View.GONE);

            btnAnalyzeWaste.setEnabled(true);
            btnAnalyzeWaste.setAlpha(1f);

            cardClassificationResult.setVisibility(View.GONE);
            cardWasteGuidance.setVisibility(View.GONE);
            cardAnalysisLoading.setVisibility(View.GONE);
            tvLowConfidence.setVisibility(View.GONE);
            btnScanAnother.setVisibility(View.GONE);

        } catch (Exception e) {

            e.printStackTrace();

            selectedImageUri = null;

            Toast.makeText(
                    requireContext(),
                    "Invalid or unsupported image. Please select another image.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    // --------------------------------------------------
    // CONVERT IMAGE TO JPEG
    // --------------------------------------------------

    private byte[] getImageBytes(Uri uri) throws IOException {

        try (InputStream inputStream = requireContext()
                .getContentResolver()
                .openInputStream(uri);
             ByteArrayOutputStream outputStream =
                     new ByteArrayOutputStream()) {

            if (inputStream == null) {
                throw new IOException("Unable to open selected image.");
            }

            byte[] buffer = new byte[8192];
            int bytesRead;

            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);

                if (outputStream.size() > MAX_IMAGE_SIZE) {
                    throw new IOException(
                            "Image exceeds the 10 MB upload limit."
                    );
                }
            }

            byte[] bytes = outputStream.toByteArray();

            if (bytes.length == 0) {
                throw new IOException("Selected image is empty.");
            }

            return bytes;
        }
    }

    // --------------------------------------------------
    // ANALYZE IMAGE
    // --------------------------------------------------

    private void analyzeWasteImage() {

        if (!isAdded() || selectedImageUri == null || isAnalyzing) {
            return;
        }

        if (requestQueue == null || imageExecutor == null) {
            Toast.makeText(
                    requireContext(),
                    "Scanner is not ready. Please try again.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        isAnalyzing = true;

        btnAnalyzeWaste.setEnabled(false);
        btnCamera.setEnabled(false);
        btnGallery.setEnabled(false);

        cardAnalysisLoading.setVisibility(View.VISIBLE);
        cardClassificationResult.setVisibility(View.GONE);
        cardWasteGuidance.setVisibility(View.GONE);
        tvLowConfidence.setVisibility(View.GONE);
        btnScanAnother.setVisibility(View.GONE);

        tvAnalysisStatus.setText(
                "Preparing image for AI analysis..."
        );

        Uri imageUri = selectedImageUri;

        imageExecutor.execute(() -> {

            try {

                byte[] imageBytes = getImageBytes(imageUri);

                if (!isAdded()) return;

                requireActivity().runOnUiThread(() -> {

                    if (!isAdded() || getView() == null) return;

                    tvAnalysisStatus.setText(
                            "Uploading image and analyzing with AI..."
                    );

                    sendImageToRailway(imageBytes);
                });

            } catch (Exception e) {

                String errorMessage = e.getMessage();

                if (errorMessage == null) {
                    errorMessage = "Unable to prepare image.";
                }

                String finalErrorMessage = errorMessage;

                if (isAdded()) {
                    requireActivity().runOnUiThread(() -> {

                        if (!isAdded() || getView() == null) return;

                        finishLoading();

                        Toast.makeText(
                                requireContext(),
                                finalErrorMessage,
                                Toast.LENGTH_LONG
                        ).show();
                    });
                }
            }
        });
    }

    // --------------------------------------------------
    // SEND IMAGE TO RAILWAY FASTAPI
    // --------------------------------------------------

    private void sendImageToRailway(byte[] imageBytes) {

        if (!isAdded() || selectedImageUri == null) {
            finishLoading();
            return;
        }

        String mimeType = requireContext()
                .getContentResolver()
                .getType(selectedImageUri);

        if (mimeType == null ||
                !mimeType.startsWith("image/")) {
            mimeType = "image/jpeg";
        }

        String extension = "jpg";

        if (mimeType.equals("image/png")) {
            extension = "png";
        } else if (mimeType.equals("image/webp")) {
            extension = "webp";
        }

        String fileName = "waste_image." + extension;

        MultipartRequest request = new MultipartRequest(
                ANALYZE_API,
                imageBytes,
                mimeType,
                fileName,

                response -> {

                    if (!isAdded() || getView() == null) return;

                    android.util.Log.d(
                            "WASTE_AI_DEBUG",
                            "RAW RAILWAY RESPONSE: " + response
                    );

                    finishLoading();

                    if (!response.optBoolean("success", false)) {

                        String message = response.optString(
                                "detail",
                                "AI analysis failed."
                        );

                        Toast.makeText(
                                requireContext(),
                                message,
                                Toast.LENGTH_LONG
                        ).show();

                        return;
                    }

                    try {
                        displayAnalysisResult(response);

                    } catch (Exception e) {

                        android.util.Log.e(
                                "WASTE_AI_DEBUG",
                                "Response parsing failed",
                                e
                        );

                        Toast.makeText(
                                requireContext(),
                                "Unable to process AI prediction.",
                                Toast.LENGTH_LONG
                        ).show();
                    }
                },

                error -> {

                    if (!isAdded() || getView() == null) return;

                    finishLoading();

                    String message = getVolleyErrorMessage(error);

                    android.util.Log.e(
                            "WASTE_AI_DEBUG",
                            "RAILWAY REQUEST ERROR: " + message,
                            error
                    );

                    Toast.makeText(
                            requireContext(),
                            message,
                            Toast.LENGTH_LONG
                    ).show();
                }
        );

        request.setRetryPolicy(
                new DefaultRetryPolicy(
                        180000,
                        0,
                        DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
                )
        );

        requestQueue.add(request);
    }

    // --------------------------------------------------
    // FINISH LOADING
    // --------------------------------------------------

    private void finishLoading() {

        isAnalyzing = false;

        if (cardAnalysisLoading != null) {
            cardAnalysisLoading.setVisibility(View.GONE);
        }

        if (btnAnalyzeWaste != null) {
            btnAnalyzeWaste.setEnabled(selectedImageUri != null);
            btnAnalyzeWaste.setAlpha(selectedImageUri != null ? 1f : 0.5f);
        }

        if (btnCamera != null) {
            btnCamera.setEnabled(true);
        }

        if (btnGallery != null) {
            btnGallery.setEnabled(true);
        }
    }

    // --------------------------------------------------
    // VOLLEY ERROR MESSAGE
    // --------------------------------------------------

    private String getVolleyErrorMessage(VolleyError error) {

        if (error.networkResponse != null) {

            int statusCode = error.networkResponse.statusCode;

            String responseMessage = null;

            try {

                if (error.networkResponse.data != null) {

                    JSONObject errorJson = new JSONObject(
                            new String(
                                    error.networkResponse.data,
                                    java.nio.charset.StandardCharsets.UTF_8
                            )
                    );

                    responseMessage = errorJson.optString(
                            "detail",
                            errorJson.optString("message", null)
                    );
                }

            } catch (Exception ignored) {
            }

            if (responseMessage != null &&
                    !responseMessage.trim().isEmpty()) {
                return "Server error: " + responseMessage;
            }

            return "AI server returned HTTP " + statusCode + ".";
        }

        if (error instanceof com.android.volley.TimeoutError) {
            return "AI server took too long to respond. Please try again.";
        }

        if (error instanceof com.android.volley.NoConnectionError) {
            return "No internet connection. Please check your network.";
        }

        return "Unable to connect to AI server. Please try again.";
    }

    // --------------------------------------------------
    // DISPLAY AI RESULT
    // --------------------------------------------------

    private void displayAnalysisResult(JSONObject data) {

        String category = data.optString(
                "predicted_class",
                ""
        ).trim();

        double confidence = data.optDouble(
                "confidence",
                -1
        );

        boolean lowConfidence = data.optBoolean(
                "low_confidence",
                false
        );

        if (category.isEmpty() || confidence < 0 ||
                Double.isNaN(confidence) ||
                Double.isInfinite(confidence)) {
            throw new IllegalArgumentException(
                    "Invalid prediction returned by Railway."
            );
        }

        confidence = Math.max(0, Math.min(100, confidence));

        android.util.Log.d(
                "WASTE_AI_DEBUG",
                "MODEL CATEGORY: " + category
                        + " | CONFIDENCE: " + confidence
        );

        boolean uncertain = lowConfidence ||
                category.equalsIgnoreCase("Uncertain");

        tvPredictedCategory.setText(
                uncertain ? "Uncertain" : category
        );

        tvConfidence.setText(
                String.format(
                        Locale.US,
                        "%.2f%% Confidence",
                        confidence
                )
        );

        progressConfidence.setMax(100);
        progressConfidence.setProgress(
                (int) Math.round(confidence)
        );

        JSONArray predictions = data.optJSONArray(
                "top_predictions"
        );

        if (predictions != null) {

            setPrediction(
                    predictions, 0,
                    tvPrediction1,
                    tvPredictionPercent1,
                    progressPrediction1
            );

            setPrediction(
                    predictions, 1,
                    tvPrediction2,
                    tvPredictionPercent2,
                    progressPrediction2
            );

            setPrediction(
                    predictions, 2,
                    tvPrediction3,
                    tvPredictionPercent3,
                    progressPrediction3
            );

        } else {
            clearPredictions();
        }

        if (uncertain) {

            tvLowConfidence.setText(
                    "The AI could not classify this image confidently. "
                            + "Please capture a clearer image with good lighting."
            );

            tvLowConfidence.setVisibility(View.VISIBLE);
            cardWasteGuidance.setVisibility(View.GONE);

        } else if (isSupportedCategory(category)) {

            tvLowConfidence.setVisibility(View.GONE);

            showWasteGuidance(category);
            cardWasteGuidance.setVisibility(View.VISIBLE);

        } else {

            tvLowConfidence.setText(
                    "Unsupported category returned by the AI server."
            );

            tvLowConfidence.setVisibility(View.VISIBLE);
            cardWasteGuidance.setVisibility(View.GONE);
        }

        cardClassificationResult.setVisibility(View.VISIBLE);
        btnScanAnother.setVisibility(View.VISIBLE);
    }

    // --------------------------------------------------
    // CHECK SUPPORTED CATEGORY
    // --------------------------------------------------

    private boolean isSupportedCategory(String category) {

        if (category == null) return false;

        switch (category.toLowerCase(Locale.ROOT)) {

            case "glass":
            case "metal":
            case "organic":
            case "paper":
            case "plastic":
            case "textile":
                return true;

            default:
                return false;
        }
    }

    // --------------------------------------------------
    // SET TOP THREE PREDICTIONS
    // --------------------------------------------------

    private void setPrediction(
            JSONArray predictions,
            int index,
            TextView nameView,
            TextView percentView,
            ProgressBar progressBar
    ) {

        if (index >= predictions.length()) {

            nameView.setText("--");
            percentView.setText("0%");
            progressBar.setProgress(0);
            return;
        }

        JSONObject item = predictions.optJSONObject(index);

        if (item == null) {
            nameView.setText("--");
            percentView.setText("0%");
            progressBar.setProgress(0);
            return;
        }

        String category = item.optString("category", "Unknown");

        double confidence = item.optDouble("confidence", 0);

        confidence = Math.max(0, Math.min(100, confidence));

        nameView.setText(category);

        percentView.setText(
                String.format(Locale.US, "%.2f%%", confidence)
        );

        progressBar.setMax(100);
        progressBar.setProgress((int) Math.round(confidence));
    }

    private void clearPredictions() {

        setPrediction(new JSONArray(), 0,
                tvPrediction1, tvPredictionPercent1, progressPrediction1);

        setPrediction(new JSONArray(), 0,
                tvPrediction2, tvPredictionPercent2, progressPrediction2);

        setPrediction(new JSONArray(), 0,
                tvPrediction3, tvPredictionPercent3, progressPrediction3);
    }

    // --------------------------------------------------
    // WASTE DISPOSAL GUIDANCE
    // --------------------------------------------------

    private void showWasteGuidance(String category) {

        switch (category.toLowerCase(Locale.ROOT)) {

            case "plastic":

                tvWasteDescription.setText(
                        "Plastic waste includes bottles, containers, packaging " +
                                "and other plastic materials."
                );

                tvDisposalBin.setText(
                        "Dry Waste / Recyclables. Bin colours vary by local municipal rules."
                );

                tvRecyclingInstructions.setText(
                        "Empty and rinse plastic containers. Separate recyclable " +
                                "plastic from contaminated or mixed-material waste. " +
                                "Follow your local collection guidelines."
                );

                tvReuseIdeas.setText(
                        "Reuse suitable containers for storage or organization. " +
                                "Avoid reusing containers that are unsafe for food."
                );

                break;

            case "glass":

                tvWasteDescription.setText(
                        "Glass waste includes bottles, jars and other glass items."
                );

                tvDisposalBin.setText(
                        "Glass Recycling Collection. Follow local municipal rules."
                );

                tvRecyclingInstructions.setText(
                        "Keep glass separate. Do not mix broken glass with loose " +
                                "recyclables. Wrap broken pieces securely and label " +
                                "them before disposal according to local rules."
                );

                tvReuseIdeas.setText(
                        "Reuse intact jars and bottles for storage or decoration."
                );

                break;

            case "metal":

                tvWasteDescription.setText(
                        "Metal waste includes cans, tins and other metal objects."
                );

                tvDisposalBin.setText(
                        "Dry Waste / Metal Recycling. Check local collection rules."
                );

                tvRecyclingInstructions.setText(
                        "Empty food and beverage cans. Separate metal items " +
                                "for collection by an authorized recycler. " +
                                "Handle sharp edges carefully."
                );

                tvReuseIdeas.setText(
                        "Reuse suitable metal containers for storage or craft projects."
                );

                break;

            case "paper":

                tvWasteDescription.setText(
                        "Paper waste includes newspapers, cardboard, notebooks " +
                                "and other paper products."
                );

                tvDisposalBin.setText(
                        "Dry Waste / Paper Recycling. Keep paper separate and dry."
                );

                tvRecyclingInstructions.setText(
                        "Keep paper dry and separate. Avoid mixing it with food, " +
                                "oil or other contaminants. Check local rules for " +
                                "coated or laminated paper."
                );

                tvReuseIdeas.setText(
                        "Reuse one-sided paper for notes and cardboard for packaging."
                );

                break;

            case "organic":

                tvWasteDescription.setText(
                        "Organic waste includes food scraps, fruit peels, " +
                                "vegetable waste and biodegradable material."
                );

                tvDisposalBin.setText(
                        "Wet Waste / Organic Waste. Follow local municipal rules."
                );

                tvRecyclingInstructions.setText(
                        "Keep organic waste separate from dry recyclables. " +
                                "Use a suitable composting facility where available. " +
                                "Do not add meat, dairy or other restricted items " +
                                "unless your composting system accepts them."
                );

                tvReuseIdeas.setText(
                        "Compost suitable food and garden waste to produce " +
                                "nutrient-rich compost."
                );

                break;

            case "textile":

                tvWasteDescription.setText(
                        "Textile waste includes clothes, fabric pieces, " +
                                "and other textile materials."
                );

                tvDisposalBin.setText(
                        "Textile Collection / Reuse. Keep textiles dry."
                );

                tvRecyclingInstructions.setText(
                        "Donate usable clothing. Keep damaged or unusable fabric " +
                                "separate and send it to an appropriate textile " +
                                "recycler where available."
                );

                tvReuseIdeas.setText(
                        "Reuse old fabric as cleaning cloths, bags or craft material."
                );

                break;

            default:

                tvWasteDescription.setText(
                        "The AI could not identify a supported waste category."
                );

                tvDisposalBin.setText(
                        "Check with your local waste collection service."
                );

                tvRecyclingInstructions.setText(
                        "Do not mix unknown materials with recyclable waste."
                );

                tvReuseIdeas.setText(
                        "Capture another clear image for a better classification."
                );

                break;
        }
    }

    // --------------------------------------------------
    // CHECK IMAGE URI
    // --------------------------------------------------

    private boolean isImageUriAvailable(Uri uri) {

        if (uri == null || !isAdded()) {
            return false;
        }

        try (InputStream inputStream = requireContext()
                .getContentResolver()
                .openInputStream(uri)) {

            return inputStream != null;

        } catch (Exception e) {
            return false;
        }
    }

    // --------------------------------------------------
    // RESET SCANNER
    // --------------------------------------------------

    private void resetScanner() {

        if (ivWastePreview == null || isAnalyzing) return;

        selectedImageUri = null;
        cameraImageUri = null;

        ivWastePreview.setImageDrawable(null);

        layoutPreviewPlaceholder.setVisibility(View.VISIBLE);

        btnAnalyzeWaste.setEnabled(false);
        btnAnalyzeWaste.setAlpha(0.5f);

        btnCamera.setEnabled(true);
        btnGallery.setEnabled(true);

        cardClassificationResult.setVisibility(View.GONE);
        cardWasteGuidance.setVisibility(View.GONE);
        cardAnalysisLoading.setVisibility(View.GONE);
        tvLowConfidence.setVisibility(View.GONE);
        btnScanAnother.setVisibility(View.GONE);

        Toast.makeText(
                requireContext(),
                "Ready to scan another waste item.",
                Toast.LENGTH_SHORT
        ).show();
    }

    // --------------------------------------------------
    // SAVE STATE
    // --------------------------------------------------

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {

        super.onSaveInstanceState(outState);

        if (selectedImageUri != null) {
            outState.putString(
                    "selected_image_uri",
                    selectedImageUri.toString()
            );
        }
    }

    // --------------------------------------------------
    // DESTROY VIEW
    // --------------------------------------------------

    @Override
    public void onDestroyView() {

        if (requestQueue != null) {
            requestQueue.cancelAll(request -> true);
            requestQueue = null;
        }

        if (imageExecutor != null) {
            imageExecutor.shutdownNow();
            imageExecutor = null;
        }

        super.onDestroyView();

        ivWastePreview = null;
        layoutPreviewPlaceholder = null;

        btnCamera = null;
        btnGallery = null;
        btnAnalyzeWaste = null;
        btnScanAnother = null;

        cardAnalysisLoading = null;
        cardClassificationResult = null;
        cardWasteGuidance = null;

        isAnalyzing = false;
    }
}