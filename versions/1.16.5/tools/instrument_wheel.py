#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""Temporary probe: log wheel screen clicks and pick sends (ASCII markers only)."""
import io
import os
import sys

sys.stdout.reconfigure(encoding="utf-8")
HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(HERE)
PATH = os.path.join(ROOT, "common", "src", "main", "java", "net", "donila", "friend",
                    "client", "wheel", "WheelScreen.java")

CLICK_ANCHOR = "    public boolean mouseClicked(double mouseX, double mouseY, int button) {\n"
CLICK_LINE = '        System.out.println("[MCFRIEND-WHEEL] click " + mouseX + "," + mouseY + " button=" + button);\n'
SEND_ANCHOR = "Platform.get().sendToServer(new WheelPick("
PICK_LINE = 'System.out.println("[MCFRIEND-WHEEL] pick sent");\n'


def main():
    text = io.open(PATH, encoding="utf-8").read()
    original = text
    if "MCFRIEND-WHEEL" not in text:
        if CLICK_ANCHOR in text:
            text = text.replace(CLICK_ANCHOR, CLICK_ANCHOR + CLICK_LINE, 1)
        index = text.find(SEND_ANCHOR)
        if index >= 0:
            line_start = text.rfind("\n", 0, index) + 1
            indent = text[line_start:index]
            text = text[:line_start] + indent + PICK_LINE + text[line_start:]
    if text != original:
        io.open(PATH, "w", encoding="utf-8", newline="\n").write(text)
        print("patched:", PATH)
    else:
        print("no change")


if __name__ == "__main__":
    main()
