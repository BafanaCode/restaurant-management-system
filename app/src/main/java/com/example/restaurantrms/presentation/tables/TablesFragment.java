package com.example.restaurantrms.presentation.tables;

import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.restaurantrms.R;
import com.example.restaurantrms.core.common.InputValidator;
import com.example.restaurantrms.core.constants.UserRole;
import com.example.restaurantrms.data.models.RestaurantTable;
import com.example.restaurantrms.data.models.UserProfile;
import com.example.restaurantrms.databinding.FragmentSimpleListBinding;
import com.example.restaurantrms.presentation.common.StatusBadgeHelper;
import com.example.restaurantrms.presentation.main.SessionViewModel;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;

/**
 * Floor table management for Managers (create/assign/delete) and Waiters (assigned tables & status).
 */
public class TablesFragment extends Fragment {

    private FragmentSimpleListBinding binding;
    private TablesViewModel viewModel;
    private SessionViewModel sessionViewModel;
    private TableAdapter adapter;
    private final List<UserProfile> waiters = new ArrayList<>();
    private boolean isManagement = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentSimpleListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(TablesViewModel.class);
        sessionViewModel = new ViewModelProvider(requireActivity()).get(SessionViewModel.class);

        binding.listEmptyText.setText("No tables configured yet.");
        binding.listRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));

        sessionViewModel.getCurrentUser().observe(getViewLifecycleOwner(), user -> {
            if (user == null) return;
            isManagement = user.getUserRole().isManagement();
            if (adapter == null) {
                adapter = new TableAdapter();
                binding.listRecyclerView.setAdapter(adapter);
            }
            if (isManagement) {
                binding.listFab.setVisibility(View.VISIBLE);
                binding.listFab.setText("Add Table");
                binding.listFab.setOnClickListener(v -> showTableDialog(null));
                viewModel.startObserving(null, true);
            } else {
                binding.listFab.setVisibility(View.GONE);
                viewModel.startObserving(user.getUid(), false);
            }
        });

        viewModel.getUsers().observe(getViewLifecycleOwner(), res -> {
            if (res.isSuccess() && res.getData() != null) {
                waiters.clear();
                for (UserProfile u : res.getData()) {
                    if (u.getUserRole() == UserRole.WAITER) {
                        waiters.add(u);
                    }
                }
            }
        });

        viewModel.getTables().observe(getViewLifecycleOwner(), res -> {
            if (res.isLoading()) {
                binding.listProgress.setVisibility(View.VISIBLE);
            } else if (res.isSuccess()) {
                binding.listProgress.setVisibility(View.GONE);
                if (adapter != null && res.getData() != null) {
                    adapter.submitList(res.getData());
                    binding.listEmptyText.setVisibility(res.getData().isEmpty() ? View.VISIBLE : View.GONE);
                }
            } else if (res.isError()) {
                binding.listProgress.setVisibility(View.GONE);
                Toast.makeText(requireContext(), res.getErrorMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void showTableDialog(@Nullable RestaurantTable existing) {
        LinearLayout layout = new LinearLayout(requireContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        layout.setPadding(pad, pad, pad, 0);

        EditText numberInput = new EditText(requireContext());
        numberInput.setHint("Table number (e.g. T1)");
        EditText seatsInput = new EditText(requireContext());
        seatsInput.setHint("Seats (e.g. 4)");
        seatsInput.setInputType(InputType.TYPE_CLASS_NUMBER);

        List<String> waiterLabels = new ArrayList<>();
        waiterLabels.add("Unassigned");
        for (UserProfile w : waiters) {
            waiterLabels.add(w.getFullName());
        }
        Spinner waiterSpinner = new Spinner(requireContext());
        waiterSpinner.setAdapter(new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_spinner_dropdown_item, waiterLabels
        ));

        if (existing != null) {
            numberInput.setText(existing.getTableNumber());
            seatsInput.setText(String.valueOf(existing.getSeats()));
            for (int i = 0; i < waiters.size(); i++) {
                if (waiters.get(i).getUid().equals(existing.getAssignedWaiterId())) {
                    waiterSpinner.setSelection(i + 1);
                    break;
                }
            }
        }

        layout.addView(numberInput);
        layout.addView(seatsInput);
        layout.addView(waiterSpinner);

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(existing == null ? "Add Table" : "Edit Table")
                .setView(layout)
                .setPositiveButton("Save", (d, w) -> {
                    String num = numberInput.getText().toString().trim();
                    Integer seats = InputValidator.parsePositiveInt(seatsInput.getText().toString());
                    if (!InputValidator.isNotBlank(num) || seats == null) {
                        Toast.makeText(requireContext(), "Enter valid table number and seat count", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    int sel = waiterSpinner.getSelectedItemPosition();
                    String waiterId = sel > 0 ? waiters.get(sel - 1).getUid() : null;
                    String waiterName = sel > 0 ? waiters.get(sel - 1).getFullName() : "";

                    RestaurantTable table = new RestaurantTable(
                            existing != null ? existing.getTableId() : null,
                            num, seats, waiterId, waiterName,
                            existing != null ? existing.getStatus() : RestaurantTable.STATUS_AVAILABLE
                    );
                    viewModel.saveTable(table).observe(getViewLifecycleOwner(), res -> {
                        if (res.isSuccess()) Toast.makeText(requireContext(), "Table saved", Toast.LENGTH_SHORT).show();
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

    private class TableAdapter extends ListAdapter<RestaurantTable, TableAdapter.Holder> {
        TableAdapter() {
            super(new DiffUtil.ItemCallback<RestaurantTable>() {
                @Override
                public boolean areItemsTheSame(@NonNull RestaurantTable o, @NonNull RestaurantTable n) {
                    return o.getTableId() != null && o.getTableId().equals(n.getTableId());
                }

                @Override
                public boolean areContentsTheSame(@NonNull RestaurantTable o, @NonNull RestaurantTable n) {
                    return o.equals(n);
                }
            });
        }

        @NonNull
        @Override
        public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            MaterialCardView card = new MaterialCardView(parent.getContext());
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            );
            lp.bottomMargin = (int) (10 * parent.getResources().getDisplayMetrics().density);
            card.setLayoutParams(lp);
            card.setStrokeColor(ContextCompat.getColor(parent.getContext(), R.color.divider));
            card.setStrokeWidth((int) parent.getResources().getDisplayMetrics().density);
            card.setRadius(12 * parent.getResources().getDisplayMetrics().density);
            card.setCardBackgroundColor(ContextCompat.getColor(parent.getContext(), R.color.surface));

            LinearLayout inner = new LinearLayout(parent.getContext());
            inner.setOrientation(LinearLayout.VERTICAL);
            int p = (int) (14 * parent.getResources().getDisplayMetrics().density);
            inner.setPadding(p, p, p, p);

            LinearLayout top = new LinearLayout(parent.getContext());
            top.setOrientation(LinearLayout.HORIZONTAL);
            TextView title = new TextView(parent.getContext());
            title.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            title.setTextSize(16f);
            title.setTextColor(ContextCompat.getColor(parent.getContext(), R.color.textPrimary));

            TextView badge = new TextView(parent.getContext());
            badge.setPadding(20, 8, 20, 8);
            badge.setTextSize(11f);
            top.addView(title);
            top.addView(badge);

            TextView subtitle = new TextView(parent.getContext());
            subtitle.setTextColor(ContextCompat.getColor(parent.getContext(), R.color.textSecondary));
            subtitle.setTextSize(13f);

            LinearLayout actions = new LinearLayout(parent.getContext());
            actions.setOrientation(LinearLayout.HORIZONTAL);
            actions.setPadding(0, 12, 0, 0);

            MaterialButton toggleBtn = new MaterialButton(parent.getContext(), null, com.google.android.material.R.attr.materialButtonOutlinedStyle);
            MaterialButton editBtn = new MaterialButton(parent.getContext(), null, com.google.android.material.R.attr.materialButtonOutlinedStyle);
            editBtn.setText("Edit");

            actions.addView(toggleBtn);
            actions.addView(editBtn);

            inner.addView(top);
            inner.addView(subtitle);
            inner.addView(actions);
            card.addView(inner);
            return new Holder(card, title, badge, subtitle, toggleBtn, editBtn);
        }

        @Override
        public void onBindViewHolder(@NonNull Holder h, int position) {
            RestaurantTable table = getItem(position);
            h.title.setText("Table " + table.getTableNumber() + " (" + table.getSeats() + " seats)");
            StatusBadgeHelper.applyTableStatus(h.badge, table.getStatus());

            String waiterInfo = table.getAssignedWaiterName().isEmpty()
                    ? (table.getAssignedWaiterId() != null ? "Assigned waiter" : "Unassigned")
                    : "Waiter: " + table.getAssignedWaiterName();
            h.subtitle.setText(waiterInfo);

            boolean isAvail = RestaurantTable.STATUS_AVAILABLE.equalsIgnoreCase(table.getStatus());
            h.toggleBtn.setText(isAvail ? "Mark Occupied" : "Mark Available");
            h.toggleBtn.setOnClickListener(v -> {
                if (table.getTableId() == null) return;
                String next = isAvail ? RestaurantTable.STATUS_OCCUPIED : RestaurantTable.STATUS_AVAILABLE;
                viewModel.updateStatus(table.getTableId(), next);
            });

            if (isManagement) {
                h.editBtn.setVisibility(View.VISIBLE);
                h.editBtn.setOnClickListener(v -> showTableDialog(table));
            } else {
                h.editBtn.setVisibility(View.GONE);
            }
        }

        class Holder extends RecyclerView.ViewHolder {
            final TextView title, badge, subtitle;
            final MaterialButton toggleBtn, editBtn;

            Holder(View root, TextView title, TextView badge, TextView subtitle, MaterialButton toggleBtn, MaterialButton editBtn) {
                super(root);
                this.title = title;
                this.badge = badge;
                this.subtitle = subtitle;
                this.toggleBtn = toggleBtn;
                this.editBtn = editBtn;
            }
        }
    }
}
