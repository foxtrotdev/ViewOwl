import sys
from pathlib import Path

from PIL import Image, ImageStat


root = Path(sys.argv[1])
for target in ("display_settings", "accessibility_settings"):
    with Image.open(root / f"{target}.png") as image:
        width, height = image.size
        content = image.convert("L").crop(
            (int(width * 0.1), int(height * 0.06), int(width * 0.9), int(height * 0.87))
        )
        variation = ImageStat.Stat(content).stddev[0]
        print(f"{target}: content luminance variation {variation:.1f}")
        assert variation > 5, f"{target}: PNG shows a blank Settings screen"
