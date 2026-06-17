package com.dms.app.activities;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.dms.app.R;
import com.dms.app.databinding.ActivityProfileBinding;
import com.dms.app.utils.SessionManager;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Profile Activity - Display user profile information
 */
public class ProfileActivity extends AppCompatActivity {

    private static final String TAG = "ProfileActivity";
    private ActivityProfileBinding binding;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate: Starting ProfileActivity");
        
        try {
            binding = ActivityProfileBinding.inflate(getLayoutInflater());
            setContentView(binding.getRoot());

            // Initialize
            sessionManager = new SessionManager(this);

            setupUI();
            setupClickListeners();
            Log.d(TAG, "onCreate: ProfileActivity initialized successfully");
        } catch (Exception e) {
            Log.e(TAG, "onCreate: Exception occurred", e);
            Toast.makeText(this, "Error initializing profile: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void setupUI() {
        try {
            if (binding == null) {
                Log.e(TAG, "setupUI: Binding is null");
                return;
            }
            
            // Display user information
            String userName = sessionManager.getUserName();
            String userEmail = sessionManager.getUserEmail();
            String userPhone = sessionManager.getUserPhone();
            
            Log.d(TAG, "setupUI: Setting up user info for: " + userName);
            
            binding.nameTextView.setText(userName != null ? userName : "N/A");
            binding.emailTextView.setText(userEmail != null ? userEmail : "N/A");
            binding.phoneTextView.setText(userPhone != null ? userPhone : "N/A");
            
            // Set member since date (current date as placeholder)
            SimpleDateFormat sdf = new SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault());
            String currentDate = sdf.format(new Date());
            binding.memberSinceTextView.setText(currentDate);
        } catch (Exception e) {
            Log.e(TAG, "setupUI: Exception occurred", e);
            Toast.makeText(this, "Error loading profile: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void setupClickListeners() {
        try {
            if (binding == null) {
                Log.e(TAG, "setupClickListeners: Binding is null");
                return;
            }
            
            // Logout Button
            binding.logoutButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Log.d(TAG, "onClick: Logout clicked");
                    showLogoutConfirmation();
                }
            });
            
            Log.d(TAG, "setupClickListeners: Click listeners set up");
        } catch (Exception e) {
            Log.e(TAG, "setupClickListeners: Exception occurred", e);
        }
    }

    private void showLogoutConfirmation() {
        try {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.logout)
                    .setMessage(R.string.logout_confirmation)
                    .setPositiveButton(R.string.yes, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            performLogout();
                        }
                    })
                    .setNegativeButton(R.string.no, null)
                    .show();
        } catch (Exception e) {
            Log.e(TAG, "showLogoutConfirmation: Exception occurred", e);
            Toast.makeText(this, "Error showing confirmation", Toast.LENGTH_SHORT).show();
        }
    }

    private void performLogout() {
        try {
            Log.d(TAG, "performLogout: Logging out user");
            // Clear session
            sessionManager.logout();
            
            // Navigate to login
            Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        } catch (Exception e) {
            Log.e(TAG, "performLogout: Exception occurred", e);
            Toast.makeText(this, "Error during logout: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}
