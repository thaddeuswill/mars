# Cairn first field-water delivery

The bench issues a station kit, solar pack, and charged reserve pack after the player files an ice core. Place the kit on the confirmed basalt cap, attach either pack or both, and use the station to make a sealed batch. Carry it to the greenhouse bench. The bench records the first delivery for that player and converts the canister to a usable water bucket.

The confirmed site has a local batch budget. The invented commissioning ratings are 3 solar units in exposed daylight, 2 units of demand per batch, and 4 stored reserve units. Both packs can stay installed. The station uses the existing storm loss factor for its solar supply. It uses the reserve for the whole batch when solar falls short. The two stored batches have no recharge loop yet. The station state and first delivery survive a save round trip. The shared planet grid, Index, and habitat water accounting are separate.

The Linux Gradle build passed 568 unit tests and 252 boot checks. New GameTest checks covered rejecting the dry cap, placing at the confirmed site, a nighttime solar shortfall, reserve consumption, solar extraction without draining the reserve, the water delivery, and the saved result. The broader comparison of two working station sites and a storm endurance trial remain open.

The scripted Survival replay used teleports and prepared survey terrain. The mounted solar pack stalled at night, the reserve produced a sealed batch, and the greenhouse bench issued a water bucket.

[Batch on reserve](../../../tools/screenshots/out/20261129-field-water/field_water_batch.png) · [Water delivered](../../../tools/screenshots/out/20261129-field-water/field_water_delivered.png) · [Replay script](../../../tools/screenshots/first-field-water.shots)
