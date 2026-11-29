# downloads

The current playtest jar of the Mars Terraforming mod.

| File | Built from | Verified |
|---|---|---|
| `mars-terraforming-0.4.4-stage3-blockers.jar` | integrated main line plus the audit fixes (rock hammer and assembly bench so a new player can mine and build, one journal surface, once-per-planet gate caches, Dome air/water labels, dead server options removed) | Linux build by Claude on 2026-11-29: `./gradlew spotlessCheck build runGameTestServer --rerun-tasks`: 576 unit tests, 0 failures; `MARS-SELFTEST RESULT PASS passed=248 failed=0`. SHA-256 `34d20f46f3b72119acfc87f20f7a618d431d75c151e582139466fa32bc22efa5` |

Put this one file in your Minecraft `mods` folder (see [INSTALL.md](../INSTALL.md) section 5). It needs NeoForge 21.1.x for Minecraft 1.21.1. Only one Mars jar may be in the `mods` folder: delete older ones.

**Not tested:** loading this jar from a real `mods` folder in the Minecraft Launcher, Windows or macOS, a dedicated server, or real multiplayer. It was built and tested from the Gradle development environment on Linux. Older jars (0.4.2 and 0.4.3) were removed from this folder; they stay in the git history.

The mod's inner file name from the build is `mars-0.4.4-stage3-blockers.jar`. If NeoForge complains about the file name, rename it back to that.
