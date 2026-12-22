"""The Void Scythe's second blade, drawn as a pixel mask in the model plane and built from cuboids (greedy-merged
rectangles), so it reads like an extruded pixel sprite: a jet-black body, a raised two-tone violet rim that glows,
pulsing lightning veins, a raked sawtooth spine, a serrated cutting edge and a lightning-bolt spike past the
black hole. blade_v2(frame) returns element dicts in the same form as voidscythe_3d_mock.ELEMENTS."""
import math
import numpy as np
from PIL import Image, ImageDraw

PX = 0.6                                   # one blade pixel, in model units
X0, Y0, NX, NY = -15.0, 6.0, 74, 58         # the grid
JOINT = (21.0, 23.0)
R = 30.0; O = (21.0 - R * math.cos(math.radians(60)), 23.0 - R * math.sin(math.radians(60)))   # a long, shallow arc through the joint
A0, A1 = 63.0, 121.0                        # from just past the joint to the tip (degrees about O)

def _mask():
    gx = X0 + (np.arange(NX) + 0.5) * PX; gy = Y0 + (np.arange(NY) + 0.5) * PX
    X, Y = np.meshgrid(gx, gy)
    dx, dy = X - O[0], Y - O[1]
    rho = np.hypot(dx, dy); th = np.degrees(np.arctan2(dy, dx)) % 360
    t = (th - A0) / (A1 - A0)
    w = 10.5 * np.clip(1 - t, 0, 1) ** 0.85 * np.clip(t / 0.07 + 0.45, 0, 1) + 0.5
    inner = R - 0.42 * w
    outer = R + 0.58 * w
    # the spine: backward-raked teeth, biggest mid-blade
    ph = (th - A0 + 1.5 * (rho - R)) / 14.0        # sheared, so the teeth rake back toward the snath
    frac = ph - np.floor(ph)
    tooth = 4.2 * frac ** 2.6 * np.sin(np.clip(t, 0, 1) * math.pi) ** 0.5
    outer = outer + np.where((t > 0.1) & (t < 0.86), tooth, 0)
    # the cutting edge: a run of serrations near the heel
    ser = 1.1 * np.abs(((th - A0) / 2.4) % 2 - 1)
    inner = inner + np.where((t > 0.08) & (t < 0.4), ser, 0)
    # the tip hooks inward
    inner = inner - np.where(t > 0.8, np.clip((t - 0.8) / 0.2, 0, 1) ** 1.5 * 4.5, 0)
    outer = outer - np.where(t > 0.8, np.clip((t - 0.8) / 0.2, 0, 1) ** 1.5 * 2.5, 0)
    m = (t >= 0) & (t <= 1.0) & (rho >= inner) & (rho <= outer)
    # the lightning-bolt spike past the black hole, up and out along the snath's line
    im = Image.new('L', (NX, NY)); d = ImageDraw.Draw(im)
    def g(p):  # model point -> grid
        return ((p[0] - X0) / PX, (p[1] - Y0) / PX)
    def rot(p, deg):
        a = math.radians(deg); return (JOINT[0] + p[0] * math.cos(a) - p[1] * math.sin(a), JOINT[1] + p[0] * math.sin(a) + p[1] * math.cos(a))
    bolt = [(1.5, -1.5), (6.0, -0.5), (5.3, -2.2), (11.5, 0.3), (7.5, 1.0), (8.2, 2.4), (1.5, 1.6)]
    d.polygon([g(rot(p, 58)) for p in bolt], fill=255)
    m |= np.asarray(im) > 0
    # leave room for the black hole's core
    m &= np.hypot(X - JOINT[0], Y - JOINT[1]) > 2.4
    # the lightning veins: a zig-zag running along the blade's middle, with forks up into the bigger teeth
    zig = R + 0.08 * w + 0.2 * w * (2 * np.abs(((th - A0) / 3.9) % 2 - 1) - 1)
    vein = (np.abs(rho - zig) < 0.42) & (t > 0.06) & (t < 0.8)
    fork = (frac > 0.7) & (frac < 0.8) & (rho > zig) & (rho < R + 0.5 * w + tooth * 0.5) & (t > 0.15) & (t < 0.75)
    return m, vein | fork, t, X, Y

def _erode(m):
    e = m.copy()
    e[1:, :] &= m[:-1, :]; e[:-1, :] &= m[1:, :]; e[:, 1:] &= m[:, :-1]; e[:, :-1] &= m[:, 1:]
    return e

MASK, VEIN, T, GX, GY = _mask()
E1 = _erode(MASK); E2 = _erode(E1)
CLASS = np.zeros(MASK.shape, int)          # 0 none, 1 body, 2 rim (outer), 3 rim (inner), 4 vein
CLASS[MASK] = 2; CLASS[E1] = 3; CLASS[E2] = 1
CLASS[E2 & VEIN] = 4

def rects(cls):
    """Greedy-merge the pixels of one class into rectangles (grid units)."""
    left = (CLASS == cls).copy(); out = []
    for j in range(NY):
        i = 0
        while i < NX:
            if not left[j, i]: i += 1; continue
            k = i
            while k < NX and left[j, k]: k += 1
            h = 1
            while j + h < NY and left[j + h, i:k].all() and (i == 0 or not left[j + h, i - 1]) and (k == NX or not left[j + h, k]): h += 1
            left[j:j + h, i:k] = False
            out.append((i, j, k, j + h)); i = k
    return out

DEPTH = {1: (7.4, 8.6), 2: (7.15, 8.85), 3: (7.25, 8.75), 4: (7.32, 8.68)}
BODY = (10, 6, 18); RIM_OUT = (205, 150, 255); RIM_IN = (88, 30, 150)
def vein_colour(frame, frames): 
    w = 0.5 + 0.5 * math.sin(frame / frames * 2 * math.pi)
    return (int(140 + 60 * w), int(50 + 80 * w), 255)

def blade_v2(frame=0, frames=16):
    out = []
    for cls in (1, 2, 3, 4):
        z0, z1 = DEPTH[cls]
        look = {1: BODY, 2: RIM_OUT, 3: RIM_IN, 4: vein_colour(frame, frames)}[cls]
        for (i, j, k, l) in rects(cls):
            out.append({'from': (X0 + i * PX, Y0 + j * PX, z0), 'to': (X0 + k * PX, Y0 + l * PX, z1), 'rot': None,
                        'look': look, 'glow': cls in (2, 4), 'cls': cls})
    return out

if __name__ == '__main__':
    els = blade_v2()
    print(len(els), 'cuboids', {c: sum(1 for e in els if e['cls'] == c) for c in (1, 2, 3, 4)})
    print('extent x', min(e['from'][0] for e in els), max(e['to'][0] for e in els), 'y', min(e['from'][1] for e in els), max(e['to'][1] for e in els))

# ---- for the GeckoLib model: the blade split so it can animate ----
# Pixels are grouped by band along the blade (0 at the hole .. 7 at the tip), so the veins and rim can carry a wave
# of light outward, and each spine tooth goes on its own bone so the teeth can ripple.
NBAND = 8
BAND = np.clip((T * NBAND).astype(int), 0, NBAND - 1)
NSEG = 14                                    # the blade's segments (bones), finer than the colour bands
SEG = np.clip((T * NSEG).astype(int), 0, NSEG - 1)
def _teeth():
    gx = X0 + (np.arange(NX) + 0.5) * PX; gy = Y0 + (np.arange(NY) + 0.5) * PX
    X, Y = np.meshgrid(gx, gy)
    dx, dy = X - O[0], Y - O[1]
    rho = np.hypot(dx, dy); th = np.degrees(np.arctan2(dy, dx)) % 360
    t = (th - A0) / (A1 - A0)
    w = 10.5 * np.clip(1 - t, 0, 1) ** 0.85 * np.clip(t / 0.07 + 0.45, 0, 1) + 0.5
    ph = (th - A0 + 1.5 * (rho - R)) / 14.0
    zone = MASK & (t > 0.1) & (t < 0.86) & (rho > R + 0.58 * w + 0.2)
    idx = np.where(zone, np.floor(ph).astype(int), -1)
    piv = {}
    for k in sorted(set(idx[idx >= 0].tolist())):
        m = idx == k
        if m.sum() < 4: idx[m] = -1; continue
        cx, cy = X[m].mean(), Y[m].mean()
        a = math.atan2(cy - O[1], cx - O[0]); tc = (math.degrees(a) % 360 - A0) / (A1 - A0)
        wc = 10.5 * max(0, 1 - tc) ** 0.85 * min(1, max(0, tc / 0.07 + 0.45)) + 0.5
        rb = R + 0.58 * wc
        piv[k] = (O[0] + math.cos(a) * rb, O[1] + math.sin(a) * rb)
    return idx, piv
TOOTH, TOOTH_PIVOT = _teeth()

def parts():
    """The blade as cuboids, each with a look key and a bone: 'body' or 'tooth<k>'."""
    key = np.zeros(MASK.shape, object)
    for j in range(NY):
        for i in range(NX):
            c = CLASS[j, i]
            if not c: continue
            b = int(BAND[j, i]) if c in (2, 4) else 0
            key[j, i] = (c, b, int(TOOTH[j, i]), int(SEG[j, i]) if T[j, i] >= 0 else 0)
    done = np.zeros(MASK.shape, bool); out = []
    for j in range(NY):
        for i in range(NX):
            if done[j, i] or not key[j, i]: continue
            kk = key[j, i]; k = i
            while k < NX and not done[j, k] and key[j, k] == kk: k += 1
            h = 1
            while j + h < NY and all(key[j + h, x] == kk and not done[j + h, x] for x in range(i, k)): h += 1
            done[j:j + h, i:k] = True
            c, b, tooth, _ = kk
            z0, z1 = DEPTH[c]
            look = {1: BODY, 2: ('rb', b), 3: RIM_IN, 4: ('vb', b)}[c]
            seg = int(SEG[j, i]) if T[j, i] >= 0 else 0
            bone = ('tooth%d' % tooth) if tooth >= 0 else ('seg%d' % seg if seg > 0 else 'body')
            out.append({'from': (X0 + i * PX, Y0 + j * PX, z0), 'to': (X0 + k * PX, Y0 + (j + h) * PX, z1), 'rot': None,
                        'look': look, 'glow': c in (2, 4), 'bone': bone})
    return out

def band_colours(frame, frames, b):
    """(vein, rim) colours of band b at this texture frame: a pulse and a glint each running from the hole to the tip."""
    ph = 2 * math.pi * frame / frames
    v = 0.5 + 0.5 * math.sin(ph - b * 0.85)
    vein = (int(120 + 110 * v), int(40 + 140 * v ** 2), 255)
    g = max(0.0, math.cos(ph * 1 - b * 0.7)) ** 6
    rim = (int(150 + 100 * g), int(90 + 160 * g), 255)
    return vein, rim

# the blade bends like a tendril: segment b (1..7) hinges on the centre line where its band begins
SEG_PIVOT = {b: (O[0] + R * math.cos(math.radians(A0 + b / NSEG * (A1 - A0))), O[1] + R * math.sin(math.radians(A0 + b / NSEG * (A1 - A0))))
             for b in range(1, NSEG)}
def tooth_segment(k):
    x, y = TOOTH_PIVOT[k]
    tc = (math.degrees(math.atan2(y - O[1], x - O[0])) % 360 - A0) / (A1 - A0)
    return max(0, min(NSEG - 1, int(tc * NSEG)))
