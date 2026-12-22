"""Design mock for the reworked Unmade: an eldritch eye-and-tentacle horror in the Hollow arena.

Phase 1  eight ridged tentacles rise from the void past the arena's rim; each rears and slams down on anyone in reach.
Phase 2  the Unmade itself bursts up through the arena's heart: one huge eye, a ring of lesser eyes, a toothed maw,
         a crown and a beard of tentacles, and two hooked arms (each with its own eye) that grow back 10 s after dying.

Outputs to previews/bosses/: unmade_phase1.gif, unmade_slam.gif, unmade_phase2.gif, unmade_closeup.gif, unmade_sheet.png
1 unit = 1 texel = 1/16 block, y up. The arena floor is at y = 0, radius 20.5 blocks (328 texels).
"""
import math
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import round_parts as rp
import merchant_mod_mock as mm
from merchant_mod_mock import Bone, np
from PIL import Image, ImageDraw

OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..", "previews", "bosses")
os.makedirs(OUT, exist_ok=True)

SKIN = (50, 34, 70); SKIN2 = (64, 44, 88); RIDGE = (84, 60, 112); BELLY = (30, 18, 44)
OBS = (26, 22, 36); OBS2 = (40, 34, 54); GLOW = (190, 120, 255); WHITE = (245, 230, 255); CORE = (2, 0, 4)
TOOTH = (196, 186, 204); IRIS = (210, 140, 255); SCLERA = (70, 22, 96); PLAYER = (70, 90, 120); BG = (8, 6, 16)
R_ARENA = 328

CFG = {}          # tentacle tag -> behaviour
ROUND = False     # the detail pass: eight-sided, tapered, rounded parts instead of plain boxes
STATE = {"phase": 1}


class SB(Bone):
    """a bone whose pivot and boxes are scaled by SB.k (the Unmade's body is built at 1x and grown)"""
    k = 1.0
    def __init__(self, name, pivot, parent=None, rest=(0, 0, 0)):
        super().__init__(name, tuple(np.array(pivot, float) * SB.k), parent, rest)
    def box(self, frm, to, col, glow=False, tex="cloth", alpha=1.0):
        return super().box(np.array(frm, float) * SB.k, np.array(to, float) * SB.k, col, glow, tex, alpha)


def ease(x): x = max(0.0, min(1.0, x)); return x * x * (3 - 2 * x)


def tentacle(parent, tag, pivot, rest, n, r0, r1, seglen, eye_at=None, hook=True, suckers=True, eye_size=1.0, kind="edge", cls=Bone, **cfg):
    """a chain of n segments growing up local +y from pivot; its front (suckers, eye, the way it curls) is local -z"""
    CFG[tag] = dict(kind=kind, n=n, **cfg)
    prev, piv = parent, pivot
    for i in range(n):
        k = i / max(1, n - 1)
        r = r0 + (r1 - r0) * k
        sb = cls(f"{tag}_s{i}", piv, prev, rest if i == 0 else (0, 0, 0))
        if ROUND:
            rn = r0 + (r1 - r0) * min(1.0, (i + 1) / max(1, n - 1))
            rp.taper(sb, (0, 0, 0), r * 1.04, (r + rn) / 2, seglen + 0.6, SKIN if i % 2 else SKIN2, steps=3, tex="cloth")
            rp.octo(sb, (-r - 0.8, seglen * 0.1, -r - 0.8), (r + 0.8, seglen * 0.1 + max(1.0, r * 0.22), r + 0.8), RIDGE, tex="metal")
            sb.box((-r * 0.62, 1, -r - 0.25), (r * 0.62, seglen - 1, -r + 0.4), BELLY)       # underside, tucked in
            if i % 3 == 1 and r > 2.5:                                                     # a few lumps: it grew, it wasn't built
                rp.blob(sb, (r * 0.62, seglen * 0.55, r * 0.3), r * 0.42, r * 0.5, r * 0.42, SKIN2, slices=3, tex="cloth")
        else:
            sb.box((-r, 0, -r), (r, seglen + 0.6, r), SKIN if i % 2 else SKIN2, tex="cloth")
            sb.box((-r - 0.9, seglen * 0.1, -r - 0.9), (r + 0.9, seglen * 0.1 + max(1.0, r * 0.22), r + 0.9), RIDGE, tex="metal")
            sb.box((-r * 0.75, 1, -r - 0.35), (r * 0.75, seglen - 1, -r + 0.2), BELLY)            # pale-dark underside
        if suckers and i >= n // 4 and r > 2:
            for sx in ((-r * 0.4, r * 0.4) if r > 4 else (0,)):
                if ROUND: rp.octo(sb, (sx - 0.8, seglen * 0.45, -r - 0.9), (sx + 0.8, seglen * 0.45 + 1.6, -r - 0.1), GLOW, axis="z", glow=True)
                else: sb.box((sx - 0.7, seglen * 0.5, -r - 0.8), (sx + 0.7, seglen * 0.5 + 1.4, -r - 0.2), GLOW, glow=True)
        if i % 2 == 0 and r > 3:                                                           # spines down its back
            if ROUND: rp.taper(sb, (0, seglen * 0.35, r * 0.85), 0.8, 0.15, r * 0.75, OBS2, steps=3, axis="z", tex="metal")
            else: sb.box((-0.6, seglen * 0.3, r), (0.6, seglen * 0.3 + 1.2, r + r * 0.5), OBS2, tex="metal")
        if eye_at is not None and i == eye_at:
            e = r * 0.85 * eye_size
            sb.box((-e - 0.6, seglen * 0.5 - e * 0.65 - 0.6, -r - 1.3), (e + 0.6, seglen * 0.5 + e * 0.65 + 0.6, -r - 0.4), OBS2, tex="metal")
            sb.box((-e, seglen * 0.5 - e * 0.6, -r - 1.6), (e, seglen * 0.5 + e * 0.6, -r - 1.2), SCLERA, glow=True)
            sb.box((-e * 0.5, seglen * 0.5 - e * 0.5, -r - 1.9), (e * 0.5, seglen * 0.5 + e * 0.5, -r - 1.5), IRIS, glow=True)
            sb.box((-e * 0.15, seglen * 0.5 - e * 0.45, -r - 2.1), (e * 0.15, seglen * 0.5 + e * 0.45, -r - 1.8), CORE, tex="core")
        prev, piv = sb, (0, seglen, 0)
    if hook:                                                                               # a hooked claw at the tip
        hb = cls(f"{tag}_hook", piv, prev, (-50, 0, 0))
        hr = max(1.0, r1 * 1.1)
        h2 = cls(f"{tag}_hook2", (0, 6, 0), hb, (-60, 0, 0))
        if ROUND:                                                                          # a claw that narrows to a point
            rp.taper(hb, (0, 0, 0), hr, hr * 0.75, 6.2, TOOTH, steps=2, tex="metal")
            rp.taper(h2, (0, 0, 0), hr * 0.72, 0.25, 7, TOOTH, steps=3, tex="metal")
            h2.box((-0.3, 6.4, -0.3), (0.3, 7.6, 0.3), WHITE, glow=True)
        else:
            hb.box((-hr, 0, -hr), (hr, 6, hr), TOOTH, tex="metal")
            h2.box((-hr * 0.7, 0, -hr * 0.7), (hr * 0.7, 6, hr * 0.7), TOOTH, tex="metal")
            h2.box((-0.4, 5.5, -0.4), (0.4, 7, 0.4), WHITE, glow=True)
    return prev


def player(root, name, x, z, yaw=0):
    p = Bone(name, (x, 0, z), root, (0, yaw, 0))
    for frm, to in [((-4, 0, -2), (4, 24, 2)), ((-4, 24, -4), (4, 32, 4)), ((-8, 12, -2), (-4, 24, 2)), ((4, 12, -2), (8, 24, 2))]:
        p.box(frm, to, PLAYER)


def arena(root, cracked=False):
    n = 32
    half = R_ARENA * math.tan(math.pi / n) + 1
    for k in range(n):                                       # the floor disc: wedge slabs round the centre
        w = Bone(f"floor{k}", (0, 0, 0), root, (0, k * 360 / n, 0))
        w.box((-half, -14, -R_ARENA), (half, 0, 0), OBS if k % 2 else OBS2, tex="metal")
        w.box((-half, -0.2, -R_ARENA - 2), (half, 1.0, -R_ARENA + 3), GLOW, glow=True)                 # glowing rim
        w.box((-half * 0.46, 0, -R_ARENA * 0.47), (half * 0.46, 0.5, -R_ARENA * 0.45), (150, 110, 190), tex="metal")   # inner ring
        if k % 4 == 0:                                                                             # spokes
            w.box((-1, 0, -R_ARENA + 3), (1, 0.4, -40), (130, 100, 170), tex="metal")
        w.box((-half * 0.8, -30, -R_ARENA + 10), (half * 0.8, -14, -R_ARENA * 0.5), OBS)               # its rough underside
    if cracked:                                                                                    # torn open in the middle
        for k in range(12):
            c = Bone(f"crack{k}", (0, 0, 0), root, (0, k * 30 + 7, 0))
            c.box((-6, 0, -60 - (k % 3) * 14), (6, 0.8, -34), CORE, tex="core")
            c.box((-1.2, 0.8, -66 - (k % 3) * 14), (1.2, 1.4, -34), GLOW, glow=True)
    else:
        c = Bone("heart", (0, 0, 0), root)
        c.box((-14, 0, -14), (14, 0.8, 14), CORE, tex="core")


def telegraph(root, tag, ang, rad, length, width):
    t = Bone(f"{tag}_tele", (math.sin(math.radians(ang)) * rad, 0, math.cos(math.radians(ang)) * rad), root, (0, ang, 0))
    t.box((-width / 2, 1.2, -length), (width / 2, 1.8, -8), GLOW, glow=True, alpha=0.35)


# ---------------- the scenes ----------------
def phase1():
    CFG.clear(); STATE["phase"] = 1
    root = Bone("root", (0, 0, 0))
    arena(root)
    for k in range(8):
        ang = k * 45 + 22.5                                   # bases just past the rim, rising out of the void
        rad = R_ARENA + 22
        px, pz = math.sin(math.radians(ang)) * rad, math.cos(math.radians(ang)) * rad
        tentacle(root, f"e{k}", (px, -40, pz), (0, ang, 0), 14, 15, 2.6, 13, eye_at=10, ph=k * 1.7,
                 slam=(0.08 + 0.5 * (k % 2), 0.42) if k in (0, 3, 5) else None)
        if k in (0, 3, 5): telegraph(root, f"e{k}", ang, R_ARENA - 4, 150, 34)
    player(root, "p1", 60, -40, 200); player(root, "p2", -120, 90, 30); player(root, "p3", 150, 170, 140)
    return root


def slam_scene():
    CFG.clear(); STATE["phase"] = 1
    root = Bone("root", (0, 0, 0))
    arena(root)
    tentacle(root, "e0", (0, -40, R_ARENA + 22), (0, 0, 0), 14, 15, 2.6, 13, eye_at=10, ph=0, slam=(0.0, 1.0))
    telegraph(root, "e0", 0, R_ARENA - 4, 150, 34)
    player(root, "p1", 10, R_ARENA - 110, 180)
    return root


def unmade_body(root):
    """the Unmade itself: a ridged trunk out of the arena's heart, the head, its faces, its arms"""
    top = tentacle(root, "m", (0, -30, 0), (0, 0, 0), 7, 22, 17, 17, hook=False, suckers=False, kind="main", cls=SB)
    head = SB("head", (0, 17, 0), top)
    if ROUND:
        # a rounded, egg-shaped head, flat enough in front to carry the eye, with a domed and lumpy crown
        rp.blob(head, (0, 27, 2), 28, 31, 26, SKIN2, slices=14, p=2.0, alt=SKIN, tex="cloth")     # an egg, not a crate
        rp.blob(head, (0, 57, 6), 20, 11, 17, SKIN, slices=5, tex="cloth")                       # the crown's dome
        rp.blob(head, (0, 46, -16), 20, 5, 7, SKIN, slices=4, axis="x", tex="cloth")              # a heavy brow over the eye
        for sx in (-1, 1):
            rp.blob(head, (sx * 19, 16, -15), 8, 6, 8, SKIN, slices=4, tex="cloth")               # cheek folds beside the maw
            rp.blob(head, (sx * 24, 40, -6), 6, 9, 9, SKIN2, slices=4, tex="cloth")               # temples
            for j in range(3):                                                               # glowing veins crawling back from the eye
                y = 22 + j * 7; z0 = -20 + j * 2
                head.box((sx * (20 + j * 2) - 0.5, y, z0), (sx * (20 + j * 2) + 0.5, y + 0.8, z0 + 14), GLOW, glow=True)
        for x, y, z, r in [(-22, 32, 12, 6), (24, 20, 12, 5), (-17, 52, 14, 5), (19, 48, 6, 4), (0, 62, 16, 7), (12, 6, 18, 5), (-14, 4, 16, 4), (0, 34, 26, 8)]:
            rp.blob(head, (x, y, z), r, r, r, SKIN, slices=3, tex="cloth")
    else:
        head.box((-27, 0, -22), (27, 48, 24), SKIN2, tex="cloth")
        head.box((-24, 48, -18), (24, 56, 20), SKIN, tex="cloth")
        for y in (8, 22, 38):                                                              # ridges ringing the head
            head.box((-28.2, y, -23.2), (28.2, y + 2.2, 25.2), RIDGE, tex="metal")
        # a lumpy, tapering skull over the head block
        for j, (w_, d_) in enumerate([(25, 21), (22, 19), (17, 15), (11, 10)]):
            head.box((-w_, 56 + j * 5, -d_ + 2), (w_, 61 + j * 5, d_ + 2), SKIN2 if j % 2 else SKIN, tex="cloth")
        for x, y, z, r in [(-26, 30, 6, 6), (27, 18, 10, 5), (-20, 52, 14, 5), (22, 46, -6, 4), (0, 60, 18, 7)]:
            head.box((x - r, y - r, z - r), (x + r, y + r, z + r), SKIN, tex="cloth")
    # the great eye: a lens of lid rows, a round glowing iris, a black-hole slit
    for j in range(13):
        yy = 17 + j * 2
        hw = 17 * math.sqrt(max(0.0, 1 - ((yy + 1 - 30) / 13.5) ** 2))
        if hw < 1: continue
        head.box((-hw - 2, yy, -23.6), (hw + 2, yy + 2, -22), OBS, tex="metal")
        head.box((-hw, yy, -24.4), (hw, yy + 2, -23.4), SCLERA, glow=True)
    eye = SB("eye", (0, 30, -24.4), head)
    for j in range(8):
        yy = -8 + j * 2
        hw = 8 * math.sqrt(max(0.0, 1 - ((yy + 1) / 8.2) ** 2))
        eye.box((-hw, yy, -0.8), (hw, yy + 2, 0), IRIS, glow=True)
        hw2 = hw * 0.62
        if hw2 > 0.5: eye.box((-hw2, yy, -1.2), (hw2, yy + 2, -0.6), (150, 70, 230), glow=True)
    eye.box((-1.6, -7.5, -1.6), (1.6, 7.5, -1.0), CORE, tex="core")
    eye.box((3, 3, -1.7), (5, 5, -1.4), WHITE, glow=True)
    lid = SB("lid", (0, 43, -23), head)
    lid.box((-19, -3, -2.6), (19, 1.5, 1), SKIN, tex="cloth")
    head.box((-19, 14.5, -25.6), (19, 17.5, -21), SKIN, tex="cloth")                       # lower lid
    # lesser eyes scattered round the head
    for k, (x, y, z, s) in enumerate([(-21, 40, -22.4, 3), (20, 44, -22.4, 2.6), (-23, 12, -22.4, 2.2), (22, 14, -22.4, 2.8),
                                      (-27.6, 30, -6, 3), (27.6, 26, 0, 3), (-10, 50, -18.6, 2), (11, 51, -18.6, 2.4)]):
        side = abs(x) > 27
        eb = SB(f"leye{k}", (x, y, z), head, (0, 90 if (side and x > 0) else -90 if side else 0, 0))
        eb.box((-s - 0.6, -s * 0.7 - 0.6, -0.9), (s + 0.6, s * 0.7 + 0.6, 0.4), OBS, tex="metal")
        eb.box((-s, -s * 0.6, -1.3), (s, s * 0.6, -0.7), IRIS, glow=True)
        eb.box((-s * 0.25, -s * 0.55, -1.6), (s * 0.25, s * 0.55, -1.1), CORE, tex="core")
    # the maw beneath: a toothed vertical split down the trunk's top
    head.box((-10, -14, -23.6), (10, 13, -21), OBS, tex="metal")
    maw = SB("maw", (0, 0, -23.6), head)
    maw.box((-6.5, -12, -0.8), (6.5, 11, 0.2), CORE, tex="core")
    for j in range(7):
        y = -11 + j * 3.4
        maw.box((-6.5, y, -1.6), (-3.6, y + 1.4, -0.6), TOOTH, tex="metal")
        maw.box((3.6, y + 1.6, -1.6), (6.5, y + 3.0, -0.6), TOOTH, tex="metal")
    # a beard of tentacles hanging from under the maw, a crown of them curling up from the head
    for k in range(6):
        x = (k - 2.5) * 6.2
        tentacle(head, f"b{k}", (x, -12, -19 + abs(k - 2.5) * 2), (-150, (k - 2.5) * 8, 0), 7, 3.4, 1.0, 7, hook=False, suckers=True, kind="beard", ph=k * 1.1, cls=SB)
    for k in range(7):
        a = k / 7 * 2 * math.pi
        tentacle(head, f"c{k}", (math.sin(a) * 18, 54, 1 + math.cos(a) * 16), (math.degrees(math.cos(a)) * 0.5 + 20 * math.cos(a), 0, -25 * math.sin(a)),
                 7, 4.2, 1.2, 8, hook=True, suckers=False, kind="crown", ph=k * 0.9, cls=SB)
    for k in range(7):                                                                     # a writhing mass round its base
        a = k / 7 * 2 * math.pi + 0.3
        tentacle(root, f"w{k}", (math.sin(a) * 30, -6, math.cos(a) * 30), (-30 * math.cos(a) * 0 + 0, math.degrees(a) + 180, 0), 7, 5, 1.2, 7,
                 hook=True, suckers=True, kind="crown", ph=k * 1.3, cls=SB)
    # the two arms: they rise either side of the trunk, sweep and grab, and grow back
    for s in (-1, 1):
        tentacle(root, f"a{'l' if s < 0 else 'r'}", (s * 62, -20, -10), (0, s * -15, s * 18), 14, 9, 2, 11.5, eye_at=11, eye_size=1.3, kind="arm", side=s, cls=SB)


def phase2(arms=True):
    CFG.clear(); STATE["phase"] = 2
    root = Bone("root", (0, 0, 0))
    arena(root, cracked=True)
    SB.k = 1.7
    unmade_body(root)
    player(root, "p1", 40, -150, 0); player(root, "p2", -110, -120, 330); player(root, "p3", 130, -60, 60)
    return root


def closeup():
    CFG.clear(); STATE["phase"] = 2
    root = Bone("root", (0, 0, 0))
    SB.k = 1.0
    unmade_body(root)
    return root


# ---------------- animation ----------------
def slam_pose(i, n, s, idle):
    """(rx, rz) for segment i at slam progress s: rear back, crash forward, lie there (open to hits), rise"""
    rear = (28 if i == 0 else 11, 0)
    smash = (-82 if i == 0 else (-1.5 if i < n - 3 else -9), 0)
    if s < 0.4:  a, b, k = idle, rear, ease(s / 0.4)
    elif s < 0.5: a, b, k = rear, smash, ease((s - 0.4) / 0.1)
    elif s < 0.8: a, b, k = smash, smash, 0
    else:        a, b, k = smash, idle, ease((s - 0.8) / 0.2)
    return a[0] + (b[0] - a[0]) * k, a[1] + (b[1] - a[1]) * k


def anim(name, t):
    w = 2 * math.pi * t
    if name.endswith("_tele"):
        tag = name[:-5]; c = CFG.get(tag, {}); sl = c.get("slam")
        if not sl: return (0, 0, 0), (0, 999, 0)
        s = ((t - sl[0]) % 1) / sl[1]
        return (0, 0, 0), (0, 0 if s < 0.5 else 999, 0)
    if "_s" in name or name.endswith("_hook") or name.endswith("_hook2"):
        tag = name.split("_")[0]; c = CFG.get(tag)
        if not c: return (0, 0, 0), (0, 0, 0)
        if name.endswith("_hook") or name.endswith("_hook2"):
            return (-10 * math.sin(w * 2 + c.get("ph", 0)), 0, 0), (0, 0, 0)
        i = int(name.split("_s")[1]); n = c["n"]; ph = c.get("ph", 0)
        kind = c["kind"]
        if kind == "edge":
            idle = (-5 if i == 0 else -2.2 - 3 * math.sin(w + ph + i * 0.45) + (6 if i > 10 else 0) * -1, 0)
            rz = 6 * math.sin(w + ph * 0.7 + i * 0.35)
            sl = c.get("slam")
            if sl:
                s = ((t - sl[0]) % 1) / sl[1]
                if s <= 1:
                    rx, rzz = slam_pose(i, n, s, idle)
                    return (rx, 0, rz * (1 - min(1, s * 3)) if s < 0.8 else rz * ease((s - 0.8) / 0.2)), (0, 0, 0)
            return (idle[0], 0, rz), (0, 0, 0)
        if kind == "main":
            return (2.5 * math.sin(w + i * 0.5), 0, 2 * math.sin(w * 1 + i * 0.4 + 1)), (0, 0, 0)
        if kind == "arm":
            sd = c["side"]
            sweep = math.sin(w + (0 if sd > 0 else math.pi))
            if i == 0: return (-10 + 12 * sweep, 25 * sweep * sd, sd * 8), (0, 0, 0)
            return (-6 - 6 * math.sin(w * 2 + i * 0.5 + sd), 0, sd * 4 * math.sin(w + i * 0.4)), (0, 0, 0)
        if kind == "beard":
            return (8 * math.sin(w * 2 + ph + i * 0.7), 0, 10 * math.sin(w + ph + i * 0.5)), (0, 0, 0)
        if kind == "crown":
            return (10 + 10 * math.sin(w * 2 + ph + i * 0.6), 0, 8 * math.sin(w + ph + i)), (0, 0, 0)
    if name == "head": return (-4 + 4 * math.sin(w), 14 * math.sin(w), 3 * math.sin(w * 2)), (0, 0, 0)
    if name == "eye": return (0, 0, 0), (4 * math.sin(w * 2), 2 * math.sin(w * 3), 0)
    if name == "lid":
        bl = (t * 3) % 1
        return (0, 0, 0), (0, -16 if 0.92 < bl < 0.97 else 0, 0)
    if name == "maw":
        return (0, 0, 0), (0, 0, -0.6 * (0.5 + 0.5 * math.sin(w * 2)))
    if name.startswith("leye"):
        k = int(name[4:]); return (0, 0, 0), (0.6 * math.sin(w * 3 + k), 0.4 * math.sin(w * 2 + k), 0)
    return (0, 0, 0), (0, 0, 0)


def use(builder, *a):
    mm.ROOT = builder(*a)
    mm.anim = lambda name, t, wink_on: anim(name, t)


def label(im, text):
    d = ImageDraw.Draw(im); d.rectangle([0, 0, im.width, 22], fill=(8, 6, 16)); d.text((10, 6), text, fill=mm.LBL)
    return im


if __name__ == "__main__":
    quick = "--quick" in sys.argv
    n = 8 if quick else 40
    jobs = [
        ("unmade_phase1", phase1, "Phase 1: eight tentacles rise past the rim and slam down (glow = where one will land)",
         lambda t: (20 + 50 * t, 26, 1.05, (900, 600), (0, 60, 20))),
        ("unmade_slam", slam_scene, "One tentacle: rear back (its strip glows), crash down, lie there open to hits, rise",
         lambda t: (62, 14, 1.55, (820, 520), (0, 70, R_ARENA - 70))),
        ("unmade_phase2", phase2, "Phase 2: the Unmade bursts up through the arena; its two arms grow back 10 s after dying",
         lambda t: (-20 + 40 * math.sin(2 * math.pi * t), 12, 1.05, (900, 640), (0, 190, -40))),
        ("unmade_closeup", closeup, "Close up: the great eye, lesser eyes, the toothed maw, crown and beard of tentacles",
         lambda t: (25 * math.sin(2 * math.pi * t), 6, 3.0, (620, 680), (0, 160, -10))),
    ]
    sheet = []
    for fname, builder, text, view in jobs:
        use(builder)
        frames = []
        for f in range(n):
            t = f / n
            yaw, pitch, sc, size, centre = view(t)
            frames.append(label(mm.render(t, yaw, pitch, sc, size, centre, particles=False, ground=False, frame=f, bgcol=BG), text))
        frames[0].save(os.path.join(OUT, fname + ".gif"), save_all=True, append_images=frames[1:], duration=85, loop=0)
        sheet.append(frames[int(n * 0.3)])
        print(fname, "ok", flush=True)
    W = 900; H = sum(int(im.height * W / im.width) for im in sheet)
    S = Image.new("RGB", (W, H), BG); y = 0
    for im in sheet:
        im = im.resize((W, int(im.height * W / im.width))); S.paste(im, (0, y)); y += im.height
    S.save(os.path.join(OUT, "unmade_sheet.png"))
