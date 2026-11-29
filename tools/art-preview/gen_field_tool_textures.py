#!/usr/bin/env python3
"""PLACEHOLDER art for the rock hammer (item icon) and the assembly bench (block, item model).
Technical Lead, 2026-11-29 (audit D-1, D-2). Hand-scripted 16x16, ink outline, no green, no purple.
Add-only: never overwrites an existing PNG or JSON, so the Lead Artist's real art stays. The Artist
replaces the PNGs (same names). Run: python3 -I tools/art-preview/gen_field_tool_textures.py"""
import json
import os
from PIL import Image

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..", "pack", "assets", "mars")


def hx(s):
    return tuple(int(s[i:i + 2], 16) for i in (1, 3, 5)) + (255,)


INK, ALLOY, ALLOY_L, ALLOY_D = hx("#2A2420"), hx("#7E8790"), hx("#A8B0B7"), hx("#59616A")
RUST, RUST_D = hx("#9A5B3C"), hx("#6E3F28")
ORANGE, ORANGE_D = hx("#E69F00"), hx("#B37400")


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


def hammer():
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    p = im.putpixel
    # haft: diagonal from lower left to upper right, iron grey
    for i in range(10):
        x, y = 2 + i, 13 - i
        p((x, y), ALLOY)
        p((x, y + 1), INK)
        p((x - 1, y), INK)
    # head: block at the top right, with a flat face and a pick end
    for x in range(8, 15):
        for y in range(1, 6):
            p((x, y), ALLOY_L if y < 3 else ALLOY_D)
    for x in range(7, 16):
        p((x, 0), INK)
        p((x, 6), INK)
    for y in range(1, 6):
        p((7, y), INK)
        p((15, y), INK)
    p((14, 2), RUST)
    p((13, 4), RUST_D)
    return im


def bench_top():
    im = Image.new("RGBA", (16, 16), ALLOY)
    p = im.putpixel
    for i in range(16):
        for e in (0, 15):
            p((i, e), INK)
            p((e, i), INK)
    for x in range(2, 14):
        for y in range(2, 14):
            p((x, y), ALLOY_L if (x + y) % 5 else ALLOY)
    for x in range(3, 8):
        p((x, 4), ORANGE)
        p((x, 5), ORANGE_D)
    p((11, 10), RUST)
    p((12, 11), RUST_D)
    return im


def bench_side():
    im = Image.new("RGBA", (16, 16), ALLOY_D)
    p = im.putpixel
    for i in range(16):
        for e in (0, 15):
            p((i, e), INK)
            p((e, i), INK)
    for x in range(1, 15):
        for y in range(1, 5):
            p((x, y), ALLOY_L)
        p((x, 5), INK)
    for x in range(3, 13):
        for y in range(8, 13):
            p((x, y), ALLOY)
        p((x, 7), INK)
        p((x, 13), INK)
    for y in range(8, 13):
        p((3, y), INK)
        p((12, y), INK)
    p((10, 10), ORANGE)
    return im


save(hammer(), "textures/item/rock_hammer.png")
save(bench_top(), "textures/block/assembly_bench_top.png")
save(bench_side(), "textures/block/assembly_bench_side.png")
write_json("models/item/rock_hammer.json",
           {"parent": "minecraft:item/handheld", "textures": {"layer0": "mars:item/rock_hammer"}})
write_json("models/block/assembly_bench.json",
           {"parent": "minecraft:block/cube_bottom_top",
            "textures": {"top": "mars:block/assembly_bench_top", "bottom": "mars:block/assembly_bench_side",
                         "side": "mars:block/assembly_bench_side"}})
write_json("blockstates/assembly_bench.json", {"variants": {"": {"model": "mars:block/assembly_bench"}}})
write_json("models/item/assembly_bench.json", {"parent": "mars:block/assembly_bench"})
