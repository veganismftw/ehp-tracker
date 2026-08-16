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
  context menu. The primary measurement is selectable from EHP gained,
  EHP/hour, EHP left, XP gained, XP/hour, and XP left. The secondary selector
  offers the same six measurements plus None.
- Adds a cumulative session overlay by right-clicking Total level in the Skills
  tab. It uses the same primary, secondary, icon, progress-bar, and Active-time
  settings as skill overlays. Its progress bar shows fractional account-level
  progress toward the current maximum total level.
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
- Uses RuneLite XP Tracker's login-state behavior for skill and overall timers:
  the optional logout pause is removed when the account returns to the game,
  while world-hop time remains part of the live session. The configurable idle
  period remains independent, and setting it to 0 disables automatic pausing.
- Hides per-skill Active time rows by default; they can be enabled from the
  plugin configuration independently of canvas Active time.
- Mirrors XP Tracker's compact sidebar interaction: left-click a skill card to
  collapse it to its progress bar and small skill icon, and hover anywhere on
  the card to see the current time remaining to the next goal at the session
  XP/hour rate in `h:mm:ss` format.
- Lists every sidebar skill measurement on its own row. Skill canvas overlays
  offer EHP gained, EHP/hour, EHP left, XP gained, XP/hour, and XP left as the
  primary measurement; the secondary selector adds a None option. Their skill
  icons, progress bars, and Active time rows can be hidden independently. The
  canvas width contracts automatically when its icon is hidden or its widest
  measurement is removed, and canvas-setting changes apply immediately.
- Includes an opt-in, entirely offline lifetime summary. It displays an
  estimated total EHP from the bundled rate snapshot, locally reads the
  Account Summary playtime value when the player has chosen to reveal it, and
  calculates estimated lifetime efficiency without transmitting or persisting
  those values. Playtime over 24 hours is displayed as days, hours, and minutes.

## Offline lifetime trial

Enable **Lifetime summary → Show lifetime summary** to display the experimental
sidebar section. The running plugin makes no request to TempleOSRS, EHP.gg,
GitHub, the hiscores, or any other external service.

The trial deliberately labels its values **Est. total EHP** and
**Est. efficiency**. The bundled snapshot currently represents direct rates
and rate breakpoints, but does not yet encode every TempleOSRS BXP and special
calculation rule. It must not be presented as canonical Temple total EHP until
that model is complete and independently validated.

Future TempleOSRS/EHP.gg connectivity is intentionally not implemented in this
trial. The researched local-first, provider-neutral design is documented in
[`docs/PROVIDER_ARCHITECTURE.md`](docs/PROVIDER_ARCHITECTURE.md).

Time played is read from RuneLite's local Account Summary client variable. If
it is unavailable, open Account Summary and reveal Time played. The plugin
respects that display setting and does not save the value.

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
  all six primary and seven secondary canvas choices, including None, on both a
  skill overlay and the Total level overlay. Independently toggle the icon,
  progress bar, and active-time line and verify that each overlay resizes on the
  next frame. Left-click skill cards to test both compact states and hover their
  progress bars to verify `h:mm:ss` time to goal. Set Pause after to 0 and
confirm that activity continues accumulating through a world hop, but pauses
at the login screen when Pause on logout is enabled. Then confirm that the
session resumes correctly after logging back in.

## Plugin Hub readiness

Before submission, capture an in-client screenshot, perform the manual account
matrix above, and submit the repository to the RuneLite Plugin Hub using its
current review process. The publication namespace is
`io.github.veganismftw.templeehptracker`.

Licensed under the BSD 2-Clause License.
