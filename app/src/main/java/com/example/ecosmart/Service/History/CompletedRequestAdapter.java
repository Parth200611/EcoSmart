
package com.example.ecosmart.Service.History;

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

public class CompletedRequestAdapter extends
        RecyclerView.Adapter<CompletedRequestAdapter.CompletedViewHolder> {

    private final List<CompletedRequestModel> requestList;

    public CompletedRequestAdapter(
            List<CompletedRequestModel> requestList
    ) {
        this.requestList = requestList;
    }

    @NonNull
    @Override
    public CompletedViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_completed_request, parent, false);

        return new CompletedViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull CompletedViewHolder holder,
            int position
    ) {

        CompletedRequestModel request = requestList.get(position);

        holder.tvRequestId.setText(
                "Request #" + request.getId()
        );

        holder.tvWaste.setText(
                safe(request.getWasteCategories(), "Waste")
        );

        holder.tvQuantity.setText(
                "Quantity: " + safe(request.getQuantity(), "0")
                        + " " + safe(request.getQuantityUnit(), "")
        );

        holder.tvDateTime.setText(
                safe(request.getPickupDate(), "Not provided")
                        + " | "
                        + safe(request.getPickupTime(), "Not provided")
        );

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

        holder.tvAddress.setText(
                fullAddress.isEmpty()
                        ? "Address not provided"
                        : fullAddress
        );

        String landmark = request.getLandmark();

        if (landmark == null || landmark.trim().isEmpty()) {
            holder.tvLandmark.setVisibility(View.GONE);
        } else {
            holder.tvLandmark.setVisibility(View.VISIBLE);
            holder.tvLandmark.setText("Landmark: " + landmark);
        }

        String instructions = request.getInstructions();

        if (instructions == null || instructions.trim().isEmpty()) {
            holder.tvInstructions.setVisibility(View.GONE);
        } else {
            holder.tvInstructions.setVisibility(View.VISIBLE);
            holder.tvInstructions.setText("Instructions: " + instructions);
        }

        // View pickup location
        if (isValidCoordinates(
                request.getLatitude(),
                request.getLongitude()
        )) {

            holder.btnViewMap.setVisibility(View.VISIBLE);

            holder.btnViewMap.setOnClickListener(v -> {

                openNavigation(
                        v,
                        request.getLatitude(),
                        request.getLongitude()
                );

            });

        } else {

            holder.btnViewMap.setVisibility(View.GONE);
        }
    }

    private void openNavigation(
            View view,
            String latitude,
            String longitude
    ) {

        try {

            double lat = Double.parseDouble(latitude);
            double lng = Double.parseDouble(longitude);

            Uri navigationUri = Uri.parse(
                    "google.navigation:q=" + lat + "," + lng + "&mode=d"
            );

            Intent intent = new Intent(
                    Intent.ACTION_VIEW,
                    navigationUri
            );

            intent.setPackage("com.google.android.apps.maps");

            try {

                view.getContext().startActivity(intent);

            } catch (Exception e) {

                Uri fallbackUri = Uri.parse(
                        "https://www.google.com/maps/dir/?api=1"
                                + "&destination=" + lat + "," + lng
                                + "&travelmode=driving"
                );

                Intent fallbackIntent = new Intent(
                        Intent.ACTION_VIEW,
                        fallbackUri
                );

                view.getContext().startActivity(fallbackIntent);
            }

        } catch (Exception e) {

            Toast.makeText(
                    view.getContext(),
                    "Unable to open Google Maps",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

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

    private String safe(String value, String fallback) {

        return value == null || value.trim().isEmpty()
                ? fallback : value;
    }

    @Override
    public int getItemCount() {
        return requestList.size();
    }

    public static class CompletedViewHolder
            extends RecyclerView.ViewHolder {

        TextView tvRequestId;
        TextView tvWaste;
        TextView tvQuantity;
        TextView tvDateTime;
        TextView tvAddress;
        TextView tvLandmark;
        TextView tvInstructions;

        MaterialButton btnViewMap;

        public CompletedViewHolder(@NonNull View itemView) {

            super(itemView);

            tvRequestId = itemView.findViewById(
                    R.id.tvCompletedRequestId
            );

            tvWaste = itemView.findViewById(
                    R.id.tvCompletedWaste
            );

            tvQuantity = itemView.findViewById(
                    R.id.tvCompletedQuantity
            );

            tvDateTime = itemView.findViewById(
                    R.id.tvCompletedDateTime
            );

            tvAddress = itemView.findViewById(
                    R.id.tvCompletedAddress
            );

            tvLandmark = itemView.findViewById(
                    R.id.tvCompletedLandmark
            );

            tvInstructions = itemView.findViewById(
                    R.id.tvCompletedInstructions
            );

            btnViewMap = itemView.findViewById(
                    R.id.btnCompletedViewMap
            );
        }
    }
}
