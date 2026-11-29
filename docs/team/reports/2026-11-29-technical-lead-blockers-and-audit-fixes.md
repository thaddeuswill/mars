# Technical Lead: the two audit blockers and decisions D-1 to D-8 (2026-11-29)

Branch `claude/elegant-brown-anu1ci`. Verified with `cd mod && ./gradlew spotlessApply build runGameTestServer --offline`: **BUILD SUCCESSFUL, 576 unit tests, 0 failures, `MARS-SELFTEST RESULT PASS passed=248 failed=0`** (baseline 568 and 240). Both the Gradle result and the RESULT line were read.

## 0. Handoffs received

- Owner accepted D-1 to D-8 as recommended (BACKLOG): accepted, all built.
- Coordinator note on the field kit (`first-sample-return-quest.md`): accepted. The hammer is `mars:rock_hammer`, generic. I did not add a scoop or drill. **Overlap to resolve:** the starter chest now holds one hammer, and `cairn-campaign-pacing` and the BACKLOG say the field kit "with scoop and rock hammer" is issued by BELL when Hana asks for the sample. Recommendation: the kit must not issue a second hammer (the player already has one from the Lander stock); it issues the scoop, suit, scanner and pouch. If the design prefers the kit to carry the hammer, remove the one line from `pack/data/mars/terrain/starter_chest.json` and the test in `ConductorOresContentTest`, but then ore cannot be mined before the first sample request. The Ops locker (`StarterDome.fillLocker`) holds only seal kits and is not touched.

## 1. Done

### Group 1 (blockers)

| Item | What | Where |
|---|---|---|
| D-1 | `mars:rock_hammer`: `PickaxeItem` on a custom stone tier, 120 uses (INVENTED; mirrored in `pack/data/mars/field_tools.json`, test compares), in the starter chest, craftable (2 + 1 iron ingot, no sticks). Tooltip names the Apollo geology hammer (VERIFIED, field-tools.md) and says it wears out. **magnetic_ore (iron tier) is left for the later core drill**: cheapest honest choice, nothing is blocked because redstone is in the starter chest (10) | `mod/src/main/java/mars/machines/RockHammerItem.java`, `recipe/rock_hammer.json`, lang |
| D-1 proof | Boot checks with a survival `FakePlayer`: with every starter chest item except the hammer, the six stone-tool ore blocks give 0 drops; with the hammer all six drop (real `destroyBlock` path), the hammer takes damage, magnetic ore still gives 0 | `mod/src/main/java/mars/selftest/FieldToolGameTests.java` (`tools.*`) |
| D-2 | `mars:assembly_bench`, **unpowered** (a worktable: a blackout must never stop a rebuild). Right-click opens a server-side 9 x 3 chest menu showing 14 parts with the cost as item text; a click builds from counted stacks read from `recipe_costs.json` (`benchRecipes`). Solar panel, battery, Oven, oxygen maker, water reclaimer, outgasser, Planetary Monitor, hull plate base and rim, hull glass and ribbed glass, hull light, roof vent and dish. Craftable (crafting table + 4 iron) and one is in the starter chest. Tooltip: "Game-sized version of a real idea" with the ISS Maintenance Work Area (NASA; confirmed from a web search summary, page not opened) | `AssemblyBenchBlock`, `BenchMenu`, `BenchCosts` (pure) in `mars.machines` |
| D-2 which cost wins | **The table wins** (Game Designer decision; one source). `water_reclaimer` (12 items) and `regolith_outgasser` (24 items) cannot be 3 x 3 recipes, so both static recipes were deleted. The Outgasser keeps the heater coil as its gate part (`parts` map in the table), because `gate-input-items.md` and the gate cache give coils for it. I added invented costs for the Monitor and hull parts, marked INVENTED in the file | `recipe_costs.json` |
| D-2 tests | `RecipeCostsTest`: every item in the table is exactly one of grid recipe or bench recipe (a static file exists iff playable); the two former disagreements are pinned; the bench parser reads the real table; the 27-slot limit. `seal_kit` was missing from `playableRecipes`; added. Boot: `bench.recipes`, `bench.refuses_when_short`, `bench.builds_solar_panel` (exact counts taken) | tests |
| D-3 | Brick stand-in is red sandstone (`materials.B`, `seal_kit.json`) | data |

Placeholder icons: `tools/art-preview/gen_field_tool_textures.py` (add-only, never overwrites); listed in `docs/art/w1-placeholder-textures.md`.

### Group 2 (audit fixes)

| Item | What |
|---|---|
| D-4 | `CacheLedger.claimOncePerPlanet`: the first player online when a gate latches (or the first to arrive) gets the cache; others get one chat line (`grant.cache.shared`); a late joiner gets none (the resupply request covers shortages); old per-player saves count as claimed. Removed from caches: `dome_stable` furnace 2 and coal 16, `phase_2_begins` bucket 2. |
| D-5 | The J screen is the one surface. Landing entries (8) are sent in the same payload with literal text (`JournalPayload.Entry` gained `title`, `text`; protocol "4"); ids `landing:*`. The written book is a one-page prop; right-click cancels the vanilla screen on both sides and opens the J screen; opening completes Landing step 8. `landing.journal.pointer` removed; `journal.pointer` stays. `/mars journal` is registered only in `LearningCommands` (`open`, `give`, `<n>`, list). |
| D-6 | Lang text of `monitor.row.air` and `monitor.row.water` is now "Dome air" and "Dome water" (keys unchanged); test pins both and the 24-character label limit for all `monitor.row.*`. |
| D-7 | The forecast data folder is empty (no F8 data format), so no re-key. Gas names stripped from the vat and scrubber tooltips; the maker tooltip no longer names CO2 but keeps "oxygen" (its own product, in its name). `LangWordingTest` guards all three. **Gap:** the maker's block name "Oxygen Maker (CO2)" still names CO2 (not in D-7's list). |
| D-8 | `pace.classroom` and `group.size` removed from `MarsServerConfig` (also `pace()`); `launch-guide.md` item 6 rewritten; `/mars pace` is the one switch. |
| Migration | `MigrationGameTests` (`migration.every_old_schema_loads`): schemas 1 to 8 load from one full save with fields stripped per schema, resave as current, a newer schema is refused. Break-it-once: changing the gates rule (`schema >= 3` to `>= 4`) made it FAIL with "schema 3 loaded wrong"; restored. |

### Supply tally (furnace / bucket / coal / table)

| When | Before | After |
|---|---|---|
| Sol 0 (starter chest) | table 1, furnace 2, bucket 2, coal 16 | same (the one source) |
| Ops locker | seal kits only | same |
| After Dome stable | furnace 4, coal 32 | furnace 2, coal 16 |
| After Phase 2 begins | furnace 4, bucket 4, coal 48 | furnace 2, bucket 2, coal 32 |
| Per player in a group of 5 | caches x5 | one cache per planet |

Coal 16 at Phase 2 is the only repeat left, on purpose: a resupply request re-sends half of the latest drop, so without it a player who burned the chest coal could never refill fuel. Decide if you prefer none.

## 2. What I saw (real client, software GL, Xvfb)

Screenshots `tools/screenshots/out/20261129-023547/` (also `mod/run-shots/screenshots/`, PNG times 02:36, new): `blockers_1_starter_chest.png` (Lander Supply Chest: hammer, table, bench, furnace x2, bucket, coal 16, copper, redstone, seeds), `blockers_2_bench_screen.png` (the bench list with 14 parts), `blockers_3_bench_after_build.png` (after one click, 6 iron, 4 copper and 8 glass were taken and a solar panel is in the hotbar), `blockers_4_monitor_rows.png` ("Dome air" row). `Unknown block` in the client log: 0. Script `blockers.shots` (new dev step `menuclick <slot>`).

## 3. Not verified

- Real survival play by a person; the first-iron path was proved with a fake player only.
- Two real clients for the cache hand-out; dedicated server; Windows/macOS.
- The J screen with the Landing entries in a real client (the payload and the server list are boot-checked; the screen was not screenshotted); the book right-click cancel on the client.
- The hover text of the bench items (cost lines): not in a screenshot (the dev tool cannot hover). The client may flicker for a tick on a click.
- The hammer icon is a placeholder and thin; the real art is the Artist's.
- `INSTALL.md` and `downloads/mars-terraforming-0.4.3-stage3-navigation.jar` are stale (they do not contain this work). I did not touch them.

## 4. Decisions needed

| # | Decision | Type | Recommendation |
|---|---|---|---|
| 1 | Does the Cairn field kit issue its own hammer? | well-structured once chosen | No; the chest hammer is the first field tool |
| 2 | Keep the Phase 2 coal (16)? | ill-structured (never hard-block vs one source) | Keep; it makes fuel refillable by the request |
| 3 | Maker block name "Oxygen Maker (CO2)" names CO2 | ill-structured (F8 guard) | Rename to "Oxygen Maker" at the same time as the F8 re-key |

## 5. Handoffs

> **To:** Lead Artist · **Problem type:** well-structured
> **Problem:** replace placeholder PNGs `item/rock_hammer.png`, `block/assembly_bench_top.png`, `assembly_bench_side.png`.
> **Done when:** real art with the same file names; the table in `docs/art/w1-placeholder-textures.md` is updated.

> **To:** Producer · **Problem type:** well-structured
> **Problem:** `INSTALL.md` and `downloads/` do not contain these changes; BACKLOG ids were already duplicated (I used 73).
> **Done when:** the jar and install text match the next build.

> **To:** Lead Instructional Designer · **Problem type:** ill-structured
> **Problem:** the J screen now shows eight Landing entries beside five gate entries with different unlock rules; "unlocked at: your shift notes" is my wording. Also the F8 re-key rule is still open.
> **Needed from them:** wording and order; the F8 rule.

## 6. Risks

- Server-side chest menu: the client predicts the pick-up of a display stack; the server corrects. Not seen as a bug in the screenshot run, but not tested on slow links.
- Anyone with saves from the old caches: old claims count as claimed, so nobody else gets a cache; resupply requests cover it.
- Protocol 4: an older client jar cannot join (by design).
- `Journal.build` and its unit tests are now unused by production code (dead code, left for a cleanup).

## 7. Shared model updates

- Lesson: "one source per need" is a rule about supply, and a consumable (coal) needs the refill path to carry it; check the resupply refill before deleting a repeat.
- Term: **Assembly Bench** = the unpowered counted-stack builder (`mars:assembly_bench`); **bench recipe** = an item in `recipe_costs.json` `benchRecipes`.
- Decision recorded here (owner accepted D-1 to D-8): table costs win; caches are once per planet; the J screen is the only journal reading surface.
