# First sample return at Cairn

The Keeper's first trip outside starts after Landing and the greenhouse repair. BELL asks the Keeper to bring home a surface sample for Hana before attempting a longer survey. Dome Stable remains a separate habitat milestone. The first sample is evidence for a new assignment and leaves every Planetary Index value unchanged.

## First EVA

1. **Check supplies in Ops.** BELL directs the Keeper to the Planetary Monitor to check air, water, and power. The mission issues the field kit when Hana requests the sample. The kit consists of an issued short-trip suit with a standard tank, a charged scanner, a hand scoop, and a small sample pouch with a labeled container. Check and refill the suit at the Suit Room dock before going outside.
2. **Find the surface station.** BELL points out the Home Airlock and a nearby pair of dark basalt outcrops. A short-range radio can repeat the route. The scanner sweeps for the surface material or a rover survey marker. For the Scannable prototype, the issued block module is preconfigured and locked to vesicular basalt. The player sees which outcrop matches and decides where to collect.
3. **Scoop loose material.** The player takes loose regolith beside the outcrop. Record the material, site, and collection sol in the sample. The scanner highlight is a navigation clue. The sample is the evidence that travels back to Cairn.
4. **Return to Hana's bench.** A suit-air warning prompts the player to turn back while they still have a reserve. The Keeper carries the sample into the repaired Greenhouse. Hana reads the surface result and points out a second survey site, a shaded bank on the old rover route. The result leaves the presence of underground ice unresolved.
5. **Prepare a second EVA.** Hana authorizes a portable core drill and core tube for the shaded bank. The player drills only after choosing a spot and returns the intact core for analysis. Finding ice gives the team a reason to place a field station at that site. A dry core gives the player another site to investigate.

## Player-facing copy

- **BELL at the Suit Room:** “Check your air before you leave. The scanner is set for dark basalt. Find an outcrop and scoop the loose soil beside it.”
- **Objective after collection:** “Bring the labeled sample to Hana’s bench in the Greenhouse.”
- **Hana at the bench:** “That tells me what’s on the surface. The rover logged a colder spot farther along the bank. Take a core there and we can see what’s below.”

## Playable surface leg

Finish or skip Landing, patch the Greenhouse crack, and right-click Hana's Sample Bench in the Greenhouse. Take the issued hand scoop through the south airlock to the dark rock and right-click the loose soil beside it. Bring the sample back and right-click the bench to file it and read Hana’s saved note. If you lose the scoop, return to the bench for a replacement. The bench records completion for each player and can repeat the note. The note identifies the next core site for a later build.

The bench and outcrop are placed only in clear space at Cairn. Scannable remains an optional navigation aid. The bench, scoop, and sample work in the base beta.

## Playable core leg

File the surface sample to receive the portable drill and the two survey positions. Use the drill on an intact basalt cap. It returns a sealed, site-labeled core. The bench reads the layer beneath the cap. Filing the dry core gives a precise lead to the farther bank; filing the ice core first can also complete the survey. The bench can replace a lost drill before confirmation and replay the result after completion.

The two deposits are authored test banks placed in clear space above existing terrain. The near cap covers sandstone and the far cap covers ground ice. The drill preserves the blocks and stores the collected layer with its site and planet. The first build has a replaceable drill with no separate battery or tube inventory. Confirmation ends the core quest. Water-station construction and suit reserve management remain later milestones.

## Scanner prototype scope

The replay script sets up a controlled site near Cairn, issues a charged scanner with a locked basalt module, and switches to Survival for the scan. A buried ice target is present in the same scene for comparison. Coordinates, charge, and target choice are playtest values. The wider kit and suit stock and refill remain pending. The playable surface leg uses the bench-issued scoop. A missing or discharged scanner must leave the surface station reachable by following the visible rocks and BELL's directions. The kit and quest should work without Scannable through that route.

[Replay script](../../tools/screenshots/first-eva-surface-scan.shots) · [Previous basalt and ice comparison](../../mods-recommended/trials/README.md#scannable-survey-result)

## Survival verification

The pinned Scannable build ran with Architectury API on NeoForge 21.1.267. In Survival, holding the scanner highlighted both planted surface basalt blocks. The buried ice stayed unmarked. The saved player inventory recorded the locked module and a charge change from 5,000 to 4,900 after one completed scan. This run used a command-issued kit and did not exercise module retargeting or the refill dock.

[Survival scan screenshot](../../tools/screenshots/out/20261129-first-eva/first_eva_surface_scan.png)
