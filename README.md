# VPN Foundation Android App

A comprehensive Android VPN application built with Kotlin, Jetpack Compose, and modern Android best practices.

## Features

### Core VPN Integration
- **Abstraction Interface**: IVPNProvider for connection control
- **Mock VPN Provider**: Non-root VPN implementation using Android VpnService
- **Credential Storage**: Secure credential management
- **Telemetry**: Connection metrics (bytes in/out, packets, duration)

### VPN Repository
- Manual server selection with fallback retries
- Connection state management
- Ping benchmarking via WorkManager background tasks
- Automatic latency updates

### Compose UI
- Server list with mock data (8 pre-configured servers)
- Real-time latency sorting
- Connect/disconnect controls
- Subscription tier gating
- Connection status display

### Permission Handling
- BIND_VPN_SERVICE: Required for VPN operations
- CHANGE_VPN_STATE: For connection state changes
- INTERNET & NETWORK: For connectivity
- WAKE_LOCK & BOOT_COMPLETED: For background services

## Architecture

### Data Layer
- **Room Database**: Persistent server data storage
- **Models**: VPNServer, ConnectionState, VPNCredentials, SubscriptionTier

### Business Logic
- **VPNRepository**: Central hub for VPN operations
- **AuthRepository**: Subscription tier management
- **PingWorker**: WorkManager integration for latency updates

### Presentation Layer
- **VPNViewModel**: MVVM pattern with Compose integration
- **Compose Screens**: VPNScreen with interactive UI components

### Dependency Injection
- **Koin**: Service locator for all dependencies

## Getting Started

### Prerequisites
- Android SDK 26+
- Kotlin 1.9.0+
- Gradle 8.0+

### Building
```bash
./gradlew build
```

### Running Tests
```bash
./gradlew test
```

## Project Structure

```
app/
├── src/main/
│   ├── java/com/vpnfoundation/
│   │   ├── data/
│   │   │   ├── local/        # Room database
│   │   │   ├── model/        # Data models
│   │   │   └── repository/   # Business logic
│   │   ├── vpn/
│   │   │   ├── abstraction/  # IVPNProvider interface
│   │   │   ├── provider/     # MockVPNProvider
│   │   │   ├── service/      # VPNService
│   │   │   └── worker/       # WorkManager tasks
│   │   ├── ui/
│   │   │   ├── screen/       # Compose screens
│   │   │   ├── theme/        # Material3 theme
│   │   │   └── viewmodel/    # MVVM ViewModels
│   │   ├── di/               # Dependency injection
│   │   └── MainActivity.kt
│   └── res/
│       ├── values/
│       ├── mipmap/
│       └── xml/
└── build.gradle.kts
```

## Key Components

### IVPNProvider Interface
Abstraction for VPN operations:
- `connect()` / `disconnect()`
- `ping()` - Latency measurement
- `getTelemetry()` - Connection metrics
- `storeCredentials()` / `getCredentials()`

### VPNRepository
Coordinates VPN operations:
- Server management with Room DAO
- Connection state flow
- Fallback retry logic (max 3 attempts)
- WorkManager ping scheduling

### PingWorker
Background task via WorkManager:
- Runs every 15 minutes
- Updates server latencies
- Requires network connectivity
- Exponential backoff policy

### Compose UI
- Server list with latency badges
- Real-time connection status
- Subscription tier gating
- Responsive Material3 design

## Servers

Pre-configured server locations:
- New York, USA (45ms)
- Los Angeles, USA (55ms)
- London, UK (75ms)
- Frankfurt, Germany (85ms)
- Singapore (120ms)
- Tokyo, Japan (105ms)
- Toronto, Canada (35ms)
- Sydney, Australia (180ms)

## Dependencies

- **Jetpack Compose**: UI Framework
- **Room**: Database
- **WorkManager**: Background tasks
- **Koin**: Dependency Injection
- **Kotlin Serialization**: Data serialization
- **Logback**: Logging
- **OkHttp**: HTTP client
- **Ktor**: HTTP client alternative

## Permissions

Required permissions in AndroidManifest.xml:
```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.BIND_VPN_SERVICE" />
<uses-permission android:name="android.permission.CHANGE_VPN_STATE" />
<uses-permission android:name="android.permission.WAKE_LOCK" />
```

## Testing

Run tests with:
```bash
./gradlew test
./gradlew androidTest
```

## Notes

- The MockVPNProvider simulates VPN operations without actual tunneling
- Latency values are randomized (5-150ms range)
- Connection delays are simulated for testing
- All credentials are stored in memory (use secure storage in production)

## Future Enhancements

- Real OpenVPN3 / WireGuard integration
- Encrypted credential storage
- Per-server connection logs
- Advanced telemetry dashboard
- Multiple VPN protocol support
- Always-on VPN configuration
- Kill switch functionality
