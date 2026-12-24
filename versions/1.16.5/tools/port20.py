#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""Pass 20: enchantment RegistryKey casts removed; ore tags -> 1.16.5 blocks;
ItemTags.SWORDS -> SwordItem; DoorBlock.setOpen drops Entity arg; ArmorMaterial
RegistryEntry -> ArmorMaterial; RAW_IRON/RAW_GOLD -> IRON_ORE/GOLD_ORE analog.
Usage: python tools/port20.py"""
import os, re
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
COMMON = os.path.join(ROOT, "common", "src", "main", "java")
ORE = {"COAL_ORES": "COAL_ORE", "IRON_ORES": "IRON_ORE", "REDSTONE_ORES": "REDSTONE_ORE",
       "LAPIS_ORES": "LAPIS_ORE", "DIAMOND_ORES": "DIAMOND_ORE", "EMERALD_ORES": "EMERALD_ORE",
       "GOLD_ORES": "GOLD_ORE"}
ch = tot = 0
for dp, _d, fn in os.walk(COMMON):
    for n in fn:
        if n.endswith(".java"):
            p = os.path.join(dp, n); tot += 1
            t = open(p, encoding="utf-8").read(); o = t
            t = t.replace("(RegistryKey<Enchantment>)", "")
            for tag, blk in ORE.items():
                t = re.sub(r"([\w$.]+)\.isIn\(BlockTags\." + tag + r"\)", r"\1 == Blocks." + blk, t)
            t = re.sub(r"([\w$.]+)\.isIn\(BlockTags\.COPPER_ORES\)", "false", t)
            t = re.sub(r"([\w$.]+)\.isIn\(ItemTags\.SWORDS\)", r"\1 instanceof SwordItem", t)
            t = re.sub(r"\.setOpen\(\(Entity\)[\w$.]+, ", ".setOpen(", t)
            t = t.replace("RegistryEntry материал = ", "ArmorMaterial материал = ")
            t = t.replace("Items.RAW_IRON", "Items.IRON_ORE").replace("Items.RAW_GOLD", "Items.GOLD_ORE")
            if "EnchantmentHelper.getLevel" in t and "import net.minecraft.enchantment.EnchantmentHelper;" not in t:
                ls = t.split("\n")
                for i, l in enumerate(ls):
                    if l.startswith("package "):
                        ls.insert(i + 1, "import net.minecraft.enchantment.EnchantmentHelper;"); break
                t = "\n".join(ls)
            if "instanceof SwordItem" in t and "import net.minecraft.item.SwordItem;" not in t:
                ls = t.split("\n")
                for i, l in enumerate(ls):
                    if l.startswith("package "):
                        ls.insert(i + 1, "import net.minecraft.item.SwordItem;"); break
                t = "\n".join(ls)
            if t != o:
                open(p, "w", encoding="utf-8", newline="\n").write(t); ch += 1
print(f"port20: {ch}/{tot} files changed")