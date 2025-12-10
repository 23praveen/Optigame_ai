# Testing Guide for VPN Foundation

## Overview
This guide provides instructions for testing the VPN Foundation Android application.

## Manual Testing

### Prerequisites
- Android device or emulator (API 26+)
- Android Studio or command-line tools
- Physical device with VPN Service support (for physical testing)

### Test Scenarios

#### 1. Server List Display
**Steps**:
1. Launch the app
2. Verify 8 demo servers are displayed
3. Verify servers show:
   - City, Country name
   - Protocol (WireGuard)
   - Latency value in ms with color coding
   - Server location information

**Expected Results**:
- All servers visible in scrollable list
- Latency badges colored appropriately (Green < 50ms, Yellow 50-100ms, Red > 100ms)
- Servers sorted by latency (Toronto 35ms at top)

#### 2. Subscription Tier Gating
**Steps**:
1. Launch app with default (FREE) subscription
2. Verify VPN server list is NOT visible
3. Verify "Upgrade to Premium" message is shown
4. Verify "Upgrade Now" button is present

**Expected Results**:
- FREE tier users see subscription gate
- No server list access without premium

#### 3. Server Selection
**Steps**:
1. Set subscription tier to PREMIUM in AuthRepository
2. Launch app
3. Tap on different servers
4. Verify selection state changes

**Expected Results**:
- Selected server highlighted in UI
- Connect button becomes enabled only with selection
- Selection persists until changed

#### 4. Connection Flow
**Steps**:
1. Select a server
2. Tap "Connect" button
3. Observe connection progress
4. Wait for completion

**Expected Results**:
- Connection status shows "Connecting..."
- Status transitions to "Connected" with server name
- Disconnect button becomes available
- Connect button becomes disabled

#### 5. Disconnection Flow
**Steps**:
1. Ensure VPN is connected
2. Tap "Disconnect" button
3. Observe disconnection progress
4. Wait for completion

**Expected Results**:
- Status shows "Disconnecting"
- Returns to "Disconnected" state
- Connect button re-enabled
- Server selection preserved

#### 6. Latency Sorting
**Steps**:
1. Observe server list order
2. Wait for WorkManager to update latencies (or trigger manually)
3. Observe order changes

**Expected Results**:
- Servers remain sorted by latency (lowest first)
- Dynamic sorting as latencies update
- Color coding updates appropriately

#### 7. Error Handling
**Steps**:
1. Simulate connection failure (network off)
2. Attempt to connect
3. Observe error state and retry behavior

**Expected Results**:
- Error message displayed
- Fallback server attempted (up to 3 retries)
- Error state shown if all retries fail

#### 8. Background Ping Updates
**Steps**:
1. Connect device to Wi-Fi
2. Let app run for 15+ minutes
3. Enable WorkManager logging
4. Observe WorkManager job executions

**Expected Results**:
- PingWorker executes every 15 minutes
- Server latencies update in background
- UI reflects updated values

## Automated Testing

### Unit Tests
Create test files under `app/src/test/java/`

```kotlin
// Example: VPNRepositoryTest
class VPNRepositoryTest {
    @Test
    fun testConnectFlow() {
        // Test connection state transitions
    }

    @Test
    fun testRetryLogic() {
        // Test fallback retry mechanism
    }

    @Test
    fun testLatencyUpdate() {
        // Test ping and latency updates
    }
}
```

### Android Tests
Create test files under `app/src/androidTest/java/`

```kotlin
// Example: VPNScreenTest
class VPNScreenTest {
    @Rule
    @JvmField
    val composeTestRule = createComposeRule()

    @Test
    fun testServerListDisplays() {
        // Test Compose UI rendering
    }

    @Test
    fun testConnectButtonEnabled() {
        // Test button state management
    }
}
```

### Running Tests

```bash
# Run all tests
./gradlew test

# Run unit tests only
./gradlew testDebug

# Run instrumented tests
./gradlew androidTest

# Run specific test class
./gradlew test --tests "com.vpnfoundation.data.repository.VPNRepositoryTest"

# Run with coverage
./gradlew testDebug --coverage
```

## Integration Testing

### Database Testing
```kotlin
@RunWith(AndroidRunner::class)
@SmallTest
class VPNServerDaoTest {
    @Rule
    @JvmField
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private lateinit var database: AppDatabase
    private lateinit var serverDao: VPNServerDao

    @Before
    fun setup() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).build()
        serverDao = database.vpnServerDao()
    }

    @After
    fun teardown() {
        database.close()
    }

    @Test
    fun insertAndRetrieveServer() = runTest {
        val server = VPNServer(
            id = "test-1",
            name = "Test",
            country = "USA",
            city = "Test City",
            address = "test.example.com",
            port = 51820,
            latitude = 0.0,
            longitude = 0.0
        )

        serverDao.insertServer(server)
        val retrieved = serverDao.getServerById("test-1")

        assertEquals(server, retrieved)
    }
}
```

### WorkManager Testing
```kotlin
@RunWith(AndroidRunner::class)
class PingWorkerTest {
    @get:Rule
    val wmRule = WorkManagerTestInitHelper.initializeTestWorkManager(
        ApplicationProvider.getApplicationContext()
    )

    @Test
    fun testPingWorkerRuns() {
        val testRequest = OneTimeWorkRequestBuilder<PingWorker>()
            .build()

        wmRule.workManager.enqueueWork(testRequest)
        wmRule.workManager.getWorkInfoByIdLiveData(testRequest.id)
            .getOrAwaitValue()

        // Assert work succeeded
    }
}
```

## Performance Testing

### Latency Measurement
```kotlin
@Test
fun benchmarkPingLatency() {
    val provider = MockVPNProvider()
    val server = VPNServer(/* ... */)

    val startTime = System.currentTimeMillis()
    val result = runBlocking {
        provider.ping(server)
    }
    val duration = System.currentTimeMillis() - startTime

    assertTrue(duration < 1000) // Should complete within 1 second
    assertTrue(result.isSuccess)
}
```

### Memory Profiling
1. Open Android Studio's Profiler
2. Connect device/emulator
3. Launch app
4. Monitor:
   - Memory usage (heap)
   - GC frequency
   - Object allocations

**Expected**:
- Steady memory usage (no leaks)
- Reasonable GC pauses
- No increasing allocations

## Device Testing Checklist

- [ ] Minimum SDK (API 26) device
- [ ] Maximum SDK (API 34) device
- [ ] Device with physical VPN support
- [ ] Emulator with VPN simulation
- [ ] Network with varying latencies
- [ ] Low battery mode enabled
- [ ] Airplane mode toggling
- [ ] App background/foreground transitions

## Logging and Debugging

### Enable Detailed Logging
```bash
# Set logcat filter
adb logcat "VPN*:V" "*PingWorker:V" "*VPNRepository:V"

# Save logs to file
adb logcat > vpn_logs.txt
```

### Common Issues and Solutions

**Issue**: Servers not appearing
- **Solution**: Check Room database initialization
- **Debug**: Verify serverDao.insertServers() is called

**Issue**: WorkManager not running
- **Solution**: Ensure device is connected and screen on for testing
- **Debug**: Check WorkManager job scheduling logs

**Issue**: Connection timeout
- **Solution**: Network connectivity issue
- **Debug**: Check internet permission and network access

**Issue**: UI not updating
- **Solution**: Flow not being observed correctly
- **Debug**: Verify StateFlow emissions and collectors

## Continuous Integration

Add to CI pipeline:
```yaml
# Example GitHub Actions
- name: Run Tests
  run: ./gradlew test

- name: Run Lint
  run: ./gradlew lint

- name: Upload Reports
  uses: actions/upload-artifact@v2
  with:
    name: test-results
    path: app/build/reports/
```

## Test Coverage Goals

- **Unit Tests**: 80%+ coverage of business logic
- **Integration Tests**: 60%+ coverage of data layer
- **UI Tests**: Core user flows covered
- **Overall**: 70%+ code coverage

## Reporting Issues

When reporting test failures:
1. Include device model and API level
2. Provide logcat output
3. Describe reproduction steps
4. Attach relevant code snippets
5. Include screenshots if UI related

## Conclusion

Comprehensive testing ensures reliability and quality of the VPN Foundation application. Follow these guidelines for systematic validation of all features.
