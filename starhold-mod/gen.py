"""Starhold: draws every texture and writes every model, blockstate, name, recipe, loot table and tag into src/main/resources.
usage: python gen.py   (from starhold-mod; needs Pillow and numpy)"""
import json, os, shutil, sys
import numpy as np
from PIL import Image
ID = 'starhold'; R = 'src/main/resources/'; A = R + f'assets/{ID}/'; D = R + 'data/'
for d in (A + 'textures', A + 'models', A + 'blockstates', A + 'lang', D + ID + '/recipe', D + ID + '/loot_table', D + ID + '/tags', D + 'minecraft', D + 'c'): shutil.rmtree(d, ignore_errors=True)
def js(p, o): os.makedirs(os.path.dirname(p), exist_ok=True); open(p, 'w', encoding='utf-8', newline='\n').write(json.dumps(o, indent=1, ensure_ascii=False) + '\n')
def save(p, a, anim=0): os.makedirs(os.path.dirname(p), exist_ok=True); Image.fromarray(np.clip(a, 0, 255).astype('uint8'), 'RGBA').save(p, optimize=True); anim and js(p + '.mcmeta', {'animation': {'frametime': anim}})
def btex(n, a, anim=0): save(A + f'textures/block/{n}.png', a, anim)
def itex(n, a): save(A + f'textures/item/{n}.png', a)
TIERS = ['rigsteel', 'pressteel', 'nightsteel', 'stellar', 'singularity']
PAL = {'rigsteel': [(20, 24, 32), (46, 54, 68), (84, 97, 118), (124, 139, 160), (190, 202, 216)], 'pressteel': [(10, 34, 38), (22, 70, 76), (42, 118, 122), (86, 166, 166), (176, 226, 220)], 'nightsteel': [(12, 10, 28), (28, 26, 54), (52, 48, 92), (86, 82, 142), (152, 152, 214)],
 'stellar': [(70, 48, 18), (140, 106, 48), (206, 172, 96), (240, 218, 150), (255, 248, 218)], 'singularity': [(6, 4, 12), (18, 12, 30), (38, 26, 58), (70, 48, 104), (134, 98, 184)], 'orange': [(84, 28, 6), (164, 62, 14), (228, 104, 28), (252, 148, 62), (255, 204, 136)],
 'gold': [(92, 56, 12), (160, 108, 26), (224, 168, 52), (250, 214, 100), (255, 246, 188)], 'dark': [(6, 8, 11), (16, 20, 25), (28, 34, 41), (42, 50, 59), (72, 84, 96)], 'belt': [(12, 13, 15), (24, 26, 30), (38, 41, 47), (54, 58, 66), (84, 90, 100)], 'board': [(8, 30, 26), (16, 52, 44), (28, 82, 68), (58, 128, 104), (138, 204, 170)]}
LIT = {'rigsteel': (255, 168, 60), 'pressteel': (92, 240, 232), 'nightsteel': (146, 158, 255), 'stellar': (255, 214, 130), 'singularity': (192, 120, 255)}; TRIM = {'rigsteel': 'orange', 'pressteel': 'gold', 'nightsteel': 'singularity', 'stellar': 'nightsteel', 'singularity': 'stellar'}
Y, X = np.mgrid[0:16, 0:16]
def rng(*k):
    h = 2166136261
    for c in ' '.join(map(str, k)).encode(): h = (h ^ c) * 16777619 & 0xFFFFFFFF
    return np.random.RandomState(h % 2**31)
def ramp(p, v): c = np.array(PAL[p], float); v = np.clip(np.asarray(v, float), 0, 1) * 4; i = np.minimum(v.astype(int), 3); f = (v - i)[..., None]; return c[i] * (1 - f) + c[i + 1] * f
def solid(p, v): a = np.zeros(np.shape(v) + (4,)); a[..., :3] = ramp(p, v); a[..., 3] = 255; return a
def grain(s, n=.08): return (rng(s).rand(16, 16) - .5) * n
def bevel(v, x0, y0, x1, y1, hi=.2, lo=.2): v[y0, x0:x1] += hi; v[y0:y1, x0] += hi * .7; v[y1 - 1, x0:x1] -= lo; v[y0:y1, x1 - 1] -= lo * .7
def put(a, m, p, v): a[m, :3] = ramp(p, np.broadcast_to(v, (16, 16)))[m]; a[m, 3] = 255
def lit(a, m, c): a[m, :3] = c; a[m, 3] = 255

# ---------------------------------------------------------------- starlight: everything that moves and glows
GLOW = {'neoforge_data': {'block_light': 15, 'sky_light': 15, 'ambient_occlusion': False}}
VIO = np.array([(12, 4, 26), (70, 24, 140), (150, 70, 246), (214, 156, 255), (255, 244, 255)], float)
def hot(v): v = np.clip(v, 0, 1) * 4; i = np.minimum(v.astype(int), 3); f = (v - i)[..., None]; return VIO[i] * (1 - f) + VIO[i + 1] * f
def strip(frames): return np.concatenate(frames, 0)
def hole(n, ph, r1=.36, r0=.6, w=.2, arms=2, tw=5.):
    """a black hole seen from the front: black inside, a bright rim, arms winding inwards. returns colour and strength"""
    y, x = (np.mgrid[0:n, 0:n] + .5) / n * 2 - 1; d = np.hypot(x, y); t = np.arctan2(y, x); arm = .5 + .5 * np.cos(arms * t + tw * d * 1.6 - ph); g = np.exp(-((d - r0) / w) ** 2) * (.35 + .75 * arm); g = np.maximum(g, 1.05 * np.exp(-((d - r1 - .03) / .055) ** 2)); g[d < r1] = 0; return g, d
def hole_tex(n=32, k=16):
    out = []
    for f in range(k):
        g, d = hole(n, 2 * np.pi * f / k); a = np.zeros((n, n, 4)); a[..., :3] = hot(g); a[..., 3] = np.where((d < .97) & ((g > .14) | (d < .45)), 255, 0); a[d < .33, :3] = (2, 1, 5); out.append(a)
    return strip(out)
btex('hole', hole_tex(), 2)
fr = []
for f in range(16): a = np.zeros((16, 16, 4)); a[..., :3] = hot(.62 + .38 * np.cos((X + Y + f) * np.pi / 8)); a[..., 3] = 255; fr.append(a)
btex('line_thread', strip(fr), 2)
fr = []
for f in range(16): a = np.zeros((16, 16, 4)); q = ((X + f) % 16) / 15.; a[..., :3] = hot(.16 + .84 * np.clip(1 - q * 1.7, 0, 1) ** 1.5); a[..., 3] = 255; fr.append(a)
btex('pulse', strip(fr), 1)
# small stars going round a lid
fr = []
for f in range(16):
    n = 32; y, x = np.mgrid[0:n, 0:n] - 15.5; a = np.zeros((n, n, 4))
    for i in range(3):
        for j in range(5): t = 2 * np.pi * (i / 3 + f / 48) - j * .16; m = np.hypot(x - 12.5 * np.cos(t), y - 12.5 * np.sin(t)) < 1.5 - j * .22; m &= a[..., 3] == 0; a[m, :3] = hot(np.full(int(m.sum()), 1 - j * .18)); a[m, 3] = 255
    fr.append(a)
btex('orbit', strip(fr), 2)
# drawn over the world by the game, and added to it: the ring round goods, and a soft glow
def fx(n, a): save(A + f'textures/fx/{n}.png', a)
g, d = hole(64, 0, .3, .56, .22, 2, 4.); a = np.zeros((64, 64, 4)); a[..., :3] = hot(g) * np.clip(g * 1.6, 0, 1)[..., None] * (d < .98)[..., None]; a[..., 3] = 255; fx('ring', a)
y, x = (np.mgrid[0:64, 0:64] + .5) / 32 - 1; d = np.hypot(x, y); g = np.clip(1 - d, 0, 1) ** 1.8; a = np.zeros((64, 64, 4)); a[..., :3] = hot(g * .8) * g[..., None]; a[..., 3] = 255; fx('glow', a)

# ---------------------------------------------------------------- drums
for t in TIERS:
    v = .48 + grain(t); v[:, 0:3] += .08; v[:, 13:] -= .1; v[Y % 5 == 0] -= .05
    for y in (0, 5, 10, 15): v[y] += .16; v[min(15, y + 1)] -= .16
    btex(t + '_drum_side', solid(t, v)); v = .22 + grain(t + 'b', .06); v[:, ::4] += .08; btex(t + '_drum_band', solid(t, v))
    v = .4 + grain(t + 't'); d = np.hypot(X - 7.5, Y - 7.5); v[(d > 5.6) & (d < 6.7)] += .24; v[(d > 4.8) & (d <= 5.6)] -= .2; a = solid(t, v); m = np.hypot(X - 10.5, Y - 6) < 1.7; put(a, m, TRIM[t], .7 - .12 * (np.hypot(X - 10, Y - 5.5))); put(a, (abs(X - 5) < 1.1) & (abs(Y - 9.5) < 2.1), TRIM[t], .45); btex(t + '_drum_top', a)
    a = solid(t, .3 + grain(t + 'w', .05)); v = np.full((16, 16), .34); bevel(v, 5, 2, 11, 14, .3, .2); put(a, (X >= 5) & (X < 11) & (Y >= 2) & (Y < 14), t, v); lit(a, (X >= 6) & (X < 10) & (Y >= 3) & (Y < 13), (9, 10, 14))
    lit(a, (X == 6) & (Y % 3 == 1) & (Y >= 3) & (Y < 13), (46, 52, 62)); btex(t + '_drum_window', a); v = .55 + grain(t + 'l', .06); bevel(v, 0, 0, 16, 16); btex(t + '_drum_latch', solid(TRIM[t], v))
def el(a, b, tex, faces='north south east west up down', **k): return {'from': list(a), 'to': list(b), 'faces': {f: ({'texture': '#' + (tex if isinstance(tex, str) else tex.get(f, tex['*'])), **k.get('face', {})}) for f in faces.split()}, **({'rotation': k['rot']} if 'rot' in k else {})}
def drum(t):
    body = {'*': 'side', 'up': 'top', 'down': 'top'}; E = [el((1.5, 0, 4), (14.5, 15.5, 12), body), el((4, 0, 1.5), (12, 15.5, 14.5), body), el((2.6, 0, 2.6), (13.4, 15.5, 13.4), body)]
    for y in (0, 4.6, 9.6, 14.4): E += [el((1, y, 3.8), (15, y + 1.3, 12.2), 'band'), el((3.8, y, 1), (12.2, y + 1.3, 15), 'band'), el((2.1, y, 2.1), (13.9, y + 1.3, 13.9), 'band')]
    E += [el((5, 2, .3), (11, 14, 2), {'*': 'band', 'north': 'window'}), el((9, 15.5, 4.5), (12, 16, 7.5), 'latch'), el((1.4, 6.6, 1.4), (3.4, 9, 3.4), 'latch'), el((12.6, 6.6, 1.4), (14.6, 9, 3.4), 'latch')]
    return {'parent': 'block/block', 'render_type': 'cutout', 'textures': {'particle': f'{ID}:block/{t}_drum_side', **{k: f'{ID}:block/{t}_drum_{k}' for k in ('side', 'top', 'band', 'window', 'latch')}}, 'elements': E}
ROT = {'north': 0, 'east': 90, 'south': 180, 'west': 270}
def turned(model, **more): return {','.join(f'{k}={v}' for k, v in sorted({'facing': f, **more}.items())): {'model': f'{ID}:block/{model}', **({'y': y} if y else {})} for f, y in ROT.items()}
def model(n, o): js(A + f'models/block/{n}.json', o)
def item(n, parent=None): js(A + f'models/item/{n}.json', {'parent': f'{ID}:block/{parent}'} if parent else {'parent': 'item/generated', 'textures': {'layer0': f'{ID}:item/{n}'}})
def state(n, v): js(A + f'blockstates/{n}.json', {'variants': v})
# the items look out of their window
VIEW = {'gui': {'rotation': [30, 45, 0], 'scale': [.625] * 3}, 'fixed': {'scale': [.5] * 3}, 'ground': {'translation': [0, 3, 0], 'scale': [.25] * 3}}
for t in TIERS: model(t + '_drum', {**drum(t), 'display': VIEW}); state(t + '_drum', turned(t + '_drum')); item(t + '_drum', t + '_drum')

# ---------------------------------------------------------------- rack and stand
v = .52 + grain('rk', .1); bevel(v, 0, 0, 16, 16, .22, .22); btex('rack_beam', solid('orange', v)); v = .4 + grain('rp', .06); v[Y % 4 == 0] -= .14; v[X % 8 == 0] -= .1; btex('rack_plate', solid('rigsteel', v))
E = [el((x, 0, z), (x + 1.5, 16, z + 1.5), 'beam') for x in (0, 14.5) for z in (0, 14.5)] + [el((1.5, y, z), (14.5, y + 1.5, z + 1.5), 'beam', 'north south up down') for y in (0, 14.5) for z in (0, 14.5)] + [el((x, y, 1.5), (x + 1.5, y + 1.5, 14.5), 'beam', 'east west up down') for y in (0, 14.5) for x in (0, 14.5)]
E += [el((1.5, .2, 1.5), (14.5, 1, 14.5), 'plate', 'up down'), el((1.5, 15.2, 1.5), (14.5, 15.8, 14.5), 'plate', 'up down')]
model('drum_rack', {'parent': 'block/block', 'textures': {'particle': f'{ID}:block/rack_beam', 'beam': f'{ID}:block/rack_beam', 'plate': f'{ID}:block/rack_plate'}, 'elements': E, 'display': VIEW}); state('drum_rack', turned('drum_rack')); item('drum_rack', 'drum_rack')
v = .3 + grain('sb', .08); bevel(v, 2, 2, 14, 14, .3, .2); a = solid('nightsteel', v); d = np.hypot(X - 7.5, Y - 7.5); lit(a, (d > 4.4) & (d < 5.4), (170, 110, 240)); btex('stand_base', a); v = .45 + grain('sg', .1); bevel(v, 0, 0, 16, 16, .3, .25); v[Y % 4 == 3] -= .14; btex('stand_trim', solid('gold', v)); v = .4 + grain('sc', .08); v[:, 7:9] = .9; btex('stand_column', solid('nightsteel', v))
E = [el((2, 0, 2), (14, 2, 14), 'base'), el((3, 2, 3), (13, 4, 13), {'*': 'trim', 'up': 'base'}), el((6, 4, 6), (10, 9, 10), 'column'), el((4, 9, 4), (12, 10.5, 12), 'trim')] + [el((x, 10.5, z), (x + 1.5, 13, z + 1.5), 'trim') for x in (3.2, 11.3) for z in (3.2, 11.3)] + [el((x, 9.3, z), (x + 2, 10.7, z + 2), 'trim') for x in (3, 11) for z in (3, 11)]
model('singularity_stand', {'parent': 'block/block', 'textures': {'particle': f'{ID}:block/stand_base', **{k: f'{ID}:block/stand_{k}' for k in ('base', 'trim', 'column')}}, 'elements': E}); state('singularity_stand', {'full=false': {'model': f'{ID}:block/singularity_stand'}, 'full=true': {'model': f'{ID}:block/singularity_stand'}}); item('singularity_stand', 'singularity_stand')

# ---------------------------------------------------------------- the line
DIRS = {'down': (1, 0), 'up': (1, 1), 'north': (2, 0), 'south': (2, 1), 'west': (0, 0), 'east': (0, 1)}
def side(d, a0, a1, u0, u1, v0, v1):
    """a box a0..a1 deep from that side of the block, u and v across"""
    ax, far = DIRS[d]; o = [i for i in range(3) if i != ax]; f, t = [0] * 3, [0] * 3; f[ax], t[ax] = (16 - a1, 16 - a0) if far else (a0, a1); f[o[0]], t[o[0]] = u0, u1; f[o[1]], t[o[1]] = v0, v1; return f, t
v = .5 + grain('ls', .1); v[Y % 4 == 0] += .16; v[Y % 4 == 3] -= .12; btex('line_steel', solid('rigsteel', v)); v = .3 + grain('lr', .1); v[:, ::4] += .1; btex('line_rod', solid('rigsteel', v))
v = .8 + grain('hl', .08); g = np.zeros((16, 16, 4)); g[..., :3] = (np.clip(v, 0, 1) * 255)[..., None]; g[..., 3] = 255; btex('line_light', g)
def hoop(d, a0, a1, r, w, tex, **k):
    """an eight-sided ring round the middle, a0..a1 deep from that side; r is out to its flat sides, w how thick"""
    h = r * .4142; E = []; ax = 'xyz'[DIRS[d][0]]
    for q in ((8 - h, 8 + h, 8 + r - w, 8 + r), (8 - h, 8 + h, 8 - r, 8 - r + w), (8 + r - w, 8 + r, 8 - h, 8 + h), (8 - r, 8 - r + w, 8 - h, 8 + h)):
        for turn in (0, 45): E.append(el(*side(d, a0, a1, *q), tex, **({'rot': {'origin': [8, 8, 8], 'axis': ax, 'angle': 45}} if turn else {}), **k))
    return E
# at a machine: a funnel in steps, the colour of what it does, and the hole at the bottom of it
def head(d, i): return hoop(d, 0, 1.2, 7, 2.2, 'steel') + hoop(d, 1.2, 1.9, 6.3, 1.1, 'light', face={'tintindex': i, **GLOW}) + hoop(d, 1.2, 2.6, 5.4, 1, 'steel') + [el(*side(d, .3, .35, 3, 13, 3, 13), 'hole', face={**GLOW, 'uv': [0, 0, 16, 16]})]
btex('line_trim', solid('orange', .55 + grain('lt', .12))); v = .34 + grain('dk', .07); v[Y % 4 == 0] -= .08; v[X % 4 == 0] -= .05; a = solid('rigsteel', v); d = np.hypot(X - 7.5, Y - 7.5); put(a, (d > 5) & (d < 6.1), 'orange', .55); put(a, (abs(X - 7.5) < 1) & (Y > 4) & (Y < 11) | (abs(abs(X - 7.5) + (Y - 5)) < 1.6) & (Y < 9) & (abs(X - 7.5) < 3.6), 'orange', .7); btex('dock_deck', a)
v = .62 + grain('sw', .06); v[Y % 8 == 0] -= .2; btex('ship_hull', solid('stellar', v * 0 + .5)); w = np.zeros((16, 16, 4)); w[..., :3] = (np.array((206, 212, 220)) * (1 + (grain('sw', .1) - .12 * (Y % 8 == 0)))[..., None]); w[..., 3] = 255; btex('ship_hull', w)
g = np.zeros((16, 16, 4)); g[..., :3] = np.array((60, 190, 230)) + (np.clip(1 - abs(X - Y - 2) / 3, 0, 1) * 1.)[..., None] * np.array((150, 60, 25)); g[..., 3] = 255; btex('ship_glass', g)
LT = {'particle': f'{ID}:block/line_steel', **{k: f'{ID}:block/line_{k}' for k in ('steel', 'rod', 'trim', 'light', 'thread')}, **{k: f'{ID}:block/{k}' for k in ('hole', 'orbit', 'pulse', 'dock_deck', 'ship_hull', 'ship_glass')}}
# the pad: an eight-sided deck on feet, stars going round it, a lamp at each corner
PAD = [el((3.5, 1, 1), (12.5, 2.4, 15), {'*': 'steel', 'up': 'dock_deck'}), el((1, 1, 3.5), (15, 2.4, 12.5), {'*': 'steel', 'up': 'dock_deck'}), el((2.2, 1, 2.2), (13.8, 2.38, 13.8), {'*': 'steel', 'up': 'dock_deck'}), el((0, 2.46, 0), (16, 2.5, 16), 'orbit', 'up', face=GLOW)]
for x in (2.2, 12.3):
    for z in (2.2, 12.3): PAD += [el((x, 0, z), (x + 1.5, 1, z + 1.5), 'trim'), el((x + .25, 2.4, z + .25), (x + 1.25, 4.2, z + 1.25), 'rod'), el((x + .1, 4.2, z + .1), (x + 1.4, 4.9, z + 1.4), 'thread', face=GLOW)]
def piece(n, e, **k): model(n, {'render_type': 'cutout', 'textures': LT, 'elements': e, **k})
# the same dock in the metal of each step: hull, trim, deck and lamps
def recolour(n, t):
    a = np.array(Image.open(A + f'textures/block/{n}.png').convert('RGBA'), float); l = a[..., :3].max(-1); warm = a[..., 0] > a[..., 2] + 40; o = a.copy(); o[..., :3] = ramp(t, np.clip(l / 215, 0, 1)); q = ramp(TRIM[t], np.clip(l / 255, 0, 1)); o[warm, :3] = q[warm]; return o
for t in TIERS:
    X_ = {**LT}
    if t != 'rigsteel':
        for n in ('line_steel', 'line_rod', 'line_trim', 'dock_deck'): btex(f'{t}_{n}', recolour(n, t))
        X_ |= {'particle': f'{ID}:block/{t}_line_steel', 'steel': f'{ID}:block/{t}_line_steel', 'rod': f'{ID}:block/{t}_line_rod', 'trim': f'{ID}:block/{t}_line_trim', 'dock_deck': f'{ID}:block/{t}_dock_deck'}
    model(t + '_dock_pad', {'render_type': 'cutout', 'textures': X_, 'elements': PAD}); parts = [{'apply': {'model': f'{ID}:block/{t}_dock_pad'}}]
    for i, d in enumerate(DIRS): model(f'{t}_dock_bay_{d}', {'render_type': 'cutout', 'textures': X_, 'elements': head(d, i)}); parts.append({'when': {d: 'head'}, 'apply': {'model': f'{ID}:block/{t}_dock_bay_{d}'}})
    js(A + f'blockstates/{t}_dock.json', {'multipart': parts}); model(t + '_dock_item', {'parent': 'block/block', 'render_type': 'cutout', 'textures': X_, 'elements': PAD + head('north', -1)}); item(t + '_dock', t + '_dock_item')
# a freighter, nose to the south: keel, cabin, two engines, and a deck with rails for what it carries
def pair(a, b, t, **k): return [el(a, b, t, **k), el((16 - b[0], a[1], a[2]), (16 - a[0], b[1], b[2]), t, **k)]
SHIP = [el((5.6, 5, 2), (10.4, 6.4, 11.5), 'steel'), el((6.4, 4.4, 3.5), (9.6, 5, 10.5), 'rod'), el((5.2, 6.4, 2), (10.8, 6.8, 9.2), 'trim'), el((5.7, 5.2, 11.5), (10.3, 7.6, 13), 'ship_hull'), el((6.2, 5.4, 13), (9.8, 6.8, 14.4), 'ship_hull'), el((6.8, 5.6, 14.4), (9.2, 6.3, 15.4), 'trim'), el((6, 7.6, 11.6), (10, 8.6, 12.8), 'ship_glass', face=GLOW), el((6.3, 6.8, 13), (9.7, 7.7, 14), 'ship_glass', face=GLOW), el((6, 6.8, 9.2), (10, 8.2, 9.8), 'ship_hull'), el((7.7, 8.6, 11.8), (8.3, 10.2, 12.2), 'rod'), el((7.6, 10.2, 11.7), (8.4, 10.8, 12.3), 'light', face=GLOW)]
SHIP += pair((2.6, 4.8, 1.4), (4.9, 7.1, 6.6), 'steel') + pair((2.4, 4.6, 2.4), (5.1, 7.3, 3.2), 'trim') + pair((2.9, 5.1, 6.6), (4.6, 6.8, 7.6), 'ship_hull') + pair((3, 5.2, .8), (4.5, 6.7, 1.4), 'thread', face=GLOW) + pair((4.9, 5.4, 2.8), (5.6, 6.2, 5.6), 'rod') + pair((2, 5.6, 3.4), (2.6, 8.6, 5), 'ship_hull') + pair((5.2, 6.8, 2), (5.6, 7.8, 9.2), 'rod')
piece('shuttle', SHIP)

# ---------------------------------------------------------------- belts
# a strip of night sky that moves as fast as the goods do: 1.6 pixels a tick, round after ten
fr = []; sk = rng('sky'); cloud = sum(np.cos((X * i + Y * j) * np.pi / 8 + ph) for i, j, ph in ((1, 1, .4), (2, -1, 2.), (0, 2, 4.), (1, -2, 1.))) / 4; stars = [(sk.randint(2, 14), sk.randint(0, 16), k % 3) for k in range(9)]
for f in range(10):
    s = int(round(1.6 * f)); y0 = (Y + s) % 16; c = cloud[y0, X]; q = np.zeros((16, 16, 4)); q[..., :3] = np.array((13, 9, 28)) + np.clip(c, 0, 1)[..., None] * np.array((44, 14, 84)) + np.clip(-c, 0, 1)[..., None] * np.array((6, 18, 54)); q[..., 3] = 255
    for x, y, b in stars: q[(y - s) % 16, x, :3] = ((250, 246, 255), (170, 190, 255), (206, 150, 255))[b]
    dd = abs(X - 7.5).astype(int); b = (Y + s - dd) % 8; w = abs(X - 7.5) < 5; lit(q, w & (b == 0), (226, 176, 255)); lit(q, w & (b == 1), (140, 62, 236)); lit(q, w & (b == 2), (66, 26, 122)); fr.append(q)
a = strip(fr)
btex('belt_top', a, 1); v = .3 + grain('bb', .08); v[Y % 4 == 0] -= .1; btex('belt_base', solid('dark', v)); v = .52 + grain('br', .08); v[Y == 11] += .22; v[Y == 15] -= .2; q = solid('rigsteel', v); put(q, (X % 8 > 1) & (X % 8 < 6) & (Y == 13) & (X < 0), 'orange', .6); btex('belt_rail', q)
BT = {'particle': f'{ID}:block/belt_rail', 'top': f'{ID}:block/belt_top', 'base': f'{ID}:block/belt_base', 'rail': f'{ID}:block/belt_rail', 'beam': f'{ID}:block/rack_beam', 'pulse': f'{ID}:block/pulse', 'hole': f'{ID}:block/hole', 'orbit': f'{ID}:block/orbit'}
TOP = lambda a, b, **k: el(a, b, 'top', 'up', face=GLOW, **k)
FLAT = [el((1.5, 0, 0), (14.5, 4, 16), 'base', 'north south down'), TOP((1.5, 0, 0), (14.5, 4, 16))] + [el(a, b, 'pulse', 'east west up', face=GLOW) for a, b in (((-.06, 1.6, 0), (.5, 2.6, 16)), ((15.5, 1.6, 0), (16.06, 2.6, 16)))] + [ el((0, 0, 0), (1.5, 4.6, 16), 'rail'), el((14.5, 0, 0), (16, 4.6, 16), 'rail')]
def ramp_(ang): r = {'origin': [8, 11.5, 8], 'axis': 'x', 'angle': ang, 'rescale': True}; return [el((1.5, 9.8, 0), (14.5, 11.8, 16), 'base', 'north south down east west', rot=r), TOP((1.5, 9.8, 0), (14.5, 11.8, 16), rot=r)] + [el(a, b, 'pulse', 'east west', face=GLOW, rot=r) for a, b in (((-.06, 10.4, 0), (.5, 11.2, 16)), ((15.5, 10.4, 0), (16.06, 11.2, 16)))] + [ el((0, 9.6, 0), (1.5, 12.2, 16), 'rail', rot=r), el((14.5, 9.6, 0), (16, 12.2, 16), 'rail', rot=r)] + [el((x, 0, 7), (x + 1.4, 9, 9), 'beam') for x in (.6, 14)]
# faster belts run through the same strip in longer steps, and their arrows glow in their own colour
for t, k in zip(TIERS, (1, 2, 3, 4, 6)):
    q = BT
    if t != 'rigsteel':
        f = np.concatenate([fr[i * k % 10] for i in range(10)], 0); m = f[..., 2] > 115; m &= f[..., :3].max(-1) > f[..., :3].min(-1) + 50; g = f[..., :3].max(-1) / 255; c = np.array(LIT[t], float); f[m, :3] = np.clip(c * g[m][:, None] * 1.05, 0, 255); btex(t + '_belt_top', f, 1); btex(t + '_belt_rail', recolour('belt_rail', t)); q = {**BT, 'particle': f'{ID}:block/{t}_belt_rail', 'rail': f'{ID}:block/{t}_belt_rail', 'top': f'{ID}:block/{t}_belt_top'}
    for n, e in (('flat', FLAT), ('up', ramp_(45)), ('down', ramp_(-45))): model(f'{t}_belt_{n}', {'parent': 'block/block', 'textures': q, 'elements': e})
    state(t + '_belt', {a: b for n in ('flat', 'up', 'down') for a, b in turned(f'{t}_belt_{n}', slope=n).items()}); item(t + '_belt', t + '_belt_flat')
def case(n, marks):
    for f in ('north', 'south', 'east', 'west'):
        v = .34 + grain(n + f, .06); bevel(v, 1, 2, 15, 12, .26, .22); q = solid('rigsteel', v); put(q, ((X == 1) | (X == 14)) & (Y > 4) & (Y < 11), 'orange', .55); lit(q, np.hypot(X - 7.5, Y - 7.5) < 4.6, (6, 4, 12)); c = marks.get(f)
        if c: lit(q, (X > 5) & (X < 10) & (Y == 2), c)
        btex(f'{n}_{f}', q)
case('splitter', {'north': LIT['rigsteel'], 'east': LIT['rigsteel'], 'west': LIT['rigsteel']}); case('sorter', {'west': (79, 195, 247), 'east': (255, 214, 96), 'north': (237, 231, 216)})
v = .4 + grain('jt', .06); bevel(v, 1, 1, 15, 15, .28, .22); a = solid('rigsteel', v); b = a.copy(); d = np.hypot(X - 7.5, Y - 7.5); lit(a, (abs(X - 7.5) < 1) & (Y > 2) & (Y < 14) | (abs(Y - 7.5) < 1) & (X > 2) & (X < 13) | (abs(X - 7.5) + abs(Y - 3) < 2.6) & (Y >= 3) | (abs(Y - 7.5) + abs(X - 3) < 2.6) & (X >= 3) | (abs(Y - 7.5) + abs(X - 12) < 2.6) & (X <= 12), LIT['rigsteel']); btex('splitter_top', a)
lit(b, (d > 2.6) & (d < 4.4), (79, 195, 247)); lit(b, (d > 2.6) & (d < 4.4) & (X > 7), (255, 214, 96)); lit(b, d < 1.3, (237, 231, 216)); btex('sorter_top', b)
for n in ('splitter', 'sorter'):
    model('belt_' + n, {'parent': 'block/block', 'render_type': 'cutout', 'textures': {**BT, **{f: f'{ID}:block/{n}_{f}' for f in ('north', 'south', 'east', 'west')}, 'lid': f'{ID}:block/{n}_top'}, 'elements': FLAT + [el((1, 4, 1), (15, 14.5, 15), {'*': 'lid', **{f: f for f in ('north', 'south', 'east', 'west')}}), el((2.5, 14.5, 2.5), (13.5, 15, 13.5), 'lid'), el((0, 15.1, 0), (16, 15.15, 16), 'orbit', 'up', face=GLOW)] + [el(a, b, 'hole', f, face={**GLOW, 'uv': [0, 0, 16, 16]}) for f, a, b in (('north', (3.6, 4.1, .9), (12.4, 12.9, 1)), ('south', (3.6, 4.1, 15), (12.4, 12.9, 15.1)), ('west', (.9, 4.1, 3.6), (1, 12.9, 12.4)), ('east', (15, 4.1, 3.6), (15.1, 12.9, 12.4)))]})
    state('belt_' + n, {k: v for s in ('flat', 'up', 'down') for k, v in turned('belt_' + n, slope=s).items()}); item('belt_' + n, 'belt_' + n)

# ---------------------------------------------------------------- items
def edge(a):
    """a dark outline round whatever is drawn"""
    m = a[..., 3] > 0; o = np.zeros_like(m); o[1:] |= m[:-1]; o[:-1] |= m[1:]; o[:, 1:] |= m[:, :-1]; o[:, :-1] |= m[:, 1:]; o &= ~m; a[o] = (14, 15, 20, 255); return a
for t in TIERS[1:]:
    a = np.zeros((16, 16, 4)); v = .5 + grain(t + 'k', .08); bevel(v, 2, 3, 14, 14, .26, .22); m = (X >= 2) & (X < 14) & (Y >= 3) & (Y < 14); m &= ~(((X == 2) | (X == 13)) & ((Y == 3) | (Y == 13))); put(a, m, t, v); put(a, (abs(X - 7.5) < 2) & (Y >= 1) & (Y < 3), TRIM[t], .6); put(a, (abs(X - 7.5) < 1) & (Y == 2), TRIM[t], .15)
    up = (abs(X - 7.5) < (Y - 4.2)) & (Y > 4) & (Y < 9) & (abs(X - 7.5) < 4) | (abs(X - 7.5) < 1.6) & (Y >= 9) & (Y < 12); lit(a, up, LIT[t]); itex(t + '_kit', edge(a)); item(t + '_kit')
SYM = {'blank': ['      '] * 6, 'filter': ['######', ' #### ', '  ##  ', '  ##  ', '  ##  ', '      '], 'speed': ['# #   ', ' # #  ', '  # # ', '  # # ', ' # #  ', '# #   '], 'priority': ['  ##  ', ' #### ', '######', '  ##  ', '  ##  ', '  ##  '], 'share': ['#    #', ' #  # ', '  ##  ', '  ##  ', '  ##  ', '  ##  '], 'keep': ['######', '#    #', '# ## #', '# ## #', '#    #', '######'], 'redstone': ['  ##  ', '  ##  ', ' #### ', ' #### ', '  ##  ', '  ##  ']}
INK = {'filter': (79, 195, 247), 'speed': (255, 214, 96), 'priority': (124, 224, 138), 'share': (240, 150, 240), 'keep': (237, 231, 216), 'redstone': (255, 84, 64), 'blank': (0, 0, 0)}
for n, s in SYM.items():
    a = np.zeros((16, 16, 4)); v = .46 + grain('cd', .08); bevel(v, 3, 1, 13, 15, .26, .2); m = (X >= 3) & (X < 13) & (Y >= 1) & (Y < 15) & ~((X > 10) & (Y < 3) & (X - Y > 9)); put(a, m, 'board', v); put(a, m & (Y > 11) & (X % 2 == 0) & (X > 3) & (X < 12), 'gold', .7); put(a, m & (X >= 4) & (X < 12) & (Y >= 3) & (Y < 11), 'dark', .35)
    for y, r in enumerate(s):
        for x, c in enumerate(r):
            if c == '#': a[4 + y, 5 + x] = (*INK[n], 255)
    itex(n + '_card', edge(a)); item(n + '_card')
for k, t in enumerate(TIERS):
    a = np.zeros((16, 16, 4)); v = .5 + grain(t + 'c', .08); bevel(v, 3, 3, 13, 13, .26, .2); put(a, ((X == 1) | (X == 2) | (X == 13) | (X == 14)) & (Y > 3) & (Y < 13) & (Y % 2 == 0) | ((Y == 1) | (Y == 2) | (Y == 13) | (Y == 14)) & (X > 3) & (X < 13) & (X % 2 == 0), 'gold', .7); put(a, (X > 2) & (X < 13) & (Y > 2) & (Y < 13), t, v); put(a, (X > 4) & (X < 11) & (Y > 4) & (Y < 11), 'dark', .3)
    for x, y in ((7, 5), (8, 5), (6, 7), (7, 6), (8, 6), (9, 7), (7, 7), (8, 7), (5, 9), (6, 8), (7, 8), (8, 8), (9, 8), (10, 9), (7, 9), (8, 9)): a[y, x] = (*LIT[t], 255)
    a[10, 7] = a[10, 8] = (255, 250, 240, 255); itex(t + '_chip', edge(a)); item(t + '_chip')
a = np.zeros((16, 16, 4)); d = (X + Y) - 15; m = (abs(d) <= 1) & (X >= 2) & (X <= 11); put(a, m, 'rigsteel', .55 + d * -.15); q = np.hypot(X - 11.5, Y - 3.5); put(a, (q < 3.6) & (q > 1.5), 'orange', .75 - (X + Y - 11) * .05); lit(a, q <= 1.2, LIT['pressteel']); put(a, (X - Y == -9) & (X > 2) & (X < 5) | (X == 5) & (Y == 13) | (X == 6) & (Y == 12) | (X == 4) & (Y == 14), 'rigsteel', .75); itex('line_key', edge(a)); js(A + 'models/item/line_key.json', {'parent': 'item/handheld', 'textures': {'layer0': f'{ID}:item/line_key'}})

# ---------------------------------------------------------------- silos: silo_plan.py shapes them, here is only the controller
import silo_plan
def js1(p, o): os.makedirs(os.path.dirname(p), exist_ok=True); open(p, 'w', encoding='utf-8', newline='\n').write(json.dumps(o, separators=(',', ':')) + '\n')
info, pieces = silo_plan.write(js1, btex, A, ID); js1(R + 'silos.json', info); print('silo pieces', pieces)
a = solid('dark', .3 + grain('sc', .08)); lit(a, (X > 1) & (X < 14) & (Y > 1) & (Y < 14), (8, 14, 18))
for k, (c, h) in enumerate((((112, 232, 150), 7), ((236, 224, 120), 9), ((255, 150, 40), 5), ((130, 150, 255), 6))): x = 2 + k * 3; lit(a, (X >= x) & (X < x + 2) & (Y < 12) & (Y >= 12 - h), c); lit(a, (X >= x) & (X < x + 2) & (Y < 12 - h) & (Y > 2), (28, 38, 46))
lit(a, (Y == 13) & (X > 1) & (X < 14) & (X % 2 == 0), (242, 163, 58)); btex('silo_screen', a)
CT = {'particle': f'{ID}:block/line_steel', 'steel': f'{ID}:block/line_steel', 'trim': f'{ID}:block/line_trim', 'rod': f'{ID}:block/line_rod', 'screen': f'{ID}:block/silo_screen', 'pulse': f'{ID}:block/pulse', 'hole': f'{ID}:block/hole'}
model('silo_controller', {'parent': 'block/block', 'render_type': 'cutout', 'textures': CT, 'elements': [el((1, 0, 2), (15, 2, 15), 'trim'), el((2, 2, 4), (14, 9, 14), 'steel'), el((1, 9, 3), (15, 11, 15), 'rod'), el((1.5, 11, 8), (14.5, 16, 14), 'steel'), el((2.5, 11.4, 7.9), (13.5, 15.6, 8), 'screen', 'north', face={**GLOW, 'uv': [1, 1, 15, 15]}), el((3, 3, 3.9), (13, 8, 4), 'hole', 'north', face={**GLOW, 'uv': [0, 4, 16, 12]}), el((1, 11, 7), (1.5, 16, 14.5), 'trim'), el((14.5, 11, 7), (15, 16, 14.5), 'trim'), el((1, 11.02, 3.4), (15, 11.1, 4.2), 'pulse', 'up', face=GLOW)]})
state('silo_controller', turned('silo_controller')); item('silo_controller', 'silo_controller')

# ---------------------------------------------------------------- names
CAP = {t: t.capitalize() for t in TIERS}; L = {'itemGroup.starhold': 'Starhold'}
for t in TIERS: L[f'block.{ID}.{t}_drum'] = CAP[t] + ' Drum'
for t in TIERS[1:]: L[f'item.{ID}.{t}_kit'] = CAP[t] + ' Upgrade Kit'
L |= {f'block.{ID}.{k}': v for k, v in {'drum_rack': 'Drum Rack', 'singularity_stand': 'Singularity Stand', 'silo_controller': 'Silo Controller', 'silo_shell': 'Silo', 'silo_frame': 'Silo', 'silo_ladder': 'Silo Ladder', **{t + '_dock': CAP[t] + ' Shuttle Dock' for t in TIERS}, **{t + '_belt': CAP[t] + ' Belt' for t in TIERS}, 'belt_splitter': 'Belt Splitter', 'belt_sorter': 'Belt Sorter'}.items()} | {f'item.{ID}.line_key': 'Dock Key'} | {f'item.{ID}.{t}_chip': CAP[t] + ' Flight Chip' for t in TIERS} | {f'item.{ID}.{k}_card': k.capitalize() + ' Card' for k in SYM}
L |= {f'{ID}.{k}': v for k, v in {
 'drum.empty': 'Empty, holds %s buckets', 'drum.holds': '%s: %s of %s buckets', 'drum.lock': ', locked to %s', 'drum.nothing': 'Nothing in it to lock to', 'drum.tip': 'Keeps its liquid when you pick it up. Sneak and right-click with an empty hand to lock it to one liquid.',
 'rack.empty': 'No drum in here', 'rack.all': ' (%s drums in %s racks work as one)', 'stand.only': 'Only a singularity fits here', 'kit.tip': 'Right-click a placed %s to make it a %s. What is in it stays in it.', 'kit.no': 'This kit is for a %s',
 'line.rates': '%s items and %s buckets a second, %s FE a tick', 'line.hot': 'Carries lava, but nothing hotter', 'line.tip': 'Put it against a machine and link it to other docks with a Dock Key: shuttles fly items, liquids, gas and power across. Right-click to set it.', 'dock.alone': 'Put a machine, chest or tank next to this dock',
 'chip.reach': 'Shuttles fly up to %s blocks', 'chip.all': 'Shuttles fly anywhere in this world', 'chip.tip': 'Right-click a dock with it. Of two linked docks the better chip counts.', 'head.chip': 'Chip', 'head.chip.tip': 'A Flight Chip lets shuttles fly farther. From here they reach %s blocks now.', 'status.no_link': 'No dock linked',
 'silo.plain': 'Silo', 'silo.gas': 'Gas Sphere', 'silo.hot': 'Hot Silo', 'silo.cold': 'Cold Silo', 'silo.short.plain': 'Plain', 'silo.short.gas': 'Gas', 'silo.short.hot': 'Hot', 'silo.short.cold': 'Cold',
 'silo.for.plain': '%s buckets of any liquid that is neither very hot nor very cold', 'silo.for.gas': '%s buckets of any gas', 'silo.for.hot': '%s buckets of lava, Tarfire, Coremelt and the like', 'silo.for.cold': '%s buckets of Duskwater and other very cold liquids',
 'silo.tip': 'Builds a silo behind itself, 11 by 11 blocks. Pick one of four in its window and bring the parts.', 'silo.inside': 'Kept in it: %s, %s buckets', 'silo.holding': 'It still keeps %s, which doesn\'t belong in that one', 'silo.wrong': '%s belongs in a %s', 'silo.blocked': '%s blocks are in the way, or another silo is',
 'silo.load': 'Bring parts', 'silo.load.tip': 'Hands over the parts you carry. Once it has them all it builds itself. Hoppers, belts and shuttles can bring them too.', 'silo.building': 'Going up: %s%%', 'silo.folding': 'Coming down: %s%%', 'silo.empty': 'Empty', 'silo.amount': '%s buckets', 'silo.room': 'of %s', 'silo.full': '%s%% full',
 'silo.lock': 'Lock', 'silo.locked': 'Locked', 'silo.lock.tip': 'Locked, it takes only the liquid that is in it now, even once it has run dry', 'silo.fold': 'Take down', 'silo.sure': 'Really?', 'silo.fold.tip': 'Takes the silo down. You get every part back, and the controller keeps what is in the tank.',
 'silo.kit': 'Stellar Upgrade Kit', 'silo.kit.short': 'Kit', 'silo.kit.tip': 'A Stellar Upgrade Kit gives it four times the room', 'silo.kit.stuck': 'It holds too much to do without the kit', 'swap.tip': 'Right-click a placed one of another kind to put this in its place. Everything set on it stays.', 'belt.rate': '%s items a second', 'belt.belt': 'Drop or place things on it, or stand on it. It climbs where the next belt is a block higher. Redstone stops it.', 'belt.splitter': 'Shares what comes in between left, ahead and right', 'belt.sorter': 'Sends what is on its lists left or right, and the rest straight on',
 'card.filter': 'Lets through only what is on the list, or everything but that. A bucket or drum stands for its liquid.', 'card.speed': 'Adds the dock\'s full speed once more. More than one can go in.', 'card.priority': 'Goods go to the highest number first. Without this card a head counts as 0.', 'card.share': 'Takes turns between all the places goods can go, instead of filling the nearest first', 'card.keep': 'Leaves this many of each item, or buckets of a liquid, in the machine when taking, and stops at this many when giving', 'card.redstone': 'Works only with a redstone signal, or only without one',
 'mode.open': 'Open', 'mode.take': 'Take', 'mode.give': 'Give', 'mode.off': 'Off', 'mode.open.long': 'Open: brings goods here, and accepts what the machine sends out by itself', 'mode.take.long': 'Take: pulls goods out of the machine', 'mode.give.long': 'Give: only brings goods here', 'mode.off.long': 'Off: nothing passes here',
 'head.items': 'Items', 'head.liquids': 'Liquids', 'head.power': 'Power', 'head.items.tip': 'Items may pass here', 'head.liquids.tip': 'Liquids and gas may pass here', 'head.power.tip': 'Power may pass here', 'head.allow': 'Only these', 'head.deny': 'All but these', 'head.signal': 'With signal', 'head.no_signal': 'Without signal',
 'head.cards': 'Cards', 'head.filter': 'Filter', 'head.priority': 'Priority', 'head.keep': 'Keep', 'head.runs': 'Redstone', 'head.needs': 'Needs a %s', 'head.steps': 'Hold Shift for steps of 10, Ctrl for 64', 'head.ghost': 'Click with an item to put it on the list. It stays yours.', 'head.card': '%s put in', 'head.card.no': 'That card doesn\'t fit here any more',
 'status.idle': 'Waiting', 'status.working': 'Working', 'status.no_room': 'No room', 'status.too_hot': 'Too hot', 'status.stopped': 'Stopped',
 'key.copied': 'Settings copied', 'key.pasted': 'Settings pasted', 'key.short': 'Settings pasted, but you don\'t have all the cards', 'key.forgot': 'Cleared', 'key.from': 'Now right-click the dock to link it to', 'key.joined': 'Docks linked: shuttles can fly', 'key.cut': 'Docks no longer linked', 'key.far': 'Too far: %s blocks, and shuttles reach %s. A better Flight Chip helps.', 'key.world': 'That dock is in another world', 'key.gone': 'The first dock is gone or too far away to reach',
 'key.tip.link': 'Right-click one dock, then another, to link them. Do it again to part them.', 'key.tip.copy': 'Sneak and right-click to copy a dock\'s settings, then right-click others to paste them', 'key.tip.belt': 'Right-click a belt to turn it', 'key.tip.full': 'Holds copied settings. Sneak and right-click the air to clear them.', 'key.tip.from': 'Linking from %s',
 'sorter.left': 'To the left', 'sorter.right': 'To the right', 'sorter.rest': 'The rest goes straight on'}.items()}

# ---------------------------------------------------------------- recipes, loot, tags
I, W = 'ironstar:', 'starwrought:'
def recipe(n, rows, key, count=1): js(D + f'{ID}/recipe/{n}.json', {'type': 'minecraft:crafting_shaped', 'category': 'misc', 'pattern': rows, 'key': {k: ({'tag': v[1:]} if v[0] == '#' else {'item': v}) for k, v in key.items()}, 'result': {'id': f'{ID}:{n}', 'count': count}})
S = ID + ':'
recipe('rigsteel_drum', ['PSP', 'PGP', 'PPP'], {'P': I + 'rigsteel_plate', 'S': I + 'seal', 'G': '#c:glass_panes'}); recipe('drum_rack', ['RPR', 'R R', 'RPR'], {'R': I + 'rigsteel_rod', 'P': I + 'rigsteel_plate'}, 2)
recipe('singularity_stand', [' C ', 'PSP', 'PPP'], {'C': W + 'star_alloy', 'S': W + 'star_core', 'P': I + 'nightsteel_plate'})
recipe('pressteel_kit', ['PSP', 'PCP', 'PBP'], {'P': I + 'pressteel_plate', 'S': I + 'seal', 'C': I + 'pressure_circuit', 'B': I + 'upgrade_blank'}); recipe('nightsteel_kit', ['PSP', 'PCP', 'PBP'], {'P': I + 'nightsteel_plate', 'S': I + 'heat_exchanger', 'C': I + 'dusk_processor', 'B': I + 'upgrade_blank'})
recipe('stellar_kit', ['PSP', 'PCP', 'PBP'], {'P': W + 'stellar_alloy', 'S': W + 'star_core', 'C': I + 'abyssal_processor', 'B': I + 'upgrade_blank'}); recipe('singularity_kit', ['PSP', 'PCP', 'PBP'], {'P': W + 'void_alloy', 'S': '#starhold:singularities', 'C': I + 'core_processor', 'B': I + 'upgrade_blank'})
recipe('rigsteel_dock', ['TWT', 'PMP', 'PPP'], {'P': I + 'rigsteel_plate', 'M': I + 'motor', 'T': I + 'pipe', 'W': I + 'insulated_wire'}, 2)
for k, (p, c, x) in enumerate(((I + 'rigsteel_plate', I + 'etched_board', I + 'amber_rod'), (I + 'pressteel_plate', I + 'pressure_circuit', I + 'amber_rod'), (I + 'nightsteel_plate', I + 'dusk_processor', I + 'amber_rod'), (W + 'stellar_alloy', I + 'abyssal_processor', W + 'star_core'), (W + 'void_alloy', I + 'core_processor', '#starhold:singularities'))): recipe(TIERS[k] + '_chip', ['PCP', 'XOX', 'PCP'], {'P': p, 'C': c, 'X': x, 'O': S + TIERS[k - 1] + '_chip' if k else 'minecraft:compass'})
recipe('rigsteel_belt', ['BBB', 'RMR', 'PPP'], {'B': I + 'seep_rubber', 'R': I + 'rigsteel_rod', 'M': I + 'motor', 'P': I + 'rigsteel_plate'}, 12)
recipe('belt_splitter', ['PPP', 'BGB', 'PBP'], {'P': I + 'rigsteel_plate', 'B': S + 'rigsteel_belt', 'G': I + 'gearbox'}); recipe('belt_sorter', ['PPP', 'BCB', 'PBP'], {'P': I + 'rigsteel_plate', 'B': S + 'rigsteel_belt', 'C': I + 'memory_chip'})
# each step is made from the one before: four docks or six belts at a time
for k, (p, c) in enumerate(((I + 'pressteel_plate', I + 'pressure_circuit'), (I + 'nightsteel_plate', I + 'dusk_processor'), (W + 'stellar_alloy', I + 'abyssal_processor'), (W + 'void_alloy', '#starhold:singularities'))):
    recipe(TIERS[k + 1] + '_dock', ['DPD', 'PCP', 'DPD'], {'D': S + TIERS[k] + '_dock', 'P': p, 'C': c}, 4); recipe(TIERS[k + 1] + '_belt', ['BBB', 'PCP', 'BBB'], {'B': S + TIERS[k] + '_belt', 'P': p, 'C': c}, 6)
recipe('silo_controller', ['PEP', 'GMG', 'PPP'], {'P': I + 'pressteel_plate', 'E': I + 'pressure_circuit', 'G': I + 'pressure_gauge', 'M': I + 'machine_casing'})
recipe('line_key', ['  O', ' R ', 'R  '], {'O': I + 'amber_rod', 'R': I + 'rigsteel_rod'}); recipe('blank_card', ['PEP', 'PPP'], {'P': I + 'rigsteel_plate', 'E': I + 'etched_board'}, 4)
for c, i in {'filter': I + 'filter', 'speed': I + 'motor', 'priority': I + 'memory_chip', 'share': 'minecraft:comparator', 'keep': 'minecraft:chest', 'redstone': 'minecraft:redstone_torch'}.items(): js(D + f'{ID}/recipe/{c}_card.json', {'type': 'minecraft:crafting_shapeless', 'category': 'misc', 'ingredients': [{'item': S + 'blank_card'}, {'item': i}], 'result': {'id': f'{ID}:{c}_card', 'count': 1}})
BLOCKS = [t + '_drum' for t in TIERS] + ['drum_rack', 'singularity_stand'] + [t + '_dock' for t in TIERS] + [t + '_belt' for t in TIERS] + ['belt_splitter', 'belt_sorter', 'silo_controller']
for b in BLOCKS: js(D + f'{ID}/loot_table/blocks/{b}.json', {'type': 'minecraft:block', 'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': S + b, **({'functions': [{'function': 'minecraft:copy_components', 'source': 'block_entity', 'include': [S + 'content', S + 'lock']}]} if b.endswith(('_drum', 'silo_controller')) else {})}], **({} if b.endswith(('_drum', 'silo_controller')) else {'conditions': [{'condition': 'minecraft:survives_explosion'}]})}]})
js(D + 'minecraft/tags/block/climbable.json', {'values': [S + 'silo_ladder']}); js(D + 'minecraft/tags/block/mineable/pickaxe.json', {'values': [S + b for b in BLOCKS]}); sing = sorted(f[:-4] for f in os.listdir('../machines-mod/src/main/resources/assets/starwrought/textures/item') if __import__('re').fullmatch(r'.*_singularity(_\d)?\.png|cosmic_black_hole\.png', f)); js(D + f'{ID}/tags/item/singularities.json', {'values': [{'id': W + s, 'required': False} for s in sing]})
print(len(BLOCKS), 'blocks', len(L), 'names', len(sing), 'singularities')
# ---------------------------------------------------------------- the guide's chapters, then all the names
import guide
guide.build(A, D, L, info); js(A + 'lang/en_us.json', L)
