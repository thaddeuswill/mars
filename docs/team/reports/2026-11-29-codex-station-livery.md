# Cairn station livery

## Handoffs received

The owner requested custom Mars station blocks and insignia for the cargo lander. Mod Research made six original textures using the habitat's ceramic tones, graphite structural metal, and amber safety markings. Codex registered and installed the palette.

## Done

The generated cargo lander uses habitat hull panels, glazing, lamps and a dish. Eight new Station blocks provide frame, tread, ramp, safety panel, cargo hatch, cargo module, antenna mast and insignia. They are reusable from the Mars creative tab. The original badge pairs a rust-colored Mars disk with an orbital path, and appears on the two flanks and above the closed hatch.

## Decisions and handoff

The badge is fictional and can be reused on a future station structure. Existing landers retain their placed blocks. Generate a fresh Mars world to see the livery automatically. The new blocks have no survival recipes in this beta.

## Client verification

The Linux dev client generated a fresh Mars world with the default renderer. The approach shows the matching hull skins, and the ramp and close-up show the cargo hatch and badge at player scale.

- [Approach from Cairn](../../../tools/screenshots/out/20261129-station-livery/station_livery_approach.png)
- [Cargo apron and ramp](../../../tools/screenshots/out/20261129-station-livery/station_livery_ramp.png)
- [Station insignia close-up](../../../tools/screenshots/out/20261129-station-livery/station_livery_insignia.png)

The build passed 568 unit tests and 256 boot checks. The lander GameTest checked the station shell, all three badges and the ramp orientation.
