import math

from PIL import Image, ImageDraw

from kuromi import dots

LABEL = "Dot Clock"
PACKAGE = "com.kuromi.zdial"
CELLS = (2, 2)
KIND = "analog"


def render():
    size = 720
    img = dots.scallop_body(size)
    d = ImageDraw.Draw(img)
    for k in range(60):
        a = math.radians(k * 6)
        x, y = size / 2 + math.sin(a) * 262, size / 2 - math.cos(a) * 262
        r = 14 if k % 15 == 0 else (10 if k % 5 == 0 else 4.5)
        col = dots.PINK if k % 15 == 0 else (dots.LITE if k % 5 == 0 else (88, 56, 150))
        d.ellipse((x - r, y - r, x + r, y + r), fill=col)
    dots.paste_dots(img, dots.face_layer(), 220, 140, 280, 30)
    dots.heart_dots(img, size / 2, 520, 48)
    return img


def render_hands():
    size = 512
    hour = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    d = ImageDraw.Draw(hour)
    for k in range(1, 8):
        y = size / 2 - k * 21
        d.ellipse((size / 2 - 11, y - 11, size / 2 + 11, y + 11), fill=dots.LITE)
    minute = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    d = ImageDraw.Draw(minute)
    for k in range(1, 11):
        y = size / 2 - k * 20
        d.ellipse((size / 2 - 8, y - 8, size / 2 + 8, y + 8), fill=dots.PINK)
    d.ellipse((size / 2 - 18, size / 2 - 18, size / 2 + 18, size / 2 + 18), fill=dots.PINK)
    d.ellipse((size / 2 - 8, size / 2 - 8, size / 2 + 8, size / 2 + 8), fill=dots.BG)
    return hour, minute
