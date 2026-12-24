"""Verify addressed chat in an integrated Fabric world on GitHub Actions."""

import argparse
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
import json
from pathlib import Path
import shutil
import subprocess
import threading

from serene_seasons import download, install_loader, running


RESPONSES = {
    "расскажи короткую историю!": "CI_REPLY_CHAT",
    "tell me a story while you move!": "CI_REPLY_HEAD",
    "расскажи ещё одну историю!": "CI_REPLY_BOTH",
}


def save_world(directory, jar):
    mods = directory / "mods"
    mods.mkdir(parents=True)
    shutil.copyfile(jar, mods / "mcfriend.jar")
    api = "0.116.15+1.21.1"
    download(f"https://maven.fabricmc.net/net/fabricmc/fabric-api/fabric-api/{api}/fabric-api-{api}.jar",
             mods / "fabric-api.jar")
    (directory / "eula.txt").write_text("eula=true\n", encoding="ascii")
    (directory / "server.properties").write_text(
        "online-mode=false\nserver-ip=127.0.0.1\nserver-port=0\nlevel-type=flat\n"
        "view-distance=4\nsimulation-distance=5\nspawn-monsters=false\n", encoding="ascii")
    command = install_loader(directory, "fabric-1.21.1", "java")
    with running(directory, command, "chat-world") as server:
        server.send("forceload add 0 0")
        server.condition("if loaded 5 101 5", "CI_BORYA_CHAT_AREA_READY")
        server.send("fill 0 100 0 15 100 15 minecraft:stone")
        server.send("setworldspawn 5 101 5")
        server.send("gamerule spawnRadius 0")
        server.send("gamerule doMobSpawning false")
        server.send('summon mcfriend:borya 7.5 101 5.5 {NoAI:1b,NoGravity:1b,Tags:["ci_addressed_chat"]}')
        server.condition("if entity @e[type=mcfriend:borya,tag=ci_addressed_chat]", "CI_BORYA_CHAT_COMPANION_READY")


def run_client(loader, directory):
    received = []

    class OllamaStub(BaseHTTPRequestHandler):
        def do_POST(self):
            request = json.loads(self.rfile.read(int(self.headers["Content-Length"])))
            question = request["messages"][-1]["content"]
            for marker in ("\n\n[СЛУЖЕБНАЯ ПОМЕТКА", "\n\n[SYSTEM NOTE"):
                if marker in question:
                    question = question.split(marker, 1)[0]
            received.append(question)
            result = {"choices": [{"message": {"content": RESPONSES.get(question, "UNEXPECTED_CHAT_REQUEST")}}]}
            body = json.dumps(result).encode()
            self.send_response(200)
            self.send_header("Content-Type", "application/json")
            self.send_header("Content-Length", str(len(body)))
            self.end_headers()
            self.wfile.write(body)

    run = loader / "run"
    (run / "config").mkdir(parents=True, exist_ok=True)
    shutil.copytree(directory / "world", run / "saves/world")
    (run / "options.txt").write_text(
        "onboardAccessibility:false\nrenderDistance:4\nsimulationDistance:5\n"
        "maxFps:45\npauseOnLostFocus:false\nlang:en_us\n", encoding="ascii")
    with ThreadingHTTPServer(("127.0.0.1", 0), OllamaStub) as ollama:
        worker = threading.Thread(target=ollama.serve_forever, daemon=True)
        worker.start()
        (run / "config/mcfriend.json").write_text(json.dumps({
            "enabled": True, "provider": "custom", "model": "qwen2.5:3b",
            "url": f"http://127.0.0.1:{ollama.server_port}/v1/chat/completions",
        }), encoding="utf-8")
        log_path = directory / "fabric-client.log"
        try:
            with log_path.open("w", encoding="utf-8") as log:
                subprocess.run(["xvfb-run", "-a", "-s", "-screen 0 1280x720x24",
                                "./gradlew", "runClient", "-PaddressedChatAcceptance", "--no-daemon", "--console=plain"],
                               cwd=loader, stdout=log, stderr=subprocess.STDOUT, check=True, timeout=420)
        finally:
            ollama.shutdown()
            worker.join(timeout=5)
            print("\n".join(log_path.read_text(encoding="utf-8", errors="replace").splitlines()[-100:]))

    client_log = log_path.read_text(encoding="utf-8", errors="replace")
    if "CI_BORYA_CHAT_MODES_OK" not in client_log or "CI_BORYA_CHAT_MOVING_HEAD_OK" not in client_log:
        raise RuntimeError("The Fabric client did not verify all reply modes")
    game_log = (run / "logs/latest.log").read_text(encoding="utf-8")
    chat_lines = [line for line in game_log.splitlines() if "[CHAT]" in line]
    for marker, expected in (("CI_REPLY_CHAT", 1), ("CI_REPLY_HEAD", 0), ("CI_REPLY_BOTH", 1)):
        if sum(marker in line for line in chat_lines) != expected:
            raise RuntimeError(f"Unexpected chat count for {marker}")
    if received != list(RESPONSES):
        raise RuntimeError(f"Unexpected Ollama requests: {received!r}")
    if not all(sample in game_log for sample in (
        "Боря сейчас рядом.", "это не обращение.", "это сообщение при выключенном ИИ!",
    )):
        raise RuntimeError("The negative chat samples were not delivered to Minecraft")
    print("CI_BORYA_CHAT_ROUTING_OK")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("jar", type=Path)
    parser.add_argument("directory", type=Path)
    args = parser.parse_args()
    save_world(args.directory, args.jar)
    run_client(Path("loaders/fabric-1.21.1").resolve(), args.directory.resolve())


if __name__ == "__main__":
    main()
