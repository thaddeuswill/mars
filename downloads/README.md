# downloads

The current playtest jar of the Mars Terraforming companion mod.

| File | Built from | Verified |
|---|---|---|
| `mars-terraforming-0.4.10-stage3-cairn-livery.jar` | Cairn habitat and field equipment livery | Linux build, 568 unit tests and 256 boot checks. SHA-256 `7e7c89ae1e20d6f0b16380804e4546cf9510cb6c0142baf10f005a18b22f4b58` |
| `mars-terraforming-0.4.9-stage3-station-livery.jar` | Cairn lander station blocks and insignia | Linux build, 568 unit tests and 256 boot checks. SHA-256 `a8198783540a10f7fb383baef7ed2320913424fa9b9b418aa0c0e0747c2b0409` |
| `mars-terraforming-0.4.8-stage3-cargo-lander.jar` | Cairn cargo lander and salvage apron | Linux build, 568 unit tests and 255 boot checks. SHA-256 `2b86e26273a9ec22695c07885e04986414b3bc617431fad4fa713e87e889dcaf` |
| `mars-terraforming-0.4.7-stage3-arrival.jar` | Cairn mission recap and first-shift handoff | Linux build, 568 unit tests and 252 boot checks. SHA-256 `5e2585cc0d7a69cdbf1fe367b85e146b590b445b5784f0e274f896ecc4946722` |
| `mars-terraforming-0.4.6-stage3-field-water.jar` | Local field-water station and first delivery | Linux build, 568 unit tests and 252 boot checks. SHA-256 `4a06822d7be9187f36845318b95d41deb1daeed0d9e65fed8edfea7c3718e0fa` |
| `mars-terraforming-0.4.5-stage3-core-survey.jar` | Portable drill and dry-core recovery | Linux build, 568 unit tests and 249 boot checks. SHA-256 `5ca573a44eee871acc0fa1bb4208d0c354626792aad56ce267cdc6416093d0d1` |
| `mars-terraforming-0.4.4-stage3-sample-return.jar` | Cairn’s playable surface sample loop | Linux build, 568 unit tests and 246 boot checks. SHA-256 `81d83e0e61236755ad35adc257efd1338d4d82769e0d09458b36a313c1ca2d55` |
| `mars-terraforming-0.4.3-stage3-navigation.jar` | Starter-dome room briefs | Linux build, 568 unit tests and 240 boot checks. SHA-256 `dd305faf177a375439369c65f5bad828768692b901e252e55ad8f2c2c4fb8e4c` |
| `mars-terraforming-0.4.2-stage3-integration.jar` | commit `ba8591e` (integrated branch: Landing and dome, life support, dust and storms, terrain, Phase 2 machines, orbital resupply) | `./gradlew spotlessCheck build test --rerun --offline`: 567 unit tests, 0 failures; `runGameTestServer`: `MARS-SELFTEST RESULT PASS passed=240 failed=0` (run by Claude on 2026-11-28). sha256 `fd97bc87018ffe197c82df4363891526c66c242ec02a6e7ed4bce8cca9e8f141` |

Put this one file in your Minecraft `mods` folder (see [INSTALL.md](../INSTALL.md) section 5). It needs NeoForge 21.1.x for Minecraft 1.21.1. Only one Mars jar may be in the `mods` folder: delete older ones.

**Not tested:** loading this jar from a real `mods` folder in the Minecraft Launcher, Windows or macOS, a dedicated server, or real multiplayer. The jar was built and tested from the Gradle development environment on Linux.

The current mod's inner file name from the build is `mars-0.4.10-stage3-cairn-livery.jar`. If NeoForge complains about the file name, rename it back to that.
