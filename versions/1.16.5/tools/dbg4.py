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
        break
    m = T.SWITCH_RE.search(s, end + 1)

print("body repr head:", ascii(body[:120]))
depth = 0
i = 0
n = len(body)
while i < n:
    c = body[i]
    if c == '"':
        i += 1
        while i < n:
            if body[i] == '\\':
                i += 2
                continue
            if body[i] == '"':
                i += 1
                break
            i += 1
        continue
    if c == "'":
        i += 1
        while i < n:
            if body[i] == '\\':
                i += 2
                continue
            if body[i] == "'":
                i += 1
                break
            i += 1
        continue
    if c in '({[':
        depth += 1
    elif c in ')}]':
        depth -= 1
    else:
        if body.startswith('case', i) or body.startswith('default', i):
            print("candidate at", i, ascii(body[i:i + 14]), "depth", depth,
                  "prev", ascii(body[max(0, i - 2):i]))
    i += 1
print("final depth", depth)
print("split_cases:", len(T.split_cases(body)))
