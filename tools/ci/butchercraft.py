"""Check the optional Butchercraft setup on a packaged Forge server."""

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
        "online-mode=false\nserver-ip=127.0.0.1\nlevel-type=flat\nview-distance=4\n",
        encoding="ascii",
    )
    shutil.copyfile(args.jar, mods / "mcfriend.jar")
    shutil.copyfile(args.probe, mods / "test-probe.jar")
    command = install_loader(directory, "forge-1.20.1", os.environ.get("JAVA", "java"))

    for phase in ("absent", "enabled", "disabled"):
        if phase == "enabled":
            install_mod(directory, "butchercraft", "2.4.1", "forge", "1.20.1")
        if phase == "disabled":
            settings = directory / "config" / "mcfriend-server.properties"
            settings.write_text("butchercraft=false\n", encoding="ascii")
        (directory / "server.properties").write_text(
            "online-mode=false\nserver-ip=127.0.0.1\nlevel-type=flat\nview-distance=4\n"
            + "level-name=" + ("without-butchercraft" if phase == "absent" else "with-butchercraft") + "\n",
            encoding="ascii",
        )
        with running(directory, command, "butchercraft-" + phase) as server:
            server.send("mcfriend_butchercraft_test " + str(phase == "enabled").lower())
            server.await_log("CI_BUTCHERCRAFT_OK", 25)


if __name__ == "__main__":
    main()
