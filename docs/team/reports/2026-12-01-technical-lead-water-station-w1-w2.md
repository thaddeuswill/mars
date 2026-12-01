# Technical Lead: water station slices W1 and W2 (2026-12-01)

## Handoffs received
Plan `docs/design/water-station-plan.md` sections 5 to 7, handed over with the owner's "cont" (all section 7 recommendations). Accepted for W1 and W2 only.

## Done
- W1 (commit fcf06f7): `pack/data/mars/field/water_station.json` (every number INVENTED with a `source`); balance sheet 2f; `StationParams` parser; `StationDataTest` (sheet vs JSON, sources, plan arithmetic, canister limit vs item, lang text vs data); player text in kWh (`field_water.shortfall`, `batch_*`, `reserve_ready`); `mars:water_canister` (`mars.sample.WaterCanister`, limit 2, tooltip "Game invention, not real", placeholder texture by `tools/art-preview/gen_water_canister_texture.py`, listed in `docs/art/w1-placeholder-textures.md`).
- W2 (commit 5e82073): pure `mars.station.StationLayout` (+ ArchUnit pure list). `StationLayoutTest`: all five worked rows of plan 2.3 reproduce exactly (S, D, balance, storm draw, margin, verdict); never-negative draw; verdict boundaries (M = 0 thin, M = one batch holds, just below fails).
- Proof the tests bite: changed `(1.0 - stormCut)` to `stormCut`; 5 of 13 station tests failed (e.g. "storm draw expected 0.96 but was 0.69"); restored, green.
- Docs: ARCHITECTURE 2.34, HANDOFF 0q, BACKLOG line.

## Real output
`cd mod && ./gradlew spotlessApply build runGameTestServer --offline`: BUILD SUCCESSFUL, 610 unit tests, 0 failures (597 + 13 new; counted from the test result XML), `MARS-SELFTEST RESULT PASS passed=272 failed=0`. The existing `water.*` boot checks pass unchanged. The `dust.block_follows_time` flake did not appear (one boot run).
Screenshot: none (the canister tooltip was not rendered in a real client; I only looked at the 16 x 16 PNG).

## Findings
- The task said the kWh lang keys exist; they did not, so I edited the existing messages.
- Plan rows all reproduced; no difference. Note: the plan's row 1 "holds, but daily deficit shown": the verdict is about the storm reserve only, the daily deficit is a separate line (S - D), as built.
- The canister is a new item, not a change to `field_water` (stack 1, one-time bucket beat stays). `FieldWater` constants still equal the data but do not read it (W3).
- Package is `mars.station`, not `mars.sample.StationLayout` as the plan suggested, to keep it pure.
- Lang text "4 kWh" and "20 liters" are checked against the data by a test, but are literals in lang.

## Decisions needed
None (ill-structured choices were pre-answered by "cont"). Not verified: the physics constants, Site F terrain, real-client tooltip.

## Handoffs
> **To:** Instructional Designer · **Problem type:** well-structured · **Problem:** review the new player text (canister tooltip, kWh wording) against CR-T1..T8 and goals B1, C1. · **Needed:** wording check. · **Done when:** approved or edited.

## Risks
Constants in `FieldWater` and the data can drift until W3. Commits are local; not pushed per coordinator instruction.

## Shared model updates
None.
