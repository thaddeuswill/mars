# Cairn cargo lander and salvage apron

The owner asked for a professional-looking starter build and parallel review. Mod Research built the pure geometry. The Technical Lead connected it to first arrival and checked placement safety. The Instructional Designer reviewed the route and story continuity. The Producer scoped the structure and camera acceptance checks. Codex integrated the work and ran game verification.

The parked cargo craft has a tapered light hull, a dark engine bay with underbody clearance, four braced footpads, a weathered copper frame, orange cargo markings, and a small offset antenna. A ramp and lit exterior apron lead to the named Cairn Salvage crate. The crate is empty scenery for now. The hatch is visibly sealed and the ship's interior remains a later build.

The freighter is one of the uncrewed cargo craft that carried equipment to Cairn before First Shift. The Keeper and the departing crew used separate vehicles. The east solar apron and the south airlock, outcrop, core sites, and water-station route remain outside its footprint.

The installer runs when Cairn is first placed on generated terrain. It tries the north apron, then a west fallback. It verifies sturdy ground and a clear envelope before writing blocks, and can leave both sites empty if obstructed. Existing starter domes are not retrofitted.

The build passed 568 unit tests and 255 boot checks. The placement GameTest verified that an obstruction causes zero writes, all 423 template cells place on supported terrain, and the second attempt leaves the existing ship intact. In-game images are captured from a fresh generated world. The camera replay teleports between viewpoints.

The client run used the default renderer and confirmed that the Cairn Salvage crate opens with its name visible.

- [Approach from the habitat](../../../tools/screenshots/out/20261129-cairn-lander/cairn_lander_approach.png)
- [Loading ramp and apron](../../../tools/screenshots/out/20261129-cairn-lander/cairn_lander_ramp.png)
- [Cairn Salvage crate](../../../tools/screenshots/out/20261129-cairn-lander/cairn_lander_salvage.png)
