"""Verify SecurityCraft block protection in a packaged Forge server."""

import argparse
import hashlib
import os
from pathlib import Path
import shutil

from serene_seasons import API, download, install_loader, running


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
    release = download(f"{API}/version/PhNy7dJx")
    source = next(file for file in release["files"] if file["primary"])
    jar = mods / "securitycraft.jar"
    download(source["url"], jar)
    if hashlib.sha512(jar.read_bytes()).hexdigest() != source["hashes"]["sha512"]:
        raise RuntimeError("SecurityCraft JAR checksum mismatch")
    command = install_loader(directory, "forge-1.20.1", os.environ.get("JAVA", "java"))
    with running(directory, command, "securitycraft") as server:
        server.send("forceload add 0 0")
        server.condition("if loaded 8 100 8", "CI_SECURITYCRAFT_CHUNK_READY")
        server.send("execute positioned 8 100 8 run mcfriend_securitycraft_test")
        server.await_log("CI_SECURITYCRAFT_PROTECTION_OK", 20)


if __name__ == "__main__":
    main()
