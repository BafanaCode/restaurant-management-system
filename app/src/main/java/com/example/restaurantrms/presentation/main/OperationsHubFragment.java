package com.example.restaurantrms.presentation.main;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.example.restaurantrms.R;
import com.example.restaurantrms.presentation.feedback.FeedbackFragment;
import com.example.restaurantrms.presentation.reservations.ReservationsFragment;
import com.example.restaurantrms.presentation.settings.SettingsFragment;
import com.example.restaurantrms.presentation.staff.StaffManagementFragment;
import com.example.restaurantrms.presentation.tables.TablesFragment;
import com.google.android.material.card.MaterialCardView;

/**
 * Manager hub for secondary operational modules: Tables, Reservations, Staff, Feedback, and Settings.
 */
public class OperationsHubFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        LinearLayout root = new LinearLayout(requireContext());
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.background));
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        root.setPadding(pad, pad, pad, pad);

        addItem(root, "Tables & Floor Plan", "Manage dining tables and waiter assignments", R.drawable.ic_tables, new TablesFragment());
        addItem(root, "Reservations", "Confirm or cancel guest table bookings", R.drawable.ic_reservations, new ReservationsFragment());
        addItem(root, "Staff & Roles", "Assign roles across waiters, chefs, and managers", R.drawable.ic_staff, new StaffManagementFragment());
        addItem(root, "Guest Feedback", "Review ratings and dining comments", R.drawable.ic_feedback, new FeedbackFragment());
        addItem(root, "Settings & Account", "Theme mode, regional defaults, and sign out", R.drawable.ic_settings, new SettingsFragment());

        return root;
    }

    private void addItem(@NonNull LinearLayout parent,
                         @NonNull String title,
                         @NonNull String subtitle,
                         @DrawableRes int iconRes,
                         @NonNull Fragment destination) {
        MaterialCardView card = new MaterialCardView(requireContext());
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        );
        lp.bottomMargin = (int) (10 * getResources().getDisplayMetrics().density);
        card.setLayoutParams(lp);
        card.setStrokeColor(ContextCompat.getColor(requireContext(), R.color.divider));
        card.setStrokeWidth((int) getResources().getDisplayMetrics().density);
        card.setRadius(12 * getResources().getDisplayMetrics().density);
        card.setCardBackgroundColor(ContextCompat.getColor(requireContext(), R.color.surface));
        card.setClickable(true);
        card.setFocusable(true);

        LinearLayout inner = new LinearLayout(requireContext());
        inner.setOrientation(LinearLayout.VERTICAL);
        int p = (int) (16 * getResources().getDisplayMetrics().density);
        inner.setPadding(p, p, p, p);

        TextView t = new TextView(requireContext());
        t.setText(title);
        t.setTextSize(16f);
        t.setTextColor(ContextCompat.getColor(requireContext(), R.color.textPrimary));
        t.setCompoundDrawablesWithIntrinsicBounds(iconRes, 0, 0, 0);
        t.setCompoundDrawablePadding((int) (12 * getResources().getDisplayMetrics().density));

        TextView s = new TextView(requireContext());
        s.setText(subtitle);
        s.setTextSize(13f);
        s.setPadding(0, 4, 0, 0);
        s.setTextColor(ContextCompat.getColor(requireContext(), R.color.textSecondary));

        inner.addView(t);
        inner.addView(s);
        card.addView(inner);

        card.setOnClickListener(v ->
                requireActivity().getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.fragmentContainer, destination)
                        .addToBackStack(null)
                        .commit()
        );
        parent.addView(card);
    }
}
