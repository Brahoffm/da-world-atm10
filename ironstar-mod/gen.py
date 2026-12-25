"""IronStar: draws every texture and writes every model, blockstate, name, recipe, loot table, tag and world generation file into src/main/resources.
usage: python gen.py   (from ironstar-mod; needs Pillow and numpy). Stage 1 machine recipes come from recipes.txt, their amounts from AMOUNT below."""
import json, math, os, re, shutil, sys, zipfile
import numpy as np
from PIL import Image
ID = 'ironstar'; R = 'src/main/resources/'; A = R + f'assets/{ID}/'; D = R + 'data/'
JAR = next((p for p in (sys.argv[1:] + [__import__('os').path.expanduser('~/.starbore-build/moddev/artifacts/neoforge-21.1.268-client-extra-aka-minecraft-resources.jar')]) if os.path.exists(p)), None)
VAN = zipfile.ZipFile(JAR)
def van(p): return json.loads(VAN.read(f'assets/minecraft/{p}.json'))
for d in (A + 'textures', A + 'models', A + 'blockstates', D + f'{ID}/recipe', D + f'{ID}/loot_table', D + f'{ID}/advancement', D + f'{ID}/damage_type', D + f'{ID}/tags', D + f'{ID}/worldgen', D + f'{ID}/dimension', D + f'{ID}/dimension_type', D + f'{ID}/neoforge', D + 'c', D + 'minecraft'): shutil.rmtree(d, ignore_errors=True)   # only what this script writes itself
def js(path, o): os.makedirs(os.path.dirname(path), exist_ok=True); open(path, 'w', encoding='utf-8', newline='\n').write(json.dumps(o, indent=1, ensure_ascii=False) + '\n')
def save(path, a, frames=0, time=2, blend=True):
    os.makedirs(os.path.dirname(path), exist_ok=True); Image.fromarray(np.clip(a, 0, 255).astype('uint8'), 'RGBA').save(path, optimize=True)
    if frames: js(path + '.mcmeta', {'animation': {'frametime': time, 'interpolate': blend}})
def btex(n, a, **k): save(A + f'textures/block/{n}.png', a, **k)
def itex(n, a): save(A + f'textures/item/{n}.png', a)
METALS, FORMS = ['ferrotite', 'seepcopper', 'rigsteel'], ['ingot', 'nugget', 'dust', 'plate', 'rod', 'gear', 'wire']

# ================================================================ drawing
PAL = {  # dark to light
 'ferrotite': [(24, 32, 44), (52, 69, 88), (92, 116, 140), (142, 170, 192), (206, 226, 238)], 'seepcopper': [(38, 32, 22), (92, 66, 38), (158, 112, 62), (176, 160, 92), (222, 222, 150)],
 'rigsteel': [(18, 18, 22), (48, 49, 56), (92, 94, 102), (146, 148, 154), (222, 222, 220)], 'tar': [(8, 7, 7), (22, 19, 18), (40, 34, 31), (66, 57, 51), (120, 108, 96)],
 'bog': [(34, 38, 26), (66, 70, 44), (98, 98, 62), (128, 124, 82), (164, 158, 112)], 'crete': [(38, 38, 40), (58, 58, 60), (76, 76, 78), (94, 94, 95), (122, 122, 121)], 'seepwood': [(28, 38, 28), (50, 66, 44), (74, 94, 60), (98, 120, 76), (134, 154, 100)],
 'salt': [(150, 124, 140), (196, 172, 184), (228, 212, 218), (246, 236, 236), (255, 252, 248)], 'glow': [(40, 92, 44), (76, 158, 66), (134, 214, 92), (196, 246, 138), (240, 255, 206)], 'amber': [(120, 58, 12), (196, 104, 22), (242, 163, 58), (255, 204, 112), (255, 240, 196)],
 'leather': [(52, 30, 18), (92, 54, 32), (134, 82, 48), (170, 110, 68), (206, 150, 102)], 'coke': [(20, 21, 26), (40, 42, 50), (66, 69, 80), (104, 108, 122), (168, 174, 190)], 'resin': [(42, 22, 8), (86, 46, 14), (138, 78, 24), (190, 122, 48), (244, 196, 116)],
 'paper': [(44, 40, 36), (70, 64, 57), (98, 90, 80), (126, 117, 104), (164, 154, 138)], 'rubber': [(20, 36, 24), (38, 64, 42), (60, 96, 62), (90, 134, 88), (146, 190, 136)], 'wood': [(52, 36, 20), (90, 64, 36), (128, 94, 54), (160, 122, 74), (192, 154, 100)],
 'glass': [(66, 92, 98), (112, 148, 154), (164, 200, 204), (206, 234, 236), (246, 255, 255)], 'orange': [(120, 44, 10), (186, 72, 16), (238, 112, 30), (255, 150, 62), (255, 200, 130)], 'iron': [(68, 54, 48), (128, 110, 102), (178, 164, 156), (214, 206, 200), (246, 242, 238)],
 'copper': [(86, 38, 22), (140, 66, 40), (192, 98, 62), (226, 138, 94), (252, 190, 146)], 'gold': [(120, 74, 14), (186, 126, 26), (236, 184, 56), (252, 222, 104), (255, 248, 188)], 'seep': [(10, 34, 18), (22, 66, 34), (44, 108, 54), (88, 164, 82), (160, 226, 130)], 'screen': [(8, 22, 16), (14, 44, 30), (26, 84, 52), (74, 176, 96), (190, 255, 176)]}
def ramp(p, v):
    c = np.array(PAL[p], float); v = np.clip(np.asarray(v, float), 0, 1) * 4; i = np.minimum(v.astype(int), 3); f = (v - i)[..., None]
    return c[i] * (1 - f) + c[i + 1] * f
def rng(*k): return np.random.RandomState(abs(hash_(' '.join(map(str, k)))) % 2**31)
def hash_(s):
    h = 2166136261
    for ch in s.encode(): h = (h ^ ch) * 16777619 & 0xFFFFFFFF
    return h
def noise(n, k, *seed):
    """soft noise that repeats at the edges"""
    r = rng('n', *seed).rand(k, k); x = np.arange(n) * k / n; i = x.astype(int); f = x - i; f = f * f * (3 - 2 * f); j = (i + 1) % k
    a = r[i][:, i] * (1 - f) + r[i][:, j] * f; b = r[j][:, i] * (1 - f) + r[j][:, j] * f; return a * (1 - f[:, None]) + b * f[:, None]
def grain(seed, amt=.1): return (rng('g', seed).rand(16, 16) - .5) * amt
Y, X = np.mgrid[0:16, 0:16]
def solid(p, v): a = np.zeros((16, 16, 4)); a[..., :3] = ramp(p, v); a[..., 3] = 255; return a
def bevel(v, x0, y0, x1, y1, hi=.2, lo=.2):
    v[y0, x0:x1] += hi; v[y0:y1, x0] += hi * .7; v[y1 - 1, x0:x1] -= lo; v[y0:y1, x1 - 1] -= lo * .7
def rivet(v, x, y): v[y, x] += .3; v[(y + 1) % 16, (x + 1) % 16] -= .16

# ---------------------------------------------------------------- blocks of metal
def metal_blocks(m):
    base = .5 + grain(m, .05) + (noise(16, 4, m) - .5) * .12 + ((Y % 2) * .02)
    v = base.copy(); bevel(v, 0, 0, 16, 16, .22, .26)
    for y in (5, 10): v[y] -= .22; v[y + 1 if y < 15 else y] += .1
    for x, y in ((2, 2), (13, 2), (2, 13), (13, 13)): rivet(v, x, y)
    btex(m + '_block', solid(m, v))
    v = base - .02; bevel(v, 0, 0, 16, 16, .16, .2); v[2:14, 2:14] -= .06; bevel(v, 2, 2, 14, 14, -.14, -.12)
    for x, y in ((1, 1), (14, 1), (1, 14), (14, 14)): rivet(v, x % 16, y % 16)
    btex(m + '_panel', solid(m, v))
    v = base.copy()
    for ty in (0, 8):
        for tx in (0, 8): v[ty:ty + 8, tx:tx + 8] += (rng(m, tx, ty).rand() - .5) * .1; bevel(v, tx, ty, tx + 8, ty + 8, .16, .22)
    btex(m + '_tile', solid(m, v))
    v = base.copy(); hole = np.zeros((16, 16), bool)
    for ty in range(4):
        for tx in range(4): hole[ty * 4 + 1:ty * 4 + 3, tx * 4 + 1:tx * 4 + 3] = True
    v[np.roll(hole, 1, 0) & ~hole] -= .2; v[np.roll(hole, -1, 0) & ~hole] += .16; a = solid(m, v); a[hole] = 0; btex(m + '_grate', a)
    v = base - .1; v[:, 0:3] += .16; v[:, 13:16] += .1; v[:, 3] -= .22; v[:, 12] += .05; v[:, 0] += .12; v[:, 15] -= .2
    for y in (2, 10): rivet(v, 1, y); rivet(v, 14, y)
    btex(m + '_beam_side', solid(m, v))
    v = np.full((16, 16), .12); v[0:3] = v[13:16] = .56; v[3:13, 6:10] = .5; v[0] += .2; v[15] -= .2; v[3:13, 6] += .14; v[3:13, 9] -= .16; btex(m + '_beam_end', solid(m, v + grain(m + 'e', .05)))
    v = base.copy(); hole = np.zeros((16, 16), bool); hole[(Y % 4 != 0) & (X % 4 != 0) & (Y % 8 != 4)] = True
    for y in range(16):
        for x in range(16):
            if (x + y) % 8 in (0,) or (x - y) % 8 == 0: hole[y, x] = False
    v[Y % 8 == 0] += .15; a = solid(m, v); a[hole] = 0; btex(m + '_catwalk', a)
    v = base.copy(); a = solid(m, v); keep = (Y <= 2) | (Y == 7) | (Y == 8) | (X % 8 == 7) | (X % 8 == 0) & (X > 0); keep[:, 7:9] = True; v[0] += .25; v[2] -= .2; v[7] += .18; v[:, 7] += .12; v[:, 8] -= .12; a = solid(m, v); a[~keep] = 0; btex(m + '_railing', a)
    v = base.copy(); bevel(v, 0, 0, 16, 16, .22, .24); v[4:12, 4:12] -= .2; bevel(v, 4, 4, 12, 12, -.12, -.16); v[7:9, 6:10] = .85; v[9, 6:10] = .1
    for x, y in ((2, 2), (13, 2), (2, 13), (13, 13)): rivet(v, x, y)
    btex(m + '_hatch', solid(m, v))
    v = base.copy(); bevel(v, 0, 0, 16, 16, .2, .22); a = solid(m, v); d = np.hypot(X - 7.5, Y - 7.5); q = (np.abs(X - 7.5) < 5) & (np.abs(Y - 7.5) < 5); a[q, :3] = ramp('amber', np.clip(1.12 - d / 9, 0, 1))[q]
    for k in (5, 10): a[k, 3:13, :3] *= .72; a[3:13, k, :3] *= .72
    btex(m + '_lamp', a)
exec(open('stage2.py', encoding='utf-8').read())
exec(open('stage3.py', encoding='utf-8').read())
exec(open('stage4.py', encoding='utf-8').read())
exec(open('stage5.py', encoding='utf-8').read())
exec(open('stage6.py', encoding='utf-8').read())
exec(open('stage7.py', encoding='utf-8').read())
for m in METALS: metal_blocks(m)

# ---------------------------------------------------------------- stone and wood
def bricks(seed, h=4, w=8, off=4):
    v = np.zeros((16, 16))
    for y in range(16):
        row = y // h
        for x in range(16):
            xx = (x + (row % 2) * off) % 16; n = xx // w; e = rng(seed, row, n).rand() * .18
            v[y, x] = .5 + e - .06 + (.14 if y % h == 0 else 0) - (.1 if y % h == h - 2 else 0); v[y, x] = .1 if y % h == h - 1 or xx % w == w - 1 else v[y, x]
    return v
def crack(v, seed):
    r = rng('crack', seed); v = v.copy()
    for _ in range(4):
        x, y = r.randint(0, 16), r.randint(0, 16)
        for _ in range(9): v[y % 16, x % 16] -= .34; v[(y + 1) % 16, x % 16] += .06; x += r.randint(-1, 2); y += r.randint(0, 2)
    return v
def stones(base, root, p, v, pv):
    btex(base, solid(p, v)); btex('polished_' + root, solid(p, pv)); btex('cracked_' + root, solid(p, crack(v, root)))
v = .28 + noise(16, 4, 't1') * .3 + noise(16, 8, 't2') * .22 + grain('tar', .12); v[(noise(16, 5, 't3') > .7)] += .24; ts = v
def smooth(v, amp=.45): v = v.mean() + (v - v.mean()) * amp; bevel(v, 0, 0, 16, 16, .14, .16); return v
stones('tarstone', 'tarstone', 'tar', ts, smooth(ts)); b = bricks('bog'); stones('bog_bricks', 'bog_brick', 'bog', b + grain('b', .1), smooth(.52 + (noise(16, 5, 'bp') - .5) * .3))
v = .46 + (noise(16, 6, 'c1') - .5) * .16 + grain('crete', .2); r = rng('peb')
for _ in range(16): v[r.randint(16), r.randint(16)] += .3
stones('tarcrete', 'tarcrete', 'crete', v, smooth(v, .5))
v = np.zeros((16, 16))
for y in range(16): k = y // 4; v[y] = .5 + (rng('pl', k).rand() - .5) * .14 + (noise(16, 3, 'w', k)[y] - .5) * .1 + np.sin(X[y] * .5 + k * 2 + np.sin(X[y] * .9 + k)) * .05; v[y] -= .26 if y % 4 == 3 else 0
for k, x in enumerate((5, 12, 2, 9)): v[k * 4:k * 4 + 3, x] -= .2
planks = v + grain('pl', .05); btex('seepwood_planks', solid('seepwood', planks))
v = .5 + grain('st', .06)
for ty in (0, 8):
    for tx in (0, 8): g = noise(16, 4, 'st', tx, ty)[:8, :8]; v[ty:ty + 8, tx:tx + 8] += ((g if (tx + ty) % 16 else g.T) - .5) * .3 + ((np.arange(8)[:, None] if (tx + ty) % 16 else np.arange(8)) % 3 == 0) * -.08; bevel(v, tx, ty, tx + 8, ty + 8, .12, .2)
btex('seepwood_tiles', solid('seepwood', v)); v = planks.copy(); bevel(v, 0, 0, 16, 16, .1, .16); v[:, 2:4] = .3; v[:, 12:14] = .3; v[7:9, 3:13] = .28; a = solid('seepwood', v); a[4:7, 5:11] = a[9:12, 5:11] = 0; btex('seepwood_trapdoor', a)
v = .3 + noise(16, 4, 'ck') * .3 + grain('ck', .2)
for y, x in ((0, 0), (0, 8), (8, 4), (8, 12)): bevel(v, x, y, min(16, x + 8), y + 8, .2, .2)
btex('coke_block', solid('coke', v))
mud = solid('bog', .16 + noise(16, 4, 'm1') * .24 + grain('mud', .1)); btex('seep_spring', mud); a = mud.copy(); d = np.hypot(X - 7.5, Y - 7.5) + (noise(16, 5, 'sp') - .5) * 3; a[d < 5, :3] = ramp('seep', .85 - d / 9)[d < 5]; btex('seep_spring_top', a)

# ---------------------------------------------------------------- plants, liquids
a = np.zeros((16, 16, 4)); r = rng('salt')
for cx, top, w in ((4, 8, 2), (7, 4, 3), (11, 6, 2), (9, 9, 2), (2, 11, 1), (13, 11, 1)):
    for y in range(top, 16):
        ww = min(w, (y - top) // 2 + 1) * .5
        for x in range(16):
            if abs(x + .5 - cx - .5) <= ww: a[y, x, :3] = ramp('salt', .82 - .45 * (x > cx) - (y - top) * .02 + (.2 if y == top else 0)); a[y, x, 3] = 255
btex('bogsalt_cluster', a)
a = np.zeros((16, 16, 4))
for cx, top, w in ((8, 4, 4), (3, 9, 2), (13, 8, 2)):
    a[top + 1:16, cx, :3] = ramp('bog', np.linspace(.9, .4, 15 - top)); a[top + 1:16, cx, 3] = 255
    for y in range(3 if w > 2 else 2):
        for x in range(cx - w + (0 if y else 1), cx + w + (1 if y else 0)):
            if 0 <= x < 16: a[top + y, x, :3] = ramp('glow', [.72, .95, .4][y] - .1 * ((x + y) % 3 == 0)); a[top + y, x, 3] = 255
btex('boglight', a)
def liquid(n, p, lo, hi, alpha, speed, frames=24):
    def field(sz, t, flow):
        y, x = np.mgrid[0:sz, 0:sz] / 16 * 2 * math.pi; y = y - (t * (2 if flow else 0)); w = np.sin(x + 1.3 * np.sin(y + t)) + np.sin(y * 1 - x + .8 * np.sin(x * 2 - t)) + .6 * np.sin(2 * x + y * 2 + t)
        return lo + (hi - lo) * (w / 2.6 * .5 + .5) ** 1.6
    for kind, sz in (('still', 16), ('flow', 32)):
        a = np.zeros((sz * frames, sz, 4))
        for f in range(frames): v = field(sz, 2 * math.pi * f / frames, kind == 'flow'); v = np.round(v * 14) / 14; a[f * sz:(f + 1) * sz, :, :3] = ramp(p, v); a[f * sz:(f + 1) * sz, :, 3] = alpha
        btex(f'{n}_{kind}', a, frames=1, time=speed)
liquid('seep', 'seep', .2, .86, 214, 3); liquid('tar', 'tar', .1, .72, 255, 6)

# ---------------------------------------------------------------- machines
def plate(p, v=.5, seed='x'): v = v + grain(seed, .07) + (noise(16, 4, seed) - .5) * .1; return v
v = plate('bog', .3, 'cs'); v[0:2] += .2; v[7:9] = .1; a = solid('bog', v); a[2:4, :, :3] = ramp('copper', plate('', .5, 'cu'))[2:4]; a[2, :, :3] *= 1.2; a[3, 3::5, :3] = 250, 210, 170; btex('crucible_side', a)
btex('crucible_inner', solid('tar', .3 + noise(16, 5, 'ci') * .3)); a = solid('tar', .5 + grain('cr', .1)); a[..., :3] = ramp('copper', .42 + grain('cr', .1) + (noise(16, 4, 'cr') - .5) * .3); btex('crucible_rim', a)
def fire(a, x0, y0, x1, y1, on):
    a[y0:y1, x0:x1, :3] = 14, 11, 10
    if on:
        for x in range(x0, x1):
            h = int((y1 - y0) * (.45 + .5 * rng('f', x, x0).rand()))
            for k in range(h): a[y1 - 1 - k, x, :3] = ramp('amber', .95 - k / max(1, h) * .75)
    a[y0:y1, x0 + 1:x1:3, :3] = ramp('rigsteel', .3)
    return a
for on in (0, 1): a = solid('bog', plate('bog', .3, 'cf')); btex('crucible_fire' + ('_on' if on else ''), fire(a, 4, 11, 12, 15, on))
btex('crucible_base', solid('bog', plate('bog', .26, 'cb')))
kb = solid('bog', bricks('bog') + grain('b', .1)); a = kb.copy()
for y in (0, 1, 14, 15): a[y, :, :3] = ramp('ferrotite', .5 + .16 * (y % 2 == 0) + grain('kb', .06)[y])
btex('kiln_side', a); 
# the kiln's round mouth: a copper ring with bolts, and a grate of rays over the fire. Unlit it glows faintly green
d = np.hypot(X - 7.5, Y - 7.5); ang = np.arctan2(Y - 7.5, X - 7.5)
for on in (0, 1):
    b = a.copy(); q = d < 7.4; b[q, :3] = ramp('copper', plate('', .46, 'kf') + (7.5 - Y) * .035)[q]; b[(d >= 6.6) & q, :3] *= .62; q = d < 5; b[q, :3] = ramp('amber', 1.05 - d * .17)[q] if on else ramp('seep', .42 - d * .07)[q]
    q = (d < 5.2) & (d > 1.6) & (np.abs(np.sin(ang * 3)) < .24); b[q, :3] = ramp('rigsteel', plate('', .34, 'kg'))[q]; b[(d < 1.7), :3] = ramp('rigsteel', plate('', .55, 'kg'))[d < 1.7]
    for k in range(8): x, y = round(7.5 + 6 * math.cos((k + .5) * math.pi / 4)), round(7.5 + 6 * math.sin((k + .5) * math.pi / 4)); b[y, x, :3] = 252, 206, 160
    btex('kiln_front' + ('_on' if on else ''), b)
v = plate('', .4, 'kb'); v[::4] += .16; v[3::4] -= .14
for k in range(1, 16, 4): v[1::4, k] += .34
btex('kiln_band', solid('ferrotite', v)); v = plate('', .5, 'kc'); v[::4] += .14; v[3::4] -= .14; btex('kiln_copper', solid('copper', v)); btex('kiln_plate', solid('rigsteel', plate('', .42, 'kp')))
btex('kiln_tube', solid('seep', .74 + (noise(16, 6, 'kt') - .5) * .5)); v = np.full((16, 16), .3); v[::3] = .7; btex('kiln_vent', solid('rigsteel', v)); btex('kiln_flue', solid('tar', .12 + grain('kl', .1)))
v = bricks('bog') * .85 + .06; a = solid('bog', v + grain('b2', .1)); m = noise(16, 4, 'moss') > .68; a[m, :3] = ramp('rubber', .5 + grain('ms', .2))[m]; btex('kiln_bricks', a)
v = plate('', .46, 'bt'); bevel(v, 0, 0, 16, 16, .2, .24); a = solid('ferrotite', v)
for k in range(2, 14, 2): a[2, k, :3] = PAL['amber'][2]                                     # a rule along the back edge
a[6:12, 3:9, :3] = ramp('wood', plate('', .55, 'bw'))[6:12, 3:9]; a[7, 11:14, :3] = a[9, 11:14, :3] = a[11, 11:14, :3] = PAL['ferrotite'][4]; a[8, 11:14, :3] = PAL['ferrotite'][0]; btex('bench_top', a)
v = plate('', .4, 'be'); v[0] += .25; v[4] -= .3; a = solid('ferrotite', v); btex('bench_edge', a)
w = solid('wood', .42 + (noise(16, 3, 'bs') - .5) * .2 + (X % 5 == 0) * -.16 + grain('bs', .06)); w[:, 0:2, :3] = w[:, 14:, :3] = ramp('ferrotite', .42); btex('bench_side', w); a = w.copy()
for y in (5, 9, 13): a[y - 2:y + 2, 3:13, :3] = ramp('wood', plate('', .52, 'dr' + str(y)))[y - 2:y + 2, 3:13]; a[y + 1, 3:13, :3] *= .55; a[y - 2, 3:13, :3] *= 1.15; a[y, 7:9, :3] = PAL['amber'][3]
btex('bench_front', a)
v = plate('', .4, 'cr1'); bevel(v, 0, 0, 16, 16, .18, .2); 
for x, y in ((3, 7), (12, 7), (3, 12), (12, 12)): rivet(v, x, y)
btex('crusher_body', solid('ferrotite', v)); v = plate('', .5, 'cr2'); v[0:2] += .22; btex('crusher_hopper', solid('ferrotite', v)); v = np.full((16, 16), .1); v[(X + Y) % 4 < 2] = .5; btex('crusher_teeth', solid('rigsteel', v + grain('t', .1)))
btex('crusher_base', solid('wood', .4 + (Y % 4 == 3) * -.2 + (noise(16, 3, 'cw') - .5) * .2)); v = plate('', .55, 'ax'); btex('crusher_crank', solid('rigsteel', v))
a = np.zeros((16, 16, 4))                                                                    # laid out like the vanilla lantern
v = solid('ferrotite', plate('', .42, 'ln')); a[0:9, 0:6] = v[0:9, 0:6]; a[1:8, 1:5, :3] = ramp('glow', .95 - np.hypot(X - 2.5, Y - 4) / 7)[1:8, 1:5]; a[9:15, 0:6] = v[9:15, 0:6]; a[0, 0:6, :3] = PAL['ferrotite'][3]; a[0:12, 11:14] = v[0:12, 11:14]; a[1:4, 12] = 0; a[7:10, 12] = 0; a[10:12, 6:10] = v[10:12, 6:10]; btex('rig_lantern', a)
a = np.zeros((16, 16, 4)); a[0:6, 0:8] = solid('orange', plate('', .55, 'fl'))[0:6, 0:8]; a[2:4, 0:8, :3] = 250, 244, 230; a[:, 14:16] = solid('rigsteel', .5 + grain('po', .1))[:, 14:16]; btex('signal_flag', a)
v = np.where((X + Y) % 4 < 2, .62, .3) + grain('li', .1); btex('climbing_line', solid('leather', v))

# ---------------------------------------------------------------- items: layers of shaded shapes with a dark edge
class Pic:
    def __init__(s): s.a = np.zeros((16, 16, 4))
    def add(s, mask, pal, v, edge=.34, flat=False):
        v = np.broadcast_to(np.asarray(v, float), (16, 16)).copy(); pad = np.pad(mask, 1)
        if not flat:
            v[mask & ~pad[:-2, 1:-1]] += .18; v[mask & ~pad[1:-1, :-2]] += .1; v[mask & ~pad[2:, 1:-1]] -= edge; v[mask & ~pad[1:-1, 2:]] -= edge * .8
        s.a[mask, :3] = ramp(pal, v)[mask]; s.a[mask, 3] = 255; return s
    def px(s, pts, c):
        for x, y in pts: s.a[y, x] = (*c, 255)
        return s
def art(rows): m = np.zeros((16, 16), bool); [m.__setitem__((y, x), True) for y, r in enumerate(rows) for x, ch in enumerate(r) if ch not in ' .']; return m
def poly(*p):
    m = np.zeros((16, 16), bool)
    for y in range(16):
        for x in range(16):
            c = False
            for (x1, y1), (x2, y2) in zip(p, p[1:] + p[:1]):
                if (y1 > y + .5) != (y2 > y + .5) and x + .5 < (x2 - x1) * (y + .5 - y1) / (y2 - y1) + x1: c = not c
            m[y, x] = c
    return m
def disc(cx, cy, r): return np.hypot(X + .5 - cx, Y + .5 - cy) <= r
def bar(x1, y1, x2, y2, w): dx, dy = x2 - x1, y2 - y1; t = np.clip(((X + .5 - x1) * dx + (Y + .5 - y1) * dy) / (dx * dx + dy * dy), 0, 1); return np.hypot(X + .5 - x1 - t * dx, Y + .5 - y1 - t * dy) <= w
def heap(n, p, seed): m = poly((1, 14), (3, 10), (6, 7), (9, 6), (12, 9), (15, 14)); r = rng(seed); return Pic().add(m, p, .45 + (r.rand(16, 16) - .5) * .5).a
for m in METALS:
    s = grain(m + 'i', .06)
    itex(m + '_ingot', Pic().add(poly((2, 12), (5, 8), (15, 8), (13, 13), (2, 13)), m, .46 + s).add(poly((4, 8), (7, 4), (14, 4), (15, 8)), m, .72 + s, .1).add(poly((1, 12), (4, 7), (5, 8), (3, 13)), m, .58 + s, .1).a)
    itex(m + '_nugget', Pic().add(disc(8, 9, 3.4), m, .62 - (X + Y - 17) * .05 + s).a); itex(m + '_dust', heap(m, m, m + 'd'))
    itex(m + '_plate', Pic().add(poly((2, 6), (10, 2), (15, 8), (7, 14)), m, .62 - (Y - 8) * .02 + s + ((X + Y) % 5 == 0) * .06).a)
    itex(m + '_rod', Pic().add(bar(3, 13, 13, 3, 1.5), m, .56 + (X - Y < -1) * -.1 + s).a)
    g = disc(8, 8, 5)
    for k in range(8): t = k * math.pi / 4; g |= bar(8, 8, 8 + 6.2 * math.cos(t), 8 + 6.2 * math.sin(t), 1.1)
    g &= ~disc(8, 8, 1.9); itex(m + '_gear', Pic().add(g, m, .56 - (X + Y - 16) * .02 + s).a)
    w = np.zeros((16, 16), bool)
    for k in range(3): w |= np.abs(np.hypot((X - 7.5) / 1.25, (Y - 4 - k * 3.2)) - 4.2) < .62
    itex(m + '_wire', Pic().add(w, m, .6 + ((X + Y) % 3 == 0) * .12, .25).a)
itex('iron_dust', heap(0, 'iron', 'id')); itex('copper_dust', heap(0, 'copper', 'cd')); itex('gold_dust', heap(0, 'gold', 'gd')); itex('bogsalt_dust', heap(0, 'salt', 'sd'))
itex('bogsalt', Pic().add(poly((3, 13), (5, 5), (8, 3), (9, 13)), 'salt', .7).add(poly((8, 14), (9, 8), (12, 6), (13, 13)), 'salt', .5).add(poly((1, 14), (2, 10), (5, 9), (6, 14)), 'salt', .6).a)
itex('coke', Pic().add(poly((2, 9), (5, 3), (11, 2), (14, 7), (13, 13), (6, 14)), 'coke', .42 + (rng('ck').rand(16, 16) - .5) * .5).a)
itex('tar_resin', Pic().add(disc(8, 8.5, 5.6), 'resin', .55 - np.hypot(X - 6, Y - 6) * .04 + grain('re', .08)).px([(5, 5), (6, 5), (5, 6)], (255, 232, 190)).a)
itex('seal', Pic().add(disc(8, 8, 6.2) & ~disc(8, 8, 3), 'tar', .62 - (X + Y - 16) * .02).px([(8, 1), (3, 12), (13, 12)], PAL['amber'][2]).a)
itex('tar_paper', Pic().add(poly((3, 3), (12, 1), (14, 12), (5, 15)), 'paper', .46 + ((X * 3 + Y) % 5 == 0) * -.1 + grain('tp', .1)).add(disc(4, 9, 0), 'paper', .5).a)
itex('seep_rubber', Pic().add(poly((2, 7), (9, 3), (14, 7), (14, 10), (7, 14), (2, 10)), 'rubber', .5).add(poly((2, 7), (9, 3), (14, 7), (7, 11)), 'rubber', .68, .12).a)
p = Pic().add(bar(4, 14, 5, 9, 1.6), 'leather', .5).add(poly((2, 1), (13, 1), (14, 3), (14, 9), (12, 11), (3, 11), (2, 9)), 'ferrotite', .5 + grain('sc', .05)); p.add(poly((4, 3), (12, 3), (12, 9), (4, 9)), 'screen', .3, flat=True)
d = np.hypot(X - 8, Y - 6); q = (X >= 4) & (X < 12) & (Y >= 3) & (Y < 9); p.a[q & (np.abs(d - 2.6) < .5), :3] = PAL['screen'][3]; p.px([(8, 6), (10, 4)], PAL['screen'][4]).px([(13, 5), (13, 7)], PAL['amber'][3]).px([(12, 0)], PAL['rigsteel'][3]); itex('hand_scanner', p.a)
itex('rig_hammer', Pic().add(bar(3, 14, 10, 6, 1.05), 'wood', .5).add(poly((6, 3), (9, 0), (16, 7), (13, 10)), 'ferrotite', .54 + grain('h', .06)).add(bar(8.4, 8.4, 9.6, 7.2, 1), 'leather', .5).px([(8, 2), (13, 8)], PAL['amber'][2]).a)
itex('core_sampler', Pic().add(bar(3, 13.5, 11, 5, 1.7), 'ferrotite', .5).add(bar(5.5, 11, 8.5, 7.8, .9), 'glass', .8, .1).add(bar(9.2, 1.8, 14.2, 6.8, 1.1), 'leather', .5).px([(1, 15), (2, 14), (1, 14)], PAL['ferrotite'][4]).a)
itex('seep_flask', Pic().add(poly((4, 5), (12, 5), (14, 9), (14, 13), (12, 15), (4, 15), (2, 13), (2, 9)), 'glass', .42).add(poly((4, 9), (12, 9), (12, 13), (11, 14), (5, 14), (4, 13)), 'seep', .62, .1).add(poly((5, 2), (11, 2), (11, 5), (5, 5)), 'ferrotite', .55).add(poly((6, 0), (10, 0), (10, 2), (6, 2)), 'tar', .6).px([(3, 9), (3, 10), (4, 7)], (240, 255, 255)).a)
itex('hard_hat', Pic().add(poly((2, 12), (3, 6), (6, 3), (10, 3), (13, 6), (14, 12)), 'orange', .56 - (X - 6) * .02).add(poly((0, 11), (16, 11), (16, 13), (0, 13)), 'orange', .44).add(disc(8, 8, 2.3), 'rigsteel', .5).add(disc(8, 8, 1.4), 'glow', .95, flat=True).a)
b1 = art(['', '', '  XXXX    XXXX', '  XXXX    XXXX', '  XXXX    XXXX', '  XXXX    XXXX', '  XXXX    XXXX', '  XXXX    XXXX', '  XXXXX   XXXXX', ' XXXXXX  XXXXXX', ' XXXXXX  XXXXXX', ' XXXXXX  XXXXXX']); p = Pic().add(b1, 'rubber', .5); p.a[(Y == 2) & b1, :3] = PAL['leather'][2]; p.a[(Y == 3) & b1, :3] = PAL['leather'][1]; p.a[(Y >= 9) & (X % 8 < 3) & b1, :3] = ramp('ferrotite', .6); itex('rig_boots', p.a)
w = np.zeros((16, 16), bool)
for k in range(3): w |= np.abs(np.hypot(X - 6.5 - k * .6, Y - 7.5 - k * .3) - 3 - k) < .8
itex('climbing_line', Pic().add(w, 'leather', .5 + ((X + Y) % 3 == 0) * .22).add(bar(11, 11, 14.5, 14.5, .8), 'ferrotite', .6).add(bar(14.6, 11.5, 14.6, 14.6, .5), 'ferrotite', .7).a)
itex('rig_lantern', Pic().add(poly((5, 3), (11, 3), (12, 5), (12, 14), (4, 14), (4, 5)), 'ferrotite', .5).add(poly((6, 6), (10, 6), (10, 12), (6, 12)), 'glow', .95 - np.hypot(X - 7.5, Y - 8.5) * .1, flat=True).add(np.abs(np.hypot(X - 7.5, Y - 1.8) - 1.6) < .6, 'rigsteel', .5).a)
itex('signal_flag', Pic().add(bar(4, 1, 4, 15, .6), 'rigsteel', .6).add(poly((5, 1), (14, 2), (12, 5), (14, 8), (5, 8)), 'orange', .56).add(poly((5, 4), (12, 4), (12, 5), (5, 5)), 'salt', .8, flat=True).a)
for n, pl in (('seep', 'seep'), ('tar', 'tar')): itex(n + '_bucket', Pic().add(poly((2, 5), (14, 5), (12, 15), (4, 15)), 'iron', .62 - (X - 7) * .045).add((((X - 7.5) / 5.6) ** 2 + ((Y - 4.5) / 2.2) ** 2) <= 1.15, 'iron', .8, .3).add((((X - 7.5) / 4.6) ** 2 + ((Y - 4.6) / 1.5) ** 2) <= 1, pl, .62 + ((X + Y) % 4 == 0) * .16, flat=True).a)
textures()
# the worn hat and boots, on the vanilla armour layout
a = np.zeros((32, 64, 4)); r = rng('arm')
def patch(x0, y0, x1, y1, p, v): h, w = y1 - y0, x1 - x0; a[y0:y1, x0:x1, :3] = ramp(p, v + (r.rand(h, w) - .5) * .08); a[y0:y1, x0:x1, 3] = 255
patch(8, 0, 16, 8, 'orange', .6); patch(0, 8, 32, 12, 'orange', .54); patch(0, 12, 32, 13, 'orange', .3); patch(11, 0, 13, 8, 'orange', .78); patch(10, 8, 14, 12, 'rigsteel', .5); patch(11, 9, 13, 11, 'glow', 1)
patch(0, 25, 16, 32, 'rubber', .5); patch(0, 25, 16, 26, 'leather', .5); patch(4, 29, 8, 32, 'ferrotite', .6); patch(8, 16, 12, 20, 'tar', .5); save(A + 'textures/models/armor/rig_layer_1.png', a); save(A + 'textures/models/armor/rig_layer_2.png', np.zeros((32, 64, 4)))

# ================================================================ models
def rl(n, k='block'): return f'{ID}:{k}/{n}'
NAME, DROP, TOOL = {}, {}, {}      # block or item id -> name; block -> loot; block -> tool
def model(n, o): js(A + f'models/block/{n}.json', o)
def imodel(n, o): js(A + f'models/item/{n}.json', o)
def state(n, o): js(A + f'blockstates/{n}.json', o)
def cube(n, tex=None): model(n, {'parent': 'minecraft:block/cube_all', 'textures': {'all': rl(tex or n)}}); state(n, {'variants': {'': {'model': rl(n)}}}); imodel(n, {'parent': rl(n)})
def like(n, vanilla, models, tex, extra={}, item=None):
    """same shapes and states as a vanilla block, with our textures"""
    s = json.dumps(van(f'blockstates/{vanilla}')); s = re.sub(rf'minecraft:block/{vanilla}(?=[_"])', rl(n), s); state(n, json.loads(s))
    for m in models:
        o = van(f'models/block/{vanilla}{m}'); o['textures'] = {k: rl(tex) for k in o['textures']}; o.update(extra); model(n + m, o)
    imodel(n, item or {'parent': rl(n)})
def stairs(n, t): like(n, 'cobblestone_stairs', ['', '_inner', '_outer'], t)
def slab(n, t, full):
    for m in ('', '_top'): model(n + m, {'parent': 'minecraft:block/slab' + m, 'textures': {k: rl(t) for k in ('bottom', 'top', 'side')}})
    state(n, {'variants': {'type=bottom': {'model': rl(n)}, 'type=top': {'model': rl(n + '_top')}, 'type=double': {'model': rl(full)}}}); imodel(n, {'parent': rl(n)}); DROP[n] = 'slab'
def wall(n, t): like(n, 'cobblestone_wall', ['_post', '_side', '_side_tall'], t, item={'parent': 'minecraft:block/wall_inventory', 'textures': {'wall': rl(t)}})
def trapdoor(n, t): like(n, 'oak_trapdoor', ['_top', '_bottom', '_open'], t, {'render_type': 'minecraft:cutout'}, {'parent': rl(n + '_bottom')})
CUT = {'render_type': 'minecraft:cutout'}
FACE = [('north', 0), ('east', 90), ('south', 180), ('west', 270)]
def turned(n, lit=False):
    v = {}
    for f, y in FACE:
        for on in ((False, True) if lit else (None,)): k = f'facing={f}' + ('' if on is None else f',lit={str(on).lower()}'); v[k] = {'model': rl(n + ('_on' if on else '')), **({'y': y} if y else {})}
    state(n, {'variants': v}); imodel(n, {'parent': rl(n)})
def el(a, b, tex, faces='north south east west up down', **own):
    f = {}
    for d in faces.split(): t = own.get(d, tex); f[d] = {'texture': '#' + t} if isinstance(t, str) else t
    return {'from': a, 'to': b, 'faces': f}
SHOW = van('models/block/block')['display']

for m in METALS:
    M = m.capitalize(); 
    for s, t in (('block', f'Block of {M}'), ('panel', f'{M} Panel'), ('tile', f'{M} Tile'), ('lamp', f'{M} Lamp'), ('grate', f'{M} Grate')): cube(f'{m}_{s}'); NAME[f'{m}_{s}'] = t
    o = json.load(open(A + f'models/block/{m}_grate.json')); o.update(CUT); model(m + '_grate', o)
    model(m + '_beam', {'parent': 'minecraft:block/cube_column', 'textures': {'side': rl(m + '_beam_side'), 'end': rl(m + '_beam_end')}}); state(m + '_beam', {'variants': {'axis=y': {'model': rl(m + '_beam')}, 'axis=x': {'model': rl(m + '_beam'), 'x': 90, 'y': 90}, 'axis=z': {'model': rl(m + '_beam'), 'x': 90}}}); imodel(m + '_beam', {'parent': rl(m + '_beam')})
    stairs(m + '_stairs', m + '_panel'); slab(m + '_slab', m + '_panel', m + '_panel'); trapdoor(m + '_hatch', m + '_hatch')
    model(m + '_catwalk', {'parent': 'minecraft:block/block', **CUT, 'textures': {'particle': rl(m + '_panel'), 'g': rl(m + '_catwalk'), 'e': rl(m + '_panel')}, 'elements': [el([0, 14, 0], [16, 16, 16], 'e', up='g', down='g')]}); state(m + '_catwalk', {'variants': {'': {'model': rl(m + '_catwalk')}}}); imodel(m + '_catwalk', {'parent': rl(m + '_catwalk')})
    like(m + '_railing', 'iron_bars', ['_post_ends', '_post', '_cap', '_cap_alt', '_side', '_side_alt'], m + '_railing', CUT, {'parent': 'minecraft:item/generated', 'textures': {'layer0': rl(m + '_railing')}})
    for s in ('beam', 'stairs', 'slab', 'catwalk', 'railing', 'hatch'): NAME[f'{m}_{s}'] = f'{M} {s.capitalize()}'
    for s in 'block panel tile lamp grate beam stairs slab catwalk railing hatch'.split(): TOOL[f'{m}_{s}'] = 'pickaxe'
    for f in FORMS: NAME[f'{m}_{f}'] = f'{M} {f.capitalize()}'
for b, r, t in (('tarstone', 'tarstone', 'Tarstone'), ('bog_bricks', 'bog_brick', 'Bog Brick'), ('tarcrete', 'tarcrete', 'Tarcrete'), ('hushstone', 'hushstone', 'Hushstone'), ('cinder_bricks', 'cinder_brick', 'Cinder Brick'), *STONES3):
    s = 's' if b.endswith('s') else ''
    for n, k in ((b, t + s), ('polished_' + r, f'Polished {t}' + s), ('cracked_' + r, f'Cracked {t}' + s)): cube(n); NAME[n] = k; n in SHINE and model(n, SHINE[n])
    stairs(r + '_stairs', b); slab(r + '_slab', b, b); wall(r + '_wall', b); NAME.update({r + '_stairs': t + ' Stairs', r + '_slab': t + ' Slab', r + '_wall': t + ' Wall'})
    for n in (b, 'polished_' + r, 'cracked_' + r, r + '_stairs', r + '_slab', r + '_wall'): TOOL[n] = 'pickaxe'
w = 'seepwood'; cube(w + '_planks'); cube(w + '_tiles'); stairs(w + '_stairs', w + '_planks'); slab(w + '_slab', w + '_planks', w + '_planks'); trapdoor(w + '_trapdoor', w + '_trapdoor')
like(w + '_fence', 'oak_fence', ['_post', '_side'], w + '_planks', item={'parent': 'minecraft:block/fence_inventory', 'textures': {'texture': rl(w + '_planks')}}); like(w + '_fence_gate', 'oak_fence_gate', ['', '_open', '_wall', '_wall_open'], w + '_planks')
for s in 'planks tiles stairs slab trapdoor fence fence_gate'.split(): NAME[f'{w}_{s}'] = 'Seepwood ' + s.replace('_', ' ').title(); TOOL[f'{w}_{s}'] = 'axe'
cube('coke_block'); NAME['coke_block'] = 'Block of Coke'; TOOL['coke_block'] = 'pickaxe'
model('seep_spring', {'parent': 'minecraft:block/cube_bottom_top', 'textures': {'side': rl('seep_spring'), 'bottom': rl('seep_spring'), 'top': rl('seep_spring_top')}}); state('seep_spring', {'variants': {'': {'model': rl('seep_spring')}}}); imodel('seep_spring', {'parent': rl('seep_spring')}); NAME['seep_spring'] = 'Seep Spring'; TOOL['seep_spring'] = 'shovel'; DROP['seep_spring'] = 'mud'
for n, t in (('bogsalt_cluster', 'Bogsalt Cluster'), ('boglight', 'Boglight')):
    model(n, {'parent': 'minecraft:block/cross', **CUT, 'textures': {'cross': rl(n)}}); state(n, {'variants': {'': {'model': rl(n)}}}); imodel(n, {'parent': 'minecraft:item/generated', 'textures': {'layer0': rl(n)}}); NAME[n] = t
DROP['bogsalt_cluster'] = 'salt'
for n in ('seep', 'tar'): model(n, {'textures': {'particle': rl(n + '_still')}}); state(n, {'variants': {'': {'model': rl(n)}}}); NAME[n] = n.capitalize(); DROP[n] = None
# machines
for on in ('', '_on'):
    model('seep_crucible' + on, {'parent': 'minecraft:block/block', **CUT, 'textures': {'particle': rl('crucible_side'), 's': rl('crucible_side'), 'i': rl('crucible_inner'), 'r': rl('crucible_rim'), 'b': rl('crucible_base'), 'f': rl('crucible_fire' + on)}, 'elements': [
        el([2, 0, 2], [14, 5, 14], 'b', north='f'), el([1, 5, 1], [15, 13, 3], 's', south='i', down='b'), el([1, 5, 13], [15, 13, 15], 's', north='i', down='b'), el([1, 5, 3], [3, 13, 13], 's', 'east west down', east='i', down='b'), el([13, 5, 3], [15, 13, 13], 's', 'east west down', west='i', down='b'),
        el([3, 4.9, 3], [13, 5.1, 13], 'i', 'up'), el([.5, 13, .5], [15.5, 14, 3], 'r'), el([.5, 13, 13], [15.5, 14, 15.5], 'r'), el([.5, 13, 3], [3, 14, 13], 'r', 'east west up down'), el([13, 13, 3], [15.5, 14, 13], 'r', 'east west up down')]})
    model('field_kiln' + on, {'parent': 'minecraft:block/orientable', 'textures': {'front': rl('kiln_front' + on), 'side': rl('kiln_side'), 'top': rl('kiln_side')}})
turned('seep_crucible', True)
# the finished kiln: one shape three blocks wide, cut into its 27 cells. It faces north; the cell with the mouth is the machine itself. The rings are also in KilnShell.RINGS, for walking into
RINGS = [(0, 3, 24, 4, 'p'), (3, 14, 22, 8, 'k'), (14, 17, 23, 8, 'b'), (17, 27, 20, 8, 'k'), (27, 29, 21, 8, 'c'), (29, 35, 16, 7, 'k'), (35, 38, 12, 5, 'k'), (38, 40, 9, 3, 'b'), (40, 46, 6, 2, 'p')]
big = []                                                                                    # (from, to, texture, own faces, bright)
def add(a, b, t, bright=False, **own): big.append((a, b, t, own, bright))
for y0, y1, w, c, t in RINGS:                                                               # an eight-sided ring, in strips that don't overlap
    h = c / 2; add([24 - w, y0, 24 - w + c], [24 + w, y1, 24 + w - c], t)
    for s0, s1, x in ((w - c, w - h, w - h), (w - h, w, w - c)):
        for z0, z1 in ((24 - s1, 24 - s0), (24 + s0, 24 + s1)): add([24 - x, y0, z0], [24 + x, y1, z1], t)
for a, b in (([16, 46, 16], [32, 48, 19]), ([16, 46, 29], [32, 48, 32]), ([16, 46, 19], [19, 48, 29]), ([29, 46, 19], [32, 48, 29])): add(a, b, 'c')
add([19, 46, 19], [29, 46.5, 29], 'f')
for sx in (-1, 1):
    for sz in (-1, 1):
        def tube(lo, hi, y0, y1, t, g=False): x, z = sorted((24 + sx * lo, 24 + sx * hi)), sorted((24 + sz * lo, 24 + sz * hi)); add([x[0], y0, z[0]], [x[1], y1, z[1]], t, g)
        tube(17.5, 21.5, 3, 5, 'c'); tube(18, 21, 5, 14, 't', True); tube(18, 21, 17, 27, 't', True); tube(17.5, 21.5, 14, 17, 'c'); tube(17.5, 21.5, 27, 29, 'c')
        for k in range(9): tube(17.6 - k * .9, 20.6 - k * .9, 28.6 + k * .75, 31.6 + k * .75, 't', True)            # leaning in over the shoulder
        tube(8.5, 12.5, 34.2, 38.4, 'c')
for x0, x1, d in ((1, 2, 'west'), (46, 47, 'east')): add([x0, 6, 18], [x1, 12, 30], 'v')
add([18, 6, 46], [30, 12, 47], 'v')
add([17, 3, .2], [31, 16, 5], 'c', north={'uv': [0, 0, 16, 16], 'texture': '#F'})                                                  # the snout with the mouth
KT = {'particle': rl('bog_bricks'), **{k: rl('kiln_' + n) for k, n in dict(p='plate', k='bricks', b='band', c='copper', f='flue', t='tube', v='vent').items()}}
AX = {'west': (0, 0), 'east': (0, 1), 'down': (1, 0), 'up': (1, 1), 'north': (2, 0), 'south': (2, 1)}
def cell(cx, cy, cz):
    o = []
    for a, b, t, own, bright in big:
        lo = [max(a[k], c * 16) for k, c in enumerate((cx, cy, cz))]; hi = [min(b[k], c * 16 + 16) for k, c in enumerate((cx, cy, cz))]
        if any(hi[k] <= lo[k] for k in range(3)): continue
        faces = [d for d, (k, e) in AX.items() if (hi if e else lo)[k] == (b if e else a)[k]]                                   # no faces where the shape was cut
        if faces: q = el([lo[k] - c * 16 for k, c in enumerate((cx, cy, cz))], [hi[k] - c * 16 for k, c in enumerate((cx, cy, cz))], t, ' '.join(faces), **own); o.append({**q, **({'neoforge_data': {'block_light': 13, 'sky_light': 13}} if bright else {})})
    return o
KV, TURN = {}, dict(FACE)
for n in range(27):
    x, y, z = n % 3, n // 9, n // 3 % 3; e = cell(x, y, z)
    if n == 1:
        for on in ('', '_on'): model('field_kiln_built' + on, {'parent': 'minecraft:block/block', 'textures': {**KT, 'F': rl('kiln_front' + on)}, 'elements': e})
        continue
    model(f'kiln_shell_{n}', {'parent': 'minecraft:block/block', 'textures': KT, **({'elements': e} if e else {'elements': []})})
    for f, t in FACE: KV[f'facing={f},part={n}'] = {'model': rl(f'kiln_shell_{n}'), **({'y': t} if t else {})}
for f, t in FACE: KV[f'facing={f},part=1'] = {'model': rl('kiln_shell_0'), **({'y': t} if t else {})}      # never placed: that cell is the machine
state('kiln_shell', {'variants': KV}); NAME['kiln_shell'] = 'Field Kiln'; TOOL['kiln_shell'] = 'pickaxe'; DROP['kiln_shell'] = 'bog_bricks'
state('field_kiln', {'variants': {f'built={str(u).lower()},facing={f},lit={str(on).lower()}': {'model': rl('field_kiln' + ('_built' if u else '') + ('_on' if on else '')), **({'y': t} if t else {})} for u in (False, True) for f, t in FACE for on in (False, True)}}); imodel('field_kiln', {'parent': rl('field_kiln')})
model('parts_bench', {'parent': 'minecraft:block/block', 'textures': {'particle': rl('bench_side'), 't': rl('bench_top'), 'e': rl('bench_edge'), 's': rl('bench_side'), 'f': rl('bench_front'), 'v': rl('crusher_crank')}, 'elements': [
    el([0, 11, 0], [16, 16, 16], 'e', up='t', down='s'), el([1, 0, 1], [15, 11, 15], 's', north='f'), el([10, 16, 1], [14, 18, 3], 'v'), el([10, 16, 4], [14, 18, 6], 'v'), el([11.5, 16.5, 0], [12.5, 17.5, 7], 'v')]}); turned('parts_bench')
body = [el([2, 0, 2], [14, 3, 14], 'w'), el([3, 3, 3], [13, 10, 13], 'b'), el([3, 9.9, 3], [13, 10.1, 13], 't', 'up'), el([2, 10, 2], [14, 14, 4], 'h', south='t'), el([2, 10, 12], [14, 14, 14], 'h', north='t'), el([2, 10, 4], [4, 14, 12], 'h', 'east west up down', east='t'), el([12, 10, 4], [14, 14, 12], 'h', 'east west up down', west='t')]
crank = [el([12.5, 8.25, 7.25], [15, 9.75, 8.75], 'c'), el([14.5, 8, 7.25], [15.5, 14, 8.75], 'c'), el([15.5, 12.5, 7.25], [18, 14, 8.75], 'w')]; T = {'particle': rl('crusher_body'), 'w': rl('crusher_base'), 'b': rl('crusher_body'), 'h': rl('crusher_hopper'), 't': rl('crusher_teeth'), 'c': rl('crusher_crank')}
model('hand_crusher', {'parent': 'minecraft:block/block', 'textures': T, 'elements': body}); model('hand_crusher_crank', {'parent': 'minecraft:block/block', 'textures': T, 'elements': crank}); turned('hand_crusher'); imodel('hand_crusher', {'parent': 'minecraft:block/block', 'textures': T, 'elements': body + crank})
for n, p in (('rig_lantern', 'template_lantern'), ('rig_lantern_hanging', 'template_hanging_lantern')): model(n, {'parent': 'minecraft:block/' + p, **CUT, 'textures': {'lantern': rl('rig_lantern')}})
state('rig_lantern', {'variants': {'hanging=false': {'model': rl('rig_lantern')}, 'hanging=true': {'model': rl('rig_lantern_hanging')}}})
c = {'uv': [0, 0, 8, 6], 'texture': '#f'}; model('signal_flag', {'ambientocclusion': False, 'textures': {'particle': rl('signal_flag'), 'f': rl('signal_flag')}, 'elements': [{'from': [7.5, 0, 7.5], 'to': [8.5, 16, 8.5], 'faces': {d: {'uv': [14, 0, 15, 16] if d not in ('up', 'down') else [14, 0, 15, 1], 'texture': '#f'} for d in 'north south east west up down'.split()}}, {'from': [8.5, 9.5, 7.75], 'to': [15.5, 15.5, 8.25], 'faces': {'north': c, 'south': c, 'east': {'uv': [7, 0, 8, 6], 'texture': '#f'}, 'up': {'uv': [0, 0, 8, 1], 'texture': '#f'}, 'down': {'uv': [0, 5, 8, 6], 'texture': '#f'}}}]}); turned('signal_flag')
model('climbing_line', {'textures': {'particle': rl('climbing_line'), 'r': rl('climbing_line')}, 'elements': [{'from': [7.25, 0, 7.25], 'to': [8.75, 16, 8.75], 'faces': {d: {'uv': [0, 0, 2, 16] if d not in ('up', 'down') else [0, 0, 2, 2], 'texture': '#r'} for d in 'north south east west up down'.split()}}]}); state('climbing_line', {'variants': {'': {'model': rl('climbing_line')}}}); DROP['climbing_line'] = 'line'
model('hat_glow', {'textures': {'particle': 'minecraft:block/glass'}}); state('hat_glow', {'variants': {'': {'model': rl('hat_glow')}}}); DROP['hat_glow'] = None; NAME['hat_glow'] = 'Hard Hat Light'
NAME.update(seep_crucible='Seep Crucible', field_kiln='Field Kiln', parts_bench='Parts Bench', hand_crusher='Hand Crusher', rig_lantern='Rig Lantern', signal_flag='Signal Flag', climbing_line='Climbing Line')
for n in ('seep_crucible', 'field_kiln', 'parts_bench', 'hand_crusher', 'rig_lantern'): TOOL[n] = 'pickaxe'
models()
BLOCKS = [f[:-5] for f in sorted(os.listdir(A + 'blockstates'))]
FLAT = [f'{m}_{f}' for m in METALS for f in FORMS] + 'bogsalt bogsalt_dust coke tar_resin seal tar_paper seep_rubber iron_dust copper_dust gold_dust hand_scanner core_sampler seep_flask hard_hat rig_boots climbing_line rig_lantern signal_flag seep_bucket tar_bucket'.split()
for n in FLAT: imodel(n, {'parent': 'minecraft:item/generated', 'textures': {'layer0': rl(n, 'item')}})
for n in ['rig_hammer'] + [m + '_rod' for m in METALS]: imodel(n, {'parent': 'minecraft:item/handheld', 'textures': {'layer0': rl(n, 'item')}})
NAME.update(bogsalt='Bogsalt', bogsalt_dust='Bogsalt Dust', coke='Coke', tar_resin='Tar Resin', seal='Seal', tar_paper='Tar Paper', seep_rubber='Seep Rubber', iron_dust='Iron Dust', copper_dust='Copper Dust', gold_dust='Gold Dust', hand_scanner='Hand Scanner', core_sampler='Core Sampler', seep_flask='Seep Flask', hard_hat='Hard Hat', rig_boots='Rig Boots', rig_hammer='Rig Hammer', seep_bucket='Seep Bucket', tar_bucket='Tar Bucket')

# ================================================================ loot
SILK = {'condition': 'minecraft:match_tool', 'predicate': {'predicates': {'minecraft:enchantments': [{'enchantments': 'minecraft:silk_touch', 'levels': {'min': 1}}]}}}
for b in BLOCKS:
    k = DROP.get(b, 'self'); 
    if k is None: continue
    e = {'type': 'minecraft:item', 'name': f'{ID}:{b}'}; boom = [{'condition': 'minecraft:survives_explosion'}]
    if k == 'slab': e['functions'] = [{'function': 'minecraft:set_count', 'conditions': [{'condition': 'minecraft:block_state_property', 'block': f'{ID}:{b}', 'properties': {'type': 'double'}}], 'count': 2}, {'function': 'minecraft:explosion_decay'}]; boom = []
    if k == 'bog_bricks': e = {'type': 'minecraft:item', 'name': f'{ID}:bog_bricks'}; boom = boom + [{'condition': 'minecraft:inverted', 'term': {'condition': 'minecraft:block_state_property', 'block': f'{ID}:{b}', 'properties': {'part': n}}} for n in ('13', '22')]      # the middle and the chimney were air
    if k in ('quartz', 'cinder'): e, boom = drops(b, k, e), []
    if k in ('works_controller', 'reactor_controller'): e = drops(b, k, e)
    if k == 'line': boom = boom + [{'condition': 'minecraft:inverted', 'term': {'condition': 'minecraft:block_state_property', 'block': f'{ID}:{b}', 'properties': {'winch': 'true'}}}]
    if k == 'mud': e = {'type': 'minecraft:item', 'name': 'minecraft:mud'}
    if k == 'salt': e = {'type': 'minecraft:alternatives', 'children': [{**e, 'conditions': [SILK]}, {'type': 'minecraft:item', 'name': f'{ID}:bogsalt', 'functions': [{'function': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': 2, 'max': 4}}, {'function': 'minecraft:apply_bonus', 'enchantment': 'minecraft:fortune', 'formula': 'minecraft:uniform_bonus_count', 'parameters': {'bonusMultiplier': 1}}, {'function': 'minecraft:explosion_decay'}]}]}; boom = []
    if b in FIXED5: boom = boom + [{'condition': 'minecraft:block_state_property', 'block': f'{ID}:{b}', 'properties': {'fixed': 'false'}}]
    js(D + f'{ID}/loot_table/blocks/{b}.json', {'type': 'minecraft:block', 'pools': [{'rolls': 1, 'entries': [e], **({'conditions': boom} if boom else {})}], 'random_sequence': f'{ID}:blocks/{b}'})

# ================================================================ recipes
def I(n): return {'item': n if ':' in n else f'{ID}:{n}'}
def Tg(n): return {'tag': n}
def out(n, c=1): return {'id': n if ':' in n else f'{ID}:{n}', 'count': c}
def rec(n, o): p = D + f'{ID}/recipe/{n}.json'; assert not os.path.exists(p), n; js(p, o)
WHAT = {'Iron': Tg('c:ingots/iron'), 'Copper': Tg('c:ingots/copper'), 'Redstone': Tg('c:dusts/redstone'), 'Amethyst': Tg('c:gems/amethyst'), 'Glass': Tg('c:glass_blocks/colorless'), 'Brick': Tg('c:bricks/normal'), 'Clay': I('minecraft:clay_ball'), 'Coal': Tg('minecraft:coals'), 'Stick': Tg('c:rods/wooden'), 'Leather': Tg('c:leathers'),
 'Planks': Tg('minecraft:planks'), 'Stone': Tg('c:stones'), 'Gravel': Tg('c:gravels'), 'Sand': Tg('c:sands'), 'Slimeball': Tg('c:slimeballs'), 'String': Tg('c:strings'), 'Wool': Tg('minecraft:wool'), 'Paper': I('minecraft:paper'), 'Coke': Tg('c:coal_coke'),
 'Bogsalt': I('bogsalt'), 'Bogsalt Dust': Tg('c:dusts/bogsalt'), 'Tarstone': I('tarstone'), 'Tar Resin': I('tar_resin'), 'Seal': I('seal'), 'Boglight': I('boglight'), 'Seep Rubber': I('seep_rubber'), 'Seep Crucible': I('seep_crucible')}
FORM = {'ingot': 'ingots', 'nugget': 'nuggets', 'dust': 'dusts', 'plate': 'plates', 'rod': 'rods', 'gear': 'gears', 'wire': 'wires'}
for m in METALS:
    M = m.capitalize(); WHAT[M] = Tg(f'c:ingots/{m}')
    for f in FORMS[2:]: WHAT[f'{M} {f.capitalize()}'] = Tg(f'c:{FORM[f]}/{m}')
WHAT.update(WHAT2); OUT = {'Chimegold': 'chimegold_ingot', 'Blackbrass': 'blackbrass_ingot', 'Pressium': 'pressium_ingot', 'Cinder Brick': 'cinder_bricks', 'Mud': 'drilling_mud', 'Ferrotite': 'ferrotite_ingot', 'Seepcopper': 'seepcopper_ingot', 'Rigsteel': 'rigsteel_ingot', 'Seepwood': 'seepwood_planks', 'Bog Brick': 'bog_bricks', **OUT3}
KIND = {'Seep Crucible': 'crucible', 'Parts Bench': 'bench', 'Hand Crusher': 'crusher', 'Field Kiln': 'kiln', 'Powered Crusher': 'powered_crusher', 'Wire Mill': 'wire_mill', 'Circuit Press': 'circuit_press', **KIND3}
AMOUNT = {'Ferrotite': {'Iron': 2}, 'Seepcopper': {'Copper': 2}, 'Tar': {'Tarstone': 2, '': 500}, 'Coke': {'Coal': 2, 'Tar': 125}, 'Tar Resin': {'Tar': 250}, 'Seepwood': {'Planks': 4, 'Seep': 125}, 'Bog Brick': {'Clay': 4}, 'Tarcrete': {'Gravel': 4, 'Sand': 4, 'Tar': 250}, 'Seep Rubber': {'Slimeball': 2},
 'Hand Crusher': {'Stone': 4, 'Stick': 2}, 'Field Kiln': {'Ferrotite Plate': 4, 'Brick': 4, 'Seal': 2}, 'Rigsteel': {'Ferrotite': 2}, 'Core Sampler': {'Ferrotite Rod': 3, 'Ferrotite Plate': 2}, 'Tar Paper': {'Paper': 4}, 'Rig Lantern': {'Ferrotite Rod': 2}, 'Seep Flask': {'Glass': 3, 'Ferrotite Plate': 2},
 'Climbing Line': {'String': 4}, 'Hard Hat': {'Ferrotite Plate': 3}, 'Rig Boots': {'Seep Rubber': 3, 'Leather': 2, 'Ferrotite Plate': 2}, 'Signal Flag': {'Wool': 2}}
AMOUNT.update(AMOUNT2); TIME = {'crucible': 200, 'kiln': 240, 'crusher': 8, 'bench': 1, 'powered_crusher': 100, 'wire_mill': 100, 'circuit_press': 160, **TIME3}; STAGE1 = []
stage = 0
for line in open('recipes.txt', encoding='utf-8'):
    line = line.strip()
    if line.startswith('=='): stage = int(line.split()[1]); continue
    if stage not in (1, 2, 3, 4, 5, 6, 7) or '|' not in line or line[0] in '#@': continue
    o, where, need, *_ = [x.strip() for x in line.split('|')]; mm = re.match(r'(.*?)(?: x(\d+))?$', o); o, n = mm[1], int(mm[2] or 1); STAGE1.append((o, n, where, [x.strip() for x in need.split(',')]))
    if where not in KIND or o in ('Rigsteel Dust', 'Pressium Dust', 'Nightcopper Wire', *SETS): continue
    k = KIND[where]; am = AMOUNT.get(o, {}); r = {'type': f'{ID}:{k}', 'in': [], 'time': TIME[k]}
    for x in STAGE1[-1][3]:
        if x == 'Rig Hammer': r['hammer'] = True
        elif x in LIQID and k != 'bench': r.setdefault('liquids', []).append({'fluid': LIQID[x], 'amount': am.get(x, 250)})
        elif x in LIQID: r['in'].append({**I(LIQID[x] + '_bucket'), 'count': 1})
        else: r['in'].append({**(WHAT.get(x) or I(x.lower().replace(' ', '_'))), 'count': am.get(x, 1)})
    i = OUT.get(o, o.lower().replace(' ', '_'))
    if o in LIQID: r['pours'] = {'id': LIQID[o], 'amount': am['']}
    else: r['result'] = out(i, n)
    rec(f'{k}/{i}', r)
    if k == 'bench' and i in ('ferrotite_plate', 'ferrotite_rod', 'seepcopper_wire'): SHAPE = r
def shaped(n, pat, key, res, c=1): rec(n, {'type': 'minecraft:crafting_shaped', 'category': 'misc', 'pattern': pat, 'key': key, 'result': out(res, c)})
def shapeless(n, ing, res, c=1): rec(n, {'type': 'minecraft:crafting_shapeless', 'category': 'misc', 'ingredients': ing, 'result': out(res, c)})
W = WHAT
shaped('hand_scanner', ['CGC', 'CAC', 'CRC'], {'C': W['Copper'], 'G': W['Glass'], 'A': W['Amethyst'], 'R': W['Redstone']}, 'hand_scanner'); shaped('seep_crucible', ['C C', 'BIB', 'BLB'], {'C': W['Copper'], 'B': W['Brick'], 'I': W['Iron'], 'L': W['Clay']}, 'seep_crucible')
shaped('rig_hammer', ['FFF', 'FSF', ' SL'], {'F': W['Ferrotite'], 'S': W['Stick'], 'L': W['Leather']}, 'rig_hammer'); shaped('parts_bench', ['FHF', 'PPP', 'P P'], {'F': W['Ferrotite'], 'P': W['Planks'], 'H': I('rig_hammer')}, 'parts_bench')
for m in METALS:
    ing, H = W[m.capitalize()], {'type': f'{ID}:bench', 'time': 1, 'hammer': True}
    for f, c, n in (('plate', 1, 1), ('rod', 1, 2), ('wire', 1, 3), ('gear', 4, 1)):
        if not os.path.exists(D + f'{ID}/recipe/bench/{m}_{f}.json'): rec(f'bench/{m}_{f}', {**H, 'in': [{**ing, 'count': c}], 'result': out(f'{m}_{f}', n)})
    if not os.path.exists(D + f'{ID}/recipe/crusher/{m}_dust.json'): rec(f'crusher/{m}_dust', {'type': f'{ID}:crusher', 'time': 8, 'in': [{**ing, 'count': 1}], 'result': out(m + '_dust')})
    shaped(f'{m}_block', ['###'] * 3, {'#': ing}, m + '_block'); shapeless(f'{m}_ingot_from_block', [I(m + '_block')], m + '_ingot', 9); shapeless(f'{m}_nugget', [ing], m + '_nugget', 9); shaped(f'{m}_ingot_from_nuggets', ['###'] * 3, {'#': Tg(f'c:nuggets/{m}')}, m + '_ingot')
    for t, cook in (('smelting', 200), ('blasting', 100)): rec(f'{t}/{m}_ingot', {'type': f'minecraft:{t}', 'category': 'misc', 'ingredient': Tg(f'c:dusts/{m}'), 'result': {'id': f'{ID}:{m}_ingot'}, 'experience': .1, 'cookingtime': cook})
    CUTS = {'panel': 4, 'tile': 4, 'grate': 4, 'beam': 4, 'stairs': 4, 'slab': 8, 'catwalk': 8, 'railing': 8, 'hatch': 2}
    for s, n in CUTS.items():
        rec(f'cutting/{m}_{s}', {'type': 'minecraft:stonecutting', 'ingredient': ing, 'result': out(f'{m}_{s}', n)})
        if s != 'panel': rec(f'cutting/{m}_{s}_from_panel', {'type': 'minecraft:stonecutting', 'ingredient': I(m + '_panel'), 'result': out(f'{m}_{s}', max(1, n // 4))})
    shaped(f'{m}_lamp', [' P ', 'PBP', ' P '], {'P': I(m + '_panel'), 'B': I('boglight')}, m + '_lamp', 4)
for b, r in (('tarstone', 'tarstone'), ('bog_bricks', 'bog_brick'), ('tarcrete', 'tarcrete'), ('hushstone', 'hushstone'), ('cinder_bricks', 'cinder_brick'), *(q[:2] for q in STONES3)):
    for s, n in (('polished_' + r, 1), (r + '_stairs', 1), (r + '_slab', 2), (r + '_wall', 1)): rec('cutting/' + s, {'type': 'minecraft:stonecutting', 'ingredient': I(b), 'result': out(s, n)})
    rec('smelting/cracked_' + r, {'type': 'minecraft:smelting', 'category': 'blocks', 'ingredient': I(b), 'result': {'id': f'{ID}:cracked_{r}'}, 'experience': .1, 'cookingtime': 200})
    k = {'#': I(b)}; shaped(r + '_stairs', ['#  ', '## ', '###'], k, r + '_stairs', 4); shaped(r + '_slab', ['###'], k, r + '_slab', 6); shaped(r + '_wall', ['###', '###'], k, r + '_wall', 6)
k = {'#': I('seepwood_planks'), '/': W['Stick']}
shaped('seepwood_stairs', ['#  ', '## ', '###'], k and {'#': k['#']}, 'seepwood_stairs', 4); shaped('seepwood_slab', ['###'], {'#': k['#']}, 'seepwood_slab', 6); shaped('seepwood_tiles', ['##', '##'], {'#': I('seepwood_slab')}, 'seepwood_tiles', 2); shaped('seepwood_trapdoor', ['###', '###'], {'#': k['#']}, 'seepwood_trapdoor', 2); shaped('seepwood_fence', ['#/#', '#/#'], k, 'seepwood_fence', 3); shaped('seepwood_fence_gate', ['/#/', '/#/'], k, 'seepwood_fence_gate')
recipes()
shaped('coke_block', ['###'] * 3, {'#': I('coke')}, 'coke_block'); shapeless('coke', [I('coke_block')], 'coke', 9); shapeless('torch_from_coke', [I('coke'), W['Stick']], 'minecraft:torch', 8)
for m in ('iron', 'copper', 'gold'):
    rec(f'crusher/{m}_dust', {'type': f'{ID}:crusher', 'time': 12, 'in': [{**Tg(f'c:raw_materials/{m}'), 'count': 1}], 'result': out(m + '_dust', 2)}); rec(f'crusher/{m}_dust_from_ingot', {'type': f'{ID}:crusher', 'time': 8, 'in': [{**Tg(f'c:ingots/{m}'), 'count': 1}], 'result': out(m + '_dust')})
    for t, cook in (('smelting', 200), ('blasting', 100)): rec(f'{t}/{m}_ingot', {'type': f'minecraft:{t}', 'category': 'misc', 'ingredient': I(m + '_dust'), 'result': {'id': f'minecraft:{m}_ingot'}, 'experience': .1, 'cookingtime': cook})
for n, i, o, c in (('gravel', Tg('c:cobblestones/normal'), 'minecraft:gravel', 1), ('sand', Tg('c:gravels'), 'minecraft:sand', 1), ('bone_meal', I('minecraft:bone'), 'minecraft:bone_meal', 5), ('clay_ball', I('minecraft:clay'), 'minecraft:clay_ball', 4), ('string', Tg('minecraft:wool'), 'minecraft:string', 3)): rec('crusher/' + n, {'type': f'{ID}:crusher', 'time': 6, 'in': [{**i, 'count': 1}], 'result': out(o, c)})

# ================================================================ tags
TAG = {}
def tag(kind, n, *v): ns, p = n.split(':'); TAG.setdefault((kind, ns, p), []).extend(x if isinstance(x, dict) or ':' in x or x[0] == '#' else f'{ID}:{x}' for x in v)
def both(n, *v): tag('block', n, *v); tag('item', n, *v)
for m in METALS:
    for f in FORMS: tag('item', f'c:{FORM[f]}/{m}', f'{m}_{f}'); tag('item', f'c:{FORM[f]}', f'#c:{FORM[f]}/{m}')
    both(f'c:storage_blocks/{m}', m + '_block'); both('c:storage_blocks', f'#c:storage_blocks/{m}'); both('minecraft:stairs', m + '_stairs'); both('minecraft:slabs', m + '_slab'); both('minecraft:trapdoors', m + '_hatch')
for m in ('iron', 'copper', 'gold', 'bogsalt'): tag('item', f'c:dusts/{m}', f'{m}_dust'); tag('item', 'c:dusts', f'#c:dusts/{m}')
for t in ('tarstone', 'bog_brick', 'tarcrete'): both('minecraft:stairs', t + '_stairs'); both('minecraft:slabs', t + '_slab'); both('minecraft:walls', t + '_wall')
both('minecraft:planks', 'seepwood_planks'); both('minecraft:wooden_stairs', 'seepwood_stairs'); both('minecraft:wooden_slabs', 'seepwood_slab'); both('minecraft:wooden_fences', 'seepwood_fence'); both('minecraft:wooden_trapdoors', 'seepwood_trapdoor'); both('minecraft:fence_gates', 'seepwood_fence_gate'); tag('block', 'c:fence_gates/wooden', 'seepwood_fence_gate')
for s in ('planks', 'stairs', 'slab', 'fence', 'fence_gate', 'trapdoor', 'tiles'): tag('item', 'minecraft:non_flammable_wood', 'seepwood_' + s)
for b, t in TOOL.items(): tag('block', 'minecraft:mineable/' + t, b)
tag('item', 'c:coal_coke', 'coke'); tag('item', 'c:tools/wrench', 'rig_hammer'); tag('item', 'c:buckets', 'seep_bucket', 'tar_bucket'); tag('item', 'minecraft:head_armor', 'hard_hat'); tag('item', 'minecraft:foot_armor', 'rig_boots'); tag('item', 'minecraft:enchantable/durability', 'rig_hammer', 'core_sampler')
tag('block', 'minecraft:climbable', 'climbing_line'); tag('fluid', 'c:seep', 'seep', 'flowing_seep'); tag('fluid', 'c:tar', 'tar', 'flowing_tar')
tag('block', f'{ID}:kiln_walls', 'bog_bricks', 'polished_bog_brick', 'cracked_bog_brick'); tag('block', f'{ID}:pool_ground', '#minecraft:base_stone_overworld', '#minecraft:dirt', *('minecraft:' + x for x in 'clay calcite smooth_basalt dripstone_block sandstone red_sandstone terracotta blackstone cobblestone mossy_cobblestone'.split()))
tags2(); opt = lambda n: {'id': n, 'required': False}
tag('block', f'{ID}:scan/hand', *('#c:ores/' + x for x in ('coal', 'iron', 'copper', 'gold')), *(opt('#c:ores/' + x) for x in 'tin lead zinc nickel silver aluminum bauxite osmium sulfur salt apatite fluorite saltpeter'.split()), *('minecraft:' + x for x in ('clay', 'amethyst_block', 'budding_amethyst', 'gravel')), 'bogsalt_cluster', 'boglight', 'tarstone')
for (k, ns, p), v in TAG.items(): js(D + f'{ns}/tags/{k}/{p}.json', {'values': list({json.dumps(x): x for x in v}.values())})
js(D + 'neoforge/data_maps/item/furnace_fuels.json', {'values': {f'{ID}:coke': {'burn_time': 3200}, f'{ID}:coke_block': {'burn_time': 32000}, **FUEL2}})

# ================================================================ the world
WG = D + f'{ID}/worldgen/'
for n in ('seep_pool', 'tarstone'): js(WG + f'configured_feature/{n}.json', {'type': f'{ID}:{n}', 'config': {}})
SQ, BIO = {'type': 'minecraft:in_square'}, {'type': 'minecraft:biome'}
js(WG + 'placed_feature/seep_pool_cave.json', {'feature': f'{ID}:seep_pool', 'placement': [{'type': 'minecraft:count', 'count': 3}, SQ, {'type': 'minecraft:height_range', 'height': {'type': 'minecraft:uniform', 'min_inclusive': {'above_bottom': 20}, 'max_inclusive': {'absolute': 48}}}, {'type': 'minecraft:environment_scan', 'direction_of_search': 'down', 'max_steps': 12, 'target_condition': {'type': 'minecraft:solid'}, 'allowed_search_condition': {'type': 'minecraft:matching_blocks', 'blocks': ['minecraft:air', 'minecraft:cave_air']}}, {'type': 'minecraft:random_offset', 'xz_spread': 0, 'y_spread': 1}, BIO]})
js(WG + 'placed_feature/seep_pool_swamp.json', {'feature': f'{ID}:seep_pool', 'placement': [{'type': 'minecraft:count', 'count': 2}, SQ, {'type': 'minecraft:heightmap', 'heightmap': 'WORLD_SURFACE_WG'}, BIO]})
js(WG + 'placed_feature/tarstone.json', {'feature': f'{ID}:tarstone', 'placement': [{'type': 'minecraft:rarity_filter', 'chance': 2}, SQ, {'type': 'minecraft:heightmap', 'heightmap': 'OCEAN_FLOOR_WG'}, BIO]})
for n, b, s in (('seep_pool_cave', '#minecraft:is_overworld', 'underground_decoration'), ('seep_pool_swamp', '#c:is_swamp', 'lakes'), ('tarstone', '#minecraft:is_overworld', 'local_modifications')): js(D + f'{ID}/neoforge/biome_modifier/{n}.json', {'type': 'neoforge:add_features', 'biomes': b, 'features': f'{ID}:{n}', 'step': s})
js(D + f'{ID}/{ID}/deposit/shallow_oil.json', {'biomes': '#minecraft:is_overworld', 'spacing': 14, 'chance': .65, 'smallest': 1.6, 'largest': 4.2, 'least': 600, 'most': 4000, 'depth': 24})

world()

# ================================================================ advancements: the way through stages 1 to 4
ADV = [('root', None, 'hand_scanner', 'Prospector', 'Craft a Hand Scanner and look for Seep', ['hand_scanner']), ('seep', 'root', 'seep_bucket', 'Something Green Down There', 'Bucket up Seep from a pool in a cave or a swamp', ['seep_bucket']), ('crucible', 'seep', 'seep_crucible', 'Low Heat', 'Craft a Seep Crucible', ['seep_crucible']),
 ('ferrotite', 'crucible', 'ferrotite_ingot', 'First Metal', 'Cook iron in Seep to make Ferrotite', ['ferrotite_ingot']), ('hammer', 'ferrotite', 'rig_hammer', 'Persuasion', 'Craft a Rig Hammer', ['rig_hammer']), ('bench', 'hammer', 'parts_bench', 'Made to Measure', 'Craft a Parts Bench', ['parts_bench']), ('crusher', 'bench', 'hand_crusher', 'Elbow Grease', 'Make a Hand Crusher and turn the crank', ['hand_crusher']),
 ('salt', 'crusher', 'bogsalt_dust', 'Season to Taste', 'Crush Bogsalt into dust', ['bogsalt_dust']), ('tar', 'crucible', 'tarstone', 'Black Rock', 'Find Tarstone. Shallow oil lies under it', ['tarstone']), ('coke', 'tar', 'coke', 'Cooked Twice', 'Cook coal in Tar to make Coke', ['coke']), ('seal', 'salt', 'seal', 'Watertight', 'Make a Seal from Tar Resin and leather', ['seal']),
 ('kiln', 'seal', 'field_kiln', 'Bigger Fire', 'Make a Field Kiln and put Bog Bricks round it', ['field_kiln']), ('rigsteel', 'kiln', 'rigsteel_ingot', 'Ready to Drill', 'Join Ferrotite and Coke into Rigsteel', ['rigsteel_ingot']), ('sampler', 'bench', 'core_sampler', 'Exact Science', 'Make a Core Sampler', ['core_sampler']), ('gear', 'sampler', 'hard_hat', 'Dressed for Work', 'Make a Hard Hat and Rig Boots', ['hard_hat', 'rig_boots']), ('line', 'seal', 'climbing_line', 'The Quick Way Up', 'Make a Climbing Line', ['climbing_line'])]
ADV += ADV2; L = {}; assert len({a[0] for a in ADV}) == len(ADV), 'two advancements of one name'
for n, par, icon, t, d, need in ADV:
    k = f'advancement.{ID}.{n}'; L[k], L[k + '.text'] = t, d
    o = {'display': {'icon': {'id': f'{ID}:{icon}'}, 'title': {'translate': k}, 'description': {'translate': k + '.text'}, 'frame': 'goal' if n in GOALS else 'task'}, 'criteria': {'opened': {'trigger': 'minecraft:impossible'}} if n in BYCODE else {x: {'trigger': 'minecraft:inventory_changed', 'conditions': {'items': [{'items': f'{ID}:{x}'}]}} for x in need}}
    if par: o['parent'] = f'{ID}:{par}'
    else: o['display'].update(background=f'{ID}:textures/block/tarstone.png', announce_to_chat=False)
    js(D + f'{ID}/advancement/{n}.json', o)

# ================================================================ the guide book
import guide
a = np.zeros((16, 16, 4)); book = (X >= 2) & (X < 14) & (Y >= 1) & (Y < 15); a[book, :3] = ramp('ferrotite', .42 + (noise(16, 4, 'guide') - .5) * .12)[book]; a[book, 3] = 255
q = book & ((X == 2) | (X == 13) | (Y == 1) | (Y == 14)); a[q, :3] = ramp('ferrotite', .12); a[2:14, 3:5, :3] = ramp('orange', .55); a[2:14, 4, :3] = ramp('orange', .3); a[13, 5:13, :3] = ramp('paper', 1); a[2:13, 12, :3] = ramp('paper', .85)
for y, row in enumerate(['...X...', '...X...', '.XXXXX.', '..XXX..', '.XX.XX.', '.X...X.']):
    for x, c in enumerate(row):
        if c == 'X': a[4 + y, 5 + x, :3] = ramp('amber', .95 - y * .07)
itex('guide', a); imodel('guide', {'parent': 'minecraft:item/generated', 'textures': {'layer0': rl('guide', 'item')}}); NAME['guide'] = 'Event Horizon Guide'; shapeless('guide', [I('minecraft:book'), Tg('c:nuggets/iron')], 'guide')

# ================================================================ names and texts
for n, t in NAME.items(): L[('block' if n in BLOCKS else 'item') + f'.{ID}.{n}'] = t
TIP = {'hand_scanner': 'Right-click to open. Shows which chunks nearby hold what you pick', 'core_sampler': 'Use it on the ground for exact numbers in one chunk', 'rig_hammer': 'Shapes metal on the Parts Bench, checks the Field Kiln, turns machines', 'seep_flask': 'Right-click to scoop up, sneak and right-click to pour out', 'climbing_line': 'Fire it at a cliff or a ceiling. It unrolls down to the ground', 'hard_hat': 'Lights up the dark around you', 'rig_boots': 'Wade through Seep and water, and walk on soul sand, at nearly full speed',
 'signal_flag': "Marks its chunk on everyone's scanner. Name it on an anvil first", 'seep_crucible': 'Burns coal. Pour Seep or Tar in with a bucket', 'parts_bench': 'Pick a part; it is made from what you carry', 'hand_crusher': 'Put something in, then hold right-click with an empty hand', 'field_kiln': 'Needs a 3x3x3 of Bog Bricks. Use a Rig Hammer on it to see where', 'tarcrete': 'Faster to walk on', 'seepwood_planks': "Soaked in Seep. It doesn't burn", 'bogsalt': 'Grows round Seep pools', 'boglight': 'Grows near Seep pools', 'seep_spring': 'Slowly fills its pool again. Leave it where it is', 'tarstone': 'Shallow oil lies below where this is found', 'bog_bricks': 'The walls of a Field Kiln', 'coke': 'Burns twice as long as coal', 'tar_bucket': 'Thick. Hard to climb out of', **TIP2}
for k, t in TIP.items(): L[f'tip.{ID}.{k}'] = t
L.update({'itemGroup.ironstar': 'IronStar Industries', 'fluid_type.ironstar.seep': 'Seep', 'fluid_type.ironstar.tar': 'Tar', 'biome_modifier': None,
 'ironstar.scan.pick': 'Listen for', 'ironstar.scan.carried': 'Or what you carry', 'ironstar.scan.start': 'Pick what to look for', 'ironstar.scan.busy': 'Listening for %s...', 'ironstar.scan.done': '%s: brighter means more', 'ironstar.scan.none': '%s: nothing near here', 'ironstar.scan.cant': "This scanner can't hear that", 'ironstar.scan.chunk': 'Chunk at %s, %s', 'ironstar.scan.depth': 'Most of it near height %s',
 'ironstar.scan.rich.-1': 'Not explored yet', 'ironstar.scan.rich.0': 'Nothing', 'ironstar.scan.rich.1': 'A trace', 'ironstar.scan.rich.2': 'Some', 'ironstar.scan.rich.3': 'Plenty', 'ironstar.scan.rich.4': 'A lot',
 'ironstar.target.seep': 'Seep', 'ironstar.target.oil': 'Shallow oil', 'ironstar.target.lava': 'Lava', 'ironstar.target.coal': 'Coal', 'ironstar.target.copper': 'Copper', 'ironstar.target.iron': 'Iron', 'ironstar.target.gold': 'Gold',
 'ironstar.oil': 'Shallow oil, buckets', 'ironstar.core.none': 'Only plain rock in this chunk.', 'ironstar.core.depth': 'Height %s to %s', 'ironstar.core.hover': 'Point at a line to see where it lies', 'ironstar.core.scroll': '%s to %s of %s, scroll for more',
 'ironstar.status.working': 'Working', 'ironstar.status.idle': 'Empty', 'ironstar.status.no_recipe': 'No recipe', 'ironstar.status.no_fuel': 'Needs fuel', 'ironstar.status.full': 'Output full', 'ironstar.status.not_built': 'Walls missing', 'ironstar.slot.fuel': 'Fuel',
 'ironstar.tank.empty': 'Empty', 'ironstar.tank.amount': '%s / %s mB', 'ironstar.tank.in': 'Click with a bucket or flask', 'ironstar.tank.out': 'What the crucible makes', 'ironstar.flask': '%s: %s / %s mB', 'ironstar.bench.search': 'Search', 'ironstar.bench.tool': 'Rig Hammer', 'ironstar.bench.all': 'Max',
 'ironstar.kiln.done': 'The kiln is complete', 'ironstar.kiln.walls': '%s Bog Bricks missing. Sneak and use the hammer to place yours', 'ironstar.kiln.hollow': 'The middle and the hole in the top must stay empty',
 'ironstar.jei.crucible': 'Seep Crucible', 'ironstar.jei.bench': 'Parts Bench', 'ironstar.jei.crusher': 'Hand Crusher', 'ironstar.jei.kiln': 'Field Kiln', 'ironstar.jei.fill': 'Filling a bucket', 'ironstar.jei.bench.how': 'Open a Parts Bench and pick it', 'ironstar.found.parts_bench': 'Place it and right-click it. Pick a part on the left: the bench shows what it needs and makes it from what you carry. Parts with a hammer beside them also need a Rig Hammer on you.', 'ironstar.fill.pool': 'Right-click a Seep pool in a cave or swamp. A Hand Scanner finds them', 'ironstar.fill.window': '%s: open it and click the liquid with the bucket', 'ironstar.fill.port': '%s: right-click its port with the bucket', 'ironstar.fill.port.belt': '%s in the Shattered Belt: right-click its port', 'ironstar.jei.turns': '%s turns', 'ironstar.jei.seconds': '%s s',
 'ironstar.found.seep_bucket': 'Seep lies in small dark green pools in caves and swamps. Set a Hand Scanner to look for it. A pool fills up again slowly as long as the spring under it is left alone.', 'ironstar.found.bogsalt': 'Pale crystals that grow on the shore of Seep pools. They grow back as long as the spring is there.', 'ironstar.found.boglight': 'A glowing fungus that grows near Seep pools.', 'ironstar.found.tarstone': 'Black rock that breaks the surface above shallow oil. Set a Hand Scanner to look for oil, then search the ground of the bright chunks.',
 'ironstar.found.field_kiln': 'Place it, then build a 3x3x3 of Bog Bricks behind it with the kiln in the middle of the front, at the bottom. Leave the middle and the hole in the top empty. When the last brick is in, it takes its real shape. It joins metals into alloys, or smelts two things at once.'})
L.update(TEXT2); del L['biome_modifier']; L[f'tip.{ID}.guide'] = 'Everything about IronStar. Sneak and right-click a machine to read about it'; guide.build(A, D, L, NAME); js(A + 'lang/en_us.json', dict(sorted(L.items())))
print(len(BLOCKS), 'blocks,', len(os.listdir(A + 'models/item')), 'item models,', sum(len(f) for _, _, f in os.walk(D + f'{ID}/recipe')), 'recipes,', len(TAG), 'tags,', len(ADV), 'advancements')
