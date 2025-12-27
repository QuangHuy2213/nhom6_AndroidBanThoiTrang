package com.example.fashionstoreapp.Adapter;

import static java.lang.Integer.parseInt;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.fashionstoreapp.Activity.ShowDetailActivity;
import com.example.fashionstoreapp.Database.DatabaseHelper;
import com.example.fashionstoreapp.Interface.CartItemInterface;
import com.example.fashionstoreapp.Model.Cart;
import com.example.fashionstoreapp.Model.User;
import com.example.fashionstoreapp.R;
import com.example.fashionstoreapp.Somethings.ObjectSharedPreferences;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.ViewHolder>{

    final CartItemInterface cartItemInterface;
    List<Cart> carts;
    Context context;

    private final DatabaseHelper databaseHelper;

    public CartAdapter(CartItemInterface cartItemInterface, List<Cart> carts, Context context) {
        this.cartItemInterface = cartItemInterface;
        this.carts = carts;
        this.context = context;
        this.databaseHelper = new DatabaseHelper(context);
    }

    @NonNull
    @Override
    public CartAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View inflate = LayoutInflater.from(parent.getContext()).inflate(R.layout.viewholder_cart, parent, false);
        return new CartAdapter.ViewHolder(inflate);
    }

    @Override
    public void onBindViewHolder(@NonNull CartAdapter.ViewHolder holder, int position) {
        Cart cart = carts.get(position);
        User user = ObjectSharedPreferences.getSavedObjectFromPreference(context, "User", "MODE_PRIVATE", User.class);
        holder.tvCount.setText(String.valueOf(carts.get(position).getCount()));
        holder.tvProductName.setText(cart.getProduct().getProduct_Name());
        Locale localeEN = new Locale("en", "EN");
        NumberFormat en = NumberFormat.getInstance(localeEN);
        holder.tvPrice.setText(en.format(cart.getProduct().getPrice()));
        holder.tvTotalPrice.setText(en.format(cart.getProduct().getPrice() * cart.getCount()));
        

        if (cart.getProduct().getProductImage() != null && !cart.getProduct().getProductImage().isEmpty()) {
            String imagePath = cart.getProduct().getProductImage().get(0).getUrl_Image();
            if (imagePath != null && !imagePath.isEmpty()) {
                try {
                    java.io.File imageFile = new java.io.File(imagePath);
                    if (imageFile.exists()) {

                        Glide.with(holder.itemView.getContext())
                                .load(imageFile)
                                .centerCrop()
                                .error(android.R.drawable.ic_menu_gallery)
                                .into(holder.ivImage);
                    } else if (imagePath.startsWith("http://") || imagePath.startsWith("https://")) {

                        Glide.with(holder.itemView.getContext())
                                .load(imagePath)
                                .centerCrop()
                                .error(android.R.drawable.ic_menu_gallery)
                                .into(holder.ivImage);
                    } else {

                        Glide.with(holder.itemView.getContext())
                                .load(imagePath)
                                .centerCrop()
                                .error(android.R.drawable.ic_menu_gallery)
                                .into(holder.ivImage);
                    }
                } catch (Exception e) {

                    holder.ivImage.setImageResource(android.R.drawable.ic_menu_gallery);
                }
            } else {
                holder.ivImage.setImageResource(android.R.drawable.ic_menu_gallery);
            }
        } else {
            holder.ivImage.setImageResource(android.R.drawable.ic_menu_gallery);
        }
        holder.layout_delete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int price = parseInt(holder.tvTotalPrice.getText().toString().replace(",","")) * (-1);
                boolean ok = databaseHelper.deleteCart(cart.getId());
                if (ok) {
                    cartItemInterface.onClickUpdatePrice(price);
                    notifyItemRemoved(holder.getAdapterPosition());
                    carts.remove(cart);
                }
            }

        });

        holder.ivImage.setOnClickListener(v ->{
            Intent intent = new Intent(holder.itemView.getContext(), ShowDetailActivity.class);
            intent.putExtra("product", cart.getProduct());
            holder.itemView.getContext().startActivity(intent);
        });

        holder.ivPlus.setOnClickListener(v -> {
            if (cart.getCount()<cart.getProduct().getQuantity()){
                boolean ok = databaseHelper.addToCart(user.getId(), cart.getProduct().getId(), 1);
                if (ok) {
                    cart.setCount(cart.getCount()+1);
                    int price = cart.getProduct().getPrice();
                    holder.tvCount.setText(parseInt(holder.tvCount.getText().toString())+1+"");
                    holder.tvTotalPrice.setText(en.format(price * parseInt(holder.tvCount.getText().toString())));
                    cartItemInterface.onClickUpdatePrice(price);
                }
            }
        });

        holder.ivMinus.setOnClickListener(v -> {
            if (cart.getCount()>1){
                boolean ok = databaseHelper.addToCart(user.getId(), cart.getProduct().getId(), -1);
                if (ok) {
                    cart.setCount(cart.getCount()-1);
                    int price = cart.getProduct().getPrice();
                    holder.tvCount.setText(parseInt(holder.tvCount.getText().toString())-1+"");
                    holder.tvTotalPrice.setText(en.format(price * parseInt(holder.tvCount.getText().toString())));
                    cartItemInterface.onClickUpdatePrice(price*-1);
                }
            }
        });
    }


    @Override
    public int getItemCount() {
        return carts.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTotalPrice, tvPrice, tvProductName, tvCount;
        ImageView ivImage, ivPlus, ivMinus;

        ConstraintLayout layout_delete;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            layout_delete = itemView.findViewById(R.id.layout_delete);
            tvTotalPrice = itemView.findViewById(R.id.tvTotalPrice);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            tvProductName = itemView.findViewById(R.id.tvProductName);
            tvCount = itemView.findViewById(R.id.tvCount);
            ivImage = itemView.findViewById(R.id.ivImage);
            ivPlus = itemView.findViewById(R.id.ivPlus);
            ivMinus = itemView.findViewById(R.id.ivMinus);
        }
    }
}
