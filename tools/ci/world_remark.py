"""Verify LLM reactions on existing world triggers in an integrated Fabric world."""

import argparse
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
import json
from pathlib import Path
import shutil
import subprocess
import threading

from addressed_chat import save_world


def run_client(loader, directory, live_url=None, live_model=None):
    received = []

    class Stub(BaseHTTPRequestHandler):
        def do_POST(self):
            request = json.loads(self.rfile.read(int(self.headers["Content-Length"])))
            messages = request["messages"]
            received.append(messages)
            situation = messages[-1]["content"]
            reply = "CI_REPLY_PICKUP" if "Diamond" in situation or "алмаз" in situation.lower() else "CI_REPLY_WORLD"
            result = {"choices": [{"message": {"content": reply}}]}
            body = json.dumps(result).encode()
            self.send_response(200)
            self.send_header("Content-Type", "application/json")
            self.send_header("Content-Length", str(len(body)))
            self.end_headers()
            self.wfile.write(body)

    run = loader / "run"
    (run / "config").mkdir(parents=True, exist_ok=True)
    world = run / "saves/world"
    if world.exists():
        shutil.rmtree(world)
    shutil.copytree(directory / "world", world)
    (run / "options.txt").write_text(
        "onboardAccessibility:false\nrenderDistance:4\nsimulationDistance:5\n"
        "maxFps:45\npauseOnLostFocus:false\nlang:en_us\nsoundCategory_master:0.0\n", encoding="ascii")
    transcript = run / "mcfriend-chat.html"
    if transcript.exists():
        transcript.unlink()
    stub = None
    if live_url:
        url = live_url
        model = live_model or "gemma-3-4b-it-qat"
    else:
        stub = ThreadingHTTPServer(("127.0.0.1", 0), Stub)
        thread = threading.Thread(target=stub.serve_forever, daemon=True)
        thread.start()
        url = f"http://127.0.0.1:{stub.server_port}/v1/chat/completions"
        model = "stub"
    try:
        (run / "config/mcfriend.json").write_text(json.dumps({
            "enabled": True, "worldRemarks": True, "provider": "custom", "model": model,
            "url": url,
        }), encoding="utf-8")
        log_path = directory / "fabric-client.log"
        with log_path.open("w", encoding="utf-8") as log:
            subprocess.run(["xvfb-run", "-a", "-s", "-screen 0 1280x720x24",
                            "./gradlew", "runClient", "-PworldRemarkAcceptance", "--no-daemon", "--console=plain"],
                           cwd=loader, stdout=log, stderr=subprocess.STDOUT, check=True, timeout=420)
        print("\n".join(log_path.read_text(encoding="utf-8", errors="replace").splitlines()[-100:]))
    finally:
        if stub is not None:
            stub.shutdown()

    client_log = log_path.read_text(encoding="utf-8", errors="replace")
    if "CI_WORLD_REMARK_OK" not in client_log:
        raise RuntimeError("The Fabric client did not show the world remark")
    if "CI_WORLD_REMARK_PICKUP_OK" not in client_log:
        raise RuntimeError("The Fabric client did not show the pickup remark")
    if not live_url:
        if len(received) < 2:
            raise RuntimeError("No request reached the model stub for the pickup remark")
        first = received[0]
        system = first[0]["content"]
        situation = first[-1]["content"]
        if ("Ты — Боря" not in system and "You are Borya" not in system) or ("ПАМЯТЬ" not in system and "MEMORY" not in system):
            raise RuntimeError("The system prompt is not Borya's persona")
        if "ТВОЁ СОСТОЯНИЕ СЕЙЧАС" not in system and "YOUR STATE RIGHT NOW" not in system:
            raise RuntimeError("The system prompt has no Borya state block")
        if "здоровье:" not in system and "health:" not in system:
            raise RuntimeError("The Borya state block has no health line")
        if "Мысли вслух" not in situation or ("Скажи одну короткую фразу" not in situation and "Say one short line out loud as Borya" not in situation):
            raise RuntimeError("The world situation did not use the existing event/line")
        if situation.count("«") < 3:
            raise RuntimeError("The world situation did not include several default lines as reference")
        pickup = received[1]
        pickup_situation = pickup[-1]["content"]
        if "Diamond" not in pickup_situation or not any(s in pickup_situation for s in ("Picked up from the ground", "Подобрал с земли")):
            raise RuntimeError("The pickup situation did not mention the picked up item")
        if not any(s in pickup_situation for s in ("x2", "×2")):
            raise RuntimeError("The pickup situation did not mention the item count")
        if "«" in pickup_situation:
            raise RuntimeError("The pickup situation should not reuse canned reference lines")
        print("CI_WORLD_REMARK_PROMPT_OK")
        print("CI_WORLD_REMARK_PICKUP_PROMPT_OK")
    else:
        if not transcript.exists():
            raise RuntimeError("No transcript was written by the live model run")
        html = transcript.read_text(encoding="utf-8")
        if 'class="got bad"' in html:
            raise RuntimeError("The live model request failed in game")
        if html.count('class="got"') < 2:
            raise RuntimeError("The live model responses were not recorded in the transcript")
        print("CI_WORLD_REMARK_LIVE_TRANSCRIPT_OK")
    print("CI_WORLD_REMARK_ROUTING_OK")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("jar", type=Path)
    parser.add_argument("directory", type=Path)
    parser.add_argument("--live-url", help="use a real OpenAI-compatible model instead of the deterministic stub")
    parser.add_argument("--live-model", default="gemma-3-4b-it-qat")
    parser.add_argument("--world-from", type=Path, help="reuse an already prepared world instead of downloading a server")
    args = parser.parse_args()
    args.directory.mkdir(parents=True, exist_ok=True)
    if args.world_from:
        shutil.copytree(args.world_from / "world", args.directory / "world", dirs_exist_ok=True)
    else:
        save_world(args.directory, args.jar)
    run_client(Path("loaders/fabric-1.21.1").resolve(), args.directory.resolve(), args.live_url, args.live_model)


if __name__ == "__main__":
    main()
