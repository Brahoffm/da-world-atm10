"""Design mock for the Vault's bankers as custom GeckoLib entities (same conventions as merchant_mod_mock.py).

  Nyx, the Personal Banker  - a sleek void astronaut: glass helmet full of stars, gold halo, coat tails, a giant key
  Orion, the Faction Banker - a heavy deep-space suit: a bigger globe helmet, a planet's ring, a vault door on his back

Usage: python banker_mod_mock.py nyx|orion sheet|spin    (writes to ../../previews/bankers/)
"""
import math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import numpy as np
from PIL import Image, ImageDraw
import merchant_mod_mock as MM
from merchant_mod_mock import Bone

OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..", "previews", "bankers")
os.makedirs(OUT, exist_ok=True)
VOID = (6, 4, 14); WHITE = (235, 245, 255)
N_SUIT, N_SUIT2, N_DARK = (38, 48, 104), (58, 74, 146), (20, 24, 56)
GOLD, GOLDD, CYAN, CYANL = (232, 190, 80), (160, 120, 44), (70, 210, 255), (190, 245, 255)
O_SUIT, O_SUIT2, O_DARK = (78, 76, 96), (108, 104, 126), (38, 36, 50)
COPPER, COPPERD, AMBER, AMBERL = (226, 138, 72), (146, 84, 44), (255, 150, 44), (255, 222, 150)


def ring(b, r, n, size, col, glow=False, plane="xy", tex="metal"):
    """a ring of little cubes around the bone's pivot"""
    for i in range(n):
        a = i / n * 2 * math.pi
        u, v = math.cos(a) * r, math.sin(a) * r
        c = np.array([u, v, 0] if plane == "xy" else [u, 0, v]); s = np.array([size] * 3) / 2
        b.box(tuple(c - s), tuple(c + s), col, glow=glow, tex=tex)


def flame(parent, name, x, y, z, w, core, plume):
    f = Bone(name, (x, y, z), parent)
    f.box((-w, -3, -w), (w, 0, w), core, glow=True, tex="flat")
    f.box((-w * .65, -5.5, -w * .65), (w * .65, -3, w * .65), plume, glow=True, tex="flat", alpha=0.75)
    f.box((-w * .35, -7.5, -w * .35), (w * .35, -5.5, w * .35), plume, glow=True, tex="flat", alpha=0.45)


def build_nyx():
    root = Bone("root", (0, 0, 0)); body = Bone("body", (0, 5, 0), root)
    for side, s in (("l", -1), ("r", 1)):
        lg = Bone("leg_" + side, (s * 2, 12, 0), body, rest=(8 if s < 0 else 18, 0, 0))
        lg.box((-1.9, -8, -1.9), (1.9, 0, 1.9), N_SUIT)
        lg.box((-2.2, -6.4, -2.4), (2.2, -4.2, 2.2), GOLD, tex="metal")                   # knee guard
        lg.box((-2.3, -12, -2.6), (2.3, -7.6, 2.3), N_DARK)                               # boot
        lg.box((-2.4, -8.4, -2.7), (2.4, -7.6, 2.4), GOLD, tex="metal")
        lg.box((-1.6, -12.5, -1.8), (1.6, -12, 1.6), CYAN, glow=True, tex="flat")
    body.box((-4, 12, -2.2), (4, 24, 2.2), N_SUIT)
    body.box((-4.4, 17, -2.9), (4.4, 23.6, -2.1), N_SUIT2)                                # breastplate
    for x in (-4.6, 4.0): body.box((x, 16.6, -3.05), (x + 0.6, 24, -2.0), GOLD, tex="metal")
    body.box((-4.3, 12, -2.5), (4.3, 13.5, 2.5), GOLD, tex="metal")                       # belt
    body.box((-1.1, 11.8, -3.1), (1.1, 13.8, -2.4), CYAN, glow=True, tex="flat")
    heart = Bone("heart", (0, 20.3, -3.1), body)                                          # a small star turns in her chest
    ring(heart, 1.7, 10, 0.55, GOLD); heart.box((-0.7, -0.7, -0.4), (0.7, 0.7, 0.2), CYANL, glow=True, tex="flat")
    for i, (x, z, ry) in enumerate([(-3.6, -1.6, 0), (3.6, -1.6, 0), (-3, 2.4, 0), (0, 2.7, 0), (3, 2.4, 0)]):
        t = Bone("tail%d" % i, (x, 12.4, z), body)                                        # split coat tails, a night sky inside
        ln = 8.5 + (i % 2) * 1.5
        t.box((-1.6, -ln, -0.35), (1.6, 0, 0.35), N_SUIT2 if i % 2 else N_SUIT, tex="stars")
        t.box((-1.7, -ln - 0.6, -0.45), (1.7, -ln, 0.45), GOLD, tex="metal")
    col = Bone("collar", (0, 24, 0), body)
    col.box((-3.8, -0.6, -3.4), (3.8, 1, 3.4), GOLD, tex="metal"); col.box((-6.4, -2, -2.6), (6.4, -0.2, 2.6), N_SUIT2)
    col.box((-6.8, -2.6, -2.9), (-4.6, 0, 2.9), GOLDD, tex="metal"); col.box((4.6, -2.6, -2.9), (6.8, 0, 2.9), GOLDD, tex="metal")
    h = Bone("head", (0, 25, 0), body)                                                    # the glass helmet: a globe of night sky
    h.box((-4, 0.3, -4), (4, 8.3, 4), VOID, tex="stars"); h.box((-3.2, 8.3, -3.2), (3.2, 9.2, 3.2), VOID, tex="stars")
    h.box((-4.9, 1.2, -3.2), (4.9, 7.4, 3.2), VOID, tex="stars"); h.box((-3.2, 1.2, -4.9), (3.2, 7.4, 4.0), VOID, tex="stars")
    h.box((-4.3, -0.2, -4.3), (4.3, 0.7, 4.3), GOLD, tex="metal")
    h.box((-5.4, 2.6, -1.4), (-4.7, 6, 1.4), GOLD, tex="metal"); h.box((4.7, 2.6, -1.4), (5.4, 6, 1.4), GOLD, tex="metal")
    h.box((-5.7, 3.6, -0.5), (-5.3, 5, 0.5), CYAN, glow=True, tex="flat"); h.box((5.3, 3.6, -0.5), (5.7, 5, 0.5), CYAN, glow=True, tex="flat")
    h.box((-0.5, 9, -3.6), (0.5, 9.8, 3.4), GOLD, tex="metal")
    e = Bone("eyes", (0, 4.2, -5), h)
    for x in (-2.3, 1.1): e.box((x, -0.8, -0.15), (x + 1.2, 1.0, 0.1), CYANL, glow=True, tex="flat")
    halo = Bone("halo", (0, 5, 5.6), h); ring(halo, 7.6, 28, 0.8, GOLD)
    for i in range(6):
        a = i / 6 * 2 * math.pi; x, y = math.cos(a) * 7.6, math.sin(a) * 7.6                # six lights: one for each bank tab
        halo.box((x - .8, y - .8, -.7), (x + .8, y + .8, .7), CYAN, glow=True, tex="flat")
    pk = Bone("pack", (0, 19, 2.4), body)
    pk.box((-3.2, -5, 0), (3.2, 4.4, 2.6), N_DARK); pk.box((-0.6, -4, 2.5), (0.6, 3.6, 3), CYAN, glow=True, tex="flat")
    for s in (-1, 1):
        w = Bone("wing%d" % (s > 0), (s * 3, 2, 1.6), pk, rest=(0, s * 18, s * -28))       # folding solar wings
        for k in range(3):
            w.box((min(0, s * (7.5 - k * 1.8)), -k * 2.4 - 1.8, -.25), (max(0, s * (7.5 - k * 1.8)), -k * 2.4, .25), N_SUIT2, tex="solar")
        w.box((min(0, s * 8), 0, -.4), (max(0, s * 8), .7, .4), GOLD, tex="metal")
        pk.box((s * 2.6 - 1, -7, .4), (s * 2.6 + 1, -4.4, 2.4), GOLDD, tex="metal")
        flame(pk, "jet%d" % (s > 0), s * 2.6, -7, 1.4, 0.8, CYANL, CYAN)
    for side, s in (("l", -1), ("r", 1)):
        a = Bone("arm_" + side, (s * 5.6, 22.5, 0), body, rest=(38 if s > 0 else 20, 0, s * (24 if s > 0 else 12)))
        a.box((-1.8, -9, -1.8), (1.8, 1.4, 1.8), N_SUIT); a.box((-2, -3.4, -2), (2, -2.6, 2), CYAN, glow=True, tex="flat")
        a.box((-2.1, -9.2, -2.1), (2.1, -7.4, 2.1), GOLD, tex="metal"); a.box((-1.7, -11.6, -1.7), (1.7, -9.2, 1.7), N_DARK)
        if s > 0:                                                                        # the void key, as tall as she is
            k = Bone("key", (0, -10.6, 0), a, rest=(-38, 0, -20))
            k.box((-.6, -14, -.6), (.6, 4, .6), GOLD, tex="metal")
            for y0, y1 in ((-14, -12.6), (-11.4, -10)): k.box((.4, y0, -.6), (4, y1, .6), GOLD, tex="metal")
            k.box((-1, 3, -1), (1, 4.2, 1), GOLDD, tex="metal")
            kr = Bone("key_ring", (0, 7.6, 0), k); ring(kr, 3.5, 16, 1.1, GOLD)
            kr.box((-1.3, -1.3, -.5), (1.3, 1.3, .5), CYANL, glow=True, tex="flat")
    for i in range(3):
        c = Bone("orb%d" % i, (0, 18, 0), root)                                          # small keys circle her
        c.box((-.35, -2, -.3), (.35, 1, .3), GOLD, tex="metal"); c.box((-1, .8, -.3), (1, 2.6, .3), CYAN, glow=True, tex="flat")
        c.box((.3, -2, -.3), (1.2, -1.4, .3), GOLD, tex="metal")
    return root


def build_orion():
    """a heavy deep-space suit: globe helmet with his own constellation, a planet's ring, a vault door on his back"""
    root = Bone("root", (0, 0, 0)); body = Bone("body", (0, 5, 0), root)
    for side, s in (("l", -1), ("r", 1)):
        lg = Bone("leg_" + side, (s * 2.7, 12, 0), body, rest=(6 if s < 0 else 16, 0, s * 4))
        for k in range(3): lg.box((-2.5 - .25 * (k % 2), -2.4 * (k + 1), -2.5 - .25 * (k % 2)), (2.5 + .25 * (k % 2), -2.4 * k, 2.5 + .25 * (k % 2)), O_SUIT2 if k % 2 else O_SUIT)   # padded folds
        lg.box((-2.9, -12, -3.4), (2.9, -7.2, 2.9), O_DARK); lg.box((-3, -8, -3.5), (3, -7.2, 3), COPPER, tex="metal")
        lg.box((-2.2, -12.6, -2.4), (2.2, -12, 2.2), AMBER, glow=True, tex="flat")
    body.box((-5, 12, -3.2), (5, 24.6, 3.2), O_SUIT); body.box((-5.3, 15, -3.5), (5.3, 16, 3.5), O_SUIT2); body.box((-5.4, 12, -3.6), (5.4, 13.8, 3.6), O_DARK)
    body.box((-1.5, 11.7, -4.1), (1.5, 14, -3.4), COPPER, tex="metal"); body.box((-.8, 12.3, -4.4), (.8, 13.4, -4), AMBER, glow=True, tex="flat")
    body.box((-3.8, 17, -4.9), (3.8, 22.6, -3), O_DARK, tex="metal"); body.box((-4.1, 22.2, -5.1), (4.1, 23, -3), COPPER, tex="metal")     # life-support unit
    body.box((-3, 19.6, -5.2), (.6, 21.6, -4.8), AMBERL, glow=True, tex="flat")                                       # its screen
    for i, c in enumerate((AMBER, AMBERL, AMBER)): body.box((1.6, 20.9 - i * 1.3, -5.2), (2.8, 21.7 - i * 1.3, -4.8), c, glow=True, tex="flat")
    for s in (-1, 1):                                                                 # air hoses from the unit round to the pack
        for k in range(5):
            q = k / 4 * math.pi / 2; x, z = s * (3.8 + 2.4 * math.sin(q)), -4.2 + 3.6 * (1 - math.cos(q)); body.box((x - .55, 17.6 - k * .35, z - .55), (x + .55, 18.7 - k * .35, z + .55), COPPERD if k % 2 else COPPER, tex="metal")
    col = Bone("collar", (0, 24.4, 0), body)
    col.box((-5, -.6, -4.4), (5, 1.2, 4.4), COPPER, tex="metal"); col.box((-6.8, -2.4, -3.2), (6.8, -.2, 3.2), O_SUIT2)
    h = Bone("head", (0, 25.6, 0), body)                                              # a larger globe than Nyx's, with a thick rim
    h.box((-4.6, .3, -4.6), (4.6, 9.3, 4.6), VOID, tex="stars"); h.box((-3.6, 9.3, -3.6), (3.6, 10.4, 3.6), O_SUIT2)
    h.box((-5.5, 1.4, -3.6), (5.5, 8.2, 3.6), VOID, tex="stars"); h.box((-3.6, 1.4, -5.5), (3.6, 8.2, 4.8), VOID, tex="stars")
    h.box((-4.9, .4, .6), (4.9, 9.6, 5), O_SUIT); h.box((-5.8, 1.2, .4), (5.8, 8.4, 4), O_SUIT); h.box((-3.8, 1.2, 4.6), (3.8, 8.4, 5.8), O_SUIT2)
    h.box((-4.8, 9, -4.8), (4.8, 9.8, 1), COPPER, tex="metal"); h.box((-4.8, -.2, -4.8), (4.8, .8, 4.8), COPPER, tex="metal")
    for s in (-1, 1):
        h.box((min(s * 5.3, s * 6.4), 3, -.6), (max(s * 5.3, s * 6.4), 6.6, 2.8), COPPER, tex="metal"); h.box((min(s * 6.3, s * 6.8), 4, .3), (max(s * 6.3, s * 6.8), 5.6, 1.9), AMBER, glow=True, tex="flat")
    h.box((5, 6.4, 1), (5.5, 12.4, 1.5), COPPERD, tex="metal"); h.box((4.7, 12.2, .7), (5.8, 13.3, 1.8), AMBERL, glow=True, tex="flat")      # antenna
    e = Bone("eyes", (0, 4.6, -5.6), h)
    for x in (-2.6, 1.0): e.box((x, -.8, -.15), (x + 1.6, .8, .1), AMBERL, glow=True, tex="flat")
    for x, y in ((-1.1, 2.1), (0, 2.5), (1.1, 2.9), (-2.8, 3), (2.8, -2.2), (-2.4, -2.4)): e.box((x - .22, y - .22, -.1), (x + .22, y + .22, .1), WHITE, glow=True, tex="flat")   # Orion's belt and stars
    tilt = Bone("tilt", (0, 19, 0), body, rest=(14, 0, 16)); rg = Bone("halo", (0, 0, 0), tilt)      # a planet's ring around him: six lights for six tabs
    ring(rg, 13.2, 44, .85, COPPER, plane="xz"); ring(rg, 14.6, 48, .5, COPPERD, plane="xz")
    for i in range(6):
        a = i / 6 * 2 * math.pi; x, z = math.cos(a) * 13.2, math.sin(a) * 13.2; rg.box((x - .9, -.9, z - .9), (x + .9, .9, z + .9), AMBER, glow=True, tex="flat")
    pk = Bone("pack", (0, 19.5, 3.4), body)
    pk.box((-4.6, -6, 0), (4.6, 5.6, 2.6), O_DARK, tex="metal")
    v = Bone("door", (0, 0, 3.2), pk)                                                 # the faction's vault door, carried on his back
    for i, (hw, hh) in enumerate(((5.6, 2.4), (4.8, 3.8), (3.8, 4.8), (2.4, 5.6))): v.box((-hw, -hh, -.7 - i * .05), (hw, hh, .5 + i * .05), O_SUIT2, tex="metal")
    ring(v, 5.4, 18, 1.3, COPPER); wh = Bone("wheel", (0, 0, 1.2), v); ring(wh, 2.9, 14, .7, COPPER)
    wh.box((-2.9, -.3, -.3), (2.9, .3, .3), COPPER, tex="metal"); wh.box((-.3, -2.9, -.3), (.3, 2.9, .3), COPPER, tex="metal"); wh.box((-1, -1, -.3), (1, 1, .7), AMBERL, glow=True, tex="flat")
    for s in (-1, 1):                                                                 # thruster pods on short booms
        pk.box((min(s * 4.4, s * 7), 1.4, .6), (max(s * 4.4, s * 7), 2.8, 2), COPPERD, tex="metal")
        pd = Bone("pod%d" % (s > 0), (s * 8, 0, 1.4), pk); pd.box((-1.7, -4.6, -1.7), (1.7, 4.4, 1.7), O_SUIT, tex="metal"); pd.box((-1.2, 4.4, -1.2), (1.2, 5.4, 1.2), AMBER, glow=True, tex="flat")
        pd.box((-1.9, 2.2, -1.9), (1.9, 3.2, 1.9), COPPER, tex="metal"); pd.box((-2, -6, -2), (2, -4.4, 2), COPPERD, tex="metal"); flame(pd, "jet%d" % (s > 0), 0, -6, 0, 1.2, AMBERL, AMBER)
    for side, s in (("l", -1), ("r", 1)):
        a = Bone("arm_" + side, (s * 7.2, 22.4, 0), body, rest=(58 if s < 0 else 14, 0, s * (6 if s < 0 else 14)))
        for k in range(4): a.box((-2.5 - .3 * (k % 2), 1.6 - 2.5 * (k + 1), -2.5 - .3 * (k % 2)), (2.5 + .3 * (k % 2), 1.6 - 2.5 * k, 2.5 + .3 * (k % 2)), O_SUIT2 if k % 2 else O_SUIT)
        a.box((-2.9, -4, -2.9), (2.9, -3.2, 2.9), AMBER, glow=True, tex="flat"); a.box((-2.7, -9.6, -2.7), (2.7, -8.4, 2.7), COPPER, tex="metal"); a.box((-2.3, -12, -2.3), (2.3, -9.6, 2.3), O_DARK)
        if s < 0:                                                                     # a little ringed world floats over his palm: the faction
            w = Bone("world", (0, -15.6, -1.4), a, rest=(-58, 0, 0)); w.box((-1.9, -1.9, -1.9), (1.9, 1.9, 1.9), AMBER, glow=True, tex="sigil"); w.box((-1.3, -2.4, -1.3), (1.3, 2.4, 1.3), COPPERD); w.box((-2.4, -1.3, -1.3), (2.4, 1.3, 1.3), COPPERD); w.box((-1.3, -1.3, -2.4), (1.3, 1.3, 2.4), COPPERD)
            wr = Bone("world_ring", (0, 0, 0), w, rest=(20, 0, 18)); ring(wr, 3.9, 22, .55, AMBERL, glow=True, plane="xz", tex="flat")
    for i in range(3):
        c = Bone("orb%d" % i, (0, 25, 0), root)                                      # small satellites patrol round him
        c.box((-.7, -.7, -.7), (.7, .7, .7), COPPER, tex="metal"); c.box((-.35, .7, -.35), (.35, 1.4, .35), AMBERL, glow=True, tex="flat")
        for s in (-1, 1): c.box((min(s * .7, s * 2.9), -.5, -.12), (max(s * .7, s * 2.9), .5, .12), (52, 74, 140), tex="solar")
    return root


def anim(name, t, _):
    w = 2 * math.pi * t; Z = (0, 0, 0); s = math.sin
    n = int(name[-1]) if name[-1].isdigit() else 0
    if name == "body": return (2 * s(w), 0, 0), (0, 1.4 * s(w), 0)
    if name.startswith("leg_"): return ((5 if name[-1] == "l" else -5) * s(w + .5), 0, 0), Z
    if name.startswith("tail"): return ((-1 if n > 1 else 1) * (14 + 9 * s(w * 2 + n)), 0, 5 * s(w + n * 2)), Z
    if name == "head": return (3 * s(w), 12 * s(w + .6), 2 * s(w * 2)), Z
    if name == "halo" and "tilt" in KIND: return (0, 360 * t, 0), Z
    if name == "world": return (0, 360 * t, 0), (0, .5 * s(w * 2), 0)
    if name == "world_ring": return (0, -360 * t, 0), Z
    if name in ("halo", "heart", "key_ring"): return (0, 0, 360 * t * (1 if name == "halo" else -1)), Z
    if name == "wheel": return (0, 0, 90 * MM_ease((t * 2) % 1) + (90 if t >= .5 else 0)), Z
    if name.startswith("wing"): return (0, (1 if n else -1) * 9 * s(w), (1 if n else -1) * -6 * s(w)), Z
    if name.startswith("jet"): return Z, (0, .5 * s(w * 6 + n * 2), 0)
    if name == "arm_l": return (4 * s(w + 1), 0, 2 * s(w)), Z
    if name == "arm_r": return (4 * s(w), 0, 0), Z
    if name.startswith("orb"):
        a = w + n * 2 * math.pi / 3; return (0, 90 - math.degrees(a), 0), (math.cos(a) * (17 if KIND else 15), 3 * s(2 * a), math.sin(a) * (17 if KIND else 15))
    return Z, Z


def MM_ease(k): return k * k * (3 - 2 * k)


# extra surfaces for the renderer: drawn as plain colours there, so map them onto what it knows
_render = MM.render
KIND = ""
def use(who):
    global KIND; KIND = "tilt" if who == "orion" else ""
    MM.ROOT = build_nyx() if who == "nyx" else build_orion()
    MM.anim = anim
    def walk(b):
        b.boxes = [(f, t, c, g, {"stars": "void" if sum(c) < 60 else "cloth", "solar": "wood"}.get(x, x), al) for f, t, c, g, x, al in b.boxes]
        for k in b.kids: walk(k)
    walk(MM.ROOT)


def shot(t, yaw, pitch, scale, size, centre=(0, 20, 0), frame=0, bgcol=None, ground=True):
    return _render(t % 1, yaw, pitch, scale, size, centre, particles=False, ground=ground, frame=frame, bgcol=bgcol)


if __name__ == "__main__":
    who, what = sys.argv[1], sys.argv[2]
    use(who); lbl = {"nyx": ("Nyx - Personal Banker", CYANL), "orion": ("Orion - Faction Banker", AMBERL)}[who]
    if what == "sheet":
        sh = Image.new("RGB", (1260, 500), (12, 10, 16)); d = ImageDraw.Draw(sh)
        for i, (yaw, l) in enumerate([(22, "front"), (100, "side"), (200, "back")]):
            sh.paste(shot(.15, yaw, 8, 8.4, (420, 470), frame=3), (i * 420, 30)); d.text((i * 420 + 14, 10), (lbl[0] + " - " if i == 0 else "") + l, fill=lbl[1])
        sh.save(os.path.join(OUT, who + "_sheet.png"))
    else:
        fr = [shot(f / 36, 25 + 10 * f, 10, 7, (380, 420), frame=f) for f in range(36)]
        fr[0].save(os.path.join(OUT, who + "_spin.gif"), save_all=True, append_images=fr[1:], duration=90, loop=0)
    print("ok", who, what)
