package com.example.fashionstoreapp.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fashionstoreapp.Model.Order;
import com.example.fashionstoreapp.R;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AdminOrderAdapter extends RecyclerView.Adapter<AdminOrderAdapter.ViewHolder> {
    private final List<Order> orders;
    private final Context context;
    private final OnOrderActionListener listener;
    private final boolean showActions;

    public interface OnOrderActionListener {
        void onEditOrder(Order order);
        void onDeleteOrder(Order order);
    }

    public AdminOrderAdapter(List<Order> orders, Context context, OnOrderActionListener listener, boolean showActions) {
        this.orders = orders != null ? new ArrayList<>(orders) : new ArrayList<>();
        this.context = context;
        this.listener = listener;
        this.showActions = showActions;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.viewholder_admin_order, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Order order = orders.get(position);
        
        holder.tvOrderId.setText("Order #" + order.getId());
        holder.tvOrderCustomer.setText("Customer: " + (order.getFullname() != null ? order.getFullname() : "N/A"));
        holder.tvOrderPhone.setText("Phone: " + (order.getPhone() != null ? order.getPhone() : "N/A"));
        holder.tvOrderAddress.setText("Address: " + (order.getAddress() != null ? order.getAddress() : "N/A"));
        holder.tvOrderPayment.setText("Payment: " + (order.getPayment_Method() != null ? order.getPayment_Method() : "N/A"));
        if (holder.tvOrderUser != null) {
            if (order.getUser() != null) {
                String userName = order.getUser().getUser_Name();
                holder.tvOrderUser.setText("User: " + (userName != null ? userName : order.getUser().getId()) + " (" + order.getUser().getId() + ")");
            } else {
                holder.tvOrderUser.setText("User: N/A");
            }
        }
        
        // Format date
        if (order.getBooking_Date() != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            holder.tvOrderDate.setText("Date: " + sdf.format(order.getBooking_Date()));
        } else {
            holder.tvOrderDate.setText("Date: N/A");
        }

        if (holder.tvOrderStatus != null) {
            holder.tvOrderStatus.setText("Status: " + (order.getStatus() != null ? order.getStatus() : "Đang xử lý"));
        }
        
        // Display total and items count
        if (holder.tvOrderTotal != null) {
            Locale localeEN = new Locale("en", "EN");
            NumberFormat en = NumberFormat.getInstance(localeEN);
            holder.tvOrderTotal.setText("Total: " + en.format(order.getTotal()) + " VND");
        }
        
        if (holder.tvOrderItems != null) {
            int itemsCount = (order.getOrder_Item() != null && !order.getOrder_Item().isEmpty()) ? order.getOrder_Item().size() : 0;
            holder.tvOrderItems.setText("Items: " + itemsCount);
        }
        
        if (holder.btnEdit != null) {
            holder.btnEdit.setVisibility(showActions ? View.VISIBLE : View.GONE);
            if (showActions && listener != null) {
                holder.btnEdit.setOnClickListener(v -> listener.onEditOrder(order));
            } else {
                holder.btnEdit.setOnClickListener(null);
            }
        }
        
        if (holder.btnDelete != null) {
            holder.btnDelete.setVisibility(showActions ? View.VISIBLE : View.GONE);
            if (showActions && listener != null) {
                holder.btnDelete.setOnClickListener(v -> listener.onDeleteOrder(order));
            } else {
                holder.btnDelete.setOnClickListener(null);
            }
        }
    }

    @Override
    public int getItemCount() {
        return orders.size();
    }

    public void updateOrders(List<Order> newOrders) {
        this.orders.clear();
        if (newOrders != null) {
            this.orders.addAll(newOrders);
        }
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView btnEdit, btnDelete;
        TextView tvOrderId, tvOrderCustomer, tvOrderPhone, tvOrderAddress, tvOrderPayment, tvOrderDate, tvOrderTotal, tvOrderItems, tvOrderStatus, tvOrderUser;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvOrderId = itemView.findViewById(R.id.tvOrderId);
            tvOrderCustomer = itemView.findViewById(R.id.tvOrderCustomer);
            tvOrderPhone = itemView.findViewById(R.id.tvOrderPhone);
            tvOrderAddress = itemView.findViewById(R.id.tvOrderAddress);
            tvOrderPayment = itemView.findViewById(R.id.tvOrderPayment);
            tvOrderDate = itemView.findViewById(R.id.tvOrderDate);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            tvOrderTotal = itemView.findViewById(R.id.tvOrderTotal);
            tvOrderItems = itemView.findViewById(R.id.tvOrderItems);
            tvOrderStatus = itemView.findViewById(R.id.tvOrderStatus);
            tvOrderUser = itemView.findViewById(R.id.tvOrderUser);
        }
    }
}
