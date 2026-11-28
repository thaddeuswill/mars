#!/usr/bin/env python3
"""Download the recommended optional mods for Mars Terraforming from Modrinth.

Usage:  python3 tools/install-recommended-mods.py [--minecraft-dir DIR] [--group visuals|helpers|navigation|all] [--dry-run]

Reads mods-recommended/manifest.json, asks the Modrinth API for each pinned version, downloads
the primary file, checks its sha512 against the API, and puts mods in <dir>/mods and shader
packs in <dir>/shaderpacks. It only downloads and verifies files; it never runs them.
Standard library only (Python 3.8+). Needs internet access to api.modrinth.com and cdn.modrinth.com.
"""
import argparse, hashlib, json, os, sys, urllib.parse, urllib.request

API = "https://api.modrinth.com/v2"
UA = "mars-terraforming-installer/1.0 (open-source classroom project)"


def get(url):
    req = urllib.request.Request(url, headers={"User-Agent": UA})
    with urllib.request.urlopen(req, timeout=60) as r:
        return r.read()


def default_dir():
    if sys.platform.startswith("win"):
        return os.path.join(os.environ.get("APPDATA", os.path.expanduser("~")), ".minecraft")
    if sys.platform == "darwin":
        return os.path.expanduser("~/Library/Application Support/minecraft")
    return os.path.expanduser("~/.minecraft")


def find_version(slug, number, mc, loader, kind):
    q = {"game_versions": json.dumps([mc])}
    if kind == "mod":
        q["loaders"] = json.dumps([loader])
    url = f"{API}/project/{slug}/version?" + urllib.parse.urlencode(q)
    for v in json.loads(get(url)):
        if v["version_number"] == number:
            return v
    raise SystemExit(f"Pinned version not found on Modrinth: {slug} {number}")


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--minecraft-dir", default=default_dir())
    ap.add_argument("--group", default="all", choices=["all", "visuals", "helpers", "navigation"])
    ap.add_argument("--dry-run", action="store_true")
    ap.add_argument("--manifest", default=os.path.join(os.path.dirname(__file__), "..", "mods-recommended", "manifest.json"))
    a = ap.parse_args()
    m = json.load(open(a.manifest, encoding="utf-8"))
    for it in m["items"]:
        if a.group != "all" and it["group"] != a.group:
            continue
        v = find_version(it["slug"], it["version_number"], m["minecraft"], m["loader"], it["kind"])
        f = next((x for x in v["files"] if x.get("primary")), v["files"][0])
        sub = "mods" if it["kind"] == "mod" else "shaderpacks"
        dest_dir = os.path.join(a.minecraft_dir, sub)
        dest = os.path.join(dest_dir, f["filename"])
        print(f"{it['slug']} {it['version_number']} -> {dest} ({f['size']} bytes)")
        if a.dry_run:
            continue
        os.makedirs(dest_dir, exist_ok=True)
        data = get(f["url"])
        if hashlib.sha512(data).hexdigest() != f["hashes"]["sha512"]:
            raise SystemExit(f"HASH MISMATCH for {f['filename']}; not saved.")
        with open(dest, "wb") as out:
            out.write(data)
        print("  ok, sha512 verified")
    print("Done. Start the NeoForge installation from the Launcher. Iris needs Sodium: both were installed together.")


if __name__ == "__main__":
    main()
