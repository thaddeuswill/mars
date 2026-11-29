# Pod cluster layout (Lead Game Designer), 2026-11-29

**Role:** Lead Game Designer · **Type:** design, docs only (nothing under `mod/` or `pack/` changed). Main file: [docs/design/pod-cluster-layout.md](../design/pod-cluster-layout.md). Reference script: `docs/design/pod-cluster-model.py` (I ran it; it is a throwaway design tool, not shipped).
**Asked by:** owner: "redo the landing pod to give Cairn a cluster of pressure-pod silhouettes, inspired by The Martian, and check that the existing rooms still seal and connect properly."
**What I ran:** the script (voxel model, face flood fill, reachability, walk legs). **Not run:** Gradle, unit tests, boot tests, the game. This is a design walk plus a computed model, not a playtest.

## 0. Handoffs received
- **Technical Lead audit** (`2026-11-29-technical-lead-dome-redesign-dependencies.md`): accepted. I use its sealing model (one Monitor, one volume per pod, doors as separators, only the annex unseeded), its footprint-mask "inside" rule, keep-the-2,000-cap, and no upgrade command. I **questioned** one detail: the Artist and TL assume a door at each end of a tube; I used one door per tube (section 9, decision 8).
- **Lead Artist brief** (`docs/art/pod-cluster-look.md`): accepted. My R9 pod is exactly the Artist's R9 (row widths 5 7 9 9 9 9 9 7 5, 45 interior cells). I added R11 for the Ops hub (size 11, in the owner's 7 to 11 range). I did not use O9 or R7 in v1.

## 1. Done
- `docs/design/pod-cluster-layout.md`: concept and references, shape rules, full template spec (legend, plans at y1, y2, y3, roof plan, four side slices, doorway table, item cells, lights, seeds), old-to-new mapping, connection and seal rules, volume arithmetic, scale, walk times, checks, open decisions.
- `docs/design/pod-cluster-model.py`: the generator and checker behind the numbers.
- This report.

**The pods (eight lines).** Box 33 x 22, six pods, six connectors.
1. Ops pod, R11 (11 x 11), 69 interior cells, ceilings 4/5/6 (tallest), centre; holds Ops.
2. Quarters pod, R9 (9 x 9), 45 cells, ceilings 4/5; bunks, tanks, spawn, dish and vent on top.
3. Airlock pod, R9, 45 cells, ceilings 4/5; Suit Room (north) and the 3 x 3 chamber (south, outer door on the south edge).
4. Greenhouse pod, R9, 45 cells, ribbed glass roof at y4 (lowest); crack in the west wall (0,17); Sample Bench.
5. Utility pod, R9, 45 cells, ceilings 4/4/5; makers, reclaimer, 3 batteries, 2 Oven bays.
6. Store pod, R9, 45 cells, flat y4 roof; crates and the Phase 2 hatch stub at the east edge (32,5).
7. Connectors: 1 wide, 3 high, glass sides, 2 or 3 long; one door per connector at the outlying pod, an open archway at the hub end; 8 doors in all (old 7).
8. Door-only path from the chamber to every room: 1 to 3 doors.

**Sealed-volume arithmetic (calc, ran).** Quarters 160 (45 x 3 + 25) + Ops 277 (69 x 3 + 45 + 25) + Utility 144 (45 x 3 + 9) + Greenhouse 135 + Store 135 + Airlock pod 120 (35 + 35 + 34 + 16) + connectors 42 (14 cells x 3) + doorway cells in pod walls 24 (12 cells x 2) = **1,037** with all doors open and the outer door shut. Limit 2,000 (2,001 reads TOO_BIG). Margin 963. Pieces with doors closed: 160 + 301 (Ops hub) + 144 + 107 + 33 + 135 + 143 = 1,023, plus 14 door cells = 1,037. With the crack open only the Greenhouse leaks.

**Walk (ran, 4.3 blocks/s is NOT VERIFIED):** Landing 97.1 to 119.7 blocks (+22.6, about +5 s); first sample run 53.0 to 67.3 (+14.3, about +3 s); Field locker to Sample Bench 19.9 to 12.4 (shorter).

## 2. Decisions needed (owner)
1. **Pod count: 6 / 5 / 4.** Recommend 6. *Ill-structured.*
2. **Silhouette: all round octagons / O9 for Utility / true circle.** Recommend all round for v1, O9 for Utility as a later cheap change. *Ill-structured.*
3. **Roof height: as drawn (Ops y6) or the Artist's squat dome everywhere (cap y7).** Recommend as drawn. *Ill-structured.*
4. **Roof colour: one cream hull, tan rim, orange hatch rings; shape and height tell pods apart.** Recommend yes. *Well-structured (accessibility), with the Artist.*
5. **Old worlds: keep the old dome (no upgrade command).** Recommend keep (agrees with the TL). *Well-structured on cost; scope call for the owner.*
6. **Footprint: 33 x 22 (484 columns, about 1.9 times old) against "compact before wide".** Recommend accept for v1; a tighter variant is described, not drawn. *Ill-structured.*
7. **Seed in the Airlock pod: none now, later when refill points become real tanks.** *Ill-structured.*
8. **One door per tube (mine) or one at each end (Artist, TL).** Recommend one. *Ill-structured.*
9. **Shelter shielding story (regolith berm)?** Recommend not now. *Ill-structured.*

## 3. Handoffs

> **To:** Technical Lead · **Problem type:** well-structured
> **Problem:** Implement the template, constants and room cell sets from `pod-cluster-layout.md`.
> **Context:** Sections 3.8 (constants), 3.7 (doors with facing), 3.9 (lights), 4.2 (old to new cells). The plans are generated; `docs/design/pod-cluster-model.py` rebuilds them and prints the volumes. Needed from you: `SIZE_Y` 7, per-column roof height and fixture height, `Room` as cell sets, footprint-mask "inside", `roomAt` for the Suit Room (pod minus chamber), layout version for old worlds, the pure tests in section 8.1.
> **Needed from them:** confirm 1,037 against your own count (your audit estimated 1,000 to 1,200); say if one seed per pod volume (Quarters, Ops, Utility) matches what `DomeSeals` registers today (I assumed your audit, I did not read the registration code); decide whether the Monitor names the leaking pod.
> **Done when:** the template builds, the seal and reachability tests pass, Landing GameTests pass on the new cells.

> **To:** Lead Artist · **Problem type:** ill-structured
> **Problem:** My roofs are lower than your brief (only Ops reaches y6) and tubes carry one door, not two.
> **Context:** Profile table in section 3.6 and decisions 3 and 8 in section 9.
> **Your view:** I chose variety of height over a uniform squat dome so the cluster reads as pods at 40 blocks; the numbers are one line per pod.
> **Needed from them:** a silhouette check of the section 3.6 slices (flat-colour render), and a view on decisions 2, 3, 4, 8.
> **Done when:** the Artist confirms or changes the profile numbers.

> **To:** Lead Instructional Designer · **Problem type:** well-structured
> **Problem:** Text that names places. `log.solar.shelter` says "Shelter is in the core module". Landing hints 4, 6, 7 still read true; room names are unchanged.
> **Context:** `docs/design/messages/phase-1.md` line 94; section 4.3 of the layout. Also the wording card in section 1.2 ("made up for the game, inspired by stories and real NASA habitat concepts").
> **Needed from them:** approve or edit the card and the changed line ("Shelter is in the Quarters pod"); check that no alignment goal is touched (I think none).
> **Done when:** both lines are in the message tables.

> **To:** Subject Matter Expert · **Problem type:** well-structured
> **Problem:** Verify the pod references.
> **Context:** I verified only abstracts through NTRS (TransHab 20100042636, DRA 5.0 20090012109, MDRS 20030003718). Not verified: DRA 5.0 surface-habitat shape, MDRS and HI-SEAS building size, the film.
> **Needed from them:** add rows to `docs/science/machine-references.md` (or the habitat equivalent) with sources; confirm the 9 m pod against a real figure.
> **Done when:** each reference is marked verified or removed.

> **To:** Producer · **Problem type:** well-structured
> **Problem:** Add the audit rows in section 1.3 to the DESIGN.md Fantasy and Authenticity table (I did not edit DESIGN.md) and log the decision once the owner picks.

## 4. Risks
- **Scope:** the build is large (TL audit: roughly 5 to 7 agent sessions, unverified). The Landing, sample-return, tests and screenshots all use the old cells.
- **Footprint:** 1.9 times the old area; the east solar apron and Site A anchor move (the airlock is about 5 blocks further from the spawn).
- **Sealing model:** I relied on the TL audit for seeds; if `DomeSeals` registers only the Monitor, the Quarters and Utility pods are not checked (as in the old code, which also checked only Ops), and the rule in dome-layout 5.4 is stronger than the code. This predates the redesign; worth a check.
- **Wayfinding:** six similar pods may lose a 12-year-old; room briefs and Landing chips must carry it. Not playtested.
- **Walk time:** +5 s on the Landing and +3 s on the sample run, computed on a plan, not measured.
- **Lights:** 50 by a greedy cover, no exhaustive search (old plan did one).
- **References:** TransHab and DRA 5.0 are verified only at abstract level; The Martian details are from memory and not used as facts.

## 5. Shared model updates
- **New term:** *pod* = one round pressure room of the Cairn cluster (R9 or R11); *connector* = the glass-sided tube between pods; *hub* = the Ops pod plus the three connectors it owns.
- **Proposed decision (pending the owner):** the starting dome becomes a six-pod cluster (spec: `docs/design/pod-cluster-layout.md`, owner of the spec: Lead Game Designer). Old worlds keep the old dome.
- **Lesson:** the face-flood seal rule (`SealCheck`) makes a staircase of single full cubes airtight as long as every interior cell has only wall or interior neighbours; check by running the fill, not by eye.
- **Lesson:** a placed-things table in `DomeTemplate` letter form (one char per kind) collided in my model (`L` locker against hull light, `d` dust-off against dish); any new plan legend needs a unique letter per kind.
