from kuromi import dots

LABEL = "Dot Smile"
PACKAGE = "com.kuromi.ypill"
CELLS = (2, 1)


def render():
    img = dots.body(720, 320, 160)
    dots.paste_dots(img, dots.face_layer(), 112, 62, 212, 30)
    dots.text(img, 330, 102, "SMILE", 10, dots.LITE)
    dots.heart_dots(img, 600, 240, 30)
    dots.page_dots(img, 334, 242, 8, 2, 22, 5)
    return dots.ring(img, 160)
