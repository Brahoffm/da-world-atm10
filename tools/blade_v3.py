"""The Void Scythe's energy blade, dark-saber style: a smooth crescent of black energy with a crackling white-violet
edge and a violet halo. The core and edge are pixel cuboids like blade_v2; the crackle is animated."""
import math, random
import numpy as np

PX = 0.6
X0, Y0, NX, NY = -15.0, 6.0, 74, 58
JOINT = (21.0, 23.0)
R = 30.0; O = (21.0 - R * math.cos(math.radians(60)), 23.0 - R * math.sin(math.radians(60)))
A0, A1 = 63.0, 113.0

gx = X0 + (np.arange(NX) + 0.5) * PX; gy = Y0 + (np.arange(NY) + 0.5) * PX
GX, GY = np.meshgrid(gx, gy)
_dx, _dy = GX - O[0], GY - O[1]
RHO = np.hypot(_dx, _dy); TH = np.degrees(np.arctan2(_dy, _dx)) % 360
T = (TH - A0) / (A1 - A0)
W = 5.2 * np.clip(1 - T, 0, 1) ** 0.62 * np.clip(T / 0.05 + 0.5, 0, 1) * (1 - np.clip((T - 0.75) / 0.25, 0, 1) ** 1.4 * 0.75) + 0.05
INNER = R - 0.45 * W - np.where(T > 0.78, np.clip((T - 0.8) / 0.2, 0, 1) ** 2.2 * 2.0, 0)
OUTER = R + 0.55 * W
MASK = (T >= 0) & (T <= 1) & (RHO >= INNER) & (RHO <= OUTER)
MASK &= np.hypot(GX - JOINT[0], GY - JOINT[1]) > 2.4

def _erode(m):
    e = m.copy(); e[1:, :] &= m[:-1, :]; e[:-1, :] &= m[1:, :]; e[:, 1:] &= m[:, :-1]; e[:, :-1] &= m[:, 1:]
    return e
E1 = _erode(MASK); E2 = _erode(E1)
CLASS = np.zeros(MASK.shape, int)
def _dilate(m):
    d = m.copy(); d[1:, :] |= m[:-1, :]; d[:-1, :] |= m[1:, :]; d[:, 1:] |= m[:, :-1]; d[:, :-1] |= m[:, 1:]
    return d
D1 = _dilate(MASK); D2 = _dilate(D1)
CLASS[D2] = 5; CLASS[D1] = 4                            # 4, 5: the halo, two shells of translucent violet light
CLASS[MASK] = 2; CLASS[E1] = 3; CLASS[E2] = 1          # 2 white edge, 3 violet edge, 1 black core
NBAND = 8
BAND = np.clip((T * NBAND).astype(int), 0, NBAND - 1)

CORE = (6, 2, 12)
HALO1 = (150, 70, 255); HALO2 = (90, 30, 190)     # drawn translucent in game
def edge_colours(frame, frames, b):
    """The edge flickers: each band hums at its own rate, and now and then flares white."""
    rnd = random.Random(frame * 31 + b * 7)
    hum = 0.75 + 0.25 * math.sin(2 * math.pi * frame / frames * 3 + b * 1.7)
    flare = 1.0 if rnd.random() < 0.18 else 0.0
    k = min(1, hum + 0.3 * flare)
    white = (int(200 + 55 * k), int(170 + 85 * k), 255)
    violet = (int(120 + 80 * k), int(40 + 90 * k * flare + 30 * k), 255)
    return white, violet

def parts():
    key = np.zeros(MASK.shape, object)
    for j in range(NY):
        for i in range(NX):
            c = CLASS[j, i]
            if c: key[j, i] = (c, int(BAND[j, i]) if c in (2, 3) else 0)
    done = np.zeros(MASK.shape, bool); out = []
    DEPTH = {1: (7.55, 8.45), 2: (7.3, 8.7), 3: (7.42, 8.58), 4: (7.5, 8.5), 5: (7.62, 8.38)}
    for j in range(NY):
        for i in range(NX):
            if done[j, i] or not key[j, i]: continue
            kk = key[j, i]; k = i
            while k < NX and not done[j, k] and key[j, k] == kk: k += 1
            h = 1
            while j + h < NY and all(key[j + h, x] == kk and not done[j + h, x] for x in range(i, k)): h += 1
            done[j:j + h, i:k] = True
            c, b = kk; z0, z1 = DEPTH[c]
            look = {1: CORE, 2: ('ew', b), 3: ('ev', b), 4: HALO1, 5: HALO2}[c]
            out.append({'from': (X0 + i * PX, Y0 + j * PX, z0), 'to': (X0 + k * PX, Y0 + (j + h) * PX, z1), 'rot': None,
                        'look': look, 'glow': c != 1})
    return out

EDGE_PTS = [(GX[j, i], GY[j, i], float(T[j, i])) for j in range(NY) for i in range(NX) if CLASS[j, i] == 2]
def arcs(frame, n=4):
    """Crackling arcs: short zig-zags jumping off the edge, different every frame (pixel points in the model plane)."""
    rnd = random.Random(frame * 977); pts = []
    for _ in range(n):
        x, y, t = rnd.choice(EDGE_PTS)
        a = math.atan2(y - O[1], x - O[0]) + (0 if rnd.random() < 0.5 else math.pi)   # out from either edge
        a += rnd.uniform(-0.6, 0.6)
        for s in range(rnd.randint(3, 6)):
            a += rnd.uniform(-0.9, 0.9)
            x += math.cos(a) * 0.9; y += math.sin(a) * 0.9
            pts.append((x, y))
    return pts
