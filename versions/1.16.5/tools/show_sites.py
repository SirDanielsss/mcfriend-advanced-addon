import sys
from pathlib import Path

try:
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
except Exception:
    pass

sites = [
    ("forge/build/src8/net/donila/friend/okno/ЧастицыОкну.java", 44, 56),
    ("forge/build/src8/net/donila/friend/okno/КуклаБори.java", 120, 130),
    ("forge/build/src8/net/donila/friend/okno/МирВокругБори.java", 238, 250),
    ("forge/build/src8/net/donila/friend/okno/ОкноБориСущества.java", 104, 112),
    ("forge/build/src8/net/donila/friend/okno/ОкноБориСущества.java", 140, 152),
    ("forge/build/src8/net/donila/friend/client/skills/SkillHover.java", 558, 568),
    ("forge/build/src8/net/donila/friend/place/Book.java", 183, 192),
]

for path, lo, hi in sites:
    p = Path(path)
    print("=" * 70)
    print(p.name, lo, "-", hi)
    lines = p.read_text(encoding="utf-8").splitlines()
    for i in range(max(0, lo - 1), min(len(lines), hi)):
        print("%4d %s" % (i + 1, lines[i]))
