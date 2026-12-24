"""Turns the drawing of the ship (alien.py, vox.py) into blocks: ../src/main/resources/ship.bin, read by ShipPlan.java. Then draws it from the finished blocks.
usage, from design/: python ship_plan.py [belt|end|room  width height ss]"""
import sys, gzip, struct, io, math
ARG = sys.argv[1:]; sys.argv = ['alien.py', 'belt']
import numpy as np, vox, alien
from vox import *
alien.person = alien.being = alien.hole = lambda *a, **k: None
B = 'startouched:'
NAMES = {'c1': B + 'umbral_plate', 'c2': B + 'dusk_plate', 'c3': B + 'tide_plate', 'c4': B + 'violet_plate', 'in': B + 'inner_shell', 'bone': B + 'pale_bone', 'vein': B + 'vein', 'mag': B + 'heartvein', 'rim': B + 'rift_edge', 'void': B + 'rift_veil', 'dim': B + 'floor_vein',
         'crust': 'ironstar:beltrock|minecraft:end_stone', 'ore': 'ironstar:beltium_ore|minecraft:end_stone', 'end': 'minecraft:end_stone', 'obs': 'minecraft:obsidian', 'air': 'minecraft:air'}
SAME = {'rim2': 'rim', 'fleck': 'void', 'crustd': 'crust', 'crustt': 'crust'}; KEYS = list(NAMES); IX = {k: i for i, k in enumerate(KEYS)}
OF = np.full(256, -1); [OF.__setitem__(m, IX[SAME.get(n, n)]) for n, m in vox.M.items() if SAME.get(n, n) in IX]
WEIGHT = np.ones(len(KEYS)); [WEIGHT.__setitem__(IX[k], w) for k, w in dict(vein=1.7, mag=1.9, bone=1.5, rim=1.6, void=.5).items()]
LO = np.array((-74, -48, -44))
def blocks(v):
    """two cells to a block: solid where at least three of the eight are, made of what weighs most"""
    g = v.g; n = [s // 2 for s in g.shape]; g = g[:n[0] * 2, :n[1] * 2, :n[2] * 2]; t = OF[g]; t[g == 0] = -1; q = t.reshape(n[0], 2, n[1], 2, n[2], 2).transpose(0, 2, 4, 1, 3, 5).reshape(*n, 8)
    c = np.stack([(q == k).sum(-1) for k in range(len(KEYS))], -1); full = c.sum(-1); thin = c[..., IX['vein']] + c[..., IX['bone']] + c[..., IX['mag']] + c[..., IX['rim']]; o = np.where((full >= 3) | (thin >= 2), (c * WEIGHT).argmax(-1), -1); return o
def at(x, y, z): return x - LO[0], y - LO[1], z - LO[2]
def chamber(o):
    X, Y, Z = np.meshgrid(*[np.arange(o.shape[i]) + LO[i] for i in range(3)], indexing='ij'); d = np.hypot(X, Z); r = np.sqrt(X**2 + (Y + 1)**2 + Z**2); room = (r < 14.6) & (Y >= -7); o[room] = IX['air']
    a = np.degrees(np.arctan2(Z, X)) % 30; floor = (d < 14.3); o[floor & (Y == -8)] = IX['in']; o[floor & (Y == -9)] = IX['c1']; o[floor & (Y == -10) & (d < 11)] = IX['c1']; line = ((np.abs(d - 7) < .5) | (np.abs(d - 11.4) < .5) | ((np.abs(a - 15) < 34 / np.maximum(d, 1)) & (d > 7) & (d < 11.4))) & (Y == -8); o[line] = IX['dim']
    o[(Y == -7) & (d < 3.4)] = IX['c3']; o[(Y == -7) & (d < 3.4) & (d > 2.6)] = IX['bone']; o[(Y == -8) & (d < 5.4) & (d > 4.4)] = IX['bone']
    # four claws round the black hole, and pods for the singularities along the back wall
    w = Vox(LO, LO + np.array(o.shape))
    for n in range(4): a = math.radians(45 + n * 90); x, z = math.cos(a), math.sin(a); alien.horn(w, [(x * 6, -7, z * 6), (x * 9.5, -2, z * 9.5), (x * 7.4, 6.5, z * 7.4), (x * 3.2, 7, z * 3.2)], 1.25, .55, 2.6, (x, .3, z)); w.ball((x * 3.2, 7, z * 3.2), .9, 'mag')
    q = blocks(w); m = room & (q >= 0); o[m] = q[m]
    for n in range(7): a = math.radians(-162 + n * 24); x, z = round(math.cos(a) * 12), round(math.sin(a) * 12); o[at(x, -7, z)] = IX['bone']; o[at(x, -6, z)] = IX['c4']; o[at(x, -5, z)] = IX['mag' if n % 2 else 'vein']
    o[at(0, -6, 0)] = IX['air']
def make(kind): vox.S = 2; alien.rnd = np.random.RandomState(11); v = alien.ship(kind); o = blocks(v); z = np.arange(o.shape[2]) + LO[2]; veil = o == IX['void']; veil[:, :, z == -14] = False; o[veil] = -1; chamber(o); return o
def write(b, e):
    out = bytearray(); boxes = []
    for o, w in ((np.where(b == e, b, -1), 0), (np.where(b != e, b, -1), 1), (np.where(b != e, e, -1), 2)):
        p = np.argwhere(o >= 0); q = p + LO; boxes += [q.min(0), q.max(0)] if len(q) else []; out += np.concatenate([q.astype(np.int8).view(np.uint8), o[tuple(p.T)][:, None].astype(np.uint8), np.full((len(p), 1), w, np.uint8)], 1).tobytes()
    lo, hi = np.min(boxes, 0), np.max(boxes, 0); f = io.BytesIO(); f.write(bytes([len(KEYS)])); [f.write(struct.pack('>H', len(NAMES[k])) + NAMES[k].encode()) for k in KEYS]; f.write(struct.pack('6b', *lo, *hi)); f.write(out)
    open('../src/main/resources/ship.bin', 'wb').write(gzip.compress(f.getvalue(), 9, mtime=0)); print('blocks', len(out) // 5, 'from', lo, 'to', hi, len(gzip.compress(f.getvalue())) // 1024, 'KB'); print({k: int(((b == i)).sum()) for i, k in enumerate(KEYS)})
def picture(o, kind, W, H, ss, dst):
    """the blocks themselves, as they will stand"""
    vox.S = 2; v = Vox(LO, LO + np.array(o.shape)); back = np.array([vox.M.get(k, 0) for k in KEYS] + [0], np.uint8); back[IX['air']] = 0; v.g = back[o].repeat(2, 0).repeat(2, 1).repeat(2, 2)
    li = [((0, 1, 8), (1.8, .9, .45), 9), ((-7, -3, 8), (.3, 1.0, .9), 7), ((8, 8, 14), (.8, .3, .9), 8), ((-30, 4, 14), (.15, .5, .55), 16), ((34, 2, 14), (.5, .2, .5), 16)]
    view = {'belt': ((0, 4, 0), 19, 11, 200, 32), 'end': ((0, -3, 0), -24, 9, 190, 32), 'room': ((0, -2, 0), 5, 7, 27, 62)}[kind]
    if kind == 'room': v.ball((0, -.4, 0), 1.7, 'hole')
    render(v, dict(view=view, sky=alien.sky_end if kind == 'end' else alien.sky_belt, sun=(-.45, .65, .7), suncol=(.85, .78, .9), amb=(.46, .42, .58), lights=li), dst, [], 'Block for block', kind, W=W, H=H, ss=ss, procs=8, glow=.75)
if __name__ == '__main__':
    b, e = make('belt'), make('end'); write(b, e)
    if ARG: picture(e if ARG[0] == 'end' else b, ARG[0], *(int(i) for i in ARG[1:4]), f'../../../ship_{ARG[0]}.png')
