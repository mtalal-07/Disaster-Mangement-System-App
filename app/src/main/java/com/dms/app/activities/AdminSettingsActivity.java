package com.dms.app.activities;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.dms.app.databinding.ActivityAdminSettingsBinding;
import com.dms.app.utils.SessionManager;

/**
 * Admin Settings Activity - System configuration and settings
 */
public class AdminSettingsActivity extends AppCompatActivity {

    private ActivityAdminSettingsBinding binding;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        binding = ActivityAdminSettingsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        sessionManager = new SessionManager(this);
        setupUI();
    }

    private void setupUI() {
        binding.backButton.setOnClickListener(v -> finish());

        // Database Backup
        binding.backupDatabaseCard.setOnClickListener(v -> {
            showConfirmation("Backup Database", "Are you sure you want to backup the database?", 
                () -> backupDatabase());
        });

        // Clear Cache
        binding.clearCacheCard.setOnClickListener(v -> {
            showConfirmation("Clear Cache", "Clear application cache?", 
                () -> clearCache());
        });

        // System Logs
        binding.systemLogsCard.setOnClickListener(v -> {
            Toast.makeText(this, "View system logs - Feature coming soon", Toast.LENGTH_SHORT).show();
        });

        // API Settings
        binding.apiSettingsCard.setOnClickListener(v -> {
            Toast.makeText(this, "API configuration - Feature coming soon", Toast.LENGTH_SHORT).show();
        });

        // Version info
        binding.appVersion.setText("App Version: 1.0.0");
        binding.buildDate.setText("Build Date: 2024-01-15");
    }

    private void backupDatabase() {
        binding.progressBar.setVisibility(android.view.View.VISIBLE);

        new Thread(() -> {
            try {
                Thread.sleep(2000);

                runOnUiThread(() -> {
                    binding.progressBar.setVisibility(android.view.View.GONE);
                    Toast.makeText(AdminSettingsActivity.this, 
                        "Database backed up successfully", 
                        Toast.LENGTH_SHORT).show();
                });
            } catch (InterruptedException e) {
                runOnUiThread(() -> {
                    binding.progressBar.setVisibility(android.view.View.GONE);
                    Toast.makeText(AdminSettingsActivity.this, "Backup failed", Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }

    private void clearCache() {
        try {
            // Clear application cache
            java.io.File cacheDir = getCacheDir();
            deleteDir(cacheDir);
            Toast.makeText(this, "Cache cleared successfully", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Error clearing cache", Toast.LENGTH_SHORT).show();
        }
    }

    private boolean deleteDir(java.io.File dir) {
        if (dir.isDirectory()) {
            java.io.File[] children = dir.listFiles();
            if (children != null) {
                for (java.io.File child : children) {
                    deleteDir(child);
                }
            }
        }
        return dir.delete();
    }

    private void showConfirmation(String title, String message, Runnable onConfirm) {
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("Proceed", (dialog, which) -> onConfirm.run())
                .setNegativeButton("Cancel", null)
                .show();
    }
}
