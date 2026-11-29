# Technical Lead report: sample-return slices S1 and S2 (2026-11-29)

Branch `claude/elegant-brown-anu1ci`. Spec: `docs/design/sample-return-build-spec.md`. Design walk plus real build; no real players.

## 0. Handoffs received

| Handoff | Answer |
|---|---|
| Rename "Oxygen Maker (CO2)" (audit report, F8 guard) | Accepted, done in its own commit `4bcff2d`; `LangWordingTest` now asserts the name. |
| Spec S1 and S2 | Accepted with the changes listed in section 2 (where I chose differently from the spec, and why). |
| Owner decisions (Hana recorded voice, "survey sample", result per planet and kit per player, suit air 1 unit = 60 s, tier 1 = 6 min and tier 2 = 10 min from `life_support.json`, free refill, recall at 0, no hammer in the kit, never hard-block, no grid draw for the battery pack, samples not invulnerable) | Accepted and built where S1 and S2 touch them. The battery pack, bench, drill and death drops belong to S3 and S4. |
| Conflict C-2 (the "17-minute number") | Checked. Source is `balance-sheet.md` 2d, `life-support-review.md` and `exploration-finds.md` ("6 units at 7 units a sol is about 17 minutes of play"). The owner decision (1 unit = 60 s) is a separate outdoor counter; no code reads 17. Those documents are stale for the counter (handoff below). |

## 1. Done

Commits: `4bcff2d` (rename), `0cff2e0` (S1 and S2 code), and a docs and screenshots commit.

**S1 quest core**
- Pure packages `mars.quest`, `mars.sample`, `mars.suitair`, added to the ArchUnit pure list in `mod/src/test/java/mars/arch/ArchitectureTest.java`.
- `SurveyData` saved data per planet (`mars_survey`, schema 1): one `QuestState` plus a per-player kit ledger and suit air. `QuestService`, `QuestDefinitions` (reload listener), `QuestStepEvent` for the learning log.
- Data: `pack/data/mars/quests/first_sample.json`, `samples/materials.json`, `suit_air.json`; `field_tools.json` extended (scoop 60 uses, tube stack 16, kit 4 tubes). All invented numbers are labelled INVENTED in the `about` strings.
- `/mars quest status|kit|skip_step|air` for any player; `set <1-8>`, `reset`, `event <kind> [material]`, `air set <s>` for operators (level 2). Operator actions are logged on the server without a player name and posted as `QuestStepEvent`.
- Lang keys (`quest.*`, `suit.air.*`, items, block) in `pack/assets/mars/lang/en_us.json`; `LangKeysTest` prefixes extended (`quest|suit|sample`) so the new keys are checked.

**S2 kit and suit air**
- Items `mars:sample_scoop`, `mars:sample_tube` (real references in tooltips; "sampling is not in this build yet" line is honest and goes with S3). Placeholder art `tools/art-preview/gen_survey_kit_textures.py` (add-only), listed in `docs/art/w1-placeholder-textures.md`.
- `mars:field_locker` block in the Suit Room (plan char `K`, `DomeTemplate.FIELD_LOCKER_X/Z`), also added to an older dome at arrival if its cell is empty. Right-click: refill suit air, note (first time; sneak replays), kit or free re-issue.
- Suit air: counts only outside, not for creative or spectator; warning formulas from the spec; recall to the airlock chamber at 0 with 1 unit, 10 s slowness, items kept. Refill at any wall tank or the Field locker.
- HUD `mars.client.SuitAirClient` (bar, reserve tick, triangle for "soon", two bars for "now", walk-home seconds). Protocol 4 to 5. Data flag `requires_greenhouse_repair: false`.
- Version `0.4.5-stage3-survey-s2` in `mod/gradle.properties` (jars are the coordinator's).

**Docs:** `ARCHITECTURE.md` section 2.29, `docs/tech/launch-guide.md` ("Survey job commands"), `HANDOFF.md` 0m-3, `BACKLOG.md` status row.

### Real output
`cd mod && ./gradlew spotlessApply build runGameTestServer --offline`: BUILD SUCCESSFUL. Unit tests **606, 0 failures** (was 576; +30: `QuestRulesTest` 15, `QuestDataTest` 5, `SuitAirTest` 9, plus one wording test; ArchUnit now covers 3 more packages). Boot: `MARS-SELFTEST RESULT PASS passed=263 failed=0` (was 248; +15, all `quest.*` and `suitair.*`, named in ARCHITECTURE 2.29). My first full run had two failing boot checks (empty tank read the stale report; the fake player's connection does not move on `teleportTo`); both fixed and the full run repeated. Final numbers are from the last full run.

### What I saw (real client, software GL, `tools/screenshots/survey_kit.shots`, PNGs `tools/screenshots/out/20261129-121612/survey_*`)
- `survey_0`: the orange-banded Field locker at the west end of the Suit Room.
- `survey_1`: after the click: Hana's recorded note in aqua italics, "Kit ready", "Field job: Walk to the dark rocks at Site A", and a scoop and 4 tubes in the hotbar.
- `survey_2`: the inventory screen with the scoop and the tube stack of 4.
- `survey_3` and `survey_4`: outside, the bar with the reserve tick; the triangle and "Turn back soon" at 1:35; the two bars and "Turn back now" at 0:35; "Walk home: about 14 s". Bar hidden inside the dome.
- A first attempt (wrong dome height) showed the bar inside the dome as if outside; I traced it to the dome now standing at y 80 on the terrain world, not a code fault. No "Unknown block" lines in the client log. Not seen: the item icons up close (hotbar icons are small), the locker from the front at a distance.

## 2. Where I differed from the spec

| Spec | Built | Why |
|---|---|---|
| Kit state in player persistent data | In `SurveyData` per planet, keyed by UUID | Survives death and dimension change; same pattern as `LandingData`. |
| Kit needs scoop, hammer and tube to latch step 2 | Scoop and one tube | The kit has no hammer (owner decision). |
| Dock block, 3 s refill | Any wall tank click or the Field locker, instant | No dock block exists; tanks are already clickable and the locker is the suit-room point. 3 s delay costs a timer for no teaching value (propose to drop). |
| Recall to the outer door | To the inside of the airlock chamber | At the outer door the player stays outside and the counter runs again. |
| Event names `quest.step` | `quest_step` | Dotted names collide with the lang key scan. |
| Hammer re-issue in the table | Never | Owner decision; the hammer is craftable. |
| Monitor Field job line | Not built | The existing Monitor layout is full (Landing, storm, dust, goals rows); the line goes to the paged Monitor. |
| Landing `suits_built` | Left false | Needs the Instructional Designer to approve the step 2 and 7 text switch (C-9). |

## 3. Decisions needed (owner)

| # | Question | Type | Recommendation |
|---|---|---|---|
| 1 | The re-issue cooldown is one per sol (20 min) per player, from the spec. A child who loses the scoop twice in 20 minutes waits (the wait line says how long; `/mars quest skip_step` and an operator still give it). Is that a hard-block under the owner rule? | ill-structured (anti-duplication vs never-hard-block) | Drop the cooldown to 2 minutes (`reissue_cooldown_seconds` in `first_sample.json`, one number). Tubes and scoops are not a resource; duplication has no payoff. |
| 2 | Should the 3 s refill delay and a dock block be built, or are the tanks and the locker the dock? | well-structured | Tanks and locker are the dock. |
| 3 | Tier 1 is 6 min for every trip, including ones before Dome stable. Site B at about 270 blocks needs about 63 s each way; fine. Keep? | ill-structured (feel; needs the solo run) | Keep; tune after the solo timing run. |

## 4. Handoffs

> **To:** Lead Game Designer · **Problem type:** well-structured
> **Problem:** "about 17 minutes of play" for tier 1 in `docs/design/balance-sheet.md` 2d, `docs/science/life-support-review.md` and `docs/design/exploration-finds.md` contradicts the owner-accepted outdoor counter (tier 1 = 6 min).
> **Context:** `ARCHITECTURE.md` 2.29. The Landing and Blackout do not read the counter.
> **Needed from them:** edit the wording (and the SME's "17 minutes of play" journal line) to the 6 and 10 minute counter.
> **Done when:** no document gives 17 minutes for the suit.

> **To:** Lead Instructional Designer · **Problem type:** well-structured
> **Problem:** approve the new player text and the `suits_built` switch.
> **Context:** `pack/assets/mars/lang/en_us.json` keys `quest.*`, `suit.air.*`, scoop and tube tooltips; `landing.step.2.suit` and `landing.skip.1.suit` exist and would show if `landing.json` `suits_built` becomes true.
> **Needed from them:** CR-T and CR-F9 check, and a yes or no on flipping `suits_built`.
> **Done when:** text accepted or reworded; flag decided.

> **To:** Lead Artist · **Problem type:** well-structured
> **Problem:** replace the placeholder icons and the Field locker look.
> **Context:** `docs/art/w1-placeholder-textures.md` (survey kit table).
> **Done when:** PNGs with the same names are replaced.

> **To:** Codex (learning) · **Problem type:** well-structured
> **Problem:** subscribe to `mars.story.quest.QuestStepEvent` (planet level, no player) if the learning log should record the job.
> **Done when:** the log has quest step rows or the owner says not needed.

> **To:** Subject Matter Expert · **Problem type:** well-structured
> **Problem:** one sourced line on real suit consumables (hours, reserve policy) before the journal prints any real claim; the spec's result-card claims for S3.
> **Done when:** the line or "not needed" is recorded.

## 5. Risks

- Suit air now applies to every survival player on a planet who is more than 2 blocks outside the dome box, from the first second after the Landing, not only during the quest. A player who explores for the terrain work is recalled at 6 min. This is the owner-accepted rule but is new behaviour for existing saves; recall loses nothing.
- Only a fake-player test and one real-client walk (teleported, not walked) exist. No real multi-client run, no dedicated server, no real survival walk with the audio cue.
- The HUD sits at fixed pixel positions (top left, or below the Landing panel); it was not checked at other GUI scales or with the shaders.
- Protocol 5: old clients are refused (intended).
- Site coordinates in `first_sample.json` are INVENTED and not built; the terrain at them is unknown.

## 6. Shared model updates

- **Decision candidates:** the survey job state is per planet and the kit and suit air per player (UUID, in `SurveyData`); the kit never includes a hammer; suit refill is free at any wall tank and the Field locker; recall goes to the inside of the airlock. Owner: `ARCHITECTURE.md` 2.29.
- **Term:** "survey sample" is the player word; "Field job" is the Goals line name; Hana is a recorded voice.
- **Lesson:** dev screenshot scripts hard-code world coordinates; the dome now stands at y 80 on the terrain world, so older scripts (`slice4_landing.shots`) are stale. Read the coordinates from the client log line "Starting dome placed at".
