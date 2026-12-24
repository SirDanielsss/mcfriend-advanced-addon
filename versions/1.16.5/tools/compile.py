#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""javac loop over common + fabric (1.16.5 port). Usage: python tools/compile.py"""
import os, re, subprocess, collections
HERE = os.path.dirname(os.path.abspath(__file__)); ROOT = os.path.dirname(HERE)
JAVAC = r"D:\need\projects\mods\_tools\jdk\jdk-21.0.13.1+2\bin\javac.exe"
CP = os.path.join(ROOT, "cp_local.txt")
OUT = os.path.join(ROOT, "build", "javac-out")
def sources():
    files = []
    for base in ("common/src/main/java", "fabric/src/main/java"):
        for dp, _d, fn in os.walk(os.path.join(ROOT, base)):
            for n in fn:
                if n.endswith(".java"): files.append(os.path.join(dp, n))
    return files
def main():
    cp = open(CP, encoding="utf-8").read().strip()
    files = sources()
    lst = os.path.join(ROOT, "sources_local.txt")
    open(lst, "w", encoding="utf-8").write("\n".join(f.replace("\\", "/") for f in files))
    os.makedirs(OUT, exist_ok=True)
    cmd = [JAVAC, "-J-Duser.language=en", "-encoding", "UTF-8", "--release", "16", "-proc:none",
           "-Xmaxerrs", "10000", "-nowarn", "-d", OUT, "-cp", cp, "@" + lst]
    proc = subprocess.run(cmd, cwd=ROOT, stdout=subprocess.PIPE, stderr=subprocess.STDOUT)
    raw = proc.stdout; text = None
    for enc in ("utf-8", "cp1251", "cp866"):
        try: text = raw.decode(enc); break
        except UnicodeDecodeError: continue
    if text is None: text = raw.decode("utf-8", "replace")
    open(os.path.join(ROOT, "javac.log"), "w", encoding="utf-8", newline="\n").write(text)
    print("exit", proc.returncode, "errors", text.count(": error:"), "files", len(files))
    syms = collections.Counter(re.findall(r"symbol:\s+(?:method|variable|class|constructor)\s+([\w.$]+)", text))
    print("=== top missing symbols ===")
    for s, c in syms.most_common(25): print(f"{c:5d}  {s}")
    msgs = collections.Counter(re.findall(r"error: (.+)", text))
    print("=== top messages ===")
    for m, c in msgs.most_common(12): print(f"{c:5d}  {m[:100]}")
if __name__ == "__main__": main()