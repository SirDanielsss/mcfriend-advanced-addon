import re
import sys
from pathlib import Path

try:
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
except Exception:
    pass

root = Path("forge/build/src8")

print("=== remaining instanceof pattern variables ===")
pat = re.compile(r"instanceof\s+([A-Za-zА-Яа-я_][\wА-Яа-я.]*)\s+([a-zA-ZА-Яа-я_][\wА-Яа-я]*)\s*(?=[^.\w])")
for p in root.rglob("*.java"):
    for i, line in enumerate(p.read_text(encoding="utf-8").splitlines(), 1):
        if "instanceof" not in line:
            continue
        for m in pat.finditer(line):
            typ, name = m.group(1), m.group(2)
            if typ in ("class", "final", "var"):
                continue
            print("%s:%d  %s" % (p.name, i, line.strip()))

print()
print("=== Lines switch context ===")
lp = root / "net/donila/friend/talk/Lines.java"
text = lp.read_text(encoding="utf-8")
i = text.find("switch (условие")
print("found at", i)
if i >= 0:
    print(repr(text[max(0, i - 80):i + 120]))
