# Technical Lead: re-check of the merge audits against the real integrated tip (2026-11-29)

Tip checked: `bb1bc83` (`0.4.3-stage3-navigation`), branch `claude/elegant-brown-anu1ci`. Source of findings: the three reports of 2026-11-28 on the superseded scratch branch `merge/elegant-into-awesome` (read with `git show`; the scratch branch and any worktree were not touched). Scratch-only means the finding was about the hand merge or a tool that exists only there. Nothing here changes a design decision; decisions are listed in section 4.

## 0. Handoffs received

The brief asked for a re-check of every finding with evidence and small fixes of clear defects only. Accepted. Two of the scratch tools are not on the tip (`tools/audit/ids.py`, `AuditGameTests`, boot check `migration.every_old_schema_loads`); I used scripts over the files instead (commands in section 5) and did not port them.

## 1. Done

Commits on `claude/elegant-brown-anu1ci` (one commit, see the git log):

| Change | Why |
|---|---|
| Deleted 9 dead lang keys: `monitor.storm.label.{warn,active,over,clear}`, `monitor.storm.value.{warn,active,over}`, `monitor.storm.over.detail`, `monitor.cause.storm_sunlight` | No reader in `mod/src` or `pack/data` (literal and prefix search); the live keys are `monitor.storm.expected` and `.active` |
| Deleted `pack/data/mars/storms/dust_storm.json` | No reader (`IndexDefinitions` reads `hazards/dust_storm.json`); it carried the old 2-sol storm and 12 to 20 sol gaps, which contradict the live data |
| Removed the primitive `PlotScale.topFor(double,double)` overload; tests now call the live `Double` overload with the same expected values | The Monitor screen calls the boxed overload (1.2 x goal via `GoalLine.TOP_FACTOR`); the unit tests were testing the other one |
| `ArchitectureTest` pure-package list now includes `mars.fauna..` | Package has no Minecraft imports |
| `planet_1.json` note: `noise_settings/mars_planet` to `noise_settings/planet` | The file is `noise_settings/planet.json` |
| `ARCHITECTURE.md` 2.27: sentence recording the two deletions and the live storm numbers | Keep the historical section honest |
| `docs/tech/launch-guide.md`: new "Landing and journal book commands" table | Commands existed with no entry (`/mars landing ...`, `/mars journal give`) |

### Build (real output, run twice, the second after the last edit)

`cd mod && ./gradlew spotlessApply build runGameTestServer --offline`: **BUILD SUCCESSFUL**, `MARS-SELFTEST RESULT PASS passed=240 failed=0`, unit tests **568 run, 0 failed** (HANDOFF 0l says 567; the extra one came in with the later navigation commits, not with my edits).

### Jar in `downloads/`

`downloads/mars-terraforming-0.4.3-stage3-navigation.jar`, sha256 `dd305faf177a375439369c65f5bad828768692b901e252e55ad8f2c2c4fb8e4c`, is **not stale**. I unzipped it and the fresh build (`mod/build/libs/mars-0.4.3-stage3-navigation.jar`, sha256 `e782bfef6c03bf2c5ac622f5cbb480e25b2738b69d58d43a8ab6a4a16fdb42f0`) and ran `diff -rq`: the only differences are my four edits above (`en_us.json`, `planet_1.json`, `PlotScale.class`, the deleted `storms/` file). Version and name match `mod_version`. I did not replace it; it will differ from the next build by those edits, which change no behaviour a player can see.

## 2. Findings table

Status: **applies** (still true on the tip), **fixed** (fixed on the tip before me, or by me today), **n/a** (scratch-only).

### 2.1 Blockers and important (Technical Lead audit F-, Game Designer GD-)

| Original id | Status | Evidence | Action / decision | Who |
|---|---|---|---|---|
| GD-01 blocker: no tool to mine ore | **applies** | `pack/data/minecraft/tags/block/needs_stone_tool.json` lists `hematite_ore`, `vesicular_basalt`, `impact_breccia`, `gypsum_vein`, `sulfide_vein`, `carbonate_rock`; `needs_iron_tool.json` lists `magnetic_ore`; `MarsTerrainBlocks` uses `requiresCorrectToolForDrops` (lines 51 to 157). `starter_chest.json` has table, furnaces, buckets, coal, copper, redstone, seeds, no tool. `grep` for pickaxe, hammer, stick in `pack` and `mod/src/main` finds only `TerrainGameTests:767` (the test gives itself an iron pickaxe). No recipe makes a tool; vanilla pickaxes need sticks and Mars has no wood. Cairn commits since `ba8591e` (`git diff --stat`) touch only dome briefs and Landing text. A fresh survival player cannot get iron. Not played in a client | Decision D-1 (field tools: which, what they cost). Not fixed: a design call | Game Designer, owner |
| GD-02 / F-1: Phase 1 machines have no craft path after sol 0 | **applies** | `pack/data/mars/recipe/` has 23 files; none for `solar_panel`, `battery`, `regolith_oven`, `oxygen_maker`, `planetary_monitor`, `hull_glass`, `hull_glass_ribbed`, `hull_plate_base`, `hull_plate_rim`, `hull_light`, `roof_*`, `habitat_bunk`, `stowage_crate`. Gate caches (`pack/data/mars/gates/*.json`) give coils, cores, coal, furnaces, buckets, glass 8 at Phase 3 only. Starting grant: 2 Ovens once per world. `recipe_costs.json` `playableRecipes` lists only `hull_plate`, `o2_tank`, `hull_door`, `panel_brush`, and its own `source` text says machines "need a design call". `docs/tech/launch-guide.md` line 57 still says "the six machines cannot yet" | Decision D-2. Not fixed | Game Designer, owner |
| F-2 / GD-02: `water_reclaimer` and `regolith_outgasser` recipe vs `recipe_costs.json` | **applies** | `recipe/water_reclaimer.json`: 5 iron, 2 copper, 1 glass, 1 bucket (pattern IGI/CBC/III). Table: Fe 6, W 2, G 4. `recipe/regolith_outgasser.json`: 8 iron + `heater_coil`. Table: Fe 10, W 6, G 2, B 6. Neither is in `playableRecipes`, so `RecipeCostsTest.everyPlayableRecipe...` never compares them | Decision D-2 (which wins). Then add both to the test | Game Designer |
| GD-16 bricks cannot exist | **applies** | `recipe/seal_kit.json` line 9 uses `minecraft:brick`; `recipe_costs.json` B column | Decision D-3 (use the red-sandstone stand-in) | Game Designer |
| F-3 / GD-05 starting supplies overlap | **applies** | `starter_chest.json`: table 1, furnace 2, bucket 2, coal 16, copper 4, redstone 10, seeds. Caches: `dome_stable` coils 4, furnace 2, coal 16; `phase_2_begins` filter 3, core 6, bucket 2, coal 16; `phase_3_begins` glass 8. By Phase 2: furnaces 4, buckets 4, coal 48 | Decision D-4 | Game Designer |
| GD-06 caches per player vs chest per world | **applies** | `GateCaches.java:22` "once per player and planet"; `GrantEvents.giveStarterChest` "once per world" (first player). A group of 5 gets 5 caches | Decision D-4 | Game Designer, owner |
| GD-03 / F-5 / F-14 two journals, two chat pointers, `/mars journal` under two roots | **applies** | Book: `story/landing/JournalBook`, `pack/data/mars/journal` (8). Screen: J key (`JournalClient`), `pack/data/mars/story/journal` (5). Pointers: `landing.journal.pointer` (`LandingService:443`) and `journal.pointer` (`LearningService:110,131`). `sky_stylized` exists in both folders. `/mars journal [n]` is `LearningCommands:52`, `/mars journal give` is `LandingCommands`; Brigadier merges them without error | Decision D-5 | owner |
| GD-04 Dome stable burst, "relay" used twice | **applies** (not re-measured; text and caches unchanged) | `gates/dome_stable.json` cache plus `gate.supply.*` plus journal pointers plus Landing text | Design | Game Designer |
| GD-07 Cairn doc contradicts built systems | **applies** | `docs/design/cairn-resource-progression.md` line 29, 33 (rack, "essential cargo one grant per planet") vs per-player caches | Design | Game Designer |
| GD-08 sample loop designed four times | **applies** (docs unchanged; new Cairn first-EVA prototype commits 14f74e0, bb1bc83 add a fifth) | `git log` | Design | Game Designer |
| GD-09 exploration-finds vs built ores | **applies** (docs unchanged) | `docs/design/exploration-finds.md` | Design | Game Designer |
| GD-10 / F-4 Monitor vocabulary clash | **applies** | `en_us.json` `monitor.row.air` "Air", `monitor.row.water` "Water" (lines 32 to 33) beside `monitor.row.oxygen` "Oxygen", `monitor.row.co2`, `monitor.row.hydrosphere` "Surface water" (279 to 296); `monitor.gate.dome_stable.progress` "Life support..." | Decision D-6 (labels) | Lead Instructional Designer |
| GD-11 Monitor pages spec predates the build | **applies** | `ui-specs.md:61` and `f1-storm-spec.md:22` still say "Dome tab" | Docs | Game Designer, Instructional Designer |
| GD-12 two oxygen models never explained to the player | **applies** (no journal line found) | `grep` journal data | Design | Game Designer |
| GD-13 / (8) F8 guard on vat, scrubber, maker | **applies** | `en_us.json` `block.mars.algae_vat.tooltip` "swaps CO2 for oxygen" (289), `carbon_scrubber.tooltip` "locked into rock" (291), `oxygen_maker.tooltip` "splits carbon dioxide into oxygen" (176). `SeedKitContentTest` and `GroundLadderContentTest` guard kits and the ground ladder only, not these tooltips | Decision D-7. A test cannot be added until the rule is chosen | Game Designer, Instructional Designer |
| GD-14 / (5) storm numbers | **fixed on the tip** (code and data); docs partly stale | Live data `pack/data/mars/hazards/dust_storm.json`: first storm sol 14 standard (4.5 classroom), length 0.75 (0.5), later gap 8 to 14, length 0.5 to 1.0, warning 1.0 in both. The terrain-line file with 2 sols and 12 to 20 was an orphan: deleted today. Stale text left: `docs/design/ui-specs.md:347` ("length 2 sols", classroom lead 0.25), `docs/design/balance-sheet.md` merge note | Mark ui-specs section 10 superseded by `f1-storm-spec.md` | Game Designer |
| GD-15 DESIGN gate table vs gate files | **applies** | `DESIGN.md:74` Hydrosphere unlocks algae vats; `gates/hydrosphere.json` unlocks `[]`; vats unlock at `phase_3_begins.json` | Doc | Game Designer |
| GD-17 owner-facing docs | **applies in part** | `INSTALL.md` jar link is current (fixed). `INSTALL.md:83` still lists `/mars storm start` (does not exist: `get`, `schedule`, `end`). `docs/tech/launch-guide.md` header says `0.3.0-stage3-a`, lines 48 and 57 stale | Producer owns INSTALL (report only). Launch guide rewrite after the owner's P1 | Producer, Technical Lead |
| GD-18 terrain machine models vs reference rule | **applies** (art state unchanged) | `v3` models still referenced; tooltip band wording | Art | Lead Artist |
| GD-19 / F-6 / (6) two pace switches and a dead option | **applies, and worse than reported** | On the tip nothing reads `pace.classroom` or `group.size`: `grep CLASSROOM\|GROUP_SIZE mod/src` finds only the definitions in `MarsServerConfig` (lines 14 to 35); `MarsServerConfig.pace()` has no caller (F-7). `PlanetManager.pace` uses `PaceData` only. The single live switch is `/mars pace standard [1-5]`; `/mars pace classroom` is hidden by `classroom_enabled: false` (`IndexCommands:69`, `PlanetGameTests:1172`). `launch-guide.md:57` and `:48` still advertise the options | Decision D-8 | owner |
| F-7 pace constants in code and data | **applies** | `Pace.java:25` `new Pace(1.0, 1, 24_000, 100)` and `pace.json` `sol_ticks` 24000, `step_ticks` 100; no test pins them (the scratch test `theJavaPaceConstantsMatchPaceJson` was not on the tip) | Fold into D-8 (delete `MarsServerConfig.pace()`) | Technical Lead after D-8 |
| (4) which journals are live | see GD-03 | both live | | |
| (9) F-21 save schema and migration tests | **applies** | `PlanetState.CURRENT_SCHEMA = 8`; load paths for schemas 4, 5, 6 and the terrain schema 6 storm are tested (`FrostSinkTest`, `DomeGameTests:300`, `StarterDomeGameTests:494`, `HazardGameTests:345`, `PlanetSimTest:150` newer refused). No test loads every schema 1 to 7 in one place, and none checks the `life` store for schema 7. Scratch commit 9f90144 holds such a check | Port it as a small follow-up (not done: it needs its own break-it-once proof) | Technical Lead |
| F-1 etc. "registry/id collisions" | **no collision found** | The game boots (240 boot checks); no duplicate lang keys (Python `object_pairs_hook`, 316 keys, 0 duplicates, 0 empty); no duplicate command path (list of `literal` chains in section 5); `mars.dome`/`mars.journal` etc. are plain packages | None | n/a |

### 2.2 Minor

| Original id | Status | Evidence | Action | Who |
|---|---|---|---|---|
| F-8 / GD-21 two `topFor` overloads | **fixed today** | `PlotScale.java` now has one; tests changed to `5.0` style, values unchanged, 568 pass | Done | TL |
| F-9 `GoalLine.next` production-dead | **not applicable on the tip** | `MonitorView.java:656` calls `GoalLine.next` | None | |
| F-10 / GD-20 dead storm lang keys | **fixed today** (9 keys); `ui-specs.md` section 10 still documents them | `en_us.json` | Mark superseded | Game Designer |
| F-11 specified but unwired keys | **applies** | No reader for `monitor.cause.oven`, `monitor.cause.dusty`, `monitor.cause.polar_frost.read_more`, `monitor.plot.caption`, `journal.entry.header`, `journal.no_such_entry`, `landing.hint.4.empty`. `monitor.plot.rescaled` is tested (`LangWordingTest:45`) but also unread | Left: they are in ui-specs; wire or delete is a design call | Game Designer |
| F-12 orphan art | **applies** | `blockstates/habitat_bench.json`, `models/block/habitat_bench.json`, `stowage_bag.json`, `hull_light_off.json` unreferenced; `HabitatAssetsTest:68` asserts the bench lang key; textures `habitat_wall_velcro`, `water_reclaimer_open`, `environment/clouds_density` unreferenced | Wire or delete | Lead Artist |
| F-13 no loot table for `hull_plate_cracked`, `solar_panel_canopy` | **applies** (probably intended) | `ls pack/data/mars/loot_table/blocks` | Confirm | Game Designer |
| F-15 launch guide missing commands | **fixed today** (landing, `journal give`); `/mars debug forecast close` listed with `open` | `launch-guide.md` | | TL |
| F-16 any player can skip the Landing | **applies, by spec** | `LandingCommands`: `skip`, `skip_step` have no `requires` | None | |
| F-17 ArchUnit coverage | **fixed today** for `mars.fauna`; `mars.learning..` is already in the list on the tip | `ArchitectureTest.java:22-37` | | TL |
| F-18 / GD-26 tank has no machine state, naming | **applies** | art unchanged | | Lead Artist |
| F-19 balance-sheet section numbers | **no defect** | tests pass | | |
| F-20 `planet_1.json` note path | **fixed today** | | | TL |
| F-22 `outside_air` and `.pinned` identical text | **applies** (maybe intended) | `en_us.json:120-121` | Leave | |
| GD-22 "x" in `grant.cache` | **applies** | `en_us.json:275` "Supply drop received: %s × %s." | Wording (CR-T7b) | Instructional Designer |
| GD-23, GD-24, GD-25, GD-27, GD-28 | **applies** (docs and tuning; not re-measured; GD-25 needs a real run) | `TEAM.md` Decision Log last dated 2026-11-26; `BACKLOG.md` | Docs | Producer, Game Designer |

### 2.3 Producer audit (F01 to F25)

Most were about the scratch merge and its publish plan. Re-check on the tip:

| Original id | Status | Evidence |
|---|---|---|
| F03 publish plan, no way back | **n/a** (scratch only; the tip was integrated by Codex in `ba8591e`) | |
| F01 / F07 start-here chain stale | **applies in part** | `AGENTS.md` section 6 is still "State as of 2026-11-27", lists slice 6 (sky) as a good task, code map omits `terrain`, `dimension`, `hazards`, `story`, `habitat`. `HANDOFF.md` newest section 0l (ba8591e, 567 unit) predates 0.4.3; the real count is 568 / 240 |
| F02 INSTALL and downloads | **fixed except one line** | Jar in `downloads/` current (section 1). `INSTALL.md:83` `/mars storm start` wrong (Producer file; report only) |
| F04 duplicate BACKLOG ids 57 and 59 | **applies** | `BACKLOG.md` lines 129 and 130, 134 and 222 |
| F05, F21 BACKLOG row 49T and hygiene | not re-checked in detail (Producer) | |
| F06 Codex lane rows, F17 CX-6 | not re-checked (Producer) | |
| F08 five baselines | **applies in part** | `AGENTS.md` and `HANDOFF` still carry old counts; `downloads/README.md` says 568 / 240 (correct) |
| F09 ROADMAP | **fixed in part** | `ROADMAP.md:441` was updated for the integration; the Stage 3 checklist not re-checked |
| F10 ARCHITECTURE order | **applies** | `grep '^### 2\.'`: 2.19, 2.26, 2.27, 2.24c, 2.24e, 2.24d, 2.19c, 2.25, 2.20, 2.21, 2.22, 2.23, 2.24, 2.24f, g, h, i, b, a, j |
| F11 wrong cross-references | **applies** | `LearningCommands:24`, `LearningService:19`, `PaceData:13`, `terrain/package-info:4`, `MarsChunkGenerator:35` cite "2.20" (now dome and life support); `index/sim/MachineDef:96`, `PlanetSim:195` cite "2.23i" (now 2.24i) |
| F12 two descriptions of pace; storm text | **applies** | 2.26 and 2.19c both describe pace; 2.23 and 2.27 both mention the storm |
| F13 launch guide two builds in one | **applies** | header `0.3.0-stage3-a`; lines 48, 57 |
| F14 `TEAM.md` behind | **applies** | latest dated row 2026-11-26 |
| F15 classroom hidden but advertised | **applies** | see GD-19 |
| F16 decisions that disagree | **applies** | see D-5 and D-8 |
| F18, F22, F23, F24, F25 | not re-checked (Producer docs) | |
| F19 saves already owned by the owner | **n/a** in the sense of the merge; on the tip, schema 8 refuses newer, loads 4 to 7 | `PlanetSimTest:150` |
| F20 scope: breadth before P1 | **applies** | owner's P1 not recorded |

## 3. Counts

By original id (Technical Lead F-1 to F-22, Game Designer GD-01 to GD-28, Producer F01 to F25: 75 findings):

| Status | Technical Lead | Game Designer | Producer | Total |
|---|---|---|---|---|
| Still applies | 15 | 25 | 12 | **52** |
| Fixed (on the tip before me, or by me today) | 5 | 3 | 2 | **10** |
| Not applicable (scratch-only or no longer true) | 1 | 0 | 2 | **3** |
| Checked, no defect | 1 | 0 | 0 | **1** |
| Not re-checked (Producer document rows) | 0 | 0 | 9 | **9** |

Blockers still open: 2 (GD-01 no tool to mine ore, GD-02 no craft path for Phase 1 machines). The scratch-only audit tools (`tools/audit/ids.py`, `AuditGameTests`) are not counted.

## 4. Decisions needed (all for the owner, with a recommendation)

| # | Decision | Type | Recommendation |
|---|---|---|---|
| D-1 | A hand tool so a fresh player can mine (GD-01). Today the first iron cannot be mined | ill-structured (fun, authenticity, scope) | Smallest fix first: add one reference-based tool (rock hammer) to the Lander stock and tag it for the six `needs_stone_tool` blocks; make the full field-tool set a later item. Needs Game Designer for the item, SME for the real tool |
| D-2 | Craft path for Phase 1 machines, and which cost wins (GD-02, F-2) | ill-structured | Keep `recipe_costs.json` as the source; give solar panel, battery, oxygen maker, Oven a counted-stack "assembly bench" (cost 10 to 24 does not fit the 9-slot grid); make `RecipeCostsTest` cover every machine. Until then, a lost machine is unrecoverable |
| D-3 | Seal kit uses `minecraft:brick` which Mars cannot make (GD-16) | well-structured once chosen | Use the red-sandstone stand-in already used for the filter cartridge |
| D-4 | Repeated furnace, coal, bucket drops; caches per player vs per planet (F-3, GD-05, GD-06) | ill-structured | One source per need: drop the second furnace and the repeat coal; give the cache once per planet (first player online) |
| D-5 | Which journal stays (GD-03, F-5) | ill-structured, values | J screen as the reading surface, book as the Landing prop that opens it, one chat pointer |
| D-6 | Dome "Air" and "Water" vs planet "Oxygen", "Surface water" (GD-10) | ill-structured | "Dome air" and "Dome water" |
| D-7 | F8 guard on vat, scrubber and maker tooltips (GD-13) | ill-structured | Re-key F8 to the first vat placed and show the gas wording after the lock; until then strip gas names from vat and scrubber tooltips |
| D-8 | Remove `pace.classroom` and `group.size` server options, which do nothing (GD-19, F-6, F-7) | well-structured | Remove both, fix `launch-guide.md` lines 48 and 57; `/mars pace` stays the one switch. I did not remove them: it changes a config file players may already have |

## 5. How I checked (reproducible)

- Lang: Python `json.load` with an `object_pairs_hook` counting keys; dead-key search with literal and prefix greps over `mod/src` and `pack`.
- Commands: `grep 'literal("'` across `mod/src/main/java`; leaf paths are unique: `machines`, `index {get,advance,set,export}`, `checkpoint {save,list,restore}`, `gate {list,latch}`, `pace`, `monitor`, `guidance`, `journal [n]`, `journal give`, `debug forecast`, `pause`, `resume`, `session`, `dust {get,set}`, `storm {get,schedule,end}`, `landing {...}`, `go`, `back`, `learning export`.
- Items vs recipes: `ls pack/data/mars/recipe`, gate `cache` lists via Python, `recipe_costs.json`.
- Orphan art: loop over `blockstates/*.json` and `models/block/*.json` with `grep`.
- Jar: `unzip` both jars into scratch dirs, `diff -rq`.
- Build: section 1.

## 6. Handoffs

> **To:** Game Designer · **Problem type:** ill-structured
> **Problem:** D-1, D-2, D-3, D-4 above: no tool to mine ore, no craft path for Phase 1 machines, bricks, repeated supplies.
> **Context:** table 2.1; `pack/data/mars/recipe/`, `recipe_costs.json`, `starter_chest.json`, `gates/*.json`.
> **Needed from them:** one ruling per row; then the Technical Lead can change data and tests without asking.
> **Done when:** a fresh survival player can obtain iron, and every machine has an obtain path that `RecipeCostsTest` checks.

> **To:** Lead Instructional Designer · **Problem type:** ill-structured
> **Problem:** D-6, D-7 and GD-22 wording.
> **Needed from them:** labels for the dome and planet rows; the F8 rule for vat and scrubber tooltips; "of" for the multiplication sign.
> **Done when:** `LangWordingTest` has a guard for the chosen rule.

> **To:** Producer · **Problem type:** well-structured
> **Problem:** `INSTALL.md:83` lists `/mars storm start`; `AGENTS.md` section 6 and `HANDOFF.md` top are stale (568 unit tests, 240 boot checks at 0.4.3); BACKLOG ids 57 and 59 are duplicated; `TEAM.md` Decision Log stops at 2026-11-26.
> **Done when:** the commands and counts match this report.

> **To:** Lead Artist · **Problem type:** well-structured
> **Problem:** orphan `habitat_bench`, `stowage_bag`, `hull_light_off` models and three textures (F-12).
> **Done when:** each is wired or removed (the bench also needs `HabitatAssetsTest:68` changed).

## 7. Risks

- GD-01 and GD-02 together mean a first playtest stalls at the first iron and cannot rebuild a lost machine. Not played in a client by me; the evidence is data and code.
- Nothing in the game would tell an operator that the two server options are dead.
- Phase 2 and 3 content exists on top of an unplayed Phase 1 (Producer F20).

## 8. Shared model updates

- Lesson: three audits found problems that came from a hand merge; on the integrated tip about one in five of them is already gone and the rest are design gaps rather than merge errors. Re-checking against the real tip before acting avoided fixing things that were scratch-only.
- Lesson: an unreferenced data file with a different number in it (the old `storms/dust_storm.json`) looks like a second source of truth; delete orphans when their reader is removed.
- Terms: **integrated tip** = the shared branch after Codex's `ba8591e` and later commits.
