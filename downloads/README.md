# downloads

The current playtest jar of the Mars Terraforming companion mod.

| File | Built from | Verified |
|---|---|---|
| `mars-terraforming-0.4.12-stage3-overlay.jar` | merged main line (Codex's Cairn sample return, core survey, field-water station, cargo lander and livery; rock hammer, assembly bench, suit air, audit fixes, orbital resupply, terrain, water and oxygen machines) plus the shader pressure overlay | Linux build by Claude on 2026-11-29: `./gradlew spotlessCheck build runGameTestServer --rerun-tasks`: 597 unit tests, 0 failures; `MARS-SELFTEST RESULT PASS passed=272 failed=0` (three runs; one earlier run by the overlay agent printed 2 failures in `dust.block_follows_time` and was not reproduced). SHA-256 `a731e4c5f7a7a7db788b6601fa059c02da4bcf921e1efbb084f91b971d303987` |

Put this one file in your Minecraft `mods` folder (see [INSTALL.md](../INSTALL.md) section 5). It needs NeoForge 21.1.x for Minecraft 1.21.1. Only one Mars jar may be in the `mods` folder: delete older ones.

**Not tested:** loading this jar from a real `mods` folder in the Minecraft Launcher, Windows or macOS, a dedicated server, or real multiplayer. It was built and tested from the Gradle development environment on Linux. Older jars were removed from this folder; they stay in the git history.

The current mod's inner file name from the build is `mars-0.4.12-stage3-overlay.jar`. If NeoForge complains about the file name, rename it back to that.
