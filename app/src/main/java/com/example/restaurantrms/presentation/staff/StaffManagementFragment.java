package com.example.restaurantrms.presentation.staff;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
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
import com.example.restaurantrms.core.constants.UserRole;
import com.example.restaurantrms.data.models.UserProfile;
import com.example.restaurantrms.databinding.FragmentSimpleListBinding;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

/**
 * Manager-only screen for assigning staff roles.
 */
public class StaffManagementFragment extends Fragment {

    private FragmentSimpleListBinding binding;
    private StaffViewModel viewModel;
    private StaffAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentSimpleListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(StaffViewModel.class);

        binding.listEmptyText.setText("No users found.");
        adapter = new StaffAdapter();
        binding.listRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.listRecyclerView.setAdapter(adapter);

        viewModel.getUsers().observe(getViewLifecycleOwner(), res -> {
            if (res.isLoading()) {
                binding.listProgress.setVisibility(View.VISIBLE);
            } else if (res.isSuccess()) {
                binding.listProgress.setVisibility(View.GONE);
                if (res.getData() != null) {
                    adapter.submitList(res.getData());
                    binding.listEmptyText.setVisibility(res.getData().isEmpty() ? View.VISIBLE : View.GONE);
                }
            } else if (res.isError()) {
                binding.listProgress.setVisibility(View.GONE);
                Toast.makeText(requireContext(), res.getErrorMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private class StaffAdapter extends ListAdapter<UserProfile, StaffAdapter.Holder> {
        StaffAdapter() {
            super(new DiffUtil.ItemCallback<UserProfile>() {
                @Override
                public boolean areItemsTheSame(@NonNull UserProfile o, @NonNull UserProfile n) {
                    return o.getUid() != null && o.getUid().equals(n.getUid());
                }

                @Override
                public boolean areContentsTheSame(@NonNull UserProfile o, @NonNull UserProfile n) {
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

            TextView name = new TextView(parent.getContext());
            name.setTextSize(15f);
            name.setTextColor(ContextCompat.getColor(parent.getContext(), R.color.textPrimary));

            TextView email = new TextView(parent.getContext());
            email.setTextSize(13f);
            email.setTextColor(ContextCompat.getColor(parent.getContext(), R.color.textSecondary));

            LinearLayout row = new LinearLayout(parent.getContext());
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setPadding(0, 10, 0, 0);

            Spinner spinner = new Spinner(parent.getContext());
            spinner.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            MaterialButton saveBtn = new MaterialButton(parent.getContext());
            saveBtn.setText("Update");

            row.addView(spinner);
            row.addView(saveBtn);

            inner.addView(name);
            inner.addView(email);
            inner.addView(row);
            card.addView(inner);
            return new Holder(card, name, email, spinner, saveBtn);
        }

        @Override
        public void onBindViewHolder(@NonNull Holder h, int position) {
            UserProfile user = getItem(position);
            h.name.setText(user.getFullName().isEmpty() ? "Unnamed User" : user.getFullName());
            h.email.setText(user.getEmail());

            String[] keys = {"customer", "waiter", "chef", "manager", "admin"};
            ArrayAdapter<String> spAdapter = new ArrayAdapter<>(
                    requireContext(), android.R.layout.simple_spinner_dropdown_item, keys
            );
            h.spinner.setAdapter(spAdapter);
            int idx = spAdapter.getPosition(user.getUserRole().getKey());
            if (idx >= 0) h.spinner.setSelection(idx);

            h.saveBtn.setOnClickListener(v -> {
                if (user.getUid() == null) return;
                UserRole next = UserRole.fromString(h.spinner.getSelectedItem().toString());
                viewModel.updateRole(user.getUid(), next).observe(getViewLifecycleOwner(), res -> {
                    if (res.isSuccess()) Toast.makeText(requireContext(), "Role updated to " + next.getDisplayName(), Toast.LENGTH_SHORT).show();
                    else if (res.isError()) Toast.makeText(requireContext(), res.getErrorMessage(), Toast.LENGTH_SHORT).show();
                });
            });
        }

        class Holder extends RecyclerView.ViewHolder {
            final TextView name, email;
            final Spinner spinner;
            final MaterialButton saveBtn;

            Holder(View root, TextView name, TextView email, Spinner spinner, MaterialButton saveBtn) {
                super(root);
                this.name = name;
                this.email = email;
                this.spinner = spinner;
                this.saveBtn = saveBtn;
            }
        }
    }
}
