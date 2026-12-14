# r/coolgithubprojects — #2: first gallery channel

- **Channel:** r/coolgithubprojects (146,763 subscribers, checked 2026-12-14)
- **Top 75 monthly data:** 64/75 image/gallery, 11/75 link. Median body length in the top list is ~1396 characters. In the top 75 **no** title uses the bracket format `[Desc] - ...` (the sidebar "encourages" it but does not enforce it).
- **Winning titles:** first-person with a concrete number or "Name: what it does + technology" (5/8 most-commented start with "I…", 4/8 include a digit). Examples: "I rewrote the Windows taskbar… under 3 MB" (1149 up/536 comments), "I rebuilt VS Code in Rust… a quarter of the memory" (355 up/413 comments), "Manga Downloader: … from 580+ sites…" (658 up/57 comments).
- **Bodies that got responses:** problem in the first paragraph, feature list with numbers/specs, a limitations section ("Caveats" / "Limits"), repo link at the end, no marketing jargon.
- **Format:** Images / Gallery, 4 images (`01` → `04`) + body with a link to the repository. The GitHub link is in the post body; do not add a first comment.
- **Flair:** language is assigned automatically.
- **Rules:** disclose authorship ("I'm the author"), sell nothing, link to the repo. If you want to follow the sidebar wording literally, use the fallback bracket title.

## Title (recommended)

```text
I built ViewOwl: an open-source Android UI inspector that lives in a floating lens
```

Fallback title in the sidebar format (rarely seen in the top list):

```text
[Android] - ViewOwl: on-device UI inspector in a floating lens (MIT, Kotlin/Compose)
```

## Post body

```text
I built **ViewOwl** — an open-source **Android APK** (MIT, Kotlin and Jetpack Compose) that inspects other Android apps from a floating lens.

Checking a running Android screen usually means a debug build and Android Studio, or guessing spacing from a screenshot. With ViewOwl you open any app, tap the lens to freeze the screen, then tap an element to see its class, view ID, bounds, text, TalkBack description and view hierarchy.

**What it does:**
- **Measure** shows gaps and padding in dp. The screenshot shows H 189.3 dp between a header and a file name.
- **Lint** flags touch targets under 48 dp, missing labels, duplicate IDs and off-screen views.
- **Export** JSON, or a capture ZIP with `report.json` and an optional screenshot.
- **ViewOwl MCP** lets an assistant search the capture, measure elements and read lint findings. Live ADB capture works with the debug build on Android 11+.

**Good to know:**
- Runs on-device: no root, no account, no analytics, no crash reporting and no Google services.
- Inspection works offline; the only network call is the optional update check against GitHub Releases.
- Android 8.0+; screenshots require Android 11+.

**Limits:**
- FLAG_SECURE windows show black, some system screens return no view tree, and Compose/Flutter/WebView apps can expose simplified trees.
- Complements Android Studio's Layout Inspector; it is not a source-level debugger.

**Links:**
- [Repo and signed APK](https://github.com/foxtrotdev/ViewOwl)
- [Latest release](https://github.com/foxtrotdev/ViewOwl/releases/latest)
- [MCP](https://github.com/foxtrotdev/viewowl-mcp)

I'm the author. Feedback and bug reports are welcome.
```
