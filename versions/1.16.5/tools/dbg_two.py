import re
import sys
from pathlib import Path

try:
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
except Exception:
    pass

wt = Path("forge/build/src8/net/donila/friend/entity/WalkerEntity.java").read_text(encoding="utf-8").splitlines()
print("=== WalkerEntity 3925-3960 (generated) ===")
for i in range(3924, min(len(wt), 3960)):
    print("%4d %s" % (i + 1, wt[i]))

print()
print("=== МУРЧИТ definition in common ===")
for p in Path("common/src/main/java").rglob("*.java"):
    for i, line in enumerate(p.read_text(encoding="utf-8").splitlines(), 1):
        if "МУРЧИТ" in line and ("=" in line) and ("static" in line or "String" in line):
            print("%s:%d %s" % (p.name, i, line.strip()))

print()
print("=== Lines 825-840 (generated) ===")
ln = Path("forge/build/src8/net/donila/friend/talk/Lines.java").read_text(encoding="utf-8").splitlines()
for i in range(824, min(len(ln), 840)):
    print("%4d %s" % (i + 1, ln[i]))
