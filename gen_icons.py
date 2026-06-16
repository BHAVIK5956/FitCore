from PIL import Image
import os

SRC = "fitarena-logo.png"
RES = "app/src/main/res"

src = Image.open(SRC).convert("RGBA")

# Legacy launcher icon sizes (full-bleed square + round)
legacy = {
    "mipmap-mdpi": 48,
    "mipmap-hdpi": 72,
    "mipmap-xhdpi": 96,
    "mipmap-xxhdpi": 144,
    "mipmap-xxxhdpi": 192,
}

def rounded(img, radius_frac=0.18):
    from PIL import ImageDraw
    w, h = img.size
    r = int(min(w, h) * radius_frac)
    mask = Image.new("L", (w, h), 0)
    d = ImageDraw.Draw(mask)
    d.rounded_rectangle([0, 0, w, h], radius=r, fill=255)
    out = img.copy()
    out.putalpha(mask)
    return out

def circle(img):
    from PIL import ImageDraw
    w, h = img.size
    mask = Image.new("L", (w, h), 0)
    d = ImageDraw.Draw(mask)
    d.ellipse([0, 0, w, h], fill=255)
    out = img.copy()
    out.putalpha(mask)
    return out

for folder, size in legacy.items():
    d = os.path.join(RES, folder)
    os.makedirs(d, exist_ok=True)
    sq = src.resize((size, size), Image.LANCZOS)
    rounded(sq).save(os.path.join(d, "ic_launcher.png"))
    circle(sq).save(os.path.join(d, "ic_launcher_round.png"))

# Adaptive icon foreground: 108dp canvas, logo scaled into 66dp safe zone (~61%)
# Foreground density px: mdpi=108, hdpi=162, xhdpi=216, xxhdpi=324, xxxhdpi=432
fg_sizes = {
    "mipmap-mdpi": 108,
    "mipmap-hdpi": 162,
    "mipmap-xhdpi": 216,
    "mipmap-xxhdpi": 324,
    "mipmap-xxxhdpi": 432,
}
for folder, canvas in fg_sizes.items():
    d = os.path.join(RES, folder)
    inner = int(canvas * 0.62)
    logo = src.resize((inner, inner), Image.LANCZOS)
    fg = Image.new("RGBA", (canvas, canvas), (0, 0, 0, 0))
    off = (canvas - inner) // 2
    fg.paste(logo, (off, off), logo)
    fg.save(os.path.join(d, "ic_launcher_foreground.png"))

print("Icons generated OK")
