# RestaurantRMS — Android Restaurant Management System

A production-structured Android Restaurant Management System built with **Java 11**, **Material 3**, **MVVM + Repository architecture**, and **Firebase (Authentication & Cloud Firestore)**.

---

## Features by Role

- **Manager / Administrator**
  - **Operations Dashboard**: Live revenue (today & total in ZAR `R`), order counts (active vs. completed), active table occupancy, low-stock alerts, best-selling menu item, order status distribution, and recent orders.
  - **Menu Management**: Searchable, category-filtered menu catalog with add, edit, availability toggle, and delete operations.
  - **Order Management**: Real-time order monitoring, status transitions, and order cancellation.
  - **Inventory Management**: Searchable stock list with low-stock filtering and atomic `+1` / `-1` stock adjustments.
  - **Operations Hub**: Floor table management & waiter assignment, reservation confirmation/cancellation, staff role assignment, customer feedback review, and theme settings.
- **Waiter**
  - **POS Order Creation**: Compose multi-item orders from live available `menu_items`, assign to a table, add special instructions, and view live Subtotal + 15% VAT + Total calculations.
  - **Order Queue**: Track active orders and advance `Ready` orders to `Served` and `Completed`.
  - **Assigned Tables & Reservations**: View assigned tables, toggle table status (`Available` / `Occupied`), and view upcoming reservations.
- **Chef (Kitchen Display)**
  - **Live Kitchen Queue**: Real-time stream of `New`, `Confirmed`, and `Preparing` orders sorted oldest-first, highlighting special instructions with 1-tap `Start Preparing` and `Mark Ready` transitions.
- **Customer**
  - **Menu Browser**: Searchable, category-filtered view of currently available dishes.
  - **Order Tracking**: View personal order status in real time.
  - **Table Reservations**: Book tables with future date/time validation and cancel pending bookings.
  - **Feedback**: Submit 1–5 star ratings and dining reviews.

---

## Technology Stack

- **Language**: Java 11
- **UI**: XML Layouts + Material Components (`com.google.android.material:material:1.12.0`), ViewBinding, Edge-to-Edge insets, Light/Dark theme support
- **Architecture**: MVVM (`androidx.lifecycle:lifecycle-viewmodel`, `lifecycle-livedata`), Repository Pattern, DiffUtil `ListAdapter`
- **Backend**: Firebase BOM `33.11.0` (`firebase-auth`, `firebase-firestore`, `firebase-analytics`)
- **Build**: Android Gradle Plugin `8.7.3`, `compileSdk 35`, `minSdk 24`, `targetSdk 35`, R8 minification & resource shrinking enabled for `release` builds
- **Testing**: JUnit 4, Mockito, AndroidX Arch Core Testing

---

## Project Structure

```text
app/src/main/java/com/example/restaurantrms/
├── core/
│   ├── common/          # CurrencyFormatter (ZAR R), DateUtils, InputValidator, OrderCalculator, Result
│   └── constants/       # FirestoreCollections, OrderStatus, ReservationStatus, UserRole
├── data/
│   ├── models/          # DashboardStats, Feedback, InventoryItem, MenuItem, Order, OrderItem, Reservation, RestaurantTable, UserProfile
│   └── repositories/    # AuthRepository, DashboardRepository, FeedbackRepository, InventoryRepository, MenuRepository, OrderRepository, ReservationRepository, TableRepository, UserRepository
└── presentation/
    ├── auth/            # AuthViewModel (+ LoginActivity, RegisterActivity in root package)
    ├── common/          # EdgeToEdgeHelper, StatusBadgeHelper, ThemePreferences
    ├── dashboard/       # DashboardFragment, DashboardViewModel
    ├── feedback/        # FeedbackFragment, FeedbackViewModel
    ├── inventory/       # InventoryFragment, InventoryViewModel
    ├── main/            # OperationsHubFragment, SessionViewModel (+ MainActivity in root package)
    ├── menu/            # MenuFragment, MenuListAdapter, MenuViewModel
    ├── orders/          # CreateOrderFragment, OrderListAdapter, OrderQueueFragment, OrdersViewModel
    ├── reservations/    # ReservationsFragment, ReservationsViewModel
    ├── settings/        # SettingsFragment
    ├── staff/           # StaffManagementFragment, StaffViewModel
    └── tables/          # TablesFragment, TablesViewModel
```

---

## Firebase Configuration & Security

- The app connects to Firebase project `restaurantrms` via `app/google-services.json`.
- Production-ready **Firestore Security Rules** and **Composite Indexes** are authored in:
  - [`firestore.rules`](firestore.rules)
  - [`firestore.indexes.json`](firestore.indexes.json)
- These rules enforce role-based access control (`customer`, `waiter`, `chef`, `manager`, `admin`), lock self-registration to `customer`, validate order/menu/inventory fields, and block modifications to terminal (`completed` / `cancelled`) orders.
- **Note**: Rules and indexes are **not** auto-deployed. To deploy them to your Firebase project when ready, run:
  ```bash
  firebase deploy --only firestore --project restaurantrms
  ```

---

## Build, Test & Run

### Clone Repository
```bash
git clone https://github.com/BafanaCode/restaurant-management-system.git
cd restaurant-management-system
```

### Unit Tests
```bash
./gradlew testDebugUnitTest
```

### Build Debug & Release APKs
```bash
./gradlew assembleDebug
./gradlew assembleRelease
```

### Install & Launch on Connected Device
```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n com.example.restaurantrms/.LoginActivity
```

---

## Known Limitations
- **Firestore Rules Deployment**: `firestore.rules` and `firestore.indexes.json` are staged locally and require explicit deployment via Firebase CLI before backend enforcement takes effect on the live project.
- **Staff Account Provisioning**: New users self-register as `customer` and are promoted to `waiter`, `chef`, or `manager` by an existing manager via **More → Staff & Roles**.
