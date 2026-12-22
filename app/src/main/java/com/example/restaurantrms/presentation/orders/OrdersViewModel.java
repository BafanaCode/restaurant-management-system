package com.example.restaurantrms.presentation.orders;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.restaurantrms.core.common.OrderCalculator;
import com.example.restaurantrms.core.common.Result;
import com.example.restaurantrms.core.constants.OrderStatus;
import com.example.restaurantrms.core.constants.UserRole;
import com.example.restaurantrms.data.models.MenuItem;
import com.example.restaurantrms.data.models.Order;
import com.example.restaurantrms.data.models.OrderItem;
import com.example.restaurantrms.data.models.RestaurantTable;
import com.example.restaurantrms.data.repositories.MenuRepository;
import com.example.restaurantrms.data.repositories.OrderRepository;
import com.example.restaurantrms.data.repositories.TableRepository;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Shared ViewModel for order queue, kitchen display, and POS order creation.
 */
public class OrdersViewModel extends ViewModel {

    private final OrderRepository orderRepository;
    private final MenuRepository menuRepository;
    private final TableRepository tableRepository;

    private final MutableLiveData<Result<List<Order>>> ordersLiveData = new MutableLiveData<>();
    private final MutableLiveData<Result<List<MenuItem>>> menuLiveData = new MutableLiveData<>();
    private final MutableLiveData<Result<List<RestaurantTable>>> tablesLiveData = new MutableLiveData<>();
    private final MutableLiveData<List<OrderItem>> cartItems = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<OrderCalculator.Totals> cartTotals = new MutableLiveData<>(
            new OrderCalculator.Totals(0, 0, 0, 0)
    );

    private final Map<String, OrderItem> cartMap = new LinkedHashMap<>();
    private ListenerRegistration ordersReg;
    private ListenerRegistration menuReg;
    private ListenerRegistration tablesReg;

    public OrdersViewModel() {
        this(new OrderRepository(), new MenuRepository(), new TableRepository());
    }

    public OrdersViewModel(@NonNull OrderRepository orderRepository,
                           @NonNull MenuRepository menuRepository,
                           @NonNull TableRepository tableRepository) {
        this.orderRepository = orderRepository;
        this.menuRepository = menuRepository;
        this.tableRepository = tableRepository;
    }

    public void startObservingKitchen() {
        if (ordersReg != null) return;
        ordersReg = orderRepository.observeKitchenOrders(ordersLiveData);
    }

    public void startObservingUserOrders(@NonNull String uid, @NonNull UserRole role) {
        if (ordersReg != null) return;
        ordersReg = orderRepository.observeOrdersForUser(uid, role, ordersLiveData);
    }

    public void startObservingPosCatalog() {
        if (menuReg == null) {
            menuReg = menuRepository.observeMenuItems(true, menuLiveData);
        }
        if (tablesReg == null) {
            tablesReg = tableRepository.observeTables(null, tablesLiveData);
        }
    }

    @NonNull
    public LiveData<Result<List<Order>>> getOrders() {
        return ordersLiveData;
    }

    @NonNull
    public LiveData<Result<List<MenuItem>>> getAvailableMenu() {
        return menuLiveData;
    }

    @NonNull
    public LiveData<Result<List<RestaurantTable>>> getTables() {
        return tablesLiveData;
    }

    @NonNull
    public LiveData<List<OrderItem>> getCartItems() {
        return cartItems;
    }

    @NonNull
    public LiveData<OrderCalculator.Totals> getCartTotals() {
        return cartTotals;
    }

    public void incrementCartItem(@NonNull MenuItem item) {
        String id = item.getItemId();
        if (id == null) return;
        OrderItem existing = cartMap.get(id);
        if (existing == null) {
            cartMap.put(id, new OrderItem(id, item.getName(), item.getPrice(), 1, ""));
        } else {
            existing.setQuantity(existing.getQuantity() + 1);
        }
        publishCart();
    }

    public void decrementCartItem(@NonNull String itemId) {
        OrderItem existing = cartMap.get(itemId);
        if (existing == null) return;
        if (existing.getQuantity() <= 1) {
            cartMap.remove(itemId);
        } else {
            existing.setQuantity(existing.getQuantity() - 1);
        }
        publishCart();
    }

    public void clearCart() {
        cartMap.clear();
        publishCart();
    }

    private void publishCart() {
        List<OrderItem> list = new ArrayList<>(cartMap.values());
        cartItems.setValue(list);
        cartTotals.setValue(OrderCalculator.calculate(list, OrderCalculator.DEFAULT_TAX_RATE, 0.0));
    }

    @NonNull
    public LiveData<Result<String>> submitOrder(@NonNull String waiterId,
                                                @NonNull String tableNumber,
                                                @Nullable String tableId,
                                                @NonNull String specialInstructions) {
        List<OrderItem> items = new ArrayList<>(cartMap.values());
        OrderCalculator.Totals totals = OrderCalculator.calculate(items, OrderCalculator.DEFAULT_TAX_RATE, 0.0);
        Order order = new Order(
                null,
                waiterId,
                null,
                tableNumber.trim(),
                System.currentTimeMillis(),
                OrderStatus.NEW.getKey(),
                items,
                totals.subtotal,
                0.0,
                totals.discountAmount,
                totals.taxAmount,
                totals.total,
                specialInstructions.trim()
        );
        return orderRepository.placeOrder(order, tableId);
    }

    @NonNull
    public LiveData<Result<Void>> updateStatus(@NonNull String orderId, @NonNull OrderStatus nextStatus) {
        return orderRepository.updateOrderStatus(orderId, nextStatus);
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        if (ordersReg != null) ordersReg.remove();
        if (menuReg != null) menuReg.remove();
        if (tablesReg != null) tablesReg.remove();
    }
}
