#!/usr/bin/env python3
"""Render the Reddit image gallery for ViewOwl.

Usage:
    python3 tools/render-reddit-assets.py

Uses real screenshots from the repository (phone measure capture, tablet
inspector capture and export menu capture) and writes 4:3 PNGs to
docs/reddit/. Requires Pillow and macOS system fonts.
"""

from __future__ import annotations

import pathlib
import sys

from PIL import Image, ImageDraw, ImageFilter, ImageFont

ROOT = pathlib.Path(__file__).resolve().parent.parent
OUT = ROOT / "docs" / "reddit"
W, H = 1600, 1200

BG_TOP = (7, 10, 17)
BG_BOTTOM = (18, 31, 60)
WHITE = (245, 247, 251)
BODY = (182, 194, 215)
MUTED = (129, 144, 170)
AMBER = (252, 163, 17)
CARD = (15, 24, 43)
CARD_BORDER = (39, 55, 84)
LINE = (35, 51, 77)

SF = "/System/Library/Fonts/SFNS.ttf"
ICON = ROOT / "docs" / "images" / "icon-512.png"
TABLET = ROOT / "captures" / "frame-tablet-2026-12-11" / "tablet-selected.png"
PHONE_MEASURE = ROOT / "docs" / "images" / "phone.png"
PHONE_EXPORT = ROOT / "captures" / "save-2026-12-10" / "export-menu.png"
MONO = pathlib.Path.home() / "Library/Fonts/JetBrainsMonoNLNerdFont-Medium.ttf"
MONO_BOLD = pathlib.Path.home() / "Library/Fonts/JetBrainsMonoNLNerdFont-Bold.ttf"


def sf(size: int, weight: str = "Regular") -> ImageFont.FreeTypeFont:
    font = ImageFont.truetype(SF, size)
    font.set_variation_by_name(weight)
    return font


def mono(size: int, bold: bool = False) -> ImageFont.FreeTypeFont:
    path = MONO_BOLD if bold else MONO
    if path.exists():
        return ImageFont.truetype(str(path), size)
    font = ImageFont.truetype("/System/Library/Fonts/SFNSMono.ttf", size)
    font.set_variation_by_name("Semibold" if bold else "Medium")
    return font


def gradient() -> Image.Image:
    strip = Image.new("RGB", (1, H))
    px = strip.load()
    for y in range(H):
        t = y / (H - 1)
        px[0, y] = tuple(round(a + (b - a) * t) for a, b in zip(BG_TOP, BG_BOTTOM))
    img = strip.resize((W, H), Image.BILINEAR).convert("RGBA")

    def glow(cx: int, cy: int, radius: int, color: tuple[int, int, int], alpha: int, blur: int):
        layer = Image.new("RGBA", (W, H), (0, 0, 0, 0))
        d = ImageDraw.Draw(layer)
        d.ellipse((cx - radius, cy - radius, cx + radius, cy + radius), fill=color + (alpha,))
        layer = layer.filter(ImageFilter.GaussianBlur(blur))
        img.alpha_composite(layer)

    glow(1460, 80, 430, (252, 163, 17), 34, 170)
    glow(180, 1120, 480, (36, 98, 196), 46, 190)
    return img


def rounded_mask(size: tuple[int, int], radius: int) -> Image.Image:
    mask = Image.new("L", size, 0)
    ImageDraw.Draw(mask).rounded_rectangle(
        (0, 0, size[0] - 1, size[1] - 1), radius=radius, fill=255
    )
    return mask


def paste_rounded(canvas: Image.Image, src: Image.Image, box: tuple[int, int, int, int], radius: int, border: int = 0, border_color=LINE):
    x, y, w, h = box
    resized = src.convert("RGBA").resize((w, h), Image.LANCZOS)
    mask = rounded_mask((w, h), radius)
    canvas.paste(resized, (x, y), mask)
    if border:
        d = ImageDraw.Draw(canvas)
        d.rounded_rectangle((x, y, x + w - 1, y + h - 1), radius=radius, outline=border_color + (255,), width=border)


def shadow_panel(canvas: Image.Image, box: tuple[int, int, int, int], radius: int, fill=CARD, outline=CARD_BORDER, blur=26, offset=(0, 16)):
    x, y, w, h = box
    layer = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    d = ImageDraw.Draw(layer)
    d.rounded_rectangle((x + offset[0], y + offset[1], x + w + offset[0], y + h + offset[1]), radius=radius, fill=(0, 0, 0, 150))
    layer = layer.filter(ImageFilter.GaussianBlur(blur))
    canvas.alpha_composite(layer)
    d = ImageDraw.Draw(canvas)
    d.rounded_rectangle((x, y, x + w - 1, y + h - 1), radius=radius, fill=fill + (255,), outline=outline + (255,), width=2)


def wrap(draw: ImageDraw.ImageDraw, text: str, font: ImageFont.FreeTypeFont, width: int) -> list[str]:
    words = text.split()
    lines: list[str] = []
    current = ""
    for word in words:
        candidate = word if not current else current + " " + word
        if draw.textlength(candidate, font=font) <= width:
            current = candidate
        else:
            if current:
                lines.append(current)
            current = word
    if current:
        lines.append(current)
    return lines


def draw_paragraph(draw, xy, text, font, fill, width, line_height, max_lines=None):
    x, y = xy
    lines = wrap(draw, text, font, width)
    if max_lines:
        lines = lines[:max_lines]
    for line in lines:
        draw.text((x, y), line, font=font, fill=fill)
        y += line_height
    return y


def draw_rich_line(draw, x, y, parts, font):
    for text, color in parts:
        draw.text((x, y), text, font=font, fill=color)
        x += draw.textlength(text, font=font)


def brand_bar(canvas: Image.Image, draw: ImageDraw.ImageDraw, tag: str):
    icon = Image.open(ICON).convert("RGBA").resize((46, 46), Image.LANCZOS)
    canvas.paste(icon, (92, 54), rounded_mask((46, 46), 12))
    draw.text((152, 59), "ViewOwl", font=sf(31, "Bold"), fill=WHITE)
    tag_font = mono(19, bold=True)
    tw = draw.textlength(tag, font=tag_font)
    draw.text((1508 - tw, 67), tag, font=tag_font, fill=AMBER)
    draw.line((92, 128, 1508, 128), fill=LINE, width=2)


def device_frame(canvas: Image.Image, screenshot: Image.Image, x: int, y: int, screen_h: int, bezel_ratio=0.042):
    screen_h = int(screen_h)
    screen_w = round(screenshot.width * screen_h / screenshot.height)
    bezel = round(screen_w * bezel_ratio)
    bw, bh = screen_w + bezel * 2, screen_h + bezel * 2
    body_r = round(screen_w * 0.115)
    screen_r = round(screen_w * 0.083)

    # Shadow under the body.
    layer = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    d = ImageDraw.Draw(layer)
    d.rounded_rectangle((x + 8, y + 26, x + bw + 8, y + bh + 26), radius=body_r, fill=(0, 0, 0, 175))
    layer = layer.filter(ImageFilter.GaussianBlur(34))
    canvas.alpha_composite(layer)

    d = ImageDraw.Draw(canvas)
    d.rounded_rectangle((x, y, x + bw - 1, y + bh - 1), radius=body_r, fill=(5, 7, 12, 255), outline=(58, 72, 98, 255), width=2)
    screen = screenshot.convert("RGBA").resize((screen_w, screen_h), Image.LANCZOS)
    sx, sy = x + bezel, y + bezel
    canvas.paste(screen, (sx, sy), rounded_mask((screen_w, screen_h), screen_r))
    # Tiny side button for a phone-like silhouette.
    d.rounded_rectangle((x + bw - 2, y + 150, x + bw + 2, y + 228), radius=2, fill=(58, 72, 98, 255))
    return bw, bh


def framed_card(canvas: Image.Image, src: Image.Image, x: int, y: int, height: int, radius: int = 30):
    width = round(src.width * height / src.height)
    layer = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    d = ImageDraw.Draw(layer)
    d.rounded_rectangle((x + 6, y + 24, x + width + 6, y + height + 24), radius=radius, fill=(0, 0, 0, 165))
    layer = layer.filter(ImageFilter.GaussianBlur(32))
    canvas.alpha_composite(layer)
    paste_rounded(canvas, src, (x, y, width, height), radius=radius, border=2, border_color=CARD_BORDER)


def bullet(draw, x, y, title, detail):
    draw.ellipse((x, y + 13, x + 12, y + 25), fill=AMBER)
    draw.text((x + 30, y), title, font=sf(28, "Semibold"), fill=WHITE)
    if detail:
        w = draw.textlength(title, font=sf(28, "Semibold"))
        draw.text((x + 30 + w + 12, y + 1), detail, font=sf(27, "Regular"), fill=MUTED)


def slide_overview() -> Image.Image:
    img = gradient()
    draw = ImageDraw.Draw(img)
    brand_bar(img, draw, "01 / 04  ·  OVERVIEW")

    font = sf(86, "Heavy")
    draw.text((92, 194), "Inspect any", font=font, fill=WHITE)
    draw_rich_line(draw, 92, 292, [("Android", AMBER), (" screen.", WHITE)], font)

    y = draw_paragraph(
        draw,
        (92, 432),
        "A floating lens that shows what any app is really rendering: bounds, text, TalkBack labels, hierarchy and dp spacing.",
        sf(33, "Regular"),
        BODY,
        860,
        46,
    )

    y = max(y + 26, 612)
    bullet(draw, 92, y, "View tree, IDs, bounds", "& TalkBack labels")
    bullet(draw, 92, y + 58, "Measure gaps and padding", "in dp")
    bullet(draw, 92, y + 116, "Offline lint", "+ JSON / ZIP export")
    bullet(draw, 92, y + 174, "ViewOwl MCP", "for live captures & AI agents")

    draw.text((92, 956), "OPEN SOURCE · MIT · NO ROOT · NO ACCOUNT · NO TELEMETRY", font=mono(18, bold=True), fill=MUTED)
    draw.text((92, 1004), "github.com/foxtrotdev/viewowl", font=sf(32, "Bold"), fill=WHITE)
    draw.line((92, 1062, 600, 1062), fill=LINE, width=2)

    framed_card(img, Image.open(PHONE_MEASURE), 1052, 136, 862, radius=34)
    return img


def slide_inspect() -> Image.Image:
    img = gradient()
    draw = ImageDraw.Draw(img)
    brand_bar(img, draw, "02 / 04  ·  INSPECT")
    draw.text((92, 166), "Tap an element. See what Android exposes.", font=sf(62, "Heavy"), fill=WHITE)
    draw.text(
        (92, 248),
        "View ID, class, text, TalkBack description, bounds, states and the view hierarchy.",
        font=sf(28, "Regular"),
        fill=BODY,
    )
    tablet = Image.open(TABLET)
    paste_rounded(img, tablet, (107, 312, 1386, 866), radius=22, border=2, border_color=CARD_BORDER)
    return img


def slide_measure() -> Image.Image:
    img = gradient()
    draw = ImageDraw.Draw(img)
    brand_bar(img, draw, "03 / 04  ·  MEASURE")
    draw.text((92, 166), "Measure the gap. Not a guess.", font=sf(68, "Heavy"), fill=WHITE)
    draw.text(
        (92, 252),
        "Select two elements and see the real spacing in dp. Arrows stay in the free space between edges.",
        font=sf(27, "Regular"),
        fill=BODY,
    )

    cards = [
        (
            "GAPS",
            "Between facing edges",
            "One line with arrows and a dp value, including elements that share only part of an axis.",
        ),
        (
            "PADDING",
            "All four sides",
            "Select a child inside a container and Measure draws the padding around it.",
        ),
        (
            "ALIGNMENT",
            "Horizontal + vertical, never diagonal",
            "Elements apart on both axes get two measurements. Aligned edges no longer draw a zero label.",
        ),
    ]
    cy = 336
    for eyebrow, title, body in cards:
        shadow_panel(img, (92, cy, 856, 186), radius=22, blur=20, offset=(0, 10))
        d = ImageDraw.Draw(img)
        d.text((124, cy + 24), eyebrow, font=mono(18, bold=True), fill=AMBER)
        d.text((124, cy + 54), title, font=sf(31, "Bold"), fill=WHITE)
        draw_paragraph(d, (124, cy + 102), body, sf(24, "Regular"), BODY, 790, 33, max_lines=2)
        cy += 210

    draw.text((92, 1020), "Also works on phones and landscape tablets.", font=sf(25, "Regular"), fill=MUTED)
    draw.text((92, 1062), "github.com/foxtrotdev/viewowl", font=sf(28, "Bold"), fill=WHITE)

    framed_card(img, Image.open(PHONE_MEASURE), 1070, 332, 818, radius=34)
    return img


def slide_export_mcp() -> Image.Image:
    img = gradient()
    draw = ImageDraw.Draw(img)
    brand_bar(img, draw, "04 / 04  ·  EXPORT + MCP")
    font = sf(66, "Heavy")
    draw.text((92, 162), "From a tap to a bug report.", font=font, fill=WHITE)
    draw_rich_line(draw, 92, 240, [("Or to your ", WHITE), ("AI agent.", AMBER)], font)
    draw_paragraph(
        draw,
        (92, 334),
        "Share a capture ZIP (report.json + optional screenshot), or let ViewOwl MCP read a live debug capture over ADB.",
        sf(26, "Regular"),
        BODY,
        1380,
        36,
        max_lines=2,
    )

    phone = Image.open(PHONE_EXPORT)
    device_frame(img, phone, 96, 440, screen_h=704, bezel_ratio=0.044)

    px, pw = 506, 1002

    # Export ZIP panel.
    shadow_panel(img, (px, 440, pw, 138), radius=20, blur=18, offset=(0, 10))
    d = ImageDraw.Draw(img)
    d.text((px + 30, 456), "CAPTURE FILE", font=mono(17, bold=True), fill=AMBER)
    d.text((px + 30, 480), "Share capture (ZIP)", font=sf(28, "Bold"), fill=WHITE)
    d.text((px + 30, 526), "report.json  +  optional screenshot.png", font=mono(20, bold=False), fill=BODY)

    # Connector.
    cx = px + 52
    d.line((cx, 590, cx, 628), fill=AMBER, width=4)
    d.polygon([(cx - 9, 624), (cx + 9, 624), (cx, 640)], fill=AMBER)

    # MCP panel.
    shadow_panel(img, (px, 644, pw, 448), radius=20, blur=18, offset=(0, 10))
    d = ImageDraw.Draw(img)
    d.text((px + 30, 670), "ViewOwl MCP", font=sf(31, "Bold"), fill=WHITE)
    draw_paragraph(
        d,
        (px + 30, 712),
        "Local MCP server for exported captures and live ADB captures (DEBUG build, Android 11+).",
        sf(23, "Regular"),
        BODY,
        pw - 60,
        32,
        max_lines=2,
    )
    d.line((px + 30, 788, px + pw - 30, 788), fill=LINE, width=2)

    tools_left = ["capture_live_screen", "search_elements", "get_screenshot"]
    tools_right = ["measure_elements", "lint_findings", "list_devices"]
    tool_font = mono(24, bold=False)
    for i, name in enumerate(tools_left):
        ty = 816 + i * 52
        d.ellipse((px + 32, ty + 14, px + 42, ty + 24), fill=AMBER)
        d.text((px + 56, ty), name, font=tool_font, fill=WHITE)
    for i, name in enumerate(tools_right):
        ty = 816 + i * 52
        d.ellipse((px + 520, ty + 14, px + 530, ty + 24), fill=AMBER)
        d.text((px + 544, ty), name, font=tool_font, fill=WHITE)

    draw.text((px, 1118), "github.com/foxtrotdev/viewowl-mcp", font=mono(21, bold=True), fill=MUTED)
    return img


def main() -> int:
    missing = [str(p) for p in (ICON, TABLET, PHONE_MEASURE, PHONE_EXPORT) if not p.exists()]
    if missing:
        print("missing input: " + ", ".join(missing), file=sys.stderr)
        return 1
    try:
        sf(20)
    except OSError as exc:
        print(f"missing macOS system font {SF}: {exc}", file=sys.stderr)
        return 1

    OUT.mkdir(parents=True, exist_ok=True)
    slides = [
        ("01-overview.png", slide_overview),
        ("02-inspect.png", slide_inspect),
        ("03-measure.png", slide_measure),
        ("04-export-mcp.png", slide_export_mcp),
    ]
    for name, fn in slides:
        image = fn().convert("RGB")
        path = OUT / name
        image.save(path, optimize=True)
        print(f"{path.relative_to(ROOT)}: {image.width}x{image.height} ({path.stat().st_size // 1024} KB)")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
