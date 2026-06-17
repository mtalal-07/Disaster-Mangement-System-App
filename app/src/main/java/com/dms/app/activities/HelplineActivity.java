package com.dms.app.activities;

import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.dms.app.R;
import com.dms.app.adapters.HelplineAdapter;
import com.dms.app.api.SupabaseService;
import com.dms.app.databinding.ActivityHelplineBinding;
import com.dms.app.models.Helpline;

import java.util.ArrayList;
import java.util.List;

/**
 * Helpline Activity - Display emergency contact numbers
 */
public class HelplineActivity extends AppCompatActivity {

    private static final String TAG = "HelplineActivity";
    private ActivityHelplineBinding binding;
    private SupabaseService supabaseService;
    private HelplineAdapter adapter;
    private List<Helpline> helplineList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate: Starting HelplineActivity");
        
        try {
            binding = ActivityHelplineBinding.inflate(getLayoutInflater());
            setContentView(binding.getRoot());

            // Initialize
            supabaseService = SupabaseService.getInstance();
            helplineList = new ArrayList<>();
            
            setupRecyclerView();
            fetchHelplines();
            Log.d(TAG, "onCreate: HelplineActivity initialized successfully");
        } catch (Exception e) {
            Log.e(TAG, "onCreate: Exception occurred", e);
            Toast.makeText(this, "Error initializing helplines: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void setupRecyclerView() {
        try {
            if (binding == null) {
                Log.e(TAG, "setupRecyclerView: Binding is null");
                return;
            }
            
            adapter = new HelplineAdapter(this, helplineList);
            binding.helplineRecyclerView.setLayoutManager(new LinearLayoutManager(this));
            binding.helplineRecyclerView.setAdapter(adapter);
            Log.d(TAG, "setupRecyclerView: RecyclerView setup complete");
        } catch (Exception e) {
            Log.e(TAG, "setupRecyclerView: Exception occurred", e);
            Toast.makeText(this, "Error setting up helplines list: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void fetchHelplines() {
        try {
            Log.d(TAG, "fetchHelplines: Fetching helplines from Supabase");
            
            // Fetch helplines in background thread
            new Thread(new Runnable() {
                @Override
                public void run() {
                    try {
                        final List<Helpline> helplines = supabaseService.getAllHelplines();
                        Log.d(TAG, "fetchHelplines: Got " + helplines.size() + " helplines from Supabase");
                        
                        // Update UI on main thread
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (binding != null) {
                                    binding.progressBar.setVisibility(android.view.View.GONE);
                                    helplineList.clear();
                                    helplineList.addAll(helplines);
                                    adapter.notifyDataSetChanged();
                                    
                                    if (helplines.isEmpty()) {
                                        Toast.makeText(HelplineActivity.this, 
                                            "No helplines found", 
                                            Toast.LENGTH_SHORT).show();
                                    } else {
                                        Toast.makeText(HelplineActivity.this, 
                                            "Loaded " + helplines.size() + " emergency helplines", 
                                            Toast.LENGTH_SHORT).show();
                                    }
                                }
                            }
                        });
                    } catch (Exception e) {
                        Log.e(TAG, "fetchHelplines: Error - " + e.getMessage(), e);
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (binding != null) {
                                    binding.progressBar.setVisibility(android.view.View.GONE);
                                    Toast.makeText(HelplineActivity.this, 
                                        "Error loading helplines: " + e.getMessage(), 
                                        Toast.LENGTH_LONG).show();
                                }
                            }
                        });
                    }
                }
            }).start();
            
        } catch (Exception e) {
            Log.e(TAG, "fetchHelplines: Exception occurred", e);
            Toast.makeText(this, "Error fetching helplines: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}
