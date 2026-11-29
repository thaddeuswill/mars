# Technical Lead: shader pressure overlay (2026-11-29)

## 0. Handoffs received
Owner (BACKLOG 2026-11-29 rows): shaders look good but "all the pressures look the same"; overlay approach accepted; build it now, do not touch the dome. Accepted and done. Not touched: dome code, `downloads/` jar (no jar released).

## 1. Done
- **Detection, verified from source** (Iris branch 1.21.1, raw GitHub): interface `net.irisshaders.iris.api.v0.IrisApi` at `common/src/api/java/net/irisshaders/iris/api/v0/IrisApi.java`, `static IrisApi getInstance()` and `boolean isShaderPackInUse()` (the earlier 404 was a wrong path). `mars.client.overlay.ShaderPackDetector` calls them by reflection inside try/catch; cached, asked again once a second; Iris absent gives false. **No new dependency.**
- **Why a GUI layer is on top of the pack's image (verified from source):** `MixinLevelRenderer.iris$endLevelRender` (at `renderLevel` RETURN, shifted before) calls `pipeline.finalizeLevelRendering()`, which runs the composite and final pass (`IrisRenderingPipeline` lines 1085 to 1089). GUI layers are drawn after `renderLevel` returns. Not verified by running a pack.
- **Maths:** `mars.visual.ShaderOverlay` (pure). Tint = middle of the sky gradient in OKLab, faded to the night colour with the vanilla `daylight`; same shown (smoothed) pressure, storm strength and look as the vanilla sky. Tint alpha 0.06 to 0.12 over the log pressure stage plus up to 0.02 in a storm, cap 0.14. Haze alpha = 0.35 x fog density (from fog start and end in the keyframes, so a storm raises it), cap 0.5. All INVENTED.
- **Draw:** `mars.client.overlay.ShaderOverlayClient`, a GUI layer registered below all others: one full-screen fill and two vertical gradients (top 35 %, bottom 20 % at 60 %). Not drawn with a screen open, off Mars, or before the first pressure arrives.
- **Option:** client config `config/mars-client.toml` `shaderOverlay = AUTO | ON | OFF` (default AUTO: only with a detected shader pack). Changed with the client command `/mars_overlay auto|on|off` (simpler than a config screen; saved to the file; `/mars_overlay` alone shows it). Not `/mars overlay`: the `/mars` root belongs to server commands.
- **Tests (new, 11):** `ShaderOverlayTest` (alpha bounded and monotonic with pressure, NaN and extreme inputs, tint differs at every step, haze bounded and a storm raises it at every step, night uses the night colour, draw rules: never off Mars, never in a screen, OFF/ON/AUTO, option parsing, ARGB packing); `ShaderPackDetectorTest` (false without Iris on the classpath, follows a stand-in API and rechecks after a second, broken API gives false). Dedicated-server safety: everything client is under `mars.client..` (existing ArchUnit rule) and registered only in the `isClient` branch of `MarsMod`; `mars.visual` imports no Minecraft (existing rule). A dedicated server was not run.
- **Docs:** ARCHITECTURE 2.33 (no renumbering), INSTALL 6b, `docs/tech/optional-mods-and-shaders.md` (S-4 verified, new section 9 with the owner's T-1 result), HANDOFF 0p, BACKLOG status row.
- **Screenshots:** `tools/screenshots/shader_overlay.shots`; side by side (left overlay off, right on) in `tools/screenshots/out/shader-overlay-20261129/` (`sidebyside_all.png` and one per pressure). Real client, no shader pack, option set to `on`, 0.6, 5, 30, 75 kPa and a storm at 30 kPa. Source PNG timestamps checked (20:00 to 20:03, new); no "Unknown block" in the client log. I looked at them: the overlay is visible but faint by design (mean pixel change 3 to 7 of 255 in the first run): a slight tint toward the sky colour and a lighter top edge, clearest at 75 kPa and in the storm. Without a shader pack it adds little, as intended; its job is to be the only cue left when a pack flattens the sky.

## 2. Verified result
`cd mod && ./gradlew spotlessApply build runGameTestServer --offline`: BUILD SUCCESSFUL, **597 unit tests, 0 failures** (586 baseline + 11), `MARS-SELFTEST RESULT PASS passed=272 failed=0`. Note: one earlier run of the boot checks printed `RESULT FAIL passed=270 failed=2 first_failing_check=dust.block_follows_time` (a timing check, unrelated code); two reruns passed. Possibly flaky under load; not investigated.

## 3. Not verified
- How it looks over a real shader pack (Iris cannot be installed here). Packs with bloom, colour grading or tone mapping do not touch a GUI layer, so the tint should survive, but the strength needed to be noticeable under a bright pack is a guess.
- That `isShaderPackInUse` returns true on the owner's setup (API read from source, never called on a real Iris).
- Sodium 0.8.x with a GUI layer; a dedicated server boot.
- That strengths 0.06 to 0.14 are right: the owner's eye decides.

## 4. Decisions needed
1. **Strength.** If the owner sees no difference under their pack, raise `TINT_MAX` and `HAZE_AT_FULL_DENSITY` in `ShaderOverlay` (one place). Recommendation: try as is first (`/mars_overlay on` to compare without waiting for detection). Ill-structured (subtle versus noticeable).
2. Optional: a preset file for the shader pack (S-2), not started.

## 5. Handoffs
> **To:** Lead Artist · **Problem type:** well-structured
> **Problem:** Review the overlay tint and haze strengths by eye.
> **Context:** `mars.visual.ShaderOverlay` constants; screenshots in `tools/screenshots/out/shader-overlay-20261129/`.
> **Needed from them:** keep or change the 0.06 to 0.14 band and the haze strength.
> **Done when:** values agreed after the owner's shader look test.

## 6. Risks
A pack-side effect could hide a 6 to 14 % tint; the option lets the owner force `on`. The overlay is a screen-wide fill: negligible cost, but also a visible change when forced on without shaders.

## 7. Shared model updates
- New term: **shader pressure overlay** (ARCHITECTURE 2.33). Lesson: when third-party rendering replaces our sky, put the learning cue in a layer drawn after the world, and verify third-party API names from source before writing them down (the earlier "404" was a wrong path, not a missing API).
