#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""Pass 7: EntityPose negation, Cyrillic-aware enum switch labels. Idempotent.
Usage: python tools/port7.py"""
import os, re
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
COMMON = os.path.join(ROOT, "common", "src", "main", "java")
POSE = re.compile(r"!((?:[\w$]+\.)*[\w$]+(?:\(\))?)\.getPose\(\) == ([\w$.]+)")
def fix_case(line):
    m = re.match(r"(\s*case\s+)(.*?)(\s*->.*|\s*:.*)$", line)
    if m:
        labels = re.sub(r"\b(?:[A-Za-z_$][\w$]*\.)+([A-Za-z_$][\w$]*)\b", r"\1", m.group(2))
        line = m.group(1) + labels + m.group(3)
    return line
ch = tot = 0
for dp, _d, fn in os.walk(COMMON):
    for n in fn:
        if n.endswith(".java"):
            p = os.path.join(dp, n); tot += 1
            t = open(p, encoding="utf-8").read(); o = t
            t = POSE.sub(r"\1.getPose() != \2", t)
            t = "\n".join(fix_case(l) for l in t.split("\n"))
            if t != o:
                open(p, "w", encoding="utf-8", newline="\n").write(t); ch += 1
print(f"port7: {ch}/{tot} files changed")