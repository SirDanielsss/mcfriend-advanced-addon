#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""Removes the temporary probes from the wheel screen (common and the Java 8 copy)."""
import io
import os
import sys

sys.stdout.reconfigure(encoding="utf-8")
HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(HERE)

COMMON = os.path.join(ROOT, "common", "src", "main", "java", "net", "donila", "friend",
                      "client", "wheel", "WheelScreen.java")
SRC8 = os.path.join(ROOT, "forge", "build", "src8", "net", "donila", "friend",
                    "client", "wheel", "WheelScreen.java")

PROBES = (
    'System.out.println("[MCFRIEND-WHEEL] pick sent");\n',
    '        System.out.println("[MCFRIEND-WHEEL] click " + mouseX + "," + mouseY + " button=" + button);\n',
)


def clean(path):
    if not os.path.exists(path):
        return "missing"
    text = io.open(path, encoding="utf-8").read()
    original = text
    for probe in PROBES:
        text = text.replace(probe, "")
    # the common file was copied over the Java 8 copy; restore the helper call
    if path == SRC8:
        text = text.replace("List.of()", "net.donila.friend.J8.list()")
        text = text.replace("= List.of(", "= net.donila.friend.J8.list(")
    if text != original:
        io.open(path, "w", encoding="utf-8", newline="\n").write(text)
        return "cleaned"
    return "unchanged"


if __name__ == "__main__":
    print("common:", clean(COMMON))
    print("src8:", clean(SRC8))
