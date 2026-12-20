"""
Generates the Common Ground icon: the vanilla grass block, rendered isometrically the
way Jukeblock's icon renders its jukebox, inside a cyan two-arrow sync ring (the same
cyan as the "Shared" tag in the world list).

The block textures are read from the Minecraft client jar and tinted with the plains
grass colour, exactly as the game tints them. Faces are sampled nearest-neighbour so
the texture pixels stay square.

    python tools/make_icon.py [path/to/minecraft-client.jar]

Writes src/main/resources/assets/commonground/icon.png (256x256) and
tools/icon_512.png for the Modrinth project page.
"""

import glob
import io
import math
import os
import sys
import zipfile

from PIL import Image, ImageDraw

OUT = 256
SS = 4  # supersampling for the smooth ring

BG = (0x21, 0x21, 0x29, 255)
RING = (0x55, 0xFF, 0xFF, 255)
GRASS_TINT = (0x91, 0xBD, 0x59)  # plains biome grass colour

SHADE_TOP, SHADE_LEFT, SHADE_RIGHT = 1.00, 0.80, 0.62


def client_jar():
    if len(sys.argv) > 1:
        return sys.argv[1]
    hits = sorted(glob.glob(os.path.expanduser("~/.gradle/caches/fabric-loom/26.3/minecraft-client.jar")))
    if not hits:
        raise SystemExit("Could not find the 26.3 client jar; pass its path as an argument.")
    return hits[-1]


def texture(jar, name):
    with zipfile.ZipFile(jar) as z:
        return Image.open(io.BytesIO(z.read(f"assets/minecraft/textures/block/{name}.png"))).convert("RGBA")


def tint(img, color):
    out = img.copy()
    px = out.load()
    for y in range(out.height):
        for x in range(out.width):
            r, g, b, a = px[x, y]
            px[x, y] = (r * color[0] // 255, g * color[1] // 255, b * color[2] // 255, a)
    return out


def face(dst, tex, origin, u, v, shade):
    """Inverse-map every output pixel into `tex` across the parallelogram origin+u+v."""
    det = u[0] * v[1] - v[0] * u[1]
    src = tex.load()
    out = dst.load()
    for y in range(dst.height):
        for x in range(dst.width):
            dx, dy = x + 0.5 - origin[0], y + 0.5 - origin[1]
            a = (v[1] * dx - v[0] * dy) / det
            b = (-u[1] * dx + u[0] * dy) / det
            if 0 <= a < 1 and 0 <= b < 1:
                r, g, bl, al = src[min(tex.width - 1, int(a * tex.width)), min(tex.height - 1, int(b * tex.height))]
                if al:
                    out[x, y] = (int(r * shade), int(g * shade), int(bl * shade), 255)


def sync_ring(size):
    """Two arcs chasing each other, arrowheads at their leading ends."""
    s = size * SS
    img = Image.new("RGBA", (s, s), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    c, r, w = s / 2, s * 0.37, s * 0.055
    gap = 34  # degrees left open before each arrowhead
    for start in (200, 20):  # PIL angles: clockwise from 3 o'clock
        d.arc([c - r, c - r, c + r, c + r], start, start + 180 - gap, fill=RING, width=int(w))
        tip = math.radians(start + 180 - gap + 22)
        base = math.radians(start + 180 - gap)
        bx, by = c + r * math.cos(base), c + r * math.sin(base)
        nx, ny = math.cos(base), math.sin(base)  # outward normal at the arrow base
        tx, ty = c + r * math.cos(tip), c + r * math.sin(tip)
        half = w * 1.5
        d.polygon([(bx + nx * half, by + ny * half), (bx - nx * half, by - ny * half), (tx, ty)], fill=RING)
    return img.resize((size, size), Image.LANCZOS)


def main():
    jar = client_jar()
    top = tint(texture(jar, "grass_block_top"), GRASS_TINT)
    side = texture(jar, "grass_block_side")
    side.alpha_composite(tint(texture(jar, "grass_block_side_overlay"), GRASS_TINT))

    icon = Image.new("RGBA", (OUT, OUT), (0, 0, 0, 0))
    mask = Image.new("L", (OUT * SS, OUT * SS), 0)
    ImageDraw.Draw(mask).rounded_rectangle([0, 0, OUT * SS - 1, OUT * SS - 1], radius=OUT * SS * 0.18, fill=255)
    icon.paste(Image.new("RGBA", (OUT, OUT), BG), (0, 0), mask.resize((OUT, OUT), Image.LANCZOS))
    icon.alpha_composite(sync_ring(OUT))

    # Same steep inventory-style projection as Jukeblock's icon, centred.
    w, h, d = 56, 24, 76
    cx, y0 = OUT // 2, (OUT - (2 * h + d)) // 2
    A, B, C, D = (cx, y0), (cx + w, y0 + h), (cx, y0 + 2 * h), (cx - w, y0 + h)
    block = Image.new("RGBA", (OUT, OUT), (0, 0, 0, 0))
    face(block, side, D, (C[0] - D[0], C[1] - D[1]), (0, d), SHADE_LEFT)
    face(block, side, C, (B[0] - C[0], B[1] - C[1]), (0, d), SHADE_RIGHT)
    face(block, top, A, (B[0] - A[0], B[1] - A[1]), (D[0] - A[0], D[1] - A[1]), SHADE_TOP)
    icon.alpha_composite(block)

    here = os.path.dirname(os.path.abspath(__file__))
    out = os.path.join(here, "..", "src", "main", "resources", "assets", "commonground", "icon.png")
    os.makedirs(os.path.dirname(out), exist_ok=True)
    icon.save(out, optimize=True)
    icon.resize((512, 512), Image.NEAREST).save(os.path.join(here, "icon_512.png"), optimize=True)
    print(f"wrote {os.path.normpath(out)} ({os.path.getsize(out) / 1024:.1f} KB) and tools/icon_512.png")


if __name__ == "__main__":
    main()
