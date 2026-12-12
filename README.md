# ViewOwl

Inspect Android interfaces directly on a phone or tablet. Open the floating
lens over another app, tap a button or label, and see its bounds, text and
accessibility details.

To explore the same screen with an AI assistant on your computer, share a
capture ZIP with the companion [ViewOwl MCP server](https://github.com/foxtrotdev/viewowl-mcp).

[![Android CI](https://github.com/foxtrotdev/viewowl/actions/workflows/android.yml/badge.svg)](https://github.com/foxtrotdev/viewowl/actions/workflows/android.yml)
[![License: MIT](https://img.shields.io/badge/license-MIT-FCA311)](LICENSE)
[![minSdk 26](https://img.shields.io/badge/minSdk-26-3DDC84)](https://developer.android.com/about/versions/oreo)
[![Latest release](https://img.shields.io/github/v/release/foxtrotdev/ViewOwl)](https://github.com/foxtrotdev/ViewOwl/releases)

<p align="center">
  <img src="docs/images/home.png" width="200" alt="ViewOwl setup and floating lens setting on a phone">
  <img src="docs/images/tablet.png" width="500" alt="Selected element and its properties on a landscape tablet">
</p>

Inspection runs locally on your phone or tablet. A standard Android device is
enough, with no account, cloud service, or root access required. There are no
analytics, crash reporting or Google services in the app.

## How it works

ViewOwl places a small floating lens over your screen. Tap the lens to freeze
the screen, then tap any element in the preview to see its details. The
inspector exposes the view structure and properties Android makes available.

## Who it is for

| Audience | What you can check |
| --- | --- |
| **Testers, designers, and app owners** | Check why a button feels small or whether TalkBack can identify it, directly on the device. |
| **Android developers** | Inspect view IDs, classes, bounds, margins, spacing in dp, and the view hierarchy. Attach a JSON or ZIP report to a bug. |
| **People learning Android development** | See what a `TextView`, an `android:id`, dp, and a view tree look like in a running app. |

## What you can do

<img src="docs/images/features.png" alt="ViewOwl: setup and updates, element inspection, and distance measurement">

## Screenshots

<p align="center">
  <img src="docs/images/inspector.png" width="280" alt="Inspector over Settings with the selected LinearLayout">
  <img src="docs/images/phone.png" width="280" alt="Measure mode showing the distance between a section header and a file name">
</p>

## Features

| Feature | What it shows | When to use it |
| --- | --- | --- |
| **App** | Package, version, SDK levels, installation dates, permissions, activity, and windows | Identify the app version and screen under inspection |
| **Element** | Class, `viewId`, text, TalkBack description, hint, bounds, states, actions, and extras | Identify a specific view and inspect its properties |
| **Hierarchy** | View tree with filtering and parent/child navigation | Trace how elements are nested |
| **Layout** | Inferred containers, geometry, margins, and a visual map with tappable bounds | Investigate uneven spacing |
| **Strings** | Runtime text, view IDs, duplicates, and text lengths | Find inconsistent labels or text that may be too long |
| **Lint** | Offline checks for small touch targets, missing labels, duplicate IDs, and off-screen elements | Find potential accessibility and layout issues on the device |
| **Measure** | Lines between the selected element and the other one, drawn in the free space between their edges and labelled in dp; an element inside a container shows the padding on all four sides | Check the padding around an element and see which edges are aligned |
| **Export** | JSON report, optional PNG screenshot, or capture ZIP | Attach evidence to a bug report |
| **Updates** | A check for newer versions on GitHub Releases, plus download and installation | Update ViewOwl from within the app |
| **About** | Version, the MIT licence and third-party credits | Meet licence terms and show the source |

The preview can fill a phone screen. On a landscape tablet, the screenshot
appears on the left and the inspector on the right.

## Use a capture with MCP

Open the inspector’s overflow menu and choose **Share capture (ZIP)**.
ViewOwl MCP reads the report and its optional screenshot on your computer.
For live inspection over ADB, use ViewOwl DEBUG on Android 11 or later and
enable its accessibility service. [ViewOwl MCP setup](https://github.com/foxtrotdev/viewowl-mcp#run)

## Getting started

You need a phone or tablet running Android 8.0 (API 26) or later.

1. **Install ViewOwl.** Download the APK from [Releases](../../releases) and
   open it on your device. Android may ask you to allow installation from
   the app you used to open the APK.
2. **Open ViewOwl** and tap **Open accessibility settings**.
3. **Enable the accessibility service.** Select **ViewOwl** in the system
   settings and turn it on. On Android 13 and later, you
   may first need to select **Allow restricted settings** in App info.
4. **Open the app you want to inspect** and tap the floating lens. If the lens
   is hidden, turn on **Show lens over other apps** in ViewOwl.
5. **Tap an element in the preview.** Details appear below the screenshot
   on a phone and to the right on a landscape tablet.
6. **Return to the app** with **Back to app**. Tap **×** to hide the floating
   lens, and use the switch in ViewOwl to restore it.
7. **Check for updates** in the **Updates** card to download a newer build
   from GitHub Releases.

> Inspection works offline. ViewOwl uses the internet for updates.

## Examples

- **“This button is too small.”** Lint flags touch targets below Android's
  recommended 48 dp.
- **“Does this have a TalkBack label?”** Element shows the text,
  `contentDescription`, and the available accessibility properties.
- **“How wide is this gap?”** Measure draws the distance in the free space
  between the facing edges: one line for elements that sit next to each other,
  four padding lines when one element is inside the other.
- **“Why is this label cut off?”** Strings shows the full text and its
  length, and the preview shows the space available on the screen.

## Development

Install JDK 17, Android SDK Platform 36, and Build Tools 36.0.0. Set
`ANDROID_HOME` or configure the SDK location in an untracked
`local.properties` file.

```bash
./scripts/build-apks.sh
```

The script runs JVM tests, Detekt and Android Lint, builds both APKs under
`app/build/outputs/apk/`, and prints their SHA-256 checksums. Download
`viewowl-debug` for a development install or `viewowl-release-unsigned` to
inspect the release build from a completed [Android CI run](https://github.com/foxtrotdev/ViewOwl/actions/workflows/android.yml).
For an installable signed release, use [Releases](https://github.com/foxtrotdev/ViewOwl/releases).
The debug APK also supports live inspection with [ViewOwl MCP](https://github.com/foxtrotdev/viewowl-mcp).

| Variant | `applicationId` | App name | Use |
| --- | --- | --- | --- |
| `debug` | `eu.mokrzycki.viewowl.debug` | ViewOwl DEBUG | Local development alongside the production app |
| `release` | `eu.mokrzycki.viewowl` | ViewOwl | Releases |

Use these ADB commands to open the inspector and report in the debug build.

```bash
adb shell am broadcast -a eu.mokrzycki.viewowl.DEBUG_PICK \
  -n eu.mokrzycki.viewowl.debug/eu.mokrzycki.viewowl.debug.DebugReceiver
adb shell am broadcast -a eu.mokrzycki.viewowl.DEBUG_OPEN_REPORT \
  -n eu.mokrzycki.viewowl.debug/eu.mokrzycki.viewowl.debug.DebugReceiver
```

When an automated run on a device ends, tell the owner that the phone is free.
The debug build shows a short toast; the same message is throttled to one per
10 s.

```bash
adb shell "am broadcast -n eu.mokrzycki.viewowl.debug/eu.mokrzycki.viewowl.debug.TestStatusReceiver \
  -a eu.mokrzycki.viewowl.DEBUG_STATUS --es message 'Tests finished — the phone is free to use'"
```

Send it while ViewOwl is in the foreground. One UI drops broadcasts aimed at a
manifest receiver in a background app.

The project uses Kotlin 2.4, Jetpack Compose with Material 3, Hilt and KSP,
MVVM with StateFlow, a Gradle version catalog, Android Lint, and Detekt.

```text
:app                     Hilt application, MainActivity, InspectorActivity
:core:model              Kotlin models, hit testing, lint, and layout inference
:core:data               Repositories, settings, PackageManager, and DI contracts
:core:inspection         AccessibilityNodeInfo to snapshots, JSON and ZIP export
:core:designsystem       Compose theme and components
:feature:home            Home screen and HomeViewModel
:feature:inspector       App, Element, Hierarchy, Layout, Strings, and Lint screens
:service                 AccessibilityService, floating lens, Compose overlay, and screenshots
```

See [Architecture](docs/ARCHITECTURE.md) for module dependencies and report
flow. [GitHub Actions](.github/workflows/release.yml) builds and publishes
releases. The [release guide](docs/RELEASING.md) explains the workflow.

### Where to start in the code

- `:core:model` contains pure Kotlin and tests for the core behavior.
- `:feature:inspector` shows how the model is presented in Compose.
- `:service` handles the floating lens, screen capture, and overlay.

## Security and privacy

- Inspection runs on the device. Captured app data stays local unless you
  choose to export it.
- ViewOwl contacts `api.github.com` to check GitHub Releases and downloads
  an APK when you choose to update.
- Before installation, ViewOwl verifies the APK's SHA-256 checksum and
  confirms that its signature matches the installed app. It deletes invalid
  downloads.
- `BIND_ACCESSIBILITY_SERVICE` supports reading the view tree when you tap
  the lens. ViewOwl performs inspection on demand.
- `QUERY_ALL_PACKAGES` is used for local metadata about the inspected app.
- Screenshots are optional and stored in the app cache.
- Export opens the Android share sheet, where you choose where to send the
  report.
- Keep signing keys, keystores, and `local.properties` outside Git.

## Inspection limits

- Android's accessibility APIs expose view structure and properties. Text
  color, font size, and third-party string resource names are unavailable.
- Layout infers containers and spacing from the geometry of the screen.
- Screenshots require Android 11 or later. Windows protected with
  `FLAG_SECURE` appear black.
- Compose, Flutter, and WebView apps may expose simplified accessibility
  trees.
- Some system screens return `root=null`, leaving no view tree to inspect.
- The preview freezes the captured screen. **Back to app** returns to the
  running app.

## Glossary

- **Accessibility** is the Android system that exposes a screen's structure
  to assistive tools such as TalkBack.
- **`viewId`** is an identifier for a view, such as `android:id/title`.
- **dp** stands for density-independent pixels. A target that is 48 dp wide
  has approximately the same physical size across screen densities.
- **Hierarchy** is the tree of containers and elements on a screen.
- **TalkBack** is Android's screen reader for blind and low-vision users.

## Contributing

- Use [Issues](../../issues) to report bugs or propose features.
- See [Contributing](CONTRIBUTING.md) for code and review guidelines.
- Report security issues privately as described in [Security](SECURITY.md).
- The project is on GitHub. [ViewOwl repository](https://github.com/foxtrotdev/viewowl)

## License

[MIT](LICENSE). You may use, modify, and distribute the code under the terms
of the license.
