# Cairn pod cluster layout (replaces the single 23 x 16 hull)

**Owner:** Lead Game Designer · **Status:** **proposed**, for owner decision (section 9) · **Written:** 2026-11-29, docs only · **For:** Technical Lead (template spec), Lead Artist (look, see [pod-cluster-look.md](../art/pod-cluster-look.md)), SME (references), Lead Instructional Designer (text that names places) · **Replaces if accepted:** the plan in [dome-layout.md](dome-layout.md) section 2 · **Related:** [landing-spec.md](landing-spec.md), [sample-return-build-spec.md](sample-return-build-spec.md), [TL audit](../team/reports/2026-11-29-technical-lead-dome-redesign-dependencies.md)

**Tags:** *invented* (design number), *calc* (computed by the script `docs/design/pod-cluster-model.py`, which I **ran**), *verified* (read in a source this session), *NOT VERIFIED*, *design choice*. Nothing here is built or playtested. I did not run the game, Gradle or the mod tests. Goals served: C1, C2, B1, A1 (the same as dome-layout.md: this is a re-shape, not a new mechanic). Pillars: every change is visible, compact before wide (see the risk in section 9).

## 0. The cluster in eight lines

Coordinates: x east 0..32, z south 0..21, y up. Overall box **33 x 22** (old 23 x 16). Outer size includes the 1-block wall.

| # | Pod | Holds (old room) | Outer | Interior cells | Origin (x0, z0) | Ceiling steps (y by ring) | Top y |
|---|---|---|---|---|---|---|---|
| 1 | **Ops pod** (central, largest) | Ops | R11, 11 x 11 | 69 | 11, 0 | 4, 5, 6 | 6 |
| 2 | **Quarters pod** | Shelter (bunks, tanks) | R9, 9 x 9 | 45 | 0, 1 | 4, 5 | 5 (dish and vent on top, y6) |
| 3 | **Airlock pod** | Suit Room and Airlock chamber | R9, 9 x 9 | 45 (35 air floor cells after the chamber walls: 25 Suit Room, 9 chamber, 1 inner door) | 12, 13 | 4, 5 | 5 |
| 4 | **Greenhouse pod** (low, glass roof) | Hab B, breach, Sample Bench | R9, 9 x 9 | 45 | 0, 12 | 4 (ribbed glass) | 4 |
| 5 | **Utility pod** | Machine bay (makers, reclaimer, batteries, Ovens) | R9, 9 x 9 | 45 | 24, 12 | 4, 4, 5 | 5 |
| 6 | **Store pod** | Storage, hatch stub E | R9, 9 x 9 | 45 | 24, 1 | 4 | 4 |

Joined by 6 connectors (1-wide, 2 to 3 long, glass sides). **Sealed volume with every door open and the outer door shut: 1,037 cells** (limit 2,000; arithmetic in section 5.4). Walk on the Landing checklist: **+22.6 blocks (about +5 s)**; on the first sample run: **+14 blocks (about +3 s)** (section 7).

## 1. Concept

### 1.1 What it is

Cairn Dome stops being one big box and becomes a **cluster of six round pressure pods** that the First Shift (Moreno, Basu, Hana) added one at a time, linked by short glass-sided tubes. From outside you see six squat drums at different heights: a tall central drum (Ops), two mid drums (Quarters, Airlock), one low glass-lidded drum (Greenhouse), two low plain drums (Utility, Store). A player walking out of the airlock sees the whole cluster at once and can count the pods (pillar: every change is visible; the Phase 2 transit tube leaves from the Store pod's east hatch and is visibly "the next pod").

Story use (design choice, no new mechanic): BELL's colony log can say "Quarters pod", "Utility pod" and so on; Hana's notes are taped inside pods. The pod you are in is the place a failure happens ("Leak in Utility pod"), which is a clearer failure report than "Leaking" (C2). The pods were built one at a time, which is why they are not identical: the Store pod carries the stub for the next one.

### 1.2 Inspired by fiction, anchored in real hardware

| Reference | Kind | What we take | What we leave | Status |
|---|---|---|---|---|
| **The Martian** (novel by Andy Weir, film by Ridley Scott): the "Ares 3 Hab" | **Fiction** | The feeling: a small group of connected pressurised modules on a plain, an airlock, a patch where the hull fails | Any film shot, set layout, logo or colour grade. Our plan, palette and proportions are our own | Details **from memory, not verified**. We do not rely on any fact from it. It is inspiration only, and we say so (below) |
| **NASA TransHab**, a crewed inflatable habitat | Real | A habitat as a rounded, drum-like shell of large diameter: an 8.2 m (27 ft) shell. Our 9-block pod is about the same width | The inflatable fabric. We use rigid plates | **Verified (abstract only):** NASA NTRS record 20100042636, "TransHab: NASA's Large-Scale Inflatable Spacecraft": "a 27-foot diameter by 40-foot, lightweight inflatable habitation module"; 27 ft = 8.2 m (calc). Fetched through the NTRS search API on 2026-11-29. I did **not** open the full paper |
| **NASA Mars Design Reference Architecture 5.0** | Real | The idea that a Mars surface base is a set of modules, pre-deployed before the crew | Its stack layout and its sizes | **Verified that it exists:** NTRS 20090012109 and 20090040343 (abstracts say it is a reference architecture for human Mars missions). **NOT VERIFIED:** anything about the shape of its surface habitat. The Lead Artist's brief names it "from memory" too |
| **MDRS** (Mars Desert Research Station) and **HI-SEAS** | Real analogues | Analog habitats are pale, small, separate buildings on a plain | Their Earth details | **Verified:** NTRS 20030003718 describes a closed crew simulation in MDRS. **NOT VERIFIED:** the building shape and size; HI-SEAS has no record I opened |

**Wording for the game.** A short card the first time the player opens the journal's "Cairn" page, and the same sentence in the Fantasy and Authenticity audit: *"The Cairn pods are made up for the game. Real Mars habitat studies use rounded modules joined by tubes. Cairn's look is inspired by stories about Mars and by real NASA habitat concepts."* Never "this is what NASA will build". This text is for the Instructional Designer to approve (CR rules).

### 1.3 Fantasy audit rows (proposed for DESIGN.md audit table; I did not edit DESIGN.md)

| Element | Label | Real reference | What is invented |
|---|---|---|---|
| Cairn pod cluster (shape and the six-pod layout) | Game invention, inspired by fiction | TransHab (shell diameter, verified abstract); DRA 5.0 (modules, NOT VERIFIED for shape) | Shape, sizes, number of pods, connector design, glass sides, regolith-free roofs |
| Hull plates as rigid cream tiles | Simplified | Habitats are pressure vessels | Rigid plates stand in for real pressure vessels (existing row in mars-materials-and-recipes.md) |

## 2. Shape rules

1. **Footprint rule.** A pod of outer size N with corner cut c is every cell (i, j), 0 <= i, j < N, with `min(i, N-1-i) + min(j, N-1-j) >= c - 1`. The wall is every pod cell with at least one of its four face neighbours outside the pod; the interior is the rest. N = 9, c = 3 is exactly the Artist's **R9** (row widths 5 7 9 9 9 9 9 7 5, 45 interior cells). N = 11, c = 4 is a new size **R11** (rows 5 7 9 11 11 11 11 11 9 7 5, 69 interior cells). *Design choice:* a round-looking octagon of full cubes; there are no stairs or slabs, so the seal rule "full block or nothing" holds.
2. **Face-sharing wall.** Every interior cell has only wall or interior cells as its four neighbours, so a face flood fill cannot leak through the diagonal steps (**ran**: the model's flood fill reports every pod sealed, section 8). This answers the TL's "every wall cell must share a face" rule: the check is on the flood result, not on the wall alone.
3. **Roof as concentric steps.** Ring depth d = number of steps from the wall (the ring next to the wall is d = 1). The ceiling block of a column sits at y = `profile[min(d, len)]`; air runs y1 up to the block below. Wall columns stay 4 high (hull y1..y3 and a rim at y4). So the interior is **always at least 3 high** and rises in the middle (Ops reaches 5 high).
4. **Doors only in flat wall.** A doorway is cut at the middle of a flat side of a pod. The tubes meet flat sides only (the Artist's rule).
5. **Connector (tube).** Inside: 1 wide, 3 high (y1..y3). Outside: 3 wide: a wall column each side, hull at y1 and y4, **hull glass** at y2..y3 (glass sides). Floor and roof hull. Length 2 or 3 blocks.
6. **One door per connector** (design choice, differs from the Artist's "a door at each end"). The door stands in the wall of the **outlying** pod; the other end is an open archway (2 high, lintel at y3). Why: it keeps the door count near the old plan (7 to 8), and every tube air cell belongs to exactly one pod volume (the hub side), as the TL audit requires. Section 5 has the effect on sealing.

## 3. Template spec (machine-readable)

### 3.1 Legend (extends dome-layout.md section 2; new in **bold**)

| Char | Meaning | Char | Meaning |
|---|---|---|---|
| `#` | hull plate (airtight) | `=` | hull glass wall (window or tube side or greenhouse wall), y2..y3 |
| `D` | door (2 high, closed = airtight); the outer airlock door is the one at (16, 21) | **`o`** | **open archway** (air at y1..y2, hull lintel at y3) |
| `*` | cracked plate (breach), y2 | `E` | sealed hatch plate (y1..y3) |
| `b` | bunk half (vertical pairs, foot north, head south) | `T` | O2 wall tank |
| `M` | Planetary Monitor (the seed) | `S` / `J` / `C` | Shift Board / journal lectern / crafting bench |
| `L` | Ops locker (seal kits) | **`K`** | Field locker |
| **`H`** | Sample Bench | `X` / `W` / `B` / `O` | maker bay / reclaimer / battery slot / Oven bay |
| `R` / `F` | suit rack / suit-refill point | `d` | dust-off station |
| `c` | crate | `g` | greenhouse bed (floor marker) |
| `.` | air or floor | `l` | hull light (a ceiling block, roof plan and sections) |
| **`G`** / `g` on roof plan | ribbed glass roof | `Q` / `V` | dish / roof vent (on the roof, y6) |

Levels: **y0** is floor plate under every footprint column (484 columns, the whole footprint including tubes; no floor outside). **y1** furniture and bottom of walls. **y2** window glass and doors. **y3** lintels and window tops. **y4 and up**: ceiling (roof plan below). The plans below are the generator's output (**ran**), 1 character = 1 block, z down.

### 3.2 Plan, level y1 (furniture, doors, walls)

```
x:  0         1         2         3  
    012345678901234567890123456789012
z0                #####              
z1    #####      #SJMCC#      #####  
z2   #b...b#    #.......#    #.ccc.# 
z3  #bb...bb#  #.........#  #.......#
z4  #b.....b####.........####.......#
z5  #b......D..o.........o..D.......E
z6  #b......####.........####.......#
z7  #......T#  #.........#  #.......#
z8   #TT.TT#    #L......#    #..ccc# 
z9    ##D##      #.....#      #####  
z10    #.#        ##o##              
z11    #.#         #.#               
z12   ##o##        #.#        #####  
z13  #....H#      ##D##      #XXXXX# 
z14 #.......#    #RR.RR#    #......W#
z15 #.......#####.......#####......B#
z16 #.......D...o.......o...D......B#
z17 #.......#####.##D##.#####......B#
z18 #ggggggg#   #.#d..#F#   #.......#
z19  #ggggg#    #K#...#F#    #OO...# 
z20   #####      ##...##      #####  
z21               ##A##              
```

Walls show `#` at y1 (windows begin at y2). `o` archways appear as `o`.

### 3.3 Plan, level y2 (window glass, door and archway tops, breach)

```
x:  0         1         2         3  
    012345678901234567890123456789012
z0                =====              
z1    #####      #.....#      #####  
z2   #.....#    #.......#    #.....# 
z3  #.......#  #.........#  #.......#
z4  #.......#==#.........#==#.......#
z5  #.......D..o.........o..D.......E
z6  #.......#==#.........#==#.......#
z7  #.......#  #.........#  #.......#
z8   #.....#    #.......#    #.....# 
z9    ##D##      #.....#      #####  
z10    =.=        ##o##              
z11    =.=         =.=               
z12   ==o==        =.=        #####  
z13  =.....=      ##D##      #.....# 
z14 =.......=    #.....#    #.......#
z15 =.......====#.......#===#.......#
z16 =.......D...o.......o...D.......#
z17 *.......====#.##D##.#===#.......#
z18 =.......=   #.#...#.#   #.......#
z19  =.....=    #.#...#.#    #.....# 
z20   =====      ##...##      #####  
z21               ##A##              
```

### 3.4 Plan, level y3 (lintels, window tops)

```
x:  0         1         2         3  
    012345678901234567890123456789012
z0                =====              
z1    #####      #.....#      #####  
z2   #.....#    #.......#    #.....# 
z3  #.......#  #.........#  #.......#
z4  #.......#==#.........#==#.......#
z5  #.......#..#.........#..#.......E
z6  #.......#==#.........#==#.......#
z7  #.......#  #.........#  #.......#
z8   #.....#    #.......#    #.....# 
z9    #####      #.....#      #####  
z10    =.=        #####              
z11    =.=         =.=               
z12   ==#==        =.=        #####  
z13  =.....=      #####      #.....# 
z14 =.......=    #.....#    #.......#
z15 =.......====#.......#===#.......#
z16 =.......#...#.......#...#.......#
z17 #.......====#.#####.#===#.......#
z18 =.......=   #.#...#.#   #.......#
z19  =.....=    #.#...#.#    #.....# 
z20   =====      ##...##      #####  
z21               #####              
```

### 3.5 Roof plan (digit = height y of the topmost ceiling block; `g` ribbed glass; `*` hull light; `Q`/`V` fixtures)

```
x:  0         1         2         3  
    012345678901234567890123456789012
z0                44444              
z1    44444      444*444      44444  
z2   444*444    4455*5544    444*444 
z3  445555544  44566*6*544  444444444
z4  44*5Q5*444444*666665444444*4*4*44
z5  445555544*444566666*44*4444444444
z6  44*555*4444445*66665444444*444*44
z7  445V*5544  445**66*544  4444*4444
z8   4444444    44555*544    4444444 
z9    44444      4444444      44444  
z10    4*4        44444              
z11    444         4*4               
z12   44444        444        44444  
z13  4gg*gg4      44444      444*444 
z14 4ggggggg4    444*444    444444444
z15 4g*g*g*g44444455*554444444*5*5*44
z16 4ggggggg44*44455555444*4444555444
z17 4g*ggg*g44444*55555*444444*555*44
z18 4ggg*ggg4   445555544   4444*4444
z19  4ggggg4    4455*5544    4444444 
z20   44444      4444444      44444  
z21               44444              
```

### 3.6 Roof and dome profile slices (side views; `#` hull, `=` glass, `.` air, `D` door, `l` light, `Q` dish, `V` vent)

**East-west slice at z = 5: Quarters pod, west tube, Ops pod, east tube, Store pod (hatch stub E at the east edge).**

```
y9                                   
y8                                   
y7                                   
y6                #####              
y5    #####      #.....l             
y4  ##.....##l###.......##l##########
y3  #.......#..#.........#..#.......E
y2  #.......D...............D.......E
y1  #b......D...............D.......E
y0  #################################
x:  012345678901234567890123456789012
```

**East-west slice at z = 16: Greenhouse pod (glass roof, breach `*` is at z17, not on this slice), tube, Airlock pod, tube, Utility pod.**

```
y9                                   
y8                                   
y7                                   
y6                                   
y5                #####        ###   
y4  #GGGGGGG##l###.....###l####...###
y3  =.......#...#.......#...#.......#
y2  =.......D...............D.......#
y1  #.......D...............D......B#
y0  #################################
x:  012345678901234567890123456789012
```

**North-south slice at x = 16: Ops pod (Monitor `M` at z1, window at z0), south tube, Airlock pod with the inner door at z17 and the outer door at z21.**

```
y9                        
y8                        
y7                        
y6     l####              
y5    l.....#      l###l  
y4  #l.......##l##l..#..##
y3  =.........#..#...#...#
y2  =............D...D...D
y1  #M...........D...D...D
y0  ######################
z:  0123456789012345678901
```

**North-south slice at x = 4: Quarters pod (dish `Q` on top), south tube, Greenhouse pod (glass roof, beds at z18..19).**

```
y9                        
y8                        
y7                        
y6      Q                 
y5     #l##l              
y4   #l.....##l##lGlGGlG# 
y3   #.......#..#.......= 
y2   #.......D..........= 
y1   #.......D........gg# 
y0   #################### 
z:  0123456789012345678901
```

Profile table (ceiling block height by ring depth; input to the generator; change a number and the dome gets taller or flatter):

| Pod | Ring 1 (next to wall) | Ring 2 | Ring 3 and in | Highest air cell | Material |
|---|---|---|---|---|---|
| Ops | 4 | 5 | 6 | y5 | hull plate, lights |
| Quarters | 4 | 5 | 5 | y4 | hull plate |
| Airlock | 4 | 5 | 5 | y4 | hull plate |
| Utility | 4 | 4 | 5 | y4 | hull plate |
| Greenhouse | 4 | 4 | 4 | y3 | ribbed glass |
| Store | 4 | 4 | 4 | y3 | hull plate |
| Tubes | 4 | | | y3 | hull plate |

The Artist's brief asks for roofs 2 to 3 blocks above the ceiling (a squat dome 6 to 7 tall). Only the Ops pod reaches that here (y6). Taller domes cost nothing in the plan (raise the numbers) but add air: each extra ring of Ops adds its cell count (section 5.4). **Open decision 3.**

### 3.7 Doorways (all cut in flat wall; every connector has exactly one `D` and one `o`)

| Id | Cell (x, z) | Kind | Passage axis (door facing) | Wall it is cut in | Connector cells (interior) | Joins |
|---|---|---|---|---|---|---|
| W1 | 8, 5 | `D` | east-west (east) | Quarters east | x9, x10 at z5 | Quarters / hub |
| W1b | 11, 5 | `o` | east-west | Ops west | (same tube) | |
| W2 | 24, 5 | `D` | east-west (east) | Store west | x22, x23 at z5 | Store / hub |
| W2b | 21, 5 | `o` | east-west | Ops east | (same tube) | |
| W3 | 16, 13 | `D` | north-south (south) | Airlock pod north | z11, z12 at x16 | Airlock pod / hub |
| W3b | 16, 10 | `o` | north-south | Ops south | (same tube) | |
| W4 | 8, 16 | `D` | east-west (east) | Greenhouse east | x9, x10, x11 at z16 | Greenhouse / Airlock pod |
| W4b | 12, 16 | `o` | east-west | Airlock pod west | (same tube) | |
| W5 | 24, 16 | `D` | east-west (east) | Utility west | x21, x22, x23 at z16 | Utility / Airlock pod |
| W5b | 20, 16 | `o` | east-west | Airlock pod east | (same tube) | |
| W6 | 4, 9 | `D` | north-south (south) | Quarters south | z10, z11 at x4 | Quarters / Greenhouse |
| W6b | 4, 12 | `o` | north-south | Greenhouse north | (same tube) | |
| I | 16, 17 | `D` | north-south (south) | chamber north wall | none | Suit Room / chamber |
| A | 16, 21 | `D` | north-south (south) | Airlock pod south, on the south edge z = 21 | none | chamber / outside |

Doors: **8** (6 connector doors, inner and outer airlock). Old plan: 7. The extra one is the Greenhouse to Airlock pod tube (W4), which exists so the Sample Bench is near the Field locker (section 7).

### 3.8 Placed content, new cells (global x, z; y = 1 unless noted)

| Thing | Count | Cells |
|---|---|---|
| Spawn (player arrival) | 1 | 6, 5 (Quarters, two cells west of door W1) |
| Bunks (vertical pairs, foot north cell, head south cell) | 5 | (1,3)-(1,4), (1,5)-(1,6), (2,2)-(2,3), (6,2)-(6,3), (7,3)-(7,4) |
| O2 wall tanks | 5 | (2,8), (3,8), (5,8), (6,8), (7,7); the gap at (4,8) is the path to door W6 |
| Planetary Monitor (seed of the Ops volume, faces south) | 1 | 16, 1; windows at x14..18, z0, y2..y3 |
| Shift Board / lectern / benches | 1 / 1 / 2 | (14,1) / (15,1) / (17,1), (18,1) |
| Ops locker (seal kits) | 1 | 13, 8 (south-west part of Ops) |
| Oxygen maker bays (3 filled for a group of 5, from the first) | 5 | (26..30, 13) |
| Water reclaimer | 1 | 31, 14 |
| Battery slots (the first is filled at the start) | 3 | (31,15) filled, (31,16), (31,17) |
| Oven bays (the two Ovens are placed here) | 2 | (26,19), (27,19) |
| Suit racks / refill points | 4 / 2 | (14,14), (15,14), (17,14), (18,14) / (19,18), (19,19) |
| **Field locker** | 1 | **13, 19** (west alcove of the Suit Room) |
| Dust-off station (inside the chamber) | 1 | 15, 18 |
| Crates | 6 | (27,2), (28,2), (29,2), (28,8), (29,8), (30,8) |
| Greenhouse beds (floor markers) | 12 | (1..7, 18), (2..6, 19) |
| **Sample Bench** | 1 | **6, 13** (north row of the Greenhouse, nearest the east door W4) |
| Breach (cracked plate) | 1 | **0, 17 at y2** (west wall of the Greenhouse; y1 and y3 are hull) |
| Hatch stub E (Phase 2 tube) | 1 | **32, 5**, y1..y3 (east edge, Store east wall) |
| Roof dish / roof vent | 1 / 1 | (4,4) at **y6** / (3,7) at **y6** (on the Quarters roof, ceiling there is y5) |
| Airlock chamber (interior 3 x 3) | 1 | x15..17, z18..20; walls: x14 and x18 at z18..20, z17 (door I), and the pod wall z21 (door A) |

Fixtures stand on the topmost roof block of their column (the roof there is y5, so y6); the TL's `ROOF_FIXTURE_Y` constant becomes a per-column rule.

**Constants for the template (new values):** `SIZE_X` 33, `SIZE_Z` 22, `SIZE_Y` 7 (cells y0..y6; the Ops cap is y6; the dish and vent at y6 stay outside `cells`, placed by `StarterDome` as today), `SPAWN` (6, 5), `BREACH` (0, 17), Ops `LOCKER` (13, 8), `FIELD_LOCKER` (13, 19), `SAMPLE_BENCH` (6, 13), `DISH` (4, 4), `VENT` (3, 7). Rooms become cell sets: Quarters, Ops, Utility (= MACHINE_BAY), Greenhouse, Store (= STORAGE) are the pod interiors; SUIT_ROOM is the Airlock pod interior minus the chamber (x14..18, z17..20 including its walls); AIRLOCK is the chamber interior x15..17, z18..20; connectors have no room.

### 3.9 Hull lights (rule and cells)

Rule (carried over from the Artist hull-light report): every interior floor cell within 2 steps (Manhattan) of a cell whose ceiling block is a light; tubes 1 each. A greedy cover over each room gives **50 lights** (old: 30). The count is higher because rooms are rounder and have no straight rows; the TL or Artist can tighten it by an exhaustive search (old plan did this). Cells (the ceiling block above floor cell x, z, at the column's ceiling height):

| Room | Lights (x, z) | N |
|---|---|---|
| Quarters | (2,4) (2,6) (4,2) (4,4) (4,7) (6,4) (6,6) | 7 |
| Ops | (13,4) (14,6) (14,7) (15,7) (16,1) (16,2) (16,3) (17,8) (18,3) (18,7) (19,5) | 11 |
| Utility | (26,15) (26,17) (28,13) (28,15) (28,18) (30,15) (30,17) | 7 |
| Greenhouse (replace ribbed glass cells) | (2,15) (2,17) (4,13) (4,15) (4,18) (6,15) (6,17) | 7 |
| Store | (26,4) (26,6) (28,2) (28,4) (28,7) (30,4) (30,6) | 7 |
| Suit Room | (13,17) (16,14) (16,15) (19,17) | 4 |
| Chamber | (16,19) | 1 |
| Tubes | (9,5) (22,5) (16,11) (10,16) (22,16) (4,10) | 6 |

### 3.10 Seeds and volumes

| Pod volume | Seed (a block the seal check starts from) | Checked? | Notes |
|---|---|---|---|
| Quarters (160 cells) | O2 tanks | yes | holds bunks and tanks |
| Ops hub: Ops + the three tubes it owns (301) | Planetary Monitor at (16,1) | yes | the one Monitor, one Dome line |
| Utility (144) | makers, reclaimer, battery | yes | all power draws in one room (B1) |
| Airlock pod, Suit Room part, with its two tubes (107) | none in v1 | no | **open decision 7** |
| Chamber (33) | none | no | |
| Store (135) | none | no | holds crates only, as before |
| Greenhouse, with its north tube (143 patched, 144 with the crack) | none, on purpose | no | the breached annex: nothing leaks from the game's point of view (landing-spec L9) |

This follows the TL audit (section 4): one Monitor, one planet state, one volume per pod, doors as the only separators, only the annex unseeded. In the old dome only the Ops, Quarters and machine rooms were required; the same three are checked now.

## 4. Mapping: old plan to new plan

### 4.1 Rooms

| Old room (dome-layout.md) | Function | Old cells | New pod | New cells | Notes |
|---|---|---|---|---|---|
| Shelter (bunk room) | spawn, bunks, tanks | x1..6, z1..7 (42) | Quarters, R9 | pod interior (45) | same lang key `landing.room.shelter` |
| Ops | Monitor, board, lectern, benches, locker | x8..14, z1..7 (49) | Ops, R11 | pod interior (69) | bigger (+20) on purpose: a central, taller pod |
| Machine bay | makers, reclaimer, batteries, Ovens | x16..21, z1..7 (42) | Utility, R9 | pod interior (45) | **moves** from east of Ops to south-east, off the Airlock pod |
| Hab B (annex), Greenhouse | beds, crack, Sample Bench | x1..6, z9..14 (36) | Greenhouse, R9 | pod interior (45) | now reached from the Quarters (W6) and the Airlock pod (W4) |
| Storage | crates, hatch stub E | x16..21, z9..14 (36) | Store, R9 | pod interior (45) | **moves** from south-east to north-east |
| Suit room | racks, refill, Field locker | x8..14, z9..10 (14) | Airlock pod, north part | 25 air floor cells (north rows plus two side alcoves) | bigger than 14: it has to be, a round pod |
| Airlock chamber | dust-off, two doors in series | x10..12, z12..14 (9) | Airlock pod, south part | x15..17, z18..20 (9) | identical size and door pair |
| Wings beside the chamber | hull fill | 12 solid cells | none | the two side alcoves are floor now | **Changed:** they were solid; now they hold the Field locker and the refill points |

### 4.2 Items (old cell to new cell)

| Item | Old | New |
|---|---|---|
| Spawn | (3,4) | (6,5) |
| Shelter door, step 1 | (7,4) | (8,5) |
| Tanks (5) | (1,7) (2,7) (4,7) (5,7) (6,7) | (2,8) (3,8) (5,8) (6,8) (7,7) |
| Monitor | (11,1) | (16,1) |
| Shift Board, lectern, 2 benches | (8,1) (9,1) (13,1) (14,1) | (14,1) (15,1) (17,1) (18,1) |
| Ops locker | (8,7) | (13,8) |
| Window band north of Ops | x9..13, z0 | x14..18, z0 |
| Makers (5 bays) / reclaimer | (16..20,1) / (21,1) | (26..30,13) / (31,14) |
| Batteries (3) | (21,3) (21,4) (21,5) | (31,15) (31,16) (31,17) |
| Oven bays (2) | (16,7) (17,7) | (26,19) (27,19) |
| Suit racks (4) / refill (2) | (8,9) (9,9) (13,9) (14,9) / (13,10) (14,10) | (14,14) (15,14) (17,14) (18,14) / (19,18) (19,19) |
| Field locker | (8,10) | (13,19) |
| Dust-off | (10,13) | (15,18) |
| Crates (6) | (16,10) (17,10) (16..19,12) | (27,2) (28,2) (29,2) (28,8) (29,8) (30,8) |
| Greenhouse beds (12) | (1..6, 13..14) | (1..7,18) (2..6,19) |
| Sample Bench | (4,10) | (6,13) |
| Breach | (0,12) y2 | (0,17) y2 |
| Hatch stub E | (22,11) | (32,5) |
| Outer airlock door | (11,15) | (16,21) |
| Roof dish / vent | (4,3) / (3,6) at y5 | (4,4) / (3,7) at y6 |
| Hull lights | 30 | 50 |
| Doors | 7 (6 + outer) | 8 (7 + outer) |

### 4.3 What stays identical (so scripts, tests and Landing steps survive)

| Kept | Why it matters |
|---|---|
| The seven room names and lang keys (`landing.room.*`); the room brief still shows on entering | Lang, tests, room briefs |
| Every thing kind and its count (table in 8.2), same block kinds and `Face` rules (bunk foot north, head south) | `DomeTemplate.Kind`, tests that count blocks |
| Template origin rule: the player arrives on the same world cell; origin = arrival minus `SPAWN` | `StarterDome` |
| **Outer airlock door on the south edge** (z = SIZE_Z - 1), the **breach on the west edge** (x = 0), the **hatch on the east edge** (x = SIZE_X - 1), the **Monitor on the north wall row** of Ops with windows beside it | Landing step 7's "south edge" test, hints "west wall", "north wall of Ops", the Phase 2 tube |
| The Landing step order and texts (8 steps). Hint 4 "south-west corner of Ops" (13,8) and hint 6 "east machine bay" (Utility is in the east) still read true | `messages/phase-1.md`, `en_us.json` |
| Field locker at the **west end of the Suit Room**; Sample Bench **in the Greenhouse** | Sample-return spec and `roomAt(bench) == GREENHOUSE` test |
| "Closed door = airtight; breach is a cracked plate at y2; the patch fixes it" | Sealing rules in dome-layout section 5 |

**What changes and needs code or text:** the constants (section 3.8 gives the new values), `Room` from rectangles to cell sets, the "inside" test from a box to the footprint mask (TL audit section 6), the solar apron origin (the east edge moves from x22 to x32, so the pads move east by 10), and one story line: `log.solar.shelter` says "Shelter is in the core module"; in the cluster the shelter is the Quarters pod (a text change for the Instructional Designer).

## 5. Connectivity, sealing and breaches

### 5.1 Connection rules

1. **Door-only path.** Every room is reachable from the airlock chamber through doors and archways only. The nearest route from the chamber: Suit Room (1 door), Ops (2), Utility (2), Greenhouse (2), Quarters (3), Store (3) (**ran**: door crossings counted on the model).
2. **No wall-hugging gaps.** A walker needs a door or archway to go between pods: connectors are the only openings.
3. **Doors:** all connectors have one door on the satellite pod and an archway on the hub side (section 2, rule 6). The Greenhouse is joined twice (W4 to the Airlock pod, W6 to the Quarters), a loop. The loop is deliberate: either route works, and it shortens the Landing walk.
4. **Airlock interlock** (slice 6, not built): the inner (I) and outer (A) doors never open together. With six connectors there are more doors in series; the interlock matters more than before (TL audit section 4).

### 5.2 Which doors must be closed to seal

| To seal this pod | Doors that must be closed | Result when they are |
|---|---|---|
| Quarters (160) | W1 (east) and W6 (south) | sealed alone |
| Ops hub (301) | W1, W2, W3 (the satellite doors at the far ends of the three tubes) | sealed alone |
| Utility (144) | W5 | sealed alone |
| Suit Room and tubes (107) | W3, W4, W5 and I | sealed alone |
| Chamber (33) | I and A | sealed alone |
| Store (135) | W2 | sealed alone |
| Greenhouse (143) | W4, W6 (and the crack patched) | sealed alone |

Everything in the table passed the flood fill in the model with doors closed (**ran**). With the crack open the Greenhouse reports outside air, as intended.

### 5.3 What a breach does (rule: same as today, but named by pod)

| A hole in | With its doors closed | With a door open |
|---|---|---|
| Quarters | Quarters leaks: tanks drain through the leak rule (balance sheet 2d) | The pod it is open to leaks too |
| Ops or one of its three tubes | The hub leaks: the Monitor shows the Dome line leaking; the Dome stable hold resets | Every pod open to the hub leaks |
| Utility | Utility leaks: makers and batteries are in an unsealed volume | The Airlock pod volume joins it |
| Airlock pod, Store | Not checked in v1 (no seed). Nothing drains | If open to a checked pod, that pod leaks (they join) |
| Greenhouse (the planned crack) | Nothing the game checks leaks (L9). The pod is not usable | Leaves the Quarters or Airlock pod door open: **that** pod leaks. This is the lesson in the TL audit |

The Monitor can name the pod ("Leaking: Utility pod") if the TL adds the small per-seed feature (TL audit section 4.6). Recommended.

### 5.4 Sealed volume, the arithmetic (limit: a fill of more than **2,000** open cells reads TOO_BIG; 2,001 is the first count that fails)

Count every air cell (floor cell x height of its column; furniture does not occupy air in the fill). Calc from the model:

| Part | Heights counted | Cells |
|---|---|---|
| Quarters | 45 x 3 + 25 at y4 | **160** |
| Ops | 69 x 3 + 45 at y4 + 25 at y5 | **277** |
| Utility | 45 x 3 + 9 at y4 | **144** |
| Greenhouse | 45 x 3 | **135** |
| Store | 45 x 3 | **135** |
| Airlock pod (35 + 35 + 34 + 16; the 10 chamber-wall cells are solid; the inner door cell counts 2) | by level y1..y4 | **120** |
| Connector interiors | 14 cells x 3 | **42** |
| Doorway cells in pod walls (6 doors and 6 archways = 12 cells, 2 high) | | **24** |
| **Total, all doors open, outer door shut** | | **1,037** |

Check by pieces with doors closed: 160 + 301 + 135 + 144 + 107 + 33 + 143 = 1,023; add the 7 door cells that were closed (6 connector doors and I, 2 high = 14) = **1,037**. The model's flood fill from the Monitor with all doors open returned exactly 1,037 (**ran**). **Margin to 2,000: 963 cells (48%).** TL audit asks for a unit test that the largest door-connected set stays under 1,500: 1,037 passes with room for about 460 more cells (the Phase 2 tube).

For comparison, the old dome is about 700 cells (dome-layout.md section 3), so the cluster is about 48% more air. Is that a game problem? The leak rule is a flat "+10 O2 units per sol while a required volume is unsealed" (balance-sheet.md section 2d, read), not scaled by volume, so extra air does not change the balance; the arithmetic is only a cap question.

## 6. Scale (unchanged rules)

| Rule | Value |
|---|---|
| Block | 1 block = 1 m = 16 px |
| Interior height | **at least 3** (y1..y3), more in domes. The wall columns stay y1..y3 hull, y4 rim |
| Doors and archways | 1 wide, 2 high, lintel at y3 (door sizes as before) |
| Connector inside | 1 wide, 3 high, 2 to 3 long (the Artist's tube) |
| Bunk | 1 x 2 blocks; machine 1 block; battery slot, Oven bay 1 block each |
| Pod outer width | 9 (R9), 11 (R11). TransHab's shell is 8.2 m wide (verified abstract), so R9 is about the real size; R11 is bigger than that on purpose (the hub) |
| Round solar array | still 3 x 3 on the east apron; the apron starts at x = 36 (3 blocks east of the Store and Utility pods) |

## 7. Walk time, old plan against new plan

Method (**ran**): shortest walk over y1 floor cells, 8 directions with no cutting of corners, furniture solid, 1 block or 1.41 per step; the target is the free cell beside each thing. Old plan taken from `DomeTemplate.PLAN`. Walking speed 4.3 blocks/s is the figure in the sample-return spec and is **NOT VERIFIED** here.

| Leg | Old (blocks) | New (blocks) |
|---|---|---|
| 1 Spawn to shelter door | 4.0 | 2.0 |
| 2 Door to a tank | 5.4 | 4.8 |
| 3 Tank to Monitor | 10.2 | 14.1 |
| 4 Monitor to Ops locker | 6.2 | 7.2 |
| 5 Locker to the crack | 15.7 | 23.5 |
| 6 Crack to battery | 25.1 | 29.8 |
| 7 Battery to dust-off, to outer door | 16.7 + 1.0 | 17.4 + 2.4 |
| 8 Outer door to lectern | 12.8 | 18.4 |
| **Landing total** | **97.1 (22.6 s)** | **119.7 (27.8 s)**: **+22.6 blocks, +5.3 s** |

| First sample run leg | Old | New |
|---|---|---|
| Monitor to Field locker | 10.4 | 18.8 |
| Field locker to outer door | 7.0 | 10.0 |
| Outer door to Sample Bench | 21.5 | 16.4 |
| Bench to Monitor | 14.1 | 22.1 |
| **Total** | **53.0 (12.3 s)** | **67.3 (15.7 s)**: **+14.3 blocks, +3.3 s** |
| Field locker to bench (direct) | 19.9 | **12.4** (shorter) |

Reading: the Landing is about 5 seconds longer in a checklist that is several minutes long. That is a small change. Both the bench and the locker end up nearer each other, which helps the sample return. The longest single leg is 29.8 blocks (crack to battery), against 25.1 before. Step 8 (journal) is done from the hotbar, so the lectern leg is optional. Method limit: these are straight-line counts on a plan, not timed with players.

**As a 12-year-old** (never used a modpack): you wake in a round room with bunks, see the door, walk 2 blocks. Each new pod shows its name when you step in. Tubes are glass, so you see the next pod before you enter it. The risk: six similar doors; the Landing chips and room briefs must do the guiding. **As an experienced 17-year-old:** the cluster is easy to read from outside, and you can see Ops, Utility and Airlock pods from the spawn path; the shortcut loop through the Greenhouse is the "discovery". Neither is a playtest: this is a design walk.

## 8. Checks the build must pass

### 8.1 Pure tests (no Minecraft)

| # | Check | Pass |
|---|---|---|
| 1 | Each pod closed (doors shut, crack patched) is sealed in isolation: Quarters, Ops hub, Utility, Airlock pod, chamber, Store, Greenhouse | all SEALED, volumes 160, 301, 144, 107, 33, 135, 143 (**model ran**) |
| 2 | Crack open: the Greenhouse is not sealed; every other volume is sealed | true |
| 3 | All doors open, outer door shut: one volume of 1,037 cells, sealed | 1,037 and under 1,500 |
| 4 | Outer door open: not sealed (reaches outside) | true |
| 5 | Door-only reachability from the chamber: every placed item has a free neighbour cell reachable; no wall breaking | true; door counts 1, 2, 2, 2, 3, 3 as in 5.1 |
| 6 | Counts equal the old plan for: bunks 5, tanks 5, makers 5 bays, reclaimer 1, batteries 3, Oven bays 2, Monitor 1, Shift Board 1, lectern 1, benches 2, Ops locker 1, Field locker 1, Sample Bench 1, racks 4, refill 2, dust-off 1, crates 6, beds 12, breach 1, hatch 1 | all equal |
| 7 | Counts that change on purpose: doors 7 to 8, lights 30 to 50 (or the rule), walls and glass; no test pins the old numbers | updated |
| 8 | Outer door cell has z = SIZE_Z - 1; breach has x = 0; hatch has x = SIZE_X - 1; Monitor is in the Ops pod, has air on a face, and has windows at its north | true |
| 9 | Every interior cell has no neighbour outside the pod (the face-sharing wall rule) and every wall cell touches a wall or doorway | true |
| 10 | Rooms as cell sets: `roomAt` returns the old room for each item above (the bench is in GREENHOUSE, the Field locker in SUIT_ROOM) | true |
| 11 | Walk legs (7): the new Landing total is within +25 blocks of the old; sample run within +20 | 119.7 and 67.3 |

### 8.2 Count table

| Item | Old | New | Same? |
|---|---|---|---|
| Bunks (halves) | 10 | 10 | yes |
| Tanks | 5 | 5 | yes |
| Maker bays | 5 | 5 | yes |
| Reclaimer / battery slots / Oven bays | 1 / 3 / 2 | 1 / 3 / 2 | yes |
| Monitor, Shift Board, lectern, benches, locker | 1, 1, 1, 2, 1 | 1, 1, 1, 2, 1 | yes |
| Field locker, Sample Bench | 1, 1 | 1, 1 | yes |
| Racks / refill / dust-off | 4 / 2 / 1 | 4 / 2 / 1 | yes |
| Crates / beds | 6 / 12 | 6 / 12 | yes |
| Breach / hatch | 1 / 1 | 1 / 1 | yes |
| Doors | 7 | 8 | **no (+1)** |
| Lights | 30 | 50 | **no** |
| Interior floor cells | about 235 | about 298 (284 in pods, 14 in tubes) | no |
| Sealed air with doors open | about 700 | 1,037 | no |
| Footprint (box / columns) | 23 x 16 = 368 | 33 x 22 = 726 box, 484 columns | no |

### 8.3 GameTests (after build)

The existing Landing and Starter dome GameTests, re-run on the new cells: seal-kit patch seals the Greenhouse; Landing step 7 inside and outside; field locker and sample bench placed; a v1 world (old dome) still works (TL audit section 5). Screenshots: three views (airlock approach at 40 m, Ops interior from the Monitor, Greenhouse from W4).

## 9. Open decisions for the owner

| # | Decision | Options | Recommendation | Type |
|---|---|---|---|---|
| 1 | **Pod count** | (a) 6 as drawn; (b) 5: put Store inside Utility (Utility R11), hatch E on its east wall; (c) 4: merge Greenhouse into the Quarters pod's south half | **(a) 6**: one pod per old function keeps the room-to-pod mapping one to one and the failure report ("Leak in Utility pod") specific | Ill-structured (fun and art against build and footprint) |
| 2 | **Silhouette style** | (a) all round octagons (R9 and R11) as drawn; (b) R for living pods, O9 (octagon, the Artist's "technical" look) for Utility; (c) a true circle | **(a) for v1**, with (b) as a cheap later change (a different shape input; the 5 makers fit row 2 of O9). A true circle needs more steps and gains little at 1 m blocks | Ill-structured (look) |
| 3 | **Roof height** | (a) as drawn (Ops y6, others 4 to 5); (b) Artist's squat dome on every pod (cap at y7) | **(a)**; raise per pod by one number if the 40-block screenshot reads flat | Ill-structured |
| 4 | **Roof colour** | One cream hull with tan rim and orange hatch rings (Artist's brief), with shape and height as the pod identity; optional per-pod hatch ring only | **One hull colour.** Never rely on colour alone to tell pods apart | Well-structured (accessibility) with the Artist |
| 5 | **Old worlds** | (a) keep the old dome (TL: a frozen v1 layout); (b) an operator command to upgrade | **(a)**: the cluster is 33 x 22 and collides with player builds and the east solar apron; a teacher can start a new world | Well-structured on cost; a scope call for the owner |
| 6 | **Footprint** | 726 box, 484 columns (about 1.9 times the old footprint columns) against "compact before wide" | Accept for v1; **I flag it**: if the 40-block view or the first walk feels too wide, shrink the tube gaps from 2 to 1 (each connector then 1 block) and put Utility and Store 2 blocks closer (saves about 4 x 22). Not drawn | Ill-structured |
| 7 | **Seed in the Airlock pod** | (a) none (as now); (b) seed it when the refill points become real wall tanks | **(b) later**: the suit-refill tank is life-critical; until then (a) matches today | Ill-structured (feedback against scope) |
| 8 | **One door per connector** (mine) against **a door at each end** (Artist) | (a) one door, archway on the hub side; (b) two doors, tube split in the middle (TL audit) | **(a)**: fewer doors, same sealing; (b) if the owner wants "airlock tubes" you can see | Ill-structured (art against build) |
| 9 | **Shelter shielding story** | Add a regolith berm around Quarters (fiction, invented, no real source checked) | Not now; keep the line "Shelter is in the Quarters pod" | Ill-structured (story) |

**Assumptions I made:** a 9 m pod (8.2 m real shell) is believable; players tolerate +5 s on the Landing; the leak is flat per unsealed required volume (balance-sheet 2d, read); the TL's sealing model (one Monitor, one volume per pod) is accepted; Store and Utility positions can swap if the owner prefers the old east-side machine bay (it costs 8 blocks on leg 6, not drawn). **What would make this better defined:** the owner's pick on 1 to 3, a screenshot of the cluster at 40 m (needs the first build), a timed walk by one real player.
