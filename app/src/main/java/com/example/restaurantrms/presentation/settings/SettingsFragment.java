package com.example.restaurantrms.presentation.settings;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.restaurantrms.LoginActivity;
import com.example.restaurantrms.R;
import com.example.restaurantrms.databinding.FragmentSettingsBinding;
import com.example.restaurantrms.presentation.common.ThemePreferences;
import com.example.restaurantrms.presentation.main.SessionViewModel;

/**
 * User profile, appearance preferences, and sign-out screen.
 */
public class SettingsFragment extends Fragment {

    private FragmentSettingsBinding binding;
    private SessionViewModel sessionViewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentSettingsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        sessionViewModel = new ViewModelProvider(requireActivity()).get(SessionViewModel.class);

        sessionViewModel.getCurrentUser().observe(getViewLifecycleOwner(), user -> {
            if (user != null) {
                binding.profileName.setText(user.getFullName());
                binding.profileEmail.setText(user.getEmail());
                binding.profileRole.setText(user.getUserRole().getDisplayName().toUpperCase());
            }
        });

        int currentMode = ThemePreferences.getNightMode(requireContext());
        if (currentMode == AppCompatDelegate.MODE_NIGHT_NO) {
            binding.themeLight.setChecked(true);
        } else if (currentMode == AppCompatDelegate.MODE_NIGHT_YES) {
            binding.themeDark.setChecked(true);
        } else {
            binding.themeSystem.setChecked(true);
        }

        binding.themeRadioGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.themeLight) {
                ThemePreferences.setNightMode(requireContext(), AppCompatDelegate.MODE_NIGHT_NO);
            } else if (checkedId == R.id.themeDark) {
                ThemePreferences.setNightMode(requireContext(), AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                ThemePreferences.setNightMode(requireContext(), AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
            }
        });

        binding.logoutButton.setOnClickListener(v -> {
            sessionViewModel.signOut();
            Intent intent = new Intent(requireContext(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
