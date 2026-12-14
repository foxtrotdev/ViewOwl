# ViewOwl — Reddit materials

Date: 2026-12-14. **Publication status:** r/SideProject (video) published from `u/RareReturn` — https://www.reddit.com/r/SideProject/comments/1ykrwd2/i_built_viewowl_a_floating_lens_that_shows_what/ (title and body from `posts/01-sideproject.md`). The remaining channels are ready to publish.
Post language: English (subreddit requirement). Guidance and rationale: English (tracked text files must be English per `scripts/guards.py`).

Basis: study of 400 posts from 2026-12-14 → [`RESEARCH.md`](RESEARCH.md), raw data → [`research/top-posts-2026-12-14.csv`](research/top-posts-2026-12-14.csv). Video script and edit → [`VIDEO.md`](VIDEO.md).

## Channel recommendation (after research, with the video ready)

We now have a **29.07 s product film** (`docs/reddit/video/viewowl-reddit-demo.mp4`, 1920×1080, with BGM and SFX; no-BGM version: `viewowl-reddit-demo-nobgm.mp4`), so the channels line up as follows:

1. **#1 r/SideProject (video)** — 939,498 subscribers. Highest reach; in the monthly top 75, **63/75 posts are video and 0/75 are image/gallery**. The video is ready, so this is the first channel.
2. **#2 r/coolgithubprojects (gallery)** — 146,763 subscribers. In the monthly top 75, **64/75 posts are image/gallery with a body**, and only 11 are link posts; the median for image/gallery in this group is 114 upvotes. First channel for the gallery, developers and open source.
3. **#3 r/droidappshowcase (gallery)** — 28,191 subscribers. **49/75 are image/gallery**; a dedicated showcase subreddit for Android apps that explicitly allows promotion with the `Showcase` flair, a body and a link. Best Android fit, smaller reach.

**Publication order:** r/SideProject with video (day 0) → r/coolgithubprojects with gallery (day +2/+3) → r/droidappshowcase with gallery (day +4/+5). Each channel gets its own title and body; do not paste the same copy into several subreddits on the same day. Links are in the post bodies — a first comment is not needed.

**Optional later:** r/opensource — the main feed is stories and opinions, not tool launches; projects go to `New Project Showcase (Weekly Thread)`. The draft in `posts/04-opensource.md` needs rewriting in your own words and prior participation in the sub.

**Conditional:** r/Android — if the account is at least 3 months old and has a reasonable history in r/Android. The rules allow a detailed developer self-post as long as the author stays active in the thread.

**Do not use for promotion:**
- **r/androiddev** — rule 2 bans app promotion and tester recruitment in posts.
- **r/androidapps** — rule 3 bans self-promotion, new ideas and app feedback; it points to r/droidappshowcase.

## Channel data (checked 2026-12-14)

| Channel | Subscribers | Top format | Self-promo | Key requirement | Role |
| --- | ---: | --- | --- | --- | --- |
| r/SideProject | 939,498 | 63/75 video, 0 image/gallery | yes | first-person title; sidebar asks for `[Project name] - [Short description]` | **#1 video** |
| r/coolgithubprojects | 146,763 | 64/75 image/gallery | yes, not selling | GitHub link in body, disclose authorship; sidebar "encourages" `[Desc] - ...` | **#2 gallery** |
| r/droidappshowcase | 28,191 | 49/75 image/gallery | yes, within rules | `Showcase` flair, body + link, 1 post/week, account 24 h + 2 karma + email | **#3 gallery** |
| r/opensource | 408,164 | stories/opinions + weekly thread | limited | `Promotional` flair, <10% activity, no AI slop; projects go to weekly showcase | optional later |
| r/Android | 3,210,175 | news/discussion | yes for developers | detailed self-post, account 3+ months and sub history, author in thread | conditional |
| r/androiddev | 299,584 | video/self/link | **no** | bans app promotion in posts | rejected |
| r/androidapps | 588,953 | — | **no** | self-promo only in r/droidappshowcase | rejected |

## What the research showed

- **r/SideProject titles:** 8/8 most-commented posts start with "I…" or "My…", 4/8 include a number, median length 80 characters. Examples: "I got tired of keyframing phone mockups, so now my hand does the animation" (2249 up/185 comments), "I built an app that compares Waymo, Uber, Lyft, and taxi prices… Waymo was $26, UberX $46.74" (1101/176). No brackets and no feature lists.
- **r/coolgithubprojects titles:** 0/75 use `[Desc] - ...`; 5/8 most-commented posts are first-person, 4/8 include a number. Examples: "I rewrote the Windows taskbar… under 3 MB" (1149/536), "Manga Downloader: … 580+ sites… (Go CLI + desktop app)" (658/57).
- **r/droidappshowcase titles:** name + concrete benefit, median 60 characters, top `Showcase` posts 34–65 characters; the largest `Showcase` (WidgetVerse) has two numbers in the title. A question title (Local Lens) got 116 upvotes but only 29 comments.
- **Bodies that got responses:** problem in the first sentence, concrete numbers (`H 189.3 dp`, `48 dp`, `4,100+`, `580+`, `under 3 MB`), a concise feature list, a short limitations section (`Limits:`), link at the end. Length: r/SideProject top 8 by comments 575–2546 characters (median ~1348); r/coolgithubprojects top 8 940–1436 (median ~1146); r/droidappshowcase `Showcase` 571–2777.
- **Giveaways in r/droidappshowcase** have 171–316 comments, but that is code swapping; regular `Showcase` posts in the top 15 have 8–99 comments and 76–174 upvotes. Do not compare these numbers.
- **Authors come back with an edit** after feedback (WidgetVerse added an update with features from comments; Sky of Sound and Canvas Browser added thanks). Plan an edit 24–48 h after posting.
- **Our deviation:** the bodies contain no questions (user decision), so instead of asking for feedback there is a declarative invitation to comment. We also do not invent a personal story for the author.

## Graphics

Four 1600×1200 (4:3) PNG images, 173–208 KB each. The first image must tell the story on its own because it is the thumbnail.

| Order | File | What it shows |
| --- | --- | --- |
| 1 | `01-overview.png` | Headline, 4 benefits, real Measure screenshot (H 189.3 dp), repo link |
| 2 | `02-inspect.png` | Tablet: preview + Inspector (Element, ID, bounds, hierarchy) |
| 3 | `03-measure.png` | Measure in dp: gaps, padding, align; phone with a real measurement |
| 4 | `04-export-mcp.png` | Share capture (ZIP) → ViewOwl MCP and the tool list |

All screenshots come from the repository (including `docs/images/phone.png`, `captures/frame-tablet-2026-12-11/tablet-selected.png`, `captures/save-2026-12-10/export-menu.png`). Generator: `tools/render-reddit-assets.py`. Checksums: `docs/reddit/SHA256SUMS`.

```sh
shasum -a 256 -c docs/reddit/SHA256SUMS
```

### Video

- [`video/viewowl-reddit-demo.mp4`](video/viewowl-reddit-demo.mp4) — video-shotcraft product film: 1920×1080, 30 fps, 872 frames (29.07 s), H.264 + AAC 48 kHz, BGM + SFX, ~14 MB.
- [`video/viewowl-reddit-demo-nobgm.mp4`](video/viewowl-reddit-demo-nobgm.mp4) — same timeline without BGM (SFX kept, video stream identical), ~14 MB.
- [`video/poster.png`](video/poster.png) — preview frame (hero, frame 120).
- Script, timecodes, sound and re-render instructions: [`VIDEO.md`](VIDEO.md).

## Copy-paste files

| Channel | File | Role |
| --- | --- | --- |
| r/SideProject | [`posts/01-sideproject.md`](posts/01-sideproject.md) | **#1 video** (upload `video/viewowl-reddit-demo.mp4` as Video) |
| r/coolgithubprojects | [`posts/03-coolgithubprojects.md`](posts/03-coolgithubprojects.md) | **#2 gallery** (gallery + body + repo link) |
| r/droidappshowcase | [`posts/02-droidappshowcase.md`](posts/02-droidappshowcase.md) | **#3 gallery** (Showcase flair) |
| r/opensource | [`posts/04-opensource.md`](posts/04-opensource.md) | optional later (weekly showcase) |
| r/Android | [`posts/05-android.md`](posts/05-android.md) | conditional (account requirements) |

Each file contains the title, body and publishing instructions. Links are in the post bodies; a first comment is not needed.

## Post formatting

All bodies use the same readable Markdown layout (sample: `posts/01-sideproject.md`):

- first paragraph: **ViewOwl** + clearly "Android APK" and what it is for — inspecting other apps on a phone/tablet,
- bold sections: `**What it does:**`, `**Good to know:**`, `**Limits:**`, `**Links:**`,
- short bullets with bold lead-ins instead of walls of text,
- links in a bullet list at the end (for example `- [Install APK](...)`),
- no question marks in the body and no first comment; the limitations section is `Limits:`.

## Step-by-step publication plan

1. **Day 0, r/SideProject (video) — DONE.** Published: https://www.reddit.com/r/SideProject/comments/1ykrwd2/i_built_viewowl_a_floating_lens_that_shows_what/ (`viewowl-reddit-demo.mp4`, title and body from `01-sideproject.md`). Reply to comments for the first 2–3 h.
2. **Day +2/+3, r/coolgithubprojects (gallery).** Choose a gallery post (4 images 01→04), paste the title and body from `03-coolgithubprojects.md`. The repo link and authorship disclosure are in the body. Language flair is automatic.
3. **Day +4/+5, r/droidappshowcase (gallery).** Check account requirements (24 h, 2 karma, verified email). `Showcase` flair, the same 4 images, title and body from `02-droidappshowcase.md`.
4. **Later:** track which channel brought the most useful comments and repo traffic. r/opensource (weekly showcase) and r/Android only after meeting the conditions in their files. After 24–48 h add an edit with what changed after the comments.

Timing: there is no hard data for this project. For subreddits with mostly US users, the typical window is a weekday morning US Eastern time (14:00–17:00 CET), but that is a hint, not a guarantee.

## Pre-publication checklist

- [ ] Check the current rules and available flairs in the subreddit on publication day.
- [ ] Publish from an account with normal history; do not use a fresh account or alt.
- [ ] r/SideProject: upload `video/viewowl-reddit-demo.mp4` as a Video post and check that the first frame is readable.
- [ ] r/coolgithubprojects and r/droidappshowcase: upload the 4 images in order 01→04.
- [ ] Paste the title from the post file; add the required flair (r/droidappshowcase: `Showcase`).
- [ ] Make sure the body discloses "I'm the developer / I'm the author". Do not add a first comment.
- [ ] After 10 minutes check the post logged out — verify automoderation has not removed it.
- [ ] Reply in the thread for the first 2–3 h; no upvote requests and no linking other subreddits in comments.
- [ ] After 24–48 h add an edit with concrete changes if feedback taught you something.
- [ ] After 24 h and 72 h record upvotes, comments, repo traffic and APK downloads.

## Expected questions (FAQ)

**How is this different from Android Studio Layout Inspector?**
Layout Inspector is for debugging the app you are working on, usually from Android Studio. ViewOwl runs on the phone/tablet and shows what the current screen's accessibility tree exposes — including apps whose source you do not have at hand. It also measures in dp, runs lint and exports a capture you can attach to a bug or pass to MCP.

**Do I need root or ADB?**
No. In-app inspection works through the accessibility service on a regular device. ADB is only needed for live mode in ViewOwl MCP (with a DEBUG build on Android 11+); exported ZIP captures work without ADB.

**What about privacy?**
Inspection runs locally. The app has no account, analytics, crash reporting or Google services. The only network request is checking GitHub Releases for updates. A capture goes only where you share it.

**Why does it need the accessibility permission?**
It is the Android API that exposes the view tree and accessibility properties. ViewOwl reads them on demand after you tap the lens. On Android 13+ you may need "Allow restricted settings" in app settings.

**Does it work with Compose, Flutter and WebView?**
Partially: those apps may expose a simplified accessibility tree. That is an Android API limitation described in the README.

**Why are some screens black or without a tree?**
`FLAG_SECURE` windows are black, and some system screens return no tree (`root=null`). These are known limitations from the README.

**Is it on Google Play?**
There is no listing there right now; the signed APK is on GitHub Releases and the source is MIT.

**How do I connect MCP?**
Instructions and repository: https://github.com/foxtrotdev/viewowl-mcp (export via "More → Share capture (ZIP)" or live capture from a DEBUG build over ADB).

## Material verification

```sh
python3 tools/render-reddit-assets.py
shasum -a 256 -c docs/reddit/SHA256SUMS
file docs/reddit/0*.png
grep -n '?' docs/reddit/posts/*.md
ffprobe -v error -select_streams v:0 \
  -show_entries stream=codec_name,width,height,r_frame_rate,nb_frames,duration \
  -show_entries format=duration,size -of default=noprint_wrappers=1 \
  docs/reddit/video/viewowl-reddit-demo.mp4
```

All images: 1600×1200, RGB PNG. Film: 1920×1080, 30 fps, 872 frames, 29.07 s, H.264 + AAC 48 kHz; BGM and no-BGM versions share an identical video stream. Post bodies contain no question marks. Copy checked against subreddit rules and product features in `README.md`, `CHANGELOG.md`, `docs/MCP.md`; research findings: `RESEARCH.md`; video script and verification: `VIDEO.md`.
