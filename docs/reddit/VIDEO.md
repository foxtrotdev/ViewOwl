# ViewOwl Reddit video — product film (video-shotcraft)

Mode: **autonomous free creation** video-shotcraft (selected by the user after the product audit).
Source project: [`captures/reddit-video/viewowl-film/`](../../captures/reddit-video/viewowl-film/) (ignored local directory) — full design spec: `DESIGN_SPEC.md`, independent reviews: `out/qa/independent-review.md`, `out/qa/independent-review-final.md` and `out/qa/independent-review-final2.md`, verification log: `out/qa/final-verification.log`.

## Files

| File | What it is |
| --- | --- |
| [`viewowl-reddit-demo.mp4`](viewowl-reddit-demo.mp4) | Main version: BGM + SFX, 1920×1080, 30 fps, 872 frames (29.07 s), H.264 + AAC 48 kHz stereo |
| [`viewowl-reddit-demo-nobgm.mp4`](viewowl-reddit-demo-nobgm.mp4) | Same timeline without BGM (SFX kept); the video stream is bit-for-bit identical to the main version |
| [`poster.png`](poster.png) | Preview frame (hero with highlighted "really", frame 120) |

## Storyboard (1920×1080, 30 fps, 29.07 s)

| # | Time | Frames | Shot (video-shotcraft) | What happens | On-screen copy |
| --- | --- | --- | --- | --- | --- |
| 1 | 0.00–5.87 s | 0–175 | **Hero open** (`spotlight-hero-card`) | A real inspector capture in a phone frame floats on a navy stage. A spotlight scans the set, locks onto the phone, the camera pushes in, the phone rises and bobs, and an amber beam runs around the frame twice. The title is set from frame 0, an amber marker grows on "really", and the real floating-lens crop appears underneath. | `ANDROID UI INSPECTOR` / `A FLOATING LENS FOR ANDROID` / `See what Android is really rendering.` / `Inspect views, bounds, TalkBack and dp spacing — straight from the screen in front of you.` / `The floating lens` / `Tap over any app, then pick an element.` |
| 2 | 5.87–11.67 s | 176–349 | **Inspect** (`scanline-annotate-focus`) | Real tablet inspector capture. A blue line scans down the screen; as it passes each area, corner brackets snap in with a spring and labels type out in order: `TABS · 6 inspector views`, `ELEMENT · TextView`, `TARGET · Display & touch`, `VIEW ID · android:id/title`. Status changes from `INSPECTING` to `INSPECTED`, counter `SIGNALS 04 / 04`. | `View ID, class, text and 6 inspector views — in one tap.` |
| 3 | 11.67–17.47 s | 350–523 | **Measure** (custom; `autolayout-gap-dial` language + `DigitRoll`) | Zoomed real screen crop with `H 75.0 dp`, with a pulse ring tightly around that chip. On the right: headline, counter from `00.0` to `75.0 dp` (stops around local frame 61), blue underline and three measurement rules. | `MEASURE IN DP` / `Measure the gap. Not a guess.` / `75.0 dp` / `GAP BETWEEN TWO EDGES` / `Gaps between facing edges` / `Padding on all four sides when nested` / `Horizontal + vertical — never diagonal` / `Measure gaps and padding in dp — between real edges.` |
| 4 | 17.47–23.27 s | 524–697 | **Export + MCP** (`row-embed`) | A phone with the real `More` menu and `Share capture (ZIP)` highlighted. On the right, an illustrative `ViewOwl MCP · tool surface · 6 TOOLS` panel: `capture.zip → report.json + screenshot.png`, then six tool rows (`capture_live_screen`, `search_elements`, `get_screenshot`, `measure_elements`, `lint_findings`, `list_devices`) rise from below into their slots (never crossing the file chips or already-landed rows), rotate in `rotateX` and embed with a blue seam. | `Export a ZIP, or let an agent inspect live over ADB.` + footer `reports stay local · live capture: DEBUG build, Android 11+` |
| 5 | 23.27–29.07 s | 698–871 | **Outro** (`outro-group-photo-launch`) | Eight UI tiles fly in from four sides and settle around the logo: 7 real product crops + 1 tile of the illustrative S4 MCP panel (`tool surface / 6 TOOLS`). Owl + `ViewOwl` land with letterpress, tiles recede, an amber rule grows, with the tagline, repo URL and `MIT · no root · no account · no telemetry` below. | `SEE BEYOND THE SCREEN.` / `github.com/foxtrotdev/ViewOwl` / `MIT · no root · no account · no telemetry` |

## What is real and what is motion graphics

- Real captures from the repository (ViewOwl DEBUG 1.6.0, `DevLens_Phone` emulator, Android 17): `public/screens/hero-inspect.png`, `tablet-inspector.png`, `export-menu.png`, `lens-settings.png`, `public/crops/measure-viewport.png`, `out-*.png`, `share-capture-row.png`, `lens-pill.png`.
- Motion: camera moves, spotlight, beam around the phone, scanner and brackets, `75.0 dp` counter, MCP console rows, flying tiles and final lockup. All numbers and labels come from real captures.
- The `ViewOwl MCP` panel in shot 4 is an **illustrative summary of the tool list** (names and descriptions match `viewowl_mcp.py` / MCP README), not a product GUI screenshot; it has no buttons or "READY/CONNECTING" state.
- Shot 2 does not invent a TalkBack value: the real capture shows `Content desc. —`, so the film talks about the 6 inspector views and fields that are actually visible.
- No voiceover; the soundtrack is music + SFX (Freesound CC0 + Mixkit BGM from the skill assets).

## Audio and sync

- BGM: `bgm-tech-house.mp3` (Mixkit Stock Music Free License, Tech House, ~124 BPM), edited locally into a 31.0 s WAV (source start 17.675216 s, beat 16). Volume 0.28 with an 18 f fade-in / 26 f fade-out. Note: the skill does not confirm the identity of the original Mixkit track — verify the license before commercial release.
- Beat grid: 123.992 BPM, T = 0.483901 s; picture cuts on beats 12/24/36/48 = frames 176/350/524/698. Measured audio offset (AAC 48 kHz, Remotion 4.0.484) = 1.27 f (2032 samples), included in `beatF()` and in the SFX `Sequence.from`.
- Cut error against detected beats in the rendered audio: −0.32 / −0.12 / +0.09 / +0.29 f (threshold ≤3 f). The ending (beat 60 = frame 872) is only a fade-out, with no cut.
- SFX: 14 cues from 7 used files (6 MP3 + `fs-876010-dualmono.wav` — a derived WAV from the seventh source: right channel dual-mono, +2 dB, trimmed to 0.72 s, because the original had L/R anticorrelation); all Freesound CC0 (whoosh, impact, riser, switch/thud, chime). Unused files `fs-778444.mp3` and `fs-879797.mp3` were removed from the manifest, credits and folder. Manifest, SHA and licenses: `public/audio/sfx/audio-manifest.json`, `FREESOUND-CREDITS.md`.
- All SFX peaks land within **−0.43…+0.65 f** of target; each local SFX peak is **+5.3…+25.4 dB** above the local mix RMS (chimes +11.4–11.9 dB). Full table: `out/qa/final-verification.log`.
- Loudness of the BGM version: mean −21.1 dB, max −2.6 dB; no-BGM version: mean −28.7 dB, max −3.9 dB; no clipping.

## Quality and verification

- **Independent review** (`video-shotcraft/final-review.md` + `aesthetic-rules.md`): `out/qa/independent-review.md` (v3), `out/qa/independent-review-final.md` (fixes) and `out/qa/independent-review-final2.md` — latest verdict: **CLEAN, no must-fix** (only optional nice-to-haves remain: tiny clipped letter in `lens-pill.png`, minor S1 copy note, optional wipe polish).
- **Video identity** between BGM and no-BGM versions: the same H.264 stream (MD5 `94633bf45886c1e69d8b81ac1021b9fb`); the no-BGM version was made by swapping only the audio stream on the same timeline.
- **Workbench parity**: `npm run parity -- --frames 60,250,430,620,760,860` → 6/6 identical frames (0 differing pixels); log: `out/qa/parity.log`.
- **Workbench**: http://localhost:5198/?import=project (project linked from `captures/reddit-video/viewowl-film/`). Stop with: `kill $(cat /Users/pc/.agents/skills/video-shotcraft/workbench/.dev.pid)`.
- Keyframes: `out/qa/final/` (46 frames from the final MP4, including wipe neighbours and S4 row entry frames); styleframe board: `out/styleframe/styleframe.png`.

## Re-rendering / changes

```sh
cd captures/reddit-video/viewowl-film
npx remotion render src/index.ts ViewOwlFilm out/viewowl-film-final.mp4 --crf=15
npx remotion render src/index.ts ViewOwlFilm out/viewowl-film-final-nobgm-raw.mp4 --crf=15 --props=props-nobgm.json
ffmpeg -y -i out/viewowl-film-final.mp4 -i out/viewowl-film-final-nobgm-raw.mp4 \
  -map 0:v:0 -map 1:a:0 -c copy -movflags +faststart out/viewowl-film-final-nobgm.mp4
```

- Changing length/cuts: `src/owl/timeline.ts` (`beatF`, `SHOTS`, `CAPTIONS`, `SFX_CUES`, `SFX_PEAK_SEC`); after changing picture timing, recompute SFX and re-measure the audio offset (`analysis/final_verify.py`).
- The video is 16:9 (1920×1080); a vertical version requires recomposing shots, not just cropping.
- Accepted review notes: no human listening test for SFX timbre (description + measurements only), unverified identity of the Mixkit BGM track, no local reference MP4s from the gallery.
