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

import com.example.fashionstoreapp.Adapter.AdminProductAdapter;
import com.example.fashionstoreapp.Database.DatabaseHelper;
import com.example.fashionstoreapp.Model.Product;
import com.example.fashionstoreapp.R;

import java.util.List;

public class AdminProductFragment extends Fragment implements AdminProductAdapter.OnProductActionListener {
    private RecyclerView recyclerView;
    private AdminProductAdapter adapter;
    private DatabaseHelper databaseHelper;
    private OnProductFragmentListener listener;

    public interface OnProductFragmentListener {
        void onAddProduct();
        void onEditProduct(Product product);
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof OnProductFragmentListener) {
            listener = (OnProductFragmentListener) context;
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_product, container, false);
        
        recyclerView = view.findViewById(R.id.recyclerView);
        databaseHelper = new DatabaseHelper(getContext());
        
        setupRecyclerView();
        loadProducts();
        
        return view;
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new AdminProductAdapter(null, getContext(), this);
        recyclerView.setAdapter(adapter);
    }

    private void loadProducts() {
        List<Product> products = databaseHelper.getAllProducts();
        adapter.updateProducts(products);
    }

    @Override
    public void onEditProduct(Product product) {
        if (listener != null) {
            listener.onEditProduct(product);
        }
    }

    @Override
    public void onDeleteProduct(Product product) {
        // Show confirmation dialog
        new androidx.appcompat.app.AlertDialog.Builder(getContext())
                .setTitle("Delete Product")
                .setMessage("Are you sure you want to delete this product?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    if (databaseHelper.delete("products", "id = ?", new String[]{String.valueOf(product.getId())}) > 0) {
                        Toast.makeText(getContext(), "Product deleted successfully", Toast.LENGTH_SHORT).show();
                        loadProducts();
                    } else {
                        Toast.makeText(getContext(), "Failed to delete product", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    public void refreshData() {
        loadProducts();
    }
}
