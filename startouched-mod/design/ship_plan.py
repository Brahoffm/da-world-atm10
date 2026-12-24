"""Turns the drawing of the ship (alien.py, vox.py) into blocks: ../src/main/resources/ship.bin, read by ShipPlan.java. Then draws it from the finished blocks.
usage, from design/: python ship_plan.py [belt|end|room  width height ss]"""
import sys, os, gzip, struct, io, math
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
def cells(v): t = OF[v.g]; t[v.g == 0] = -1; n = [s // 2 for s in t.shape]; return t[:n[0] * 2, :n[1] * 2, :n[2] * 2]
def eight(t): n = [s // 2 for s in t.shape]; return t.reshape(n[0], 2, n[1], 2, n[2], 2).transpose(0, 2, 4, 1, 3, 5).reshape(*n, 8)
def blocks(t):
    """two cells to a block. A block is made of what weighs most in it, and keeps the shape of its eight cells: bit x*4+y*2+z"""
    q = eight(t); veil = q == IX['void']; body = (q >= 0) & ~veil & (q != IX['air']); n = body.sum(-1); c = np.stack([((q == k) & body).sum(-1) for k in range(len(KEYS))], -1)
    o = np.where(n >= 2, (c * WEIGHT).argmax(-1), -1); shape = np.where(o >= 0, (body * (1 << np.arange(8))).sum(-1), 255)
    whole = np.isin(o, [IX[k] for k in ('crust', 'ore', 'end', 'dim')]); o[whole & (n < 4)] = -1; shape[whole] = 255
    z = np.arange(o.shape[2]) + LO[2]; o[(o < 0) & (veil.sum(-1) >= 3) & (z == -14)] = IX['void']; shape[o < 0] = 255; o[(o < 0) & ((q == IX['air']).sum(-1) >= 4)] = IX['air']; shape[(o == IX['air']) | (o == IX['void'])] = 255; return o, shape
def chamber(t):
    X, Y, Z = np.meshgrid(*[(np.arange(t.shape[i]) + .5) / 2 + LO[i] for i in range(3)], indexing='ij'); X -= .5; Z -= .5; d = np.hypot(X, Z); r = np.sqrt(X**2 + (Y + .5)**2 + Z**2); room = (r < 15) & (Y >= -7) & (Z > -13.4); t[room] = IX['air']
    F = np.floor(Y); bx, bz = np.floor(X + .5), np.floor(Z + .5); D = np.hypot(bx, bz); a = np.degrees(np.arctan2(bz, bx)) % 30; floor = d < 14.6; t[floor & (F == -8)] = IX['in']; t[floor & (F == -9)] = IX['c1']; t[(d < 11.5) & (F == -10)] = IX['c1']; line = ((np.abs(D - 7) < .5) | (np.abs(D - 11.4) < .5) | ((np.abs(a - 15) < 34 / np.maximum(D, 1)) & (D > 7) & (D < 11.4))) & (F == -8); t[line] = IX['dim']
    t[(F == -7) & (d < 3.5)] = IX['c3']; t[(F == -7) & (d < 3.5) & (d > 2.6)] = IX['bone']; t[(Y > -7) & (Y < -6.5) & (d >= 3.5) & (d < 4.6)] = IX['c4']; t[(F == -8) & (d < 5.6) & (d > 4.6)] = IX['bone']
    # four claws round the black hole, ribs up the wall, and pods for the singularities along the back
    w = Vox(LO, LO + np.array(t.shape) // 2); c = lambda x, y, z: (x + .5, y, z + .5)
    for n in range(4): a = math.radians(45 + n * 90); x, z = math.cos(a), math.sin(a); alien.horn(w, [c(x * 6, -7, z * 6), c(x * 9.5, -2, z * 9.5), c(x * 7.4, 6.5, z * 7.4), c(x * 3.2, 7, z * 3.2)], 1.35, .5, 2.6, (x, .3, z)); w.ball(c(x * 3.2, 7, z * 3.2), .95, 'mag')
    for n in (0, 1, 2, 3, 5, 6, 7, 8): a = math.radians(-180 + n * 22.5); x, z = math.cos(a), math.sin(a); alien.horn(w, [c(x * 14.2, -7.4, z * 14.2), c(x * 15.4, 2, z * 15.4), c(x * 11, 11, z * 11), c(x * 5, 13.8, z * 5)], .85, .4, 2.2)
    for n in range(7): a = math.radians(-162 + n * 24); x, z = math.cos(a) * 11.8, math.sin(a) * 11.8; w.cyl(c(x, -7, z), 1.0, .5, 'bone'); w.cyl(c(x, -6.5, z), .6, 1, 'c4'); w.cyl(c(x, -5.5, z), .95, .5, 'bone'); w.ball(c(x, -4.3, z), .75, 'mag' if n % 2 else 'vein')
    q = cells(w); m = (r < 15.8) & (Y >= -7) & (q >= 0); t[m] = q[m]; i = [2 * (0 - LO[0]), 2 * (-6 - LO[1]), 2 * (0 - LO[2])]; t[i[0]:i[0] + 2, i[1]:i[1] + 14, i[2]:i[2] + 2] = IX['air']
def make(kind): vox.S = 2; alien.rnd = np.random.RandomState(11); t = cells(alien.ship(kind)); chamber(t); return tidy(*blocks(t))
def tidy(o, s):
    """crumbs of the hull that hang loose in the air go"""
    hull = np.isin(o, [IX[k] for k in ('c1', 'c2', 'c3', 'c4', 'in', 'bone', 'vein', 'mag', 'dim')]); left = set(map(tuple, np.argwhere(hull).tolist())); gone = 0
    while left:
        todo = [left.pop()]; part = []
        while todo:
            p = todo.pop(); part.append(p)
            for a in (-1, 0, 1):
                for b in (-1, 0, 1):
                    for c in (-1, 0, 1):
                        q = (p[0] + a, p[1] + b, p[2] + c)
                        if q in left: left.remove(q); todo.append(q)
        if len(part) < 60: gone += len(part); i = tuple(np.array(part).T); o[i] = -1; s[i] = 255
    print('loose crumbs taken away:', gone); return o, s
def write(b, e):
    out = bytearray(); boxes = []; (b, bs), (e, es) = b, e; same = (b == e) & (bs == es)
    for o, s, w in ((np.where(same, b, -1), bs, 0), (np.where(same, -1, b), bs, 1), (np.where(same, -1, e), es, 2)):
        p = np.argwhere(o >= 0); q = p + LO; boxes += [q.min(0), q.max(0)] if len(q) else []; out += np.concatenate([q.astype(np.int8).view(np.uint8), o[tuple(p.T)][:, None].astype(np.uint8), s[tuple(p.T)][:, None].astype(np.uint8), np.full((len(p), 1), w, np.uint8)], 1).tobytes()
    lo, hi = np.min(boxes, 0), np.max(boxes, 0); f = io.BytesIO(); f.write(bytes([len(KEYS)])); [f.write(struct.pack('>H', len(NAMES[k])) + NAMES[k].encode()) for k in KEYS]; f.write(struct.pack('6b', *lo, *hi)); f.write(out)
    open('../src/main/resources/ship.bin', 'wb').write(gzip.compress(f.getvalue(), 9, mtime=0)); print('blocks', len(out) // 6, 'carved', int((bs != 255).sum()), 'from', lo, 'to', hi, len(gzip.compress(f.getvalue())) // 1024, 'KB'); print({k: int(((b == i)).sum()) for i, k in enumerate(KEYS)})
def picture(o, kind, W, H, ss, dst):
    """the blocks themselves, as they will stand"""
    vox.S = 2; o, s = o; v = Vox(LO, LO + np.array(o.shape)); back = np.array([vox.M.get(k, 0) for k in KEYS] + [0], np.uint8); back[IX['air']] = 0; X, Y, Z = np.indices(v.g.shape); v.g = back[o].repeat(2, 0).repeat(2, 1).repeat(2, 2) * (s.repeat(2, 0).repeat(2, 1).repeat(2, 2) >> (X % 2 * 4 + Y % 2 * 2 + Z % 2) & 1).astype(np.uint8)
    li = [((0, 1, 8), (1.8, .9, .45), 9), ((-7, -3, 8), (.3, 1.0, .9), 7), ((8, 8, 14), (.8, .3, .9), 8), ((-30, 4, 14), (.15, .5, .55), 16), ((34, 2, 14), (.5, .2, .5), 16)]
    view = {'belt': ((0, 4, 0), 19, 11, 200, 32), 'end': ((0, -3, 0), -24, 9, 190, 32), 'room': ((0, -2, 0), 5, 7, 27, 62)}[kind]
    if kind == 'room': v.ball((0, -.4, 0), 1.7, 'hole')
    render(v, dict(view=view, sky=alien.sky_end if kind == 'end' else alien.sky_belt, sun=(-.45, .65, .7), suncol=(.85, .78, .9), amb=(.46, .42, .58), lights=li), dst, [], 'Block for block', kind, W=W, H=H, ss=ss, procs=8, glow=.75)
if __name__ == '__main__':
    b, e = make('belt'), make('end'); write(b, e)
    if ARG: picture(e if ARG[0] == 'end' else b, ARG[0], *(int(i) for i in ARG[1:4]), os.environ.get('SHIP_OUT', '../../../') + f'ship_{ARG[0]}.png')
