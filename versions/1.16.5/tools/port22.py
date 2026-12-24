#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""Pass 22: AbstractHorseEntity->HorseBaseEntity; HUMANOID_ARMOR->ARMOR;
BlockState.blocksMovement()->getMaterial().blocksMovement(); WARDEN cut;
BlockPos.withY->new BlockPos; Burrow toShortString receiver.
Usage: python tools/port22.py"""
import os, re
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
COMMON = os.path.join(ROOT, "common", "src", "main", "java")
ch = tot = 0
for dp, _d, fn in os.walk(COMMON):
    for n in fn:
        if n.endswith(".java"):
            p = os.path.join(dp, n); tot += 1
            t = open(p, encoding="utf-8").read(); o = t
            t = t.replace("AbstractHorseEntity", "HorseBaseEntity")
            t = t.replace("EquipmentSlot.Type.HUMANOID_ARMOR", "EquipmentSlot.Type.ARMOR")
            t = t.replace("блок.blocksMovement()", "блок.getMaterial().blocksMovement()")
            t = re.sub(r"[\w$.]+\.getType\(\) == EntityType\.WARDEN", "false", t)
            t = re.sub(r"([\w$.]+)\.withY\(([\w$.]+)\)", r"new BlockPos(\1.getX(), \2, \1.getZ())", t)
            if n == "Burrow.java":
                t = t.replace("+ toShortString()", "+ this.стоять.toShortString()")
            if "new BlockPos(" in t and "import net.minecraft.util.math.BlockPos;" not in t:
                ls = t.split("\n")
                for i, l in enumerate(ls):
                    if l.startswith("package "):
                        ls.insert(i + 1, "import net.minecraft.util.math.BlockPos;"); break
                t = "\n".join(ls)
            if t != o:
                open(p, "w", encoding="utf-8", newline="\n").write(t); ch += 1
print(f"port22: {ch}/{tot} files changed")