#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""Rebuilds build/common-mcp.jar: rewrite mixins to SRG, compile for Java 8, remap to MCP.

Usage: python tools/build-forge.py [--skip-mixin]
"""
import io
import json
import os
import shutil
import subprocess
import sys

sys.stdout.reconfigure(encoding="utf-8")

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(HERE)
BUILD = os.path.join(ROOT, "forge", "build")
SRC8 = os.path.join(BUILD, "src8")
CLASSES = os.path.join(BUILD, "common8", "classes")
MCP = os.path.join(BUILD, "common8-mcp")
COMMON_JAR = os.path.join(BUILD, "common-mcp.jar")
JDK = os.path.join(os.environ.get("MCFRIEND_JDK21", os.environ.get("JAVA_HOME", "")), "bin")
EXE = ".exe" if os.name == "nt" else ""
JAVAC = os.path.join(JDK, "javac" + EXE)
JAVA = os.path.join(JDK, "java" + EXE)
JAR = os.path.join(JDK, "jar" + EXE)


def exported_classpath(name):
    with io.open(os.path.join(BUILD, name), encoding="utf-8") as file:
        return os.pathsep.join(file.read().splitlines())


# #70: реплики и переводы общие с 1.21.1 и лежат в корневом common/src/main/resources.
SHARED_RESOURCES = os.path.join(os.path.dirname(os.path.dirname(ROOT)), "common", "src", "main", "resources")
SHARED_DIRS = ("assets/mcfriend/lines", "assets/mcfriend/lang")


def shared_dirs():
    """lines/, lang/ и все переводы реплик lines_<код>/ (en, fr, pt…), какие есть в корневом common."""
    base = os.path.join(SHARED_RESOURCES, "assets", "mcfriend")
    translated = sorted(
        "assets/mcfriend/" + name for name in os.listdir(base)
        if name.startswith("lines_") and os.path.isdir(os.path.join(base, name)))
    return list(SHARED_DIRS) + translated


def stage_shared_resources(own):
    """Копирует общие ресурсы в build/shared-resources, кроме файлов, что есть в own: свой файл версии
    перекрывает общий и уже лежит в jar, а повтор пути jar uf не примет."""
    stage = os.path.join(BUILD, "shared-resources")
    if os.path.isdir(stage):
        shutil.rmtree(stage)
    copied = skipped = 0
    for rel_dir in shared_dirs():
        src_dir = os.path.join(SHARED_RESOURCES, *rel_dir.split("/"))
        if not os.path.isdir(src_dir):
            sys.exit("no shared resources: " + src_dir)
        for dirpath, _dirs, files in os.walk(src_dir):
            for entry in files:
                src = os.path.join(dirpath, entry)
                rel = os.path.relpath(src, SHARED_RESOURCES)
                if os.path.exists(os.path.join(own, rel)):
                    skipped += 1
                    continue
                dst = os.path.join(stage, rel)
                os.makedirs(os.path.dirname(dst), exist_ok=True)
                shutil.copy2(src, dst)
                copied += 1
    print("shared resources: %d copied, %d overridden by 1.16.5" % (copied, skipped))
    merge_lang_extra(stage)
    return stage


def merge_lang_extra(stage):
    """Вливает common/lang-extra/*.json в уже скопированные общие lang/, не заменяя файл целиком."""
    extra_dir = os.path.join(ROOT, "common", "lang-extra")
    lang_dir = os.path.join(stage, "assets", "mcfriend", "lang")
    if not os.path.isdir(extra_dir):
        return
    for name in sorted(os.listdir(extra_dir)):
        if not name.endswith(".json"):
            continue
        with io.open(os.path.join(extra_dir, name), encoding="utf-8") as fh:
            extra = json.load(fh)
        target = os.path.join(lang_dir, name)
        if not os.path.isfile(target):
            sys.exit("lang file missing before skin-key merge: " + target)
        with io.open(target, encoding="utf-8") as fh:
            base = json.load(fh)
        base.update(extra)
        with io.open(target, "w", encoding="utf-8", newline="\n") as fh:
            json.dump(base, fh, ensure_ascii=False, indent=2)
            fh.write("\n")
        print("lang extra: %s (%d keys)" % (name, len(extra)))


def dump_hierarchy():
    """class -> supertypes, so the remapper can resolve inherited member calls."""
    sys.path.insert(0, HERE)
    import mixin_srg
    supers = mixin_srg.load_supers(mixin_srg.find_mc_jar(ROOT))
    path = os.path.join(BUILD, "mc-hierarchy.tsv")
    with io.open(path, "w", encoding="utf-8", newline="\n") as fh:
        for name, parents in supers.items():
            clean = [p for p in (parents or []) if p]
            fh.write(name + "\t" + ",".join(clean) + "\n")
    print("hierarchy rows: %d" % len(supers))
    return path


def run(cmd, **kwargs):
    proc = subprocess.run(cmd, stdout=subprocess.PIPE, stderr=subprocess.STDOUT, **kwargs)
    text = None
    for enc in ("utf-8", "cp1251", "cp866"):
        try:
            text = proc.stdout.decode(enc)
            break
        except UnicodeDecodeError:
            continue
    if text is None:
        text = proc.stdout.decode("utf-8", "replace")
    return proc.returncode, text



def build_mapping_tables():
    """Runs MappingTool over an empty directory: only the yarn->SRG tables are written.

    tools/mixin_srg.py needs those tables before the sources can be compiled, and the
    regular pass needs compiled classes, so the tables are produced once up front.
    """
    asm_cp = exported_classpath("mapping-classpath.txt")
    tool_classes = os.path.join(BUILD, "mapping-tool-classes")
    os.makedirs(tool_classes, exist_ok=True)
    code, out = run([JAVAC, "-nowarn", "-encoding", "UTF-8", "-cp", asm_cp,
                     "-d", tool_classes, os.path.join(HERE, "MappingTool.java")])
    if code != 0:
        print(out)
        sys.exit("MappingTool compile failed")
    empty = os.path.join(BUILD, "empty")
    os.makedirs(empty, exist_ok=True)
    code, out = run([JAVA, "-cp", os.pathsep.join([tool_classes, asm_cp]), "MappingTool",
                     os.path.join(BUILD, "mappings", "intermediary.tiny"),
                     os.path.join(BUILD, "mappings", "yarn.tiny"),
                     os.path.join(BUILD, "extractSrg", "output.srg"),
                     os.path.join(BUILD, "createMcpToSrg", "output.tsrg"),
                     empty, os.path.join(BUILD, "empty-out"),
                     os.path.join(BUILD, "mappings", "joined-mcp.tiny"),
                     os.path.join(BUILD, "mcfriend.refmap.json"),
                     os.path.join(BUILD, "named-to-srg.tsrg"),
                     os.path.join(BUILD, "named-members.tsv")])
    print(out.strip())
    if code != 0:
        sys.exit("mapping tables failed")


def main():
    skip_mixin = "--skip-mixin" in sys.argv
    if "--tables-only" in sys.argv:
        build_mapping_tables()
        return

    if not skip_mixin:
        code, out = run([sys.executable, os.path.join(HERE, "mixin_srg.py")])
        print(out.strip().splitlines()[-1] if out.strip() else "")
        if code != 0:
            print(out)
            sys.exit("mixin rewrite failed")

    sources = []
    for dirpath, _dirs, files in os.walk(SRC8):
        for entry in files:
            if entry.endswith(".java"):
                sources.append(os.path.join(dirpath, entry))
    if not sources:
        sys.exit("no sources in " + SRC8)

    if os.path.isdir(os.path.join(BUILD, "common8")):
        shutil.rmtree(os.path.join(BUILD, "common8"))
    os.makedirs(CLASSES, exist_ok=True)

    classpath = exported_classpath("common-classpath.txt")
    argfile = os.path.join(BUILD, "javac-args8.txt")
    with io.open(argfile, "w", encoding="utf-8", newline="\n") as fh:
        fh.write(' -cp "' + classpath.replace("\\", "/") + '"\n')
        fh.write("\n".join('"%s"' % s.replace("\\", "/") for s in sources))

    cmd = [JAVAC, "-J-Dstdout.encoding=UTF-8", "-J-Dstderr.encoding=UTF-8",
           "-encoding", "UTF-8", "--release", "8", "-proc:none", "-nowarn",
           "-Xmaxerrs", "10000", "-d", CLASSES, "@" + argfile]
    code, out = run(cmd, cwd=ROOT)
    io.open(os.path.join(ROOT, "javac8.log"), "w", encoding="utf-8", newline="\n").write(out)
    errors = out.count(": error:")
    print("javac: exit %d, errors %d, sources %d" % (code, errors, len(sources)))
    if code != 0:
        print(out)
        sys.exit("compile failed")

    asm_cp = exported_classpath("mapping-classpath.txt")
    tool_classes = os.path.join(BUILD, "mapping-tool-classes")
    os.makedirs(tool_classes, exist_ok=True)
    code, out = run([JAVAC, "-nowarn", "-encoding", "UTF-8", "-cp", asm_cp,
                     "-d", tool_classes, os.path.join(HERE, "MappingTool.java")])
    if code != 0:
        print(out)
        sys.exit("MappingTool compile failed")

    code, out = run([JAVA, "-cp", os.pathsep.join([tool_classes, asm_cp]), "MappingTool",
                     os.path.join(BUILD, "mappings", "intermediary.tiny"),
                     os.path.join(BUILD, "mappings", "yarn.tiny"),
                     os.path.join(BUILD, "extractSrg", "output.srg"),
                     os.path.join(BUILD, "createMcpToSrg", "output.tsrg"),
                     CLASSES, MCP,
                     os.path.join(BUILD, "mappings", "joined-mcp.tiny"),
                     os.path.join(BUILD, "mcfriend.refmap.json"),
                     os.path.join(BUILD, "named-to-srg.tsrg"),
                     os.path.join(BUILD, "named-members.tsv"),
                     dump_hierarchy()])
    print(out.strip())
    if code != 0:
        sys.exit("remap failed")

    if os.path.exists(COMMON_JAR):
        os.remove(COMMON_JAR)
    code, out = run([JAR, "cf", COMMON_JAR, "-C", MCP, "."])
    if code != 0:
        print(out)
        sys.exit("jar failed")
    resources = os.path.join(ROOT, "common", "src", "main", "resources")
    code, out = run([JAR, "uf", COMMON_JAR, "-C", resources, "."])
    if code != 0:
        print(out)
        sys.exit("jar resources failed")
    shared = stage_shared_resources(resources)
    code, out = run([JAR, "uf", COMMON_JAR, "-C", shared, "."])
    if code != 0:
        print(out)
        sys.exit("jar shared resources failed")
    print("common-mcp.jar: %.2f MB" % (os.path.getsize(COMMON_JAR) / 1048576.0))


if __name__ == "__main__":
    main()
