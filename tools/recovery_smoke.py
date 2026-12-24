"""Boot the built mod with each optional recovery backend on a CI server."""

import argparse
import gzip
import hashlib
import json
import os
import shutil
import struct
import subprocess
import sys
import time
import urllib.parse
from pathlib import Path

_CI_DIR = str(Path(__file__).resolve().parent / "ci")
if _CI_DIR not in sys.path:
    sys.path.insert(0, _CI_DIR)

from cached_download import download_bytes


MODS = {
    "neoforge": {"playerrevive": "2.1.3", "creativecore": "2.13.54",
                 "gravestone-mod": "neoforge-1.21.1-1.0.40", "corpse": "neoforge-1.21.1-1.1.22"},
    "forge": {"playerrevive": "2.0.31", "creativecore": "2.12.42",
              "gravestone-mod": "forge-1.20.1-1.0.35", "corpse": "forge-1.20.1-1.0.23"},
}


def fetch(url):
    return download_bytes(url)


def install(loader, game, version, root):
    if loader == "neoforge":
        maven = "https://maven.neoforged.net/releases"
        artifact = f"net/neoforged/neoforge/{version}/neoforge-{version}"
    else:
        maven = "https://maven.minecraftforge.net"
        artifact = f"net/minecraftforge/forge/{game}-{version}/forge-{game}-{version}"
    installer = root / "installer.jar"
    installer.write_bytes(fetch(f"{maven}/{artifact}-installer.jar"))
    last_error = None
    for attempt in range(1, 5):
        try:
            subprocess.run(["java", "-jar", installer.name, "--installServer"], cwd=root, check=True, timeout=300)
            last_error = None
            break
        except (subprocess.CalledProcessError, subprocess.TimeoutExpired) as error:
            last_error = error
            if attempt == 4:
                break
            print(f"Loader installer failed, retry {attempt}/4 after {attempt * 15}s", flush=True)
            time.sleep(attempt * 15)
    if last_error is not None:
        raise last_error


def download_mod(slug, wanted, loader, game, cache):
    filters = urllib.parse.urlencode({"loaders": json.dumps([loader]), "game_versions": json.dumps([game])})
    versions = json.loads(fetch(f"https://api.modrinth.com/v2/project/{slug}/version?{filters}"))
    version = next((entry for entry in versions if entry["version_number"] == wanted), None)
    if version is None:
        raise RuntimeError(f"No {slug} {wanted} for {loader} {game}")
    primary = next(file for file in version["files"] if file["primary"])
    data = fetch(primary["url"])
    if hashlib.sha512(data).hexdigest() != primary["hashes"]["sha512"]:
        raise RuntimeError(f"Incorrect SHA-512 for {slug} {version['id']}")
    path = cache / f"{slug}.jar"
    path.write_bytes(data)
    print(f"{slug} {version['version_number']} ({version['id']})", flush=True)
    return path


def compile_probe(loader, root, cache):
    template = Path(__file__).with_name("ci") / "recovery" / "RecoveryProbe.java.in"
    source = template.read_text(encoding="utf-8")
    legacy = loader == "forge"
    source = source.replace("@LOADER@", "net.minecraftforge" if legacy else "net.neoforged")
    source = source.replace("@LOADER_BUS@", "net.minecraftforge.eventbus.api" if legacy else "net.neoforged.bus.api")
    source = source.replace("@LEGACY_IMPORT@", "import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;" if legacy else "")
    constructor = ("public RecoveryProbe(FMLJavaModLoadingContext context) { context.getModEventBus().addListener(this::setup); }"
                   if legacy else "public RecoveryProbe(IEventBus modBus) { modBus.addListener(this::setup); }")
    source = source.replace("@CONSTRUCTOR@", constructor)
    java = cache / "RecoveryProbe.java"
    java.write_text(source, encoding="utf-8")
    classes = cache / "probe"
    classes.mkdir()
    classpath = os.pathsep.join(str(jar) for jar in (root / "libraries").rglob("*.jar"))
    subprocess.run(["javac", "--release", "17" if legacy else "21", "-classpath", classpath,
                    "-d", str(classes), str(java)], check=True)
    metadata = classes / "META-INF" / ("mods.toml" if legacy else "neoforge.mods.toml")
    metadata.parent.mkdir()
    metadata.write_text('modLoader="javafml"\nloaderVersion="[1,)"\nlicense="MIT"\n'
                        '[[mods]]\nmodId="mcfriend_recovery_test"\nversion="1"\ndisplayName="McFriend Recovery CI"\n')
    jar = cache / "recovery-probe.jar"
    subprocess.run(["jar", "--create", "--file", str(jar), "-C", str(classes), "."], check=True)
    return jar


def nbt_string(value):
    data = value.encode("utf-8")
    return struct.pack(">H", len(data)) + data


def old_skills_file(directory, data_version, opened=("borya.и1",), lived=18000, spent=None):
    # Data used by worlds created before recovery skills existed.
    content = (b"\x0a\x00\x00" + b"\x03" + nbt_string("DataVersion") + struct.pack(">i", data_version)
               + b"\x0a" + nbt_string("data")
               + b"\x09" + nbt_string("открытые") + b"\x08" + struct.pack(">i", len(opened))
               + b"".join(nbt_string(skill) for skill in opened)
               + b"\x04" + nbt_string("прожито") + struct.pack(">q", lived))
    if spent is not None:
        content += b"\x03" + nbt_string("очкиБориВзято") + struct.pack(">i", spent)
    directory.mkdir(parents=True)
    (directory / "mcfriend_skills.dat").write_bytes(gzip.compress(content + b"\x00\x00"))


def boot(root, jar, addons, settings, expected, scenario, mask, mode):
    mods = root / "mods"
    config = root / "config"
    config.mkdir(exist_ok=True)
    mods.mkdir(exist_ok=True)
    for previous in mods.glob("*.jar"):
        previous.unlink()
    for source in [jar, *addons]:
        shutil.copy2(source, mods / source.name)
    (config / "mcfriend-server.properties").write_text("".join(f"{key}={value}\n" for key, value in settings.items()))
    (root / "eula.txt").write_text("eula=true\n")
    (root / "user_jvm_args.txt").write_text("-Xmx2G\n")
    (root / "server.properties").write_text(
        "online-mode=false\nserver-ip=127.0.0.1\nserver-port=0\n"
        f"level-name=smoke-{scenario}\nlevel-type=minecraft:flat\nview-distance=3\nsimulation-distance=3\n"
    )
    log = root / "smoke.log"
    env = dict(os.environ, MCFRIEND_RECOVERY_TEST_MODE=mode, MCFRIEND_RECOVERY_TEST_MASK=str(mask))
    with log.open("wb") as output:
        server = subprocess.Popen(
            ["bash", "run.sh", "nogui"], cwd=root, env=env, stdin=subprocess.PIPE, stdout=output, stderr=subprocess.STDOUT
        )
        try:
            deadline = time.monotonic() + 150
            while time.monotonic() < deadline and server.poll() is None:
                status = log.read_text(encoding="utf-8", errors="replace")
                if 'For help, type "help"' in status and expected in status and f"CI_RECOVERY_SKILLS_OK {mode}" in status:
                    server.communicate(b"stop\n", timeout=35)
                    if server.returncode == 0:
                        print(expected, flush=True)
                        return
                    break
                time.sleep(2)
            raise RuntimeError(f"Server did not complete startup and shutdown with {expected}")
        except Exception:
            print(log.read_text(encoding="utf-8", errors="replace"), flush=True)
            raise
        finally:
            if server.poll() is None:
                server.kill()
                server.wait(timeout=10)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--loader", choices=MODS, required=True)
    parser.add_argument("--game", required=True)
    parser.add_argument("--loader-version", required=True)
    parser.add_argument("--jar", type=Path, required=True)
    parser.add_argument("--directory", type=Path, required=True)
    args = parser.parse_args()
    root = args.directory.resolve()
    root.mkdir()
    cache = root / "jars"
    cache.mkdir()
    install(args.loader, args.game, args.loader_version, root)
    probe = compile_probe(args.loader, root, cache)
    addons = {
        name: download_mod(name, version, args.loader, args.game, cache)
        for name, version in MODS[args.loader].items()
    }

    scenarios = [
        ([], "auto", False, False, False, "none"),
        (["playerrevive", "creativecore"], "auto", True, False, False, "none"),
        (["gravestone-mod"], "auto", False, True, False, "gravestone"),
        (["corpse"], "auto", False, False, True, "corpse"),
        (["gravestone-mod"], "corpse", False, True, False, "none"),
        (list(addons), "auto", True, True, True, "gravestone"),
        (list(addons), "corpse", True, True, True, "corpse"),
    ]
    for index, (names, preference, revive, grave, corpse, provider) in enumerate(scenarios):
        flags = f"playerrevive={str(revive).lower()}, gravestone={str(grave).lower()}, corpse={str(corpse).lower()}"
        old_skills_file(root / f"smoke-{index}" / "data", 3465 if args.loader == "forge" else 3955)
        jars = [probe, *(addons[name] for name in names)]
        expected = f"Borya recovery: {flags}, provider={provider}"
        boot(root, args.jar.resolve(), jars, {"recovery.provider": preference}, expected,
             index, int(revive) | (2 if provider != "none" else 0), "buy")
    boot(root, args.jar.resolve(), [probe, *addons.values()], {"recovery.provider": "corpse"},
         "Borya recovery: playerrevive=true, gravestone=true, corpse=true, provider=corpse", len(scenarios) - 1, 3, "persist")
    old_skills_file(root / f"smoke-{len(scenarios)}" / "data", 3465 if args.loader == "forge" else 3955)
    boot(root, args.jar.resolve(), [probe, *addons.values()],
         {"recovery.provider": "auto", "gravestone.guide": "false", "gravestone.marker": "false"},
         "Borya recovery: playerrevive=true, gravestone=true, corpse=true, provider=corpse", len(scenarios), 3, "buy")


if __name__ == "__main__":
    main()
