# Launch Guide: Stage 3 (slice 1) Playtest

**Owner:** Technical Lead · **Build:** Mars Terraforming companion mod for Minecraft Java 1.21.1 and NeoForge 21.1.267.

This build (`0.3.0-stage3-a`) adds the **dome**: hull blocks, a sealing check and a Dome line on the Monitor (section 1d). It also includes the Mars world, solar and battery power, Regolith Ovens and Outgassers, pressure-dependent sky and fog, and a Planetary Monitor with pressure history and next-goal progress. The packaged jar in a normal Launcher installation and the Windows and macOS steps still need verification. See [HANDOFF.md](../../HANDOFF.md) for the latest build evidence.

## 1. Play it on your own computer

You need **Minecraft: Java Edition** (not Bedrock, not Minecraft Education) and the official Minecraft Launcher.

1. **Run Minecraft 1.21.1 once, unmodded.** In the Launcher: Installations → New installation → Version **release 1.21.1** → Create → Play. Quit at the title screen. This downloads the game files NeoForge needs.
2. **Install NeoForge 21.1.267 or newer (21.1.x).**
   - Download the installer: <https://maven.neoforged.net/releases/net/neoforged/neoforge/21.1.267/neoforge-21.1.267-installer.jar> (or the newest 21.1.x from <https://neoforged.net>). You need Java to run it; the Minecraft Launcher's own Java isn't on your PATH, so install a Java 21 runtime if double-clicking does nothing.
   - Open it, choose **Install client**, keep the suggested folder, click OK.
   - The Launcher now has a **NeoForge** installation.
3. **Add the mod.** Copy the Mars Terraforming jar supplied for this playtest into your `mods` folder. If you are building from source, use the jar produced by the current checkout in `mod/build/libs/`. Remove any older Mars jar from that profile first.
   | System | Folder |
   |---|---|
   | Windows | `%APPDATA%\.minecraft\mods` (paste that into the File Explorer address bar) |
   | macOS | `~/Library/Application Support/minecraft/mods` |
   | Linux | `~/.minecraft/mods` |
4. **Start the NeoForge installation** from the Launcher. On the title screen, click **Mods**: “Mars Terraforming” should be listed.
5. **Create a new world** (Singleplayer → Create New World; any settings). A world made with an older build keeps its old flat Mars (see "New terrain (W1)" below); to see the new Mars, make a new world.
6. **Go to Mars:** press `T` and type `/mars go`. You land on a flat starting pad at the centre of planet 1 (a new world; an older world lands on the old flat sand). Type `/mars back` to return to the world spawn. (These two commands work without cheats in this build; later builds replace them with planet assignment.)
   - Alternative with cheats on (new world, pad top block at y 80): `/execute in mars:planet_1 run tp @s 0 82 0`.
7. **What you should see (new world):** a flat red-ochre pad about 64 blocks wide, then gently uneven ground (3 to 6 blocks of relief) with darker patches, small craters with raised rims, and dark dunes and layered flat-topped buttes farther out; a tan sky and tan-brown fog (the starting colors from the pressure keyframes), no mobs, no weather. If you see something else, a screenshot helps.

### 1-W1. New terrain (W1)

- **Only new worlds get it.** Each world remembers which Mars it has. A world that already had Mars data (made with an older build) keeps the old flat red sand forever, also in chunks you have not visited yet, so you never see a seam. The choice is saved in the world's `data/mars_terrain.dat` and the game log says `Mars terrain mode for mars:planet_1: noise_v1` (new) or `legacy_flat` (old). To see the new Mars in an old save, make a new world.
- **Places to look (any new world, creative, `/mars go` first).** Spawn pad: the 32 blocks around you are exactly flat. Small craters are a few dozen blocks away (the first two are hand-placed at about x 70, z -52 and x -58, z 74). Large craters with a central peak and flat floor are 120 to 300 blocks wide and come about one per 1000 blocks. Dune fields have gentle slopes on the upwind side and steep slip faces downwind (the wind blows toward compass 110 degrees, set in `pack/data/mars/planets/planet_1.json`). Layered flat-topped buttes (10 to 27 blocks high) are about 100 blocks and more from the pad. Fly with creative flight to see them from above.
- **New blocks (creative tab "Mars Terrain").** Basaltic Sand (dark surface patches and dune sand), Hematite Ore (drops raw iron; found in veins in rock and richly in the butte country), Dark Sand Ore (smelts to glass), Ground Ice (lenses 3 to 12 blocks under the surface; plain blocks for now, melting is later). Their textures are **placeholders**. All ore amounts and places are invented numbers in `pack/data/mars/worldgen/`.
- **Stylised.** Large craters are shrunk about 25 times and the buttes are much smaller than real ones; the journal will say so.
- **Cost.** About 8 ms per chunk to generate on the build machine, no per-tick cost. If chunk loading feels slow on a weak computer, lower the render distance first.
- **W2 additions (new worlds only).** Five more blocks in the "Mars Terrain" tab: Duricrust (thin crust under the dust), Vesicular Basalt, Spherule Sand (drops iron nuggets), Impact Breccia (crater rims), Gypsum Vein (in the layered buttes). Buttes no longer stand within about 130 blocks of the pad. Dunes vary in spacing and show ripples (tan stripes every 3 blocks). Grey gravel patches are pebbles. **The stylised canyon** runs east-west about 780 blocks south of the pad (`/tp @s 0 120 560` then look south; it is 60 blocks deep and about 1000 long, shrunk to fit the game).
- **Not in yet.** CO2 frost (needs the polar biome), the polar cap, river-channel boulder fields, and anything that melts the ice.

### 1a. Try a powered pressure setup

Seven machine blocks are in the creative inventory under the **Mars Terraforming** tab: Regolith Outgasser, Regolith Oven, Water Reclaimer, Solar Panel, Battery, Oxygen Maker, Planetary Monitor. Place a Solar Panel, the starting Ovens, and a Planetary Monitor in Creative. Right-click the Monitor to inspect pressure, grid use, and your next goal. The Oxygen Maker is a placeable prototype. If the grid is short and a machine that feeds the Index (an Outgasser or Oven) is starved, the Monitor shows one pink alert line with a warning triangle at the top (for example "Regolith Outgasser x2 starved of power"); it disappears when power covers use. The Terrain tab also holds three ground blocks, Washed Regolith, Rich Soil and Biocrust (placeholder art): 4 red sand and a water bucket craft 4 washed regolith, 4 washed regolith and a bone meal craft 4 rich soil (amounts INVENTED; washing as a real treatment is not verified), and washed regolith is an ingredient of the biocrust kit. The art is placeholder: the small magenta squares are the deliberate "not final" marker, not missing textures.

The solar panel is the round InSight-style array: it takes a **3 × 3 area** (the array overhangs about 1 m on each side); if any of the 8 surrounding spots is taken, nothing is placed and a message says so. Breaking any part breaks the whole array.

To see the solar panel's dust stages (needs cheats on): `/setblock ~ ~ ~3 mars:solar_panel[dust_stage=3]` (stages 0–4), or `/setblock ~ ~ ~3 mars:solar_panel[dust_stage=4,partly_cleaned=true]`.

### 1b. Goals (slice 4)

On Mars the **Regolith Outgasser is locked** for survival players until the goal **Dome stable** is reached: place a Solar Panel (power covers use) and wait 3 sols (1 hour at standard pace; `/mars index advance 3.2` skips ahead with cheats). The Planetary Monitor shows "Next goal" with the count, then "Goals reached". By default, **Creative players can place the Outgasser at any time**. For a classroom playtest, stop the game or server, set `creativeGateBypass = false` in `config/mars-server.toml` for that instance, and restart. Creative placement then requires Dome stable too. Operators can use `/mars gate list` and `/mars gate latch dome_stable`. A reached goal never reverts. "Phase 2 begins" fires at 5 kPa and unlocks nothing yet. Placing with `/setblock` is never blocked.

### The starting dome and life support (Stage 3 slice 2, jar 0.3.1-stage3-b)

1. On Mars type `/mars go`. The first time, a 23 x 16 dome is built around the arrival point and you stand in the shelter (five bunks, five oxygen tanks). It is the same dome for every group size.
2. Read the Planetary Monitor in Ops (north wall). It now has an **Air** row (stored out of 200 and the net a sol), a **Water** row only when water will not last, a **Dome** row, and under the Dome stable goal a **Waiting:** line that names the one thing missing.
3. Life support starts at the end of the Landing (sol 1.2). Standard, one player: Dome stable arrives about sol 9.2 (about 3.1 h at 20 min a sol), if you keep the dome sealed and powered. `/mars index advance 3` skips time for a test.
4. Hab B (south-west annex) leaks on purpose through a **Cracked Hull Plate** in its west wall: break it and put a Hull Plate in. Hab B holds nothing required, so the leak costs no air.
5. Break a wall plate in Ops (or any room with a tank, maker, reclaimer, battery or Monitor) and the air drains 10 units a sol faster. With empty tanks a survival player is slowed and after 2 minutes **blacks out** and wakes in the shelter, nothing lost (game rule).
6. Pace and group size are one switch, `/mars pace` (see the commands table); the old `group.size` and `pace.classroom` config options were removed because nothing read them (audit D-8). The server config file `mars-server.toml` now has one option, `creativeGateBypass`. Crafting: Hull Plate, Oxygen Tank, Hull Door, Seal Kit, Panel Brush, Rock Hammer and Assembly Bench are crafting-table recipes. Every machine and the other hull parts are built at the **Assembly Bench** (right-click it, click the part; it takes the counted stacks from your inventory; costs are in `pack/data/mars/recipe_costs.json`). The starter chest holds one rock hammer and one bench. The hammer mines the six stone-tool ore blocks; magnetic ore waits for a later drill.
7. Worlds saved before 0.3.1 keep the old stand-in for Dome stable (no air or water, no Air row) and are **not** given a starting dome: `/mars go` takes you to the old arrival point as before, so nothing you built is overwritten. To see the new loop, start a new world.

### Build a sealed room (Stage 3 slice 1)

Three building blocks are in the **Mars Terraforming** creative tab: **Hull Plate**, **Hull Glass**, **Hull Door**. There are no recipes yet (slice 2). To try the sealing check:

1. On Mars, build a closed room of Hull Plate (floor, walls and roof; Hull Glass for windows; a Hull Door is two blocks high).
2. Stand inside and place a **Planetary Monitor** against a wall. Placing it registers the room as a dome.
3. Right-click the Monitor. A **Dome** line reads **Sealed**, **Leaking** (a hole, an open door, a slab or fence in the wall, or no roof), **Too big to check** (more than 2,000 blocks of air) or **Checking** (first tick). It updates within a tick when you break or place a hull block or open or close a Hull Door by hand, and within 5 seconds for other changes (a vanilla block, `/setblock`, an explosion).
4. The rule is **a full block or nothing**: slabs, stairs, fences, panes, trapdoors and open doors let air through. A message "The dome is leaking." appears when a sealed dome is breached and "The dome is sealed again." when it is repaired.

Since slice 2 the sealed state feeds life support and **Dome stable** (the starting dome section above). The Hull Door has no airlock interlock yet (slice 6). A Monitor placed in a world saved before this build is not registered as a dome until you place it again.

### 1c. Operator controls

Enable cheats for the following commands in a singleplayer test world.

| Command | Use |
|---|---|
| `/mars monitor` | Open the Monitor snapshot from chat. |
| `/mars index get` | Inspect the current planet's simulation values. |
| `/mars index advance 3.2` | Advance the planet by 3.2 sols for a test. |
| `/mars pause`, `/mars resume`, `/mars session` | Pause, resume, or inspect the session. |
| `/mars pace` | Show the world's pace (standard: rate multiplier, group size, creative bypass). |
| `/mars pace standard [1-5]` | Choose the standard pace and a group size 1 to 5 (saved with the world; the game first saves a `before_pace_<time>` checkpoint; undo with `/mars checkpoint restore <name>`). Numbers live in `pack/data/mars/pace.json`. Classroom pace is hidden: `classroom_enabled` is false, so `/mars pace classroom` is not offered and answers "Classroom pace is turned off." (owner decision 2026-11-28; set the flag true to restore it, see `docs/learning/educator-guide.md` 2.4). |

Slice 8 operator commands (permission level 2, all logged; they work only inside a Mars dimension):

| Command | Use |
|---|---|
| `/mars index set <parameter> <value>` | Set one value, e.g. `set pressure 30` to look at the sky at 30 kPa, or `set temperature -10` for the warm branch |
| `/mars gate list`, `/mars gate latch <id>` | Show goals; latch one (there is no way to un-latch a single goal) |
| `/mars machines` | List the planet's machines by type, with the first positions and how many run below full output. |
| `/mars checkpoint save [name]` | Save the planet's numbers, goals and history (up to 8 per planet; the oldest is dropped; `start` is reserved). A checkpoint is also taken automatically at each session start. |
| `/mars checkpoint list` | List the checkpoints with the sol each was taken at. |
| `/mars checkpoint restore <name>` | Roll the planet back to a checkpoint, or to `start` for the start values. Blocks, machines, items and inventories are **not** rolled back. |
| `/mars index export` | Write a readable planet report (numbers only, no player data) to `mars-data/exports/` in the game folder. |

Learning commands (journal and guidance; `/mars guidance` and `/mars journal` need no cheats):

| Command | Use |
|---|---|
| `/mars guidance` | Show your guidance level (gentle, standard or expert) and what it hides. |
| `/mars guidance <level>` | Set your own level in standard play. Expert hides the time-to-goal estimate on the Monitor. |
| `/mars guidance <level> <player>` | Operator: set another player's level. |
| **J key** (rebindable in Controls, category Mars) | Open the Keeper's Journal screen: titles on the left (unread ones show a dot and "new"), the text on the right. Esc or J closes. |
| `/mars journal` | List the journal entries unlocked on this planet ("(new)" marks unread). Entries unlock when their goal is reached (Dome stable gives three). One chat line "New journal entries: N" tells you once; the book's name also shows how many are new. |
| `/mars journal <n>` | Read entry n in chat. |
| `/mars debug forecast open\|close [value]` | Operator, debug only: pretend a forecast about a value (default `pressure`) is open for you, which hides the Monitor's time estimate and "Leveling off" for you only. Not a learning event; it is only logged. |

### Learning event export

Run `/mars learning export` with operator permission after moving on to a new session. It writes an `events.csv` file under the current world’s `mars-data/<world>/exports/` directory and prints the path. This prototype exports completed sessions only. Player events use pseudonyms, and planet events have an empty player column. Player and planet summary CSVs are still planned.

### Dust storm and panel debugging

These commands require operator rights and work in a Mars dimension.

| Command | Use |
|---|---|
| `/mars dust get`, `/mars dust set <0-4> [partly]` | Show panels by dust stage and the power lost to dust; set every panel to one stage (0.4.1). |
| `/mars storm get` | Say whether the planet is calm (and when the next storm is), warned (arrives in), or storming (time left, sunlight factor). |
| `/mars storm schedule <sols> [length]` | Schedule a storm for a test. The warning goes out immediately. During the storm, solar supply falls by 60% multiplied by the storm cap and the Monitor shows the sunlight loss. |
| `/mars storm end` | Start clearing an active storm. |

### Survey job commands (sample-return S1 to S3)

The first survey job starts when any player has finished or skipped the Landing. The Field locker is in the Suit Room (west end). Right-click it: it fills your suit air, plays Hana's recorded note the first time (sneak-click plays it again) and gives you a scoop and four sample tubes. Reading a wall oxygen tank also refills your suit. The suit holds 6 minutes outside (10 after Dome stable); the HUD bar warns before you run out, and at 0 you are called back to the airlock with nothing lost. Site A (two dark outcrops and a cairn with an orange flag, about 117 blocks from the airlock) is built when you take the note; BELL says which way to walk. Hold the scoop and right-click dark loose soil beside the rocks: one empty tube becomes a survey sample (the tooltip says where and when it was taken). Right-click Hana's bench in the Greenhouse with it for the result card; with an empty hand the bench shows the last card again. The rock hammer takes a chip from bare rock the same way. The drill and the cold bank are not built yet (S4).

| Command | Use |
|---|---|
| `/mars quest status` | Any player: the eight steps (P pending, D done, A auto, S skipped), the active step, the core attempt, whether ice is confirmed. |
| `/mars quest kit` | Any player: give the kit, or only the items you lost (one free re-issue per player every 120 s, data `reissue_cooldown_seconds`; operators are never made to wait). |
| `/mars quest skip_step` | Any player: skip the active step. Skipping step 1 or 2 still gives the kit. Logged on the server without any player name. |
| `/mars quest air` | Any player: show your suit air in seconds. |
| `/mars quest set <1-8>`, `/mars quest reset` | Operator (level 2): put the job at a step (earlier open steps read skipped), or forget the job. Logged. |
| `/mars quest event <kind> [material]` | Operator: post a quest event by hand (kinds: landing_done, note_read, kit_held, at_site_a, sampled, analysed, at_site_b, cored; materials: regolith_beside_basalt, loose_regolith, basalt_chip, duricrust_chip, ice_core, dry_core). For testing the state machine before S3 and S4 exist. |
| `/mars quest air set <seconds>` | Operator: set your suit air (for testing the warnings). |

Network protocol is now 6 (the suit air bar, the bench's result card); clients and servers must both run this build.

### Landing and journal book commands

| Command | Use |
|---|---|
| `/mars landing status`, `start`, `skip`, `skip_step` | Show your Landing progress, start it, skip all of it, or skip the current step. Any player can use these (by design, `docs/design/landing-spec.md`). |
| `/mars landing step <n>`, `/mars landing reset` | Operator: jump to a step, or reset your Landing. |
| `/mars journal give` | Operator: hand you the Keeper's Journal book. The book is a prop: right-click it (or press J, or `/mars journal open`) and the J screen opens. The J screen is the one reading surface and shows both the gate entries and the Landing shift notes. `/mars journal` and `/mars journal <n>` list and read the same entries in chat. All four are under one command root (audit D-5). |

The first storm is scheduled for sol 14 in standard pace and sol 4.5 in classroom pace. It warns one sol ahead and lasts 0.75 sol in standard pace or 0.5 sol in classroom pace. The warning can be deferred if Landing is unfinished or solar power is unavailable. Timing is defined in `pack/data/mars/hazards/dust_storm.json`. A chat line warns players and announces onset and clearing. Dust stays on the panels after the storm and can be removed with the Panel Brush.

For a full rollback of the world (blocks and inventories too), copy the world folder before a class; the checkpoint command only rewinds the planet's simulation.

## 2. Developer commands (from `mod/`)

All of these use the Gradle wrapper; it downloads Gradle 9.2.1, NeoForge 21.1.267, and Minecraft 1.21.1 on first use. Java 21 must be installed.

| Command | What it does | Ran here? |
|---|---|---|
| `./gradlew build` | Compiles, checks formatting (Spotless), runs the unit tests, writes the jar to `build/libs/` | Yes, passes |
| `./gradlew test` | Unit tests only (pure core, content files, dust tuning vs. the balance sheet, machine assets, architecture rules) | Yes (see the latest report for the count) |
| `./gradlew spotlessApply` | Reformats Java to Google Java Style | Yes |
| `./gradlew runGameTestServer` | Headless GameTest server with the mod: boot checks (including machine registration and panel dust state), then exits (non-zero on any failure) | Yes (see the latest report) |
| `./gradlew runSelftestServer` | Real dedicated server: loads the Mars level, runs the boot checks (including travelling a fake player to Mars), stops cleanly | **No: needs the Minecraft EULA accepted** (see below) |
| `./gradlew runClient` | The game with the mod, at 1280×720 | Only through the screenshot run (section 3) |
| `./gradlew runServer` | A normal dev server | No (EULA) |

**EULA.** A dedicated server (`runServer`, `runSelftestServer`) won't start until `eula.txt` in its run folder says `eula=true`. That is you accepting Mojang's EULA (<https://aka.ms/MinecraftEULA>), so we didn't do it for you. To run the self-test: read the EULA, then create `mod/run-selftest/eula.txt` containing `eula=true` and run `./gradlew runSelftestServer`. Every check prints `MARS-SELFTEST PASS|FAIL check=… expected=… read=…`, and the last line is `RESULT PASS` or `RESULT FAIL … first_failing_check=…`.

## 3. Screenshots

`tools/screenshots/run-shots.sh [script]` starts the real client under a virtual display (Linux, Xvfb, software OpenGL), creates a fresh test world, goes to Mars, places a few blocks, and saves PNGs. `tools/screenshots/batch2.shots` places every machine and the panel at dust stages 0, 2, 4 and partly cleaned; `round.shots` checks the round array's footprint, outline, and lighting under the overhang. On your own computer you don't need Xvfb: run `./gradlew runShotsClient` from `mod/` and the same script runs in a normal window. Pass an absolute script path to the Linux harness and check the PNG timestamps. The latest results are in the [handoff](../../HANDOFF.md).

**Starting Ovens and the polar frost (slice 5).** The first player to arrive on Mars (`/mars go`) gets **two Regolith Ovens** in the inventory, once per world (not per player; dying or logging in again does not repeat it). Place them and a Solar Panel: each Oven draws 1 power unit per sol and adds +0.01 kPa per sol. While Mars is cold the polar frost takes back 2 % of the pressure above 0.60 kPa each sol, so pressure levels off: two Ovens settle at 1.6 kPa; one Outgasser on a clean panel settles near 5.6 kPa. The Monitor shows "Polar frost" as a cause line once it passes about 0.85 kPa, and "Levelling off" when the frost balances your machines. Temperature does not change by itself yet; to see the other two branches use `/mars index set temperature -30` (mild, 1 %) or `-10` (warm: the frost gives the air back). Dome stable and Phase 2 begins are unchanged.

## Panels, dust and the first storm (0.4.1-stage3-j)

Panels now dust by themselves: one stage about every 3 sols (0.75 sol in classroom mode), four stages, down to 60 percent output. The Monitor's Power row shows "Panel dust -n %" once your Landing is over. Craft a **Panel Brush** (2 iron ingots and 1 copper ingot, shapeless) and **hold right-click on a panel for 2 seconds** to clean it (64 uses). The first dust storm warns one sol ahead, arrives on sol 14 (sol 4.5 in classroom mode), and lasts 0.75 sol (0.5 in classroom mode). The storm sky effects come from the peer branch. The forecast HUD work is tracked in the Stage 3 slice plan. For a test: `/mars storm schedule 0.5`, then `/mars index advance 0.6`. Panel dust accrues in simulation time, so it stops with `/mars pause`.

**Water Reclaimer (BACKLOG #66).** Craft it (iron ingots in a ring, glass top centre, copper ingots either side of a bucket) or take it from the Mars Terraforming tab. It is a game-sized version of the ISS water recovery system. It draws 1.5 power units per sol (invented) and so far does nothing else: no water number exists yet. The Monitor Power row lists it as running, low power or needs power. The model is taller than one block; the part above the block is look only.

**Conductor ores, carbonate and the supply chest (BACKLOG #66).** The first player to arrive on Mars also gets a **Lander Supply Chest** (4 copper ingots, 10 redstone dust and a seed packet of 6 wheat seeds, 2 sugar cane, 2 sweet berries and 2 potatoes), once per world, with the two Ovens (existing worlds that already handed out the Ovens do not get it; use `/give` or Creative). Three new rare blocks sit underground in the canyon and crater walls, so you find them where the ground is cut: **Sulfide Vein** (drops raw copper), **Magnetic Ore** (drops redstone; old high ground only), **Carbonate Rock** (small veins; drops Carbonate). Hold the item to read its honest one-line label. Sulfide and magnetic ore are labelled "Game invention". Dune ripples now use a new Ripple Sand block (placeholder texture from the Artist). To look for them in Creative, open the **Mars Terrain** tab. New worlds only for the new terrain; old saves keep the flat Mars.

**Seed kits (BACKLOG #66).** Four craftable items (Biocrust, Tundra Meadow, Wetland Margin, Cold Forest kit) exist with the Game Designer's INVENTED recipes (one carbonate through the tag `#mars:seed_kit_carbonate`, one bone meal, plants). Placing a kit does nothing yet (W3), the recipes are available from the start (no Phase 3 gate for recipes exists), and the Biocrust kit needs washed regolith, which does not exist yet (tag `mars:washed_regolith` is empty), so it cannot be crafted. Icons are a placeholder (carbonate).

**Phase 2 machines, warming and the later gates (BACKLOG #66).** After Phase 2 begins (5 kPa) an **Atmospheric Processor** adds +0.15 kPa per sol and a **Super-greenhouse Emitter** adds +0.275 C per sol each, only while the grid powers them (3 units per sol each; a short grid gives a share). All three numbers are INVENTED and unplayed. A warmed Mars now leaks heat: temperature falls 0.4 % of its distance above -60 C each sol (about -0.26 C per sol at 5 C), so without emitters the Monitor temperature row adds "Warming fades without emitters". New goals on the Monitor: **Thaw** (-20 C), **Phase 3 begins** (30 kPa and 0 C; the goal row shows pressure first, then warmth), **Breathable** and **Equilibrium** (held 7 and 14 sols). They unlock no blocks yet, and Breathable and Equilibrium cannot be reached yet because no machine makes oxygen air or biomass. Try it: `/mars gate latch phase_2_begins`, place two panels, a battery and two emitters, `/mars index advance 8`, `/mars monitor`. The Hydrosphere gate is described in the next paragraph.

**Water, the ice extractor and supply drops (BACKLOG #66, slice A).** The **Thaw** (-20 C) now unlocks the **Ice Extractor** (iron, hopper, furnace, bucket and a Pump Bearing; a game-sized version of a real idea, the Rodriguez Well). It draws 2 power units per sol and adds +0.30 percent of the surface with liquid water per sol (both INVENTED), but only while it has power AND the temperature is at or above -20 C; when it is too cold the block shows idle and the Monitor says "too cold". The new **Surface water** row on the Monitor appears once the Thaw is reached (or whenever the value is above 0) and shows the trend and "Water freezes or sinks back" (the value loses 1 percent of itself each sol, INVENTED). One extractor settles at 30 percent; two at 60. The new goal **Hydrosphere** (10 percent, no hold) is the fourth of seven. It unlocks nothing yet (the meltwater treatment unit is not built). **Supply drops:** when Dome stable, Phase 2 begins and the Thaw are reached, every player on the planet gets a few parts in the inventory (4 Heater Coils, 3 Filter Cartridges, 2 Pump Bearings; once per player per planet, offline players get theirs on login) with a short supply note in chat. The parts are also craftable from iron, glass pane, red sandstone and iron nuggets (open recipes: the machines stay locked by the goals, never by a missing part). The Regolith Outgasser now has a crafting recipe (8 iron ingots around a Heater Coil), the Emitter needs one Coil and the Atmospheric Processor one Filter Cartridge. All amounts are INVENTED. Try it: `/mars gate latch thaw`, place two panels and two Ice Extractors, `/mars index set temperature -12`, `/mars index advance 8`, `/mars monitor`.

**Air we make: algae vats and carbon scrubbers (BACKLOG #66, slice B).** Reaching **Phase 3 begins** (30 kPa and 0 C) unlocks the **Algae Vat** and the **Carbon Scrubber** (both "game-sized versions of a real idea") and hands each player 2 **Sorbent Beds** (once per planet); the scrubber is crafted from 4 iron ingots, a hopper and 2 beds, the vat from 5 glass, a water bucket, 2 iron ingots and a Heater Coil (all INVENTED). The air now has CO2 from the first Outgasser on (an Outgasser adds only CO2; a Processor adds some until Phase 3 begins, then only filler gas). A running **vat** (2 power units a sol, only with hydrosphere at 10 percent or more and 0 C or warmer) turns 0.1 kPa of CO2 a sol into the same amount of O2 and makes biomass; a **scrubber** (2.5 units a sol) locks 0.2 kPa of CO2 a sol into carbonate rock and makes no O2, so total pressure falls by the same amount. Rates are INVENTED. The Monitor gains **Oxygen** and **Carbon dioxide** rows (kPa, trend, "needs water", "too cold", "nothing to use" when a machine cannot work) and its Next goal row shows the first unmet Breathable condition ("2.90 / 0.5 kPa or less"). Breathable needs O2 16 kPa, pressure 75 kPa and CO2 0.5 kPa or less for 7 sols; Equilibrium also needs O2 between 19 and 23 percent, so too much O2 is fixed with a scrubber or more pressure. Try it: `/mars gate latch phase_3_begins`, place two panels, three Algae Vats and a Carbon Scrubber, `/mars index set hydrosphere 20`, `/mars index set co2_partial 8`, `/mars index set o2_fraction 8`, `/mars index advance 2`, `/mars monitor`.

**Orbital resupply (BACKLOG #66; this replaces the hopper, furnace and bucket parts of the machine recipes above).** Mars has no trees or cobblestone, so the game sends the hard parts "from orbit". This is a labelled story device (game design), not real: real spacecraft do not resupply Mars like this. A relay satellite, the **Relay Orbiter**, drops a package for every player at each goal (Dome stable, Phase 2 begins, Thaw, Hydrosphere, Phase 3 begins, Breathable, Equilibrium), once per player per planet, with a chat line "Sent from orbit by the Relay Orbiter". Drops carry parts, **Machine Cores**, coal and a few vanilla items, never anything that changes the air, heat or water. The lander chest now also holds a crafting table, 2 furnaces, 2 buckets and 16 coal. Recipes: Outgasser (8 iron + a Heater Coil), Atmospheric Processor (4 iron, a Machine Core, a Filter Cartridge), Emitter (4 iron, a Core, a Coil), Ice Extractor (5 iron, a Core, a Pump Bearing), Carbon Scrubber (6 iron, a Core, 2 Sorbent Beds). Machine Cores, Sorbent Beds, Resin Packs, Signal Boards and the Activation Cell have no recipe. If you run out, craft a **Resupply Request** (4 iron ingots and a Heater Coil) and right-click it: the orbiter re-sends half of the latest goal's drop (at least one of each item), and it passes once every 3 sols (INVENTED) per player; an early request is kept. All counts are INVENTED. Try it: `/mars gate latch phase_2_begins`, check chat and inventory, then `/give @s mars:resupply_request` and right-click it (it says how long to wait).

**Machine state (BACKLOG #66).** The Oven, Outgasser, Water Reclaimer, Atmospheric Processor, Super-greenhouse Emitter and Oxygen Maker now show whether they work: no power on the grid is off (dark lamp), a short grid is idle (small or hollow lamp), a grid that meets demand is running (lit lamp and the moving part). The Battery shows 0 to 3 bars, quarters of the stored energy (3 is 75 percent or more); all batteries on a planet show the same level. The Oxygen Maker has no power draw yet, so it stays idle. Existing worlds keep their machines; they show the right state within about 5 seconds (one planet step).
