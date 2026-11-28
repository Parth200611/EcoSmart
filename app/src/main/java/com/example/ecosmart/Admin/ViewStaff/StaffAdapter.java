
package com.example.ecosmart.Admin.ViewStaff;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.ecosmart.R;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class StaffAdapter extends RecyclerView.Adapter<StaffAdapter.StaffViewHolder> {

    private final Context context;
    private final List<StaffModel> staffList;
    private final OnRemoveClickListener listener;

    public interface OnRemoveClickListener {
        void onRemoveClick(StaffModel staff);
    }

    public StaffAdapter(
            Context context,
            List<StaffModel> staffList,
            OnRemoveClickListener listener
    ) {
        this.context = context;
        this.staffList = new ArrayList<>(staffList);
        this.listener = listener;
    }

    @NonNull
    @Override
    public StaffViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_all_staff, parent, false);

        return new StaffViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull StaffViewHolder holder,
            int position
    ) {
        StaffModel staff = staffList.get(position);

        holder.tvName.setText(staff.getFullName());
        holder.tvEmployeeId.setText(
                "Employee ID: " + valueOrDash(staff.getEmployeeId())
        );
        holder.tvMobile.setText(
                "Mobile: " + valueOrDash(staff.getMobile())
        );
        holder.tvEmail.setText(
                "Email: " + valueOrDash(staff.getEmail())
        );
        holder.tvLocation.setText(
                "Location: " + valueOrDash(staff.getCity()) +
                        ", " + valueOrDash(staff.getState())
        );
        holder.tvJoiningDate.setText(
                "Joining Date: " + valueOrDash(staff.getJoiningDate())
        );
        holder.tvGender.setText(
                "Gender: " + valueOrDash(staff.getGender())
        );

        String status = staff.getAccountStatus() == null
                ? "Active" : staff.getAccountStatus();

        holder.tvStatus.setText(status);

        GradientDrawable badge = new GradientDrawable();
        badge.setCornerRadius(30f);

        if ("Blocked".equalsIgnoreCase(status)) {
            badge.setColor(Color.parseColor("#FFF0EF"));
            holder.tvStatus.setTextColor(Color.parseColor("#DC4545"));
        } else {
            badge.setColor(Color.parseColor("#E8F8EF"));
            holder.tvStatus.setTextColor(Color.parseColor("#159653"));
        }

        holder.tvStatus.setBackground(badge);

        String photo = staff.getProfilePhoto();

        if (photo != null && !photo.trim().isEmpty()) {

            String imageUrl = photo.startsWith("http")
                    ? photo
                    : com.example.ecosmart.Comman.URLS.urls + photo;

            Glide.with(context)
                    .load(imageUrl)
                    .placeholder(R.drawable.applogo)
                    .error(android.R.drawable.ic_menu_myplaces)
                    .centerCrop()
                    .into(holder.ivPhoto);

        } else {
            holder.ivPhoto.setImageResource(
                    android.R.drawable.ic_menu_myplaces
            );
        }

        holder.btnRemove.setOnClickListener(v -> {
            if (listener != null) {
                listener.onRemoveClick(staff);
            }
        });
    }

    private String valueOrDash(String value) {
        if (value == null || value.trim().isEmpty()) {
            return "Not provided";
        }
        return value;
    }

    public void updateList(List<StaffModel> newList) {
        staffList.clear();
        staffList.addAll(newList);
        notifyDataSetChanged();
    }

    @Override
    public int getItemCount() {
        return staffList.size();
    }

    static class StaffViewHolder extends RecyclerView.ViewHolder {

        ImageView ivPhoto;
        TextView tvName, tvEmployeeId, tvMobile, tvStatus;
        TextView tvEmail, tvLocation, tvJoiningDate, tvGender;
        MaterialButton btnRemove;

        public StaffViewHolder(@NonNull View itemView) {
            super(itemView);

            ivPhoto = itemView.findViewById(R.id.ivStaffPhoto);
            tvName = itemView.findViewById(R.id.tvStaffName);
            tvEmployeeId = itemView.findViewById(R.id.tvEmployeeId);
            tvMobile = itemView.findViewById(R.id.tvStaffMobile);
            tvStatus = itemView.findViewById(R.id.tvStaffStatus);
            tvEmail = itemView.findViewById(R.id.tvStaffEmail);
            tvLocation = itemView.findViewById(R.id.tvStaffLocation);
            tvJoiningDate = itemView.findViewById(R.id.tvStaffJoiningDate);
            tvGender = itemView.findViewById(R.id.tvStaffGender);
            btnRemove = itemView.findViewById(R.id.btnRemoveStaff);
        }
    }
}
