# Cairn opening and starter site

The current beta places Cairn on a prepared pad and brings the player directly into its bunk room. The greenhouse repair, Hana's sample bench, the surface outcrop, the core banks, and the first water station already form a route south of the habitat. Today's arrival recap uses the same story timeline as the [story bible](story-bible.md#32-what-happened-timeline). The first exterior of the cargo lander and its apron is built. The in-engine recap follows once its locations are ready to film.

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
| **Cargo lander and access apron** | Place a parked, uncrewed cargo lander away from the south exploration route and the north mast and dish sightline. Give it a clearly marked route from Cairn, a stable apron, visible landing struts, and a walkable ramp to labeled cargo. Its freight and wear show what Earth sent before First Shift arrived. Salvage can remain optional. |
| **Weather mast and damaged dish** | Give the north-facing Ops view a working mast and visibly damaged main dish. The mast is the local weather landmark. The dish gives a physical reason for the silence from Earth. |
| **South airlock and nearby outcrop** | Preserve the existing straight route to the scoop site. Add scattered angular stones, dust drifts, and a short line of old survey markers without blocking the airlock. |
| **Rover cache and core banks** | Place a small equipment cache or parked survey rover off the south route. Its recorded survey explains where Hana's core coordinates came from and gives the two marked banks a visible connection to the crew who worked there. Keep the existing core and water-station clearances. |

## Cargo lander milestone

The cargo ship uses the same ceramic panels, windows and lamps as Cairn. Dark station frames and treads, amber safety panels and freight markings distinguish the ship from the habitat. The fictional station badge depicts an orbital path around a red Mars disk. It appears on both flanks and over the cargo hatch. The habitat carries the same insignia at Ops and the south airlock. Amber identifies the exit, violet identifies Hana’s sample bench, and blue identifies the field-water module.

The lander should read as a purpose-built freight vehicle from normal standing height. Show a braced deck, wide-set legs and footpads, a stowed or inert descent stage, and a recessed cargo bay. Use a restrained industrial palette with one repeated cargo marking and clear floor/edge contrast. Group crates by function, with readable markings where the player stands at the bay. Make the silhouette distinct from the habitat and damaged dish. Match signage and Jade names along the junction back to the `Airlock · Surface Exit`. Cargo labels can name spares or instrument cases. Only label a crate as openable or salvageable if it works in the milestone.

### Placement and access acceptance

- From the habitat exterior, a player sees the lander or follows a visible marker from the main path. The apron sits on level support, with no floating pads, intersecting terrain, or blocks in the habitat, south route, core banks, or station clearances.
- A fresh Survival player can walk from the habitat to the apron, up to the cargo bay and back with ordinary movement. Check step height, head clearance, ramp edges, exposed deck drops and the return path. Use low edges or rails wherever a missed step would cause a fall. Finish with a walk from the south airlock to the sample outcrop to confirm that route is still open.
- Preserve existing player builds. Place the new structure with fresh terrain, or only when a placement check confirms an existing site is clear. Revisit a saved world and confirm the structure appears at most once and leaves already placed blocks intact. If a route exits the habitat, apply the current EVA rules. The apron and cargo bay must not suggest a sealed room or extend the habitat's air supply.
- Inspect real-client captures at gameplay distance and from standing height. Labels, ramp direction and deck edges should read in both standard light and dusk under the default renderer. Record the world seed, coordinates, build and rendering profile.

### Camera and replay plan

| Shot | Framing | What to check |
|---|---|---|
| Starter-site establishing view | Habitat eye height with Cairn, the apron and the full landed silhouette in frame. | Lander reads as distinct freight hardware, and the way onto the apron is visible. |
| Cargo approach | Approach at player height, then hold at the foot of the ramp and again inside the bay. | Feet have a continuous route, edges read, and a label can be read at normal interaction distance. |
| Route and clearance | Rear or side three-quarter view, then a south-airlock view toward the outcrop. | Pads meet terrain, deck clearance holds, and story scenery leaves the exploration path open. |
| Mission recap | Transfer shot, archive shot showing pre-crew cargo or construction, Hana handover, departure, storm, and a return to the existing bunk-room start. | The archive distinguishes the parked cargo lander from the Keeper's arrival vehicle and First Shift's departure craft. Caption chronology stays intact. |

Capture the walkthrough in Survival. A free camera may document structure clearance or provide archive shots. Keep the opening camera out of collision and avoid quick turns, flashing or abrupt horizon changes. Keep Skip recap available during the sequence and captions usable with the default renderer. Test start, skip, reconnect and replay from Ops when replay ships. Each path should hand back to first-person control and keep the current Landing objective and progress.

## Build and playtest order

1. Use the existing text recap and checklist as the working opening.
2. Verify the lander silhouette and walkable exterior apron. The closed cargo hatch marks the limit of this build. Inspect the exterior approach, and keep the dish, south route and starting interior clear.
3. Build the recap shots from verified locations. Test captions, focus, skip and the first-person transition. Preserve the existing order from cargo arrival to First Shift construction, Hana's handover, departure, storm and the bunk-room recovery.
4. Add the optional rover cache and crew log. Ask a first-time tester to explain who sent them, why the crew is gone and what to do first. Then have them find the south airlock and outcrop from the habitat without help.

[Current Landing flow](landing-spec.md) · [Dome layout](dome-layout.md) · [First sample return](first-sample-return-quest.md)

## Recap verification

The Linux build passed 568 unit tests and 252 boot checks. A fresh Minecraft client replay advanced through all four recap cards and used the Start checklist button to begin Landing at the bunk-room door. This was a standard rendering run with no shader pack. The camera scenes remain planned.

[Earth to Mars](../../tools/screenshots/out/20261129-cairn-opening/cairn_earth_to_mars.png) · [First shift at Cairn](../../tools/screenshots/out/20261129-cairn-opening/cairn_first_shift.png)
