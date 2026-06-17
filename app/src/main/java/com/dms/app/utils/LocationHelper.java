package com.dms.app.utils;

import android.annotation.SuppressLint;
import android.content.Context;
import android.location.Location;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;

/**
 * Helper class for handling GPS location
 */
public class LocationHelper {
    
    private FusedLocationProviderClient fusedLocationClient;
    private Context context;
    private LocationListener locationListener;
    
    public interface LocationListener {
        void onLocationReceived(double latitude, double longitude);
        void onLocationError(String error);
    }
    
    public LocationHelper(Context context) {
        this.context = context;
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(context);
    }
    
    /**
     * Set location listener
     */
    public void setLocationListener(LocationListener listener) {
        this.locationListener = listener;
    }
    
    /**
     * Get current location once
     */
    @SuppressLint("MissingPermission")
    public void getCurrentLocation() {
        if (!PermissionHelper.hasLocationPermission(context)) {
            if (locationListener != null) {
                locationListener.onLocationError("Location permission not granted");
            }
            return;
        }
        
        Log.d("LocationHelper", "getCurrentLocation: Getting last known location");
        
        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(location -> {
                    if (location != null) {
                        Log.d("LocationHelper", "getCurrentLocation: Last location found - Lat: " + 
                            location.getLatitude() + ", Lng: " + location.getLongitude());
                        if (locationListener != null) {
                            locationListener.onLocationReceived(
                                    location.getLatitude(),
                                    location.getLongitude()
                            );
                        }
                    } else {
                        Log.d("LocationHelper", "getCurrentLocation: Last location null, requesting fresh location");
                        // If last location is null, request fresh location
                        requestFreshLocation();
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e("LocationHelper", "getCurrentLocation: Failed to get last location", e);
                    if (locationListener != null) {
                        locationListener.onLocationError("Failed to get location: " + e.getMessage());
                    }
                });
    }
    
    /**
     * Request a fresh location update
     */
    @SuppressLint("MissingPermission")
    private void requestFreshLocation() {
        Log.d("LocationHelper", "requestFreshLocation: Requesting fresh location update");
        
        LocationRequest locationRequest = new LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 10000)
                .setMinUpdateIntervalMillis(5000)
                .setMaxUpdates(1)
                .build();
        
        LocationCallback locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult locationResult) {
                if (locationResult != null && locationResult.getLastLocation() != null) {
                    Location location = locationResult.getLastLocation();
                    Log.d("LocationHelper", "requestFreshLocation: Fresh location received - Lat: " + 
                        location.getLatitude() + ", Lng: " + location.getLongitude());
                    if (locationListener != null) {
                        locationListener.onLocationReceived(
                                location.getLatitude(),
                                location.getLongitude()
                        );
                    }
                    // Remove updates after receiving once
                    fusedLocationClient.removeLocationUpdates(this);
                }
            }
        };
        
        try {
            fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, Looper.getMainLooper());
            Log.d("LocationHelper", "requestFreshLocation: Location updates requested");
            
            // Set a timeout of 15 seconds
            new android.os.Handler(Looper.getMainLooper()).postDelayed(() -> {
                fusedLocationClient.removeLocationUpdates(locationCallback);
                Log.w("LocationHelper", "requestFreshLocation: Location request timed out");
                if (locationListener != null) {
                    locationListener.onLocationError("Location request timed out. Please try again.");
                }
            }, 15000);
        } catch (Exception e) {
            Log.e("LocationHelper", "requestFreshLocation: Exception occurred", e);
            if (locationListener != null) {
                locationListener.onLocationError("Failed to request location: " + e.getMessage());
            }
        }
    }
    
    /**
     * Show location settings error toast
     */
    public void showLocationError() {
        Toast.makeText(context, "Please enable location services", Toast.LENGTH_LONG).show();
    }
}
