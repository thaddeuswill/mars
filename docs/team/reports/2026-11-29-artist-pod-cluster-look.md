# Report: Lead Artist, pod cluster look (2026-11-29)

Docs only. Brief: [docs/art/pod-cluster-look.md](../../art/pod-cluster-look.md). Nothing built, nothing seen in game, no seal tested.

## Handoffs received
Owner request: "redo the landing pod to give Cairn a cluster of pressure-pod silhouettes, inspired by The Martian, and check that the existing rooms still seal and connect properly." **Accepted** for the look. The seal check is only done by reading code (see Risks); running it is the Technical Lead's.

## Done
- `docs/art/pod-cluster-look.md`: references (TransHab, DRA surface habitat, MDRS/HI-SEAS, film from memory, not verified), footprints R9 / O9 / R7 with computed interiors (45 / 37 / 21 cells), roof profiles D1 (existing blocks) and D2 (stairs and slabs), connectors, palette with computed contrast, dust cap, fixture counts, night look, 40/100/200 block reading, ASCII side view per pod, new-block list, existing-only first version, effort (unverified).
- Git: the working branch was already up to date; `git pull --rebase` without a ref failed ("multiple branches"), so I pulled from origin by name. Not committed or pushed by me yet (see the final message).

## Decisions needed
1. **Orange or red for hatch ring and flag?** Recommend safety orange `#E69F00`; red-orange is the danger colour (style guide 2.1). Ill-structured only if the owner wants a red flag.
2. **Stairs and slabs and the seal rule** (well-structured, Technical Lead): tag them `mars:airtight` or keep them above a full ceiling skin. Recommend the skin for v1.
3. **First version with D1 stepped roofs, or wait for stairs?** Recommend D1 now (zero new blocks except N-04).

## Handoffs

> **To:** Technical Lead · **Problem type:** well-structured
> **Problem:** Stairs and slabs leak under `Airtight.test`.
> **Context:** `mod/src/main/java/mars/hull/Airtight.java`, `pack/data/mars/tags/block/airtight.json`; no hull stair, slab or wall variant exists.
> **Needed from them:** Decide the tag rule; run the boot seal checks on the new template; confirm all rooms stay connected through doors and tubes (1 wide, 2 high).
> **Done when:** the Dome line reads sealed on every pod; Landing walk of 8 steps passes.

> **To:** Lead Game Designer · **Problem type:** well-structured
> **Problem:** Map rooms, bunks, tanks, benches and the Landing walk onto pods.
> **Context:** the footprints and interiors in the brief; flat faces for tube joins only.
> **Needed from them:** the grid in `docs/design/pod-cluster-layout.md` using R9, O9, R7 or a stated change.
> **Done when:** every dome-layout room has a pod.

> **To:** Lead Artist (self, next) · **Problem type:** well-structured
> **Problem:** Make N-04 `hull_plate_hatch`, N-03 dome cap, N-09 flag, and a 40/100/200 block render.
> **Done when:** textures pass the asset tests and the renders exist.

## Risks
- Distance contrast is computed, not seen in game. Dust stage 4 on cream is 1.69 : 1, so roofs are capped at stage 3.
- Old grey alloy on regolith is 1.46 : 1: a grey cluster would vanish; the cream hull is essential.
- I did not run any seal test or read `StarterDomeData`; "existing rooms still seal" is **not verified**. I confirmed only from code that the six-neighbour flood handles stepped diagonal walls and that partial blocks leak unless tagged.
- Rebuilding the template touches the Landing steps and room briefs (Game Designer, Technical Lead).

## Shared model updates
- Lesson: partial blocks (stairs, slabs) are not airtight by default in this mod; any art that uses them over a sealed room needs a rule or a full skin underneath.
- Proposed rule: hull roofs are weathered with dust to stage 3 at most; walls and hatch rings stay clean.
- Proposed rule: orange `#E69F00` marks hatches and the Cairn flag; `#D55E00` stays for danger.
