# r/Android — conditional, only if the account meets the requirements

- **Channel:** r/Android (3,210,175 subscribers, checked 2026-12-14)
- **Status:** optional reach play. Rule 4 allows a developer self-post about their own app, but requires:
  1. a detailed description of the app in the self-post,
  2. an account older than 3 months **and** a reasonable posting history in r/Android,
  3. the author present in the thread replying to users.
- **Risk:** without history in r/Android the post will be treated as self-promo spam. Check your profile before posting.
- **Format:** self post (text) with links; if you add an image gallery, the body must explain what the images show (rule 3 — the text below does that).
- **Flair:** pick a general/discussion flair available in the sub (e.g. Discussion) if required.

## Title

```text
ViewOwl – an open-source Android UI inspector with a floating lens
```

## Post body

```text
I'm the developer of **ViewOwl** — an open-source (MIT) **Android APK** that inspects other Android apps from a floating lens.

**What it does:**
- Tap the lens to freeze the screen, then tap an element to see its class, view ID, bounds, text, TalkBack description, state and view hierarchy.
- **Measure** shows gaps and padding in dp.
- **Lint** flags touch targets under 48 dp, missing labels, duplicate IDs and off-screen elements.
- **Export** JSON or a ZIP capture for a bug report.
- **ViewOwl MCP** reads exported captures, or grabs a live capture from a debug build over ADB.

**Good to know:**
- No root and no account.
- No analytics, crash reporting or Google services; inspection works offline, and the internet is only used to check GitHub Releases for updates.
- Android 8.0+; screenshots require Android 11+.

**Limits:**
- FLAG_SECURE screens appear black, some system screens don't expose a view tree, and Compose/Flutter/WebView apps may expose simplified trees.
- Complements Android Studio's Layout Inspector rather than replacing source-level debugging.

**Links:**
- [Install APK](https://github.com/foxtrotdev/ViewOwl/releases/latest)
- [Source](https://github.com/foxtrotdev/ViewOwl)
- [MCP](https://github.com/foxtrotdev/viewowl-mcp)

The gallery shows the inspector, Measure mode and the export/MCP flow. I'll stay in the thread to answer questions, and I'd like to hear what you would check with it or what's missing.
```
