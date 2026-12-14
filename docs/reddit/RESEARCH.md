# Reddit — how others title and describe their projects

Study performed 2026-12-14 on public Reddit data (logged-in session, `old.reddit.com/r/<sub>/top.json`).
Full raw data: [`research/top-posts-2026-12-14.csv`](research/top-posts-2026-12-14.csv) (400 posts).

## Method and scope

| Source | Posts | Period covered |
| --- | ---: | --- |
| r/SideProject — top month | 75 | 2026-11-15 to 2026-12-13 |
| r/SideProject — top week | 75 | 2026-12-08 to 2026-12-14 |
| r/droidappshowcase — top month | 75 | 2026-11-15 to 2026-12-13 |
| r/coolgithubprojects — top month | 75 | 2026-11-15 to 2026-12-13 |
| r/opensource — top month | 50 | 2026-11-15 to 2026-12-14 |
| r/androiddev — top month | 50 | 2026-11-15 to 2026-12-14 |

This is a list of top posts, not a random sample. It shows what actually broke through in each subreddit, but does not prove causality. We count "response" as comments and upvotes. `selftext_chars` is the body length (for galleries/videos it is the text under the post).

## Key finding: format changes the channel

| Subreddit (top month) | Video | Image/gallery | Self/link | Median upvotes / comments for image |
| --- | ---: | ---: | ---: | --- |
| r/SideProject | **63/75** | **0/75** | 8 self + 4 link | none in top list |
| r/droidappshowcase | 24/75 | **49/75** | 1 self + 1 link | 36 / 37 |
| r/coolgithubprojects | 0/75 | **64/75** | 11 link | 114 / 15 |
| r/opensource | 0/50 | 0/50 | 25 self + 25 link | none in top list |

Conclusions:

- **r/SideProject's top list is almost entirely video.** In the top 75 for the month, 63 posts are video, this week 50/75; **no** image/gallery post made the top 75. Our 4-image gallery has lower potential there than short video.
- **r/coolgithubprojects is currently dominated by image/gallery + body.** 64/75 posts are a gallery/image with body text; only 11 are classic link posts. It is the best channel for the prepared gallery.
- **r/droidappshowcase likes galleries, but watch out for giveaways.** 49/75 are image/gallery. The top 15 has 7 `Promo / Giveaway` posts with 171–316 comments (mostly code swaps). Among the 8 regular `Showcase` posts in the top 15 there are 8–99 comments and 76–174 upvotes — a realistic benchmark for ViewOwl.
- **r/opensource is not a launch channel.** The top 50 has no tool launch at all; it is stories and opinions (e.g. "Got fired because of my open source project" — 3458 up/989 comments). Projects are posted in `New Project Showcase (Weekly Thread)` (109, 108, 93, 87 comments in the sample).

## Title patterns

### r/SideProject

- **8/8 most-commented posts** start with "I…" or "My…", and 4/8 include a number in the title. Median title length in the top 75 is 80 characters.
- A short first-person problem or surprising result — no `[App]` brackets, no "Introducing", no feature list.
- Examples:
  - "I got tired of keyframing phone mockups, so now my hand does the animation" — 2249 up / 185 comments.
  - "I made a site for finding new music that maps out Spotify's genres as a star map (all 6,291 of them)" — 1459 / 177.
  - "I built an app that compares Waymo, Uber, Lyft, and taxi prices for the same trip: Waymo was $26, UberX $46.74" — 1101 / 176.
  - "I got bored of calculator apps looking the same" — 893 / 159.
  - "I spent way too long making prayer beads on a phone feel real" — 862 / 155.
  - "I built a tiny 3D graphics engine for my ios app" — 1309 / 170.

### r/droidappshowcase

- App name at the start + a clear benefit; the biggest `Showcase` (WidgetVerse) has two numbers in the title. Median title length in the sub is 60 characters; top `Showcase` titles are 34–65 characters. Giveaways with numbers/codes in their titles have the most comments in the top 75 (5/8 most-commented posts include a number), but that is a different response mechanism than a regular showcase.
- Examples: "I built WidgetVerse: 4,100+ free Android widgets in 11 styles" (174/99), "Looper Music: a clean, modern YouTube Music client" (121/28), "Prune – A Samsung Debloater & Optimizer" (90/10), "Droid - an AI that uses your Android apps for you" (84/27).
- The question title "What if your launcher was more than a grid of apps? 👀" (Local Lens) got 116 upvotes but only 29 comments — a weaker response than plain descriptive titles.

### r/coolgithubprojects

- **0/75 titles** in the monthly top list use the sidebar-recommended `[Desc] - [Suggested title]` format. The sidebar "encourages" it but does not enforce it.
- **5/8 most-commented posts** start with "I…"/"I've…", and 4/8 include a number. Median title length in the top 75 is 96 characters.
- Two recurring patterns:
  - first-person with a number/result: "I rewrote the Windows taskbar, Explorer and Task Manager in Rust. The whole thing is under 3 MB." (1149/536), "I rebuilt VS Code in Rust: same editor, same extensions, a quarter of the memory" (355/413), "I got tired of paid or fake 'PC optimizers', so I built a free forever open-source one" (372/202);
  - `Name: what it does + technology`: "Manga Downloader: download manga and comics from 580+ sites into CBZ, CBR or EPUB (Go CLI + desktop app)" (658/57), "Mimvox: clone your own voice on your computer, then type in 60+ languages… (free, no cloud)" (390/19).

## What bodies with strong response do

1. **Problem in the first sentence, not a feature list.**
   Motion Mirror (2249/185) opens: "I'm a product designer and I kept losing time animating phone mockups by hand, so I built Motion Mirror." Paxi (1101/176): "In my city there are now 7 different ride apps… So I built an 8th app that compares them all in one place." WinRust (1149/536): "WinRust is a set of small native Windows programs written in Rust (no .NET, no Electron) that replace parts of the stock shell".

2. **Concrete numbers and details instead of adjectives.**
   In titles and bodies: "6,291 genres", "$26 vs $46.74", "H 189.3 dp", "4,100+ widgets in 11 styles", "580+ sites", "under 3 MB", "218 MiB vs 975 MiB", "0.5–3 KB", "48 dp". Concrete details build credibility and give commenters something to latch onto.

3. **The feature list is concise and reads like a spec.**
   WidgetVerse (174/99): "What it is:" with 4 bullets, then "What I care about:" (free, no ads, no account, local) and one sentence about the stack (Kotlin, Compose, custom drawing engine). Looper Music (121/28): "What it does:" with 7 bullets, each with a bold lead-in. NerdKit (100/171): a very long list, but with numbers and an explicit story about annoying ads.

4. **Explicit limitations instead of hiding them.**
   The HTTP 402 post (1023/167) has a limitations section. WinRust has "Caveats:" (unsigned exe, Russian installer, test in a VM, early version). Paxi says plainly: "free, iPhone-only, US-only". Pc Aquarium (1116/122) gives real RAM/CPU usage and "only tested wallpaper mode on Windows 11". This lowers the number of harsh comments and invites substantive discussion.

5. **Length depends on what the body adds.**
   - r/SideProject, top 8 by comments: 575–2546 characters (median ~1348). A short body (575 characters) works when the video does the job; a longer one (~1600–2150) works when it brings numbers and technical detail.
   - r/coolgithubprojects, top 8 by comments: 940–1436 characters (median ~1146); across the whole top 75 image/gallery the median is ~1396.
   - r/droidappshowcase, `Showcase` in the top 15: 571–2777 characters. Shorter bodies ~600–1300 (Droid, Looper, Pingogram) and longer ones with a feature list ~1800–2800 (WidgetVerse, Talo, Local Lens) work as long as they have specifics.

6. **First-person, human opening and one concrete feedback request.**
   Most winners end with a question about something specific ("what's missing or confusing", "what would make you open this instead of your usual ride app", 3 questions from WidgetVerse). **Note:** our materials deliberately contain no questions in the body (user decision), so we end with a declarative invitation to give feedback.

7. **After publishing, the author returns with an edit.**
   WidgetVerse added `Edit: 1.9.0 is live!` and listed features that came from comments ("a lot of this came from your comments"). Canvas Browser and Sky of Sound added thanks and a roadmap. It signals that the author is present in the thread.

8. **Technical proof instead of a marketing slogan.**
   VSRustium (355/413) provides "Why" sections, a table of numbers, "How I check that it matches VS Code" and "Status". Repio (1309/170) gives sizes 0.5–3 KB, CPU/GPU usage and a clear note that it is not a full engine. Our equivalent: a real Measure screenshot with `H 189.3 dp`, the 6-tab list, 48 dp lint, MCP with tool names.

## Bodies worth imitating

| Post | Result | Format | Body |
| --- | --- | --- | --- |
| [Motion Mirror](https://www.reddit.com/r/SideProject/comments/1y3ima6/i_got_tired_of_keyframing_phone_mockups_so_now_my/) | 2249 up / 185 comments | video | 789 characters: author role + problem + how it works + pricing + link; zero corporate tone |
| [Paxi](https://www.reddit.com/r/SideProject/comments/1y4mkhq/i_built_an_app_that_compares_waymo_uber_lyft_and/) | 1101 / 176 | video | 1597 characters: problem, real trip numbers, "harder than expected", market limit |
| [HTTP 402 crawlers](https://www.reddit.com/r/SideProject/comments/1xwlwy2/i_made_ai_crawlers_pay_per_page_with_http_402/) | 1023 / 167 | self | 1485 characters: problem → mechanism → 4 steps → link → limitations section |
| [WidgetVerse](https://www.reddit.com/r/droidappshowcase/comments/1y7njz4/i_built_widgetverse_4100_free_android_widgets_in/) | 174 / 99 | gallery | 1796 characters: "What it is" / "What I care about" / stack / link / feedback / update edit |
| [Looper Music](https://www.reddit.com/r/droidappshowcase/comments/1y0b9tm/looper_music_a_clean_modern_youtube_music_client/) | 121 / 28 | gallery | 1004 characters: "I wanted something… so I built one", 7 "What it does" bullets, GitHub link |
| [WinRust](https://www.reddit.com/r/coolgithubprojects/comments/1xylzjx/i_rewrote_the_windows_taskbar_explorer_and_task/) | 1149 / 536 | gallery | 1407 characters: component list, test numbers, "Caveats", repo link |
| [VSRustium](https://www.reddit.com/r/coolgithubprojects/comments/1ya3vv8/i_rebuilt_vs_code_in_rust_same_editor_same/) | 355 / 413 | gallery | 1386 characters: Why / numbers table / verification method / status / license |
| [StellarHub](https://www.reddit.com/r/coolgithubprojects/comments/1y0ba7u/i_got_tired_of_paid_or_fake_pc_optimizers_so_i/) | 372 / 202 | gallery | 959 characters: annoyance story → what it does → "100% free and open source… no Pro version, ever" |

## What this changes for ViewOwl materials

1. **Channel order:**
   With the video ready (see `VIDEO.md`), #1 is r/SideProject (63/75 video in the top list, 939,498 subscribers). For the gallery alone: #1 r/coolgithubprojects (64/75 image/gallery, 146,763) → #2 r/droidappshowcase (49/75 image/gallery, 28,191, Android fit) → r/SideProject only after those.
2. **r/coolgithubprojects:** changed from a link post to a **4-image gallery + body + repo link** (because that is what 64/75 top posts look like). First-person title with the project name instead of the bracket format, which did not appear once in the top 75. The file keeps the bracket variant as a safe fallback.
3. **r/SideProject:** title changed from "ViewOwl - I built a floating lens that inspects Android screens" to first-person "I built ViewOwl, a floating lens that shows what Android is really rendering"; body rewritten problem-first, with numbers (`H 189.3 dp`, `48 dp`), a limitations section and a declarative ending without questions.
4. **r/droidappshowcase:** title shortened to 64 characters and styled like top `Showcase` posts (name + concrete benefits); body got a "What it does:" section and a mention of Kotlin/Jetpack Compose, following WidgetVerse and Looper.
5. **Unchanged:** r/Android (conditional), r/opensource (later only; added a note about the weekly showcase), r/androiddev and r/androidapps remain rejected (rules).
6. **Deliberate deviations from the winners:** no questions in the bodies (user request) and no invented personal story (the author's biography must be true). We also do not add giveaways — ViewOwl has none.

## Study limitations

- This is a single-day snapshot; Reddit rankings change and moderation removes some posts.
- The top 75 does not show how average galleries perform on r/SideProject — we only know that none made the top list during the study period.
- In r/droidappshowcase, giveaway comments are inflated by people asking for codes; they are not comparable to comments under a regular `Showcase`.
- In r/coolgithubprojects the sidebar still "encourages" the `[Desc] - [Suggested title]` format and GitHub links; the top list shows what actually happens, not a guarantee that a moderator will not ask for a change.
