"""Star Touched: draws every texture and writes every model, name, recipe, tag, advancement and world file into src/main/resources.
usage: python gen.py   (from startouched-mod; needs Pillow and numpy). The ship itself comes from design/ship_plan.py"""
import json, math, os, shutil, sys
import numpy as np
from PIL import Image
import keeper_art
ID = 'startouched'; R = 'src/main/resources/'; A = R + f'assets/{ID}/'; D = R + 'data/'; S, W, I, H = ID + ':', 'starwrought:', 'ironstar:', 'dwquests:'
for d in (A + 'textures', A + 'models', A + 'blockstates', A + 'lang', A + 'geo', A + 'animations', *(D + f'{ID}/{n}' for n in ('recipe', 'loot_table', 'tags', 'advancement', 'worldgen', 'damage_type')), D + 'minecraft', D + 'c'): shutil.rmtree(d, ignore_errors=True)
def js(p, o): os.makedirs(os.path.dirname(p), exist_ok=True); open(p, 'w', encoding='utf-8', newline='\n').write(json.dumps(o, indent=1, ensure_ascii=False) + '\n')
def save(p, a, anim=0, blend=False): os.makedirs(os.path.dirname(p), exist_ok=True); Image.fromarray(np.clip(a, 0, 255).astype('uint8'), 'RGBA').save(p, optimize=True); anim and js(p + '.mcmeta', {'animation': {'frametime': anim, **({'interpolate': True} if blend else {})}})
def btex(n, a, anim=0, blend=False): save(A + f'textures/block/{n}.png', a, anim, blend)
def itex(n, a): save(A + f'textures/item/{n}.png', a)
def rng(*k):
    h = 2166136261
    for c in ' '.join(map(str, k)).encode(): h = (h ^ c) * 16777619 & 0xFFFFFFFF
    return np.random.RandomState(h % 2**31)
Y, X = np.mgrid[0:16, 0:16]
def ramp(cs, v): c = np.array(cs, float); n = len(c) - 1; v = np.clip(np.asarray(v, float), 0, 1) * n; i = np.minimum(v.astype(int), n - 1); f = (v - i)[..., None]; return c[i] * (1 - f) + c[i + 1] * f
def solid(cs, v): a = np.zeros(np.shape(v) + (4,)); a[..., :3] = ramp(cs, v); a[..., 3] = 255; return a
GLOW = {'neoforge_data': {'block_light': 15, 'sky_light': 15, 'ambient_occlusion': False}}
HULL = {'umbral_plate': [(18, 16, 34), (34, 30, 60), (50, 46, 84), (74, 68, 118)], 'dusk_plate': [(28, 22, 52), (52, 42, 90), (74, 62, 124), (106, 92, 164)], 'tide_plate': [(12, 28, 44), (26, 52, 74), (42, 76, 104), (74, 118, 146)], 'violet_plate': [(48, 36, 84), (76, 60, 124), (104, 84, 162), (146, 124, 206)], 'inner_shell': [(14, 11, 24), (24, 19, 38), (36, 29, 56), (54, 45, 80)]}

# ---------------------------------------------------------------- the hull: grown scales, not panels
def scales(n, k):
    """rows of overlapping scales that meet their neighbours at every edge"""
    v = np.full((16, 16), .5); r = rng(n)
    for row in range(5):
        y0 = row * 4 - 2; off = 4 if row % 2 else 0
        for c in range(-1, 3):
            cx = c * 8 + 3.5 + off; d = np.hypot((X - cx) / 4.3, (Y - y0) / 6.); m = (d < 1) & (Y >= y0); t = r.rand() * .12 if 0 <= cx < 16 else 0; v[m] = (.62 + t - .36 * d)[m]; e = (d >= .86) & (d < 1) & (Y >= y0); v[e] = .16
            v[m & (np.abs(X - cx) < .8) & (Y - y0 < 4)] += .1
    return v + (r.rand(16, 16) - .5) * .07
for n, c in HULL.items():
    if n == 'inner_shell': v = .45 + (rng(n).rand(16, 16) - .5) * .16; v[0] += .2; v[:, 0] += .15; v[15] -= .22; v[:, 15] -= .18; v[(X + Y) % 8 == 7] -= .08
    else: v = scales(n, c)
    btex(n, solid(c, v))
BONE = [(120, 108, 140), (172, 162, 190), (210, 202, 226), (240, 236, 250)]
v = .62 + .16 * np.sin(X * 1.1 + np.sin(Y * math.pi / 8) * 1.2) + (rng('bone').rand(16, 16) - .5) * .12; v[(Y * 5 + X * 3) % 23 == 0] -= .22; btex('pale_bone', solid(BONE, v))
# living light: waves that fit the block, so that a vein runs on from one to the next
def flow(f, F, k): t = 2 * math.pi * f / F; x, y = X * math.pi / 8, Y * math.pi / 8; return .5 + .22 * np.sin(x + 2 * np.sin(y) + t) + .18 * np.sin(2 * y - x + t * 2 + k) + .12 * np.sin(2 * x + y - t + k)
LIGHT = {'vein': [(8, 92, 96), (24, 176, 160), (70, 246, 214), (208, 255, 244)], 'heartvein': [(120, 14, 96), (212, 40, 170), (255, 96, 218), (255, 214, 246)], 'rift_edge': [(84, 24, 150), (152, 62, 232), (206, 128, 255), (252, 232, 255)]}
for i, (n, c) in enumerate(LIGHT.items()): btex(n, np.concatenate([solid(c, flow(f, 16, i * 2)) for f in range(16)]), 3, True)
v = .45 + (rng('floor').rand(16, 16) - .5) * .14; a = solid(HULL['inner_shell'], v); btex('floor_vein', a); fr = []
for f in range(16): m = (np.abs(X - 7.5) < 2.6) | (np.abs(Y - 7.5) < 2.6); q = solid(LIGHT['vein'], .15 + .55 * flow(f, 16, 1)); q[~m, 3] = 0; q[(X >= 5) & (X <= 10) & (Y >= 5) & (Y <= 10), 3] = 255; fr.append(q)
btex('floor_vein_glow', np.concatenate(fr), 3, True)
# the open rift: stars that drift up out of the dark
r = rng('veil'); st = [(r.randint(16), r.randint(32), r.choice([1, 1, 2]), r.randint(3)) for _ in range(9)]; fr = []
for f in range(32):
    t = 2 * math.pi * f / 32; n = .5 + .5 * np.sin(X * math.pi / 8 + 1.6 * np.sin(Y * math.pi / 8 + t) + t); q = np.zeros((16, 16, 4)); q[..., :3] = np.array((5, 2, 11)) + n[..., None] ** 3 * np.array((44, 14, 84)); q[..., 3] = 255
    for x, y, s, c in st:
        yy = (y - f * s) % 32
        if yy < 16: q[yy, x, :3] = ((236, 224, 255), (150, 110, 255), (90, 255, 226))[c]
    fr.append(q)
btex('rift_veil', np.concatenate(fr), 2)

# ---------------------------------------------------------------- models
def model(n, o): js(A + f'models/block/{n}.json', o)
def cube(n): model(n, {'parent': 'block/cube_all', 'textures': {'all': S + 'block/' + n}}); js(A + f'blockstates/{n}.json', {'variants': {'': {'model': S + 'block/' + n}}}); js(A + f'models/item/{n}.json', {'parent': S + 'block/' + n})
for n in (*HULL, 'pale_bone', *LIGHT, 'rift_veil'): cube(n)
def el(a, b, t, faces='north south east west up down', rot=None, **k): return {'from': list(a), 'to': list(b), 'faces': {f: {'texture': '#' + (t if isinstance(t, str) else t.get(f, t['*'])), **k} for f in faces.split()}, **({'rotation': rot} if rot else {})}
cube('floor_vein'); model('floor_vein', {'parent': 'block/block', 'render_type': 'cutout', 'textures': {'all': S + 'block/floor_vein', 'particle': S + 'block/floor_vein', 'glow': S + 'block/floor_vein_glow'}, 'elements': [el((0, 0, 0), (16, 16, 16), 'all'), {'from': [0, 0, 0], 'to': [16, 16, 16], 'faces': {f: {'texture': '#glow', 'cullface': f, **GLOW} for f in ('north', 'south', 'east', 'west', 'up', 'down')}}]})
for f in ('elements',):
    m = json.load(open(A + 'models/block/floor_vein.json'))
    for k, v_ in m[f][0]['faces'].items(): v_['cullface'] = k
    model('floor_vein', m)
# the forge: a stepped foot of bone and scales, a pit of light, and four claws
T = {'particle': S + 'block/umbral_plate', 'dark': S + 'block/umbral_plate', 'mid': S + 'block/violet_plate', 'bone': S + 'block/pale_bone', 'cyan': S + 'block/vein', 'mag': S + 'block/heartvein', 'veil': S + 'block/rift_veil'}
E = [el((0, 0, 0), (16, 3, 16), 'dark'), el((1, 3, 1), (15, 4, 15), 'cyan', 'north south east west', **GLOW), el((.5, 4, .5), (15.5, 5, 15.5), 'bone'), el((2, 5, 2), (14, 9, 14), 'mid'), el((3.5, 9.02, 3.5), (12.5, 9.04, 12.5), 'veil', 'up', **GLOW)] + [el(a, b, 'bone') for a, b in (((2, 9, 2), (14, 10, 3.5)), ((2, 9, 12.5), (14, 10, 14)), ((2, 9, 3.5), (3.5, 10, 12.5)), ((12.5, 9, 3.5), (14, 10, 12.5)))]
for x in (0, 1):
    for z in (0, 1):
        def at(a, b): return ((a[0] if x == 0 else 16 - b[0]), a[1], (a[2] if z == 0 else 16 - b[2])), ((b[0] if x == 0 else 16 - a[0]), b[1], (b[2] if z == 0 else 16 - a[2]))
        E += [el(*at((.2, 5, .2), (2.2, 10, 2.2)), 'dark'), el(*at((-.6, 10, -.6), (1.2, 15, 1.2)), 'mid'), el(*at((-.2, 15, -.2), (1.5, 18.5, 1.5)), 'bone'), el(*at((.6, 18.5, .6), (2.2, 20.5, 2.2)), 'mag', **GLOW), el(*at((-.8, 9.6, -.8), (1.6, 10.4, 1.6)), 'cyan', **GLOW)]
model('rift_forge', {'parent': 'block/block', 'textures': T, 'elements': E, 'display': {'gui': {'rotation': [30, 45, 0], 'translation': [0, -1.6, 0], 'scale': [.56] * 3}, 'fixed': {'scale': [.5] * 3}, 'ground': {'translation': [0, 3, 0], 'scale': [.25] * 3}}})
TURN = {'south': 0, 'west': 90, 'north': 180, 'east': 270}; js(A + 'blockstates/rift_forge.json', {'variants': {f'bound={b},facing={f}': {'model': S + 'block/rift_forge', **({'y': y} if y else {})} for b in ('false', 'true') for f, y in TURN.items()}}); js(A + 'models/item/rift_forge.json', {'parent': S + 'block/rift_forge'})
# the compass: a ring of bone round a small dark star, and a needle of light
y, x = np.mgrid[0:16, 0:16] - 7.5; d = np.hypot(x, y); F = 16
for f in range(F):
    a = np.zeros((16, 16, 4)); m = d < 7.4; a[m] = solid(HULL['umbral_plate'], .3 + .3 * (7.5 - d) / 7.5)[m]; m = (d >= 5.6) & (d < 7.4); a[m] = solid(BONE, .5 - .06 * (x + y))[m]; m = (d >= 7.) & (d < 7.6); a[m] = solid(HULL['violet_plate'], .3 - .05 * y)[m]
    an = f / F * math.tau; ux, uy = math.sin(an), -math.cos(an); al, ac = x * ux + y * uy, np.abs(x * uy - y * ux); m = (ac < .85 - .1 * np.maximum(al, 0) * .5) & (al > 0) & (al < 5.6); a[m] = solid(LIGHT['vein'], .55 + al / 12)[m]; m = (ac < .8) & (al < 0) & (al > -4.2); a[m] = solid(LIGHT['heartvein'], .35 - al / 14)[m]; a[d < 1.3] = (4, 2, 9, 255)
    for q in ((0, -7), (0, 7), (-7, 0), (7, 0)): k = (np.abs(x - q[0]) < 1) & (np.abs(y - q[1]) < 1); a[k] = (255, 96, 218, 255)
    itex(f'rift_compass_{f:02d}', a); js(A + f'models/item/rift_compass_{f:02d}.json', {'parent': 'item/generated', 'textures': {'layer0': S + f'item/rift_compass_{f:02d}'}})
sys.path.insert(0, '../tools'); import creative_art; save(A + 'textures/item/star_of_the_sereth.png', creative_art.strip('sereth'), 3); js(A + 'models/item/star_of_the_sereth.json', {'parent': 'item/generated', 'textures': {'layer0': S + 'item/star_of_the_sereth'}})
js(A + 'models/item/rift_compass.json', {'parent': 'item/generated', 'textures': {'layer0': S + 'item/rift_compass_00'}, 'overrides': [{'predicate': {'angle': 0}, 'model': S + 'item/rift_compass_00'}] + [{'predicate': {'angle': round((f - .5) / F, 5)}, 'model': S + f'item/rift_compass_{f % F:02d}'} for f in range(1, F + 1)]})

# ---------------------------------------------------------------- what is drawn over the world: white, so that each weapon can tint it
n = 96; y, x = (np.mgrid[0:n, 0:n] + .5) / n * 2 - 1; d = np.hypot(x, y); an = np.arctan2(y, x)
def fx(k, v): a = np.zeros((n, n, 4)); a[..., :3] = (np.clip(v, 0, 1) * 255)[..., None]; a[..., 3] = 255; save(A + f'textures/fx/{k}.png', a)
fx('ring', np.exp(-((d - .62) / .15) ** 2) * (.45 + .55 * (.5 + .5 * np.cos(3 * an + 7 * d))) * (d < 1)); fx('glow', np.clip(1 - d, 0, 1) ** 2); fx('rim', np.exp(-((d - .80) / .05) ** 2) + .35 * np.exp(-((d - .84) / .12) ** 2) * (d < 1)); a = np.zeros((n, n, 4)); a[d < .78] = (2, 0, 5, 255); save(A + 'textures/fx/hole.png', a)
# the shimmer on a weapon you hold, one for each singularity
P = open('src/main/java/com/daworld/startouched/power/Power.java', encoding='utf-8').read(); import re
POW = {m[0].lower(): (tuple(bytes.fromhex(m[1])), m[2]) for m in re.findall(r'\b([A-Z]+)\(0x([0-9A-F]{6}), Motif\.([A-Z]+)', P)}; assert len(POW) == 20, len(POW)
n = 64; y, x = np.mgrid[0:n, 0:n] * math.tau / n
def shimmer(k, m, c):
    r = rng(k); z = {'ZAP': np.exp(-(np.sin(x + 1.4 * np.sin(2 * y) + .7 * np.sin(5 * y)) / .16) ** 2) + .5 * np.exp(-(np.sin(2 * x - y + np.sin(3 * y)) / .12) ** 2), 'RISE': .5 + .5 * np.sin(y + 1.5 * np.sin(x) + np.sin(2 * x + y)), 'FACET': np.maximum(np.abs(np.sin(x + y)) ** 9, np.abs(np.sin(x - 2 * y)) ** 9), 'FALL': (.5 + .5 * np.cos(4 * x)) ** 4 * (.5 + .5 * np.sin(y + 2 * np.sin(x))), 'SWIRL': .5 + .5 * np.sin(2 * x + 2.2 * np.sin(y) + 2.2 * np.cos(x))}[m]
    z = np.clip(z, 0, 1) ** 1.3 * .5 + .24; c = np.array(c, float); full = np.clip(c.max() - (c.max() - c) * (1 + 1.2 * (c.min() / c.max()) ** 2), 0, 255); a = np.zeros((n, n, 4)); a[..., :3] = full * z[..., None]    # never quite dark, and the pale metals told apart by a fuller colour
    if k == 'awakened': h = (x + y) % math.tau; a[..., :3] = np.stack([150 + 105 * np.sin(h + q) for q in (0, 2.1, 4.2)], -1) * z[..., None]
    for _ in range(10): i, j = r.randint(0, n, 2); a[i, j, :3] = 230
    a[..., 3] = 255; save(A + f'textures/fx/shimmer/{k}.png', a); js(A + f'textures/fx/shimmer/{k}.png.mcmeta', {'texture': {'blur': True}})
RAIN = (255, 255, 255)
for k, (c, m) in POW.items(): shimmer(k, m, c)
shimmer('awakened', 'SWIRL', RAIN)
for k in ('geo', 'animations', 'textures'): os.makedirs(A + k + '/entity', exist_ok=True)
keeper_art.build(dict(geo=A + 'geo/entity/keeper.geo.json', tex=A + 'textures/entity/keeper.png', anim=A + 'animations/entity/keeper.animation.json'))

# ---------------------------------------------------------------- recipes. The linked ones are for a pack with all our mods, the _alone ones for one without
ALL = [{'type': 'neoforge:mod_loaded', 'modid': m} for m in ('ironstar', 'dwquests')]; NOT = [{'type': 'neoforge:not', 'value': {'type': 'neoforge:and', 'values': ALL}}]
def pair(n, linked, alone): js(D + f'{ID}/recipe/{n}.json', {'neoforge:conditions': ALL, **linked}); js(D + f'{ID}/recipe/{n}_alone.json', {'neoforge:conditions': NOT, **alone})
def shaped(rows, key, out, n=1): return {'type': 'minecraft:crafting_shaped', 'category': 'misc', 'pattern': rows, 'key': {k: ({'tag': v[1:]} if v[0] == '#' else {'item': v}) for k, v in key.items()}, 'result': {'id': S + out, 'count': n}}
pair('rift_compass', shaped(['NVN', 'QCQ', 'NVN'], dict(N=I + 'nightsteel_plate', V=W + 'void_crystal', Q='minecraft:echo_shard', C='minecraft:compass'), 'rift_compass'), shaped(['NVN', 'QCQ', 'NVN'], dict(N=W + 'stellar_alloy', V=W + 'void_crystal', Q='minecraft:echo_shard', C='minecraft:compass'), 'rift_compass'))
def star(n, power, *parts): return {'type': S + 'star', 'star': n, 'power': power * 1_000_000, 'parts': [{**({'tag': i[1:]} if i[0] == '#' else {'item': i}), 'count': c} for i, c in parts]}
js(D + f'{ID}/recipe/star/1.json', star(1, 1)); js(D + f'{ID}/recipe/star/2.json', star(2, 3))
pair('star/3', star(3, 8, (I + 'nightsteel_plate', 8), (H + 'void_ingot', 1)), star(3, 8, (W + 'stellar_alloy', 8), (W + 'void_alloy', 2))); pair('star/4', star(4, 20, (I + 'shadesteel_plate', 8), (H + 'void_ingot', 2)), star(4, 20, (W + 'void_alloy', 6), (W + 'void_crystal', 4)))
pair('star/5', star(5, 50, (I + 'faultsteel_plate', 8), (H + 'void_ingot', 2), ('#' + S + 'relics', 1)), star(5, 50, (W + 'void_alloy', 12), (W + 'rift_essence', 1), ('#' + S + 'relics', 1)))
# the ship's own blocks can be made too, to build on with
def plain(n, rows, key, c): js(D + f'{ID}/recipe/{n}.json', shaped(rows, key, n, c))
for n, dye in dict(umbral_plate='black', dusk_plate='blue', tide_plate='cyan', violet_plate='purple').items(): plain(n, ['BBB', 'BVD', 'BBB'], dict(B='minecraft:end_stone_bricks', V=W + 'void_matter', D=f'minecraft:{dye}_dye'), 8)
plain('inner_shell', ['BB', 'BB'], dict(B=S + 'umbral_plate'), 4); plain('pale_bone', ['BBB', 'BVB', 'BBB'], dict(B='minecraft:bone_block', V=W + 'void_matter'), 8); plain('floor_vein', ['SSS', 'SVS', 'SSS'], dict(S=S + 'inner_shell', V=S + 'vein'), 8)
for n, dye in dict(vein='cyan', heartvein='magenta', rift_edge='purple').items(): plain(n, ['GDG', 'DVD', 'GDG'], dict(G='minecraft:glowstone_dust', D=f'minecraft:{dye}_dye', V=W + 'void_crystal'), 8)
plain('rift_veil', ['EVE', 'VOV', 'EVE'], dict(E='minecraft:ender_pearl', V=W + 'void_matter', O='minecraft:crying_obsidian'), 8)

BLOCKS = [*HULL, 'pale_bone', *LIGHT, 'floor_vein', 'rift_veil']
# the same blocks with corners missing, for the round parts of the ship: one model for each of the 254 shapes (bit x*4+y*2+z is a corner)
CARVED = [*HULL, 'pale_bone', *LIGHT]
def compact(p, o): os.makedirs(os.path.dirname(p), exist_ok=True); open(p, 'w', encoding='utf-8', newline='\n').write(json.dumps(o, separators=(',', ':')) + '\n')
def carve(s):
    on = lambda c: all(0 <= v <= 1 for v in c) and bool(s >> (c[0] * 4 + c[1] * 2 + c[2]) & 1); E = []
    for ax, (neg, pos) in enumerate((('west', 'east'), ('down', 'up'), ('north', 'south'))):
        u, w = [i for i in range(3) if i != ax]
        for side, name in ((-1, neg), (1, pos)):
            for d in (0, 1):
                left = set()
                for a in (0, 1):
                    for b in (0, 1): c = [0] * 3; c[ax], c[u], c[w] = d, a, b; n = list(c); n[ax] += side; on(c) and not on(n) and left.add((a, b))
                for du, dw in ((2, 2), (2, 1), (1, 2), (1, 1)):          # as few faces as will do
                    for a in range(3 - du):
                        for b in range(3 - dw):
                            q = {(a + i, b + j) for i in range(du) for j in range(dw)}
                            if q <= left: left -= q; f, t = [0] * 3, [0] * 3; f[ax], t[ax], f[u], t[u], f[w], t[w] = d * 8, d * 8 + 8, a * 8, (a + du) * 8, b * 8, (b + dw) * 8; E.append({'from': f, 'to': t, 'faces': {name: {'texture': '#all', **({'cullface': name} if d == (side > 0) else {})}}})
    return E
for s in range(1, 255): compact(A + f'models/block/carved/{s}.json', {'parent': 'block/block', 'textures': {'all': S + 'block/umbral_plate', 'particle': '#all'}, 'elements': carve(s)})
for n in CARVED:
    for s in range(1, 255): compact(A + f'models/block/carved/{n}/{s}.json', {'parent': S + f'block/carved/{s}', 'textures': {'all': S + 'block/' + n}})
    compact(A + f'blockstates/{n}_carved.json', {'variants': {f'shape={s}': {'model': S + f'block/carved/{n}/{s}'} for s in range(1, 255)}})
for b in BLOCKS + ['rift_forge']: js(D + f'{ID}/loot_table/blocks/{b}.json', {'type': 'minecraft:block', 'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': S + b}], 'conditions': [{'condition': 'minecraft:survives_explosion'}]}]})
def tag(p, *v): js(D + p + '.json', {'values': list(v)})
def may(i): return {'id': i, 'required': False}
tag('minecraft/tags/block/mineable/pickaxe', *(S + b for b in BLOCKS + ['rift_forge'] + [n + '_carved' for n in CARVED])); tag('minecraft/tags/block/needs_diamond_tool', *(S + b for b in BLOCKS + ['rift_forge'] + [n + '_carved' for n in CARVED])); tag('minecraft/tags/block/dragon_immune', S + 'rift_forge'); tag('minecraft/tags/block/wither_immune', S + 'rift_forge'); tag('minecraft/tags/item/compasses', S + 'rift_compass')
tag('c/tags/block/relocation_not_supported', S + 'rift_forge')
tag(f'{ID}/tags/item/weapons', '#minecraft:swords', '#minecraft:axes', 'minecraft:trident', 'minecraft:mace', may('#c:tools/melee_weapon'), may('#c:tools/ranged_weapon'), may('#minecraft:enchantable/weapon'), may('#minecraft:enchantable/bow'), may('#minecraft:enchantable/crossbow'))
tag(f'{ID}/tags/item/never', may('#c:shields'), may('#minecraft:enchantable/armor')); tag(f'{ID}/tags/item/relics', *(W + n for n in ('unmade_heart', 'devourer_fang', 'echo_mirror')))
js(D + f'{ID}/damage_type/starfire.json', {'message_id': 'startouched.starfire', 'exhaustion': 0, 'scaling': 'never'})
for t in ('bypasses_cooldown', 'no_knockback', 'bypasses_armor'): tag(f'minecraft/tags/damage_type/{t}', S + 'starfire')

# ---------------------------------------------------------------- the world
BELT = S + 'ship_belt'; END = S + 'ship_end'
def ship(n, biomes, **k): js(D + f'{ID}/worldgen/structure/{n}.json', {'type': S + 'ship', 'biomes': biomes, 'spawn_overrides': {c: {'bounding_box': 'full', 'spawns': []} for c in ('monster',)}, 'step': 'top_layer_modification', 'terrain_adaptation': 'none', **k})
tag(f'{ID}/tags/worldgen/biome/has_ship_belt', *(may('ironstar:' + b) for b in ('shattered_belt', 'lost_meadow', 'lost_depths', 'lost_nether', 'lost_end'))); tag(f'{ID}/tags/worldgen/biome/has_ship_end', '#minecraft:is_end'); ship('ship_belt', '#startouched:has_ship_belt', height=204, in_belt=True); ship('ship_end', '#startouched:has_ship_end', height=190, in_belt=False, away_from_middle=1100)
tag(f'{ID}/tags/worldgen/structure/ships', BELT, END)
for n, salt, sp in (('ship_belt', 516204377, 44), ('ship_end', 902113586, 48)): js(D + f'{ID}/worldgen/structure_set/{n}.json', {'structures': [{'structure': S + n, 'weight': 1}], 'placement': {'type': 'minecraft:random_spread', 'spacing': sp, 'separation': 22, 'salt': salt, **({'exclusion_zone': {'other_set': 'minecraft:end_cities', 'chunk_count': 7}} if n == 'ship_end' else {})}})

# ---------------------------------------------------------------- names, texts, advancements
import texts
L = texts.names(POW); parent = None
for n, (icon, frame, parent) in texts.ADV.items(): js(D + f'{ID}/advancement/{n}.json', {**({'parent': S + parent} if parent else {}), 'display': {'icon': {'id': icon}, 'title': {'translate': f'advancement.{ID}.{n}'}, 'description': {'translate': f'advancement.{ID}.{n}.text'}, 'frame': frame, **({} if parent else {'background': S + 'textures/block/inner_shell.png'})}, 'criteria': {'done': {'trigger': 'minecraft:impossible'}}})
import guide
guide.build(A, D, L); js(A + 'lang/en_us.json', L); print(len(L), 'names')
