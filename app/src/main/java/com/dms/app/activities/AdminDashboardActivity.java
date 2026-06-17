package com.dms.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.dms.app.api.SupabaseService;
import com.dms.app.databinding.ActivityAdminDashboardBinding;
import com.dms.app.utils.SessionManager;

/**
 * Admin Dashboard Activity - Main control panel for system administrators
 */
public class AdminDashboardActivity extends AppCompatActivity {

    private ActivityAdminDashboardBinding binding;
    private SessionManager sessionManager;
    private SupabaseService supabaseService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAdminDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        sessionManager = new SessionManager(this);
        supabaseService = SupabaseService.getInstance();

        if (!sessionManager.isAdmin()) {
            Toast.makeText(this, "Access Denied! Admin only.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        setupUI();
        setupClickListeners();
        loadDashboardStats();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh stats when returning from a sub-screen
        loadDashboardStats();
    }

    private void setupUI() {
        String adminName = sessionManager.getUserName();
        binding.adminGreetingText.setText("Welcome, " + adminName);
    }

    private void loadDashboardStats() {
        // Stats loading runs in background — no-op if layout has no count views
        new Thread(() -> {
            supabaseService.getDashboardStats();
            // Stats are available but this layout has no count TextViews.
            // Add disastersCountText, helpRequestsCountText, usersCountText,
            // helplinesCountText to activity_admin_dashboard.xml to display them.
        }).start();
    }

    private void setupClickListeners() {
        binding.managDisastersCard.setOnClickListener(v ->
                startActivity(new Intent(this, ManageDisastersActivity.class)));

        binding.manageHelpRequestsCard.setOnClickListener(v ->
                startActivity(new Intent(this, ManageHelpRequestsActivity.class)));

        binding.manageUsersCard.setOnClickListener(v ->
                startActivity(new Intent(this, ManageUsersActivity.class)));

        binding.manageHelplinesCard.setOnClickListener(v ->
                startActivity(new Intent(this, ManageHelplinesActivity.class)));

        binding.broadcastAlertsCard.setOnClickListener(v ->
                startActivity(new Intent(this, BroadcastAlertsActivity.class)));

        binding.systemSettingsCard.setOnClickListener(v ->
                startActivity(new Intent(this, AdminSettingsActivity.class)));

        binding.logoutButton.setOnClickListener(v -> showLogoutConfirmation());
    }

    private void showLogoutConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    sessionManager.logout();
                    Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("No", null)
                .show();
    }

    @Override
    public void onBackPressed() {
        showLogoutConfirmation();
    }
}
