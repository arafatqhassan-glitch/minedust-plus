from pathlib import Path
import os
import sys

ROOT = Path(__file__).resolve().parents[1]
ABI = os.environ.get("TARGET_ABI", "arm64-v8a")
SUPPORTED_ABIS = ("arm64-v8a", "armeabi-v7a", "x86_64", "x86")
if ABI not in SUPPORTED_ABIS:
    sys.exit(f"Unsupported TARGET_ABI: {ABI}")

apk = ROOT / "android/app/build/outputs/apk/debug/app-debug.apk"
if not apk.is_file() or apk.stat().st_size == 0:
    sys.exit(f"APK build output missing or empty: {apk}")

out = ROOT / "output"
out.mkdir(exist_ok=True)
target = out / f"minedust-plus-{ABI}.apk"
target.write_bytes(apk.read_bytes())
print(f"Verified {target.name} ({target.stat().st_size} bytes)")
