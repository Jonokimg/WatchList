# WatchList

![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![Android](https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Firebase](https://img.shields.io/badge/Firebase-FFCA28?style=for-the-badge&logo=firebase&logoColor=black)
![MVVM](https://img.shields.io/badge/Architecture-MVVM-2563EB?style=for-the-badge)
![Gradle](https://img.shields.io/badge/Gradle-02303A?style=for-the-badge&logo=gradle&logoColor=white)
![Espresso](https://img.shields.io/badge/Testing-Espresso-6B7280?style=for-the-badge)

A native Android movie collection manager built with Kotlin and Firebase Cloud Firestore. WatchList helps users organise movies they intend to watch, are currently watching, or have completed, while tracking ratings, notes and viewing statistics.

Developed as a university mobile application development project, this repository showcases the original implementation of MVVM, reactive UI state, cloud data persistence, localisation and automated UI testing.

> **Project status:** Academic project completed. The original Firebase backend is no longer active; the source code and screenshots are provided as a portfolio showcase. A separately configured Firebase environment is required for cloud functionality.

## Application preview

<p align="center">
  <img src="screenshots/home-dark.webp" width="29%" alt="Movie collection in dark mode" />
  <img src="screenshots/add-movie.webp" width="29%" alt="Add movie form" />
  <img src="screenshots/profile.webp" width="29%" alt="Profile and collection statistics" />
</p>
<p align="center"><strong>Movie collection · Add movie · Collection analytics</strong></p>
<p align="center">
  <img src="screenshots/settings.webp" width="29%" alt="Language and appearance settings" />
  <img src="screenshots/home-light.webp" width="29%" alt="Movie collection in light mode" />
</p>
<p align="center"><strong>Settings · Light theme</strong></p>

Screenshots are from the original application while its backend was available.

## Key features

- **Collection management:** Add, view, edit and delete movie entries with title, director, year, genre, watch status, star rating, poster URL and personal notes.
- **Search and filter:** Search by title, director or genre and filter by Plan to Watch, In Progress or Completed.
- **Real-time synchronisation:** Observe Firestore collection changes and update UI state through LiveData.
- **Viewing analytics:** Display total, completed, in-progress and planned counts, average rating and the most frequent genres.
- **Sharing:** Share a movie summary via the native Android share sheet.
- **Personalisation:** Switch between light and dark themes and English and Bahasa Melayu interface resources.
- **UI feedback:** Required title validation, empty search states and database operation feedback.
- **Testing:** Espresso instrumentation tests for navigation, form validation, filters, detail views and settings.

## Technology stack

| Area | Technologies |
| --- | --- |
| Language | Kotlin 2.0.21 |
| Android UI | XML layouts, Material Components, Fragments, View Binding, RecyclerView |
| Architecture | MVVM, AndroidX ViewModel, LiveData |
| Database | Firebase Cloud Firestore, Firebase BoM 33.7.0 |
| Asynchronous operations | Kotlin Coroutines, `Task.await()` |
| Navigation | Jetpack Navigation Component, Safe Args |
| Image loading | Glide |
| Preferences and localisation | SharedPreferences, AppCompatDelegate, Android string resources |
| Build | Gradle wrapper, Kotlin DSL, version catalog |
| Testing | JUnit 4, AndroidX Test, Espresso |

## Architecture

The app uses a single activity with multiple fragments and a shared `MediaViewModel`. The ViewModel accesses Firestore directly; there is no separate repository layer in the submitted version.

```mermaid
flowchart TD
    U[MainActivity and Navigation] --> V[Fragments and RecyclerView]
    V -->|User actions| VM[MediaViewModel]
    VM -->|LiveData: list, filter, selection, feedback| V
    VM -->|Coroutine CRUD operations| F[(Cloud Firestore: media)]
    F -->|Snapshot listener| VM
    S[SettingsFragment] --> P[SharedPreferences and AppCompatDelegate]
```

The snapshot listener orders documents by `addedAt` (newest first). The ViewModel exposes collection data, selected item and operation status, and computes collection statistics. Fragments observe state and render the interface. The listener is removed when the ViewModel is cleared.

## Project structure

```text
app/
  src/
    main/
      java/com/example/assignment3/
        adapter/       RecyclerView movie adapter
        data/          MediaModel
        ui/            Home, Add/Edit, Detail, Profile and Settings fragments
        viewmodel/     Shared MediaViewModel and Firestore operations
        MainActivity.kt
      res/             Layouts, drawables, themes, navigation and localisation
      AndroidManifest.xml
    androidTest/       Espresso instrumentation tests
    test/              Local JUnit example test
  build.gradle.kts
gradle/                Version catalog and Gradle wrapper
screenshots/           Original application screenshots
```

## Running locally

### Prerequisites

- Android Studio with Android SDK Platform 36 installed.
- Android emulator or device running Android 13 (API 33) or newer.
- A configured Java/Gradle toolchain. The original project declares AGP 8.7.3, Gradle 9.3.1 and a Java 21 daemon toolchain; Java/Kotlin target 11. These original versions are retained, but their compatibility has not been verified in a clean build. Adjust the Gradle/AGP combination using Android Studio's compatibility guidance if sync fails.
- A dedicated Firebase development environment if you intend to run cloud features.

### Firebase configuration

1. Create a Firebase project and register an Android app using application ID `com.example.assignment3`.
2. Download the generated `google-services.json` and place it in `app/`. The original Firebase configuration is intentionally excluded and this file is ignored by Git.
3. Enable Cloud Firestore in your development project. The app reads and writes the `media` collection.
4. Configure access safely. The original app has no Firebase Authentication or per-user authorisation; its profile identity is hardcoded. For local testing, prefer the Firestore Emulator (which requires configuring the Firestore client to connect to the emulator). Do not deploy a public database with unrestricted read/write rules. A secure shared deployment would require authentication and appropriate security rules.
5. Open the project in Android Studio, sync Gradle, select an emulator/device, and run the app.

The original database and its movie records are not included. An empty database will initially show an empty collection; add your own test entries through the UI in a suitable development environment.

### Firestore data model

Collection: `media`. The document ID is mapped to `MediaModel.id` using `@DocumentId`.

| Field | Type |
| --- | --- |
| `title`, `director`, `year`, `genre` | String |
| `status` | String: Plan to Watch, In Progress or Completed |
| `rating` | Float / number |
| `posterUrl`, `notes` | String |
| `addedAt` | Long / epoch milliseconds |

## Testing

The source includes 37 annotated test methods: 36 instrumentation tests (including the generated context test) and one local JUnit example test. These are included for review; test pass results are not claimed.

```bash
./gradlew testDebugUnitTest
./gradlew connectedDebugAndroidTest
```

On Windows use `gradlew.bat` instead of `./gradlew`. Instrumentation tests require a connected emulator or device and the configured Firebase environment. Detail screen tests require at least one accessible movie document and currently use a fixed wait for the initial Firestore snapshot. Use isolated test data.

## Scope and limitations

- Original Firebase backend inactive; no live demo or APK is bundled.
- Profile name, handle and tracking date are static demonstration content, not a user authentication system.
- Preferences use SharedPreferences and AppCompatDelegate; this version does not contain DataStore or Room benchmarking code.
- The original source and build configuration are preserved. A fresh Android build and test execution have not been performed as part of preparing this portfolio repository.

## Acknowledgements

Developed as a university mobile application development assignment. Movie poster images displayed in the screenshots are illustrative and remain the property of their respective rights holders.
