package com.dms.app.adapters;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.dms.app.R;
import com.dms.app.databinding.ItemHelplineBinding;
import com.dms.app.models.Helpline;
import com.dms.app.utils.PermissionHelper;

import java.util.List;

/**
 * Adapter for displaying helpline list
 */
public class HelplineAdapter extends RecyclerView.Adapter<HelplineAdapter.HelplineViewHolder> {

    private Context context;
    private List<Helpline> helplineList;

    public HelplineAdapter(Context context, List<Helpline> helplineList) {
        this.context = context;
        this.helplineList = helplineList;
    }

    @NonNull
    @Override
    public HelplineViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemHelplineBinding binding = ItemHelplineBinding.inflate(
                LayoutInflater.from(context), parent, false);
        return new HelplineViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull HelplineViewHolder holder, int position) {
        Helpline helpline = helplineList.get(position);
        holder.bind(helpline);
    }

    @Override
    public int getItemCount() {
        return helplineList.size();
    }

    class HelplineViewHolder extends RecyclerView.ViewHolder {
        private ItemHelplineBinding binding;

        HelplineViewHolder(ItemHelplineBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Helpline helpline) {
            // Set data
            binding.nameTextView.setText(helpline.getName());
            binding.typeTextView.setText(helpline.getType());
            binding.phoneTextView.setText(helpline.getPhoneNumber());

            // Set icon based on type
            int iconColor = getIconColorForType(helpline.getType());
            binding.iconImageView.setColorFilter(iconColor);

            // Call button click listener
            binding.callButton.setOnClickListener(v -> makeCall(helpline));
        }

        private void makeCall(Helpline helpline) {
            String phoneNumber = helpline.getPhoneNumber();
            
            // Check permission
            if (PermissionHelper.hasPhoneCallPermission(context)) {
                Intent intent = new Intent(Intent.ACTION_DIAL);
                intent.setData(Uri.parse("tel:" + phoneNumber));
                context.startActivity(intent);
            } else {
                PermissionHelper.requestPhoneCallPermission(
                        (android.app.Activity) context);
                Toast.makeText(context, 
                    R.string.permission_call_rationale, 
                    Toast.LENGTH_SHORT).show();
            }
        }

        private int getIconColorForType(String type) {
            if (type == null) return context.getColor(R.color.primary);
            
            switch (type.toLowerCase()) {
                case "hospital":
                    return context.getColor(R.color.hospital_color);
                case "police":
                    return context.getColor(R.color.police_color);
                case "rescue":
                    return context.getColor(R.color.rescue_color);
                case "fire station":
                    return context.getColor(R.color.fire_station_color);
                default:
                    return context.getColor(R.color.primary);
            }
        }
    }

    // Update data
    public void updateData(List<Helpline> newHelplineList) {
        this.helplineList = newHelplineList;
        notifyDataSetChanged();
    }
}
