from PIL import Image, ImageDraw

from kuromi import dots, glyphs

SIZE = 720
INSET = 64


def frame_overlay():
    img = dots.body(SIZE, SIZE, 150)
    box = SIZE - INSET * 2
    hole = Image.new("L", (box * 3, box * 3), 0)
    ImageDraw.Draw(hole).rounded_rectangle((0, 0, box * 3 - 1, box * 3 - 1), 90 * 3, fill=255)
    alpha = img.getchannel("A")
    alpha.paste(0, (INSET, INSET), hole.resize((box, box), Image.LANCZOS))
    img.putalpha(alpha)
    ring = Image.new("RGBA", (SIZE * 3, SIZE * 3), (0, 0, 0, 0))
    ImageDraw.Draw(ring).rounded_rectangle(
        (INSET * 3 - 9, INSET * 3 - 9, (SIZE - INSET) * 3 + 9, (SIZE - INSET) * 3 + 9), 99 * 3, outline=(200, 150, 255, 255), width=18
    )
    img.alpha_composite(ring.resize((SIZE, SIZE), Image.LANCZOS))
    bow = Image.new("RGBA", (500, 400), (0, 0, 0, 0))
    glyphs.bow(ImageDraw.Draw(bow), 250, 200, 140)
    bow = bow.crop(bow.split()[3].getbbox())
    bow = bow.resize((130, int(130 * bow.height / bow.width)), Image.LANCZOS)
    img.alpha_composite(bow, (INSET - 14, INSET - 30))
    dots.heart_dots(img, SIZE - INSET - 10, SIZE - INSET - 6, 48)
    return img
