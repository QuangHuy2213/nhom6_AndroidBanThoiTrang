package com.example.fashionstoreapp.Fragment;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fashionstoreapp.Adapter.AdminOrderAdapter;
import com.example.fashionstoreapp.Database.DatabaseHelper;
import com.example.fashionstoreapp.Model.Order;
import com.example.fashionstoreapp.R;

import java.util.ArrayList;
import java.util.List;

public class AdminOrderFragment extends Fragment implements AdminOrderAdapter.OnOrderActionListener {
    private RecyclerView recyclerView;
    private AdminOrderAdapter adapter;
    private DatabaseHelper databaseHelper;
    private OnOrderFragmentListener listener;

    public interface OnOrderFragmentListener {
        void onAddOrder();
        void onEditOrder(Order order);
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof OnOrderFragmentListener) {
            listener = (OnOrderFragmentListener) context;
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_order, container, false);
        
        recyclerView = view.findViewById(R.id.recyclerView);
        databaseHelper = new DatabaseHelper(getContext());
        
        setupRecyclerView();
        loadOrders();
        
        return view;
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new AdminOrderAdapter(new ArrayList<>(), getContext(), this, true);
        recyclerView.setAdapter(adapter);
    }

    private void loadOrders() {
        List<Order> orders = databaseHelper.getAllOrders();
        adapter.updateOrders(orders);
    }

    @Override
    public void onEditOrder(Order order) {
        if (listener != null) {
            listener.onEditOrder(order);
        }
    }

    @Override
    public void onDeleteOrder(Order order) {
        // Show confirmation dialog
        new androidx.appcompat.app.AlertDialog.Builder(getContext())
                .setTitle("Delete Order")
                .setMessage("Are you sure you want to delete this order?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    if (databaseHelper.deleteOrder(order.getId())) {
                        Toast.makeText(getContext(), "Order deleted successfully", Toast.LENGTH_SHORT).show();
                        loadOrders();
                    } else {
                        Toast.makeText(getContext(), "Failed to delete order", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    public void refreshData() {
        loadOrders();
    }
}