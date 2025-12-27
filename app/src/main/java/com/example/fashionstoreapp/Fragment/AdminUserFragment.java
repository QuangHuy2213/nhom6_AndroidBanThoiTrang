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

import com.example.fashionstoreapp.Adapter.AdminUserAdapter;
import com.example.fashionstoreapp.Database.DatabaseHelper;
import com.example.fashionstoreapp.Model.User;
import com.example.fashionstoreapp.R;

import java.util.List;

public class AdminUserFragment extends Fragment implements AdminUserAdapter.OnUserActionListener {
    private RecyclerView recyclerView;
    private AdminUserAdapter adapter;
    private DatabaseHelper databaseHelper;
    private OnUserFragmentListener listener;

    public interface OnUserFragmentListener {
        void onAddUser();
        void onEditUser(User user);
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof OnUserFragmentListener) {
            listener = (OnUserFragmentListener) context;
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_user, container, false);
        
        recyclerView = view.findViewById(R.id.recyclerView);
        databaseHelper = new DatabaseHelper(getContext());
        
        setupRecyclerView();
        loadUsers();
        
        return view;
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new AdminUserAdapter(null, getContext(), this);
        recyclerView.setAdapter(adapter);
    }

    private void loadUsers() {
        List<User> users = databaseHelper.getAllUsers();
        adapter.updateUsers(users);
    }

    @Override
    public void onEditUser(User user) {
        if (listener != null) {
            listener.onEditUser(user);
        }
    }

    @Override
    public void onDeleteUser(User user) {
        // Show confirmation dialog
        new androidx.appcompat.app.AlertDialog.Builder(getContext())
                .setTitle("Delete User")
                .setMessage("Are you sure you want to delete this user?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    if (databaseHelper.delete("users", "id = ?", new String[]{user.getId()}) > 0) {
                        Toast.makeText(getContext(), "User deleted successfully", Toast.LENGTH_SHORT).show();
                        loadUsers();
                    } else {
                        Toast.makeText(getContext(), "Failed to delete user", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    public void refreshData() {
        loadUsers();
    }
}
