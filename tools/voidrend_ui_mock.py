"""Mock-up of the Voidrend inventory look, drawn from the game's own textures at GUI scale 4:
  - behind the item: a pulsing void aura with a black-hole core (drawn before the slot's item, like a client script would)
  - over the item: violet sparks drifting up
  - the tooltip: a violet-to-black void frame and one flavour line
Left: an ordinary enchanted sword, right: the same with Voidrend. Writes previews/voidrend/ui.gif and ui.png.
"""
import os
import zipfile, io, math, random
from PIL import Image, ImageDraw

JAR = os.path.expanduser(r'~/curseforge/minecraft/Install/versions/1.21.1/1.21.1.jar')
z = zipfile.ZipFile(JAR)
def tex(n): return Image.open(io.BytesIO(z.read('assets/minecraft/textures/' + n))).convert('RGBA')
INV = tex('gui/container/inventory.png')
SWORD = tex('item/netherite_sword.png')
DSWORD = tex('item/diamond_sword.png')
FONT = tex('font/ascii.png')
S = 4

def glyph_w(c):
    i = ord(c); gx, gy = (i % 16) * 8, (i // 16) * 8
    if c == ' ': return 4
    w = 0
    for x in range(8):
        for y in range(8):
            if FONT.getpixel((gx + x, gy + y))[3] > 0: w = x + 1
    return w + 1
def text(img, s, x, y, col, shadow=True):
    for pass_ in ((1, tuple(c // 4 for c in col)), (0, col)) if shadow else ((0, col),):
        off, c = pass_
        cx = x
        for ch in s:
            i = ord(ch); gx, gy = (i % 16) * 8, (i // 16) * 8
            g = FONT.crop((gx, gy, gx + 8, gy + 8))
            m = Image.new('RGBA', (8, 8), c + (255,))
            img.paste(m, (cx + off, y + off), g)
            cx += glyph_w(ch)
    return cx
def tw(s): return sum(glyph_w(c) for c in s)

def glint(icon, f):
    """the vanilla enchant shimmer, roughly: a purple band sliding across"""
    g = icon.copy(); px = g.load()
    for y in range(16):
        for x in range(16):
            r, gg, b, a = px[x, y]
            if a == 0: continue
            k = max(0.0, 1 - abs(((x + y - f * 0.8) % 40) - 10) / 6)
            px[x, y] = (min(255, int(r + 120 * k)), min(255, int(gg + 40 * k)), min(255, int(b + 160 * k)), a)
    return g

def aura(f):
    """drawn behind the item: violet glow, a black-hole core, a bright ring; pulses over 40 frames"""
    a = Image.new('RGBA', (20, 20), (0, 0, 0, 0)); px = a.load()
    pulse = 0.5 + 0.5 * math.sin(f / 40 * 2 * math.pi)
    for y in range(20):
        for x in range(20):
            d = math.hypot(x - 9.5, y - 9.5)
            ring = max(0, 1 - abs(d - (6.6 + pulse)) / 1.1)
            glow = max(0, 1 - d / (9.5 + pulse)) ** 1.1
            core = max(0, 1 - d / 3.6) ** 0.7
            r = int(110 * glow + 210 * ring); g = int(25 * glow + 130 * ring); b = int(190 * glow + 255 * ring)
            al = min(255, int(255 * glow + 200 * ring))
            if core > 0: r, g, b, al = int(r * (1 - core)), int(g * (1 - core)), int(b * (1 - core)), min(255, al + int(255 * core))
            px[x, y] = (min(255, r), min(255, g), min(255, b), al)
    return a

rng = random.Random(4)
SPARKS = [(rng.uniform(1, 15), rng.uniform(0, 40), rng.choice([(224, 176, 255), (155, 48, 255), (255, 255, 255)])) for _ in range(5)]
def sparks(img, ox, oy, f):
    d = ImageDraw.Draw(img)
    for x, t0, col in SPARKS:
        t = (f + t0) % 40
        if t > 20: continue
        y = 15 - t * 0.75
        al = int(255 * (1 - abs(t - 10) / 10))
        d.point((ox + int(x), oy + int(y)), fill=col + (al,))

def tooltip(img, x, y, lines, void):
    w = max(tw(s) for s, c in lines) + 6; h = 8 + (len(lines) - 1) * 10 + 6
    if len(lines) > 1: h += 2
    bg = (5, 0, 8, 240) if void else (16, 0, 16, 240)
    b0, b1 = ((155, 48, 255, 255), (26, 0, 51, 255)) if void else ((80, 0, 255, 80), (40, 0, 127, 80))
    ov = Image.new('RGBA', img.size, (0, 0, 0, 0)); d = ImageDraw.Draw(ov)
    d.rectangle([x - 3, y - 4, x + w - 4, y + h - 5], fill=bg)
    d.rectangle([x - 4, y - 3, x + w - 3, y + h - 6], fill=bg)
    for i in range(h - 2):
        k = i / max(1, h - 3); c = tuple(int(b0[j] + (b1[j] - b0[j]) * k) for j in range(4))
        d.point((x - 3, y - 3 + i), fill=c); d.point((x + w - 4, y - 3 + i), fill=c)
    d.line([x - 3, y - 3, x + w - 4, y - 3], fill=b0); d.line([x - 3, y + h - 6, x + w - 4, y + h - 6], fill=b1)
    if void:                                 # little stars in the corners
        for (sx, sy) in ((x - 3, y - 3), (x + w - 4, y - 3)):
            d.point((sx, sy - 1), fill=(224, 176, 255, 255)); d.point((sx - 1, sy), fill=(224, 176, 255, 255)); d.point((sx + 1, sy), fill=(224, 176, 255, 255))
    img.alpha_composite(ov)
    yy = y
    for i, (s, c) in enumerate(lines):
        text(img, s, x, yy, c)
        yy += 12 if i == 0 else 10

def frame(f):
    W, H = 300, 130
    img = Image.new('RGBA', (W, H), (40, 40, 40, 255))
    panel = INV.crop((0, 136, 176, 166)).copy()          # the hotbar strip of the inventory window
    img.alpha_composite(panel, (6, 6))
    # slot 0: ordinary enchanted netherite sword; slot 1: with Voidrend
    s0 = (6 + 8, 6 + 6); s1 = (6 + 26, 6 + 6)
    img.alpha_composite(glint(SWORD, f), s0)
    img.alpha_composite(aura(f), (s1[0] - 2, s1[1] - 2))
    img.alpha_composite(glint(SWORD, f), s1)
    sparks(img, s1[0], s1[1], f)
    text(img, 'normal', s0[0] - 6, 34, (170, 170, 170))
    text(img, 'Voidrend', s1[0] - 2, 44, (255, 85, 255))
    # close-up of both slots
    for k, (sx, sy) in enumerate((s0, s1)):
        z = img.crop((sx - 1, sy - 1, sx + 17, sy + 17)).resize((54, 54), Image.NEAREST)
        img.alpha_composite(z, (8 + k * 60, 62))
    text(img, 'close-up', 8, 118, (120, 120, 120))
    tooltip(img, 120, 8, [('Netherite Sword', (255, 85, 255)), ('Voidrend III', (255, 85, 255)), ('Sharpness V', (170, 170, 170)),
                           ('The void follows the cut.', (170, 0, 170)), ('', (0, 0, 0)), ('* VOID-TOUCHED *', (224, 176, 255))], True)
    tooltip(img, 136, 86, [('Netherite Sword', (255, 255, 255)), ('Sharpness V', (170, 170, 170))], False)
    text(img, 'old tooltip', 240, 90, (120, 120, 120))
    return img.resize((W * S, H * S), Image.NEAREST)

frames = [frame(f) for f in range(0, 40, 2)]
frames[0].save('previews/voidrend/ui.png')
fr = [x.convert('RGB').quantize(255) for x in frames]
fr[0].save('previews/voidrend/ui.gif', save_all=True, append_images=fr[1:], duration=100, loop=0)
print('ok')
