#!/usr/bin/env python3
"""Build the EHP Tracker icon from RuneLite's native overall icon."""

import argparse
from pathlib import Path

from PIL import Image, ImageDraw


OUTLINE = (25, 16, 7, 255)
GOLD_DARK = (122, 75, 4, 255)
GOLD = (238, 171, 14, 255)
GOLD_HIGHLIGHT = (255, 237, 89, 255)
GLASS = (235, 224, 173, 255)


def draw_hourglass(draw: ImageDraw.ImageDraw) -> None:
    """Draw a deliberately oversized, native-pixel hourglass over the blue bar."""
    # Strong top and bottom rails make the silhouette readable at 23x22.
    draw.rectangle((12, 9, 22, 11), fill=OUTLINE)
    draw.line((13, 10, 21, 10), fill=GOLD_HIGHLIGHT)
    draw.rectangle((12, 19, 22, 21), fill=OUTLINE)
    draw.line((13, 20, 21, 20), fill=GOLD)
    draw.point((21, 20), fill=GOLD_DARK)

    # Dark stepped edges, pale glass, and concentrated gold sand remain
    # distinct without antialiasing or semitransparent pixels.
    rows = {
        11: (13, 21),
        12: (14, 20),
        13: (15, 19),
        14: (16, 18),
        15: (16, 18),
        16: (15, 19),
        17: (14, 20),
        18: (13, 21),
    }
    for y, (left, right) in rows.items():
        draw.line((left, y, right, y), fill=OUTLINE)
        if right - left > 1:
            draw.line((left + 1, y, right - 1, y), fill=GLASS)

    draw.line((15, 11, 19, 11), fill=GOLD)
    draw.line((16, 12, 18, 12), fill=GOLD)
    draw.point((17, 13), fill=GOLD_DARK)
    draw.point((17, 14), fill=GOLD)
    draw.point((17, 15), fill=GOLD)
    draw.point((17, 16), fill=GOLD)
    draw.line((16, 17, 18, 17), fill=GOLD)
    draw.line((15, 18, 19, 18), fill=GOLD_DARK)


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("source", type=Path, help="RuneLite skill_icons/overall.png")
    parser.add_argument("output", type=Path)
    args = parser.parse_args()

    base = Image.open(args.source).convert("RGBA")
    if base.size != (23, 22):
        raise ValueError(f"Expected RuneLite's 23x22 Overall icon, got {base.size}")
    icon = base.copy()
    draw = ImageDraw.Draw(icon)
    # Keep the canvas at RuneLite's native size. Every added edge lands on a
    # whole pixel; there is deliberately no resizing or antialiasing.
    draw_hourglass(draw)
    args.output.parent.mkdir(parents=True, exist_ok=True)
    icon.save(args.output, optimize=True)


if __name__ == "__main__":
    main()
