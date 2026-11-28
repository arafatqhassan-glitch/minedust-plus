from pathlib import Path
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parents[1]
SOURCE = ROOT / "icon.png"
RES = ROOT / "android/app/src/main/res"

if SOURCE.is_file():
    image = Image.open(SOURCE).convert("RGBA")
else:
    image = Image.new("RGBA", (512, 512), (24, 31, 48, 255))
    draw = ImageDraw.Draw(image)
    draw.rounded_rectangle((60, 60, 452, 452), radius=90, fill=(65, 155, 220, 255))
    draw.rectangle((110, 250, 402, 402), fill=(66, 155, 83, 255))
    draw.rectangle((160, 180, 280, 300), fill=(215, 175, 105, 255))
    draw.rectangle((280, 120, 400, 240), fill=(235, 205, 135, 255))

sizes = {
    "mipmap-mdpi": 48,
    "mipmap-hdpi": 72,
    "mipmap-xhdpi": 96,
    "mipmap-xxhdpi": 144,
    "mipmap-xxxhdpi": 192,
}
for folder, size in sizes.items():
    out = RES / folder / "ic_launcher.png"
    out.parent.mkdir(parents=True, exist_ok=True)
    image.resize((size, size), Image.Resampling.LANCZOS).save(out, "PNG")
print("Launcher icons prepared.")
