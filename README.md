# Car Rent App

A modern Android application for car sharing and rentals built with **Kotlin**, **Jetpack Compose / Views**, **Clean Architecture**, **SOLID principles**, and **MVVM / MVP**.

---

## 🚀 Features

- **Interactive Map**: Browse available electric and fuel cars on Google Maps with custom category pins and bottom sheets.
- **Car Catalog**: Filter and inspect available vehicles grouped by fuel type and electric categories (powered by MVP + RxJava).
- **Reservations & Pickup**: Reserve cars with a 15-minute countdown, confirm pickups with fingerprint biometrics (`BiometricPrompt`), and track active rentals.
- **Foreground Service & Live Notifications**: Real-time timer and cost calculation during active rentals, persisting through notifications and task management.
- **Profile & Trip History**: View account details, switch app theme (System / Light / Dark), toggle biometric security, and review past trip history with summary stats and swipe-to-refresh.
- **Offline Resilience**: Automatic background retry for failed trip uploads using WorkManager when network connectivity is restored.
- **Firebase & Crashlytics**: Push notifications via FCM and crash reporting with test crash tools.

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
├── presentation/            # UI Layer (MVVM & MVP patterns)
│   ├── auth/                # Login and authentication
│   ├── cars/                # Car list (MVP + RxJava) and detail screens
│   ├── maps/                # Google Maps integration
│   ├── profile/             # Profile, settings, and trip history
│   ├── rental/              # Rental state management
│   └── common/              # Common UI extensions and Schedulers
└── di/                      # Hilt DI modules (Network, Database, Repositories, UseCases)
```

---

## 🛠️ Tech Stack & Libraries

- **Language**: Kotlin & Coroutines / Flow
- **Architecture**: Clean Architecture + MVVM + MVP
- **Dependency Injection**: Hilt
- **Async & Reactive**: Kotlin Coroutines & RxJava 3 (`Single`, `CompositeDisposable`)
- **Local Persistence**: Room Database & SharedPreferences
- **Networking**: Retrofit & Gson Converter with RxJava3 Adapter
- **Image Loading**: Glide
- **UI Toolkit**: Material Components (Material 3), ViewBinding, Google Maps SDK, SwipeRefreshLayout
- **Background Work**: WorkManager & Foreground Services (`Service`)
- **Security**: AndroidX Biometric API (`BiometricPrompt`)
- **Firebase**: Firebase Cloud Messaging (FCM) & Crashlytics
- **Testing**: JUnit 4, Espresso UI Tests, Kotlin Coroutines Test

---

## 🏛️ Architecture Notes (Part 2)

- **MVP + RxJava:** the *Cars* screen. `CarsFragment` is a passive view, `CarsPresenter` loads data with a Retrofit `Single` (`subscribeOn(io)` / `observeOn(main)`), disposables are cleared in `destroy()`.
- **MVVM + Coroutines, Flow, LiveData:** *Profile* (trip history from Room as `Flow` → `LiveData`), *Map*, *Car details / rental*.
- **Dependency injection:** Hilt (modules for network, database, repositories and use cases).
- **Image loading:** Glide.
- **UI tests:** Espresso tests for the sign-in screen (`app/src/androidTest`).
- **Firebase:** Cloud Messaging (push notifications) and Crashlytics. The *Profile* screen has a *Developer tools* card with *Copy push token* and *Test crash* buttons.
- **R8:** minification, obfuscation and resource shrinking are enabled for release builds (`proguard-rules.pro`).

---

## 🧪 Running Tests

To run unit tests:

```bash
./gradlew testDebugUnitTest
```

To run Espresso UI tests (connected test on device/emulator):

```bash
./gradlew connectedDebugAndroidTest
```
