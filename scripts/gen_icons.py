# Regenerate the launcher PNGs for the 浑天仪 (armillary sphere) icon.
# Run from anywhere: `python scripts/gen_icons.py`  (needs Pillow)
# Source artwork: scripts/icon_art.png — a 1024x1024 render of a golden
# armillary sphere on vermilion, watermark already retouched.  CROP trims
# to the instrument's square so it fills ~2/3 of the icon (matches the
# monochrome silhouette geometry in ic_launcher_monochrome.xml).
# - Legacy square/round bitmaps: full-bleed artwork.
# - Adaptive foreground (drawable-xxxhdpi, 432px = 108dp at 4x): the artwork
#   fills the central 72/108 viewport so any launcher mask only ever crops
#   the artwork's own background — the ic_launcher_background gradient layer
#   stays hidden behind it (no seam).
import os
import sys
import tempfile

from PIL import Image, ImageDraw

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "app", "src", "main", "res")
ART = os.path.join(ROOT, "scripts", "icon_art.png")
CROP = (71, 64, 951, 944)

SIZES = {"mdpi": 48, "hdpi": 72, "xhdpi": 96, "xxhdpi": 144, "xxxhdpi": 192}
FG_SIZE = 432          # 108dp @ xxxhdpi
FG_INSET = 72          # 18/108 of 432
FG_ART = 288           # 72/108 of 432
SS = 4                 # supersampling for the circular mask


def load_art():
    return Image.open(ART).convert("RGBA").crop(CROP)


def square(size):
    return load_art().resize((size, size), Image.LANCZOS)


def round_icon(size):
    big = load_art().resize((size * SS, size * SS), Image.LANCZOS)
    mask = Image.new("L", (size * SS, size * SS), 0)
    ImageDraw.Draw(mask).ellipse((0, 0, size * SS - 1, size * SS - 1), fill=255)
    big.putalpha(mask)
    return big.resize((size, size), Image.LANCZOS)


def foreground():
    canvas = Image.new("RGBA", (FG_SIZE, FG_SIZE), (0, 0, 0, 0))
    art = load_art().resize((FG_ART, FG_ART), Image.LANCZOS)
    canvas.alpha_composite(art, (FG_INSET, FG_INSET))
    return canvas


def main():
    if sys.argv[1:2] == ["--preview"]:
        size = int(sys.argv[2]) if len(sys.argv) > 2 else 384
        for name, im in (("square", square(size)), ("round", round_icon(size))):
            path = os.path.join(tempfile.gettempdir(), f"bazi_icon_{name}_{size}.png")
            im.save(path)
            print(path)
        return

    for bucket, size in SIZES.items():
        folder = os.path.join(RES, f"mipmap-{bucket}")
        square(size).save(os.path.join(folder, "ic_launcher.png"))
        round_icon(size).save(os.path.join(folder, "ic_launcher_round.png"))
        print(f"wrote {bucket} ({size}px)")

    fg_dir = os.path.join(RES, "drawable-xxxhdpi")
    os.makedirs(fg_dir, exist_ok=True)
    foreground().save(os.path.join(fg_dir, "ic_launcher_foreground.png"))
    print(f"wrote drawable-xxxhdpi/ic_launcher_foreground.png ({FG_SIZE}px)")


if __name__ == "__main__":
    main()
