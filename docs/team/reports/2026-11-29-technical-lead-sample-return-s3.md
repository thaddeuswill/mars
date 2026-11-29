# Technical Lead report: sample-return slice S3 (2026-11-29)

Branch `claude/elegant-brown-anu1ci`. Spec: `docs/design/sample-return-build-spec.md` S3. Design walk plus real build; no real players.

## 0. Handoffs received

| Handoff | Answer |
|---|---|
| Coordinator defaults for the S2 decisions (re-issue cooldown 120 s, drop the dock block and the 3 s refill delay, tier 1 = 6 min) | Accepted. `reissue_cooldown_seconds` is 120 in `first_sample.json`; the wait line now counts seconds (it counted minutes and would have said "3 min" for a 2-minute wait). Nothing else changed in S2. |
| Core kit stand-in item or quest flag | **Quest flag only.** `bench_a` complete is the fact S4 reads to issue drill, tubes and battery. A placeholder item would have to be removed again and could be taken for the real kit. |
| Tube "consumed or filled" | **Consumed and replaced:** one empty tube becomes one `mars:sample`; the bench keeps nothing. Tubes are not a resource (free re-issue every 120 s). |
| Bench "greenhouse repaired" flag | Kept false. The bench works once the job passes the scoop step. |

## 1. Done

Commit `aa2b139` (code, data, tests, art) and a docs and screenshots commit.

- **Pure** (`mars.sample`, `mars.quest`): `YieldRules` (rules from `pack/data/mars/samples/yields.json`, first match wins), `ResultCards`, `SiteDirection`, `SiteALayout`, `QuestRules.benchOpen`. Block categories are tags `mars:sample_loose|basalt|duricrust|ice` (`pack/data/mars/tags/block/`).
- **Item and component:** `mars:sample` (stack 1) with `mars:sample` (material, east and south of the airlock rounded to 10, sol, Keeper number, planet, site id). No name, no account id, no free text. The Keeper number is new: `SurveyData.keeperNumber` (1, 2, 3 per planet, saved with the player record; the save schema stays 1 with optional fields).
- **Sampling:** `SampleScoopItem` and `RockHammerItem.useOn` call `SampleService.useTool`. Scoop on loose soil with basalt within 6 blocks gives `regolith_beside_basalt` (the quest sample), without basalt `loose_regolith`; hammer on bare basalt gives `basalt_chip`, on duricrust `duricrust_chip`; scoop on duricrust or ground ice gives a hint and nothing. Needs an empty tube, fewer than 8 samples carried, and a planet. One use of wear. The block stays. `SampleEvent` is posted on the bus for the learning log (planet level: material, site, sol, Keeper number).
- **Bench:** `mars:sample_bench` (`SampleBenchBlock`, no block entity) at cell (4, 10) in the Greenhouse annex (plan char `H`); older domes get it in the empty cell at arrival. Right-click with a sample: shut message if the job has not reached the bench (sample kept), refusal for another planet's sample (kept), otherwise consume, record, latch `bench_a`, fire the journal token, send the card. Empty hand: last card again. Client `ResultCardScreen` (protocol 6): title, text, "Next" line with direction and distance to the cold bank, "Coring is not in this build yet." until S4, and the label "Game-sized version of a real idea: Phoenix carried tiny ovens and a portable lab to Mars" (TEGA and MECA row, `docs/science/machine-references.md`, VERIFIED quote there).
- **Site A:** `SiteAService`, built once per planet when step 1 is complete (data offset x -70, z 100 from the dome corner): two 3 x 2 x 2 basalt outcrops, a sand disc, a 3-block cairn with an orange banner. It reads the ground per column, so it is independent of the terrain mode. BELL gives the direction and distance when the kit is handed out; arriving within 12 blocks latches `site_a`.
- **Journal:** `pack/data/mars/journal/field_soil.json` ("Field notes: soil", planet scope, token `sample:regolith_beside_basalt`) through the existing pipeline (J screen; one chat pointer rule untouched). `JournalTest` count 8 to 9.
- **Lang:** `sample.*`, `quest.bell.site_a`, `quest.bell.hint.scoop_hard|scoop_ice`, item and block keys; the `.soon` lines for scoop and tube are gone. Grade 6-7, US spelling ("Analyze"), sentences at most 16 words (the wording test now covers `sample.*`), no gas names or predictions (new scan).
- **Art (placeholders, add-only):** `tools/art-preview/gen_sample_bench_textures.py` writes `sample_bench_top.png`, `sample.png`, the bench model, blockstate and item models. The bench reuses the habitat bench front and sides. Listed in `docs/art/w1-placeholder-textures.md`.
- **Dev tool:** `mouse x y` step in `DevTools` (moves the pointer so a slot tooltip shows). Dev-only.
- **Docs:** `ARCHITECTURE.md` 2.30 (new; 2.29 edited where stale), `docs/tech/launch-guide.md`, `HANDOFF.md` 0m-4, `BACKLOG.md` status line, version `0.4.6-stage3-survey-s3`.

### Real output
`cd mod && ./gradlew spotlessApply build runGameTestServer --offline`: BUILD SUCCESSFUL. **628 unit tests, 0 failures** (was 606: +22: `YieldRulesTest` 8, `SiteALayoutTest` 5, `ResultCardsTest` 7, two in `QuestRulesTest`). Boot: `MARS-SELFTEST RESULT PASS passed=287 failed=0` (was 263: +24, all named in ARCHITECTURE 2.30, including `quest.scoop_and_bench` and `quest.fails_if_skipped`). My first runs failed on my own test set-up (a tool replaced the tubes in the hand slot) and on one old check (see "Changes to an old check"); fixed and the full run repeated. The numbers above are from the last full run.

**Changes to an old check:** `dome.template_patch_seals_habb` expected 108 air blocks in Hab B; the bench now stands in it, so it expects 107. `LandingService` still floods Hab B; nothing else reads 108.

### What I saw (real client, software GL, script `tools/screenshots/sample_s3.shots`, PNGs `tools/screenshots/out/20261129-124003/sample_*`; source files checked for new timestamps; no "Unknown block" in the client log)
- `sample_0`: Site A seen from 15 blocks north: two dark outcrops, the cairn with an orange flag. The terrain around it is already dark and stepped, so the site does not stand out as much as a flat patch would; the flag is what reads from a distance.
- `sample_1`: after the scoop use: the hotbar shows the scoop with its wear bar, tubes 4 to 3 and a new dark tube (the sample); BELL says "Field job: Bring the sample to Hana's bench." The "Survey sample taken" action-bar text sits behind the chat background and is hard to read in this picture.
- `sample_2`: the sample tooltip: "Survey Sample", "Soil beside basalt", "Taken on sol 1", "About 80 blocks south and 80 blocks west of the airlock", "Label: Sol 1 - Site A - Soil beside basalt", the use line, the real-idea line and the evidence-only line. Long (six wrapped lines), readable.
- `sample_3`: the bench in the Greenhouse annex: tray with soil, stand, orange strip, drawer front.
- `sample_4`: the result card, sharp after I fixed a blur bug (first run drew the panel before the blur; found by looking). Content read: title, 4-line text, the gold "Next" line "about 270 blocks southeast of the airlock", grey soon line, blue real-idea line, Close.
- Not seen: the item icons up close, a walk (the player was teleported), the banner animating, the Greenhouse with lamps on.

## 2. Decisions needed (owner)

| # | Question | Type | Recommendation |
|---|---|---|---|
| 1 | The 8-sample carry cap and the 6-block basalt radius are INVENTED in `yields.json`. Fine for the first solo run? | well-structured (data) | Keep; tune from the solo run. |
| 2 | Site A is only about 117 blocks away and sits on already dark terrain. Make it stand out more (a path of light blocks, a taller cairn, a second flag)? | ill-structured (art and navigation) | Ask the Lead Artist; a taller flag costs nothing. Do not add a map marker yet. |
| 3 | The result cards carry claims the SME has not reviewed (vesicular basalt "tiny holes", "crushed basalt", duricrust "grains are stuck together"). Ship for the owner's playtest as is? | well-structured (review) | Yes for a design-exercise playtest; the SME review stays open. |

## 3. Handoffs

> **To:** Subject Matter Expert · **Problem type:** well-structured
> **Problem:** review `sample.result.*`, `journal.field.soil` and the "evidence only" tooltip line before anything is released.
> **Context:** `pack/assets/mars/lang/en_us.json` (`sample.*`), `pack/data/mars/journal/field_soil.json`. All claims are marked NOT VERIFIED in the build spec 4.2 and 12.2. I wrote the card text as the spec gives it.
> **Done when:** each claim is confirmed, reworded or cut.

> **To:** Lead Instructional Designer · **Problem type:** well-structured
> **Problem:** CR-T and CR-F9 check of the new `sample.*` text and the soil journal entry; decide whether "Coring is not in this build yet." on the card may stay (it is removed with S4).
> **Done when:** accepted or reworded.

> **To:** Lead Artist · **Problem type:** well-structured
> **Problem:** replace the placeholder bench top and sample icon; consider a taller or brighter Site A marker (decision 2).
> **Context:** `docs/art/w1-placeholder-textures.md` (S3 table).
> **Done when:** PNGs with the same names are replaced.

> **To:** Lead Game Designer · **Problem type:** well-structured
> **Problem:** `docs/design/dome-layout.md` should show the bench (plan char `H`, cell 4, 10) and Hab B at 107 air blocks; the soon-to-be-stale `balance-sheet.md` "about 17 minutes" suit wording is still open from S2.
> **Done when:** the documents match.

> **To:** Codex (learning) · **Problem type:** well-structured
> **Problem:** subscribe to `mars.story.quest.SampleEvent` (types `sample_collected`, `sample_analysed`; material, site offset rounded to 10, sol, Keeper number; no names) if the log should record sampling, with `QuestStepEvent` from S2.
> **Done when:** the log has the rows or the owner says not needed.

## 4. Risks

- Only fake-player tests and one teleported real-client walk exist. A real child walking 117 blocks, with suit air counting, has not been run; Site A being visible from a distance and the "soil beside basalt" rule being found by trial are untested with people.
- Site A is placed on whatever terrain is at the offset, once, when the note is read. A player who built there first is not protected; a tall hill or a crater edge at the spot could make the site look odd (I saw dark stepped terrain, not a failure).
- Placing it generates up to a few chunks in one tick (once). Not measured on weak hardware.
- Protocol 6: old clients are refused (intended).
- The tube is consumed per sample and re-issued at 120 s; a group that scoops freely can run out and wait. The wait line says how long and `/mars quest kit` as operator is instant.
- The `mouse` dev step sets MouseHandler fields by reflection (dev only; breaks only the screenshot tool if names change).
- The `sample_loose` tag includes vanilla `red_sand`, so any sandy block counts as loose soil; the quest sample still needs basalt within 6 blocks.

## 5. Shared model updates

- **Decision candidates:** the sample is consumed together with its tube (one tube, one sample); the core kit is a quest flag read from `bench_a`; the bench has no menu and no power; the Keeper number is assigned per planet by `SurveyData.keeperNumber` and is the only player mark on samples and learning events; Site A is built by the quest service at first need and never by worldgen. Owner: `ARCHITECTURE.md` 2.30.
- **Term:** "survey sample" (player word), "result card" (the bench's screen), "Keeper number" (anonymous collector id).
- **Lesson:** a Screen that draws its own panel and then calls `super.render` gets the 1.21 blur over its text; draw in `renderBackground` after the blur. Found only by looking at the screenshot.
- **Lesson:** a test that puts a tool in the main hand can overwrite the item it just gave in that slot; select the last hotbar slot first.
