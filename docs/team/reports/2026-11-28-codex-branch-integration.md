# Mars branch integration

## Handoffs received

The owner asked to resolve and integrate `claude/awesome-sagan-tb7mon` (`3ac54b6`) and `claude/elegant-brown-anu1ci` (`8fb9229`). The trial merge reported 48 conflicting files.

## Done

- Dome Stable checks sealed hull, air, water, and power. It keeps the peer branch's orbital cache and resupply rules. The compact reclaimer uses the life-support model at 1.0 units/sol and has off, idle, and running artwork.
- The integrated Monitor uses protocol 3. It carries the Landing and Journal handlers, power alerts, life-support rows, gas conversion, storm losses, and plot goal labels. Problem rows and pinned Landing rows take priority in a crowded layout.
- One storm scheduler controls timing, power losses, and panel dust. The peer branch's sky, haze, and particles use that scheduler. The loader maps the peer branch's schema-6 storm phase and times into the shared scheduler. Future storms follow the shared tuning. Existing schema-8 hazard state, life stores, domes, and checkpoint rollback remain supported.
- Kept the peer branch's terrain, progression machines, recipes, and CX-6 quest handoff. When an older planet has no starter dome, arrival falls back to its existing surface. Older worlds retain the legacy life-support gate behavior.

## Verification

The combined implementation passed 567 unit tests and 240 boot checks, including the peer schema-6 active-storm fixture, the current save round trip, and gate cache delivery before and after a latch.

## Risks and handoff

Clients and servers must run the same integrated build. The checked-in download is the older orbital-resupply build. The integrated source builds `mod/build/libs/mars-0.4.2-stage3-integration.jar`. Full player-world backups from the two parent branches were unavailable for testing. The repository's existing fixtures cover the saved planet state and rollback paths.

CX-6 is recorded in [Claude's brief](../codex-sample-return-brief.md). The quest remains open.

## Real-client screenshots

Verified the active storm over the new terrain and the Monitor on the integrated client. The Monitor shows the 60% sunlight loss separately from the panel dust, alongside air and Dome Stable.

- [Storm on the Monitor](../../../tools/screenshots/out/20261128-codex-integration/integrated_storm_monitor.png)
- [Storm over the starter dome](../../../tools/screenshots/out/20261128-codex-integration/integrated_storm_sky.png)
