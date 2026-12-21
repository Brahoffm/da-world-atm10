"""The Execute proc, as it would play in game: a void beam from your weapon, then a tendril of crying-obsidian void
erupts from the ground and stabs the mob, holds, and sinks back. Mirrors what the KubeJS side will do:
  beam      dust particles along the line (sendParticles), sparks at the hit
  tendril   ~12 block_display segments (crying_obsidian, full bright) along a curve, grown/retracted with interpolation
  particles dark dust + violet motes at the base and along the tendril
Run: python execute_fx.py  -> previews/execute/*.png, execute.gif
"""
import math, random, os
from PIL import Image
import tex3d as T

os.makedirs('previews/execute', exist_ok=True)
SPR = [T.texture('minecraft:particle/generic_%d' % i) for i in range(8)]


def V(*a): return tuple(a)
def add(a, b, k=1.0): return tuple(a[i] + b[i] * k for i in range(3))
def sub(a, b): return tuple(a[i] - b[i] for i in range(3))
def mul(a, k): return tuple(c * k for c in a)
def dot(a, b): return sum(a[i] * b[i] for i in range(3))
def cross(a, b): return (a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0])
def norm(a): n = math.sqrt(dot(a, a)) or 1; return mul(a, 1 / n)
def rot(v, axis, ang):                       # Rodrigues
    axis = norm(axis); c, s = math.cos(ang), math.sin(ang)
    return add(add(mul(v, c), mul(cross(axis, v), s)), mul(axis, dot(axis, v) * (1 - c)))


LIGHT = norm((0.3, 1.0, -0.6))
def shade(n, bright=False):
    if bright: return 1.0
    return 0.55 + 0.45 * max(0.0, dot(n, LIGHT))


def crop16(img, u, v, w, h):
    return img.crop((u, v, u + w, v + h)).resize((16, 16), Image.NEAREST)


def tex_box(c, L, Up, Fw, w, h, d, skin, uv, tint=(1, 1, 1), bright=False):
    """an entity-model cuboid: centre c, local axes L (entity's left), Up, Fw (front); size w x h x d in blocks;
    skin texture cut the vanilla box-UV way at uv (in texels, with the box's texel size w*16.. scaled by s)"""
    (u, v), (tw, th, td) = uv
    hw, hh, hd = w / 2, h / 2, d / 2
    regions = {
        'front': (crop16(skin, u + td, v + td, tw, th), add(add(add(c, Fw, hd), Up, hh), L, -hw), mul(L, w), mul(Up, -h), Fw),
        'back': (crop16(skin, u + 2 * td + tw, v + td, tw, th), add(add(add(c, Fw, -hd), Up, hh), L, hw), mul(L, -w), mul(Up, -h), mul(Fw, -1)),
        'right': (crop16(skin, u, v + td, td, th), add(add(add(c, L, -hw), Up, hh), Fw, -hd), mul(Fw, d), mul(Up, -h), mul(L, -1)),
        'left': (crop16(skin, u + td + tw, v + td, td, th), add(add(add(c, L, hw), Up, hh), Fw, hd), mul(Fw, -d), mul(Up, -h), L),
        'top': (crop16(skin, u + td, v, tw, td), add(add(add(c, Up, hh), L, -hw), Fw, -hd), mul(L, w), mul(Fw, d), Up),
        'bottom': (crop16(skin, u + td + tw, v, tw, td), add(add(add(c, Up, -hh), L, -hw), Fw, hd), mul(L, w), mul(Fw, -d), mul(Up, -1)),
    }
    out = []
    for name, (tx, o, U, Vv, n) in regions.items():
        if tint != (1, 1, 1):
            px = tx.load(); tx = tx.copy(); q = tx.load()
            for i in range(16):
                for j in range(16):
                    r, g, b, a = px[i, j]; q[i, j] = (int(r * tint[0]), int(g * tint[1]), int(b * tint[2]), a)
        out.append((o, U, Vv, tx, shade(n, bright), n))
    return out


def seg_box(a, b, r, tx, bright=True):
    """a block_display stretched from a to b, square cross-section 2r (what a rotated, scaled display looks like)"""
    ax = sub(b, a); ln = math.sqrt(dot(ax, ax)) or 1e-6; f = mul(ax, 1 / ln)
    side = norm(cross(f, (0.3, 1, 0.1))) if abs(f[1]) < 0.95 else norm(cross(f, (1, 0, 0)))
    up = cross(side, f)
    c = mul(add(a, b), 0.5)
    faces = []
    for n, u_, v_, ext in ((side, f, up, (ln, 2 * r)), (mul(side, -1), f, up, (ln, 2 * r)),
                           (up, f, side, (ln, 2 * r)), (mul(up, -1), f, side, (ln, 2 * r)),
                           (f, side, up, (2 * r, 2 * r)), (mul(f, -1), side, up, (2 * r, 2 * r))):
        half = r if n in (side, mul(side, -1), up, mul(up, -1)) else ln / 2
        fc = add(c, n, half)
        o = add(add(fc, u_, -ext[0] / 2), v_, ext[1] / 2)
        faces.append((o, mul(u_, ext[0]), mul(v_, -ext[1]), tx, shade(n, bright), n))
    return faces


# ---------------- the scene ----------------
ZP = (0.5, 0.0, 0.5)                       # zombie's feet
FW = (0, 0, -1); LZ = (-1, 0, 0)           # it faces the player (-z); its left is -x... (viewer's right)
PLAYER = (0.2, 1.62, -3.0)
TORSO = (ZP[0], 1.15, ZP[2])
BASE = (ZP[0] + 1.35, 0.0, ZP[2] + 0.55)   # the tendril breaks the ground beside and a little behind it
HAND = None


def ground():
    vox = {}
    rng = random.Random(4)
    for x in range(-14, 15):
        for z in range(-9, 22):
            vox[(x, -1, z)] = 'grass_block'; vox[(x, -2, z)] = 'dirt'
    for _ in range(26):
        x, z = rng.randint(-12, 12), rng.randint(-2, 20)
        if abs(x) < 3 and -4 < z < 3: continue
        vox[(x, 0, z)] = rng.choice(['short_grass', 'short_grass', 'poppy', 'dandelion', 'short_grass'])
    for (x, z) in ((-9, 12), (8, 15)):
        for y in range(0, 5): vox[(x, y, z)] = 'oak_log'
        for dx in range(-2, 3):
            for dz in range(-2, 3):
                for y in (3, 4):
                    if (dx, dz) != (0, 0) and abs(dx) + abs(dz) < 4: vox[(x + dx, y, z + dz)] = 'oak_leaves'
                if abs(dx) + abs(dz) < 2: vox[(x + dx, 5, z + dz)] = 'oak_leaves'
    return vox


SKIN = None
def zombie(death):
    """quads for a zombie; death 0..1 = the vanilla death tilt (falls on its side over 20 ticks) and red hurt tint"""
    global SKIN
    if SKIN is None:
        import io
        SKIN = Image.open(io.BytesIO(T.VANILLA.read('assets/minecraft/textures/entity/zombie/zombie.png'))).convert('RGBA')
    s = SKIN
    ang = min(1.0, death) * math.radians(90) * 1.0
    pivot = ZP
    def P(p):            # tilt about the zombie's front axis through its feet (falls to its right)
        return add(pivot, rot(sub(p, pivot), FW, -ang)) if ang else p
    def A(v): return rot(v, FW, -ang) if ang else v
    tint = (1.0, 0.55, 0.55) if death > 0 else (1, 1, 1)
    up = (0, 1, 0); px = 1 / 16
    parts = []
    parts += tex_box(P(add(ZP, up, 28 * px)), A(LZ), A(up), A(FW), 8 * px, 8 * px, 8 * px, s, ((0, 0), (8, 8, 8)), tint)
    parts += tex_box(P(add(ZP, up, 18 * px)), A(LZ), A(up), A(FW), 8 * px, 12 * px, 4 * px, s, ((16, 16), (8, 12, 4)), tint)
    for side in (-1, 1):
        parts += tex_box(P(add(add(ZP, up, 6 * px), LZ, side * 2 * px)), A(LZ), A(up), A(FW), 4 * px, 12 * px, 4 * px, s, ((0, 16), (4, 12, 4)), tint)
        # arms held out in front (zombie pose): the arm's "up" points back, its "front" points up
        sh = add(add(ZP, up, 22 * px), LZ, side * 6 * px)
        c = add(sh, FW, 4 * px)
        parts += tex_box(P(c), A(LZ), A(mul(FW, -1)), A(up), 4 * px, 12 * px, 4 * px, s, ((40, 16), (4, 12, 4)), tint)
    return parts


# ---------------- the tendril ----------------
def bez(p0, p1, p2, p3, s):
    u = 1 - s
    return tuple(u ** 3 * p0[i] + 3 * u * u * s * p1[i] + 3 * u * s * s * p2[i] + s ** 3 * p3[i] for i in range(3))


def tendril_path(sway=0.0):
    d = norm(sub(TORSO, add(BASE, (0, 0.5, 0))))
    p0 = BASE
    p1 = add(BASE, (0, 1.4, 0))
    p2 = add(TORSO, d, -0.55)
    p3 = add(TORSO, d, 1.05)
    p3 = add(p3, (0, 0.35 + sway, 0))
    return lambda s: bez(p0, p1, p2, p3, s)


NSEG = 12
def tendril_faces(grow, sway=0.0, tx=None):
    """grow 0..1: how much of the tendril is out of the ground (both growing and sinking)"""
    if grow <= 0: return []
    path = tendril_path(sway)
    out = []
    for i in range(NSEG):
        s0, s1 = i / NSEG, (i + 1.15) / NSEG
        if s0 >= grow: break
        s1 = min(s1, grow)
        r = 0.05 + 0.24 * (1 - s0) ** 0.9
        out += seg_box(path(s0), path(s1), r, tx)
    return out


# ---------------- particles (vanilla dust / portal behaviour) ----------------
class Parts:
    def __init__(self, seed=1):
        self.rng = random.Random(seed); self.p = []
    def dust(self, pos, sc, c0, c1=None):
        rng = self.rng
        life = max(1, int(int(8.0 / (rng.random() * 0.8 + 0.2)) * sc))
        q = 0.1 * (rng.random() * 0.5 + 0.5) * 2 * 0.75 * sc
        vx, vy, vz = (rng.uniform(-0.4, 0.4) for _ in range(3))
        n = math.sqrt(vx * vx + vy * vy + vz * vz) or 1; sp = (rng.random() + rng.random() + 1.0) * 0.15
        vel = [vx / n * sp * 0.4 * 0.1, (vy / n * sp * 0.4 + 0.1) * 0.1, vz / n * sp * 0.4 * 0.1]
        self.p.append(dict(k='dust', p=list(pos), v=vel, age=0, life=life, q=q, c=(c0, c1 or c0)))
    def portal(self, pos, speed):
        rng = self.rng
        vel = (rng.gauss(0, 1) * speed, rng.gauss(0, 1) * speed, rng.gauss(0, 1) * speed)
        j = rng.random() * 0.6 + 0.4
        self.p.append(dict(k='portal', s=tuple(pos), v=vel, age=0, life=int(rng.random() * 10) + 40,
                           q=0.1 * (rng.random() * 0.2 + 0.5), c=(j * 0.9, j * 0.3, j), spr=rng.randrange(8)))
    def tick(self):
        for p in self.p:
            p['age'] += 1
            if p['k'] == 'dust':
                for i in range(3): p['p'][i] += p['v'][i]; p['v'][i] *= 0.96
        self.p = [p for p in self.p if p['age'] < p['life']]
    def sprites(self):
        out = []
        for p in self.p:
            f = p['age'] / p['life']
            if p['k'] == 'dust':
                c0, c1 = p['c']; k = p['age'] / (p['life'] + 1)
                c = tuple(c0[i] + (c1[i] - c0[i]) * k for i in range(3))
                idx = min(7, int(p['age'] * 8 / (p['life'] + 1)))
                out.append((tuple(p['p']), 2 * p['q'], tuple(int(255 * v) for v in c) + (255,), SPR[7 - idx]))
            else:
                g = 1 - (-f + f * f * 2)
                pos = tuple(p['s'][i] + p['v'][i] * g for i in range(3))
                h = 1 - (1 - f) ** 2
                out.append((pos, 2 * p['q'] * h, tuple(int(255 * v) for v in p['c']) + (255,), SPR[p['spr']]))
        return out


DARK = (0.06, 0.0, 0.12); VIOLET = (0.62, 0.2, 0.95); HOT = (0.95, 0.75, 1.0)

# timeline, in ticks (20 a second)
T_BEAM, T_CRACK, T_GROW, T_STAB, T_HOLD, T_SINK = 0, 2, 3, 7, 13, 20


def grow_at(t):
    if t < T_GROW: return 0.0
    if t < T_STAB: k = (t - T_GROW) / (T_STAB - T_GROW); return 1 - (1 - k) ** 2
    if t < T_HOLD: return 1.0
    if t < T_SINK: k = (t - T_HOLD) / (T_SINK - T_HOLD); return 1 - k * k
    return 0.0


def spawn(P, t, hand):
    rng = P.rng
    if t in (T_BEAM, T_BEAM + 1):                              # the beam: a black streak with a violet core
        d = sub(TORSO, hand); ln = math.sqrt(dot(d, d)); n = int(ln / 0.15)
        for i in range(n + 1):
            k = i / n; q = add(hand, d, k)
            P.dust(q, 0.5 + 0.9 * k, DARK, (0.0, 0.0, 0.0))               # thin at your hand, thick where it lands
            if i % 2 == 0: P.dust(q, 0.3 + 0.5 * k, HOT, VIOLET)
        for _ in range(14): P.dust(add(TORSO, (rng.uniform(-.35, .35), rng.uniform(-.4, .4), rng.uniform(-.35, .35))), 1.1, HOT, VIOLET)
    if T_CRACK <= t <= T_STAB:                                  # the ground breaks: dark ring + motes pulled in
        for j in range(10):
            a = rng.uniform(0, math.tau); r = rng.uniform(0.2, 0.9)
            P.dust(add(BASE, (r * math.cos(a), 0.05, r * math.sin(a))), 1.8, DARK, (0, 0, 0))
        for _ in range(4): P.portal(add(BASE, (0, 0.2, 0)), 0.9)
    g = grow_at(t)
    if g > 0:                                                   # violet glints running along it
        path = tendril_path()
        for _ in range(5):
            s = rng.uniform(0, g)
            P.dust(add(path(s), (rng.uniform(-.12, .12), rng.uniform(-.12, .12), rng.uniform(-.12, .12))), 0.8, VIOLET, DARK)
    if t == T_STAB:                                             # the stab: burst through the body
        for _ in range(16):
            P.dust(add(TORSO, (rng.uniform(-.45, .45), rng.uniform(-.5, .5), rng.uniform(-.45, .45))), rng.uniform(0.7, 1.3), HOT, VIOLET)
        for _ in range(16): P.portal(TORSO, 1.2)
    if T_STAB < t < T_HOLD:                                     # void dripping from the wound
        P.dust(add(TORSO, (rng.uniform(-.2, .2), rng.uniform(-.3, .1), rng.uniform(-.2, .2))), 1.4, DARK, (0, 0, 0))


def frame(t, cam, P, tx):
    death = max(0.0, (t - T_STAB) / 20)
    quads = zombie(death) + tendril_faces(grow_at(t), 0.04 * math.sin(t * 0.9) if T_STAB <= t < T_HOLD else 0, tx)
    return quads


def render_frame(vox, cam, quads, parts, out=None):
    return T.render(vox, cam, parts, out=out, quads=quads)


def run(views, gif=None, gif_w=640):
    vox = ground()
    tx = T.texture('minecraft:block/crying_obsidian').convert('RGBA')
    for name, t_show, campos, look, w in views:
        P = Parts(7); hand = None
        cam = T.Cam(campos, look_at=look, W=w, H=w * 9 // 16, ss=2)
        hand = add(add(add(PLAYER, (0, -0.35, 0)), (0.35, 0, 0)), norm(sub(TORSO, PLAYER)), 1.1)
        for t in range(t_show + 1):
            spawn(P, t, hand)
            if t < t_show: P.tick()
        render_frame(vox, cam, frame(t_show, cam, P, tx), P.sprites(), out='previews/execute/' + name); print(name)
    if gif:
        name, campos, look = gif
        cam = T.Cam(campos, look_at=look, W=gif_w, H=gif_w * 9 // 16, ss=2)
        P = Parts(7); hand = add(add(add(PLAYER, (0, -0.35, 0)), (0.35, 0, 0)), norm(sub(TORSO, PLAYER)), 1.1)
        frames = []
        for t in range(-6, 32):
            if t >= 0: spawn(P, t, hand)
            frames.append(render_frame(vox, cam, frame(max(t, -1), cam, P, tx) if t >= 0 else zombie(0), P.sprites()).quantize(256))
            if t >= 0: P.tick()
        frames[0].save('previews/execute/' + name, save_all=True, append_images=frames[1:], duration=50, loop=0)
        print(name)
