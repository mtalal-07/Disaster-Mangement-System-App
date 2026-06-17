package com.dms.app.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.dms.app.R;
import com.dms.app.databinding.ItemDisasterBinding;
import com.dms.app.models.Disaster;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Adapter for displaying disasters list
 */
public class DisasterAdapter extends RecyclerView.Adapter<DisasterAdapter.DisasterViewHolder> {

    private Context context;
    private List<Disaster> disasterList;
    private OnDisasterActionListener onDisasterActionListener;

    public interface OnDisasterActionListener {
        void onChangeStatus(Disaster disaster, int position);
        void onDelete(Disaster disaster, int position);
    }

    public DisasterAdapter(Context context, List<Disaster> disasterList) {
        this.context = context;
        this.disasterList = disasterList;
    }

    public void setOnDisasterActionListener(OnDisasterActionListener listener) {
        this.onDisasterActionListener = listener;
    }

    @NonNull
    @Override
    public DisasterViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemDisasterBinding binding = ItemDisasterBinding.inflate(
                LayoutInflater.from(context), parent, false);
        return new DisasterViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull DisasterViewHolder holder, int position) {
        Disaster disaster = disasterList.get(position);
        holder.bind(disaster);
    }

    @Override
    public int getItemCount() {
        return disasterList.size();
    }

    class DisasterViewHolder extends RecyclerView.ViewHolder {
        private ItemDisasterBinding binding;

        DisasterViewHolder(ItemDisasterBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Disaster disaster) {
            // Set disaster type
            binding.disasterTypeTextView.setText(disaster.getDisasterType());

            // Set description
            binding.descriptionTextView.setText(disaster.getDescription());

            // Set severity with color
            String severity = disaster.getSeverity() != null ? disaster.getSeverity() : "Unknown";
            binding.severityTextView.setText(severity);
            binding.severityTextView.setBackgroundColor(getSeverityColor(severity));

            // Set status with color
            String status = disaster.getStatus() != null ? disaster.getStatus() : "Pending";
            binding.statusTextView.setText(status);
            binding.statusTextView.setTextColor(getStatusColor(status));

            // Set location if available
            if (disaster.getAddress() != null && !disaster.getAddress().isEmpty()) {
                binding.addressTextView.setText(disaster.getAddress());
            } else {
                binding.addressTextView.setText(String.format(
                        Locale.getDefault(),
                        "%.4f, %.4f",
                        disaster.getLatitude(),
                        disaster.getLongitude()
                ));
            }

            // Set date
            String formattedDate = formatDate(disaster.getCreatedAt());
            binding.dateTextView.setText(formattedDate);
            
            // Add click listener to change status
            binding.statusTextView.setOnClickListener(v -> {
                if (onDisasterActionListener != null) {
                    onDisasterActionListener.onChangeStatus(disaster, getAdapterPosition());
                }
            });
            
            // Add long-click listener to delete
            binding.getRoot().setOnLongClickListener(v -> {
                if (onDisasterActionListener != null) {
                    onDisasterActionListener.onDelete(disaster, getAdapterPosition());
                }
                return true;
            });
        }

        private int getSeverityColor(String severity) {
            switch (severity.toLowerCase()) {
                case "critical":
                    return ContextCompat.getColor(context, R.color.error);
                case "high":
                    return ContextCompat.getColor(context, R.color.warning);
                case "medium":
                    return ContextCompat.getColor(context, R.color.info);
                case "low":
                    return ContextCompat.getColor(context, R.color.success);
                default:
                    return ContextCompat.getColor(context, R.color.primary);
            }
        }

        private int getStatusColor(String status) {
            switch (status.toLowerCase()) {
                case "resolved":
                    return ContextCompat.getColor(context, R.color.success);
                case "in_progress":
                    return ContextCompat.getColor(context, R.color.info);
                case "pending":
                    return ContextCompat.getColor(context, R.color.warning);
                default:
                    return ContextCompat.getColor(context, R.color.text_primary);
            }
        }

        private String formatDate(String dateString) {
            try {
                if (dateString == null || dateString.isEmpty()) {
                    return "N/A";
                }

                // Try parsing the date in ISO format
                SimpleDateFormat isoFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault());
                Date date = isoFormat.parse(dateString);

                // Format it for display
                SimpleDateFormat displayFormat = new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault());
                return displayFormat.format(date);
            } catch (Exception e) {
                // If parsing fails, return the original string
                return dateString;
            }
        }
    }

    // Update data
    public void updateData(List<Disaster> newDisasterList) {
        this.disasterList = newDisasterList;
        notifyDataSetChanged();
    }
}
