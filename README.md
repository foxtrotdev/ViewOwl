# ViewOwl

Inspect Android interfaces directly on a phone or tablet. Tap the ViewOwl owl
handle on the left screen edge over another app, pick a button or label, and
see its bounds, text and accessibility details. To explore the same screen with
an AI assistant on your computer, share a capture ZIP with the companion
[ViewOwl MCP server](https://github.com/foxtrotdev/viewowl-mcp).

[![Android CI](https://github.com/foxtrotdev/ViewOwl/actions/workflows/android.yml/badge.svg)](https://github.com/foxtrotdev/ViewOwl/actions/workflows/android.yml)
[![License: MIT](https://img.shields.io/badge/license-MIT-FCA311)](LICENSE)
[![minSdk 26](https://img.shields.io/badge/minSdk-26-3DDC84)](https://developer.android.com/about/versions/oreo)
[![Latest release](https://img.shields.io/github/v/release/foxtrotdev/ViewOwl)](https://github.com/foxtrotdev/ViewOwl/releases)

<p align="center">
  <img src="docs/images/home.png" width="200" alt="ViewOwl home screen with owl handle setting and available update">
  <img src="docs/images/tablet.png" width="500" alt="ViewOwl overlay with element details on a landscape tablet">
</p>

Inspection runs locally on your phone or tablet, with no account, cloud service
or root access. There are no analytics, crash reporting or Google services in
the app.

## What it does

<p align="center">
  <a href="docs/images/blueprint.png"><img src="docs/images/blueprint.png" alt="ViewOwl blueprints: inspect any element, measure margins and gaps in dp, and share a capture or connect ViewOwl MCP" width="100%"></a>
</p>

Tap the ViewOwl owl on the left screen edge while another app is open. ViewOwl
freezes the screen; tap any element in the preview to open its element sheet.
The owl handle is on by default: drag it up or down and tap it to inspect.

- **Inspect** — tap an element to see its class, id, text and bounds. **More
  details** opens the report with Element, Hierarchy, Layout, Strings and Lint
  tabs: package and version, `viewId`, TalkBack description, bounds, states,
  actions, containers, margins, dp spacing and the view tree.
- **App** — opens the inspected application card with actions: **Open app
  info**, **Uninstall app**, **Open in Play Store**, **Copy issue summary**,
  **Copy device & display info**, **Copy package name**, **Copy app version**
  and **Copy screen name**.
- **Measure** — with one element selected, shows its margins to the screen edges
  in dp. With two elements, shows the gap between them plus the remaining outer
  margins to the screen edges. Nested elements show padding on all four sides; a
  visual map shows edge alignment.
- **Lint** — offline checks for touch targets under 48 dp, missing labels,
  duplicate IDs and off-screen elements. **Copy lint findings** copies the list.
- **Share and export** — the overflow menu offers **Capture again**, **Copy
  JSON**, **Share JSON**, **Share screenshot (PNG)** and **Share capture (ZIP)**
  (report, optional screenshot and hierarchy). Copy actions confirm with
  **Copied to clipboard** inside the overlay.
- **MCP** — [ViewOwl MCP](https://github.com/foxtrotdev/viewowl-mcp) reads the
  report and optional screenshot on your computer, or captures a live screen
  over ADB with the debug build on Android 11+.
- **Updates** — checks GitHub Releases and downloads and installs an APK from
  within the app. When a newer version is available, the Updates card shows an
  amber left rail and a pulsing dot next to the title. **About** shows the
  version, MIT licence and credits.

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
3. **Open the app you want to inspect** and tap the ViewOwl owl handle on the
   left screen edge. Drag it up or down to move it. Turn off **Show handle on
   screen edge** in ViewOwl to hide it.
4. **Tap an element** in the preview. A bottom sheet shows the element class and
   id; choose **More details** to open the full report. On a landscape tablet
   the preview and report sit side by side. The back arrow or system **Back**
   returns to the app.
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
- The overlay sits below the status bar and above the system navigation bar,
  which stays visible and tappable. The back arrow and the system **Back**
  button close the overlay and return to the app.

## Security and privacy

- Inspection runs on-device. Captured data stays local unless you export it.
- ViewOwl contacts `api.github.com` to check GitHub Releases and downloads an
  APK when you choose to update.
- Before installation it verifies the APK's SHA-256 checksum and confirms that
  its signature matches the installed app; invalid downloads are deleted.
- `BIND_ACCESSIBILITY_SERVICE` reads the view tree on demand when you tap the
  owl handle. `QUERY_ALL_PACKAGES` provides local metadata about the inspected
  app.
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
:core:designsystem, :service              Compose theme; AccessibilityService, owl handle, overlay
```

See [Architecture](docs/ARCHITECTURE.md) for module dependencies and report
flow, and [Releasing](docs/RELEASING.md) for the release workflow. Start with
`:core:model` for pure Kotlin behavior and tests, `:feature:inspector` for the
Compose UI, and `:service` for the owl handle, screen capture and overlay.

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
