# r/opensource — optional, only after building history in the sub

- **Channel:** r/opensource (408,164 subscribers, checked 2026-12-14)
- **Top 50 monthly data:** the main feed is stories and opinions (e.g. "Got fired because of my open source project" — 3458 up/989 comments), not tool launches. Projects mainly go to `New Project Showcase (Weekly Thread)` (100+ comments). That is why this is an optional channel, not a launch channel.
- **Status:** optional, **do not publish on day one**. Rules: self-promotion <10% of activity, no drive-by posts, `Promotional` flair for your own project, and "AI-generated content is low-effort and ban worthy".
- **What to do first:** participate in discussions in the sub for a few days without linking ViewOwl; rewrite the draft below in your own words and add a concrete technical detail that is missing from the other posts.
- **Format:** link post to the repo with the `Promotional` flair; if you add a body, paste the text below.
- **Link:** `https://github.com/foxtrotdev/ViewOwl`

## Title

```text
ViewOwl – on-device Android UI inspector (MIT, Kotlin/Compose)
```

## Post body

```text
I'm the author. **ViewOwl** is an MIT-licensed **Android APK** (Kotlin, Jetpack Compose) for inspecting other apps on the same phone or tablet.

**What it does:**
- Floating lens over the screen underneath: view hierarchy, view IDs, bounds, text, TalkBack labels and layout containers.
- **Measure** mode for gaps and padding in dp.
- **Offline lint** for small touch targets, missing labels and duplicate IDs.
- **Export** JSON or ZIP captures.
- **ViewOwl MCP** for reading captures or live captures over ADB.

**Why I built it:**
To check UI details on a device without attaching a debugger, including apps whose source I don't have.

**Good to know:**
- Runs locally: no root, no account, no analytics, no crash reporting and no Google services.
- The only network request is the optional update check against GitHub Releases.
- Android 8.0+; screenshots require Android 11+.

**Links:**
- [Repo](https://github.com/foxtrotdev/ViewOwl)
- [MCP](https://github.com/foxtrotdev/viewowl-mcp)
- [Install APK](https://github.com/foxtrotdev/ViewOwl/releases/latest)

Feedback on the linter rules, accessibility limitations or the MCP side is welcome.
```
