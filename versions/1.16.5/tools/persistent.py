#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""Rewrite PersistentState subclasses from the 1.20.5 Type-factory shape to the
1.16.5 shape: PersistentState(String id) ctor, fromTag(NbtCompound) instance method,
writeNbt(NbtCompound), getOrCreate(Supplier, id). Scoped var->this inside fromTag only.
Usage: python tools/persistent.py"""
import os, re
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
COMMON = os.path.join(ROOT, "common", "src", "main", "java")


def match_brace(text, open_idx):
    depth = 0
    for i in range(open_idx, len(text)):
        if text[i] == '{':
            depth += 1
        elif text[i] == '}':
            depth -= 1
            if depth == 0:
                return i
    return -1


def fix(text):
    cm = re.search(r'class\s+([\w$]+)\s*\nextends PersistentState\s*\{', text)
    if not cm:
        return text, False
    cls = cm.group(1)
    idm = re.search(r'static final String ([\w$]+) = "', text)
    idname = idm.group(1) if idm else '"mcfriend"'
    fm = re.search(r'PersistentState\.Type<[\w$]+>\s*FACTORY\s*=\s*new PersistentState\.Type<>\(\s*([\w$]+::[\w$]+)', text)
    ctor = fm.group(1) if fm else cls + '::new'
    orig = text
    # drop FACTORY declaration (single line)
    text = re.sub(r'[^\n]*PersistentState\.Type<[\w$]+>\s*FACTORY[^\n]*\n', '', text)
    text = text.replace('getOrCreate(FACTORY,', 'getOrCreate(' + ctor + ',')
    # writeNbt: drop registry lookup param
    text = re.sub(r'writeNbt\(NbtCompound ([\w$]+), RegistryWrapper\.WrapperLookup [\w$]+\)',
                  r'writeNbt(NbtCompound \1)', text)
    # load -> fromTag (scoped)
    lm = re.search(r'public static ' + re.escape(cls) + r' load\(NbtCompound ([\w$]+), RegistryWrapper\.WrapperLookup [\w$]+\)\s*\{', text)
    if lm:
        tagvar = lm.group(1)
        body_open = lm.end() - 1
        body_close = match_brace(text, body_open)
        body = text[body_open + 1:body_close]
        vm = re.search(re.escape(cls) + r'\s+([\w$]+)\s*=\s*new\s+' + re.escape(cls) + r'\(\);', body)
        if vm:
            var = vm.group(1)
            body = re.sub(re.escape(cls) + r'\s+' + re.escape(var) + r'\s*=\s*new\s+' + re.escape(cls) + r'\(\);\s*\n', '', body)
            body = re.sub(r'\b' + re.escape(var) + r'\.', 'this.', body)
            body = re.sub(r'return\s+' + re.escape(var) + r';\s*\n?', '', body)
        new_method = 'public void fromTag(NbtCompound ' + tagvar + ') {' + body + '}'
        text = text[:lm.start()] + new_method + text[body_close + 1:]
    # add id constructor right after class opening
    text = text.replace('extends PersistentState {',
                        'extends PersistentState {\n    public ' + cls + '() { super(' + idname + '); }', 1)
    text = re.sub(r'import net\.minecraft\.registry\.RegistryWrapper[^\n]*\n', '', text)
    return text, text != orig


ch = tot = 0
for dp, _d, fn in os.walk(COMMON):
    for n in fn:
        if n.endswith(".java"):
            p = os.path.join(dp, n)
            t = open(p, encoding="utf-8").read()
            if 'extends PersistentState' not in t:
                continue
            tot += 1
            nt, changed = fix(t)
            if changed:
                open(p, "w", encoding="utf-8", newline="\n").write(nt)
                ch += 1
                print("fixed", n)
print(f"persistent: {ch}/{tot}")