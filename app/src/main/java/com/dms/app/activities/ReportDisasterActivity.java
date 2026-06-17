package com.dms.app.activities;

import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.dms.app.R;
import com.dms.app.api.SupabaseService;
import com.dms.app.databinding.ActivityReportDisasterBinding;
import com.dms.app.models.Disaster;
import com.dms.app.utils.Constants;
import com.dms.app.utils.LocationHelper;
import com.dms.app.utils.PermissionHelper;
import com.dms.app.utils.SessionManager;

import java.util.Arrays;

/**
 * Report Disaster Activity - Submit disaster reports with location
 */
public class ReportDisasterActivity extends AppCompatActivity implements LocationHelper.LocationListener {

    private static final String TAG = "ReportDisasterActivity";
    private ActivityReportDisasterBinding binding;
    private SupabaseService supabaseService;
    private SessionManager sessionManager;
    private LocationHelper locationHelper;
    private Handler progressHandler;
    
    private double currentLatitude = 0.0;
    private double currentLongitude = 0.0;
    private boolean isLocationAvailable = false;
    
    private String selectedDisasterType = "";
    private String selectedSeverity = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate: Starting ReportDisasterActivity");
        
        try {
            binding = ActivityReportDisasterBinding.inflate(getLayoutInflater());
            setContentView(binding.getRoot());

            // Initialize
            supabaseService = SupabaseService.getInstance();
            sessionManager = new SessionManager(this);
            locationHelper = new LocationHelper(this);
            locationHelper.setLocationListener(this);
            progressHandler = new Handler(Looper.getMainLooper());

            setupDropdowns();
            requestLocationPermission();
            setupClickListeners();
            Log.d(TAG, "onCreate: ReportDisasterActivity initialized successfully");
        } catch (Exception e) {
            Log.e(TAG, "onCreate: Exception occurred", e);
            Toast.makeText(this, "Error initializing activity: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void setupDropdowns() {
        try {
            if (binding == null) {
                Log.e(TAG, "setupDropdowns: Binding is null");
                return;
            }
            
            Log.d(TAG, "setupDropdowns: Setting up dropdowns");
            
            // Disaster Type Dropdown
            String[] disasterTypes = {
                Constants.DISASTER_FLOOD,
                Constants.DISASTER_FIRE,
                Constants.DISASTER_EARTHQUAKE,
                Constants.DISASTER_STORM,
                Constants.DISASTER_OTHER
            };
            
            ArrayAdapter<String> disasterAdapter = new ArrayAdapter<>(
                    this,
                    android.R.layout.simple_dropdown_item_1line,
                    disasterTypes
            );
            binding.disasterTypeAutoComplete.setAdapter(disasterAdapter);
            
            // Set click listener to show dropdown
            binding.disasterTypeAutoComplete.setOnClickListener(v -> {
                binding.disasterTypeAutoComplete.showDropDown();
            });
            
            binding.disasterTypeAutoComplete.setOnItemClickListener((parent, view, position, id) -> {
                selectedDisasterType = disasterTypes[position];
                Log.d(TAG, "onItemClick: Selected disaster type: " + selectedDisasterType);
                binding.disasterTypeInputLayout.setError(null);
            });

            // Severity Dropdown
            String[] severities = {"Low", "Medium", "High", "Critical"};
            
            ArrayAdapter<String> severityAdapter = new ArrayAdapter<>(
                    this,
                    android.R.layout.simple_dropdown_item_1line,
                    severities
            );
            binding.severityAutoComplete.setAdapter(severityAdapter);
            
            // Set click listener to show dropdown
            binding.severityAutoComplete.setOnClickListener(v -> {
                binding.severityAutoComplete.showDropDown();
            });
            
            binding.severityAutoComplete.setOnItemClickListener((parent, view, position, id) -> {
                selectedSeverity = severities[position];
                Log.d(TAG, "onItemClick: Selected severity: " + selectedSeverity);
                binding.severityInputLayout.setError(null);
            });
            
            Log.d(TAG, "setupDropdowns: Dropdowns setup complete");
            Log.d(TAG, "setupDropdowns: Disaster types count: " + disasterTypes.length);
            Log.d(TAG, "setupDropdowns: Severities count: " + severities.length);
        } catch (Exception e) {
            Log.e(TAG, "setupDropdowns: Exception occurred", e);
            Toast.makeText(this, "Error setting up dropdowns: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void setupClickListeners() {
        try {
            if (binding == null) {
                Log.e(TAG, "setupClickListeners: Binding is null");
                return;
            }
            
            binding.submitButton.setOnClickListener(v -> {
                Log.d(TAG, "onClick: Submit clicked");
                submitDisasterReport();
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

    private void submitDisasterReport() {
        try {
            if (binding == null) return;
            
            // Validate user is logged in
            if (!sessionManager.isLoggedIn()) {
                Toast.makeText(this, "Please login to report disaster", Toast.LENGTH_LONG).show();
                Log.e(TAG, "submitDisasterReport: User not logged in");
                return;
            }
            
            String description = binding.descriptionEditText.getText().toString().trim();
            Log.d(TAG, "submitDisasterReport: Submitting report");

            // Validate inputs
            if (!validateInputs()) {
                Log.w(TAG, "submitDisasterReport: Validation failed");
                return;
            }

            // Check if location is available
            if (!isLocationAvailable) {
                Toast.makeText(this, "Location not available. Please wait or try again.", Toast.LENGTH_LONG).show();
                Log.w(TAG, "submitDisasterReport: Location not available");
                return;
            }

            // Validate coordinates
            if (currentLatitude == 0.0 && currentLongitude == 0.0) {
                Toast.makeText(this, "Invalid location data. Please try again.", Toast.LENGTH_LONG).show();
                Log.e(TAG, "submitDisasterReport: Invalid coordinates");
                return;
            }

            // Show progress
            showProgress(true);

            String userId = sessionManager.getUserId();
            String userName = sessionManager.getUserName();
            
            Log.d(TAG, "submitDisasterReport: Submitting to Supabase");
            Log.d(TAG, "submitDisasterReport: User ID: " + userId);
            Log.d(TAG, "submitDisasterReport: User Name: " + userName);
            Log.d(TAG, "submitDisasterReport: Type: " + selectedDisasterType);
            Log.d(TAG, "submitDisasterReport: Severity: " + selectedSeverity);
            Log.d(TAG, "submitDisasterReport: Location: " + currentLatitude + ", " + currentLongitude);
            Log.d(TAG, "submitDisasterReport: Description: " + description);

            // Create disaster object
            Disaster disaster = new Disaster();
            disaster.setUserId(userId);
            disaster.setUserName(userName);
            disaster.setDisasterType(selectedDisasterType);
            disaster.setDescription(description);
            disaster.setLatitude(currentLatitude);
            disaster.setLongitude(currentLongitude);
            disaster.setSeverity(selectedSeverity);
            disaster.setStatus("Active");

            // Submit to Supabase in background thread
            new Thread(new Runnable() {
                @Override
                public void run() {
                    try {
                        Log.d(TAG, "submitDisasterReport: Inserting into Supabase...");
                        boolean success = supabaseService.reportDisaster(disaster);
                        
                        // Update UI on main thread
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                showProgress(false);
                                
                                if (success) {
                                    Log.d(TAG, "submitDisasterReport: Disaster reported successfully to Supabase");
                                    Toast.makeText(ReportDisasterActivity.this, 
                                        "Disaster reported and verified! Authorities have been notified.", 
                                        Toast.LENGTH_LONG).show();
                                    
                                    // Clear form
                                    binding.descriptionEditText.setText("");
                                    binding.disasterTypeAutoComplete.setText("");
                                    binding.severityAutoComplete.setText("");
                                    selectedDisasterType = "";
                                    selectedSeverity = "";
                                    
                                    // Go back
                                    finish();
                                } else {
                                    Log.e(TAG, "submitDisasterReport: Failed to report disaster");
                                    Toast.makeText(ReportDisasterActivity.this, 
                                        "Failed to report disaster. Please check your internet connection and try again.", 
                                        Toast.LENGTH_LONG).show();
                                }
                            }
                        });
                    } catch (Exception e) {
                        Log.e(TAG, "submitDisasterReport: Exception occurred - " + e.getMessage(), e);
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                showProgress(false);
                                Toast.makeText(ReportDisasterActivity.this, 
                                    "Error: " + e.getMessage(), 
                                    Toast.LENGTH_LONG).show();
                            }
                        });
                    }
                }
            }).start();
            
        } catch (Exception e) {
            Log.e(TAG, "submitDisasterReport: Exception occurred", e);
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private boolean validateInputs() {
        try {
            if (binding == null) return false;
            
            boolean isValid = true;

            // Validate disaster type
            if (selectedDisasterType.isEmpty()) {
                binding.disasterTypeInputLayout.setError(getString(R.string.select_disaster_type));
                isValid = false;
            } else {
                binding.disasterTypeInputLayout.setError(null);
            }

            // Validate severity
            if (selectedSeverity.isEmpty()) {
                binding.severityInputLayout.setError(getString(R.string.select_severity));
                isValid = false;
            } else {
                binding.severityInputLayout.setError(null);
            }

            // Validate description
            if (descriptionIsEmpty()) {
                binding.descriptionInputLayout.setError(getString(R.string.error_empty_field));
                isValid = false;
            } else {
                binding.descriptionInputLayout.setError(null);
            }

            // Validate description length
            if (!descriptionIsEmpty() && binding.descriptionEditText.getText().toString().trim().length() < 20) {
                binding.descriptionInputLayout.setError("Description must be at least 20 characters");
                isValid = false;
            }

            return isValid;
        } catch (Exception e) {
            Log.e(TAG, "validateInputs: Exception occurred", e);
            return false;
        }
    }

    private boolean descriptionIsEmpty() {
        try {
            if (binding == null) return true;
            return binding.descriptionEditText.getText().toString().trim().isEmpty();
        } catch (Exception e) {
            Log.e(TAG, "descriptionIsEmpty: Exception occurred", e);
            return true;
        }
    }

    private void showProgress(boolean show) {
        try {
            if (binding == null) return;
            if (show) {
                binding.submitButton.setEnabled(false);
                binding.submitButton.setText(R.string.loading);
            } else {
                binding.submitButton.setEnabled(isLocationAvailable);
                binding.submitButton.setText(R.string.submit);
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
            runOnUiThread(() -> {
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
                    
                    // Enable submit button
                    binding.submitButton.setEnabled(true);
                } catch (Exception e) {
                    Log.e(TAG, "onLocationReceived runnable: Exception", e);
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
            runOnUiThread(() -> {
                try {
                    if (binding == null) return;
                    binding.locationProgressBar.setVisibility(View.GONE);
                    binding.locationTextView.setText(R.string.location_not_available);
                    isLocationAvailable = false;
                    binding.submitButton.setEnabled(false);
                    
                    Toast.makeText(ReportDisasterActivity.this, error, Toast.LENGTH_SHORT).show();
                } catch (Exception e) {
                    Log.e(TAG, "onLocationError runnable: Exception", e);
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
                    if (binding != null) {
                        binding.locationTextView.setText("Permission denied");
                    }
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "onRequestPermissionsResult: Exception occurred", e);
        }
    }
}
