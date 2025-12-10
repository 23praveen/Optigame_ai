# Setup and Build Instructions

## Prerequisites

- Java Development Kit (JDK) 11 or higher
- Android SDK with minimum API 26
- Android Build Tools 34.0.0 or higher
- Kotlin Plugin 1.9.0 or higher
- Gradle 8.0 or compatible Gradle wrapper

## Quick Start

### 1. Clone and Navigate
```bash
cd /home/engine/project
```

### 2. Verify Project Structure
```bash
# Check all essential files are present
find app/src/main/java -type f -name "*.kt" | wc -l
# Should output: 20

# Check resources
find app/src/main/res -type f | wc -l
# Should output: 14
```

### 3. Build the Project
```bash
# Using Gradle wrapper (recommended)
./gradlew build

# Or using Gradle directly
gradle build
```

### 4. Generate APK
```bash
# Debug APK
./gradlew assembleDebug

# Release APK (requires signing)
./gradlew assembleRelease
```

### 5. Install on Device/Emulator
```bash
# Connect device or start emulator, then:
./gradlew installDebug

# Or install built APK directly
adb install app/build/outputs/apk/debug/app-debug.apk
```

### 6. Run the Application
```bash
# Launch on connected device/emulator
./gradlew run

# Or use Android Studio's run button
# Or: adb shell am start -n com.vpnfoundation/.MainActivity
```

## IDE Setup

### Android Studio
1. Open Android Studio
2. File → Open → Select project root
3. Wait for Gradle sync to complete
4. Build → Make Project
5. Run → Run 'app'

### Command Line (No IDE)
```bash
# Ensure ANDROID_HOME is set
export ANDROID_HOME=/path/to/android/sdk

# Build and run
./gradlew installDebug
adb shell am start -n com.vpnfoundation/.MainActivity
```

## Testing

### Run Unit Tests
```bash
./gradlew test
```

### Run Instrumented Tests (Android tests)
```bash
# Requires connected device or emulator
./gradlew connectedAndroidTest
```

### Run Specific Test
```bash
./gradlew test --tests "com.vpnfoundation.data.repository.*"
```

## Clean Build

### Clear Build Cache
```bash
./gradlew clean
```

### Full Rebuild
```bash
./gradlew clean build
```

### Reset Gradle Cache
```bash
rm -rf ~/.gradle/caches/
./gradlew build
```

## Project Configuration

### Update Compilation Settings
Edit `app/build.gradle.kts`:
```kotlin
android {
    compileSdk = 34  // Update if needed
    defaultConfig {
        minSdk = 26    // Minimum supported
        targetSdk = 34 // Latest stable
    }
}
```

### Dependencies Management
All dependencies are in `app/build.gradle.kts`:
- Update version numbers as needed
- Run `./gradlew dependencies` to see dependency tree

### Android Manifest Changes
Edit `app/src/main/AndroidManifest.xml` to:
- Add custom permissions
- Configure app name/icon
- Add additional activities/services

## Environment Variables

### Essential Variables
```bash
# Set Android SDK path
export ANDROID_HOME=/path/to/Android/sdk
export PATH=$PATH:$ANDROID_HOME/tools:$ANDROID_HOME/platform-tools

# Set Gradle options (optional)
export GRADLE_OPTS="-Xmx4096m -XX:MaxPermSize=512m"
```

## Troubleshooting

### Gradle Build Issues
```bash
# Update Gradle wrapper
./gradlew wrapper --gradle-version=8.0

# Clear Gradle cache
./gradlew clean --gradle-user-home ~/.gradle
```

### Dependency Issues
```bash
# Refresh dependencies
./gradlew build --refresh-dependencies

# List dependency conflicts
./gradlew dependencyInsight --configuration compile
```

### SDK/Tools Issues
```bash
# Update SDK tools
sdkmanager --update

# Install missing tools
sdkmanager "build-tools;34.0.0"
sdkmanager "platforms;android-34"
```

### Device Connection Issues
```bash
# List connected devices
adb devices

# Restart ADB daemon
adb kill-server
adb start-server

# Check device permissions
adb shell pm list permissions
```

## Performance Optimization

### Build Optimization
```bash
# Parallel build
export GRADLE_OPTS="-XX:+UseParallelGC -XX:ParallelGCThreads=4"

# Build cache
./gradlew build --build-cache
```

### Emulator Options
```bash
# Launch with GPU acceleration
emulator -avd emulator_name -gpu on

# Optimize memory
emulator -avd emulator_name -memory 2048
```

## Continuous Integration Setup

### GitHub Actions Example
```yaml
name: Build
on: [push, pull_request]
jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v2
      - uses: actions/setup-java@v2
        with:
          java-version: 11
      - run: ./gradlew build
```

### GitLab CI Example
```yaml
build:
  image: android:latest
  script:
    - ./gradlew build
  artifacts:
    paths:
      - app/build/outputs/
```

## Debugging

### Enable Verbose Logging
```bash
./gradlew build --debug
./gradlew test --debug
```

### Logcat Monitoring
```bash
# View all logs
adb logcat

# Filter by app
adb logcat | grep com.vpnfoundation

# Save logs to file
adb logcat > app_logs.txt
```

### Crash Reports
```bash
# Get last crash
adb logcat | grep AndroidRuntime

# Get specific application logs
adb logcat *:S FILTER:V
```

## Documentation

- `README.md` - Project overview and features
- `IMPLEMENTATION.md` - Technical implementation details
- `TESTING.md` - Testing guide and strategies
- `DELIVERABLES.md` - Deliverables checklist
- `PROJECT_SUMMARY.md` - Completion summary
- `SETUP_INSTRUCTIONS.md` - This file

## Support

For issues or questions:
1. Check the documentation files
2. Review code comments
3. Check Logcat output
4. Refer to Android documentation
5. Check dependencies versions

## Next Steps

After successful build:
1. Run the application
2. Test server list display
3. Test connection flows
4. Verify subscription gating
5. Monitor WorkManager tasks
6. Check database persistence

## Version Information

- **Kotlin**: 1.9.0+
- **Gradle**: 8.0+
- **Android Gradle Plugin**: 8.1.0
- **Min SDK**: 26
- **Target SDK**: 34
- **Java**: 11+

---

**Last Updated**: December 2024
**Status**: Production Ready
