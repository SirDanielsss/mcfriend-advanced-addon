"""Check runtime discovery of the optional Simple Voice Chat plugin."""

import argparse
import os
from pathlib import Path
import shutil

from serene_seasons import download, install_loader, install_mod, running


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("target", choices=("fabric-1.21.1", "forge-1.21.1", "neoforge-1.21.1", "forge-1.20.1"))
    parser.add_argument("jar", type=Path)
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
    (directory / "config").mkdir(parents=True, exist_ok=True)
    # Локальное распознавание речи (GigaAM) в этом тесте не проверяется и не должно качать модель.
    (directory / "config" / "mcfriend.json").write_text('{"voiceInput": false}\n', encoding="utf-8")
    loader, minecraft = args.target.split("-", 1)
    if loader == "fabric":
        version = "0.116.15+1.21.1"
        download(f"https://maven.fabricmc.net/net/fabricmc/fabric-api/fabric-api/{version}/fabric-api-{version}.jar",
                 mods / "fabric-api.jar")
    install_mod(directory, "simple-voice-chat", f"{args.target}-2.6.27", loader, minecraft)
    command = install_loader(directory, args.target, os.environ.get("JAVA", "java"))
    with running(directory, command, "simple-voice-active") as server:
        server.await_log("Borya Simple Voice Chat adapter ready", 25)

    if loader in ("fabric", "neoforge") and minecraft == "1.21.1":
        install_mod(directory, "plasmo-voice", f"{args.target}-2.2.1", loader, minecraft)
        with running(directory, command, "both-voice-mods") as server:
            server.await_log("Borya Simple Voice Chat adapter ready", 25)
            server.await_log("Borya Plasmo Voice adapter ready", 25)

    settings = directory / "config" / "mcfriend-server.properties"
    settings.write_text("boryaVoice=false\n", encoding="ascii")
    with running(directory, command, "simple-voice-disabled") as server:
        server.send("say CI_SIMPLE_VOICE_DISABLED_SERVER_READY")
        server.await_log("CI_SIMPLE_VOICE_DISABLED_SERVER_READY", 20)
        log = server.log.read_text(encoding="utf-8", errors="replace")
        for marker in ("Borya Simple Voice Chat adapter ready", "Borya Plasmo Voice adapter ready"):
            if marker in log:
                raise RuntimeError("A disabled voice adapter was initialized: " + marker)


if __name__ == "__main__":
    main()
