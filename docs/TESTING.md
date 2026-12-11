# Testing ViewOwl

## Tests and static analysis

```sh
./gradlew --no-daemon check :app:lintRelease :app:assembleDebug
```

This runs JVM tests, Detekt, and Android Lint for the debug and release
variants. The debug APK is written to `app/build/outputs/apk/debug/`.
[Android CI](../.github/workflows/android.yml) runs the same checks.

A separate CI job uses Gitleaks to scan the entire Git history. These
commands run the working-tree and history scans locally.

```sh
gitleaks detect --source . --no-git --redact
gitleaks detect --source . --redact --log-opts="--all"
```

- `:core:model` tests hit testing, preview geometry, spacing measurements,
  accessibility rules, and consistency across successive screen reads.
- `:core:inspection` tests the ZIP structure, PNG integrity, and writing
  a new report when no screenshot is available.
- Detekt uses `config/detekt/detekt.yml`. Reports are in each module's
  `build/reports` directory.

## Device test

1. Install **ViewOwl DEBUG** and enable its accessibility service.
2. Open Android Settings, tap the lens, and select an element near the bottom
   of the preview. The details should open on a phone and appear on the right
   on a landscape tablet.
3. Choose **Measure**. Select two elements, zoom in, and verify that the
   measurement in dp stays the same. Tap one of the selected elements again,
   then select a different element and check the new measurement.
4. In **Hierarchy**, expand a branch and select a row. Check that the
   selection appears in the preview. Use **Back to app** to return to Settings.
5. Hide the lens with **×**, then restore it with the switch in ViewOwl.

The ADB scripts in `docs/` target a dedicated Pixel 8 emulator and use
its touch coordinates.

- `test-preview-lens.sh` verifies that the lens can be hidden and restored.
- `test-hierarchy-touch.sh` checks the separate touch areas for selecting
  and expanding. Select **Mobile network security** in the **Network & internet**
  preview before running it.

Store device screenshots and test reports in the ignored `captures/`
directory.

## Device matrix

| Emulator | Android | Purpose |
| --- | --- | --- |
| `ViewOwl_API26` | 8.0 (API 26, `minSdk`) | install, launch, widget, instrumented tests |
| `DevLens_Phone` | API 37 | phone UI, update card, font scale, RTL |
| `DevLens_Tablet` | API 37 | split layout |

The API 26 image is `system-images;android-26;google_apis;arm64-v8a`.
The AVD is created by pointing `image.sysdir.1` at that image, because
`avdmanager` does not list it on this machine.

## Instrumented UI tests

```sh
ANDROID_SERIAL=emulator-5554 ./gradlew :app:connectedDebugAndroidTest
```

Seven Compose tests render the home screen with fixed state (no network) and
check the update card: available version, download progress, install action,
failure with retry, GitHub link, the accessibility status pill, and the MIT
licence dialog in the About section.

`ANDROID_SERIAL` picks the device when more than one is attached. The tests
use Espresso 3.7 and scroll the lazy list before asserting, because Compose
composes only visible items.

## Update test

1. Open ViewOwl on a device with internet access. The **Updates** card
   shows the installed version and the result of the GitHub Releases check.
2. If the repository has no releases, the card shows **No releases published
   yet**. When a newer version is published, it shows **Download update**.
3. Tap **Download update** and check the progress bar. When it finishes, the
   button changes to **Install update** and Android asks for permission to install.
4. A checksum or signature mismatch should show an error and delete the
   download before the installation prompt appears.
5. **GitHub** and **Open GitHub** open the repository in a browser.

The [Release workflow](../.github/workflows/release.yml) also verifies
releases. A `vX.Y.Z` tag runs `check`, `lintRelease`, and
`assembleRelease`, then publishes the result to GitHub Releases. See the
[release guide](RELEASING.md) for details.


3. Select **Measure**. Select two elements: the bar shows the horizontal and
   vertical gap plus left/right/top/bottom edge offsets (0 means aligned).
   Zoom the preview and check that the values survive. Tap a third element and
   the measurement re-anchors to the first one.
4. In **Element**, use **Next** and **Prev** to move between siblings; the
   buttons appear only when a sibling exists.
