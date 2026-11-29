# downloads

The current playtest jar of the Mars Terraforming companion mod.

| File | Built from | Verified |
|---|---|---|
| `mars-terraforming-0.4.6-stage3-survey-s3.jar` | integrated main line plus the audit fixes plus the first sample-return loop so far (S1 to S3: field kit, suit air, scoop and tubes, survey sample, Hana's sample bench, Site A) | Linux build by Claude on 2026-11-29: `./gradlew spotlessCheck build runGameTestServer --rerun-tasks`: 628 unit tests, 0 failures; `MARS-SELFTEST RESULT PASS passed=287 failed=0`. SHA-256 `22d41008584bf5d59ed2076d2a2a1e6a20ceecb9176f34b5b32a073fc78337e5` |

Put this one file in your Minecraft `mods` folder (see [INSTALL.md](../INSTALL.md) section 5). It needs NeoForge 21.1.x for Minecraft 1.21.1. Only one Mars jar may be in the `mods` folder: delete older ones.

**Not tested:** loading this jar from a real `mods` folder in the Minecraft Launcher, Windows or macOS, a dedicated server, or real multiplayer. It was built and tested from the Gradle development environment on Linux. Older jars were removed from this folder; they stay in the git history.

The mod's inner file name from the build is `mars-0.4.6-stage3-survey-s3.jar`. If NeoForge complains about the file name, rename it back to that.
