import os
import sys

import numpy as np
from PIL import Image, ImageDraw, ImageFilter

sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."))

from android import static

SHAPES = {
    "dot_smile": ("rounded", 160),
    "dot_clock": ("scallop", 0),
    "dot_star": ("circle", 0),
    "dot_frame": ("circle", 0),
}
INSET = 38
BRIGHT = 150


def safe_area(width, height, shape, radius):
    mask = Image.new("L", (width, height), 0)
    d = ImageDraw.Draw(mask)
    if shape == "circle":
        d.ellipse((0, 0, width - 1, height - 1), fill=255)
    elif shape == "scallop":
        d.ellipse((width * 0.035, height * 0.035, width * 0.965, height * 0.965), fill=255)
    else:
        d.rounded_rectangle((0, 0, width - 1, height - 1), radius, fill=255)
    return np.asarray(mask.filter(ImageFilter.MinFilter(INSET * 2 + 1))) > 128


def violations(slug):
    shape, radius = SHAPES[slug]
    img = static.load(slug).render().convert("RGBA")
    arr = np.asarray(img).astype(int)
    bright = (arr[..., :3].max(axis=2) > BRIGHT) & (arr[..., 3] > 200)
    solid = np.asarray(img.split()[3].point(lambda v: 255 if v > 200 else 0).filter(ImageFilter.MinFilter(13))) > 128
    return int((bright & ~safe_area(*img.size, shape, radius) & solid).sum())


if __name__ == "__main__":
    bad = 0
    for slug in SHAPES:
        n = violations(slug)
        bad += n > 0
        print(f"{slug}: {'ok' if n == 0 else str(n) + ' bright pixels too close to the edge'}")
    sys.exit(1 if bad else 0)
