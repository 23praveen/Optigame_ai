# OptiGames - MVVM Clean Architecture

A sample Android application demonstrating MVVM architecture with clean layering, leveraging Hilt for dependency injection and Jetpack Compose for UI.

## Architecture Overview

The application follows a layered architecture with clear separation of concerns:

### Package Structure

```
com.optigames/
├── domain/
│   ├── model/          # Domain entities (Game)
│   ├── repository/     # Repository interfaces (GameRepository)
│   ├── usecase/        # Business logic use cases (GetFeaturedGamesUseCase)
│   └── Result.kt       # Result wrapper for success/error handling
├── data/
│   └── repository/     # Repository implementations
├── ui/
│   ├── base/           # Base classes and utilities
│   │   ├── OptiGameViewModel.kt    # Base ViewModel with coroutine helpers
│   │   └── UiState.kt              # UI state container
│   ├── home/           # Home feature
│   │   ├── HomeViewModel.kt        # ViewModel with state management
│   │   └── HomeScreen.kt           # Compose UI
│   ├── theme/          # Compose theme
│   └── MainActivity.kt
└── di/
    └── RepositoryModule.kt         # Hilt dependency injection
```

## Key Components

### Domain Layer
- **Models**: `Game` data class representing a game item
- **Repository Interface**: `GameRepository` defines contract for data operations
- **Use Cases**: `GetFeaturedGamesUseCase` wraps repository calls with Result handling
- **Result**: Sealed class for handling success/error/loading states

### Data Layer
- **Repository Implementation**: `GameRepositoryImpl` provides placeholder data
- **Dependency Injection**: Bound via Hilt `RepositoryModule`

### UI Layer
- **Base ViewModel**: `OptiGameViewModel` extends AndroidX ViewModel with helper methods
- **UiState**: Generic container for loading/success/error states
- **HomeViewModel**: Consumes `GetFeaturedGamesUseCase`, emits `UiState<List<Game>>`
- **HomeScreen**: Compose UI rendering games list with loading/error handling
- **Theme**: Material 3 theme configuration

## Testing

Unit tests are included for:
- `GetFeaturedGamesUseCaseTest`: Verifies use case behavior with mock repository
- `HomeViewModelTest`: Verifies ViewModel state emission and lifecycle

Run tests with:
```bash
./gradlew test
```

## Running the App

Build and run on an Android device:
```bash
./gradlew installDebug
```

## Dependencies

- **Jetpack Compose**: Modern UI toolkit
- **Hilt**: Dependency injection
- **Coroutines**: Asynchronous programming
- **Lifecycle**: ViewModel and coroutine scope management
- **Mockito**: Mocking for tests

## Data Flow

1. User opens Home screen
2. `HomeViewModel` is created and initializes `GetFeaturedGamesUseCase`
3. Use case calls `GameRepository.getFeaturedGames()`
4. Repository returns `Result<List<Game>>`
5. ViewModel converts Result to `UiState` and emits via StateFlow
6. Compose UI collects state and renders accordingly

## Features

- ✅ Clean architecture with clear layer separation
- ✅ MVVM pattern with state management
- ✅ Dependency injection with Hilt
- ✅ Coroutine-based async operations
- ✅ Result handling for errors
- ✅ Jetpack Compose UI
- ✅ Unit tests for use case and ViewModel
- ✅ Placeholder data for testing/previews
