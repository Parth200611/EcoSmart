package com.example.ecosmart.Admin.AddStaff;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;


import com.example.ecosmart.R;
import com.google.android.material.button.MaterialButton;

import java.util.List;

public class AdminUserAdapter extends RecyclerView.Adapter<AdminUserAdapter.UserViewHolder> {

    public interface OnRemoveClickListener {
        void onRemoveClick(AdminUserModel user);
    }

    private final List<AdminUserModel> userList;
    private final OnRemoveClickListener listener;

    public AdminUserAdapter(List<AdminUserModel> userList,
                            OnRemoveClickListener listener) {
        this.userList = userList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_admin_user, parent, false);

        return new UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {

        AdminUserModel user = userList.get(position);

        holder.tvUserName.setText(user.getFullName());
        holder.tvUserEmail.setText(user.getEmail());
        holder.tvUserMobile.setText("Mobile: " + user.getMobile());

        String location = user.getCity();

        if (location == null || location.trim().isEmpty()) {
            location = "";
        }

        if (user.getState() != null && !user.getState().trim().isEmpty()) {
            if (!location.isEmpty()) {
                location += ", ";
            }
            location += user.getState();
        }

        if (location.isEmpty()) {
            location = "Location not provided";
        }

        holder.tvUserLocation.setText(location);
        holder.tvUserId.setText("User ID: #" + user.getId());

        String name = user.getFullName();

        if (name != null && !name.trim().isEmpty()) {
            holder.tvUserInitial.setText(
                    name.trim().substring(0, 1).toUpperCase()
            );
        } else {
            holder.tvUserInitial.setText("U");
        }

        boolean isBlocked = "Blocked".equalsIgnoreCase(user.getAccountStatus());

        holder.tvUserStatus.setText(isBlocked ? "Blocked" : "Active");

        if (isBlocked) {
            holder.tvUserStatus.setTextColor(0xFFB91C1C);
            holder.tvUserStatus.setBackgroundResource(R.drawable.bg_profile_status);
            holder.btnRemoveUser.setText("Blocked");
            holder.btnRemoveUser.setEnabled(false);
            holder.btnRemoveUser.setAlpha(0.6f);
        } else {
            holder.tvUserStatus.setTextColor(0xFF15803D);
            holder.btnRemoveUser.setText("Remove User");
            holder.btnRemoveUser.setEnabled(true);
            holder.btnRemoveUser.setAlpha(1f);

            holder.btnRemoveUser.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onRemoveClick(user);
                }
            });
        }
    }

    @Override
    public int getItemCount() {
        return userList.size();
    }

    public void removeUser(AdminUserModel user) {
        int position = userList.indexOf(user);

        if (position != -1) {
            userList.remove(position);
            notifyItemRemoved(position);
        }
    }

    static class UserViewHolder extends RecyclerView.ViewHolder {

        TextView tvUserInitial, tvUserName, tvUserEmail;
        TextView tvUserMobile, tvUserLocation, tvUserId, tvUserStatus;
        MaterialButton btnRemoveUser;

        public UserViewHolder(@NonNull View itemView) {
            super(itemView);

            tvUserInitial = itemView.findViewById(R.id.tvUserInitial);
            tvUserName = itemView.findViewById(R.id.tvUserName);
            tvUserEmail = itemView.findViewById(R.id.tvUserEmail);
            tvUserMobile = itemView.findViewById(R.id.tvUserMobile);
            tvUserLocation = itemView.findViewById(R.id.tvUserLocation);
            tvUserId = itemView.findViewById(R.id.tvUserId);
            tvUserStatus = itemView.findViewById(R.id.tvUserStatus);
            btnRemoveUser = itemView.findViewById(R.id.btnRemoveUser);
        }
    }
}
