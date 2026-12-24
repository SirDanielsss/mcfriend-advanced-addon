import json
import sys
from pathlib import Path

try:
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
except Exception:
    pass

data = json.loads(Path("forge/build/mcfriend.refmap.json").read_text(encoding="utf-8"))
maps = data["mappings"]
biome = maps.get("net/minecraft/world/biome/Biome") or {}
print("Biome members:", len(biome))
hits = {k: v for k, v in biome.items() if "recip" in k.lower() or "Precip" in k}
print("precipitation-ish:", hits)
print("some keys:", list(biome.keys())[:12])

# where does getPrecipitation appear at all?
for cls, members in maps.items():
    for k, v in members.items():
        if "getPrecipitation" in k:
            print("found:", cls, k, "->", v)
