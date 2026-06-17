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
import com.dms.app.databinding.ActivityMainBinding;
import com.dms.app.utils.SessionManager;

/**
 * Main Dashboard Activity - Central navigation hub
 */
public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";
    private ActivityMainBinding binding;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate: Starting MainActivity");
        
        try {
            // 1. Initialize session manager
            sessionManager = new SessionManager(this);

            // 2. Check if user is logged in
            if (!sessionManager.isLoggedIn()) {
                Log.d(TAG, "onCreate: User not logged in, navigating to login");
                navigateToLogin();
                finish();
                return;
            }

            // 3. Check if user is admin - redirect to admin panel
            if (sessionManager.isAdmin()) {
                Log.d(TAG, "onCreate: Admin user detected, redirecting to admin panel");
                startActivity(new Intent(MainActivity.this, AdminDashboardActivity.class));
                finish();
                return;
            }

            // 3. Initialize View Binding
            binding = ActivityMainBinding.inflate(getLayoutInflater());
            if (binding == null) {
                Log.e(TAG, "onCreate: Binding is null");
                Toast.makeText(this, "Error initializing UI", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
            
            setContentView(binding.getRoot());
            Log.d(TAG, "onCreate: Content view set successfully");

            // 4. Setup UI and Click Listeners
            setupUI();
            setupClickListeners();
            Log.d(TAG, "onCreate: Setup completed successfully");
            
        } catch (Exception e) {
            Log.e(TAG, "onCreate: Exception occurred", e);
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void setupUI() {
        try {
            if (binding == null) {
                Log.e(TAG, "setupUI: Binding is null");
                return;
            }
            
            String userName = sessionManager.getUserName();
            if (userName == null || userName.isEmpty()) {
                userName = "User";
            }
            binding.welcomeTextView.setText(userName);
            Log.d(TAG, "setupUI: UI setup complete for user: " + userName);
        } catch (Exception e) {
            Log.e(TAG, "setupUI: Exception occurred", e);
        }
    }

    private void setupClickListeners() {
        try {
            if (binding == null) {
                Log.e(TAG, "setupClickListeners: Binding is null");
                return;
            }

            Log.d(TAG, "setupClickListeners: Setting up click listeners");

            // Request Help
            binding.requestHelpCard.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Log.d(TAG, "onClick: Request Help clicked");
                    try {
                        startActivity(new Intent(MainActivity.this, HelpRequestActivity.class));
                    } catch (Exception e) {
                        Log.e(TAG, "onClick: Error starting HelpRequestActivity", e);
                        Toast.makeText(MainActivity.this, "Error opening Request Help", Toast.LENGTH_SHORT).show();
                    }
                }
            });

            // View Map
            binding.viewMapCard.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Log.d(TAG, "onClick: View Map clicked");
                    try {
                        startActivity(new Intent(MainActivity.this, MapActivity.class));
                    } catch (Exception e) {
                        Log.e(TAG, "onClick: Error starting MapActivity", e);
                        Toast.makeText(MainActivity.this, "Error opening Map", Toast.LENGTH_SHORT).show();
                    }
                }
            });

            // View Helplines
            binding.viewHelplinesCard.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Log.d(TAG, "onClick: View Helplines clicked");
                    try {
                        startActivity(new Intent(MainActivity.this, HelplineActivity.class));
                    } catch (Exception e) {
                        Log.e(TAG, "onClick: Error starting HelplineActivity", e);
                        Toast.makeText(MainActivity.this, "Error opening Helplines", Toast.LENGTH_SHORT).show();
                    }
                }
            });

            // My Submissions
            binding.mySubmissionsCard.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Log.d(TAG, "onClick: My Submissions clicked");
                    try {
                        startActivity(new Intent(MainActivity.this, MySubmissionsActivity.class));
                    } catch (Exception e) {
                        Log.e(TAG, "onClick: Error starting MySubmissionsActivity", e);
                        Toast.makeText(MainActivity.this, "Error opening My Submissions", Toast.LENGTH_SHORT).show();
                    }
                }
            });

            // Report Disaster
            binding.reportDisasterCard.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Log.d(TAG, "onClick: Report Disaster clicked");
                    try {
                        startActivity(new Intent(MainActivity.this, ReportDisasterActivity.class));
                    } catch (Exception e) {
                        Log.e(TAG, "onClick: Error starting ReportDisasterActivity", e);
                        Toast.makeText(MainActivity.this, "Error opening Report Disaster", Toast.LENGTH_SHORT).show();
                    }
                }
            });

            // Profile
            binding.profileCard.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Log.d(TAG, "onClick: Profile clicked");
                    try {
                        startActivity(new Intent(MainActivity.this, ProfileActivity.class));
                    } catch (Exception e) {
                        Log.e(TAG, "onClick: Error starting ProfileActivity", e);
                        Toast.makeText(MainActivity.this, "Error opening Profile", Toast.LENGTH_SHORT).show();
                    }
                }
            });

            // Notifications
            binding.notificationsButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Log.d(TAG, "onClick: Notifications clicked");
                    try {
                        startActivity(new Intent(MainActivity.this, NotificationsActivity.class));
                    } catch (Exception e) {
                        Log.e(TAG, "onClick: Error starting NotificationsActivity", e);
                        Toast.makeText(MainActivity.this, "Error opening Notifications", Toast.LENGTH_SHORT).show();
                    }
                }
            });

            // Logout
            binding.logoutCard.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Log.d(TAG, "onClick: Logout clicked");
                    showLogoutConfirmation();
                }
            });
            
            Log.d(TAG, "setupClickListeners: All click listeners set up successfully");
        } catch (Exception e) {
            Log.e(TAG, "setupClickListeners: Exception occurred", e);
            Toast.makeText(this, "Error setting up interface: " + e.getMessage(), Toast.LENGTH_SHORT).show();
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
            Toast.makeText(this, "Error showing confirmation dialog", Toast.LENGTH_SHORT).show();
        }
    }

    private void performLogout() {
        try {
            sessionManager.logout();
            navigateToLogin();
            finish();
        } catch (Exception e) {
            Log.e(TAG, "performLogout: Exception occurred", e);
            Toast.makeText(this, "Error during logout", Toast.LENGTH_SHORT).show();
        }
    }

    private void navigateToLogin() {
        try {
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        } catch (Exception e) {
            Log.e(TAG, "navigateToLogin: Exception occurred", e);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        try {
            if (binding != null) {
                setupUI();
            }
        } catch (Exception e) {
            Log.e(TAG, "onResume: Exception occurred", e);
        }
    }
}
