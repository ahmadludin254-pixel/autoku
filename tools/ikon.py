import glob
import math
import os

import numpy as np
from PIL import Image, ImageDraw

HASIL = "app/src/main/res/drawable-nodpi/ic_launcher_foreground.png"
S = 432
os.makedirs(os.path.dirname(HASIL), exist_ok=True)


def cadangan():
    im = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    ImageDraw.Draw(im).ellipse((126, 126, 306, 306), fill=(0, 0, 0, 255))
    im.save(HASIL)
    print("Logo tidak ditemukan, memakai ikon cadangan")


def proses(path):
    im = Image.open(path).convert("RGBA")
    latar = Image.new("RGBA", im.size, (241, 241, 241, 255))
    abu = np.array(Image.alpha_composite(latar, im).convert("L")).astype(float)
    alpha = np.clip((235.0 - abu) / 235.0, 0, 1)
    gelap = alpha > 0.3
    baris = gelap.any(axis=1)
    blok = []
    mulai = None
    for i, r in enumerate(baris):
        if r and mulai is None:
            mulai = i
        if not r and mulai is not None:
            blok.append((mulai, i - 1))
            mulai = None
    if mulai is not None:
        blok.append((mulai, len(baris) - 1))
    if not blok:
        return False
    y0, y1 = max(blok, key=lambda b: b[1] - b[0])
    keep = np.zeros_like(alpha)
    keep[y0:y1 + 1, :] = alpha[y0:y1 + 1, :]
    a8 = (keep * 255).astype(np.uint8)
    ys, xs = np.where(a8 > 8)
    crop = a8[ys.min():ys.max() + 1, xs.min():xs.max() + 1]
    h, w = crop.shape
    s = 270.0 / math.hypot(w, h)
    nw, nh = max(1, round(w * s)), max(1, round(h * s))
    tanda = Image.fromarray(crop, "L").resize((nw, nh), Image.LANCZOS)
    layer = Image.merge("LA", (Image.new("L", (nw, nh), 0), tanda))
    kanvas = Image.new("LA", (S, S), (0, 0))
    kanvas.paste(layer, ((S - nw) // 2, (S - nh) // 2))
    kanvas.convert("RGBA").save(HASIL, optimize=True)
    print("Ikon dibuat dari", path)
    return True


kandidat = sorted(glob.glob("logo*.png") + glob.glob("Logo*.png") + glob.glob("*.png"))
ok = False
for k in kandidat:
    try:
        if proses(k):
            ok = True
            break
    except Exception as e:
        print("Gagal memproses", k, e)
if not ok:
    cadangan()
