from pathlib import Path
from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
RES = ROOT / "android/app/src/main/res"

# Prefer a dedicated root logo when present; otherwise use the existing
# Android launcher icon as the client's source logo.
candidates = [
    ROOT / "icon.png",
    RES / "mipmap-mdpi/ic_launcher.png",
    RES / "mipmap-hdpi/ic_launcher.png",
    RES / "mipmap-xhdpi/ic_launcher.png",
    RES / "mipmap-xxhdpi/ic_launcher.png",
    RES / "mipmap-xxxhdpi/ic_launcher.png",
]
SOURCE = next((path for path in candidates if path.is_file()), None)
if SOURCE is None:
    raise FileNotFoundError("No client logo found. Add icon.png or an existing mipmap/ic_launcher.png.")

with Image.open(SOURCE) as source_image:
    image = source_image.convert("RGBA")

sizes = {
    "mipmap-mdpi": 48,
    "mipmap-hdpi": 72,
    "mipmap-xhdpi": 96,
    "mipmap-xxhdpi": 144,
    "mipmap-xxxhdpi": 192,
}
for folder, size in sizes.items():
    out_dir = RES / folder
    out_dir.mkdir(parents=True, exist_ok=True)
    icon = image.resize((size, size), Image.Resampling.LANCZOS)
    icon.save(out_dir / "ic_launcher.png", "PNG")
    icon.save(out_dir / "ic_launcher_round.png", "PNG")

print(f"Launcher icons prepared from {SOURCE.relative_to(ROOT)}.")
