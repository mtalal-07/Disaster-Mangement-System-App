package com.dms.app.activities;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.dms.app.R;
import com.dms.app.api.SupabaseService;
import com.dms.app.databinding.ActivityHelpRequestBinding;
import com.dms.app.models.HelpRequest;
import com.dms.app.utils.LocationHelper;
import com.dms.app.utils.PermissionHelper;
import com.dms.app.utils.SessionManager;

import android.os.Handler;
import android.os.Looper;

/**
 * Help Request Activity - Send emergency help requests with GPS location
 */
public class HelpRequestActivity extends AppCompatActivity implements LocationHelper.LocationListener {

    private static final String TAG = "HelpRequestActivity";
    private ActivityHelpRequestBinding binding;
    private SupabaseService supabaseService;
    private SessionManager sessionManager;
    private LocationHelper locationHelper;
    private Handler progressHandler;
    
    private double currentLatitude = 0.0;
    private double currentLongitude = 0.0;
    private boolean isLocationAvailable = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate: Starting HelpRequestActivity");
        
        try {
            binding = ActivityHelpRequestBinding.inflate(getLayoutInflater());
            setContentView(binding.getRoot());

            // Initialize
            supabaseService = SupabaseService.getInstance();
            sessionManager = new SessionManager(this);
            locationHelper = new LocationHelper(this);
            locationHelper.setLocationListener(this);
            progressHandler = new Handler(Looper.getMainLooper());

            setupUI();
            requestLocationPermission();
            setupClickListeners();
            Log.d(TAG, "onCreate: HelpRequestActivity initialized successfully");
        } catch (Exception e) {
            Log.e(TAG, "onCreate: Exception occurred", e);
            Toast.makeText(this, "Error initializing activity: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void setupUI() {
        try {
            if (binding == null) {
                Log.e(TAG, "setupUI: Binding is null");
                return;
            }
            // Disable send button until location is fetched
            binding.sendHelpButton.setEnabled(false);
            Log.d(TAG, "setupUI: UI setup complete");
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
            
            binding.sendHelpButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Log.d(TAG, "onClick: Send Help clicked");
                    sendHelpRequest();
                }
            });
            Log.d(TAG, "setupClickListeners: Click listeners set up");
        } catch (Exception e) {
            Log.e(TAG, "setupClickListeners: Exception occurred", e);
        }
    }

    private void requestLocationPermission() {
        try {
            if (PermissionHelper.hasLocationPermission(this)) {
                fetchLocation();
            } else {
                Log.d(TAG, "requestLocationPermission: Requesting location permission");
                PermissionHelper.requestLocationPermission(this);
            }
        } catch (Exception e) {
            Log.e(TAG, "requestLocationPermission: Exception occurred", e);
        }
    }

    private void fetchLocation() {
        try {
            if (binding == null) return;
            
            Log.d(TAG, "fetchLocation: Getting current location");
            binding.locationProgressBar.setVisibility(View.VISIBLE);
            binding.locationTextView.setText("Fetching location...");
            
            locationHelper.getCurrentLocation();
        } catch (Exception e) {
            Log.e(TAG, "fetchLocation: Exception occurred", e);
            binding.locationProgressBar.setVisibility(View.GONE);
            binding.locationTextView.setText("Location error");
            Toast.makeText(this, "Error fetching location: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void sendHelpRequest() {
        try {
            if (binding == null) return;
            
            // Validate user is logged in
            if (!sessionManager.isLoggedIn()) {
                Toast.makeText(this, "Please login to send help request", Toast.LENGTH_LONG).show();
                Log.e(TAG, "sendHelpRequest: User not logged in");
                return;
            }
            
            String message = binding.messageEditText.getText().toString().trim();

            // Validate message
            if (message.isEmpty()) {
                binding.messageInputLayout.setError(getString(R.string.enter_message));
                binding.messageEditText.requestFocus();
                return;
            } else {
                binding.messageInputLayout.setError(null);
            }

            // Validate message length
            if (message.length() < 10) {
                binding.messageInputLayout.setError("Message must be at least 10 characters");
                binding.messageEditText.requestFocus();
                return;
            }

            // Check if location is available
            if (!isLocationAvailable) {
                Toast.makeText(this, "Location not available. Please wait or try again.", Toast.LENGTH_LONG).show();
                Log.w(TAG, "sendHelpRequest: Location not available");
                return;
            }

            // Validate coordinates
            if (currentLatitude == 0.0 && currentLongitude == 0.0) {
                Toast.makeText(this, "Invalid location data. Please try again.", Toast.LENGTH_LONG).show();
                Log.e(TAG, "sendHelpRequest: Invalid coordinates");
                return;
            }

            // Show progress
            showProgress(true);

            String userId = sessionManager.getUserId();
            String userName = sessionManager.getUserName();
            
            Log.d(TAG, "sendHelpRequest: Sending help request via Supabase");
            Log.d(TAG, "sendHelpRequest: User ID: " + userId);
            Log.d(TAG, "sendHelpRequest: User Name: " + userName);
            Log.d(TAG, "sendHelpRequest: Location: " + currentLatitude + ", " + currentLongitude);
            Log.d(TAG, "sendHelpRequest: Message: " + message);

            // Create help request object
            HelpRequest helpRequest = new HelpRequest();
            helpRequest.setUserId(userId);
            helpRequest.setUserName(userName);
            helpRequest.setMessage(message);
            helpRequest.setLatitude(currentLatitude);
            helpRequest.setLongitude(currentLongitude);
            helpRequest.setStatus("Assigned");  // Changed from "Pending" to "Assigned" (auto-verified and ready for rescue team)

            // Send to Supabase in background thread
            new Thread(new Runnable() {
                @Override
                public void run() {
                    try {
                        Log.d(TAG, "sendHelpRequest: Inserting into Supabase...");
                        boolean success = supabaseService.sendHelpRequest(helpRequest);
                        
                        // Update UI on main thread
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                showProgress(false);
                                
                                if (success) {
                                    Log.d(TAG, "sendHelpRequest: Help request sent successfully to Supabase");
                                    Toast.makeText(HelpRequestActivity.this, 
                                        "Help request sent and verified! Rescue team will contact you soon.", 
                                        Toast.LENGTH_LONG).show();
                                    
                                    // Clear form
                                    binding.messageEditText.setText("");
                                    
                                    // Go back
                                    finish();
                                } else {
                                    Log.e(TAG, "sendHelpRequest: Failed to send help request");
                                    Toast.makeText(HelpRequestActivity.this, 
                                        "Failed to send help request. Please check your internet connection and try again.", 
                                        Toast.LENGTH_LONG).show();
                                }
                            }
                        });
                    } catch (Exception e) {
                        Log.e(TAG, "sendHelpRequest: Exception occurred - " + e.getMessage(), e);
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                showProgress(false);
                                Toast.makeText(HelpRequestActivity.this, 
                                    "Error: " + e.getMessage(), 
                                    Toast.LENGTH_LONG).show();
                            }
                        });
                    }
                }
            }).start();
            
        } catch (Exception e) {
            Log.e(TAG, "sendHelpRequest: Exception occurred", e);
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void showProgress(boolean show) {
        try {
            if (binding == null) return;
            if (show) {
                binding.sendHelpButton.setEnabled(false);
                binding.sendHelpButton.setText(R.string.loading);
            } else {
                binding.sendHelpButton.setEnabled(isLocationAvailable);
                binding.sendHelpButton.setText("SEND HELP REQUEST");
            }
        } catch (Exception e) {
            Log.e(TAG, "showProgress: Exception occurred", e);
        }
    }

    // LocationListener callbacks
    @Override
    public void onLocationReceived(double latitude, double longitude) {
        try {
            Log.d(TAG, "onLocationReceived: Lat=" + latitude + ", Lng=" + longitude);
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    try {
                        if (binding == null) return;
                        currentLatitude = latitude;
                        currentLongitude = longitude;
                        isLocationAvailable = true;
                        
                        // Update UI
                        binding.locationProgressBar.setVisibility(View.GONE);
                        binding.locationTextView.setText(
                            String.format("Lat: %.6f\nLng: %.6f", latitude, longitude)
                        );
                        
                        // Enable send button
                        binding.sendHelpButton.setEnabled(true);
                    } catch (Exception e) {
                        Log.e(TAG, "onLocationReceived runnable: Exception occurred", e);
                    }
                }
            });
        } catch (Exception e) {
            Log.e(TAG, "onLocationReceived: Exception occurred", e);
        }
    }

    @Override
    public void onLocationError(String error) {
        try {
            Log.e(TAG, "onLocationError: " + error);
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    try {
                        if (binding == null) return;
                        binding.locationProgressBar.setVisibility(View.GONE);
                        binding.locationTextView.setText(R.string.location_not_available);
                        isLocationAvailable = false;
                        binding.sendHelpButton.setEnabled(false);
                        
                        Toast.makeText(HelpRequestActivity.this, error, Toast.LENGTH_SHORT).show();
                    } catch (Exception e) {
                        Log.e(TAG, "onLocationError runnable: Exception occurred", e);
                    }
                }
            });
        } catch (Exception e) {
            Log.e(TAG, "onLocationError: Exception occurred", e);
        }
    }

    // Permission result handler
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, 
                                          @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        try {
            Log.d(TAG, "onRequestPermissionsResult: requestCode=" + requestCode);
            if (requestCode == PermissionHelper.LOCATION_PERMISSION_REQUEST_CODE) {
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    Log.d(TAG, "onRequestPermissionsResult: Location permission granted");
                    fetchLocation();
                } else {
                    Log.w(TAG, "onRequestPermissionsResult: Permission denied");
                    Toast.makeText(this, R.string.permission_denied, Toast.LENGTH_LONG).show();
                    binding.locationTextView.setText("Location permission denied");
                    binding.sendHelpButton.setEnabled(false);
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "onRequestPermissionsResult: Exception occurred", e);
        }
    }
}
