import re
import sys
from pathlib import Path

try:
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
except Exception:
    pass

log = Path("forge/build/common8/javac8h.log")
text = log.read_text(encoding="utf-8", errors="replace")
sites = []
for m in re.finditer(r"([A-Za-z]:[^\n:]+\.java):(\d+): error: ([^\n]*)", text):
    sites.append((m.group(1), int(m.group(2)), m.group(3).strip()))

seen = set()
for path, line, msg in sites:
    key = (path, line)
    if key in seen:
        continue
    seen.add(key)
    p = Path(path)
    print("=" * 70)
    print(p.name, "line", line, "->", msg)
    if not p.exists():
        print("  (missing)")
        continue
    lines = p.read_text(encoding="utf-8", errors="replace").splitlines()
    lo = max(0, line - 8)
    hi = min(len(lines), line + 6)
    for i in range(lo, hi):
        mark = ">>" if i + 1 == line else "  "
        print("%s %4d %s" % (mark, i + 1, lines[i]))
