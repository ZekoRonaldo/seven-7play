# SEVEN 7PLAY

An offline audio player for local files. Kotlin, Jetpack Compose, Material 3, AndroidX Media3,
Room, DataStore and Hilt, built from the Phase 1 spec and fourteen design references that are not part of this repository.

## Build

```bash
./gradlew clean testDebugUnitTest lintDebug assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Toolchain versions and the two places where "latest stable" had to give are recorded in
[docs/versions.md](docs/versions.md).

Debug builds are signed with a pinned key supplied by CI from a repository secret, never from
source control; see [docs/signing.md](docs/signing.md). Without the secret the workflow refuses
to produce an APK, because an unpinned key breaks install-over-update.

## Layout

- `data/` MediaStore scanning, settings (DataStore), lyrics loading, Room entities and DAOs
- `playback/` Media3 service, the MediaController bridge, audio effects and the balance processor
- `ui/theme/` design tokens, the three themes and typography
- `ui/components/` shared building blocks (glass card, gradient button, sliders, waves, rows)
- `ui/screens/` one file per screen
- `nav/` routes and the navigation graph
