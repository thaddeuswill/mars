# Cairn portable core survey

Filing the surface sample now issues a portable drill and the coordinates of two basalt-capped survey banks. The drill collects a sealed core from an intact cap without changing the blocks. Hana's bench records a dry sample and directs the player to the farther bank. An ice core can complete the survey without a dry result. The bench can replace a lost drill and replay the recorded result.

The two early deposits are authored proof sites installed in clear space above the existing terrain. They contain shallow layers of sandstone or ground ice. The result is scoped to that site. The portable drill has no separate power or tube inventory yet. Neither core modifies the Planetary Index or starts station extraction.

The build passed 568 unit tests and 249 boot checks. The new GameTest verified that the surface sample issues the drill, the dry core is consumed without locking the quest, and the second core confirms ice and preserves the outcome through a save round trip.

The Linux Survival client replay uses teleports, level site footprints and a prepatched Greenhouse to keep the capture reproducible. It uses the real bench and drill interactions for both samples.

[Dry result](../../../tools/screenshots/out/20261129-core-survey/dry_core_filed.png) · [Ice confirmed](../../../tools/screenshots/out/20261129-core-survey/ice_core_confirmed.png) · [Replay script](../../../tools/screenshots/first-core-survey.shots)
