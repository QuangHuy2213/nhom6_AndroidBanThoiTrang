package com.example.fashionstoreapp.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.fashionstoreapp.Model.User;
import com.example.fashionstoreapp.R;

import java.util.List;

public class AdminUserAdapter extends RecyclerView.Adapter<AdminUserAdapter.ViewHolder> {
    private List<User> users;
    private Context context;
    private OnUserActionListener listener;

    public interface OnUserActionListener {
        void onEditUser(User user);
        void onDeleteUser(User user);
    }

    public AdminUserAdapter(List<User> users, Context context, OnUserActionListener listener) {
        this.users = users;
        this.context = context;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.viewholder_admin_user, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        User user = users.get(position);
        
        holder.tvUserName.setText(user.getUser_Name());
        holder.tvUserEmail.setText(user.getEmail());
        holder.tvUserRole.setText("Role: " + (user.getRole() != null ? user.getRole() : "user"));
        holder.tvUserPhone.setText("Phone: " + (user.getPhone_Number() != null ? user.getPhone_Number() : "N/A"));
        

        if (user.getAvatar() != null && !user.getAvatar().isEmpty()) {
            try {
                java.io.File avatarFile = new java.io.File(user.getAvatar());
                if (avatarFile.exists()) {

                    Glide.with(context)
                            .load(avatarFile)
                            .centerCrop()
                            .into(holder.ivUserAvatar);
                } else if (user.getAvatar().startsWith("http://") || user.getAvatar().startsWith("https://")) {

                    Glide.with(context)
                            .load(user.getAvatar())
                            .centerCrop()
                            .into(holder.ivUserAvatar);
                } else {

                    try {
                        int avatarResId = Integer.parseInt(user.getAvatar());
                        Glide.with(context).load(avatarResId).into(holder.ivUserAvatar);
                    } catch (NumberFormatException e) {
                        Glide.with(context).load(user.getAvatar()).into(holder.ivUserAvatar);
                    }
                }
            } catch (Exception e) {
                holder.ivUserAvatar.setImageResource(R.drawable.icon_user);
            }
        } else {
            holder.ivUserAvatar.setImageResource(R.drawable.icon_user);
        }
        
        holder.btnEdit.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEditUser(user);
            }
        });
        
        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeleteUser(user);
            }
        });
    }

    @Override
    public int getItemCount() {
        return users.size();
    }

    public void updateUsers(List<User> newUsers) {
        this.users = newUsers;
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivUserAvatar, btnEdit, btnDelete;
        TextView tvUserName, tvUserEmail, tvUserRole, tvUserPhone;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivUserAvatar = itemView.findViewById(R.id.ivUserAvatar);
            tvUserName = itemView.findViewById(R.id.tvUserName);
            tvUserEmail = itemView.findViewById(R.id.tvUserEmail);
            tvUserRole = itemView.findViewById(R.id.tvUserRole);
            tvUserPhone = itemView.findViewById(R.id.tvUserPhone);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
