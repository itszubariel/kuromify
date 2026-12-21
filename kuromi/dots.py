import math

import numpy as np
from PIL import Image, ImageChops, ImageDraw

from kuromi import dotfont, glyphs
from kuromi.face import kuromi_layer

BG = (39, 18, 54)
EDGE = (96, 60, 150)
PINK = (255, 96, 186)
LIL = (190, 150, 255)
LITE = (236, 220, 255)
DIM = (64, 38, 100)
FAINT = (80, 50, 130)
SUPERSAMPLE = 4


def dot_color(r, g, b):
    if r > 200 and r - g > 70 and b > 130:
        return (255, 96, 186)
    if r > 225 and g > 175 and b > 190:
        return (236, 220, 255)
    if r > 230 and g > 200:
        return (255, 214, 236)
    return (168, 118, 244)


def dotify(layer, grid, size, span=0.74):
    arr = np.asarray(layer.resize((grid, grid), Image.BOX)).astype(np.float32)
    cell = size * span / grid
    off = size * (1 - span) / 2
    big = Image.new("RGB", (size * SUPERSAMPLE, size * SUPERSAMPLE), BG)
    d = ImageDraw.Draw(big)
    for gy in range(grid):
        for gx in range(grid):
            r, g, b, a = arr[gy, gx]
            cx = (off + (gx + 0.5) * cell) * SUPERSAMPLE
            cy = (off + (gy + 0.5) * cell) * SUPERSAMPLE
            if a < 90:
                rr = cell * 0.1 * SUPERSAMPLE
                d.ellipse((cx - rr, cy - rr, cx + rr, cy + rr), fill=DIM)
                continue
            lum = (0.3 * r + 0.59 * g + 0.11 * b) / 255
            rad = cell * 0.5 * (0.28 + 0.72 * lum) * SUPERSAMPLE * min(1, a / 200)
            col = dot_color(r, g, b)
            if lum < 0.3:
                col = (96, 60, 150)
                rad = cell * 0.5 * 0.2 * SUPERSAMPLE
            d.ellipse((cx - rad, cy - rad, cx + rad, cy + rad), fill=col)
    return big.resize((size, size), Image.LANCZOS)


def paste_dots(img, layer, x, y, size, grid, span=0.94):
    square = Image.new("RGBA", (max(layer.size),) * 2, (0, 0, 0, 0))
    square.paste(layer, ((square.width - layer.width) // 2, (square.height - layer.height) // 2))
    img.paste(dotify(square, grid, size, span).convert("RGBA"), (x, y))


def glyph_layer(draw_fn):
    layer = Image.new("RGBA", (glyphs.W, glyphs.W), (0, 0, 0, 0))
    draw_fn(ImageDraw.Draw(layer))
    bb = layer.split()[3].getbbox()
    cx, cy = (bb[0] + bb[2]) / 2, (bb[1] + bb[3]) / 2
    side = max(bb[2] - bb[0], bb[3] - bb[1]) * 1.12
    return layer.crop((int(cx - side / 2), int(cy - side / 2), int(cx + side / 2), int(cy + side / 2)))


def face_layer():
    layer = kuromi_layer()
    return layer.crop(layer.split()[3].getbbox())


def canvas_layer(draw_fn, size=512):
    layer = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    draw_fn(ImageDraw.Draw(layer), size)
    return layer


def body(w, h, radius):
    sup = 4
    img = Image.new("RGBA", (w * sup, h * sup), (0, 0, 0, 0))
    ImageDraw.Draw(img).rounded_rectangle(
        (0, 0, w * sup - 1, h * sup - 1), radius * sup, fill=BG + (255,), outline=EDGE + (255,), width=4 * sup
    )
    return img.resize((w, h), Image.BOX)


def ring(img, radius):
    w, h = img.size
    sup = 4
    mask = Image.new("L", (w * sup, h * sup), 0)
    d = ImageDraw.Draw(mask)
    d.rounded_rectangle((0, 0, w * sup - 1, h * sup - 1), radius * sup, fill=255)
    d.rounded_rectangle((4 * sup, 4 * sup, w * sup - 1 - 4 * sup, h * sup - 1 - 4 * sup), max(radius - 4, 0) * sup, fill=0)
    mask = mask.resize((w, h), Image.BOX)
    edge = Image.new("RGBA", (w, h), EDGE + (255,))
    edge.putalpha(mask)
    img.alpha_composite(edge)
    return img


def scallop_body(size):
    sup = 3
    img = Image.new("RGBA", (size * sup, size * sup), (0, 0, 0, 0))
    pts = []
    for k in range(720):
        t = math.radians(k / 2)
        r = (size * sup / 2 - 6) * (0.93 + 0.07 * math.cos(12 * t))
        pts.append((size * sup / 2 + r * math.cos(t), size * sup / 2 + r * math.sin(t)))
    ImageDraw.Draw(img).polygon(pts, fill=BG + (255,), outline=EDGE + (255,))
    return img.resize((size, size), Image.LANCZOS)


def clip_circle(img):
    size = img.size[0]
    mask = Image.new("L", (size * 3, size * 3), 0)
    ImageDraw.Draw(mask).ellipse((0, 0, size * 3 - 1, size * 3 - 1), fill=255)
    mask = mask.resize((size, size), Image.LANCZOS)
    img.putalpha(ImageChops.multiply(img.split()[3], mask))
    return img


HEART = ["0110110", "1111111", "1111111", "0111110", "0011100", "0001000"]


def heart_dots(img, cx, cy, size, col=PINK):
    d = ImageDraw.Draw(img)
    p = size / 7
    for ry, row in enumerate(HEART):
        for rx, v in enumerate(row):
            if v == "1":
                x = cx - size / 2 + rx * p + p / 2
                y = cy - size * 0.43 + ry * p + p / 2
                d.ellipse((x - p * 0.4, y - p * 0.4, x + p * 0.4, y + p * 0.4), fill=col)


def page_dots(img, x, y, count=8, lit=2, gap=24, radius=6):
    d = ImageDraw.Draw(img)
    for k in range(count):
        d.ellipse((x + k * gap - radius, y - radius, x + k * gap + radius, y + radius), fill=PINK if k < lit else FAINT)


def text(img, x, y, s, pitch, col):
    dotfont.draw_text(ImageDraw.Draw(img), x, y, s, pitch, col, 0.42)


def text_width(s, pitch):
    return dotfont.text_width(s, pitch) - pitch


def center_text(img, cx, y, s, pitch, col):
    text(img, int(cx - text_width(s, pitch) / 2), y, s, pitch, col)
