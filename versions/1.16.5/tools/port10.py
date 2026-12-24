#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""Pass 10: Постройки.java StructureKeys/StructureTags -> StructureFeature (1.16.5).
ANCIENT_CITY/TRIAL_CHAMBERS cut (null). Usage: python tools/port10.py"""
import os, re
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
F = os.path.join(ROOT, "common", "src", "main", "java", "net", "donila", "friend", "task", "Постройки.java")
t = open(F, encoding="utf-8").read()
RULES = [
    (r"\(RegistryKey<Structure>\)StructureKeys\.STRONGHOLD", "StructureFeature.STRONGHOLD"),
    (r"\(RegistryKey<Structure>\)StructureKeys\.ANCIENT_CITY", "(StructureFeature<?>)null"),
    (r"\(RegistryKey<Structure>\)StructureKeys\.TRIAL_CHAMBERS", "(StructureFeature<?>)null"),
    (r"\(Tag<Structure>\)StructureTags\.MINESHAFT", "StructureFeature.MINESHAFT"),
    (r"\(Tag<Structure>\)StructureTags\.RUINED_PORTAL", "StructureFeature.RUINED_PORTAL"),
    (r"import net\.minecraft\.tag\.StructureTags;\n", ""),
    (r"import net\.minecraft\.world\.gen\.structure\.StructureKeys;\n", ""),
    (r"import net\.minecraft\.world\.gen\.structure\.Structure;\n", "import net.minecraft.world.gen.feature.StructureFeature;\n"),
]
for p, r in RULES:
    t = re.sub(p, r, t)
open(F, "w", encoding="utf-8", newline="\n").write(t)
print("port10: Постройки.java casts replaced")