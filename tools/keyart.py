"""python keyart.py <render dir> <codex dir> <out dir> [items dir]  -> banner.png, logo.png, icon.png"""
import sys, random, math
from pathlib import Path
import numpy as np
from PIL import Image, ImageDraw, ImageFilter, ImageEnhance, ImageChops
SRC, CODEX, OUT, ITEMS = map(Path, sys.argv[1:5])
sys.path.insert(0, str(CODEX / "art")); import fonts
W, H = 2560, 1440
random.seed(7)

# ---------- lettering
BLOCK = {  # original 5x7 block capitals for the top line
 "M": "X...X XX.XX XXXXX X.X.X X...X X...X X...X", "I": "XXXXX ..X.. ..X.. ..X.. ..X.. ..X.. XXXXX",
 "N": "X...X XX..X XXX.X X.XXX X..XX X...X X...X", "E": "XXXXX X.... X.... XXXX. X.... X.... XXXXX",
 "C": ".XXXX XX... X.... X.... X.... XX... .XXXX", "R": "XXXX. X...X X...X XXXX. X.X.. X..X. X...X",
 "A": ".XXX. XX.XX X...X XXXXX X...X X...X X...X", "F": "XXXXX X.... X.... XXXX. X.... X.... X....",
 "T": "XXXXX ..X.. ..X.. ..X.. ..X.. ..X.. ..X..",
}
def mask_from(rows_list, gap):
    h = len(rows_list[0]); w = sum(len(g[0]) for g in rows_list) + gap * (len(rows_list) - 1)
    m = np.zeros((h, w), np.uint8); x = 0
    for g in rows_list:
        for y, r in enumerate(g):
            for i, c in enumerate(r):
                if c != ".": m[y, x + i] = 255 if c in "X#" else 150
        x += len(g[0]) + gap
    return m
LOGO_E = """########. .##..###. .##...##. .##....#. .##..#... .#####... .##..#... .##...... .##....#. .##...##. .##..###. ########.""".split()  # plainer E than the in-game one, for small sizes
def block_text(s): return mask_from([BLOCK[c].split() for c in s], 1)
def title_text(s):
    f = fonts.FONTS["title"]; gl = []
    for c in s:
        if c == " ": gl.append(["...."] * 12); continue
        g = LOGO_E if c == "E" else f.glyphs[c][1:13]
        last = max(i for r in g for i, p in enumerate(r) if p != ".")
        gl.append([r[:last + 1] for r in g])
    return mask_from(gl, 1)

def lerp_stops(t, stops):
    for (a, ca), (b, cb) in zip(stops, stops[1:]):
        if t <= b: k = (t - a) / (b - a); return tuple(int(ca[i] + (cb[i] - ca[i]) * k) for i in range(3))
    return stops[-1][1]

def letters(m, px, stops, depth, side, edge=(18, 10, 20), arch=0.0, speck=10):
    """blocky 3D lettering: textured face, bevel, extrusion, outline"""
    h, w = m.shape; pad = depth + px
    face = Image.new("RGBA", (w * px, h * px)); d = ImageDraw.Draw(face)
    sub = max(1, px // 3)
    for y in range(h):
        for x in range(w):
            if not m[y, x]: continue
            for sy in range(0, px, sub):
                for sx in range(0, px, sub):
                    t = (y * px + sy) / (h * px); c = lerp_stops(t, stops); n = random.randint(-speck, speck)
                    if m[y, x] < 255: n -= 34
                    d.rectangle([x*px+sx, y*px+sy, x*px+sx+sub-1, y*px+sy+sub-1], fill=tuple(max(0, min(255, v + n)) for v in c) + (255,))
    a = face.getchannel("A"); b = max(2, px // 5)
    def shifted(dx, dy):
        o = Image.new("L", a.size); o.paste(a, (dx, dy)); return o
    hi = ImageChops.subtract(a, shifted(0, b)); lo = ImageChops.subtract(a, shifted(0, -b))
    face.paste((255, 250, 225, 255), (0, 0), hi.point(lambda v: v * 0.75))
    face.paste((60, 24, 30, 255), (0, 0), lo.point(lambda v: v * 0.6))
    out = Image.new("RGBA", (w * px + pad * 2, h * px + pad * 2))
    al = Image.new("L", out.size); al.paste(a, (pad, pad))
    ext = al.copy()
    for i in range(1, depth + 1): ext = ImageChops.lighter(ext, ImageChops.offset(al, 0, i))
    ring = ext.filter(ImageFilter.MaxFilter(2 * max(2, px // 3) + 1))
    out.paste(edge + (255,), (0, 0), ring)
    for i in range(depth, 0, -1):
        k = 1 - 0.55 * i / depth
        out.paste(tuple(int(v * k) for v in side) + (255,), (0, i), al)
    out.alpha_composite(face, (pad, pad))
    if arch:
        src = np.array(out); oh, ow = src.shape[:2]; rise = int(arch * oh)
        dst = np.zeros((oh + rise, ow, 4), np.uint8)
        for x in range(ow):
            u = 2 * x / (ow - 1) - 1; off = int(round(rise * u * u / px * 2) * px / 2)
            dst[min(off, rise):min(off, rise) + oh, x] = src[:, x]
        out = Image.fromarray(dst)
    return out

def glow(im, color, r, strength=1.0):
    pad = r * 3
    a = Image.new("L", (im.width + pad*2, im.height + pad*2)); a.paste(im.getchannel("A"), (pad, pad))
    a = a.filter(ImageFilter.GaussianBlur(r)).point(lambda v: min(255, int(v * strength)))
    g = Image.new("RGBA", a.size, color + (0,)); g.putalpha(a); return g, pad

def paste(cv, im, x, y):
    cv.alpha_composite(im, (int(x), int(y))) if x >= 0 and y >= 0 else cv.paste(Image.alpha_composite(cv.crop((int(x), int(y), int(x)+im.width, int(y)+im.height)), im), (int(x), int(y)))

def logo():
    mc = letters(block_text("MINECRAFT"), 17, [(0, (238, 238, 232)), (1, (150, 148, 150))], 16, (92, 86, 92), arch=0.10, speck=12)
    ec = letters(title_text("ELEMENTAL CODEX"), 17, [(0, (255, 244, 188)), (.45, (250, 188, 62)), (.62, (226, 120, 36)), (1, (150, 44, 40))], 26, (122, 40, 34), speck=9)
    w = max(mc.width, ec.width) + 200
    cv = Image.new("RGBA", (w, mc.height + ec.height + 200))
    ex, ey = (w - ec.width) // 2, mc.height - 6
    for col, r, s in ((( 8, 4, 14), 28, 2.2), ((255, 120, 40), 44, .55)):
        g, p = glow(ec, col, r, s); paste(cv, g, ex - p, ey - p)
    g, p = glow(mc, (8, 4, 14), 18, 2.0); paste(cv, g, (w - mc.width)//2 - p, 30 - p)
    paste(cv, mc, (w - mc.width) // 2, 30)
    paste(cv, ec, ex, ey)
    # ribbon with the four cores
    rw, rh = 1180, 92
    rib = Image.new("RGBA", (rw, rh)); d = ImageDraw.Draw(rib)
    d.polygon([(0, 0), (rw, 0), (rw - 34, rh//2), (rw, rh), (0, rh), (34, rh//2)], fill=(24, 14, 34, 240), outline=(232, 184, 90, 255), width=5)
    sub = letters(block_text("AQUESTRPG".replace("Q", "C")), 1, [(0, (0,0,0)), (1, (0,0,0))], 1, (0,0,0)) if False else None
    from PIL import ImageFont
    fnt = ImageFont.truetype("C:/Windows/Fonts/georgiab.ttf", 44)
    text = "A STORY-DRIVEN RPG MODPACK"
    tw = sum(d.textlength(c, font=fnt) + 4 for c in text); x = (rw - tw) / 2
    for c in text:
        d.text((x, rh/2 - 2), c, font=fnt, fill=(255, 232, 184, 255), anchor="lm"); x += d.textlength(c, font=fnt) + 4
    ry = ey + ec.height + 4
    paste(cv, rib, (w - rw)//2, ry)
    for i, n in enumerate(("nature_core", "infernal_core", "aquarius_core", "void_core")):
        core = Image.open(ITEMS / f"{n}.png").convert("RGBA"); core = core.crop((0, 0, core.width, core.width)).resize((96, 96), Image.NEAREST)
        cx = (w - rw)//2 - 122 + 104*i if i < 2 else (w + rw)//2 + 26 + 104*(i - 2)
        col = [(120, 255, 110), (255, 150, 40), (100, 185, 255), (190, 130, 255)][i]
        g, p = glow(core, col, 14, 1.6); paste(cv, g, cx - p, ry - 2 - p); paste(cv, core, cx, ry - 2)
    return cv.crop(cv.getbbox())

# ---------- scene
def render(name):
    im = Image.open(SRC / f"{name}.png").convert("RGBA"); a = np.array(im); a[..., 3] = np.where(a[..., 3] > 40, 255, 0); im = Image.fromarray(a)
    return im.crop(im.getbbox())

def actor(cv, name, cx, by, h, rim, mirror=False, haze=0.0, hazecol=(70, 50, 100), rimdir=(0, -1), bright=1.0, halo=None, rot=0):
    im = render(name)
    if mirror: im = im.transpose(Image.FLIP_LEFT_RIGHT)
    k = h / im.height; im = im.resize((int(im.width * k), int(h)), Image.LANCZOS if k < 1 else Image.NEAREST)
    if rot: im = im.rotate(rot, Image.BICUBIC, expand=True)
    a = im.getchannel("A")
    rgb = ImageEnhance.Brightness(im.convert("RGB")).enhance(bright); rgb = ImageEnhance.Contrast(rgb).enhance(1.08)
    # darker toward the feet
    ramp = Image.linear_gradient("L").resize(im.size)
    rgb = Image.composite(Image.new("RGB", im.size, (20, 10, 30)), rgb, ramp.point(lambda v: max(0, v - 120) * 0.95))
    if haze: rgb = Image.blend(rgb, Image.new("RGB", im.size, hazecol), haze)
    off = max(5, int(h * 0.012))
    sh = Image.new("L", im.size); sh.paste(a, (-rimdir[0]*off, -rimdir[1]*off))
    rimm = ImageChops.subtract(a, sh)
    rgb = Image.composite(Image.new("RGB", im.size, rim), rgb, rimm.point(lambda v: int(v * (0.85 - haze))))
    out = rgb.convert("RGBA"); out.putalpha(a)
    x, y = cx - out.width / 2, by - out.height
    if halo:
        g, p = glow(out, halo, max(14, int(h*0.05)), 0.8); layer = Image.new("RGBA", cv.size); layer.paste(g, (int(x-p), int(y-p))); cv.alpha_composite(layer)
    layer = Image.new("RGBA", cv.size); layer.paste(out, (int(x), int(y))); cv.alpha_composite(layer)

def radial(cv, cx, cy, rx, ry, color, strength):
    yy, xx = np.mgrid[0:H, 0:W]
    d = np.clip(1 - np.sqrt(((xx - cx)/rx)**2 + ((yy - cy)/ry)**2), 0, 1) ** 1.6 * strength
    base = np.array(cv).astype(float)
    for i in range(3): base[..., i] = 255 - (255 - base[..., i]) * (1 - d * color[i] / 255)
    cv.paste(Image.fromarray(base.astype(np.uint8)))

def sky():
    stops = [(0, (12, 8, 28)), (.35, (44, 22, 70)), (.6, (128, 52, 92)), (.74, (232, 124, 72)), (.82, (255, 188, 108)), (1, (60, 30, 50))]
    col = np.array([lerp_stops(y / H, stops) for y in range(H)], np.uint8)
    cv = Image.fromarray(np.repeat(col[:, None, :], W, 1)).convert("RGBA")
    d = ImageDraw.Draw(cv)
    for _ in range(520):
        x, y = random.randrange(W), int(random.random()**2 * H * .55); s = random.choice((3, 3, 4, 6))
        d.rectangle([x, y, x+s, y+s], fill=(220, 215, 255, random.randrange(60, 220)) if True else 0)
    cl = Image.new("RGBA", cv.size); d = ImageDraw.Draw(cl)
    for _ in range(46):                      # blocky clouds
        x, y = random.randrange(-200, W), random.randrange(470, 1000); u = random.choice((22, 28, 36))
        col = lerp_stops((y - 470)/530, [(0, (116, 60, 120)), (1, (255, 160, 110))])
        for j in range(random.randrange(2, 4)):
            d.rectangle([x + j*u*random.randrange(0, 3), y + j*u//2, x + u*random.randrange(5, 13), y + (j+1)*u//2], fill=col + (125,))
    cv.alpha_composite(cl)
    return cv

def ridge(cv, base, amp, step, color, seed, rim=None):
    r = random.Random(seed); d = ImageDraw.Draw(cv); y = base
    for x in range(0, W, step):
        y = max(base - amp, min(base + amp, y + r.choice((-2, -1, -1, 0, 1, 1, 2)) * step // 2))
        d.rectangle([x, y, x + step - 1, H], fill=color)
        if rim: d.rectangle([x, y, x + step - 1, y + 5], fill=rim)

def banner(lg):
    cv = sky()
    radial(cv, W*.5, H*.74, 900, 520, (255, 170, 90), .75)
    ridge(cv, 1050, 90, 40, (92, 44, 86, 255), 3)
    # far titans
    hz = (120, 58, 98)
    actor(cv, "the_harbinger", 330, 1150, 430, (255, 150, 120), haze=.5, hazecol=hz)
    actor(cv, "netherite_monstrosity", 2250, 1180, 440, (255, 170, 110), haze=.45, hazecol=hz)
    actor(cv, "kraken", 880, 1080, 340, (255, 190, 150), haze=.6, hazecol=hz)
    actor(cv, "wither", 1720, 1060, 330, (190, 150, 255), haze=.55, hazecol=hz)
    actor(cv, "ender_dragon", 1285, 985, 330, (255, 160, 190), haze=.38, hazecol=(96, 44, 92), halo=(190, 70, 150))
    ridge(cv, 1180, 70, 32, (54, 26, 58, 255), 11)
    # sky bosses: the Dead God and the Starlight Golem
    actor(cv, "dead_god", 400, 830, 540, (255, 130, 110), halo=(230, 40, 50), rimdir=(1, -1), bright=1.3, rot=-6)
    actor(cv, "starlight_golem", 2170, 790, 430, (210, 250, 255), mirror=True, halo=(70, 160, 255), rimdir=(-1, -1), bright=1.08, rot=6)
    radial(cv, 120, 1150, 800, 700, (80, 255, 110), .22)
    radial(cv, 2440, 1150, 800, 700, (150, 90, 255), .30)
    # the front line
    actor(cv, "ignis", 690, 1345, 580, (255, 196, 80), halo=(255, 100, 20), rimdir=(1, -1), bright=1.12)
    actor(cv, "ender_guardian", 1880, 1345, 570, (220, 140, 255), halo=(150, 60, 255), rimdir=(-1, -1), bright=1.12)
    actor(cv, "ferrous_wroughtnaut", 250, 1400, 560, (190, 222, 180), rimdir=(1, -1))
    actor(cv, "scylla", 2330, 1405, 640, (140, 210, 255), halo=(40, 120, 220), rimdir=(-1, -1), bright=1.1)
    ridge(cv, 1360, 40, 48, (24, 11, 30, 255), 5, rim=(150, 70, 70, 255))
    # hero on a ledge
    d = ImageDraw.Draw(cv)
    u = 24
    for x in range(1280 - 17*u, 1280 + 17*u, u):        # stone outcrop under the hero
        dist = abs(x + u/2 - 1280) / u
        top = 1348 + int(max(0, dist - 5)**1.25 // 1.6) * u
        for y in range(top, H, u):
            n = random.randint(-7, 7); base = (86, 52, 66) if y == top else (44 - (y-top)//12, 25 - (y-top)//24, 40 - (y-top)//16)
            d.rectangle([x, y, x+u-1, y+u-1], fill=tuple(max(8, v + n) for v in base) + (255,))
        d.rectangle([x, top, x+u-1, top+4], fill=(214, 132, 88, 255))
    actor(cv, "hero", 1300, 1356, 500, (255, 196, 110), halo=(255, 140, 70), rimdir=(0, -1), bright=1.25)
    # embers
    e = Image.new("RGBA", cv.size); d = ImageDraw.Draw(e)
    for _ in range(420):
        x, y = random.randrange(W), int(H - random.random()**1.7 * H * .85); s = random.choice((4, 5, 7, 10))
        col = (255, 170, 70) if x < W*.6 else random.choice([(160, 120, 255), (110, 200, 255)])
        if x < 500 and y > 700: col = (140, 255, 130)
        d.rectangle([x, y, x+s, y+s], fill=col + (random.randrange(90, 230),))
    cv.alpha_composite(e.filter(ImageFilter.GaussianBlur(9))); cv.alpha_composite(e)
    # vignette and logo
    yy, xx = np.mgrid[0:H, 0:W]
    v = 1 - np.clip(np.sqrt(((xx - W/2)/(W*.72))**2 + ((yy - H/2)/(H*.8))**2) - .5, 0, 1) * .75
    a = np.array(cv).astype(float); a[..., :3] *= v[..., None]; cv = Image.fromarray(a.astype(np.uint8))
    k = min(1500 / lg.width, 600 / lg.height); l = lg.resize((int(lg.width*k), int(lg.height*k)), Image.LANCZOS)
    g, p = glow(l, (10, 4, 18), 40, .9); layer = Image.new("RGBA", cv.size); layer.paste(g, ((W-l.width)//2 - p, 46 - p)); cv.alpha_composite(layer)
    cv.alpha_composite(l, ((W - l.width)//2, 46))
    return cv.convert("RGB")

def icon():
    cv = Image.new("RGBA", (512, 512), (26, 14, 42, 255)); d = ImageDraw.Draw(cv)
    for r in range(330, 0, -6):
        d.ellipse([256-r, 300-r, 256+r, 300+r], fill=lerp_stops(r/330, [(0, (255, 176, 92)), (.45, (168, 62, 96)), (1, (26, 14, 42))]) + (255,))
    ec = letters(mask_from([[r for r in title_text("E")]], 0) if False else title_text("E"), 24, [(0, (255, 244, 188)), (.5, (250, 180, 56)), (1, (150, 44, 40))], 22, (122, 40, 34))
    k = 340 / ec.height; ec = ec.resize((int(ec.width*k), 340), Image.LANCZOS)
    g, p = glow(ec, (10, 4, 18), 16, 1.8); paste(cv, g, 256-ec.width//2-p, 66-p); paste(cv, ec, 256-ec.width//2, 66)
    for i, n in enumerate(("nature_core", "infernal_core", "aquarius_core", "void_core")):
        core = Image.open(ITEMS / f"{n}.png").convert("RGBA"); core = core.crop((0, 0, core.width, core.width)).resize((96, 96), Image.NEAREST)
        x, y = [(20, 20), (396, 20), (20, 396), (396, 396)][i]
        g, p = glow(core, [(120, 255, 110), (255, 150, 40), (100, 185, 255), (190, 130, 255)][i], 12, 1.4); paste(cv, g, x-p, y-p); paste(cv, core, x, y)
    d = ImageDraw.Draw(cv); d.rectangle([0, 0, 511, 511], outline=(232, 184, 90, 255), width=10)
    return cv.convert("RGB")

OUT.mkdir(parents=True, exist_ok=True)
lg = logo(); lg.save(OUT / "logo.png")
banner(lg).save(OUT / "banner.png", optimize=True)
icon().save(OUT / "icon.png")
print("ok", lg.size)
