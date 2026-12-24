import re
import sys
from pathlib import Path

sys.path.insert(0, "tools")
import transpile_switch as T

p = Path("common/src/main/java/net/donila/friend/item/ModItems.java")
s = p.read_text(encoding="utf-8")
m = T.SWITCH_RE.search(s)
while m:
    par = T.find_matching(s, m.end() - 1)
    rest = s[par + 1:]
    bm = re.search(r"\{", rest)
    br = par + 1 + bm.start()
    end = T.find_matching(s, br)
    body = s[br + 1:end]
    if "->" in body:
        segs = T.split_cases(body)
        print("switch at char", m.start(), "body-len", len(body), "segments", len(segs))
        for seg in segs[:4]:
            print("   seg:", ascii(seg[:70]))
            print("   arrow:", T.case_is_arrow(seg))
        break
    m = T.SWITCH_RE.search(s, end + 1)
