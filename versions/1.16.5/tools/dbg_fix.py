import sys
from pathlib import Path

sys.path.insert(0, "tools")
import transpile_switch as T

p = Path("forge/build/src8/net/donila/friend/talk/Lines.java")
text = p.read_text(encoding="utf-8")
prefix = "if (да = (switch (условие = iterator.next()) {"
idx = text.find(prefix)
print("prefix idx:", idx)
sw = text.index("switch (", idx)
print("sw:", sw)
par = T.find_matching(text, sw + len("switch "))
print("par:", par, repr(text[par:par + 5]))
brace = text.index("{", par)
print("brace:", brace)
end = T.find_matching(text, brace)
print("end:", end)
body = text[brace + 1:end]
tail = text[end + 1:]
print("tail head:", repr(tail[:20]))
m = tail.lstrip()
print("startswith )){:", m.startswith(")) {"))
segs = T.split_cases(body)
print("segments:", len(segs))
for s in segs:
    ai = T.arrow_index(s)
    print("  arrow_idx", ai, "is_arrow", T.case_is_arrow(s), "head", repr(s[:40]))
