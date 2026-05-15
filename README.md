# Gandha-Siri

Gandha-Siri is an Android application for smart sandalwood/tree registration, farm monitoring, farmer safety, and sustainability record keeping.

## Project Overview

The app helps farmers maintain digital records for planted trees using photo evidence, GPS tagging, girth measurements, growth tracking, and emergency alert workflows. It is structured for academic evaluation and can be extended for field deployment.

## Existing Features

- Farmer authentication and profile flow
- Tree registration with:
  - Unique tree tag ID generation
  - Camera image capture
  - Gallery image upload
  - GPS latitude/longitude tagging
  - Girth and age entry
  - Health status, host tree, and care-date fields
- Dashboard with total trees, alert count, average girth, and last update
- Tree register with detail, edit, and delete flows
- Panic alert flow with SMS, GPS link, notification, and alert history
- Contacts management for selected emergency contacts
- Growth tracker, map view, legal guide, security checklist, chatbot, market trends, and document/profile screens
- Local persistence using Room database
- Background sync worker placeholder for future cloud/Firebase synchronization

## Tech Stack

- Android Studio project
- Kotlin activities and adapters
- XML layouts
- Room database
- Google Play Services Location
- Material Components
- RecyclerView
- WorkManager
- Google Maps dependency

## Important Files

```text
settings.gradle.kts
build.gradle.kts
app/build.gradle.kts
app/src/main/AndroidManifest.xml
app/src/main/java/com/example/gandha_siri/
  MainActivity.kt
  AddTreeActivity.kt
  LoginActivity.kt
  RegisterActivity.kt
  MenuActivity.kt
  auth/
  adapter/
  database/
  ui/
  utils/
  view/
  worker/
app/src/main/res/layout/
app/src/main/res/drawable/
app/src/main/res/values/
app/src/main/res/xml/file_paths.xml
```

## Database Modules

Room database classes are under:

```text
app/src/main/java/com/example/gandha_siri/database/
```

Core entities include:

- `Tree`
- `Contact`
- `AlertHistory`

The database entry point is `AppDatabase.kt`.

## Permissions

The app declares permissions for:

- Location tagging: `ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION`
- Panic/SOS SMS: `SEND_SMS`
- Alert notifications: `POST_NOTIFICATIONS`

Camera capture is handled through Android activity result APIs and `FileProvider` paths configured in:

```text
app/src/main/res/xml/file_paths.xml
```

## Build and Run

1. Open this folder in Android Studio.
2. Sync Gradle.
3. Run the `app` module on an emulator or Android device.
4. Grant location, notification, and SMS permissions when testing GPS and panic alert features.

## Academic Evaluation Notes

- The project has a modular package structure for authentication, database, adapters, UI screens, utilities, custom views, and workers.
- Core records are stored locally, so evaluators can test the application without requiring Firebase setup.
- The codebase includes feature screens relevant to farmer safety, sustainability tracking, and tree monitoring.
- Firebase can be added later by syncing Room entities from `TreeDao`, `ContactDao`, and `AlertHistoryDao` to Firestore or Realtime Database.

## Future Enhancements

- Firebase Authentication and Firestore synchronization
- Offline-first cloud backup
- QR code labels for registered trees
- Verified forest department inspection workflow
- Export reports as PDF/CSV for legal and academic review
