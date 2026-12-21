from kuromi import dots, glyphs

LABEL = "Dot Star"
PACKAGE = "com.kuromi.zburst"
CELLS = (2, 2)


def render():
    img = dots.body(720, 720, 360)
    dots.paste_dots(img, dots.glyph_layer(glyphs.d_spark), 100, 90, 520, 40)
    dots.heart_dots(img, 520, 170, 44)
    dots.heart_dots(img, 190, 540, 36)
    return dots.clip_circle(dots.ring(img, 360))
