#!/usr/bin/env python3
"""Render the README feature blueprint strip.

Usage:
    python3 tools/render-readme-blueprint.py

Builds one 1600x960 PNG from real ViewOwl captures in docs/images/:
inspector.png, phone.png and export-menu.png, plus the app icon.
Requires Pillow and macOS system fonts.
"""

from __future__ import annotations

import pathlib

from PIL import Image, ImageDraw, ImageFilter, ImageFont

ROOT = pathlib.Path(__file__).resolve().parent.parent
IMAGES = ROOT / "docs" / "images"
OUT = IMAGES / "blueprint.png"
W, H = 1600, 960

WHITE = (245, 248, 253)
BODY = (201, 212, 231)
MUTED = (137, 153, 181)
AMBER = (252, 163, 17)
BLUE = (88, 166, 255)
BLUE_SOFT = (154, 203, 255)
PANEL = (11, 23, 44)
PANEL_BORDER = (35, 60, 96)
ROW = (9, 19, 37)
MONO_PATH = pathlib.Path.home() / "Library/Fonts/JetBrainsMonoNLNerdFont-Medium.ttf"
MONO_BOLD_PATH = pathlib.Path.home() / "Library/Fonts/JetBrainsMonoNLNerdFont-Bold.ttf"
SF_PATH = "/System/Library/Fonts/SFNS.ttf"


def sf(size: int, weight: str = "Regular") -> ImageFont.FreeTypeFont:
    font = ImageFont.truetype(SF_PATH, size)
    font.set_variation_by_name(weight)
    return font


def mono(size: int, bold: bool = False) -> ImageFont.FreeTypeFont:
    path = MONO_BOLD_PATH if bold else MONO_PATH
    if path.exists():
        return ImageFont.truetype(str(path), size)
    font = ImageFont.truetype("/System/Library/Fonts/SFNSMono.ttf", size)
    font.set_variation_by_name("Semibold" if bold else "Medium")
    return font


def rounded_mask(size: tuple[int, int], radius: int) -> Image.Image:
    mask = Image.new("L", size, 0)
    ImageDraw.Draw(mask).rounded_rectangle((0, 0, size[0] - 1, size[1] - 1), radius=radius, fill=255)
    return mask


def fit_height(image: Image.Image, height: int) -> Image.Image:
    ratio = height / image.height
    return image.resize((round(image.width * ratio), height), Image.LANCZOS)


def background() -> Image.Image:
    strip = Image.new("RGB", (1, H))
    px = strip.load()
    top, bottom = (5, 9, 18), (11, 24, 46)
    for y in range(H):
        t = y / (H - 1)
        px[0, y] = tuple(round(a + (b - a) * t) for a, b in zip(top, bottom))
    img = strip.resize((W, H), Image.BILINEAR).convert("RGBA")

    for cx, cy, radius, color, alpha in [
        (1430, 70, 420, AMBER, 24),
        (180, 900, 480, BLUE, 28),
    ]:
        glow = Image.new("RGBA", (W, H), (0, 0, 0, 0))
        ImageDraw.Draw(glow).ellipse((cx - radius, cy - radius, cx + radius, cy + radius), fill=color + (alpha,))
        img.alpha_composite(glow.filter(ImageFilter.GaussianBlur(170)))

    grid = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    gd = ImageDraw.Draw(grid)
    for x in range(0, W, 48):
        major = x % 192 == 0
        gd.line((x, 0, x, H), fill=(92, 138, 204, 34 if major else 16), width=1)
    for y in range(0, H, 48):
        major = y % 192 == 0
        gd.line((0, y, W, y), fill=(92, 138, 204, 34 if major else 16), width=1)
    for x in range(0, W, 192):
        for y in range(0, H, 192):
            gd.ellipse((x - 2, y - 2, x + 2, y + 2), fill=(132, 178, 240, 70))
    img.alpha_composite(grid)
    return img


def wrap(draw: ImageDraw.ImageDraw, text: str, font: ImageFont.FreeTypeFont, max_width: int) -> list[str]:
    words = text.split()
    lines: list[str] = []
    current = ""
    for word in words:
        candidate = f"{current} {word}".strip()
        if draw.textlength(candidate, font=font) <= max_width:
            current = candidate
        else:
            if current:
                lines.append(current)
            current = word
    if current:
        lines.append(current)
    return lines


def paste_rounded(canvas: Image.Image, source: Image.Image, x: int, y: int, height: int, radius: int, border: int = 2) -> tuple[int, int, int, int]:
    image = fit_height(source.convert("RGBA"), height)
    mask = rounded_mask(image.size, radius)
    canvas.paste(image, (x, y), mask)
    draw = ImageDraw.Draw(canvas)
    draw.rounded_rectangle((x, y, x + image.width - 1, y + image.height - 1), radius=radius, outline=(53, 81, 122), width=border)
    return x, y, image.width, image.height


def framed_phone(screen: Image.Image, height: int) -> Image.Image:
    pad = 9
    inner_h = height - pad * 2
    inner = fit_height(screen.convert("RGBA"), inner_h)
    outer_w = inner.width + pad * 2
    frame = Image.new("RGBA", (outer_w, height), (0, 0, 0, 0))
    draw = ImageDraw.Draw(frame)
    draw.rounded_rectangle((0, 0, outer_w - 1, height - 1), radius=38, fill=(4, 8, 15, 255), outline=(64, 87, 126), width=3)
    mask = rounded_mask(inner.size, 30)
    frame.paste(inner, (pad, pad), mask)
    return frame


def badge(canvas: Image.Image, cx: int, cy: int, number: int, radius: int = 16) -> None:
    draw = ImageDraw.Draw(canvas)
    draw.ellipse((cx - radius - 2, cy - radius - 2, cx + radius + 2, cy + radius + 2), fill=(5, 9, 18, 255))
    draw.ellipse((cx - radius, cy - radius, cx + radius, cy + radius), fill=AMBER)
    font = sf(18, "Bold")
    label = str(number)
    box = draw.textbbox((0, 0), label, font=font)
    draw.text((cx - (box[2] - box[0]) / 2 - box[0], cy - (box[3] - box[1]) / 2 - box[1]), label, font=font, fill=(8, 16, 30))


def header(canvas: Image.Image, icon: Image.Image) -> None:
    draw = ImageDraw.Draw(canvas)
    icon_small = icon.resize((44, 44), Image.LANCZOS)
    canvas.paste(icon_small, (44, 28), icon_small)
    draw.text((102, 35), "ViewOwl", font=sf(32, "Bold"), fill=WHITE)
    draw.text((240, 43), "UI blueprints", font=mono(20), fill=MUTED)
    right = "README  ·  REAL CAPTURES  ·  MIT"
    font = mono(19)
    width = draw.textlength(right, font=font)
    draw.text((W - 44 - width, 44), right, font=font, fill=MUTED)
    draw.line((44, 88, W - 44, 88), fill=(45, 74, 116), width=1)


def panel_shell(canvas: Image.Image, x: int, y: int, w: int, h: int) -> None:
    layer = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    ld = ImageDraw.Draw(layer)
    ld.rounded_rectangle((x + 6, y + 12, x + w + 6, y + h + 12), radius=26, fill=(0, 0, 0, 110))
    canvas.alpha_composite(layer.filter(ImageFilter.GaussianBlur(18)))
    draw = ImageDraw.Draw(canvas)
    draw.rounded_rectangle((x, y, x + w, y + h), radius=26, fill=PANEL + (238,), outline=PANEL_BORDER, width=2)
    draw.line((x + 26, y + 1, x + w - 26, y + 1), fill=(122, 166, 235, 80), width=1)
    draw.rounded_rectangle((x + 24, y + 22, x + 28, y + 48), radius=2, fill=AMBER)


def legend(canvas: Image.Image, x: int, y: int, width: int, items: list[str]) -> None:
    draw = ImageDraw.Draw(canvas)
    font = sf(22, "Medium")
    row_y = y
    for index, item in enumerate(items, start=1):
        lines = wrap(draw, item, font, width - 64)
        row_h = max(52, 14 + len(lines) * 27)
        draw.rounded_rectangle((x, row_y, x + width, row_y + row_h), radius=14, fill=ROW + (235,), outline=(29, 51, 84), width=1)
        draw.ellipse((x + 14, row_y + (row_h - 28) // 2, x + 42, row_y + (row_h - 28) // 2 + 28), fill=BLUE)
        nf = sf(16, "Bold")
        box = draw.textbbox((0, 0), str(index), font=nf)
        cy = row_y + row_h / 2
        draw.text((x + 28 - (box[2] - box[0]) / 2 - box[0], cy - (box[3] - box[1]) / 2 - box[1]), str(index), font=nf, fill=(8, 16, 30))
        text_y = row_y + (row_h - len(lines) * 27) / 2 + 1
        for line in lines:
            draw.text((x + 54, text_y), line, font=font, fill=BODY)
            text_y += 27
        row_y += row_h + 8


def panel_inspect(canvas: Image.Image, x: int, y: int, w: int, h: int) -> None:
    panel_shell(canvas, x, y, w, h)
    draw = ImageDraw.Draw(canvas)
    draw.text((x + 40, y + 20), "01 / INSPECT", font=mono(20), fill=AMBER)
    draw.text((x + 26, y + 46), "See any element", font=sf(36, "Bold"), fill=WHITE)
    draw.line((x + 26, y + 98, x + w - 26, y + 98), fill=(34, 58, 94), width=1)
    source = Image.open(IMAGES / "inspector.png")
    phone_w = round(408 * source.width / source.height)
    px = x + (w - phone_w) // 2
    py = y + 108
    bx, by, bw, bh = paste_rounded(canvas, source, px, py, 408, 26)
    for num, (rx, ry) in [(1, (0.50, 0.30)), (2, (0.20, 0.455)), (3, (0.76, 0.66))]:
        badge(canvas, round(bx + bw * rx), round(by + bh * ry), num)
    legend(canvas, x + 26, y + 536, w - 52, [
        "Live preview freezes the app under inspection",
        "Report tabs: Element, Hierarchy, Layout, Strings, Lint",
        "Parent, Prev, Next, First child and one-tap copy actions",
    ])


def panel_measure(canvas: Image.Image, x: int, y: int, w: int, h: int) -> None:
    panel_shell(canvas, x, y, w, h)
    draw = ImageDraw.Draw(canvas)
    draw.text((x + 40, y + 20), "02 / MEASURE", font=mono(20), fill=AMBER)
    draw.text((x + 26, y + 46), "Measure in dp", font=sf(36, "Bold"), fill=WHITE)
    draw.line((x + 26, y + 98, x + w - 26, y + 98), fill=(34, 58, 94), width=1)
    source = Image.open(IMAGES / "phone.png")
    phone_w = round(408 * source.width / source.height)
    px = x + (w - phone_w) // 2
    py = y + 108
    bx, by, bw, bh = paste_rounded(canvas, source, px, py, 408, 26)
    for num, (rx, ry) in [(1, (0.25, 0.35)), (2, (0.44, 0.49)), (3, (0.72, 0.72))]:
        badge(canvas, round(bx + bw * rx), round(by + bh * ry), num)
    legend(canvas, x + 26, y + 536, w - 52, [
        "One element: margins to all four screen edges",
        "Two elements: their gap plus the remaining outer margins",
        "Nested elements: padding inside the container on all sides",
    ])


def panel_export(canvas: Image.Image, x: int, y: int, w: int, h: int) -> None:
    panel_shell(canvas, x, y, w, h)
    draw = ImageDraw.Draw(canvas)
    draw.text((x + 40, y + 20), "03 / EXPORT + MCP", font=mono(20), fill=AMBER)
    draw.text((x + 26, y + 46), "Share or connect", font=sf(36, "Bold"), fill=WHITE)
    draw.line((x + 26, y + 98, x + w - 26, y + 98), fill=(34, 58, 94), width=1)

    screen = Image.open(IMAGES / "export-menu.png")
    phone = framed_phone(screen, 392)
    px = x + 28
    py = y + 118
    canvas.paste(phone, (px, py), phone)
    bx, by, bw, bh = px, py, phone.width, phone.height
    for num, (rx, ry) in [(1, (0.86, 0.405)), (2, (0.86, 0.245))]:
        badge(canvas, round(bx + bw * rx), round(by + bh * ry), num, radius=14)

    card_x = px + phone.width + 12
    card_y = py + 18
    card_w = x + w - 26 - card_x
    card_h = 300
    draw.rounded_rectangle((card_x, card_y, card_x + card_w, card_y + card_h), radius=18, fill=(8, 18, 36, 245), outline=(44, 78, 130), width=2)
    draw.text((card_x + 14, card_y + 16), "ViewOwl MCP", font=sf(24, "Bold"), fill=WHITE)
    draw.text((card_x + 14, card_y + 47), "tool surface", font=mono(15), fill=MUTED)
    draw.line((card_x + 14, card_y + 74, card_x + card_w - 14, card_y + 74), fill=(34, 58, 94), width=1)
    tools = ["capture_live_screen", "search_elements", "get_screenshot", "measure_elements", "lint_findings", "list_devices"]
    tool_font = mono(16, bold=True)
    ty = card_y + 88
    for i, tool in enumerate(tools):
        color = AMBER if i == 0 else BLUE_SOFT
        draw.ellipse((card_x + 14, ty + 6, card_x + 22, ty + 14), fill=color)
        draw.text((card_x + 30, ty), tool, font=tool_font, fill=BODY)
        ty += 30
    badge(canvas, card_x + card_w - 16, card_y + 16, 3, radius=14)
    legend(canvas, x + 26, y + 536, w - 52, [
        "Share capture (ZIP): report.json + optional screenshot",
        "Share screenshot (PNG) or JSON, capture again from the menu",
        "MCP tools read captures or grab a live ADB screen (DEBUG)",
    ])


def main() -> None:
    canvas = background()
    icon = Image.open(IMAGES / "icon-512.png")
    header(canvas, icon)
    margin = 42
    gap = 24
    card_w = (W - margin * 2 - gap * 2) // 3
    card_y = 102
    card_h = 792
    panel_inspect(canvas, margin, card_y, card_w, card_h)
    panel_measure(canvas, margin + card_w + gap, card_y, card_w, card_h)
    panel_export(canvas, margin + (card_w + gap) * 2, card_y, card_w, card_h)

    draw = ImageDraw.Draw(canvas)
    footer = "github.com/foxtrotdev/ViewOwl  ·  MIT  ·  no root  ·  no account  ·  no telemetry"
    font = mono(19)
    width = draw.textlength(footer, font=font)
    draw.text(((W - width) / 2, 914), footer, font=font, fill=MUTED)
    canvas.convert("RGB").save(OUT, optimize=True)
    print(f"{OUT.relative_to(ROOT)}: {W}x{H} ({OUT.stat().st_size // 1024} KB)")


if __name__ == "__main__":
    main()
