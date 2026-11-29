# Sample return: build spec (first Cairn quest loop)

> **Merge note 2026-11-29:** the Cairn line built its own sample return (`mars.sample.SampleReturn`) and the merged line kept it. Sections 2.3 (suit air) and 2.4 (Field locker, air only now) stand. Slices S1 (quest core), S3 (sample item, bench, Site A, result card) and the kit of 2.4 were built and then removed in the merge; the text below is the design of the removed build and a source for later chapters, not a description of the game. See `docs/team/reports/2026-11-29-technical-lead-branch-merge-2.md`.

**Owner:** Lead Game Designer · **Written:** 2026-11-29 · **Status:** BUILD SPEC v1 for the Technical Lead. Nothing here is built or played. Owner acceptance of the loop is recorded in `BACKLOG.md` (Cairn campaign); the rules below that are marked "owner call" are proposals.
**Builds on:** `first-sample-return-quest.md` (the story beats), `cairn-campaign-pacing.md` (chapter 2 budget), `cairn-resource-progression.md`, `docs/science/field-tools.md`, `world-and-blocks.md` 0.2 (5a to 5c), `report-to-orbit.md`, `recipe-inputs-ruling.md`, `monitor-pages.md`, audit decisions D-1 to D-8 (`docs/team/reports/2026-11-29-audit-recheck.md`), `ARCHITECTURE.md` 2.22 (Landing).
**Serves:** C3 (read data to decide), B1 (cause and effect), A1/A5 (surface material), D2 (planet as a whole, via the next assignment). **Pillars:** the planet is the quest log; pressure, not grind; compact before wide. **Two goals:** instructional value (sample, label, evidence, decision) and market appeal (a first trip out, a drill, a find).
**Marks:** INVENTED = our number or item. NOT VERIFIED = not checked. REAL = source named (NTRS ids are from `field-tools.md`, VERIFIED there; I did not reopen them). Game design = a story device.
**Hard rules kept:** no new Planetary Index parameter, no Index change from the quest (the sample is evidence, not progress); never hard-block (every loss has a free re-issue); physical thresholds untouched; local anonymous logging only.

---

## 0. Decisions in one table

| # | Decision | Choice | Why (short) |
|---|---|---|---|
| Q-1 | Where quest state lives | **Per planet** (`SurveyData`, saved data on the planet level, like `mars_start_dome`). Per-player parts: kit issued flag, suit-air counter, items in the inventory | Global progress per planet is a settled pillar; groups of 3 to 5 share one result. Avoids a `PlanetState` schema bump (now 8) and keeps the Index sim untouched |
| Q-2 | Hana is a recorded voice | "Hana asks" and "Hana's bench" are **recorded notes and a bench log**, not a live NPC | Story bible: the First Shift crew has left; no NPC questlines. See conflict C-1 in section 11 |
| Q-3 | Suit air | A new tiny **per-player counter** (`mars.suitair`, pure), not an Index parameter, not the dome O2 store | Suits are not built (`landing.json` `suits_built:false`). The counter works without a suit item |
| Q-4 | Sample as an item | Two items: empty `mars:sample_tube` (stacks 16) and filled `mars:sample` (stacks 1, data component) | Max stack differs per item; simpler than a component-driven stack size |
| Q-5 | Analysis | One block, `mars:sample_bench`, in the Greenhouse; consumes the sample, writes the record to `SurveyData`, opens a result card | One place to teach "label, analyse, decide" (C3) |
| Q-6 | Tool power | Held tool battery pack (`mars:tool_battery`) for the core drill; machines stay on the grid | Owner decision accepted (tools use a held battery, machines the grid) |
| Q-7 | Journal | Results are written as entries in the **J screen journal** (`pack/data/mars/story/journal/`), not the Landing book | D-5: one journal, the J screen is the reading surface |

---

## 1. Quest state machine

### 1.1 Storage and shape

- **Pure model** `mars.quest`: `QuestDef` (record from JSON), `QuestStep` (enum), `QuestState` (planet: current step, attempt count, recorded results, site flags), `QuestRules` (`next(state, event) -> state`, never throws, ignores out-of-order events). No Minecraft imports. Add `mars.quest..`, `mars.sample..`, `mars.suitair..` to the ArchUnit pure list in `ArchitectureTest`.
- **Minecraft glue** `mars.story.quest` (`QuestService`, `SurveyData`, `QuestCommands`, `QuestPayloads`). Events come from NeoForge handlers and from `LandingEvent`.
- **Per planet:** `QuestState`. Any Keeper's action advances it; the collector's Keeper number (never a name) is stored with each record. Once a step is DONE it latches (like a gate): reloading, dying, or another player acting never moves it back.
- **Per player:** `KitLedger` (kit issued at sol N, re-issue count), `SuitAir` counter (seconds left), nothing else. Stored in the player's persistent data. Kits are per player so a group of 5 each get a kit; the result is shared.
- Step status values follow `LandingState`: `PENDING / ACTIVE / DONE / AUTO / SKIPPED`. A step is AUTO when its fact was already true when it became active (for example the player is already outside).
- Order is strict from step 5 on (a bench result needs a sample). Steps 2 to 4 may happen in any order (grab kit, walk out, scoop).

### 1.2 The eight steps (this is the player-facing list)

| # | Step id | Player-facing line (<=12 words) | Detected by (Minecraft terms) | Latches when |
|---|---|---|---|---|
| 1 | `ask` | "Hana left a note. Read it at the Field locker." | `LandingEvent landing.done` (any player on the planet) plus `request_delay_s` (30 s INVENTED); optional data flag `requires_greenhouse_repair` (false until a repair state exists) | Player right-clicks the Field locker block (`RightClickBlock`) or any player opens the note via the Monitor Goals line |
| 2 | `kit` | "Take the field kit and check your suit air." | Inventory scan once a second (same pass as Landing): player holds `mars:sample_scoop`, `mars:rock_hammer`, 1+ `mars:sample_tube` | Kit present in any player's inventory (kit is issued at step 1; see section 2) |
| 3 | `site_a` | "Walk to the dark rocks. Beacon: Site A." | Player position within `radius` (12 blocks INVENTED) of the Site A marker in `quests/first_sample.json`, outside the dome box (reuse Landing step 7 outside test: more than 2 blocks outside the dome's box) | First arrival |
| 4 | `scoop` | "Scoop loose soil next to the rocks." | `SampleCollectedEvent(player, material, site)` posted by the scoop use (section 3). Material must be `regolith_beside_basalt` for the quest; a second sample (`basalt_chip`) is optional and recorded | First `regolith_beside_basalt` sample exists |
| 5 | `bench_a` | "Bring the sample to Hana's bench." | `RightClickBlock` on `mars:sample_bench` while holding a `mars:sample`; the bench consumes it and posts `SampleAnalysedEvent` | Analysis recorded in `SurveyData` (surface result). Core kit issued here |
| 6 | `site_b` | "Pick a spot on the cold bank. Take a core." | Player within `radius` of the Site B zone (`mars:survey/site_b`, a zone of radius 40, see 3.4), holds `mars:core_drill` and a `mars:battery_pack` with charge | Arrival in zone |
| 7 | `core` | "Hold the drill steady until the tube fills." | `SampleCollectedEvent(player, material in {ice_core, dry_core}, site)` | A core item exists (a dry core still latches this step) |
| 8 | `bench_b` | "Bring the core to the bench." | Bench consumes the core item, `SampleAnalysedEvent` | Core result recorded. Outcome `ice` -> quest DONE and next assignment (section 6). Outcome `dry` -> loop (1.3) |

### 1.3 The dry-core loop (never hard-blocked)

- A `dry` core analysed at step 8 stores the layers, reveals the next candidate marker (Site B2, the old rover track), sets `attempt = 2`, and returns the state to step 6 (ACTIVE) with `attempt` shown on the Goals line ("Core 2 of up to 3").
- After **two** dry cores the third attempt is guided: the bench card places an exact marker flag on the ice patch ("the rover log shows a cold spot here"). A third core at the flagged marker always returns `ice`. Cost of two misses: about 10 to 14 minutes (section 10). This keeps C3 (use evidence to choose) and removes any dead end.
- Core tubes: the kit holds 3 (INVENTED). A used tube is consumed. Free re-issue at the Field locker (2.4).

### 1.4 Skips, admin and tests

- `/mars quest status|skip_step|reset|set <step>` (operators for `set` and `reset`; any player for `status`). Skipping step N records SKIPPED and grants the items of that step so the player is never stuck (for example skipping step 5 still unlocks the core kit).
- Boot-check helpers: the quest service exposes `QuestService.apply(planet, event)` so tests post events directly.

---

## 2. The field kit

### 2.1 Items and ids (all registered in a new `mars.machines.field` area or beside `RockHammerItem`)

| Id | Name | Stack | What it does | Real reference | Status |
|---|---|---|---|---|---|
| `mars:rock_hammer` | Rock Hammer | 1 | **Stays as built (D-1).** 120 uses, stone tier, mines the six `needs_stone_tool` blocks. New: right-click on a rock block with a tube in the inventory makes a `basalt_chip` / `duricrust_chip` sample (3.2), costs 1 use | Apollo geology hammer, NTRS 20110007961 (VERIFIED in `field-tools.md`) | built; add interaction |
| `mars:sample_scoop` | Sampling Scoop | 1 | Right-click loose block with a tube in the inventory fills it (3.2). 60 uses (INVENTED). Does not break the block | Apollo scoop and Phoenix/Curiosity scoop, NTRS 20110007961, 20150014801 (VERIFIED in `field-tools.md`) | new |
| `mars:sample_tube` | Sample Tube | 16 | Empty. Becomes `mars:sample` when filled. A short tooltip line: "Label it, seal it, bring it home." | Perseverance sealed tubes, NTRS 20210007841; Apollo bags and catalogue, NTRS 20240009312 (VERIFIED in `field-tools.md`) | new |
| `mars:sample` | Sample | 1 | The filled tube; carries the `mars:sample` data component (section 3) | same | new |
| `mars:core_drill` | Core Drill | 1 | Issued at step 5. Section 5 | Perseverance coring drill (science.nasa.gov rover-components, VERIFIED in `field-tools.md`); Artemis ALD, a battery hand drill "held by a single switch", NTRS 20210013587 (VERIFIED) | new |
| `mars:core_tube` | Core Tube | 16 | Empty core container; becomes a `mars:sample` with material `ice_core` or `dry_core` | Perseverance titanium tubes, NTRS 20210007841 | new |
| `mars:battery_pack` | Tool Battery | 1 | Charge 0 to 100 (component `mars:charge`). Recharge at the Suit Room dock (5.4). Not a grid machine | A battery hand tool; the ISS pistol-grip tool runs on a battery, NTRS 19960025621 (VERIFIED in `field-tools.md`) | new |
| `mars:field_locker` | Field locker | n/a | A block (reuse the stowage crate model, name changed) in the Suit Room; hands out the kit; re-issue point | Game design | new block, or `StarterDome` places the existing stowage crate with a name and a tag |

Not in S1 to S4: hand lens, rake, ice drill, XRF (field-tools 12-tool list; the three `Cut first` tools stay cut). The ice drill is an S5 option (5.6).
The hand lens is a free optional item for the bench ("look closer" line); owner call, skip if scope is tight.

### 2.2 Kit contents and when BELL issues it

| Moment | What is issued | Where | Text (BELL, <=14 words each) |
|---|---|---|---|
| Step 1 latches (Hana's note read at the Field locker) | **Field kit:** 1 `rock_hammer` (if none in inventory), 1 `sample_scoop`, 4 `sample_tube`, 1 suit-air bind (no item, see 2.3). One kit per player per planet | Straight into the inventory; overflow drops at the player's feet (never refused) | "Kit ready. Check your suit air. Dark rocks are marked on your map." |
| Step 5 latches (bench result A) | **Core kit:** 1 `core_drill`, 3 `core_tube`, 1 `battery_pack` charged to 100 | Inventory; Hana's bench note mentions it | "Hana left a drill for the bank. Charge: full." |

The audit decision D-1 puts the **rock hammer in the Lander stock** (the Landing chest). The kit **does not duplicate** it: BELL issues a hammer only if the player has none and the Lander stock was already taken.

### 2.3 Short-trip suit air (tiny counter, no Index parameter)

- **Model:** `mars.suitair.SuitAir` (pure): `secondsLeft` (int), `capacity`, `tick(outside, dt)`, `refill()`. Per player in persistent data. Counts down only while **outside** (more than 2 blocks outside the dome box, the same test as Landing step 7). Refill at the Suit Room dock (the dome's wall tank point, `suitRefillFree` true): the player right-clicks the dock block or any `mars:o2_tank` in the Suit Room; takes 3 s. Needs a non-empty dome O2 store (existing `suitRefillFree` rule: "needs a non-empty wall tank"). It does not draw down the dome's O2 (INVENTED simplification, labelled; owner call: a refill could cost 1 unit of dome O2).
- **Link to existing numbers:** `life_support.json` holds `suitO2Tier1` 6 and `suitO2Tier2` 10 (tier 2 after Dome stable). Define one suit unit = 60 s outside (INVENTED). So tier 1 gives **360 s (6 min)**, tier 2 gives **600 s (10 min)**. This reads the existing numbers and does not add a parameter. **Conflict C-2:** `landing-spec.md` L7 mentions a "17-minute number"; I did not find its source in the files I read. Technical Lead to check that tier-1 = 6 units does not contradict it.
- **Real reference:** none for the numbers. Real suit consumables (hours, reserve policy): **NOT VERIFIED here**; SME to give one line before the journal prints any real claim. The game says "game rule" in the tooltip.
- **Warnings (data in `suit_air.json`, all INVENTED):**
  - Walking speed used for the walk-home time: 4.3 blocks/s (the usual Minecraft walking speed; NOT VERIFIED in this repository).
  - `home_time = distance_to_nearest_home_airlock / 4.3`.
  - **Warn 1 (yellow-orange, shape: triangle):** when `secondsLeft <= 1.5 * home_time + 90`. Text: "Turn back soon. Air for the walk home, plus a little extra."
  - **Warn 2 (alarm colour plus two-bar icon):** when `secondsLeft <= home_time + 45`. Text: "Turn back now."
  - **Reserve:** the last 45 s plus `home_time` is the reserve. The HUD bar marks the reserve line (a tick on the bar), so the line is a shape, not only colour.
  - A warning repeats once, then waits 30 s. No sound-only signal (a sound plus text plus bar).
- **At 0 (soft failure, never hard-block, nothing lost):** "Suit air empty. Emergency recall." The player is moved to the outer Home Airlock door (the same teleport target as Blackout, `mars.planets.BlackoutEvents` shelter spawn is the existing target; use the airlock for this trip instead, owner call), slowness for 10 s, suit refilled to 1 unit (60 s). Items kept. A journal line explains: "Out of air is a plan failure, not a punishment."
- **HUD:** a thin bar under the Landing checklist panel position, shown only outside the dome or while a warning is active. Landing's panel layer is the model (`LandingClient`). Number of seconds shown.
- **Walk-home rule check (design walk):** Site A at about 120 blocks: home_time 28 s, warning 1 at air below 132 s. A player who scoops quickly never sees a warning; a player who explores 600 blocks does. Site B at about 280 blocks: home_time 65 s, warning 1 at 187 s: with 360 s, the out-leg (65 s) plus drilling (about 60 s) plus a second try (60 s) leaves about 100 s: tight but fair. The second EVA is where the air rule bites. This is the "decision" the pacing doc wants. Tune after the solo run.

### 2.4 Losing the kit (never hard-block)

| Loss | Recovery |
|---|---|
| Lost scoop, tubes, hammer, drill, tubes, battery | Right-click the Field locker: re-issues the missing items of the **current** kit, free, at most once per sol per player (20 min, INVENTED) to stop duplication. A message names what was re-issued |
| Dead battery | Recharge at the dock (5.4) |
| Filled `mars:sample` lost | Re-collect: the site stays; the sample is cheap (about 1 min) |
| Died outside | Items drop; `mars:sample` and `mars:core_drill` items get unlimited lifetime and are invulnerable to void/lava where possible (owner call; technical risk, see section 11) |
| All kits lost for a whole group | Planet-level step latched already; only the *current* step's items are re-issued |

---

## 3. The sample item

### 3.1 Data component `mars:sample` (a NeoForge `DataComponentType`, with a codec and stream codec)

| Field | Type | Meaning |
|---|---|---|
| `material` | id string | One of the ids in 3.2 |
| `site_x`, `site_z` | int | Collection position **rounded to the nearest 10 blocks** (so a report says "about 120 east, 40 south of the airlock" without exact coordinates; no player data) |
| `layer` | optional list<id> | Top-to-bottom block ids for cores (max 6) |
| `sol` | int | Whole sol of collection (from the session clock) |
| `collector` | int | Keeper number (actor id only, never a name or UUID; same scheme as the Findings report `filed_by`) |
| `label` | string key + arguments | Auto label, for example `Sol 3 - Site A - loose soil`. **No free text**: avoids name scrubbing and keeps logs anonymous. The player's own note is optional in the Keeper's journal, not on the item |
| `sealed` | boolean | Always true for tubes made by the tools; `false` is reserved for the later spoil rule (5.6) |

The tooltip shows material name, site, sol and label in one short line each (grade 6-7). Dimension check: samples from outside `mars:planet_*` are refused by the bench with a gentle line.

### 3.2 Which blocks give which sample material

Block ids are the registered terrain blocks in `mars.world.MarsTerrainBlocks`. Data in `pack/data/mars/samples/yields.json` (suggested).

| Tool and target block | Condition | Material id | Notes (real behaviour taught) |
|---|---|---|---|
| Scoop on `basaltic_sand`, `sand`, `ripple_sand`, `spherule_sand`, `washed_regolith` | A `vesicular_basalt` block within 6 blocks (INVENTED) | `regolith_beside_basalt` | The quest sample at Site A |
| Scoop on the same blocks | No basalt within 6 blocks | `loose_regolith` | A comparison sample; valid, lower story value |
| Hammer on `vesicular_basalt` (bare rock) | Block face with air above | `basalt_chip` | The comparison sample ("loose soil next to basalt with bare rock", pacing doc) |
| Hammer on `duricrust` | any | `duricrust_chip` | Scoop on `duricrust` fails: "Too hard for the scoop. Try the hammer." Real: a hard crust under the dust stopped the InSight mole, ~20 cm, NCBI PMC9734249 (VERIFIED in `field-tools.md`) |
| Scoop on `ground_ice` | any | none | Fails: "Ice-rich ground stops a scoop. A drill can cut it." Real: Phoenix scoop could not cut ice-cemented ground, NTRS 20240006097 (VERIFIED in `field-tools.md`) |
| Core drill on any ground block | Column scan down to 6 blocks (INVENTED): if any `ground_ice` found | `ice_core` | Core drill, section 5 |
| Core drill | no `ground_ice` found | `dry_core` | Stores `layer` list; still evidence |
| Hammer on `hematite_ore`, `gypsum_vein`, `carbonate_rock`, `sulfide_vein`, `impact_breccia`, `magnetic_ore` | any | `rock_chip` | **Not part of this quest.** Mines the block as built; a chip sample is an Stage 4 exploration-finds hook (`exploration-finds.md`). The quest ignores them |

Mining stays a Minecraft verb: a hammer **break** still drops the block as built. A **right-click with a tube** takes a sample without breaking the block. A player who breaks the outcrop instead of sampling it gets the drop, not a sample (and BELL hints once: "Use a tube to take a sample.").

### 3.3 Stack, loss and use rules

- `mars:sample` stacks to 1. Up to 8 in a player's inventory at once (a soft cap: a ninth is refused with a line "Analyse some first"; INVENTED).
- The bench consumes the sample; the **record** (material, site, sol, collector, result key) goes to `SurveyData`, so losing the item afterwards loses nothing.
- Samples are not craftable, not tradable for items, not a resource (no input to recipes). Pillar: pressure, not grind.
- Samples of the same material at the same rounded site on the same sol count once for the quest (stops farming one site). No reward is attached to extra samples; they only add a line on the bench card.
- Local log: `SampleCollectedEvent` and `SampleAnalysedEvent` carry material id, rounded site, sol, collector number, no names. Codex owns `mars/learning`; until a subscriber exists nothing is written (same note as `LandingEvent`).

### 3.4 Authored sites (Technical Lead and Lead Artist; data file)

`pack/data/mars/quests/first_sample.json` lists, in dome-relative coordinates (the starting dome has a known origin, `StarterDomeData`):

| Site | Where (INVENTED distances) | What stands there |
|---|---|---|
| Site A | about 120 blocks from the Home Airlock | Two dark `vesicular_basalt` outcrops (about 3 x 2 x 2 each), `basaltic_sand` patches beside them, a marker post (a cairn of 3 stacked basalt blocks with a flag banner), a visible track from the airlock (path blocks) |
| Site B1 (cold shaded bank) | about 280 blocks out | A bank with `duricrust` cap (2 blocks), `ground_ice` below (3 to 5 blocks deep), a marker post. Ice patch radius 5. Authored by `structure/` worldgen placement |
| Site B2 (old rover track) | about 200 blocks out in a different direction | Track blocks, `basaltic_sand`, no ice (dry) |
| Ice flag (guided third attempt) | at B1 | A flag on the patch |

Worldgen placement is a Technical Lead job on the planet-1 terrain (planet 1 is flat per `StarterDome`; bank and outcrops need authored structures). If authoring is late, S3 can ship with Site A only (the loop without the core) and S4 adds B.

---

## 4. Hana's bench and the result card

### 4.1 The block

- `mars:sample_bench` ("Hana's bench" in the tooltip, "Sample Bench" as the block name). Placed by `StarterDome` in the **Greenhouse** room (see conflict C-3: the greenhouse room needs a check in `dome-layout.md` and the template). The existing orphan model `habitat_bench` (audit finding F-12) may be reused if the Lead Artist agrees.
- Interaction: right-click with a `mars:sample` in the main hand. If the hand is empty it shows the last result card again ("Field notes"). No power draw (Index and grid untouched; INVENTED simplification, labelled "bench uses stored power"). Chunk and Blackout: works in Blackout (no new coupling).
- Output: a client screen **result card** (like `LandingIntroScreen`: one idea, a small icon, two lines, one "Close" button), plus a journal entry appended in the J screen journal, plus chat line "Result saved: {material}. Next: {site}".

### 4.2 Result text per material (grade 6-7, US spelling, positive; no gas names and no pressure/temperature predictions: CR-F9)

| Material | Card title | Result (<=38 words) | Where to prospect next |
|---|---|---|---|
| `regolith_beside_basalt` | "Dark, fine soil" | "Fine dark grains. They look like crushed basalt, a volcanic rock, from the rocks beside it. This tells us what the surface is made of. It does not tell us what is underneath." | "Next: the rover log shows a colder spot on the shaded bank. Take a core there." (marks Site B1) |
| `loose_regolith` | "Loose soil" | "Soft grains with no rock nearby. Good for knowing what covers the ground. Try soil beside the dark rocks to see how soil and rock are linked." | "Next: Site A has soil beside basalt. Compare." |
| `basalt_chip` | "Dark rock with tiny holes" | "A fresh chip of basalt with tiny holes where bubbles were trapped as the rock cooled. It is the same kind of rock as the soil, only solid." | "Next: bring soil from the same site and compare." |
| `duricrust_chip` | "Hard crust" | "A hard layer just under the dust. Its grains are stuck together. A scoop cannot dig it. A hammer or drill can." | "Next: when you core, expect to push through a crust." |
| compare card (both soil and chip from the same site) | "Soil and rock, one family" | "The soil and the rock have the same dark color and the same makeup. The soil is crumbled rock. The next question is what lies below." | The core step |
| `ice_core` | "Ice below the crust" | "You found ice! This core has dusty layers on top and clean ice below. Water is frozen under the ground here. This is a good place to plan a water station." | "Next: Hana's next job. Return to the Goals page." (step 8 latches DONE) |
| `dry_core` | "No ice in this core" | "Layers of dust and rock, and no ice in this core. That is useful: it tells us where the ice is not. Try the second site on the old rover track." | "Next: Site B2" (or the flagged patch after two dry cores) |

- **Review needed (SME):** the claim "dark basalt soil from the same rock" matches common planetary-geology descriptions but I did not verify it here; the line "tiny holes where bubbles were trapped" is the standard description of vesicular basalt (NOT VERIFIED here). The duricrust line avoids the cause ("stuck together") because the cause is not verified. Mars soil perchlorate salts (story bible, [verify]): **not used** in the cards; add a safety line only after the SME verifies.
- Each card has the real-versus-game note in the journal entry: "Real Mars rovers drill and scoop by robot arm. Your tools are closer to what Apollo and Artemis astronauts carry." (`field-tools.md` section 6.)
- Feedback follows `DOCUMENTATION.md` section 5.1 (what happened, why, what next); the "why" is a plain physical reason, not a score.

---

## 5. Portable core drill and core tube (second EVA)

### 5.1 Use

- Hold right-click with the core drill, a charged `battery_pack` and an empty `core_tube` in the inventory. A progress ring and a sound while it runs.
- **Time (INVENTED):** 90 ticks per block of depth, 3 blocks per core at 90 ticks each = **270 ticks (13.5 s)** in loose layers. A `duricrust` layer adds 50% (real: higher than expected resistance, Apollo, NTRS 20240002664, VERIFIED in `field-tools.md`). A full 6-block core through crust takes about 30 s. Releasing early cancels with no cost.
- **Power:** a core uses **20 charge** of 100 (5 cores per pack). Ice adds 10 (INVENTED). Real basis: a battery hand drill with limited battery life (Artemis ALD, NTRS 20210013587, VERIFIED in `field-tools.md`).
- A drill also takes a regolith core (3 blocks) at Site A if wanted; no quest weight.

### 5.2 Result logic

- The column scan (3.2) decides `ice_core` or `dry_core`. A `dry_core` stores the layer list; its card says what the layers were. The ice core is a full success.
- A core drilled within 3 blocks of a previous one at the same site counts as the same sample (stops spam).

### 5.3 Wear and jam events (real failures list, gentle)

| Event | Trigger | What happens | Fix | Real basis |
|---|---|---|---|---|
| Feed stall | The **first** time the drill meets `duricrust` (taught once) | Drill stops after 1 block: "Feed stalled. Let go and press again slower." | Release and hold again; second try works at 1.5x time. No item is lost; 5 s | Curiosity drill feed stalled for 521 sols until a new method, NTRS 20230005798; Viking arm jam fixed by a changed procedure, NTRS 19770027873 (both VERIFIED in `field-tools.md`) |
| Bit wear | After 10 cores (INVENTED), 50% slower | Message once: "The bit is worn. Slower, still works." | Replace the bit at the Field locker (free; a new `core_drill` with fresh wear; the old one is removed from the inventory). Never hard-blocks | Perseverance bits are swapped, science.nasa.gov rover-components (VERIFIED in `field-tools.md`) |
| Cold slowdown | Night (if the sol clock supports it) | Optional: +20% time. Not S4 | | gDRT valve cold limit, NTRS 20210012228 (VERIFIED in `field-tools.md`) |
| Dust on the tube seal | Not built | Reserved for the spoil rule 5.6 | | Apollo seals not reliable, NTRS 19890008919 (VERIFIED in `field-tools.md`) |

Kept gentle: no random failure that blocks. Both events are deterministic and teach one idea each.

### 5.4 Recharging the battery pack

At the Suit Room dock, right-click while holding the pack: charges to 100 in 10 s. Works only if the grid is not in deficit ("Power: ok" on the Monitor): a Blackout or starved grid means the dock does not charge, and the Monitor Power row shows why. **This is the one coupling to the grid**; it costs the grid nothing in the sim (INVENTED simplification). Owner call: a real draw of 5 power units a charge from the planet grid would make power matter earlier; it needs a sim hook (`PlanetSim`) and is deferred.

### 5.5 Core tube rules

Tubes: 3 in the core kit, free re-issue. A full core item is a `mars:sample`; the same loss rules apply (3.3).

### 5.6 Optional extras (S5 or later; owner call)

- **Ice stays cold:** an `ice_core` carried more than 1 sol (20 min) outside a cold store gets `sealed=false` and the card adds "It warmed on the way. Next time, bring it home sooner." The result still counts. Real basis: cold and special storage, NTRS 20205005336 (VERIFIED in `field-tools.md`).
- **Hand lens** at the bench, a free item: closer look line. Real: MAHLI, NTRS 20150007463 (VERIFIED in `field-tools.md`).
- **Ice drill** for the water-station chapter (low-power cable drill, NTRS 20040085649, VERIFIED in `field-tools.md`): not in this loop.

---

## 6. The next assignment output

When step 8 latches with `ice` (planet-level `SurveyData.ice_confirmed = true`):

| Output | What | Where |
|---|---|---|
| Next site marker | Reveals the **water station site choices** (two candidate sites near the ice patch; one sunnier and farther, one shaded and closer; pacing doc chapter 3 decision). Data only: `quests/water_station_sites.json` (the positions are the next chapter's job; this quest writes the flag `survey.sites_revealed`) | Monitor Goals line, journal entry, map markers |
| Water-station chapter hook | Journal entry "Field notes: ice" and the first line of chapter 3: "Build a station to bring water home." The quest states it as a **goal line**, not a hard gate; the machines it needs (extractor, etc.) are governed by the existing gates | Journal, Goals |
| Line in the report to orbit | **Propose:** the next Findings report side line (`report.<gate>.side`) can include `{sample_line}`: "Field note: {material} at {site}, sol {n}." and add the field sample as an evidence option at step 3 of the report. Dock the sample as evidence, never as a requirement. Owner and Instructional Designer call; not required for the loop | `report-to-orbit.md` sections 3 and 6; needs the ReportDef schema field `field_evidence_key` |
| Planet-level flag for other systems | `SurveyData.first_sample_done` latches, readable by `mars.story` | Code |
| No Index change | Nothing in this quest writes a parameter. A test asserts it (section 9) | |

The ice site and the ice-core quantity do **not** change `hydrosphere`; extraction in chapter 3 does.

---

## 7. UI and lang keys

### 7.1 Where objectives show

| Surface | What it shows | Built? |
|---|---|---|
| **Monitor Goals line** (the "Next goal" row region; later the Goals page of `monitor-pages.md`) | One line "Field job: {step line}" plus a small step dots row (8 shape-coded dots: filled square done, outline square current, dash future). Planet-level, so every Keeper sees the same line. Below the Landing outside-air row on a full panel it gives way first (like the outside-air line). Fallback if the paged Monitor is not built: one extra row under Next goal | Monitor exists; row is new (`MonitorView`) |
| **Per-player HUD panel** | The Landing checklist panel's layer shows the current step line after the Landing is done (one line plus the suit-air bar when outside) | `LandingClient` layer reused; one new payload |
| **J screen journal** | One entry per result ("Field notes: soil", "Field notes: ice"), unlocked by the result record. This is the reading surface (D-5) | Journal exists (`pack/data/mars/story/journal`) |
| **Chat** | One BELL line per step transition (short), clickable "Show me" is not needed | built pattern |

Colour is never the only signal: every state has a shape (square, outline, dash) and text.

### 7.2 Lang keys (all in `en_us.json`; grade 6-7, US spelling, positive wording; CR-T and CR-F9 checked by `LangWordingTest`)

| Key | Text |
|---|---|
| `quest.first_sample.title` | Field job: first sample |
| `quest.step.1` | Read Hana's note at the Field locker. |
| `quest.step.2` | Take the field kit. Check your suit air. |
| `quest.step.3` | Walk to the dark rocks at Site A. |
| `quest.step.4` | Scoop loose soil next to the rocks. |
| `quest.step.5` | Bring the sample to Hana's bench. |
| `quest.step.6` | Go to the cold bank. Choose a spot. |
| `quest.step.7` | Take a core with the drill. |
| `quest.step.8` | Bring the core to the bench. |
| `quest.hana.note` | Hana's note: "Before we go far, I want to know what we are standing on. Scoop a sample by the dark rocks and bring it to my bench. Check your air first." |
| `quest.bell.kit` | Kit ready. Check your suit air. Dark rocks are on your map. |
| `quest.bell.core_kit` | A drill for the bank is in your pack. Charge: full. |
| `quest.bell.hint.use_tube` | Use a tube on the soil to take a sample. |
| `quest.bell.hint.scoop_hard` | Too hard for the scoop. Try the hammer. |
| `quest.bell.hint.scoop_ice` | Ice-rich ground stops a scoop. A drill can cut it. |
| `suit.air.label` | Suit air |
| `suit.air.warn1` | Turn back soon. You need air for the walk home. |
| `suit.air.warn2` | Turn back now. |
| `suit.air.empty` | Suit air empty. You were called back to the airlock. Nothing was lost. |
| `suit.air.refilled` | Suit air refilled: {s} s. |
| `sample.tooltip.line` | {material} · {site} · Sol {sol} |
| `sample.label.auto` | Sol {sol} · {site} · {material} |
| `sample.bench.name` | Sample bench |
| `sample.bench.result_saved` | Result saved: {material}. |
| `sample.result.<material>.title` and `.text` | section 4.2 |
| `sample.refuse.full` | You carry enough samples. Analyse some first. |
| `drill.stall` | Feed stalled. Let go and press again, slower. |
| `drill.worn` | The bit is worn. Slower, still works. |
| `drill.battery.low` | Battery low. Recharge it at the dock. |
| `drill.battery.charged` | Battery full. |
| `quest.next.ice` | Next job: build a water station. Two sites are marked. |
| `quest.next.dry` | No ice here. Try the second site. |
| `journal.field.soil.title` / `.text` | "Field notes: soil" / the bench text with the real-versus-game note |
| `journal.field.ice.title` / `.text` | "Field notes: ice" |
| `monitor.goal.field_job` | Field job: {step} |

SME review required for every `sample.result.*` text (Instructional Designer checks CR-F9).

---

## 8. Data files and code layout

| Path | Contents |
|---|---|
| `pack/data/mars/quests/first_sample.json` | Steps, trigger flags (`requires_greenhouse_repair`, `request_delay_s`), site positions relative to the dome, radii, attempt rules, lang keys |
| `pack/data/mars/quests/water_station_sites.json` | Reserved for chapter 3 (S5 only writes the flag) |
| `pack/data/mars/samples/yields.json` | Block id -> tool -> material, basalt radius, column depth |
| `pack/data/mars/samples/results.json` | Material -> result key, next-site rule |
| `pack/data/mars/field_tools.json` | Extend: scoop uses 60, drill wear after 10 cores, drill times, charge cost, tube counts |
| `pack/data/mars/suit_air.json` | Unit seconds (60), tier units (read from `life_support.json`, do not copy), walk speed, warning formulas, reserve seconds |
| `pack/data/mars/story/journal/field_*.json` | The two entries |
| `pack/data/mars/loot_table/` | No new tables (the sample is an interaction, not a drop) |

Everything marked INVENTED in the `about` string, as `field_tools.json` already does. A unit test compares Java constants to the JSON (as for `RockHammerItem.USES`).

**Pure packages (add to the ArchUnit pure list):** `mars.quest` (`QuestDef`, `QuestStep`, `QuestState`, `QuestRules`), `mars.sample` (`SampleMaterial`, `SampleRecord`, `YieldRules`, `ResultRules`), `mars.suitair` (`SuitAir`, `SuitAirWarnings`). Nothing in `mars.core` or `mars.index.sim` changes.
**Minecraft glue:** `mars.story.quest` (`QuestService`, `SurveyData`, `QuestCommands`, `QuestPayloads`, events), `mars.machines.field` (items: scoop, tube, sample, core drill, tool battery; `SampleBenchBlock`, `FieldLockerBlock`), `mars.client` (`QuestHud`, `SampleResultScreen`).
**Dedicated-server safety:** client handlers by lambda, never a method reference loading `Screen`.

---

## 9. Build slices

Effort is **UNVERIFIED** (my estimate; the Technical Lead replaces it). All slices follow `PROCESS.md`: format, build, `runGameTestServer` must print `RESULT PASS`.

| Slice | Scope | Done when | Tests |
|---|---|---|---|
| **S1: quest core** (3 to 4 d) | Pure model `mars.quest`, `mars.sample`, `mars.suitair`; `SurveyData` saved data; `QuestService.apply`; `/mars quest ...`; data files; ArchUnit | Unit tests pass; `/mars quest status` prints the step; events posted by hand advance the state in the right order; `SurveyData` loads after save | Unit: every transition, out-of-order ignored, dry loop, attempt 3 guided, latching after reload; JSON equals Java constants; ArchUnit pure list includes the new packages |
| **S2: field kit and suit air** (4 to 5 d) | Items scoop, tube, battery pack (as stubs for the drill), Field locker block, kit issue and free re-issue, `SuitAir` counter on the player, HUD bar, warnings, soft failure at 0, dock refill | A fresh survival player reads the note, gets a kit, walks out, sees warnings at the formula values, is recalled at 0 with nothing lost, can re-issue a lost item | Unit: warning thresholds (home time 28 s -> warn 1 at 132 s; warn 2 at 73 s), counter only counts outside. Boot: fake player gets kit once; re-issue gives only the missing item; empty air moves the player and loses no item |
| **S3: sample and bench** (5 to 6 d) | `mars:sample` component, scoop and hammer use on blocks (yields), bench block placed by `StarterDome`, result card screen, journal entries, Monitor Field job line, authored Site A | A fake player scoops, analyses, and the record is stored; the Monitor line shows the step; the journal shows the entry | Boot: a fake player completes steps 1 to 5; **negative:** bench with no sample does nothing; analysing an out-of-planet sample is refused; breaking the outcrop does not make a sample; scoop on duricrust fails |
| **S4: core drill** (5 to 6 d) | Core drill, core tube, battery pack and dock charge, drill time and power, stall and wear, authored Sites B1 and B2 and the flag, ice and dry results, the dry loop | A fake player completes steps 6 to 8 on both ice and dry paths; the third attempt is guided | Boot: **fake player completes the whole loop 1 to 8**; **skip proofs:** posting `bench_b` before `core` leaves the state unchanged; skipping the kit step with `/mars quest skip_step` still gives the items; the loop fails (state stays) if the sample is missing; an Index snapshot before and after the quest is identical in all six parameters |
| **S5: next assignment, timing, polish** (3 to 4 d) | Step 8 outputs (flag, journal hook, site-reveal flag), report line (if the owner accepts), solo timing harness (log step times, local only), Scannable fallback check (quest works with the mod absent), optional ice-spoil, screenshots | The solo timing run (section 10) can be done; the loop works with and without the Scannable mod; no Index change | Boot: planet-level flag latched; screenshot of the card and HUD; test that the quest does not read Scannable |

A boot check named `quest.fake_player_loop` drives the loop with a `FakePlayer`: it posts the same events the glue would (item use, bench use, position) so it covers the glue code, not only the pure model. A second check `quest.fails_if_skipped` runs the loop with one step omitted at a time (8 runs) and asserts the final latch never sets.

---

## 10. Timing and the pacing check

### 10.1 Estimated active minutes per step (INVENTED, a design walk, not a measurement)

| Step | Active min | Note |
|---|---:|---|
| 1 to 2 | 4 to 6 | Read the note, check the Monitor, take the kit, refill, read the suit bar |
| 3 to 4 | 6 to 9 | About 120 blocks out and back, one or two samples, one decision (soil only or soil plus rock) |
| 5 | 3 to 4 | Walk home, read the card, discuss the next site |
| 6 | 5 to 8 | About 280 blocks out, choose a spot on the bank using terrain clues |
| 7 | 3 to 6 | Drill, one stall, maybe a dry core |
| 8 | 3 to 4 | Return and read |
| Dry loop (about half of players) | +8 to +14 | Second site, recharge, re-plan air |
| **Total** | **24 to 37 (no dry loop); 32 to 51 (one dry loop)** | |

Chapter 2 budget is **75 to 90 active minutes** (`cairn-campaign-pacing.md`), and also contains "confirm a water source by core". **My estimate covers about 30 to 55 minutes of it.** The gap of about 25 to 45 minutes is not filled by this loop alone. Options, not decisions: (a) put the Hana-requested first scoop earlier in chapter 1 (the budget doc already makes chapter 1 45 to 60 min), (b) make Site B farther (500 blocks gives 2 to 3 more minutes a leg and a real air decision), (c) add the comparison and compare-card as a requirement (not recommended: padding), (d) leave the gap and see the solo run. Recommendation: **(d)**, run the loop, measure, then add decisions where the timing run shows a decision that never mattered (the playtest plan already says this). Do not pad with repeated collection (pacing doc: cut repeated collection).

### 10.2 What the solo timing run measures (`playtest-plan.md` Cairn eight-hour check)

One fresh solo tester at standard pace, ordinary game entry, shipped Jade and map profile. For this loop record, with the local timing log (S5):
- time from `landing.done` to step 1 latch, and each step transition (active minutes versus confusion, idle, break);
- the decision made at step 4 (soil only or soil plus rock) and at step 6 (which spot, and what clue they gave);
- suit-air warnings seen and whether the player turned back, or went to 0;
- number of attempts at step 7, and whether the dry result was understood ("what did this tell you?");
- whether the player could say what the sample is evidence for (C3).
Compare with the 75 to 90 min chapter 2 budget and the 24 to 51 min estimate; report the gap, do not smooth it.

---

## 11. Overlaps and conflicts (proposals; the owner decides rules)

| # | Item | Where | What I propose |
|---|---|---|---|
| C-1 | **Story conflict:** the story bible says the First Shift crew has left and "nobody mentions the samples" in the handover (Basu's sealed note about the dormant fauna) | `story-bible.md` lines 66 and 137; first-sample-return-quest "Hana asks" | Hana is a **recorded** voice (Q-2). Rename the player-facing word to "survey sample" or "soil and rock sample" in text so it stays distinct from Basu's secret samples. Story check by the owner and Instructional Designer |
| C-2 | Suit numbers | `life_support.json` `suitO2Tier1/2` 6 and 10; `landing-spec.md` L7 "17-minute number"; `blackoutEmptySuitSeconds` 30 (not built) | Unit = 60 s INVENTED (2.3). Technical Lead to check the 17-minute source before S2 |
| C-3 | Greenhouse "repaired" state does not exist in code; the starting dome room list is in `dome-layout.md`, not rechecked here | Quest trigger and bench location | S1 uses `requires_greenhouse_repair: false`. Place the bench in the existing dome room that fits; confirm room name in `dome-layout.md` |
| C-4 | Scannable is third-party and not bundled; `first-sample-return-quest.md` has the kit include a charged scanner | `mods-recommended/README.md`; the item id and module config are in the trials README, not read here (**not verified**) | The quest must **not** require Scannable. The data-driven markers and post at Site A are the guide. If the mod is present and a scanner is in the player's inventory, BELL says "your scanner is set for dark basalt" via a text line only. No Java dependency on the mod |
| C-5 | `cairn-resource-progression.md` has a separate Phase 2 hand-core survey (Basu's markers) with hand cores and a bench | Two core stories | Same tools and `SampleRecord` format are reused later; that survey is not part of this loop. Name the bench "Sample bench" in both |
| C-6 | "Essential cargo is one grant per planet" versus per-player kits | `cairn-resource-progression.md` line 31; audit D-4 | Kits per player (so a group each get tools), shared result. If the owner wants one kit per planet, S2 changes `KitLedger` to planet scope |
| C-7 | The Ops locker is a "stowage crate named Locker holding group size + 1 seal kits" | ARCHITECTURE 2.22 | A second block, the **Field locker**, in the Suit Room. Do not merge it with the Ops locker |
| C-8 | Rock hammer: D-1 puts one in the Lander stock; the quest also issues one if missing | `field_tools.json` | Keep one source; the Field locker re-issue covers loss |
| C-9 | Landing step 7 ("out and back") uses an "outside" test | `landing.json` `suits_built:false` | S2 can set `suits_built` true when the counter and HUD bar exist; the Landing step 2 text then switches to the suit text. Instructional Designer to approve the text switch |
| C-10 | Monitor Goals page is a proposal (`monitor-pages.md`), not built | | S3 adds a plain row now; moves with the pages work later |
| C-11 | Report to orbit is gate-based and not built | `report-to-orbit.md` | The report line is an option (6); no dependency |
| C-12 | `exploration-finds.md` optional finds also use samples | | Reuse `mars:sample` and `SampleRecord`; optional finds stay off the critical path |
| C-13 | The `Blackout` teleport target is the shelter spawn | `BlackoutEvents` | Emergency recall at 0 uses the airlock outer door instead (2.3); owner call |
| C-14 | Death outside: items drop | | Invulnerable samples is a technical risk (a non-trivial item entity setting); if it is awkward, rely on the free re-issue |
| C-15 | The first-sample-return doc says "a short-range radio can repeat the route" | | Not built; ignore. Route markers and the map profile are the route |
| C-16 | A Landing journal book (8 entries) versus the J screen (D-5) | | Results go to the J screen only |

---

## 12. What the Lead Artist must supply and what the SME must verify

### 12.1 Lead Artist (all 16 px = 1 m scale; real hardware is the reference)

| Asset | Notes |
|---|---|
| Item icons (16 x 16): `sample_scoop`, `sample_tube` (empty), `sample` (filled; 4 tint variants by material is optional), `core_drill`, `core_tube`, `battery_pack` (with charge bar in the tooltip, not colour only) | Match field-tools references: a trowel-head scoop, a titanium-like tube, a hand drill with a single switch |
| Block model: `sample_bench` (or reuse `habitat_bench`), `field_locker` | A bench with a microscope-like stand and a tray; locker as a stowage crate with a label |
| Site markers: a cairn post with a flag banner (Site A, B1, B2), track path blocks | Visible from 100 blocks |
| HUD: suit-air bar icon (a bubble outline with a reserve tick), step dots (square, outline square, dash), result card art (one small icon per material, 5) | Colour not the only signal |
| Optional: a short-trip suit chestplate model (not required for S1 to S5) | |
| "Game design, not real" label mark reused from existing items | |

### 12.2 Subject Matter Expert

| Check | Why |
|---|---|
| Real suit air consumables and EVA reserve practice (one sourced line for the journal; the game numbers are INVENTED) | 2.3 has no real basis |
| Result card claims (vesicular basalt "tiny holes", soil from the same rock, duricrust "grains stuck together") | 4.2 marked NOT VERIFIED |
| Cores: a real core length and "layers kept" claim (Apollo drive tube 4 cm, NTRS 19890008919 is VERIFIED in `field-tools.md`; the game numbers are invented) | 5.1 |
| Whether a "ground ice under duricrust at a shaded bank" is a fair real analog (shaded slopes and ground ice; Phoenix found ice under the surface; ice near the surface is by the `mars-terrain-reference.md`) | Site B1; not checked |
| Perchlorate safety line (story bible [verify]) | Whether the card should carry it |
| Journal "real-versus-game" note | `field-tools.md` section 6 |

---

## 13. Walkthroughs (design walk, no real players)

- **12-year-old who has never used a modpack:** reads the note, takes the kit (BELL says where), walks the visible track, sees the flag, right-clicks sand with the scoop (the tooltip says "use a tube"); the card says "Fine dark grains". The suit bar is a plain bar with a mark; the warning says "Turn back now". Risks: right-clicking the sand with an empty hand does nothing (add a one-time hint); breaking the outcrop with the hammer instead of sampling it (BELL hint covers it); the drill needs three things in the inventory (drill, tube, charged battery): the message names the missing item.
- **Experienced 17-year-old:** grabs soil and a chip, reads the compare card, picks the cold bank by terrain (shaded north face), gets ice first try or deliberately tests the rover track for a dry core to see what the card says. Risk: rushes past the card; the next job text is the only prompt. Risk: farms samples (no reward, same-site rule). Risk: the loop is short for them (about 25 minutes); it relies on chapters 3 and 4 for depth.

---

## 14. Risks

| Risk | Effect | Mitigation |
|---|---|---|
| Loop covers only about 30 to 55 min of a 75 to 90 min chapter | Pacing check fails | 10.1: measure first, then add decisions, not padding |
| Authored sites need worldgen on a flat planet | S3 and S4 slip | S3 ships Site A first; B in S4 |
| Suit counter conflicts with a future real suit system | Rework | Counter is a pure class with data; swap source later |
| Invented numbers (everything in section 2.3 and 5) | Feel wrong | All in JSON, marked INVENTED, tuned by the timing run |
| Greenhouse repair state missing | Trigger is looser than the story | Flag in data |
| Story conflict C-1 | Narrative contradiction | Owner decision before S3 text |
| Scope: five slices after an audit job | Fatigue | Each slice is playable alone and testable |
