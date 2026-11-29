# Cairn opening and starter site

The current beta places Cairn on a prepared pad and brings the player directly into its bunk room. The greenhouse repair, Hana's sample bench, the surface outcrop, the core banks, and the first water station already form a route south of the habitat. Today's arrival recap uses the same story timeline as the [story bible](story-bible.md#32-what-happened-timeline). The structures and camera shots below are the next build.

## Opening sequence

| Scene | What the player sees | What it explains |
|---|---|---|
| Earth to Mars | Mission Control's assignment over a view of the transfer ship approaching Mars, then a short glimpse of the lander. | Earth sent a systems technician to keep Cairn running between crews and learn what the next crew can rely on. The job is scheduled watch duty. |
| Handover | Cargo labels, Cairn under construction in a mission archive, and Hana handing over the systems. A departure light recedes when First Shift leaves for orbit. | Cargo arrived before people. First Shift built the habitat. Hana trained the Keeper during the handover. |
| Storm and recovery | Cairn's windows go dark, a panel alert flashes, and BELL seals the shelter. Cut to the bunk room as the storm clears. | The storm cut solar output, damaged the greenhouse panel, and knocked the main dish offline after the crew left. BELL is local and can still help. |
| First playable shift | The player is standing beside the bunk-room door. BELL hands over one immediate objective. | “Go through the bunk-room door to Ops and check air and power at the Planetary Monitor.” The full checklist remains available. |

The recap cards already carry these story beats. Turn each into a short, captioned in-engine shot once it has a built location. Give the player a Skip recap path to the existing checklist choice. Show it on first arrival and let players replay the recap later from an Ops terminal. Use the existing first-time Landing state so reconnects and multiplayer late joins do not reset a player's progress. Keep all captions and essential controls readable with and without shaders. Keep the first opening short enough that players reach the first action quickly.

## Starter-site route

| Place | Position and use |
|---|---|
| **Bunk room and Ops** | Retain the present spawn and the door into Ops. Add BELL's physical terminal beside the Monitor, a relay console in Ops, and a crew handset near the bunks. Hana's existing greenhouse bench remains the place to read her field notes. Room briefs and Jade identify what the player is looking at. |
| **Cairn lander and salvage apron** | Place a parked cargo lander on the side of the starter pad opposite the main exploration route. It is a landmark the player sees from the habitat, with welded footpads, a short ladder or ramp, and named crates. Build it with an outer silhouette first, then dress the interior. Use it to show which hardware was sent ahead of the crew. |
| **Weather mast and damaged dish** | Give the north-facing Ops view a working mast and visibly damaged main dish. The mast is the local weather landmark. The dish gives a physical reason for the silence from Earth. |
| **South airlock and nearby outcrop** | Preserve the existing straight route to the scoop site. Add scattered angular stones, dust drifts, and a short line of old survey markers without blocking the airlock. |
| **Rover cache and core banks** | Place a small equipment cache or parked survey rover off the south route. Its recorded survey explains where Hana's core coordinates came from and gives the two marked banks a visible connection to the crew who worked there. Keep the existing core and water-station clearances. |

## Build and playtest order

1. Put the mission recap in the current opening screen and verify that starting the checklist works after the recap.
2. Block out the lander apron and north dish sightline. Keep the current interior and south route usable. Add new structures only on fresh terrain or after verifying the placement is clear in existing worlds.
3. Make the approach, handover, and storm shots using those places. Test captions, Skip recap, focus, and the transition back to first-person Ops directions. Avoid retelling the same exposition on control return.
4. Add the rover cache and an optional crew log. Ask a first-time tester to explain who sent them, why the crew is gone, and what to do first. Then have them find the south airlock and outcrop from the habitat without help.

[Current Landing flow](landing-spec.md) · [Dome layout](dome-layout.md) · [First sample return](first-sample-return-quest.md)

## Recap verification

The Linux build passed 568 unit tests and 252 boot checks. A fresh Minecraft client replay advanced through all four recap cards and used the Start checklist button to begin Landing at the bunk-room door. This was a standard rendering run with no shader pack. The camera scenes and new structures remain planned.

[Earth to Mars](../../tools/screenshots/out/20261129-cairn-opening/cairn_earth_to_mars.png) · [First shift at Cairn](../../tools/screenshots/out/20261129-cairn-opening/cairn_first_shift.png)
