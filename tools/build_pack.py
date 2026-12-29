"""python -I tools/build_pack.py <instance dir>  -> download/ElementalCodex-<ver>.mrpack and MODS.md

Mods hosted on Modrinth are referenced by URL and hash (nothing is re-uploaded). Everything else is listed in
MODS.md for manual download. Only configs, quests, datapacks and this pack's own mod go into overrides/."""
import hashlib, json, re, sys, zipfile, tomllib, urllib.request, urllib.parse
from pathlib import Path
R = Path(__file__).resolve().parents[1]; G = Path(sys.argv[1]); VER = "2.0.0"
SKIP = re.compile(r"(^config/jei/(world|server)/|^config/(ali|aci)/|\.bak|\.old$|/server_profiles/|resourceful-config-web\.json|^config/voicechat/(username-cache\.json|player-volumes\.properties|category-volumes\.properties))", re.I)
OWN = "zzz_raka*.jar"   # this pack's quest UI mod and small local fixes
SHADERS = ("ComplementaryReimagined_r5.10.1.zip", "Solas Shader V3.10.zip")

def clean(rel, data):
    """Drops the builder's own machine settings: audio device names, and a voice chat he had switched off."""
    if rel != "config/voicechat/voicechat-client.properties": return data
    for key, value in ((b"microphone", b""), (b"speaker", b""), (b"muted", b"true"), (b"disabled", b"false")):
        data = re.sub(rb"(?m)^" + key + rb"=[^\r\n]*", key + b"=" + value, data)
    return data

def api(url, body=None):
    q = urllib.request.Request("https://api.modrinth.com/v2/" + url, data=json.dumps(body).encode() if body else None,
                               headers={"User-Agent": "modpack-manifest/1.0", "Content-Type": "application/json"})
    return json.load(urllib.request.urlopen(q, timeout=60))

def local_name(p):
    if p.suffix != ".jar": return p.stem, None
    z = zipfile.ZipFile(p); t = "META-INF/neoforge.mods.toml"
    if t not in z.namelist(): return p.stem, None
    try: d = tomllib.loads(z.read(t).decode("utf8", "replace"))
    except Exception: return p.stem, None
    n = (d.get("mods") or [{}])[0].get("displayName", p.stem)
    if n.endswith(" mod") or n.startswith(("cupboard", "lootintegrations-")): n = re.split(r"-\d", p.stem)[0].replace("_", " ").title()
    return n, d.get("license")

opts = (G / "options.txt").read_text(encoding="utf8")
packs = [x[5:] for x in json.loads(re.search(r"(?m)^resourcePacks:(.*)$", opts)[1]) if x.startswith("file/")]
files = [p for p in sorted((G / "mods").glob("*.jar")) if not p.match(OWN)]
files += [G / "resourcepacks" / x for x in packs] + [G / "shaderpacks" / x for x in SHADERS]
H = {hashlib.sha1(p.read_bytes()).hexdigest(): p for p in files}
found = api("version_files", {"hashes": list(H), "algorithm": "sha1"})
ids = sorted({v["project_id"] for v in found.values()})
proj = {p["id"]: p for p in api("projects?ids=" + urllib.parse.quote(json.dumps(ids)))}

entries, listed, manual = [], {"mods": [], "resourcepacks": [], "shaderpacks": []}, []
for sha1, p in H.items():
    rel, data = p.relative_to(G).as_posix(), p.read_bytes(); kind = p.parent.name
    if sha1 in found:
        v = found[sha1]; f = next(f for f in v["files"] if f["hashes"]["sha1"] == sha1); pr = proj[v["project_id"]]
        entries.append({"path": rel, "hashes": {"sha1": sha1, "sha512": hashlib.sha512(data).hexdigest()},
                        "downloads": [f["url"]], "fileSize": len(data)})
        listed[kind].append((pr["title"], f"https://modrinth.com/project/{pr['slug']}", pr["license"]["id"].replace("LicenseRef-", ""), p.name))
    else:
        name, lic = local_name(p)
        cls = "mc-mods" if kind == "mods" else "texture-packs"
        url = f"https://www.curseforge.com/minecraft/search?class={cls}&search=" + urllib.parse.quote(name)
        manual.append((name, url, lic or "see project page", p.name, kind))

index = {"formatVersion": 1, "game": "minecraft", "versionId": VER, "name": "Elemental Codex",
         "summary": "A story-driven RPG questline through four elemental emperors.",
         "files": entries, "dependencies": {"minecraft": "1.21.1", "neoforge": "21.1.268"}}
out = R / f"download/ElementalCodex-{VER}.mrpack"; out.parent.mkdir(exist_ok=True)
with zipfile.ZipFile(out, "w", zipfile.ZIP_DEFLATED, compresslevel=9) as z:
    z.writestr("modrinth.index.json", json.dumps(index, indent=1))
    for d in ("config", "defaultconfigs", "moonlight-global-datapacks"):
        for p in sorted((G / d).rglob("*")):
            rel = p.relative_to(G).as_posix()
            if p.is_file() and not SKIP.search(rel): z.writestr("overrides/" + rel, clean(rel, p.read_bytes()))
    for p in sorted((G / "mods").glob(OWN)):
        z.write(p, "overrides/mods/" + p.name)
    z.writestr("overrides/options.txt", re.sub(r"(?m)^lastServer:.*$", "lastServer:", opts))

def table(rows): return ["| Name | License | File |", "|---|---|---|"] + [f"| [{n}]({u}) | {l} | `{f}` |" for n, u, l, f, *_ in sorted(rows, key=lambda r: r[0].lower())]
md = ["# Contents of Elemental Codex " + VER, "",
      "All credit for these mods and packs goes to their authors. Nothing below is re-hosted in this repository.", "",
      f"## Add these {len(manual)} by hand", "",
      "They are not on Modrinth, so a `.mrpack` cannot fetch them. Download the **exact file name** and put it in the instance's "
      "`mods/` (or `resourcepacks/`) folder. **FTB Quests, FTB Library and FTB Teams are required** for the story.", ""]
md += table(manual)
for k, t in (("mods", "Mods downloaded automatically"), ("resourcepacks", "Resource packs"), ("shaderpacks", "Shader packs")):
    md += ["", f"## {t} ({len(listed[k])})", ""] + table(listed[k])
(R / "MODS.md").write_text("\n".join(md) + "\n", encoding="utf8")
print("auto", len(entries), "manual", len(manual), "mrpack KB", out.stat().st_size // 1024)
