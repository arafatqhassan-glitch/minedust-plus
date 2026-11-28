from pathlib import Path
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parents[1]
# The client logo at repository root is the source for Android launcher icons.
SOURCE = ROOT / "icon.png"
RES = ROOT / "android/app/src/main/res"

if SOURCE.is_file():
    image = Image.open(SOURCE).convert("RGBA")
else:
    raise FileNotFoundError(f"Missing client logo: {SOURCE}")

# Android density-specific launcher icon sizes.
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
    # Both regular and round launcher icon resources use the client logo.
    icon.save(out_dir / "ic_launcher.png", "PNG")
    icon.save(out_dir / "ic_launcher_round.png", "PNG")

print("Client logo installed as ic_launcher.png and ic_launcher_round.png in all Android mipmap density folders.")
