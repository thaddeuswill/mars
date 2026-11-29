# Water station: one reconciled plan (Cairn chapter 3)

**Owner:** Lead Game Designer · **Date:** 2026-11-29 · **Status:** Proposal for owner decisions (section 7). Merges my earlier notes (`sample-return-build-spec.md` sections 5.6 and 6: two candidate sites, ice drill later) with the pacing doc's chapter 3 (`cairn-campaign-pacing.md`) and with what Codex built (commit f67dcef, `mod/src/main/java/mars/sample/FieldWater.java`, ARCHITECTURE.md 2.30). Nothing here was run. All numbers marked **INVENTED** are game balance; **calc** is arithmetic on tagged numbers; **UNVERIFIED** means I did not open a source or run the code.

**Goals served:** B1 (a visible cause for the shortfall), C1 (read supply, demand, reserve), B3 (a prepared system holds under a storm), C2 (failure is evidence). Pillars: the planet is the quest log; pressure, not grind; compact before wide. Alignment check for the new evidence fields goes to the Instructional Designer (section 6).

**Two goals.** Instructional: the layout check makes supply, demand and reserve a thing the player computes and then tests. Market appeal: a real "where do I build" choice with a visible risk on both sides, not a fetch quest. Neither is traded away; the cost is build effort (section 5).

---

## 1. What exists now (from the code and data, 2026-11-29)

Read: `FieldWater.java`, `SampleReturnData.java`, `CoreSurvey.java`, `en_us.json` lines 356 to 382, ARCHITECTURE.md 2.30, the Codex report `2026-11-29-codex-field-water.md`, the pacing doc "First water delivery". Not run: the game, the unit tests, the GameTests (I rely on the Codex report's claim of 568 unit tests and 252 boot checks; **UNVERIFIED by me**).

| Piece | What it does today | Source |
|---|---|---|
| Ice bank (the one station site) | A 3 x 3 pad of red sandstone with `ground_ice` under a `vesicular_basalt` cap. Placed at dome origin + (16, 0, 37), tried again at +4 and +8 east if the ground is wrong (`16 + shift`, `37`). About 40 blocks from the dome | `CoreSurvey.install` |
| Dry bank (not a station site) | Same pad without ice, at origin + (6, 0, 32), shifts toward the west. The dry core "points to" the ice bank | `CoreSurvey.install`, pacing doc |
| Station kit | Item used on the confirmed cap. Needs the ice core filed, the clicked block equal to `iceSite`, ice intact below, air above. Places `mars:field_water_station` on top. Kit is consumed | `FieldWater.Kit.useOn` |
| Packs | Solar pack and reserve pack are issued by the bench after the ice core is filed (one each, re-issued if lost). Using a pack on the station installs it once. Reserve pack sets reserve to **4** | `FieldWater.atBench`, `Station.useItemOn` |
| Station state | `stationSolar` (boolean), `stationReserve` (boolean), `reserveUnits` (int), `waterDelivered` (set of player UUIDs), all in `SampleReturnData` (unversioned saved data `mars_sample_return`). One station per planet. It does **not** join the planet grid | `SampleReturnData`, `FieldWater` header comment |
| Ratings (all **INVENTED**, in code constants, not data) | `BATCH_COST = 2`, `SOLAR_OUTPUT = 3`, `START_RESERVE = 4`; comment: "A battery supplies two batches without solar" | `FieldWater` lines 29 to 32 |
| Extraction rule | Right-click with an empty hand. If the player already carries a batch from this site: "carry it". Daylight test: `dayTime mod 24000 < 12000` and `canSeeSky(station.above())`. Solar = `3 x (1 - stormCutFraction)` if solar is fitted and it is day, else 0. If solar < 2: use reserve (cost 2); if reserve < 2: show a shortfall message. Solar batches leave reserve intact | `FieldWater.extract` |
| Batch | `mars:field_water`, labelled with site and planet. One item = one batch. Size in litres: **not defined** | `FieldWater.batch` |
| Delivery | At the sample bench: converts the batch into a vanilla water bucket and records `waterDelivered` for that player. **Once per player ever.** No effect on the habitat water store, the Index, or the Monitor | `FieldWater.atBench`, Codex report |
| Tests | GameTests: reject the dry cap, place at the confirmed site, night shortfall, reserve use, solar leaves reserve, delivery, saved result (per the report) | `SampleReturnGameTests` (not opened line by line) |
| Data files | None. No `water_station_sites.json` and no `quests/` folder exist in `pack/data/mars` (checked by listing). Ratings are not in the balance sheet | listing, grep |
| Labels | Item names exist (`Field Water Station`, `Field Solar Pack`, `Charged Reserve Pack`, `Sealed Field Water`). No tooltip carries "Game invention" or a real reference | `en_us.json` 366 to 370 |

**What I could not verify:** whether the planet dimension's day length equals one sol (20 minutes = 24,000 ticks, TEAM.md); the dimension JSON has no `fixed_time`, so the vanilla cycle probably runs. Whether `canSeeSky` behaves under storm haze. How the brush and per-panel dust interact with a field pack (probably not at all: the pack reads no dust stage).

### Plain-language problems in the current build

1. **Only one site.** The pacing doc's central decision (nearby and poorer sun, or farther and better sun) does not exist.
2. **No time in the supply.** Solar "3" is a yes/no threshold at the moment of the click, not kWh per sol. Standing in sunlight, a player can take batches as fast as they click, so "supply vs demand" cannot be measured and nothing can be planned.
3. **Only one delivery per player counts.** After it, the station has no purpose. Reserve (4) is never needed in daylight and no recharge exists. Chapter 3's end ("demonstrate how the station will be powered and resupplied") is not met.
4. **The water goes nowhere.** A bucket, no habitat accounting, no Monitor row.
5. **Not tied to the grid, dust or the storm chapter** beyond one multiplier.
6. **No honest labels** and ratings are hard-coded.

---

## 2. Reconciled design: the chapter-3 loop

**One sentence.** The ice core unlocks two marked station sites; the player picks one, builds a local solar-plus-reserve station there, runs the layout check, hauls sealed water home into the habitat store, and ends the chapter with a recorded layout (supply, demand, reserve) that the storm chapter then tests.

### 2.1 The two sites (what the player decides)

Both sites sit on confirmed ground ice. Filing the ice core at the existing bank reveals both markers (Hana's note names them). The existing bank becomes **Site N**; **Site F** is new. Either site can complete the chapter. No site is a hard gate, and a player who builds at one can still build at the other (second kit from the bench, free re-issue; the first station stays).

| | Site N: "Shadow Bank" (existing bank) | Site F: "Ridge Bank" (new) |
|---|---|---|
| Distance from the dome | about 40 blocks (existing) | about 250 blocks, **INVENTED** target; place with the same author-in-vacant-ground method as `CoreSurvey.install` |
| Walk, round trip at 4.3 blocks/s (vanilla walk speed, general knowledge, **UNVERIFIED** here) | about 20 s | about 2 min (calc: 500 / 4.3 = 116 s). Within the 6-minute suit counter (`suit_air.json`, 6 min tier 1), so the player must read the counter but cannot be hard-stopped |
| Sun exposure e (share of the daylight half-sol with a clear line to the sun) | **0.6**, INVENTED. Cause the player can see: a ridge or boulder wall to the east or west cuts morning or evening sun | **1.0**, INVENTED: open slope |
| Supply with one solar pack (R = 3 kWh per sol at full sun, see 2.2) | 3 x 0.6 = **1.8 kWh/sol** (calc) | 3 x 1.0 = **3.0 kWh/sol** (calc) |
| Hauling cost | low | high: travel plus suit air plus a longer wait if the player is carrying from a far site |
| Advantage | Fast to build, safe, close to help during a storm | Supports one batch a sol and a storm margin with fewer packs |
| Risk | One pack cannot sustain one batch per sol (1.8 < 2); needs a second pack or longer waits | A storm hits while the player is 250 blocks out; a repair trip is long |

**Why this is a real choice.** Neither site is better. N is cheap in time and weak in power; F is strong in power and costly in time. The player is also choosing what to build at Cairn (more packs, a bigger reserve) against what to carry out. The pacing doc requires that "each site has an advantage" and that both can supply water with the shipped kit: with one pack and the 4 kWh reserve, N supplies 2 batches from the reserve plus 0.9 batches per sol from solar (calc: 1.8 / 2), so it works, slowly.

**Honest limit.** At 4.3 blocks/s even 250 blocks is a 1-minute walk. Distance alone will not make hauling costly. The real cost is **waiting for supply** and the **suit counter**. I therefore do not push F beyond about 250 blocks (UNVERIFIED that the W1/W2 terrain has a legal bank there; this must be checked on the same seed, pacing doc "Site and power checks").

### 2.2 Power numbers, tied to the existing grid

The station stays **local and off the planet grid** (as built, and as the pacing doc requires: never show planet-wide charge as a station reserve). Its units become kWh so the Monitor, the balance sheet and the station use one language.

| Quantity | Value | Tag |
|---|---|---|
| Unit | 1 station unit = 1 kWh (balance sheet 2b: 1 power unit = 1 kWh, per sol rates) | rule |
| Field solar pack R | **3 kWh per sol at full sun** (was "3 units" at the click). Compare the grid panel: 5 kWh/sol clean, from InSight's about 5,000 Wh per sol at landing (balance sheet 2b, PIA25284, sourced). A pack is a portable array, 60 percent of a panel | **INVENTED**; anchor sourced |
| Pack output | R x e x dust factor x (1 - storm cut) per sol. Dust factor from the same stage table as the grid panel (100, 92, 82, 70, 60 percent, balance sheet 2a); the brush cleans the pack | formula; dust numbers **INVENTED** per 2a |
| Batch | **20 L of water for 2 kWh** | volume **INVENTED**; energy: see 2.5 |
| Reserve pack | stores **4 kWh** (two batches), as built | **INVENTED** (unchanged) |
| Reserve recharge (new) | At a **Pack Dock** at Cairn: 4 kWh drawn from the planet grid at **priority tier 3** (same tier as the Outgasser; `power tiers` in ARCHITECTURE.md 2.20). One pack recharges in 10 s of player time once the grid has the energy (copy of the suit-battery dock rule, sample-return spec 5.4) | **INVENTED**; this is the coupling between the station and the habitat grid |
| Station standing load | 0 | game simplification, labelled |

A clean grid panel makes 5 kWh/sol; a pack dock recharge of 4 kWh therefore costs **80 percent of one panel-sol** (calc: 4 / 5). That is visible on the Monitor Power row and is the reason a player must choose between recharging the reserve and running an Outgasser (4 kWh/sol, tier 3).

### 2.3 The layout check (a pure function)

A new pure class (suggested `mars.sample.StationLayout`, no Minecraft imports) with this signature:

```
check(exposure e, packs p, rating R, dust d, batchesPerSol b, batchCost c,
      reserveKwh r, stormCut s, stormSols T) -> LayoutResult
```

| Step | Formula | Shown to the player as |
|---|---|---|
| Supply per sol | S = p x R x e x d | "Solar: 1 pack x 3 x 0.6 x 1.0 = 1.8 kWh per sol" |
| Demand per sol | D = b x c | "Water: 1 batch per sol x 2 = 2.0 kWh per sol" |
| Daily balance | S - D | "Short by 0.2 kWh per sol" or "Spare 1.0 kWh per sol" |
| Storm draw | N = max(0, D x T - S x (1 - s) x T) | "Storm: need 2.0 x 0.75 = 1.5, make 3.0 x 0.4 x 0.75 = 0.9, draw 0.6 from reserve" |
| Reserve margin | M = r - N | "Reserve 4.0 minus 0.6 = 3.4 left" or "Short by 0.5" |
| Verdict word | holds / thin (M < one batch cost) / fails (M < 0) | a word plus a shape icon, never colour alone |

Worked examples (calc; standard pace first storm 0.75 sol, worst cut 60 percent x cap 1.0 = 0.6, per balance sheet; the numbers below use b = 1):

| Layout | S | D | S - D | Storm N | M with r = 4 | Verdict |
|---|---:|---:|---:|---:|---:|---|
| N, 1 pack | 1.8 | 2.0 | -0.2 | 2.0 x 0.75 - 1.8 x 0.4 x 0.75 = 0.96 | 3.04 | holds, but daily deficit shown |
| N, 2 packs | 3.6 | 2.0 | +1.6 | 1.5 - 3.6 x 0.4 x 0.75 = 0.42 | 3.58 | holds |
| F, 1 pack | 3.0 | 2.0 | +1.0 | 1.5 - 3.0 x 0.4 x 0.75 = 0.60 | 3.40 | holds |
| N, 1 pack, reserve not recharged, 0 left | 1.8 | 2.0 | -0.2 | 0.96 | -0.96 | fails: batches pause |
| F, 1 pack, dust stage 4 (d = 0.6) | 1.8 | 2.0 | -0.2 | 0.96 | 3.04 | holds, daily deficit shown |

The check is a **preview**, labelled "Planned, not measured" until the measured run exists. The measured run is the first real batch on the layout: the station records **observed batches per sol** over the last sol and shows it next to the preview. The pacing doc requires a match "on the same run" and a visible loss of service; the check reads "Measured: 0.9 batches per sol" next to "Planned: 0.9". If the two disagree by more than 10 percent (INVENTED tolerance), the check says why (dust, shade, storm). That disagreement is the learning event for C1.

Nothing in the check blocks the player. A layout that "fails" can still be built and run; the verdict is evidence for the storm chapter (never hard-block, `world-and-blocks.md` 0.2).

### 2.4 Hauling, and how the water is used at the habitat

| Item | Rule | Tag |
|---|---|---|
| Canister | One `field_water` = 20 L. A player carries at most **2** (stack limit 2) | **INVENTED** |
| Chapter-3 target | Fill the habitat's water store by **60 L** (3 canisters), from 60 to 120 (`waterStartFill 60`, `waterTankCapacity 120` in `life_support.json`; both are group-scaled and per-n, check before building) | **INVENTED**; connects to existing data |
| Hauls | 3 canisters at 2 per trip = **2 trips** from either site (calc). N: 2 x 20 s. F: 2 x 2 min | calc |
| Production wait | 3 batches = 6 kWh. N, 1 pack: reserve gives 2 batches at once, then 0.9 batch per sol: the third batch needs about 1.1 sol (22 min) (calc: 2 / 1.8). F, 1 pack: 1.5 batch/sol: about 0.7 sol (calc) | calc |
| Where it goes | The canister is poured into the **habitat water store** at the Greenhouse bench (existing bench, no new block). The Monitor Water row shows the store and the cause "Delivered from the station". One pour per canister, stored as an integer count so a reload does not duplicate | design |
| Why it matters | The Reclaimer (tier 1) returns 90 percent of use, so with power the store barely moves (balance sheet 2d.2). The stored water is the **blackout margin**: with the Reclaimer unpowered, use is 3 per player per sol, so 120 L lasts 13 sols for n = 3 against 6.7 sols at the start fill (calc: 120 / 9, 60 / 9). The storm chapter makes this real: if the grid cannot hold tier 1 for a night, the store is what the crew drinks | calc from `life_support.json`, balance sheet 2d |

The first delivery keeps the vanilla bucket as built (it is the Codex one-time "first water" reward and the Hana beat). Further deliveries go into the store. This preserves the shipped slice and builds on it.

### 2.5 Honest labels and real references

Each machine gets a tooltip and journal line in the shared format (`DOCUMENTATION.md` section 5.1) with a verdict word: REAL, SIMPLIFIED, or Game invention, not real. Real references come from `docs/science/field-tools.md` and `machine-references.md`; I did not reopen the NTRS pages.

| Machine | Verdict | Honest line (draft for the Instructional Designer and the SME) | Reference (status in the SME files) |
|---|---|---|---|
| Ice drill (the core drill used to confirm the ice) | SIMPLIFIED | "A real ice drill cuts a core with no drilling fluid. This one is game-sized and hand-carried." Real unit: about 20 kg and about 60 W, cable-hung, tested in the Arctic | NTRS 20040085649 (VERIFIED in `field-tools.md` row 2.6) |
| Thermal head (the heater and cutter on the station) | SIMPLIFIED, name is generic | "Heat melts ice into a pool; a pump lifts the water. Real ice-extraction concepts use heat." Do not claim a specific Mars-flown part; the "ice auger, thermal head" row is **NOT VERIFIED** in `field-tools.md` | `field-tools.md` row "Ice auger, thermal head" (NOT VERIFIED) |
| Station as a whole | SIMPLIFIED (Rodwell) | "Based on the Rodriguez Well: it melts a cavity in ice and cycles the water up a shaft. Tested at NASA for Mars, never flown." The game station melts nothing visible, takes no depth, and does not drain the ice | NTRS 20205011353 (VERIFIED, `machine-references.md` row 13) |
| Field solar pack | SIMPLIFIED | "A portable array sized from InSight's array, which made about 5 kWh per sol when clean. Dust lowers output." Output of 3 kWh/sol is **INVENTED** | PIA25284 (sourced, balance sheet 2b) |
| Charged reserve pack and Pack Dock | Game invention, not real | "Made up for the game: a battery pack that stores 4 kWh and takes 4 kWh from the grid to refill." No real analogue named | none |
| Sealed canister | Game invention, not real | "A sealed container so water does not freeze or boil off on the walk home." Real basis for storing ice samples cold: NTRS 20205005336 (VERIFIED) applies to samples, not to bulk water | `field-tools.md` row cold storage |

**Energy check (calc, general physics, not opened).** Melting 1 kg of ice takes about 334 kJ (latent heat of fusion, standard physics) = 0.093 kWh. Warming from about -50 C to 0 C at about 2.1 kJ per kg per K adds about 105 kJ = 0.029 kWh. Total about 0.12 kWh per litre. For 20 L that is about 2.4 kWh. The game's 2.0 kWh per batch is therefore **about 17 percent below** the real heat (calc), before pump and drill. Label it as a game discount, as the Oxygen maker's discount is labelled in the balance sheet. These two physics constants are **UNVERIFIED** here; the Subject Matter Expert should confirm before the journal says "real".

---

## 3. Chapter-3 active-minute budget

All **estimates, unplayed**. Active minutes only; waiting that the player can fill with other tasks is shown separately. Pacing target: 120 to 150.

| Task | Site N | Site F | Note |
|---|---:|---:|---|
| Read Hana's note, compare the two sites, walk or scan to see the shade | 10 to 15 | 10 to 15 | Decision 1 |
| Collect kit and packs at the bench; build or place an extra pack; read what the check needs | 8 to 12 | 8 to 12 | Decision 2: what to build at Cairn |
| Walk out, place the kit, fit packs | 2 | 5 | N about 20 s, F about 1 min each way plus fitting |
| Layout check: read, change packs or batches per sol, accept | 10 to 15 | 10 to 15 | Decision 3 |
| First batch, check the measured line against the plan | 5 | 5 | |
| Production and hauling for 3 canisters (2 trips) | 6 | 10 | walking, pouring, swapping |
| Recharge the reserve at the Pack Dock; brush the pack | 5 | 5 | ties to the grid |
| **Active subtotal** | **46 to 60** | **53 to 67** | |
| Waiting for batches (3 canisters) | about 22 | about 14 | fill with the chapter-2 follow-ups, brushing, or Outgasser upkeep |

**Gap against the pacing doc.** The bottom-up total is about 45 to 70 active minutes against a 120 to 150 minute chapter. This is an honest gap, **UNVERIFIED** until a timed run. I do not recommend padding it with walking or repeated hauling (pacing doc: "travel without a decision" is a cut candidate). Two honest ways to close it, in section 7: shrink the chapter budget, or fold the storm-preparation jobs that belong to the same system into chapter 3 (pack dock work, panel brushing, the first measured sol).

---

## 4. Storm tie-in: which loads can be deferred

The storm schedule is in `f1-storm-spec.md` and `pack/data/mars/hazards/dust_storm.json`: first storm at sol 14, 0.75 sol, maximum cut 60 percent x cap, warning one sol before. Chapter 4 depends on the station's power decisions as follows.

| Load | Tier | Deferrable in a storm? | Player decision |
|---|---|---|---|
| Oxygen maker, Water Reclaimer | 1 (life support) | No: protected by the grid rules | None; this is what the water store backs up |
| Regolith Oven | 2 | Yes, last | Rarely |
| Outgasser, Processor, Emitter | 3 | **Yes, first** | Pause them to save grid for the dock |
| Pack Dock (reserve recharge) | 3 | Yes | Charge before the warning, or accept a thin reserve |
| Station batches | local, not on the grid | Yes: skip batches, spend reserve, or stop | Choose a batch rule: "run on solar only", "allow reserve" |

What chapter 4 reads from the station (all from the layout record, nothing new): site, packs, exposure, dust stage, reserve at warning, batch rule, observed batches per sol, minimum reserve, and whether a batch was paused. These are the evidence fields the Instructional Designer owns (section 6).

The F1 ground rule (do not say storms cut solar before F1 locks) applies: the layout check's storm line stays **hidden** until the first storm has locked or a forecast card has been answered. Before that, the check shows daily supply and demand only. This needs one flag read from the storm system.

---

## 5. What must be built or changed

| # | Change | Where | Effort (UNVERIFIED) |
|---|---|---|---|
| 1 | Move the ratings (R, batch cost, batch volume, reserve, tolerance) to data (`pack/data/mars/field_water.json`) and the balance sheet (new section 2f) with INVENTED tags; the test compares the two | pack, balance sheet | small |
| 2 | Make supply time-based: pack output in kWh per sol integrated over the planet clock, batches limited by stored energy, not by the instant of the click | `FieldWater`, `PlanetSim` hook | medium |
| 3 | Second site (F) and the site list: `SampleReturnData` gets a list of sites with per-site station state; `water_station_sites.json` for positions and exposure targets; `CoreSurvey.install` reused | `mars.sample`, pack | medium |
| 4 | Exposure: measure e at placement (12 sun-direction rays, share unblocked), cache it, show it; data target is the fallback and the test fixture | `mars.sample` | medium, needs a terrain check on the same seed |
| 5 | Pure `StationLayout.check` plus unit tests (all rows in 2.3) | new pure class | small |
| 6 | Layout check screen on the station (and a line on the Monitor): numbers, arithmetic, verdict word and shape | `client`, `monitor` | medium |
| 7 | Pack Dock block at Cairn: tier-3 draw from the grid, recharge, Monitor Power row cause line | `machines`, `PowerGrid` | medium |
| 8 | Habitat water store hook: pouring canisters adds 20 L, Monitor Water row cause "Delivered", per-save integer | `mars.life`, Monitor | medium |
| 9 | Canister size 20 L, carry limit 2, labelled by site | `FieldWater`, item | small |
| 10 | Dust factor on the field pack; the brush works on it | `mars.dust` hook | small to medium |
| 11 | Tooltips and journal lines with verdict words and references (2.5), lang keys | pack lang, journal | small, text owned by Instructional Designer |
| 12 | Evidence snapshot written for the storm and readiness chapters (fields in section 4) | `mars.sample` | small |

### Gaps against what Codex built

| Gap | Built | Needed |
|---|---|---|
| Sites | one | two, per-site station state |
| Units | "units", instant | kWh per sol, integrated |
| Supply limit | none in daylight | energy-limited |
| Delivery | once per player, bucket only | per canister, to the habitat store |
| Resupply | none | Pack Dock and grid tier 3 |
| Dust, storm | storm factor only | dust factor, evidence record |
| Data | constants in code | data file and balance-sheet rows |
| Labels | names only | tooltips with verdict and reference |
| Save format | unversioned `SampleReturnData` | add a schema number before adding the site list; old saves read as one site |

### Invented numbers: change or label

| Number | Where | Action |
|---|---|---|
| `SOLAR_OUTPUT = 3` | code | Rename and rewrite as R = 3 kWh per sol at full sun; label INVENTED; anchor on 5 kWh/sol panel |
| `BATCH_COST = 2` | code | Keep 2 kWh; label as a game discount from about 2.4 kWh (calc, UNVERIFIED constants) |
| `START_RESERVE = 4` | code | Keep; label INVENTED |
| 20 L batch, 2 carried, 60 L target, exposure 0.6 and 1.0, 250 blocks, 10 percent tolerance | this plan | INVENTED; put in `field_water.json` |
| Pacing doc line "The invented commissioning numbers are 2, 3 and 4" | pacing doc | Add "per batch, per click, and units" clarification when the rewrite lands (Producer or Codex; I only add a pointer) |

---

## 6. Build slices for the Technical Lead

Effort is **UNVERIFIED** (S about half a day, M about a day, L two days or more). Each slice is one commit with tests. Order keeps the shipped slice working at every step.

| Slice | Content | Done when | Tests |
|---|---|---|---|
| W1: data and units | Items 1, 9. `field_water.json`, balance sheet 2f, kWh naming, canister 20 L and carry limit | The existing GameTests still pass; the new data test fails if the sheet and the JSON differ; the lang line says kWh | Unit: data against sheet. GameTest: carry limit 2 |
| W2: layout check, pure | Item 5 | Every row of the 2.3 table is a unit test; boundary tests at M = 0 and M = one batch cost; no Minecraft import (ArchUnit) | Unit |
| W3: energy over time | Item 2, 10 | A batch can only start with stored or produced energy; two sols at 1 pack on N give the calc batch count within 1; a dust stage 4 pack makes 60 percent; the storm factor cuts output the same step it starts | Unit and a paused-clock test (I-3) |
| W4: second site and exposure | Items 3, 4 | Both markers appear after the ice core is filed; both can complete the chapter on the same fresh seed; exposure shown at each site matches the measured value within 0.05; old save loads as one site | GameTests; a save round trip |
| W5: layout check screen | Item 6 | Opening the station shows S, D, balance, storm draw (hidden before F1 locks), reserve margin, verdict word with a shape; changing a pack updates the numbers at once; planned and measured lines are both shown | UI GameTest or screenshot per `tools/screenshots` |
| W6: habitat water and Pack Dock | Items 7, 8 | Pouring 3 canisters adds 60 L to the store (cap 120); the Monitor Water row says "Delivered"; the dock draws 4 kWh at tier 3 and the Monitor Power row says so; a reload does not duplicate | GameTest and unit |
| W7: labels and evidence | Items 11, 12 | Every machine has a tooltip with a verdict word and a reference; the evidence record has all fields in section 4 and survives a reload; the Instructional Designer's content review passes | Content test (CR rules), save round trip |

Cross-slice **done when:** a fresh Survival player on one seed completes chapter 3 at Site N and at Site F with no commands, the check shows the same planned supply and the measured supply within 10 percent on the same run, and a timed run records the active minutes per section 3.

---

## 7. Open owner decisions

| # | Decision | Type | My recommendation |
|---|---|---|---|
| 1 | Keep the **two sites** as in the pacing doc (N existing, F new at about 250 blocks), or keep the single built site and make the second choice "which pack layout" only? | ill-structured (fun vs build cost) | Two sites. A choice with no place to go is not the pacing doc's decision. Cost: slices W4 and W3 |
| 2 | What does the delivered water do at the habitat? A) blackout margin in the existing store (recommended). B) A greenhouse store (new, needs the food system). C) Only a story beat | ill-structured | A. It uses what exists and feeds the storm chapter. Note: with the Reclaimer working, the store barely moves, so the player must see the blackout case explained |
| 3 | Chapter 3 length: the bottom-up estimate is 45 to 70 active minutes against 120 to 150. Shrink the budget to about 75 to 100, or move storm preparation (dock, brushing, one measured sol) into chapter 3? | ill-structured (pacing across chapters) | Shrink to 75 to 100 and keep the total at 8 to 10 hours by adding the freed time to the storm and readiness chapters, which have the real decisions. Confirm with a timed run before changing the doc |
| 4 | Pack Dock draws from the planet grid at tier 3 (couples station and habitat), or the reserve recharges for free? | ill-structured | Tier 3 draw. It is the one cause the Monitor can name and makes the storm decision real. If it feels punishing, lower the draw to 2 kWh |
| 5 | Use real physical units (kWh, litres) in player text, or keep "units"? | well-structured | kWh and litres: the balance sheet already does |
| 6 | Show the storm line in the layout check before the first storm? | well-structured | No, until F1 locks (the Landing ground rule; CR-F9) |
| 7 | One delivery per player, as shipped, or per canister? | well-structured | Per canister for the store; keep the one-time bucket as the "first water" beat |

**Assumptions to challenge:** sun direction can be raycast in the planet dimension; the W1/W2 terrain allows a legal Site F at about 250 blocks; the habitat store can accept deliveries (`LifeSupport` has no add-water hook that I confirmed); a sol equals 24,000 ticks in `FieldWater`'s daylight test.

**What would make it better defined.** A timed fresh Survival run at each site (pacing doc "solo timing checklist"); a terrain check for Site F on the seed; the SME check of the two physics constants; the Instructional Designer's alignment table for the evidence fields.

---

## 8. Handoffs

> **To:** Technical Lead · **Problem type:** well-structured
> **Problem:** Build slices W1 to W7.
> **Context:** `docs/design/water-station-plan.md` sections 5 and 6.
> **Needed from them:** effort estimates, a terrain check for Site F on the seed, an answer on the `LifeSupport` add-water hook and the `SampleReturnData` schema number.
> **Done when:** the cross-slice done-when in section 6 is met.

> **To:** Instructional Designer · **Problem type:** well-structured
> **Problem:** Alignment check and wording for the layout check, tooltips and evidence fields.
> **Context:** sections 2.3, 2.5 and 4. Goals B1, B3, C1, C2.
> **Needed from them:** goal IDs and message text in the shared format; the evidence fields list.
> **Done when:** the alignment table has a row for each new element.

> **To:** Subject Matter Expert · **Problem type:** well-structured
> **Problem:** Confirm the melt energy (about 0.12 kWh per litre), the thermal-head wording, and the Rodwell label.
> **Context:** section 2.5.
> **Done when:** each marked UNVERIFIED value is verified, corrected or removed.

> **To:** Producer · **Problem type:** ill-structured
> **Problem:** Decision 3 (chapter 3 budget) changes the pacing table.
> **Needed from them:** the cross-role review and the owner call.
