"""Design mocks for the Devourer (void wyrm) and the Echo (reaper-knight duelist), in the Hollow arena.

Outputs to previews/bosses/:
  devourer_coil.gif    it circles the arena in the void, rising over the rim and sinking under it
  devourer_breach.gif  a rift line glows across the arena; it bursts out of the void and arcs over along it
  devourer_maw.gif     it lands its head on the rim and inhales: players are dragged toward the black-hole maw
  devourer_head.gif    the head close up
  echo_reap.gif        the spiral Reap: it spins and a ring of void slashes tears outward
  echo_step.gif        Rift Step: it blinks through you, its afterimages left hanging in the air
  echo_mirrors.gif     phase 2: the arena goes dark, mirror clones replay its moves around you
  echo_closeup.gif     the knight close up
  devourer_echo_sheet.png  one still of each
"""
import math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import merchant_mod_mock as mm
import unmade_mock as um
import round_parts as rp
from merchant_mod_mock import Bone, np
from unmade_mock import arena, player, ease, R_ARENA, OBS, OBS2, GLOW, WHITE, CORE, TOOTH, IRIS, SCLERA, BG
from PIL import Image, ImageDraw

OUT = um.OUT
PLATE = (34, 28, 48); PLATE2 = (50, 40, 70); SEAM = (170, 100, 255); BELLY = (20, 12, 30)
SILVER = (156, 150, 182); SILVER_D = (96, 90, 120); CLOTH = (38, 28, 56); CLOTH2 = (24, 16, 36); HAFT = (34, 26, 30)
SCENE = {"name": ""}


# =============================== the Devourer ===============================
NSEG = 20
SEG_LEN = 15
HEAD_GAP = 26                 # texels from the head's pivot to the first segment's front
SEG_STEP = SEG_LEN + 1
SLEEK = False                 # the eel redesign


def use_sleek(on=True):
    global SLEEK, NSEG, SEG_LEN, HEAD_GAP, SEG_STEP
    SLEEK = on
    NSEG, SEG_LEN, HEAD_GAP, SEG_STEP = (30, 10, 12, 9.5) if on else (20, 15, 26, 16)


EYE = (230, 120, 255)


def devourer_sleek(root):
    """the eel: a long, low skull, swept horns, and a slim body of overlapping scales tapering to a ribbon tail"""
    head = um.SB("d_head", (0, 0, 0), root)
    rp.zblob(head, (0, 3, -2), 11, 8, 13, PLATE, slices=7, alt=PLATE2, tex="metal")                 # cranium
    rp.taper(head, (0, 2.5, -9), 9, 4.2, -24, PLATE, steps=5, axis="z", ry=0.62, tex="metal")      # long snout
    rp.taper(head, (0, 6.5, -6), 6.5, 2.5, -24, PLATE2, steps=4, axis="z", ry=0.35, tex="metal")   # the ridge down its nose
    for sx in (-1, 1):
        rp.taper(head, (sx * 7.5, 8, -16), 1.6, 1.2, 14, SILVER_D, steps=2, axis="z", tex="metal")    # brow blades...
        rp.taper(head, (sx * 7.8, 8.6, -2), 1.3, 0.2, 34, SILVER_D, steps=5, axis="z", ry=1.2, tex="metal")  # ...sweeping back into horns
        rp.taper(head, (sx * 9.5, 1, 2), 1.0, 0.15, 20, SILVER_D, steps=4, axis="z", tex="metal")       # a lower pair
        head.box((sx * 9.6 - 0.5, 4.2, -16), (sx * 9.6 + 0.5, 6, -9), EYE, glow=True)                   # long eye slits
        head.box((sx * 9.7 - 0.5, 4.6, -15), (sx * 9.7 + 0.5, 5.6, -13), WHITE, glow=True)
        head.box((sx * 10.2 - 0.5, 3, -7), (sx * 10.2 + 0.5, 4, -4), EYE, glow=True)                    # and a smaller eye behind
        for g in range(3):                                                                             # gill slits
            head.box((sx * 10.6 - 0.4, -2 + g * 0.2, 3 + g * 2.4), (sx * 10.6 + 0.4, 5 - g * 0.6, 3.8 + g * 2.4), GLOW, glow=True)
        for k in range(7):                                                                             # fangs down the upper jaw
            z = -31 + k * 3.2; x = sx * (4 + k * 0.7)
            rp.taper(head, (x, -0.5, z), 0.6, 0.12, -3.2 - (1.5 if k in (0, 3) else 0), TOOTH, steps=2, tex="metal")
    for k in range(6):                                                                                 # a low crest down its skull
        rp.taper(head, (0, 10 - k * 0.2, -10 + k * 3.6), 0.8, 0.15, 2.5 + k * 0.6, OBS2, steps=3, ry=2.0, tex="metal")
    maw = um.SB("d_maw", (0, -1, -12), head)                                                         # the black hole in its throat
    maw.box((-6, -5, -1.5), (6, 3, 1.5), CORE, tex="core")
    for k in range(16):
        a = k / 16 * 2 * math.pi
        maw.box((math.cos(a) * 6.8 - 0.7, -1 + math.sin(a) * 4.8 - 0.7, -2), (math.cos(a) * 6.8 + 0.7, -1 + math.sin(a) * 4.8 + 0.7, -1.4),
                WHITE if k % 4 == 0 else GLOW, glow=True)
    jaw = um.SB("d_jaw", (0, -2, 6), head)                                                           # the lower jaw, hinged far back
    rp.taper(jaw, (0, -2.5, 0), 8.5, 3.6, -38, PLATE2, steps=6, axis="z", ry=0.32, tex="metal")
    jaw.box((-6, -0.6, -34), (6, 0.2, -6), BELLY)
    for sx in (-1, 1):
        for k in range(7):
            z = -35 + k * 3.4; x = sx * (3.4 + k * 0.7)
            rp.taper(jaw, (x, -0.2, z), 0.55, 0.12, 2.8 + (1.4 if k in (0, 3) else 0), TOOTH, steps=2, tex="metal")
        rp.taper(jaw, (sx * 3.2, -2.5, -36), 0.9, 0.2, -5, SILVER_D, steps=2, axis="z", tex="metal")  # chin barbs
    sleek_body(root)


def sleek_body(root):
    for i in range(1, NSEG):
        seg = um.SB(f"d_seg{i}", (0, 0, 0), root)
        f = i / NSEG
        r = 1.3 + 8.6 * (1 - f ** 1.7)                                     # slim, holding its girth, then running to a whip
        L = SEG_LEN
        col = PLATE if i % 2 else PLATE2
        rp.taper(seg, (0, 0, -L / 2 - 0.8), r, r * 0.92, L + 0.8, col, steps=2, axis="z", ry=0.88, tex="metal")
        rp.octo(seg, (-r - 0.35, -r * 0.88 - 0.35, -L / 2 - 0.8), (r + 0.35, r * 0.88 + 0.35, -L / 2 + 1.6), PLATE2, axis="z", tex="metal")  # the scale's lip
        seg.box((-r * 0.42, -r * 0.88 - 0.45, -L / 2), (r * 0.42, -r * 0.88 + 0.2, L / 2), GLOW, glow=True)   # a glowing belly line
        if r > 2.2:                                                         # a small spine down the back of every scale
            rp.taper(seg, (0, r * 0.82, -L / 4), 0.7 * r / 8 + 0.35, 0.12, 1.5 + r * 0.42, OBS2, steps=3, ry=2.2, tex="metal")
        if i % 2 == 0 and r > 3:                                            # glowing photophores along the flanks
            for sx in (-1, 1): seg.box((sx * r * 0.97 - 0.4, -r * 0.2, -0.6), (sx * r * 0.97 + 0.4, r * 0.2 - 0.2, 0.6), EYE, glow=True)
        if i in (2, 5):                                                     # two pairs of swept, sea-dragon fins
            big = 1.0 if i == 2 else 0.7
            for sx in (-1, 1):
                for k in range(7):
                    x0 = sx * (r - 1 + k * 2.2 * big); z0 = -2 + k * 2.6 * big
                    w = (7 - k) * 0.9 * big + 1.5
                    a, b = sorted((x0, x0 + sx * 2.4 * big))
                    seg.box((a, -1.6 - k * 0.25, z0), (b, -0.9 - k * 0.25, z0 + w), OBS2, tex="metal")
                    seg.box((a, -1.7 - k * 0.25, z0 + w - 0.6), (b, -0.8 - k * 0.25, z0 + w), GLOW, glow=True)   # glowing trailing edge
        if i >= NSEG - 6:                                                   # a ribbon fin growing along the tail
            k = i - (NSEG - 6)
            h = 2 + k * 1.3
            seg.box((-0.3, r * 0.7, -L / 2), (0.3, r * 0.7 + h, L / 2 + 0.3), OBS2, tex="metal")
            seg.box((-0.3, -r * 0.7 - h * 0.7, -L / 2), (0.3, -r * 0.7, L / 2 + 0.3), OBS2, tex="metal")
            seg.box((-0.35, r * 0.7 + h - 0.5, -L / 2), (0.35, r * 0.7 + h, L / 2 + 0.3), GLOW, glow=True)
        if i == NSEG - 1:                                                   # the tail: a forked, glowing blade
            rp.taper(seg, (0, 0, L / 2), 1.2, 0.2, 9, SILVER_D, steps=3, axis="z", tex="metal")
            for sy in (-1, 1):
                for k in range(5):
                    seg.box((-0.3, sy * (2 + k * 1.6) - 0.6, L / 2 + 3 + k * 2.2), (0.3, sy * (2 + k * 1.6) + 0.6, L / 2 + 6 + k * 2.2), GLOW if k > 2 else OBS2, glow=k > 2, tex="metal")


GUM = (110, 34, 84); TONGUE = (140, 52, 104); FLESH = (58, 40, 70); FLESH2 = (44, 30, 56); WART = (74, 54, 88)


def devourer_worm(root):
    """the void worm: a lumpy, fleshy hulk whose whole front is a round mouth of needle teeth, the black hole in its throat"""
    import random
    rnd = random.Random(7)
    head = um.SB("d_head", (0, 0, 0), root)
    # the head: a great domed hood over the upper jaw, swelling back into the neck
    rp.zblob(head, (0, 4, -6), 15, 12, 20, FLESH, slices=8, alt=FLESH2, tex="cloth")
    rp.zblob(head, (0, 9, -4), 12, 6, 16, FLESH2, slices=5, tex="cloth")
    for k in range(4):                                                                 # wrinkle folds round the hood
        z = -18 + k * 7
        rp.octo(head, (-14.5 + k * 0.3, -1, z), (14.5 - k * 0.3, 15.5 - k * 0.3, z + 1.4), WART, tex="cloth")
    for _ in range(22):                                                                # warts and lumps
        a = rnd.uniform(-2.6, 2.6); z = rnd.uniform(-22, 12); rr = rnd.uniform(1.2, 2.8)
        rp.blob(head, (math.sin(a) * 14, 4 + math.cos(a) * 11, z), rr, rr, rr, WART, slices=3, tex="cloth")
    # the upper lip: a wide arch of gum, hung with long needle teeth in two rows
    rp.taper(head, (0, -1, -26), 13, 12, 6, GUM, steps=1, axis="z", ry=0.35, tex="cloth")
    for row, (rad, ln, z) in enumerate(((11.5, 7.5, -25), (8.5, 5, -21))):
        n = 13 if row == 0 else 10
        for k in range(n):
            a = math.pi * (0.08 + 0.84 * k / (n - 1))                                 # round the arch
            x = math.cos(a) * rad; y = -1 - math.sin(a) * 2.5
            L = ln * (0.75 + 0.5 * math.sin(a))
            rp.taper(head, (x, y, z), 0.75, 0.12, -L, TOOTH, steps=3, tex="metal")
    for sx in (-1, 1):                                                                 # small glowing eyes, set in lumps on its flanks
        for (y, z, r) in ((7, -14, 2.4), (10.5, -7, 1.6)):
            rp.blob(head, (sx * 13.5, y, z), r + 0.8, r + 0.8, r + 0.8, WART, slices=3, tex="cloth")
            head.box((sx * (14.6 + r * 0.4) - 0.6, y - r * 0.5, z - r * 0.5), (sx * (14.6 + r * 0.4) + 0.6, y + r * 0.5, z + r * 0.5), EYE, glow=True)
            head.box((sx * (14.8 + r * 0.4) - 0.6, y - 0.3, z - 0.3), (sx * (14.8 + r * 0.4) + 0.6, y + 0.3, z + 0.3), WHITE, glow=True)
    # the throat: a black hole with a ring of light, far back in the mouth
    maw = um.SB("d_maw", (0, -3, -12), head)
    maw.box((-8, -6, -1.5), (8, 5, 1.5), CORE, tex="core")
    for k in range(18):
        a = k / 18 * 2 * math.pi
        maw.box((math.cos(a) * 8.8 - 0.8, -0.5 + math.sin(a) * 6.5 - 0.8, -2), (math.cos(a) * 8.8 + 0.8, -0.5 + math.sin(a) * 6.5 + 0.8, -1.4),
                WHITE if k % 3 == 0 else GLOW, glow=True)
    head.box((-11, -11, -16), (11, 9, -10), GUM, tex="cloth")                          # the gullet round it
    # the lower jaw: a heavy, rounded scoop that drops open, with its own rows of teeth and a fat tongue
    jaw = um.SB("d_jaw", (0, -4, 4), head)
    rp.zblob(jaw, (0, -5, -15), 13.5, 6, 17, FLESH2, slices=6, alt=FLESH, tex="cloth")
    rp.taper(jaw, (0, -2.2, -30), 12, 11, 5, GUM, steps=1, axis="z", ry=0.3, tex="cloth")
    for row, (rad, ln, z) in enumerate(((10.5, 6.5, -29), (7.5, 4.5, -25))):
        n = 12 if row == 0 else 9
        for k in range(n):
            a = math.pi * (0.08 + 0.84 * k / (n - 1))
            x = math.cos(a) * rad; y = -1.5 + math.sin(a) * 1.5
            L = ln * (0.75 + 0.5 * math.sin(a))
            rp.taper(jaw, (x, y, z), 0.7, 0.12, L, TOOTH, steps=3, tex="metal")
    rp.zblob(jaw, (0, -0.5, -16), 6.5, 2.6, 11, TONGUE, slices=5, tex="cloth")          # the tongue
    jaw.box((-0.4, 1.8, -24), (0.4, 2.3, -9), GUM)
    for _ in range(8):
        a = rnd.uniform(-1.2, 1.2); z = rnd.uniform(-26, -4); rr = rnd.uniform(1, 2.2)
        rp.blob(jaw, (math.sin(a) * 12, -7 - abs(math.cos(a)) * 3, z), rr, rr, rr, WART, slices=3, tex="cloth")
    # the body: thick, wrinkled, warty rings that taper back to a blunt, glowing tail
    for i in range(1, NSEG):
        seg = um.SB(f"d_seg{i}", (0, 0, 0), root)
        f = i / NSEG
        r = 2.2 + 12 * (1 - f ** 1.5)
        L = SEG_LEN
        rp.taper(seg, (0, 0, -L / 2 - 0.6), r, r * 0.96, L + 0.6, FLESH if i % 2 else FLESH2, steps=2, axis="z", ry=0.9, tex="cloth")
        rp.octo(seg, (-r - 0.5, -r * 0.9 - 0.5, -L / 2 + 1), (r + 0.5, r * 0.9 + 0.5, -L / 2 + 2.6), WART, axis="z", tex="cloth")   # a wrinkle fold
        if i % 3 == 0:                                                              # a faint glowing crack between folds
            rp.octo(seg, (-r - 0.2, -r * 0.9 - 0.2, L / 2 - 0.8), (r + 0.2, r * 0.9 + 0.2, L / 2 - 0.3), GLOW, axis="z", glow=True)
        for _ in range(3 if r > 5 else 1):                                         # warts
            a = rnd.uniform(0, 2 * math.pi); rr = rnd.uniform(0.18, 0.3) * r
            rp.blob(seg, (math.cos(a) * r * 0.92, math.sin(a) * r * 0.82, rnd.uniform(-L / 3, L / 3)), rr, rr, rr, WART, slices=3, tex="cloth")
        seg.box((-r * 0.45, -r * 0.9 - 0.3, -L / 2 + 1), (r * 0.45, -r * 0.9 + 0.4, L / 2 - 1), FLESH2)   # the paler underside
        if i == NSEG - 1:
            rp.blob(seg, (0, 0, L / 2 + 1.5), r * 0.9, r * 0.8, 3, FLESH2, slices=3, axis="z", tex="cloth")
            seg.box((-1, -1, L / 2 + 3.5), (1, 1, L / 2 + 4.3), GLOW, glow=True)


def ring(bone, cy, R, r, z0, z1, col, ry=0.86, half=0, step=1.2, **kw):
    """an open ring (an annulus) in the xy plane from z0 to z1, built from boxes row by row round a round hole.
    half: +1 only the top half, -1 only the bottom half."""
    ys = []
    y = -R
    while y < R - 1e-6: ys.append((y, min(R, y + step))); y += step
    for y0, y1 in ys:
        ym = (y0 + y1) / 2
        if half > 0 and ym < 0 or half < 0 and ym > 0: continue
        wo = math.sqrt(max(0.0, R * R - ym * ym))
        Y0, Y1 = cy + y0 * ry, cy + y1 * ry
        if abs(ym) < r:
            wi = math.sqrt(r * r - ym * ym)
            bone.box((-wo, Y0, z0), (-wi, Y1, z1), col, **kw)
            bone.box((wi, Y0, z0), (wo, Y1, z1), col, **kw)
        else:
            bone.box((-wo, Y0, z0), (wo, Y1, z1), col, **kw)


def fang(bone, x, y, z, L, **kw):
    """a needle fang at (x, y) on a ring, pointing in toward the middle: square steps narrowing to a point"""
    ax = 0 if abs(x) > abs(y) * 1.4 else 1
    d = -math.copysign(1, x if ax == 0 else y)
    steps = 4
    for k in range(steps):
        w = 0.42 * (1 - k / steps) + 0.1
        a0, a1 = L * k / steps, L * (k + 1) / steps + 0.05
        frm = [x - w, y - w, z - w]; to = [x + w, y + w, z + w]
        p = (x, y)[ax]
        frm[ax], to[ax] = sorted((p + d * a0, p + d * a1))
        bone.box(tuple(frm), tuple(to), TOOTH, tex="metal", **kw)


def devourer_mouth(root):
    """the sleek eel, its head nothing but a mouth: a round, open maw flaring forward, ringed inside with needle fangs,
    the black hole deep in its throat. The lower half of the ring is the jaw, so the circle splits and gapes. No eyes."""
    head = um.SB("d_head", (0, 0, 0), root)
    CY = 0
    rp.zblob(head, (0, 1, 4), 10, 8.6, 8, PLATE, slices=5, tex="metal")                       # the back of the head, into the neck
    jaw = um.SB("d_jaw", (0, CY, -2), head)                                                  # hinged at the back of the mouth
    # the mouth: a flaring tube, its rim thickened into a lip; top half on the head, bottom half on the jaw
    stages = [(-2, -6, 10.6, 6.8), (-6, -10, 11.6, 8.0), (-10, -14, 12.8, 9.2), (-14, -17, 13.8, 10.2)]
    for k, (z0, z1, R, r) in enumerate(stages):
        col = PLATE if k % 2 == 0 else PLATE2
        ring(head, CY, R, r, z1, z0, col, half=1, tex="metal")
        ring(jaw, 0, R, r, z1 + 2, z0 + 2, col, half=-1, tex="metal")
    ring(head, CY, 14.4, 10.4, -18, -16.6, PLATE2, half=1, tex="metal")                       # the lip
    ring(jaw, 0, 14.4, 10.4, -16, -14.6, PLATE2, half=-1, tex="metal")
    ring(head, CY, 10.6, 9.6, -17.8, -16, GUM, half=1)                                        # gum lining the rim
    ring(jaw, 0, 10.6, 9.6, -15.8, -14, GUM, half=-1)
    for (z, rad, L, n) in ((-16.5, 10.0, 7.5, 14), (-11.5, 8.8, 4.6, 10)):  # three rings of fangs, longest at the rim
        for k in range(n):
            a = (k + 0.5) / n * 2 * math.pi
            x, y = math.cos(a) * rad, math.sin(a) * rad * 0.86
            if y >= 0: fang(head, x, CY + y, z, L * (0.8 + 0.3 * abs(math.sin(a))))
            else: fang(jaw, x, y, z + 2, L * (0.8 + 0.3 * abs(math.sin(a))))
    # the throat: a black hole with a ring of light, set deep in the tube
    maw = um.SB("d_maw", (0, CY, -3), head)
    ring(maw, 0, 6.4, 0, -0.6, 0.6, CORE, ry=0.9, tex="core")                                # the black hole
    ring(maw, 0, 7.6, 6.2, -1.4, -0.6, GLOW, ry=0.9, glow=True)                              # its ring of light
    for k in range(8):
        a = k / 8 * 2 * math.pi
        maw.box((math.cos(a) * 6.9 - 0.6, math.sin(a) * 6.2 - 0.6, -1.8), (math.cos(a) * 6.9 + 0.6, math.sin(a) * 6.2 + 0.6, -1.3), WHITE, glow=True)
    # smooth plates and swept blades over the top of the head, scale bands under the jaw
    rp.zblob(head, (0, 8, -6), 10, 4, 11, PLATE2, slices=5, tex="metal")
    for sx in (-1, 1):
        rp.taper(head, (sx * 7.5, 10, -12), 1.4, 0.2, 30, SILVER_D, steps=5, axis="z", ry=1.3, tex="metal")
        rp.taper(head, (sx * 12, 2.5, -10), 1.0, 0.15, 22, SILVER_D, steps=4, axis="z", tex="metal")
    for k in range(5):
        rp.taper(head, (0, 11.6 - k * 0.5, -13 + k * 4.5), 0.9, 0.15, 2.2 + k * 0.7, OBS2, steps=3, ry=2.0, tex="metal")
    rp.zblob(jaw, (0, -7.5, -6), 9.5, 3.4, 10, PLATE, slices=4, tex="metal")
    sleek_body(root)


def devourer(root):
    if SLEEK: return devourer_mouth(root)
    head = um.SB("d_head", (0, 0, 0), root)
    if um.ROUND:
        # skull: a rounded wedge, swelling at the back and narrowing to the snout, plated in overlapping scales
        rp.zblob(head, (0, 4, -2), 16.5, 11, 18, PLATE, slices=8, p=2.3, alt=PLATE2, tex="metal")
        rp.zblob(head, (0, 14, 0), 12, 5, 13, PLATE2, slices=5, tex="metal")
        rp.blob(head, (0, 6.5, -18.5), 17.5, 3, 3, PLATE2, slices=4, axis="x", tex="metal")       # brow
        for sx in (-1, 1):
            rp.zblob(head, (sx * 13, 8, 6), 5, 6, 8, PLATE2, slices=4, tex="metal")           # cheek plates
    else:
        # skull: a long armoured wedge, wider at the back, with a brow ridge
        head.box((-16, -6, -20), (16, 14, 14), PLATE, tex="metal")
        head.box((-13, 14, -18), (13, 19, 12), PLATE2, tex="metal")
        head.box((-17.5, 4, -21), (17.5, 9, -16), PLATE2, tex="metal")                 # brow
    for x in (-13, -7, 5, 11):                                                     # four eyes under the brow
        head.box((x, 1.2, -21.4), (x + 2.6, 3.4, -20.6), IRIS, glow=True)
        head.box((x + 0.9, 1.2, -21.7), (x + 1.7, 3.4, -21.3), CORE, tex="core")
    for k in range(7):                                                             # a frill of spines sweeping back
        x = -15 + k * 5
        h = 10 + 8 * math.sin(k / 6 * math.pi)
        if um.ROUND:
            rp.taper(head, (x + 1, 16, 4), 1.6, 0.35, h + 2, OBS2, steps=4, ry=1.4, tex="metal")
            head.box((x + 0.6, 17 + h, 3.6), (x + 1.4, 19 + h, 4.4), GLOW, glow=True)
        else:
            head.box((x, 17, 2), (x + 2, 17 + h, 6), OBS2, tex="metal")
            head.box((x + 0.4, 17 + h, 3), (x + 1.6, 19 + h, 5), GLOW, glow=True)
    for s in (-1, 1):                                                              # two great horns
        if um.ROUND:                                                               # sweeping back, then up, to points
            rp.taper(head, (s * 15, 10.5, 6), 2.6, 1.8, 17, SILVER_D, steps=4, axis="z", tex="metal")
            rp.taper(head, (s * 15, 10, 24), 1.8, 0.3, 14, SILVER_D, steps=4, tex="metal")
            head.box((s * 15 - 0.4, 23.5, 23.6), (s * 15 + 0.4, 25.5, 24.4), GLOW, glow=True)
        else:
            head.box((s * 15 - 2, 8, 6), (s * 15 + 2, 13, 22), SILVER_D, tex="metal")
            head.box((s * 15 - 1.4, 10, 22), (s * 15 + 1.4, 22, 26), SILVER_D, tex="metal")
            head.box((s * 15 - 0.8, 22, 23), (s * 15 + 0.8, 25, 25), GLOW, glow=True)
    # upper jaw: the front of the skull, toothed
    for k in range(9):
        x = -14 + k * 3.5
        head.box((x, -9, -20), (x + 1.4, -6, -18.6), TOOTH, tex="metal")
    # the maw: a black hole in the throat with a glowing accretion ring
    maw = um.SB("d_maw", (0, -8, -14), head)
    maw.box((-11, -10, -2), (11, 6, 2), CORE, tex="core")
    for k in range(20):
        a = k / 20 * 2 * math.pi
        maw.box((math.cos(a) * 12 - 1, -2 + math.sin(a) * 9 - 1, -2.6), (math.cos(a) * 12 + 1, -2 + math.sin(a) * 9 + 1, -1.8),
                WHITE if k % 5 == 0 else GLOW, glow=True)
    # lower jaw: hinged at the back, opens wide
    jaw = um.SB("d_jaw", (0, -6, 8), head)
    if um.ROUND: rp.taper(jaw, (0, -5, 0), 15, 11, -30, PLATE2, steps=4, axis="z", ry=0.22, tex="metal")
    else: jaw.box((-15, -8, -30), (15, -2, 0), PLATE2, tex="metal")
    jaw.box((-12, -2, -28), (12, -1, -4), BELLY)
    for k in range(9):
        x = -14 + k * 3.5
        jaw.box((x, -2, -29), (x + 1.4, 1.5, -27.6), TOOTH, tex="metal")
    for s in (-1, 1):                                                              # mandible tusks
        jaw.box((s * 14 - 1, -6, -34), (s * 14 + 1, -2, -28), TOOTH, tex="metal")
    # the body: plated segments thinning to a tail, glowing seams, fins every other plate
    for i in range(1, NSEG):
        seg = um.SB(f"d_seg{i}", (0, 0, 0), root)
        s = 13.5 - i * 0.55
        if um.ROUND:                                                               # a rounded, barrel-shaped plate, fatter at the front
            rp.taper(seg, (0, 0, -SEG_LEN / 2), s * 1.02, s * 0.9, SEG_LEN, PLATE if i % 2 else PLATE2, steps=3, axis="z", ry=0.8, tex="metal")
            rp.octo(seg, (-s - 0.4, -s * 0.8 - 0.4, -SEG_LEN / 2 - 0.3), (s + 0.4, s * 0.8 + 0.4, -SEG_LEN / 2 + 0.9), SEAM, axis="z", glow=True)   # its glowing rim
            rp.octo(seg, (-s + 0.8, -s * 0.8 + 0.8, -SEG_LEN / 2 - 0.45), (s - 0.8, s * 0.8 - 0.8, -SEG_LEN / 2 + 0.9), BELLY, axis="z")  # dark inside the rim
            for sx in (-1, 1):                                                     # scale ridges down the flanks
                rp.taper(seg, (sx * s * 0.95, s * 0.2, -SEG_LEN / 2 + 2), 1.2, 0.6, SEG_LEN - 4, PLATE2, steps=2, axis="z", tex="metal")
        if not um.ROUND:
            seg.box((-s, -s * 0.8, -SEG_LEN / 2), (s, s * 0.8, SEG_LEN / 2), PLATE if i % 2 else PLATE2, tex="metal")
        seg.box((-s * 0.75, s * 0.8, -SEG_LEN / 2 + 1), (s * 0.75, s * 0.8 + 2, SEG_LEN / 2 - 1), PLATE2, tex="metal")   # back plate
        seg.box((-s * 0.7, -s * 0.8 - 0.8, -SEG_LEN / 2 + 1), (s * 0.7, -s * 0.8, SEG_LEN / 2 - 1), BELLY)
        if um.ROUND:
            if i % 2:
                fh = 9 - i * 0.3
                rp.taper(seg, (0, s * 0.8 + 0.5, 0), 1.1, 0.25, fh + 2, OBS2, steps=4, ry=3.2, tex="metal")       # a swept dorsal fin
                seg.box((-0.4, s * 0.8 + 2 + fh, -1), (0.4, s * 0.8 + 3.5 + fh, 1), GLOW, glow=True)
                for sx in (-1, 1):
                    rp.taper(seg, (sx * s * 0.9, 0, 0), 1.0, 0.2, sx * 7, OBS2, steps=3, axis="x", ry=3.5, tex="metal")
            if i == NSEG - 1:
                rp.taper(seg, (0, 0, SEG_LEN / 2), 2, 0.3, 16, SILVER_D, steps=4, axis="z", ry=1.0, tex="metal")
                rp.octo(seg, (-0.6, -6, SEG_LEN / 2 + 6), (0.6, 6, SEG_LEN / 2 + 12), GLOW, axis="x", glow=True)
            continue
        z0, z1 = -SEG_LEN / 2 - 0.3, -SEG_LEN / 2 + 0.9                                       # a glowing rim, not a plate
        seg.box((-s - 0.4, s * 0.8 - 0.6, z0), (s + 0.4, s * 0.8 + 0.4, z1), SEAM, glow=True)
        seg.box((-s - 0.4, -s * 0.8 - 0.4, z0), (s + 0.4, -s * 0.8 + 0.6, z1), SEAM, glow=True)
        seg.box((-s - 0.4, -s * 0.8, z0), (-s + 0.6, s * 0.8, z1), SEAM, glow=True)
        seg.box((s - 0.6, -s * 0.8, z0), (s + 0.4, s * 0.8, z1), SEAM, glow=True)
        seg.box((-s + 0.6, -s * 0.8 + 0.6, z0 - 0.1), (s - 0.6, s * 0.8 - 0.6, z1), BELLY)
        if i % 2:
            fh = 9 - i * 0.3
            seg.box((-0.9, s * 0.8 + 2, -4), (0.9, s * 0.8 + 2 + fh, 4), OBS2, tex="metal")
            seg.box((-0.5, s * 0.8 + 2 + fh, -2), (0.5, s * 0.8 + 4 + fh, 2), GLOW, glow=True)
            for sx in (-1, 1):                                                     # side fins
                seg.box((sx * s if sx > 0 else -s - 6, -1, -3), (sx * s + 6 if sx > 0 else -s, 1, 4), OBS2, tex="metal")
        if i == NSEG - 1:                                                          # tail blade
            seg.box((-1, -2, SEG_LEN / 2), (1, 2, SEG_LEN / 2 + 14), SILVER_D, tex="metal")
            seg.box((-0.6, -6, SEG_LEN / 2 + 6), (0.6, 6, SEG_LEN / 2 + 12), GLOW, glow=True)


def d_path(u, t):
    """a point on its body u texels behind the head tip"""
    w = 2 * math.pi * t
    sc = SCENE["name"]
    if sc == "coil":                                             # circling the arena, rising over the rim and under it
        R = R_ARENA + 140
        th = w - u / R
        return np.array([R * math.sin(th), -40 + 110 * math.sin(3 * th + 0.8), R * math.cos(th)])
    if sc == "breach":                                           # out of the void, over the arena, back into the void
        x = -900 + 1800 * t - u
        y = 300 * (1 - (x / 460) ** 2)
        return np.array([x, y, 40 * math.sin(x / 260)])
    if sc == "maw":                                              # head on the rim facing in, body coiling down into the void
        z0 = -R_ARENA - 30
        if u < 70: return np.array([0, 48, z0 - u])
        v = u - 70
        return np.array([90 * math.sin(v / 140 + w * 0.5) * min(1, v / 120), 48 - v * 0.75, z0 - 70 - v * 0.55])
    # head close-up: a gentle S-curve behind
    return np.array([18 * math.sin(u / 60 + w), 6 * math.sin(u / 50 + w * 2), u])


def d_anim(name, t):
    w = 2 * math.pi * t
    if name == "d_head" or name.startswith("d_seg"):
        i = 0 if name == "d_head" else int(name[5:])
        u = (0 if i == 0 else HEAD_GAP + (i - 1) * SEG_STEP + SEG_LEN / 2) * um.SB.k
        p, q = d_path(u, t).astype(float), d_path(u + 6 * um.SB.k, t).astype(float)
        d = q - p; d /= np.linalg.norm(d)
        yaw = math.degrees(math.atan2(d[0], d[2]))
        pitch = -math.degrees(math.asin(max(-1, min(1, d[1]))))
        roll = 0
        if SCENE["name"] == "coil": roll = 25
        return (pitch, yaw, roll), tuple(p)
    if name == "d_jaw":
        # (the preview turns x the other way from the game: negative here drops the jaw open)
        if SCENE["name"] == "maw": return (-(34 + 4 * math.sin(w * 4)), 0, 0), (0, 0, 0)
        if SCENE["name"] == "head": return (-(14 + 22 * max(0, math.sin(w))), 0, 0), (0, 0, 0)
        return (-(14 + 10 * math.sin(w * 2)), 0, 0), (0, 0, 0)
    if name == "d_maw": return (0, 0, 360 * t * 2), (0, 0, 0)
    if name == "d_tele":
        return (0, 0, 0), (0, 0, 0)
    if name.startswith("speck"):                                 # dust and players' footing dragged into the maw
        k = int(name[5:]); ph = (t * 2 + k * 0.137) % 1
        a = k * 2.399
        start = np.array([math.sin(a) * 170, 2 + (k % 4) * 6, -R_ARENA + 160 + math.cos(a) * 110])
        end = np.array([0, 40, -R_ARENA - 40])
        p = start + (end - start) * ph ** 1.6
        return (0, 0, 0), tuple(p)
    if name == "pull":                                          # a player sliding toward it
        return (0, 0, 0), (0, 0, -40 * ((t * 1.0) % 1))
    return (0, 0, 0), (0, 0, 0)


def devourer_scene(kind):
    SCENE["name"] = kind
    root = Bone("root", (0, 0, 0))
    um.SB.k = 1.0 if kind == "head" else 2.3
    if kind != "head":
        arena(root)
    devourer(root)
    if kind == "coil":
        player(root, "p1", 40, 60, 30); player(root, "p2", -150, -80, 200)
    if kind == "breach":
        tl = Bone("d_tele", (0, 0, 0), root)
        tl.box((-R_ARENA, 1.2, -22), (R_ARENA, 1.9, 22), GLOW, glow=True, alpha=0.35)
        for x in range(-300, 301, 40):                                         # the rift cracks bursting along it
            tl.box((x - 3, 1.9, -3), (x + 3, 2.4, 3), WHITE, glow=True)
        player(root, "p1", 60, 120, 180); player(root, "p2", -120, -90, 20)
    if kind == "maw":
        for k in range(36):
            sb = Bone(f"speck{k}", (0, 0, 0), root)
            sz = 1.2 + (k % 3) * 0.6
            sb.box((-sz, -sz, -sz), (sz, sz, sz), GLOW if k % 3 else WHITE, glow=True)
        pb = Bone("pull", (0, 0, 0), root)
        player(pb, "p1", 30, -R_ARENA + 130, 180)
        player(root, "p2", -110, -R_ARENA + 230, 160)
    return root


# =============================== the Echo ===============================
def knight(parent, tag, alpha=1.0):
    if not um.ROUND: return knight_boxy(parent, tag, alpha)
    A = dict(alpha=alpha)
    k = Bone(f"{tag}_body", (0, 0, 0), parent)
    for s in (-1, 1):                                                          # legs: tapered, armoured greaves with knee cops
        lg = Bone(f"{tag}_leg_{'l' if s < 0 else 'r'}", (s * 2.6, 18, 0), k)
        rp.taper(lg, (0, -18, 0), 2.0, 2.5, 18, OBS2, steps=3, tex="metal", **A)
        rp.blob(lg, (0, -8, -1.6), 2.6, 2.2, 1.8, SILVER_D, slices=3, tex="metal", **A)
        rp.octo(lg, (-2.5, -18, -3.8), (2.5, -15.5, 2.3), SILVER_D, tex="metal", **A)
    rp.taper(k, (0, 17, 0), 4.6, 5.6, 17, OBS2, steps=4, ry=0.62, tex="metal", **A)  # a cuirass that widens to the chest
    rp.blob(k, (0, 29.5, -2.6), 4.8, 4.2, 1.6, SILVER, slices=4, tex="metal", **A)   # a rounded breastplate
    for j in range(5):                                                         # a rift cracked down the chest
        k.box((-0.6 + (j % 2) * 0.8, 19 + j * 3, -3.9), (0.6 + (j % 2) * 0.8, 22 + j * 3, -3.3), GLOW, glow=True, **A)
    rp.octo(k, (-5.9, 14, -3.7), (5.9, 20, 3.7), CLOTH, **A)                   # tassets
    for j in range(4):                                                         # and a belt of hanging plates
        x = -5 + j * 2.8
        rp.taper(k, (x + 1.2, 16, -3.9), 1.2, 0.7, -6, SILVER_D, steps=2, ry=0.3, tex="metal", **A)
    cape = Bone(f"{tag}_cape", (0, 34, 3.6), k)                                 # a cape of its own, so it can move
    for i in range(6):
        x = -5.4 + i * 1.8
        bot = -32 + (i % 3) * 3
        rp.taper(cape, (x + 0.9, bot, 0.6), 0.75, 0.95, -bot, CLOTH if i % 2 else CLOTH2, steps=2, ry=0.7, **A)
        if i % 2 == 0: cape.box((x + 0.6, bot - 2, 0.2), (x + 1.2, bot, 1.0), GLOW, glow=True, **A)
    for s in (-1, 1):                                                          # layered, domed pauldrons
        x = s * 7
        rp.blob(k, (x, 33, 0), 2.6, 3.0, 4.0, SILVER, slices=4, tex="metal", **A)
        rp.blob(k, (x + s * 0.4, 36, 0), 2.2, 1.6, 3.2, SILVER_D, slices=3, tex="metal", **A)
        rp.taper(k, (x + s * 1.2, 37, 0), 0.9, 0.2, 4, SILVER_D, steps=3, tex="metal", **A)  # a spike on each
    h = Bone(f"{tag}_head", (0, 34, 0), k)                                     # a rounded, hooded helm
    rp.blob(h, (0, 4.6, 0), 3.9, 4.6, 3.9, OBS, slices=5, tex="metal", **A)
    rp.blob(h, (0, 6.6, 0.9), 4.5, 4.0, 4.1, CLOTH, slices=4, **A)              # hood
    h.box((-3.2, 3.6, -4.2), (3.2, 4.8, -3.6), GLOW, glow=True, **A)          # visor slit
    h.box((-0.5, 4.8, -4.3), (0.5, 7.5, -3.6), WHITE, glow=True, **A)         # and a vertical one
    for s in (-1, 1):                                                          # crescent horns, curving up to points
        rp.taper(h, (s * 4.6, 8, 0), 1.0, 0.85, s * 1.6, SILVER, steps=1, axis="x", tex="metal", **A)
        rp.taper(h, (s * 6, 8.5, 0), 0.95, 0.6, 6, SILVER, steps=3, tex="metal", **A)
        rp.taper(h, (s * 5.6, 14.3, 0), 0.6, 0.15, 4.5, SILVER, steps=3, tex="metal", **A)
        h.box((s * 5.6 - 0.3, 18.6, -0.3), (s * 5.6 + 0.3, 19.6, 0.3), GLOW, glow=True, **A)
    for s in (-1, 1):
        arm = Bone(f"{tag}_arm_{'l' if s < 0 else 'r'}", (s * 7, 32, 0), k)
        rp.taper(arm, (0, -13, 0), 1.8, 2.0, 13, OBS, steps=2, tex="metal", **A)
        rp.octo(arm, (-2.3, -13, -2.3), (2.3, -9, 2.3), SILVER_D, tex="metal", **A)      # gauntlet
        rp.octo(arm, (-2.0, -5.5, -2.0), (2.0, -4.3, 2.0), SILVER_D, tex="metal", **A)   # elbow ring
        if s > 0:                                                              # the void scythe, gripped two-handed
            sc = Bone(f"{tag}_scythe", (0, -12, -1), arm, (0, 0, 0))
            rp.octo(sc, (-0.7, -14, -0.7), (0.7, 40, 0.7), HAFT, tex="wood", **A)
            for y in (-2, 12, 26):                                             # bindings up the haft
                rp.octo(sc, (-0.95, y, -0.95), (0.95, y + 1.2, 0.95), SILVER_D, tex="metal", **A)
            rp.taper(sc, (0, -14, 0), 1.2, 0.4, -3, SILVER_D, steps=2, tex="metal", **A)
            rp.blob(sc, (0, 41, 0), 2.7, 3.2, 2.7, OBS2, slices=4, tex="metal", **A)
            sc.box((-1.9, 39, -2.9), (1.9, 43, -2.5), CORE, tex="core", **A)          # a black hole set in the head
            for j in range(4):
                a = j / 4 * 2 * math.pi
                sc.box((math.cos(a) * 3 - 0.5, 41 + math.sin(a) * 3 - 0.5, -3.1), (math.cos(a) * 3 + 0.5, 41 + math.sin(a) * 3 + 0.5, -2.7), GLOW, glow=True, **A)
            for j in range(16):                                                # the energy blade: finer steps, so it reads as a curve
                a = j / 15
                bz = -2.5 - a * 26; by = 42 - a * a * 10
                hh = 3 * (1 - a) + 0.4
                sc.box((-0.55, by - hh, bz - 1.9), (0.55, by + hh * 0.5, bz), WHITE if j % 5 == 0 else GLOW, glow=True, **A)
    return k


def knight_boxy(parent, tag, alpha=1.0):
    k = Bone(f"{tag}_body", (0, 0, 0), parent)
    for s in (-1, 1):                                                          # legs: armoured greaves
        lg = Bone(f"{tag}_leg_{'l' if s < 0 else 'r'}", (s * 2.6, 18, 0), k)
        lg.box((-2.3, -18, -2.3), (2.3, 0, 2.3), OBS2, tex="metal", alpha=alpha)
        lg.box((-2.6, -10, -2.7), (2.6, -6, 2.0), SILVER_D, tex="metal", alpha=alpha)
        lg.box((-2.5, -18, -3.6), (2.5, -15.5, 2.3), SILVER_D, tex="metal", alpha=alpha)
    k.box((-5.2, 18, -3.2), (5.2, 34, 3.2), OBS2, tex="metal", alpha=alpha)          # cuirass
    k.box((-4.6, 26, -3.6), (4.6, 33, -3.0), SILVER, tex="metal", alpha=alpha)        # breastplate
    for j in range(5):                                                         # a rift cracked down the chest
        k.box((-0.6 + (j % 2) * 0.8, 19 + j * 3, -3.9), (0.6 + (j % 2) * 0.8, 22 + j * 3, -3.3), GLOW, glow=True, alpha=alpha)
    k.box((-5.8, 14, -3.6), (5.8, 20, 3.6), CLOTH, alpha=alpha)                     # tassets
    for i in range(6):                                                         # a long tattered cape, to the ground
        x = -5.4 + i * 1.8
        k.box((x, 2 + (i % 3) * 3, 3.2), (x + 1.8, 34, 4.4), CLOTH if i % 2 else CLOTH2, alpha=alpha)
        if i % 2 == 0: k.box((x + 0.6, 2 + (i % 3) * 3 - 2, 3.4), (x + 1.2, 2 + (i % 3) * 3, 4.2), GLOW, glow=True, alpha=alpha)
    for s in (-1, 1):                                                          # layered pauldrons
        x0, x1 = (5, 9) if s > 0 else (-9, -5)
        k.box((x0, 30, -3.8), (x1, 35, 3.8), SILVER, tex="metal", alpha=alpha)
        k.box((x0 + (0.5 if s > 0 else -0.5), 35, -3), (x1 + (0.5 if s > 0 else -0.5), 37, 3), SILVER_D, tex="metal", alpha=alpha)
    h = Bone(f"{tag}_head", (0, 34, 0), k)                                     # a hooded helm
    h.box((-3.8, 0, -3.8), (3.8, 8.5, 3.8), OBS, tex="metal", alpha=alpha)
    h.box((-4.4, 3, -3), (4.4, 10, 4.6), CLOTH, alpha=alpha)                        # hood
    h.box((-3.2, 3.6, -4.2), (3.2, 4.8, -3.8), GLOW, glow=True, alpha=alpha)         # visor slit
    h.box((-0.5, 4.8, -4.3), (0.5, 7.5, -3.8), WHITE, glow=True, alpha=alpha)        # and a vertical one
    for s in (-1, 1):                                                          # crescent horns
        h.box((s * 4.4 - (0 if s > 0 else 1.6), 7, -1), (s * 4.4 + (1.6 if s > 0 else 0), 9, 1), SILVER, tex="metal", alpha=alpha)
        h.box((s * 6 - 0.8, 9, -1), (s * 6 + 0.8, 14, 1), SILVER, tex="metal", alpha=alpha)
        h.box((s * 5.6 - 0.6, 14, -0.8), (s * 5.6 + 0.6, 17, 0.8), SILVER, tex="metal", alpha=alpha)
        h.box((s * 5.6 - 0.4, 17, -0.4), (s * 5.6 + 0.4, 18.5, 0.4), GLOW, glow=True, alpha=alpha)
    for s in (-1, 1):
        arm = Bone(f"{tag}_arm_{'l' if s < 0 else 'r'}", (s * 7, 32, 0), k)
        arm.box((-1.9, -13, -1.9), (1.9, 0, 1.9), OBS, tex="metal", alpha=alpha)
        arm.box((-2.2, -13, -2.2), (2.2, -9, 2.2), SILVER_D, tex="metal", alpha=alpha)
        if s > 0:                                                              # the void scythe, gripped two-handed
            sc = Bone(f"{tag}_scythe", (0, -12, -1), arm, (0, 0, 0))
            sc.box((-0.7, -14, -0.7), (0.7, 40, 0.7), HAFT, tex="wood", alpha=alpha)
            sc.box((-1.2, -16, -1.2), (1.2, -14, 1.2), SILVER_D, tex="metal", alpha=alpha)
            sc.box((-2.6, 38, -2.6), (2.6, 44, 2.6), OBS2, tex="metal", alpha=alpha)
            sc.box((-1.9, 39, -2.9), (1.9, 43, -2.5), CORE, tex="core", alpha=alpha)          # a black hole set in the head
            for j in range(4):
                a = j / 4 * 2 * math.pi
                sc.box((math.cos(a) * 3 - 0.5, 41 + math.sin(a) * 3 - 0.5, -3.1), (math.cos(a) * 3 + 0.5, 41 + math.sin(a) * 3 + 0.5, -2.7), GLOW, glow=True, alpha=alpha)
            for j in range(12):                                                # the energy blade, sweeping forward
                a = j / 11
                bz = -2.5 - a * 26; by = 42 - a * a * 10
                hh = 3 * (1 - a) + 0.5
                sc.box((-0.6, by - hh, bz - 2.4), (0.6, by + hh * 0.5, bz), WHITE if j % 4 == 0 else GLOW, glow=True, alpha=alpha)
    return k


def reap_rings(root):
    for r in range(6):
        rb = Bone(f"ring{r}", (0, 12, 0), root)
        rad = 22 + r * 22
        for k in range(36):
            a = k / 36 * 2 * math.pi
            # a spiral: each ring's arc thickens toward its leading edge
            th = 1.2 + 1.4 * (k % 9) / 9
            rb.box((math.cos(a) * rad - th, -1 - (k % 9) * 0.25, math.sin(a) * rad - th),
                   (math.cos(a) * rad + th, 1 + (k % 9) * 0.25, math.sin(a) * rad + th), WHITE if k % 9 == 8 else GLOW, glow=True, alpha=0.8)


def echo_scene(kind):
    SCENE["name"] = kind
    root = Bone("root", (0, 0, 0))
    if kind == "mirrors":                                                       # phase 2: the arena goes dark
        saved = (um.OBS, um.OBS2, um.GLOW)
        um.OBS, um.OBS2, um.GLOW = (10, 8, 14), (14, 11, 20), (90, 50, 140)
        arena(root)
        um.OBS, um.OBS2, um.GLOW = saved
    elif kind != "closeup":
        arena(root)
    if kind == "closeup":
        knight(Bone("g0", (0, 0, 0), root), "k0")
        return root
    if kind == "reap":
        knight(Bone("g0", (0, 0, 0), root), "k0")
        reap_rings(root)
        player(root, "p1", 70, -60, 230); player(root, "p2", -100, 40, 70); player(root, "p3", 30, 150, 170)
    if kind == "step":
        for i, al in ((0, 1.0), (1, 0.45), (2, 0.28), (3, 0.16)):
            knight(Bone(f"g{i}", (0, 0, 0), root), f"k{i}", al)
        player(root, "p1", 0, -10, 180)
    if kind == "mirrors":
        knight(Bone("g0", (0, 0, 0), root), "k0")
        for i in range(1, 4):
            knight(Bone(f"m{i}", (0, 0, 0), root), f"c{i}", 0.5)
        player(root, "p1", 0, 0, 0)
    return root


def e_anim(name, t):
    w = 2 * math.pi * t
    sc = SCENE["name"]
    if sc == "reap":
        spin = ease(min(1, max(0, (t - 0.25) / 0.35)))
        if name == "g0": return (0, -720 * spin, 0), (0, 2 + 6 * math.sin(math.pi * spin), 0)
        if name.startswith("ring"):
            r = int(name[4:]); ph = (t - 0.3) / 0.5 - r * 0.12
            show = 0 <= ph <= 0.35
            return (0, -500 * t, 0), (0, 0 if show else 999, 0)
        if name.endswith("_arm_r"): return (-90 + 60 * (1 - spin) * (t < 0.25), 0, -70 * (t < 0.25 or spin < 1) - 20), (0, 0, 0)
        if name.endswith("_arm_l"): return (-50, 0, 40), (0, 0, 0)
        if name.endswith("_scythe"): return (0, 0, -60), (0, 0, 0)
    if sc == "step":
        # it dashes back and forth through the player; each afterimage is where it was a moment ago
        def pos(tt):
            ph = (tt % 0.5) / 0.5
            k = ease(min(1, ph / 0.25))
            sgn = 1 if (tt % 1) < 0.5 else -1
            return -sgn * 110 + sgn * 220 * k
        if name.startswith("g"):
            i = int(name[1:]); x = pos(t - i * 0.025)
            return (0, 90 if ((t - i * 0.025) % 1) < 0.5 else -90, 0), (x, 1.5, -10)
        if name.endswith("_body"): return (25, 0, 0), (0, 0, 0)
        if name.endswith("_arm_r"): return (-100, 0, -30), (0, 0, 0)
        if name.endswith("_scythe"): return (90, 0, 0), (0, 0, 0)
        if name.endswith("_leg_l"): return (-40, 0, 0), (0, 0, 0)
        if name.endswith("_leg_r"): return (30, 0, 0), (0, 0, 0)
    if sc == "mirrors":
        if name == "g0": return (0, 180, 0), (0, 2, 130)
        if name.startswith("m"):                                         # three clones round the player, slashing in turn
            i = int(name[1:]); a = i * 2.094 + w * 0.25
            return (0, math.degrees(a) + 180, 0), (math.sin(a) * 60, 2 + 2 * math.sin(w * 2 + i), math.cos(a) * 60)
        if name.endswith("_arm_r"):
            i = int(name[1]) if name[1].isdigit() else 0
            sl = math.sin(w * 3 - i * 2.094)
            return (-90 - 60 * sl, 0, -30), (0, 0, 0)
        if name.endswith("_scythe"): return (0, 0, -70), (0, 0, 0)
    # idle / close-up
    if name.endswith("_arm_r"): return (-35 + 6 * math.sin(w), 0, -10), (0, 0, 0)
    if name.endswith("_arm_l"): return (-30 + 5 * math.sin(w), 0, 25), (0, 0, 0)
    if name.endswith("_scythe"): return (25, 0, -15), (0, 0, 0)
    if name.endswith("_head"): return (4 * math.sin(w), 18 * math.sin(w), 0), (0, 0, 0)
    if name.endswith("_cape"): return (8 + 5 * math.sin(w * 2), 0, 3 * math.sin(w)), (0, 0, 0)
    if name == "g0": return (0, 0, 0), (0, 1.5 + 1.2 * math.sin(w * 2), 0)
    return (0, 0, 0), (0, 0, 0)


# =============================== render ===============================
def use(builder, kind, an):
    um.CFG.clear()
    mm.ROOT = builder(kind)
    mm.anim = lambda name, t, wink_on: an(name, t)


if __name__ == "__main__":
    quick = "--quick" in sys.argv
    n = 8 if quick else 40
    jobs = [
        ("devourer_coil", devourer_scene, "coil", d_anim, "The Devourer - Coil: it circles the arena through the void, over the rim and under it",
         lambda t: (30, 26, 0.8, (900, 620), (0, 20, 0))),
        ("devourer_breach", devourer_scene, "breach", d_anim, "Breach: a rift line glows across the arena, then it bursts out and arcs over along it",
         lambda t: (55, 18, 0.95, (900, 600), (0, 90, 0))),
        ("devourer_maw", devourer_scene, "maw", d_anim, "Maw: its head lands on the rim and inhales - players slide in; only now can its head be hit",
         lambda t: (150, 18, 1.15, (900, 600), (0, 50, -R_ARENA + 20))),
        ("devourer_head", devourer_scene, "head", d_anim, "The Devourer's head: four eyes, a black hole in the throat, a hinged jaw",
         lambda t: (-35 * math.sin(2 * math.pi * t) + 20, 10, 6.5, (620, 520), (0, 4, 4))),
        ("echo_reap", echo_scene, "reap", e_anim, "The Echo - Reap: it spins twice and a spiral of void slashes tears outward",
         lambda t: (20, 30, 2.4, (900, 560), (0, 20, 0))),
        ("echo_step", echo_scene, "step", e_anim, "Rift Step: it blinks through you, leaving its afterimages hanging in the air",
         lambda t: (0, 12, 3.2, (900, 480), (0, 24, 0))),
        ("echo_mirrors", echo_scene, "mirrors", e_anim, "Phase 2: the arena goes dark; mirror clones circle you and replay its moves",
         lambda t: (15 + 30 * t, 28, 2.4, (900, 560), (0, 20, 50))),
        ("echo_closeup", echo_scene, "closeup", e_anim, "The Echo close up: hooded crescent helm, rift-cracked armour, the black-hole scythe",
         lambda t: (20 + 360 * t, 6, 7.5, (560, 620), (0, 28, 0))),
    ]
    only = [a for a in sys.argv[1:] if not a.startswith("--")]
    stills = []
    for fname, builder, kind, an, text, view in jobs:
        if only and not any(o in fname for o in only): continue
        use(builder, kind, an)
        frames = []
        for f in range(n):
            t = f / n
            yaw, pitch, sc, size, centre = view(t)
            frames.append(um.label(mm.render(t, yaw, pitch, sc, size, centre, particles=False, ground=False, frame=f, bgcol=BG), text))
        frames[0].save(os.path.join(OUT, fname + ".gif"), save_all=True, append_images=frames[1:], duration=85, loop=0)
        stills.append(frames[int(n * 0.45)])
        print(fname, "ok", flush=True)
    if not only:
        W = 900; H = sum(int(im.height * W / im.width) for im in stills)
        S = Image.new("RGB", (W, H), BG); y = 0
        for im in stills:
            im = im.resize((W, int(im.height * W / im.width))); S.paste(im, (0, y)); y += im.height
        S.save(os.path.join(OUT, "devourer_echo_sheet.png"))
