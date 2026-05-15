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

## Screenshots

<img width="720" height="1517" alt="5" src="https://github.com/user-attachments/assets/fe3949ba-9a7f-4c1e-843b-72f19dd56b00" />

<img width="720" height="1600" alt="4" src="https://github.com/user-attachments/assets/3836b12b-e612-47a9-9ecc-78f1907d06e8" />

<img width="719" height="1487" alt="3" src="https://github.com/user-attachments/assets/2862878c-5e6d-4808-9b30-eccfa183595f" />

<img width="720" height="1600" alt="2" src="https://github.com/user-attachments/assets/f9b1c986-f95a-491b-bf32-136a00c31e30" />

<img width="719" height="1532" alt="1" src="https://github.com/user-attachments/assets/1cc7c220-0ab2-4939-83e5-b01b1a789206" />

<img width="719" height="1933" alt="8" src="https://github.com/user-attachments/assets/dc5e4be9-46b7-48c1-aa65-c6e1acad8ac7" />

<img width="360" height="1446" alt="7" src="https://github.com/user-attachments/assets/a852dd6c-5f46-47f5-a460-907f4a3bf980" />

<img width="663" height="1600" alt="6" src="https://github.com/user-attachments/assets/adfa7746-89a3-4493-b444-ead7f02f21b8" />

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
