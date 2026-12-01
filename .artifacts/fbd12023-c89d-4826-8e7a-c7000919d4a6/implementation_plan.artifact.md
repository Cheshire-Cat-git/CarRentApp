# Car to Share - Part 2 Implementation Plan

Implement all requirements specified in `car-to-share-part2.md`:
1. **Hilt Migration (Replacing `AppContainer`)**
2. **Cars Screen on MVP + RxJava**
3. **Firebase Push (FCM) & Crashlytics**
4. **Espresso UI Tests**
5. **R8 and Release Build Configuration**
6. **README Updates**

## Proposed Changes

### 1. Hilt Migration (Step 1)
- Add Hilt dependencies and plugins in `libs.versions.toml`, root build.gradle.kts, and `app/build.gradle.kts`.
- Add `@Inject constructor` to repository implementations (`SessionRepositoryImpl`, `SettingsRepositoryImpl`, `SharedPrefsRentalRepository`, `WorkManagerRentalReminders`, `CarRepositoryImpl`, `TripRepositoryImpl`).
- Create Hilt modules in package `com.example.carrentapp.di`:
  - `NetworkModule`: provides `OkHttpClient`, `Retrofit`, `CarApi`, `TripApi`
  - `DatabaseModule`: provides `AppDatabase`, `TripDao`
  - `RepositoryModule`: binds all repository interfaces and `AppSchedulers`
  - `UseCaseModule`: provides all use cases (`LoginUseCase`, `IsLoggedInUseCase`, `LogoutUseCase`, `GetUserEmailUseCase`, `GetAvailableCarsUseCase`, `GetAvailableCarsRxUseCase`, `ObserveTripsUseCase`, `RefreshTripsUseCase`, `AddTripUseCase`, `ObserveRentalUseCase`, `ReserveCarUseCase`, `CancelReservationUseCase`, `ConfirmPickupUseCase`, `ExpireReservationUseCase`, `FinishRentalUseCase`)
- Create `WorkerEntryPoint` for WorkManager workers.
- Annotate `App`, `AuthActivity`, `MainActivity`, `CarsFragment`, `CarDetailFragment`, `MapFragment`, `ProfileFragment`, `RentalService` with `@HiltAndroidApp`, `@AndroidEntryPoint`, and `@HiltViewModel`.
- Remove `AppContainer.kt` and `appContainer()` extension function.

### 2. Cars Screen on MVP + RxJava (Step 2)
- Add RxJava dependencies and Retrofit RxJava3 adapter.
- Add `getAvailableCarsRx` to `CarApi`, `CarRepository`, `CarRepositoryImpl`.
- Create `AppSchedulers` and `DefaultAppSchedulers`.
- Create `CarsContract` (View & Presenter interfaces) and `CarsPresenter`.
- Update `CarsFragment` to implement `CarsContract.View` using `CarsPresenter`.

### 3. Firebase Push & Crashlytics (Step 3)
- Add Firebase BOM, messaging, analytics, crashlytics dependencies and plugins.
- Create `AppFirebaseMessagingService` for FCM pushes.
- Update `Notifications` with push notification channel/ID.
- Add developer tools card in `fragment_profile.xml` and `ProfileFragment` (Copy token and Test crash buttons).

### 4. Espresso UI Tests (Step 4)
- Add Espresso tests for `AuthActivity` (`AuthScreenTest`).

### 5. R8 and Release Build Configuration (Step 5)
- Configure signing config and release build type in `app/build.gradle.kts`.
- Add `proguard-rules.pro` keeping DTOs and source file info.

### 6. README Updates (Step 6)
- Update `README.md` with architecture notes for Part 2.

## Verification Plan
- Run `./gradlew build` and `./gradlew assembleDebug`
- Run Espresso UI tests
- Verify app startup, navigation, Hilt injection, MVP Cars screen, Firebase integration, and release build.
