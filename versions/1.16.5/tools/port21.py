#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""Pass 21: getDamageSources().mobAttack/starve -> DamageSource.mob/STARVE;
getChunkPos() -> new ChunkPos(getBlockPos()); berry AGE negation fix.
Usage: python tools/port21.py"""
import os, re
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
COMMON = os.path.join(ROOT, "common", "src", "main", "java")
ch = tot = 0
for dp, _d, fn in os.walk(COMMON):
    for n in fn:
        if n.endswith(".java"):
            p = os.path.join(dp, n); tot += 1
            t = open(p, encoding="utf-8").read(); o = t
            t = re.sub(r"[\w$.]+\.getDamageSources\(\)\.mobAttack\(", "DamageSource.mob(", t)
            t = re.sub(r"[\w$.]+\.getDamageSources\(\)\.starve\(\)", "DamageSource.STARVE", t)
            t = re.sub(r"([\w$.]+)\.getChunkPos\(\)", r"new ChunkPos(\1.getBlockPos())", t)
            t = t.replace("!что.get(SweetBerryBushBlock.AGE) >= 2", "что.get(SweetBerryBushBlock.AGE) < 2")
            if "DamageSource.mob(" in t and "import net.minecraft.entity.damage.DamageSource;" not in t:
                ls = t.split("\n")
                for i, l in enumerate(ls):
                    if l.startswith("package "):
                        ls.insert(i + 1, "import net.minecraft.entity.damage.DamageSource;"); break
                t = "\n".join(ls)
            if "new ChunkPos(" in t and "import net.minecraft.util.math.ChunkPos;" not in t:
                ls = t.split("\n")
                for i, l in enumerate(ls):
                    if l.startswith("package "):
                        ls.insert(i + 1, "import net.minecraft.util.math.ChunkPos;"); break
                t = "\n".join(ls)
            if t != o:
                open(p, "w", encoding="utf-8", newline="\n").write(t); ch += 1
print(f"port21: {ch}/{tot} files changed")