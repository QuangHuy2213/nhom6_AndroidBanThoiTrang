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
import com.example.fashionstoreapp.Model.Category;
import com.example.fashionstoreapp.R;

import java.util.ArrayList;
import java.util.List;

public class AdminCategoryAdapter extends RecyclerView.Adapter<AdminCategoryAdapter.ViewHolder> {
    private List<Category> categories;
    private final Context context;
    private final OnCategoryActionListener listener;

    public interface OnCategoryActionListener {
        void onEditCategory(Category category);
        void onDeleteCategory(Category category);
    }

    public AdminCategoryAdapter(List<Category> categories, Context context, OnCategoryActionListener listener) {
        this.categories = categories != null ? categories : new ArrayList<>();
        this.context = context;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.viewholder_admin_category, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Category category = categories.get(position);
        
        holder.tvCategoryName.setText(category.getCategory_Name());
        holder.tvCategoryId.setText("ID: " + category.getId());

        String imagePath = category.getCategory_Image();
        if (imagePath != null && !imagePath.isEmpty()) {
            try {
                java.io.File imageFile = new java.io.File(imagePath);
                if (imageFile.exists()) {
                    Glide.with(context)
                            .load(imageFile)
                            .centerCrop()
                            .into(holder.ivCategoryImage);
                } else if (imagePath.startsWith("http://") || imagePath.startsWith("https://")) {
                    Glide.with(context)
                            .load(imagePath)
                            .centerCrop()
                            .into(holder.ivCategoryImage);
                } else {
                    Glide.with(context)
                            .load(imagePath)
                            .centerCrop()
                            .into(holder.ivCategoryImage);
                }
            } catch (Exception e) {
                holder.ivCategoryImage.setImageResource(R.drawable.avartar_male_fashion);
            }
        } else {
            holder.ivCategoryImage.setImageResource(R.drawable.avartar_male_fashion);
        }
        
        holder.btnEdit.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEditCategory(category);
            }
        });
        
        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeleteCategory(category);
            }
        });
    }

    @Override
    public int getItemCount() {
        return categories != null ? categories.size() : 0;
    }

    public void updateCategories(List<Category> newCategories) {
        this.categories = newCategories != null ? newCategories : new ArrayList<>();
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivCategoryImage, btnEdit, btnDelete;
        TextView tvCategoryName, tvCategoryId;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivCategoryImage = itemView.findViewById(R.id.ivCategoryImage);
            tvCategoryName = itemView.findViewById(R.id.tvCategoryName);
            tvCategoryId = itemView.findViewById(R.id.tvCategoryId);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
