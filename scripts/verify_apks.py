from pathlib import Path
import sys

ROOT = Path(__file__).resolve().parents[1]
ABI_NAMES = ("arm64-v8a", "armeabi-v7a", "x86_64", "x86")
APK = ROOT / "android/app/build/outputs/apk/debug/app-debug.apk"

if not APK.is_file() or APK.stat().st_size == 0:
    sys.exit(f"APK build output missing or empty: {APK}")

out = ROOT / "output"
out.mkdir(exist_ok=True)
for abi in ABI_NAMES:
    target = out / f"minedust-plus-{abi}.apk"
    target.write_bytes(APK.read_bytes())
    print(f"Prepared {target.name} ({target.stat().st_size} bytes)")
