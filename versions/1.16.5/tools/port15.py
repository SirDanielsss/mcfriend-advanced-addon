#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""Pass 15: cut emitGameEvent (1.16.5 no game events); GENERIC_STEP_HEIGHT -> stepHeight field.
Usage: python tools/port15.py"""
import os, re
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
COMMON = os.path.join(ROOT, "common", "src", "main", "java")
EVENT = re.compile(r"[\w$]+\.emitGameEvent\([^;]*\);")
ch = tot = 0
for dp, _d, fn in os.walk(COMMON):
    for n in fn:
        if n.endswith(".java"):
            p = os.path.join(dp, n); tot += 1
            t = open(p, encoding="utf-8").read(); o = t
            t = EVENT.sub("/* 1.16.5: emitGameEvent вырезан (game events нет) */;", t)
            t = t.replace(".add(EntityAttributes.GENERIC_STEP_HEIGHT, 0.6)", "")
            t = re.sub(r"getAttributeValue\(EntityAttributes\.GENERIC_STEP_HEIGHT\)", "stepHeight", t)
            if t != o:
                open(p, "w", encoding="utf-8", newline="\n").write(t); ch += 1
print(f"port15: {ch}/{tot} files changed")