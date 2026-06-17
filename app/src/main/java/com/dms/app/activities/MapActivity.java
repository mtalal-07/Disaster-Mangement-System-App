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
import com.dms.app.api.ApiClient;
import com.dms.app.api.ApiService;
import com.dms.app.databinding.ActivityMapBinding;
import com.dms.app.models.Disaster;
import com.dms.app.models.Helpline;
import com.dms.app.utils.LocationHelper;
import com.dms.app.utils.PermissionHelper;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Map Activity - Display disasters and helplines on Google Maps
 */
public class MapActivity extends AppCompatActivity implements OnMapReadyCallback {

    private static final String TAG = "MapActivity";
    private ActivityMapBinding binding;
    private GoogleMap mMap;
    private ApiService apiService;
    private LocationHelper locationHelper;
    
    private double currentLatitude = 0.0;
    private double currentLongitude = 0.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate: Starting MapActivity");
        
        try {
            binding = ActivityMapBinding.inflate(getLayoutInflater());
            setContentView(binding.getRoot());

            // Initialize
            apiService = ApiClient.getClient().create(ApiService.class);
            locationHelper = new LocationHelper(this);

            // Obtain the SupportMapFragment and get notified when the map is ready
            SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                    .findFragmentById(R.id.map);
            if (mapFragment != null) {
                Log.d(TAG, "onCreate: Map fragment found, getting map");
                mapFragment.getMapAsync(this);
            } else {
                Log.e(TAG, "onCreate: Map fragment not found");
                Toast.makeText(this, "Error loading map", Toast.LENGTH_SHORT).show();
            }

            // Request location permission and fetch data
            if (PermissionHelper.hasLocationPermission(this)) {
                fetchCurrentLocation();
            } else {
                Log.d(TAG, "onCreate: Requesting location permission");
                PermissionHelper.requestLocationPermission(this);
            }
            
            Log.d(TAG, "onCreate: MapActivity initialized successfully");
        } catch (Exception e) {
            Log.e(TAG, "onCreate: Exception occurred", e);
            Toast.makeText(this, "Error initializing map: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        try {
            Log.d(TAG, "onMapReady: Map ready callback");
            mMap = googleMap;

            // Enable zoom controls
            mMap.getUiSettings().setZoomControlsEnabled(true);
            mMap.getUiSettings().setCompassEnabled(true);
            
            // Set default zoom
            LatLng defaultLocation = new LatLng(20.5937, 78.9629); // Default: India
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLocation, 5));
            
            // Fetch disasters and helplines
            fetchDisasters();
            fetchHelplines();
            
            Log.d(TAG, "onMapReady: Map setup complete");
        } catch (Exception e) {
            Log.e(TAG, "onMapReady: Exception occurred", e);
            Toast.makeText(this, "Error setting up map: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void fetchCurrentLocation() {
        try {
            Log.d(TAG, "fetchCurrentLocation: Getting location");
            locationHelper.setLocationListener(new LocationHelper.LocationListener() {
                @Override
                public void onLocationReceived(double latitude, double longitude) {
                    try {
                        Log.d(TAG, "onLocationReceived: Lat=" + latitude + ", Lng=" + longitude);
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                try {
                                    currentLatitude = latitude;
                                    currentLongitude = longitude;
                                    
                                    // Add marker for current location
                                    if (mMap != null) {
                                        LatLng myLocation = new LatLng(latitude, longitude);
                                        mMap.addMarker(new MarkerOptions()
                                                .position(myLocation)
                                                .title("Your Location")
                                                .icon(BitmapDescriptorFactory.defaultMarker(
                                                        BitmapDescriptorFactory.HUE_AZURE)));
                                        
                                        // Move camera to current location
                                        mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(myLocation, 12));
                                    }
                                } catch (Exception e) {
                                    Log.e(TAG, "onLocationReceived runnable: Exception", e);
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
                                    Toast.makeText(MapActivity.this, 
                                        "Could not get current location: " + error, 
                                        Toast.LENGTH_SHORT).show();
                                } catch (Exception e) {
                                    Log.e(TAG, "onLocationError runnable: Exception", e);
                                }
                            }
                        });
                    } catch (Exception e) {
                        Log.e(TAG, "onLocationError: Exception occurred", e);
                    }
                }
            });
            
            locationHelper.getCurrentLocation();
        } catch (Exception e) {
            Log.e(TAG, "fetchCurrentLocation: Exception occurred", e);
        }
    }

    private void fetchDisasters() {
        try {
            Log.d(TAG, "fetchDisasters: Fetching disasters");
            apiService.getAllDisasters().enqueue(new Callback<List<Disaster>>() {
                @Override
                public void onResponse(Call<List<Disaster>> call, Response<List<Disaster>> response) {
                    try {
                        if (binding != null) {
                            binding.progressBar.setVisibility(View.GONE);
                        }
                        
                        if (response.isSuccessful() && response.body() != null) {
                            List<Disaster> disasters = response.body();
                            Log.d(TAG, "onResponse: Got " + disasters.size() + " disasters");
                            
                            if (disasters.isEmpty()) {
                                Toast.makeText(MapActivity.this, 
                                    R.string.no_disasters, 
                                    Toast.LENGTH_SHORT).show();
                                return;
                            }
                            
                            // Add markers for each disaster
                            for (Disaster disaster : disasters) {
                                addDisasterMarker(disaster);
                            }
                        } else {
                            Log.e(TAG, "onResponse: Response unsuccessful");
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "onResponse: Exception occurred", e);
                    }
                }

                @Override
                public void onFailure(Call<List<Disaster>> call, Throwable t) {
                    try {
                        Log.e(TAG, "onFailure: Failed to load disasters", t);
                        if (binding != null) {
                            binding.progressBar.setVisibility(View.GONE);
                        }
                        Toast.makeText(MapActivity.this, 
                            "Failed to load disasters: " + t.getMessage(), 
                            Toast.LENGTH_SHORT).show();
                    } catch (Exception e) {
                        Log.e(TAG, "onFailure: Exception occurred", e);
                    }
                }
            });
        } catch (Exception e) {
            Log.e(TAG, "fetchDisasters: Exception occurred", e);
        }
    }

    private void fetchHelplines() {
        try {
            Log.d(TAG, "fetchHelplines: Fetching helplines");
            apiService.getAllHelplines().enqueue(new Callback<List<Helpline>>() {
                @Override
                public void onResponse(Call<List<Helpline>> call, Response<List<Helpline>> response) {
                    try {
                        if (response.isSuccessful() && response.body() != null) {
                            List<Helpline> helplines = response.body();
                            Log.d(TAG, "onResponse: Got " + helplines.size() + " helplines");
                            
                            // Add markers for each helpline
                            for (Helpline helpline : helplines) {
                                addHelplineMarker(helpline);
                            }
                        } else {
                            Log.e(TAG, "onResponse: Response unsuccessful");
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "onResponse: Exception occurred", e);
                    }
                }

                @Override
                public void onFailure(Call<List<Helpline>> call, Throwable t) {
                    try {
                        Log.e(TAG, "onFailure: Failed to load helplines", t);
                        Toast.makeText(MapActivity.this, 
                            "Failed to load helplines: " + t.getMessage(), 
                            Toast.LENGTH_SHORT).show();
                    } catch (Exception e) {
                        Log.e(TAG, "onFailure: Exception occurred", e);
                    }
                }
            });
        } catch (Exception e) {
            Log.e(TAG, "fetchHelplines: Exception occurred", e);
        }
    }

    private void addDisasterMarker(Disaster disaster) {
        try {
            if (mMap == null || disaster == null) return;
            
            LatLng location = new LatLng(disaster.getLatitude(), disaster.getLongitude());
            
            // Choose color based on disaster type
            float color = getDisasterMarkerColor(disaster.getDisasterType());
            
            Marker marker = mMap.addMarker(new MarkerOptions()
                    .position(location)
                    .title(disaster.getDisasterType())
                    .snippet(disaster.getDescription())
                    .icon(BitmapDescriptorFactory.defaultMarker(color)));
            
            // Store disaster data in marker tag
            if (marker != null) {
                marker.setTag(disaster);
            }
        } catch (Exception e) {
            Log.e(TAG, "addDisasterMarker: Exception occurred", e);
        }
    }

    private void addHelplineMarker(Helpline helpline) {
        try {
            if (mMap == null || helpline == null) return;
            
            LatLng location = new LatLng(helpline.getLatitude(), helpline.getLongitude());
            
            Marker marker = mMap.addMarker(new MarkerOptions()
                    .position(location)
                    .title(helpline.getName())
                    .snippet(helpline.getType() + "\n" + helpline.getPhoneNumber())
                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN)));
            
            // Store helpline data in marker tag
            if (marker != null) {
                marker.setTag(helpline);
            }
        } catch (Exception e) {
            Log.e(TAG, "addHelplineMarker: Exception occurred", e);
        }
    }

    private float getDisasterMarkerColor(String disasterType) {
        try {
            if (disasterType == null) return BitmapDescriptorFactory.HUE_RED;
            
            switch (disasterType.toLowerCase()) {
                case "flood":
                    return BitmapDescriptorFactory.HUE_BLUE;
                case "fire":
                    return BitmapDescriptorFactory.HUE_ORANGE;
                case "earthquake":
                    return BitmapDescriptorFactory.HUE_VIOLET;
                case "storm":
                    return BitmapDescriptorFactory.HUE_AZURE;
                default:
                    return BitmapDescriptorFactory.HUE_RED;
            }
        } catch (Exception e) {
            Log.e(TAG, "getDisasterMarkerColor: Exception occurred", e);
            return BitmapDescriptorFactory.HUE_RED;
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, 
                                          @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        try {
            Log.d(TAG, "onRequestPermissionsResult: requestCode=" + requestCode);
            
            if (requestCode == PermissionHelper.LOCATION_PERMISSION_REQUEST_CODE) {
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    Log.d(TAG, "onRequestPermissionsResult: Location permission granted");
                    fetchCurrentLocation();
                } else {
                    Log.w(TAG, "onRequestPermissionsResult: Permission denied");
                    Toast.makeText(this, R.string.permission_denied, Toast.LENGTH_LONG).show();
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "onRequestPermissionsResult: Exception occurred", e);
        }
    }
}
