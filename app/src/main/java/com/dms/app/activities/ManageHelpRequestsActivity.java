package com.dms.app.activities;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.dms.app.adapters.HelpRequestAdapter;
import com.dms.app.api.SupabaseService;
import com.dms.app.databinding.ActivityManageHelpRequestsBinding;
import com.dms.app.models.HelpRequest;

import java.util.ArrayList;
import java.util.List;

/**
 * Manage Help Requests Activity - Admin views and manages all help requests from Supabase
 */
public class ManageHelpRequestsActivity extends AppCompatActivity {

    private ActivityManageHelpRequestsBinding binding;
    private HelpRequestAdapter helpRequestAdapter;
    private List<HelpRequest> helpRequestList = new ArrayList<>();
    private SupabaseService supabaseService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityManageHelpRequestsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        supabaseService = SupabaseService.getInstance();
        setupUI();
        loadHelpRequests();
    }

    private void setupUI() {
        binding.toolbarTitle.setText("Manage Help Requests");
        binding.backButton.setOnClickListener(v -> finish());

        binding.helpRequestsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        helpRequestAdapter = new HelpRequestAdapter(helpRequestList);
        helpRequestAdapter.setOnItemClickListener((helpRequest, position) -> {
            showStatusDialog(helpRequest, position);
        });
        binding.helpRequestsRecyclerView.setAdapter(helpRequestAdapter);

        binding.refreshButton.setOnClickListener(v -> loadHelpRequests());
    }

    private void loadHelpRequests() {
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.emptyStateText.setVisibility(View.GONE);

        new Thread(() -> {
            List<HelpRequest> result = supabaseService.getAllHelpRequestsAdmin();

            runOnUiThread(() -> {
                binding.progressBar.setVisibility(View.GONE);
                helpRequestList.clear();
                if (result != null) helpRequestList.addAll(result);
                helpRequestAdapter.notifyDataSetChanged();

                if (helpRequestList.isEmpty()) {
                    binding.emptyStateText.setVisibility(View.VISIBLE);
                    binding.emptyStateText.setText("No help requests found.");
                } else {
                    binding.emptyStateText.setVisibility(View.GONE);
                }
            });
        }).start();
    }

    /**
     * Called by adapter when admin wants to update request status
     */
    public void showStatusDialog(HelpRequest request, int position) {
        String[] statuses = {"Pending", "Assigned", "In Progress", "Resolved", "Closed"};
        int currentStatusIndex = 0;
        
        // Find current status index
        if (request.getStatus() != null) {
            for (int i = 0; i < statuses.length; i++) {
                if (statuses[i].equals(request.getStatus())) {
                    currentStatusIndex = i;
                    break;
                }
            }
        }
        
        new AlertDialog.Builder(this)
                .setTitle("Update Help Request Status")
                .setSingleChoiceItems(statuses, currentStatusIndex, (dialog, which) -> {
                    String newStatus = statuses[which];
                    dialog.dismiss();
                    
                    // Show confirmation
                    new AlertDialog.Builder(this)
                            .setTitle("Confirm Status Change")
                            .setMessage("Change status to " + newStatus + "?")
                            .setPositiveButton("Yes", (confirmDialog, confirmWhich) -> {
                                updateStatus(request, newStatus, position);
                            })
                            .setNegativeButton("No", null)
                            .show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
    
    private void updateStatus(HelpRequest request, String newStatus, int position) {
        binding.progressBar.setVisibility(View.VISIBLE);
        
        new Thread(() -> {
            boolean ok = supabaseService.updateHelpRequestStatus(request.getId(), newStatus);
            runOnUiThread(() -> {
                binding.progressBar.setVisibility(View.GONE);
                if (ok) {
                    request.setStatus(newStatus);
                    helpRequestAdapter.notifyItemChanged(position);
                    Toast.makeText(this, "Status updated to " + newStatus, Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Failed to update status", Toast.LENGTH_SHORT).show();
                }
            });
        }).start();
    }
}
