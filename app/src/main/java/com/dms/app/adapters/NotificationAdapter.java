package com.dms.app.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.dms.app.R;
import com.dms.app.databinding.ItemNotificationBinding;
import com.dms.app.models.Notification;

import java.util.List;

/**
 * Adapter for displaying notifications list
 */
public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.NotificationViewHolder> {

    private Context context;
    private List<Notification> notificationList;

    public NotificationAdapter(Context context, List<Notification> notificationList) {
        this.context = context;
        this.notificationList = notificationList;
    }

    @NonNull
    @Override
    public NotificationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemNotificationBinding binding = ItemNotificationBinding.inflate(
                LayoutInflater.from(context), parent, false);
        return new NotificationViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull NotificationViewHolder holder, int position) {
        Notification notification = notificationList.get(position);
        holder.bind(notification);
    }

    @Override
    public int getItemCount() {
        return notificationList.size();
    }

    class NotificationViewHolder extends RecyclerView.ViewHolder {
        private ItemNotificationBinding binding;

        NotificationViewHolder(ItemNotificationBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Notification notification) {
            // Set data
            binding.titleTextView.setText(notification.getTitle());
            binding.messageTextView.setText(notification.getMessage());
            binding.timeTextView.setText(notification.getTime());

            // Set icon color based on type
            int iconColor = getIconColorForType(notification.getType());
            binding.iconImageView.setColorFilter(ContextCompat.getColor(context, iconColor));
        }

        private int getIconColorForType(String type) {
            if (type == null) return R.color.info;
            
            switch (type.toLowerCase()) {
                case "emergency":
                    return R.color.error;
                case "warning":
                    return R.color.warning;
                case "info":
                    return R.color.info;
                case "success":
                    return R.color.success;
                default:
                    return R.color.info;
            }
        }
    }

    // Update data
    public void updateData(List<Notification> newNotificationList) {
        this.notificationList = newNotificationList;
        notifyDataSetChanged();
    }
}
