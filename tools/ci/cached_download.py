"""Download CI files through a local cache keyed by URL."""

from __future__ import annotations

import argparse
import hashlib
import json
import os
from pathlib import Path
import shutil
import subprocess


CACHE = Path(os.environ.get("MCFRIEND_CI_CACHE", Path.home() / ".cache" / "mcfriend-ci"))
CURL = [
    "curl",
    "-fsSL",
    "--retry",
    "5",
    "--retry-delay",
    "3",
    "--retry-all-errors",
    "--max-time",
    "180",
    "-A",
    "McFriend-Advanced-CI/1.0",
]


def cache_path(url: str) -> Path:
    CACHE.mkdir(parents=True, exist_ok=True)
    return CACHE / hashlib.sha256(url.encode("utf-8")).hexdigest()


def download_file(url: str, output: Path | str) -> Path:
    destination = Path(output)
    destination.parent.mkdir(parents=True, exist_ok=True)
    cached = cache_path(url)
    if cached.is_file() and cached.stat().st_size > 0:
        shutil.copyfile(cached, destination)
        return destination
    partial = cached.with_suffix(".part")
    subprocess.run(CURL + ["-o", str(partial), url], check=True)
    partial.replace(cached)
    shutil.copyfile(cached, destination)
    return destination


def download_bytes(url: str) -> bytes:
    cached = cache_path(url)
    if cached.is_file() and cached.stat().st_size > 0:
        return cached.read_bytes()
    partial = cached.with_suffix(".part")
    subprocess.run(CURL + ["-o", str(partial), url], check=True)
    partial.replace(cached)
    return cached.read_bytes()


def download_json(url: str):
    return json.loads(subprocess.check_output(CURL + [url]))


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("url")
    parser.add_argument("output", type=Path)
    args = parser.parse_args()
    download_file(args.url, args.output)


if __name__ == "__main__":
    main()
