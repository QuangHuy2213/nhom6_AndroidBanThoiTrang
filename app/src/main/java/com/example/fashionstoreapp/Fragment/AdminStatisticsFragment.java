package com.example.fashionstoreapp.Fragment;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fashionstoreapp.Adapter.AdminOrderAdapter;
import com.example.fashionstoreapp.Database.DatabaseHelper;
import com.example.fashionstoreapp.Model.Order;
import com.example.fashionstoreapp.R;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AdminStatisticsFragment extends Fragment {
    private TextView tvTotalRevenue, tvTotalOrders, tvTotalUsers, tvTotalProducts, tvTotalCategories;
    private RecyclerView recyclerViewRecentOrders;
    private AdminOrderAdapter adapter;
    private DatabaseHelper databaseHelper;

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_statistics, container, false);
        
        databaseHelper = new DatabaseHelper(getContext());
        initViews(view);
        loadStatistics();
        
        return view;
    }

    private void initViews(View view) {
        tvTotalRevenue = view.findViewById(R.id.tvTotalRevenue);
        tvTotalOrders = view.findViewById(R.id.tvTotalOrders);
        tvTotalUsers = view.findViewById(R.id.tvTotalUsers);
        tvTotalProducts = view.findViewById(R.id.tvTotalProducts);
        tvTotalCategories = view.findViewById(R.id.tvTotalCategories);
        recyclerViewRecentOrders = view.findViewById(R.id.recyclerViewRecentOrders);
        
        setupRecentOrdersRecyclerView();
    }

    private void setupRecentOrdersRecyclerView() {
        recyclerViewRecentOrders.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new AdminOrderAdapter(new ArrayList<>(), getContext(), null, false);
        recyclerViewRecentOrders.setAdapter(adapter);
    }

    private void loadStatistics() {
        // Load revenue statistics
        int totalRevenue = databaseHelper.getTotalRevenue();
        Locale localeEN = Locale.ENGLISH;
        NumberFormat en = NumberFormat.getInstance(localeEN);
        tvTotalRevenue.setText(en.format(totalRevenue) + " VND");
        
        // Load counts
        tvTotalOrders.setText(String.valueOf(databaseHelper.getTotalOrders()));
        tvTotalUsers.setText(String.valueOf(databaseHelper.getTotalUsers()));
        tvTotalProducts.setText(String.valueOf(databaseHelper.getTotalProducts()));
        tvTotalCategories.setText(String.valueOf(databaseHelper.getTotalCategories()));
        
        // Load recent orders
        List<Order> recentOrders = databaseHelper.getRecentOrders(5);
        adapter.updateOrders(recentOrders);
    }

    public void refreshData() {
        loadStatistics();
    }
}
