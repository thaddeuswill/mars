# Technical Lead: water station slice W3 (2026-12-02)

## Handoffs received
Plan `docs/design/water-station-plan.md` slice W3 (items 2 and 10), scope as set by the coordinator. Accepted. Site F, layout screen and Pack Dock untouched.

## Done
- `FieldWater` reads all ratings from `pack/data/mars/field/water_station.json` via `IndexDefinitions.Defs.station()`. No constants left in code.
- New pure `mars.station.StationEnergy` (ArchUnit pure list already covers `mars.station..`): pack output = rating x exposure x grid dust fraction x (1 - storm cut) per sol, added each sim step; store capped at the reserve size; batch needs stored energy; storm-end dust deposit; brush; save/restore. Dust is the real `PanelDustModel` and `PanelDustTuning` (no new dust numbers).
- Wiring: `SampleReturn.onPlanetStep` (called from `PlanetEvents.onLevelTick` on each real step), `SampleReturn.onStorm` (registered in `MarsMod`), Panel Brush on the station block, `SampleReturnData` fields (old saves load).
- Lang: shortfall text now says stored kWh; `field_water.brushed`, `field_water.brush_clean`.
- Docs: ARCHITECTURE 2.35, balance sheet 2f paragraph, HANDOFF 0r, BACKLOG line.
- **No new numbers.** The store cap reuses the 4 kWh reserve size (a design assumption; say if you want a separate value in the JSON). Site N exposure 0.6 now actually applies.

## Real output
`cd mod && ./gradlew spotlessApply build runGameTestServer --offline`: BUILD SUCCESSFUL; 620 unit tests, 0 failures (610 + 10 new `StationEnergyTest`, counted from the result XML); `MARS-SELFTEST RESULT PASS passed=272 failed=0`.
Break-the-formula proof: changed `(1.0 - stormCut)` to `stormCut` in `StationEnergy.outputPerSol`; 6 of 10 new tests failed (store cap, Site F 3.0, dust stage 4, two-sol batch count, storm cut, partial-store test); restored, and the full build was re-run after the restore: BUILD SUCCESSFUL, RESULT PASS passed=272 failed=0.

## Behaviour changes (please read)
1. Solar is no longer yes/no at the click. A fresh pack has 0 kWh; Site N makes 1.8 kWh per sol, so the first solar batch takes about 1.1 sol. This is the intended W3 change.
2. The day/night test and `canSeeSky` are gone (rating is per sol). The "solar stalls after dark" boot check still passes because a fresh pack is empty.
3. Boot check `field_water.solar_and_delivery` was edited: it now makes one real step (`onPlanetStep`) and advances the pack 2 sols before the solar batch, and also asserts that the step added energy. Without this the check would fail by design.
4. `/mars index advance` fast-forward does not accrue station energy (steps run inside the sim, not through the tick hook).

## Decisions needed
None. Well-structured only.

## Handoffs
> **To:** Instructional Designer · **Problem type:** well-structured · **Problem:** review the changed shortfall text and the two brush messages (CR-T1..T8). **Done when:** approved or edited.

## Risks
- Not run: real client, dedicated server, a real survival walk to the station, dust devils on the pack (not modelled), brush hold time (instant on the station).
- A pack fitted in an old save starts empty.

## Shared model updates
None.
