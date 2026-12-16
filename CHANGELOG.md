# Changelog

## 1.8.0

Features

• The ViewOwl owl handle on the left screen edge replaces the floating lens and the system accessibility button. Drag it up and down and tap it to inspect.
• Redesigned overlay with a minimal top bar, Inspect, Measure and App mode bar, an element sheet with More details, and report tabs with a preview.
• App mode actions: open app info, uninstall, open in Play Store, copy issue summary, copy device and display info, copy package name, copy app version and copy screen name.
• Copy element summary, copy lint findings and an in-overlay Copied to clipboard confirmation.
• Share screenshot (PNG), Copy JSON, Share JSON and Share capture (ZIP) from the overflow menu. The full report also shares PNG screenshots.
• Environment details include font scale, dark mode and RTL in the JSON and copy actions.
• An available update highlights the Updates card with an amber left rail and a pulsing dot.

Fixes

• Tapping list row padding selects the row block instead of a distant text label.
• System overlays such as the clipboard preview no longer close the inspector overlay.
• The overlay sits below the status bar and above the navigation bar without a black band.
• Long element ids and labels wrap in the element sheet instead of being cut off.

## 1.7.0

Features

• Measure shows screen margins for one selected element; two selected elements show their gap plus the remaining outer margins.
• Open the inspector from the Android accessibility button or shortcut. The optional floating lens is off by default and can be enabled on the home screen.

Fixes

• The overlay keeps the system navigation bar visible and tappable, hides the captured navigation bar from the preview, and closes when you press Back.
• The preview waits for the screenshot instead of flashing black when opened from the accessibility button.

## 1.6.0

Changes

• Android Gradle Plugin 9.5.3, Gradle 9.9.3, Kotlin 2.4.21 and Hilt 2.61.
• Built-in Kotlin support: the separate Kotlin Android plugin is no longer applied.
• compileSdk 36, with Build Tools 36.0.0 in CI.
• Instrumentation tests run in CI on an emulator.

## 1.5.2

Changes

• Kotlin 2.3.21 and Hilt 2.58.
• Build scripts use the compilerOptions DSL for the Java target.

## 1.5.1

Fixes

• Measure draws the gap between elements that share only part of an axis, for example a short date above a wider line of text.
• Elements apart on both axes show the horizontal and vertical distance, never a diagonal, and aligned edges no longer draw a zero value at the preview edge.
• Measure labels start with W or H so the axis is obvious; arrows, labels and selection outlines are slimmer.

## 1.5.0

Changes

• Measure draws lines between the selected element and the other one, only in the free space between their edges, with arrows on both ends and the distance in dp. Nested elements show the padding on all four sides; the text bar above the preview is gone.
• dp values use a dot as the decimal separator regardless of the phone language.

## 1.4.0

Features

• Measure shows edge offsets (left, right, top, bottom) between the two selected elements, so alignment is visible at a glance.
• Element page adds Prev and Next to move between sibling views next to Parent and First child.
• A third tap in Measure compares against the first element instead of being ignored.

Fixes

• The Measure bar explains what the edge values mean.

## 1.3.0

Features

• Check for updates and install a new version directly from GitHub Releases.
• Open the GitHub repository from the home screen.
• Verify the downloaded APK checksum and signature before requesting installation.

Fixes

• The home screen explains that ViewOwl uses the internet for updates.

## 1.2.0

Features

• Measure horizontal and vertical gaps between elements in dp.
• Tap a selected element again to deselect it and pick a different one.

Fixes

• Tapping empty space in a row can select a label at the same height.
• Borders make navigation and copy actions easier to see on the Element tab.

## 1.1.0

Features

• ViewOwl DEBUG can provide the current screenshot and element tree over ADB on demand.

Fixes

• Capture waits for the new screen to draw after switching windows.

## 1.0.0

Features

• Full-screen preview on phones and a side-by-side inspector on landscape tablets.
• Zoom, pan, and select elements on the screenshot.
• Export the JSON report and PNG screenshot in one ZIP archive.
• Black and navy palette with amber accents.

Fixes

• Hide the floating lens in place and restore it from ViewOwl.
• Separate touch targets for expanding a branch and selecting a row.
• Install ViewOwl DEBUG alongside the production app.
