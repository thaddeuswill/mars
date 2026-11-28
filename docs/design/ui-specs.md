# UI Specs — Mars Terraforming

**Owner:** Lead Game Designer (screens, flows, wording) · Visual system: Lead Artist ([style guide](../art/style-guide.md) §4, §7, §11) · **Status:** Draft 1 (2026-11-26). Layout and wording are **fluid** (TEAM.md 8.1). Nothing here has been playtested. · **Depends on:** [DESIGN.md](../../DESIGN.md), [LEARNING.md](../../LEARNING.md) §4.6–4.7, [balance sheet](balance-sheet.md), [messages/](messages/README.md)

**Rules every screen follows**
- Fits 420×236 GUI px (style guide §4.5). Color is never the only signal: every state also has a shape, pattern, or word (style guide §4.1).
- Words a 12-year-old knows; science words defined on first use. No "lesson", "objective", "quiz", "learner" (TEAM.md 8.4).
- Every number has an icon or a picture next to it. Every value shows a trend arrow (shape: up, flat, down).
- Middle school (MS) and high school (HS) bands see the same layout; HS adds numbers and "read more" (LEARNING.md §5 grade-band rules).

- **PROCESS.md §4 UI rules apply to every screen:** one message at a time at the top; no modal pop-ups for progress; HUD panels hidden over full-screen sheets; values drawn larger than their labels; the next step marked; a dark backing strip behind every line over the 3D world, with HUD variants of icons drawn for light journal pages; only actions the player can do now (locked recipes hidden, not greyed out; on gentle guidance one quiet line says what unlocks more); real instrument and machine names; a deliberate pixel font for the journal and Monitor (Lead Artist), with every glyph we use checked (°, −, ×, ₂ if used, curly quotes); thousands separators and units on every number through one formatting helper ("1,500 BU", "−20 °C", "0.57 kPa").
- **Size check:** 420×236 GUI px is 1280×720 at GUI scale 3. Every screen is checked by screenshot at 1280×720 (PROCESS.md §2).

---

## 0. Message delivery (interruption option I-C)

Follows TEAM.md 8.6 as decided (option I-C: LEARNING.md §4.6 rules 1–11 as the Stage 3 test configuration, with the two flow guards).

| Surface | What goes there | Modal? | Counts toward the pop-up cap? |
|---|---|---|---|
| **Top line** (one at a time, backing strip) | The newest colony-log line; others queue behind it (≤ ~3 per minute, similar lines merged: "3 filters worn") | No | No (log-line cap) |
| **Side panel** (right edge, collapsible) | Next-gate bar, "just finished" note (stays until the next real action: placing, mining, or opening a machine), forecast prompts, Shift Briefings, "Report ready to send", unread messages | No | Forecast prompts and briefings: yes, when they open automatically at a natural pause |
| **Full-screen sheet** (HUD hidden) | Journal, Monitor, Keeper's Report, Keeper's Record, machine screens | Opened by the player, or by the game only at a natural pause | Keeper's Report auto-open: yes |
| **Blocking warning** | Only life-threatening firsts: first O2 critical, first breach, first solar-event exposure outside | Yes | No (safety) |

- **"Card"** in the message files means a side-panel card, never a modal window.
- **Gate reached:** the world changes and the side panel shows "Phase 2 reached" with what unlocked. No modal. **Keeper's Report (confirms the Producer's fix for the PROCESS.md vs. I-C rule 3 conflict):** one log line ("Keeper's Report ready to send") plus a side-panel entry. The report opens full screen **only when the player chooses it, or at the next natural pause** (with a "Later" button). It never opens over danger or building, so it is never a modal pop-up for progress. An unsent report is re-offered **at most once per session** plus the "Since last shift" recap line (flow guard 1).
- **Sequence at a gate:** report → Mensah's reply (after its delay) → Shift Briefing. One item visible at a time; together they count as one pop-up.
- **Forecasts:** shown in the side panel at the next natural pause; result first in the queue; deferred forecasts lock as "expired", never wrong. No new forecast or report pop-up in the last ~5 minutes of a class (teacher end-of-session signal). **Monitor open with an unanswered F3, F5, or F8:** the forecast card shows first ("Log your forecast before you look"; Answer or Skip), then the Monitor. Looking never silently closes a forecast (LEARNING.md lock-point rule, CR-F9).
- **Caps are config values** (`ui.popupMinMinutes` ≈ 10, `ui.logLinesPerMinute` ≈ 3), set from Stage 3 action-log counts (flow guard 2).
- **Groups:** one player's prompt never pauses others.

---

## 1. The Planetary Monitor: overall layout

A block in the dome (and later in outposts). Opening it is a **natural pause** (TEAM.md 8.6).

| Area | Content | Goals |
|---|---|---|
| Top bar | **Next-gate goal** (§3) | C3, B1 |
| Left column | **Dome** tab: dome O2 reserve, water, power, filter wear, open failures (links to the Shift Board) | C1, C2 |
| Center | **Planet** tab: the Index values shown in this phase (§2), each a row with icon, value, trend arrow, and a one-line top cause ("Outgassers +0.30/sol") | A1–A5, B1, C3 |
| Row click | Opens the value page: graph of the last 10 sols with cause lines labeled **on the graph** (DESIGN.md, Multimedia: text next to what it explains) | B1, C3 |
| Right strip | Milestones and alerts: space weather (§4), storm forecast, fauna page link (from Thaw) | A4, C1, B2 |
| Bottom | "Read more" (HS default open; MS closed) | — |

**Cause breakdown default per phase (fading hook; ID owns the schedule, LEARNING.md §4.8):** Phase 1: open on every value row. Phase 2: open on values new this phase (temperature, hydrosphere, fauna), closed on pressure. Phase 3: closed by default, one click opens. **Re-scaffold:** whenever a value leaves its band (or a hold pauses), that row's breakdown opens by itself and stays open until the value is back in band.

---

## 2. Progressive disclosure of parameters by phase

The Monitor shows only the values in play (DESIGN.md, Cognitive load). A new row appears with a BELL log line ("New on the Monitor: Water") and a one-time outline on the row. Values not yet shown still exist in the Index; they simply aren't on screen.

| Shown from | Planet rows added | Derived and extra displays | Why then |
|---|---|---|---|
| Start (Landing) | **Pressure** (log-scale gauge with milestones, style guide §11.1), **Temperature**, **Water** line ("Water boils here at {boil_c} °C") | "Air mix" fact line: about 95 % CO2, almost no O2 (static text in Phase 1; Landing step 3 points at it; A1) | Phase 1 is about pressure; the water line must be there before F4a so its "Check:" pointer has something to point at |
| First ice change (F4a) | (water line gets its outline highlight and a BELL line) | HS: triple-point notch explained | A2 moment: the boiling point sits next to the event |
| First panel at dust stage 1 | Dome tab power row gets the cause line **"Panel dust −{n} %"** (separate from "Storm: less sunlight −{n} %"); looking at a panel shows its stage bar | — | Power drift needs a named cause the moment it starts (DESIGN.md, Solar panel dust) |
| Dome stable | Pressure cause lines get "Outgasser" | — | First lever |
| Phase 2 begins | Temperature cause lines (emitters, polar frost) | HS: polar frost loss as a named sink (B2) | Second lever |
| Thaw | **Hydrosphere** (% surface water), **Fauna** page (fauna pressure F, signatures by machine, map with quiet zones) | Ground-ice survey layer | Water and fauna arrive together |
| Phase 3 begins | **O2**, **CO2** as live rows; **Breathable air** panel (§5); **Biomass** | Carbon flow view, opened from the CO2 row (HS default; MS via read more) | Balance phase |
| Breathable / Equilibrium holds | **Hold counters** in the top bar (§3) | — | The goal becomes "hold" |

Count of planet rows on screen: 2 (Phase 1) → 4 (late Phase 2) → 6 (Phase 3). Choice load rises with the phase (TEAM.md, Interactivity).

---

## 3. Next-gate goal display (top bar)

**Purpose:** a clear, specific, attainable goal at all times (flow: clear goals; Zeigarnik: a visible unfinished task). Answers the unclear task "raise pressure" with an ending: *how much, and how close am I?*

**Layout:** `Next: Phase 2 · Pressure 5 kPa · [progress bar] 62 % · ~4 sols at this rate`

| Element | Rule |
|---|---|
| Gate name | Player language ("Phase 2", "Thaw", "Breathable air") with the gate-diamond icon |
| Condition(s) | One chip per condition. Multi-condition gates (Phase 3: pressure **and** temperature) show one bar per condition; the gate is the **lowest** bar |
| Progress | For pressure: progress along the **log scale** from the previous gate's value to the target (so Phase 1's 0.6 → 5 kPa doesn't sit at 0–10 % for hours). For temperature: linear from previous gate value. Hydrosphere: linear from 0 |
| Estimate | "~N sols at this rate" from the 1-sol net trend. Shown only when the trend is up; otherwise "Not rising: check causes" (link to the value page). Rounded to whole sols; "< 1 sol" below 1 |
| Dome stable (machine-state gate) | "Life support: {n}/{hold_sols} sols" (tick boxes optional, cosmetic). **Same hold rule as every hold** (balance sheet §2c decision 7): on a failure it shows "Waiting: {reason}. Resets in {t} sol if not fixed" and the count keeps its value; only after more than 1 sol out (classroom 0.5) does it reset, with a failure-report line saying why |
| Holds (Breathable, Equilibrium) | "Holding: 4/7 sols" with a ring; if a value leaves the band: "Paused: O2 out of band · resets in {t} sol if not fixed" (hold rule, balance sheet §4) |
| After Equilibrium | "Next: build and light the beacon" with component checklist (DESIGN.md content lists) |
| Never shown | Scores, ranks, XP, or anything about other groups |

Also shown as a small HUD chip (gate icon + bar) that the player can turn off in settings. It never flashes.

**Recommended builds (paradox of choice).** Under the bar, a short **"Useful now"** list (≤ 3 machines) for the current gate, from the gate data (e.g. Phase 1 after Dome stable: Regolith Outgasser, battery, solar panel). The same list is pinned at the top of the crafting/recipe view, marked with a small clipboard icon, so players aren't facing every recipe at once. It recommends, never locks; Lens B players can ignore it. Lists live in datapack JSON next to the gates.

| Gate being worked toward | "Useful now" (draft) |
|---|---|
| Dome stable | Seal kit, filter cartridge, battery |
| Phase 2 begins | Regolith Outgasser, solar panel, battery |
| Thaw | Atmospheric processor, super-greenhouse emitter, transit tube |
| Hydrosphere | Ice extractor, meltwater treatment, insulation shroud |
| Phase 3 begins | Emitter, processor, quiet-zone marker |
| Breathable | Biome seed kit, soil treatment, algae vat |
| Equilibrium | Carbon scrubber, biome seed kit, beacon components |

---

## 4. Solar-event warning (~1 sol ahead): F2 and F7

**Goal:** time to predict and to plan (A4, B3, C1), then an unmistakable safety action. The forecast must **lock before** any message reveals the answer.

| Time | What appears | Interrupts? |
|---|---|---|
| T−1 sol | Log line `log.solar.warn`; HUD **sun-burst icon** (hexagon outline, style guide status shapes) with countdown "~1 sol"; Monitor "Space weather" row. Forecast F2 (first event) or F7 (first after pressure doubled) is queued for the next natural pause | No |
| T−0.25 sol | **Forecast locks.** Log line `log.solar.shelter` names the shelter; HUD icon gains a bold border and the countdown switches to minutes; one soft two-tone chime (not the alarm) | No |
| Onset | HUD radiation meter appears when outside (bar + rising-dose arrow); log `log.solar.onset` | No, except the **first-ever onset while outside**: a blocking warning (rule 3: life-threatening first) |
| During | Dose builds only while exposed; shielding blocks and depth stop it (DESIGN.md §3) | — |
| End | Log `log.solar.end`; HUD icon clears; forecast result queued first at the next natural pause | No |

- Real-time length: 1 sol = 20 minutes of simulation time in every preset, so the warning is ~20 minutes of play in both standard and classroom mode. The classroom rate multiplier doesn't shorten a sol.
- Rule 5 (end of class): if the T−1 sol warning would fall in the last ~5 minutes of a classroom session, the event is scheduled after the next resume instead.
- HS read more on the Monitor row: "Expected surface dose: {dose_pct} % of the first event", shown only **after** lock (it gives away F7).
- Accessibility: icon shape + countdown text + chime with subtitle "[Solar event warning chime]" (style guide §4.7).

---

## 5. Breathable-air panel (the "Air window")

Accepts the Lead Artist's **Air window** (style guide §11.2) and the Lead Instructional Designer's recommendation (LEARNING.md §4.7): one gauge for both bands, three zones in words and shapes, the two numbers underneath. Goals: A1, A5, B4, C3.

**Air check row** (both bands): three small gauges, each with a target notch and a check or cross shape.
| Check | MS label | HS label | Condition |
|---|---|---|---|
| Pressure | Thick enough | Pressure ≥ 75 kPa | pressure ≥ 75 kPa |
| O2 | Oxygen push | O2 partial pressure ≥ 16 kPa | O2 fraction × pressure ≥ 16 kPa |
| CO2 | Low CO2 | CO2 partial pressure ≤ 0.5 kPa | ≤ 0.5 kPa |

When all three show a check **and** the hold is complete, the helmet icon changes shape from closed to open.

**Zoomed O2 gauge** (15–27 % O2). Zone wording (final, changes the Artist's draft labels):
| Zone | Range | Label (MS and HS) | Pattern + pictogram (Artist) |
|---|---|---|---|
| Too little oxygen | below 16 kPa ÷ pressure | **Too little oxygen** | Sparse dots, closed helmet |
| Breathable | lower edge to 23 % | **Breathable** | Clear, bold outline, open helmet |
| Fire risk | above 23 % | **Fire risk** | Diagonal hatch, flame |

*Change from the Artist's draft:* "Too thin to breathe" → "Too little oxygen", because "too thin" is the **pressure** check's job; mixing them would blur the two causes the panel exists to separate. "Breathe here" → "Breathable" to match the journal and LEARNING.md.

**States the panel must handle** (from the balance sheet numbers; no numbers changed):
| Pressure | Lower edge (16 ÷ p) | Panel shows |
|---|---|---|
| ≥ 75 kPa | ≤ 21.3 % | Normal: the Breathable zone is open; the edge slides down as pressure rises (window widens on screen) |
| 69.6–75 kPa | 21.3–23 % | Breathable zone drawn **outlined but hatched lightly**, with the note "Not thick enough yet" next to the cross on "Thick enough" |
| < 69.6 kPa | > 23 % | No Breathable zone at all. Text: "No safe oxygen level at this pressure. Raise pressure first." |
| < 60 kPa | > 26.7 % (off scale) | Same text; edge marker pinned to the top with an arrow |

**Time-to-edge estimate** (LEARNING.md §4.7 item 4): under the gauge, "Fire risk in ~{t} sol at this rate" or "Too little oxygen in ~{t} sol", shown only when an edge is under 2 sols away. MS shows "soon" (< 0.5 sol) or "in about a sol"; HS shows the number.

**Numbers underneath:** MS: O2 % only, partial pressure in "read more". HS: O2 %, O2 partial pressure, CO2 partial pressure, and the Air window chart (style guide §11.2 level 2) one click away.

**Not used:** a single "breathability %" number (hides the two causes).

**World cue:** from Phase 3 the **weather mast** (§7) carries O2 and CO2 **gauges** (indicator bars, never tinted gas) showing the same values, so the panel has an honest in-world twin. Its barometer shows pressure from the start.

---

## 6. HUD

Minimal, vanilla-style. Left: suit O2 (bubble icon + bar + number), suit power. Right: active warnings as shaped icons (storm, solar event, radiation dose, perchlorate exposure), each with a short word. Top center: optional next-gate chip (§3). No HUD element flashes more than 3 times per second (style guide §4.6). Messages arrive as one colony-log line at the top (§0); everything else follows option I-C (§0). All HUD panels hide when a full-screen sheet opens.

---

## 7. Lead Artist proposals: decisions

| Proposal | Decision | Spec |
|---|---|---|
| **Weather mast** | **Accept** (user adopted), with the SME's instrument fixes. | Instruments: windsock, lift balloon, red spirit thermometer (not mercury), dial barometer (kPa), and **O2 and CO2 gauges** (indicator bars, never tinted tubes). One stands outside the dome from the start (Landing step 7 passes it); craftable after Dome stable for outposts. **The gas gauges are fitted at Phase 3 begins** (BELL: "Gas gauges fitted to the weather mast"), matching the Monitor's progressive disclosure, so a Phase 1 player isn't shown a value the Monitor hides (Technical Lead's flag; my recommendation, lower cognitive load). The empty gauge brackets are visible from the start. Not required for any gate. Goals: A1, A4, A5, C3. *Needs the Artist's and ID's agreement (handoff)* |
| **Quiet-zone marker post** | **Accept, with a rule change.** | The quiet zone is defined by the rule (no active machine within 48 blocks; balance sheet §6), not by the marker. Placing a marker **names** the zone, draws its 48-block ring on the Monitor fauna map, and warns ("Machine inside quiet zone") if a machine is switched on inside the ring. A zone works without a marker; the marker makes it visible and plannable (C3, B2, D1) |
| **Thawling defensive behavior** (rear up, frills flared, short shove, curl and roll away; no lunge; no gore) | **Accept.** | Numbers added to the balance sheet §6 (draft): juveniles shove with knockback only, 0 damage; later-life-stage adults shove for 1 damage (half a heart) plus knockback, once, then flee. They never chase. This keeps "they only fight back if attacked" true and keeps lethal defense a choice with no reward beyond protecting a machine |
| **Air window** | **Accept**, zone labels changed (§5) | — |
| **Shift Board** visuals (style guide §11.3) | Accept | Status words "Open / Claimed / Fixed" with the three shapes |
| **Ending cards** (style guide §11.4) | Accept | Same frame for every card |

The content lists the Artist asked for (crops, biome types, maintenance parts, beacon components) are in DESIGN.md, "Content lists".

---

## 7a. Recipe view and session end

**Locked items: "Unlocks at…".** Locked recipes are hidden, never greyed out (PROCESS.md §4). On **gentle** and **standard** guidance, the recipe view ends with one quiet line naming the next unlock in planet terms: *"More machines unlock at Phase 2 (pressure 5 kPa)."* On **expert**, no line.

**Shift log** (optional, classroom): at the teacher's end-of-session pause, a three-line side-panel card from the player's own data (messages/phase-1.md §13).

## 8. Journal

**Keeper's Report sheet.** Delivered as one log line plus a side-panel entry (§0). Contents: a **"Your shift"** block first (own events only, in positive terms: machines you built, failures you fixed, forecasts you logged and got right, times you checked the Monitor before building; missed forecast topics link to their blank Keeper's Record pages), then the team summary (built from data), own forecast tally, one reflection question, a text box, **Send** and **Later**. Beside every free-text box, in both bands (`report.name_note`): *"Don't write your name or anyone else's. Your report goes to Earth with your Keeper number only."* In classroom mode the note adds (`report.name_note.class`): *"Your teacher can read this."* (LEARNING.md §5.4; reflections.csv scrubbing is the Technical Lead's backstop.)

Tabs: **Shift notes** (gate entries, Hana's notes, briefings) · **Messages** (archive, unread marked with a dot and a count) · **Forecasts** (own tally per phase: "Phase 1: 3 of 4 right") · **What caused it?** (self-check page; final name of the old "Explain it") · **Keeper's Record** (header "What the colonists will need to know"; own-evidence pages and the "Cairn team" section).

Every page pairs text with a small picture or Monitor graph (DESIGN.md, Multimedia). Text budgets: story bible §6.1.

---

## 9. Monitor wording (Stage 2 straw man, reviewed 2026-11-27) and pause design

**Status:** wording is **fluid**; the straw man is in `pack/assets/mars/lang/en_us.json` (`monitor.*`). Reading level target: grade 6-7. Units and numbers come from the one formatting helper (§ rules above), not from the lang strings. Not playtested.

| Key | Straw man | Recommended final | Why |
|---|---|---|---|
| `monitor.title` | Planetary Monitor | Planetary Monitor | Real name in the vocabulary; keep |
| `monitor.sol` | Sol %s | Sol %s | Short; the first-use definition ("1 sol = one Mars day") goes in the journal, not the screen. Add "(paused)" as a suffix when paused (below) |
| `monitor.no_planet` | The Monitor has no planet to read here. | This Monitor only works on Mars. Travel there to read a planet. | Says what to do, not only what is wrong |
| `monitor.row.pressure` | Pressure | Air pressure | "Pressure" alone is ambiguous for a 12-year-old; HS band may show "Pressure" with the unit in the line |
| `monitor.row.temperature` | Temperature | Temperature | Keep |
| `monitor.row.water_boils` | Water boils at | Water boils at | Keep. It is a derived value (TEAM.md "Boiling point at current pressure"); a "read more" line says why it moves with pressure (A1) |
| `monitor.water.no_liquid` | No liquid water at this pressure | Too thin for liquid water | About half the length, so it fits the panel without shrinking. Read-more (HS default open): "Below 0.61 kPa, ice turns straight into vapor." (0.61 kPa is the water triple point; **SME to confirm the sentence**) |
| `monitor.trend.rising` | Rising | Rising + up-arrow shape | Word stays; add the shape (colour and glyph never the only signal). Check the arrow glyph in the pixel font first |
| `monitor.trend.steady` | Steady | Steady + flat-bar shape | Same |
| `monitor.trend.falling` | Falling | Falling + down-arrow shape | Same |

**Keys still missing (propose when slices 3 and 4 land):** `monitor.cause.outgasser` = "Outgassers: +%s per sol" (one line per source, never a bare number, B1); `monitor.cause.none` = "Nothing is changing this right now."; `monitor.trend.paused` = "Paused".

**Stale arrival line (Technical Lead handoff).** I found no "The planet is empty for now" text left in `mod/src` or `pack` (grep, 2026-11-27); `docs/team/reports/2026-11-27-technical-lead-arrival-copy.md` suggests it was already replaced. If it returns, use: "You are on Mars. Place a Regolith Outgasser and a Planetary Monitor, then watch the pressure."

**Slice 4 gate wording (new, straw-man, not reviewed by the Lead Game Designer; in `en_us.json`).** `monitor.row.next_goal` "Next goal"; `monitor.row.goals_reached` "Goals reached" (value "1 / 2"); `gate.mars.dome_stable` "Dome stable"; `gate.mars.phase_2_begins` "Phase 2 begins"; `monitor.gate.dome_stable.progress` "Life support, no failures" with "1.0 / 3 sols"; `monitor.gate.dome_stable.waiting` "Life support is not steady. The count waits."; `monitor.gate.phase_2_begins.progress` "Air pressure" with "0.60 / 5 kPa"; chat `gate.reached` "Goal reached: %s", `gate.unlocked` "You can now build: %s"; action bar `gate.locked.placement` "Not yet. Reach "%s" first." Differences from section 3: no tick boxes yet (a number, not boxes), and the hold counter pauses for a short failure and resets after 1 sol (balance sheet 4), where section 3 says a failure resets visibly. **Resolved 2026-11-27 (proposed, balance sheet §2c decision 7): pause, then reset after more than 1 sol (classroom 0.5), for every hold; §3 above is updated to match.**

**Monitor review fixes built (2026-11-27, straw-man wording, new keys in `en_us.json`):** `monitor.cause.needs_power` "needs power", `monitor.cause.low_power` "low power", `monitor.cause.dusty` "dusty, makes less", `monitor.power.summary` "Making %s, using %s units/sol", `monitor.goals.count` "Goals %s", `monitor.close_hint` "Esc to close"; `monitor.power.short` changed to "Short on power". The trend word ("Rising") is dropped when the value needs the room; the shape and the signed rate stay. Colours and sizes: `mars.client.MonitorStyle`.

### Slice 5 wording (proposed 2026-11-27, Game Designer; straw man for the grade 6-7 check by the Instructional Designer)

Goals: B1, B2. Line format follows `monitor.cause.outgasser` ("Outgassers: +%s per sol"). The number comes from the formatting helper.

| Key | Text | Shown when |
|---|---|---|
| `monitor.cause.oven` | "Regolith Ovens: +%s per sol" | At least one Oven is placed. Suffixes as for Outgassers (`needs power`, `low power`) |
| `monitor.cause.polar_frost` | "Polar frost: %s per sol" (the number is negative, with a minus sign and a down shape, never colour only) | The sink is running (T below -20 C) and its rate, rounded by the helper, is not 0.00. Rule: **hide at baseline**. At 0.60 kPa the sink is zero, so no line; it first appears near 0.85 kPa (2 % x 0.25 = 0.005 per sol), about when the first Outgassers run: the planet pushes back after you push (pillar 5) |
| `monitor.cause.polar_frost_release` | "Polar frost gives back: +%s per sol" | T above -20 C and the reservoir (or buried CO2) is releasing |
| `monitor.cause.polar_frost.read_more` (HS default open, MS one click) | "On real Mars, about a quarter of the air freezes onto the poles each winter. In spring the dry ice turns back into gas, so the air pressure goes back up." (SME wording, `docs/science/frost-sink-review.md` Q4; keep "about a quarter", sources differ; it states the cycle is reversible) | With the line. **ID to check grade 6-7 and CR-F9/F10** |
| `monitor.estimate.levelling_off` | "Levelling off: the frost takes back about as much as your machines add." | Net 1-sol trend below 0.005 kPa/sol (*invented*) and the goal not reached. Replaces "Not rising: check causes" in that case |
| `monitor.estimate.levelling_off.hs` | "The two balance near %s. More machines move the balance up." | High-school band, read-more only |
| `monitor.oven.tooltip` | "Bakes soil and releases a little gas. Water comes later." | Oven item tooltip (names the missing water, decision 6) |
| `monitor.cause.polar_frost` while paused | Line stays, same value; the reservoir does not change | Session paused |

The frost line is a cause line like any other (Phase 1: open by default, re-scaffold rule in §1). It never flashes and carries no warning colour: it is the planet balancing, not a failure.

**Monitor option A keys (2026-11-27, straw-man, BACKLOG #38).** `monitor.event.placed.regolith_outgasser` "Outgasser placed" (one key per pressure-making machine; add one with each new machine); `monitor.plot.empty` "History starts after sol 1."; the plot reuses `monitor.sol` ("Sol %s") for the X axis and `gate.reached` ("Goal reached: %s") for goal markers; the Y axis shows the unit from the Index (kPa). The Instructional Designer should check "History starts after sol 1." and whether goal markers should read "Goal reached: Dome stable" or shorter. Pa appears only in the journal (not built).

### 9.1 Monitor pressure plot: scale and goal line (**option D adopted by the owner**, goal line from sol 0, original height retained at first; wording reviewed in §9.2; built 2026-11-27 except the one-shot rescale line)

**Update 2026-11-27 (owner approved, peer coordinator lane):** the plot is about 8 px taller (25 px in the powered state, from 17) and the goal label now sits in a 9 px strip above the plot, right-aligned over the goal line, so it never touches the data line. Event labels that cross the goal line get a backing. Panel 155 GUI px in the powered state (test bound at most 158; fits 240 px at scale 3 and 360 px at 720p scale 2). `MonitorStyle.TARGET_H` 155, `PLOT_HEAD_H` 9.

Goals: C3 (read data to decide), B3 (predict from a trend), B1 (see cause and effect). Pillars: the planet is the quest log, every change is visible, compact before wide. Full comparison and reasoning: `docs/team/reports/2026-11-27-game-designer-plot-scale.md`.

**Problem with the built plot** (`PlotScale.niceMax`, top = next 1, 2, 5 or 10 above 1.1 x the largest value). (1) Between 4.55 and 5 kPa the top jumps from 5 to 10, so the whole line halves in height just before the Phase 2 gate. A rising game looks like it fell. (2) Nothing on the plot says where the goal is. (3) In Phase 3 (5 to 75 kPa) the top keeps stepping, so the shape never builds up.

**Proposal: phase-stepped fixed range with a labelled goal line.**

| Rule | Value |
|---|---|
| Baseline | Always 0 (proportions stay honest; no truncated axis) |
| Goal line | The next **pressure threshold not yet reached**, read from the gate data: 5, then 30, then 75 kPa. Solid thin line across the plot (event markers stay dashed, so the shape tells them apart) |
| Top of the plot | 1.2 x the goal: 6, 36, 90 kPa. The goal line sits at 83 % of the height, so the line can be seen to arrive |
| Overshoot guard | Keep 1.2 × goal until a sample exceeds that top. Then use `niceMax(largest sample)` to keep the full series visible. For example, 31 kPa fits under a 36 kPa top while the temperature condition is still short. |
| After the last threshold | Goal line stays at 75 kPa (the Breathable pressure); top stays 90 |
| When the range steps | The moment the gate latches, the whole history is redrawn on the new range (old part is squashed low). The "Goal reached" marker is on the same sol |

**What the player sees** (plot about 17 px tall):

| Moment | Pressure (kPa) | Line height now (axis top) | Proposed (axis top) |
|---|---|---|---|
| Sol 0 | 0.6 | 10 px (1) | 2 px (6) |
| Early Phase 1 | 1.6 | 13 px (2) | 4 px (6) |
| Just under the gate | 4.5 | 14 px (5) | 12 px (6) |
| Just over | 4.7 | 8 px (10): **the line halves** | 13 px (6) |
| Phase 2 gate latched | 5.0 | 8 px (10) | 2 px (36): the range steps, with a note |
| Just before Phase 3 | 30 | 10 px (50) | 13 px (36) |
| Phase 3 gate latched | 30 | 10 px (50) | 5 px (90): the range steps, with a note |
| Breathable | 75 | 12 px (100) | 13 px (90) |

(Heights are computed from the formulas for a 17 px plot (16 px of rise), not measured in game.) The honest cost: early Phase 1 looks flatter than today (4 px instead of 13 px at 1.6 kPa), and the line starts nearly on the baseline. The signed rate in the Pressure row carries that small movement.

**Wording (straw man, grade 6-7 check by the Instructional Designer):**

| Key | Text | Where |
|---|---|---|
| `monitor.plot.goal` | "%s: %s" giving "Phase 2 begins: 5 kPa" (gate name, then the value from the formatting helper) | Right end of the goal line, above it; on the other band if the series crosses it |
| Axis, baseline | "0" | Left, at the baseline (as built) |
| Axis, goal tick | "5" in the left margin at the goal line (unit stays in the existing "kPa" top label) | Left margin, level with the goal line |
| Axis, top | no number; the top is the unlabelled frame. Two labelled anchors (0 and the goal) are enough to read a linear scale | none |
| `monitor.plot.rescaled` | "The graph now goes up to %s. Your old readings are squashed." | One chat or action-bar line, once per range step. HS default also in the plot's read-more |
| `monitor.plot.caption` | "Air pressure over time" (Instructional Designer to confirm; option raised in the option A report) | Under the plot, only if room |

Number-plus-shape, never colour only: the goal line is solid, event lines dashed, and the label always carries the number.

**What the Technical Lead builds (cost: small to medium, estimate **unverified**, no Minecraft-version risk):**
1. `PlotScale.topFor(goal, maxSample)` (pure) and tests: tops 6, 36, 90; overshoot guard; no jump between 4.5 and 5 kPa. Replaces `niceMax` use in the screen (keep `niceMax` for the overshoot guard).
2. `MonitorView.History` gains `goalLine {name, value}` (next unlatched gate that has a pressure condition, read from `pack/data/mars/gates/`). Payload change: extend the boot round-trip check. **No save schema change** (the range derives from gates, not from stored history).
3. `MonitorScreen` draws the solid line, its label and the left tick, using the existing "label on the band the series does not cross" rule. Heights in `MonitorLayout` do not change.
4. One-shot rescale line on the client when the goal line changes (optional in the first slice).
5. Tests: goal values equal the gate JSON; identical in the standard and classroom presets.

**Physical thresholds never scale.** The goal line value is read from the same gate JSON as the gate itself (invariant I-1, DESIGN.md "Physical thresholds never scale"). Classroom mode changes how many sols the line takes to arrive, never where the line is. A test compares the plotted value with the gate value under both presets. The 1.2 factor is a drawing choice, not a threshold, and is *invented*.

**Content rules** (`docs/learning/content-rules.md`): CR-F9, the plot shows only values already public in the gate table and the Next goal row; any later landmark line (0.61 triple point, 6.3 Armstrong, 33.7 Everest) must declare `reveals` for any forecast it could answer (F4a, F7) before it is drawn. CR-F10, forecasts never resolve on the plot (it draws net pressure); they keep their own `resolve_source`. CR-T1, CR-T5, CR-T6 apply to the keys above (no banned words, positive wording, grade 6-7 screen). CR-T4 length: goal label at most 24 characters.

**Revisit if** testers read the step in range as a drop or a failure; a "Show whole game" toggle (HS read-more) is the fallback. Also revisit when a second series (temperature, O2) is plotted.

### 9.2 Monitor wording: Instructional Designer review (2026-11-27; final wording for the keys below, fluid)

Source: `docs/team/reports/2026-11-27-instructional-designer-monitor-wording.md`. Flesch-Kincaid grade was screened with a rough script (a screen, not proof; CR-T6): every key is under grade 7. The changes below come from vocabulary, misreading risk and content rules, not from the formula. Rules added: CR-T7, CR-T8 in `docs/learning/content-rules.md`.

| Key | Final text | Change and why |
|---|---|---|
| `monitor.plot.goal` | "%s: %s" ("Phase 2 begins: 5 kPa") | Keep, **only when pressure is the gate's only condition** (Phase 2 begins) |
| `monitor.plot.goal.partial` (new) | "Pressure goal: %s" ("Pressure goal: 30 kPa" for Phase 3 begins; "Pressure goal: 75 kPa" for Breathable) | The goal value is per gate, taken from that gate's pressure condition (Phase 3 begins 30 kPa, Breathable 75 kPa; SME, `docs/team/reports/2026-11-27-sme-on-earth-and-goal-label.md`). For gates with other conditions (Phase 3 begins also needs 0 °C; Breathable): the plain label would say pressure alone opens the gate. When the line is above the goal and the gate is still open, the Next goal row must show the unmet condition (handoff) |
| `monitor.plot.rescaled` | "The graph now goes up to %s. The line looks lower, but the pressure did not drop." | "squashed" reads as damage and does not say that nothing was lost; the second sentence answers the misreading directly (C3) |
| `monitor.plot.caption` | "Air pressure over time" | Keep, if room. Matches the row label "Air pressure" (§9 table) |
| `monitor.goal.eta` / `eta_one` / `eta_soon` | "about %s sols" / "about 1 sol" / "under 1 sol" | Words instead of "~" and "<" (CR-T7b). If the panel is too narrow, keep "~" and add a tooltip "about"; Game Designer decides |
| `monitor.goal.not_rising` | "Not rising" | Keep. The cause lines under it say why |
| `monitor.cause.polar_frost` | "Polar frost: %s per sol" (negative number) | Keep. Option for the Game Designer if the panel fits: "Polar CO2 frost", because "frost" alone reads as water frost on Earth (a Phase 2 water misconception). The read-more fixes it either way |
| `monitor.cause.polar_frost_release` | "Polar frost gives back: +%s per sol" | Keep; the formatting helper must print the "+" |
| `monitor.cause.polar_frost.read_more` | unchanged | Screen: grade 5. Sourced by the SME (`docs/science/frost-sink-review.md` Q4). No forecast resolves on the frost line (**unverified**; Technical Lead to declare `resolve_source` check, CR-F10) |
| `monitor.estimate.levelling_off` | "Leveling off: the frost takes back about as much as your machines add." | US spelling (CR-T7a). Key id unchanged. Show only when frost really is the larger sink (CR-H3) |
| `monitor.estimate.levelling_off.hs` | "Frost and machines balance near %s. More machines move that balance up." | "The two" had no clear referent |
| `monitor.oven.tooltip` | "Bakes soil and releases a little gas. Water comes later." | Keep. "Water comes later" is a promise; delete it if Oven water is cut |
| `monitor.event.placed.regolith_oven` | "Oven placed" | Keep |
| `grant.starting` | "You have %s × %s in your inventory. Place them, then check Power on the Monitor." | "pack" is also the modpack (confusing); "inventory" is the Minecraft word; "×" as in the solar-array key; "Power row" shortened |
| Landing step 6 (`landing.checklist`, `docs/design/messages/phase-1.md` §1) | **Superseded (proposed, `docs/design/landing-spec.md` L3):** "Place your two Ovens. Check Power on the Monitor." (the battery has no switch). Was: "Place your two Ovens. Switch on the battery to power them." | Owner approved "battery and Ovens"; this order shows cause and effect (power first, then the effect). 11 words, within the 12-word limit. Detection: both Ovens placed and battery on. Game Designer owns the file |

**Time-to-goal estimate and forecasts (CR-T8).** An "about N sols" line hands a player the answer to "when will the pressure reach 5 kPa?", which is what B3 asks them to work out from the slope and the goal line. It is shown under `guidance` gentle and standard, hidden under expert, and hidden for the value of any forecast that is open.

**Sky label wording (2026-11-27, SME-recommended, owner accepted; SME to confirm).** `journal.sky.stylized`: "...so the sky slowly turns less tan and more blue. The dust is still there. Nobody has seen..." replaces "loses its dusty tan", so the air is not read as removing the dust. The hedge sentences are unchanged.

**Open items from this review.** Sky label and Dome stable entry: see the report, sections 4a and 4b.

**Game Designer answers (coordinator, 2026-11-27, proposed, owner may change; no code touched).**
1. `monitor.plot.goal.partial` "Pressure goal: %s": approved for every gate with a condition besides pressure (Phase 3 begins, Breathable). Not testable yet: only the two Phase 2 gates exist in `pack/data/mars/gates/`.
2. "Polar CO2 frost" against "Polar frost": keep "Polar frost" until the panel width is measured in a screenshot; switch to "Polar CO2 frost" if the label plus number fit inside the 232 px panel. Needs a real-client check (not run).
3. Next goal row with an unmet condition (new keys, wording invented, grade 6-7 screen not run): when pressure is at or above the gate's pressure condition but another condition is open, the row keeps the gate name and the detail line names the open condition with its number, for example `monitor.gate.phase_3_begins.waiting` "Pressure is high enough. Temperature: %s of 0 °C needed." The bar shows the open condition, not 100 %. The gate stays unlatched (gates latch only when all conditions hold). Do not show a time-to-goal estimate on this line (CR-T8: temperature never changes by itself yet, so any estimate would be a guess).
4. Landing step 6 and the sky-label trigger: applied in `docs/design/messages/phase-1.md` (commit `ef25f0e`).

### Pause design (one line; **not built yet**)

When the colony is paused, every player sees a **"Colony paused" chip** (two vertical bars plus the words, never colour only) at the top centre of the HUD, the sky and dust stay frozen, the Monitor shows "Sol N (paused)" and still opens read-only, and any action that would change the planet (place or break a machine, switch one on, craft) is **blocked with one log line**: "The colony is paused. Your teacher will resume it." (standard play: "The server owner paused the colony."). Movement, looking, the journal and the Monitor stay available so a paused class can still discuss what is on screen. Goals: C1 (nothing to fix while paused is honest), B1 (read the Monitor while time is stopped). The Technical Lead lists the HUD line and the blocked actions as not built (slice 2 report); they are slice 9 (classroom) work unless the owner wants them earlier.

---

## 10. Storm line wording (first dust storm; 2026-11-27, proposed, grade 6-7 screen not run)

**Owner:** Lead Game Designer · **Goals:** C1 (plan for a power cut), B3 (F1 stays a real prediction), C3 (read the Monitor) · **Numbers** (all *invented*, `balance-sheet.md` §2): first storm sol 14 (classroom sol 4); warning lead 1 sol (classroom 0.25 sol); length 2 sols (classroom 0.5 sol). Tokens: `%s` / `{lead}` / `{len}` come from one formatting helper: "1 sol", "a quarter sol", "about 5 min" under 1 sol (same switch to minutes as the solar HUD, §4). The row appears at the first warning (progressive disclosure, §2). Rules checked: CR-T7 (US spelling, no "~" or "<", plot and row labels 24 characters or fewer), CR-T5 (positive wording), CR-T1 (no banned words), CR-F9 and CR-T8 (see below).

| Key | Text | Chars | Stage / note |
|---|---|---|---|
| `monitor.storm.label.warn` | "Storm arrives in" | 16 | Row label, warning. Value on the right: `monitor.storm.value.warn` "about %s" (for example "about 1 sol") |
| `monitor.storm.label.active` | "Storm in progress" | 17 | Row label, active. Value: `monitor.storm.value.active` "about %s left" |
| `monitor.storm.label.over` | "Storm is over" | 13 | Row label, over; stays until the next warning. Value: `monitor.storm.value.over` "Sky is clearing" |
| `monitor.storm.label.clear` | "No storm expected" | 17 | After the first storm only, between storms. Never shown before the first warning |
| `monitor.storm.warn.tip` | "A dust storm is building. Use the time to get ready." | tooltip | Hint level 1 (C1). Says nothing about power, sunlight, or panels |
| `monitor.storm.over.detail` | "Check your panels for dust." | detail line | Shown only after the storm ends (after F1 locked); points to the panel dust cause line (§1, row 61) |
| `hud.storm.warn` | "Storm in %s" | 14 | HUD countdown next to the storm icon (icon shape distinct from the sun-burst hexagon: Lead Artist) |
| `hud.storm.active` | "Storm: %s left" | 15 | HUD countdown while active |
| `log.storm.warn` | "Dust storm forming. It reaches the dome in about {lead}. It should last about {len}." | 17 words | At T-`{lead}`; same line as `beat.04.storm_warning` (`story-beats.md`). Length stated so the player can size a battery plan (C1) |
| `log.storm.onset` | "The dust storm has reached the dome." | 7 words | After F1 locks. Neutral; the sunlight cause line carries the science |
| `log.storm.end` | "The dust storm is over. The sky is clearing." | 9 words | End. The panel dust change shows on the Power row, not in this line |

**What must not reveal the F1 answer (CR-F9, CR-T8).** Until F1 locks at onset, none of these may name power, solar, sunlight, panels, dimming, or "less": every key above that is delivered before onset (`*.warn`, `*.warn.tip`, `hud.storm.warn`, `log.storm.warn`, the hazy sky, the HUD icon) declares `reveals: none`. These keys declare `reveals: forecast.f1.storm_power` and must not be delivered while F1 is open: the cause line "Storm: less sunlight -{n} %" (`ui-specs.md` §1, row 61), `monitor.storm.over.detail`, and the F1 result. The row's time estimate is the storm's arrival, not a value F1 asks about, so CR-T8 does not hide it; it is still hidden under `guidance` expert like other estimates. A hazy sky is fog only: solar output stays unchanged until onset (paper prototype lock check).

**Open points.** (1) Classroom lead 0.25 sol is about 5 minutes of play, so a first storm could arrive before a class reaches a natural pause for F1; it then expires unanswered (never wrong). Playtest to see how often. (2) "Sky is clearing" and "Check your panels for dust" are *invented* wording; Instructional Designer to run the readability screen. (3) Whether the first storm's panel dust can read as unfair at +1 stage (or +2 if cap 0.8 or more) is covered by `journal.dust.storm_timing`.

## 11. Paged Monitor (pointer, 2026-11-28)

The Monitor is proposed to become four pages (Overview, Air and water, Power, Goals) under a fixed header (title, Sol, Pressure, starved/storm alert) with a tab bar and attention dots. Full design, row-to-page table, mockups, height bound, text keys, tests and slices: `docs/design/monitor-pages.md`. Not built. Sections 9 and 9.1 wording and the plot rules stay valid; the plot moves to the Overview page.
