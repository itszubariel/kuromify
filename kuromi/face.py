import math

from PIL import Image, ImageDraw

S = 512
PINK = (255, 120, 185, 255)
WHITE = (255, 248, 252, 255)


def heart(d, cx, cy, r, fill):
    pts = []
    for i in range(0, 360, 4):
        t = math.radians(i)
        x = 16 * math.sin(t) ** 3
        y = -(13 * math.cos(t) - 5 * math.cos(2 * t) - 2 * math.cos(3 * t) - math.cos(4 * t))
        pts.append((cx + x * r / 16, cy + y * r / 16))
    d.polygon(pts, fill=fill)


def star(d, cx, cy, r, fill, pts=5, inner=0.45):
    p = []
    for i in range(pts * 2):
        a = math.pi / pts * i - math.pi / 2
        rr = r if i % 2 == 0 else r * inner
        p.append((cx + rr * math.cos(a), cy + rr * math.sin(a)))
    d.polygon(p, fill=fill)


def rr(d, b, r, fill):
    d.rounded_rectangle(b, radius=r, fill=fill)


def eyes(d, cx, cy, kind):
    ink = (40, 20, 70, 255)
    L, R = (cx - 62, cy + 31), (cx + 62, cy + 31)
    if kind in ("dot", "angry", "sparkle"):
        for x, y in (L, R):
            d.ellipse((x - 17, y - 22, x + 17, y + 22), fill=ink)
            d.ellipse((x - 9, y - 14, x + 1, y - 4), fill=WHITE)
        if kind == "sparkle":
            for x, y in (L, R):
                d.ellipse((x + 2, y + 4, x + 10, y + 12), fill=WHITE)
        if kind == "angry":
            d.line((cx - 95, cy - 6, cx - 38, cy + 12), fill=ink, width=10)
            d.line((cx + 95, cy - 6, cx + 38, cy + 12), fill=ink, width=10)
    elif kind == "wink":
        d.ellipse((L[0] - 17, L[1] - 22, L[0] + 17, L[1] + 22), fill=ink)
        d.ellipse((L[0] - 9, L[1] - 14, L[0] + 1, L[1] - 4), fill=WHITE)
        d.arc((R[0] - 24, R[1] - 14, R[0] + 24, R[1] + 24), 200, 340, fill=ink, width=10)
    elif kind == "happy":
        for x, y in (L, R):
            d.arc((x - 24, y - 14, x + 24, y + 28), 200, 340, fill=ink, width=10)
    elif kind == "sleep":
        for x, y in (L, R):
            d.arc((x - 24, y - 20, x + 24, y + 20), 20, 160, fill=ink, width=10)
    elif kind == "star":
        for x, y in (L, R):
            star(d, x, y, 28, ink, 5, 0.45)
    elif kind == "heart":
        for x, y in (L, R):
            heart(d, x, y, 36, (255, 70, 150, 255))


def mouth(d, cx, cy, kind):
    ink = (40, 20, 70, 255)
    d.ellipse((cx - 12, cy + 50, cx + 12, cy + 68), fill=PINK)
    if kind == "smile":
        d.arc((cx - 26, cy + 56, cx + 26, cy + 92), 20, 160, fill=ink, width=7)
    elif kind == "open":
        d.ellipse((cx - 22, cy + 70, cx + 22, cy + 112), fill=ink)
        d.ellipse((cx - 12, cy + 94, cx + 12, cy + 112), fill=PINK)
    elif kind == "cat":
        d.arc((cx - 30, cy + 60, cx, cy + 90), 20, 160, fill=ink, width=7)
        d.arc((cx, cy + 60, cx + 30, cy + 90), 20, 160, fill=ink, width=7)
    elif kind == "smirk":
        d.arc((cx - 4, cy + 58, cx + 46, cy + 94), 10, 150, fill=ink, width=7)


def accessory(d, cx, cy, kind, hood):
    if kind == "headphones":
        d.arc((cx - 200, cy - 215, cx + 200, cy + 110), 195, 345, fill=(255, 120, 185, 255), width=30)
        d.rounded_rectangle((cx - 215, cy - 60, cx - 150, cy + 50), radius=26, fill=(255, 120, 185, 255))
        d.rounded_rectangle((cx + 150, cy - 60, cx + 215, cy + 50), radius=26, fill=(255, 120, 185, 255))
        d.rounded_rectangle((cx - 205, cy - 40, cx - 160, cy + 30), radius=18, fill=(255, 215, 235, 255))
        d.rounded_rectangle((cx + 160, cy - 40, cx + 205, cy + 30), radius=18, fill=(255, 215, 235, 255))
    elif kind == "shades":
        d.rounded_rectangle((cx - 108, cy - 2, cx - 16, cy + 66), radius=22, fill=(18, 10, 30, 255))
        d.rounded_rectangle((cx + 16, cy - 2, cx + 108, cy + 66), radius=22, fill=(18, 10, 30, 255))
        d.rectangle((cx - 20, cy + 14, cx + 20, cy + 26), fill=(18, 10, 30, 255))
        d.line((cx - 90, cy + 12, cx - 62, cy + 40), fill=(255, 150, 210, 255), width=8)
        d.line((cx + 38, cy + 12, cx + 66, cy + 40), fill=(255, 150, 210, 255), width=8)
    elif kind == "crown":
        pts = [
            (cx - 70, cy - 128),
            (cx - 70, cy - 190),
            (cx - 35, cy - 150),
            (cx, cy - 205),
            (cx + 35, cy - 150),
            (cx + 70, cy - 190),
            (cx + 70, cy - 128),
        ]
        d.polygon(pts, fill=(255, 225, 240, 255))
        for x in (-70, 0, 70):
            d.ellipse(
                (cx + x - 10, cy - 205 + (0 if x == 0 else 15) - 4, cx + x + 10, cy - 185 + (0 if x == 0 else 15)),
                fill=(255, 105, 180, 255),
            )
    elif kind == "bow":
        d.polygon([(cx - 130, cy - 100), (cx - 205, cy - 140), (cx - 205, cy - 60)], fill=(255, 105, 180, 255))
        d.polygon([(cx - 130, cy - 100), (cx - 55, cy - 140), (cx - 55, cy - 60)], fill=(255, 105, 180, 255))
        d.ellipse((cx - 148, cy - 118, cx - 112, cy - 82), fill=(255, 190, 225, 255))


HOOD = (150, 100, 220, 255)


def kuromi_layer():
    layer = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    ld = ImageDraw.Draw(layer)
    cx, cy = S // 2, int(S * 0.60)
    ld.polygon([(cx - 150, cy - 60), (cx - 195, cy - 200), (cx - 40, cy - 125)], fill=HOOD)
    ld.polygon([(cx + 150, cy - 60), (cx + 195, cy - 200), (cx + 40, cy - 125)], fill=HOOD)
    ld.polygon([(cx - 135, cy - 90), (cx - 172, cy - 172), (cx - 72, cy - 114)], fill=PINK)
    ld.polygon([(cx + 135, cy - 90), (cx + 172, cy - 172), (cx + 72, cy - 114)], fill=PINK)
    ld.ellipse((cx - 175, cy - 135, cx + 175, cy + 150), fill=HOOD)
    ld.ellipse((cx - 120, cy - 55, cx + 120, cy + 135), fill=WHITE)
    ld.ellipse((cx - 40, cy - 118, cx + 40, cy - 40), fill=(255, 105, 180, 255))
    eyes(ld, cx, cy, "dot")
    mouth(ld, cx, cy, "smile")
    ld.ellipse((cx - 112, cy + 46, cx - 70, cy + 76), fill=(255, 170, 205, 200))
    ld.ellipse((cx + 70, cy + 46, cx + 112, cy + 76), fill=(255, 170, 205, 200))
    accessory(ld, cx, cy, "bow", HOOD)
    return layer
