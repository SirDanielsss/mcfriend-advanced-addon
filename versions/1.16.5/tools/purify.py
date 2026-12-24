#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""Purify common: replace direct Fabric API calls with the platform SPI.
Mechanical, idempotent. Tricky event/registry lambdas are left for hand fixes
(they surface as remaining fabric imports / compile errors).
Usage: python tools/purify.py"""
import os, re
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
COMMON = os.path.join(ROOT, "common", "src", "main", "java")

RULES = [
    # relocated payload/codec types (were fake net.minecraft shims)
    (r"import net\.minecraft\.network\.packet\.CustomPayload;", "import net.donila.friend.net.CustomPayload;"),
    (r"import net\.minecraft\.network\.codec\.PacketCodec;", "import net.donila.friend.net.PacketCodec;"),
    (r"net\.minecraft\.network\.packet\.CustomPayload", "net.donila.friend.net.CustomPayload"),
    (r"net\.minecraft\.network\.codec\.PacketCodec", "net.donila.friend.net.PacketCodec"),
    # networking -> SPI
    (r"\bNet\.sendToServer\(", "Platform.get().sendToServer("),
    (r"\bNet\.send\(", "Platform.get().sendToPlayer("),
    (r"\bNet\.canSend\(", "Platform.get().canSend("),
    (r"\bNet\.registerGlobalReceiver\(", "Platform.get().network().onServer("),
    (r"PayloadTypeRegistry\.playS2C\(\)\.register\(", "Platform.get().network().s2c("),
    (r"PayloadTypeRegistry\.playC2S\(\)\.register\(", "Platform.get().network().c2s("),
    # platform services
    (r"FabricLoader\.getInstance\(\)\.getEnvironmentType\(\) == EnvType\.CLIENT", "Platform.get().isClient()"),
    (r"FabricLoader\.getInstance\(\)\.isDevelopmentEnvironment\(\)", "Platform.get().isDevelopment()"),
    (r"FabricLoader\.getInstance\(\)\.getGameDir\(\)", "Platform.get().gameDir()"),
    (r"FabricLoader\.getInstance\(\)\.getConfigDir\(\)", "Platform.get().configDir()"),
    (r"FabricLoader\.getInstance\(\)\.isModLoaded\(", "Platform.get().isModLoaded("),
    # lifecycle / tick events (Consumer signatures match)
    (r"ServerTickEvents\.START_SERVER_TICK\.register\(", "Platform.get().events().serverTickStart("),
    (r"ServerTickEvents\.END_SERVER_TICK\.register\(", "Platform.get().events().serverTickEnd("),
    (r"ServerTickEvents\.END_WORLD_TICK\.register\(", "Platform.get().events().worldTickEnd("),
    (r"ServerLifecycleEvents\.SERVER_STARTING\.register\(", "Platform.get().events().serverStarting("),
    (r"ServerLifecycleEvents\.SERVER_STARTED\.register\(", "Platform.get().events().serverStarted("),
    (r"ServerLifecycleEvents\.SERVER_STOPPING\.register\(", "Platform.get().events().serverStopping("),
    (r"ServerLifecycleEvents\.SERVER_STOPPED\.register\(", "Platform.get().events().serverStopped("),
    (r"ServerWorldEvents\.LOAD\.register\(", "Platform.get().events().worldLoad("),
    (r"ServerEntityEvents\.ENTITY_LOAD\.register\(", "Platform.get().events().entityLoad("),
    (r"ServerEntityEvents\.ENTITY_UNLOAD\.register\(", "Platform.get().events().entityUnload("),
    # interaction events (signatures match SPI functional interfaces)
    (r"UseBlockCallback\.EVENT\.register\(", "Platform.get().events().useBlock("),
    (r"AttackBlockCallback\.EVENT\.register\(", "Platform.get().events().attackBlock("),
    (r"AttackEntityCallback\.EVENT\.register\(", "Platform.get().events().attackEntity("),
    (r"UseEntityCallback\.EVENT\.register\(", "Platform.get().events().useEntity("),
    (r"UseItemCallback\.EVENT\.register\(", "Platform.get().events().useItem("),
    (r"PlayerBlockBreakEvents\.AFTER\.register\(", "Platform.get().events().blockBroken("),
    (r"ServerLivingEntityEvents\.AFTER_DAMAGE\.register\(", "Platform.get().events().livingDamaged("),
    (r"ServerLivingEntityEvents\.AFTER_DEATH\.register\(", "Platform.get().events().livingDeath("),
    (r"ServerEntityWorldChangeEvents\.AFTER_PLAYER_CHANGE_WORLD\.register\(", "Platform.get().events().playerChangedWorld("),
    (r"CommandRegistrationCallback\.EVENT\.register\(", "Platform.get().events().registerCommands("),
    # tags
    (r"ConventionalBlockTags\.ORES", "Platform.get().registry().conventionalOres()"),
]

DROP_IMPORTS = [
    r"import net\.fabricmc[^;]+;\n",
    r"import net\.donila\.friend\.net\.Net;\n",
]


def fix(path):
    t = open(path, encoding="utf-8").read(); o = t
    for p, r in RULES:
        t = re.sub(p, r, t)
    for p in DROP_IMPORTS:
        t = re.sub(p, "", t)
    if "Platform.get()" in t and "import net.donila.friend.platform.Platform;" not in t:
        ls = t.split("\n")
        for i, l in enumerate(ls):
            if l.startswith("package "):
                ls.insert(i + 1, "import net.donila.friend.platform.Platform;"); break
        t = "\n".join(ls)
    if t != o:
        open(path, "w", encoding="utf-8", newline="\n").write(t); return True
    return False


ch = tot = 0
for dp, _d, fn in os.walk(COMMON):
    for n in fn:
        if n.endswith(".java"):
            tot += 1; ch += fix(os.path.join(dp, n))
print(f"purify: {ch}/{tot} files changed")
rem = 0
for dp, _d, fn in os.walk(COMMON):
    for n in fn:
        if n.endswith(".java"):
            rem += len(re.findall(r"import net\.fabricmc", open(os.path.join(dp, n), encoding="utf-8").read()))
print("remaining fabric imports:", rem)