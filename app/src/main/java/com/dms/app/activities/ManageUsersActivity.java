package com.dms.app.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.dms.app.adapters.UserAdapter;
import com.dms.app.api.SupabaseService;
import com.dms.app.databinding.ActivityManageUsersBinding;
import com.dms.app.models.User;

import java.util.ArrayList;
import java.util.List;

/**
 * Manage Users Activity - Admin views all registered users from Supabase
 */
public class ManageUsersActivity extends AppCompatActivity {

    private ActivityManageUsersBinding binding;
    private UserAdapter userAdapter;
    private List<User> userList = new ArrayList<>();
    private SupabaseService supabaseService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityManageUsersBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        supabaseService = SupabaseService.getInstance();
        setupUI();
        loadUsers();
    }

    private void setupUI() {
        binding.toolbarTitle.setText("Manage Users");
        binding.backButton.setOnClickListener(v -> finish());

        binding.usersRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        userAdapter = new UserAdapter(userList);
        binding.usersRecyclerView.setAdapter(userAdapter);

        binding.refreshButton.setOnClickListener(v -> loadUsers());
    }

    private void loadUsers() {
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.emptyStateText.setVisibility(View.GONE);

        new Thread(() -> {
            List<User> result = supabaseService.getAllUsers();

            runOnUiThread(() -> {
                binding.progressBar.setVisibility(View.GONE);
                userList.clear();
                if (result != null) userList.addAll(result);
                userAdapter.notifyDataSetChanged();

                if (userList.isEmpty()) {
                    binding.emptyStateText.setVisibility(View.VISIBLE);
                    binding.emptyStateText.setText("No registered users found.");
                } else {
                    binding.emptyStateText.setVisibility(View.GONE);
                }
            });
        }).start();
    }
}
