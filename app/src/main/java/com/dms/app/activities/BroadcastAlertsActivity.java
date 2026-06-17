package com.dms.app.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.dms.app.api.SupabaseService;
import com.dms.app.databinding.ActivityBroadcastAlertsBinding;
import com.dms.app.utils.SessionManager;

/**
 * Broadcast Alerts Activity - Admin sends alerts saved to Supabase notifications table
 */
public class BroadcastAlertsActivity extends AppCompatActivity {

    private ActivityBroadcastAlertsBinding binding;
    private SessionManager sessionManager;
    private SupabaseService supabaseService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityBroadcastAlertsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        sessionManager = new SessionManager(this);
        supabaseService = SupabaseService.getInstance();
        setupUI();
    }

    private void setupUI() {
        binding.backButton.setOnClickListener(v -> finish());
        binding.sendAlertButton.setOnClickListener(v -> sendAlert());
    }

    private void sendAlert() {
        String alertType = binding.alertTypeSpinner.getSelectedItem().toString();
        String alertTitle = binding.alertTitleEditText.getText().toString().trim();
        String alertMessage = binding.alertMessageEditText.getText().toString().trim();

        if (alertTitle.isEmpty() || alertMessage.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        binding.progressBar.setVisibility(View.VISIBLE);
        binding.sendAlertButton.setEnabled(false);

        new Thread(() -> {
            boolean ok = supabaseService.broadcastAlert(alertTitle, alertMessage, alertType);

            runOnUiThread(() -> {
                binding.progressBar.setVisibility(View.GONE);
                binding.sendAlertButton.setEnabled(true);

                if (ok) {
                    Toast.makeText(this, "Alert broadcast successfully!", Toast.LENGTH_SHORT).show();
                    binding.alertTitleEditText.setText("");
                    binding.alertMessageEditText.setText("");
                } else {
                    Toast.makeText(this, "Failed to send alert. Check your connection.", Toast.LENGTH_LONG).show();
                }
            });
        }).start();
    }
}
