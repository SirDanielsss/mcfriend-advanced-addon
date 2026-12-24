"""Packaged-server Weather2 scenarios for GitHub Actions only (Forge 1.20.1).

Runs the built jar on a dedicated server three ways: without Weather2, with Weather2 and CoroUtil,
and with Weather2 plus `weather2=false` in mcfriend-server.properties. The jars of other mods are
downloaded from Modrinth for the run and are never stored in the repository.
"""

import argparse
import os
from pathlib import Path
import shutil
import time

from serene_seasons import install_loader, install_mod, running

TARGET = "forge-1.20.1"
WEATHER2 = ("weather-storms-tornadoes", "1.20.1-2.8.3")
COROUTIL = ("coroutil", "1.20.1-1.3.7")
TAG = "@e[tag=ci_weather,limit=1]"
DIARY = '{"Журнал":[{"дело":"Weather2"}]}'
SUMMON = 'summon mcfriend:borya 5 100 5 {NoAI:1b,NoGravity:1b,PersistenceRequired:1b,Tags:["ci_weather"]}'


def prepare(directory, jar):
    mods = directory / "mods"
    mods.mkdir(parents=True, exist_ok=True)
    (directory / "config").mkdir(exist_ok=True)
    for previous in mods.glob("*.jar"):
        previous.unlink()
    shutil.copyfile(jar, mods / "mcfriend.jar")


def fresh_world(directory):
    shutil.rmtree(directory / "world", ignore_errors=True)


def settings(directory, text):
    (directory / "config" / "mcfriend-server.properties").write_text(text, encoding="utf-8")


def storm(server, command, x):
    server.send(f"execute positioned {x} 100 5 run weather2 summon {command}")


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("jar", type=Path)
    parser.add_argument("directory", type=Path)
    args = parser.parse_args()
    directory = args.directory.resolve()
    directory.mkdir(parents=True, exist_ok=True)
    (directory / "eula.txt").write_text("eula=true\n", encoding="ascii")
    (directory / "server.properties").write_text(
        "online-mode=false\nserver-ip=127.0.0.1\nlevel-type=flat\nview-distance=4\n", encoding="ascii")
    prepare(directory, args.jar)
    java = os.environ.get("JAVA", "java")
    command = install_loader(directory, TARGET, java)

    # Without Weather2 the mod starts as before and keeps the integration off.
    settings(directory, "")
    fresh_world(directory)
    with running(directory, command, "without-weather2") as server:
        server.send("forceload add 0 0")
        server.send(SUMMON)
        server.condition(f"if entity {TAG}", "CI_WEATHER2_ABSENT_BORYA")
    if "Weather2 integration" in (directory / "without-weather2.log").read_text(encoding="utf-8", errors="replace"):
        raise RuntimeError("Weather2 integration reported itself without Weather2")

    for project, version in (COROUTIL, WEATHER2):
        install_mod(directory, project, version, "forge", "1.20.1")

    # A distant tornado is ignored; a close one is noticed once and written to the diary.
    settings(directory, "")
    fresh_world(directory)
    with running(directory, command, "with-weather2") as server:
        server.send("forceload add 0 0")
        server.send("gamerule doMobSpawning false")
        server.send(SUMMON)
        server.condition(f"if entity {TAG}", "CI_WEATHER2_BORYA")
        server.send("weather2 kill_all_storms")
        storm(server, "tornado_f1", 900)
        time.sleep(8)
        server.send(f"execute unless entity @e[tag=ci_weather,nbt={DIARY}] run say CI_WEATHER2_FAR_IGNORED")
        server.await_log("CI_WEATHER2_FAR_IGNORED", 10)
        server.send("weather2 kill_all_storms")
        storm(server, "tornado_f1", 5)
        server.condition(f"if entity @e[tag=ci_weather,nbt={DIARY}]", "CI_WEATHER2_TORNADO_NOTICED")
        server.send("weather2 kill_all_storms")

    # The switch turns the whole integration off even with the mod installed.
    settings(directory, "weather2=false\n")
    fresh_world(directory)
    with running(directory, command, "switched-off") as server:
        server.send("forceload add 0 0")
        server.send(SUMMON)
        server.condition(f"if entity {TAG}", "CI_WEATHER2_OFF_BORYA")
        storm(server, "tornado_f1", 5)
        time.sleep(8)
        server.send(f"execute unless entity @e[tag=ci_weather,nbt={DIARY}] run say CI_WEATHER2_SWITCH_OFF")
        server.await_log("CI_WEATHER2_SWITCH_OFF", 10)


if __name__ == "__main__":
    main()
