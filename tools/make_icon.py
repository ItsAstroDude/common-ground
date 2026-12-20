"""
Generates the Common Ground icon: a Blender render (tools/icon_scene.py) of a floating
grass island with an oak, linked by glowing cyan beams to two small islands, on a
night-blue rounded background.

The block textures come straight from the Minecraft client jar, tinted with the plains
grass and oak foliage colours the way the game tints them.

    python tools/make_icon.py [path/to/minecraft-client.jar] [path/to/blender.exe]

Writes src/main/resources/assets/commonground/icon.png (256x256) and tools/icon_512.png
for the Modrinth project page.
"""

import glob
import io
import os
import subprocess
import sys
import tempfile
import zipfile

from PIL import Image, ImageDraw, ImageFilter

HERE = os.path.dirname(os.path.abspath(__file__))
GRASS_TINT = (0x91, 0xBD, 0x59)    # plains grass
FOLIAGE_TINT = (0x77, 0xAB, 0x2F)  # plains oak leaves
S = 1024                           # render size before downscaling


def arg(i, default):
    return sys.argv[i] if len(sys.argv) > i else default


def client_jar():
    hits = sorted(glob.glob(os.path.expanduser("~/.gradle/caches/fabric-loom/26.3/minecraft-client.jar")))
    if not hits:
        raise SystemExit("Could not find the 26.3 client jar; pass its path as the first argument.")
    return hits[-1]


def tint(img, color):
    px = img.load()
    for y in range(img.height):
        for x in range(img.width):
            r, g, b, a = px[x, y]
            px[x, y] = (r * color[0] // 255, g * color[1] // 255, b * color[2] // 255, a)
    return img


def extract_textures(jar, out):
    with zipfile.ZipFile(jar) as z:
        def t(name):
            return Image.open(io.BytesIO(z.read(f"assets/minecraft/textures/block/{name}.png"))).convert("RGBA")

        tint(t("grass_block_top"), GRASS_TINT).save(os.path.join(out, "grass_top.png"))
        side = t("grass_block_side")
        side.alpha_composite(tint(t("grass_block_side_overlay"), GRASS_TINT))
        side.save(os.path.join(out, "grass_side.png"))
        tint(t("oak_leaves"), FOLIAGE_TINT).save(os.path.join(out, "leaves.png"))
        for src, dst in [("dirt", "dirt"), ("stone", "stone"), ("oak_log", "log"), ("oak_log_top", "log_top")]:
            t(src).save(os.path.join(out, f"{dst}.png"))


def background():
    top, bottom, glow = (0x1B, 0x2A, 0x45), (0x0C, 0x12, 0x1E), (0x3A, 0x7B, 0x9A, 110)
    g = Image.new("RGBA", (S, S))
    d = ImageDraw.Draw(g)
    for y in range(S):
        t = y / (S - 1)
        d.line([(0, y), (S, y)], fill=tuple(int(top[i] + (bottom[i] - top[i]) * t) for i in range(3)) + (255,))
    halo = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    ImageDraw.Draw(halo).ellipse([170, 160, 854, 844], fill=glow)
    g.alpha_composite(halo.filter(ImageFilter.GaussianBlur(120)))
    mask = Image.new("L", (S, S), 0)
    ImageDraw.Draw(mask).rounded_rectangle([0, 0, S - 1, S - 1], radius=190, fill=255)
    out = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    out.paste(g, (0, 0), mask)
    return out


def main():
    jar = arg(1, None) or client_jar()
    blender = arg(2, r"C:\Program Files\Blender Foundation\Blender 5.0\blender.exe")
    with tempfile.TemporaryDirectory() as tmp:
        extract_textures(jar, tmp)
        render = os.path.join(tmp, "render.png")
        subprocess.run([blender, "-b", "-P", os.path.join(HERE, "icon_scene.py"), "--", render, tmp],
                       check=True, stdout=subprocess.DEVNULL)
        art = Image.open(render).convert("RGBA")

    shadow = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    shadow.putalpha(art.getchannel("A").point(lambda a: int(a * 0.45)))
    icon = background()
    icon.alpha_composite(shadow.filter(ImageFilter.GaussianBlur(18)), (14, 34))
    icon.alpha_composite(art)

    out = os.path.join(HERE, "..", "src", "main", "resources", "assets", "commonground", "icon.png")
    icon.resize((256, 256), Image.LANCZOS).save(out, optimize=True)
    icon.resize((512, 512), Image.LANCZOS).save(os.path.join(HERE, "icon_512.png"), optimize=True)
    print(f"wrote {os.path.normpath(out)} ({os.path.getsize(out) / 1024:.1f} KB) and tools/icon_512.png")


if __name__ == "__main__":
    main()
