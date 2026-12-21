import math

W = 1024

OW = 14
DK = (38, 22, 62, 255)
BLK = (104, 70, 172, 255)
PUR = (130, 84, 214, 255)
LIL = (190, 154, 250, 255)
PNK = (255, 112, 184, 255)
LPK = (255, 196, 228, 255)
WHT = (255, 248, 253, 255)
YEL = (255, 226, 140, 255)


def poly(d, pts, fill):
    d.polygon(pts, fill=fill)
    d.line(pts + [pts[0]], fill=DK, width=OW, joint="curve")
    for p in pts:
        d.ellipse((p[0] - OW // 2, p[1] - OW // 2, p[0] + OW // 2, p[1] + OW // 2), fill=DK)


def rr(d, box, r, fill):
    d.rounded_rectangle(box, r, fill=fill, outline=DK, width=OW)


def ell(d, box, fill):
    d.ellipse(box, fill=fill, outline=DK, width=OW)


def line(d, pts, w=OW, col=DK):
    d.line(pts, fill=col, width=w, joint="curve")
    for p in (pts[0], pts[-1]):
        d.ellipse((p[0] - w // 2, p[1] - w // 2, p[0] + w // 2, p[1] + w // 2), fill=col)


def heart(d, x, y, s, fill=PNK, out=True):
    pts = []
    for k in range(0, 360, 6):
        t = math.radians(k)
        px = 16 * math.sin(t) ** 3
        py = -(13 * math.cos(t) - 5 * math.cos(2 * t) - 2 * math.cos(3 * t) - math.cos(4 * t))
        pts.append((x + px * s / 17, y + py * s / 17))
    d.polygon(pts, fill=fill)
    if out:
        d.line(pts + [pts[0]], fill=DK, width=max(6, int(s / 9)), joint="curve")


def ears(d, xl, xr, y, s=120):
    for x, sg in ((xl, -1), (xr, 1)):
        pts = [(x - s * 0.55, y + 4), (x + sg * s * 0.1, y - s * 1.05), (x + s * 0.55, y + 4)]
        poly(d, pts, BLK)
        ip = [(x - s * 0.28, y - 6), (x + sg * s * 0.1, y - s * 0.66), (x + s * 0.28, y - 6)]
        d.polygon(ip, fill=PNK)


def bow(d, x, y, s=70):
    poly(d, [(x, y), (x - s, y - s * 0.62), (x - s, y + s * 0.62)], PNK)
    poly(d, [(x, y), (x + s, y - s * 0.62), (x + s, y + s * 0.62)], PNK)
    ell(d, (x - s * 0.3, y - s * 0.3, x + s * 0.3, y + s * 0.3), LPK)


def face(d, x, y, s=1.0):
    for dx in (-1, 1):
        d.ellipse((x + dx * 62 * s - 14 * s, y - 20 * s, x + dx * 62 * s + 14 * s, y + 20 * s), fill=DK)
        d.ellipse((x + dx * 62 * s - 6 * s, y - 14 * s, x + dx * 62 * s + 2 * s, y - 6 * s), fill=WHT)
    d.ellipse((x - 9 * s, y + 18 * s, x + 9 * s, y + 30 * s), fill=PNK)
    d.arc((x - 22 * s, y + 18 * s, x + 22 * s, y + 52 * s), 20, 160, fill=DK, width=int(8 * s))
    for dx in (-1, 1):
        d.ellipse((x + dx * 108 * s - 22 * s, y + 20 * s, x + dx * 108 * s + 22 * s, y + 46 * s), fill=(255, 150, 200, 190))


def d_camera(d):
    ears(d, 300, 724, 330)
    rr(d, (170, 330, 854, 790), 110, WHT)
    rr(d, (330, 262, 560, 350), 40, LIL)
    rr(d, (200, 400, 824, 440), 20, LPK)
    ell(d, (340, 420, 684, 764), LIL)
    ell(d, (400, 480, 624, 704), BLK)
    ell(d, (440, 520, 584, 664), PUR)
    d.ellipse((460, 530, 500, 570), fill=WHT)
    heart(d, 748, 390, 70)
    bow(d, 270, 740, 62)


def d_phone(d):
    ears(d, 330, 694, 330)
    rr(d, (270, 300, 754, 820), 90, LIL)
    rr(d, (310, 370, 714, 740), 40, WHT)
    ell(d, (470, 760, 554, 800), WHT)
    face(d, 512, 520, 0.9)
    bow(d, 710, 330, 56)


def d_headphones(d):
    ears(d, 330, 694, 270)
    d.arc((190, 250, 834, 800), 180, 360, fill=DK, width=96)
    d.arc((190, 250, 834, 800), 180, 360, fill=PUR, width=68)
    rr(d, (140, 520, 330, 820), 80, PNK)
    rr(d, (694, 520, 884, 820), 80, PNK)
    heart(d, 235, 670, 60, WHT)
    heart(d, 789, 670, 60, WHT)
    ell(d, (400, 520, 560, 680), LPK)
    line(d, [(540, 600), (540, 440), (660, 470)], 22, DK)
    ell(d, (580, 590, 660, 660), PNK)
    bow(d, 512, 250, 60)


def d_spark(d):
    ears(d, 350, 674, 280)
    pts = []
    for k in range(16):
        a = math.radians(k * 22.5 - 90)
        r = 360 if k % 2 == 0 else 150
        pts.append((512 + math.cos(a) * r, 590 + math.sin(a) * r))
    poly(d, pts, LPK)
    ell(d, (432, 510, 592, 670), PNK)
    face(d, 512, 590, 0.4)


def d_cloud(d):
    ell(d, (580, 230, 850, 500), YEL)
    ell(d, (170, 460, 500, 790), WHT)
    ell(d, (370, 380, 720, 730), WHT)
    ell(d, (560, 470, 880, 790), WHT)
    d.rounded_rectangle((260, 560, 790, 790), 60, fill=WHT)
    ears(d, 340, 560, 400)
    face(d, 520, 640, 0.8)


def earbuds(d, size):
    for cx in (150, 362):
        d.ellipse((cx - 85, 120, cx + 85, 290), fill=WHT)
        d.ellipse((cx - 38, 168, cx + 38, 244), fill=PNK)
        d.rounded_rectangle((cx - 30, 260, cx + 30, 380), 30, fill=WHT)
    d.polygon([(100, 120), (118, 52), (165, 118)], fill=WHT)
    d.polygon([(412, 120), (394, 52), (347, 118)], fill=WHT)
    d.polygon([(114, 112), (122, 78), (146, 112)], fill=PNK)
    d.polygon([(398, 112), (390, 78), (366, 112)], fill=PNK)
