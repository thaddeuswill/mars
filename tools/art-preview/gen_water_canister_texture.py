#!/usr/bin/env python3
"""PLACEHOLDER art for the 20 L water canister (docs/design/water-station-plan.md 2.4, slice W1).
Technical Lead, 2026-12-01. Hand-scripted 16x16, ink outline, no green, no purple. Add-only: never
overwrites an existing PNG or JSON, so the Lead Artist's real art stays. Same colors as
gen_survey_kit_textures.py. The Artist replaces the PNG (same name).
Run: python3 -I tools/art-preview/gen_water_canister_texture.py"""
import json
import os
from PIL import Image

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..", "pack", "assets", "mars")


def hx(s):
    return tuple(int(s[i:i + 2], 16) for i in (1, 3, 5)) + (255,)


INK, ALLOY, ALLOY_L, ALLOY_D = hx("#2A2420"), hx("#7E8790"), hx("#A8B0B7"), hx("#59616A")
ORANGE, ORANGE_D, ICE = hx("#E69F00"), hx("#B37400"), hx("#D5E3EA")


def canister():
    """A squat sealed drum with a handle, an ice-white window and an orange label band."""
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    p = im.putpixel
    for y in range(3, 15):  # body
        for x in range(3, 13):
            p((x, y), ALLOY_L if x < 6 else (ALLOY_D if x > 10 else ALLOY))
        p((2, y), INK)
        p((13, y), INK)
    for x in range(2, 14):
        p((x, 2), INK)
        p((x, 15), INK)
    for x in range(5, 11):  # carry handle
        p((x, 0), INK)
    p((5, 1), INK)
    p((10, 1), INK)
    for x in range(6, 10):  # ice-white window
        for y in range(5, 8):
            p((x, y), ICE)
    for x in range(3, 13):  # label band
        p((x, 10), ORANGE)
        p((x, 11), ORANGE_D)
    return im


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
    with open(path, "w") as f:
        json.dump(obj, f, indent=2)
        f.write("\n")
    print("wrote", rel)


save(canister(), "textures/item/water_canister.png")
write_json("models/item/water_canister.json",
           {"parent": "minecraft:item/generated", "textures": {"layer0": "mars:item/water_canister"}})
