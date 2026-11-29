# Game Designer: water station reconciled plan (2026-11-29)

## Handoffs received
Owner accepted: the Game Designer merges the two water-station plans before the next build. Accepted. Inputs read: pacing doc ch. 3, resource progression, sample-return build spec, `FieldWater.java`, `SampleReturnData.java`, `CoreSurvey.java`, ARCHITECTURE 2.30, Codex report, balance sheet 2a/2b/2d, field-tools, machine-references, hydrosphere notes, storm spec, `world-and-blocks.md` 0.2.

## Done
- `docs/design/water-station-plan.md` (new): what exists now, two-site reconciliation, power numbers in kWh, pure layout check with worked examples, hauling and habitat use, active-minute budget, storm load deferral, build list, gaps, invented-number actions, labels and references, slices W1 to W7, owner decisions.
- `docs/design/cairn-campaign-pacing.md`: one pointer line appended; Codex text untouched.
- Method: read code and docs only. Nothing run (no build, no tests, no game). Codex's test counts are quoted, not verified.

## Decisions needed
All in plan section 7: (1) two sites vs one, ill-structured, recommend two; (2) what delivered water does at the habitat, ill-structured, recommend blackout margin in the existing store; (3) chapter 3 length, bottom-up 45 to 70 active min vs 120 to 150, ill-structured, recommend shrink to 75 to 100; (4) Pack Dock at tier 3, recommend yes; (5) kWh and litres in text, well-structured, yes; (6) hide storm line before F1 locks, yes; (7) per-canister delivery, yes.

## Handoffs
Technical Lead (W1 to W7, Site F terrain check, add-water hook, schema number), Instructional Designer (alignment and wording), SME (melt energy about 0.12 kWh/L, thermal-head wording), Producer (pacing change). Message format in the plan section 8.

## Risks
- Built slice has one site, no time in supply, once-per-player delivery: the chapter's end condition is not met.
- Hauling distance alone costs seconds (about 2 min round trip at 250 blocks); the real cost is waiting and suit air.
- Chapter 3 may be under budget by about half; padding would violate "no travel without a decision".
- Site F legality on the W1/W2 seed and sun-ray exposure are untested. Habitat water store add hook not confirmed.
- All new numbers INVENTED; physics constants UNVERIFIED.

## Shared model updates
- Term: "station unit" becomes kWh per sol; "batch" = 20 L for 2 kWh (proposed, pending owner).
- Lesson: when a built slice and a pacing doc both state numbers, state units and time base before comparing.
