#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""Rewrites the shared mixin sources from yarn names to Forge 1.16.5 runtime names.

This Forge launch runs mixin with MixinEnvironment[DEFAULT] and no obfuscation
context, so mixin never consults a refmap: every selector and every @Shadow member
is used verbatim. The runtime, however, is MCP classes with SRG members, so the
sources must carry the SRG names. Doing it in the sources lets javac keep shadow
declarations and their call sites consistent by itself.

Usage: python tools/mixin_srg.py [--dry] [--src <dir>] [--map <tsrg>] [--tiny <tiny>]
"""
import io
import os
import re
import struct
import sys
import zipfile

sys.stdout.reconfigure(encoding="utf-8")

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(HERE)
SRC = os.path.join(ROOT, "forge", "build", "src8")
TSRG = os.path.join(ROOT, "forge", "build", "named-to-srg.tsrg")
TINY = os.path.join(ROOT, "forge", "build", "mappings", "joined-mcp.tiny")
MEMBERS = os.path.join(ROOT, "forge", "build", "named-members.tsv")

MIXIN_DIRS = ("net/donila/friend/mixin", "net/donila/friend/client/mixin")

INJECTORS = ("Inject", "Redirect", "ModifyVariable", "ModifyArg", "ModifyArgs",
             "ModifyConstant", "ModifyReturnValue", "Group", "Slice")

SHADOW_RE = re.compile(
    r"@Shadow\s*(?:@\w+(?:\([^)]*\))?\s*)*"
    r"(?:public|protected|private)?\s*(?:static\s+)?(?:final\s+)?(?:abstract\s+)?"
    r"([\w$.<>\[\], ?]+?)\s+([\w$]+)\s*[;(=]")


def find_mc_jar(root):
    path = os.path.join(root, "forge", "build", "named-minecraft.txt")
    with io.open(path, encoding="utf-8") as file:
        return file.read().strip()


def load_tsrg(path):
    """yarn internal class -> srg internal class, and owner -> {member: srg}."""
    classes = {}
    members = {}
    owner = None
    with io.open(path, encoding="utf-8") as fh:
        for line in fh:
            line = line.rstrip("\n")
            if not line:
                continue
            if line.startswith("\t"):
                parts = line[1:].split()
                if owner and len(parts) >= 2:
                    members.setdefault(owner, {})[parts[0]] = parts[1]
                continue
            parts = line.split()
            if len(parts) >= 2:
                owner = parts[0]
                classes[parts[0]] = parts[1]
    return classes, members


def load_tiny_classes(path):
    """yarn internal -> mcp internal from the joined mapping dump (tiny v2)."""
    mapping = {}
    if not os.path.exists(path):
        return mapping
    with io.open(path, encoding="utf-8") as fh:
        header = fh.readline().rstrip("\n").split("\t")
        if len(header) < 5 or "named" not in header:
            return mapping
        names = header[3:]
        named = names.index("named")
        mcp = names.index("mcp") if "mcp" in names else 0
        for line in fh:
            parts = line.rstrip("\n").split("\t")
            if not parts or parts[0] != "c":
                continue
            values = parts[1:]
            if named < len(values) and mcp < len(values):
                mapping[values[named]] = values[mcp]
    return mapping


def load_members(path):
    """yarnOwner|name|desc -> srgName from the TSV dump."""
    table = {}
    if not os.path.exists(path):
        return table
    with io.open(path, encoding="utf-8") as fh:
        for line in fh:
            parts = line.rstrip("\n").split("\t")
            if len(parts) == 4:
                table[(parts[0], parts[1], parts[2])] = parts[3]
    return table


def load_supers(jar_path):
    """internal name -> super internal name, straight from the class files."""
    result = {}
    if not jar_path or not os.path.exists(jar_path):
        return result
    with zipfile.ZipFile(jar_path) as jar:
        for entry in jar.namelist():
            if not entry.endswith(".class"):
                continue
            try:
                data = jar.read(entry)
                if data[:4] != b"\xca\xfe\xba\xbe":
                    continue
                pos = 8
                count = struct.unpack(">H", data[pos:pos + 2])[0]
                pos += 2
                utf8 = {}
                class_ref = {}
                index = 1
                while index < count:
                    tag = data[pos]
                    if tag == 1:
                        length = struct.unpack(">H", data[pos + 1:pos + 3])[0]
                        utf8[index] = data[pos + 3:pos + 3 + length].decode("utf-8", "replace")
                        pos += 3 + length
                    elif tag == 7:
                        class_ref[index] = struct.unpack(">H", data[pos + 1:pos + 3])[0]
                        pos += 3
                    elif tag in (8, 16, 19, 20):
                        pos += 3
                    elif tag == 15:
                        pos += 4
                    elif tag in (3, 4, 9, 10, 11, 12, 17, 18):
                        pos += 5
                    elif tag in (5, 6):
                        pos += 9
                        index += 1
                    else:
                        raise ValueError("tag %d" % tag)
                    index += 1
                # pos points at access_flags; this_class and super_class follow it
                this_idx = struct.unpack(">H", data[pos + 2:pos + 4])[0]
                super_idx = struct.unpack(">H", data[pos + 4:pos + 6])[0]
                iface_count = struct.unpack(">H", data[pos + 6:pos + 8])[0]
                refs = []
                for i in range(iface_count):
                    start = pos + 8 + i * 2
                    iface_idx = struct.unpack(">H", data[start:start + 2])[0]
                    iface = utf8.get(class_ref.get(iface_idx, -1))
                    if iface:
                        refs.append(iface)
                this_name = utf8.get(class_ref.get(this_idx, -1))
                super_name = utf8.get(class_ref.get(super_idx, -1))
                if this_name:
                    result[this_name] = ([super_name] if super_name else []) + refs
            except Exception:
                continue
    return result


def resolve_owner(text, simple):
    """Simple class name used in @Mixin(...) -> yarn internal name."""
    if simple == "Object":
        return None
    m = re.search(r"import\s+([\w.]+)\." + re.escape(simple) + r"\s*;", text)
    if m:
        return m.group(1).replace(".", "/") + "/" + simple
    m = re.search(r"import\s+([\w.]+)\.\*\s*;", text)
    if m:
        return m.group(1).replace(".", "/") + "/" + simple
    return None


def lookup(members, member_desc, owner, name, desc=None, supers=None):
    """SRG name: exact descriptor first, then the owner chain, then a unique name."""
    if desc and owner:
        hit = member_desc.get((owner, name, desc))
        if hit:
            return hit
    if owner and owner in members and name in members[owner]:
        return members[owner][name]
    if owner and supers:
        queue = list(supers.get(owner, []))
        seen = set(queue)
        while queue:
            current = queue.pop(0)
            if not current:
                continue
            if current in members and name in members[current]:
                return members[current][name]
            for parent in supers.get(current, []):
                if parent and parent not in seen:
                    seen.add(parent)
                    queue.append(parent)
    if desc:
        found = {srg for (own, nam, dsc), srg in member_desc.items()
                 if nam == name and dsc == desc}
        if len(found) == 1:
            return found.pop()
    found = set()
    for table in members.values():
        if name in table:
            found.add(table[name])
    return found.pop() if len(found) == 1 else None


def descriptor_to_mcp(desc, tiny):
    def repl(match):
        internal = match.group(1)
        return "L" + tiny.get(internal, internal) + ";"
    return re.sub(r"L([\w/$]+);", repl, desc)


def rewrite_selector(selector, owner, members, member_desc, tiny, supers, report, where):
    """name or name(desc)ret -> SRG name with an MCP-remapped descriptor."""
    m = re.match(r"^([\w$<>]+)(\(.*)?$", selector)
    if not m:
        return selector
    name, tail = m.group(1), m.group(2)
    if name == "<init>":
        return selector
    srg = lookup(members, member_desc, owner, name, tail or None, supers)
    if not srg:
        report.append("  ! no mapping: %s in %s (%s)" % (name, owner, where))
        return selector
    result = srg + (descriptor_to_mcp(tail, tiny) if tail else "")
    report.append("  %s -> %s  (%s)" % (selector, result, where))
    return result


def annotation_bodies(text, kinds):
    """(kind, start, body_start, end, body) for @Kind(...) with balanced parens."""
    pattern = re.compile(r"@(" + "|".join(kinds) + r")\s*\(")
    out = []
    for m in pattern.finditer(text):
        i = m.end() - 1
        depth = 0
        j = i
        in_str = False
        while j < len(text):
            c = text[j]
            if in_str:
                if c == "\\":
                    j += 2
                    continue
                if c == '"':
                    in_str = False
            elif c == '"':
                in_str = True
            elif c == "(":
                depth += 1
            elif c == ")":
                depth -= 1
                if depth == 0:
                    break
            j += 1
        out.append((m.group(1), m.start(), i, j + 1, text[i + 1:j]))
    return out


def rename_token(text, old, new):
    """Whole-identifier rename that skips qualified names, strings, chars and comments."""
    out = []
    for line in text.split("\n"):
        stripped = line.lstrip()
        if stripped.startswith("import ") or stripped.startswith("package "):
            out.append(line)
            continue
        out.append(_rename_in_line(line, old, new))
    return "\n".join(out)


def _rename_in_line(text, old, new):
    chars = []
    i = 0
    n = len(text)
    while i < n:
        c = text[i]
        if c == '"':
            j = i + 1
            while j < n:
                if text[j] == "\\":
                    j += 2
                    continue
                if text[j] == '"':
                    j += 1
                    break
                j += 1
            chars.append(text[i:j])
            i = j
            continue
        if c == "/" and i + 1 < n and text[i + 1] == "/":
            chars.append(text[i:])
            break
        if c == "/" and i + 1 < n and text[i + 1] == "*":
            j = text.find("*/", i + 2)
            j = n if j < 0 else j + 2
            chars.append(text[i:j])
            i = j
            continue
        if c.isalpha() or c in "_$":
            j = i
            while j < n and (text[j].isalnum() or text[j] in "_$"):
                j += 1
            token = text[i:j]
            qualified = i > 0 and text[i - 1] == "/"
            chars.append(token if qualified or token != old else new)
            i = j
            continue
        chars.append(c)
        i += 1
    return "".join(chars)



def process(path, members, member_desc, tiny, supers, dry):
    original = io.open(path, encoding="utf-8").read()
    text = original
    report = []
    name = os.path.basename(path)

    m = re.search(r"@Mixin\s*\(\s*(?:value\s*=\s*)?\{?\s*([\w$.]+)\s*\.class", text)
    owner = resolve_owner(text, m.group(1)) if m else None
    report.append("%s  target=%s" % (name, owner))

    # 1. @At(target = "Lowner;name:desc")
    def fix_at_target(match):
        owner_part, member, desc = match.group(1), match.group(2), match.group(3) or ""
        srg = lookup(members, member_desc, owner_part, member, desc or None, supers)
        if not srg:
            report.append("  ! no @At mapping for %s.%s%s" % (owner_part, member, desc))
            return match.group(0)
        report.append("  @At %s.%s%s -> %s" % (owner_part, member, desc, srg))
        return 'target="L%s;%s%s' % (tiny.get(owner_part, owner_part), srg, descriptor_to_mcp(desc, tiny))

    text = re.sub(r'target\s*=\s*"L([\w/$]+);([\w$]+)(\([^"]*)?', fix_at_target, text)

    # 2. @Inject/@Redirect/...: only the method= attribute holds selectors.
    for kind, _start, body_start, end, body in reversed(annotation_bodies(text, INJECTORS)):
        def one(sm, kind=kind):
            value = sm.group(1)
            if value.startswith("L") or ":" in value:
                return sm.group(0)
            mapped = rewrite_selector(value, owner, members, member_desc, tiny, supers,
                                      report, "@" + kind)
            return '"' + mapped + '"'

        new_body = re.sub(r"\b(method\s*=\s*)(\{[^}]*\}|\"[^\"]*\")",
                          lambda mm: mm.group(1) + re.sub(r'"([^"]+)"', one, mm.group(2)),
                          body)
        if new_body != body:
            text = text[:body_start + 1] + new_body + text[end - 1:]

    # 3. @Accessor / @Invoker member names.
    def fix_accessor(match):
        kind, value = match.group(1), match.group(2)
        srg = lookup(members, member_desc, owner, value, None, supers)
        if not srg:
            report.append("  ! no @%s mapping for %s" % (kind, value))
            return match.group(0)
        report.append("  @%s %s -> %s" % (kind, value, srg))
        return '%s(value="%s"' % (kind, srg)

    text = re.sub(r"\b(Accessor|Invoker)\s*\(\s*(?:value\s*=\s*)?\"([\w$]+)\"",
                  fix_accessor, text)

    # 4. @Shadow members: the declared identifier is the runtime name.
    renames = {}
    for sm in SHADOW_RE.finditer(text):
        member = sm.group(2)
        srg = lookup(members, member_desc, owner, member, None, supers)
        if srg and srg != member:
            renames[member] = srg
    for old, new in renames.items():
        text = rename_token(text, old, new)
        report.append("  @Shadow %s -> %s" % (old, new))

    changed = text != original
    report.append("  changed" if changed else "  unchanged")
    if changed and not dry:
        io.open(path, "w", encoding="utf-8", newline="\n").write(text)
    print("\n".join(report))
    return changed, report


def main():
    args = sys.argv[1:]
    dry = "--dry" in args
    src = SRC if "--src" not in args else args[args.index("--src") + 1]
    tsrg = TSRG if "--map" not in args else args[args.index("--map") + 1]
    tiny_path = TINY if "--tiny" not in args else args[args.index("--tiny") + 1]

    classes, members = load_tsrg(tsrg)
    tiny = load_tiny_classes(tiny_path)
    member_desc = load_members(MEMBERS)
    mcjar = find_mc_jar(ROOT)
    supers = load_supers(mcjar)
    print("classes: %d, member owners: %d, member rows: %d, class-map: %d, hierarchy: %d"
          % (len(classes), len(members), len(member_desc), len(tiny), len(supers)))

    files = []
    for rel in MIXIN_DIRS:
        base = os.path.join(src, rel.replace("/", os.sep))
        if not os.path.isdir(base):
            continue
        for entry in sorted(os.listdir(base)):
            if entry.endswith(".java"):
                files.append(os.path.join(base, entry))
    print("mixin files: %d" % len(files))

    changed = 0
    problems = 0
    for path in files:
        ok, report = process(path, members, member_desc, tiny, supers, dry)
        changed += 1 if ok else 0
        problems += sum(1 for line in report if line.strip().startswith("!"))
    print("=== changed: %d, unresolved: %d%s ===" % (changed, problems,
                                                     " (dry run)" if dry else ""))


if __name__ == "__main__":
    main()
