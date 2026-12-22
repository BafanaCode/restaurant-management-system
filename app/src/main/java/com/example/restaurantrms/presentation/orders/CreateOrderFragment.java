package com.example.restaurantrms.presentation.orders;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.restaurantrms.core.common.CurrencyFormatter;
import com.example.restaurantrms.core.common.InputValidator;
import com.example.restaurantrms.data.models.MenuItem;
import com.example.restaurantrms.data.models.OrderItem;
import com.example.restaurantrms.data.models.RestaurantTable;
import com.example.restaurantrms.databinding.FragmentCreateOrderBinding;
import com.example.restaurantrms.databinding.ItemPosMenuRowBinding;
import com.example.restaurantrms.presentation.main.SessionViewModel;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Waiter POS screen for composing multi-item orders from live menu_items with VAT calculation.
 */
public class CreateOrderFragment extends Fragment {

    private FragmentCreateOrderBinding binding;
    private OrdersViewModel ordersViewModel;
    private SessionViewModel sessionViewModel;
    private PosMenuAdapter adapter;
    private final Map<String, String> tableNumberToId = new HashMap<>();
    private String currentUid;
    private boolean isSubmitting = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentCreateOrderBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        ordersViewModel = new ViewModelProvider(this).get(OrdersViewModel.class);
        sessionViewModel = new ViewModelProvider(requireActivity()).get(SessionViewModel.class);

        ordersViewModel.startObservingPosCatalog();

        adapter = new PosMenuAdapter();
        binding.posMenuRecycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.posMenuRecycler.setAdapter(adapter);

        sessionViewModel.getCurrentUser().observe(getViewLifecycleOwner(), user -> {
            if (user != null) {
                currentUid = user.getUid();
            }
        });

        ordersViewModel.getAvailableMenu().observe(getViewLifecycleOwner(), res -> {
            if (res.isSuccess() && res.getData() != null) {
                adapter.submitList(res.getData());
            }
        });

        ordersViewModel.getTables().observe(getViewLifecycleOwner(), res -> {
            if (res.isSuccess() && res.getData() != null) {
                List<String> numbers = new ArrayList<>();
                tableNumberToId.clear();
                for (RestaurantTable t : res.getData()) {
                    numbers.add(t.getTableNumber());
                    if (t.getTableId() != null) {
                        tableNumberToId.put(t.getTableNumber(), t.getTableId());
                    }
                }
                ArrayAdapter<String> tableAdapter = new ArrayAdapter<>(
                        requireContext(), android.R.layout.simple_dropdown_item_1line, numbers
                );
                binding.tableSelectorInput.setAdapter(tableAdapter);
            }
        });

        ordersViewModel.getCartItems().observe(getViewLifecycleOwner(), items -> {
            Map<String, Integer> qtyMap = new HashMap<>();
            for (OrderItem item : items) {
                qtyMap.put(item.getItemId(), item.getQuantity());
            }
            adapter.setQuantities(qtyMap);
        });

        ordersViewModel.getCartTotals().observe(getViewLifecycleOwner(), totals -> {
            binding.totalsBreakdownText.setText(
                    "Subtotal: " + CurrencyFormatter.format(totals.subtotal)
                            + " • VAT (15%): " + CurrencyFormatter.format(totals.taxAmount)
            );
            binding.grandTotalText.setText("Total: " + CurrencyFormatter.format(totals.total));
        });

        binding.submitOrderButton.setOnClickListener(v -> submitOrder());
    }

    private void submitOrder() {
        if (isSubmitting) return;
        String table = binding.tableSelectorInput.getText() != null
                ? binding.tableSelectorInput.getText().toString().trim() : "";
        if (!InputValidator.isNotBlank(table)) {
            Toast.makeText(requireContext(), "Select or enter a table number", Toast.LENGTH_SHORT).show();
            return;
        }
        List<OrderItem> cart = ordersViewModel.getCartItems().getValue();
        if (cart == null || cart.isEmpty()) {
            Toast.makeText(requireContext(), "Add at least one menu item", Toast.LENGTH_SHORT).show();
            return;
        }
        if (currentUid == null) {
            Toast.makeText(requireContext(), "Session not ready", Toast.LENGTH_SHORT).show();
            return;
        }

        String notes = binding.orderInstructionsInput.getText() != null
                ? binding.orderInstructionsInput.getText().toString().trim() : "";
        String tableId = tableNumberToId.get(table);

        isSubmitting = true;
        binding.submitOrderButton.setEnabled(false);

        ordersViewModel.submitOrder(currentUid, table, tableId, notes).observe(getViewLifecycleOwner(), res -> {
            if (res.isSuccess()) {
                isSubmitting = false;
                binding.submitOrderButton.setEnabled(true);
                ordersViewModel.clearCart();
                binding.tableSelectorInput.setText("");
                binding.orderInstructionsInput.setText("");
                Toast.makeText(requireContext(), "Order sent to kitchen!", Toast.LENGTH_SHORT).show();
            } else if (res.isError()) {
                isSubmitting = false;
                binding.submitOrderButton.setEnabled(true);
                Toast.makeText(requireContext(), res.getErrorMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private class PosMenuAdapter extends ListAdapter<MenuItem, PosMenuAdapter.Holder> {
        private Map<String, Integer> quantities = new HashMap<>();

        PosMenuAdapter() {
            super(new DiffUtil.ItemCallback<MenuItem>() {
                @Override
                public boolean areItemsTheSame(@NonNull MenuItem oldItem, @NonNull MenuItem newItem) {
                    return oldItem.getItemId() != null && oldItem.getItemId().equals(newItem.getItemId());
                }

                @Override
                public boolean areContentsTheSame(@NonNull MenuItem oldItem, @NonNull MenuItem newItem) {
                    return oldItem.equals(newItem);
                }
            });
        }

        void setQuantities(Map<String, Integer> map) {
            this.quantities = map;
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            ItemPosMenuRowBinding row = ItemPosMenuRowBinding.inflate(
                    LayoutInflater.from(parent.getContext()), parent, false
            );
            return new Holder(row);
        }

        @Override
        public void onBindViewHolder(@NonNull Holder holder, int position) {
            MenuItem item = getItem(position);
            int qty = quantities.getOrDefault(item.getItemId(), 0);
            holder.row.posItemName.setText(item.getName());
            holder.row.posItemPrice.setText(CurrencyFormatter.format(item.getPrice()));
            holder.row.posItemQty.setText(String.valueOf(qty));
            holder.row.btnIncrement.setOnClickListener(v -> ordersViewModel.incrementCartItem(item));
            holder.row.btnDecrement.setOnClickListener(v -> {
                if (item.getItemId() != null) ordersViewModel.decrementCartItem(item.getItemId());
            });
        }

        class Holder extends RecyclerView.ViewHolder {
            final ItemPosMenuRowBinding row;
            Holder(ItemPosMenuRowBinding row) {
                super(row.getRoot());
                this.row = row;
            }
        }
    }
}
