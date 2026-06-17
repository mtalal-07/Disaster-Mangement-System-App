package com.dms.app.activities;

import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.dms.app.adapters.NotificationAdapter;
import com.dms.app.databinding.ActivityNotificationsBinding;
import com.dms.app.models.Notification;

import java.util.ArrayList;
import java.util.List;

/**
 * Notifications Activity - Display alerts and notifications (Demo)
 */
public class NotificationsActivity extends AppCompatActivity {

    private static final String TAG = "NotificationsActivity";
    private ActivityNotificationsBinding binding;
    private NotificationAdapter adapter;
    private List<Notification> notificationList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate: Starting NotificationsActivity");
        
        try {
            binding = ActivityNotificationsBinding.inflate(getLayoutInflater());
            setContentView(binding.getRoot());

            // Initialize
            notificationList = new ArrayList<>();
            
            setupRecyclerView();
            loadDummyNotifications();
            Log.d(TAG, "onCreate: NotificationsActivity initialized successfully");
        } catch (Exception e) {
            Log.e(TAG, "onCreate: Exception occurred", e);
            Toast.makeText(this, "Error initializing notifications: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void setupRecyclerView() {
        try {
            if (binding == null) {
                Log.e(TAG, "setupRecyclerView: Binding is null");
                return;
            }
            
            adapter = new NotificationAdapter(this, notificationList);
            binding.notificationRecyclerView.setLayoutManager(new LinearLayoutManager(this));
            binding.notificationRecyclerView.setAdapter(adapter);
            Log.d(TAG, "setupRecyclerView: RecyclerView setup complete");
        } catch (Exception e) {
            Log.e(TAG, "setupRecyclerView: Exception occurred", e);
            Toast.makeText(this, "Error setting up notifications list: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void loadDummyNotifications() {
        try {
            Log.d(TAG, "loadDummyNotifications: Loading demo notifications");
            
            // Add sample notifications for demo purposes
            notificationList.add(new Notification(
                    "1",
                    "Emergency Alert",
                    "Flood warning issued for your area. Please stay safe.",
                    "10 minutes ago",
                    "emergency"
            ));
            
            notificationList.add(new Notification(
                    "2",
                    "Help Request Received",
                    "Your help request has been received. Rescue team is on the way.",
                    "1 hour ago",
                    "info"
            ));
            
            notificationList.add(new Notification(
                    "3",
                    "Weather Warning",
                    "Heavy rainfall expected in the next 24 hours.",
                    "2 hours ago",
                    "warning"
            ));
            
            notificationList.add(new Notification(
                    "4",
                    "Disaster Reported",
                    "Fire reported near City Center. Avoid the area.",
                    "5 hours ago",
                    "emergency"
            ));
            
            notificationList.add(new Notification(
                    "5",
                    "System Update",
                    "New helpline numbers added to the system.",
                    "1 day ago",
                    "success"
            ));

            adapter.notifyDataSetChanged();
            Log.d(TAG, "loadDummyNotifications: Loaded " + notificationList.size() + " notifications");
        } catch (Exception e) {
            Log.e(TAG, "loadDummyNotifications: Exception occurred", e);
            Toast.makeText(this, "Error loading notifications: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}
