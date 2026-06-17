package com.dms.app.activities;

import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.dms.app.R;
import com.dms.app.adapters.DisasterAdapter;
import com.dms.app.adapters.SubmissionAdapter;
import com.dms.app.api.SupabaseService;
import com.dms.app.databinding.ActivityMySubmissionsBinding;
import com.dms.app.models.Disaster;
import com.dms.app.models.HelpRequest;
import com.dms.app.utils.SessionManager;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.List;

/**
 * My Submissions Activity - Display disasters and help requests submitted by user
 */
public class MySubmissionsActivity extends AppCompatActivity {

    private static final String TAG = "MySubmissionsActivity";
    private ActivityMySubmissionsBinding binding;
    private SessionManager sessionManager;
    private SupabaseService supabaseService;
    private DisasterAdapter disasterAdapter;
    private SubmissionAdapter helpRequestAdapter;
    private List<Disaster> disasterList;
    private List<HelpRequest> helpRequestList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate: Starting MySubmissionsActivity");

        try {
            // Initialize
            sessionManager = new SessionManager(this);
            supabaseService = SupabaseService.getInstance();
            binding = ActivityMySubmissionsBinding.inflate(getLayoutInflater());
            setContentView(binding.getRoot());

            disasterList = new ArrayList<>();
            helpRequestList = new ArrayList<>();

            // Setup UI
            setupToolbar();
            setupTabs();
            loadUserSubmissions();

            Log.d(TAG, "onCreate: MySubmissionsActivity initialized successfully");
        } catch (Exception e) {
            Log.e(TAG, "onCreate: Exception occurred", e);
            Toast.makeText(this, "Error initializing submissions: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void setupToolbar() {
        try {
            if (binding == null) {
                Log.e(TAG, "setupToolbar: Binding is null");
                return;
            }
            binding.toolbar.setTitle(R.string.my_submissions);
            binding.toolbar.setNavigationOnClickListener(v -> {
                Log.d(TAG, "setupToolbar: Back button clicked");
                finish();
            });
        } catch (Exception e) {
            Log.e(TAG, "setupToolbar: Exception occurred", e);
        }
    }

    private void setupTabs() {
        try {
            if (binding == null) {
                Log.e(TAG, "setupTabs: Binding is null");
                return;
            }

            // Initialize adapters
            disasterAdapter = new DisasterAdapter(this, disasterList);
            helpRequestAdapter = new SubmissionAdapter(this, helpRequestList);

            // Setup RecyclerViews
            binding.disastersRecyclerView.setLayoutManager(new LinearLayoutManager(this));
            binding.disastersRecyclerView.setAdapter(disasterAdapter);

            binding.helpRequestsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
            binding.helpRequestsRecyclerView.setAdapter(helpRequestAdapter);

            // Setup tab selection listener
            binding.tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
                @Override
                public void onTabSelected(TabLayout.Tab tab) {
                    Log.d(TAG, "onTabSelected: Tab " + tab.getPosition() + " selected");
                    if (tab.getPosition() == 0) {
                        binding.disastersRecyclerView.setVisibility(android.view.View.VISIBLE);
                        binding.helpRequestsRecyclerView.setVisibility(android.view.View.GONE);
                    } else {
                        binding.disastersRecyclerView.setVisibility(android.view.View.GONE);
                        binding.helpRequestsRecyclerView.setVisibility(android.view.View.VISIBLE);
                    }
                }

                @Override
                public void onTabUnselected(TabLayout.Tab tab) {}

                @Override
                public void onTabReselected(TabLayout.Tab tab) {}
            });

            Log.d(TAG, "setupTabs: Tabs setup complete");
        } catch (Exception e) {
            Log.e(TAG, "setupTabs: Exception occurred", e);
            Toast.makeText(this, "Error setting up tabs: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void loadUserSubmissions() {
        try {
            String userId = sessionManager.getUserId();
            if (userId == null || userId.isEmpty()) {
                Log.e(TAG, "loadUserSubmissions: User ID is null or empty");
                Toast.makeText(this, "Error: User not found", Toast.LENGTH_SHORT).show();
                return;
            }

            Log.d(TAG, "loadUserSubmissions: Loading submissions for user: " + userId);

            // Load disasters
            loadUserDisasters(userId);

            // Load help requests
            loadUserHelpRequests(userId);
        } catch (Exception e) {
            Log.e(TAG, "loadUserSubmissions: Exception occurred", e);
            Toast.makeText(this, "Error loading submissions: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void loadUserDisasters(String userId) {
        try {
            binding.disastersProgressBar.setVisibility(android.view.View.VISIBLE);

            // Load disasters on background thread
            new Thread(() -> {
                try {
                    Log.d(TAG, "loadUserDisasters: Fetching disasters for user: " + userId);
                    
                    // Get all disasters from Supabase
                    List<Disaster> allDisasters = supabaseService.getAllDisasters();
                    
                    // Filter by user ID
                    List<Disaster> userDisasters = new ArrayList<>();
                    if (allDisasters != null) {
                        for (Disaster disaster : allDisasters) {
                            if (disaster.getUserId() != null && disaster.getUserId().equals(userId)) {
                                userDisasters.add(disaster);
                            }
                        }
                    }
                    
                    // Update UI on main thread
                    runOnUiThread(() -> {
                        try {
                            binding.disastersProgressBar.setVisibility(android.view.View.GONE);
                            disasterList.clear();
                            disasterList.addAll(userDisasters);
                            disasterAdapter.notifyDataSetChanged();
                            Log.d(TAG, "loadUserDisasters: Loaded " + disasterList.size() + " disasters");

                            // Show empty state if needed
                            if (disasterList.isEmpty()) {
                                binding.disastersEmptyTextView.setVisibility(android.view.View.VISIBLE);
                            } else {
                                binding.disastersEmptyTextView.setVisibility(android.view.View.GONE);
                            }
                        } catch (Exception e) {
                            Log.e(TAG, "loadUserDisasters: Error updating UI", e);
                            binding.disastersProgressBar.setVisibility(android.view.View.GONE);
                        }
                    });
                } catch (Exception e) {
                    Log.e(TAG, "loadUserDisasters: Error fetching disasters", e);
                    runOnUiThread(() -> {
                        binding.disastersProgressBar.setVisibility(android.view.View.GONE);
                        Toast.makeText(MySubmissionsActivity.this, "Error loading disasters: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        binding.disastersEmptyTextView.setVisibility(android.view.View.VISIBLE);
                    });
                }
            }).start();
        } catch (Exception e) {
            Log.e(TAG, "loadUserDisasters: Exception occurred", e);
            binding.disastersProgressBar.setVisibility(android.view.View.GONE);
        }
    }

    private void loadUserHelpRequests(String userId) {
        try {
            binding.helpRequestsProgressBar.setVisibility(android.view.View.VISIBLE);

            // Load help requests on background thread
            new Thread(() -> {
                try {
                    Log.d(TAG, "loadUserHelpRequests: Fetching help requests for user: " + userId);
                    
                    // Get all help requests from Supabase
                    List<HelpRequest> allHelpRequests = supabaseService.getAllHelpRequests();
                    
                    // Filter by user ID
                    List<HelpRequest> userHelpRequests = new ArrayList<>();
                    if (allHelpRequests != null) {
                        for (HelpRequest helpRequest : allHelpRequests) {
                            if (helpRequest.getUserId() != null && helpRequest.getUserId().equals(userId)) {
                                userHelpRequests.add(helpRequest);
                            }
                        }
                    }
                    
                    // Update UI on main thread
                    runOnUiThread(() -> {
                        try {
                            binding.helpRequestsProgressBar.setVisibility(android.view.View.GONE);
                            helpRequestList.clear();
                            helpRequestList.addAll(userHelpRequests);
                            helpRequestAdapter.notifyDataSetChanged();
                            Log.d(TAG, "loadUserHelpRequests: Loaded " + helpRequestList.size() + " help requests");

                            // Show empty state if needed
                            if (helpRequestList.isEmpty()) {
                                binding.helpRequestsEmptyTextView.setVisibility(android.view.View.VISIBLE);
                            } else {
                                binding.helpRequestsEmptyTextView.setVisibility(android.view.View.GONE);
                            }
                        } catch (Exception e) {
                            Log.e(TAG, "loadUserHelpRequests: Error updating UI", e);
                            binding.helpRequestsProgressBar.setVisibility(android.view.View.GONE);
                        }
                    });
                } catch (Exception e) {
                    Log.e(TAG, "loadUserHelpRequests: Error fetching help requests", e);
                    runOnUiThread(() -> {
                        binding.helpRequestsProgressBar.setVisibility(android.view.View.GONE);
                        Toast.makeText(MySubmissionsActivity.this, "Error loading help requests: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        binding.helpRequestsEmptyTextView.setVisibility(android.view.View.VISIBLE);
                    });
                }
            }).start();
        } catch (Exception e) {
            Log.e(TAG, "loadUserHelpRequests: Exception occurred", e);
            binding.helpRequestsProgressBar.setVisibility(android.view.View.GONE);
        }
    }
}
