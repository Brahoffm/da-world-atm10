"""Tiny 3D renderer for Minecraft villager models, for the animated title screen.

Every visible texel of the villager model becomes a small quad in 3D. Quads from all models in a
frame are projected with a perspective camera, sorted back to front and filled, so the characters
are true 3D Minecraft models (same skin, same box layout as in game) that can turn, lean and fly.

Model space is Minecraft's: 1 unit = 1 texel, y points down, the face looks towards -z (the camera).
"""
import os
import math, sys
sys.path.insert(0, os.path.expanduser(r"~/AppData/Local/Temp/claude/s/079786613245/scratchpad/pylib"))
from PIL import Image, ImageDraw

PROF = "da-world-atm10/player-pack/installer/kubejs/assets/dwquests/textures/entity/villager/profession/"


def skin(profession):
    """base villager + plains + profession overlay, as the game layers them"""
    im = Image.open("previews/bankers/base_villager.png").convert("RGBA")
    im.alpha_composite(Image.open("previews/bankers/base_plains.png").convert("RGBA"))
    im.alpha_composite(Image.open(PROF + profession + ".png").convert("RGBA"))
    return im


# ---------- maths ----------
def rx(a):
    c, s = math.cos(a), math.sin(a); return ((1, 0, 0), (0, c, -s), (0, s, c))
def ry(a):
    c, s = math.cos(a), math.sin(a); return ((c, 0, s), (0, 1, 0), (-s, 0, c))
def rz(a):
    c, s = math.cos(a), math.sin(a); return ((c, -s, 0), (s, c, 0), (0, 0, 1))
def mm(a, b): return tuple(tuple(sum(a[i][k] * b[k][j] for k in range(3)) for j in range(3)) for i in range(3))
def mv(m, v): return (m[0][0] * v[0] + m[0][1] * v[1] + m[0][2] * v[2], m[1][0] * v[0] + m[1][1] * v[1] + m[1][2] * v[2], m[2][0] * v[0] + m[2][1] * v[1] + m[2][2] * v[2])
I3 = ((1, 0, 0), (0, 1, 0), (0, 0, 1))
def rot(x=0, y=0, z=0):
    """Minecraft order: z, then y, then x"""
    return mm(mm(rz(z), ry(y)), rx(x))


# ---------- boxes ----------
def box_quads(tex, u, v, w, h, d, o, inflate=0.0, mirror=False, colour=None):
    """Quads [(corners(4), rgba, normal)] for one cube, in its part's space. o = min corner.
    tex+u,v -> textured with Minecraft's cube unwrap; colour -> one flat colour (for the jetpacks)."""
    px = tex.load() if tex is not None else None
    x0, y0, z0 = o
    cx, cy, cz = x0 + w / 2, y0 + h / 2, z0 + d / 2
    sx = (w + 2 * inflate) / w; sy = (h + 2 * inflate) / h; sz = (d + 2 * inflate) / d
    def P(x, y, z): return (cx + (x - cx) * sx, cy + (y - cy) * sy, cz + (z - cz) * sz)
    out = []

    def face(nw, nh, tu, tv, corner, normal):
        for j in range(nh):
            for i in range(nw):
                if colour is not None:
                    c = colour(i, j, nw, nh) if callable(colour) else colour
                else:
                    ii = nw - 1 - i if mirror else i
                    c = px[tu + ii, tv + j]
                if c[3] < 40: continue
                out.append(([P(*corner(i + a, j + b)) for a, b in ((0, 0), (1, 0), (1, 1), (0, 1))], c, normal))

    xa, xb, za, zb = (x0, x0 + w, z0, z0 + d)
    face(w, h, u + d, v + d, lambda i, j: (xa + i, y0 + j, za), (0, 0, -1))                         # front (-z)
    face(w, h, u + 2 * d + w, v + d, lambda i, j: (xb - i, y0 + j, zb), (0, 0, 1))                  # back
    sideL, sideR = (u, v + d), (u + d + w, v + d)
    if mirror: sideL, sideR = sideR, sideL
    face(d, h, sideL[0], sideL[1], lambda i, j: (xa, y0 + j, zb - i), (-1, 0, 0))                   # -x side
    face(d, h, sideR[0], sideR[1], lambda i, j: (xb, y0 + j, za + i), (1, 0, 0))                    # +x side
    face(w, d, u + d, v, lambda i, j: (xa + i, y0, zb - j), (0, -1, 0))                             # top
    face(w, d, u + d + w, v, lambda i, j: (xa + i, y0 + h, za + j), (0, 1, 0))                     # bottom
    return out


def part(quads, pivot, m):
    """move a part's quads: rotate about its pivot, then place the pivot"""
    return [([tuple(a + b for a, b in zip(mv(m, c), pivot)) for c in q], col, mv(m, n)) for q, col, n in quads]


class Villager:
    """A villager model. pose() returns its quads in body space (pivot at the hips), ready to place."""
    def __init__(self, profession, pack=None, wink=None):
        self.tex = skin(profession)
        if wink: wink(self.tex)
        t = self.tex
        self.head = box_quads(t, 0, 0, 8, 10, 8, (-4, -10, -4))
        self.hat = box_quads(t, 32, 0, 8, 10, 8, (-4, -10, -4), 0.51)
        self.rim = box_quads(t, 30, 47, 16, 16, 1, (-8, -8, -6))
        self.nose = box_quads(t, 24, 0, 2, 4, 2, (-1, -1, -6))
        self.body = box_quads(t, 16, 20, 8, 12, 6, (-4, 0, -3)) + box_quads(t, 0, 38, 8, 20, 6, (-4, 0, -3), 0.5)
        self.armR = box_quads(t, 44, 22, 4, 8, 4, (-8, -2, -2))
        self.armL = box_quads(t, 44, 22, 4, 8, 4, (4, -2, -2), mirror=True)
        self.armM = box_quads(t, 40, 38, 8, 4, 4, (-4, 2, -2))
        self.leg = box_quads(t, 0, 22, 4, 12, 4, (-2, 0, -2))
        self.legM = box_quads(t, 0, 22, 4, 12, 4, (-2, 0, -2), mirror=True)
        self.pack = pack(self) if pack else []

    def pose(self, head_yaw=0, head_pitch=0, legs=(0, 0), arms=-0.75, wave=None):
        """Quads in model space (Minecraft villager pivots). wave: angle to lift his right arm out
        of the crossed pose and wave."""
        q = []
        hm = rot(head_pitch, head_yaw)
        q += part(self.head + self.hat + self.nose + self.rim_quads(), (0, 0, 0), hm)
        q += self.body
        am = rot(arms)
        if wave is None:
            q += part(self.armR + self.armL + self.armM, (0, 3, -1), am)
        else:
            q += part(self.armL, (0, 3, -1), am)
            q += part(part(self.armR, (6, 0, 0), I3), (-6, 1, 0), rot(-2.6, 0, wave))     # right arm raised, waving
        q += part(self.leg, (-2, 12, 0), rot(legs[0]))
        q += part(self.legM, (2, 12, 0), rot(legs[1]))
        q += self.pack
        return q

    def rim_quads(self):
        if not hasattr(self, "_rim"):
            self._rim = part(self.rim, (0, 0, 0), rx(-math.pi / 2))
        return self._rim


def jetpack(body, trim, light, nozzle):
    """Box quads for a jetpack strapped to the back (behind the body, +z)."""
    def tank(i, j, w, h):
        if j in (0, h - 1) or i in (0, w - 1): return trim
        if j == 2 and 0 < i < w - 1: return light
        return body
    q = box_quads(None, 0, 0, 6, 9, 3, (-3, 0.5, 3.4), colour=tank)
    q += box_quads(None, 0, 0, 2, 2, 2, (-3.5, 9.5, 3.9), colour=nozzle)
    q += box_quads(None, 0, 0, 2, 2, 2, (1.5, 9.5, 3.9), colour=nozzle)
    q += box_quads(None, 0, 0, 1, 7, 1, (-4, 1, 3.6), colour=trim)          # straps of the frame
    q += box_quads(None, 0, 0, 1, 7, 1, (3, 1, 3.6), colour=trim)
    return lambda v: q
NOZZLES = [(-2.5, 11.5, 4.9), (2.5, 11.5, 4.9)]                              # model space, under the pack


# ---------- camera & drawing ----------
class Cam:
    def __init__(self, W, H, f=900, D=700, ss=1):
        self.W, self.H, self.f, self.D, self.ss = W, H, f, D, ss
    def proj(self, p):
        """p is world (x right, y down, z away). returns screen x, y, depth"""
        z = p[2] + self.D
        k = self.f / max(1e-3, z)
        return (self.W / 2 + p[0] * k) * self.ss, (self.H / 2 + p[1] * k) * self.ss, z


LIGHT = (-0.45, -0.75, -0.5)
_l = math.sqrt(sum(c * c for c in LIGHT)); LIGHT = tuple(c / _l for c in LIGHT)


def place(quads, pos, m, scale=1.0):
    return [([tuple(pos[k] + scale * c for k, c in enumerate(mv(m, v))) for v in q], col, mv(m, n)) for q, col, n in quads]


def draw(img, cam, quads, tint=None, sprites=()):
    """quads in world space -> painted onto img (back to front, back faces culled).
    tint(world_point) -> (r,g,b,strength) for coloured light from the jets."""
    d = ImageDraw.Draw(img, "RGBA")
    items = []
    for q, col, n in quads:
        pts = [cam.proj(v) for v in q]
        ax, ay = pts[1][0] - pts[0][0], pts[1][1] - pts[0][1]
        bx, by = pts[2][0] - pts[0][0], pts[2][1] - pts[0][1]
        if ax * by - ay * bx <= 0: continue                     # facing away
        depth = sum(p[2] for p in pts) / 4
        items.append((depth, pts, col, n, q[0]))
    for pos, size, col in sprites:                              # camera-facing squares (particles), depth-sorted with the models
        x, y, z = cam.proj(pos)
        sz = max(1, round(size * cam.f / z)); x0, y0 = round(x - sz / 2), round(y - sz / 2)
        items.append((z, [(x0, y0), (x0 + sz - 1, y0), (x0 + sz - 1, y0 + sz - 1), (x0, y0 + sz - 1)], col, None, None))
    items.sort(key=lambda it: -it[0])
    for depth, pts, col, n, p0 in items:
        if n is None:
            d.rectangle([pts[0], pts[2]], fill=col); continue
        lam = max(0.0, -(n[0] * LIGHT[0] + n[1] * LIGHT[1] + n[2] * LIGHT[2]))
        sh = 0.66 + 0.5 * lam
        r, g, b = col[0] * sh, col[1] * sh, col[2] * sh
        if tint:
            tr, tg, tb, k = tint(p0)
            r, g, b = r + (tr - r) * k * 0.5 + tr * k * 0.35, g + (tg - g) * k * 0.5 + tg * k * 0.35, b + (tb - b) * k * 0.5 + tb * k * 0.35
        d.polygon([(p[0], p[1]) for p in pts], fill=(min(255, int(r)), min(255, int(g)), min(255, int(b)), 255))
