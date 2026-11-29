# Recommended optional mods

These are **optional**. The Mars Terraforming jar works without them. They are listed and pinned here, but the third-party files are **not stored in this repository** (their licences differ, and some forbid redistribution; see `docs/tech/mod-licenses.md` and `docs/tech/optional-mods-and-shaders.md`). Download them from the links or with the helper script.

| What | Version (pinned) | Goes in | Licence | Link |
|---|---|---|---|---|
| **Sodium** (faster graphics, needed by Iris) | 0.8.13 (release) | `mods` | PolyForm Shield 1.0.0 | <https://modrinth.com/mod/sodium> |
| **Iris Shaders** (loads shader packs) | 1.8.14-beta.1 for NeoForge 1.21.1 (flagged release) | `mods` | LGPL-3.0-only | <https://modrinth.com/mod/iris> |
| **EMI** (recipe viewer; handy for machine recipes) | 1.1.24 | `mods` | see its Modrinth page | <https://modrinth.com/mod/emi> |
| **Complementary Shaders: Reimagined** (shader pack) | r5.10 | `shaderpacks` | Complementary License Agreement 1.8 | <https://modrinth.com/shader/complementary-reimagined> |
| **Jade** (hover over a block to see what it is; uses our block names such as Water Reclaimer, Oxygen Tank) | 15.10.6 | `mods` | CC-BY-NC-SA-4.0 | <https://modrinth.com/mod/jade> |
| **Xaero's Minimap** (waypoints outside the dome, e.g. Home Airlock, Solar Array) | 26.6.0 | `mods` | All Rights Reserved | <https://modrinth.com/mod/xaeros-minimap> |
| **Xaero's World Map** (pairs with the minimap) | 1.47.0 | `mods` | All Rights Reserved | <https://modrinth.com/mod/xaeros-world-map> |

Fallback if the newest Iris and Sodium pair misbehaves: **Iris 1.8.12** with **Sodium 0.6.13**.

## One-command install

You need Python 3.8 or newer and an internet connection.

```bash
python3 tools/install-recommended-mods.py             # all optional items into your Minecraft folder
python3 tools/install-recommended-mods.py --group visuals   # Sodium, Iris and the shader pack only
python3 tools/install-recommended-mods.py --group navigation # Jade and both Xaero maps
python3 tools/install-recommended-mods.py --group helpers    # EMI only
python3 tools/install-recommended-mods.py --dry-run          # show what would be downloaded
python3 tools/install-recommended-mods.py --minecraft-dir "/path/to/.minecraft"
```

The script reads `manifest.json`, asks the Modrinth API for each pinned version, downloads the file, checks its sha512 against Modrinth's, and saves mods into `mods` and the shader pack into `shaderpacks`. It never runs any downloaded file. On Windows use `py` instead of `python3`.

## What has and has not been checked

- **Checked (2026-11-28):** the pinned version names, file names and sizes exist on Modrinth for Minecraft 1.21.1 and NeoForge. The installer ran for real on Linux into a scratch folder: all four original files and the three navigation jars downloaded and **their sha512 hashes matched Modrinth's**. Licences are from `docs/tech/optional-mods-and-shaders.md`.
- **Not checked:** the script on Windows or macOS, how the Mars sky and fog look under shaders. You are the first tester. Report what you see.

On Linux, Jade and both Xaero mods loaded together in the Mars development client. Jade identified a Mars hull door and the minimap displayed the planet.

## Finding your way (why Jade and the Xaero maps)

- **Jade** answers "what is this block?" when you look at it, so the dome needs no signs.
- **Xaero's Minimap and World Map** answer "where am I outside?". Add a waypoint for the Home Airlock first, then the Solar Array and the first sample site as the Landing checklist sends you there. Use the NeoForge 1.21.1 builds.
- **Which room am I in?** The starter dome briefly names the room above the hotbar as you enter.
- The quest list is the Landing checklist and journal that are already in the game. FTB Quests was considered and rejected earlier (owner decision: custom journal).

## Expedition trials

See the [optional test profiles](trials/README.md) for handheld scanning, cargo, co-op radio, industrial drilling, and EVA suits.
