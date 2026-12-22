package com.example.restaurantrms.presentation.dashboard;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.ViewModel;

import com.example.restaurantrms.core.common.Result;
import com.example.restaurantrms.data.models.DashboardStats;
import com.example.restaurantrms.data.repositories.DashboardRepository;

/**
 * ViewModel for the Manager operational dashboard.
 */
public class DashboardViewModel extends ViewModel {

    private final DashboardRepository repository;
    private final MediatorLiveData<Result<DashboardStats>> stats = new MediatorLiveData<>();
    private LiveData<Result<DashboardStats>> currentSource;

    public DashboardViewModel() {
        this(new DashboardRepository());
    }

    public DashboardViewModel(@NonNull DashboardRepository repository) {
        this.repository = repository;
        refresh();
    }

    public void refresh() {
        if (currentSource != null) {
            stats.removeSource(currentSource);
        }
        currentSource = repository.loadDashboardStats();
        stats.addSource(currentSource, stats::setValue);
    }

    @NonNull
    public LiveData<Result<DashboardStats>> getStats() {
        return stats;
    }
}
