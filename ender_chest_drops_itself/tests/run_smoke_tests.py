"""Exercise the production mod JAR on a disposable, loopback-only Fabric server."""

import os
import pathlib
import queue
import shutil
import subprocess
import tempfile
import threading
import time
import urllib.request

ROOT = pathlib.Path(__file__).resolve().parents[1]
PROPERTIES = {
    key.strip(): value.strip()
    for line in (ROOT / "gradle.properties").read_text().splitlines()
    if "=" in line and not line.lstrip().startswith("#")
    for key, value in [line.split("=", 1)]
}
MC = os.environ.get("MC_VERSION", PROPERTIES["minecraft_version"])
LOADER = PROPERTIES["loader_version"]
API = os.environ.get("FABRIC_API_VERSION", PROPERTIES["fabric_api_version"])
MOD = PROPERTIES["mod_version"]
INSTALLER = "2.0.1"
PICKAXES = ("wooden", "stone", "copper", "iron", "golden", "diamond", "netherite")


def download(url, path):
    with urllib.request.urlopen(url, timeout=60) as response, path.open("wb") as file:
        shutil.copyfileobj(response, file)


def verify():
    with tempfile.TemporaryDirectory(prefix="ender-chest-smoke-") as directory:
        print(f"Testing Minecraft {MC} / Fabric API {API}", flush=True)
        runtime = pathlib.Path(directory)
        mods = runtime / "mods"
        mods.mkdir()
        shutil.copy2(ROOT / "build" / "libs" / f"ender_chest_drops_itself-{MOD}.jar", mods)
        shutil.copy2(ROOT / "build" / "integration-tests" / "smoke-test.jar", mods)
        download(
            f"https://meta.fabricmc.net/v2/versions/loader/{MC}/{LOADER}/{INSTALLER}/server/jar",
            runtime / "fabric-server-launch.jar",
        )
        download(
            "https://maven.fabricmc.net/net/fabricmc/fabric-api/fabric-api/"
            f"{API}/fabric-api-{API}.jar",
            mods / "fabric-api.jar",
        )
        (runtime / "eula.txt").write_text("eula=true\n")
        (runtime / "server.properties").write_text(
            "server-ip=127.0.0.1\nonline-mode=false\nserver-port=0\n"
            "level-type=minecraft:flat\ngenerate-structures=false\n"
            "view-distance=3\nsimulation-distance=3\nspawn-protection=0\n"
        )
        process = subprocess.Popen(
            ["java", "-Xmx1G", "-jar", "fabric-server-launch.jar", "nogui"],
            cwd=runtime,
            stdin=subprocess.PIPE,
            stdout=subprocess.PIPE,
            stderr=subprocess.STDOUT,
            text=True,
            bufsize=1,
        )
        lines = queue.Queue()
        history = []

        def read_server():
            for line in process.stdout:
                history.append(line.rstrip())
                lines.put(line)

        threading.Thread(target=read_server, daemon=True).start()

        def wait_for(predicate, timeout=30):
            deadline = time.monotonic() + timeout
            while time.monotonic() < deadline:
                try:
                    line = lines.get(timeout=0.5)
                except queue.Empty:
                    if process.poll() is not None:
                        raise RuntimeError(f"Server exited: {process.returncode}")
                    continue
                if "BUNDLE PASS:" in line:
                    print(line.strip(), flush=True)
                if predicate(line):
                    return line.strip()
            raise TimeoutError("Timed out waiting for Minecraft server output")

        def command(text, predicate):
            process.stdin.write(text + "\n")
            process.stdin.flush()
            return wait_for(predicate)

        try:
            # This marker comes from the test-only mod after the real server
            # has started and both vanilla bundle insertion paths have run.
            print(wait_for(lambda line: "BUNDLE SMOKE TESTS PASSED" in line, 240), flush=True)
            packs = command("datapack list enabled", lambda line: "data pack(s) enabled" in line)
            if "ender_chest_drops_itself (Fabric mod)" not in packs:
                raise AssertionError(f"Mod datapack not loaded: {packs}")
            command("forceload add 0 0", lambda line: "force loaded" in line)
            time.sleep(2)
            command(
                "setblock 0 -60 0 minecraft:ender_chest",
                lambda line: "Changed the block" in line,
            )

            cases = [(f"{tier}_pickaxe", True) for tier in PICKAXES]
            cases += [("iron_axe", False), ("stick", False), (None, False)]
            for tool, should_drop in cases:
                command(
                    "kill @e[type=minecraft:item]",
                    lambda line: "Killed " in line or "No entity was found" in line,
                )
                suffix = f" minecraft:{tool}" if tool else ""
                result = command(
                    "loot spawn 0 -58 0 mine 0 -60 0" + suffix,
                    lambda line: "Dropped " in line,
                )
                expected = "Dropped 1 [Ender Chest]" if should_drop else "Dropped 0 items"
                if expected not in result:
                    raise AssertionError(f"{tool or 'empty hand'}: {result}")
                entity = command(
                    'execute if entity @e[type=minecraft:item,nbt={Item:{id:"minecraft:ender_chest",count:1}}]',
                    lambda line: "Test passed" in line or "Test failed" in line,
                )
                if ("Test passed. Count: 1" if should_drop else "Test failed") not in entity:
                    raise AssertionError(f"{tool or 'empty hand'}: {entity}")
                print(f"LOOT PASS: {tool or 'empty hand'}", flush=True)

            print(f"All {len(cases)} loot tests and bundle smoke tests passed.", flush=True)
        except Exception:
            print("\n--- Minecraft server log (last 150 lines) ---", flush=True)
            print("\n".join(history[-150:]), flush=True)
            raise
        finally:
            if process.poll() is None:
                try:
                    process.stdin.write("stop\n")
                    process.stdin.flush()
                    process.wait(timeout=30)
                except (BrokenPipeError, subprocess.TimeoutExpired):
                    process.kill()
                    process.wait()


if __name__ == "__main__":
    verify()
