# 🌿 EcoTrack — Personal Field Observation & Environmental Journal

[![Android Studio](https://img.shields.io/badge/Android%20Studio-Ladybug%20%7C%202026.2-green.svg)](https://developer.android.com/studio)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-blue.svg)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-brightgreen.svg)](https://developer.android.com/jetpack/compose)
[![Min API](https://img.shields.io/badge/Min%20SDK-24%20(Android%207.0)-orange.svg)](https://developer.android.com)

**EcoTrack** is a multi-screen Android application built in **Kotlin** using **Jetpack Compose** and **Material 3**. It serves as an offline digital field journal for outdoor explorers, botany students, researchers, and gardeners to record field observations alongside in-app **CameraX** photographs, local **Room SQLite** storage, and live telemetry from hardware device sensors (**Ambient Light** & **Accelerometer**).

---

## 📱 App Highlights & Core Features

* **5 Interactive Material 3 Screens:**
  1. **Home Dashboard (`HomeScreen`):** Displays real-time environmental sensor cards, overall entry statistics, recent observations, and quick-add FAB.
  2. **Observations Feed (`ObservationListScreen`):** Searchable feed with real-time `OutlinedTextField` search bar, category filter chips (*Plants, Animals, Water, Soil, General*), and item deletion.
  3. **Observation Detail (`ObservationDetailScreen`):** Full-screen photo view via Coil `AsyncImage`, field notes, timestamp, log-time environmental metadata (Lux & Tilt °), Edit button, and Delete confirmation dialog.
  4. **Add / Edit Entry (`AddEditObservationScreen`):** Live CameraX preview box (`CameraPreview`), photo capture trigger, title/notes fields, category selector, live level/tilt badge indicator, and Room save/update validation.
  5. **Settings Station (`SettingsScreen`):** In-app Dark Forest Theme switch, live Ambient Light Lux meter, Accelerometer tilt angle & shake count diagnostics, manual WorkManager sync trigger, and database reset options.

* **Offline Room Persistence (Full CRUD):**
  * **Create:** Log new observations with title, category, notes, photo file path, and sensor readings.
  * **Read:** Reactive `Flow` data streams filtering all entries by search query and category chips.
  * **Update:** Edit existing observation fields and retake photos.
  * **Delete:** Remove individual entries or clear all records from SQLite storage.

* **CameraX Integration:** Live `PreviewView` embedded via Compose `AndroidView`. Snapping a photo saves a JPEG to internal app storage (`filesDir`), storing the file path in Room DB.

* **Hardware Sensors Integration:**
  * **Ambient Light Sensor (`Sensor.TYPE_LIGHT`):** Measures Lux brightness, categorizing conditions (*Full Sun, Partial Shade, Indoor, Low Light, Dark*).
  * **Accelerometer (`Sensor.TYPE_ACCELEROMETER`):** Computes 3D pitch/tilt angle, providing a digital **Bubble-Level Badge** (*Level Ground* vs *Tilted*) on the camera capture screen.

* **Scheduled Background Work (WorkManager):** Runs `SummaryCleanupWorker` periodically (every 24 hours) or on-demand to purge old temporary photo cache files older than 7 days and post daily summary status bar notifications.

* **Adaptive Layouts & Dual Themes:**
  * **Portrait Mode:** Uses `Scaffold` with a bottom `NavigationBar`.
  * **Landscape Mode:** Dynamically adapts to a left-side `NavigationRail` sidebar layout.
  * **Themes:** Full Light and Dark Forest Green Material 3 color schemes.

---

## 🏛️ System Architecture & Tech Stack

The application strictly follows Google's **MVVM (Model-View-ViewModel)** and **Unidirectional Data Flow (UDF)** guidelines:

```text
[Room SQLite DB] <───> [ObservationDao] <───> [OfflineObservationsRepository] <───> [ViewModels] <───> [Compose UI]
   (Disk File)          (SQL Queries)             (Data Manager / Repository)        (StateFlow)      (Screen View)
```

* **Language:** Kotlin
* **UI Framework:** Jetpack Compose + Material 3
* **Architecture:** MVVM + Repository Pattern + Unidirectional Data Flow (UDF)
* **Local Database:** Room Database (SQLite)
* **Background Work:** WorkManager (`CoroutineWorker`)
* **Camera API:** CameraX (`camera-core`, `camera-camera2`, `camera-lifecycle`, `camera-view`)
* **Sensor API:** Android Sensor Framework (`SensorManager`, `SensorEventListener`)
* **Image Loading:** Coil (`coil-compose`)
* **Testing:** JUnit4, Coroutines Test (`UnconfinedTestDispatcher`), Compose UI Test Rules

---

## 📁 Repository Structure

```text
com.example.androidassignmentapp/
├── data/
│   ├── Observation.kt             # Room @Entity schema
│   ├── ObservationDao.kt          # Room @Dao CRUD SQL queries
│   ├── ObservationDatabase.kt     # RoomDatabase singleton
│   ├── ObservationsRepository.kt  # Repository interface & Offline implementation
│   └── AppContainer.kt            # Manual Dependency Injection container
├── sensor/
│   └── SensorManagerHelper.kt     # Ambient Light & Accelerometer listener helper
├── worker/
│   ├── SummaryCleanupWorker.kt    # CoroutineWorker for cache cleanup & notifications
│   └── WorkManagerScheduler.kt    # Helper object for WorkManager requests
├── ui/
│   ├── theme/                     # Forest Green Color, Type, and Theme
│   ├── navigation/                # EcoTrackRoute sealed class & destination routes
│   ├── camera/                    # CameraPreview composable & photo capture helper
│   ├── home/                      # HomeScreen & HomeViewModel
│   ├── list/                      # ObservationListScreen & ListViewModel
│   ├── detail/                    # ObservationDetailScreen & DetailViewModel
│   ├── add/                       # AddEditObservationScreen & AddEditViewModel
│   └── settings/                  # SettingsScreen & SettingsViewModel
└── MainActivity.kt                # Main activity, adaptive Scaffold, & NavHost
```

---

## 🛠️ How to Build and Run

### Prerequisites
* **Android Studio:** Ladybug (2024.2+) or newer
* **JDK:** Java 17, 21, or 25 (Android Studio JBR)
* **Device / Emulator:** Physical Android device or Emulator running **Android 7.0 (API 24)** or higher

### Steps
1. Clone this repository:
   ```bash
   git clone https://github.com/your-username/AndroidAssignmentApp.git
   ```
2. Open the project in **Android Studio**.
3. Allow Gradle to sync dependencies (`File -> Sync Project with Gradle Files`).
4. Connect an Android emulator or physical device.
5. Click **Run** (`Shift + F10`) to build and launch **EcoTrack**.

---

## 🧪 Running Automated Tests

* **Run Unit Tests:**
  ```bash
  ./gradlew test
  ```
  *(Verifies `ListViewModelTest` search & category filtering state flow logic).*

* **Run Instrumented Tests:**
  ```bash
  ./gradlew connectedAndroidTest
  ```
  *(Verifies Room DAO in-memory database CRUD queries and Compose UI navigation).*

---

## 🔗 Links & Submission Evidence

* **Public Interactive Prototype:** `[Insert Public View-Only Penpot/Figma Prototype Link]`
* **Written PDF Report:** `MobileApplications_YourName.pdf`
* **Demo Video:** `MobileApplications_YourName.mp4`
