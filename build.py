import glob
import os
import sys

from android import live, static


def art_names():
    return [os.path.splitext(os.path.basename(p))[0] for p in sorted(glob.glob(os.path.join("widgets", "art", "*.py")))]


def build_apks():
    out_dir = os.path.join("build", "apks")
    os.makedirs(out_dir, exist_ok=True)
    for name in art_names():
        print("built", static.build(name, out_dir))
    print("built", live.build(out_dir))


def build_previews():
    for name in art_names():
        static.load(name).render().save(os.path.join("previews", name.replace("_", "-") + ".png"))
        print("preview", name)


if __name__ == "__main__":
    if len(sys.argv) > 1 and sys.argv[1] == "previews":
        build_previews()
    else:
        build_apks()
