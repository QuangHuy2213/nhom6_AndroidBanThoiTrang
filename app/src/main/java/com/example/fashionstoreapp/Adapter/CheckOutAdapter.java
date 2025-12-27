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
import com.example.fashionstoreapp.Model.Cart;
import com.example.fashionstoreapp.R;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class CheckOutAdapter extends RecyclerView.Adapter<CheckOutAdapter.ViewHolder> {
    private List<Cart> listCart;
    private Context context;

    public CheckOutAdapter(List<Cart> listCart, Context context) {
        this.listCart = listCart;
        this.context = context;
    }

    @NonNull
    @Override
    public CheckOutAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View inflate = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.viewholder_checkout_item, parent, false);
        return new CheckOutAdapter.ViewHolder(inflate);
    }

    @Override
    public void onBindViewHolder(@NonNull CheckOutAdapter.ViewHolder holder, int position) {
        Cart cart = listCart.get(position);
        Locale localeEN = new Locale("en", "EN");
        NumberFormat en = NumberFormat.getInstance(localeEN);


        String imageUrl = null;
        if (cart.getProduct() != null
                && cart.getProduct().getProductImage() != null
                && !cart.getProduct().getProductImage().isEmpty()) {
            imageUrl = cart.getProduct().getProductImage().get(0).getUrl_Image();
        }

        Glide.with(holder.itemView.getContext())
                .load(imageUrl)
                .placeholder(R.drawable.no_image)
                .error(R.drawable.no_image)
                .into(holder.ivProductImage);

        if (cart.getProduct() != null) {
            holder.tvProductName.setText(cart.getProduct().getProduct_Name());
            holder.tvProductPrice.setText(en.format(cart.getProduct().getPrice()));
            holder.tvCount.setText(String.valueOf(cart.getCount()));
            holder.tvTotalPrice.setText(en.format(cart.getCount() * cart.getProduct().getPrice()));
        }
    }

    @Override
    public int getItemCount() {
        return listCart != null ? listCart.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivProductImage;
        TextView tvProductName, tvProductPrice, tvCount, tvTotalPrice;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivProductImage = itemView.findViewById(R.id.ivProductImage);
            tvProductName = itemView.findViewById(R.id.tvProductName);
            tvProductPrice = itemView.findViewById(R.id.tvProductPrice);
            tvCount = itemView.findViewById(R.id.tvCount);
            tvTotalPrice = itemView.findViewById(R.id.tvTotalPrice);
        }
    }
}
