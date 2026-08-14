#!/usr/bin/env python3
"""Generate the bundled TempleOSRS EHP rate snapshot.

The TempleOSRS API currently documents EHB rates but not EHP rates, so the
human-readable official rate pages are the source of truth for this snapshot.
This script is deliberately a development tool; the RuneLite plugin performs
no network requests at runtime.
"""

import argparse
import html
import json
import re
import urllib.request
from datetime import date
from pathlib import Path


BASE_URL = "https://www.templeosrs.com/efficiency/skilling.php"
MODES = {
    "MAIN": "",
    "IRON": "im",
    "ULTIMATE_IRON": "uim",
    "LEVEL_3": "lvl3",
    "F2P": "f2p",
    "F2P_IRON": "f2pim",
    "F2P_LEVEL_3": "f2plvl3",
}

BLOCK_PATTERN = re.compile(
    r'id="ehp-skill-([^"]+)"(.*?)(?=id="ehp-skill-|\Z)',
    re.DOTALL,
)
ROW_PATTERN = re.compile(r"<tr>(.*?)</tr>", re.DOTALL)
CELL_PATTERN = re.compile(r"<(t[dh])([^>]*)>(.*?)</t[dh]>", re.DOTALL)
TAG_PATTERN = re.compile(r"<[^>]+>")


def text_content(value: str) -> str:
    value = value.replace("<br>", " ").replace("<br/>", " ").replace("<br />", " ")
    return " ".join(html.unescape(TAG_PATTERN.sub("", value)).split())


def fetch(url: str) -> str:
    request = urllib.request.Request(
        url,
        headers={"User-Agent": "Temple-EHP-Tracker rate snapshot generator"},
    )
    with urllib.request.urlopen(request, timeout=30) as response:
        return response.read().decode("utf-8")


def parse_mode(page: str) -> dict:
    updated_match = re.search(r'title="([^"]+)">Last updated', page)
    updated = updated_match.group(1) if updated_match else "Unknown"
    skills = {}

    for raw_skill, block in BLOCK_PATTERN.findall(page):
        skill = "Sailing" if raw_skill == "Ehp" else raw_skill
        table_match = re.search(r"<table[^>]*>(.*?)</table>", block, re.DOTALL)
        if not table_match:
            continue

        rows = []
        for raw_row in ROW_PATTERN.findall(table_match.group(1))[1:]:
            cells = CELL_PATTERN.findall(raw_row)
            if len(cells) < 4:
                continue

            values = [text_content(cell[2]) for cell in cells]
            try:
                xp = int(values[1].replace(",", ""))
                rate = int(values[2].replace(",", ""))
            except ValueError:
                continue

            # Temple strikes rates which are treated as bonus/zero-time XP.
            rate_attributes = cells[2][1]
            rows.append(
                {
                    "xp": xp,
                    "rate": rate,
                    "method": values[3],
                    "direct": 'class="strike"' not in rate_attributes,
                }
            )

        if rows:
            description = text_content(block[table_match.end() :])
            skills[skill.upper()] = {
                "interpolate": "interpolated rates" in description.lower(),
                "rows": rows,
            }

    return {"lastUpdated": updated, "skills": skills}


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("output", type=Path)
    args = parser.parse_args()

    modes = {}
    for mode, slug in MODES.items():
        url = BASE_URL if not slug else f"{BASE_URL}?ehp={slug}"
        modes[mode] = parse_mode(fetch(url))

    payload = {
        "source": BASE_URL,
        "generated": date.today().isoformat(),
        "modes": modes,
    }
    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.output.write_text(json.dumps(payload, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")


if __name__ == "__main__":
    main()
