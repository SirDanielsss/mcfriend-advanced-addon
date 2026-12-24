#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""Pass 24: ItemStack.isIn(ItemTags) -> getItem().isIn; ShapeContext.of(e) -> e (RaycastContext
1.16.5 takes Entity); takeKnockback first arg float.
Usage: python tools/port24.py"""
import os, re
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
COMMON = os.path.join(ROOT, "common", "src", "main", "java")
ISIN = re.compile(r"([\w$.]+(?:\([^()]*\))?)\.isIn\(ItemTags\.")
ch = tot = 0
for dp, _d, fn in os.walk(COMMON):
    for n in fn:
        if n.endswith(".java"):
            p = os.path.join(dp, n); tot += 1
            t = open(p, encoding="utf-8").read(); o = t
            t = ISIN.sub(lambda m: m.group(1) + ".getItem().isIn(ItemTags.", t)
            t = re.sub(r"ShapeContext\.of\(([^)]*)\)", r"\1", t)
            t = re.sub(r"takeKnockback\((\d+\.\d+),", r"takeKnockback(\1f,", t)
            t = t.replace("takeKnockback(strength,", "takeKnockback((float)strength,")
            t = re.sub(r"import net\.minecraft\.world\.ShapeContext;\n", "", t)
            if t != o:
                open(p, "w", encoding="utf-8", newline="\n").write(t); ch += 1
print(f"port24: {ch}/{tot} files changed")