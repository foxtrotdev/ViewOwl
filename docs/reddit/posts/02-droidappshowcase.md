# r/droidappshowcase — #3: second gallery channel (best Android fit)

- **Channel:** r/droidappshowcase (28,191 subscribers, checked 2026-12-14)
- **Top 75 monthly data:** 49/75 image/gallery, 24/75 video. The top 15 has 7 `Promo / Giveaway` posts (171–316 comments — mostly code swaps) and 8 regular `Showcase` posts (8–99 comments, 76–174 upvotes).
- **Winning titles:** app name first + concrete benefit; the biggest `Showcase` (WidgetVerse) has two numbers in the title ("4,100+ free Android widgets in 11 styles"). Median title length in the sub is 60 characters, and top `Showcase` titles are 34–65 characters. The question title (Local Lens) got 116 upvotes but only 29 comments.
- **Bodies that got responses:** 571–2,777 characters; short ones (~600–1,300) and longer ones with a feature list (~1,800–2,800) work when they include specifics. First-person opening ("I built…", "I wanted…, so I built…"), feature list with specifics, clear "free / no ads / no account", link at the end, no wall of emoji.
- **Format:** Images / Gallery, 4 images (`01` → `04`).
- **Flair:** `Showcase`.
- **Account requirements:** account older than 24 h, at least 2 combined karma, verified email. Limit: 1 app post per week per account. Link to GitHub repo/release, no link dump and no raw APK.

## Title

```text
ViewOwl – floating Android UI inspector with dp measure and lint
```

## Post body

```text
I built **ViewOwl** — an open-source **Android APK** that inspects other Android apps from a floating lens.

**How it works:**
- Open ViewOwl and enable the accessibility service.
- Switch to the app you want to check and tap the floating lens.
- Tap an element to see its class, view ID, bounds, text, TalkBack description, state and view hierarchy.

**What it does:**
- **Measure** — gaps between elements and padding inside containers, drawn in dp.
- **Lint** — flags touch targets under 48 dp, missing labels, duplicate IDs and off-screen views.
- **Export** — JSON, or a capture ZIP with `report.json` and an optional screenshot.
- **ViewOwl MCP** — read a capture on your computer, or capture live over ADB with the debug build on Android 11+.

**Good to know:**
- Runs on-device: no root, no account, no telemetry, no Google services.
- Android 8.0+; screenshots require Android 11+.
- MIT license, built with Kotlin and Jetpack Compose.

**Limits:**
- FLAG_SECURE windows show black.
- Some system screens return no view tree.
- Compose, Flutter and WebView apps may expose simplified trees.

**Links:**
- [Download signed APK](https://github.com/foxtrotdev/ViewOwl/releases/latest)
- [Source code](https://github.com/foxtrotdev/ViewOwl)
- [MCP server](https://github.com/foxtrotdev/viewowl-mcp)

I'm the developer. Feedback on the inspector, Measure mode or exported reports is welcome.
```
