# ViewOwl

Inspect Android interfaces directly on a phone or tablet. Press the
accessibility button or shortcut over another app, tap a button or label, and
see its bounds, text and accessibility details. To explore the same screen with
an AI assistant on your computer, share a capture ZIP with the companion
[ViewOwl MCP server](https://github.com/foxtrotdev/viewowl-mcp).

[![Android CI](https://github.com/foxtrotdev/ViewOwl/actions/workflows/android.yml/badge.svg)](https://github.com/foxtrotdev/ViewOwl/actions/workflows/android.yml)
[![License: MIT](https://img.shields.io/badge/license-MIT-FCA311)](LICENSE)
[![minSdk 26](https://img.shields.io/badge/minSdk-26-3DDC84)](https://developer.android.com/about/versions/oreo)
[![Latest release](https://img.shields.io/github/v/release/foxtrotdev/ViewOwl)](https://github.com/foxtrotdev/ViewOwl/releases)

<p align="center">
  <img src="docs/images/home.png" width="200" alt="ViewOwl setup and accessibility service state on a phone">
  <img src="docs/images/tablet.png" width="500" alt="Selected element and its properties on a landscape tablet">
</p>

Inspection runs locally on your phone or tablet, with no account, cloud service
or root access. There are no analytics, crash reporting or Google services in
the app.

## What it does

<p align="center">
  <a href="docs/images/blueprint.png"><img src="docs/images/blueprint.png" alt="ViewOwl blueprints: inspect any element, measure margins and gaps in dp, and share a capture or connect ViewOwl MCP" width="100%"></a>
</p>

Press the accessibility button or shortcut while another app is open. ViewOwl
freezes the screen; tap any element in the preview to see its details. An
optional Floating lens (off by default) lets you tap a lens over other apps
instead.

- **Inspect** — App, Element, Hierarchy, Layout and Strings: package and
  version, class and `viewId`, text, TalkBack description, bounds, states,
  actions, containers, margins, dp spacing and the view tree.
- **Measure** — with one element selected, shows its margins to the screen edges
  in dp. With two elements, shows the gap between them plus the remaining outer
  margins to the screen edges. Nested elements show padding on all four sides; a
  visual map shows edge alignment.
- **Lint** — offline checks for touch targets under 48 dp, missing labels,
  duplicate IDs and off-screen elements.
- **Export** — JSON report, optional PNG screenshot, or a capture ZIP for bug
  reports.
- **MCP** — [ViewOwl MCP](https://github.com/foxtrotdev/viewowl-mcp) reads the
  report and optional screenshot on your computer, or captures a live screen
  over ADB with the debug build on Android 11+.
- **Updates** — checks GitHub Releases and downloads and installs an APK from
  within the app. **About** shows the version, MIT licence and credits.

It works for testers, designers and app owners checking a running screen;
Android developers inspecting IDs, bounds, spacing and hierarchy; and people
learning Android. On a landscape tablet, the screenshot is on the left and the
inspector on the right.

## Install

You need a phone or tablet running Android 8.0 (API 26) or later.

1. **Install the APK** from [Releases](https://github.com/foxtrotdev/ViewOwl/releases).
   Android may ask you to allow installation from the app you used to open it.
2. **Open ViewOwl** and tap **Open accessibility settings**. Select **ViewOwl**
   and turn it on. On Android 13 and later, you may first need to select
   **Allow restricted settings** in App info.
3. **Open the app you want to inspect** and press the accessibility button or
   shortcut. Set ViewOwl as the shortcut target in Android accessibility
   settings if needed. To use the optional floating lens instead, turn on
   **Show lens over other apps** in ViewOwl.
4. **Tap an element** in the preview. Details appear below the screenshot on a
   phone and to the right on a landscape tablet. **Back to app** or the system
   **Back** button returns to the app.
5. **Check for updates** in the **Updates** card to download a new build.

> Inspection works offline. ViewOwl uses the internet for updates.

## Use a capture with MCP

Open the inspector's overflow menu and choose **Share capture (ZIP)**.
[ViewOwl MCP](https://github.com/foxtrotdev/viewowl-mcp#run) reads the report
and optional screenshot on your computer. For live inspection over ADB, use
ViewOwl DEBUG on Android 11+ and enable its accessibility service.

## Requirements and limits

- Screenshots require Android 11+. Windows protected with `FLAG_SECURE` appear
  black, and some system screens return `root=null` with no view tree.
- Compose, Flutter and WebView apps may expose simplified accessibility trees.
- Accessibility APIs expose view structure and properties; text colour, font
  size and third-party string resource names are unavailable.
- Layout infers containers and spacing from screen geometry.
- The preview keeps the system navigation bar visible. **Back to app** and the
  system **Back** button close the overlay and return to the app.

## Security and privacy

- Inspection runs on-device. Captured data stays local unless you export it.
- ViewOwl contacts `api.github.com` to check GitHub Releases and downloads an
  APK when you choose to update.
- Before installation it verifies the APK's SHA-256 checksum and confirms that
  its signature matches the installed app; invalid downloads are deleted.
- `BIND_ACCESSIBILITY_SERVICE` reads the view tree on demand when you press the
  accessibility button or tap the optional lens. `QUERY_ALL_PACKAGES` provides
  local metadata about the inspected app.
- Screenshots are optional and stored in the app cache. Export opens the
  Android share sheet, where you choose where to send the report.
- Keep signing keys, keystores and `local.properties` outside Git.

## Development

Install JDK 17, Android SDK Platform 36 and Build Tools 36.0.0. Set
`ANDROID_HOME` or configure the SDK location in an untracked
`local.properties` file.

```bash
./scripts/build-apks.sh
```

The script runs JVM tests, Detekt and Android Lint, builds both APKs under
`app/build/outputs/apk/` and prints SHA-256 checksums. `viewowl-debug` is for
development installs and live MCP inspection; `viewowl-release-unsigned`
builds the release variant from a completed
[Android CI run](https://github.com/foxtrotdev/ViewOwl/actions/workflows/android.yml).
For an installable signed release, use
[Releases](https://github.com/foxtrotdev/ViewOwl/releases).

| Variant | `applicationId` | App name | Use |
| --- | --- | --- | --- |
| `debug` | `eu.mokrzycki.viewowl.debug` | ViewOwl DEBUG | Development alongside the production app |
| `release` | `eu.mokrzycki.viewowl` | ViewOwl | Releases |

The project uses Kotlin 2.4, Jetpack Compose with Material 3, Hilt and KSP,
MVVM with StateFlow, a Gradle version catalog, Android Lint and Detekt.

```text
:app, :feature:home, :feature:inspector   Hilt app, Home, and inspector screens
:core:model, :core:data, :core:inspection  Models, lint, layout, repositories, JSON/ZIP export
:core:designsystem, :service              Compose theme; AccessibilityService, accessibility button, optional lens, overlay
```

See [Architecture](docs/ARCHITECTURE.md) for module dependencies and report
flow, and [Releasing](docs/RELEASING.md) for the release workflow. Start with
`:core:model` for pure Kotlin behavior and tests, `:feature:inspector` for the
Compose UI, and `:service` for the accessibility button, optional lens, screen capture and overlay.

<details>
<summary><strong>Debug run commands and test status broadcast</strong></summary>

Open the inspector and report in the debug build:

```bash
adb shell am broadcast -a eu.mokrzycki.viewowl.DEBUG_PICK \
  -n eu.mokrzycki.viewowl.debug/eu.mokrzycki.viewowl.debug.DebugReceiver
adb shell am broadcast -a eu.mokrzycki.viewowl.DEBUG_OPEN_REPORT \
  -n eu.mokrzycki.viewowl.debug/eu.mokrzycki.viewowl.debug.DebugReceiver
```

When an automated run ends, tell the owner the phone is free. The debug build
shows a toast; the same message is throttled to one per 10 s:

```bash
adb shell "am broadcast -n eu.mokrzycki.viewowl.debug/eu.mokrzycki.viewowl.debug.TestStatusReceiver \
  -a eu.mokrzycki.viewowl.DEBUG_STATUS --es message 'Tests finished — the phone is free to use'"
```

Send it while ViewOwl is in the foreground; One UI drops broadcasts aimed at a
manifest receiver in a background app.

</details>

## Contributing

- Use [Issues](https://github.com/foxtrotdev/ViewOwl/issues) to report bugs or
  propose features.
- See [Contributing](CONTRIBUTING.md) for code and review guidelines.
- Report security issues privately as described in [Security](SECURITY.md).

## License

[MIT](LICENSE). You may use, modify, and distribute the code under its terms.
