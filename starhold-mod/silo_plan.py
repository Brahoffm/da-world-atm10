"""The four silos: shaped from small cubes, turned into models of three by three by three blocks and a list of what is solid where.
Run by gen.py. x runs to the right, z towards whoever stands at the controller, (0, 0) is the middle of the silo; one is one block."""
import math
import numpy as np
from PIL import Image
S = 6; W = 11; TALL = {'plain': 16, 'gas': 14, 'hot': 17, 'cold': 13}; KINDS = list(TALL); SOLID = 4
MAT = ['', 'silo', 'orange', 'rigd', 'rig', 'dark', 'yellow', 'beacon', 'grate', 'hole', 'light', 'white', 'press', 'pressd', 'red', 'steel', 'cinder', 'melt', 'rust', 'night', 'nightd', 'ice', 'frost', 'dusk', 'concrete', 'green']
RGB = {'silo': (196, 200, 204), 'orange': (222, 112, 34), 'rigd': (56, 64, 80), 'rig': (92, 106, 128), 'dark': (43, 48, 60), 'yellow': (236, 184, 48), 'beacon': (255, 74, 62), 'grate': (98, 104, 112), 'hole': (6, 5, 10), 'light': (150, 158, 170), 'white': (222, 224, 220), 'press': (44, 124, 126), 'pressd': (26, 76, 82), 'red': (188, 46, 40), 'steel': (74, 84, 100),
 'cinder': (62, 48, 50), 'melt': (255, 150, 40), 'rust': (128, 78, 54), 'night': (48, 46, 86), 'nightd': (30, 28, 54), 'ice': (150, 205, 240), 'frost': (206, 230, 246), 'dusk': (120, 140, 255), 'concrete': (150, 150, 148), 'green': (120, 255, 120)}
LIT = {'beacon', 'melt', 'dusk', 'green'}; M = {n: i for i, n in enumerate(MAT)}
CS = lambda a: (math.cos(math.radians(a)), math.sin(math.radians(a)))

class Vox:
    def __init__(s, tall, res): s.S = res; s.lo = np.array((-5.5, 0, -5.5)); s.n = np.array((W * res, tall * res, W * res)); s.g = np.zeros(s.n, np.uint8)
    def box(s, x0, y0, z0, x1, y1, z1, m):
        a = np.clip(np.round((np.array([x0, y0, z0]) - s.lo) * s.S).astype(int), 0, s.n); b = np.clip(np.round((np.array([x1, y1, z1]) - s.lo) * s.S).astype(int), 0, s.n); b = np.where((b == a) & (np.array([x1, y1, z1]) - s.lo > 0), np.minimum(a + 1, s.n), b) if m else b; s.g[a[0]:b[0], a[1]:b[1], a[2]:b[2]] = M[m] if m else 0
    def where(s, lo, hi, f, m):
        a = np.clip(np.floor((np.array(lo, float) - s.lo) * s.S).astype(int), 0, s.n); b = np.clip(np.ceil((np.array(hi, float) - s.lo) * s.S).astype(int), 0, s.n)
        if (b <= a).any(): return
        P = np.meshgrid(*[(np.arange(a[i], b[i]) + .5) / s.S + s.lo[i] for i in range(3)], indexing='ij'); s.g[a[0]:b[0], a[1]:b[1], a[2]:b[2]][f(*P)] = M[m] if m else 0
    def line(s, p, q, r, m):
        p = np.array(p, float); q = np.array(q, float); d = q - p; r = max(r, .55 / s.S)
        def f(X, Y, Z): t = np.clip(((X - p[0]) * d[0] + (Y - p[1]) * d[1] + (Z - p[2]) * d[2]) / (d @ d), 0, 1); return (X - p[0] - t * d[0]) ** 2 + (Y - p[1] - t * d[1]) ** 2 + (Z - p[2] - t * d[2]) ** 2 <= r * r
        s.where(np.minimum(p, q) - r, np.maximum(p, q) + r, f, m)
    def cyl(s, c, r, h, m, ax=1):
        c = np.array(c, float); o = [i for i in range(3) if i != ax]; lo = c.copy(); hi = c.copy(); lo[o] -= r; hi[o] += r; hi[ax] += max(h, 1 / s.S)
        s.where(lo, hi, lambda *P: ((P[o[0]] - c[o[0]]) ** 2 + (P[o[1]] - c[o[1]]) ** 2 <= r * r) & (P[ax] >= c[ax]) & (P[ax] < c[ax] + max(h, 1 / s.S)), m)
    def ball(s, c, r, m): s.where(np.array(c) - r, np.array(c) + r, lambda X, Y, Z: (X - c[0]) ** 2 + (Y - c[1]) ** 2 + (Z - c[2]) ** 2 <= r * r, m)
    def ring(s, c, n, R, a, b, m, cut=None):
        n = np.array(n, float); n /= np.linalg.norm(n); c = np.array(c, float); a, b = max(a, .5 / s.S), max(b, .5 / s.S)
        def f(X, Y, Z): P = (X - c[0], Y - c[1], Z - c[2]); h = P[0] * n[0] + P[1] * n[1] + P[2] * n[2]; q = np.sqrt(np.maximum(P[0] ** 2 + P[1] ** 2 + P[2] ** 2 - h * h, 0)); k = (np.abs(q - R) < a) & (np.abs(h) < b); return k & cut(*P) if cut else k
        s.where(c - R - a - b, c + R + a + b, f, m)
    def tower(s, x, z, r, y0, y1, w0, w1, step, m, thin):
        n = round((y1 - y0) / step); P = [[np.array((x + a * (w0 + (w1 - w0) * i / n) / 2, y0 + (y1 - y0) * i / n, z + b * (w0 + (w1 - w0) * i / n) / 2)) for a, b in ((-1, -1), (1, -1), (1, 1), (-1, 1))] for i in range(n + 1)]
        for i in range(n):
            for k in range(4): j = (k + 1) % 4; s.line(P[i][k], P[i + 1][k], r, m); s.line(P[i][k], P[i + 1][j], thin, m); s.line(P[i][j], P[i + 1][k], thin, m); s.line(P[i + 1][k], P[i + 1][j], thin, m)

def pad(v):
    v.box(-5.5, 0, -5.5, 5.5, .33, 5.5, 'concrete')
    for k in np.arange(-5.5, 5.4, 1):
        for q in (-5.5, 5.17): v.box(k, .17, q, k + .5, .33, q + .33, 'yellow'); v.box(q, .17, k, q + .33, .33, k + .5, 'yellow'); v.box(k + .5, .17, q, k + 1, .33, q + .33, 'dark'); v.box(q, .17, k + .5, q + .33, .33, k + 1, 'dark')
def outlets(v, m):
    """a pipe out to the middle of the other three sides: that is where docks look right"""
    for x, z in ((1, 0), (-1, 0), (0, -1)):
        v.line((x * 2, .55, z * 2), (x * 5.2, .55, z * 5.2), .3, 'steel'); a, b = x * 5, z * 5; v.box(a - .5, .1, b - .5, a + .5, 1, b + .5, 'dark'); q = .33; v.box(a - (q if z else .5), .2, b - (q if x else .5), a + (q if z else .5), .87, b + (q if x else .5), m)
def ladder(v, x, z, y1):
    for s in (-.42, .42): v.box(x + s - .08, .33, z, x + s + .08, y1 + 1, z + .17, 'yellow')
    for i in range(int(y1 * 2)): v.box(x - .4, .5 + i * .5, z, x + .4, .5 + i * .5 + .17, z + .17, 'yellow')
def walk(v, y, r, w, gap, low=.3):
    v.ring((0, y, 0), (0, 1, 0), r + w / 2, w / 2, .1, 'grate')
    for h in (.55, 1.05): v.ring((0, y + h, 0), (0, 1, 0), r + w - .08, .09, .07, 'yellow')
    for a in range(0, 360, 15): c, s = CS(a); v.box((r + w - .08) * c - .09, y, (r + w - .08) * s - .09, (r + w - .08) * c + .09, y + 1.05, (r + w - .08) * s + .09, 'yellow')
    x, z = gap; v.box(x - .5, y - low, z - .02, x + .5, y + 1.4, z + 1.5, None)                                   # where the ladder comes through
def pump(v, m):
    q = -3.7; B = v.box; B(q - 1, .3, 3.6, q + 1, .6, 5.1, 'dark'); B(q - .9, .6, 3.75, q + .2, 1.75, 4.95, m); v.cyl((q + .2, 1.15, 4.35), .45, .75, 'steel', 0); v.cyl((q - .3, 1.7, 4.35), .22, .75, 'dark'); v.line((q + .6, 1.15, 4.1), (q + .6, 1.15, 2), .2, 'steel')
def window(v, x, y0, y1, z, m='dark', e=.3): v.box(-x - e, y0 - e, z - 1.2, x + e, y1 + e, z + .17, m); v.box(-x, y0, z - .34, x, y1, z + .2, None); v.box(-x, y0, z - .5, x, y1, z - .33, 'hole')
def plain(v):
    pad(v); outlets(v, 'orange')
    for a in range(0, 360, 60): c, s = CS(a); v.box(3 * c - .4, 0, 3 * s - .4, 3 * c + .4, 1.6, 3 * s + .4, 'dark')
    v.cyl((0, 1.3, 0), 3.6, 9.2, 'silo'); [v.cyl((0, y, 0), 3.8, .5, 'orange') for y in (1.3, 5.6, 10.1)]; [v.cyl((0, y, 0), 3.72, .17, 'rigd') for y in (2.8, 4.2, 7.1, 8.6)]
    for i in range(5): v.cyl((0, 10.6 + .4 * i, 0), 3.5 - .62 * i, .4, 'rig')
    v.cyl((0, 12.6, 0), .6, .7, 'yellow'); v.line((0, 13, 0), (0, 15.2, 0), .12, 'light'); v.ball((0, 15.4, 0), .3, 'beacon'); window(v, .5, 2.33, 9.5, 4)
    walk(v, 10.5, 3.6, 1.1, (2, 3.5)); ladder(v, 2, 3.5, 10.6); pump(v, 'orange')
def gas(v):
    pad(v); outlets(v, 'yellow')
    for a in range(0, 360, 60): c, s = CS(a); v.line((4.3 * c, 0, 4.3 * s), (3.9 * c, 5.6, 3.9 * s), .36, 'white'); v.cyl((4.3 * c, 0, 4.3 * s), .7, .5, 'dark')
    for k in range(6): (p, q), (r, s) = CS(60 * k), CS(60 + 60 * k); v.line((4.3 * p, .6, 4.3 * q), (4 * r, 4.6, 4 * s), .13, 'red'); v.line((4.3 * r, .6, 4.3 * s), (4 * p, 4.6, 4 * q), .13, 'red')
    v.ball((0, 6, 0), 4.4, 'press'); v.ring((0, 6, 0), (0, 1, 0), 4.45, .3, .35, 'yellow'); [v.ring((0, 6, 0), n, 4.38, .16, .12, 'light') for n in ((1, 0, 0), (1, 0, 1.7), (1.7, 0, -1))]
    v.ring((0, 6, 0), (0, 0, 1), 1.5, .5, 4.8, 'dark', lambda X, Y, Z: Z > 3.3); disc = lambda r: lambda X, Y, Z: X ** 2 + (Y - 6) ** 2 < r * r; v.where((-1.2, 4.8, 4.34), (1.2, 7.2, 5.4), disc(1.02), None); v.where((-1.2, 4.8, 4.1), (1.2, 7.2, 4.34), disc(1.02), 'hole')
    v.cyl((0, 10.2, 0), 1.5, .35, 'yellow'); v.cyl((0, 10.5, 0), .5, 1.4, 'dark'); v.cyl((0, 11.8, 0), .75, .35, 'orange'); v.line((1.1, 10.5, 0), (1.1, 13.2, 0), .12, 'light'); v.ball((1.1, 13.4, 0), .28, 'beacon'); v.cyl((0, 0, 0), .8, 2, 'pressd')
    k = v.g.copy(); walk(v, 6.4, 4.4, .95, (3, 3.5), 1); f = v.g[int(3.9 * v.S):int(7.1 * v.S), :, int(9.6 * v.S):]; f[:] = k[int(3.9 * v.S):int(7.1 * v.S), :, int(9.6 * v.S):]; ladder(v, 3, 3.5, 6.5); pump(v, 'yellow')           # the walkway stops at either side of the window
def hot(v):
    pad(v); outlets(v, 'red'); v.box(-4, 0, -4, 4, 1, 4, 'cinder')
    for i in range(20):
        y = 1 + i * .5; r = 3.7 - .5 * math.sin(i / 19 * math.pi); v.cyl((0, y, 0), r, .5, 'cinder')
        if i % 4 == 2: v.cyl((0, y, 0), r + .17, .34, 'melt')
    v.cyl((0, 11, 0), 3.9, .8, 'rust'); v.cyl((0, 11.8, 0), 2.4, .34, 'melt'); v.ring((0, 11.95, 0), (0, 1, 0), 2.7, .35, .4, 'dark')
    for a in range(0, 360, 45): c, s = CS(a); a % 90 and v.line((4.2 * c, .9, 4.2 * s), (4.2 * c, 11, 4.2 * s), .26, 'orange'); [v.line((3.1 * c, y, 3.1 * s), (4.2 * c, y, 4.2 * s), .2, 'dark') for y in (3, 8)]
    v.tower(0, 0, .3, .33, 12, 8.6, 7.6, 2.9, 'red', .15); window(v, .75, 2.33, 6.33, 4.4, e=.35); [v.box(-.75, y, 4.24, .75, y + .17, 4.5, 'dark') for y in (3.33, 4.33, 5.33)]
    v.line((3.9, .3, -4.1), (3.9, 16, -4.1), .36, 'dark'); v.tower(3.9, -4.1, .24, .33, 15, 1.7, 1.3, 1.7, 'red', .1); v.cyl((3.9, 15.9, -4.1), .55, .45, 'yellow'); v.line((3.9, 14, -4.1), (1.5, 11.6, -1.5), .2, 'steel')
    walk(v, 11.9, 3.9, 1.1, (3, 4.5)); v.box(1.5, 11.8, 3, 2.5, 12, 5.4, 'grate'); v.box(1.5, 12, 3, 2.6, 13.1, 5.4, None); [v.box(1.5, h, 5.23, 2.5, h + .17, 5.4, 'yellow') for h in (12.4, 12.9)]; v.box(3.5, 11.7, 5.23, 3.67, 13, 5.4, 'yellow'); [v.box(3.5, h, 4.4, 3.67, h + .17, 5.4, 'yellow') for h in (12.4, 12.9)]; v.box(1.5, 12, 5.23, 1.67, 13, 5.4, 'yellow'); ladder(v, 3, 4.5, 12); pump(v, 'orange')
def cold(v):
    pad(v); outlets(v, 'ice'); v.cyl((0, 0, 0), 4.3, 1, 'nightd'); v.cyl((0, 1, 0), 3.7, 6, 'night'); dome = lambda r: lambda X, Y, Z: (X ** 2 + Z ** 2 + ((Y - 7) * 1.1) ** 2 < r * r) & (Y >= 7); v.where((-4, 7, -4), (4, 11.2, 4), dome(3.9), 'frost'); r = np.random.RandomState(5); q = r.rand(*(v.n // 3 + 1)); q = q.repeat(3, 0).repeat(3, 1).repeat(3, 2)[:v.n[0], :v.n[1], :v.n[2]]; v.g[(v.g == M['frost']) & (q > .36)] = M['night']
    for y in (1.5, 2.7, 3.9, 5.1, 6.3): v.ring((0, y, 0), (0, 1, 0), 3.9, .24, .2, 'ice')
    for a in range(0, 360, 45): c, s = CS(a + 22.5); v.line((4.1 * c, .8, 4.1 * s), (4.1 * c, 7, 4.1 * s), .24, 'light'); v.line((3.9 * c, 7.1, 3.9 * s), (.8 * c, 10.5, .8 * s), .2, 'frost')
    v.cyl((0, 10.3, 0), 1, .6, 'light'); v.ball((0, 11.5, 0), .6, 'dusk'); window(v, .85, 2, 5.67, 4.4, 'nightd', .4); v.box(-.08, 2, 4.24, .08, 5.67, 4.5, 'light'); walk(v, 7, 3.95, 1.05, (3, 3.5)); ladder(v, 3, 3.5, 7.1); pump(v, 'light')
    for _ in range(46): a = r.uniform(0, 360); d = r.uniform(4.2, 5.1); c, s = CS(a); v.box(d * c, .33, d * s, d * c + .5, .5, d * s + .5, 'frost')
SHAPE = dict(plain=plain, gas=gas, hot=hot, cold=cold)
LADDER = {'plain': (2, 4, 11), 'gas': (3, 4, 7), 'hot': (3, 5, 12), 'cold': (3, 4, 8)}                                   # cell and how many of them
VIEW = {'plain': [.5, 2.33, 9.5, 3.69], 'gas': [0, 4.98, 7.02, 4.52, 1.02], 'hot': [.75, 2.33, 6.33, 4.09], 'cold': [.85, 2, 5.67, 4.09]}   # half width, bottom, top, how far to the front, and the radius of a round one
LAMP = {'plain': [0, 15.4, 0], 'gas': [1.1, 13.4, 0], 'hot': [3.9, 16.4, -4.1], 'cold': [0, 11.5, 0]}
def make(kind, res):
    v = Vox(TALL[kind], res); SHAPE[kind](v); v.box(-.5, 0, 4.5, .5, 1, 5.5, None); x, z, n = LADDER[kind]; return v.g     # the controller stands there
def outside(g):
    """air that can be reached from outside"""
    a = np.pad(g == 0, 1, constant_values=True); o = np.zeros_like(a); o[0] = o[-1] = True; o[:, -1] = True; o[:, :, 0] = o[:, :, -1] = True; o &= a
    while True:
        n = o.copy()
        for ax in range(3): n |= np.roll(n, 1, ax); n |= np.roll(n, -1, ax)
        n &= a; n[:, 0] &= False
        if (n == o).all(): return n[1:-1, 1:-1, 1:-1]
        o = n
FACES = (('east', 0, 1), ('west', 0, -1), ('up', 1, 1), ('down', 1, -1), ('south', 2, 1), ('north', 2, -1))
def quads(g):
    """flat pieces no bigger than one block: face, corner, corner, colour, shade"""
    air = outside(g); solid = (np.pad(g, 3) > 0).astype(np.float32); out = []; C = np.cumsum(np.cumsum(np.cumsum(np.pad(solid, ((1, 0),) * 3), 0), 1), 2)
    def near(ax, sg):
        """how much stands close in front of each face"""
        lo = np.array((-2, -2, -2)); hi = np.array((3, 3, 3)); lo[ax], hi[ax] = ((1, 4) if sg > 0 else (-3, 0)); n = g.shape; i = [np.arange(n[k]) + 3 for k in range(3)]
        def at(a, b, c): return C[np.ix_(i[0] + a, i[1] + b, i[2] + c)]
        return (at(hi[0], hi[1], hi[2]) - at(lo[0], hi[1], hi[2]) - at(hi[0], lo[1], hi[2]) - at(hi[0], hi[1], lo[2]) + at(lo[0], lo[1], hi[2]) + at(lo[0], hi[1], lo[2]) + at(hi[0], lo[1], lo[2]) - at(lo[0], lo[1], lo[2])) / 75
    for name, ax, sg in FACES:
        front = np.pad(air, 1, constant_values=True); front = np.roll(front, -sg, ax)[1:-1, 1:-1, 1:-1]; show = (g > 0) & front
        if name == 'down': show[:, 0] = False
        dark = np.digitize(near(ax, sg), (.2, .42)); key = np.where(show, g.astype(int) * 4 + dark, 0); u, w = [k for k in range(3) if k != ax]
        for d in range(g.shape[ax]):
            q = np.take(key, d, ax).copy()
            for a in range(q.shape[0]):
                b = 0
                while b < q.shape[1]:
                    k = q[a, b]
                    if not k: b += 1; continue
                    e = b + 1
                    while e < q.shape[1] and e % S and q[a, e] == k: e += 1
                    f = a + 1
                    while f < q.shape[0] and f % S and (q[f, b:e] == k).all(): f += 1
                    q[a:f, b:e] = 0; lo = [0] * 3; hi = [0] * 3; lo[ax] = hi[ax] = d + (sg > 0); lo[u], hi[u], lo[w], hi[w] = a, f, b, e; out.append((name, tuple(lo), tuple(hi), k // 4, k % 4, d)); b = e
    return out
def textures(btex):
    Y, X = np.mgrid[0:16, 0:16]
    for i, n in enumerate(MAT[1:]):
        r = np.random.RandomState(i + 11); v = 1 + (r.rand(16, 16) - .5) * (.05 if n in ('silo', 'white', 'hole') else .14)
        if n in ('silo', 'press', 'night', 'rig', 'steel'): v[Y == 15] -= .13; v[Y == 0] += .06; v[(Y == 13) & (X % 4 == 1)] += .12; v[X == 15] -= .08
        if n in ('cinder', 'rust'): v[Y % 5 == 4] -= .25; v[((X + (Y // 5 % 2) * 4) % 8 == 7) & (Y % 5 < 4)] -= .2
        if n == 'grate': v[(X % 3 == 1) & (Y % 3 == 1)] -= .45
        if n in ('ice', 'frost', 'melt', 'dusk'): v += .12 * np.sin(X * .8 + 2 * np.sin(Y * .5))
        a = np.zeros((16, 16, 4)); a[..., :3] = np.clip(np.array(RGB[n]) * v[..., None], 0, 255); a[..., 3] = 255; btex('silo_' + n, a)
SHADE = ('FFFFFFFF', 'FFC4C6D2', 'FF8C8EA0')
def write(js, btex, assets, ident):
    """models, block states and silos.json; returns how many pieces each has"""
    textures(btex); info, count, variants = {}, {}, {}; tex = {n: f'{ident}:block/silo_{n}' for n in MAT[1:]}; P = 16 / S
    for kind in KINDS:
        g = make(kind, S); qs = quads(g); count[kind] = len(qs); bins = {}
        for name, lo, hi, m, dark, d in qs: at = [int(max(min((lo[i] + hi[i]) / 2, g.shape[i] - .01), 0) // S // 3) if FACES_AX[name] != i else d // S // 3 for i in range(3)]; bins.setdefault(tuple(at), []).append((name, lo, hi, m, dark))
        for (gx, gy, gz), l in bins.items():
            o = np.array((gx * 3 + 1, gy * 3 + 1, gz * 3 + 1)) * 16; el = []; used = {'silo'}
            for name, lo, hi, m, dark in l:
                a = [round(lo[i] * P - o[i], 3) for i in range(3)]; b = [round(hi[i] * P - o[i], 3) for i in range(3)]; ax = FACES_AX[name]; u, w = {0: (2, 1), 1: (0, 2), 2: (0, 1)}[ax]; span = lambda i: [round((lo[i] % S) * P, 3), round((lo[i] % S + hi[i] - lo[i]) * P, 3)]; U, V = span(u), span(w); V = [16 - V[1], 16 - V[0]] if w == 1 else V; f = {'uv': [U[0], V[0], U[1], V[1]], 'texture': '#' + MAT[m]}; used.add(MAT[m])
                f['neoforge_data'] = {'block_light': 15, 'sky_light': 15, 'ambient_occlusion': False} if MAT[m] in LIT else {'color': SHADE[dark]} if dark else None
                if f['neoforge_data'] is None: del f['neoforge_data']
                el.append({'from': a, 'to': b, 'faces': {name: f}})
            part = gy * 16 + gz * 4 + gx; js(assets + f'models/block/silo/{kind}_{part}.json', {'ambientocclusion': False, 'textures': {'particle': tex['silo'], **{n: tex[n] for n in sorted(used)}}, 'elements': el}); variants[kind, part] = f'{ident}:block/silo/{kind}_{part}'
        c = make(kind, SOLID); mask = []
        for y in range(TALL[kind]):
            for z in range(W):
                for x in range(W): q = c[x * 4:x * 4 + 4, y * 4:y * 4 + 4, z * 4:z * 4 + 4] > 0; mask.append('%x' % sum(1 << int(i) for i in np.flatnonzero(q.ravel())))                         # bit 16x + 4y + z
        info[kind] = {'tall': TALL[kind], 'solid': ' '.join(mask), 'parts': sorted(p for k, p in variants if k == kind), 'ladder': LADDER[kind], 'view': VIEW[kind], 'lamp': LAMP[kind]}
    js(assets + 'models/block/silo/none.json', {'textures': {'particle': tex['silo']}}); v = {}
    for kind in KINDS:
        for part in range(96):
            for f, y in (('south', 0), ('west', 90), ('north', 180), ('east', 270)): m = variants.get((kind, part)); v[f'facing={f},kind={kind},part={part}'] = {'model': m or f'{ident}:block/silo/none', **({'y': y} if m and y else {})}
    js(assets + 'blockstates/silo_frame.json', {'variants': v}); [js(assets + f'blockstates/{b}.json', {'variants': {'': {'model': f'{ident}:block/silo/none'}}}) for b in ('silo_shell', 'silo_ladder')]; return info, count
FACES_AX = {n: a for n, a, _ in FACES}
if __name__ == '__main__':
    import time
    for k in KINDS: t = time.time(); print(k, len(quads(make(k, S))), 'pieces', sum((make(k, SOLID).reshape(11, 4, TALL[k], 4, 11, 4) > 0).any((1, 3, 5)).ravel()), 'blocks', round(time.time() - t, 1), 's')
