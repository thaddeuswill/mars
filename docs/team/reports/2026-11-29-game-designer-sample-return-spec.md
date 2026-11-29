# Game Designer: sample-return build spec (2026-11-29)

Docs only. Nothing under `mod/` or `pack/` was changed. Nothing was built, run or played; this is a design walk.

## 0. Handoffs received

Task from the coordinating session: turn the first-sample-return design into a build spec in 12 parts. Accepted in full. Audit decisions D-1 to D-8 were treated as accepted (the rock hammer stays as built, one journal, the assembly bench exists); I did not reopen them.

## 1. Done

- `docs/design/sample-return-build-spec.md`: quest state machine (planet-level, 8 steps, dry-core loop), field kit and ids, suit-air counter, sample item and yields, Hana's bench and result texts, core drill, next-assignment outputs, UI and lang keys, data files and pure packages, slices S1 to S5, timing, 16 overlaps, Artist and SME lists.

## 2. Decisions needed

| # | Question | Recommendation | Type |
|---|---|---|---|
| 1 | Hana is a recorded voice (the story bible says the crew left and "nobody mentions the samples") and the player word is "survey sample" so it stays distinct from Basu's secret samples (C-1) | Yes | ill-structured (story) |
| 2 | Quest state per planet, kits per player (C-6) | Yes | ill-structured |
| 3 | Suit unit = 60 s, tier 1 = 6 min, tier 2 = 10 min, no dome O2 draw on refill (C-2) | Accept for the prototype, tune after the solo run | ill-structured |
| 4 | Emergency recall at 0 air goes to the airlock, not the shelter (C-13) | Yes | well-structured once chosen |
| 5 | Add the field sample to the Findings report as evidence (6) | Later; not in S1 to S5 | ill-structured |
| 6 | Accept that the loop covers about 30 to 55 min of the 75 to 90 min chapter 2 and measure before adding decisions | Yes | ill-structured |

## 3. Handoffs

> **To:** Technical Lead · **Problem type:** well-structured
> **Problem:** Build slices S1 to S5.
> **Context:** `docs/design/sample-return-build-spec.md` sections 1, 8, 9. Check C-2 (the 17-minute source in `landing-spec.md` L7), C-3 (greenhouse room in the template) and authored-site feasibility on the flat planet.
> **Needed from them:** effort estimates, ArchUnit pure list update, boot checks `quest.fake_player_loop` and `quest.fails_if_skipped`.
> **Done when:** a fake player completes steps 1 to 8 and each skipped step stops the final latch.

> **To:** Lead Subject Matter Expert · **Problem type:** well-structured
> **Problem:** Verify the items in section 12.2 (suit consumables, result claims, ice-bank analog, perchlorate line).
> **Done when:** each result text and the journal note carry a source or are cut.

> **To:** Lead Instructional Designer · **Problem type:** well-structured
> **Problem:** Check the lang keys in section 7.2 (grade 6-7, CR-F9, CR-T), the Landing step text switch when `suits_built` flips, and the evidence prompt after the bench.
> **Done when:** `LangWordingTest` covers the new keys.

> **To:** Lead Artist · **Problem type:** well-structured
> **Problem:** Icons, bench and locker models, site markers, HUD shapes (12.1).
> **Done when:** assets are listed in the slices S2 to S4 and checked at 1 block = 1 m.

## 4. Risks

- The loop alone is shorter than the chapter 2 budget; the timing run decides what to add.
- Invented numbers (suit air, drill times, charges) all need tuning; they are in JSON.
- Story contradiction C-1 should be settled before S3 text is written.
- Authored sites on a flat planet are the main technical unknown.
- Scannable must stay optional; no Java dependency (its item id was not read).

## 5. Shared model updates

- Term: **Field job** = a planet-level quest line (Hana's survey), shown on the Monitor goal row; not an NPC questline.
- Term: **Sample** = a filled tube with a data component; evidence, never a resource or an input to a recipe.
- Proposed decision (owner): quest state per planet in saved data (no `PlanetState` schema bump); kits per player; tool power from a held battery pack, machines from the grid.
- Lesson: when a story doc says "crew asks", check the story bible for who is present before designing a conversation.
