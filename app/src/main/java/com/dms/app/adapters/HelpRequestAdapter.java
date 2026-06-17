package com.dms.app.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.dms.app.databinding.ItemSubmissionBinding;
import com.dms.app.models.HelpRequest;

import java.util.List;

/**
 * Adapter for displaying help requests list
 */
public class HelpRequestAdapter extends RecyclerView.Adapter<HelpRequestAdapter.HelpRequestViewHolder> {

    private List<HelpRequest> helpRequestList;
    private OnItemClickListener onItemClickListener;

    public interface OnItemClickListener {
        void onItemClick(HelpRequest helpRequest, int position);
    }

    public HelpRequestAdapter(List<HelpRequest> helpRequestList) {
        this.helpRequestList = helpRequestList;
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.onItemClickListener = listener;
    }

    @NonNull
    @Override
    public HelpRequestViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemSubmissionBinding binding = ItemSubmissionBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new HelpRequestViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull HelpRequestViewHolder holder, int position) {
        HelpRequest helpRequest = helpRequestList.get(position);
        holder.bind(helpRequest);
    }

    @Override
    public int getItemCount() {
        return helpRequestList.size();
    }

    class HelpRequestViewHolder extends RecyclerView.ViewHolder {
        private ItemSubmissionBinding binding;

        HelpRequestViewHolder(ItemSubmissionBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(HelpRequest helpRequest) {
            binding.messageTextView.setText(helpRequest.getMessage());
            binding.statusTextView.setText(helpRequest.getStatus() != null ? helpRequest.getStatus() : "Pending");
            binding.addressTextView.setText(helpRequest.getAddress() != null ? helpRequest.getAddress() : "");
            
            // Add click listener to open status dialog
            binding.getRoot().setOnClickListener(v -> {
                if (onItemClickListener != null) {
                    onItemClickListener.onItemClick(helpRequest, getAdapterPosition());
                }
            });
        }
    }
}
