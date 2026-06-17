package com.dms.app.activities;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.dms.app.R;
import com.dms.app.adapters.HelplineAdapter;
import com.dms.app.api.SupabaseService;
import com.dms.app.databinding.ActivityManageHelplinesBinding;
import com.dms.app.models.Helpline;

import java.util.ArrayList;
import java.util.List;

/**
 * Manage Helplines Activity - Admin manages helplines from Supabase
 */
public class ManageHelplinesActivity extends AppCompatActivity {

    private ActivityManageHelplinesBinding binding;
    private HelplineAdapter helplineAdapter;
    private List<Helpline> helplineList = new ArrayList<>();
    private SupabaseService supabaseService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityManageHelplinesBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        supabaseService = SupabaseService.getInstance();
        setupUI();
        loadHelplines();
    }

    private void setupUI() {
        binding.toolbarTitle.setText("Manage Helplines");
        binding.backButton.setOnClickListener(v -> finish());

        binding.helplinesRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        helplineAdapter = new HelplineAdapter(this, helplineList);
        binding.helplinesRecyclerView.setAdapter(helplineAdapter);

        binding.refreshButton.setOnClickListener(v -> loadHelplines());

        binding.addHelplineButton.setOnClickListener(v -> showAddHelplineDialog());
    }

    private void loadHelplines() {
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.emptyStateText.setVisibility(View.GONE);

        new Thread(() -> {
            List<Helpline> result = supabaseService.getAllHelplinesAdmin();

            runOnUiThread(() -> {
                binding.progressBar.setVisibility(View.GONE);
                helplineList.clear();
                if (result != null) helplineList.addAll(result);
                helplineAdapter.notifyDataSetChanged();

                if (helplineList.isEmpty()) {
                    binding.emptyStateText.setVisibility(View.VISIBLE);
                    binding.emptyStateText.setText("No helplines found.");
                } else {
                    binding.emptyStateText.setVisibility(View.GONE);
                }
            });
        }).start();
    }

    private void showAddHelplineDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_helpline, null);
        EditText nameEdit = dialogView.findViewById(R.id.nameEditText);
        EditText phoneEdit = dialogView.findViewById(R.id.phoneEditText);
        EditText typeEdit = dialogView.findViewById(R.id.typeEditText);
        EditText addressEdit = dialogView.findViewById(R.id.addressEditText);

        new AlertDialog.Builder(this)
                .setTitle("Add Helpline")
                .setView(dialogView)
                .setPositiveButton("Add", (dialog, which) -> {
                    String name = nameEdit.getText().toString().trim();
                    String phone = phoneEdit.getText().toString().trim();
                    String type = typeEdit.getText().toString().trim();
                    String address = addressEdit.getText().toString().trim();

                    if (name.isEmpty() || phone.isEmpty() || type.isEmpty()) {
                        Toast.makeText(this, "Name, phone and type are required", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    Helpline helpline = new Helpline();
                    helpline.setName(name);
                    helpline.setPhoneNumber(phone);
                    helpline.setType(type);
                    helpline.setAddress(address);
                    helpline.setLatitude(0.0);
                    helpline.setLongitude(0.0);

                    binding.progressBar.setVisibility(View.VISIBLE);
                    new Thread(() -> {
                        boolean ok = supabaseService.addHelpline(helpline);
                        runOnUiThread(() -> {
                            binding.progressBar.setVisibility(View.GONE);
                            if (ok) {
                                Toast.makeText(this, "Helpline added successfully", Toast.LENGTH_SHORT).show();
                                loadHelplines();
                            } else {
                                Toast.makeText(this, "Failed to add helpline", Toast.LENGTH_SHORT).show();
                            }
                        });
                    }).start();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    /**
     * Called by adapter to delete a helpline
     */
    public void confirmDeleteHelpline(Helpline helpline, int position) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Helpline")
                .setMessage("Delete \"" + helpline.getName() + "\"?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    new Thread(() -> {
                        boolean ok = supabaseService.deleteHelpline(helpline.getId());
                        runOnUiThread(() -> {
                            if (ok) {
                                helplineList.remove(position);
                                helplineAdapter.notifyItemRemoved(position);
                                Toast.makeText(this, "Helpline deleted", Toast.LENGTH_SHORT).show();
                                if (helplineList.isEmpty()) {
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
