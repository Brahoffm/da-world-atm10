"""Design mock for the Vault's bank window as a real mod screen (replaces the KubeJS chest menus).

Drawn in GUI pixels, shown at GUI scale 3. Real item slots in the middle, the banker on the left, tabs on the right.
  python bank_screen_mock.py nyx     nyx_screen.png     an open personal tab
  python bank_screen_mock.py orion   orion_screen.png   a faction tab, with the member rules and the log
  python bank_screen_mock.py locked  locked_screen.png  a locked tab: hold to unlock, the vault door fills and turns
  python bank_screen_mock.py open    open_screen.gif    the door unlocking and swinging into the void
Needs Minecraft's own textures (not in this repo): set DW_MC_TEX to an extracted assets/minecraft/textures folder.
"""
import math, os, random, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import numpy as np
from PIL import Image, ImageDraw, ImageFilter
import banker_mod_mock as BM

TEX = os.environ["DW_MC_TEX"]; OUT = BM.OUT; S = 3
CW, CH = 400, 250; X, Y, W, H = 10, 9, 380, 232
WHITE, GRAY, GREEN, RED = (255, 255, 255), (146, 150, 176), (120, 255, 160), (255, 96, 90)
TH = {"nyx": dict(bg=(8, 10, 26), panel=(15, 19, 44), hi=(26, 34, 74), edge=(48, 66, 130), acc=(90, 225, 255), accl=(205, 248, 255), trim=(232, 190, 80), trimd=(130, 98, 36), neb=(30, 80, 170), name="Nyx", title="Personal Banking"),
      "orion": dict(bg=(18, 13, 16), panel=(32, 26, 30), hi=(56, 42, 42), edge=(110, 76, 52), acc=(255, 166, 60), accl=(255, 228, 160), trim=(210, 156, 82), trimd=(126, 86, 42), neb=(150, 44, 30), name="Orion", title="Faction Vaults")}
FONT = Image.open(os.path.join(TEX, "font", "ascii.png")).convert("RGBA")
GW = {}
for c in range(256):
    g = np.asarray(FONT.crop((c % 16 * 8, c // 16 * 8, c % 16 * 8 + 8, c // 16 * 8 + 8)))[..., 3].any(0)
    GW[c] = int(np.nonzero(g)[0].max()) + 2 if g.any() else 4


def tw(s): return sum(GW[ord(c)] for c in s) - 1


def text(im, x, y, s, col, centre=False):
    if centre: x -= tw(s) // 2
    for off, cc in ((1, tuple(v // 4 for v in col)), (0, col)):
        cx = int(x)
        for ch in s:
            c = ord(ch); g = FONT.crop((c % 16 * 8, c // 16 * 8, c % 16 * 8 + 8, c // 16 * 8 + 8))
            if ch != " ": im.paste(Image.new("RGBA", (8, 8), cc + (255,)), (cx + off, int(y) + off), g)
            cx += GW[c]


def item(n, tint=None):
    im = Image.open(os.path.join(TEX, "item", n + ".png")).convert("RGBA").crop((0, 0, 16, 16))
    if tint:
        a = np.asarray(im, float).copy(); a[..., :3] = a[..., :3].mean(-1, keepdims=True) / 255 * np.array(tint) * 1.3
        im = Image.fromarray(np.clip(a, 0, 255).astype(np.uint8), "RGBA")
    return im


def mix(a, b, k): return tuple(int(p + (q - p) * max(0, min(1, k))) for p, q in zip(a, b))
def ease(k): k = max(0, min(1, k)); return k * k * (3 - 2 * k)


def panel(d, x0, y0, x1, y1, fill, edge):
    d.rectangle([x0, y0, x1, y1], fill=fill, outline=edge); d.line([x0 + 1, y0 + 1, x1 - 1, y0 + 1], fill=mix(edge, WHITE, .12))


def background(im, th, f):
    d = ImageDraw.Draw(im); d.rectangle([X, Y, X + W - 1, Y + H - 1], fill=th["bg"])
    r = np.random.default_rng(4); n = Image.fromarray((r.random((10, 16)) * 255).astype(np.uint8)).resize((W, H), Image.BICUBIC)
    a = np.zeros((H, W, 4), np.uint8); a[..., :3] = th["neb"]; a[..., 3] = np.clip((np.asarray(n, float) - 120) * .55, 0, 62)
    im.alpha_composite(Image.fromarray(a, "RGBA"), (X, Y)); rr = random.Random(3)
    for _ in range(170):
        x, y, l, p = rr.random() * W, rr.random() * H, rr.choice((1, 1, 2)), rr.random()
        d.point((X + int((x - f * .15 * l) % W), Y + int(y)), fill=mix(th["bg"], th["accl"] if l == 2 else th["edge"], .35 + .5 * abs(math.sin(f * .2 + p * 20))))


def frame(im, th, f):
    d = ImageDraw.Draw(im); x1, y1 = X + W - 1, Y + H - 1
    for i, c in enumerate((th["trimd"], th["trim"], mix(th["trimd"], (0, 0, 0), .7))): d.rectangle([X + i, Y + i, x1 - i, y1 - i], outline=c)
    for i in range(34):                                            # lights chase along the frame like a vault's status lamps
        k = max(0, math.cos((i / 34 - f / 36) * 2 * math.pi)) ** 8; x = X + 14 + i * (W - 28) / 33
        for y in (Y, y1): d.rectangle([x - 1, y - 1, x + 1, y + 1], fill=mix(th["trimd"], th["accl"], k))
    for cx, cy, sx, sy in ((X, Y, 1, 1), (x1, Y, -1, 1), (X, y1, 1, -1), (x1, y1, -1, -1)):      # bolted corner plates
        d.polygon([(cx - sx * 3, cy - sy * 3), (cx + sx * 15, cy - sy * 3), (cx - sx * 3, cy + sy * 15)], fill=th["trimd"], outline=th["trim"])
        d.rectangle([cx + sx * 1 - 1, cy + sy * 1 - 1, cx + sx * 1 + 1, cy + sy * 1 + 1], fill=th["accl"])


def arch(im, th, f, line):
    d = ImageDraw.Draw(im); x0, y0, x1, y1 = X + 9, Y + 23, X + 97, Y + 152; dark = mix(th["bg"], th["neb"], .38)
    d.rounded_rectangle([x0, y0, x1, y1], 14, fill=dark, outline=th["trim"]); cx, cy = (x0 + x1) / 2, (y0 + y1) / 2
    for k in range(110):                                           # stars streaming past the airlock
        a = k * 2.399; r = (k * 1.3 + f * .8) % 72; px, py = cx + math.cos(a) * r * .6, cy + math.sin(a) * r * .85
        if x0 + 3 < px < x1 - 3 and y0 + 3 < py < y1 - 3: d.point((px, py), fill=mix(dark, th["acc"], r / 90))
    for y in (y0 + 30, y0 + 64, y0 + 98):
        for x in (x0, x1): d.rectangle([x - 1, y - 3, x + 1, y + 3], fill=th["acc"])
    panel(d, X + 7, Y + 158, X + 99, Y + 223, th["panel"], th["edge"])
    text(im, X + 12, Y + 162, th["name"], th["acc"]); cur, ys = "", Y + 174
    for w in line.split() + [None]:
        if w is None or tw((cur + " " + w).strip()) > 82: text(im, X + 12, ys, cur, mix(WHITE, th["acc"], .25)); ys += 10; cur = ""
        cur = (cur + " " + (w or "")).strip()


GX, GY = X + 110, Y + 36
def slots(im, th, f, rows, stuff, hover=None):
    d = ImageDraw.Draw(im)
    for r in range(rows):
        for c in range(9):
            x, y = GX + c * 18, GY + r * 18; hv = hover == (c, r)
            d.rectangle([x, y, x + 17, y + 17], fill=mix(th["panel"], th["acc"], .28 if hv else .03 + .03 * math.sin(f * .2 + c * .6 + r)), outline=th["acc"] if hv else mix(th["edge"], th["bg"], .35))
    inv = Y + 144; text(im, GX + 1, inv - 11, "Inventory", GRAY)
    for r in range(4):
        for c in range(9):
            x, y = GX + c * 18, inv + r * 18 + (4 if r == 3 else 0); d.rectangle([x, y, x + 17, y + 17], fill=mix(th["bg"], (0, 0, 0), .25), outline=mix(th["edge"], th["bg"], .6))
    for (c, r, n, cnt, *t) in stuff:
        x, y = GX + c * 18 + 1, (GY + r * 18 + 1) if r < 10 else (inv + (r - 10) * 18 + 1 + (4 if r == 13 else 0))
        im.alpha_composite(item(n, *t), (x, y))
        if cnt > 1: text(im, x + 17 - tw(str(cnt)), y + 9, str(cnt), WHITE)


def door(im, th, f, cx, cy, R, fill, turn, swing=0.0):
    """the round vault door; fill 0..1 lights the ring, turn spins the wheel, swing 0..1 opens it on the void"""
    d = ImageDraw.Draw(im); E = lambda r, c, o=None, sx=1.0, dx=0: d.ellipse([cx + dx - r * sx, cy - r, cx + dx + r * sx, cy + r], fill=c, outline=o)
    E(R + 7, th["trimd"], th["trim"]); E(R + 3, (3, 2, 8))
    for k in range(120):                                           # what lies behind the door
        a = k * 2.399 + f * .06; r = (k * .9 + f) % R; d.point((cx + math.cos(a + r * .05) * r, cy + math.sin(a + r * .05) * r), fill=mix((3, 2, 8), th["accl"], 1 - r / R))
    for k in range(72):
        a = -math.pi / 2 + k / 72 * 2 * math.pi; x, y = cx + math.cos(a) * (R + 5), cy + math.sin(a) * (R + 5); on = k / 72 < fill
        d.rectangle([x - 1, y - 1, x + (1 if on else 0), y + (1 if on else 0)], fill=mix(th["acc"], WHITE, .4 * abs(math.sin(f * .3 - k * .2))) if on else mix(th["trimd"], (0, 0, 0), .5))
    sx = math.cos(swing * math.pi / 2)
    if sx < .06: return
    dx = -(1 - sx) * R; steel = mix(th["panel"], (150, 156, 172), .42); E(R, steel, th["trim"], sx, dx); E(R * .82, mix(steel, (0, 0, 0), .25), th["trimd"], sx, dx); E(R * .6, mix(steel, (0, 0, 0), .08), th["trim"], sx, dx)
    for k in range(8):                                             # bolts draw in as the wheel turns
        a = k / 8 * 2 * math.pi; r0, r1 = R * .66, R * (.96 - .14 * min(1, turn / 2)); d.line([(cx + dx + math.cos(a) * r0 * sx, cy + math.sin(a) * r0), (cx + dx + math.cos(a) * r1 * sx, cy + math.sin(a) * r1)], fill=th["trim"], width=4)
    for k in range(6):
        a = k / 6 * 2 * math.pi + turn * 2.4; d.line([(cx + dx, cy), (cx + dx + math.cos(a) * R * .5 * sx, cy + math.sin(a) * R * .5)], fill=th["trimd"], width=4); d.line([(cx + dx, cy), (cx + dx + math.cos(a) * R * .48 * sx, cy + math.sin(a) * R * .48)], fill=th["trim"], width=2)
    d.ellipse([cx + dx - R * .4 * sx, cy - R * .4, cx + dx + R * .4 * sx, cy + R * .4], outline=th["trim"], width=2); E(R * .16, th["acc"], th["accl"], sx, dx)


def tabs(im, th, f, owned, sel, names, costs, y0=36):
    d = ImageDraw.Draw(im); x = X + 284; text(im, x + 2, Y + 23, "TABS", th["trim"])
    for i in range(6):
        y, on, own = Y + y0 + i * 22, i == sel, i < owned; xx = x - (4 if on else 0)
        panel(d, xx, y, X + W - 10, y + 19, th["hi"] if on else th["panel"], th["acc"] if on else th["edge"] if own else mix(th["edge"], th["bg"], .55))
        cx, cy = xx + 11, y + 10; d.ellipse([cx - 7, cy - 7, cx + 7, cy + 7], fill=mix(th["bg"], (0, 0, 0), .4), outline=th["trim"] if own else th["trimd"])   # little vault dials
        a = f * .1 + i if own else 0
        for k in range(3): q = a + k * 2.094; d.line([cx, cy, cx + math.cos(q) * 5, cy + math.sin(q) * 5], fill=th["acc"] if own else mix(th["trimd"], (0, 0, 0), .2))
        text(im, xx + 22, y + 2, names[i] if own else "Tab %d" % (i + 1), WHITE if own else GRAY); text(im, xx + 22, y + 11, costs[i], th["acc"] if own else mix(GRAY, th["bg"], .25))


def button(im, th, x0, y0, x1, y1, s, hot=False, hold=0):
    d = ImageDraw.Draw(im); panel(d, x0, y0, x1, y1, th["hi"] if hot else th["panel"], th["trim"])
    if hold: d.rectangle([x0 + 1, y0 + 1, x0 + 1 + (x1 - x0 - 2) * hold, y1 - 1], fill=mix(th["acc"], th["bg"], .4))
    text(im, (x0 + x1) // 2, y0 + (y1 - y0) // 2 - 3, s, th["accl"] if hot else WHITE, True)


def compose(im, who, f, tip=None):
    frame(im, TH[who], f)
    x0, y0, x1, y1 = X + 9, Y + 23, X + 97, Y + 152; BM.use(who); key = (0, 255, 0)
    p = np.asarray(BM.shot(f / 48, 20, 7, 2.75 * S * .78, ((x1 - x0 - 4) * S, (y1 - y0 - 4) * S), (0, 21, 0), f, key, False), int)
    g = (p[..., 1] > p[..., 0] + 60) & (p[..., 1] > p[..., 2] + 60); p = Image.fromarray(np.dstack([p, np.where(g, 0, 255)]).astype(np.uint8), "RGBA")
    out = Image.new("RGBA", (CW * S, CH * S), (16, 16, 22, 255)); big = im.resize((CW * S, CH * S), Image.NEAREST); out.alpha_composite(big); out.alpha_composite(p, ((x0 + 2) * S, (y0 + 2) * S))
    a = np.asarray(out.convert("RGB"), float); br = np.where((a.max(-1) > 215)[..., None] & ((a.max(-1) - a.min(-1)) > 60)[..., None], a, 0)
    a += np.asarray(Image.fromarray(br.astype(np.uint8)).filter(ImageFilter.GaussianBlur(6)), float) * .55; out = Image.fromarray(np.clip(a, 0, 255).astype(np.uint8)).convert("RGBA")
    if tip:
        t = Image.new("RGBA", (CW, CH)); d = ImageDraw.Draw(t); tx, ty, L = tip; w = max(tw(s) for s, _ in L) + 8
        d.rectangle([tx, ty, tx + w, ty + len(L) * 10 + 6], fill=(14, 6, 20, 245), outline=TH[who]["acc"]); [text(t, tx + 4, ty + 4 + i * 10, s, c) for i, (s, c) in enumerate(L)]
        out.alpha_composite(t.resize(out.size, Image.NEAREST))
    return out.convert("RGB")


def base(who, f, line, right):
    im = Image.new("RGBA", (CW, CH)); th = TH[who]; background(im, th, f); arch(im, th, f, line)
    text(im, X + 18, Y + 8, th["name"], th["acc"]); text(im, X + 22 + tw(th["name"]), Y + 8, "- " + th["title"], th["trim"])
    text(im, X + W - 24 - tw(right), Y + 8, right, th["accl"]); text(im, X + W - 17, Y + 7, "x", th["trim"]); return im, th


PCOST = ["27 slots", "27 slots", "16 ATM Ingot", "32 Vibranium", "64 Unobtain.", "1 ATM Star"]
def nyx():
    im, th = base("nyx", 9, "Nothing is lost out here. Only stored.", "2 of 6 tabs"); text(im, GX + 1, Y + 24, "Tools", th["accl"]); text(im, GX + 161 - tw("11 / 27"), Y + 24, "11 / 27", GRAY)
    st = [(0, 0, "netherite_sword", 1), (1, 0, "netherite_pickaxe", 1), (2, 0, "elytra", 1), (3, 0, "totem_of_undying", 1), (4, 0, "nether_star", 3), (0, 1, "diamond", 64), (1, 1, "diamond", 41), (2, 1, "emerald", 64), (3, 1, "netherite_ingot", 22), (0, 2, "golden_apple", 16), (1, 2, "ender_pearl", 16),
          (0, 11, "bread", 32), (1, 11, "iron_ingot", 64), (4, 12, "redstone", 48), (0, 13, "diamond_sword", 1), (1, 13, "bow", 1), (8, 13, "cooked_beef", 28)]
    slots(im, th, 9, 3, st, (4, 0)); d = ImageDraw.Draw(im)
    for i, s in enumerate(("Deposit", "Restock", "Sort")): button(im, th, GX + i * 55, Y + 96, GX + 51 + i * 55, Y + 111, s, i == 2)
    panel(d, GX, Y + 115, GX + 161, Y + 129, mix(th["bg"], (0, 0, 0), .4), th["edge"]); text(im, GX + 5, Y + 119, "Search your bank...", mix(GRAY, th["bg"], .3))
    tabs(im, th, 9, 2, 0, ["Tools", "Ores"], PCOST); button(im, th, X + 284, Y + 172, X + W - 10, Y + 188, "Rename tab"); button(im, th, X + 284, Y + 192, X + W - 10, Y + 208, "Tab icon")
    compose(im, "nyx", 9, (GX + 14, GY + 22, [("Nether Star", (255, 255, 140)), ("Click to take, shift-click to send", GRAY), ("to your inventory", GRAY)])).save(os.path.join(OUT, "nyx_screen.png"))


def orion():
    im, th = base("orion", 14, "Your leader sets the rules. I just guard the airlock.", "Da World Inc."); text(im, GX + 1, Y + 24, "Shared Ores", th["accl"]); text(im, GX + 161 - tw("Full access"), Y + 24, "Full access", th["acc"])
    st = [(c, r, n, k) for c, r, n, k in [(0, 0, "netherite_ingot", 64), (1, 0, "netherite_ingot", 64), (2, 0, "netherite_ingot", 12), (0, 1, "diamond", 64), (1, 1, "diamond", 64), (2, 1, "diamond", 64), (3, 1, "diamond", 9), (0, 2, "gold_ingot", 64), (1, 2, "gold_ingot", 50), (0, 3, "iron_ingot", 64), (1, 3, "iron_ingot", 64), (2, 3, "iron_ingot", 64), (0, 4, "redstone", 64), (1, 4, "lapis_lazuli", 64), (2, 4, "coal", 64), (0, 13, "netherite_pickaxe", 1), (1, 13, "cooked_beef", 40), (0, 11, "emerald", 12)]]
    slots(im, th, 14, 5, st, (3, 1)); tabs(im, th, 14, 3, 0, ["Shared Ores", "Gear", "Officers"], ["Full", "Deposit", "View only", "160 Vibran.", "320 Unobt.", "5 ATM Stars"])
    button(im, th, X + 284, Y + 172, X + 325, Y + 188, "Log", True); button(im, th, X + 329, Y + 172, X + W - 10, Y + 188, "Rules"); d = ImageDraw.Draw(im)
    panel(d, X + 284, Y + 192, X + W - 10, Y + 223, mix(th["bg"], (0, 0, 0), .4), th["edge"]); text(im, X + 288, Y + 196, "Member +64", GREEN); text(im, X + 288, Y + 208, "Officer -16", RED)
    compose(im, "orion", 14, None).save(os.path.join(OUT, "orion_screen.png"))


def locked(f, hold, turn, swing, done=False):
    im, th = base("nyx", f, "The void keeps what you give it. I keep the void." if not done else "There. A little more of the dark is yours.", "3 of 6 tabs" if done else "2 of 6 tabs"); cx, cy = GX + 81, Y + 92
    text(im, cx, Y + 24, "PERSONAL TAB 3", th["trim"], True); door(im, th, f, cx, cy, 50, 1 if done else hold, turn, swing)
    if done and swing > .95: text(im, cx, cy - 4, "UNLOCKED", th["accl"], True)
    else: text(im, cx, Y + 157, "16x Allthemodium Ingot", WHITE, True); text(im, cx, Y + 168, "You carry 21", GREEN, True)
    button(im, th, cx - 52, Y + 184, cx + 52, Y + 204, "Open tab" if done else "Hold..." if hold else "Hold to unlock", True, 0 if done else hold); text(im, cx, Y + 211, "Taken from your inventory", GRAY, True)
    tabs(im, th, f, 3 if done else 2, 2, ["Tools", "Ores", "New tab"], PCOST[:2] + (["27 slots"] if done else PCOST[2:3]) + PCOST[3:]); return compose(im, "nyx", f)


if __name__ == "__main__":
    w = sys.argv[1]
    if w == "nyx": nyx()
    elif w == "orion": orion()
    elif w == "locked": locked(10, .62, .6, 0).save(os.path.join(OUT, "locked_screen.png"))
    else:
        fr = []
        for f in range(40):
            h = ease((f - 5) / 13); done = f >= 19; fr.append(locked(f, 0 if f < 5 else max(.01, h), h * 2 + max(0, f - 18) * .05, ease((f - 20) / 11), done).resize((CW * 2, CH * 2), Image.LANCZOS))
        fr[0].save(os.path.join(OUT, "open_screen.gif"), save_all=True, append_images=fr[1:] + [fr[-1]] * 8, duration=90, loop=0)
    print("ok", w)
