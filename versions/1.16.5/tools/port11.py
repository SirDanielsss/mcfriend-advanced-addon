#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""Pass 11: tool tags -> instanceof (1.16.5 has no tool category tags);
ore-tag chains -> instanceof OreBlock. Usage: python tools/port11.py"""
import os, re
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
COMMON = os.path.join(ROOT, "common", "src", "main", "java")
TOOL = {"PICKAXES": "PickaxeItem", "AXES": "AxeItem", "SHOVELS": "ShovelItem", "HOES": "HoeItem"}
ORE_CHAIN = re.compile(r"state\.getBlock\(\)\.isIn\(BlockTags\.COAL_ORES\)(?:\s*\|\|\s*state\.getBlock\(\)\.isIn\(BlockTags\.[A-Z_]+_ORES\))+")
ch = tot = 0
for dp, _d, fn in os.walk(COMMON):
    for n in fn:
        if n.endswith(".java"):
            p = os.path.join(dp, n); tot += 1
            t = open(p, encoding="utf-8").read(); o = t
            for tag, cls in TOOL.items():
                t = t.replace(".isIn(ItemTags.%s)" % tag, " instanceof " + cls)
            t = ORE_CHAIN.sub("state.getBlock() instanceof OreBlock", t)
            for cls in TOOL.values():
                if (" instanceof " + cls) in t and ("import net.minecraft.item.%s;" % cls) not in t:
                    ls = t.split("\n")
                    for i, l in enumerate(ls):
                        if l.startswith("package "):
                            ls.insert(i + 1, "import net.minecraft.item.%s;" % cls); break
                    t = "\n".join(ls)
            if "instanceof OreBlock" in t and "import net.minecraft.block.OreBlock;" not in t:
                ls = t.split("\n")
                for i, l in enumerate(ls):
                    if l.startswith("package "):
                        ls.insert(i + 1, "import net.minecraft.block.OreBlock;"); break
                t = "\n".join(ls)
            if t != o:
                open(p, "w", encoding="utf-8", newline="\n").write(t); ch += 1
print(f"port11: {ch}/{tot} files changed")