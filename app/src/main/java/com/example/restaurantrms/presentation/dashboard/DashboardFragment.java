package com.example.restaurantrms.presentation.dashboard;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.restaurantrms.R;
import com.example.restaurantrms.core.common.CurrencyFormatter;
import com.example.restaurantrms.core.common.DateUtils;
import com.example.restaurantrms.data.models.DashboardStats;
import com.example.restaurantrms.data.models.Order;
import com.example.restaurantrms.databinding.FragmentDashboardBinding;

import java.util.Map;

/**
 * Operational dashboard displaying real-time sales, order volume, table occupancy, and stock alerts.
 */
public class DashboardFragment extends Fragment {

    private FragmentDashboardBinding binding;
    private DashboardViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentDashboardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(DashboardViewModel.class);

        binding.swipeRefresh.setOnRefreshListener(() -> viewModel.refresh());

        viewModel.getStats().observe(getViewLifecycleOwner(), result -> {
            switch (result.getStatus()) {
                case LOADING:
                    binding.swipeRefresh.setRefreshing(true);
                    binding.errorBanner.setVisibility(View.GONE);
                    break;
                case SUCCESS:
                    binding.swipeRefresh.setRefreshing(false);
                    binding.errorBanner.setVisibility(View.GONE);
                    if (result.getData() != null) {
                        renderStats(result.getData());
                    }
                    break;
                case ERROR:
                    binding.swipeRefresh.setRefreshing(false);
                    binding.errorBanner.setVisibility(View.VISIBLE);
                    binding.errorBanner.setText(result.getErrorMessage());
                    break;
            }
        });
    }

    private void renderStats(@NonNull DashboardStats stats) {
        binding.todaySalesValue.setText(CurrencyFormatter.format(stats.getTodayRevenue()));
        binding.totalRevenueValue.setText(CurrencyFormatter.format(stats.getTotalRevenue()));
        binding.ordersCountValue.setText(String.valueOf(stats.getTotalOrders()));
        binding.ordersBreakdownText.setText(
                stats.getPendingOrders() + " active • " + stats.getCompletedOrders() + " completed"
        );
        binding.activeTablesValue.setText(stats.getActiveTables() + " / " + stats.getTotalTables());

        int lowStock = stats.getLowStockCount();
        binding.lowStockValue.setText(lowStock + " low stock alert" + (lowStock == 1 ? "" : "s"));
        binding.lowStockValue.setTextColor(ContextCompat.getColor(
                requireContext(),
                lowStock > 0 ? R.color.statusError : R.color.statusSuccess
        ));

        String topText = stats.getTopMenuItemCount() > 0
                ? stats.getTopMenuItemName() + " (" + stats.getTopMenuItemCount() + " sold)"
                : stats.getTopMenuItemName();
        binding.topItemValue.setText(topText);

        renderStatusDistribution(stats.getStatusDistribution());
        renderRecentOrders(stats.getRecentOrders());
    }

    private void renderStatusDistribution(@NonNull Map<String, Integer> dist) {
        binding.statusDistributionContainer.removeAllViews();
        for (Map.Entry<String, Integer> entry : dist.entrySet()) {
            if (entry.getValue() == 0) {
                continue;
            }
            LinearLayout row = new LinearLayout(requireContext());
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setPadding(0, 6, 0, 6);

            TextView label = new TextView(requireContext());
            label.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            label.setText(entry.getKey());
            label.setTextColor(ContextCompat.getColor(requireContext(), R.color.textPrimary));
            label.setTextSize(13f);

            TextView count = new TextView(requireContext());
            count.setText(String.valueOf(entry.getValue()));
            count.setTextColor(ContextCompat.getColor(requireContext(), R.color.textSecondary));
            count.setTextSize(13f);

            row.addView(label);
            row.addView(count);
            binding.statusDistributionContainer.addView(row);
        }
        if (binding.statusDistributionContainer.getChildCount() == 0) {
            TextView empty = new TextView(requireContext());
            empty.setText("No order activity recorded yet.");
            empty.setTextColor(ContextCompat.getColor(requireContext(), R.color.textSecondary));
            binding.statusDistributionContainer.addView(empty);
        }
    }

    private void renderRecentOrders(@NonNull java.util.List<Order> orders) {
        binding.recentOrdersContainer.removeAllViews();
        if (orders.isEmpty()) {
            TextView empty = new TextView(requireContext());
            empty.setText("No recent orders.");
            empty.setTextColor(ContextCompat.getColor(requireContext(), R.color.textSecondary));
            binding.recentOrdersContainer.addView(empty);
            return;
        }
        for (Order order : orders) {
            LinearLayout row = new LinearLayout(requireContext());
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setPadding(0, 8, 0, 8);

            TextView left = new TextView(requireContext());
            left.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            left.setText("Table " + order.getTableNumber() + " • " + order.getOrderStatus().getDisplayName()
                    + "\n" + DateUtils.formatTimestamp(order.getOrderTime()));
            left.setTextColor(ContextCompat.getColor(requireContext(), R.color.textPrimary));
            left.setTextSize(13f);

            TextView right = new TextView(requireContext());
            right.setText(CurrencyFormatter.format(order.getTotalAmount()));
            right.setTextColor(ContextCompat.getColor(requireContext(), R.color.textPrimary));
            right.setTextSize(13f);

            row.addView(left);
            row.addView(right);
            binding.recentOrdersContainer.addView(row);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
