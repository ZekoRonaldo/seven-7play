# Signing

Every build has to install over the previous one, so every build must carry the same
signing certificate.

## Where the key lives

The key does **not** live in this repository. It is a debug-purpose key held as a base64
GitHub Actions secret (`SEVEN_KEYSTORE_BASE64`) together with its passwords
(`SEVEN_KEYSTORE_PASSWORD`, `SEVEN_KEY_PASSWORD`, alias in `SEVEN_KEYSTORE_ALIAS`).

The workflow writes it to `$RUNNER_TEMP/seven7play.keystore` and exports
`SEVEN_KEYSTORE_PATH`; `app/build.gradle.kts` picks it up from the environment. Without
those variables a local build falls back to the machine's own `~/.android/debug.keystore`,
which is fine for a scratch build but must never be what a handed-over APK is signed with.

## Why a separate key at all

AGP's default debug key is regenerated per machine, so two builds from different machines
(or a fresh CI runner) would produce different certificates and the second install would
fail with a signature mismatch. A single pinned key removes that.

## Proving the update path

`Signature check` in the workflow builds the APK twice in one job and compares the
certificate digest of both files with `apksigner verify --print-certs`. If the two differ,
the job fails. That proves the key is stable across builds; it is not a substitute for
installing over an older build on a real phone, which has to be done on the device.
