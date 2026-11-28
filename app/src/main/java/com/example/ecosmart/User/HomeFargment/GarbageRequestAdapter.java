
package com.example.ecosmart.User.HomeFargment;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ecosmart.R;

import java.util.List;
import java.util.Locale;

public class GarbageRequestAdapter extends RecyclerView.Adapter<GarbageRequestAdapter.RequestViewHolder> {

    private final List<GarbageRequestModel> requestList;

    public GarbageRequestAdapter(List<GarbageRequestModel> requestList) {
        this.requestList = requestList;
    }

    @NonNull
    @Override
    public RequestViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_garbage_request, parent, false);

        return new RequestViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull RequestViewHolder holder,
            int position
    ) {
        GarbageRequestModel request = requestList.get(position);

        holder.tvRequestId.setText("Request #" + request.getId());

        holder.tvWasteCategories.setText(
                safeText(request.getWasteCategories())
        );

        holder.tvQuantity.setText(
                "Quantity: " + safeText(request.getQuantity())
                        + " " + safeText(request.getQuantityUnit())
        );

        holder.tvPickupDate.setText(
                safeText(request.getPickupDate())
        );

        holder.tvPickupTime.setText(
                safeText(request.getPickupTime())
        );

        String address = safeText(request.getAddress())
                + ", " + safeText(request.getCity())
                + " - " + safeText(request.getPincode());

        holder.tvAddress.setText(address);

        if (request.getLandmark() != null
                && !request.getLandmark().trim().isEmpty()) {

            holder.tvLandmark.setVisibility(View.VISIBLE);
            holder.tvLandmark.setText(
                    "Landmark: " + request.getLandmark()
            );

        } else {
            holder.tvLandmark.setVisibility(View.GONE);
        }

        setStatusStyle(holder.tvRequestStatus, request.getStatus());
    }

    private String safeText(String value) {
        if (value == null || value.trim().isEmpty()) {
            return "Not available";
        }
        return value;
    }

    private void setStatusStyle(TextView textView, String status) {

        String value = status == null ? "Pending" : status.trim();

        textView.setText(value);

        int backgroundColor;
        int textColor;

        switch (value.toLowerCase(Locale.ROOT)) {

            case "approved":
                backgroundColor = Color.parseColor("#DCFCE7");
                textColor = Color.parseColor("#15803D");
                break;

            case "assigned":
                backgroundColor = Color.parseColor("#DBEAFE");
                textColor = Color.parseColor("#1D4ED8");
                break;

            case "on the way":
                backgroundColor = Color.parseColor("#EDE9FE");
                textColor = Color.parseColor("#6D28D9");
                break;

            case "collected":
                backgroundColor = Color.parseColor("#D1FAE5");
                textColor = Color.parseColor("#047857");
                break;

            case "rejected":
                backgroundColor = Color.parseColor("#FEE2E2");
                textColor = Color.parseColor("#B91C1C");
                break;

            case "cancelled":
                backgroundColor = Color.parseColor("#F1F5F9");
                textColor = Color.parseColor("#475569");
                break;

            default:
                backgroundColor = Color.parseColor("#FFF4D6");
                textColor = Color.parseColor("#9A6700");
                break;
        }

        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.RECTANGLE);
        drawable.setCornerRadius(40);
        drawable.setColor(backgroundColor);

        textView.setBackground(drawable);
        textView.setTextColor(textColor);
    }

    @Override
    public int getItemCount() {
        return requestList.size();
    }

    static class RequestViewHolder extends RecyclerView.ViewHolder {

        TextView tvRequestId;
        TextView tvRequestStatus;
        TextView tvWasteCategories;
        TextView tvQuantity;
        TextView tvPickupDate;
        TextView tvPickupTime;
        TextView tvAddress;
        TextView tvLandmark;

        public RequestViewHolder(@NonNull View itemView) {
            super(itemView);

            tvRequestId = itemView.findViewById(R.id.tvRequestId);
            tvRequestStatus = itemView.findViewById(R.id.tvRequestStatus);
            tvWasteCategories = itemView.findViewById(R.id.tvWasteCategories);
            tvQuantity = itemView.findViewById(R.id.tvQuantity);
            tvPickupDate = itemView.findViewById(R.id.tvPickupDate);
            tvPickupTime = itemView.findViewById(R.id.tvPickupTime);
            tvAddress = itemView.findViewById(R.id.tvAddress);
            tvLandmark = itemView.findViewById(R.id.tvLandmark);
        }
    }
}
