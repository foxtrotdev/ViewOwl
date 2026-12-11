import argparse
from collections import Counter
from pathlib import Path
from xml.etree import ElementTree

from PIL import Image


def relative_luminance(color):
    channels = [component / 255 for component in color]
    linear = [value / 12.92 if value <= 0.04045 else ((value + 0.055) / 1.055) ** 2.4 for value in channels]
    return sum(value * weight for value, weight in zip(linear, (0.2126, 0.7152, 0.0722)))


def contrast(foreground, background):
    lighter, darker = sorted((relative_luminance(foreground), relative_luminance(background)), reverse=True)
    return (lighter + 0.05) / (darker + 0.05)


def rgb(hex_color):
    return tuple(bytes.fromhex(hex_color.lstrip("#")))


def check(screenshot):
    path = Path(__file__).resolve().parents[1] / "core/designsystem/src/main/res/values/colors.xml"
    palette = {element.attrib["name"].removeprefix("viewowl_"): rgb(element.text)
               for element in ElementTree.parse(path).getroot().findall("color")}

    image = Image.open(screenshot).convert("RGB")
    width, height = image.size
    status_icons = image.crop((round(width * 0.76), 0, round(width * 0.94), round(height * 0.048)))
    assert sum(min(color) >= 160 for color in status_icons.getdata()) >= 25, "Dark status-bar icons on dark background"

    counts = Counter(image.getdata())
    for role, color in palette.items():
        assert counts[color] >= 25, f"Missing visible {role} token"
        print(f"Rendered {role}: {counts[color]} pixels")

    for foreground, background in (("white", "navy"), ("gray", "navy"), ("amber", "navy"), ("black", "amber")):
        ratio = contrast(palette[foreground], palette[background])
        assert ratio >= 4.5, f"{foreground} on {background}: {ratio:.2f}:1"
        print(f"{foreground} on {background}: {ratio:.2f}:1")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description="Check the ViewOwl home screen captured on the portrait Pixel 8 emulator.")
    parser.add_argument("screenshot", type=Path)
    check(parser.parse_args().screenshot)
