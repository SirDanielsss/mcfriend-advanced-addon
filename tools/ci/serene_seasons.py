"""Packaged-server integration scenarios for GitHub Actions only."""

import argparse
from contextlib import contextmanager
import hashlib
import json
import os
from pathlib import Path
import shutil
import subprocess
import time
from urllib.parse import urlencode

from cached_download import download_file, download_json


API = "https://api.modrinth.com/v2"
SERENE = {
    "fabric-1.21.1": ("10.1.0.9", "2.1.0.0"),
    "forge-1.21.1": ("10.1.0.9", "2.1.0.0"),
    "neoforge-1.21.1": ("10.1.0.9", "2.1.0.0"),
    "forge-1.20.1": ("9.1.0.3", "0.0.1.1"),
    "forge-1.16.5": ("4.0.1.91", None),
}
TOUGH_AS_NAILS = {
    "fabric-1.21.1": "10.1.0.13",
    "forge-1.21.1": "10.1.0.5",
    "neoforge-1.21.1": "10.1.0.13",
    "forge-1.20.1": "9.2.0.171",
    "forge-1.16.5": "4.1.0.9",
}
FORGE = {
    "forge-1.21.1": "1.21.1-52.1.20",
    "forge-1.20.1": "1.20.1-47.4.28",
    "forge-1.16.5": "1.16.5-36.2.39",
}
TAG = "@e[tag=ci_seasons,limit=1]"
WORLD_PREFIX = '{McFriendSeasons:{"minecraft:overworld":'


def download(url, output=None):
    if output is not None:
        download_file(url, output)
        return None
    return download_json(url)


def install_mod(directory, project, version, loader, minecraft):
    query = urlencode({"loaders": json.dumps([loader]), "game_versions": json.dumps([minecraft])})
    versions = download(f"{API}/project/{project}/version?{query}")
    release = next((v for v in versions if v["version_number"] == version), None)
    if release is None:
        raise RuntimeError(f"No {project} {version} release for {loader} {minecraft}")
    files = release["files"]
    primary = next((file for file in files if file["primary"]), None)
    if primary is None and len(files) == 1:
        primary = files[0]
    if primary is None:
        raise RuntimeError(f"No primary file for {project} {version}")
    jar = directory / "mods" / f"{project}.jar"
    download(primary["url"], jar)
    if hashlib.sha512(jar.read_bytes()).hexdigest() != primary["hashes"]["sha512"]:
        raise RuntimeError(f"SHA-512 mismatch for {project}")
    print(f"Installed {project} {version} ({release['id']})")
    return release


def install_loader(directory, target, java):
    loader, minecraft = target.split("-", 1)
    if loader == "fabric":
        download(f"https://meta.fabricmc.net/v2/versions/loader/{minecraft}/0.19.3/1.0.3/server/jar",
                 directory / "launcher.jar")
        return [java, "-Xmx2G", "-jar", "launcher.jar", "nogui"]
    if loader == "forge":
        version = FORGE[target]
        installer = f"https://maven.minecraftforge.net/net/minecraftforge/forge/{version}/forge-{version}-installer.jar"
    elif target == "neoforge-1.20.1":
        version = "1.20.1-47.1.106"
        installer = f"https://maven.neoforged.net/releases/net/neoforged/forge/{version}/forge-{version}-installer.jar"
    else:
        version = "21.1.209"
        installer = f"https://maven.neoforged.net/releases/net/neoforged/neoforge/{version}/neoforge-{version}-installer.jar"
    download(installer, directory / "installer.jar")
    last_error = None
    for attempt in range(1, 5):
        try:
            subprocess.run([java, "-jar", "installer.jar", "--installServer"], cwd=directory, check=True, timeout=360)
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
    if minecraft == "1.16.5":
        return [java, "-Xmx2G", "-jar", f"forge-{version}.jar", "nogui"]
    return ["bash", "run.sh", "nogui"]


class Server:
    def __init__(self, process, log):
        self.process = process
        self.log = log

    def send(self, line):
        self.process.stdin.write(line + "\n")
        self.process.stdin.flush()

    def await_log(self, marker, seconds=100):
        deadline = time.monotonic() + seconds
        while time.monotonic() < deadline and self.process.poll() is None:
            if marker in self.log.read_text(encoding="utf-8", errors="replace"):
                print(marker)
                return
            time.sleep(0.5)
        raise RuntimeError(f"Server did not report {marker}")

    def condition(self, expr, marker):
        for _ in range(35):
            self.send(f"execute {expr} run say {marker}")
            try:
                self.await_log(marker, 1)
                return
            except RuntimeError:
                if self.process.poll() is not None:
                    raise
        raise RuntimeError(f"Scenario did not reach {marker}: {expr}")

    def memory(self, value, marker):
        nbt = WORLD_PREFIX + value + "}}"
        self.condition(f"if entity {TAG[:-1]},nbt={nbt}]", marker)


@contextmanager
def running(directory, command, phase):
    log = directory / f"{phase}.log"
    with log.open("w", encoding="utf-8") as output:
        process = subprocess.Popen(command, cwd=directory, stdin=subprocess.PIPE, stdout=output,
                                   stderr=subprocess.STDOUT, text=True, encoding="utf-8")
        server = Server(process, log)
        try:
            server.await_log('For help, type "help"', 200)
            yield server
            server.send("stop")
            if process.wait(timeout=45):
                raise RuntimeError("Server exited with an error")
            if "Serene Seasons API unavailable" in log.read_text(encoding="utf-8"):
                raise RuntimeError("The installed Serene Seasons API was not usable")
        except Exception:
            print("\n".join(log.read_text(encoding="utf-8", errors="replace").splitlines()[-120:]))
            raise
        finally:
            if process.poll() is None:
                process.kill()
                process.wait()


def supported_scenarios(directory, command, legacy, probe):
    def set_season(server, season):
        server.send("season set " + season)
        if legacy:
            server.send("season set " + season.upper())

    with running(directory, command, "enabled") as server:
        server.send("forceload add 0 0")
        server.send("gamerule doMobSpawning false")
        set_season(server, "early_spring")
        server.send('summon mcfriend:borya 5 100 5 {NoAI:1b,NoGravity:1b,PersistenceRequired:1b,Tags:["ci_seasons"]}')
        server.condition(f"if entity {TAG}", "CI_SEASONS_ENTITY")
        server.memory('{Season:"SPRING"}', "CI_SEASONS_BASELINE")
        set_season(server, "mid_autumn")
        server.memory('{Season:"AUTUMN"}', "CI_SEASONS_AUTUMN")
        diary = '{Журнал:[{что:"смена сезона",дело:"Serene Seasons"}]}'
        # Quote the two localized NBT keys for the legacy SNBT parser.
        diary = diary.replace("Журнал:", '"Журнал":').replace("что:", '"что":').replace("дело:", '"дело":')
        server.condition(f"if entity {TAG[:-1]},nbt={diary}]", "CI_SEASONS_DIARY")
        if probe:
            server.send("mcfriend_seasons_stock_test")
            server.await_log("CI_SEASONS_RESERVES_OK", 12)
            server.send("mcfriend_seasons_messages_test")
            server.await_log("CI_SEASONS_MESSAGES_OK", 12)
        set_season(server, "late_winter")
        server.memory('{Season:"WINTER"}', "CI_SEASONS_WINTER")
        if probe:
            server.send("fill 2 -11 5 8 -11 11 minecraft:stone")
            server.condition("if block 5 -11 8 minecraft:stone", "CI_SEASONS_ROOF_READY")
            time.sleep(2)
            server.send("mcfriend_seasons_test")
            server.await_log("CI_SEASONS_CROPS_OK", 12)
        server.send("setblock 5 99 5 minecraft:stone")
        server.send("weather rain 120")
        server.send(f"data merge entity {TAG} {{NoAI:0b}}")
        server.memory('{Season:"WINTER",Snow:1b}', "CI_SEASONS_FIRST_SNOW")
        server.send(f"data merge entity {TAG} {{NoAI:1b}}")
        server.send("weather clear 120")

    with running(directory, command, "restart") as server:
        server.condition(f"if entity {TAG}", "CI_SEASONS_RELOADED")
        server.memory('{Season:"WINTER",Snow:1b}', "CI_SEASONS_PERSISTED")

    config = directory / "config" / "mcfriend-server.properties"
    config.write_text("sereneseasons=false\n", encoding="utf-8")
    with running(directory, command, "disabled") as server:
        server.condition(f"if entity {TAG}", "CI_SEASONS_RELOADED_DISABLED")
        set_season(server, "early_summer")
        time.sleep(6)
        server.memory('{Season:"WINTER"}', "CI_SEASONS_DISABLED")


def run_component_switches(directory, command):
    cases = (
        ("behavior", "mid_autumn", "AUTUMN", "mcfriend_seasons_stock_test", "CI_SEASONS_RESERVES_OK"),
        ("diary", "mid_autumn", "AUTUMN", "mcfriend_seasons_messages_test", "CI_SEASONS_MESSAGES_OK"),
        ("remarks", "mid_autumn", "AUTUMN", "mcfriend_seasons_messages_test", "CI_SEASONS_MESSAGES_OK"),
        ("crops", "late_winter", "WINTER", "mcfriend_seasons_test", "CI_SEASONS_CROPS_OK"),
    )
    config = directory / "config" / "mcfriend-server.properties"
    for part, sub_season, season, test, marker in cases:
        config.write_text(f"sereneseasons.{part}=false\n", encoding="utf-8")
        with running(directory, command, f"disabled-{part}") as server:
            server.condition(f"if entity {TAG}", "CI_SEASONS_SWITCH_READY")
            server.send(f"season set {sub_season}")
            server.memory(f'{{Season:"{season}"}}', "CI_SEASONS_SWITCH_PHASE")
            server.send(test)
            server.await_log(marker, 12)


def run_inventory_and_tough_as_nails(directory, command, target, probe):
    loader, minecraft = target.split("-", 1)
    test_borya = "@e[tag=ci_inventory,limit=1]"
    with running(directory, command, "without-tough-as-nails") as server:
        server.send("forceload add 0 0")
        server.send('summon mcfriend:borya 5 100 5 {NoAI:1b,NoGravity:1b,PersistenceRequired:1b,Tags:["ci_inventory"]}')
        server.condition(f"if entity {test_borya}", "CI_WITHOUT_TAN")
        if probe:
            server.send("mcfriend_inventory_test gift")
            server.await_log("CI_INVENTORY_GIFT_KEEPS_STACKS", 15)
            server.send("mcfriend_inventory_test prepare")
            server.await_log("CI_INVENTORY_PREPARED", 15)

    install_mod(directory, "tough-as-nails", TOUGH_AS_NAILS[target], loader, minecraft)
    with running(directory, command, "with-tough-as-nails") as server:
        server.await_log("Tough As Nails thirst API ready")
        if minecraft != "1.16.5":
            server.await_log("Tough As Nails temperature API ready")
        server.condition(f"if entity {test_borya}", "CI_WITH_TAN")
        if probe:
            server.send("mcfriend_inventory_test verify")
            server.await_log("CI_INVENTORY_RELOADED", 15)
            server.send("mcfriend_tool_gift_test")
            server.await_log("CI_TOOL_GIFT_RETURNS_TO_DONOR", 15)
            server.send("mcfriend_tough_as_nails_test")
            server.await_log("CI_TAN_PLAYER_STATUS_OK", 15)
    (directory / "mods" / "tough-as-nails.jar").unlink()


def run_harvest_and_felling(directory, command):
    for project, version in (("dynamictrees", "1.20.1-1.4.11"), ("farmers-delight", "1.20.1-1.2.9")):
        install_mod(directory, project, version, "forge", "1.20.1")
    (directory / "config" / "mcfriend-server.properties").write_text("sereneseasons=true\n", encoding="utf-8")
    with running(directory, command, "combined-harvest") as server:
        server.send("forceload add 16 0")
        server.condition("if loaded 25 100 8", "CI_SEASONS_WORKSITE_LOADED")
        server.send("fill 16 99 0 31 99 15 minecraft:dirt")
        server.send("gamerule mobGriefing true")
        server.send("dt settree 25 99 8 dynamictrees:oak JP 0 15")
        server.send("season set mid_autumn")
        server.memory('{Season:"AUTUMN"}', "CI_SEASONS_WORKSITE_AUTUMN")
        server.send("mcfriend_seasons_felling_test")
        server.await_log("CI_SEASONS_DYNAMIC_TREE_OK", 12)
        server.send("season set late_winter")
        server.memory('{Season:"WINTER"}', "CI_SEASONS_WORKSITE_WINTER")
        server.send("mcfriend_seasons_harvest_test")
        server.await_log("CI_SEASONS_HARVEST_OK", 12)


def run_fabric_felling(directory, command):
    install_mod(directory, "forge-config-api-port", "v21.1.6-1.21.1-Fabric", "fabric", "1.21.1")
    install_mod(directory, "dynamictrees", "1.7.2-BETA", "fabric", "1.21.1")
    with running(directory, command, "fabric-dynamic-trees") as server:
        server.send("forceload add 16 0 47 15")
        server.condition("if loaded 25 100 8", "CI_FABRIC_DYNAMIC_TREES_SITE_LOADED")
        server.send("gamerule doMobSpawning false")
        server.send("gamerule mobGriefing true")
        server.send("fill 16 99 0 31 99 15 minecraft:dirt")
        server.send("dt settree 25 99 8 dynamictrees:oak JP 0 15")
        server.send('summon mcfriend:borya 21.5 100 8.5 {NoAI:1b,NoGravity:1b,Tags:["ci_dynamic_trees"]}')
        server.condition("if entity @e[tag=ci_dynamic_trees,limit=1]", "CI_FABRIC_DYNAMIC_TREES_ENTITY")
        server.send("mcfriend_test_dynamic_trees")
        server.await_log("CI_FABRIC_DYNAMIC_TREES_OK", 12)


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("target", choices=[*SERENE, "fabric-1.16.5"])
    parser.add_argument("jar", type=Path)
    parser.add_argument("directory", type=Path)
    parser.add_argument("--probe", type=Path)
    parser.add_argument("--dynamic-trees-only", action="store_true")
    args = parser.parse_args()
    if args.dynamic_trees_only and args.target != "fabric-1.21.1":
        parser.error("--dynamic-trees-only requires fabric-1.21.1")
    directory = args.directory.resolve()
    (directory / "mods").mkdir(parents=True, exist_ok=True)
    (directory / "config").mkdir(exist_ok=True)
    (directory / "eula.txt").write_text("eula=true\n", encoding="ascii")
    (directory / "server.properties").write_text(
        "online-mode=false\nserver-ip=127.0.0.1\nlevel-type=flat\nview-distance=4\n",
        encoding="ascii",
    )
    shutil.copyfile(args.jar, directory / "mods" / "mcfriend.jar")
    if args.probe:
        shutil.copyfile(args.probe, directory / "mods" / "seasons-probe.jar")
    loader, minecraft = args.target.split("-", 1)
    legacy = args.target == "forge-1.16.5"
    java = str(Path(os.environ["JAVA_HOME_8_X64"]) / "bin/java") if legacy else "java"
    command = install_loader(directory, args.target, java)
    if args.target == "fabric-1.16.5":
        install_mod(directory, "fabric-api", "0.42.0+1.16", loader, minecraft)
    elif loader == "fabric":
        version = "0.116.15+1.21.1"
        download(f"https://maven.fabricmc.net/net/fabricmc/fabric-api/fabric-api/{version}/fabric-api-{version}.jar",
                 directory / "mods" / "fabric-api.jar")
    if args.dynamic_trees_only:
        run_fabric_felling(directory, command)
        return
    if args.target not in SERENE:
        with running(directory, command, "without-mod") as server:
            server.send("forceload add 0 0")
            server.send('summon mcfriend:borya 5 100 5 {NoAI:1b,NoGravity:1b,Tags:["ci_seasons"]}')
            server.condition(f"if entity {TAG}", "CI_SEASONS_BASE_GAME")
        return

    serene, glitchcore = SERENE[args.target]
    if glitchcore is not None:
        install_mod(directory, "glitchcore", glitchcore, loader, minecraft)
    run_inventory_and_tough_as_nails(directory, command, args.target, args.probe)
    with (directory / "server.properties").open("a", encoding="ascii") as properties:
        properties.write("\nlevel-name=seasons\n")
    install_mod(directory, "serene-seasons", serene, loader, minecraft)
    supported_scenarios(directory, command, legacy, args.probe)
    if args.probe:
        run_harvest_and_felling(directory, command)
        run_component_switches(directory, command)
    if args.target == "neoforge-1.21.1":
        for project, version in (
            ("dynamictrees", "1.7.1"),
            ("farmers-delight", "1.21.1-1.2.9"),
            ("coroutil", "1.21.0-1.3.8"),
            ("zombie-awareness", "1.21.0-1.13.2"),
        ):
            install_mod(directory, project, version, loader, minecraft)
        (directory / "config" / "mcfriend-server.properties").write_text("sereneseasons=true\n", encoding="utf-8")
        with running(directory, command, "combined") as server:
            server.condition(f"if entity {TAG}", "CI_SEASONS_COMBINED_ENTITY")
            server.send("season set early_spring")
            server.memory('{Season:"SPRING"}', "CI_SEASONS_COMBINED_TRANSITION")
            server.send("fillbiome 0 96 0 15 112 15 minecraft:jungle")
            server.send("season set early_summer")
            server.memory('{Season:"SUMMER",Tropical:"DRY"}', "CI_SEASONS_TROPICAL_CALENDAR")
            dry = '{"Журнал":[{"с":"Начался сухой сезон","дело":"Serene Seasons"}]}'
            server.condition(f"if entity {TAG[:-1]},nbt={dry}]", "CI_SEASONS_TROPICAL_DIARY")
            server.send("fillbiome 0 96 0 15 112 15 minecraft:plains")
            server.send('summon mcfriend:borya 8 100 8 {NoAI:1b,NoGravity:1b,Health:8.0f}')
            server.condition("if entity @e[type=zombieawareness:scent]", "CI_SEASONS_ZOMBIE_SCENT")


if __name__ == "__main__":
    main()
