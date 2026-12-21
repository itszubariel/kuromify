import math

from PIL import ImageDraw

from kuromi import dots

LABEL = "Dot Frame"
PACKAGE = "com.kuromi.zphoto"
CELLS = (2, 2)


def render():
    img = dots.body(720, 720, 360)
    d = ImageDraw.Draw(img)
    for k in range(28):
        a = math.radians(k * 360 / 28)
        x, y = 360 + 272 * math.cos(a), 360 + 272 * math.sin(a)
        if k % 2:
            d.ellipse((x - 9, y - 9, x + 9, y + 9), fill=dots.LIL)
        else:
            dots.heart_dots(img, x, y + 4, 40)
    dots.paste_dots(img, dots.face_layer(), 210, 170, 300, 30)
    return dots.clip_circle(dots.ring(img, 360))
