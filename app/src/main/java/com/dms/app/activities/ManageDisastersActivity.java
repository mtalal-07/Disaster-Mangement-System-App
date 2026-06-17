package com.dms.app.activities;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.dms.app.adapters.DisasterAdapter;
import com.dms.app.api.SupabaseService;
import com.dms.app.databinding.ActivityManageDisastersBinding;
import com.dms.app.models.Disaster;

import java.util.ArrayList;
import java.util.List;

/**
 * Manage Disasters Activity - Admin views and manages all disaster reports from Supabase
 */
public class ManageDisastersActivity extends AppCompatActivity {

    private ActivityManageDisastersBinding binding;
    private DisasterAdapter disasterAdapter;
    private List<Disaster> disasterList = new ArrayList<>();
    private SupabaseService supabaseService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityManageDisastersBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        supabaseService = SupabaseService.getInstance();
        setupUI();
        loadDisasters();
    }

    private void setupUI() {
        binding.toolbarTitle.setText("Manage Disasters");
        binding.backButton.setOnClickListener(v -> finish());

        binding.disastersRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        disasterAdapter = new DisasterAdapter(this, disasterList);
        disasterAdapter.setOnDisasterActionListener(new DisasterAdapter.OnDisasterActionListener() {
            @Override
            public void onChangeStatus(Disaster disaster, int position) {
                showStatusDialog(disaster, position);
            }

            @Override
            public void onDelete(Disaster disaster, int position) {
                confirmDelete(disaster, position);
            }
        });
        binding.disastersRecyclerView.setAdapter(disasterAdapter);

        binding.refreshButton.setOnClickListener(v -> loadDisasters());
    }

    private void loadDisasters() {
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.emptyStateText.setVisibility(View.GONE);

        new Thread(() -> {
            List<Disaster> result = supabaseService.getAllDisastersAdmin();

            runOnUiThread(() -> {
                binding.progressBar.setVisibility(View.GONE);
                disasterList.clear();
                if (result != null) disasterList.addAll(result);
                disasterAdapter.notifyDataSetChanged();

                if (disasterList.isEmpty()) {
                    binding.emptyStateText.setVisibility(View.VISIBLE);
                    binding.emptyStateText.setText("No disasters reported yet.");
                } else {
                    binding.emptyStateText.setVisibility(View.GONE);
                }
            });
        }).start();
    }

    /**
     * Called by adapter when admin clicks status to update disaster status
     */
    public void showStatusDialog(Disaster disaster, int position) {
        String[] statuses = {"Active", "Contained", "Resolved", "Archived"};
        int currentStatusIndex = 0;
        
        // Find current status index
        if (disaster.getStatus() != null) {
            for (int i = 0; i < statuses.length; i++) {
                if (statuses[i].equals(disaster.getStatus())) {
                    currentStatusIndex = i;
                    break;
                }
            }
        }
        
        new AlertDialog.Builder(this)
                .setTitle("Update Disaster Status")
                .setSingleChoiceItems(statuses, currentStatusIndex, (dialog, which) -> {
                    String newStatus = statuses[which];
                    dialog.dismiss();
                    
                    // Show confirmation
                    new AlertDialog.Builder(this)
                            .setTitle("Confirm Status Change")
                            .setMessage("Change status to " + newStatus + "?")
                            .setPositiveButton("Yes", (confirmDialog, confirmWhich) -> {
                                updateDisasterStatus(disaster, newStatus, position);
                            })
                            .setNegativeButton("No", null)
                            .show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
    
    private void updateDisasterStatus(Disaster disaster, String newStatus, int position) {
        binding.progressBar.setVisibility(View.VISIBLE);
        
        new Thread(() -> {
            boolean ok = supabaseService.updateDisasterStatus(disaster.getId(), newStatus);
            runOnUiThread(() -> {
                binding.progressBar.setVisibility(View.GONE);
                if (ok) {
                    disaster.setStatus(newStatus);
                    disasterAdapter.notifyItemChanged(position);
                    Toast.makeText(this, "Status updated to " + newStatus, Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Failed to update status", Toast.LENGTH_SHORT).show();
                }
            });
        }).start();
    }

    /**
     * Called by adapter when admin wants to delete a disaster
     */
    public void confirmDelete(Disaster disaster, int position) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Disaster")
                .setMessage("Are you sure you want to delete this disaster report?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    new Thread(() -> {
                        boolean ok = supabaseService.deleteDisaster(disaster.getId());
                        runOnUiThread(() -> {
                            if (ok) {
                                disasterList.remove(position);
                                disasterAdapter.notifyItemRemoved(position);
                                Toast.makeText(this, "Disaster deleted", Toast.LENGTH_SHORT).show();
                                if (disasterList.isEmpty()) {
                                    binding.emptyStateText.setVisibility(View.VISIBLE);
                                }
                            } else {
                                Toast.makeText(this, "Failed to delete", Toast.LENGTH_SHORT).show();
                            }
                        });
                    }).start();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
