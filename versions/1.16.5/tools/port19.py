#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""Pass 19: DataComponentTypes.FOOD -> 1.16.5 Item.isFood()/getFoodComponent();
FoodComponent import component.type -> item; drop DataComponentTypes import.
Usage: python tools/port19.py"""
import os, re
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
COMMON = os.path.join(ROOT, "common", "src", "main", "java")
CONTAINS = re.compile(r"([\w$.]+)\.contains\(DataComponentTypes\.FOOD\)")
GET_CAST = re.compile(r"\(FoodComponent\)([\w$.]+)\.get\(DataComponentTypes\.FOOD\)")
GET = re.compile(r"([\w$.]+)\.get\(DataComponentTypes\.FOOD\)")
ch = tot = 0
for dp, _d, fn in os.walk(COMMON):
    for n in fn:
        if n.endswith(".java"):
            p = os.path.join(dp, n); tot += 1
            t = open(p, encoding="utf-8").read(); o = t
            t = CONTAINS.sub(r"\1.getItem().isFood()", t)
            t = GET_CAST.sub(r"\1.getItem().getFoodComponent()", t)
            t = GET.sub(r"\1.getItem().getFoodComponent()", t)
            t = t.replace("import net.minecraft.component.type.FoodComponent;", "import net.minecraft.item.FoodComponent;")
            t = re.sub(r"import net\.minecraft\.component\.DataComponentTypes;\n", "", t)
            if t != o:
                open(p, "w", encoding="utf-8", newline="\n").write(t); ch += 1
print(f"port19: {ch}/{tot} files changed")