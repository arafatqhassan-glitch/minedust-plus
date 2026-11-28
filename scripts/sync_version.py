from pathlib import Path
import re

ROOT = Path(__file__).resolve().parents[1]
version = (ROOT / "VERSION").read_text(encoding="utf-8").strip()
if not re.fullmatch(r"\d+\.\d+\.\d+", version):
    raise SystemExit("VERSION must be MAJOR.MINOR.PATCH, such as 1.0.0")
spec = ROOT / "buildozer.spec"
text = spec.read_text(encoding="utf-8")
text, count = re.subn(r"(?m)^version\s*=.*$", f"version = {version}", text)
if count != 1:
    raise SystemExit("Expected exactly one 'version =' setting in buildozer.spec")
spec.write_text(text, encoding="utf-8")
print(f"Synced Buildozer version to {version}")
