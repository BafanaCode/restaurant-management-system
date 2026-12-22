package com.example.restaurantrms.presentation.orders;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.restaurantrms.core.common.CurrencyFormatter;
import com.example.restaurantrms.core.common.DateUtils;
import com.example.restaurantrms.core.constants.OrderStatus;
import com.example.restaurantrms.core.constants.UserRole;
import com.example.restaurantrms.data.models.Order;
import com.example.restaurantrms.data.models.OrderItem;
import com.example.restaurantrms.databinding.ItemOrderCardBinding;
import com.example.restaurantrms.presentation.common.StatusBadgeHelper;

/**
 * DiffUtil-backed adapter for kitchen, waiter, manager, and customer order cards.
 */
public class OrderListAdapter extends ListAdapter<Order, OrderListAdapter.ViewHolder> {

    public interface OnOrderActionListener {
        void onStatusAdvance(@NonNull Order order, @NonNull OrderStatus nextStatus);
        void onCancelOrder(@NonNull Order order);
    }

    private final UserRole viewerRole;
    private final OnOrderActionListener listener;

    public OrderListAdapter(@NonNull UserRole viewerRole, @NonNull OnOrderActionListener listener) {
        super(DIFF_CALLBACK);
        this.viewerRole = viewerRole;
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<Order> DIFF_CALLBACK = new DiffUtil.ItemCallback<Order>() {
        @Override
        public boolean areItemsTheSame(@NonNull Order oldItem, @NonNull Order newItem) {
            return oldItem.getOrderId() != null && oldItem.getOrderId().equals(newItem.getOrderId());
        }

        @Override
        public boolean areContentsTheSame(@NonNull Order oldItem, @NonNull Order newItem) {
            return oldItem.equals(newItem);
        }
    };

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemOrderCardBinding binding = ItemOrderCardBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false
        );
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Order order = getItem(position);
        OrderStatus status = order.getOrderStatus();

        holder.binding.orderTableTitle.setText("Table " + order.getTableNumber());
        holder.binding.orderTimestamp.setText(DateUtils.formatTimestamp(order.getOrderTime()));
        StatusBadgeHelper.applyOrderStatus(holder.binding.orderStatusBadge, status);

        StringBuilder sb = new StringBuilder();
        for (OrderItem item : order.getItems()) {
            if (sb.length() > 0) sb.append("\n");
            sb.append(item.getQuantity()).append("x ").append(item.getItemName());
            if (!item.getNotes().isEmpty()) {
                sb.append(" (").append(item.getNotes()).append(")");
            }
        }
        holder.binding.orderItemsSummary.setText(sb.length() > 0 ? sb.toString() : "No line items");

        if (!order.getSpecialInstructions().isEmpty()) {
            holder.binding.orderNotes.setVisibility(View.VISIBLE);
            holder.binding.orderNotes.setText("Note: " + order.getSpecialInstructions());
        } else {
            holder.binding.orderNotes.setVisibility(View.GONE);
        }

        holder.binding.orderTotalText.setText(
                order.getTotalAmount() > 0
                        ? CurrencyFormatter.format(order.getTotalAmount())
                        : order.getTotalItemCount() + " item(s)"
        );

        configureActionButtons(holder.binding, order, status);
    }

    private void configureActionButtons(@NonNull ItemOrderCardBinding b,
                                        @NonNull Order order,
                                        @NonNull OrderStatus status) {
        b.primaryActionButton.setVisibility(View.GONE);
        b.secondaryActionButton.setVisibility(View.GONE);

        if (status.isTerminal()) {
            return;
        }

        if (viewerRole == UserRole.CHEF) {
            if (status == OrderStatus.NEW || status == OrderStatus.CONFIRMED) {
                b.primaryActionButton.setVisibility(View.VISIBLE);
                b.primaryActionButton.setText("Start Preparing");
                b.primaryActionButton.setOnClickListener(v -> listener.onStatusAdvance(order, OrderStatus.PREPARING));
            } else if (status == OrderStatus.PREPARING) {
                b.primaryActionButton.setVisibility(View.VISIBLE);
                b.primaryActionButton.setText("Mark Ready");
                b.primaryActionButton.setOnClickListener(v -> listener.onStatusAdvance(order, OrderStatus.READY));
            }
        } else if (viewerRole == UserRole.WAITER || viewerRole.isManagement()) {
            if (status == OrderStatus.READY) {
                b.primaryActionButton.setVisibility(View.VISIBLE);
                b.primaryActionButton.setText("Mark Served");
                b.primaryActionButton.setOnClickListener(v -> listener.onStatusAdvance(order, OrderStatus.SERVED));
            } else if (status == OrderStatus.SERVED) {
                b.primaryActionButton.setVisibility(View.VISIBLE);
                b.primaryActionButton.setText("Complete Order");
                b.primaryActionButton.setOnClickListener(v -> listener.onStatusAdvance(order, OrderStatus.COMPLETED));
            }
            if (status.canTransitionTo(OrderStatus.CANCELLED) && viewerRole.isManagement()) {
                b.secondaryActionButton.setVisibility(View.VISIBLE);
                b.secondaryActionButton.setOnClickListener(v -> listener.onCancelOrder(order));
            }
        }
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemOrderCardBinding binding;

        ViewHolder(ItemOrderCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
