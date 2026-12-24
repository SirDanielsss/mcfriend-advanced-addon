"""Verify wild dragons, tamed dragons and dragon breath on the packaged Forge server."""

import argparse
import os
from pathlib import Path
import shutil

from serene_seasons import install_loader, install_mod, running


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("jar", type=Path)
    parser.add_argument("probe", type=Path)
    parser.add_argument("directory", type=Path)
    args = parser.parse_args()
    directory = args.directory.resolve()
    mods = directory / "mods"
    mods.mkdir(parents=True, exist_ok=True)
    (directory / "eula.txt").write_text("eula=true\n", encoding="ascii")
    (directory / "server.properties").write_text(
        "online-mode=false\nserver-ip=127.0.0.1\nlevel-type=flat\nview-distance=4\n", encoding="ascii")
    shutil.copyfile(args.jar, mods / "mcfriend.jar")
    shutil.copyfile(args.probe, mods / "test-probe.jar")
    install_mod(directory, "citadel", "2.6.1", "forge", "1.20.1")
    install_mod(directory, "ice-and-fire-dragons", "2.1.13-1.20.1-beta-5", "forge", "1.20.1")
    command = install_loader(directory, "forge-1.20.1", os.environ.get("JAVA", "java"))
    with running(directory, command, "ice-and-fire") as server:
        server.send("forceload add 0 0")
        server.condition("if loaded 8 100 8", "CI_ICE_AND_FIRE_CHUNK_READY")
        server.send("execute positioned 6 100 8 run mcfriend_icefire_test")
        server.await_log("CI_ICE_AND_FIRE_OK", 20)


if __name__ == "__main__":
    main()
