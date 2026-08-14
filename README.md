# EHP Tracker

[![Build](https://github.com/veganismftw/ehp-tracker/actions/workflows/build.yml/badge.svg)](https://github.com/veganismftw/ehp-tracker/actions/workflows/build.yml)

A RuneLite external plugin that tracks session efficient hours played (EHP)
using the published TempleOSRS skilling rate tables.

## Functionality

- Tracks EHP gained and EHP/hour for the full session and each skill.
- Uses RuneLite's native XP Tracker visual language for skill cards: compact
  two-column statistics, skill-colored level progress, and RuneScape fonts.
- Shows EHP remaining to the next level (or 200M at virtual level 126),
  calculated from the exact current XP and integrated across TempleOSRS rate
  breakpoints.
- Adds per-skill canvas overlays from either a tracker card or the skill-tab
  context menu. The primary and secondary measurements are independently
  selectable from EHP gained, EHP/hour, and EHP left; level progress and active
  time can each be shown or hidden.
- Adds a cumulative session overlay by right-clicking Total level in the Skills
  tab. It shows total EHP gained, total EHP/hour, and optional Active time.
- Displays EHP values to two decimal places in both the sidebar and canvas
  overlays.
- Optionally shows XP gained and XP/hour alongside EHP.
- Defaults to native account detection through RuneLite's server-backed
  `Varbits.ACCOUNT_TYPE` value.
- Maps iron, hardcore iron, and all group-iron variants to the TempleOSRS Iron
  table; maps ultimate iron to the TempleOSRS UIM table; and recognizes
  combat-level 3 normal accounts.
- Supports explicit Main, Iron, UIM, Level 3, F2P, F2P Iron, and F2P Level 3
  overrides. F2P is intentionally explicit because a current F2P world does
  not prove that an account belongs to Temple's F2P category.
- Includes a dedicated **Rates** view with game-mode and icon-bearing skill
  selectors. The selected skill shows the exact current level and XP used for
  the lookup, a read-only TempleOSRS XP/hour rate, the published method, and an
  editable persistent custom XP/hour override.
- Integrates EHP across rate breakpoints instead of applying only the current
  rate to the entire session. TempleOSRS tables marked as interpolated are
  integrated as linearly changing rates.
- Honors TempleOSRS's struck/zero-time rate rows and displays skills without a
  direct published rate as such. A custom rate can enable any skill.
- Pauses skill and overall timers after a configurable idle period and,
  optionally, on logout. Setting the idle period to 0 disables automatic
  pausing.
- Hides per-skill Active time rows by default; they can be enabled from the
  plugin configuration independently of canvas Active time.

## Rate data

The plugin makes no third-party network calls at runtime. Rates are bundled in
`src/main/resources/temple-rates.json`, generated from TempleOSRS's official EHP
pages with:

```sh
python3 scripts/fetch_temple_rates.py src/main/resources/temple-rates.json
```

The generator is a maintainer tool and should be reviewed whenever TempleOSRS
changes the page format or EHP semantics. TempleOSRS is the source of the rate
tables; this plugin is not affiliated with TempleOSRS.

The plugin does not transmit or persist character names, account hashes, XP,
or session activity. The account hash and account-type varbit are used only in
memory to detect account changes and select the applicable rate table.

## Build and test

This project targets Java 11 and follows RuneLite's external-plugin template.

```sh
./gradlew clean test
./gradlew run
```

For an in-client check, log into each supported account type, verify the mode
shown in the sidebar and Rates selector, gain XP across at least one TempleOSRS
rate breakpoint, exercise edit/clear/reset for several custom skill rates, and
toggle EHP canvas overlays from both a tracker card and the skill tab. Verify
both canvas measurement selectors, add and remove the Total level overlay, and
independently toggle the progress bar and active-time line. Set Pause after to
0 and confirm that activity continues accumulating until logout or a manual
reset.

## Plugin Hub readiness

Before submission, capture an in-client screenshot, perform the manual account
matrix above, and submit the repository to the RuneLite Plugin Hub using its
current review process. The publication namespace is
`io.github.veganismftw.templeehptracker`.

Licensed under the BSD 2-Clause License.
