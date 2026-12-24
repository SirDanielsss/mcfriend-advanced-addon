"""Check that the optional TaCZ bridge resolves against the pinned server mod."""

import argparse
import os
from pathlib import Path
import shutil
import time

from serene_seasons import install_loader, install_mod, running


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("target", choices=("forge-1.20.1", "neoforge-1.21.1"))
    parser.add_argument("jar", type=Path)
    parser.add_argument("directory", type=Path)
    parser.add_argument("--probe", type=Path)
    args = parser.parse_args()
    directory = args.directory.resolve()
    mods = directory / "mods"
    mods.mkdir(parents=True, exist_ok=True)
    (directory / "eula.txt").write_text("eula=true\n", encoding="ascii")
    (directory / "server.properties").write_text(
        "online-mode=false\nserver-ip=127.0.0.1\nlevel-type=flat\nview-distance=4\n",
        encoding="ascii",
    )
    shutil.copyfile(args.jar, mods / "mcfriend.jar")
    if args.probe:
        shutil.copyfile(args.probe, mods / "test-probe.jar")
    loader, minecraft = args.target.split("-", 1)
    install_mod(directory, "timeless-and-classics-zero", "1.2.0-hotfix", loader, minecraft)
    command = install_loader(directory, args.target, os.environ.get("JAVA", "java"))
    with running(directory, command, "tacz-default") as server:
        server.send("say CI_TACZ_DEFAULT_READY")
        server.await_log("CI_TACZ_DEFAULT_READY", 20)
        if "TaCZ combat API ready" in server.log.read_text(encoding="utf-8", errors="replace"):
            raise RuntimeError("The TaCZ bridge was unexpectedly enabled by default")

    settings = directory / "config" / "mcfriend-server.properties"
    settings.write_text("tacz=true\n", encoding="ascii")
    with running(directory, command, "tacz-enabled") as server:
        server.await_log("TaCZ combat API ready", 20)
        if args.probe:
            server.send("forceload add 0 0")
            server.condition("if loaded 4 100 4", "CI_TACZ_CHUNK_READY")
            server.send("mcfriend_tacz_test prepare")
            server.await_log("CI_TACZ_OK_prepare", 20)
            time.sleep(3)
            server.send("mcfriend_tacz_test shoot")
            server.await_log("CI_TACZ_OK_shoot", 20)
            time.sleep(2)
            server.send("mcfriend_tacz_test empty")
            server.await_log("CI_TACZ_OK_empty", 20)


if __name__ == "__main__":
    main()
