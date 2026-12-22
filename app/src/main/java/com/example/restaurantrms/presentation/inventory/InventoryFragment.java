package com.example.restaurantrms.presentation.inventory;

import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.restaurantrms.R;
import com.example.restaurantrms.core.common.DateUtils;
import com.example.restaurantrms.core.common.InputValidator;
import com.example.restaurantrms.data.models.InventoryItem;
import com.example.restaurantrms.databinding.FragmentInventoryBinding;
import com.example.restaurantrms.databinding.ItemInventoryCardBinding;
import com.example.restaurantrms.presentation.common.StatusBadgeHelper;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/**
 * Inventory management screen with search, low-stock filter, and atomic +/- stock controls.
 */
public class InventoryFragment extends Fragment {

    private FragmentInventoryBinding binding;
    private InventoryViewModel viewModel;
    private InventoryAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentInventoryBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(InventoryViewModel.class);

        adapter = new InventoryAdapter();
        binding.inventoryRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.inventoryRecyclerView.setAdapter(adapter);

        binding.searchInventoryInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                viewModel.setSearchQuery(s != null ? s.toString() : "");
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        binding.lowStockFilterChip.setOnCheckedChangeListener((buttonView, isChecked) ->
                viewModel.setLowStockOnly(isChecked));

        binding.addInventoryFab.setOnClickListener(v -> showAddStockDialog());

        viewModel.getInventory().observe(getViewLifecycleOwner(), result -> {
            switch (result.getStatus()) {
                case LOADING:
                    binding.inventoryProgress.setVisibility(View.VISIBLE);
                    binding.inventoryEmptyText.setVisibility(View.GONE);
                    break;
                case SUCCESS:
                    binding.inventoryProgress.setVisibility(View.GONE);
                    if (result.getData() != null) {
                        adapter.submitList(result.getData());
                        binding.inventoryEmptyText.setVisibility(result.getData().isEmpty() ? View.VISIBLE : View.GONE);
                    }
                    break;
                case ERROR:
                    binding.inventoryProgress.setVisibility(View.GONE);
                    Toast.makeText(requireContext(), result.getErrorMessage(), Toast.LENGTH_LONG).show();
                    break;
            }
        });
    }

    private void showAddStockDialog() {
        LinearLayout layout = new LinearLayout(requireContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        layout.setPadding(pad, pad, pad, 0);

        EditText nameInput = new EditText(requireContext());
        nameInput.setHint("Ingredient / item name");
        EditText qtyInput = new EditText(requireContext());
        qtyInput.setHint("Initial quantity");
        qtyInput.setInputType(InputType.TYPE_CLASS_NUMBER);
        EditText thresholdInput = new EditText(requireContext());
        thresholdInput.setHint("Reorder threshold");
        thresholdInput.setInputType(InputType.TYPE_CLASS_NUMBER);
        EditText unitInput = new EditText(requireContext());
        unitInput.setHint("Unit (e.g. kg, units, L)");

        layout.addView(nameInput);
        layout.addView(qtyInput);
        layout.addView(thresholdInput);
        layout.addView(unitInput);

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Add Inventory Item")
                .setView(layout)
                .setPositiveButton("Save", (d, w) -> {
                    String name = nameInput.getText().toString().trim();
                    Integer qty = InputValidator.parseNonNegativeInt(qtyInput.getText().toString());
                    Integer threshold = InputValidator.parseNonNegativeInt(thresholdInput.getText().toString());
                    String unit = unitInput.getText().toString().trim();
                    if (!InputValidator.isNotBlank(name) || qty == null || threshold == null) {
                        Toast.makeText(requireContext(), "Enter valid name, quantity, and threshold", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    InventoryItem item = new InventoryItem(
                            null, name, qty, threshold, unit.isEmpty() ? "units" : unit, System.currentTimeMillis()
                    );
                    viewModel.addItem(item).observe(getViewLifecycleOwner(), res -> {
                        if (res.isSuccess()) Toast.makeText(requireContext(), "Stock item added", Toast.LENGTH_SHORT).show();
                        else if (res.isError()) Toast.makeText(requireContext(), res.getErrorMessage(), Toast.LENGTH_SHORT).show();
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private class InventoryAdapter extends ListAdapter<InventoryItem, InventoryAdapter.Holder> {
        InventoryAdapter() {
            super(new DiffUtil.ItemCallback<InventoryItem>() {
                @Override
                public boolean areItemsTheSame(@NonNull InventoryItem oldItem, @NonNull InventoryItem newItem) {
                    return oldItem.getItemId() != null && oldItem.getItemId().equals(newItem.getItemId());
                }

                @Override
                public boolean areContentsTheSame(@NonNull InventoryItem oldItem, @NonNull InventoryItem newItem) {
                    return oldItem.equals(newItem);
                }
            });
        }

        @NonNull
        @Override
        public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new Holder(ItemInventoryCardBinding.inflate(
                    LayoutInflater.from(parent.getContext()), parent, false
            ));
        }

        @Override
        public void onBindViewHolder(@NonNull Holder holder, int position) {
            InventoryItem item = getItem(position);
            holder.row.invItemName.setText(item.getItemName());
            holder.row.invQtyText.setText(String.valueOf(item.getQuantityInStock()));
            holder.row.invMetaText.setText(
                    "Reorder <= " + item.getReorderThreshold() + " " + item.getUnit()
                            + " • Updated " + DateUtils.formatTimeOnly(item.getLastUpdated())
            );

            if (item.isLowStock()) {
                holder.row.invLowStockBadge.setVisibility(View.VISIBLE);
                StatusBadgeHelper.applyColors(holder.row.invLowStockBadge, R.color.statusError, R.color.statusErrorBg);
            } else {
                holder.row.invLowStockBadge.setVisibility(View.GONE);
            }

            holder.row.invPlusBtn.setOnClickListener(v -> {
                if (item.getItemId() != null) viewModel.adjustStock(item.getItemId(), 1);
            });
            holder.row.invMinusBtn.setOnClickListener(v -> {
                if (item.getItemId() != null && item.getQuantityInStock() > 0) {
                    viewModel.adjustStock(item.getItemId(), -1);
                }
            });
            holder.row.invDeleteBtn.setOnClickListener(v -> {
                if (item.getItemId() == null) return;
                new MaterialAlertDialogBuilder(requireContext())
                        .setTitle("Delete Stock Item")
                        .setMessage("Remove \"" + item.getItemName() + "\"?")
                        .setPositiveButton("Delete", (d, w) -> viewModel.deleteItem(item.getItemId()))
                        .setNegativeButton("Cancel", null)
                        .show();
            });
        }

        class Holder extends RecyclerView.ViewHolder {
            final ItemInventoryCardBinding row;
            Holder(ItemInventoryCardBinding row) {
                super(row.getRoot());
                this.row = row;
            }
        }
    }
}
