"""Starwrought - design previews. Procedural 16x16 textures on real block geometry, isometric.
usage: python tools/machines_mock.py <output folder>"""
import math, sys, os, random
import numpy as np
from PIL import Image, ImageDraw, ImageFont, ImageFilter
OUT = sys.argv[1]; os.makedirs(OUT, exist_ok=True)

T = {1: dict(h=(104,108,124), d=(56,60,78), t=(214,126,64), l=(255,178,64)),     # early: steel and copper
     2: dict(h=(40,50,104), d=(18,23,54), t=(236,192,82), l=(90,228,255)),       # mid: navy and gold
     3: dict(h=(40,30,60), d=(14,9,26), t=(206,164,80), l=(186,104,255))}        # late: void
def mul(c, k): return tuple(max(0, min(255, int(v * k))) for v in c)

TEX = {}
def tex(name, base, seed=0, noise=7):
    r = np.random.RandomState(abs(hash_(name)) % 9999 + seed)
    a = np.zeros((16, 16, 5), float); a[..., :3] = base; a[..., 3] = 255
    a[..., :3] += r.randint(-noise, noise + 1, (16, 16, 1)); TEX[name] = a; return a
def hash_(s): return sum((i + 7) * ord(c) * 31 for i, c in enumerate(s))
def rect(a, x0, y0, x1, y1, c, em=0): a[y0:y1 + 1, x0:x1 + 1, :3] = c; a[y0:y1 + 1, x0:x1 + 1, 4] = em
def bevel(a, hi, lo): a[0, :, :3] = hi; a[:, 0, :3] = hi; a[15, :, :3] = lo; a[:, 15, :3] = lo

for t, p in T.items():
    h, d, tr, l = p['h'], p['d'], p['t'], p['l']
    a = tex(f'case{t}', h); bevel(a, mul(h, 1.28), d); rect(a, 1, 8, 14, 8, mul(h, .78))
    for x, y in ((2, 2), (13, 2), (2, 13), (13, 13)): a[y, x, :3] = tr
    a = tex(f'frame{t}', d); bevel(a, tr, mul(tr, .62)); rect(a, 3, 3, 12, 12, mul(h, .82)); rect(a, 4, 4, 11, 11, h)
    for i in range(4): a[4 + i * 2, 4 + i * 2, :3] = mul(tr, .8)
    a = tex(f'lamp{t}', h); bevel(a, mul(h, 1.28), d); rect(a, 2, 5, 13, 10, d); rect(a, 3, 6, 12, 9, l, 1); rect(a, 4, 7, 11, 7, mul(l, 1.3), 1)
    a = tex(f'vent{t}', d); bevel(a, tr, mul(tr, .62))
    for y in range(2, 14, 3): rect(a, 2, y, 13, y, mul(h, 1.25)); rect(a, 2, y + 1, 13, y + 1, mul(d, .5))
    a = tex(f'coil{t}', mul(tr, .85))
    for x in range(0, 16, 4): rect(a, x, 0, x, 15, mul(tr, .5)); rect(a, x + 2, 0, x + 2, 15, mul(tr, 1.22))
    a = tex(f'ctrl{t}', h); bevel(a, tr, mul(tr, .62)); rect(a, 2, 2, 13, 9, d); rect(a, 3, 3, 12, 8, mul(l, .22), 0)
    for i, w in enumerate((8, 5, 7)): rect(a, 4, 4 + i * 2 - (i > 1), 3 + w, 4 + i * 2 - (i > 1), l, 1)
    for i, c in enumerate(((250, 80, 70), (250, 210, 80), (90, 230, 120), l)): rect(a, 3 + i * 3, 11, 4 + i * 3, 12, c, 1)
    a = tex(f'port{t}', h); bevel(a, mul(h, 1.28), d); rect(a, 3, 3, 12, 12, tr); rect(a, 4, 4, 11, 11, d); rect(a, 6, 6, 9, 9, l, 1)
    a = tex(f'trim{t}', tr); a[0, :, :3] = mul(tr, 1.25); a[15, :, :3] = mul(tr, .6)
    a = tex(f'dark{t}', d, noise=4)
    a = tex(f'plate{t}', mul(h, .9)); bevel(a, mul(h, 1.2), d)
    for x in range(2, 15, 4):
        for y in range(2, 15, 4): rect(a, x, y, x + 1, y, mul(h, 1.25))
    a = tex(f'glow{t}', l, noise=12); a[..., 4] = 1
    a = tex(f'glass{t}', mul(l, .8), noise=0); a[..., 3] = 46; bevel(a, tr, mul(tr, .7)); a[0, :, 3] = a[15, :, 3] = 255; a[:, 0, 3] = a[:, 15, 3] = 255
    for i in range(3, 8): a[10 - i, i, :3] = 255; a[10 - i, i, 3] = 120
tex('void', (6, 2, 14), noise=3)
a = tex('grass', (92, 158, 66), noise=16); a = tex('soil', (92, 64, 44), noise=12); a = tex('leaf', (70, 176, 78), noise=26); a = tex('wood', (120, 88, 52), noise=10)
a = tex('rock', (112, 112, 118), noise=14)
for x, y, c in ((3, 4, (240, 190, 90)), (4, 4, (240, 190, 90)), (10, 3, (110, 230, 240)), (11, 4, (110, 230, 240)), (6, 11, (230, 120, 90)), (12, 11, (240, 190, 90))): a[y, x, :3] = c
a = tex('crop', (232, 196, 78), noise=22); a = tex('melon', (226, 92, 70), noise=12)
a = tex('steel', (176, 184, 202), noise=8); rect(a, 0, 0, 15, 1, (226, 232, 244)); rect(a, 0, 8, 15, 8, (120, 126, 146))
a = tex('star', (255, 214, 120), noise=34); rect(a, 4, 4, 11, 11, (255, 240, 190)); a[..., 4] = 1
a = tex('molten', (255, 150, 50), noise=30); a[..., 4] = 1
a = tex('portal', (120, 50, 200), noise=0)
for y in range(16):
    for x in range(16):
        k = .5 + .5 * math.sin(x * .9 + math.sin(y * .7) * 2.2 + y * .4); a[y, x, :3] = (60 + 130 * k, 20 + 60 * k, 130 + 120 * k)
a[..., 4] = 1
a = tex('grid', (30, 22, 48), noise=3); bevel(a, (236, 192, 82), (150, 116, 50))
for i in range(2, 15, 3): rect(a, i, 1, i, 14, (110, 74, 190), 1); rect(a, 1, i, 14, i, (110, 74, 190), 1)

a = tex('slab', (44, 46, 62), noise=6); bevel(a, (60, 62, 82), (24, 25, 38)); a = tex('slabside', (24, 25, 38), noise=4)
a = tex('none', (0, 0, 0), noise=0); a[..., 3] = 0
a = tex('pipe', (190, 112, 62), noise=6); a[::4, :, :3] = (226, 150, 90); a[3::4, :, :3] = (128, 72, 40)
a = tex('gauge', (30, 32, 44), noise=0); bevel(a, (230, 190, 100), (150, 116, 60))
for y in range(16):
    for x in range(16):
        q = math.hypot(x - 7.5, y - 7.5); a[y, x, 3] = 255 if q < 8 else 0
        if q < 6: a[y, x, :3] = (232, 226, 204); a[y, x, 4] = .35
        elif q < 8: a[y, x, :3] = (222, 178, 88)
        if 4 < q < 6 and y < 8: a[y, x, :3] = (90, 200, 110) if x < 7 else (240, 190, 70) if x < 11 else (230, 80, 60)
for i in range(5): a[8 - i, 8 + i // 2, :3] = (40, 30, 40)
GLY = ['..X../.X.X./X...X/..X../..X../XXXXX/..X..', 'X...X/.X.X./..X../..X../.XXX./X...X/.....', '.XXX./X..../XXX../..X../..XXX/....X/.XXX.', '..X../.XXX./X.X.X/..X../.X.X./X...X/.....', 'XXXXX/....X/..X.X/.X..X/X...X/X..../XXXXX', '..X../..X../XXXXX/X.X.X/..X../.X.X./..X..']
for t, p in T.items():
    for i, g in enumerate(GLY):
        a = tex(f'gl{t}{i}', p['l'], noise=0); a[..., 3] = 0; a[..., 4] = 1
        for y, row in enumerate(g.split('/')):
            for x, ch in enumerate(row):
                if ch == 'X': a[1 + y * 2:3 + y * 2, 3 + x * 2:5 + x * 2, 3] = 255; a[1 + y * 2, 3 + x * 2, :3] = mul(p['l'], 1.3)
    n = 96; im = Image.new('L', (n, n)); d = ImageDraw.Draw(im); c = n / 2 - .5     # a spell circle
    for r in (46, 38, 20): d.ellipse((c - r, c - r, c + r, c + r), outline=255, width=2)
    k = 3 if t == 1 else 4 if t == 2 else 5
    P = [(c + 38 * math.sin(i * math.tau / (2 * k)), c - 38 * math.cos(i * math.tau / (2 * k))) for i in range(2 * k)]
    if k == 5: P = P[::2]; [d.line(P[i] + P[(i + 2) % 5], fill=255, width=2) for i in range(5)]
    else: [d.line(P[(i + j) % (2 * k)] + P[(i + j + 2) % (2 * k)], fill=255, width=2) for i in range(0, 2 * k, 2) for j in (0, 1)]
    for i in range(24): q = i / 24 * math.tau; d.line((c + 40 * math.cos(q), c + 40 * math.sin(q), c + 44 * math.cos(q + .06 * (i % 3)), c + 44 * math.sin(q + .06 * (i % 3))), fill=255, width=2)
    a = np.zeros((n, n, 5)); a[..., :3] = p['l']; a[..., 3] = np.array(im); a[..., 4] = 1; TEX[f'sigil{t}'] = a
    a = tex(f'crys{t}', p['l'], noise=14); a[..., 4] = .55
    for y in range(16): a[y, :, :3] *= (1.25 - y * .045)
    a[:, 2:4, :3] = np.minimum(255, a[:, 2:4, :3] * 1.25)
    a = TEX[f'frame{t}']; rect(a, 4, 4, 11, 11, mul(p['h'], .9))                         # corner blocks carry an inlaid rune
    for q in range(4): a[4 + q, 7 - q, :3] = a[4 + q, 8 + q, :3] = a[11 - q, 7 - q, :3] = a[11 - q, 8 + q, :3] = p['l']; a[4 + q, 7 - q, 4] = a[4 + q, 8 + q, 4] = a[11 - q, 7 - q, 4] = a[11 - q, 8 + q, 4] = 1
    rect(a, 7, 7, 8, 8, p['l'], 1)

# ---- geometry: boxes in 1/16 block, y up. faces seen by the camera are chosen by their normal
class M:
    def __init__(s): s.b = []; s.W = 16
    def box(s, x, y, z, w, h, d, side, top=None, front=None, fit=False, rot=None, em=False):
        s.b.append((x, y, z, w, h, d, dict(side=side, top=top or side, front=front or side), fit, rot, em)); return s
    def blk(s, x, y, z, side, top=None, front=None): return s.box(x * 16, y * 16, z * 16, 16, 16, 16, side, top, front)
def rotm(ax, ang):
    c, n = math.cos(ang), math.sin(ang)
    return np.array({'y': [[c, 0, n], [0, 1, 0], [-n, 0, c]], 'x': [[1, 0, 0], [0, c, -n], [0, n, c]], 'z': [[c, -n, 0], [n, c, 0], [0, 0, 1]]}[ax])
YAW, PIT = math.radians(-38), math.radians(28)
CAM = rotm('x', PIT) @ rotm('y', YAW)
FACES = [('top', (0, 1, 0), lambda w, h, d: ((0, h, 0), (w, 0, 0), (0, 0, d))), ('top', (0, -1, 0), lambda w, h, d: ((0, 0, d), (w, 0, 0), (0, 0, -d))),
         ('front', (0, 0, 1), lambda w, h, d: ((0, h, d), (w, 0, 0), (0, -h, 0))), ('front', (0, 0, -1), lambda w, h, d: ((w, h, 0), (-w, 0, 0), (0, -h, 0))),
         ('side', (1, 0, 0), lambda w, h, d: ((w, h, d), (0, 0, -d), (0, -h, 0))), ('side', (-1, 0, 0), lambda w, h, d: ((0, h, 0), (0, 0, d), (0, -h, 0)))]
def render(m, W, H, pad=26):
    fs = []
    for x, y, z, w, h, d, tx, fit, rot, em in m.b:
        c0 = np.array([x + w / 2, y + h / 2, z + d / 2]); R = np.eye(3) if rot is None else rot
        for key, n, f in FACES:
            n2 = CAM @ R @ np.array(n, float)
            if n2[2] <= 1e-4: continue
            o, u, v = [np.array(q, float) for q in f(w, h, d)]
            wn = R @ np.array(n, float); sh = min(1, .60 + .40 * max(0, wn[1]) + .22 * max(0, wn[2]) + .04 * max(0, wn[0]))
            O = CAM @ (R @ (o - np.array([w, h, d]) / 2) + c0); U = CAM @ R @ u; V = CAM @ R @ v
            lu, lv = np.linalg.norm(u), np.linalg.norm(v)
            if fit: uv = (0, 0, 16, 16)
            else:
                uv = {(0, 1, 0): (x, z), (0, -1, 0): (x, z), (0, 0, 1): (x, -y - h), (0, 0, -1): (-x - w, -y - h), (1, 0, 0): (-z - d, -y - h), (-1, 0, 0): (z, -y - h)}[n] + (lu, lv)
            fs.append((O, U, V, TEX[tx[key]], uv, sh, em))
    pts = np.array([p for O, U, V, *_ in fs for p in (O, O + U, O + V, O + U + V)])
    lo, hi = pts.min(0), pts.max(0); S = min((W - 2 * pad) / (hi[0] - lo[0]), (H - 2 * pad) / (hi[1] - lo[1]))
    cx, cy = (lo[0] + hi[0]) / 2, (lo[1] + hi[1]) / 2
    col = np.zeros((H, W, 3)); al = np.zeros((H, W)); emi = np.zeros((H, W, 3)); zb = np.full((H, W), -1e9); late = []
    def draw(F, blend):
        O, U, V, t, uv, sh, em = F
        px = lambda p: np.array([(p[0] - cx) * S + W / 2, H / 2 - (p[1] - cy) * S])
        a, b, c = px(O), px(O + U) - px(O), px(O + V) - px(O); det = b[0] * c[1] - b[1] * c[0]
        if abs(det) < 1e-6: return
        q = np.array([a, a + b, a + c, a + b + c]); x0, y0 = np.maximum(np.floor(q.min(0)).astype(int), 0); x1, y1 = np.ceil(q.max(0)).astype(int) + 1; x1, y1 = min(x1, W), min(y1, H)
        if x1 <= x0 or y1 <= y0: return
        X, Y = np.meshgrid(np.arange(x0, x1) + .5 - a[0], np.arange(y0, y1) + .5 - a[1])
        i, j = (X * c[1] - Y * c[0]) / det, (Y * b[0] - X * b[1]) / det
        ok = (i >= 0) & (i < 1) & (j >= 0) & (j < 1); z = O[2] + i * U[2] + j * V[2]
        zs = zb[y0:y1, x0:x1]; ok &= z > zs + (1e-3 if blend else 0)
        N = len(t); tu = np.floor((uv[0] + i * uv[2]) * N / 16 + 1e-6).astype(int) % N; tv = np.floor((uv[1] + j * uv[3]) * N / 16 + 1e-6).astype(int) % N
        s = t[tv, tu]; A = s[..., 3] / 255; E = np.maximum(s[..., 4], float(em)); rgb = np.clip(s[..., :3], 0, 255) * (sh + (1 - sh) * np.clip(E, 0, 1))[..., None]
        k = (A * ok)[..., None]; C = col[y0:y1, x0:x1]; C[:] = C * (1 - k) + rgb * k
        G = emi[y0:y1, x0:x1]; G[:] = G * (1 - k) + rgb * k * E[..., None]
        aa = al[y0:y1, x0:x1]; aa[:] = np.maximum(aa, k[..., 0]); full = ok & (A > .9); zs[full] = z[full]
    for F in fs:
        if F[3][..., 3].min() < 250: late.append(F)
        else: draw(F, False)
    for F in sorted(late, key=lambda F: (F[0] + F[1] / 2 + F[2] / 2)[2]): draw(F, True)
    return col, al, emi

# ---- single blocks (one block each)
def base(m, t): m.box(0, 0, 0, 16, 3, 16, f'dark{t}', f'plate{t}').box(-.4, 3, -.4, 16.8, 1, 16.8, f'trim{t}')
def posts(m, t, y, h, w=1.6):
    for x in (.1, 15.9 - w):
        for z in (.1, 15.9 - w): m.box(x, y, z, w, h, w, f'trim{t}')
def s_sieve():
    m = M(); base(m, 1); m.box(2, 4, 2, 12, 4, 12, 'case1', front='ctrl1', fit=True); posts(m, 1, 4, 11)
    m.box(1, 11, 1, 14, 2, 14, 'coil1', 'dark1'); m.box(3, 12.4, 3, 10, 1, 10, 'rock')
    for x, z, c in ((4, 5, 'star'), (9, 4, 'glow2'), (7, 9, 'glow1'), (11, 10, 'star')): m.box(x, 13.4, z, 1.6, 1.6, 1.6, c)
    m.box(5, 8, 5, 6, 3, 6, 'dark1'); return m
def s_kiln():
    m = M(); base(m, 1); m.box(1, 4, 1, 14, 8, 14, 'vent1', 'case1', 'case1'); m.box(4, 5, 14.6, 8, 5, 1, 'trim1'); m.box(5, 6, 15, 6, 3, 1, 'molten')
    m.box(3, 12, 3, 10, 1, 10, 'trim1'); m.box(4, 13, 4, 8, 1.4, 8, 'glow1')
    for a in (0, 1, 2, 3): m.box(8 - 3.4 + 6.4 * math.cos(a * math.pi / 2), 13.4, 8 - 3.4 + 6.4 * math.sin(a * math.pi / 2), 6.8, .8, 6.8, 'glass2', fit=True, rot=rotm('z', -.5 * math.cos(a * math.pi / 2)) @ rotm('x', .5 * math.sin(a * math.pi / 2)))
    return m
def s_fuser():
    m = M(); base(m, 2); m.box(1, 4, 1, 14, 3, 14, 'case2', 'plate2', 'vent2'); posts(m, 2, 7, 6)
    m.box(2, 7, 2, 12, 6, 12, 'glass2', fit=True); m.box(4, 8, 7, 4, 3, 3, 'molten'); m.box(8, 8, 7, 4, 3, 3, 'glow2'); m.box(6.8, 9, 6.8, 2.6, 2.6, 2.6, 'star')
    m.box(0, 13, 0, 16, 2, 16, 'case2', 'port2'); m.box(5, 4.4, 14.6, 6, 2.2, 1, 'glow2'); return m
def s_collector():
    m = M(); base(m, 3); m.box(3, 4, 3, 10, 2, 10, 'case3', 'plate3')
    for x in (0, 13):
        for z in (0, 13): m.box(x, 4, z, 3, 8, 3, 'coil3', 'trim3'); m.box(x + .5, 12, z + .5, 2, 2, 2, 'glow3')
    m.box(5.5, 8, 5.5, 5, 5, 5, 'void', rot=rotm('y', .5) @ rotm('x', .6))
    for i in range(18):
        a = i / 18 * 6.283; m.box(8 + 5.6 * math.cos(a) - .7, 10.2 + 1.2 * math.sin(a), 8 + 5.6 * math.sin(a) - .7, 1.4, .7, 1.4, 'glow3' if i % 3 else 'star', rot=rotm('y', -a))
    return m
def s_press():
    m = M(); base(m, 3); m.box(2, 4, 2, 12, 2, 12, 'case3', 'plate3', 'lamp3'); posts(m, 3, 4, 10, 2)
    m.box(0, 13, 0, 16, 3, 16, 'case3', 'vent3', 'case3'); m.box(5, 10.5, 5, 6, 2.5, 6, 'steel'); m.box(4, 9.6, 4, 8, 1, 8, 'trim3')
    m.box(6.4, 6.6, 6.4, 3.2, 3, 3.2, 'void', rot=rotm('y', .78)); m.box(5, 6, 5, 6, .5, 6, 'glow3'); m.box(6, 14, 15.6, 4, 1, 1, 'glow3'); return m
def s_battery():
    m = M(); base(m, 2); m.box(2, 4, 2, 12, 10, 12, 'glass2', fit=True)
    for i in range(3): m.box(4, 4.6 + i * 3, 4, 8, 2.2, 8, 'glow2')
    posts(m, 2, 4, 10); m.box(0, 13.6, 0, 16, 1.6, 16, 'case2', 'port2'); m.box(6, 15.2, 6, 4, 1, 4, 'trim2'); return m

# ---- multiblocks
def ground(m, w, d, e=1): m.W = 16 * w; m.box(-16 * e, -3, -16 * e, 16 * (w + 2 * e), 3, 16 * (d + 2 * e), 'slabside', 'slab')
def ring(m, cx, cy, cz, r, n, s, tx, plane='xz', alt=None):
    for i in range(n):
        a = i / n * math.tau; c, q = r * math.cos(a), r * math.sin(a); tt = alt if alt and i % 4 == 0 else tx
        if plane == 'xz': m.box(cx + c - s[0] / 2, cy - s[1] / 2, cz + q - s[2] / 2, *s, tt, rot=rotm('y', -a), em=tt.startswith('glow'))
        else: m.box(cx + c - s[0] / 2, cy + q - s[1] / 2, cz - s[2] / 2, *s, tt, rot=rotm('z', a), em=tt.startswith('glow'))
def m_drill():
    m = M(); ground(m, 3, 3); m.box(12, 0, 12, 24, .4, 24, 'rock')
    for x in (0, 2):
        for z in (0, 2):
            m.blk(x, 0, z, 'frame1')
            for y in (1, 2): m.box(x * 16 + 4, y * 16, z * 16 + 4, 8, 16, 8, 'coil1')
    for x in range(3):
        for z in range(3): m.blk(x, 3, z, 'frame1' if x != 1 and z != 1 else 'lamp1', 'plate1')
    m.blk(1, 0, 2, 'case1', front='ctrl1'); m.blk(2, 0, 1, 'port1')
    m.box(19, 64, 19, 10, 12, 10, 'vent1', 'case1'); m.box(17, 76, 17, 14, 3, 14, 'trim1'); m.box(22, 79, 22, 4, 6, 4, 'steel'); m.box(21, 85, 21, 6, 3, 6, 'glow1')
    m.box(20, 18, 20, 8, 30, 8, 'steel')
    for i in range(8): m.box(17 + i * .8, 18 - i * 2.2, 17 + i * .8, 14 - i * 1.6, 2.2, 14 - i * 1.6, 'steel' if i % 2 else 'trim1', rot=rotm('y', i * .45))
    return m
def m_dome():
    m = M(); ground(m, 5, 5)
    for x in range(5):
        for z in range(5):
            e = x in (0, 4) or z in (0, 4); c = x in (0, 4) and z in (0, 4)
            m.blk(x, 0, z, 'frame1' if c else ('lamp1' if (x + z) % 2 else 'case1'), 'plate1' if e else 'grass')
            if e and not c:
                m.blk(x, 1, z, 'glass2')
                m.blk(x, 2, z, 'glass2')
            if c:
                for y in (1, 2): m.box(x * 16 + 5, y * 16, z * 16 + 5, 6, 16, 6, 'coil1')
            if 1 <= x <= 3 and 1 <= z <= 3: m.blk(x, 3, z, 'glass2')
    m.box(80 - 32, 0, 80.1, 16, 16, 1, 'case1', front='ctrl1')
    for x, z, k in ((1, 1, 'crop'), (2, 1, 'crop'), (3, 1, 'melon'), (1, 3, 'melon'), (3, 3, 'crop'), (3, 2, 'crop'), (2, 3, 'crop')):
        if k == 'melon': m.box(x * 16 + 3, 16, z * 16 + 3, 10, 9, 10, 'melon')
        else:
            for a in (2, 7, 12):
                for b in (2, 7, 12): m.box(x * 16 + a, 16, z * 16 + b, 2, 11, 2, 'crop', 'leaf')
    m.box(37, 16, 37, 6, 18, 6, 'wood'); m.box(28, 32, 28, 24, 12, 24, 'leaf'); m.box(33, 44, 33, 14, 5, 14, 'leaf'); m.box(38, 64, 38, 4, 8, 4, 'trim1'); m.box(37, 72, 37, 6, 3, 6, 'glow1'); return m
def m_salvage():
    m = M(); ground(m, 3, 3)
    for x in range(3):
        for z in range(3): m.blk(x, 0, z, 'frame2' if x != 1 and z != 1 else 'port2', 'plate2')
    m.blk(1, 0, 2, 'case2', 'plate2', 'ctrl2'); m.box(12, 16, 12, 24, 5, 24, 'case2', 'plate2'); m.box(19, 21, 19, 10, 38, 10, 'coil2'); m.box(15, 34, 15, 18, 4, 18, 'trim2')
    m.box(17, 59, 17, 14, 5, 14, 'case2', 'port2'); m.box(21, 66, 21, 6, 6, 6, 'glow2', rot=rotm('y', .78) @ rotm('x', .6), em=True)
    ring(m, 24, 46, 24, 27, 40, (5, 3, 3), 'trim2', alt='glow2'); ring(m, 24, 64, 24, 17, 28, (4, 2, 3), 'case2', alt='glow2')
    for a, h, k in ((.3, 24, 'rock'), (1.3, 30, 'wood'), (2.6, 27, 'crop'), (3.6, 33, 'melon'), (5.1, 25, 'rock')): m.box(24 + 30 * math.cos(a) - 2.5, h, 24 + 30 * math.sin(a) - 2.5, 5, 5, 5, k, rot=rotm('y', a * 2))
    return m
def m_foundry():
    m = M(); ground(m, 5, 5)
    for x in range(5):
        for z in range(5):
            e = x in (0, 4) or z in (0, 4); c = x in (0, 4) and z in (0, 4)
            m.blk(x, 0, z, 'frame2' if c else 'case2' if (x + z) % 2 else 'vent2', 'plate2')
            if c:
                for y in (1, 2): m.blk(x, y, z, 'frame2')
                m.box(x * 16 + 3, 48, z * 16 + 3, 10, 14 if (x, z) != (0, 0) else 26, 10, 'vent2', 'dark2'); m.box(x * 16 + 2, 62 if (x, z) != (0, 0) else 74, z * 16 + 2, 12, 2, 12, 'trim2', 'molten')
            elif e: m.blk(x, 1, z, 'glass2' if x == 2 or z == 2 else 'case2'); m.box(x * 16, 32, z * 16, 16, 3, 16, 'trim2')
    m.box(18, 16, 18, 44, 14, 44, 'dark2', 'molten'); m.box(29, 38, 29, 22, 22, 22, 'star', rot=rotm('y', .6) @ rotm('x', .5), em=True)
    ring(m, 40, 48, 40, 23, 36, (5, 3, 3), 'trim2', alt='glow2'); m.box(32, 0, 80.1, 16, 16, 1, 'case2', front='ctrl2'); return m
def m_rift():
    m = M(); ground(m, 5, 3)
    for x in range(5):
        for z in range(3): m.blk(x, 0, z, 'frame3' if x in (0, 4) and z < 2 else 'case3' if x in (0, 4) else ('lamp3' if x != 2 else 'case3'), 'plate3', 'ctrl3' if (x, z) == (2, 2) else None)
    cx, cy, cz = 40, 52, 24
    ring(m, cx, cy, cz, 33, 30, (9, 7.4, 13), 'case3', 'xy', 'trim3'); ring(m, cx, cy, cz + 6.8, 33, 30, (3, 5, 1.4), 'glow3', 'xy')
    for i in range(-28, 29, 4):
        w = math.sqrt(29.5 ** 2 - i * i); m.box(cx - w, cy + i - 2, cz - .5, 2 * w, 4, 1, 'portal')
    for i in range(16): a = i * .72; r = 25 - i * 1.4; m.box(cx + r * math.cos(a) - 1.5, cy + r * math.sin(a) - 1.5, cz + 1 + i * .3, 3, 3, 1.5, 'star' if i % 3 == 0 else 'glow3', rot=rotm('z', a), em=True)
    m.box(cx - 5, cy - 5, cz - 1, 10, 10, 4, 'void', rot=rotm('z', .78))
    for x in (0, 4): m.box(x * 16 + 3, 16, 19, 10, 30, 10, 'coil3', 'trim3'); m.box(x * 16 + 5, 46, 21, 6, 6, 6, 'glow3', em=True)
    return m
def m_forge():
    m = M(); ground(m, 5, 5)
    for x in range(5):
        for z in range(5):
            c = x in (0, 4) and z in (0, 4); m.blk(x, 0, z, 'frame3' if c else 'case3' if (x + z) % 2 else 'lamp3', 'plate3')
            if c: m.box(x * 16 + 3, 16, z * 16 + 3, 10, 34, 10, 'coil3', 'trim3'); m.box(x * 16 + 2, 50, z * 16 + 2, 12, 3, 12, 'trim3'); m.box(x * 16 + 5, 55, z * 16 + 5, 6, 6, 6, 'glow3', rot=rotm('y', .78) @ rotm('x', .6), em=True)
    m.box(18, 16, 18, 44, 6, 44, 'case3', 'plate3'); m.box(22, 22, 22, 36, 6, 36, 'vent3', 'case3'); m.box(19, 28, 19, 42, 3, 42, 'trim3', 'grid', fit=True)
    for i in range(-1, 2):
        for k in range(-1, 2):
            if i or k: m.box(40 + i * 13 - 2, 33 + abs(i * k) * 2, 40 + k * 13 - 2, 4, 4, 4, ('glow2', 'crop', 'melon', 'steel')[(i * 3 + k) % 4], rot=rotm('y', i + k))
    for r in range(3): m.box(33, 47, 33, 14, 14, 14, 'star', rot=rotm('y', r * .55) @ rotm('x', r * .55), em=True)
    ring(m, 40, 54, 40, 17, 28, (4, 2, 2), 'trim3', alt='glow3'); m.box(32, 0, 80.1, 16, 16, 1, 'case3', front='ctrl3'); return m
def m_reactor():
    m = M(); ground(m, 7, 7, .5); N = 6
    for x in range(7):
        for y in range(7):
            for z in range(7):
                k = (x in (0, N)) + (y in (0, N)) + (z in (0, N))
                if (x, z) == (N, N) and 1 < y < 6: continue
                if k >= 2: m.blk(x, y, z, 'frame3' if k == 3 else ('lamp3' if (x + y + z) % 3 == 0 else 'case3'))
                elif y == 0: m.blk(x, 0, z, 'case3', 'plate3' if (x + z) % 2 else 'vent3')
    c = 56
    for s in (-1, 1):
        for ax in 'xz':
            if (s, ax) == (1, 'z'): continue
            w = dict(x=(18, 10, 10), z=(10, 10, 18))[ax]; o = [c, c, c]; o['xyz'.index(ax)] += s * 46
            m.box(o[0] - w[0] / 2, o[1] - 5, o[2] - w[2] / 2, *w, 'coil3', 'coil3'); o['xyz'.index(ax)] -= s * 11; m.box(o[0] - 3, o[1] - 3, o[2] - 3, 6, 6, 6, 'glow3', em=True)
    m.box(48, 16, 48, 16, 16, 16, 'coil3', 'trim3')
    for r in range(4): m.box(c - 14, c - 14, c - 14, 28, 28, 28, 'void', rot=rotm('y', r * .4) @ rotm('x', r * .4) @ rotm('z', r * .4))
    for r, n, s, t in ((24, 60, 3.4, 'star'), (27.5, 66, 3.2, 'molten'), (31, 72, 3, 'glow3'), (34, 80, 2.2, 'portal')):
        for i in range(n):
            a = i / n * math.tau; m.box(c + r * math.cos(a) - s / 2, c + r * .28 * math.sin(a + .6) - .6, c + r * math.sin(a) - s / 2, s, 1.2, s, t, rot=rotm('y', -a), em=True)
    m.box(48, 0, 112.1, 16, 16, 1, 'case3', front='ctrl3'); return m

# ---- the magic and tech details, laid over each machine
def gf(m, t, i, x, y, z, s): m.box(x, y, z, s, s, .3, 'none', 'none', f'gl{t}{i % 6}', fit=True)           # rune on a front face
def gs(m, t, i, x, y, z, s): m.box(x, y, z, .3, s, s, f'gl{t}{i % 6}', 'none', 'none', fit=True)           # rune on a right-hand face
def ls(m, t, i, x, y, z, s): m.box(m.W - x, y, z, .3, s, s, f'gl{t}{i % 6}', 'none', 'none', fit=True)      # rune on the machine's right-hand side
def sigil(m, t, cx, y, cz, r): m.box(cx - r, y, cz - r, 2 * r, .2, 2 * r, 'none', f'sigil{t}', 'none', fit=True)
def orbit(m, t, cx, cy, cz, r, n, s, a0=0, tilt=0):                                                         # runes floating in a circle, facing out
    for i in range(n):
        a = a0 + i / n * math.tau; m.box(cx + r * math.cos(a) - s / 2, cy - s / 2 + tilt * math.sin(a), cz + r * math.sin(a) - .15, s, s, .3, 'none', 'none', f'gl{t}{i % 6}', fit=True, rot=rotm('y', math.pi / 2 - a))
def crystal(m, t, x, y, z, s, seed=0):
    r = random.Random(seed)
    for i, (k, tl) in enumerate(((1, .06), (.68, .42), (.6, -.45), (.5, .5), (.42, -.4))):
        R0 = rotm('y', i * 1.35 + r.random()) @ rotm('z', tl); h = s * k * 2.6; w = s * (.62 if i == 0 else .46); p = R0 @ np.array([0, h / 2, 0]); q = R0 @ np.array([0, h, 0])
        m.box(x + p[0] - w / 2, y + p[1] - h / 2, z + p[2] - w / 2, w, h, w, f'crys{t}', fit=True, rot=R0)
        m.box(x + q[0] - w * .33, y + q[1] - w * .33, z + q[2] - w * .33, w * .66, w * .66, w * .66, f'crys{t}', fit=True, rot=R0 @ rotm('x', .78) @ rotm('z', .6))
def floatc(m, t, x, y, z, s): m.box(x - s / 2, y - s, z - s / 2, s, 2 * s, s, f'crys{t}', fit=True, rot=rotm('y', .78)); m.box(x - s * .32, y - s * 1.5, z - s * .32, s * .64, 3 * s, s * .64, f'crys{t}', fit=True, rot=rotm('y', .78))
def gauge(m, x, y, z, s): m.box(x, y, z, s, s, .5, 'none', 'none', 'gauge', fit=True)
def pipe(m, pts, w=2):
    for a, b in zip(pts, pts[1:]):
        lo = [min(p, q) - w / 2 for p, q in zip(a, b)]; m.box(*lo, *[abs(p - q) + w for p, q in zip(a, b)], 'pipe')
    for a in pts: m.box(a[0] - w * .7, a[1] - w * .7, a[2] - w * .7, w * 1.4, w * 1.4, w * 1.4, 'trim2')
def x_sieve(m): sigil(m, 1, 8, 13.6, 8, 5); [gf(m, 1, i, 2 + i * 3.2, .2, 16.1, 2.6) for i in range(4)]; [ls(m, 1, i, 0, .2, 2 + i * 3.2, 2.6) for i in range(4)]; pipe(m, [(14.9, 5, 5), (14.9, 9.5, 5), (14.9, 9.5, 11), (14.9, 5, 11)], 1.2)
def x_kiln(m): [ls(m, 1, i, 0, .1, 2 + i * 4.4, 2.7) for i in range(3)]; [gf(m, 1, i + 3, 2 + i * 4.4, .1, 16.1, 2.7) for i in range(3)]; [gf(m, 1, i + 2, 1.6 + i * 10.4, 7, 15.05, 2.4) for i in (0, 1)]; sigil(m, 1, 8, 14.5, 8, 3.8); floatc(m, 1, 8, 17.5, 8, 1.7)
def x_cell(m): orbit(m, 2, 8, 9, 8, 7.6, 8, 2.6, .3); sigil(m, 2, 8, 15.4, 8, 6.5); floatc(m, 2, 8, 18, 8, 1.6); gauge(m, 6.2, 0, 16.4, 3.6); [ls(m, 2, i, 0, .1, 2 + i * 4.4, 2.7) for i in range(3)]
def x_fuser(m): [gf(m, 2, i, 1.2 + i * 3.6, 13.1, 16, 1.8) for i in range(4)]; [ls(m, 2, i + 1, 0, 13.1, 1.2 + i * 3.6, 1.8) for i in range(4)]; sigil(m, 2, 8, 15.2, 8, 7.4); pipe(m, [(15.6, 5, 4), (15.6, 11.5, 4)], 1.3); pipe(m, [(15.6, 5, 11), (15.6, 11.5, 11)], 1.3); gauge(m, 1, 4.2, 15.05, 2.6); floatc(m, 2, 8, 18.2, 8, 1.5)
def x_collector(m): sigil(m, 3, 8, 6.2, 8, 7); [gf(m, 3, i, 2 + i * 4.4, .1, 16.1, 2.8) for i in range(3)]; [ls(m, 3, i + 3, 0, .1, 2 + i * 4.4, 2.8) for i in range(3)]; orbit(m, 3, 8, 10, 8, 9.6, 7, 2.2, .5)
def x_press(m): sigil(m, 3, 8, 6.7, 8, 5.8); [gf(m, 3, i, 1.6 + i * 9.8, 13.2, 16, 2.6) for i in (0, 1)]; [ls(m, 3, i, 0, 13.2, 2 + i * 4.2, 2.6) for i in range(3)]; crystal(m, 3, 4, 16, 4, 1.7, 1); crystal(m, 3, 12, 16, 11, 1.4, 4); gauge(m, 6.4, .1, 16.4, 3)
def x_drill(m):
    orbit(m, 1, 24, 40, 24, 15, 8, 6, .2); sigil(m, 1, 24, .6, 24, 24); pipe(m, [(6, 64, 40), (6, 70, 40), (18, 70, 40), (18, 70, 28)], 3); gauge(m, 20, 66, 34.2, 7)
    crystal(m, 1, 8, 64, 8, 5, 2); crystal(m, 1, 41, 64, 41, 4.6, 5); floatc(m, 1, 24, 95, 24, 3.4)
def x_dome(m):
    orbit(m, 1, 40, 57, 40, 34, 10, 6, .1); [crystal(m, 1, x, 48, z, 3.6, x + z) for x in (8, 72) for z in (8, 72)]
    ls(m, 1, 3, 0, 4, 36, 8); pipe(m, [(82, 8, 24), (82, 20, 24), (74, 20, 24)], 3); gauge(m, 50, 18, 80.2, 7)
def x_salvage(m):
    sigil(m, 2, 24, 21.2, 24, 23); orbit(m, 2, 24, 35, 24, 20, 8, 6, .3); crystal(m, 2, 7, 16, 41, 4.6, 3); crystal(m, 2, 41, 16, 7, 4.6, 8); gauge(m, 21, 15.8, 36.2, 6); pipe(m, [(42, 18, 41), (42, 26, 41), (30, 26, 41), (30, 26, 28)], 2.4); floatc(m, 2, 24, 84, 24, 3)
def x_foundry(m):
    orbit(m, 2, 40, 66, 40, 25, 9, 7, .2); sigil(m, 2, 40, 31, 40, 20)
    for i in (1, 3): gf(m, 2, i, i * 16 + 4, 20, 80.2, 8); ls(m, 2, i + 2, 0, 20, i * 16 + 4, 8)
    pipe(m, [(82, 8, 56), (82, 38, 56), (74, 38, 56)], 3); pipe(m, [(82, 8, 24), (82, 38, 24), (74, 38, 24)], 3); gauge(m, 20, 4, 80.2, 8); gauge(m, 52, 4, 80.2, 8)
def x_rift(m):
    [crystal(m, 3, x, 16, z, 6, x) for x, z in ((8, 41), (72, 41), (26, 42))]; pipe(m, [(14, 20, 38), (14, 30, 38), (14, 30, 30)], 3); gauge(m, 6, 4, 48.2, 8); gauge(m, 66, 4, 48.2, 8)
    for i in range(12): a = i / 12 * math.tau; m.box(40 + 42 * math.cos(a) - 3.5, 52 + 42 * math.sin(a) - 3.5, 24, 7, 7, .3, 'none', 'none', f'gl3{i % 6}', fit=True)
def x_forge(m):
    sigil(m, 3, 40, 16.2, 40, 39); orbit(m, 3, 40, 40, 40, 29, 12, 6, .1); [floatc(m, 3, 40 + 25 * math.cos(a), 62, 40 + 25 * math.sin(a), 2.6) for a in (0, 1.57, 3.14, 4.71)]
    for i in (1, 3): gf(m, 3, i, i * 16 + 4, 4, 80.2, 8); ls(m, 3, i + 2, 0, 4, i * 16 + 4, 8)
    pipe(m, [(20, 18, 70), (20, 18, 60), (20, 26, 60)], 3); gauge(m, 36, 21, 58.3, 8)
def x_reactor(m):
    sigil(m, 3, 56, 16.3, 56, 38); orbit(m, 3, 56, 56, 56, 44, 14, 8, .1); [crystal(m, 3, x, 112, z, 7, x + z) for x, z in ((8, 8), (104, 8), (104, 104), (8, 104))]; floatc(m, 3, 104, 72, 104, 5)
    crystal(m, 3, 104, 32, 104, 6, 7)
    for i in (1, 2, 4, 5): gf(m, 3, i, i * 16 + 3, 3, 112.2, 10); ls(m, 3, i + 2, 0, 3, i * 16 + 3, 10); gf(m, 3, i + 1, i * 16 + 3, 99, 112.2, 10); ls(m, 3, i, 0, 99, i * 16 + 3, 10)
    pipe(m, [(24, 19, 56), (40, 19, 56), (40, 24, 56)], 4); pipe(m, [(88, 19, 56), (72, 19, 56), (72, 24, 56)], 4)
MAGIC = {'s_battery': 'x_cell'}
def build(f): m = f(); globals()[MAGIC.get(f.__name__, 'x' + f.__name__[1:])](m); return m

# ---- cards
def font(s, b=False): 
    f = ImageFont.truetype('bahnschrift.ttf', s); f.set_variation_by_name('Bold' if b else 'Regular'); return f
def card(m, W, H, name, tag, line, tier, seed):
    im = Image.new('RGB', (W, H), (9, 11, 26)); d = ImageDraw.Draw(im); r = random.Random(seed)
    for _ in range(90):
        x, y, k = r.randrange(W), r.randrange(H), r.randrange(50, 170); d.rectangle((x, y, x + (k > 140), y + (k > 140)), fill=(k, k, min(255, k + 40)))
    vh = H - 118; g = Image.new('RGB', (W, H)); l = T[tier]['l']; ImageDraw.Draw(g).ellipse((W * .2, vh * .25, W * .8, vh * .95), fill=mul(l, .20)); im = Image.fromarray(np.clip(np.array(im).astype(int) + np.array(g.filter(ImageFilter.GaussianBlur(60))), 0, 255).astype('uint8'))
    c, a, e = render(m, W * 2, vh * 2, 50); big = lambda q: Image.fromarray(np.clip(q, 0, 255).astype('uint8')).resize((W, vh), Image.LANCZOS)
    im.paste(big(c), (0, 8), big(a * 255))
    glow = np.array(big(e).filter(ImageFilter.GaussianBlur(9))).astype(int) * .42 + np.array(big(e).filter(ImageFilter.GaussianBlur(26))) * .42
    full = np.array(im).astype(float); full[8:8 + vh] += glow[:]; im = Image.fromarray(np.clip(full, 0, 255).astype('uint8')); d = ImageDraw.Draw(im)
    tr = T[tier]['t']; d.rectangle((0, 0, W - 1, H - 1), outline=tr, width=2); d.line((18, H - 104, W - 18, H - 104), fill=mul(tr, .6))
    d.text((20, H - 94), name, font=font(27, 1), fill=(244, 244, 252)); tw = d.textlength(tag, font=font(17, 1)); d.text((W - 20 - tw, H - 88), tag, font=font(17, 1), fill=l)
    for i, s in enumerate(line.split('|')): d.text((20, H - 58 + i * 23), s, font=font(18), fill=(184, 190, 214))
    return im
def sheet(name, cards, cols, W, H):
    rows = -(-len(cards) // cols); g = 14; im = Image.new('RGB', (cols * W + (cols + 1) * g, rows * H + (rows + 1) * g), (4, 5, 12))
    for i, (f, *c) in enumerate(cards): im.paste(card(build(f), W, H, *c, i + 3), (g + i % cols * (W + g), g + i // cols * (H + g)))
    im.save(os.path.join(OUT, name)); print(name, im.size)
if __name__ == '__main__':
    sheet('1-single-blocks.png', [
        (s_sieve, 'Star Sieve', 'EARLY', 'Shakes cobble and gravel into ores|and Stardust, our first new material.', 1), (s_kiln, 'Solar Kiln', 'EARLY', 'Smelts several stacks at once.|Free power by day.', 1),
        (s_battery, 'Star Cell', 'MID', 'Stores power. Place several together|and they join into one.', 2), (s_fuser, 'Alloy Fuser', 'MID', 'Melts metals together into the|parts for bigger machines.', 2),
        (s_collector, 'Void Collector', 'LATE', 'Slowly gathers Void Matter|out of nothing.', 3), (s_press, 'Singularity Press', 'LATE', 'Crushes thousands of one item|into a singularity.', 3)], 3, 480, 500)
    sheet('2-multiblocks-early-mid.png', [
        (m_drill, 'Meteor Drill', 'EARLY   3 x 3 x 6', 'Pulls ores out of the ground below,|bound by a rune circle. No holes left.', 1), (m_dome, 'Biodome', 'EARLY   5 x 5 x 5', 'Sun crystals grow crops and trees|by themselves: food, wood, seeds.', 1),
        (m_salvage, 'Salvage Beacon', 'MID   3 x 3 x 5', 'Pulls in dropped items and mob loot|from a wide area, and sorts them.', 2), (m_foundry, 'Star Foundry', 'MID   5 x 5 x 5', 'Smelts and alloys in bulk|around a captured star.', 2)], 2, 720, 700)
    sheet('3-multiblocks-late.png', [
        (m_rift, 'Rift Extractor', 'LATE   5 x 3 x 6', 'Feed it Rift boss drops, get|rare materials back.', 3), (m_forge, 'Star Forge', 'LATE   5 x 5 x 5', 'The giant 9 x 9 crafting table|for ultimate gear.', 3),
        (m_reactor, 'Hollow Reactor', 'ENDGAME   7 x 7 x 7', 'A caged black hole. Feed it matter|for enormous power.', 3)], 3, 640, 700)
