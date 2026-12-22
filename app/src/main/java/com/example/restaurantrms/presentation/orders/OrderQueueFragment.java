package com.example.restaurantrms.presentation.orders;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.restaurantrms.core.constants.OrderStatus;
import com.example.restaurantrms.core.constants.UserRole;
import com.example.restaurantrms.data.models.Order;
import com.example.restaurantrms.databinding.FragmentOrderQueueBinding;
import com.example.restaurantrms.presentation.main.SessionViewModel;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/**
 * Real-time order queue for Kitchen (KDS), Waiters, Managers, and Customers.
 */
public class OrderQueueFragment extends Fragment implements OrderListAdapter.OnOrderActionListener {

    private static final String ARG_KITCHEN_MODE = "arg_kitchen_mode";

    private FragmentOrderQueueBinding binding;
    private OrdersViewModel ordersViewModel;
    private SessionViewModel sessionViewModel;
    private OrderListAdapter adapter;
    private boolean kitchenMode;

    public static OrderQueueFragment newInstance(boolean kitchenMode) {
        OrderQueueFragment fragment = new OrderQueueFragment();
        Bundle args = new Bundle();
        args.putBoolean(ARG_KITCHEN_MODE, kitchenMode);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        kitchenMode = getArguments() != null && getArguments().getBoolean(ARG_KITCHEN_MODE, false);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentOrderQueueBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        ordersViewModel = new ViewModelProvider(this).get(OrdersViewModel.class);
        sessionViewModel = new ViewModelProvider(requireActivity()).get(SessionViewModel.class);

        binding.ordersRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));

        sessionViewModel.getCurrentUser().observe(getViewLifecycleOwner(), user -> {
            if (user == null) return;
            UserRole role = kitchenMode ? UserRole.CHEF : user.getUserRole();
            if (adapter == null) {
                adapter = new OrderListAdapter(role, this);
                binding.ordersRecyclerView.setAdapter(adapter);
            }
            if (kitchenMode) {
                ordersViewModel.startObservingKitchen();
            } else {
                ordersViewModel.startObservingUserOrders(user.getUid(), user.getUserRole());
            }
        });

        ordersViewModel.getOrders().observe(getViewLifecycleOwner(), result -> {
            switch (result.getStatus()) {
                case LOADING:
                    binding.ordersProgress.setVisibility(View.VISIBLE);
                    binding.ordersEmptyText.setVisibility(View.GONE);
                    break;
                case SUCCESS:
                    binding.ordersProgress.setVisibility(View.GONE);
                    if (adapter != null && result.getData() != null) {
                        adapter.submitList(result.getData());
                        binding.ordersEmptyText.setVisibility(result.getData().isEmpty() ? View.VISIBLE : View.GONE);
                    }
                    break;
                case ERROR:
                    binding.ordersProgress.setVisibility(View.GONE);
                    Toast.makeText(requireContext(), result.getErrorMessage(), Toast.LENGTH_LONG).show();
                    break;
            }
        });
    }

    @Override
    public void onStatusAdvance(@NonNull Order order, @NonNull OrderStatus nextStatus) {
        if (order.getOrderId() == null) return;
        ordersViewModel.updateStatus(order.getOrderId(), nextStatus).observe(getViewLifecycleOwner(), res -> {
            if (res.isSuccess()) {
                Toast.makeText(requireContext(), "Order marked " + nextStatus.getDisplayName(), Toast.LENGTH_SHORT).show();
            } else if (res.isError()) {
                Toast.makeText(requireContext(), res.getErrorMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    public void onCancelOrder(@NonNull Order order) {
        if (order.getOrderId() == null) return;
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Cancel Order")
                .setMessage("Cancel order for Table " + order.getTableNumber() + "?")
                .setPositiveButton("Cancel Order", (d, w) ->
                        ordersViewModel.updateStatus(order.getOrderId(), OrderStatus.CANCELLED)
                                .observe(getViewLifecycleOwner(), res -> {
                                    if (res.isSuccess()) Toast.makeText(requireContext(), "Order cancelled", Toast.LENGTH_SHORT).show();
                                    else if (res.isError()) Toast.makeText(requireContext(), res.getErrorMessage(), Toast.LENGTH_LONG).show();
                                }))
                .setNegativeButton("Keep", null)
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
