package com.example.restaurantrms.presentation.menu;

import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.restaurantrms.R;
import com.example.restaurantrms.core.common.InputValidator;
import com.example.restaurantrms.data.models.MenuItem;
import com.example.restaurantrms.databinding.FragmentMenuBinding;
import com.google.android.material.chip.Chip;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/**
 * Menu browsing (Customer/Staff) and full CRUD management (Manager).
 */
public class MenuFragment extends Fragment implements MenuListAdapter.OnMenuActionListener {

    private static final String ARG_EDITABLE = "arg_editable";

    private FragmentMenuBinding binding;
    private MenuViewModel viewModel;
    private MenuListAdapter adapter;
    private boolean editable;

    public static MenuFragment newInstance(boolean editable) {
        MenuFragment fragment = new MenuFragment();
        Bundle args = new Bundle();
        args.putBoolean(ARG_EDITABLE, editable);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        editable = getArguments() != null && getArguments().getBoolean(ARG_EDITABLE, false);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentMenuBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(MenuViewModel.class);
        viewModel.startObserving(!editable);

        adapter = new MenuListAdapter(editable, this);
        binding.menuRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.menuRecyclerView.setAdapter(adapter);

        setupCategoryChips();
        setupSearch();

        if (editable) {
            binding.addMenuFab.setVisibility(View.VISIBLE);
            binding.addMenuFab.setOnClickListener(v -> showItemDialog(null));
        }

        viewModel.getMenuItems().observe(getViewLifecycleOwner(), result -> {
            switch (result.getStatus()) {
                case LOADING:
                    binding.menuProgress.setVisibility(View.VISIBLE);
                    binding.menuEmptyText.setVisibility(View.GONE);
                    break;
                case SUCCESS:
                    binding.menuProgress.setVisibility(View.GONE);
                    if (result.getData() != null) {
                        adapter.submitList(result.getData());
                        binding.menuEmptyText.setVisibility(result.getData().isEmpty() ? View.VISIBLE : View.GONE);
                    }
                    break;
                case ERROR:
                    binding.menuProgress.setVisibility(View.GONE);
                    Toast.makeText(requireContext(), result.getErrorMessage(), Toast.LENGTH_LONG).show();
                    break;
            }
        });
    }

    private void setupCategoryChips() {
        String[] categories = getResources().getStringArray(R.array.menu_categories);
        for (int i = 0; i < categories.length; i++) {
            String cat = categories[i];
            Chip chip = new Chip(requireContext());
            chip.setText(cat);
            chip.setCheckable(true);
            chip.setChecked(i == 0);
            chip.setOnClickListener(v -> viewModel.setSelectedCategory(cat));
            binding.categoryChipGroup.addView(chip);
        }
    }

    private void setupSearch() {
        binding.searchMenuInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                viewModel.setSearchQuery(s != null ? s.toString() : "");
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void showItemDialog(@Nullable MenuItem existing) {
        LinearLayout container = new LinearLayout(requireContext());
        container.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        container.setPadding(pad, pad, pad, 0);

        EditText nameInput = new EditText(requireContext());
        nameInput.setHint("Dish name");
        EditText descInput = new EditText(requireContext());
        descInput.setHint("Description");
        EditText priceInput = new EditText(requireContext());
        priceInput.setHint("Price (ZAR)");
        priceInput.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);

        String[] allCats = getResources().getStringArray(R.array.menu_categories);
        String[] itemCats = new String[allCats.length - 1];
        System.arraycopy(allCats, 1, itemCats, 0, itemCats.length);
        Spinner categorySpinner = new Spinner(requireContext());
        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_spinner_dropdown_item, itemCats
        );
        categorySpinner.setAdapter(catAdapter);

        CheckBox availBox = new CheckBox(requireContext());
        availBox.setText("Available for ordering");
        availBox.setChecked(true);

        if (existing != null) {
            nameInput.setText(existing.getName());
            descInput.setText(existing.getDescription());
            priceInput.setText(String.valueOf(existing.getPrice()));
            availBox.setChecked(existing.isAvailable());
            int pos = catAdapter.getPosition(existing.getCategory());
            if (pos >= 0) categorySpinner.setSelection(pos);
        }

        container.addView(nameInput);
        container.addView(descInput);
        container.addView(priceInput);
        container.addView(categorySpinner);
        container.addView(availBox);

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(existing == null ? "Add Menu Item" : "Edit Menu Item")
                .setView(container)
                .setPositiveButton("Save", (dialog, which) -> {
                    String name = nameInput.getText().toString().trim();
                    String desc = descInput.getText().toString().trim();
                    Double price = InputValidator.parsePositiveDouble(priceInput.getText().toString());
                    if (!InputValidator.isNotBlank(name) || price == null) {
                        Toast.makeText(requireContext(), "Enter a valid name and positive price.", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    String cat = categorySpinner.getSelectedItem().toString();
                    boolean avail = availBox.isChecked();
                    MenuItem target = new MenuItem(
                            existing != null ? existing.getItemId() : null,
                            name, desc, cat, price, avail
                    );
                    if (existing == null) {
                        viewModel.addMenuItem(target).observe(getViewLifecycleOwner(), res -> {
                            if (res.isSuccess()) Toast.makeText(requireContext(), "Item added", Toast.LENGTH_SHORT).show();
                            else if (res.isError()) Toast.makeText(requireContext(), res.getErrorMessage(), Toast.LENGTH_SHORT).show();
                        });
                    } else {
                        viewModel.updateMenuItem(target).observe(getViewLifecycleOwner(), res -> {
                            if (res.isSuccess()) Toast.makeText(requireContext(), "Item updated", Toast.LENGTH_SHORT).show();
                            else if (res.isError()) Toast.makeText(requireContext(), res.getErrorMessage(), Toast.LENGTH_SHORT).show();
                        });
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onToggleAvailability(@NonNull MenuItem item, boolean available) {
        if (item.getItemId() == null) return;
        viewModel.toggleAvailability(item.getItemId(), available).observe(getViewLifecycleOwner(), res -> {
            if (res.isError()) Toast.makeText(requireContext(), res.getErrorMessage(), Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    public void onEdit(@NonNull MenuItem item) {
        showItemDialog(item);
    }

    @Override
    public void onDelete(@NonNull MenuItem item) {
        if (item.getItemId() == null) return;
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Delete Menu Item")
                .setMessage("Remove \"" + item.getName() + "\" from the menu?")
                .setPositiveButton("Delete", (d, w) ->
                        viewModel.deleteMenuItem(item.getItemId()).observe(getViewLifecycleOwner(), res -> {
                            if (res.isSuccess()) Toast.makeText(requireContext(), "Item removed", Toast.LENGTH_SHORT).show();
                            else if (res.isError()) Toast.makeText(requireContext(), res.getErrorMessage(), Toast.LENGTH_SHORT).show();
                        }))
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
