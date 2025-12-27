package com.example.fashionstoreapp.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fashionstoreapp.Model.Product;
import com.bumptech.glide.Glide;
import com.example.fashionstoreapp.R;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class AdminProductAdapter extends RecyclerView.Adapter<AdminProductAdapter.ViewHolder> {
    private List<Product> products;
    private Context context;
    private OnProductActionListener listener;

    public interface OnProductActionListener {
        void onEditProduct(Product product);
        void onDeleteProduct(Product product);
    }

    public AdminProductAdapter(List<Product> products, Context context, OnProductActionListener listener) {
        this.products = products;
        this.context = context;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.viewholder_admin_product, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Product product = products.get(position);
        
        holder.tvProductName.setText(product.getProduct_Name());
        holder.tvProductQuantity.setText("Quantity: " + product.getQuantity());
        holder.tvProductSold.setText("Sold: " + product.getSold());
        

        Locale localeEN = new Locale("en", "EN");
        NumberFormat en = NumberFormat.getInstance(localeEN);
        holder.tvProductPrice.setText(en.format(product.getPrice()) + " VND");


        try {
            if (product.getProductImage() != null && !product.getProductImage().isEmpty()) {
                String imagePath = product.getProductImage().get(0).getUrl_Image();
                if (imagePath != null && !imagePath.isEmpty()) {
                    java.io.File imageFile = new java.io.File(imagePath);
                    if (imageFile.exists()) {

                        Glide.with(context).load(imageFile).into(holder.ivProductImage);
                    } else if (imagePath.startsWith("http://") || imagePath.startsWith("https://")) {

                        Glide.with(context).load(imagePath).into(holder.ivProductImage);
                    } else {

                        Glide.with(context).load(imagePath).into(holder.ivProductImage);
                    }
                } else {
                    holder.ivProductImage.setImageResource(R.drawable.no_image);
                }
            } else {
                holder.ivProductImage.setImageResource(R.drawable.no_image);
            }
        } catch (Exception e) {
            holder.ivProductImage.setImageResource(R.drawable.no_image);
        }
        
        holder.btnEdit.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEditProduct(product);
            }
        });
        
        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeleteProduct(product);
            }
        });
    }

    @Override
    public int getItemCount() {
        return products.size();
    }

    public void updateProducts(List<Product> newProducts) {
        this.products = newProducts;
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivProductImage, btnEdit, btnDelete;
        TextView tvProductName, tvProductPrice, tvProductQuantity, tvProductSold;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivProductImage = itemView.findViewById(R.id.ivProductImage);
            tvProductName = itemView.findViewById(R.id.tvProductName);
            tvProductPrice = itemView.findViewById(R.id.tvProductPrice);
            tvProductQuantity = itemView.findViewById(R.id.tvProductQuantity);
            tvProductSold = itemView.findViewById(R.id.tvProductSold);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
