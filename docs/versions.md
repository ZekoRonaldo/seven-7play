# Toolchain and library versions, and why

The spec asks for the latest stable versions. These are the latest stable versions that
actually work together, and this note records the two places where "latest" had to give.

| Piece | Version |
| --- | --- |
| Android Gradle Plugin | 9.5.3 |
| Gradle | 9.9.4 |
| Kotlin | 2.4.21 |
| Compose BOM | 2026.12.00 |
| Media3 | 1.11.2 |
| Room | 2.8.5 |
| Hilt | 2.61 |
| Navigation Compose | 2.10.2 |
| Coil | 3.7.0 |
| compileSdk / targetSdk | 37 / 37 |
| minSdk | 26 |

## Kotlin 2.4.21 instead of 2.5.0

Android Gradle Plugin 9 ships Kotlin support itself: applying `org.jetbrains.kotlin.android`
fails with "no longer required for Kotlin support since AGP 9.0". With built-in Kotlin the
Kotlin Gradle Plugin version is declared on the buildscript classpath instead.

Kotlin 2.5.0 compiles the app, but Hilt 2.61 - the newest Hilt release - bundles a
`kotlin-metadata-jvm` reader that tops out at metadata version 2.4.0, so
`hiltJavaCompileDebug` fails with:

    Provided Metadata instance has version 2.5.0, while maximum supported version is 2.4.0

Kotlin 2.4.21 is the newest Kotlin whose metadata Hilt can read, so the project stays on
2.4.21 until a Hilt release supports newer metadata.

## KSP

KSP is pinned to 2.3.16, the newest published release, declared on the buildscript
classpath next to the Kotlin Gradle Plugin.

## Upgrade path

Bump Kotlin to 2.5.x (and the compose plugin with it) as soon as Hilt publishes a release
that reads Kotlin 2.5 metadata. Nothing else needs to change.
