package com.example.restaurantrms.presentation.menu;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.restaurantrms.R;
import com.example.restaurantrms.core.common.CurrencyFormatter;
import com.example.restaurantrms.data.models.MenuItem;
import com.example.restaurantrms.databinding.ItemMenuCardBinding;
import com.example.restaurantrms.presentation.common.StatusBadgeHelper;

/**
 * DiffUtil-backed adapter for menu items.
 */
public class MenuListAdapter extends ListAdapter<MenuItem, MenuListAdapter.ViewHolder> {

    public interface OnMenuActionListener {
        void onToggleAvailability(@NonNull MenuItem item, boolean available);
        void onEdit(@NonNull MenuItem item);
        void onDelete(@NonNull MenuItem item);
    }

    private final boolean editable;
    private final OnMenuActionListener listener;

    public MenuListAdapter(boolean editable, @NonNull OnMenuActionListener listener) {
        super(DIFF_CALLBACK);
        this.editable = editable;
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<MenuItem> DIFF_CALLBACK = new DiffUtil.ItemCallback<MenuItem>() {
        @Override
        public boolean areItemsTheSame(@NonNull MenuItem oldItem, @NonNull MenuItem newItem) {
            return oldItem.getItemId() != null && oldItem.getItemId().equals(newItem.getItemId());
        }

        @Override
        public boolean areContentsTheSame(@NonNull MenuItem oldItem, @NonNull MenuItem newItem) {
            return oldItem.equals(newItem);
        }
    };

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemMenuCardBinding binding = ItemMenuCardBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false
        );
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        MenuItem item = getItem(position);
        holder.binding.itemCategory.setText(item.getCategory().toUpperCase());
        holder.binding.itemName.setText(item.getName());
        holder.binding.itemPrice.setText(CurrencyFormatter.format(item.getPrice()));
        holder.binding.itemDescription.setText(
                item.getDescription().isEmpty() ? "No description" : item.getDescription()
        );

        if (item.isAvailable()) {
            holder.binding.itemAvailabilityBadge.setText("AVAILABLE");
            StatusBadgeHelper.applyColors(holder.binding.itemAvailabilityBadge, R.color.statusSuccess, R.color.statusSuccessBg);
        } else {
            holder.binding.itemAvailabilityBadge.setText("UNAVAILABLE");
            StatusBadgeHelper.applyColors(holder.binding.itemAvailabilityBadge, R.color.statusError, R.color.statusErrorBg);
        }

        if (editable) {
            holder.binding.availabilitySwitch.setVisibility(View.VISIBLE);
            holder.binding.editButton.setVisibility(View.VISIBLE);
            holder.binding.deleteButton.setVisibility(View.VISIBLE);

            holder.binding.availabilitySwitch.setOnCheckedChangeListener(null);
            holder.binding.availabilitySwitch.setChecked(item.isAvailable());
            holder.binding.availabilitySwitch.setOnCheckedChangeListener((buttonView, isChecked) ->
                    listener.onToggleAvailability(item, isChecked));
            holder.binding.editButton.setOnClickListener(v -> listener.onEdit(item));
            holder.binding.deleteButton.setOnClickListener(v -> listener.onDelete(item));
        } else {
            holder.binding.availabilitySwitch.setVisibility(View.GONE);
            holder.binding.editButton.setVisibility(View.GONE);
            holder.binding.deleteButton.setVisibility(View.GONE);
        }
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemMenuCardBinding binding;

        ViewHolder(ItemMenuCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
