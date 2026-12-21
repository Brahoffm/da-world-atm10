"""Mockup of a full 3D Void Scythe, built only from what a Minecraft item model allows:
cuboids ("elements") turned by a multiple of 22.5 degrees about one axis, some marked full-bright (NeoForge's
per-element light), with animated textures (the disk spins, the crack pulses along the blade).
The server adds the purple particle stream. Renders previews/voidscythe/void_scythe_3d.gif.
ELEMENTS is the same data the item model JSON would be written from."""
import math, random
from PIL import Image, ImageDraw, ImageFilter

FRAMES = 20
JOINT = (21.0, 23.0)          # where the blade meets the snath (model units, 16 = one block)
Z0, Z1 = 7.5, 8.5             # the blade's thickness

# ---------------------------------------------------------------- the model
ELEMENTS = []                 # dicts: from, to, rot (axis, angle, origin), look (colour or texture), glow
def el(frm, to, look, rot=None, glow=False):
    ELEMENTS.append({'from': frm, 'to': to, 'rot': rot, 'look': look, 'glow': glow})

def seg(a, deg, length, width, z0, z1, look, glow=False, shift=0.0):
    """A cuboid from point a, heading deg (a multiple of 22.5) in the xy plane, centred `shift` to its left."""
    r = math.radians(deg)
    d, n = (math.cos(r), math.sin(r)), (-math.sin(r), math.cos(r))
    c = (a[0] + d[0] * length / 2 + n[0] * shift, a[1] + d[1] * length / 2 + n[1] * shift)
    m = ((deg % 180) + 180) % 180
    if m in (0, 22.5, 45, 135, 157.5):             # long along x, turned about z
        ang = m if m <= 45 else m - 180
        el((c[0] - length / 2, c[1] - width / 2, z0), (c[0] + length / 2, c[1] + width / 2, z1), look, ('z', ang, (c[0], c[1], 8)), glow)
    else:                                           # long along y
        ang = m - 90
        el((c[0] - width / 2, c[1] - length / 2, z0), (c[0] + width / 2, c[1] + length / 2, z1), look, ('z', ang, (c[0], c[1], 8)), glow)
    return (a[0] + d[0] * length, a[1] + d[1] * length)

# the snath: one long shaft down-left from the joint, wrapped in violet bands, a spike at the butt
SN = 225
end = seg(JOINT, SN, 33, 1.6, 7.2, 8.8, (40, 26, 52))
for k, t in enumerate((0.55, 0.62, 0.69, 0.76, 0.83)):
    p = (JOINT[0] + math.cos(math.radians(SN)) * 33 * t, JOINT[1] + math.sin(math.radians(SN)) * 33 * t)
    seg(p, SN, 1.0, 2.1, 6.9, 9.1, (118, 64, 190) if k % 2 == 0 else (60, 34, 96))
seg(end, SN, 3.0, 1.0, 7.5, 8.5, (150, 100, 230), glow=True)
seg((JOINT[0] + math.cos(math.radians(SN)) * 2, JOINT[1] + math.sin(math.radians(SN)) * 2), SN, 4, 2.6, 6.8, 9.2, (30, 18, 44))   # the collar under the hole

# the blade: a crescent of segments sweeping left and down, a glowing edge along its inner side, spikes on its spine
BLADE = [(157.5, 6.5, 5.6), (180, 6.0, 5.2), (202.5, 5.5, 4.4), (225, 5.0, 3.4), (247.5, 4.0, 2.3), (270, 3.0, 1.1)]
p = (JOINT[0] - 1.0, JOINT[1] + 0.6)
for i, (deg, length, w) in enumerate(BLADE):
    q = seg(p, deg, length * 1.08, w, Z0, Z1, ('blade', i, deg))
    seg(p, deg, length * 1.08, 0.45, Z0 + 0.25, Z1 - 0.25, ('edge', i), glow=True, shift=w / 2 + 0.2)    # the edge, inside the curve
    seg(p, deg, length * 1.08, 0.5, Z0 - 0.05, Z1 + 0.05, (104, 62, 160), shift=-(w / 2 - 0.15))          # the spine
    if i in (1, 2, 3):                              # a spike off the spine, leaning back toward the snath
        r = math.radians(deg)
        mid = (p[0] + (q[0] - p[0]) * 0.5, p[1] + (q[1] - p[1]) * 0.5)
        base = (mid[0] + math.sin(r) * w / 2, mid[1] - math.cos(r) * w / 2)
        seg(base, deg - 112.5, 2.0 if i != 2 else 2.8, 0.7, 7.7, 8.3, (56, 32, 86))
    p = q

# the black hole at the joint: a voxel-sphere core, a tilted spinning disk, a pulsing photon ring
cx, cy, cz = JOINT[0], JOINT[1], 8.0
for (sx, sy, sz) in ((1.6, 1.6, 1.6), (2.1, 1.1, 1.1), (1.1, 2.1, 1.1), (1.1, 1.1, 2.1)):
    el((cx - sx, cy - sy, cz - sz), (cx + sx, cy + sy, cz + sz), (2, 1, 4))
R = 7.0
el((cx - R, cy - 0.05, cz - R), (cx + R, cy + 0.05, cz + R), ('disk',), ('x', -45, (cx, cy, cz)), glow=True)
Rh = 3.4
el((cx - Rh, cy - Rh, cz - 0.03), (cx + Rh, cy + Rh, cz + 0.03), ('ring',), None, glow=True)

# ---------------------------------------------------------------- textures (animated)
import numpy as np
def sample(look, frame, face, u, v):
    """Vectorised: u, v arrays in 0..1. Returns rgb (N, 3), alpha (N,), glow mask (N,)."""
    kind = look[0]; n = u.shape[0]
    du, dv = u * 2 - 1, v * 2 - 1
    r, a = np.hypot(du, dv), np.arctan2(dv, du)
    ph = frame / FRAMES * 2 * math.pi
    rgb = np.zeros((n, 3)); al = np.zeros(n); gl = np.zeros(n, bool)
    if kind == 'disk':
        if face not in ('up', 'down'): return rgb, al, gl
        m = (r <= 1) & (r >= 0.34)
        streak = 0.5 + 0.5 * np.cos(3 * (a - ph) + r * 7)
        heat = np.clip(1 - (r - 0.34) / 0.66, 0, 1) ** 1.3
        k = np.clip(0.3 + streak * 0.5 + heat * 0.7, 0, 1)
        rgb[:, 0] = (120 + 120 * heat) * k; rgb[:, 1] = (40 + 170 * heat * (0.3 + 0.7 * streak)) * k; rgb[:, 2] = (200 + 55 * heat) * k
        al = np.where(m, np.clip(0.25 + 0.75 * k, 0, 1) * (1 - np.clip((r - 0.8) / 0.2, 0, 1)), 0)
        gl = m
    elif kind == 'ring':
        if face not in ('front', 'back'): return rgb, al, gl
        pulse = 0.7 + 0.3 * math.sin(2 * ph)
        m1 = (r > 0.62) & (r < 0.78); m2 = (r >= 0.78) & (r < 0.97)
        rgb[:] = [215 * pulse, 165 * pulse, 255]
        al = np.where(m1, 1.0, np.where(m2, 0.55 * pulse * (1 - (r - 0.78) / 0.19), 0))
        gl = m1 | m2
    elif kind == 'edge':
        i = look[1]
        wave = 0.6 + 0.4 * np.sin(ph * 2 - (i + u) * 1.3)
        rgb[:, 0] = 180 + 75 * wave; rgb[:, 1] = 110 + 130 * wave; rgb[:, 2] = 255
        al[:] = 1; gl[:] = True
    elif kind == 'blade':
        i = look[1]
        rgb[:, 0] = 44 + 30 * (1 - v); rgb[:, 1] = 26 + 16 * (1 - v); rgb[:, 2] = 70 + 44 * (1 - v)
        al[:] = 1
        if face in ('front', 'back'):
            crack_v = 0.5 + 0.17 * np.sin(u * 9 + i * 2.1) + 0.08 * np.sin(u * 23 + i)
            m = np.abs(v - crack_v) < 0.06
            wave = 0.5 + 0.5 * np.sin(ph * 2 - (i + u) * 1.3)
            rgb[m, 0] = (140 + 115 * wave)[m]; rgb[m, 1] = (60 + 160 * wave)[m]; rgb[m, 2] = 255
            gl = m
    return rgb, al, gl

# ---------------------------------------------------------------- renderer
CORNER = {'front': (4, 5, 6, 7), 'back': (1, 0, 3, 2), 'left': (0, 4, 7, 3), 'right': (5, 1, 2, 6), 'up': (7, 6, 2, 3), 'down': (0, 1, 5, 4)}
def rot_pt(p, rot):
    if not rot: return p
    ax, ang, o = rot; a = math.radians(ang)
    x, y, z = p[0] - o[0], p[1] - o[1], p[2] - o[2]
    c, s = math.cos(a), math.sin(a)
    if ax == 'z': x, y = x * c - y * s, x * s + y * c
    elif ax == 'x': y, z = y * c - z * s, y * s + z * c
    else: x, z = x * c + z * s, -x * s + z * c
    return (x + o[0], y + o[1], z + o[2])

def quads(frame):
    out = []
    for e in ELEMENTS:
        (x0, y0, z0), (x1, y1, z1) = e['from'], e['to']
        v = [(x0, y0, z0), (x1, y0, z0), (x1, y1, z0), (x0, y1, z0), (x0, y0, z1), (x1, y0, z1), (x1, y1, z1), (x0, y1, z1)]
        v = [rot_pt(p, e['rot']) for p in v]
        for f, idx in CORNER.items():
            out.append(([v[i] for i in idx], e['look'], e['glow'], f))
    return out

def render(frame, yaw, pitch, roll, scale, size, centre, particles=True):
    W, H = size
    zb = np.full((H, W), -1e9); col = np.zeros((H, W, 3)); glw = np.zeros((H, W, 3)); core = np.zeros((H, W), bool)
    cyw, syw, cp, spt, cr, sr = math.cos(yaw), math.sin(yaw), math.cos(pitch), math.sin(pitch), math.cos(roll), math.sin(roll)
    def cam(p):
        x, y, z = p[0] - centre[0], p[1] - centre[1], p[2] - centre[2]
        x, y = x * cr - y * sr, x * sr + y * cr
        x, z = x * cyw + z * syw, -x * syw + z * cyw
        y, z = y * cp - z * spt, y * spt + z * cp
        return (W / 2 + x * scale, H / 2 - y * scale, z)
    light = (0.35, 0.75, 0.55)
    for pts, look, gl, face in quads(frame):
        P = [cam(p) for p in pts]
        e1 = [pts[1][i] - pts[0][i] for i in range(3)]; e2 = [pts[3][i] - pts[0][i] for i in range(3)]
        nv = (e1[1] * e2[2] - e1[2] * e2[1], e1[2] * e2[0] - e1[0] * e2[2], e1[0] * e2[1] - e1[1] * e2[0])
        nl = math.sqrt(sum(c * c for c in nv)) or 1
        shade = 1.0 if gl else 0.5 + 0.5 * max(0, sum(nv[i] / nl * light[i] for i in range(3)))
        ax, ay = P[1][0] - P[0][0], P[1][1] - P[0][1]; bx, by = P[3][0] - P[0][0], P[3][1] - P[0][1]
        det = ax * by - ay * bx
        if abs(det) < 1e-6: continue
        xs = [q[0] for q in P]; ys = [q[1] for q in P]
        x0, x1 = max(0, int(min(xs))), min(W, int(max(xs)) + 1); y0, y1 = max(0, int(min(ys))), min(H, int(max(ys)) + 1)
        if x0 >= x1 or y0 >= y1: continue
        gx, gy = np.meshgrid(np.arange(x0, x1) + .5, np.arange(y0, y1) + .5)
        rx, ry = gx - P[0][0], gy - P[0][1]
        u = (rx * by - ry * bx) / det; v = (ax * ry - ay * rx) / det
        inside = (u >= 0) & (u <= 1) & (v >= 0) & (v <= 1)
        if not inside.any(): continue
        dep = P[0][2] + u * (P[1][2] - P[0][2]) + v * (P[3][2] - P[0][2])
        iy, ix = np.nonzero(inside); uu, vv, dd = u[inside], v[inside], dep[inside]
        if isinstance(look[0], str):
            rgb, al, gm = sample(look, frame, face, uu, vv)
            if look[0] == 'blade': rgb = np.where(gm[:, None], rgb, rgb * shade)
        else:
            rgb = np.tile(np.array(look, float) * shade, (len(uu), 1)); al = np.ones(len(uu)); gm = np.full(len(uu), gl)
        Y, X = iy + y0, ix + x0
        front = dd > zb[Y, X]
        solid = front & (al >= 0.5)
        zb[Y[solid], X[solid]] = dd[solid]; col[Y[solid], X[solid]] = rgb[solid]
        core[Y[solid], X[solid]] = (look == (2, 1, 4))
        g = front & gm & (al > 0)
        glw[Y[g], X[g]] += rgb[g] * al[g, None] * (0.22 if look[0] in ('disk', 'ring') else 0.5)
        soft = front & (al > 0) & (al < 0.5)              # the disk's faint outer haze
        col[Y[soft], X[soft]] = col[Y[soft], X[soft]] * (1 - al[soft, None]) + rgb[soft] * al[soft, None]
    bg = zb < -1e8
    col[bg] = (20, 16, 26)
    base = Image.fromarray(np.clip(col, 0, 255).astype(np.uint8), 'RGB').convert('RGBA')
    glow = Image.fromarray(np.clip(glw, 0, 255).astype(np.uint8), 'RGB').convert('RGBA')
    if particles:                          # the server's particle stream: purple squares rising off the blade
        rnd = random.Random(11); pg = ImageDraw.Draw(glow); pb = ImageDraw.Draw(base)
        srcs = []
        p = (JOINT[0] - 1.0, JOINT[1] + 0.6)
        for deg, length, w in BLADE:
            r = math.radians(deg)
            for k in range(4):
                t = k / 4
                srcs.append((p[0] + math.cos(r) * length * t - math.sin(r) * w / 2, p[1] + math.sin(r) * length * t + math.cos(r) * w / 2))
            p = (p[0] + math.cos(r) * length * 1.08, p[1] + math.sin(r) * length * 1.08)
        for k in range(90):
            src = srcs[rnd.randrange(len(srcs))]
            life = (frame / FRAMES + rnd.random()) % 1
            x = src[0] + math.sin(life * 6 + k) * 0.8 - life * 2.5
            y = src[1] + life * 12
            z = 8 + (rnd.random() - 0.5) * 3
            sx, sy, _ = cam((x, y, z))
            sz = scale * (0.6 - 0.4 * life) * rnd.choice((0.7, 1.0, 1.3))
            c = rnd.choice([(190, 120, 255), (150, 70, 240), (230, 200, 255), (110, 40, 200)])
            al = int(255 * (1 - life) ** 0.8)
            pb.rectangle([sx - sz / 2, sy - sz / 2, sx + sz / 2, sy + sz / 2], fill=c + (al,))
            pg.rectangle([sx - sz / 2, sy - sz / 2, sx + sz / 2, sy + sz / 2], fill=tuple(int(ch * al / 255) for ch in c) + (255,))
    out = base.copy()
    for rad, k in ((scale * 1.8, 0.8), (scale * 0.5, 0.45)):
        b = np.asarray(glow.filter(ImageFilter.GaussianBlur(rad)).convert('RGB'), float) * k
        out = Image.fromarray(np.clip(np.asarray(out.convert('RGB'), float) + b, 0, 255).astype(np.uint8), 'RGB').convert('RGBA')
    o = np.asarray(out.convert('RGB')).copy(); o[core] = (0, 0, 0)       # the hole swallows the glow
    return Image.fromarray(o, 'RGB').convert('RGBA')

if __name__ == '__main__':
    bad = [e for e in ELEMENTS if e['rot'] and e['rot'][1] not in (-45, -22.5, 0, 22.5, 45)]
    print(len(ELEMENTS), 'elements;', len(bad), 'with angles Minecraft would refuse')
    lo = [min(e['from'][i] for e in ELEMENTS) for i in range(3)]; hi = [max(e['to'][i] for e in ELEMENTS) for i in range(3)]
    print('extent', lo, hi, '(Minecraft allows -16..32)')
    frames = []
    for f in range(FRAMES):
        Wd = Image.new('RGBA', (980, 520), (12, 10, 16, 255)); d = ImageDraw.Draw(Wd)
        d.text((16, 10), 'held (the view swings to show depth): glowing edge, pulsing crack, spinning disk, particle stream', fill=(224, 176, 255))
        yaw = math.radians(-35 + 30 * math.sin(f / FRAMES * 2 * math.pi))
        Wd.alpha_composite(render(f, yaw, math.radians(12), math.radians(-12), 10.5, (640, 480), (10, 13, 8)), (10, 32))
        d.text((670, 10), 'close-up of the black hole', fill=(224, 176, 255))
        Wd.alpha_composite(render(f, math.radians(-25), math.radians(18), 0, 26, (290, 290), (JOINT[0] - 1, JOINT[1], 8), particles=False), (670, 32))
        d.text((670, 340), 'inventory icon', fill=(224, 176, 255))
        Wd.alpha_composite(render(f, 0, 0, 0, 3.6, (150, 150), (8, 8, 8), particles=False), (670, 360))
        frames.append(Wd.convert('RGB'))
        print('frame', f, flush=True)
    pal = [fr.convert('P', palette=Image.ADAPTIVE, colors=255) for fr in frames]
    pal[0].save('previews/voidscythe/void_scythe_3d.gif', save_all=True, append_images=pal[1:], duration=80, loop=0)
    frames[0].save('previews/voidscythe/_3d_f0.png'); frames[7].save('previews/voidscythe/_3d_f7.png')
    print('ok')
