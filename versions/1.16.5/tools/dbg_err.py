import re
import sys
from pathlib import Path

try:
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
except Exception:
    pass

log = Path(sys.argv[1] if len(sys.argv) > 1 else "forge/build/common8/javac8p.log")
lines = log.read_text(encoding="utf-8", errors="replace").splitlines()
shown = 0
i = 0
while i < len(lines) and shown < 6:
    line = lines[i]
    if "error:" in line:
        print("-" * 70)
        for j in range(i, min(len(lines), i + 4)):
            print("   ", lines[j])
        shown += 1
        i += 4
        continue
    i += 1
