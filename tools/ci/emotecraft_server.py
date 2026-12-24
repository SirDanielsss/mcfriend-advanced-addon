"""Verify optional Emotecraft adapter registration in packaged server builds."""

import argparse
import os
from pathlib import Path
import shutil

from serene_seasons import install_loader, install_mod, running


EMOTECRAFT = {
    "neoforge-1.21.1": ("2.4.12+1.21.1-forge", "2.0.1+1.21.1-forge"),
    "forge-1.20.1": ("2.2.7-b.build.50+1.20.1-forge", "1.0.2-rc1+1.20-forge"),
    "fabric-1.16.5": ("2.2.7-b.build.47+1.16.5-fabric", None),
    "forge-1.16.5": ("2.2.7-b.build.47+1.16.5-forge", "0.4.0+1.16.5-forge"),
}
READY = "Emotecraft server integration ready"
FAILED = "Could not register the Emotecraft server integration"


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("target", choices=EMOTECRAFT)
    parser.add_argument("jar", type=Path)
    parser.add_argument("directory", type=Path)
    args = parser.parse_args()
    directory = args.directory.resolve()
    mods = directory / "mods"
    mods.mkdir(parents=True, exist_ok=True)
    config = directory / "config"
    config.mkdir(exist_ok=True)
    shutil.copyfile(args.jar, mods / "mcfriend.jar")
    (directory / "eula.txt").write_text("eula=true\n", encoding="ascii")
    (directory / "server.properties").write_text(
        "online-mode=false\nserver-ip=127.0.0.1\nlevel-type=flat\nview-distance=4\n", encoding="ascii")
    loader, minecraft = args.target.split("-", 1)
    emote_version, animator_version = EMOTECRAFT[args.target]
    install_mod(directory, "emotecraft", emote_version, loader, minecraft)
    if animator_version:
        install_mod(directory, "playeranimator", animator_version, loader, minecraft)
    if loader == "fabric":
        install_mod(directory, "fabric-api", "0.42.0+1.16", loader, minecraft)
    java = str(Path(os.environ["JAVA_HOME_8_X64"]) / "bin/java") if args.target == "forge-1.16.5" else "java"
    command = install_loader(directory, args.target, java)

    for phase in ("with-emotecraft", "disabled"):
        enabled = phase == "with-emotecraft"
        (config / "mcfriend-server.properties").write_text(
            "emotecraft=" + str(enabled).lower() + "\n", encoding="ascii")
        with running(directory, command, phase) as server:
            server.send("forceload add 0 0")
            server.condition("if block 8 100 8 minecraft:air", "CI_EMOTECRAFT_CHUNK_READY")
            server.send('summon mcfriend:borya 8 100 8 {NoAI:1b,NoGravity:1b,Tags:["ci_emote"]}')
            server.condition("if entity @e[tag=ci_emote]", "CI_EMOTECRAFT_BORYA_READY")
        log = (directory / f"{phase}.log").read_text(encoding="utf-8", errors="replace")
        if FAILED in log or (READY in log) != enabled:
            raise RuntimeError(f"Unexpected Emotecraft registration state for {args.target}: {phase}")


if __name__ == "__main__":
    main()
