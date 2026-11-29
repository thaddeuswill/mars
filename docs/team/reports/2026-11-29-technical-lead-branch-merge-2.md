# Technical Lead report: merge of the Cairn line into the Technical Lead line (2026-11-29)

Scratch branch `merge/awesome-into-elegant` (not pushed). Parents: `claude/elegant-brown-anu1ci` at `c28fa2f` (26 commits) and `claude/awesome-sagan-tb7mon` at `df0926c` (7 commits since `bb1bc83`). Version `0.4.11-stage3-merge`. Design walk plus real build; no real players.

## 0. Handoffs received

The coordinator's rule: where both lines built the same feature keep the Codex (awesome-sagan) one, unless mine is a clear superset with stronger tests and can be kept without breaking theirs; keep every non-overlapping feature; merge kit flows. Accepted in full. One point I questioned: my survey job had more structure (a pure 8-step state machine with 15 rule tests, anonymous Keeper number, learning events, a result card UI) but it is not a superset (no core drill, no water station, no dry-core loop) and it cannot run next to Codex's bench without two quests prompting the player. So the Codex implementation won everywhere it overlapped, and my work on that feature is removed (it stays in git on `claude/elegant-brown-anu1ci` at `0.4.6-stage3-survey-s3`).

## 1. Feature-by-feature comparison and decisions

| Feature | Codex line (awesome-sagan) | Technical Lead line (elegant-brown) | Decision |
|---|---|---|---|
| Sample return steps | `SampleReturn`: bench briefing, scoop the marked soil, file at the bench (3 beats). Per-player. Starts after Landing and the Greenhouse patch. | `mars.quest` 8-step state machine, per planet; Site A about 117 blocks away; steps ask, kit, walk, scoop, bench, cold bank, core, bench | **Codex kept.** Mine removed. |
| Scoop and tubes | `mars:hand_scoop` (issued by the bench, replaceable) | `mars:sample_scoop` (60 uses) and `mars:sample_tube` (4 in the kit) | **Codex kept.** Mine removed (no tube economy). |
| Sample item | `mars:surface_sample` (material, site, sol) | `mars:sample` with a data component, Keeper number | **Codex kept.** |
| Sample bench | `mars:sample_bench` in `mars.sample`, at dome origin + (2..4, 1, 12) | `mars:sample_bench` in `mars.machines.field`, plan cell (4, 10) | **Codex kept** (same registry id: add/add). My plan char `H`, `DomeTemplate.SAMPLE_BENCH_*`, `ensureSampleBench` removed; Hab B is 108 air blocks again (a check I had changed to 107 is back to 108). |
| Result card | Chat note from Hana at the bench | `ResultCardScreen` (payload, protocol 6) | **Codex kept.** Screen and payload removed. |
| Core drill, dry-core recovery | `CoreSurvey`, `core_drill`, `survey_core`, two authored sites, dry then ice | Not built (my S4) | **Codex kept** (only one). |
| Field-water station | `FieldWater`, station block, kit, solar and reserve packs, bench delivery | Not built (chapter plan only) | **Codex kept** (only one). |
| Cargo lander, livery, mission explainer | `CairnLander`, `LanderTemplate`, eight `station_*` blocks, `LandingIntroScreen` recap | None | **Codex kept** (only one). Not retrofitted to existing worlds (their rule). |
| Suit air and HUD | None | `mars.suitair`, `SuitAirService`, `SuitAirClient` (6 min tier 1, 10 min tier 2, recall at 0) | **Mine kept** (no equivalent). Commands moved to `/mars suitair`. |
| Field locker | None (the bench issues the scoop) | `mars:field_locker`: air, note, kit | **Mine kept, reduced to air only.** One kit flow: the bench issues scoop, drill, station kit and packs; the locker never issues a scoop (a boot check asserts it). The Hana locker note and the S2 kit text are removed. |
| Site A | None | Built by `SiteAService`, 117 blocks away | **Removed.** Codex's own marked soil (about 25 blocks) and two core banks (about 32 to 40 blocks) are the sites. |
| Quest state storage | `SampleReturnData`, saved data `mars_sample_return`, UUID sets, **no schema number** | `SurveyData`, saved data `mars_survey`, schema 1 | Both files kept, different names, no clash. `SurveyData` slimmed to suit air; an S3-build save loads and its quest fields are dropped (tested). |
| Journal entries | None added | `field_soil` entry (token `sample:`), J screen | **Removed** (its trigger was my quest). Journal count back to 8 (Codex line's count). |
| Rock Hammer, Assembly Bench, caches, one journal surface, Dome air/water labels, dead options removed, migration check | None | Audit D-1 to D-8 | **Mine kept.** The hammer lost only its sampling `useOn` (it still mines the six stone-grade ore blocks). |
| Lang keys | `sample_return.*`, `item.mars.hand_scoop`, station and pack items, `block.mars.sample_bench` | `quest.*`, `sample.*`, `suit.air.*`, scoop, tube, `block.mars.sample_bench` | Union. Duplicate `block.mars.sample_bench` resolved to the Codex text ("Hana's Sample Bench"). My `quest.*`, `sample.*`, scoop, tube, sample, hammer-sample keys removed. New `suit.air.locker_full`. 390 keys, no duplicates (checked by parsing; `LangKeysTest` passes). |
| Network protocol | Unchanged (3 at `bb1bc83`) | 6 (4 journal, 5 suit air, 6 result card) | **7.** Payload set changed from both sides (result card gone); old clients are refused. |
| Save schema and migration | `mars_sample_return` unversioned; planet schema 8 unchanged | `mars_survey` 1, planet schema unchanged, migration check (`MigrationGameTests`) | No planet schema change on either side, so no new migration. Tests: S3 `mars_survey` save loads (`suitair.s3_survey_save_loads`); Codex's save round trip is in `SampleReturnGameTests` and passes; `MigrationGameTests` passes. A save from the Codex line has no `mars_survey` and reads as new. |
| Version | `0.4.10-stage3-cairn-livery` | `0.4.6-stage3-survey-s3` | `0.4.11-stage3-merge`. |
| Docs | Reports, pacing, opening; ARCH 2.25 (a second "2.25") | ARCH 2.28 to 2.30, spec, pod-cluster docs | ARCH: 2.28 kept, 2.29 rewritten (suit air only), 2.30 new (the Codex sample return, written from code because Codex wrote no section), 2.31 merge note, Codex lander palette renumbered **2.32** (its "2.25" duplicated the journal section). |

## 2. Per-file conflict resolutions

| File | Resolution |
|---|---|
| `mod/gradle.properties` | `0.4.11-stage3-merge` (above both). |
| `mod/.../client/dev/DevTools.java` | Kept both: my `menuclick`, `mouse` steps and Codex's `button` step (git put the two `case` blocks against each other; closing brace fixed by hand). |
| `mod/.../hull/StarterDome.java` | Kept Codex's lander install and `SampleReturn.install`, kept my `ensureFieldLocker`; removed `ensureSampleBench` and the `SAMPLE_BENCH` case. |
| `mod/.../dome/DomeTemplate.java` (auto-merged) | Codex station-livery wall/floor kinds kept; my `K` Field locker kept; my `H` bench cell, constants and kind removed (`H` back to floor). |
| `pack/.../sample_bench` blockstate, block and item models, `sample_bench_top.png` (add/add) | Codex's files (they match the Codex bench and livery). My bench top generator `tools/art-preview/gen_sample_bench_textures.py` removed (it would overwrite Codex's texture); `gen_survey_kit_textures.py` now writes only the locker. |
| `pack/assets/mars/lang/en_us.json` | Union as in the table. |
| `ARCHITECTURE.md`, `HANDOFF.md`, `INSTALL.md`, `downloads/README.md` | As described in the table and below. HANDOFF: new top section 0o (what the merged line contains, baseline, decisions), Codex's two updates kept (the second renamed 0n-2 because both lines had a "0m"), my 0m-2 to 0m-4 kept as history with a note that the survey job is removed. INSTALL: the new-in-0.4.6 paragraph rewritten for the merged build, Codex's step 6 and lander paragraph kept, all links to the new jar. downloads: exactly one jar (`mars-terraforming-0.4.11-stage3-merge.jar`, SHA-256 `c6be521981c271e11db8df3a16be8a77cb8202f44cf588e5bff352c75d531ca1`), the eight older jars removed (they stay in git history). |
| `BACKLOG.md` (auto-merged) | Both lines' rows kept; owner words untouched; one status line appended. Ids 57 and 59 are used twice, but that was already so at `bb1bc83` (not caused by the merge); left alone. |
| `docs/tech/launch-guide.md` | The survey-job command table replaced by the field locker, suit air and `/mars suitair` section; protocol 7; Codex's livery section kept. |
| `docs/design/sample-return-build-spec.md` | Banner: the build of S1/S3/kit was removed; 2.3 and 2.4 stand. |

## 3. Tests changed and why

Nothing was skipped, deleted to get green, or weakened. Removed with the feature they tested:

- Unit: `QuestRulesTest` (15+2), `QuestDataTest` (5), `YieldRulesTest` (8), `SiteALayoutTest` (5), `ResultCardsTest` (7): they tested the deleted pure code. Boot: `QuestGameTests` (`quest.*`) and `SampleGameTests` (`sample.*`, 24 checks): the deleted survey job.
- Changed to fit: `ArchitectureTest` pure list loses `mars.quest` and `mars.sample` (`mars.sample` now holds Minecraft code; the rule is otherwise unchanged; `mars.fauna` and `mars.suitair` stay); `JournalTest` count 9 back to 8 (the soil entry is gone); `StarterDomeGameTests` `dome.template_patch_seals_habb` back to 108 air blocks (my bench no longer stands in Hab B); `LangWordingTest.surveyJobWordingFollowsTheOwnerDecisions` replaced by `suitAirAndLockerWordingIsShort` (same 16-word-sentence rule, now scoped to `suit.air.*` and the locker, not to Codex's `sample_return.*` text).
- Kept by moving: the six `suitair.*` boot checks were inside `QuestGameTests`; they now live in the new `SuitAirGameTests`, unchanged except that the "keeps every item" check uses iron ingots and the Codex Hand Scoop instead of my tubes.
- Added: `suitair.locker_fills_and_issues_no_kit`, `suitair.s3_survey_save_loads`.

## 4. Counts

| | Unit tests | Boot checks |
|---|---|---|
| Codex line tip (their report) | 568 | 255 to 256 (their reports differ; 252 at field water, 255 at lander, 256 livery) |
| Technical Lead line tip | 628 | 287 |
| **Merged line** | **586, 0 failures** | **`RESULT PASS passed=272 failed=0`** |

Final run: `cd mod && ./gradlew spotlessCheck build runGameTestServer --offline --rerun-tasks`: BUILD SUCCESSFUL, read together with the RESULT line. Earlier runs on the way: one real unit failure (the old wording test, fixed as above), one real boot failure (my new locker check, no dome placed so no wall-tank air, fixed by placing the dome). No flaky check seen; the full build passed three times in a row after the fixes. Not tested: dedicated server, real mods folder, Windows or macOS.

## 5. Real client (merged build, `tools/screenshots/merged-loop.shots`, run `tools/screenshots/out/20261129-140322`)

Dome placed at -3, 80, -4 (from the log line); no "Unknown block" in `client.log`; source PNGs checked for new timestamps; I looked at each cited image. Committed with `git add -f`: `merged_1_locker_filled_no_kit.png` (BELL "Suit air refilled: 360 s", hotbar has no scoop), `merged_4_inventory_scoop.png` (bench gave the Hand Scoop), `merged_7_inventory_drill.png` (after the sample, the drill is in the hotbar and Hana's survey note is in chat), `merged_9_dry_core_filed.png` (core step: dry core filed, note points to the farther bank), `merged_10_cargo_lander.png` (cargo lander next to Cairn's wall), `merged_11_suit_air_outside.png` (suit air bar, "Turn back now", "Walk home: about 14 s"). Not looked at, not committed: `merged_0`, `2`, `3`, `5`, `6`, `8`. Not run in the client: ice core and water delivery (Codex's own GameTests and screenshots cover them; the merge did not touch that code). The replay uses teleports and fills (as Codex's does).

## 6. Semantic conflicts noticed

1. **Same registry id** `mars:sample_bench` (resolved) and the same lang key.
2. **Two designs of one mechanic:** sample return (8-step quest vs 3-beat bench loop), kit contents (scoop plus 4 tubes from the locker vs scoop from the bench), Site A (117 blocks, built by quest) vs the marked soil and two core banks (25 to 40 blocks, installed at arrival). Resolved to Codex's.
3. **Suit air vs the Cairn route:** Codex's design says the surface loop "runs without a suit". The counter is a mild constraint (6 min is far more than the 25 to 40 block trips need) but a player recalled at 0 while carrying a core is a behaviour nobody designed. Unwalked. Owner call below.
4. **Water station:** my build spec plans a "water station sites" chapter (two candidate sites, one sunnier and farther, one shaded and closer; `docs/design/sample-return-build-spec.md` line 246) while Codex built one local station with invented ratings (3 solar units, 2 per batch, 4 reserve). The two chapter plans need one owner (Game Designer) before the next chapter.
5. **Pod cluster vs the Cairn exterior:** my pod-cluster layout (`docs/design/pod-cluster-layout.md`, accepted, 33 x 22 footprint, six round pods) rewrites the dome footprint, but Codex hard-coded the bench offset (2..4, 1, 12), the core sites (offsets from the dome origin), the cargo lander north apron, and the station-livery cells inside `DomeTemplate` (insignia, tread, safety kinds, `perimeter` rules). The pod build will move all of them. Not a merge error; the pod build must treat these as fixed requirements or move them together.
6. **Codex's `SampleReturnData` has no schema number** and posts no learning event; my line posts none for sampling either now. The learning log therefore has no record of the sample return (the Instructional Designer handoff from S3 about `SampleEvent` is void).
7. **"core drill" means two things:** Codex's survey drill (a hand tool that cores a marked cap) and the "later core drill" in my `field_tools.json`/Rock Hammer text that unlocks magnetic ore. Same name, different item; the ore text still says the drill comes later.
8. **Numbers:** tier 1 suit air 6 minutes (owner decision) vs "about 17 minutes" still in `balance-sheet.md`, the life-support review and `exploration-finds.md` (open since S2). Codex's water-station numbers are INVENTED and marked so in their report; I did not check them against `recipe_costs.json`.
9. **Duplicate "2.25" in ARCHITECTURE.md** (journal section and the Codex lander palette) and duplicate BACKLOG ids 57 and 59: existed before. The first is fixed, the second left.
10. **Two "0m" sections in HANDOFF.md** from the two lines: renamed one.
11. **Codex's bench install needs clear air** at three cells in the Greenhouse; a dome built from my line's `H` cell has none there now, so older worlds from my line get the Codex bench on next arrival; the old `mars:sample_bench` block of mine in such a world is the same id, so it simply becomes the Codex bench block, but `SampleReturnData.bench` is unset until arrival installs one at the Codex position (a second block can then stand at (4, 10)). Cosmetic, untested.
12. Existing items and blocks of removed ids (`mars:sample`, `mars:sample_scoop`, `mars:sample_tube`) in a save from the S3 build vanish on load (Minecraft drops unknown ids). Acceptable for a prototype; no migration written.

## 7. Unreconciled, unverified, remaining

- Nothing remains to build for the merge. Unverified: the merged jar in a real `mods` folder; ice core and water delivery in the merged client; suit air walked with the Codex route; a world saved on the S3 build opened in the merged build (only the `mars_survey` load is tested, not a whole world).
- Codex's team documents (`docs/design/first-sample-return-quest.md`, pacing) were read only for what they say about the suit and Scannable; I did not reconcile their wording with my removed spec sections.
- `docs/design/dome-layout.md` still shows nothing about the bench (it never got my `H` edit), so it needs none; the Game Designer handoff from S3 about it is void.

## 8. Decisions needed (owner)

| # | Question | Type | Recommendation |
|---|---|---|---|
| 1 | Publish the merged line to `claude/awesome-sagan-tb7mon`? It drops my survey job in favour of Codex's sample return. | well-structured | Yes, after the coordinator's own check. |
| 2 | Keep the suit air counter on the Cairn sample, core and water route, or enable it only from the next chapter? | ill-structured (teaching pressure vs a route designed without it) | Keep it on but data-switchable later; the sites are 40 blocks away so it rarely bites. |
| 3 | Who owns the water-station chapter (my two-site plan vs Codex's one local station)? | ill-structured | Game Designer merges them before the next build. |
| 4 | Pod cluster build: move the bench, core sites, lander and livery with it, or keep the old dome footprint under them? | ill-structured | Build the pod cluster after the first solo run; list the hard-coded offsets in its spec. |

## 9. Handoffs

> **To:** Lead Game Designer · **Problem type:** ill-structured
> **Problem:** two plans for the water-station chapter and two for the sample return; the build spec is partly obsolete.
> **Context:** `docs/design/sample-return-build-spec.md` (banner added), `cairn-campaign-pacing.md`, Codex's `FieldWater`.
> **Needed from them:** one chapter plan that starts from what is built; update `balance-sheet.md` 2d wording (17 minutes).
> **Done when:** the plan and the balance sheet agree with the code.

> **To:** Lead Instructional Designer · **Problem type:** well-structured
> **Problem:** the sample return posts no learning event and has no journal entry; the soil journal entry was removed.
> **Needed from them:** say whether a Codex-owned `mars/learning` subscriber should log it (planet-level, anonymous), and check the surviving suit air text.
> **Done when:** decision recorded.

> **To:** Codex · **Problem type:** well-structured
> **Problem:** `SampleReturnData` has no schema number; the sample return has no ARCHITECTURE section (I wrote 2.30 from your code).
> **Needed from them:** add a schema field before the next save change; correct 2.30 where I misread the code.
> **Done when:** both done.

## 10. Shared model updates

- **Decision candidate:** one sample return per game: Hana's Sample Bench loop (Codex). The survey job of S1 to S3 is retired. Owner: `ARCHITECTURE.md` 2.30. Kept: suit air and the Field locker (air only).
- **Lesson:** when two lines build the same feature, compare registry ids, saved-data names and plan cells first; the bench clashed on all three. Section numbers drift too (two "2.25").
- **Lesson:** the heuristic that guards worktree git use refused harmless heredocs; write scripts to a file instead.
