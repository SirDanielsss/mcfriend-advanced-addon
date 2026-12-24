#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""Pass 13: Box.squaredMagnitude(v) -> Boxes.squaredDistanceTo(box,v) shim;
ItemStack.damage(n,(LivingEntity)e,EquipmentSlot) -> damage(n, e.getRandom(), null).
Usage: python tools/port13.py"""
import os, re
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
COMMON = os.path.join(ROOT, "common", "src", "main", "java")
SQMAG = re.compile(r"((?:new Box\([^)]*\))|(?:[\w$]+))\.squaredMagnitude\(")
DMG = re.compile(r"\.damage\((\d+), \(LivingEntity\)([\w$.]+), EquipmentSlot\.[\w$]+\)")
ch = tot = 0
for dp, _d, fn in os.walk(COMMON):
    for n in fn:
        if n.endswith(".java"):
            p = os.path.join(dp, n); tot += 1
            t = open(p, encoding="utf-8").read(); o = t
            # box.squaredMagnitude(vec) -> Boxes.squaredDistanceTo(box, vec)
            t = SQMAG.sub(lambda m: "Boxes.squaredDistanceTo(" + m.group(1) + ", ", t)
            t = DMG.sub(lambda m: ".damage(" + m.group(1) + ", " + m.group(2) + ".getRandom(), null)", t)
            if "Boxes.squaredDistanceTo" in t and "import net.donila.friend.shim.Boxes;" not in t:
                ls = t.split("\n")
                for i, l in enumerate(ls):
                    if l.startswith("package "):
                        ls.insert(i + 1, "import net.donila.friend.shim.Boxes;"); break
                t = "\n".join(ls)
            if t != o:
                open(p, "w", encoding="utf-8", newline="\n").write(t); ch += 1
print(f"port13: {ch}/{tot} files changed")