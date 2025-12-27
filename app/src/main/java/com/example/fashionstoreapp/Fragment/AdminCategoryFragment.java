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

import com.example.fashionstoreapp.Adapter.AdminCategoryAdapter;
import com.example.fashionstoreapp.Database.DatabaseHelper;
import com.example.fashionstoreapp.Model.Category;
import com.example.fashionstoreapp.R;

import java.util.List;

public class AdminCategoryFragment extends Fragment implements AdminCategoryAdapter.OnCategoryActionListener {
    private RecyclerView recyclerView;
    private AdminCategoryAdapter adapter;
    private DatabaseHelper databaseHelper;
    private OnCategoryFragmentListener listener;

    public interface OnCategoryFragmentListener {
        void onAddCategory();
        void onEditCategory(Category category);
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof OnCategoryFragmentListener) {
            listener = (OnCategoryFragmentListener) context;
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_category, container, false);
        
        recyclerView = view.findViewById(R.id.recyclerView);
        databaseHelper = new DatabaseHelper(getContext());
        
        setupRecyclerView();
        loadCategories();
        
        return view;
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new AdminCategoryAdapter(null, getContext(), this);
        recyclerView.setAdapter(adapter);
    }

    private void loadCategories() {
        List<Category> categories = databaseHelper.getAllCategories();
        adapter.updateCategories(categories);
    }

    @Override
    public void onEditCategory(Category category) {
        if (listener != null) {
            listener.onEditCategory(category);
        }
    }

    @Override
    public void onDeleteCategory(Category category) {
        // Show confirmation dialog
        new androidx.appcompat.app.AlertDialog.Builder(getContext())
                .setTitle("Delete Category")
                .setMessage("Are you sure you want to delete this category?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    if (databaseHelper.delete("categories", "id = ?", new String[]{String.valueOf(category.getId())}) > 0) {
                        Toast.makeText(getContext(), "Category deleted successfully", Toast.LENGTH_SHORT).show();
                        loadCategories();
                    } else {
                        Toast.makeText(getContext(), "Failed to delete category", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    public void refreshData() {
        loadCategories();
    }
}
