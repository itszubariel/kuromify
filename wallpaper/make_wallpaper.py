import os
import sys

import numpy as np
from PIL import Image, ImageDraw, ImageFilter

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, ".."))

from kuromi import dots  # noqa: E402

W, H = 1080, 2392
TOP = np.array([18, 10, 34], np.float32)
BOTTOM = np.array([5, 3, 11], np.float32)
GLOW = np.array([70, 30, 120], np.float32)
FACE_SIZE = 820
FACE_CENTER = (540, 1480)
KEYBOARD_SIZE = (1080, 800)
KEYBOARD_FACE = 560
KEYBOARD_FACE_CENTER = (540, 400)
KEYBOARD_COLOR = (18, 8, 31)


def gradient():
    t = (np.mgrid[0:H, 0:W][0] / H).astype(np.float32)[..., None]
    return TOP * (1 - t) + BOTTOM * t


def glow(base):
    yy, xx = np.mgrid[0:H, 0:W].astype(np.float32)
    d = np.sqrt(((xx - FACE_CENTER[0]) / 620) ** 2 + ((yy - FACE_CENTER[1]) / 620) ** 2)
    base += GLOW * np.clip(1 - d, 0, 1)[..., None] ** 2 * 0.55
    return base


def grid(img):
    d = ImageDraw.Draw(img)
    for y in range(30, H, 40):
        for x in range(30, W, 40):
            d.ellipse((x - 2, y - 2, x + 2, y + 2), fill=(36, 24, 62))


def face(img):
    layer = dots.dotify(Image.fromarray(np.asarray(_square(dots.face_layer()))), 40, FACE_SIZE, 0.94)
    arr = np.asarray(layer).astype(np.float32)
    alpha = np.clip(np.abs(arr - np.array(dots.BG, np.float32)).max(axis=2) / 60, 0, 1) * 0.6
    mask = Image.fromarray((alpha * 255).astype(np.uint8))
    x, y = FACE_CENTER[0] - FACE_SIZE // 2, FACE_CENTER[1] - FACE_SIZE // 2
    img.paste(layer, (x, y), mask)


def _square(layer):
    side = max(layer.size)
    sq = Image.new("RGBA", (side, side), (0, 0, 0, 0))
    sq.paste(layer, ((side - layer.width) // 2, (side - layer.height) // 2))
    return sq


def hearts(img):
    for x, y, s in ((170, 1100, 46), (900, 1250, 38), (800, 1880, 54), (230, 1950, 34)):
        dots.heart_dots(img, x, y, s, dots.PINK)


LOCK_ZOOM = 1.144
LOCK_ANCHOR = (540, 929)
LOCK_TARGET = (800, 385)
LOCK_SIZE_ON_SCREEN = 440


def lock_point(x, y):
    return (LOCK_ANCHOR[0] + (x - LOCK_ANCHOR[0]) / LOCK_ZOOM, LOCK_ANCHOR[1] + (y - LOCK_ANCHOR[1]) / LOCK_ZOOM)


def lockscreen(base):
    img = base.copy()
    size = round(LOCK_SIZE_ON_SCREEN / LOCK_ZOOM)
    layer = dots.dotify(Image.fromarray(np.asarray(_square(dots.face_layer()))), 40, size, 0.94)
    arr = np.asarray(layer).astype(np.float32)
    alpha = np.clip(np.abs(arr - np.array(dots.BG, np.float32)).max(axis=2) / 60, 0, 1) * 0.9
    cx, cy = lock_point(*LOCK_TARGET)
    img.paste(layer, (round(cx - size / 2), round(cy - size / 2)), Image.fromarray((alpha * 255).astype(np.uint8)))
    for x, y, s in ((600, 575, 28), (1000, 215, 30), (985, 585, 26)):
        hx, hy = lock_point(x, y)
        dots.heart_dots(img, hx, hy, s, dots.PINK)
    return img


def keyboard():
    kh = KEYBOARD_SIZE[1]
    img = Image.new("RGB", KEYBOARD_SIZE, KEYBOARD_COLOR)
    dr = ImageDraw.Draw(img)
    for y in range(20, kh, 40):
        for x in range(20, KEYBOARD_SIZE[0], 40):
            dr.ellipse((x - 2, y - 2, x + 2, y + 2), fill=(36, 24, 62))
    layer = dots.dotify(Image.fromarray(np.asarray(_square(dots.face_layer()))), 40, KEYBOARD_FACE, 0.94)
    arr = np.asarray(layer).astype(np.float32)
    alpha = np.clip(np.abs(arr - np.array(dots.BG, np.float32)).max(axis=2) / 60, 0, 1) * 0.55
    img.paste(
        layer,
        (KEYBOARD_FACE_CENTER[0] - KEYBOARD_FACE // 2, KEYBOARD_FACE_CENTER[1] - KEYBOARD_FACE // 2),
        Image.fromarray((alpha * 255).astype(np.uint8)),
    )
    return img.filter(ImageFilter.GaussianBlur(0.4))


def main():
    img = Image.fromarray(np.clip(glow(gradient()), 0, 255).astype(np.uint8))
    grid(img)
    face(img)
    hearts(img)
    img = img.filter(ImageFilter.GaussianBlur(0.4))
    img.save(os.path.join(HERE, "kuromi_wallpaper.png"))
    lockscreen(img).save(os.path.join(HERE, "kuromi_lockscreen.png"))
    keyboard().save(os.path.join(HERE, "kuromi_keyboard.png"))


if __name__ == "__main__":
    main()
