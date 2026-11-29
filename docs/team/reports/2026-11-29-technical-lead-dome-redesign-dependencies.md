# Dome redesign (pod cluster): dependency audit and feasibility

**Role:** Technical Lead · **Date:** 2026-11-29 · **Branch:** `claude/elegant-brown-anu1ci` (0.4.6-stage3-survey-s3) · **Type:** read-only audit, docs only, nothing in `mod/` or `pack/` changed.
**Asked by:** owner ("redo the landing pod to give Cairn a cluster of pressure-pod silhouettes, inspired by The Martian, and check that the existing rooms still seal and connect properly").
**Evidence tags:** *read* (I opened the file), *ran* (I ran a script), *calc*, *inferred*, *unverified*. I did **not** run Gradle, the unit tests or the boot tests in this task (the 628 / 287 baseline is from the handoff, not re-run here). What I ran: `git fetch`/`pull`, `grep`, and two small Python scripts in the scratchpad that parse the `PLAN` string of `DomeTemplate.java` and the `.shots` files.
**Read first by me:** `TEAM.md`, `AGENTS.md`, `docs/design/dome-layout.md`, `docs/design/landing-spec.md`, `ARCHITECTURE.md` 2.3, 2.30 and the Starting dome / Field locker / Bench bullets, `docs/art/pod-cluster-look.md` (Lead Artist brief, already in the repo: 4 to 6 pods, 9 or 7 blocks wide, about 35 x 28 cluster, roof 2 to 3 blocks above the ceiling).

## 0. Handoffs received

None from another role. The coordinator's instruction is the task: audit, then write down what the concept must provide. No disagreement.

## 1. How the starting dome is defined today

| Item | Fact | Source |
|---|---|---|
| Format | **Java, not data.** One `String[16]` named `PLAN` (23 columns each, one character per block, z0 at the top) in `DomeTemplate.java` lines 142-159, plus `cells(makers, breached)` (lines 226-317) that turns each character into 1 to 5 cells in a `y0..y4` box. Pure Java (`mars.dome`, no Minecraft). `pack/data/mars/structure/empty.nbt` is unrelated and unused. | read |
| Box | `SIZE_X 23, SIZE_Z 16, SIZE_Y 5` (floor y0, air y1..3, roof y4). Origin = north-west floor corner. Floor is hull plate at **every** box cell (line 232); roof at every box cell (lines 233-243). A non-rectangular silhouette would be **paved and roofed** by the present code unless a "void" character is added. | read |
| Placement | `StarterDome.ensure` (`StarterDome.java` 56-78) on first `/mars go`: origin = arrival (world 0,0) minus (3,4), floor y = top terrain layer at the arrival column minus 1. `place` (111-135) first clears y1..4 in the box, places every cell with flag `UPDATE_CLIENTS` (2), then roof fixtures, locker fill, solar pad, then `startLifeSupport()` (fills the 5 tanks). Origin saved in `StarterDomeData` (`mars_start_dome`, a single long, **no layout version**). | read |
| Legacy skip | A planet with `life() == null` (saved before schema 7) gets no dome. | read, `StarterDome.java` 58-60 |
| Flat ground | Assumed. Terrain has a flat pad of radius **32** around world (0,0) (`planet_1.json` `flat_radius`), blending out at the ramp radius. The dome box spans world x -3..19, z -4..11; the solar array centre is at world (24, ·, -3), so the existing footprint reaches about 26 blocks from the arrival point. | read (`planet_1.json` line 11, `StarterDome.java` 175) |
| Sealing algorithm | `SealCheck.fill`: breadth-first, 6 neighbours, no diagonals. Cells are AIRTIGHT, OPEN or OUTSIDE (`WorldProbe`: outside the build height, unloaded chunk, or `MOTION_BLOCKING` heightmap at or below the cell, so open sky). Ends at first OUTSIDE (OPEN_TO_OUTSIDE) or when volume exceeds **cap = 2,000** (`volume > cap` → TOO_BIG, so 2,001 counted cells fail; `DomeSeals.DEFAULT_CAP`, a Java constant: `data/mars/sealing/rules.json` from `life-support-spec.md` was never built). `LandingService.facts` repeats the literal `2000` (line 696) and so do four GameTests. | read |
| Airtight rule | `Airtight.test`: closed `HullDoorBlock`; tag `mars:airtight` (hull plate, base, rim, light, glass, ribbed glass); any `MachineBlock`; else only a full-cube collision shape. Tag `mars:not_airtight` (cracked plate) overrides. Slabs, stairs, fences, panes, trapdoors, beds (bunk), lectern, open doors leak. A round roof must therefore be built of **full cubes in steps**; stairs and slabs would leak. | read |
| Door / hatch / airlock | One door type, `mars:hull_door` (2 high, lintel hull at y3). Open = joins the two sides. `E` hatch stub is a plain hull column (no door). The airlock is a 3 x 3 chamber with an inner door (11,11) and an outer door (11,15). **The interlock is not built** (`HullDoorBlock` header comment): the Suit Room has no seed, so an open chain Ops-door, inner, outer would leak Ops. | read, *inferred* for the chain |
| Door facing | Hard-coded in `doorFace` (lines 329-332): x = 7 or 15 faces east, every other door faces south. | read |
| Breach block | `mars:hull_plate_cracked` at template (0, 2, 12), west wall of Hab B (`BREACH_X/Z`). Patched by `SealKitItem` (tag `mars:patchable`) or by placing a hull plate there. | read |
| Seeds | **Not only the Monitor.** Every `RegisteredMachineBlock` (oxygen maker, water reclaimer, O2 tank), the battery and the Planetary Monitor register as a dome seed in `onPlace` (`DomeEvents.register`). Each seed checks the air volumes on its six faces. A volume with no seed is never checked (Hab B, Suit Room, Storage, airlock chamber). Seeds in the current dome (group 5): 1 Monitor + 3 makers + 1 reclaimer + 5 tanks + 1 battery = 11 (ARCHITECTURE 2.3 text says "10 seeds in 4 rooms"; the plan gives 11 seeds in 3 rooms, *inferred*, doc to fix). | read |
| Where the Monitor must stand | Inside, against a wall, with at least one open air face; a face that looks at open sky is ignored; a Monitor with only sky around it leaks. Known gap: a wall-mounted Monitor whose outside face is under an overhang can read TOO_BIG. Template: (11,1,1), Ops north wall. | read, ARCHITECTURE 2.3 |
| Sealed flag consumers | `DomeSeals.overall()` is **one word for the planet**: LEAKING if any seed leaks, then TOO_BIG, UNKNOWN, else SEALED. It feeds `PlanetSim.lifeInputs` (`sealed`), so **any** leaking seeded volume costs the whole group 10 O2 per sol (`leakO2PerSol`), the "Dome stable" gate and the Monitor Dome row. There is **no per-room air accounting**; the Monitor does not say which room leaks. | read (`PlanetSim.java` 626-629, `LifeSupport.java` 123, `MonitorView.java` 764-790) |
| "Inside" test for the suit air bar | **Not the sealed volume.** `LandingService.outside` (678-688) is a **bounding box**: more than 2 blocks outside `SIZE_X/Z`, above `SIZE_Y + 8` or below -8. Used by `SuitAirService.second`, Landing step 7 (`onPosition`), and the "home" distance. ARCHITECTURE 2.3 lists a per-player sealed-volume test as "not built". | read |
| Per-room life support | None. `LifeSupport` is planet-wide: tanks placed x 40 (max 200), makers x 10, group size. Rooms matter only as "does a seed's volume seal". | read |

### Volume of the current dome (calc, ran a script on `PLAN`)

Air cells (non-wall interior, 3 high, machines and full-cube furniture subtracted, bunks and lectern count as air, 3 makers built): Shelter 121, Ops 143, Machine bay 121, Hab B **107** (matches the boot check), Storage 102, Suit Room 41, Airlock chamber 27 = **about 662** with all 7 doors closed. Each open door adds 2 cells: **about 676** with every door open and the airlock closed. The design doc says "about 700". So:

* The "too big" rule needs more than 2,000 connected air cells **in one fill**. Closed doors split the volume, so only the largest connected group matters.
* Headroom with every door open: 2,000 / 676 = about **3.0 x** the current dome. A 4 to 6 pod cluster at 37 to 45 interior cells per pod (Artist table) with domed headroom is roughly 6 x (45 x 3 + 30) + tubes = about 1,000 to 1,200 cells (*calc, rough*), so even a fully opened cluster is **under the cap**. The cap does not force separate pods; it only needs a check that the largest door-connected set stays under 2,000 (a unit test, section 6).
* Probe cost: at most about 6 x 2,001 probe calls per seed per dirty tick, plus one pass per 5 s (ARCHITECTURE 2.3). More seeds (one tank per pod, say) multiply that by the number of seeds in the same volume, because each seed fills its faces separately across different volumes; seeds in the **same** volume share `probed` only inside one seed's own check, not across seeds. 11 seeds today are fine; 15 to 20 would still be tens of thousands of probe calls only when dirty. *Inferred*, not measured.

## 2. Table of everything that depends on the template

Coordinates are template coordinates (x east, z south, y up from the floor) unless noted. "Moves?" says what a pod redesign must change. Counts at the foot.

### 2a. Main code

| # | File : line | What is hard-coded | Moves? |
|---|---|---|---|
| C1 | `dome/DomeTemplate.java:17-19` | `SIZE_X 23, SIZE_Z 16, SIZE_Y 5` | yes (bounding box, and per-cell heights for domes) |
| C2 | `DomeTemplate.java:22-24` | spawn (3,4): shelter | yes |
| C3 | `DomeTemplate.java:27-29` | breach (0,12) (+y 2) | yes |
| C4 | `DomeTemplate.java:36-41` | roof fixtures at y5: dish (4,3), vent (3,6); `ROOF_FIXTURE_Y = SIZE_Y` | yes (must sit on local roof) |
| C5 | `DomeTemplate.java:44-46` | Ops locker (8,7) | yes |
| C6 | `DomeTemplate.java:49-51` | Field locker (8,10), Suit Room west end | yes |
| C7 | `DomeTemplate.java:54-56` | Sample bench (4,10), Greenhouse annex | yes |
| C8 | `DomeTemplate.java:59-92` | `Room` enum: 7 **rectangles** (Shelter 1-6/1-7, Ops 8-14/1-7, Machine bay 16-21/1-7, Greenhouse 1-6/9-14, Storage 16-21/9-14, Suit room 8-14/9-10, Airlock 10-12/12-14); `roomAt` also assumes y 1..3 | yes (round pods need a cell mask or a list of rectangles per room; room count may change) |
| C9 | `DomeTemplate.java:142-159` | the `PLAN` itself (16 x 23 chars) | yes (replace) |
| C10 | `DomeTemplate.java:169-207` | `LAMPS`: 30 (x,z) pairs, rule "no floor cell more than 2 Manhattan from a lamp" | yes |
| C11 | `DomeTemplate.java:226-317` | `cells()`: floor and roof at every box cell; maker cap 5 bays; battery filled only at z == 3; bunks pair along z; wall height always 3; roof always y4; rim at box perimeter (`perimeter`, 320-322); `annexRoof` x1-6/z9-14 is ribbed glass (324-326) | yes (silhouette, roof profile, rim rule) |
| C12 | `DomeTemplate.java:329-332` | `doorFace`: x = 7 or 15 faces east else south | yes (diagonal or round walls need per-door facing) |
| C13 | `landing/Targets.java:14-24` | Landing targets: door (7,1,4), tank (1,1,7), Monitor (11,1,1), kit (8,1,7), patch (0,2,12), ovens (18,1,4), airlock (11,1,15) | yes (7 of 8 steps) |
| C14 | `hull/StarterDome.java:34-36` | `ARRIVAL_X/Z = 0` (dome built around the arrival, spawn offset by C2) | maybe |
| C15 | `StarterDome.java:85, 94, 102, 144` | locker, Field locker, bench, spawn use the C2..C7 constants (also for **old** worlds, see section 5) | yes, and must be versioned |
| C16 | `StarterDome.java:114-121` | clears y1..SIZE_Y-1 over the whole box, then places `cells(prebuiltMakers, true)` | yes |
| C17 | `StarterDome.java:175` | solar array centre at template (27,1,1), facing west | yes (3 blocks east of the hull, 5-pad apron in dome-layout section 6) |
| C18 | `story/landing/LandingService.java:289` | Landing step 7 outer-door test: door at `z == origin.z + SIZE_Z - 1` (the south perimeter row) | yes |
| C19 | `LandingService.java:322` | patch detection: placed hull plate at breach (0,2,12) | yes |
| C20 | `LandingService.java:598-620` | room brief: `roomAt` and a bounding-box test with `SIZE_X/Z/Y` | yes |
| C21 | `LandingService.java:678-688` | `outside()` bounding box (+2 margin, y > SIZE_Y+8, y < -8): **the "inside" test for suit air and Landing step 7** | yes (a box is wrong for a pod silhouette: courtyards between pods count as inside) |
| C22 | `LandingService.java:692-699` | Hab B "sealed" fact: fill from template (3,1,11) with literal cap 2000 | yes |
| C23 | `LandingService.java:743-748` | checklist chip distance and compass word use `Targets` | follows C13 |
| C24 | `story/quest/SuitAirService.java:58, 114-126` | "home" distance and recall teleport to airlock (11, 1, 15) minus 1.5 z, i.e. inside the chamber at (11.5, ·, 13.5) | yes |
| C25 | `story/quest/SampleService.java:54-76` | dome corner for worlds with no dome = arrival minus (3,4); airlock = Targets AIRLOCK; every survey site is `corner + (dx,dz)` | yes (airlock target); corner must stay a defined anchor |
| C26 | `story/quest/SiteAService.java:110`, `sample/SiteALayout.java` | Site A cairn offset from the dome corner | stays if the corner anchor stays |
| C27 | `planets/BlackoutEvents.java:58-60` | blackout wake-up at `StarterDome.spawnPos` (shelter bunk) | follows C2 |
| C28 | `planets/TravelCommands.java:55-56` | `/mars go` calls `ensure`, teleports to the spawn | follows C2 |
| C29 | `quest/QuestDef.java:10` | sites are "offsets from the dome's floor corner" | stays if corner anchor stays |
| C30 | `hull/DomeEvents.java`, `dome/DomeSeals.java:36` | cap 2,000, recheck 100 ticks | no change needed |

### 2b. Data and language

| # | File : line | What | Moves? |
|---|---|---|---|
| D1 | `pack/data/mars/quests/first_sample.json:22-24` | sites A (-70,100), B1 (140,250), B2 (-190,60) from the corner; `about` text says A is about 117 blocks from the airlock, B1 270, B2 205 | numbers follow the airlock cell: if the airlock moves more than about 5 blocks, text and test change |
| D2 | `pack/data/mars/planets/planet_1.json:11` | flat pad radius 32 around the arrival | check: a cluster of 35 x 28 plus a solar apron must fit; spec the pad if not |
| D3 | `pack/data/mars/suit_air.json` | prose "a distance of 120 blocks" for the warning example | only if the airlock distance changes a lot |
| D4 | `pack/data/mars/tags/block/airtight.json`, `not_airtight.json`, `patchable.json` | tags | add any new hull block variants (round-rim, dome-step) here |
| D5 | `pack/assets/mars/lang/en_us.json:2-8` | 7 room-brief keys `landing.room.<ROOM enum name>` (Shelter, Ops, Machine bay, Greenhouse · Hab B, Storage, Suit Room, Airlock) | yes if rooms are renamed or merged |
| D6 | `en_us.json:125-142` | Landing step and hint text: "shelter door", "tanks stand along the shelter's south wall", "Monitor is on the north wall of Ops", "locker is the barrel in Ops, south-west corner", "cracked plate in Hab B's west wall", "east machine bay", "airlock is at the south end of the dome" | yes (compass words and names) |
| D7 | `en_us.json:143, 150, 332` and `landing.skip.1`, `landing.log.5`, `quest.bell.note_ready` | "shelter wall", "Hab B sealed", "Field locker in the Suit Room" | yes if names change |
| D8 | `pack/data/mars/journal/gamerules.json:15` | blackout: "you wake in the shelter" | yes if the shelter is renamed |
| D9 | `en_us.json:386-388, 407, 423` | sample text "of the airlock" (distance and direction **computed live** from `Targets.AIRLOCK`) | no, follows C13 |
| D10 | `docs/design/messages/story-beats.md:18, 34`, `phase-1.md:36`, `story-bible.md:395` | story lines "Hab B seal cracked", "Air loss in Hab B" | Instructional Designer / Story: name of the breached annex |

### 2c. Unit tests (JUnit, `mod/src/test`)

| # | File : line | Pinned | Moves? |
|---|---|---|---|
| U1 | `mars/dome/DomeTemplateTest.java:20-31` | `roomAt` for 7 rooms, doorway, outside, roof (null) | rewrite |
| U2 | `DomeTemplateTest.java:68-103` | plan rows 23 long; cell counts: 7 doors, 1 cracked, 5 tanks, 1 Monitor, 1 reclaimer, 3 makers, 1 battery, 5+5 bunk halves, 10 glass, 32 ribbed glass, **30 lights** | rewrite counts |
| U3 | `DomeTemplateTest.java:105-148` | perimeter rim count `2*(23+16)-4`, base course > 30, one cracked, all `y < SIZE_Y`, `ROOF_FIXTURE_Y == 5`, fixtures above shelter x1-6 z1-7 | rewrite |
| U4 | `DomeTemplateTest.java:151-162` | fixtures on the roof do not change the seal (volume equality from spawn) | keep idea |
| U5 | `DomeTemplateTest.java:163-221` | lamps only over interior floor; 30 total; 6 in shelter, 6 in Ops; every room still SEALED with lamps; removing the (17,2) lamp leaks the bay | rewrite coordinates |
| U6 | `DomeTemplateTest.java:224-236` | makers capped at 5 bays | keep if 5 bays stay |
| U7 | `DomeTemplateTest.java:238-261` | required rooms (seeds at (11,4), (3,4), (18,4)) sealed while breached; Hab B leaks at (-1, 2, 12) from start (3,11); patched Hab B sealed | rewrite |
| U8 | `DomeTemplateTest.java:263-275` | seven start cells all SEALED, **total < 2,000** | rewrite starts |
| U9 | `DomeTemplateTest.java:277-290` | open door (7,4) joins shelter to Ops | rewrite |
| U10 | `mars/quest/QuestDataTest.java:35-43` | Site A is 117 ± 5 blocks from (11, 15) | update the airlock cell |
| U11 | `mars/sample/SiteALayoutTest.java` | Site A shape relative to the site, not the dome | no |
| U12 | `mars/dome/SealCheckTest.java`, `DomeStateTest`, `LifeSupportTest`, `MonitorDomeViewTest`, `MonitorLayoutTest`, `MonitorLifeViewTest`, `MonitorStormLayoutTest` | use `DomeSeals`/`SealCheck` on their own tiny ASCII rooms, not the template | no |

### 2d. Boot checks and GameTests (`mod/src/main/java/mars/selftest`)

| # | File : line | Check name and pinned fact | Moves? |
|---|---|---|---|
| B1 | `StarterDomeGameTests.java:36-47` | `scrub` clears box + 12 east + 3 margins | follows C1 |
| B2 | `StarterDomeGameTests.java:61-100` | `dome.template_placed`: makers 3, tanks 5, reclaimer 1, battery 1, panel 1, crack block; Hab B start (3,1,11); rim (0,4,5), base (0,1,5), ribbed (3,4,11) | rewrite cells |
| B3 | `StarterDomeGameTests.java:103` | `dome.habitat_variants_placed_and_airtight` | rewrite cells |
| B4 | `StarterDomeGameTests.java:129, 162, 172, 186` | `dome.template_required_rooms_sealed`, `..._habb_leaks_at_the_crack`, `..._patch_seals_habb` (**volume == 107**, line 173-175), `..._open_door_joins_rooms` (door (7,1,4), fill from (11,1,4) cap 2000) | rewrite |
| B5 | `StarterDomeGameTests.java:205-215, 282-345` | maker (16,1,1), tank (1,1,7), Ops wall (8,2,0): breach and repair cycle | rewrite cells |
| B6 | `StarterDomeGameTests.java:351-480` | `dome.lights_measured_lit_rooms`, `dome.lights_machine_bay_lit`, `dome.lights_keep_the_seal`: block-light sampling per room rectangle (shelter x1-6, Ops x8-14, bay x16-21 z1-7, Hab B z9-14, storage, suit, lock), lamp (17,4,2) | rewrite |
| B7 | `StarterDomeGameTests.java:495-501` | `dome.legacy_world_gets_no_dome` | keep |
| B8 | `LandingGameTests.java:39-42, 70-72, 97, 109-112, 205-221, 237, 370` | scrub; crack, Hab B (3,1,11), Ops locker; wall (0,1,5); doors (7,1,4), tank (1,1,7), kit use at the crack; oven floors (17+2i, 0, 6); outer door (11,1,15); 14 `landing.*` checks (locker kits, seal kit, tank readout, whole flow, airlock out and back, group patch) | rewrite coordinates |
| B9 | `QuestGameTests.java:250-262, 282` | suit air checks: inside point (8.5, 5.5), airlock from `Targets`, tank (1,1,7) | rewrite coordinates |
| B10 | `SampleGameTests.java:629-643` | `sample.dome_has_bench`: bench cell (4,10) in room GREENHOUSE; old dome gets the bench only in an empty cell | rewrite, keep legacy half |
| B11 | `BootChecks.java:334` | arrival from `StarterDome.ensure` | follows C2 |
| B12 | `DomeGameTests.java` | its own 6-wide test room, not the template | no |

### 2e. Screenshot scripts (`tools/screenshots/*.shots`) (*inferred* from a script scan, not re-run)

49 scripts run `/mars go` (which places the dome). 9 state the dome corner in a comment and use world coordinates derived from it (corner (-3, 63 or 80, -4)): `habitat_furniture`, `habitat_lamps`, `habitat_makers`, `habitat_restyle`, `slice2_life` (also `setblock 5 65 -4 air` to cut a wall), `slice4_landing`, `slice5_dust` (array centre (24,64,-3)), `sample_s3` (`tp -60.5 110 100.5` near Site A, `tp 3.5 81 8.5`), `survey_kit` (Field locker at (5,81,6)). A further 35 scripts have a camera `view` inside x -8..32, z -10..14 and 36 or so place blocks in the dome footprint (x -4..24, z -5..12). Many of these predate the dome (batch2, stage1, slice1, slice3, ...); they already collide with the placed dome today, so whether they are in use is unknown. The harness has no `-Dmars.noStarterDome` setting (grep of gradle, scripts and docs: only `StarterDome.java` mentions it). **Count: 9 dome-aware scripts to rewrite, about 35 other scripts that would show a different building.**

### 2f. Docs that state the plan

| # | File | Statement | Moves? |
|---|---|---|---|
| X1 | `docs/design/dome-layout.md` | the plan, rooms, positions, counts (the source of `PLAN`) | replace with the cluster layout (Game Designer is writing `pod-cluster-layout.md`) |
| X2 | `docs/design/landing-spec.md` 23, 69-84, 109, 142 | Hab B, walk lengths, "outside = more than 2 blocks from the bounding box" | update |
| X3 | `ARCHITECTURE.md` 2.3 (257-266), 764 (starting dome: "23 x 16", 727 plates, 46 glass, 7 doors), 947 (Field locker cell (8,10)), 963 (bench (4,10)), 993-995 (lamps 30), 2.30 | numbers and cells | update with the build |
| X4 | `docs/tech/launch-guide.md` 52-66, 125 | "23 x 16 dome", Hab B south-west annex, Dome line words | update |
| X5 | `docs/tech/life-support-spec.md` 16-27 | cap "about 700-block dome", `sealing/rules.json` (never built) | note |
| X6 | `docs/design/balance-sheet.md`, `sample-return-build-spec.md` 75, 162, `first-sample-return-quest.md`, `cairn-resource-progression.md`, `story-bible.md`, `messages/*.md`, `docs/art/*` | room names, Hab B, airlock distance, Site A distance | review by their owners |
| X7 | `HANDOFF.md` ("Hab B is now 107 air blocks") | | update after the build |

### Counts

| Group | Rows | Notes |
|---|---|---|
| 2a main code | 30 (C1-C30) | 3 files hold almost all: `DomeTemplate`, `Targets`, `LandingService` (8 sites), plus `StarterDome`, `SuitAirService`, `SampleService` |
| 2b data and lang | 10 (D1-D10) | 7 room-brief keys, about 14 Landing and quest strings |
| 2c unit tests | 12 (U1-U12): 9 in `DomeTemplateTest` (11 `@Test` methods), 1 `QuestDataTest`, 2 unaffected | |
| 2d boot checks | 12 groups (B1-B12) covering about 25 named checks (6 `dome.*` + 3 `dome.lights_*`, 14 `landing.*`, 3 to 4 in `Quest`/`Sample`) | |
| 2e screenshot scripts | 49 call `/mars go`; 9 dome-aware; about 35 near the dome | inferred |
| 2f docs | 7 groups, about 20 files | |
| **Hard-coded cells or counts that must be re-stated** | about 25 distinct cells (spawn, breach, 2 lockers, bench, 7 landing targets, 2 roof fixtures, Hab B probe cell, 3 test seed cells, solar pad, 30 lamps) and 9 pinned counts (7 doors, 5 tanks, 3 makers, 1 battery, 1 reclaimer, 5 bunks, 30 lamps, 6+6 lamps by room, Hab B 107, cap 2,000) | |

## 3. Which game systems read the plan

| System | How it reads the plan | Where |
|---|---|---|
| Landing steps (8) | `Targets.of(step)` (template cell) for the chip distance and compass; door use event, tank read, Monitor open, kit hold, patch (crack cell), Ovens (machine count, no cell), airlock (bounding-box `outside` + a hull door on the south row) | `Targets`, `LandingService` |
| Ops locker | Cell (8,7), filled with seal kits by `StarterDome.fillLocker` (group + 1, max 6) | `StarterDome.java:143-159` |
| Field locker | Cell (8,10); older domes get one in an empty cell at every arrival | `StarterDome.ensureFieldLocker` |
| Sample bench | Cell (4,10) in the Greenhouse annex; same retrofit | `StarterDome.ensureSampleBench` |
| Bunks, spawn, blackout wake-up | Spawn cell (3,1,4); blackout teleports there | `StarterDome.spawnPos`, `BlackoutEvents` |
| Tanks, makers, reclaimer, battery | Built by the template; seeds register themselves; capacity = tanks x 40. Group size sets makers (ceil(n/2)) | `DomeTemplate.cells`, `PlanetSim.lifeInputs` |
| Hull lights | 30 roof cells; placed by the template; light level 13 | `DomeTemplate.LAMPS` |
| Roof vent and dish | 2 blocks at y5 over the shelter | `StarterDome.placeRoofFixtures` |
| Shift Board, suit racks, refill points, dust-off station, greenhouse beds, Oven bays, maker bays 4-5, battery slots 2-3 | **Plan characters only. No block is placed** (default branch, lines 309-312). They exist as floor markers in docs | `DomeTemplate.cells` |
| Journal lectern | Block `LECTERN` at (9,1) in Ops; Landing step 8 uses the book item in the hotbar, not the lectern | `DomeTemplate` |
| Crafting benches | Two vanilla crafting tables at (13,1), (14,1) | `DomeTemplate` |
| Ovens | **Inventory grant** (`GrantEvents`, once per world), not a cell; Landing step 6 hint walks the player to (18,1,4) | `Targets` |
| Solar panel | Pad 1 at template (27,1,1), dust stage 1 | `StarterDome.placeSolarPad` |
| Site A direction and distance | From the airlock target (11,15) to the site offset from the corner; text and tests assume about 117 blocks, direction south-west | `SampleService.heading`, `QuestDataTest` |
| Suit recall | Teleport to (11.5, 1, 13.5) from the corner: **inside the airlock chamber** | `SuitAirService.recall` |
| Suit air "inside" | Bounding box with margin 2 | `LandingService.outside` |
| Dome seal status on the Monitor | `DomeSeals.overall()`; one word; no room name | `MonitorView.domeRow` |
| Room briefs | `Room` enum rectangles | `LandingService.showRoomBrief` |
| Monitor Air/Water/Power lines | Planet-wide, no room | `LifeSupport` |

## 4. Limits for a pod-shaped silhouette

| Question | Answer | Basis |
|---|---|---|
| Non-rectangular sealed volume? | **Yes.** The fill is a flood fill over cells; any shape of airtight shell works. The code that is rectangular is only the **placer** (`cells()` paves and roofs the whole box) and the **room/`outside` tests** (rectangles and a box). | read |
| Round roofs, domed ceilings | **Yes, as stepped full cubes.** Stairs and slabs are not airtight (`Airtight`), so a smooth curve cannot seal; use concentric rings of hull plate stepping up (the Artist's "squat stepped dome"). Each roof step is a plain `mars:hull_plate` (or a new tagged variant). `WorldProbe` treats a cell under any motion-blocking block as not open to the sky, so inner dome cells read OPEN. Needs: per-cell roof height in the template (today fixed y4), `SIZE_Y` raised (about 8), lamps on the ceiling ring above floor cells, dish and vent on the local top, and a new roof rim rule. Light level 13 reaches a 3 m ceiling easily; a taller dome centre needs the lamp ring lower, not higher. | read, *inferred* for light |
| Diagonal walls | **Yes, as staircase edges** (Artist's octagon "true 45 degree diagonals" are stairs of full cubes). A diagonal wall of single cubes is **not airtight**: the fill has no diagonal neighbours, so a one-cube diagonal line is sealed in 6-connectivity only if each step overlaps by an edge; a corner-touching diagonal leaks. Rule for the Designer: every wall cell must share a **face** with the next wall cell. | calc/inferred |
| Pod-to-pod tubes as doors | **Yes.** Tubes are 3 x 3 or 3 wide x 2 high rooms of hull plate or glass with a hull door; axis-aligned only (door facing today is east or south by hard-code, the new template needs per-door facing from the plan). A diagonal link must be a stepped axis-aligned corridor. | read |
| Hull glass tunnels | **Yes.** `hull_glass` is airtight and in the tag; a glass roof is motion-blocking so the heightmap test does not call it open sky. Painted glass is not a separate rule. | read |
| Does "too big" (2,001 cells) limit a bigger cluster? | **No for this cluster** (about 1,000 to 1,200 cells fully joined, *calc rough*, against 2,000). It would limit a Phase 2 "village of pods" if the player opens every door and leaves them open: that reads TOO_BIG. The cap is a Java constant; raising it is cheap (one line, linear in probe cost) but the Monitor wording says "Too big to check" and should keep making sense. Recommendation: **keep 2,000**; add a unit test that the template's largest door-connected set is under 1,500 (leaving about 25 % growth). | read, calc |
| Separate pods joined by airlock doors, or one dome with interior doors? | See the recommendation below. | |

### Recommended sealing model: one **dome** (one planet state), many sealed **volumes** (one per pod), doors as the only separators

This is not a new engine: it is how the code already works. `DomeSeals` already keeps one entry per seed and reduces them to one word; an open interior door joins two volumes and "they seal or fail together" (dome-layout 5.5). The recommendation:

1. **One Planetary Monitor** (one world-visible Dome line, one "Dome stable" gate, one leak penalty), in the control pod. No second Monitor per pod: `overall()` already says LEAKING when any seed leaks, and a second Monitor would only add a second seed.
2. **Every pod is its own air volume when its doors are closed.** Every air cell belongs to exactly one pod volume (tubes are split at a door in the middle so each half belongs to a pod volume and none is unseeded).
3. **Every pod that must be airtight holds at least one seed** (an O2 tank for a bunk pod, the Monitor for control, makers, reclaimer, battery for the machine pod). Exactly one pod, the **breached annex** (today Hab B), holds no seed on purpose: that is what lets the cracked plate leave the game playable (dome-layout 5.4, landing-spec L9). A pod with no seed is **not checked**.
4. **Door states:** closed = airtight, open = joins the two volumes. An open tube door means "pod A seals only if pod B seals". Existing behaviour already means: if the player leaves the shelter-to-annex door open while the annex is cracked, the shelter leaks. The cluster keeps that (it is the lesson). The pods that should survive a leaking neighbour are those whose connecting door the player keeps closed.
5. **Outer airlock:** the airlock chamber stays between a pod and the outside with an inner and an outer door. The interlock (slice 6, not built) is needed more than before: a cluster has more doors in series.
6. **Optional, small:** expose the per-seed status the registry already stores (`DomeSeals.status(seed)`, `volume(seed)`) so the Monitor Dome row can name the leaking pod ("Leaking: Pod C"). Today it says only "Leaking". Cost: a pure function plus a lang key plus `MonitorView`. I recommend this, because a six-pod cluster with a one-word "Leaking" is a worse game than a 7-room dome with the same word. This is an ill-structured trade-off (learning feedback vs build cost), noted under Decisions.

**Why not "each pod a dome with its own Monitor":** a Monitor per pod would multiply the Dome line, the gate state and the leak penalty without a rule for how they combine; the planet-wide `overall()` would stay the only consumer anyway. It would also make the Monitor the "pod identity", which it is not.

## 5. Migration: old worlds

| Fact | Detail |
|---|---|
| Today | `StarterDomeData` stores **only the origin**; `ensure` places the template only when `origin == null`. An old world has its old dome and is never re-placed (read). |
| The hazard | Everything in section 2a reads **constants**, not the stored dome: `Targets`, `outside()`, `roomAt`, the two `ensure*` retrofits, `recall`, the Landing patch cell, `facts`. If the constants change to the cluster, an old world would (a) get a Field locker and bench **placed into an empty air cell of the old dome at the new offsets** (a stray block in the old shelter or in the open), (b) point the Landing chips at the wrong cells, (c) use the wrong "inside" box (suit air would drain inside old rooms, or not outside), (d) recall the player to a cell that is not the old airlock. (*inferred* from the code paths; no test covers it.) |
| Required | A **layout version** in `StarterDomeData` (absent = 1, new = 2) and a frozen v1 layout: keep today's `DomeTemplate` constants, `Targets`, `Room` and the `outside` box as `DomeLayoutV1`, selected by the stored version. All readers in 2a go through a `DomeLayout` obtained from the level (`StarterDome.layout(level)`), never through static constants. New worlds store version 2. Unit test: a v1 save loads, returns the v1 spawn, targets and rooms. GameTest: `dome.legacy_world_keeps_old_dome` (place v1, call `ensure`, nothing outside the old box changes, no stray blocks). |
| Planets with no life model | Unchanged: `ensure` returns null, no dome (`dome.legacy_world_gets_no_dome` stays). |
| Optional upgrade command | A `/mars dome upgrade` is **possible but not recommended in the first build**. It would have to (1) refuse unless an op runs it, (2) require the old dome's box and the new cluster's box to be free of non-template blocks, (3) not call `startLifeSupport()` (it would reset the tank fills), (4) keep the Planetary Monitor state and machine registry consistent (removing blocks fires `onRemove`; placing fires `onPlace`), (5) not overwrite anything the players built (**the cluster is larger than the old box**, so it would collide with player builds around the dome and with the east solar apron). Treat as a separate task after the owner asks for it. Suggest instead: an old world keeps its dome; a new world gets the cluster; a teacher can start a new world. |

## 6. Safe build plan

Order of changes (each step builds and passes the tests before the next; Gradle/Spotless as in `AGENTS.md`):

| Step | Change | Done when |
|---|---|---|
| 1 | **Introduce `DomeLayout` (pure interface)**: spawn, breach, rooms, targets, lockers, bench, airlock, solar pad, inside test, bounding box. Wrap today's `DomeTemplate` as `DomeLayoutV1` **without changing behaviour**. Switch all section 2a readers to `StarterDome.layout(level)`. Save a `layout` int in `StarterDomeData` (absent = 1). | 628 unit tests and 287 boot checks unchanged (`RESULT PASS passed=287`); new test: v1 save round trip |
| 2 | **Replace the plan format** with a layered, data-friendly one: per-cell roof height, a void character (no floor, no roof), per-door facing, named rooms as cell masks. Prefer a JSON file under `pack/data/mars/dome/` read through a pure parser in `mars.dome` (ArchUnit: no Minecraft), because the Game Designer and Artist then edit data, not Java. A Java-string plan is acceptable if the owner wants less work. | Parser tests on a toy 2-pod plan |
| 3 | **Write `DomeLayoutV2` from the Game Designer's `pod-cluster-layout.md`** (pods, tubes, rooms, seeds, annex with the breach, locker, bench, spawn, airlock). Add the new roof/hull block variants if the Artist wants a ring look (tags: D4). | Unit tests below pass on the plan alone |
| 4 | **New placer**: floor and roof only on plan cells; clear the whole bounding box; roof fixtures on the local top; solar pad relative to the cluster's east side; flat-pad check (cluster plus apron within radius 32 of the arrival or move the arrival). | `StarterDomeGameTests` rewritten for V2 |
| 5 | **Retarget** Landing `Targets`, room briefs, `outside()` (see below), `recall` cell, Hab B-equivalent fact, site distances (`first_sample.json` text, `QuestDataTest`), lang (D5-D8), then docs. | boot and Landing checks pass; owner walkthrough |
| 6 | Optional: Monitor names the leaking pod; airlock interlock. | after the owner's decision |

**"Inside" must change in step 5.** Replace the bounding box with a **footprint test**: inside = the player's block is in the layout's footprint mask (a pure `contains(x,y,z)` on plan cells, including tubes and the airlock chamber) or within 1 block of it. Rationale: courtyards between pods are open ground; a bounding box would let the suit air stop draining in a courtyard. Cost: one set lookup per player per second (today a few comparisons). Do **not** use the sealed volume as the test: it would make a player standing in the unseeded annex or a leaking pod "outside" and would flicker with every breach.

**New tests required (pure unit tests first, GameTests second):**

| # | Test | Level |
|---|---|---|
| T1 | Every room is reachable from the airlock chamber by **door-only paths** (breadth first over walkable cells treating hull doors as passable and other airtight cells as walls, 6-neighbour, y1 and y2 for the 2-high door) | unit |
| T2 | Every pod is **SEALED in isolation with its doors closed** (fill from a cell in each pod) | unit + GameTest |
| T3 | Cutting any one wall or roof cell of a pod makes that pod OPEN_TO_OUTSIDE, and **only** pods joined to it by open doors; for every pod and every wall cell kind (wall, roof step, glass, lintel) | unit (loop over all hull cells of one pod per kind) |
| T4 | Flood fill from each seed cell covers **exactly the intended room** (and from the Monitor, with all doors opened, the whole cluster stays under 1,500 cells) | unit |
| T5 | Every seed-required room contains at least one seed; **only the annex** has none | unit |
| T6 | Counts preserved: 30 lights (or the new documented number), bunks (5 beds = 10 cells), 5 tanks, 3 makers (group 5), 1 battery, 1 reclaimer, 7 locker kits (group 5 + 1 capped at 6) | unit + `dome.template_placed` |
| T7 | Breach block position equals the layout's breach cell, it is `mars:not_airtight`, a seal-kit patch on it seals the annex | unit + GameTest |
| T8 | Field locker cell and sample bench cell are **inside the footprint, on floor cells, reachable from the airlock by door-only paths** (T1 applied to those cells), and equal the layout constants | unit |
| T9 | Hab B air count equivalent: the annex volume with the bench = documented number (today **107**) | unit + boot check (replaces line 173-175) |
| T10 | Roof: every air cell has an airtight cell or a motion-blocking block above it (no sky leak through a step), every ceiling lamp is above air and below nothing but hull | unit |
| T11 | `inside(x,y,z)` footprint test: true for every walkable cell and the airlock chamber, false 3 blocks outside, false in a courtyard cell between two pods | unit |
| T12 | v1 world: place V1, `ensure`, nothing changes; v2 world: places V2 once | GameTest |
| T13 | Door facing: every door cell's facing is perpendicular to the wall run it sits in | unit |
| T14 | Site A distance: `|(siteA - airlock)|` within 117 ± 5 or the test data updated with the new airlock | unit (`QuestDataTest`) |
| T15 | Probe cost guard: the largest connected set of the V2 layout is under the cap with 25 % margin | unit |

**Effort (unverified, estimates for one agent session each, not measured):** step 1 about 1 to 1.5 days (mechanical, many call sites); step 2 about 1 to 1.5 days; step 3 about 0.5 to 1 day once the layout is fixed; step 4 about 1 day; step 5 about 1 day plus lang and docs 0.5 day; tests (T1-T15) about 1.5 days; screenshot scripts and re-shooting about 1 day; migration test and optional upgrade 0.5 day (upgrade command excluded). **Total roughly 7 to 10 working days; the concept itself is not included.** The largest risk to the estimate is the roof profile (variable height) and the many screenshot scripts, not sealing.

## 7. What the concept must provide so the build can follow

A one-page spec from the Game Designer and Artist containing, as data a parser can read:

1. A **block-grid plan**, one character per block, per y-slice or with a roof-height map; plan characters for void (no floor, no roof), hull, glass, door (with facing), breach, every machine and furniture block, floor-marker-only characters (so no mistaken blocks).
2. **Rooms as cell sets** (pod names for the briefs, a lang key per pod), and which room is which: control pod (Monitor, lectern, benches, locker), bunk pod, machine pod, annex with the breach, storage, suit room (Field locker), airlock chamber.
3. **Seed placement** and the rule that only the annex is unseeded; the Monitor wall position with at least one interior face.
4. **Door list**: each tube door and the airlock pair, with facing, and which volumes each joins. Open doors in the plan are an error.
5. **Exact cells** for: spawn, breach (+ height), Ops locker, Field locker, sample bench, 5 bunks, 5 tanks, makers, reclaimer, battery, Landing step targets (door, tank, Monitor, kit, patch, ovens, airlock), outer door, roof fixtures, solar pad and any array apron, 30-ish lamps (or a lamp rule), and the **airlock chamber recall cell**.
6. The **anchor**: which corner is the "dome corner" for Site A and the other survey sites (keep it, or give the new offsets), and the distance from the airlock to Site A (today about 117 blocks, south-west).
7. **Dimensions**: overall box (x, z, y), roof heights, tallest point; a footprint check against the 32-block flat pad around the arrival.
8. The **annex story name** (Hab B appears in 6 story and lang lines) and whether the Landing patch step keeps "a crack in the annex wall".
9. **Counts the tests may pin**: lights, bunks, tanks, makers (group 5), air in the annex, total air if all doors are open.
10. Roof ring blocks and tag decisions (new block ids, or variants of hull plate).

## Decisions needed

1. **Sealing model.** Recommend one Planetary Monitor, one planet state, one volume per pod, doors as separators, one unseeded breached annex (section 4). *Ill-structured* (learning vs build vs fun: one volume for the whole thing is simpler and fails more together; pods are a better game and need pod names on the Monitor). Needs Game Designer, Instructional Designer, Artist, owner.
2. **Does the Monitor name the leaking pod?** Recommend yes (cost: small, section 4.6). *Ill-structured* (feedback quality vs scope).
3. **Optional `/mars dome upgrade` for old worlds.** Recommend **no**; old worlds keep the old dome, new worlds get the cluster. *Well-structured on the cost side, a scope call for the owner.*
4. **Keep the 2,000 cap.** Recommend yes. *Well-structured.*
5. **Which footprint rule for "inside".** Recommend the layout footprint mask. *Well-structured.*

## Handoffs

> **To:** Lead Game Designer · **Problem type:** well-structured
> **Problem:** The layout must be buildable by a parser and testable.
> **Context:** `docs/team/reports/2026-11-29-technical-lead-dome-redesign-dependencies.md` section 7.
> **Needed from them:** `pod-cluster-layout.md` with the ten items in section 7 (grid, rooms as cell sets, seeds, doors with facing, exact cells, anchor and Site A distance, dimensions, counts, annex name, roof blocks).
> **Done when:** the Technical Lead can write `DomeLayoutV2` and tests T1 to T15 without a design question.

> **To:** Lead Artist · **Problem type:** well-structured
> **Problem:** Stepped dome roofs need full cubes; the pod brief says "low stepped dome", which is compatible, but tubes, diagonals and rings must be full cubes in `mars:airtight`.
> **Context:** `docs/art/pod-cluster-look.md`; section 4 above.
> **Needed from them:** the list of new hull variants (ring, step, tube, hatch ring) with ids, and confirmation that no sealing block is a slab, stair or pane.
> **Done when:** every new block is in tag `mars:airtight` or is a decorative block above the roof (like the dish and vent).

> **To:** Lead Instructional Designer · **Problem type:** ill-structured
> **Problem:** Landing steps and feedback say "Hab B", "shelter", "Ops", compass words and "south end of the dome"; and the Monitor says only "Leaking".
> **Context:** `en_us.json` 2-8, 125-150; `messages/story-beats.md` 18, 34; `landing-spec.md`.
> **Your view (Technical Lead):** rename by key only; keep the 8 steps; keep one unseeded annex with a crack; naming the leaking pod on the Monitor supports C2 (failure and repair) better than one word.
> **Needed from them:** pod names, the annex name, Landing step and hint wording for the cluster, and a decision on the leaking-pod line.
> **Done when:** the lang keys D5 to D8 and the story lines D10 are final.

> **To:** Lead Game Designer / owner · **Problem type:** well-structured
> **Problem:** Flat pad radius 32 vs a 35 x 28 cluster plus solar apron.
> **Context:** `pack/data/mars/planets/planet_1.json:11`.
> **Needed from them:** state whether the cluster must sit inside the pad (I can move the arrival point or widen the pad in data).
> **Done when:** the footprint check in the plan passes.

## Risks

| Risk | Effect |
|---|---|
| Changing `DomeTemplate` constants without a layout version (section 5) | Old worlds get stray lockers, wrong chips, wrong "inside" box; suit air breaks silently. Highest risk. |
| `outside()` is a bounding box | A cluster with courtyards drains or fails to drain suit air wrongly. |
| Stepped roof or diagonal wall with a corner-only join | Invisible leak; the Monitor says LEAKING with no visible hole. T3 and T10 catch it. |
| Heightmap-based sky test | A tube without a roof reads OUTSIDE (good) but an overhang next to a wall-mounted Monitor can read TOO_BIG (known gap). |
| Door left open between a sealed pod and the cracked annex | The sealed pod leaks and the whole group pays the leak (already true today). With more doors this will happen more often; consider the airlock interlock and the "which pod" line. |
| Flat pad radius and `StarterDome` assumes flat ground | A bigger footprint may stand on a ramp; the floor is the top layer at the arrival column only. |
| 49 screenshot scripts, 9 dome-aware | Large re-shoot cost; some may already be stale (unknown). |
| Estimates | Unverified; the build plan may grow if the roof profile needs a new block model. |
| Not re-run | I did not run the build or tests in this task; all facts are from reading the code on this branch. |
| Doc inconsistency | ARCHITECTURE 2.3 says "10 seeds in 4 rooms"; the plan gives 11 in 3 rooms (group 5). Dome-layout says "about 700" air; I count about 662 closed, 676 open (calc). |

## Shared model updates

* **Term:** "dome" in the code means **a seed and the volumes on its faces**; the planet state is `overall()` across all seeds. A pod cluster is one dome in the game's words and many volumes in the code's words. Suggest the glossary say "volume" for one sealed room.
* **Decision proposed (owning doc `ARCHITECTURE.md` 2.3, pending owner and Game Designer):** one Monitor, per-pod volumes, only the annex unseeded; layout versioning in `StarterDomeData` before any template change.
* **Lesson:** a template change touches about 25 hard-coded cells in 6 main files, 12 unit/boot groups, 9 screenshot scripts and 20 docs. Future layout work should go through one `DomeLayout` object, not static constants.
