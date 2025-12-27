package com.example.fashionstoreapp.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fashionstoreapp.Model.Order;
import com.example.fashionstoreapp.Model.Order_Item;
import com.example.fashionstoreapp.R;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.ViewHolder> {

    List<Order> orders;
    Context context;

    public OrderAdapter(List<Order> orders, Context context) {
        this.orders = orders;
        this.context = context;
    }

    @NonNull
    @Override
    public OrderAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View inflate = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.viewholder_order, parent, false);
        return new OrderAdapter.ViewHolder(inflate);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderAdapter.ViewHolder holder, int position) {
        holder.orderLayout.setBackground(context.getDrawable(R.drawable.order_item_background));
        Order order = orders.get(position);

        // Status
        String status = order.getStatus();
        if (status == null || status.trim().isEmpty()) status = "Đang xử lý";
        holder.tvStatus.setText("Tình trạng: " + status);
        holder.tvStatusDetail.setText("Tình trạng: " + status);

        // Order ID
        if (order.getId() < 10)
            holder.tvOderId.setText("Order #0" + order.getId());
        else
            holder.tvOderId.setText("Order #" + order.getId());

        // Booking Date (check null)
        String pattern = "dd-MM-yyyy";
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat(pattern);
        Date bookingDate = order.getBooking_Date();
        if (bookingDate != null) {
            holder.tvPurchaseDay.setText(simpleDateFormat.format(bookingDate));
        } else {
            holder.tvPurchaseDay.setText("N/A");
        }

        // Total Price
        Locale localeEN = new Locale("en", "EN");
        NumberFormat en = NumberFormat.getInstance(localeEN);
        holder.tvTotalPrice.setText(en.format(order.getTotal()));

        // Quantity (check null list)
        List<Order_Item> orderItems = order.getOrder_Item();
        if (orderItems != null) {
            holder.tvQuantity.setText(String.valueOf(orderItems.size()));
        } else {
            holder.tvQuantity.setText("0");
        }

        // Click listener expand/collapse
        holder.itemView.setOnClickListener(v -> {
            if (holder.orderLayout2.getVisibility() == View.VISIBLE) {
                holder.orderLayout.setBackground(context.getDrawable(R.drawable.order_item_background));
                holder.orderLayout1.setBackground(null);
                holder.orderLayout2.setVisibility(View.GONE);
                holder.ivHide.setVisibility(View.GONE);
                holder.ivShowMore.setVisibility(View.VISIBLE);
            } else {
                holder.orderLayout.setBackground(null);
                holder.orderLayout1.setBackground(context.getDrawable(R.drawable.order_item_background));
                holder.orderLayout2.setVisibility(View.VISIBLE);
                holder.ivHide.setVisibility(View.VISIBLE);
                holder.ivShowMore.setVisibility(View.GONE);

                if (orderItems != null && !orderItems.isEmpty()) {
                    if (orderItems.size() > 1)
                        holder.tvTotalItem.setText(orderItems.size() + " Items");
                    else
                        holder.tvTotalItem.setText(orderItems.size() + " Item");
                } else {
                    holder.tvTotalItem.setText("No Item");
                }

                holder.tvFullName.setText(order.getFullname() != null ? order.getFullname() : "N/A");
                holder.tvPhoneNumber.setText(order.getPhone() != null ? order.getPhone() : "N/A");
                holder.tvAddress.setText(order.getAddress() != null ? order.getAddress() : "N/A");
                holder.orderLayout2.requestFocus();
            }
        });

        // RecyclerView con cho OrderItem (check null list)
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false);
        holder.recyclerViewOrderItem = holder.itemView.findViewById(R.id.recyclerViewOrderItem);
        holder.recyclerViewOrderItem.setLayoutManager(linearLayoutManager);

        if (orderItems != null) {
            holder.orderItemAdapter = new OrderItemAdapter(orderItems, context);
            holder.recyclerViewOrderItem.setAdapter(holder.orderItemAdapter);
        }
    }

    @Override
    public int getItemCount() {
        return orders != null ? orders.size() : 0;
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvOderId, tvPurchaseDay, tvQuantity, tvTotalPrice, tvTotalItem, tvFullName, tvPhoneNumber, tvAddress, tvStatus, tvStatusDetail;
        ImageView ivShowMore, ivHide;
        ConstraintLayout orderLayout, orderLayout1, orderLayout2;
        RecyclerView.Adapter orderItemAdapter;
        RecyclerView recyclerViewOrderItem;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvOderId = itemView.findViewById(R.id.tvOderId);
            tvPurchaseDay = itemView.findViewById(R.id.tvPurchaseDay);
            tvQuantity = itemView.findViewById(R.id.tvQuantity);
            tvTotalPrice = itemView.findViewById(R.id.tvTotalPrice);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvStatusDetail = itemView.findViewById(R.id.tvStatusDetail);
            ivShowMore = itemView.findViewById(R.id.ivShowMore);
            orderLayout = itemView.findViewById(R.id.orderLayout);
            ivHide = itemView.findViewById(R.id.ivHide);
            orderLayout1 = itemView.findViewById(R.id.orderLayout1);
            orderLayout2 = itemView.findViewById(R.id.orderLayout2);
            tvTotalItem = itemView.findViewById(R.id.tvTotalItem);
            tvFullName = itemView.findViewById(R.id.tvFullName);
            tvPhoneNumber = itemView.findViewById(R.id.tvPhoneNumber);
            tvAddress = itemView.findViewById(R.id.tvAddress);
        }
    }
}
