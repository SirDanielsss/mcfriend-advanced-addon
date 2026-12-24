#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""Strips the temporary diagnostics from the Forge glue (traces, probes)."""
import io
import os
import re
import sys

sys.stdout.reconfigure(encoding="utf-8")
HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(HERE)
GLUE = os.path.join(ROOT, "forge", "src", "main", "java", "net", "donila", "friend", "forge")


def strip_lines(path, patterns):
    text = io.open(path, encoding="utf-8").read()
    original = text
    out = []
    skip_block = False
    for line in text.split("\n"):
        if any(re.search(p, line) for p in patterns):
            continue
        out.append(line)
    text = "\n".join(out)
    if text != original:
        io.open(path, "w", encoding="utf-8", newline="\n").write(text)
        return True
    return False


def drop_method(text, name):
    """Removes a whole method by brace matching."""
    match = re.search(r"\n[ \t]*(?:/\*\*.*?\*/\n[ \t]*)?(?:private|public|static|final|\s)*[\w<>\[\], .]+\s+"
                      + re.escape(name) + r"\s*\([^)]*\)\s*\{", text, re.S)
    if not match:
        return text
    start = match.start()
    i = text.index("{", match.start())
    depth = 0
    while i < len(text):
        if text[i] == "{":
            depth += 1
        elif text[i] == "}":
            depth -= 1
            if depth == 0:
                break
        i += 1
    return text[:start] + text[i + 1:]


def clean_forge_client():
    path = os.path.join(GLUE, "ForgeClient.java")
    text = io.open(path, encoding="utf-8").read()
    text = drop_method(text, "probeKeys")
    text = text.replace("        Minecraft minecraft = Minecraft.getInstance();\n        probeKeys(minecraft);\n",
                        "        Minecraft minecraft = Minecraft.getInstance();\n")
    text = text.replace("    private static boolean keysListed;\n\n", "")
    text = re.sub(r'\n *System\.out\.println\("\[MCFRIEND\][^;]*;', "", text)
    io.open(path, "w", encoding="utf-8", newline="\n").write(text)
    print("ForgeClient cleaned")


def clean_forge_network():
    path = os.path.join(GLUE, "ForgeNetwork.java")
    text = io.open(path, encoding="utf-8").read()
    text = re.sub(r'\n *System\.out\.println\("\[MCFRIEND-NET\][^;]*;', "", text)
    io.open(path, "w", encoding="utf-8", newline="\n").write(text)
    print("ForgeNetwork cleaned")


def clean_forge_events():
    path = os.path.join(GLUE, "ForgeEvents.java")
    text = io.open(path, encoding="utf-8").read()
    text = text.replace("        if (event.phase == TickEvent.Phase.END) {\n            sampleBorya(server);\n        }\n", "")
    text = drop_method(text, "sampleBorya")
    text = text.replace("    private static int sample;\n", "")
    text = text.replace("    private static double lastX;\n", "")
    text = text.replace("    private static double lastY;\n", "")
    text = text.replace("    private static double lastZ;\n", "")
    io.open(path, "w", encoding="utf-8", newline="\n").write(text)
    print("ForgeEvents cleaned")


def clean_entry():
    path = os.path.join(GLUE, "McFriendForge.java")
    text = io.open(path, encoding="utf-8").read()
    text = re.sub(r'\n *trace\("[^"]*"\);', "", text)
    text = re.sub(r'\n *trace\("([^"]*)" \+ fault\);', "", text)
    text = drop_method(text, "warmUp")
    text = text.replace("    /** Forces static initialisation so deferred registrations happen while it is legal. */\n", "")
    text = re.sub(r'\n *private static void trace\(String message\) \{\n.*?\n    \}\n', "\n", text, flags=re.S)
    text = text.replace("        warmUp(\"net.donila.friend.entity.BoryaBag\",\n"
                        "                \"net.donila.friend.okno.\\u041e\\u043a\\u043d\\u043e\\u0411\\u043e\\u0440\\u0438\");\n", "")
    text = text.replace("            trace(\"common init ok\");\n", "")
    io.open(path, "w", encoding="utf-8", newline="\n").write(text)
    print("McFriendForge cleaned")


if __name__ == "__main__":
    clean_forge_client()
    clean_forge_network()
    clean_forge_events()
    clean_entry()
