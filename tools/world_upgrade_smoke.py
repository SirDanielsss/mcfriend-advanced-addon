"""Save a fixture on the previous released JAR and reopen that world in GitHub Actions."""

import argparse
import gzip
import hashlib
import os
from pathlib import Path
import shutil
import struct

from ci.serene_seasons import download, install_loader, install_mod, running
from recovery_smoke import nbt_string, old_skills_file


BASELINE = "1.0.8"
RELEASE = "https://github.com/Sollarix-Software/mcfriend-advanced/releases/download"
DIGESTS = {
    "fabric-1.16.5": "d44164f9b278f5eeccd7abacbaec8cb6fcc11c0b7bae332ed7e28d4d43cefe56",
    "forge-1.16.5": "26551963703d05226d0b3922eb84c3ceba341e0c81499370c2ef26991113a704",
    "forge-1.20.1": "456eec615207b7765c6e9f2f529a025e2be2db87f7805e0034033e2134f8105d",
    "neoforge-1.20.1": "120eee5aef7a2d72402c29d1863aa5b10235aaf39603c4ac2cdd0adc27cd91d5",
    "fabric-1.21.1": "5f2750026ac1ffbd83f7ac428c3a6dff789a69616d01a6e19c1ad4420a1aa53d",
    "forge-1.21.1": "4c888d04323e5a605d2b4a7a930d98745faf335e3a77dc6f06f8ea23d55c58e0",
    "neoforge-1.21.1": "7d29cfbb28ee5065ebfb5e96ffc7191053175f2d3c9c18c96df84ad8828bfaa4",
}
DATA_VERSIONS = {"1.16.5": 2586, "1.20.1": 3465, "1.21.1": 3955}
SKILLS = ("borya.и1", "borya.bag_2")
LIVED = 36000
SPENT = 2
WORLD = "ci-upgrade"
ENTITY = "@e[type=mcfriend:borya,tag=ci_upgrade,limit=1]"
HOME = '"чей":[I;1,2,3,4],x:5.0d,z:5.0d,"низ":100,"верх":110'


def fixture(minecraft):
    def item(name, count):
        base = f'id:"minecraft:{name}"'
        if minecraft == "1.21.1":
            return f"{base},count:{count}" if count != 1 else base
        return f"{base},Count:{count}b"

    tier = "HOME" if minecraft == "1.16.5" else "ДОМ"
    home = f'{{"ступень":"{tier}",{HOME}}}'
    # A duplicate of the held tool is intentionally moved to the spare slot in live ticks.
    bag = f'[{{"Место":12b,{item("diamond", 7)}}},{{"Место":33b,{item("arrow", 13)}}}]'
    hand_items = f'[{{{item("wooden_axe", 1)}}},{{}}]'
    return {"HOME": f'"Дом":{home}', "BAG": f'"Мешок":{bag}', "HELD_TOOL": f"HandItems:{hand_items}"}


def skills_checkpoint(path):
    data = gzip.decompress(path.read_bytes())
    # Match the named tags in the fixture, including NBT type and key length.
    for skill in SKILLS:
        if nbt_string(skill) not in data:
            raise RuntimeError(f"Saved skill is missing: {skill}")
    for kind, field, fmt in ((3, "очкиБориВзято", ">i"), (4, "прожито", ">q")):
        name = bytes((kind,)) + nbt_string(field)
        offset = data.index(name) + len(name)
        value, = struct.unpack_from(fmt, data, offset)
        if kind == 3 and value != SPENT:
            raise RuntimeError(f"Spent skill points changed: {value}")
        if kind == 4:
            print(f"Saved lived ticks: {value}", flush=True)
            return value


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("target", choices=sorted(DIGESTS))
    parser.add_argument("jar", type=Path)
    parser.add_argument("directory", type=Path)
    args = parser.parse_args()
    directory = args.directory.resolve()
    target = args.target
    loader, minecraft = target.split("-", 1)
    mods = directory / "mods"
    mods.mkdir(parents=True)
    data = directory / WORLD / "data"
    old_skills_file(data, DATA_VERSIONS[minecraft], SKILLS, LIVED, SPENT)

    baseline_name = f"mcfriend-{BASELINE}-{minecraft}-{loader}.jar"
    baseline = directory / baseline_name
    download(f"{RELEASE}/v{BASELINE}/{baseline_name}", baseline)
    if hashlib.sha256(baseline.read_bytes()).hexdigest() != DIGESTS[target]:
        raise RuntimeError(f"Unexpected digest for {baseline_name}")

    jdk = "JAVA_HOME_8_X64" if target == "forge-1.16.5" else "JAVA_HOME_17_X64" if minecraft == "1.20.1" else None
    java = "java"
    if jdk:
        java_bin = Path(os.environ[jdk]) / "bin"
        os.environ["PATH"] = str(java_bin) + os.pathsep + os.environ["PATH"]
        java = str(java_bin / "java")
    command = install_loader(directory, target, java)
    if target == "fabric-1.16.5":
        install_mod(directory, "fabric-api", "0.42.0+1.16", loader, minecraft)
    elif loader == "fabric":
        version = "0.116.15+1.21.1"
        download(f"https://maven.fabricmc.net/net/fabricmc/fabric-api/fabric-api/{version}/fabric-api-{version}.jar",
                 mods / "fabric-api.jar")

    (directory / "eula.txt").write_text("eula=true\n", encoding="ascii")
    (directory / "user_jvm_args.txt").write_text("-Xmx2G\n", encoding="ascii")
    (directory / "server.properties").write_text(
        f"online-mode=false\nserver-ip=127.0.0.1\nserver-port=0\nlevel-name={WORLD}\n"
        "level-type=flat\nview-distance=4\nspawn-monsters=false\n",
        encoding="ascii",
    )

    last_progress = LIVED
    for phase, jar in (("before", baseline), ("after", args.jar)):
        print(f"{target} {phase}: {jar.name} sha256:{hashlib.sha256(jar.read_bytes()).hexdigest()}", flush=True)
        shutil.copy2(jar, mods / "mcfriend.jar")
        with running(directory, command, phase) as server:
            if phase == "before":
                server.send("forceload add 0 0")
                ready = "if block 5 100 5 minecraft:air" if minecraft == "1.16.5" else "if loaded 5 101 5"
                server.condition(ready, "CI_UPGRADE_CHUNK_READY")
                server.send("fill 0 100 0 15 100 15 minecraft:stone")
                server.send("setworldspawn 5 101 5")
                server.send("gamerule spawnRadius 0")
                server.send("gamerule doMobSpawning false")
                attributes = 'NoAI:1b,NoGravity:1b,PersistenceRequired:1b,Tags:["ci_upgrade"]'
                state = ",".join(fixture(minecraft).values())
                server.send(f"summon mcfriend:borya 5.5 101 5.5 {{{attributes},{state}}}")
            server.condition(f"if entity {ENTITY}", f"CI_UPGRADE_ENTITY_{phase.upper()}")
            server.send(f"data get entity {ENTITY}")
            for marker, fragment in fixture(minecraft).items():
                server.condition(f"if entity {ENTITY[:-1]},nbt={{{fragment}}}]", f"CI_UPGRADE_{marker}_{phase.upper()}")

        progress = skills_checkpoint(data / "mcfriend_skills.dat")
        if progress <= last_progress:
            raise RuntimeError(f"{target} {phase}: saved lived time did not advance from {last_progress} to {progress}")
        last_progress = progress

    print(f"CI_WORLD_UPGRADE_OK {target}", flush=True)


if __name__ == "__main__":
    main()
