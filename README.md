# Billing App - Google Play Billing v6 Integration

This Android application demonstrates a complete integration of Google Play Billing Library v6 with backend synchronization, subscription management, and feature gating.

## Features Implemented

### 1. Google Play Billing Library v6
- **BillingManager**: Handles all billing operations
  - Initializes BillingClient with v6 APIs
  - Manages connection state
  - Queries products and purchases
  - Handles purchase flow with activity context
  - Acknowledges purchases
  - Supports Free/Pro/Elite subscription tiers

### 2. Entitlement Management
- **EntitlementStore**: DataStore-based entitlement caching
  - Persists subscription state locally
  - Tracks purchase tokens
  - Monitors subscription expiry
  - Records last verification time

### 3. Feature Gating
- **FeatureGate**: Utility for controlling feature access
  - Defines features with required tiers
  - Provides reactive Flow-based APIs
  - Supports features across tiers:
    - **FREE**: Basic gameplay
    - **PRO**: Ad-free, cloud saves, premium skins, VPN access
    - **ELITE**: Advanced analytics, priority support, exclusive content

### 4. Backend API Services (Retrofit)
All services are defined with Retrofit interfaces:

- **AuthApiService**: Login, registration, token refresh
- **GameProfileApiService**: CRUD operations for game profiles
- **VpnApiService**: Retrieve VPN server list
- **SubscriptionApiService**: Server-side subscription verification
- **TelemetryApiService**: Upload analytics events

### 5. Local Database (Room)
- **GameProfileEntity**: Stores game profiles with sync status
- **TelemetryEventEntity**: Queues telemetry events for upload
- Type converters for complex types (Lists, Maps)
- DAOs with Flow-based reactive queries

### 6. Repository Pattern
- **GameProfileRepository**: Syncs Room ↔ Backend for profiles
- **SubscriptionRepository**: Verifies subscriptions with backend
- **TelemetryRepository**: Batches and uploads telemetry

### 7. Background Sync (WorkManager)
Three periodic workers:
- **SubscriptionValidationWorker**: Validates subscriptions hourly
- **TelemetryUploadWorker**: Uploads events every 6 hours
- **ProfileSyncWorker**: Syncs profiles every 2 hours

All workers use:
- Network constraints
- Exponential backoff retry policy
- Hilt dependency injection

### 8. Dependency Injection (Hilt)
- **NetworkModule**: Provides Retrofit, OkHttp, API services
- **DatabaseModule**: Provides Room database and DAOs
- **AuthInterceptor**: Adds JWT tokens to API requests
- Full support for Workers via HiltWorkerFactory

### 9. UI (Jetpack Compose)
- **MainActivity**: Demo screen showing:
  - Billing connection status
  - Current subscription tier
  - Feature gating examples
- **SettingsScreen**: Subscription management UI
  - Display current tier and status
  - Last verification time
  - Manual sync trigger
  - Sign out functionality

### 10. Testing Support
- **MockPurchaseHelper**: Simulate purchases for testing
- **SampleResponses**: Generate mock API responses
- Unit tests for subscription tier logic

## Architecture

```
app/
├── billing/              # Billing & entitlement logic
│   ├── BillingManager
│   ├── EntitlementStore
│   └── FeatureGate
├── data/
│   ├── api/             # Retrofit service interfaces
│   ├── local/           # Room database, DAOs, converters
│   ├── model/           # Data models with kotlinx.serialization
│   └── repository/      # Repository implementations
├── di/                  # Hilt dependency injection modules
├── worker/              # WorkManager background tasks
├── ui/                  # Compose UI screens & ViewModels
└── testing/             # Mock data & test helpers
```

## Dependencies

- **Billing**: `com.android.billingclient:billing-ktx:6.1.0`
- **Hilt**: `com.google.dagger:hilt-android:2.48`
- **Room**: `androidx.room:room-ktx:2.6.1`
- **Retrofit**: `com.squareup.retrofit2:retrofit:2.9.0`
- **Kotlinx Serialization**: `org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.0`
- **WorkManager**: `androidx.work:work-runtime-ktx:2.9.0`
- **Jetpack Compose**: Material3, Navigation
- **DataStore**: `androidx.datastore:datastore-preferences:1.0.0`

## Acceptance Criteria ✓

1. ✅ **Billing client initializes**: BillingManager connects on app start
2. ✅ **Mock purchase tokens update entitlement store**: MockPurchaseHelper demonstrates this
3. ✅ **Gating utility hides premium features on Free tier**: FeatureGate with Flow-based APIs
4. ✅ **Retrofit services compile with sample responses**: All services defined, SampleResponses provided
5. ✅ **Sync jobs enqueue without errors**: WorkManagerScheduler sets up periodic tasks

## Usage

### Initialize Billing
Billing automatically initializes when the app starts via `BillingManager` injection.

### Simulate Purchases (Testing)
```kotlin
@Inject lateinit var mockPurchaseHelper: MockPurchaseHelper

// Simulate PRO purchase
mockPurchaseHelper.simulateProPurchase()

// Simulate ELITE purchase
mockPurchaseHelper.simulateElitePurchase()

// Clear subscription
mockPurchaseHelper.clearPurchase()
```

### Check Feature Access
```kotlin
@Inject lateinit var featureGate: FeatureGate

// Observe feature availability
featureGate.isFeatureEnabled(FeatureGate.Feature.VPN_ACCESS)
    .collect { isEnabled ->
        if (isEnabled) {
            // Show VPN features
        } else {
            // Show upgrade prompt
        }
    }
```

### Manual Sync
Trigger sync from SettingsScreen or programmatically via repositories.

## Configuration

Update `NetworkModule.BASE_URL` with your actual backend API endpoint.

## Notes

- The app uses kotlinx.serialization for JSON (can be switched to Moshi if preferred)
- All Workers are Hilt-injected for easy testing
- Room database uses type converters for complex types
- AuthInterceptor automatically adds JWT tokens to requests
- DataStore provides type-safe subscription state persistence
