import sys
sys.path.insert(0, "tools")
import transpile_switch as T
from pathlib import Path
p = Path("forge/build/src8/net/donila/friend/item/ModItems.java")
s = p.read_text(encoding="utf-8")
res, npos, status = T.transform_at(s, 0)
print("first transform_at status:", status, "npos", npos)
# locate the switch near 'name(Move.Kind kind)'
idx = s.find("return switch")
print("has 'return switch':", idx)
if idx >= 0:
    m = T.SWITCH_RE.search(s, idx)
    par = T.find_matching(s, m.end()-1)
    rest = s[par+1:]
    import re
    bm = re.search(r"\{", rest)
    br = par+1+bm.start()
    end = T.find_matching(s, br)
    body = s[br+1:end]
    print("body head:", repr(body[:80]))
    print("arrow in body:", "->" in body)
    segs = T.split_cases(body)
    print("segments:", len(segs))
    for seg in segs[:3]:
        print("  seg:", repr(seg[:70]))
