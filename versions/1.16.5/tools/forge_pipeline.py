#!/usr/bin/env python3
"""Build the reobfuscated Forge 1.16.5 mod with JDK 8 and JDK 21."""

import argparse
import os
from pathlib import Path
import shutil
import subprocess
import sys

ROOT = Path(__file__).resolve().parents[1]
TOOLS = ROOT / "tools"
FORGE = ROOT / "forge"
BUILD = FORGE / "build"


def gradle(project, java_home, *tasks):
    env = dict(os.environ, JAVA_HOME=str(java_home))
    if os.name == "nt":
        command = ["cmd.exe", "/d", "/c", "gradlew.bat"]
    else:
        command = ["sh", "./gradlew"]
    subprocess.run(command + list(tasks) + ["--console=plain", "--no-daemon"],
                   cwd=ROOT / project, env=env, check=True)


def python_step(env, script, *args):
    subprocess.run([sys.executable, "-u", str(TOOLS / script), *map(str, args)],
                   env=env, check=True)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--jdk8", required=True, type=Path)
    parser.add_argument("--jdk21", required=True, type=Path)
    parser.add_argument("--version")
    args = parser.parse_args()
    version = ["-Pmod_version=" + args.version] if args.version else []

    gradle("fabric", args.jdk21, "exportForgeInputs")
    gradle("forge", args.jdk8, "extractSrg", "createMcpToSrg")
    mappings = BUILD / "mappings"
    mappings.mkdir(parents=True, exist_ok=True)
    for name in ("intermediary.tiny", "yarn.tiny"):
        shutil.copyfile(FORGE / "mappings" / name, mappings / name)

    env = dict(os.environ, MCFRIEND_JDK21=str(args.jdk21))
    java8_sources = BUILD / "src8"
    if java8_sources.exists():
        shutil.rmtree(java8_sources)
    python_step(env, "build-forge.py", "--tables-only")
    python_step(env, "transpile_java8.py", ROOT / "common" / "src" / "main" / "java", java8_sources)
    modules = ROOT.parents[1] / "modules"
    for source in (
        "api/src/main/java",
        "carryon/legacy/java",
        "boats/legacy/java",
        "dynamictrees/legacy/java",
        "handlight/legacy/java",
        "patpat/legacy/java",
    ):
        python_step(env, "transpile_java8.py", modules / source, java8_sources)
    python_step(env, "transpile_switch.py", java8_sources)
    python_step(env, "post_fixes.py")
    python_step(env, "build-forge.py")
    gradle("forge", args.jdk8, "jar", "reobfJar", *version)
    output = BUILD / "libs" / "mcfriend-forge-1.16.5.jar"
    shutil.copyfile(BUILD / "reobfJar" / "output.jar", output)
    print(output)


if __name__ == "__main__":
    main()
