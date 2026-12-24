import sys
from pathlib import Path

sys.path.insert(0, "tools")
import transpile_switch as T

text = Path("common/src/main/java/net/donila/friend/nodes/Words.java").read_text(encoding="utf-8")
idx = text.find("boolean modest = switch")
print("idx", idx)
new, npos, status = T.transform_at(text, idx)
print("status", status)
frag = new[idx:idx + 260]
print(frag)
