#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""Pass 16: ItemEntity.getOwner() (1.21 Entity) -> ItemOwner.of(item) shim (1.16.5 UUID).
Only item-handling files; TntEntity/Projectile getOwner() (Boom/Fight) left intact.
Usage: python tools/port16.py"""
import os, re
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
COMMON = os.path.join(ROOT, "common", "src", "main", "java", "net", "donila", "friend")
FILES = ["drop/Drops.java", "task/Инвентарь.java", "task/Броски.java", "task/ЗаСаженцами.java",
         "task/Инструменты.java", "task/Лишнее.java", "task/ПодЗемлёй.java", "task/Поесть.java",
         "task/ДержитРыбу.java", "talk/TalkAction.java", "entity/BoryaEntity.java", "entity/WalkerEntity.java"]
PAT = re.compile(r"([\w$.]+)\.getOwner\(\)")
ch = 0
for rel in FILES:
    p = os.path.join(COMMON, rel.replace("/", os.sep))
    if not os.path.exists(p):
        print("missing", rel); continue
    t = open(p, encoding="utf-8").read(); o = t
    t = PAT.sub(r"ItemOwner.of(\1)", t)
    if "ItemOwner.of" in t and "import net.donila.friend.shim.ItemOwner;" not in t:
        ls = t.split("\n")
        for i, l in enumerate(ls):
            if l.startswith("package "):
                ls.insert(i + 1, "import net.donila.friend.shim.ItemOwner;"); break
        t = "\n".join(ls)
    if t != o:
        open(p, "w", encoding="utf-8", newline="\n").write(t); ch += 1
print(f"port16: {ch} files changed")