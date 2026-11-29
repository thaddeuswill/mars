#!/usr/bin/env python3
"""PLACEHOLDER art for the survey kit (build spec section 2): sampling scoop and sample tube icons,
and the Field locker (a recolored stowage crate with an orange band). Technical Lead, 2026-11-29.
Hand-scripted 16x16, ink outline, no green, no purple. Add-only: never overwrites an existing PNG or
JSON, so the Lead Artist's real art stays. The Artist replaces the PNGs (same names).
Run: python3 -I tools/art-preview/gen_survey_kit_textures.py"""
import json
import os
from PIL import Image

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..", "pack", "assets", "mars")


def hx(s):
    return tuple(int(s[i:i + 2], 16) for i in (1, 3, 5)) + (255,)


INK, ALLOY, ALLOY_L, ALLOY_D = hx("#2A2420"), hx("#7E8790"), hx("#A8B0B7"), hx("#59616A")
RUST, ORANGE, ORANGE_D = hx("#9A5B3C"), hx("#E69F00"), hx("#B37400")
GLASS, GLASS_L = hx("#9FB8C4"), hx("#D5E3EA")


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


def scoop():
    """A trowel-head scoop on a short handle, diagonal."""
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    p = im.putpixel
    for i in range(7):  # handle, lower left to the middle
        x, y = 2 + i, 13 - i
        p((x, y), ORANGE)
        p((x, y + 1), INK)
        p((x - 1, y), INK)
    for x in range(8, 15):  # scoop bowl, upper right
        for y in range(2, 8):
            if (x - 8) + (7 - y) < 9:
                p((x, y), ALLOY_L if y < 5 else ALLOY_D)
    for x in range(7, 16):
        p((x, 1), INK)
    for y in range(2, 9):
        p((15, y), INK)
    for x in range(8, 15):
        p((x, 8), INK)
    p((12, 4), RUST)
    return im


def tube():
    """A sealed sample tube: clear body, alloy caps."""
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    p = im.putpixel
    for y in range(2, 14):
        for x in range(6, 10):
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
        p((x, 7), ORANGE)  # the label band
        p((x, 8), ORANGE_D)
    return im


def recolor_crate(name):
    """Copy a stowage crate face and paint a safety-orange band across it."""
    src = os.path.join(ROOT, "textures", "block", name)
    im = Image.open(src).convert("RGBA")
    p = im.putpixel
    w, h = im.size
    for x in range(w):
        for y in range(h // 2 - 2, h // 2 + 1):
            p((x, y), ORANGE if y < h // 2 else ORANGE_D)
    return im


save(scoop(), "textures/item/sample_scoop.png")
save(tube(), "textures/item/sample_tube.png")
write_json("models/item/sample_scoop.json",
           {"parent": "minecraft:item/handheld", "textures": {"layer0": "mars:item/sample_scoop"}})
write_json("models/item/sample_tube.json",
           {"parent": "minecraft:item/generated", "textures": {"layer0": "mars:item/sample_tube"}})
for face in ("side", "front"):
    save(recolor_crate("stowage_crate_%s.png" % face), "textures/block/field_locker_%s.png" % face)
write_json("models/block/field_locker.json",
           {"parent": "mars:block/stowage_crate",
            "textures": {"particle": "mars:block/field_locker_side", "side": "mars:block/field_locker_side",
                         "front": "mars:block/field_locker_front"}})
variants = {}
for facing, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
    v = {"model": "mars:block/field_locker"}
    if y:
        v["y"] = y
    variants["facing=" + facing] = v
write_json("blockstates/field_locker.json", {"variants": variants})
write_json("models/item/field_locker.json", {"parent": "mars:block/field_locker"})
