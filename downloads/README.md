# downloads

The current playtest jar of the Mars Terraforming companion mod.

| File | Built from | Verified |
|---|---|---|
| `mars-terraforming-0.4.11-stage3-merge.jar` | merge of the Cairn campaign line (`claude/awesome-sagan-tb7mon` at `df0926c`: sample return, core survey, field water, mission explainer, cargo lander, station livery) and the Technical Lead line (`claude/elegant-brown-anu1ci` at `c28fa2f`: audit fixes, Rock Hammer, Assembly Bench, suit air, Field locker); the survey job of the Technical Lead line was dropped in favour of the Cairn sample return | Linux build by Claude on 2026-11-29: `./gradlew spotlessCheck build runGameTestServer --offline --rerun-tasks`: BUILD SUCCESSFUL, 586 unit tests, 0 failures; `MARS-SELFTEST RESULT PASS passed=272 failed=0`. SHA-256 `c6be521981c271e11db8df3a16be8a77cb8202f44cf588e5bff352c75d531ca1` |

Put this one file in your Minecraft `mods` folder (see [INSTALL.md](../INSTALL.md) section 5). It needs NeoForge 21.1.x for Minecraft 1.21.1. Only one Mars jar may be in the `mods` folder: delete older ones.

**Not tested:** loading this jar from a real `mods` folder in the Minecraft Launcher, Windows or macOS, a dedicated server, or real multiplayer. It was built and tested from the Gradle development environment on Linux. Older jars were removed from this folder; they stay in the git history.

The current mod's inner file name from the build is `mars-0.4.11-stage3-merge.jar`. If NeoForge complains about the file name, rename it back to that.
