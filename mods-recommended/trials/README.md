# Expedition mod trials

Use a fresh NeoForge 21.1.267 instance for each profile. Put the [Mars beta jar](../../downloads/mars-terraforming-0.4.3-stage3-navigation.jar) into the field tools and engineering instances' `mods` directories. Run the EVA suit profile on its own. From the repository root, run the matching installer command, then launch that instance. Replace the example path with the instance's game directory. Start a fresh creative world with commands enabled. In the two Mars profiles run `/mars go`.

| Profile | Mods | What to try |
|---|---|---|
| Field tools | Scannable, Sophisticated Backpacks, Simple Radio | Try the scanner's block module against a Mars block. Put items in the backpack and try its upgrade slots. Test the transceiver with a second player to check voice range and reception. |
| Industrial drilling | Immersive Engineering | Place and power a Core Sample Drill. Check whether its sample describes the site you're standing on and how that compares with a portable Mars drill. |
| EVA suit | Ad Astra | Equip and fill the suit in Ad Astra's own world. The combined Cairn trial is blocked by a datapack conflict. |

```bash
python3 tools/install-recommended-mods.py --manifest mods-recommended/trials/field-tools.json --minecraft-dir "/path/to/field-tools"
python3 tools/install-recommended-mods.py --manifest mods-recommended/trials/engineering.json --minecraft-dir "/path/to/engineering"
python3 tools/install-recommended-mods.py --manifest mods-recommended/trials/space-suit.json --minecraft-dir "/path/to/space-suit"
```

For a creative smoke test, search the inventory for **Scanner**, **Backpack**, **Transceiver**, **Core Sample Drill**, or **Space Suit** in the matching profile. Search for the suit's helmet, trousers, and boots too.

On Windows use `py` instead of `python3`. Each manifest includes the required libraries. Third-party jars are downloaded from Modrinth and hash-checked by the existing installer. These profiles are separate from the recommended navigation and visual extras.

The drill, scan, and suit mods have their own mechanics. Mars still needs the links from the field tools to Cairn's sample records, habitat rules, and character conversations.

## Linux playtest

The downloads and SHA-512 checks passed for all 12 jars. The field tools loaded together, Cairn generated, and the scanner, backpack, and transceiver were granted in-game. The test host had no microphone. In the engineering profile, Cairn generated and the Core Sample Drill registered and could be placed. Ad Astra loaded into the client, but world creation failed with `No key tier`: it read Cairn's `data/mars/planets/planet_1.json` as an Ad Astra planet definition. The smoke tests did not measure scanner accuracy, backpack upgrades, radio transmission, powered core extraction, or suit oxygen.

[Field tools in Cairn](../../tools/screenshots/out/20261129-expedition-trials/field-tools-in-cairn.png)

## Scannable survey result

A controlled Creative test placed two exposed vesicular-basalt blocks and a buried ground-ice target beside Cairn. With the block module set to `mars:vesicular_basalt`, Scannable highlighted both exposed targets. Switching the same scanner to `mars:ground_ice` showed block-shaped subsurface returns through cover. The default block module highlights matches at their locations.

For the first EVA, try a preconfigured module for a visible survey marker or surface material. Fieldwork can then compare marked sites and take a core to confirm what is underneath. Keep direct ground-ice highlighting out of the first mission. The trial did not test survival charging, recipe restrictions, or a quest unlock.

[Before the scan](../../tools/screenshots/out/20261129-scannable/before_scan.png) · [Basalt scan](../../tools/screenshots/out/20261129-scannable/basalt_scan.png) · [Ground-ice scan](../../tools/screenshots/out/20261129-scannable/ice_scan.png) · [Reproduction script](../../tools/screenshots/scannable-cairn.shots)
