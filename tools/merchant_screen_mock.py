"""Design mock for the Hollow Merchant's window as a real mod screen (replaces the KubeJS chest menu).

Drawn in GUI pixels (1x), shown at GUI scale 3 over a darkened in-game screenshot:
  previews/merchant/screen_mock.gif   opens as a rift, idles, hover a ware, hold OFFER, the item is pulled into the hole
  previews/merchant/screen_mock.png   one still of the idle window
"""
import math, os, random, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import numpy as np
from PIL import Image, ImageDraw, ImageFilter, ImageEnhance
import merchant_mod_mock as MM

HERE = os.path.dirname(os.path.abspath(__file__))
PREV = os.path.join(HERE, "..", "..", "previews")
OUT = os.path.join(PREV, "merchant")
VT = os.path.expanduser(r"~/AppData/Local/Temp/claude/s/079786613245/scratchpad/vtex/assets/minecraft/textures/")
S = 3
CW, CH = 380, 220                      # canvas (GUI px)
WX, WY, WW, WH = 10, 10, 360, 200      # the window

VOID, VOID2, DEEP, PURP, VIOL, GLOW = (12, 8, 20), (20, 13, 31), (34, 21, 52), (74, 42, 110), (150, 92, 230), (205, 160, 255)
GOLD, GOLD_D, GOLD_L, WHITE, GRAY, RED, GREEN = (214, 168, 70), (120, 86, 30), (250, 215, 120), (255, 255, 255), (150, 140, 170), (255, 90, 90), (120, 255, 150)

# ---------------- Minecraft's font ----------------
FONT = Image.open(VT + "font/ascii.png").convert("RGBA")
GW = {}
for code in range(256):
    gx, gy = (code % 16) * 8, (code // 16) * 8
    w = 0
    for x in range(8):
        if any(FONT.getpixel((gx + x, gy + y))[3] for y in range(8)): w = x + 1
    GW[code] = w + 1 if w else 4


def tw(s): return sum(GW.get(ord(c), 6) for c in s) - 1


def text(img, x, y, s, col, shadow=True, alpha=255):
    for pass_, c, off in ((0, tuple(v // 4 for v in col), 1), (1, col, 0)):
        if pass_ == 0 and not shadow: continue
        cx = x
        for ch in s:
            code = ord(ch)
            if code < 256 and ch != " ":
                g = FONT.crop(((code % 16) * 8, (code // 16) * 8, (code % 16) * 8 + 8, (code // 16) * 8 + 8))
                tint = Image.new("RGBA", (8, 8), c + (alpha,))
                img.paste(tint, (cx + off, y + off), g)
            cx += GW.get(code, 6)


def icon(name, vanilla=False, tint=None):
    p = (VT + "item/" + name + ".png") if vanilla else os.path.join(PREV, "hollow", "items", name + ".png")
    im = Image.open(p).convert("RGBA").crop((0, 0, 16, 16))
    if tint:
        a = np.asarray(im, float); lum = a[..., :3].mean(-1, keepdims=True) / 255
        a[..., :3] = lum * np.array(tint) * 1.3
        im = Image.fromarray(np.clip(a, 0, 255).astype(np.uint8), "RGBA")
    return im


def mantle_icon():
    im = Image.new("RGBA", (16, 16)); d = ImageDraw.Draw(im)
    d.ellipse([2, 5, 13, 10], outline=GLOW + (255,)); d.ellipse([5, 4, 10, 11], fill=(4, 2, 8, 255), outline=VIOL + (255,))
    for x, y in ((3, 12), (6, 14), (10, 13), (12, 11)): d.line([7, 9, x, y], fill=(30, 16, 48, 255))
    return im


SIGIL = icon("hollow_sigil")
WARES = [("Veil of the Hollow", 2, icon("veil_of_the_hollow")), ("Room in the Dark", 5, icon("filled_map", True)),
         ("Rift Pearl", 8, icon("rift_pearl")), ("Hollow-Touched", 15, icon("name_tag", True)),
         ("Voidrend I", 20, icon("enchanted_book", True)), ("Emptiness", 22, icon("emptiness_blade")),
         ("Hourglass", 36, icon("hourglass_of_the_unmade")), ("The Void Mantle", 100, mantle_icon())]
REQ = icon("iron_ingot", True, tint=(220, 50, 45))

rnd = random.Random(3)
STARS = [(rnd.uniform(0, WW), rnd.uniform(0, WH), rnd.choice((1, 1, 1, 2)), rnd.random()) for _ in range(140)]
NEB = Image.effect_noise((WW // 4, WH // 4), 60).resize((WW * 2, WH), Image.BICUBIC).filter(ImageFilter.GaussianBlur(6))


def ease(t): t = max(0.0, min(1.0, t)); return t * t * (3 - 2 * t)


# ---------------- pieces ----------------
def background(img, f):
    d = ImageDraw.Draw(img)
    d.rectangle([WX, WY, WX + WW - 1, WY + WH - 1], fill=VOID)
    n = np.asarray(NEB, float)
    off = int(f * 0.5) % WW
    n = np.roll(n, -off, axis=1)[:, :WW] / 255
    neb = np.zeros((WH, WW, 4)); neb[..., 0] = 90; neb[..., 1] = 40; neb[..., 2] = 150
    neb[..., 3] = np.clip((n - 0.45) * 260, 0, 70)
    img.alpha_composite(Image.fromarray(neb.astype(np.uint8), "RGBA"), (WX, WY))
    for x, y, layer, ph in STARS:
        xx = WX + (x - f * (0.15 * layer)) % WW
        tw_ = 0.5 + 0.5 * math.sin(f * 0.4 + ph * 20)
        c = tuple(int(v * (0.35 + 0.65 * tw_)) for v in ((200, 170, 255) if layer == 2 else (120, 100, 170)))
        d.point((int(xx), int(WY + y)), fill=c)


def frame_border(img, f):
    d = ImageDraw.Draw(img)
    x0, y0, x1, y1 = WX, WY, WX + WW - 1, WY + WH - 1
    d.rectangle([x0, y0, x1, y1], outline=GOLD_D)
    d.rectangle([x0 + 1, y0 + 1, x1 - 1, y1 - 1], outline=GOLD)
    d.rectangle([x0 + 2, y0 + 2, x1 - 2, y1 - 2], outline=(40, 26, 14))
    for cx, cy in ((x0, y0), (x1, y0), (x0, y1), (x1, y1)):      # corner gems
        d.polygon([(cx, cy - 3), (cx + 3, cy), (cx, cy + 3), (cx - 3, cy)], fill=VIOL, outline=GOLD_L)
        d.point((cx, cy), fill=WHITE)
    # runes along the bottom edge light up in a travelling wave
    n = 26
    for i in range(n):
        x = x0 + 12 + i * (WW - 24) / (n - 1)
        k = max(0.0, math.cos((i / n - f / 40) * 2 * math.pi * 1.0)) ** 6
        c = tuple(int(a + (b - a) * k) for a, b in zip(GOLD_D, GLOW))
        d.polygon([(x, y1 - 1), (x + 1, y1), (x, y1 + 1), (x - 1, y1)], fill=c)
    # void tendrils creeping over each corner
    for cx, cy, sx, sy in ((x0, y0, 1, 1), (x1, y0, -1, 1), (x0, y1, 1, -1), (x1, y1, -1, -1)):
        for k in range(3):
            ang0 = math.radians((12 + 32 * k)) ; L = 22 + 7 * math.sin(f * 0.12 + k * 2 + cx * 0.01)
            pts = []
            for s in range(18):
                u = s / 17
                a = ang0 + 0.9 * math.sin(f * 0.15 + u * 4 + k) * u
                pts.append((cx + sx * math.cos(a) * L * u * 1.4, cy + sy * math.sin(a) * L * u))
            for s in range(len(pts) - 1):
                w = max(1, int(4 * (1 - s / len(pts))) + 1)
                d.line([pts[s], pts[s + 1]], fill=(170, 100, 255), width=w + 2)
            for s in range(len(pts) - 1):
                w = max(1, int(4 * (1 - s / len(pts))) + 1)
                d.line([pts[s], pts[s + 1]], fill=(4, 2, 8), width=w)


def panel(d, x0, y0, x1, y1, fill=VOID2, edge=PURP):
    d.rectangle([x0, y0, x1, y1], fill=fill, outline=edge)
    d.line([x0 + 1, y0 + 1, x1 - 1, y0 + 1], fill=tuple(min(255, v + 18) for v in edge))


def title(img, f, sigils, bump):
    text(img, WX + 20, WY + 6, "The Hollow Merchant", GLOW)
    # spinning sigil coin + count
    k = abs(math.cos(f * 0.12)); w = max(2, int(16 * k))
    coin = SIGIL.resize((w, 16), Image.NEAREST)
    cx = WX + WW - 52
    img.alpha_composite(coin, (cx + (16 - w) // 2, WY + 3))
    s = str(sigils)
    text(img, cx + 19, WY + 7 - int(3 * bump), s, GOLD_L if bump <= 0 else (180, 255, 200))
    text(img, cx - tw("Sigils") - 4, WY + 7, "Sigils", GOLD)


ARCH = (WX + 8, WY + 22, WX + 96, WY + 150)     # where the merchant stands


def left(img, f, line):
    d = ImageDraw.Draw(img)
    x0, y0, x1, y1 = ARCH
    # portal arch: dark interior with a slow swirl, gold rim, a violet glow line inside
    d.rectangle([x0, y0 + 14, x1, y1], fill=(8, 5, 14))
    d.pieslice([x0, y0, x1, y0 + 30], 180, 360, fill=(8, 5, 14))
    cx, cy = (x0 + x1) / 2, (y0 + y1) / 2 + 6
    for k in range(90):
        r = (k * 0.9 + f * 0.6) % 70
        a = k * 2.4 + f * 0.05 + r * 0.06
        x, y = cx + math.cos(a) * r * 0.62, cy + math.sin(a) * r
        if x0 < x < x1 and y0 + 6 < y < y1:
            c = tuple(int(v * (1 - r / 70) * 0.8) for v in (110, 60, 190))
            d.point((x, y), fill=c)
    d.arc([x0, y0, x1, y0 + 30], 180, 360, fill=GOLD)
    d.line([x0, y0 + 15, x0, y1], fill=GOLD); d.line([x1, y0 + 15, x1, y1], fill=GOLD)
    d.line([x0 - 2, y1, x1 + 2, y1], fill=GOLD_L); d.line([x0 - 2, y1 + 1, x1 + 2, y1 + 1], fill=GOLD_D)
    d.arc([x0 + 2, y0 + 2, x1 - 2, y0 + 28], 180, 360, fill=(70 + int(40 * math.sin(f * 0.2)), 40, 120))
    # what he says, typed out
    panel(d, WX + 6, WY + 156, WX + 98, WY + 192)
    words = line[:max(0, min(len(line), int(f * 0.9) % (len(line) + 30)))]
    lines, cur = [], ""
    for w in words.split(" "):
        if tw(cur + " " + w) > 84 and cur: lines.append(cur); cur = w
        else: cur = (cur + " " + w).strip()
    lines.append(cur)
    for i, l in enumerate(lines[:3]): text(img, WX + 10, WY + 160 + i * 10, l, (200, 185, 225))


def black_hole(img, f, cx, cy, swallow=None):
    """the centre piece: a glowing accretion halo, three tilted particle rings, tendrils that lash out, specks spiralling in"""
    halo = Image.new("RGBA", img.size, (0, 0, 0, 0)); hd = ImageDraw.Draw(halo)
    for r in range(30, 12, -2):
        al = int(70 * (1 - (r - 12) / 18) ** 1.5 * (0.85 + 0.15 * math.sin(f * 0.2)))
        hd.ellipse([cx - r * 1.5, cy - r * 0.55, cx + r * 1.5, cy + r * 0.55], fill=(150, 70, 255, al))
    img.alpha_composite(halo)
    d = ImageDraw.Draw(img)
    rings = [(44, 12, 0.35, 0.05), (36, 20, -0.95, -0.07), (48, 8, 1.25, 0.04)]
    back, front = [], []
    for ri, (a, b, tilt, spd) in enumerate(rings):
        for k in range(80):
            th = k / 80 * 2 * math.pi + f * spd
            x, y = a * math.cos(th), b * math.sin(th)
            xr, yr = x * math.cos(tilt) - y * math.sin(tilt), x * math.sin(tilt) + y * math.cos(tilt)
            bright = 0.5 + 0.5 * math.sin(th * 3 + f * 0.3 + ri)
            (front if math.sin(th) > 0 else back).append((cx + xr, cy + yr, bright, ri))
    def dots(lst, dim):
        for x, y, br, ri in lst:
            br *= dim
            c = (int(240 * br), int(215 * br), int(255 * br)) if ri == 0 else (int(180 * br), int(110 * br), int(255 * br))
            d.point((x, y), fill=c)
    dots(back, 0.6)
    # tendrils: each lashes out of the hole every few seconds and snaps back
    for k in range(5):
        ph = ((f + k * 17) % 60) / 60
        if ph > 0.45: continue
        reach = math.sin(ph / 0.45 * math.pi) * (26 + 8 * (k % 2))
        a0 = k * 1.26 + 0.3
        pts = []
        for s in range(14):
            u = s / 13
            a = a0 + 0.6 * math.sin(u * 5 + f * 0.4 + k) * u
            pts.append((cx + math.cos(a) * (12 + reach * u), cy + math.sin(a) * (12 + reach * u) * 0.8))
        for s in range(13):
            d.line([pts[s], pts[s + 1]], fill=(170, 100, 255), width=max(1, 3 - s // 5) + 1)
        for s in range(13):
            d.line([pts[s], pts[s + 1]], fill=(4, 2, 8), width=max(1, 3 - s // 5))
    pr = 15 + math.sin(f * 0.25)
    for r, c in ((pr + 2, (60, 30, 110)), (pr + 1, (130, 80, 220)), (pr, (225, 195, 255)), (pr - 1, (120, 70, 200)), (pr - 2, (10, 5, 16))):
        d.ellipse([cx - r, cy - r, cx + r, cy + r], fill=c)
    d.ellipse([cx - pr + 3, cy - pr + 3, cx + pr - 3, cy + pr - 3], fill=(0, 0, 0))
    dots(front, 1.0)
    for k in range(40):                                     # specks spiralling in
        ph = ((f * 0.025) + k / 40) % 1
        r = 52 * (1 - ph) + 14
        a = k * 2.399 + ph * 6
        x, y = cx + math.cos(a) * r, cy + math.sin(a) * r * 0.7
        c = tuple(int(v * (0.25 + 0.75 * ph)) for v in (210, 160, 255))
        d.point((x, y), fill=c)


def rift_crack(img, f, x, y0, y1, seed):
    """a jagged rift in place of a plain divider, with light running along it"""
    d = ImageDraw.Draw(img)
    r = random.Random(seed)
    pts, y = [], y0
    while y < y1:
        pts.append((x + r.randint(-2, 2), y)); y += r.randint(3, 7)
    pts.append((x, y1))
    for i in range(len(pts) - 1):
        u = i / len(pts)
        k = max(0.0, math.cos((u - (f * 0.02 + seed * 0.3) % 1) * 2 * math.pi)) ** 12
        c = tuple(int(a + (b - a) * k) for a, b in zip((70, 40, 110), (235, 210, 255)))
        d.line([pts[i], pts[i + 1]], fill=(4, 2, 8), width=3)
        d.line([pts[i], pts[i + 1]], fill=c, width=1)


def wisps(img, f):
    """dark smoke rising off the bottom edge of the window"""
    d = ImageDraw.Draw(img)
    r = random.Random(9)
    for k in range(34):
        ph = ((f * 0.02) + r.random()) % 1
        x = WX + 6 + r.random() * (WW - 12) + math.sin(ph * 6 + k) * 3
        y = WY + WH - 4 - ph * 26
        if WX + 100 < x < WX + 212 and y > WY + 168: continue      # keep the Offer button clear
        al = int(200 * (1 - ph))
        sz = 1 + (k % 3 == 0)
        d.rectangle([x, y, x + sz, y + sz], fill=(120, 60, 200, al) if k % 4 == 0 else (10, 4, 18, al))


def request(img, f, cx, cy, carried, need, state):
    d = ImageDraw.Draw(img)
    text(img, cx - tw("HE SEEKS") // 2, WY + 22, "HE SEEKS", GOLD)
    # progress ring: how much of what he wants you carry
    frac = min(1.0, carried / need)
    full = frac >= 1
    for k in range(96):
        a = -math.pi / 2 + k / 96 * 2 * math.pi
        on = k / 96 < frac
        x, y = cx + math.cos(a) * 20, cy + math.sin(a) * 20
        pulse = 0.7 + 0.3 * math.sin(f * 0.25 - k * 0.2)
        c = tuple(int(v * pulse) for v in ((150, 255, 190) if full else GOLD_L)) if on else (50, 34, 70)
        d.point((x, y), fill=c)
    if state["item"] > 0:
        sc = state["item"]
        bob = int(round(math.sin(f * 0.2)))
        ic = REQ.resize((max(1, int(16 * sc)), max(1, int(16 * sc))), Image.NEAREST)
        if sc < 1: ic = ic.rotate(state["spin"], expand=False)
        img.alpha_composite(ic, (int(cx - ic.width / 2), int(cy - ic.height / 2) + bob))
        if sc >= 1: text(img, int(cx + 3), int(cy + 3) + bob, "8", WHITE)
    lines = [("8x Supremium Ingot", WHITE), ("Offering", GRAY), ("1 Sigil + 1 skill point", GOLD)]
    if state["done"]: lines = [("He is satisfied.", (180, 255, 200)), ("Return in 2 days,", GRAY), ("somewhere new.", GRAY)]
    for i, (s, c) in enumerate(lines): text(img, cx - tw(s) // 2, WY + 134 + i * 10, s, c)
    # carried count
    if not state["done"]:
        s = "You carry %d" % carried
        text(img, cx - tw(s) // 2, WY + 112, s, (150, 255, 180) if full else RED)


def offer_button(img, f, cx, hover, hold, done):
    d = ImageDraw.Draw(img)
    x0, y0, x1, y1 = cx - 40, WY + 172, cx + 40, WY + 190
    panel(d, x0, y0, x1, y1, fill=(28, 16, 42) if not hover else (44, 24, 66), edge=GOLD if not done else GOLD_D)
    if hold > 0:
        d.rectangle([x0 + 1, y0 + 1, x0 + 1 + int((x1 - x0 - 2) * hold), y1 - 1], fill=(120, 60, 200))
        sw = (f * 6) % (x1 - x0)
        d.line([x0 + sw, y0 + 1, x0 + sw - 4, y1 - 1], fill=(220, 190, 255))
    s = "Fulfilled" if done else ("Hold..." if hold > 0 else "Offer")
    text(img, cx - tw(s) // 2, y0 + 5, s, GRAY if done else (GOLD_L if hover else WHITE))
    if hover and not done:
        for k in range(4):
            a = f * 0.3 + k * math.pi / 2
            d.point((cx + math.cos(a) * 44, y0 + 9 + math.sin(a) * 12), fill=GLOW)


CARDX, CARDY, CARDW, CARDH = WX + 216, WY + 34, 136, 19


def wares(img, f, sigils, hover):
    d = ImageDraw.Draw(img)
    text(img, CARDX + 2, WY + 22, "WARES", GOLD)
    for i, (name, cost, ic) in enumerate(WARES):
        hv = (i == hover)
        x = CARDX - (3 if hv else 0); y = CARDY + i * (CARDH + 1)
        can = sigils >= cost
        panel(d, x, y, x + CARDW, y + CARDH - 1, fill=(34, 20, 52) if hv else VOID2, edge=VIOL if hv else (54, 34, 80))
        if hv:                                   # a shimmer sweeping across the hovered card
            sx = (f * 7) % (CARDW + 30) - 15
            for k in range(6):
                if 0 <= sx + k < CARDW: d.line([x + sx + k, y + 1, x + sx + k - 5, y + CARDH - 2], fill=(90 - k * 10, 60 - k * 6, 140 - k * 12))
        img.alpha_composite(ic, (x + 2, y + 1))
        text(img, x + 21, y + 6, name, WHITE if can else (170, 160, 185))
        s = str(cost)
        text(img, x + CARDW - 14 - tw(s), y + 6, s, GOLD_L if can else RED)
        img.alpha_composite(SIGIL.resize((8, 8), Image.NEAREST), (x + CARDW - 11, y + 5))


def tooltip(img, x, y, lines):
    d = ImageDraw.Draw(img)
    w = max(tw(s) for s, _ in lines) + 8; h = len(lines) * 10 + 6
    x, y = x - w - 14, y - h + 26
    d.rectangle([x, y, x + w, y + h], fill=(16, 1, 16, 255))
    d.rectangle([x + 1, y + 1, x + w - 1, y + h - 1], outline=(80, 0, 255))
    for i, (s, c) in enumerate(lines): text(img, x + 4, y + 4 + i * 10, s, c)


def cursor(img, x, y, press=False):
    d = ImageDraw.Draw(img)
    pts = [(x, y), (x, y + 11), (x + 3, y + 8), (x + 5, y + 12), (x + 7, y + 11), (x + 5, y + 7), (x + 9, y + 7)]
    d.polygon(pts, fill=(255, 255, 255) if not press else (220, 200, 255), outline=(0, 0, 0))


# ---------------- the merchant (3D, rendered at full resolution) ----------------
KEY = (0, 255, 0)
MCACHE = {}


def merchant_img(f):
    t = (f % 48) / 48
    k = (round(t * 24), f % 60 in range(40, 46))
    if k not in MCACHE:
        x0, y0, x1, y1 = ARCH
        size = ((x1 - x0 - 2) * S, (y1 - y0 - 6) * S)
        im = MM.render(t, 18, 6, 6.4, size, (0, 21, 0), wink_on=k[1], particles=True, ground=False, frame=f, bgcol=KEY)
        a = np.asarray(im, int)
        mask = (a[..., 1] > a[..., 0] + 50) & (a[..., 1] > a[..., 2] + 50)
        rgba = np.dstack([a, np.where(mask, 0, 255)]).astype(np.uint8)
        MCACHE[k] = Image.fromarray(rgba, "RGBA")
    return MCACHE[k]


# ---------------- timeline ----------------
BACK = Image.open(os.path.join(OUT, "ingame_1_front_day.png")).convert("RGB")
BACK = BACK.resize((CW * S, int(BACK.height * CW * S / BACK.width))).crop((0, 0, CW * S, CH * S))
BACK = ImageEnhance.Brightness(BACK.filter(ImageFilter.GaussianBlur(4))).enhance(0.35).convert("RGBA")

LINE = "Ah... you found me. Bring me what I seek, and the void will remember you."
BH = (WX + 156, WY + 70)


def scene(f):
    st = {"item": 1.0, "spin": 0, "done": False}
    sigils, bump, hover, hold, mouse, press, tip = 7, 0, -1, 0, (CW - 30, CH - 20), False, None
    flash = 0
    if 36 <= f < 48:                     # hover the Void Mantle
        k = ease((f - 36) / 5); tx, ty = CARDX + 60, CARDY + 7 * 20 + 8
        mouse = (int(CW - 30 + (tx - CW + 30) * k), int(CH - 20 + (ty - CH + 20) * k))
        if f >= 41:
            hover = 7
            tip = [("The Void Mantle", (255, 170, 255)), ("Void tendrils from your back", GRAY),
                   ("and a black hole crown.", GRAY), ("Cosmetic. Top of the line.", (190, 140, 255)),
                   ("100 Sigils - you have 7", RED)]
    if f >= 48:
        k = ease((f - 48) / 4); fx, fy = CARDX + 60, CARDY + 148; tx, ty = BH[0] + 4, WY + 181
        mouse = (int(fx + (tx - fx) * k), int(fy + (ty - fy) * k))
    if 52 <= f < 64: hold = (f - 52) / 11; press = True
    if f >= 64:
        p = (f - 64) / 10
        st["item"] = max(0.0, 1 - p); st["spin"] = p * 720
        if f >= 72: flash = max(0, 1 - (f - 72) / 6)
        if f >= 74: sigils, bump = 8, max(0, 1 - (f - 74) / 6); st["done"] = True
    return st, sigils, bump, hover, hold, mouse, press, tip, flash


def draw(f):
    st, sigils, bump, hover, hold, mouse, press, tip, flash = scene(f)
    base = Image.new("RGBA", (CW, CH), (0, 0, 0, 0))
    background(base, f)
    wisps(base, f)
    title(base, f, sigils, bump)
    left(base, f, LINE)
    d = ImageDraw.Draw(base)
    rift_crack(base, f, WX + 102, WY + 20, WY + 194, 1); rift_crack(base, f, WX + 210, WY + 20, WY + 194, 2)
    black_hole(base, f, *BH)
    request(base, f, BH[0], BH[1], 12, 8, st)
    offer_button(base, f, BH[0], hover=f >= 50, hold=hold, done=st["done"])
    wares(base, f, sigils, hover)
    frame_border(base, f)
    if flash > 0:                                      # the item is taken: a ring bursts from the hole
        r = 10 + (1 - flash) * 40
        d.ellipse([BH[0] - r, BH[1] - r * 0.8, BH[0] + r, BH[1] + r * 0.8], outline=tuple(int(v * flash) for v in (230, 200, 255)))
    out = BACK.copy()
    big = base.resize((CW * S, CH * S), Image.NEAREST)
    out.alpha_composite(big)
    x0, y0, x1, y1 = ARCH
    out.alpha_composite(merchant_img(f), ((x0 + 1) * S, (y0 + 6) * S))
    # glow pass over the bright parts
    g = np.asarray(big.convert("RGB"), float)
    lum = g.max(-1)
    glow = np.where((lum > 170)[..., None] & (g[..., 2:3] > 150), g, 0)
    gl = Image.fromarray(glow.astype(np.uint8)).filter(ImageFilter.GaussianBlur(5))
    o = np.asarray(out.convert("RGB"), float) + np.asarray(gl, float) * 0.6
    out = Image.fromarray(np.clip(o, 0, 255).astype(np.uint8)).convert("RGBA")
    top = Image.new("RGBA", (CW, CH), (0, 0, 0, 0))
    if tip: tooltip(top, mouse[0] + 8, mouse[1] - 30, tip)
    if f >= 12: cursor(top, *mouse, press)
    out.alpha_composite(top.resize((CW * S, CH * S), Image.NEAREST))
    if f < 12:                                         # opens as a rift: a bright slit that tears open
        k = ease(f / 11)
        h = int(WH * S * k / 2); cy = (WY + WH // 2) * S
        o = np.asarray(out, np.uint8).copy(); b = np.asarray(BACK, np.uint8)
        o[:max(0, cy - h)] = b[:max(0, cy - h)]; o[cy + h:] = b[cy + h:]
        o[:, :WX * S] = b[:, :WX * S]; o[:, (WX + WW) * S:] = b[:, (WX + WW) * S:]
        out = Image.fromarray(o, "RGBA"); dd = ImageDraw.Draw(out)
        for yy in (cy - h, cy + h):
            dd.rectangle([WX * S - 10 * (1 - k), yy - 2, (WX + WW) * S + 10 * (1 - k), yy + 2], fill=(230, 200, 255))
    return out.convert("RGB")


if __name__ == "__main__":
    n = 84
    frames = [draw(f) for f in range(n)]
    frames[0].save(os.path.join(OUT, "screen_mock.gif"), save_all=True, append_images=frames[1:], duration=80, loop=0)
    draw(30).save(os.path.join(OUT, "screen_mock.png"))
    draw(44).save(os.path.join(OUT, "screen_mock_hover.png"))
    print("ok", n)
