package com.example.restaurantrms;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.ViewModelProvider;

import com.example.restaurantrms.core.constants.UserRole;
import com.example.restaurantrms.data.models.UserProfile;
import com.example.restaurantrms.databinding.ActivityMainBinding;
import com.example.restaurantrms.presentation.common.EdgeToEdgeHelper;
import com.example.restaurantrms.presentation.common.ThemePreferences;
import com.example.restaurantrms.presentation.dashboard.DashboardFragment;
import com.example.restaurantrms.presentation.feedback.FeedbackFragment;
import com.example.restaurantrms.presentation.inventory.InventoryFragment;
import com.example.restaurantrms.presentation.main.OperationsHubFragment;
import com.example.restaurantrms.presentation.main.SessionViewModel;
import com.example.restaurantrms.presentation.menu.MenuFragment;
import com.example.restaurantrms.presentation.orders.CreateOrderFragment;
import com.example.restaurantrms.presentation.orders.OrderQueueFragment;
import com.example.restaurantrms.presentation.reservations.ReservationsFragment;
import com.example.restaurantrms.presentation.settings.SettingsFragment;
import com.example.restaurantrms.presentation.tables.TablesFragment;

/**
 * Primary workspace host with role-adaptive BottomNavigationView.
 */
public class MainActivity extends AppCompatActivity {

    private static final int NAV_DASHBOARD = 1;
    private static final int NAV_MENU = 2;
    private static final int NAV_ORDERS = 3;
    private static final int NAV_NEW_ORDER = 4;
    private static final int NAV_KITCHEN = 5;
    private static final int NAV_TABLES = 6;
    private static final int NAV_RESERVATIONS = 7;
    private static final int NAV_INVENTORY = 8;
    private static final int NAV_FEEDBACK = 9;
    private static final int NAV_MORE = 10;
    private static final int NAV_SETTINGS = 11;

    private ActivityMainBinding binding;
    private SessionViewModel sessionViewModel;
    private UserRole activeRole = UserRole.CUSTOMER;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemePreferences.applySavedTheme(this);
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        EdgeToEdgeHelper.setup(this, binding.mainRoot);

        sessionViewModel = new ViewModelProvider(this).get(SessionViewModel.class);

        if (!sessionViewModel.isSignedIn()) {
            redirectToLogin();
            return;
        }

        sessionViewModel.loadSession().observe(this, result -> {
            switch (result.getStatus()) {
                case LOADING:
                    binding.sessionProgress.setVisibility(View.VISIBLE);
                    break;
                case SUCCESS:
                    binding.sessionProgress.setVisibility(View.GONE);
                    if (result.getData() != null) {
                        onSessionReady(result.getData());
                    }
                    break;
                case ERROR:
                    binding.sessionProgress.setVisibility(View.GONE);
                    Toast.makeText(this, result.getErrorMessage(), Toast.LENGTH_LONG).show();
                    sessionViewModel.signOut();
                    redirectToLogin();
                    break;
            }
        });
    }

    private void onSessionReady(UserProfile user) {
        sessionViewModel.setCurrentUser(user);
        activeRole = user.getUserRole();

        binding.topAppBar.setTitle(user.getFullName().isEmpty() ? getString(R.string.app_name) : user.getFullName());
        binding.roleBadge.setText(activeRole.getDisplayName().toUpperCase());
        binding.roleBadge.setVisibility(View.VISIBLE);

        configureBottomNav(activeRole);
    }

    private void configureBottomNav(UserRole role) {
        Menu menu = binding.bottomNav.getMenu();
        menu.clear();

        int initialTab;
        if (role.isManagement()) {
            menu.add(Menu.NONE, NAV_DASHBOARD, 1, "Dashboard").setIcon(R.drawable.ic_dashboard);
            menu.add(Menu.NONE, NAV_MENU, 2, "Menu").setIcon(R.drawable.ic_menu);
            menu.add(Menu.NONE, NAV_ORDERS, 3, "Orders").setIcon(R.drawable.ic_orders);
            menu.add(Menu.NONE, NAV_INVENTORY, 4, "Inventory").setIcon(R.drawable.ic_inventory);
            menu.add(Menu.NONE, NAV_MORE, 5, "More").setIcon(R.drawable.ic_settings);
            initialTab = NAV_DASHBOARD;
        } else if (role == UserRole.WAITER) {
            menu.add(Menu.NONE, NAV_NEW_ORDER, 1, "New Order").setIcon(R.drawable.ic_add);
            menu.add(Menu.NONE, NAV_ORDERS, 2, "Orders").setIcon(R.drawable.ic_orders);
            menu.add(Menu.NONE, NAV_TABLES, 3, "Tables").setIcon(R.drawable.ic_tables);
            menu.add(Menu.NONE, NAV_RESERVATIONS, 4, "Bookings").setIcon(R.drawable.ic_reservations);
            menu.add(Menu.NONE, NAV_SETTINGS, 5, "Settings").setIcon(R.drawable.ic_settings);
            initialTab = NAV_NEW_ORDER;
        } else if (role == UserRole.CHEF) {
            menu.add(Menu.NONE, NAV_KITCHEN, 1, "Kitchen").setIcon(R.drawable.ic_kitchen);
            menu.add(Menu.NONE, NAV_MENU, 2, "Menu").setIcon(R.drawable.ic_menu);
            menu.add(Menu.NONE, NAV_SETTINGS, 3, "Settings").setIcon(R.drawable.ic_settings);
            initialTab = NAV_KITCHEN;
        } else {
            menu.add(Menu.NONE, NAV_MENU, 1, "Menu").setIcon(R.drawable.ic_menu);
            menu.add(Menu.NONE, NAV_ORDERS, 2, "Orders").setIcon(R.drawable.ic_orders);
            menu.add(Menu.NONE, NAV_RESERVATIONS, 3, "Book").setIcon(R.drawable.ic_reservations);
            menu.add(Menu.NONE, NAV_FEEDBACK, 4, "Feedback").setIcon(R.drawable.ic_feedback);
            menu.add(Menu.NONE, NAV_SETTINGS, 5, "Settings").setIcon(R.drawable.ic_settings);
            initialTab = NAV_MENU;
        }

        binding.bottomNav.setOnItemSelectedListener(item -> {
            navigateToTab(item.getItemId());
            return true;
        });

        binding.bottomNav.setSelectedItemId(initialTab);
    }

    private void navigateToTab(int tabId) {
        getSupportFragmentManager().popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);
        Fragment fragment;
        switch (tabId) {
            case NAV_DASHBOARD:
                fragment = new DashboardFragment();
                break;
            case NAV_MENU:
                fragment = MenuFragment.newInstance(activeRole.isManagement());
                break;
            case NAV_ORDERS:
                fragment = OrderQueueFragment.newInstance(false);
                break;
            case NAV_NEW_ORDER:
                fragment = new CreateOrderFragment();
                break;
            case NAV_KITCHEN:
                fragment = OrderQueueFragment.newInstance(true);
                break;
            case NAV_TABLES:
                fragment = new TablesFragment();
                break;
            case NAV_RESERVATIONS:
                fragment = new ReservationsFragment();
                break;
            case NAV_INVENTORY:
                fragment = new InventoryFragment();
                break;
            case NAV_FEEDBACK:
                fragment = new FeedbackFragment();
                break;
            case NAV_MORE:
                fragment = new OperationsHubFragment();
                break;
            case NAV_SETTINGS:
            default:
                fragment = new SettingsFragment();
                break;
        }

        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }

    private void redirectToLogin() {
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }
}
