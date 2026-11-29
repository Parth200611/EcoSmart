
package com.example.ecosmart.Service.Request;

import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ecosmart.R;
import com.google.android.material.button.MaterialButton;

import java.util.List;

public class ServiceRequestAdapter
        extends RecyclerView.Adapter<ServiceRequestAdapter.RequestViewHolder> {

    public interface OnCollectedClickListener {
        void onCollectedClick(ServiceRequestModel request);
    }

    private final List<ServiceRequestModel> requestList;
    private final OnCollectedClickListener listener;

    public ServiceRequestAdapter(
            List<ServiceRequestModel> requestList,
            OnCollectedClickListener listener
    ) {
        this.requestList = requestList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public RequestViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_service_request, parent, false);

        return new RequestViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull RequestViewHolder holder,
            int position
    ) {

        ServiceRequestModel request = requestList.get(position);

        // Request ID
        holder.tvRequestId.setText("Request #" + request.getId());

        // Waste category
        holder.tvWasteCategory.setText(
                safe(request.getWasteCategories(), "Waste")
        );

        // Quantity
        holder.tvQuantity.setText(
                "Quantity: " + safe(request.getQuantity(), "0")
                        + " " + safe(request.getQuantityUnit(), "")
        );

        // Pickup date and time
        holder.tvPickupDateTime.setText(
                safe(request.getPickupDate(), "Not provided")
                        + " | "
                        + safe(request.getPickupTime(), "Not provided")
        );

        // Full address
        String address = safe(request.getAddress(), "");
        String city = safe(request.getCity(), "");
        String pincode = safe(request.getPincode(), "");

        String fullAddress = address;

        if (!city.isEmpty()) {
            fullAddress += (fullAddress.isEmpty() ? "" : ", ") + city;
        }

        if (!pincode.isEmpty()) {
            fullAddress += (fullAddress.isEmpty() ? "" : " - ") + pincode;
        }

        holder.tvRequestAddress.setText(
                fullAddress.isEmpty()
                        ? "Address not provided"
                        : fullAddress
        );

        // Landmark
        String landmark = request.getLandmark();

        if (landmark == null || landmark.trim().isEmpty()) {
            holder.tvLandmark.setVisibility(View.GONE);
        } else {
            holder.tvLandmark.setVisibility(View.VISIBLE);
            holder.tvLandmark.setText("Landmark: " + landmark);
        }

        // Instructions
        String instructions = request.getInstructions();

        if (instructions == null || instructions.trim().isEmpty()) {
            holder.tvInstructions.setVisibility(View.GONE);
        } else {
            holder.tvInstructions.setVisibility(View.VISIBLE);
            holder.tvInstructions.setText("Instructions: " + instructions);
        }

        // Request status
        String status = safe(request.getStatus(), "Pending");

        holder.tvRequestStatus.setText(status);

        if ("Collected".equalsIgnoreCase(status)) {

            holder.tvRequestStatus.setBackgroundResource(
                    R.drawable.bg_profile_status
            );

            holder.tvRequestStatus.setTextColor(0xFF166534);

            holder.btnCollected.setVisibility(View.GONE);

        } else {

            holder.tvRequestStatus.setBackgroundResource(
                    R.drawable.bg_profile_status
            );

            holder.tvRequestStatus.setTextColor(0xFF92400E);

            if ("Pending".equalsIgnoreCase(status)) {

                holder.btnCollected.setVisibility(View.VISIBLE);
                holder.btnCollected.setEnabled(true);
                holder.btnCollected.setText("Mark as Collected");

                holder.btnCollected.setOnClickListener(v -> {

                    if (listener != null) {
                        listener.onCollectedClick(request);
                    }

                });

            } else {

                holder.btnCollected.setVisibility(View.GONE);
            }
        }

        // ------------------------------------------
        // VIEW MAP AND START NAVIGATION
        // ------------------------------------------

        holder.btnViewMap.setOnClickListener(v -> {

            openGoogleMapsNavigation(
                    v,
                    request.getLatitude(),
                    request.getLongitude()
            );

        });

        // Hide map button if coordinates are missing or invalid
        if (isValidCoordinates(
                request.getLatitude(),
                request.getLongitude()
        )) {

            holder.btnViewMap.setVisibility(View.VISIBLE);

        } else {

            holder.btnViewMap.setVisibility(View.GONE);
        }
    }

    // ------------------------------------------
    // GOOGLE MAPS NAVIGATION
    // ------------------------------------------

    private void openGoogleMapsNavigation(
            View view,
            String latitude,
            String longitude
    ) {

        try {

            double lat = Double.parseDouble(latitude);
            double lng = Double.parseDouble(longitude);

            if (lat < -90 || lat > 90 || lng < -180 || lng > 180) {

                Toast.makeText(
                        view.getContext(),
                        "Invalid pickup location",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            // Google Maps navigation destination
            Uri navigationUri = Uri.parse(
                    "google.navigation:q=" + lat + "," + lng + "&mode=d"
            );

            Intent navigationIntent = new Intent(
                    Intent.ACTION_VIEW,
                    navigationUri
            );

            navigationIntent.setPackage("com.google.android.apps.maps");

            try {

                // Start turn-by-turn navigation in Google Maps
                view.getContext().startActivity(navigationIntent);

            } catch (Exception e) {

                // Fallback: Open Google Maps directions in a browser
                Uri directionsUri = Uri.parse(
                        "https://www.google.com/maps/dir/?api=1"
                                + "&destination=" + lat + "," + lng
                                + "&travelmode=driving"
                );

                Intent browserIntent = new Intent(
                        Intent.ACTION_VIEW,
                        directionsUri
                );

                view.getContext().startActivity(browserIntent);
            }

        } catch (Exception e) {

            Toast.makeText(
                    view.getContext(),
                    "Unable to open navigation",
                    Toast.LENGTH_SHORT
            ).show();

            e.printStackTrace();
        }
    }

    // ------------------------------------------
    // VALIDATE LATITUDE AND LONGITUDE
    // ------------------------------------------

    private boolean isValidCoordinates(
            String latitude,
            String longitude
    ) {

        try {

            if (latitude == null || longitude == null
                    || latitude.trim().isEmpty()
                    || longitude.trim().isEmpty()) {

                return false;
            }

            double lat = Double.parseDouble(latitude);
            double lng = Double.parseDouble(longitude);

            return lat >= -90 && lat <= 90
                    && lng >= -180 && lng <= 180;

        } catch (Exception e) {

            return false;
        }
    }

    // ------------------------------------------
    // SAFE STRING
    // ------------------------------------------

    private String safe(String value, String fallback) {

        return value == null || value.trim().isEmpty()
                ? fallback : value;
    }

    @Override
    public int getItemCount() {
        return requestList.size();
    }

    // ------------------------------------------
    // VIEW HOLDER
    // ------------------------------------------

    public static class RequestViewHolder
            extends RecyclerView.ViewHolder {

        TextView tvRequestId, tvRequestStatus;
        TextView tvWasteCategory, tvQuantity;
        TextView tvPickupDateTime, tvRequestAddress;
        TextView tvLandmark, tvInstructions;

        MaterialButton btnCollected;
        MaterialButton btnViewMap;

        public RequestViewHolder(@NonNull View itemView) {

            super(itemView);

            tvRequestId = itemView.findViewById(R.id.tvRequestId);
            tvRequestStatus = itemView.findViewById(R.id.tvRequestStatus);

            tvWasteCategory = itemView.findViewById(R.id.tvWasteCategory);
            tvQuantity = itemView.findViewById(R.id.tvQuantity);

            tvPickupDateTime = itemView.findViewById(R.id.tvPickupDateTime);
            tvRequestAddress = itemView.findViewById(R.id.tvRequestAddress);

            tvLandmark = itemView.findViewById(R.id.tvLandmark);
            tvInstructions = itemView.findViewById(R.id.tvInstructions);

            btnCollected = itemView.findViewById(R.id.btnCollected);
            btnViewMap = itemView.findViewById(R.id.btnViewMap);
        }
    }
}
