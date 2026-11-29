# Cairn campaign pacing and difficulty

Cairn's first campaign targets **8–10 hours of active play** for a first-time solo player at standard pace. It starts in the bunk room and ends when the player sees the next crew's revised landing plan after filing the readiness report. This is an early campaign milestone within the longer terraforming plan. The following budgets are design estimates. A complete Survival playtest is still pending.

| Chapter | Active minutes | Decision the player makes | What ends the chapter |
|---|---:|---|---|
| Land and stabilize Cairn | 45–60 | After the guided repair, choose what to service first based on the Monitor. Decide where to keep a reserve before taking on more load. | Repair the greenhouse and demonstrate working air, water, and power at the habitat. |
| Survey and sample | 75–90 | Compare loose soil next to basalt with bare rock. On the second EVA, pick a core site using terrain and the rover trail. A dry core still gives Hana useful evidence. | Return an identified surface sample and confirm a water source by core. |
| Build the water station | 120–150 | Choose a nearby site with poorer sunlight or a farther site with better exposure and more hauling. Decide what to build at Cairn and what to take to the site. | Bring the first usable water home and demonstrate how the station will be powered and resupplied. |
| Prepare for and respond to a storm | 105–135 | Choose reserves and operating priorities. When solar output drops, decide which loads to defer and what to repair or change afterward. | Record a failure or a tested margin and demonstrate one response. A player who prepared well can document why the station held. |
| Prove readiness | 135–165 | Choose how to demonstrate that the habitat and the water station can coexist under stress. Add storage, schedule extraction around daylight, or reduce demand. | Complete the trial, report the measured reserve and remaining risks, and see a finding reflected in the next crew's landing plan. |
| **Total** | **480–600** | | |

## What makes it hard

Keep the first EVA short. The scanner can lead the player to surface basalt while the material they see tells them where to scoop. Save the more consequential decisions for the core survey, site selection, and managing the power budget. Keep Jade, maps, room labels, and objective replays available during the run.

The storm itself is a short event. Its chapter budget includes inspecting the grid, preparing, choosing what stays online, and testing a response afterward. The final report is also short. The readiness chapter is spent collecting evidence that justifies it. If a system introduces waiting, give the player a productive job they can choose to do during it. Repeated collection, unexplained recipes, and travel without a decision are candidates for cuts.

## Delivery order and parallel work

| Phase | Implementation lane | Work that can proceed in parallel | Exit evidence |
|---|---|---|---|
| 1. Sample return in Survival | Landing and quest owner wires the field kit, surface sample, bench, portable drill and result state. | World and art map the two core surveys against W1/W2 terrain. The Producer drafts the two-station comparison and playtest checklist. | A fresh Survival test run takes the dry-core branch, then returns evidence of ice without a debug grant. Also verify that choosing the wet site first can complete the quest. Repeat the surface leg without Scannable. |
| 2. Site and power choice | Technical Lead connects the station to its verified core site and adds a local power comparison. | Design and art prepare site cues and haul routes. Learning drafts the evidence fields and the readiness report using the agreed station outcomes. | Both sites can supply water. The comparison explains the trade-off and matches measured supply, demand and reserve on the same run. |
| 3. Storm response | Storm and life-support owners wire the existing solar-loss event into station evidence through the power and station interfaces agreed in phase 2. | Learning and QA draft and exercise the shortfall and prepared cases. Art reviews the warning and onset cues. | A prepared station holds its critical service. An underprepared one loses a noncritical load or reports a shortfall and can recover. Both produce attributable evidence. |
| 4. Readiness and playtest | Report owner connects evidence snapshots to a repeatable trial, the final report and the next crew's landing plan. | QA prepares a fresh world, times chapters and collects stall reasons. | A passing solo Survival run reaches the revised landing plan. A failed trial identifies what fell short and allows a retry without repeating the sample quest. |

The coordinator assigns one writer per integration surface. The quest, terrain, power, storm and report owners agree on their inputs and outputs before updating shared hooks. Design and QA can work from labelled fixtures while the implementation is in progress. The [technician handoff](../team/cairn-phase1-technician-handoff.md) lists the first playable boundary.

## Site and power checks

- Use the flat Cairn pad for the habitat. Survey off-pad against the W1/W2 terrain and use visible slopes, rock and valley shapes to distinguish sites. Keep player-built terrain and legacy flat saves intact. Give an older flat save an explicit unavailable or fresh-world path if it lacks the required terrain.
- On the same fresh seed, walk both routes in Survival and record round-trip time, the core result, and usable solar exposure during the same daylight window. Both routes must permit a water delivery with the shipped field kit. The nearer site should cost fewer hauling minutes and offer less usable solar power, so each site has an advantage.
- The current planet grid pools supply and battery charge. A site advantage needs a measured site-specific source or load budget before we can say one layout runs better. Until that exists, the layout comparison is a preview and must not show planet-wide charge as a station reserve. With a real site budget, measure the projected and observed baseline, then repeat with extra load. Confirm that the available power and reserve respond and that the display reports any loss of service.
- Keep the habitat life-support rules and power priority. Show the difference between water collected at the station and water delivered to the habitat. Crossing the site boundary or unloading the station must neither duplicate production nor silently reset its state. Use the existing cold-and-power requirements if the Ice Extractor is reused. Any earlier water source has to be defined before it can count as a qualifying campaign delivery.

## Storm checks

Use the existing [storm rules](f1-storm-spec.md) for warning, lock, solar loss and dust. At standard pace the first storm is scheduled for sol 14 and lasts 0.75 sol. If that storm happens before a station exists, use it to teach the habitat response and capture the station evidence in a later qualifying storm or verified readiness trial. Record whether an event was natural, operator-triggered or replayed.

Test the same setup with two charge levels, one with enough reserve and one below the measured shortfall. Record pre-warning and onset supply, priority demand served, minimum battery, duration and post-storm dust. Warning haze must not change solar supply or reveal the forecast result. The first solar drop and forecast lock must occur on the same step. In the shortfall case, record a noncritical pause or an explicit loss of critical service. In the prepared case, record the reserve margin and why it held. After clearing, show the remaining dust as a distinct cause and verify that at least one player response changes the next measurement. Reopen the world mid-event and check that the storm and evidence resume without redispatch or duplication.

## Readiness checks

Use one agreed, repeatable stress window and state its conditions in the trial prompt. Capture critical habitat service, water delivered home, minimum local reserve, curtailed loads, and what was changed since the earlier run. The trial must distinguish a maintained reserve from a shortfall that was later repaired. Set numerical thresholds from verified equipment and survival data before using them to pass or fail a player.

Test pass and fail on the same seed. A pass persists across save and reopen and produces a next-crew plan that incorporates at least one selected, measured finding. A fail preserves progress, names the missing evidence or service and allows a retry. Verify that repeatedly opening the report neither duplicates rewards nor changes recorded results. Once a fresh player can reach the ending, run the [solo timing checklist](playtest-plan.md#cairn-eight-hour-campaign-check) without commands or coaching.

Both sample legs now run from the bench briefing through a labeled sample or core and Hana’s saved response. The surface kit and portable drill are replaceable, and the dry result points to the second site. The wider field kit, station objectives and final report still need work before an end-to-end timing run can validate the budget.


### First water delivery

After Hana confirms the core, the bench issues a station kit and two power packs. Install the station on the intact confirmed ice cap. Fit the solar pack, the charged reserve, or both by using the item on the station. Run a batch with an empty hand and carry the sealed water to the greenhouse bench. The bench records the delivery per player and hands over a usable water bucket.

The station runs on its own batch budget. The invented commissioning numbers are 2 units per batch, 3 units of solar in unobstructed daylight before weather losses, and a 4-unit reserve. The existing planet storm factor reduces the station's solar supply. If solar cannot run a full batch, the reserve can run it at a cost of 2 units. Solar operation leaves reserve charge intact. Installed packs and charge are shared at the one confirmed site and survive save and reload.

This slice commissions one station at the confirmed bank. The later two-site comparison, reserve recharging, and endurance trial still need their own work. The first delivery supplies a bucket and does not change the Planetary Index or the habitat's water store.

**Water station: reconciled plan.** One merged plan (two sites, kWh-per-sol power, the layout check, hauling, storm tie-in, build slices) is in [water-station-plan.md](water-station-plan.md). Where the two disagree on numbers, the plan marks the change and the owner decisions.
