"""Design mock for the Hollow Merchant as a custom GeckoLib entity (Da World: Hollow Void mod).

Builds the model from boxes (1 unit = 1 texel = 1/16 block, y up, he faces -z), animates it and renders:
  previews/merchant/merchant_turntable.gif   idle loop while the view turns around him
  previews/merchant/merchant_sheet.png       front / side / back, with a player for scale
  previews/merchant/merchant_closeup.gif     head and lantern close up (wink, the caged black hole)
"""
import math, os, random, sys
sys.path.insert(0, os.path.expanduser(r"~/AppData/Local/Temp/claude/s/079786613245/scratchpad/pylib"))
import numpy as np
from PIL import Image, ImageDraw, ImageFilter

OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..", "previews", "merchant")
os.makedirs(OUT, exist_ok=True)
FRAMES = 48

# ---------------- palette ----------------
VOID = (6, 4, 12); CLOAK = (46, 36, 64); CLOAK2 = (64, 50, 88); ROBE = (74, 40, 104)
GOLD = (206, 164, 74); GOLDD = (140, 104, 42); EYE = (190, 130, 255); EYEW = (240, 222, 255)
WOOD = (52, 36, 30); WOODL = (74, 52, 40); LEATHER = (60, 40, 34); TEAL = (80, 230, 220)
SIGIL = (170, 90, 255); BONE = (210, 200, 180)


def rotm(rx, ry, rz):
    a, b, c = map(math.radians, (rx, ry, rz))
    X = np.array([[1, 0, 0], [0, math.cos(a), -math.sin(a)], [0, math.sin(a), math.cos(a)]])
    Y = np.array([[math.cos(b), 0, math.sin(b)], [0, 1, 0], [-math.sin(b), 0, math.cos(b)]])
    Z = np.array([[math.cos(c), -math.sin(c), 0], [math.sin(c), math.cos(c), 0], [0, 0, 1]])
    return Z @ Y @ X


class Bone:
    def __init__(self, name, pivot, parent=None, rest=(0, 0, 0)):
        self.name, self.pivot, self.rest, self.boxes, self.kids = name, np.array(pivot, float), rest, [], []
        if parent: parent.kids.append(self)

    def box(self, frm, to, col, glow=False, tex="cloth", alpha=1.0):
        self.boxes.append((np.array(frm, float), np.array(to, float), col, glow, tex, alpha)); return self


# ---------------- the model ----------------
BONES = {}
def build():
    """player proportions: legs 0-12, body 12-24 (8x12x4), head 24-32 (8x8x8), arms 4x12x4; he hovers 3 texels up"""
    root = Bone("root", (0, 0, 0))
    body = Bone("body", (0, 3, 0), root)                         # hover offset is animated
    # legs: player legs, hidden under the robe skirt but they step a little as he drifts
    for side, s in (("l", -1), ("r", 1)):
        lg = Bone("leg_" + side, (s * 2, 12, 0), body)
        lg.box((-2, -12, -2), (2, 0, 2), VOID, tex="void")
    # robe over a player body: torso 8x12x4 inflated, skirt flaring over the legs
    body.box((-4.5, 12, -2.5), (4.5, 24.5, 2.5), CLOAK2)
    body.box((-5, 5, -3), (5, 12.5, 3), CLOAK)
    body.box((-5.6, 0, -3.6), (5.6, 5.5, 3.6), CLOAK)
    body.box((-1.3, 0, -3.75), (1.3, 24.5, -2.4), ROBE)           # under-robe panel down the front
    for x in (-1.9, 1.3):
        body.box((x, 0, -3.9), (x + 0.6, 24.5, -2.4), GOLD, tex="metal")
    body.box((-4.8, 12, -2.8), (4.8, 13.4, 2.8), GOLDD, tex="metal")          # belt at the waist
    body.box((-1.2, 11.6, -3.4), (1.2, 13.8, -2.6), GOLD, tex="metal")
    body.box((-0.6, 12.2, -3.7), (0.6, 13.2, -3.3), SIGIL, glow=True)
    hem = [(-4.6, -3.4), (-1.5, -3.9), (1.5, -3.9), (4.6, -3.4), (-5.4, 0), (5.4, 0),
           (-4.6, 3.4), (-1.5, 3.8), (1.5, 3.8), (4.6, 3.4)]
    for i, (x, z) in enumerate(hem):
        t = Bone("tatter%d" % i, (x, 0.5, z), body)                # tattered hem, sways, dissolves into wisps
        ln = 3 + (i * 7) % 3
        t.box((-1.1, -ln, -0.45), (1.1, 0.5, 0.45), CLOAK if i % 2 else CLOAK2)
        t.box((-0.55, -ln - 2, -0.35), (0.55, -ln, 0.35), VOID, alpha=0.7)
    # mantle over the shoulders, gold edge and clasp
    m = Bone("mantle", (0, 24, 0), body)
    m.box((-8.6, -3.5, -3.2), (8.6, 1, 3.2), CLOAK2)
    m.box((-8.9, -4.1, -3.5), (8.9, -3.1, 3.5), GOLDD, tex="metal")
    m.box((-1.4, -2.6, -3.9), (1.4, 0.6, -3.1), GOLD, tex="metal")
    m.box((-0.7, -1.8, -4.25), (0.7, -0.2, -3.8), SIGIL, glow=True)
    # pedlar's cabinet on his back
    pk = Bone("pack", (0, 22, 2.5), body)
    pk.box((-5, -13, 0), (5, 3, 5), WOOD, tex="wood")
    for y in (-9.5, -5, -0.5):
        pk.box((-4.3, y - 3.2, 5), (4.3, y, 5.4), WOODL, tex="wood")
        pk.box((-0.6, y - 1.9, 5.4), (0.6, y - 1.3, 5.8), GOLD, tex="metal")
    for x in (-5.3, 4.3):
        for y in (-13.3, 2):
            pk.box((x, y, -0.2), (x + 1, y + 1.3, 5.6), GOLD, tex="metal")
    pk.box((-3.6, 3, 0.8), (3.6, 5.4, 4.2), LEATHER)
    pk.box((-4, 3.4, 1.2), (-3.2, 5.1, 3.8), GOLDD, tex="metal")
    pk.box((3.2, 3.4, 1.2), (4, 5.1, 3.8), GOLDD, tex="metal")
    for i, (x, col) in enumerate([(-5.8, TEAL), (-5.8, SIGIL), (5.8, (255, 150, 60))]):
        v = Bone("vial%d" % i, (x, -2 - i * 4, 2.5), pk)
        v.box((-0.15, -2, -0.15), (0.15, 0, 0.15), GOLDD, tex="metal")
        v.box((-0.8, -4.2, -0.8), (0.8, -2, 0.8), col, glow=True, alpha=0.85)
    # head: a player's 8x8x8 head inside a deep pointed hood; the face is void with two eyes
    h = Bone("head", (0, 24.5, 0), body)
    h.box((-4, 0, -4), (4, 8, 4), VOID, tex="void")              # the head itself (seen only as darkness)
    h.box((-5, -0.3, -3.6), (5, 9.6, 5), CLOAK)                  # hood, open at the front
    h.box((-5, 8.4, -5.2), (5, 9.6, -3.6), CLOAK)                # hood brim over the face
    h.box((-3.6, 8.6, -2), (3.6, 11, 4.4), CLOAK2)
    tip = Bone("hood_tip", (0, 10.6, 3), h, rest=(38, 0, 0))
    tip.box((-2, 0, -2.4), (2, 4.6, 1.4), CLOAK)
    tip.box((-1, 4.2, -1.2), (1, 7, 0.8), CLOAK2)
    for side in (-1, 1):                                         # hood sides reach forward past the face
        x0 = -5 if side < 0 else 4
        h.box((x0, -0.3, -5.2), (x0 + 1, 9.6, -3.6), CLOAK)
    h.box((-4, 0.2, -4.15), (4, 8.4, -4.05), VOID, tex="void")   # face plane
    for a, b in [((-5.3, -0.3, -5.6), (-4.2, 9.9, -4.8)), ((4.2, -0.3, -5.6), (5.3, 9.9, -4.8)),
                 ((-5.3, 9.0, -5.6), (5.3, 10.1, -4.8))]:
        h.box(a, b, GOLD, tex="metal")                           # gold rim of the hood
    eyes = Bone("eyes", (0, 4, -4.25), h)
    eyes.box((-2.6, 0, -0.2), (-1.2, 1.1, 0.1), EYEW, glow=True)
    eyes.box((-2.6, -0.7, -0.2), (-1.2, 0, 0.1), EYE, glow=True)
    eR = Bone("eye_r", (1.9, 0, 0), eyes)                        # the winking eye
    eR.box((-0.7, 0, -0.2), (0.7, 1.1, 0.1), EYEW, glow=True)
    eR.box((-0.7, -0.7, -0.2), (0.7, 0, 0.1), EYE, glow=True)
    wink = Bone("eye_wink", (1.9, 0, 0), eyes)
    wink.box((-1.0, 0, -0.2), (-0.2, 0.5, 0.1), EYEW, glow=True)
    wink.box((-0.4, 0.4, -0.2), (0.4, 0.9, 0.1), EYEW, glow=True)
    wink.box((0.2, 0, -0.2), (1.0, 0.5, 0.1), EYEW, glow=True)
    # player arms (4x12x4) in long sleeves with gold cuffs; void hands, violet fingertips
    for side, s in (("l", -1), ("r", 1)):
        a = BONES["arm_" + side] = Bone("arm_" + side, (s * 6, 22, 0), body, rest=(25 if s < 0 else 40, 0, s * 8))
        a.box((-2.4, -9, -2.4), (2.4, 2.4, 2.4), CLOAK2)
        a.box((-2.9, -11.2, -2.9), (2.9, -8.8, 2.9), CLOAK)
        a.box((-2.7, -9.4, -2.7), (2.7, -8.5, 2.7), GOLD, tex="metal")
        a.box((-2, -12, -2), (2, -9, 2), VOID, tex="void")       # the player arm's hand end
        a.box((-1.8, -12.7, -2.1), (1.8, -12, -1.5), SIGIL, glow=True)
    st = Bone("staff", (0, -11.6, 0), BONES["arm_r"], rest=(-40, 0, -8))
    st.box((-0.6, -15, -0.6), (0.6, 20, 0.6), WOOD, tex="wood")
    st.box((-0.9, -1, -0.9), (0.9, 1, 0.9), GOLD, tex="metal")
    st.box((-0.9, 11, -0.9), (0.9, 12.5, 0.9), GOLD, tex="metal")
    for (a, b) in [((-0.6, 20, -0.6), (0.6, 22.2, 0.6)), ((-0.6, 21.4, -0.6), (3.4, 22.6, 0.6)),
                   ((2.6, 19.6, -0.6), (3.8, 22.6, 0.6))]:
        st.box(a, b, GOLDD, tex="metal")
    lan = Bone("lantern", (3.2, 19.8, 0), st)
    lan.box((-0.2, -3, -0.2), (0.2, 0, 0.2), GOLDD, tex="metal")
    for dx in (-2, 1.6):
        for dz in (-2, 1.6):
            lan.box((dx, -9, dz), (dx + 0.4, -3, dz + 0.4), GOLD, tex="metal")
    lan.box((-2.4, -3.6, -2.4), (2.4, -2.8, 2.4), GOLD, tex="metal")
    lan.box((-2.4, -9.6, -2.4), (2.4, -8.8, 2.4), GOLD, tex="metal")
    lan.box((-1.0, -7.0, -1.0), (1.0, -5.0, 1.0), (2, 1, 4), tex="core")
    ring = Bone("lantern_ring", (0, -6, 0), lan, rest=(70, 0, 0))
    for i in range(10):
        ang = i / 10 * 2 * math.pi
        x, z = math.cos(ang) * 1.9, math.sin(ang) * 1.9
        ring.box((x - 0.25, -0.1, z - 0.25), (x + 0.25, 0.1, z + 0.25), EYEW, glow=True)
    for i in range(3):
        c = Bone("sigil%d" % i, (0, 15, 0), root)
        c.box((-1.3, -1.3, -0.25), (1.3, 1.3, 0.25), SIGIL, glow=True, tex="sigil")
        c.box((-0.6, -0.6, -0.4), (0.6, 0.6, 0.4), EYEW, glow=True)
    return root


def anim(name, t, wink_on):
    """bone -> (rotation deg, offset) at loop phase t in 0..1"""
    w = 2 * math.pi * t
    if name == "body": return (0, 0, 0), (0, 1.6 * math.sin(w), 0)
    if name.startswith("leg_"):
        s = 1 if name[-1] == "l" else -1; return (10 * s * math.sin(w), 0, 0), (0, 0, 0)
    if name.startswith("tatter"):
        i = int(name[6:]); return (12 * math.sin(w * 2 + i * 1.3), 0, 6 * math.sin(w + i)), (0, 0, 0)
    if name == "head": return (4 * math.sin(w), 14 * math.sin(w + 0.6), 3 * math.sin(w * 2)), (0, 0, 0)
    if name == "eye_r": return (0, 0, 0), (0, 0 if not wink_on else 999, 0)
    if name == "eye_wink": return (0, 0, 0), (0, 999 if not wink_on else 0, 0)
    if name == "arm_l": return (6 * math.sin(w + 1), 0, 3 * math.sin(w)), (0, 0, 0)
    if name == "lantern": return (8 * math.sin(w + 0.4), 0, 10 * math.sin(w * 2)), (0, 0, 0)
    if name == "lantern_ring": return (0, 360 * t * 2, 0), (0, 0, 0)
    if name.startswith("vial"):
        i = int(name[4:]); return (14 * math.sin(w * 2 + i * 2), 0, 10 * math.sin(w * 2 + i)), (0, 0, 0)
    if name == "mantle": return (0, 0, 0), (0, 0.3 * math.sin(w * 2), 0)
    if name.startswith("sigil"):
        i = int(name[5:]); a = w + i * 2 * math.pi / 3
        return (0, -math.degrees(a) + 90, 0), (math.cos(a) * 11, 2.5 * math.sin(2 * a) + 1.6 * math.sin(w), math.sin(a) * 11)
    return (0, 0, 0), (0, 0, 0)


def world_boxes(root, t, wink_on):
    """boxes are in their bone's frame (origin at the bone's pivot); child pivots are in the parent's frame"""
    out = []
    def walk(k, M, T):
        r, off = anim(k.name, t, wink_on)
        P = M @ (k.pivot + np.array(off)) + T
        Mk = M @ rotm(*(np.array(k.rest) + np.array(r)))
        for frm, to, col, glow, tex, al in k.boxes:
            out.append((frm, to, Mk, P, col, glow, tex, al, k.name))
        for g in k.kids: walk(g, Mk, P)
    for k in root.kids: walk(k, np.eye(3), np.zeros(3))
    return out


def hsh(a, b, c):
    v = np.sin(a * 12.9898 + b * 78.233 + c * 37.719) * 43758.5453
    return v - np.floor(v)


FACES = [((0, 1, 3, 2), (-1, 0, 0)), ((4, 6, 7, 5), (1, 0, 0)), ((0, 4, 5, 1), (0, -1, 0)),
         ((2, 3, 7, 6), (0, 1, 0)), ((0, 2, 6, 4), (0, 0, -1)), ((1, 5, 7, 3), (0, 0, 1))]


def render(t, yaw, pitch, scale, size, centre, wink_on=False, particles=True, ground=True, player=False, frame=0, bgcol=None):
    W, H = size
    zb = np.full((H, W), -1e9); col = np.zeros((H, W, 3)); glw = np.zeros((H, W, 3))
    V = rotm(-pitch, 0, 0) @ rotm(0, yaw, 0)
    c = np.array(centre, float)
    def cam(p):
        q = V @ (p - c); return np.array([W / 2 + q[0] * scale, H / 2 - q[1] * scale, -q[2]])
    light = V @ np.array([-0.45, 0.8, -0.4]); light /= np.linalg.norm(light)
    boxes = world_boxes(ROOT, t, wink_on)
    if player:                                   # a plain player silhouette for scale, 32 texels tall
        for frm, to in [((-4, 0, -2), (4, 24, 2)), ((-4, 24, -4), (4, 32, 4)), ((-8, 12, -2), (-4, 24, 2)), ((4, 12, -2), (8, 24, 2))]:
            boxes.append((np.array(frm, float), np.array(to, float), np.eye(3), np.array([-22, 0, 0.0]), (70, 90, 120), False, "cloth", 1.0, "player"))
    for frm, to, M, T, colr, glow, tex, al, bn in boxes:
        corners = np.array([[x, y, z] for x in (frm[0], to[0]) for y in (frm[1], to[1]) for z in (frm[2], to[2])])
        wpts = (M @ corners.T).T + T
        if wpts[:, 1].min() > 500: continue      # hidden bones
        P = np.array([cam(p) for p in wpts])
        dims = to - frm
        for idx, n in FACES:
            nw = V @ (M @ np.array(n, float))
            if nw[2] > 0.02: continue            # faces away
            shade = 1.0 if glow else 0.62 + 0.5 * max(0.0, float(np.dot(nw * np.array([1, 1, 1]), light)))
            p0, p1, p2, p3 = P[idx[0]], P[idx[1]], P[idx[3]], P[idx[2]]
            ax, ay = p1[0] - p0[0], p1[1] - p0[1]; bx, by = p2[0] - p0[0], p2[1] - p0[1]
            det = ax * by - ay * bx
            if abs(det) < 1e-6: continue
            xs = [p0[0], p1[0], p2[0], p3[0]]; ys = [p0[1], p1[1], p2[1], p3[1]]
            x0, x1 = max(0, int(min(xs))), min(W, int(max(xs)) + 1); y0, y1 = max(0, int(min(ys))), min(H, int(max(ys)) + 1)
            if x0 >= x1 or y0 >= y1: continue
            gx, gy = np.meshgrid(np.arange(x0, x1) + .5, np.arange(y0, y1) + .5)
            rx, ry = gx - p0[0], gy - p0[1]
            u = (rx * by - ry * bx) / det; v = (ax * ry - ay * rx) / det
            inside = (u >= -0.002) & (u <= 1.002) & (v >= -0.002) & (v <= 1.002)
            if not inside.any(): continue
            dep = p0[2] + u * (p1[2] - p0[2]) + v * (p2[2] - p0[2])
            iy, ix = np.nonzero(inside); uu, vv, dd = u[inside], v[inside], dep[inside]
            # texel noise: the face's own texel grid
            lu = np.linalg.norm(corners[idx[1]] - corners[idx[0]]); lv = np.linalg.norm(corners[idx[3]] - corners[idx[0]])
            tu = np.floor(uu * max(1, lu)); tv = np.floor(vv * max(1, lv))
            nz = hsh(tu + frm[0] * 3, tv + frm[1] * 5, n[0] * 7 + n[1] * 11 + n[2] * 13 + frm[2])
            base = np.array(colr, float)
            if tex == "cloth": k = 0.86 + 0.24 * nz
            elif tex == "metal": k = 0.8 + 0.4 * (nz > 0.5) * nz + 0.15 * ((tu + tv) % 3 == 0)
            elif tex == "wood": k = 0.8 + 0.25 * ((tv + (nz > 0.7)) % 2) + 0.1 * nz
            elif tex == "void":
                k = np.ones_like(nz); star = (hsh(tu, tv, frame // 3 + frm[1]) > 0.93)
                base = np.tile(base, (len(nz), 1)); base[star] = (60, 30, 110)
            elif tex == "core": k = np.zeros_like(nz) + 0.3
            elif tex == "sigil": k = 0.75 + 0.35 * nz
            else: k = np.ones_like(nz)
            rgb = (base if base.ndim == 2 else np.tile(base, (len(nz), 1))) * (k[:, None] if tex != "void" else 1)
            if tex != "void": rgb = rgb * shade
            Y, X = iy + y0, ix + x0
            front = dd > zb[Y, X]
            if al >= 0.99:
                zb[Y[front], X[front]] = dd[front]; col[Y[front], X[front]] = rgb[front]
            else:
                col[Y[front], X[front]] = col[Y[front], X[front]] * (1 - al) + rgb[front] * al
            if glow: glw[Y[front], X[front]] += rgb[front] * 0.55
    bg = zb < -1e8
    yy = np.arange(H)[:, None] / H
    sky = np.stack([14 + 8 * yy, 10 + 6 * yy, 22 + 12 * yy], -1) * np.ones((H, W, 1))
    col[bg] = sky[bg] if bgcol is None else np.array(bgcol, float)
    base = Image.fromarray(np.clip(col, 0, 255).astype(np.uint8), "RGB").convert("RGBA")
    glow = Image.fromarray(np.clip(glw, 0, 255).astype(np.uint8), "RGB").convert("RGBA")
    pb, pg = ImageDraw.Draw(base), ImageDraw.Draw(glow)
    if ground:                                   # the dark pool he hovers over
        g0 = cam(np.array([0, 0, 0.0]))
        rr = 13 * scale
        for i in range(8, 0, -1):
            a = int(18 + 10 * (8 - i))
            pb.ellipse([g0[0] - rr * i / 8, g0[1] - rr * i / 8 * abs(math.sin(math.radians(pitch))) - 1,
                        g0[0] + rr * i / 8, g0[1] + rr * i / 8 * abs(math.sin(math.radians(pitch))) + 1],
                       fill=(4, 2, 8, a))
    if particles:
        rnd = random.Random(7)
        hov = 1.6 * math.sin(2 * math.pi * t)
        for k in range(36):                      # wisps drifting off the hem, falling and fading
            ph = (t * 2 + rnd.random()) % 1
            ang = rnd.random() * 2 * math.pi; r0 = 4 + rnd.random() * 3
            p = np.array([math.cos(ang) * (r0 + ph * 3), max(0.3, 3 + hov - 3 - ph * 3) + math.sin(ph * 9 + k) * 0.6, math.sin(ang) * (r0 + ph * 3)])
            sx, sy, _ = cam(p); sz = scale * (0.55 - 0.35 * ph)
            cc = rnd.choice([(120, 60, 200), (60, 30, 110), (190, 130, 255), (20, 10, 30)])
            a = int(170 * (1 - ph) ** 1.5)
            pb.rectangle([sx - sz / 2, sy - sz / 2, sx + sz / 2, sy + sz / 2], fill=cc + (a,))
            if cc[0] > 100: pg.rectangle([sx - sz / 2, sy - sz / 2, sx + sz / 2, sy + sz / 2], fill=tuple(int(ch * a / 400) for ch in cc) + (255,))
        lantern = [b for b in world_boxes(ROOT, t, wink_on) if b[8] == "lantern" and b[6] == "core"][0]
        lc = lantern[2] @ ((lantern[0] + lantern[1]) / 2) + lantern[3]
        for k in range(26):                      # portal specks pulled into the caged hole
            ph = (t * 3 + rnd.random()) % 1
            d = np.array([rnd.uniform(-1, 1), rnd.uniform(-1, 1), rnd.uniform(-1, 1)]); d /= np.linalg.norm(d)
            p = lc + d * (5 * (1 - ph) + 0.6)
            sx, sy, _ = cam(p); sz = scale * 0.45
            pb.rectangle([sx - sz / 2, sy - sz / 2, sx + sz / 2, sy + sz / 2], fill=(200, 150, 255, int(255 * ph)))
            pg.rectangle([sx - sz / 2, sy - sz / 2, sx + sz / 2, sy + sz / 2], fill=(110, 60, 180, 255))
    out = np.asarray(base.convert("RGB"), float)
    for rad, kk in ((scale * 2.2, 0.9), (scale * 0.6, 0.5)):
        out += np.asarray(glow.filter(ImageFilter.GaussianBlur(rad)).convert("RGB"), float) * kk
    return Image.fromarray(np.clip(out, 0, 255).astype(np.uint8), "RGB")


ROOT = build()
LBL = (224, 190, 255)

if __name__ == "__main__":
    quick = "--quick" in sys.argv
    # turntable
    frames = []
    n = 12 if quick else FRAMES
    for f in range(n):
        t = f / n
        wink = 30 <= f * FRAMES // n <= 35
        im = render(t, 30 + 360 * t, 10, 7.2, (420, 460), (0, 20, 0), wink_on=wink, frame=f)
        d = ImageDraw.Draw(im); d.text((10, 8), "The Hollow Merchant - idle (view turns around him)", fill=LBL)
        frames.append(im)
    frames[0].save(os.path.join(OUT, "merchant_turntable.gif"), save_all=True, append_images=frames[1:], duration=80, loop=0)
    # sheet
    sheet = Image.new("RGB", (1260, 520), (12, 10, 16)); d = ImageDraw.Draw(sheet)
    for i, (yaw, lab) in enumerate([(0, "front"), (90, "side"), (180, "back")]):
        im = render(0.15, yaw, 6, 7.0, (420, 480), (-6 if i == 0 else 0, 20, 0), player=(i == 0), frame=3)
        sheet.paste(im, (i * 420, 36)); d.text((i * 420 + 14, 12), lab + (" (a player beside him for scale)" if i == 0 else ""), fill=LBL)
    sheet.save(os.path.join(OUT, "merchant_sheet.png"))
    # close-up: head + lantern, with the wink
    cl = []
    for f in range(12 if quick else 32):
        t = f / (12 if quick else 32)
        im = render(t, 22, 8, 15, (420, 380), (3, 30, -3), wink_on=(0.45 < t < 0.65), frame=f)
        ImageDraw.Draw(im).text((10, 8), "close-up: the wink, the caged black hole", fill=LBL)
        cl.append(im)
    cl[0].save(os.path.join(OUT, "merchant_closeup.gif"), save_all=True, append_images=cl[1:], duration=90, loop=0)
    print("ok")
