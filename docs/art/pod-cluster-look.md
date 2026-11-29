# Pod cluster look: silhouette and material brief for Cairn

**Owner:** Lead Artist · **Status:** **proposed** (docs only, nothing built, nothing seen in game) · **Written:** 2026-11-29 · **Asked by:** owner ("redo the landing pod to give Cairn a cluster of pressure-pod silhouettes, inspired by The Martian, and check that the existing rooms still seal and connect properly") · **For:** Lead Game Designer (block grid, `docs/design/pod-cluster-layout.md`), Technical Lead (blocks, seal audit) · **Builds on:** [style-guide.md](style-guide.md), [asset-list.md](asset-list.md) (M-01 to M-03, M-12), [../design/dome-layout.md](../design/dome-layout.md), [atmosphere-plan.md](atmosphere-plan.md), [made-up-band-spec.md](made-up-band-spec.md), [inspiration-survey-look-and-sound.md](inspiration-survey-look-and-sound.md).

**Tags:** *sourced* (a document or file I read), *calc* (computed here), *from memory, not verified*, *stylised* (we change it on purpose), *invented*, *unverified*. "Inspired by fiction": the cluster takes a mood and a silhouette idea from the habitat in the film *The Martian*; it is not a copy of any film set, model or game.

## 0. The look in one paragraph

A cluster of **four to six squat, cream-and-tan pressure pods** joined by short airlock tubes and one glass-sided corridor, each pod a 9-block (9 m) round or octagonal drum with a low stepped dome, a darker tan rim band, one orange-ringed hatch and a few roof fixtures. The pods are the **lightest thing on the map** (cream `#DAD6C9` against dark terrain), so the cluster is a pale clump on a brown plain from 200 blocks. The old single 23 x 16 box becomes a village of drums: you can count the pods, and each pod's role reads from its roof (dish = Ops, vents = machines, glass = greenhouse). Goals served: B1 (every change is visible: dust on the roofs, lit windows at night show the power state), C1 and C2 (life-critical rooms are separate pods, so a breach is one pod, not the whole home). Pillars: compact before wide; every change is visible.

## 1. References (real first, fiction second)

| Reference | Source type | What we take | What we leave |
|---|---|---|---|
| **NASA TransHab** (inflatable habitat concept, 1990s) | real, named from memory; **not verified** here, no image fetched | A rounded, drum-like shell with a ribbed or banded look; the idea that a habitat is a short cylinder, not a box | Its inflatable fabric surface; we use rigid plates |
| **NASA Mars Design Reference Architecture (DRA 5.0) surface habitat** | real, named from memory; **not verified** | A squat cylinder with a flat or lightly domed end, an airlock on the side, roof-mounted radiators and antennas, a pressurised rover or tunnel docking | Its stack layout (landers in a line) |
| **MDRS (Mars Desert Research Station) and HI-SEAS** analog habitats | real; MDRS was already used for the hull plate (asset-list M-01a, "MDRS #12"; sourced there) | The Hab is a two-level cylinder with a small side airlock and an observatory dome; HI-SEAS is a white dome on a plain. Both are pale against dark ground | Their Earth windows and stairs |
| **The Martian (film) habitat** | fiction, **from memory, not verified** | The mood: a handful of pale, low, dome-topped modules on an orange plain, a flexible canvas-looking patch where the hull breaks, connected tubes between modules, a lit window or two at night. Seen through dust. | Any film shot, logo, set layout or colour grade. We use our own plan, our own palette and our own proportions |

Where we are deliberately stylised: pod size (9 m wide; real analog habitats are about 8 m, DRA is larger, **unverified**), a three-metre interior ceiling (dome-layout section 1), the orange hatch ring (real hatches are grey; orange is our "touch this" accent, style guide section 2.1).

## 2. Scale and block rules

| Rule | Value |
|---|---|
| Scale | 1 block = 1 m = 16 px; 1 px = 6.25 cm (AGENTS.md section 2) |
| Wall height | Floor y0, air y1 to y3, ceiling y4 (same as dome-layout, so existing doors, benches and machine heights still fit) |
| Pod outer width | 9 blocks (large), 7 blocks (small: airlock hub or suit pod) |
| Wall thickness | 1 block, hull plate |
| Roof height above ceiling | 2 to 3 blocks (a squat dome, total pod height 6 to 7 blocks), so the cluster is wide and low: it reads as drums, not towers |
| Whole cluster width | About 35 x 28 blocks with 3-block tubes (calc from the pod set in section 4; the Game Designer's grid decides) |

## 3. Pod footprints at block scale

All footprints are drawn in the plan rows of full blocks (`#`). The interiors were computed (calc): the **inner** count is the number of floor cells that have a wall on every open side (four-neighbour rule).

| Id | Name | Outer rows (width per row, centred) | Outer cells | Interior cells | Interior rows | Flat sides |
|---|---|---|---|---|---|---|
| **R9** | Round, large | 5 7 9 9 9 9 9 7 5 | 69 | **45** | 5 7 7 7 7 7 5 | 5 blocks, steps of 1 and 2 |
| **O9** | Octagon, large | 3 5 7 9 9 9 7 5 3 | 57 | **37** | 3 5 7 7 7 5 3 | 3 blocks, true 45 degree diagonals |
| **R7** | Round, small | 3 5 7 7 7 5 3 | 37 | **21** | 3 5 5 5 3 | 3 blocks |

For comparison, the current shelter has 42 interior cells and the annex 36, so R9 (45) replaces a bunk room and O9 (37) replaces the annex without losing floor. The Game Designer picks which pod holds which room.

```
R9 (plan)                O9 (plan)               R7 (plan)
  . . # # # # # . .        . . . # # # . . .         . # # # .
  . # # # # # # # .        . . # # # # # . .         # # # # #
  # # # # # # # # #        . # # # # # # # .         # # # # #
  # # # # # # # # #        # # # # # # # # #         # # # # #
  # # # # # # # # #        # # # # # # # # #         . # # # .
  # # # # # # # # #        # # # # # # # # #
  # # # # # # # # #        . # # # # # # # .
  . # # # # # # # .        . . # # # # # . .
  . . # # # # # . .        . . . # # # . . .
```

Read the two large shapes apart at 40 m: **R9 has long flat faces and blunt corners**, **O9 has a clear 45 degree facet at each corner** (its corners step one block per row). Use R9 for living pods (soft), O9 for machine pods (technical).

**Diagonal walls and sealing.** The seal check floods through six face neighbours and nothing diagonal (`mod/src/main/java/mars/dome/SealCheck.java` header, sourced). So a staircase wall, one block stepping per row, is airtight as long as the blocks in each row touch the next row face to face. It is: each row shares at least one block column with the next. Good, no extra blocks are needed at diagonals.

## 4. Roof profiles (how to fake a curve)

At 1 m per block a true dome needs fine steps. Two tools: **full-block steps** (existing blocks, blocky, readable from far) and **stair and slab blocks** (new, smooth, readable up close).

### 4.1 What exists (sourced: `pack/assets/mars/models/block`, `blockstates`, `data/mars/tags/block/airtight.json`)

| Block | Variants today | Notes |
|---|---|---|
| `hull_plate` | full cube only | cream `#DAD6C9`, vertical strip, tag `mars:airtight` |
| `hull_plate_base` | full cube | cream trim band at the bottom course |
| `hull_plate_rim` | full cube | tan `#CDBF98` band, top face `hull_plate_rim_top`; made for the roof edge |
| `hull_plate_cracked` | full cube | breach (Landing), stays |
| `hull_glass`, `hull_glass_ribbed` | full cube, translucent | ribbed is registered (airtight tag lists it), texture exists |
| `hull_door` | 2 blocks high, four half models + open states | 1 wide, 2 high |
| `hull_light` | full cube, lit down face | level 13 |
| `roof_vent` (12 x 12 x 5 px plus 14 x 14 x 1 px foot), `roof_dish` (stepped stem and dish, 16 px tall, 1 block) | decoration, `mars:not_airtight` | never seals anything |
| **No slab, stair or wall variant of any hull block** | none | confirmed: no such model or blockstate file exists |

### 4.2 The seal catch (important for the Technical Lead)

`Airtight.java` says a block is airtight only if it is in `mars:airtight` or its collision shape fills the whole cube; **slabs and stairs leak** by default. So a new hull stair or slab must be added to `mars:airtight`, or the roof will be reported as a breach and the Dome line will never read "sealed". A tagged stair is a game rule (a partial block counts as sealed), not physics: fine and consistent with the plate, but the Technical Lead owns the call (handoff in the report). Alternative that needs no rule change: put stairs and slabs only **on top of a full-block ceiling layer** (a skin). Then the seal never depends on them. This brief uses the skin rule so that the first version cannot leak.

### 4.3 Profile options (side views, 9 blocks wide, y up, each `#` one block)

Ceiling layer (y4) is always full hull plate, full width, so the seal never touches the roof shape above it. Everything above y4 is a **skin** and can be changed without re-checking seals.

**Profile D1, stepped dome, EXISTING blocks only** (the first version):

```
y7        . . . # # # . . .        cap  3 wide   hull_plate_rim (tan top)
y6        . . # # # # # . .        5 wide        hull_plate
y5        . # # # # # # # .        7 wide        hull_plate
y4        # # # # # # # # #        ceiling 9     hull_plate_rim on the outer ring
y3        # . . . . . . . #   \
y2        # . . . . . . . #    > air 3 high, wall hull_plate, door at y1-y2
y1        # . . . . . . . #   /
y0        # # # # # # # # #        floor / base  hull_plate_base on outer ring
```

Pod height 8 blocks to the cap (y0 to y7). It reads as a stepped pyramid with a flat top; from far it looks like a drum with a cap (silhouette: trapezoid). Cost: nothing new.

**Profile D2, smooth dome, needs stairs and slabs** (the target):

```
y7        . . . . ^ . . . .        dome cap block (see N-03), 1 block
y6        . . . s # s . . .        s = hull slab (bottom half), # full
y5        . . s # # # s . .        stair row: up-facing stairs (">", "<") on the outer cells
y4        . s # # # # # s .        slab + full ring over the ceiling layer
y4 (ceil) # # # # # # # # #        full hull plate layer, seal boundary
```

Spelled out: outer ring at y4 = `hull_plate_rim` (full), at y5 a ring one block in using **stairs facing outward-down** (bottom stair, higher edge toward the centre), at y6 slabs, y7 the cap. The profile steps 1 m inward per 1 m up near the base and flattens toward the top: a half-sphere cheated in three moves. Pod height 7 blocks.

**Profile F, flat shelf with a lip** (for the greenhouse pod, O9 with a glass roof):

```
y5        . # . . . . . # .        low lip ring, hull_plate_rim
y4        # g g g g g g g #        g = hull_glass_ribbed roof, rim ring at the edge
```

### 4.4 Which hull blocks need slab, stair or wall variants

| Variant | Needed for | First version? | Priority |
|---|---|---|---|
| Hull plate **stair** (`hull_plate_stair`) | D2 dome ring, diagonal fillets on R9 corners | No (D1 uses full blocks) | **P2** |
| Hull plate **slab** (`hull_plate_slab`) | D2 upper steps, tube roof half step | No | **P2** |
| Rim stair and rim slab (tan) | Roof edge and the rim band on D2 | No | P3 (use plate stair + a tan full ring at y4 instead) |
| Hull **wall** (thin post, 8 px) | Not needed (no fences or rails on a pressure pod) | No | **Skip** |
| Hull glass **stair or slab** | Glass-sided corridor sloping roof | No | P3, skip |

Stairs and slabs reuse `hull_plate.png` and `hull_plate_rim.png`; no new texture needed (the vanilla `stairs` and `slab` model parents take the existing textures). Effort: see section 11.

## 5. Connectors

| Id | Look | Blocks (existing) | New blocks |
|---|---|---|---|
| **T1 Airlock tube** | Short (3 to 5 blocks) tan-banded tube, 3 wide outside, 1 wide and 2 high inside (the existing door's size), hull plate walls, roof flat, one `hull_plate_rim` ring at each end, a `hull_door` at each end (interlock exists: the outer and inner doors never open together, dome-layout section 4) | `hull_plate`, `hull_plate_rim`, `hull_door` | none |
| **T2 Glass corridor** | Same 3 x 3 outside, **side walls `hull_glass_ribbed`**, roof `hull_plate`, floor plate. The glass sides let you see the plain and the next pod, and give the cluster lit slits at night | `hull_glass_ribbed`, `hull_plate`, `hull_light` | none |
| **T3 Canvas connector** (the "breach patch" tube from fiction, film detail **from memory, not verified**) | A 3-block bridge whose walls look like tan fabric, not plate | **No existing block can do it.** The closest is `hull_plate_cracked`, which is a damage block | Needs one texture `hull_canvas` (N-06) |
| **Hatch ring** | The wall around each pod door: 3 x 3 frame, orange ring (see 7) | `hull_plate` | `hull_plate_hatch` block (N-04) |

Joining rule: a tube meets a pod wall at a flat face of R9 or O9 (the 5-block flat of R9, or the 3-block flat of O9). A tube never meets a diagonal; this keeps door and wall alignment clean and keeps seals checkable (a door in a diagonal staircase wall needs a 2-block-high hole in a stepped wall, which leaves an unfinished corner).

## 6. Pod sets and silhouettes (ASCII side views, one screen each)

Roles below are an art proposal (the Game Designer's layout decides). Each pod has one roof signature so you know the room from outside.

**Pod 1, Ops (R9, signature: dish + one vent).** Profile D1 in the first version.

```
      ,-.             <- roof_dish on the cap (y8)
      ###            y7 cap, tan
     #####           y6
    #######          y5
   ###########       y4  rim band (tan)
   #|       |#       y3
   #|  Ops  |#       y2   window row (hull_glass) y2 on the north face
   #|  [D]  |#       y1   hatch, orange ring
   #########        y0   base course
 ground ~~~~~~~~~~~~~~~~
```

**Pod 2, Quarters (R9, signature: no fixtures except two lights; quietest roof).**

```
      ###
     #####
    #######
   ###########   rim
   #|       |#
   #|  Bunk |#
   #|  [D]  |#
   #########
```

**Pod 3, Machines (O9, signature: three vents in a row + a radiator fin line).**

```
     vvv            <- three roof_vent on the y5 ring, one per side except the door side
    #######
   ###########
   #|       |#
   #| Power |#
   #|       |#
   #########
```

**Pod 4, Greenhouse (O9, profile F, glass roof).**

```
   #g g g g g g g#   glass roof, rim lip
   #|             |#
   #| beds        |#
   #########
```
Light shows from above at night (grow lights): it is the only pod whose **roof** glows.

**Pod 5, Airlock hub (R7, signature: the orange ring is big, two hatches side by side).**

```
     ###
    #####        y5-y6 flat, no cap
   #######       rim
   #|  |#
   #|[D]|#       outer door on the outside face, orange ring 3 x 3
   #######
```

**Silhouette test.** At 40 m the player must tell R9 from O9 and the greenhouse from the machines by outline alone: R9 trapezoid with a cap, O9 trapezoid with facets and vents sticking up, greenhouse a low flat lid with a lip. Test with a flat-colour render (black pods on tan, like the Factorio silhouette test in the inspiration survey). Not run yet.

## 7. Palette and materials

All colours are existing project values (sourced from the textures I measured and from `style-guide.md` section 2); new colours are marked *new*.

| Part | Colour | Use |
|---|---|---|
| Hull plate | `#DAD6C9` (cream), shade `#C4C0B2`, edge `#7C786C` | Walls and roof |
| Rim band | `#CDBF98` (tan), highlight `#DDD2B0` | Rim at y4 (the ceiling course), tube ends, base band |
| **Hatch ring** | safety orange `#E69F00`, 1 px dark edge `#3B4148` | Ring around every hatch; the dome flag. **Not vermillion `#D55E00`**: that is reserved for failure and danger (style guide section 2.1) |
| Pressure-seam band | tan `#CDBF98` row of 2 px every 4 blocks of height (only on walls over 3 blocks high) | A hint of TransHab banding. The first version has only the rim and the base |
| Glass | `#C8DCE4` at 35 % alpha (existing) | Windows, corridor, greenhouse roof |
| Roof fixtures | alloy `#7E8790`, vent top `#59616A`, dish cream | Existing textures |
| Cairn flag | safety orange `#E69F00` field, cream `#DAD6C9` bar, on a `#7E8790` pole | A small flag block or banner on the Ops cap. Orange only; no red and no green |
| Forbidden | **no green** (flora and "running" status only) and **no purple** (made-up band `#CC79A7` marks invented machines only; the pods are real-hardware-style, so they never carry it) | |

**Measured contrast (calc, relative luminance, WCAG ratio).** These are why the cream hull and the orange hatch were chosen.

| Pair | Ratio | Meaning |
|---|---|---|
| Hull `#DAD6C9` on regolith `#9A5B3C` | 3.67 : 1 | A good silhouette by day |
| Hull on basalt sand `#4F4038` | 6.80 : 1 | Very strong on dark dunes |
| **Alloy grey `#7E8790` on regolith** | **1.46 : 1** | **Poor.** The old grey look would disappear at distance. This is the argument for a **cream** hull |
| Hull on stage-2 roof dust `#B97C52` | 2.38 : 1 | Dust costs about a third of the contrast |
| Hull on heavy dust `#D09A6E` | 1.69 : 1 | **Dust stage 4 almost hides the roof**; so weathering is capped (below) |
| Orange `#E69F00` on hull | 1.55 : 1 | Low by luminance: the ring needs the dark 1 px edge, and is **not** the only signal (it also has a ring shape) |
| Orange on regolith | 2.37 : 1 | OK as an accent |

## 8. Dust weathering (roof only)

Gradual weathering (AGENTS.md section 2) applies to **roofs** only; walls stay clean (the storm lines on the Monitor already carry the dust story, and a pale wall is the silhouette contrast). Weathering follows the solar-panel idea: it is a world-state signal, not decoration (B1).

| Stage | Roof look | Trigger idea (the Technical Lead decides) |
|---|---|---|
| 0 | `hull_plate` as is | Fresh, after cleaning |
| 1 | Speckle of `#B97C52` along the roof edge (rim first), about 15 % | After a day |
| 2 | Rim band at y4 and the cap darkened with dust, about 35 % | After a storm |
| 3 | Whole roof covered in a veil, plates and seams visible, about 60 %. **Cap** | After a long storm |
| **Cap** | **Never stage 4** on pods: stage 4 `#D09A6E` on cream is 1.69 : 1, so the cluster would vanish at 200 blocks | Rule |

First version: **no roof dust**. The Technical Lead can reuse the panel dust-stage code later; the textures are `hull_plate_dust1..3` (N-07, priority P3). Never dust the hatch ring, the lights or the glass (function stays visible, per the Factorio rule in the inspiration survey).

## 9. Roof fixtures: counts and placement

| Fixture | Per pod | Rule |
|---|---|---|
| `roof_dish` | 1 on Ops only; 0 elsewhere. The landing pod keeps the old one. | On the cap (y8 on D1). One dish makes Ops findable |
| `roof_vent` | Machines 3; Greenhouse 2 (on the lip); Ops 1; Quarters 0; Airlock hub 0 | Never on the cap; on the y5 ring, at least 2 blocks apart; not above a hatch |
| Hull light (ceiling) | 1 per 9 interior cells, rounded up: R9 5, O9 4, R7 3; tubes 1 per 3 blocks | The interior lamp (level 13) is the existing block |
| Roof beacon lamp (outside) | 1 on Ops only | New small emitter (N-08, P3, optional) |
| Cairn flag | 1 on Ops | See N-09 |

Avoid noise: three kinds of fixture max per pod.

## 10. Night look

| Element | Rule |
|---|---|
| Interior lamps | The existing `hull_light` (level 13). A lit pod shows through glass only; plate walls are opaque, so only window rows glow |
| Window rows | One row of `hull_glass` (y2) per pod on the face toward the cluster centre. These small warm squares (the lamp tint `#F5E3C3`) are the "life here" signal. Lit-window count tracks how many pods are powered (B1) |
| Corridor | Glass sides give a long warm slit between pods: draws the cluster layout in the dark |
| Hatch ring | Orange stays visible at night only if lit: a hatch lamp, 1 `hull_light` above each outer hatch (level 13). Orange unlit is dark grey in low light |
| Blackout | A pod without power goes dark and its window row goes dark; the dark windows are the cue (also on the Monitor) |
| Greenhouse roof | Glows from above (grow lights); visible from the sky and at range |

Luminance of the lit window `#FFD58A` on dark dune `#2E2724`: 10.57 : 1 (calc), so one lit window reads far away on a night plain. Distance fog tuning is the Technical Lead's (keyframes).

## 11. Reading the cluster at distance

Terrain behind: dark regolith `#9A5B3C` with basalt dunes `#4F4038`. Sky and haze are warm tan.

| Distance | What reads | Why | Needed |
|---|---|---|---|
| **40 blocks** | Each pod as a drum with a cap; roof fixtures; orange hatch ring as a clear ring; dish on Ops; seam and band lines | A 9 m pod at 40 m spans about 13 degrees of view (calc, arctan 9/40); how many screen pixels that is depends on field of view and window size (not measured) | Tan rim band, orange hatch ring |
| **100 blocks** | A pale clump with a few distinct bumps; hatch rings merge into 1-2 orange dots; Ops dish may drop out | Fog begins; light hull holds 3.7 : 1 | Cream hull, ring on the largest hatch only |
| **200 blocks** | One pale smear with a lit-window glow at night; day: the clump still stands out against dark terrain, **not** against bright dust on the horizon | Haze pulls the far ground toward the sky; the cluster's width (35 blocks) matters more than detail | Cluster is wide, hull is pale; roof dust capped at stage 3 |

Add to the silhouette: **a light hull colour** (cream, not the old grey) and **an orange hatch ring** per pod, as asked.

Test in the screenshot harness: one shot per distance at day and at night (`tools/screenshots`). Not run.

## 12. Exterior details that say "pressure pod"

| Detail | Existing block? | How | Priority |
|---|---|---|---|
| Rim band (tan) at the ceiling course | Yes, `hull_plate_rim` | Outer ring at y4 | In the first version |
| Base course | Yes, `hull_plate_base` | y1 or y0 | In the first version |
| Hatch ring | **No** | `hull_plate_hatch` (N-04), a 3 x 3 frame texture (orange ring, dark edge) | P1 |
| Welded seams | Partly: `hull_plate` has vertical strips and seams on one axis | Already there | Done |
| Pressure-seam band every 4 m of height | No | Not needed at 3 to 4 m wall heights; drop | Skip |
| Round porthole | Yes, `hull_glass` has a ringed round porthole | Windows | Done |
| Canvas look (one connector) | **No** | N-06 `hull_canvas` | P3 |

## 13. New blocks and textures (each with a tiny spec)

| Id | Block or texture | Spec | Priority | Needed for |
|---|---|---|---|---|
| **N-01** | `hull_plate_stair` | Vanilla stair model, textures `hull_plate` (all faces), top uses `hull_plate_rim_top` if rim variant; tagged `mars:airtight` **or** used only above the ceiling skin | **P2** | D2 dome ring |
| **N-02** | `hull_plate_slab` | Vanilla slab, `hull_plate`; same airtight rule | **P2** | D2 upper steps, tube roof |
| **N-03** | `hull_dome_cap` | One block: 12 x 4 x 12 px cap with a small 4 x 2 px raised hub, top `hull_plate_rim_top` | P2 | D2 summit, replaces the y7 step |
| **N-04** | `hull_plate_hatch` | Full cube, 16 x 16: orange `#E69F00` ring (2 px thick, 12 px outer diameter) on cream, 1 px `#3B4148` outer edge; for the 8 cells around a door | **P1** | The orange ring, distance read |
| **N-05** | `hull_ring` (tan ring course, full cube with a darker tan rim and a 2 px groove) | Replaces `hull_plate_rim` where a stronger band is wanted; may be unnecessary | P3 | Optional |
| **N-06** | `hull_canvas` | 16 x 16 fabric weave, tan `#BFA982` with ties; used as full cube | P3 | T3 connector. Invented look; the film detail is from memory, not verified |
| **N-07** | `hull_plate_dust1..3` | 3 variants of `hull_plate` with roof dust overlay at 15 %, 35 %, 60 % | P3 | Roof weathering |
| **N-08** | `roof_beacon` | 1 x 1 x 3 px mast on a foot, tip lit; emitter level 10 | P3 | Optional, Ops |
| **N-09** | `cairn_flag` | Pole and a 8 x 5 px flag, orange field, cream bar, no red | P2 | Ops cap; "Cairn" identity |
| **N-10** | `hull_door` variant | No new door. Door stays; surrounds are N-04 | none | |

No new textures for N-01 and N-02. Textures new: N-03, N-04, N-05, N-06, N-07, N-09. All 16 x 16 except the flag model.

## 14. What a first version can do with existing blocks only

| Element | How | Quality |
|---|---|---|
| R9, O9, R7 footprints | Full blocks (walls `hull_plate`, base `hull_plate_base`) | Final |
| Dome | Profile D1 (stepped, three layers above the ceiling) | Blocky, readable from far |
| Rim band | `hull_plate_rim` at y4 outer ring | Final |
| Windows | `hull_glass` | Final |
| Tubes T1 and T2 | `hull_plate`, `hull_glass_ribbed`, `hull_door`, `hull_light` | Final |
| Roof fixtures | `roof_vent`, `roof_dish` | Final |
| Hatch ring | **Not available**. Substitute: ring of 8 `hull_plate_rim` (tan) around the door | Weak: tan on cream is roughly 1.2 : 1 (estimate, not computed exactly). The orange is the main missing piece |
| Canvas connector | Not available; use T1 | Skip |
| Roof dust | Not available | Skip |
| Flag | Vanilla orange banner as a stand-in only (labelled placeholder) | Placeholder |

## 15. Effort estimate (all **unverified**, my guess, not measured)

| Work | Estimate |
|---|---|
| N-04 hatch ring texture + block + blockstate + loot + lang | 2 to 3 h Artist plus 1 h Technical Lead |
| N-01, N-02 stair and slab (vanilla parents, tag, loot, lang) | 1 to 2 h Technical Lead, 0 art |
| N-03 dome cap model and texture | 1 to 2 h Artist |
| N-09 flag model | 1 to 2 h Artist |
| Placement templates (D1 or D2 profiles for three footprints) | Game Designer and Technical Lead; about 1 day (unverified) |
| Renders of the cluster at 40, 100 and 200 blocks (Blender art-preview) | 3 to 4 h Artist |
| Seal and connection re-test of every room | Technical Lead, about 0.5 day |
| N-06, N-07, N-08 (optional) | 1 day total |

## 16. Seal and connection check (art-side findings; code audit belongs to the Technical Lead)

- Sealing is done by `SealCheck` flooding six face neighbours (sourced) and `Airtight.test`: only full cubes, tagged blocks, machine casings and **closed** hull doors count. A new rounded pod is sealed if its wall ring and ceiling layer are closed full blocks, with the doors closed.
- **Stairs and slabs leak** unless tagged. The brief puts them only above a full ceiling layer so that the first version cannot leak.
- **Diagonal walls** are fine with six-neighbour flood (see section 3).
- **A door in a tube** is 1 wide and 2 high: the tube interior must be at least 1 x 2; it is. The interlock (outer and inner never open together) must hold on each tube; each tube has doors at both ends.
- **The existing rooms** (shelter, Ops, machine bay, annex, storage, suit room, airlock chamber of dome-layout section 3) are **rectangles** and their template has coordinates in `StarterDomeData`; I did not run or change them. If the template is replaced, the Game Designer must re-map the room names (briefs above the hotbar), bunks, tanks, benches and the Landing walk (8 steps) to the new pods. **I did not test any seal.** Run the boot checks and the seal check on the new template.
- **Roof fixtures** are `mars:not_airtight`: they sit on top of a full ceiling layer, so they never change a seal.

## 17. Assumptions and open questions

1. The cluster **replaces** the old box; the dome layout and the room set are rebuilt in pods. If the owner wants the old box kept as one pod, only the outer walls change.
2. Interiors of 21 to 45 cells fit the present machines (1 block each). Not checked with the real bay count.
3. Orange (not red) for the flag and hatch because red-orange `#D55E00` is the danger colour (style guide section 2.1). If the owner wants red, the hatch ring will read as "danger" everywhere.
4. Film details are from memory, not verified. We do not need them to be accurate.
5. The 40, 100 and 200 block readings are computed from colour and angle, **not** seen in game.
6. Pod diameters (9 and 7) are an art guess and depend on the Game Designer's room list.
