#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""Pass 9: POI 1.21 -> 1.16.5. matchesKey(HOME) -> == PointOfInterestType.HOME;
getNearestPosition(typePred,posPred,pos,r,status).orElse(null) -> Poi.nearest(world,...).
Usage: python tools/port9.py"""
import os, re
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
COMMON = os.path.join(ROOT, "common", "src", "main", "java")
RULES = [
    (r"import net\.minecraft\.world\.poi\.PointOfInterestTypes;", "import net.minecraft.world.poi.PointOfInterestType;"),
    (r"(\w+)\.matchesKey\(PointOfInterestTypes\.HOME\)", r"\1 == PointOfInterestType.HOME"),
    (r"мир\.getPointOfInterestStorage\(\)\.getNearestPosition\((.*)\)\.orElse\(null\)", r"Poi.nearest(мир, \1)"),
]
ch = tot = 0
for dp, _d, fn in os.walk(COMMON):
    for n in fn:
        if n.endswith(".java"):
            p = os.path.join(dp, n); tot += 1
            t = open(p, encoding="utf-8").read(); o = t
            for pat, rep in RULES: t = re.sub(pat, rep, t)
            if "Poi.nearest(" in t and "import net.donila.friend.shim.Poi;" not in t:
                ls = t.split("\n")
                for i, l in enumerate(ls):
                    if l.startswith("package "):
                        ls.insert(i + 1, "import net.donila.friend.shim.Poi;"); break
                t = "\n".join(ls)
            if t != o:
                open(p, "w", encoding="utf-8", newline="\n").write(t); ch += 1
print(f"port9: {ch}/{tot} files changed")