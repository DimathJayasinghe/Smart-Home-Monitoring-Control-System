# Smart Home — Mobile App

Kotlin + Jetpack Compose Android client for the Smart Home Monitoring & Control
System — reads and writes the same Firestore schema as `functions/` and
`simulator/`.

## Prerequisites

1. Register an Android app with package name `com.smarthome.app` in the
   `smart-home-mad-project` Firebase console.
2. Download `google-services.json` and place it at `app/google-services.json`
   (gitignored — never commit it).

## Build & run

```bash
./gradlew assembleDebug     # connects to the local Firebase emulator suite (10.0.2.2)
./gradlew installDebug      # install on a running emulator/device
./gradlew assembleRelease   # connects to the real smart-home-mad-project — the APK deliverable
```

Debug builds require `firebase emulators:start --only firestore` running from
the repo root first (see root `firebase.json`). No login/signup in this app — it
connects straight to Firestore (`firestore.rules` allows all reads/writes).

## Tests

```bash
./gradlew testDebugUnitTest              # pure-Kotlin logic, no device needed
./gradlew connectedDebugAndroidTest       # requires a running emulator + the Firebase emulator suite
```

## Known limitations

- Push notifications (FCM) only work against the real Firebase project — there is no
  local emulator for Cloud Messaging.
- The full "safety cutoff triggers a push" chain additionally requires `functions/`
  to be deployed to the real project (`firebase deploy --only functions`), which is
  outside this app's scope.
- Camera "feed" is a rotating set of static images (no live video). The web
  simulator owns the rotation (writes `currentSnapshotIndex` to Firestore on a
  timer); this app just displays whichever index is current, live.
