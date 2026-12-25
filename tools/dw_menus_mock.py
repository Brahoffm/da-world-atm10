"""Design mocks for the Event Horizon menus rebuilt as real mod screens (replacing the KubeJS chest windows and the FancyMenu pause layout).

Drawn in GUI pixels and shown at GUI scale 3 over a blurred in-game shot of spawn:
  previews/menus/dw_menu.png         the Event Horizon Menu (; or /dw): a live map of the island to travel, today's news, you
  previews/menus/dw_menu_rules.png   the same window with the Server page open
  previews/menus/pause.png           the Esc menu with a "right now on Event Horizon" card
  previews/menus/dw_menu_open.gif    the Event Horizon Menu opening and a hover on the map
"""
import math, os, random
import numpy as np
from PIL import Image, ImageDraw, ImageFilter, ImageEnhance

HERE = os.path.dirname(os.path.abspath(__file__))
PREV = os.path.join(HERE, "..", "..", "previews")
OUT = os.path.join(PREV, "menus"); os.makedirs(OUT, exist_ok=True)
VT = os.path.expanduser(r"~/AppData/Local/Temp/claude/s/079786613245/scratchpad/vtex/assets/minecraft/textures/")
FM = os.path.join(HERE, "..", "player-pack", "installer", "config", "fancymenu", "assets", "daworld")
SHOT = os.path.expanduser(r"~/curseforge/minecraft/Instances/All the Mods 10 - ATM10 (1)/screenshots/2026-12-21_19.27.18.png")
S = 3
CW, CH = 427, 240

# the Event Horizon family: night navy + ice + gold (the title screen); the Vault: charcoal + gold; the Hollow: violet
NIGHT, NAVY, NAVY2, NAVY3 = (8, 12, 28), (14, 22, 46), (22, 34, 68), (36, 52, 96)
ICE, ICEL, ICED = (150, 196, 245), (222, 238, 255), (70, 100, 150)
GOLD, GOLD_D, GOLD_L = (214, 168, 70), (120, 86, 30), (250, 215, 120)
WHITE, GRAY, DIM, RED, GREEN, VIOL = (255, 255, 255), (160, 170, 190), (100, 110, 135), (255, 95, 95), (120, 240, 150), (190, 140, 255)
COAL, COAL2, COAL3 = (18, 18, 20), (30, 29, 32), (46, 44, 48)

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


def text(img, x, y, s, col, shadow=True):
    for pass_, c, off in ((0, tuple(v // 4 for v in col), 1), (1, col, 0)):
        if pass_ == 0 and not shadow: continue
        cx = x
        for ch in s:
            code = ord(ch)
            if code < 256 and ch != " ":
                g = FONT.crop(((code % 16) * 8, (code // 16) * 8, (code % 16) * 8 + 8, (code // 16) * 8 + 8))
                img.paste(Image.new("RGBA", (8, 8), c + (255,)), (cx + off, y + off), g)
            cx += GW.get(code, 6)


def ctext(img, cx, y, s, col): text(img, cx - tw(s) // 2, y, s, col)


def icon(name, where="item"):
    if where == "hollow": p = os.path.join(PREV, "hollow", "items", name + ".png")
    else: p = VT + where + "/" + name + ".png"
    return Image.open(p).convert("RGBA").crop((0, 0, 16, 16))


def put(img, ic, x, y, scale=1):
    if scale != 1: ic = ic.resize((16 * scale, 16 * scale), Image.NEAREST)
    img.alpha_composite(ic, (int(x), int(y)))


def head(img, x, y, skin=(70, 50, 40), face=(200, 150, 110), hair=(40, 28, 20)):
    d = ImageDraw.Draw(img)
    d.rectangle([x, y, x + 7, y + 7], fill=face); d.rectangle([x, y, x + 7, y + 1], fill=hair)
    d.point([(x + 2, y + 4), (x + 5, y + 4)], fill=(40, 60, 140)); d.line([x + 3, y + 6, x + 4, y + 6], fill=(140, 80, 70))


# ---------------- background ----------------
BACK = Image.open(SHOT).convert("RGB").resize((CW * S, CH * S), Image.LANCZOS)
BACK = ImageEnhance.Brightness(BACK.filter(ImageFilter.GaussianBlur(6))).enhance(0.42).convert("RGBA")

rnd = random.Random(7)
STARS = [(rnd.uniform(0, 1), rnd.uniform(0, 1), rnd.random()) for _ in range(220)]


def starfield(img, x0, y0, x1, y1, t=0.0, top=NIGHT, bot=NAVY):
    d = ImageDraw.Draw(img)
    for yy in range(y0, y1 + 1):
        k = (yy - y0) / max(1, y1 - y0)
        d.line([x0, yy, x1, yy], fill=tuple(int(top[i] + (bot[i] - top[i]) * k) for i in range(3)))
    for sx, sy, ph in STARS:
        px, py = x0 + int(sx * (x1 - x0)), y0 + int(sy * (y1 - y0))
        tw_ = 0.5 + 0.5 * math.sin(t * 2 + ph * 20)
        v = int(60 + 140 * ph * tw_)
        d.point((px, py), fill=(v, v + 10, min(255, v + 40)))


def window(img, x0, y0, x1, y1, t=0.0, theme="dw"):
    d = ImageDraw.Draw(img)
    d.rectangle([x0 + 2, y0 + 2, x1 + 2, y1 + 2], fill=(0, 0, 0))           # drop shadow
    if theme == "vault":
        d.rectangle([x0, y0, x1, y1], fill=COAL)
        for yy in range(y0, y1, 4): d.line([x0, yy, x1, yy], fill=COAL2)       # brushed steel
    else:
        starfield(img, x0, y0, x1, y1, t)
    d.rectangle([x0, y0, x1, y1], outline=GOLD_D)
    d.rectangle([x0 + 1, y0 + 1, x1 - 1, y1 - 1], outline=GOLD)
    d.rectangle([x0 + 2, y0 + 2, x1 - 2, y1 - 2], outline=(ICED if theme == "dw" else GOLD_D))
    for cx, cy in ((x0, y0), (x1, y0), (x0, y1), (x1, y1)):                   # gold corner studs
        d.polygon([(cx, cy - 3), (cx + 3, cy), (cx, cy + 3), (cx - 3, cy)], fill=GOLD_L, outline=GOLD_D)


def header(img, x, y, w, label, col=GOLD):
    text(img, x, y, label, col)
    d = ImageDraw.Draw(img)
    d.line([x + tw(label) + 4, y + 4, x + w, y + 4], fill=GOLD_D)
    d.line([x + tw(label) + 4, y + 3, x + w, y + 3], fill=tuple(int(v * 0.7) for v in col))


def panel(img, x0, y0, x1, y1, fill=NAVY, edge=NAVY3, alpha=230):
    ov = Image.new("RGBA", img.size, (0, 0, 0, 0)); d = ImageDraw.Draw(ov)
    d.rectangle([x0, y0, x1, y1], fill=fill + (alpha,), outline=edge)
    img.alpha_composite(ov)


def button(img, x, y, w, h, label, kind="navy", hover=False, ic=None, disabled=False):
    d = ImageDraw.Draw(img)
    if kind == "gold":
        top, bot, edge, tc = ((255, 222, 130), (196, 146, 52), (255, 240, 180), (60, 36, 8)) if hover else ((236, 196, 100), (170, 122, 40), GOLD_L, (60, 36, 8))
    elif kind == "red":
        top, bot, edge, tc = ((96, 30, 36), (60, 18, 24), (255, 120, 120) if hover else (160, 60, 60), (255, 190, 190))
    elif kind == "vault":
        top, bot, edge, tc = ((70, 64, 52), (40, 37, 32), GOLD_L if hover else GOLD_D, GOLD_L)
    else:
        top, bot, edge, tc = ((40, 62, 112), (24, 38, 74), ICEL, WHITE) if hover else (NAVY3, NAVY2, ICED, ICEL)
    if disabled: top, bot, edge, tc = (36, 38, 46), (28, 30, 36), (60, 64, 76), DIM
    for yy in range(y, y + h):
        k = (yy - y) / max(1, h - 1)
        d.line([x, yy, x + w - 1, yy], fill=tuple(int(top[i] + (bot[i] - top[i]) * k) for i in range(3)))
    d.rectangle([x, y, x + w - 1, y + h - 1], outline=edge)
    d.line([x + 1, y + h, x + w, y + h], fill=(0, 0, 0)); d.line([x + w, y + 1, x + w, y + h], fill=(0, 0, 0))
    if ic is not None:
        put(img, ic, x + 3, y + (h - 16) // 2)
        text(img, x + 22, y + (h - 8) // 2, label, tc, shadow=kind != "gold")
    else:
        text(img, x + (w - tw(label)) // 2, y + (h - 8) // 2, label, tc, shadow=kind != "gold")


def slot(img, x, y, theme="dw"):
    d = ImageDraw.Draw(img)
    if theme == "vault":
        d.rectangle([x, y, x + 17, y + 17], fill=(14, 13, 15)); d.line([x, y, x + 17, y], fill=(6, 6, 7)); d.line([x, y, x, y + 17], fill=(6, 6, 7))
        d.line([x + 1, y + 17, x + 17, y + 17], fill=(62, 58, 52)); d.line([x + 17, y + 1, x + 17, y + 17], fill=(62, 58, 52))
    else:
        d.rectangle([x, y, x + 17, y + 17], fill=(10, 15, 32)); d.line([x, y, x + 17, y], fill=(4, 6, 14)); d.line([x, y, x, y + 17], fill=(4, 6, 14))
        d.line([x + 1, y + 17, x + 17, y + 17], fill=(52, 72, 118)); d.line([x + 17, y + 1, x + 17, y + 17], fill=(52, 72, 118))


def count(img, x, y, n):
    if n > 1: s = str(n); text(img, x + 17 - tw(s), y + 9, s, WHITE)


def tooltip(img, x, y, lines, edge=(40, 80, 200)):
    d = ImageDraw.Draw(img)
    w = max(tw(s) for s, _ in lines) + 8; h = len(lines) * 10 + 5
    x = min(x, CW - w - 3); y = max(3, y)
    d.rectangle([x, y, x + w, y + h], fill=(10, 12, 26))
    d.rectangle([x + 1, y + 1, x + w - 1, y + h - 1], outline=edge)
    for i, (s, c) in enumerate(lines): text(img, x + 4, y + 4 + i * 10, s, c)


def cursor(img, x, y):
    d = ImageDraw.Draw(img)
    d.polygon([(x, y), (x, y + 11), (x + 3, y + 8), (x + 5, y + 12), (x + 7, y + 11), (x + 5, y + 7), (x + 9, y + 7)], fill=WHITE, outline=(0, 0, 0))


def finish(base, top=None):
    out = BACK.copy()
    out.alpha_composite(base.resize((CW * S, CH * S), Image.NEAREST))
    if top is not None: out.alpha_composite(top.resize((CW * S, CH * S), Image.NEAREST))
    return out.convert("RGB")


# ---------------- small art ----------------
def dome_glyph(img, x, y, col=ICE):
    d = ImageDraw.Draw(img)
    d.pieslice([x, y, x + 14, y + 12], 180, 360, fill=col)
    for i in range(2, 14, 3): d.line([x + i, y + 1, x + i, y + 6], fill=ICED)
    d.rectangle([x - 1, y + 6, x + 15, y + 7], fill=ICEL)


def sigil(img, x, y): put(img, icon("hollow_sigil", "hollow"), x, y)


def eye_marker(img, x, y, t):
    d = ImageDraw.Draw(img)
    r = 6 + 2 * math.sin(t * 4)
    d.ellipse([x - r, y - r, x + r, y + r], outline=(150, 92, 230))
    d.ellipse([x - 3, y - 2, x + 3, y + 2], fill=(20, 10, 34), outline=VIOL); d.point((x, y), fill=(240, 220, 255))


# the island: x, z -> map px (1 block = 1.05 px); domes as in dw_menu.js
PLACES = [("Spawn", 0, 0, 15, (130, 180, 240), (225, 240, 255), "The main dome, with the portal to the wild."),
          ("Frost Hub", 0, -29, 10, (150, 220, 240), (235, 250, 255), "The north dome. Ice and snow."),
          ("Mushroom Hub", 29, 0, 10, (200, 60, 60), (240, 200, 190), "The east dome. Giant mushrooms."),
          ("End Hub", 0, 29, 10, (220, 215, 160), (190, 150, 220), "The south dome. End stone and chorus."),
          ("Nether Hub", -29, 0, 10, (150, 30, 40), (60, 170, 150), "The west dome. Nylium and a lava pool."),
          ("The Vault", 26, -26, 7, (214, 168, 70), (40, 38, 40), "The bank. Your bank and your faction's vault.")]


def island_map(img, x0, y0, x1, y1, t, hover=None, merchant=2):
    panel(img, x0, y0, x1, y1, fill=(6, 9, 20), edge=NAVY3, alpha=255)
    d = ImageDraw.Draw(img)
    cx, cy = (x0 + x1) // 2 + 6, (y0 + y1) // 2 - 9
    k = 1.12
    # floating island: grass top, stone rim
    rr = random.Random(2)
    pts = []
    for i in range(40):
        a = i / 40 * math.tau
        r = 55 + rr.uniform(-3, 3)
        pts.append((cx + math.cos(a) * r * 1.05, cy + math.sin(a) * r * 0.92))
    d.polygon([(px, py + 5) for px, py in pts], fill=(70, 66, 74))
    d.polygon(pts, fill=(56, 104, 52), outline=(84, 140, 70))
    for i in range(140):                                                         # grass speckle
        a = rr.uniform(0, math.tau); r = rr.uniform(0, 50)
        d.point((cx + math.cos(a) * r, cy + math.sin(a) * r * 0.88), fill=(66, 120, 60) if i % 2 else (48, 92, 46))
    for (_, px, pz, *_r) in PLACES[1:5]:                                          # paths
        d.line([cx, cy, cx + px * k, cy + pz * k], fill=(150, 150, 150), width=3)
    d.line([cx, cy, cx + 26 * k, cy - 26 * k], fill=(150, 150, 150), width=2)
    # the Hollow Rift gate on the west ledge
    gx, gy = cx - 63, cy
    for i in range(3):
        a = t * 3 + i * 2.1
        d.arc([gx - 6, gy - 8, gx + 6, gy + 8], math.degrees(a), math.degrees(a) + 200, fill=(150 + 30 * i, 92, 230))
    d.rectangle([gx - 1, gy - 9, gx + 1, gy - 8], fill=(40, 30, 60))
    for i, (name, px, pz, r, col, top, _l) in enumerate(PLACES):
        mx, my = cx + px * k, cy + pz * k
        if hover == i:
            d.ellipse([mx - r - 4, my - r - 4, mx + r + 4, my + r + 4], outline=GOLD_L)
            d.ellipse([mx - r - 3, my - r - 3, mx + r + 3, my + r + 3], outline=GOLD)
        d.ellipse([mx - r, my - r + 2, mx + r, my + r + 2], fill=(30, 30, 36))
        d.ellipse([mx - r, my - r, mx + r, my + r], fill=col, outline=tuple(min(255, v + 50) for v in col))
        d.ellipse([mx - r * 0.5, my - r * 0.55, mx + r * 0.1, my - r * 0.05], fill=top)  # dome shine
    eye_marker(img, cx + PLACES[merchant][1] * k + 10, cy + PLACES[merchant][2] * k - 10, t)
    # you are here
    yx, yy = cx + 4, cy + 14
    d.polygon([(yx, yy - 4), (yx + 3, yy + 3), (yx, yy + 1), (yx - 3, yy + 3)], fill=WHITE, outline=(0, 0, 0))
    text(img, x0 + 4, y1 - 11, "N", DIM); d.line([x0 + 7, y1 - 13, x0 + 7, y1 - 19], fill=DIM)
    text(img, gx - 10, gy + 11, "Rift", VIOL)
    return cx, cy, k


# ---------------- the Event Horizon Menu ----------------
MX0, MY0, MX1, MY1 = 12, 10, 414, 230


def dw_menu(t=0.0, hover=1, page="home", mouse=None, open_k=1.0):
    base = Image.new("RGBA", (CW, CH), (0, 0, 0, 0)); top = Image.new("RGBA", (CW, CH), (0, 0, 0, 0))
    window(base, MX0, MY0, MX1, MY1, t)
    dome_glyph(base, MX0 + 8, MY0 + 7)
    text(base, MX0 + 28, MY0 + 9, "Event Horizon Menu", ICEL)
    # you: head, name, sigils, skill points
    x = MX1 - 8
    s = "2"; x -= tw(s); text(base, x, MY0 + 9, s, GREEN); x -= 18; put(base, icon("experience_bottle"), x, MY0 + 5)
    s = "7"; x -= tw(s) + 6; text(base, x, MY0 + 9, s, GOLD_L); x -= 18; sigil(base, x, MY0 + 5)
    s = "Player"; x -= tw(s) + 8; text(base, x, MY0 + 9, s, WHITE); head(base, x - 11, MY0 + 9)
    d = ImageDraw.Draw(base)
    d.line([MX0 + 4, MY0 + 22, MX1 - 4, MY0 + 22], fill=GOLD_D)
    # left: travel
    LX0, LX1 = MX0 + 8, MX0 + 208
    header(base, LX0, MY0 + 28, LX1 - LX0, "TRAVEL")
    cx, cy, k = island_map(base, LX0, MY0 + 40, LX1, MY0 + 164, t, hover=hover)
    button(base, LX0, MY0 + 169, 64, 20, "Home", ic=icon("oak_door"))
    button(base, LX0 + 68, MY0 + 169, 72, 20, "The Wild", ic=icon("ender_pearl"))
    text(base, LX0 + 146, MY0 + 172, "Ready", GREEN); text(base, LX0 + 146, MY0 + 181, "to travel", DIM)
    # right: today / you / server
    RX0, RX1 = MX0 + 216, MX1 - 8
    if page == "home":
        header(base, RX0, MY0 + 28, RX1 - RX0, "TODAY")
        panel(base, RX0, MY0 + 40, RX1, MY0 + 72)
        eye_marker(base, RX0 + 11, MY0 + 51, t)
        text(base, RX0 + 22, MY0 + 44, "The Hollow Merchant", VIOL)
        text(base, RX0 + 22, MY0 + 54, "At the Mushroom Hub", ICEL)
        text(base, RX0 + 22, MY0 + 63, "Leaves in 1h 40m", DIM)
        button(base, RX1 - 30, MY0 + 52, 26, 14, "Go", hover=False)
        panel(base, RX0, MY0 + 76, RX1, MY0 + 108)
        put(base, icon("hourglass_of_the_unmade", "hollow"), RX0 + 3, MY0 + 84)
        text(base, RX0 + 22, MY0 + 80, "Hollow Rift: The Devourer", (255, 170, 230))
        text(base, RX0 + 22, MY0 + 90, "Rotates in 3d 4h", ICEL)
        text(base, RX0 + 22, MY0 + 99, "Not cleared this week", GOLD_L)
        header(base, RX0, MY0 + 114, RX1 - RX0, "YOU")
        chips = [(icon("hollow_sigil", "hollow"), "7 Sigils", GOLD_L), (icon("experience_bottle"), "Skills 2", GREEN), (icon("echo_shard"), "Mantle", VIOL)]
        for i, (ic, s, c) in enumerate(chips):
            x = RX0 + i * 60
            panel(base, x, MY0 + 126, x + 57 + (1 if i == 2 else 0), MY0 + 146)
            put(base, ic, x + 2, MY0 + 128); text(base, x + 20, MY0 + 132, s, c)
        header(base, RX0, MY0 + 152, RX1 - RX0, "SERVER")
        button(base, RX0, MY0 + 164, 58, 20, "Rules", ic=icon("writable_book"))
        button(base, RX0 + 62, MY0 + 164, 58, 20, "News", ic=icon("paper"))
        button(base, RX0 + 124, MY0 + 164, RX1 - RX0 - 124, 20, "Jobs", ic=icon("emerald"))
    else:
        header(base, RX0, MY0 + 28, RX1 - RX0 - 50, "SERVER RULES")
        button(base, RX1 - 46, MY0 + 25, 46, 13, "< Today")
        panel(base, RX0, MY0 + 40, RX1, MY0 + 160)
        rules = ["Be kind. Everyone is here", "to have fun.", "No griefing, stealing, or", "killing other players' pets.",
                 "No lag machines. Keep big", "farms chunk-friendly.", "Claim your base with the", "map (M) so it stays safe.",
                 "Ask before building right", "next to someone."]
        n = 0
        for i, r in enumerate(rules):
            if i % 2 == 0: n += 1; text(base, RX0 + 5, MY0 + 45 + i * 11, str(n) + ".", GOLD)
            text(base, RX0 + 17, MY0 + 45 + i * 11, r, ICEL)
        button(base, RX0, MY0 + 164, 58, 20, "Rules", ic=icon("writable_book"), hover=True)
        button(base, RX0 + 62, MY0 + 164, 58, 20, "News", ic=icon("paper"))
        button(base, RX0 + 124, MY0 + 164, RX1 - RX0 - 124, 20, "Jobs", ic=icon("emerald"))
    # footer
    d.line([MX0 + 4, MY1 - 30, MX1 - 4, MY1 - 30], fill=GOLD_D)
    button(base, MX0 + 8, MY1 - 24, 92, 18, "Player Pack", ic=icon("filled_map"))
    button(base, MX0 + 104, MY1 - 24, 70, 18, "Guide", ic=icon("knowledge_book"))
    text(base, MX0 + 184, MY1 - 19, "Press ; to open, Esc to close", DIM)
    button(base, MX1 - 66, MY1 - 24, 58, 18, "Close", kind="red")
    if hover is not None and page == "home":
        name, px, pz, r, *_x, lore = PLACES[hover]
        mx, my = int(cx + px * k), int(cy + pz * k)
        LX0, LX1 = MX0 + 8, MX0 + 208                 # the hovered place shows in a caption strip along the map's foot
        panel(base, LX0 + 1, MY0 + 141, LX1 - 1, MY0 + 163, fill=(10, 16, 36), edge=GOLD_D, alpha=240)
        text(base, LX0 + 5, MY0 + 144, name, GOLD_L); text(base, LX0 + 9 + tw(name), MY0 + 144, "- click to travel", GREEN)
        text(base, LX0 + 5, MY0 + 153, lore, GRAY)
        cursor(top, mx + 2, my + 2)
    elif mouse: cursor(top, *mouse)
    img = finish(base, top)
    if open_k < 1:                                   # opens by unrolling from the centre line, gold edges leading
        o = np.asarray(img).copy(); b = np.asarray(BACK.convert("RGB"))
        cyp = (MY0 + MY1) // 2 * S; h = int((MY1 - MY0) * S * open_k / 2)
        o[:max(0, cyp - h)] = b[:max(0, cyp - h)]; o[cyp + h:] = b[cyp + h:]
        img = Image.fromarray(o); dd = ImageDraw.Draw(img)
        for yy in (cyp - h, cyp + h): dd.rectangle([MX0 * S, yy - 2, MX1 * S, yy + 2], fill=GOLD_L)
    return img


# ---------------- the banks ----------------
def bank(kind="personal"):
    base = Image.new("RGBA", (CW, CH), (0, 0, 0, 0)); top = Image.new("RGBA", (CW, CH), (0, 0, 0, 0))
    X0, Y0, X1, Y1 = 40, 8, 386, 232
    window(base, X0, Y0, X1, Y1, theme="vault")
    d = ImageDraw.Draw(base)
    # vault dial in the corner, then the title
    dx, dy = X0 + 14, Y0 + 13
    d.ellipse([dx - 7, dy - 7, dx + 7, dy + 7], outline=GOLD, fill=COAL3)
    for a in range(0, 360, 45):
        r = math.radians(a + 10); d.line([dx, dy, dx + math.cos(r) * 6, dy + math.sin(r) * 6], fill=GOLD_D)
    d.ellipse([dx - 2, dy - 2, dx + 2, dy + 2], fill=GOLD_L)
    if kind == "personal":
        text(base, X0 + 26, Y0 + 9, "Personal Bank", GOLD_L); text(base, X0 + 26 + tw("Personal Bank") + 6, Y0 + 9, "Player", GRAY)
    else:
        text(base, X0 + 26, Y0 + 9, "Faction Vault", GOLD_L); text(base, X0 + 26 + tw("Faction Vault") + 6, Y0 + 9, "The Void Walkers", (120, 200, 255))
    s = "at the Vault"; text(base, X1 - 8 - tw(s), Y0 + 9, s, DIM)
    d.line([X0 + 4, Y0 + 22, X1 - 4, Y0 + 22], fill=GOLD_D)
    # tabs down the left
    tabs = [("Ores", "diamond", 0), ("Ingots", "gold_ingot", 0), ("Gear", "netherite_ingot", 0), ("Tab 4", None, 12), ("Tab 5", None, 0), ("Tab 6", None, 0)]
    for i, (name, ic, have) in enumerate(tabs):
        ty = Y0 + 28 + i * 22
        sel = i == 1
        if ic:
            button(base, X0 + 6, ty, 70, 20, name, kind="vault", hover=sel, ic=icon(ic))
            if sel: d.rectangle([X0 + 76, ty + 1, X0 + 80, ty + 18], fill=(70, 64, 52))
        else:
            button(base, X0 + 6, ty, 70, 20, "", kind="vault", disabled=True)
            lock = icon("iron_ingot") if False else None
            d.rectangle([X0 + 11, ty + 8, X0 + 19, ty + 15], fill=GOLD_D); d.arc([X0 + 12, ty + 3, X0 + 18, ty + 11], 180, 360, fill=GOLD_D)
            text(base, X0 + 24, ty + 6, name, DIM)
    text(base, X0 + 8, Y0 + 165, "Rename: right-click", DIM)
    # the grid: 9 x 3 slots, as today
    GX, GY = X0 + 86, Y0 + 30
    text(base, GX, GY - 7 + 0, "Ingots  -  tab 2 of 6", GOLD)
    items = [("gold_ingot", 64), ("iron_ingot", 37), ("netherite_ingot", 5), ("emerald", 18), ("diamond", 64), ("amethyst_shard", 40),
             ("blaze_rod", 22), ("lapis_lazuli", 64), ("redstone", 64), ("gold_nugget", 11), None, None, ("copper_ingot", 48)]
    GY += 4
    for r in range(3):
        for c in range(9):
            x, y = GX + c * 18, GY + r * 18
            slot(base, x, y, "vault")
            i = r * 9 + c
            if i < len(items) and items[i]:
                put(base, icon(items[i][0]), x + 1, y + 1); count(base, x + 1, y + 1, items[i][1])
    # the side panel
    PX0, PX1 = GX + 9 * 18 + 6, X1 - 8
    if kind == "personal":
        panel(base, PX0, GY, PX1, GY + 54, fill=COAL2, edge=GOLD_D)
        text(base, PX0 + 4, GY + 4, "Unlock Tab 4", GOLD_L)
        put(base, icon("netherite_ingot"), PX0 + 4, GY + 14)
        text(base, PX0 + 22, GY + 15, "Vib-Allthe-", GRAY); text(base, PX0 + 22, GY + 24, "modium Alloy", GRAY)
        bx0, by0 = PX0 + 4, GY + 36
        d.rectangle([bx0, by0, PX1 - 4, by0 + 6], fill=(10, 10, 12), outline=GOLD_D)
        d.rectangle([bx0 + 1, by0 + 1, bx0 + 1 + int((PX1 - 5 - bx0) * 12 / 32), by0 + 5], fill=GOLD)
        text(base, PX0 + 4, GY + 44, "12 / 32", WHITE)
        button(base, PX0, GY + 60, PX1 - PX0, 18, "Deposit All", kind="vault")
        button(base, PX0, GY + 82, PX1 - PX0, 18, "Sort", kind="vault")
    else:
        panel(base, PX0, GY, PX1, GY + 100, fill=COAL2, edge=GOLD_D)
        text(base, PX0 + 4, GY + 4, "Members 3/5", GOLD_L)
        for i, (n, on) in enumerate([("Player", 1), ("Nyx_", 1), ("Orion", 1), ("Kade", 0)]):
            head(base, PX0 + 4, GY + 15 + i * 10); text(base, PX0 + 15, GY + 15 + i * 10, n, WHITE if on else DIM)
            d.point((PX1 - 6, GY + 18 + i * 10), fill=GREEN if on else (90, 90, 90))
        text(base, PX0 + 4, GY + 60, "Recent", GOLD_L)
        for i, (s, c) in enumerate([("Nyx +64 Diamond", GREEN), ("Orion -5 Netherite", RED), ("You +37 Iron", GREEN)]):
            text(base, PX0 + 4, GY + 70 + i * 9, s, c)
    # inventory
    IY = Y0 + 120
    d.line([X0 + 84, IY - 4, X1 - 4, IY - 4], fill=GOLD_D)
    text(base, GX, IY, "Inventory", GRAY)
    inv = [("diamond", 12), ("emerald", 12), None, None, ("iron_ingot", 30), None, ("paper", 3)]
    for r in range(4):
        for c in range(9):
            x, y = GX + c * 18, IY + 11 + r * 18 + (4 if r == 3 else 0)
            slot(base, x, y, "vault")
            if r == 3 and c < len(inv) and inv[c]:
                put(base, icon(inv[c][0]), x + 1, y + 1); count(base, x + 1, y + 1, inv[c][1])
    if kind == "personal":
        ty = Y0 + 28 + 3 * 22
        tooltip(top, X0 + 84, ty - 2, [("Tab 4 - locked", RED), ("Costs 32 Vibranium-Allthemodium", GRAY), ("Alloy. You have 12.", GOLD_L),
                                        ("Click with them to unlock.", GRAY)], edge=GOLD_D)
        cursor(top, X0 + 50, ty + 10)
    return finish(base, top)


# ---------------- the Esc menu ----------------
LOGO = Image.open(os.path.join(FM, "logo.png")).convert("RGBA")


def pause():
    base = Image.new("RGBA", (CW, CH), (0, 0, 0, 0)); top = Image.new("RGBA", (CW, CH), (0, 0, 0, 0))
    lw = 150; logo = LOGO.resize((lw, int(LOGO.height * lw / LOGO.width)), Image.NEAREST)
    base.alpha_composite(logo, ((CW - lw) // 2, 8))
    bx, by, bw = 64, 76, 170
    button(base, bx, by, bw, 20, "Back to Game")
    button(base, bx, by + 24, bw, 22, "Event Horizon Menu   [ ; ]", kind="gold")
    button(base, bx, by + 50, 83, 20, "Advancements"); button(base, bx + 87, by + 50, 83, 20, "Statistics")
    button(base, bx, by + 74, 83, 20, "Options..."); button(base, bx + 87, by + 74, 83, 20, "Reporting")
    button(base, bx, by + 98, 83, 20, "Player Pack", ic=None); button(base, bx + 87, by + 98, 83, 20, "Guide")
    button(base, bx, by + 126, bw, 20, "Disconnect", kind="red")
    # the live card
    X0, Y0, X1, Y1 = 246, 76, 366, 222
    window(base, X0, Y0, X1, Y1, 1.0)
    text(base, X0 + 7, Y0 + 7, "Right now", ICEL)
    d = ImageDraw.Draw(base); d.line([X0 + 4, Y0 + 18, X1 - 4, Y0 + 18], fill=GOLD_D)
    text(base, X0 + 7, Y0 + 24, "Online 3/20", GOLD)
    for i, n in enumerate(["Player", "Nyx_", "Orion"]):
        head(base, X0 + 7, Y0 + 35 + i * 10); text(base, X0 + 18, Y0 + 35 + i * 10, n, WHITE)
    text(base, X0 + 7, Y0 + 70, "Merchant", VIOL); text(base, X0 + 7, Y0 + 80, "Mushroom Hub", ICEL)
    text(base, X0 + 7, Y0 + 94, "Rift boss", (255, 170, 230)); text(base, X0 + 7, Y0 + 104, "The Devourer", ICEL)
    sigil(base, X0 + 5, Y0 + 118); text(base, X0 + 23, Y0 + 122, "7 Sigils", GOLD_L)
    text(base, 8, CH - 11, "Event Horizon  -  ATM10 8.8  -  pack v2.0", DIM)
    cursor(top, bx + 120, by + 34)
    return finish(base, top)


if __name__ == "__main__":
    dw_menu(1.0).save(os.path.join(OUT, "dw_menu.png"))
    dw_menu(1.0, hover=None, page="rules", mouse=(330, 186)).save(os.path.join(OUT, "dw_menu_rules.png"))
    # the banks are on hold: the user wants the Vault as a separate mod (bank() kept for then)
    pause().save(os.path.join(OUT, "pause.png"))
    frames = []
    for f in range(40):
        t = f * 0.1
        ok = min(1.0, (f + 1) / 8)
        hv = None if f < 14 else (0 if f < 22 else (1 if f < 30 else 2))
        frames.append(dw_menu(t, hover=hv, open_k=ok, mouse=(150, 200) if hv is None and f >= 8 else None).resize((CW * 2, CH * 2), Image.LANCZOS))
    frames[0].save(os.path.join(OUT, "dw_menu_open.gif"), save_all=True, append_images=frames[1:], duration=90, loop=0)
    print("ok")
