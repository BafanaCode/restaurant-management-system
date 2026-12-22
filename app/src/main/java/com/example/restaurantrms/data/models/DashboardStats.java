package com.example.restaurantrms.data.models;

import androidx.annotation.NonNull;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Aggregated operational KPIs computed from live Firestore collections.
 */
public class DashboardStats {
    private final double totalRevenue;
    private final double todayRevenue;
    private final int totalOrders;
    private final int pendingOrders;
    private final int completedOrders;
    private final int activeTables;
    private final int totalTables;
    private final int lowStockCount;
    private final String topMenuItemName;
    private final int topMenuItemCount;
    private final Map<String, Integer> statusDistribution;
    private final List<Order> recentOrders;

    public DashboardStats(double totalRevenue,
                          double todayRevenue,
                          int totalOrders,
                          int pendingOrders,
                          int completedOrders,
                          int activeTables,
                          int totalTables,
                          int lowStockCount,
                          @NonNull String topMenuItemName,
                          int topMenuItemCount,
                          @NonNull Map<String, Integer> statusDistribution,
                          @NonNull List<Order> recentOrders) {
        this.totalRevenue = totalRevenue;
        this.todayRevenue = todayRevenue;
        this.totalOrders = totalOrders;
        this.pendingOrders = pendingOrders;
        this.completedOrders = completedOrders;
        this.activeTables = activeTables;
        this.totalTables = totalTables;
        this.lowStockCount = lowStockCount;
        this.topMenuItemName = topMenuItemName;
        this.topMenuItemCount = topMenuItemCount;
        this.statusDistribution = statusDistribution;
        this.recentOrders = recentOrders;
    }

    public double getTotalRevenue() { return totalRevenue; }
    public double getTodayRevenue() { return todayRevenue; }
    public int getTotalOrders() { return totalOrders; }
    public int getPendingOrders() { return pendingOrders; }
    public int getCompletedOrders() { return completedOrders; }
    public int getActiveTables() { return activeTables; }
    public int getTotalTables() { return totalTables; }
    public int getLowStockCount() { return lowStockCount; }

    @NonNull
    public String getTopMenuItemName() { return topMenuItemName; }
    public int getTopMenuItemCount() { return topMenuItemCount; }

    @NonNull
    public Map<String, Integer> getStatusDistribution() {
        return Collections.unmodifiableMap(statusDistribution);
    }

    @NonNull
    public List<Order> getRecentOrders() {
        return Collections.unmodifiableList(recentOrders);
    }
}
