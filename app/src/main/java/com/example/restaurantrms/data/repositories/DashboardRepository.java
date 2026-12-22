package com.example.restaurantrms.data.repositories;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.restaurantrms.core.common.DateUtils;
import com.example.restaurantrms.core.common.Result;
import com.example.restaurantrms.core.constants.FirestoreCollections;
import com.example.restaurantrms.core.constants.OrderStatus;
import com.example.restaurantrms.data.models.DashboardStats;
import com.example.restaurantrms.data.models.InventoryItem;
import com.example.restaurantrms.data.models.MenuItem;
import com.example.restaurantrms.data.models.Order;
import com.example.restaurantrms.data.models.OrderItem;
import com.example.restaurantrms.data.models.RestaurantTable;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Aggregates live operational metrics from orders, menu_items, tables, and inventory.
 */
public class DashboardRepository {

    private final FirebaseFirestore db;

    public DashboardRepository() {
        this(FirebaseFirestore.getInstance());
    }

    public DashboardRepository(@NonNull FirebaseFirestore db) {
        this.db = db;
    }

    @NonNull
    public LiveData<Result<DashboardStats>> loadDashboardStats() {
        MutableLiveData<Result<DashboardStats>> liveData = new MutableLiveData<>(Result.loading());

        Task<QuerySnapshot> ordersTask = db.collection(FirestoreCollections.ORDERS).get();
        Task<QuerySnapshot> menuTask = db.collection(FirestoreCollections.MENU_ITEMS).get();
        Task<QuerySnapshot> tablesTask = db.collection(FirestoreCollections.TABLES).get();
        Task<QuerySnapshot> inventoryTask = db.collection(FirestoreCollections.INVENTORY).get();

        Tasks.whenAllSuccess(ordersTask, menuTask, tablesTask, inventoryTask)
                .addOnSuccessListener(results -> {
                    QuerySnapshot ordersSnap = (QuerySnapshot) results.get(0);
                    QuerySnapshot menuSnap = (QuerySnapshot) results.get(1);
                    QuerySnapshot tablesSnap = (QuerySnapshot) results.get(2);
                    QuerySnapshot inventorySnap = (QuerySnapshot) results.get(3);

                    Map<String, MenuItem> menuById = new HashMap<>();
                    Map<String, MenuItem> menuByName = new HashMap<>();
                    for (DocumentSnapshot doc : menuSnap.getDocuments()) {
                        MenuItem item = MenuItem.fromDocument(doc);
                        menuById.put(item.getItemId(), item);
                        menuByName.put(item.getName().toLowerCase(), item);
                    }

                    double totalRevenue = 0.0;
                    double todayRevenue = 0.0;
                    int totalOrders = 0;
                    int pendingOrders = 0;
                    int completedOrders = 0;

                    Map<String, Integer> statusDist = new LinkedHashMap<>();
                    for (OrderStatus status : OrderStatus.values()) {
                        statusDist.put(status.getDisplayName(), 0);
                    }

                    Map<String, Integer> itemPopularity = new HashMap<>();
                    List<Order> allOrders = new ArrayList<>();

                    for (DocumentSnapshot doc : ordersSnap.getDocuments()) {
                        Order order = Order.fromDocument(doc);
                        allOrders.add(order);
                        totalOrders++;

                        OrderStatus st = order.getOrderStatus();
                        statusDist.put(st.getDisplayName(), statusDist.getOrDefault(st.getDisplayName(), 0) + 1);

                        if (st == OrderStatus.COMPLETED || st == OrderStatus.SERVED) {
                            completedOrders++;
                        } else if (st != OrderStatus.CANCELLED) {
                            pendingOrders++;
                        }

                        double orderTotal = order.getTotalAmount();
                        if (orderTotal <= 0.0) {
                            // Backward compatibility for legacy orders without stored totalAmount
                            for (OrderItem oi : order.getItems()) {
                                double unit = oi.getUnitPrice();
                                if (unit <= 0.0 && oi.getItemId() != null) {
                                    MenuItem m = menuById.get(oi.getItemId());
                                    if (m == null) {
                                        m = menuByName.get(oi.getItemId().toLowerCase());
                                    }
                                    if (m != null) {
                                        unit = m.getPrice();
                                    }
                                }
                                orderTotal += unit * oi.getQuantity();
                            }
                        }

                        if (st != OrderStatus.CANCELLED) {
                            totalRevenue += orderTotal;
                            if (DateUtils.isToday(order.getOrderTime())) {
                                todayRevenue += orderTotal;
                            }
                        }

                        for (OrderItem oi : order.getItems()) {
                            String label = oi.getItemName();
                            if ((label == null || label.isEmpty()) && oi.getItemId() != null) {
                                MenuItem m = menuById.get(oi.getItemId());
                                label = m != null ? m.getName() : oi.getItemId();
                            }
                            if (label != null && !label.isEmpty()) {
                                itemPopularity.put(label, itemPopularity.getOrDefault(label, 0) + oi.getQuantity());
                            }
                        }
                    }

                    String topItemName = "No orders yet";
                    int topItemCount = 0;
                    if (!itemPopularity.isEmpty()) {
                        Map.Entry<String, Integer> top = Collections.max(
                                itemPopularity.entrySet(),
                                Map.Entry.comparingByValue()
                        );
                        topItemName = top.getKey();
                        topItemCount = top.getValue();
                    }

                    int totalTables = 0;
                    int activeTables = 0;
                    for (DocumentSnapshot doc : tablesSnap.getDocuments()) {
                        RestaurantTable table = RestaurantTable.fromDocument(doc);
                        totalTables++;
                        if (RestaurantTable.STATUS_OCCUPIED.equalsIgnoreCase(table.getStatus())) {
                            activeTables++;
                        }
                    }

                    int lowStockCount = 0;
                    for (DocumentSnapshot doc : inventorySnap.getDocuments()) {
                        InventoryItem item = InventoryItem.fromDocument(doc);
                        if (item.isLowStock()) {
                            lowStockCount++;
                        }
                    }

                    allOrders.sort((a, b) -> Long.compare(b.getOrderTime(), a.getOrderTime()));
                    List<Order> recentOrders = allOrders.size() > 8
                            ? new ArrayList<>(allOrders.subList(0, 8))
                            : allOrders;

                    liveData.setValue(Result.success(new DashboardStats(
                            totalRevenue,
                            todayRevenue,
                            totalOrders,
                            pendingOrders,
                            completedOrders,
                            activeTables,
                            totalTables,
                            lowStockCount,
                            topItemName,
                            topItemCount,
                            statusDist,
                            recentOrders
                    )));
                })
                .addOnFailureListener(e -> liveData.setValue(
                        Result.error(e.getMessage() != null ? e.getMessage() : "Failed to load dashboard metrics")
                ));

        return liveData;
    }
}
