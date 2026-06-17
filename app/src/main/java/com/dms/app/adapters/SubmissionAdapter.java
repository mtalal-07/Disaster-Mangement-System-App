package com.dms.app.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.dms.app.R;
import com.dms.app.databinding.ItemSubmissionBinding;
import com.dms.app.models.HelpRequest;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Adapter for displaying help requests/submissions list
 */
public class SubmissionAdapter extends RecyclerView.Adapter<SubmissionAdapter.SubmissionViewHolder> {

    private Context context;
    private List<HelpRequest> helpRequestList;

    public SubmissionAdapter(Context context, List<HelpRequest> helpRequestList) {
        this.context = context;
        this.helpRequestList = helpRequestList;
    }

    @NonNull
    @Override
    public SubmissionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemSubmissionBinding binding = ItemSubmissionBinding.inflate(
                LayoutInflater.from(context), parent, false);
        return new SubmissionViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull SubmissionViewHolder holder, int position) {
        HelpRequest helpRequest = helpRequestList.get(position);
        holder.bind(helpRequest);
    }

    @Override
    public int getItemCount() {
        return helpRequestList.size();
    }

    class SubmissionViewHolder extends RecyclerView.ViewHolder {
        private ItemSubmissionBinding binding;

        SubmissionViewHolder(ItemSubmissionBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(HelpRequest helpRequest) {
            // Set message
            binding.messageTextView.setText(helpRequest.getMessage());

            // Set status with color
            String status = helpRequest.getStatus() != null ? helpRequest.getStatus() : "Pending";
            binding.statusTextView.setText(status);
            binding.statusTextView.setTextColor(getStatusColor(status));

            // Set location if available
            if (helpRequest.getAddress() != null && !helpRequest.getAddress().isEmpty()) {
                binding.addressTextView.setText(helpRequest.getAddress());
            } else {
                binding.addressTextView.setText(String.format(
                        Locale.getDefault(),
                        "%.4f, %.4f",
                        helpRequest.getLatitude(),
                        helpRequest.getLongitude()
                ));
            }

            // Set date
            String formattedDate = formatDate(helpRequest.getCreatedAt());
            binding.dateTextView.setText(formattedDate);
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
    public void updateData(List<HelpRequest> newHelpRequestList) {
        this.helpRequestList = newHelpRequestList;
        notifyDataSetChanged();
    }
}
