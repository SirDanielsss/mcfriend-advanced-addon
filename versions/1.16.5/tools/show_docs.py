#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""Prints repo rule docs without console encoding issues."""
import io
import os
import sys

sys.stdout.reconfigure(encoding="utf-8")
REPO = r"D:\need\projects\mods\mcfriend-repo"


def show(name, limit=4200):
    path = os.path.join(REPO, "docs", name)
    if not os.path.exists(path):
        print("missing:", name)
        return
    text = io.open(path, encoding="utf-8").read()
    print("=" * 30, name, "=" * 30)
    print(text[:limit].replace("\r\n", "\n"))


if __name__ == "__main__":
    for doc in sys.argv[1:] or ["CONTRIBUTING.md", "REVIEW.md"]:
        show(doc)
