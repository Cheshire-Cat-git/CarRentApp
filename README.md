# Car Rent App

A modern Android application for car sharing and rentals built with **Kotlin**, **Jetpack Compose / Views**, **Clean Architecture**, **SOLID principles**, and **MVVM**.

---

## 🚀 Features

- **Interactive Map**: Browse available electric and fuel cars on Google Maps with custom category pins and bottom sheets.
- **Car Catalog**: Filter and inspect available vehicles grouped by fuel type and electric categories.
- **Reservations & Pickup**: Reserve cars with a 15-minute countdown, confirm pickups with fingerprint biometrics (`BiometricPrompt`), and track active rentals.
- **Foreground Service & Live Notifications**: Real-time timer and cost calculation during active rentals, persisting through notifications and task management.
- **Profile & Trip History**: View account details, switch app theme (System / Light / Dark), toggle biometric security, and review past trip history with summary stats and swipe-to-refresh.
- **Offline Resilience**: Automatic background retry for failed trip uploads using WorkManager when network connectivity is restored.

---

## 🏛️ Architecture & Design

The project strictly follows **Clean Architecture** and **SOLID** design principles, organized into distinct architectural layers:

```
com.example.carrentapp/
├── domain/                  # Pure business logic (No Android framework dependencies)
│   ├── model/               # Domain entities & business rules (Car, Rental, Trip, etc.)
│   ├── repository/          # Repository interfaces
│   └── usecases/            # Single-responsibility business use cases
├── data/                    # Data persistence & networking
│   ├── local/               # Room Database, DAOs, and Entities
│   ├── model/               # API DTOs and Mappers
│   └── *.kt                 # Repository implementations (Retrofit, Room, SharedPreferences)
├── presentation/            # UI Layer (MVVM pattern)
│   ├── auth/                # Login and authentication
│   ├── cars/                # Car list and detail screens
│   ├── maps/                # Google Maps integration
│   ├── profile/             # Profile, settings, and trip history
│   ├── rental/              # Rental state management
│   └── common/              # Common UI extensions and DI AppContainer
└── (root package)           # Framework services, WorkManager workers, and notifications
```

---

## 🛠️ Tech Stack & Libraries

- **Language**: Kotlin & Coroutines / Flow
- **Architecture**: Clean Architecture + MVVM
- **Dependency Injection**: Manual DI via `AppContainer`
- **Local Persistence**: Room Database & SharedPreferences
- **Networking**: Retrofit & Gson Converter
- **Image Loading**: Glide
- **UI Toolkit**: Material Components (Material 3), ViewBinding, Google Maps SDK, SwipeRefreshLayout
- **Background Work**: WorkManager & Foreground Services (`Service`)
- **Security**: AndroidX Biometric API (`BiometricPrompt`)
- **Testing**: JUnit 4, Kotlin Coroutines Test, Test Fakes

---

## 🧪 Running Tests

To run the local unit test suite (Use Cases, Domain Rules, and Fakes):

```bash
./gradlew testDebugUnitTest
```
