package com.example.fashionstoreapp.Adapter;

import static java.lang.Integer.parseInt;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.request.RequestOptions;
import com.example.fashionstoreapp.Activity.ShowDetailActivity;
import com.example.fashionstoreapp.Database.DatabaseHelper;
import com.example.fashionstoreapp.Model.Product;
import com.example.fashionstoreapp.Model.User;
import com.example.fashionstoreapp.R;
import com.example.fashionstoreapp.Somethings.ObjectSharedPreferences;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ViewHolder> {
    List<Product> Products;
    Context context;
    private final DatabaseHelper databaseHelper;

    public ProductAdapter(List<Product> products, Context context) {
        this.Products = products;
        this.context = context;
        this.databaseHelper = new DatabaseHelper(context);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View inflate = LayoutInflater.from(parent.getContext()).inflate(R.layout.viewholder_products, parent, false);
        return new ViewHolder(inflate);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Product product = Products.get(position);

        holder.title.setText(product.getProduct_Name());

        Locale localeEN = new Locale("en", "EN");
        NumberFormat en = NumberFormat.getInstance(localeEN);
        holder.fee.setText(en.format(product.getPrice()));

        // Load ảnh từ file path hoặc URL
        if (product.getProductImage() != null && !product.getProductImage().isEmpty()) {
            String imagePath = product.getProductImage().get(0).getUrl_Image();
            if (imagePath != null && !imagePath.isEmpty()) {
                try {
                    java.io.File imageFile = new java.io.File(imagePath);
                    if (imageFile.exists()) {
                        // Load from file path
                        Glide.with(holder.itemView.getContext())
                                .load(imageFile)
                                .apply(new RequestOptions()
                                        .diskCacheStrategy(DiskCacheStrategy.ALL)
                                        .centerCrop()
                                        .error(android.R.drawable.ic_menu_gallery))
                                .into(holder.pic);
                    } else if (imagePath.startsWith("http://") || imagePath.startsWith("https://")) {
                        // Load from URL
                        Glide.with(holder.itemView.getContext())
                                .load(imagePath)
                                .apply(new RequestOptions()
                                        .diskCacheStrategy(DiskCacheStrategy.ALL)
                                        .centerCrop()
                                        .timeout(10000)
                                        .error(android.R.drawable.ic_menu_gallery))
                                .into(holder.pic);
                    } else {
                        // Try to load as URI string
                        Glide.with(holder.itemView.getContext())
                                .load(imagePath)
                                .apply(new RequestOptions()
                                        .diskCacheStrategy(DiskCacheStrategy.ALL)
                                        .centerCrop()
                                        .error(android.R.drawable.ic_menu_gallery))
                                .into(holder.pic);
                    }
                } catch (Exception e) {
                    // Fallback to default image on error
                    holder.pic.setImageResource(android.R.drawable.ic_menu_gallery);
                }
            } else {
                holder.pic.setImageResource(android.R.drawable.ic_menu_gallery);
            }
        } else {
            holder.pic.setImageResource(android.R.drawable.ic_menu_gallery);
        }

        holder.addBtn.setOnClickListener(v -> {
            User user = ObjectSharedPreferences.getSavedObjectFromPreference(
                    context, "User", "MODE_PRIVATE", User.class);

            boolean ok = databaseHelper.addToCart(user.getId(), product.getId(), 1);
            if (ok) {
                Toast.makeText(context.getApplicationContext(), "Thêm vào giỏ thành công", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(context.getApplicationContext(), "Thêm vào giỏ thất bại", Toast.LENGTH_SHORT).show();
            }
        });

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(holder.itemView.getContext(), ShowDetailActivity.class);
            intent.putExtra("product", product);
            holder.itemView.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return Products.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView title, fee;
        ImageView pic;
        ImageView addBtn;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.title);
            pic = itemView.findViewById(R.id.ivImage);
            fee = itemView.findViewById(R.id.fee);
            addBtn = itemView.findViewById(R.id.addBtn);
        }
    }
}
