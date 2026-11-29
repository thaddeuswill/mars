#!/usr/bin/env python3
"""PLACEHOLDER art for Hana's sample bench and the filled survey sample (build spec section 4 and
12.1). Technical Lead, 2026-11-29. The bench reuses the habitat bench model (front and sides) and
gets its own top: the work surface with an inset tray, a stand and an orange strip. The sample icon
is the sample tube with dark soil inside. Add-only: never overwrites an existing PNG or JSON, so the
Lead Artist's real art stays. The Artist replaces the PNGs (same names).
Run: python3 -I tools/art-preview/gen_sample_bench_textures.py"""
import json
import os
from PIL import Image

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..", "pack", "assets", "mars")


def hx(s):
    return tuple(int(s[i:i + 2], 16) for i in (1, 3, 5)) + (255,)


INK, ALLOY, ALLOY_D = hx("#2A2420"), hx("#7E8790"), hx("#59616A")
ORANGE, ORANGE_D = hx("#E69F00"), hx("#B37400")
GLASS, GLASS_L = hx("#9FB8C4"), hx("#D5E3EA")
SOIL, SOIL_D = hx("#4A3A32"), hx("#31251F")
LENS = hx("#C8D8E0")


def save(img, rel):
    path = os.path.join(ROOT, rel)
    if os.path.exists(path):
        print("keep", rel)
        return
    os.makedirs(os.path.dirname(path), exist_ok=True)
    img.save(path)
    print("wrote", rel)


def write_json(rel, obj):
    path = os.path.join(ROOT, rel)
    if os.path.exists(path):
        print("keep", rel)
        return
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w") as f:
        json.dump(obj, f, indent=1)
    print("wrote", rel)


def bench_top():
    im = Image.open(os.path.join(ROOT, "textures", "block", "habitat_bench_top.png")).convert("RGBA")
    p = im.putpixel
    for x in range(2, 9):  # an inset sample tray, left
        for y in range(3, 12):
            p((x, y), ALLOY_D if (x in (2, 8) or y in (3, 11)) else INK)
    for x in range(3, 8):
        for y in range(4, 11):
            p((x, y), SOIL if (x + y) % 3 else SOIL_D)
    for y in range(4, 13):  # a viewer stand, right, with a lens
        p((12, y), ALLOY)
        p((13, y), ALLOY_D)
    for x in range(10, 15):
        p((x, 3), ALLOY)
        p((x, 4), LENS if x in (11, 12, 13) else ALLOY_D)
    for x in range(0, 16):  # the orange strip along the front edge
        p((x, 14), ORANGE)
        p((x, 15), ORANGE_D)
    return im


def sample():
    """A sealed tube with dark soil inside."""
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    p = im.putpixel
    for y in range(2, 14):
        for x in range(6, 10):
            if y >= 6:
                p((x, y), SOIL if (x + y) % 2 else SOIL_D)
            else:
                p((x, y), GLASS if x > 6 else GLASS_L)
        p((5, y), INK)
        p((10, y), INK)
    for x in range(5, 11):
        p((x, 1), INK)
        p((x, 14), INK)
    for x in range(6, 10):
        p((x, 2), ALLOY)
        p((x, 3), ALLOY_D)
        p((x, 12), ALLOY)
        p((x, 13), ALLOY_D)
    for x in range(6, 10):
        p((x, 5), ORANGE)  # the label band
    return im


save(bench_top(), "textures/block/sample_bench_top.png")
save(sample(), "textures/item/sample.png")
write_json("models/block/sample_bench.json",
           {"parent": "minecraft:block/cube",
            "textures": {"particle": "mars:block/habitat_bench_side", "down": "mars:block/habitat_bench_side",
                         "up": "mars:block/sample_bench_top", "north": "mars:block/habitat_bench_front",
                         "south": "mars:block/habitat_bench_front", "east": "mars:block/habitat_bench_side",
                         "west": "mars:block/habitat_bench_side"}})
write_json("blockstates/sample_bench.json", {"variants": {"": {"model": "mars:block/sample_bench"}}})
write_json("models/item/sample_bench.json", {"parent": "mars:block/sample_bench"})
write_json("models/item/sample.json",
           {"parent": "minecraft:item/generated", "textures": {"layer0": "mars:item/sample"}})
