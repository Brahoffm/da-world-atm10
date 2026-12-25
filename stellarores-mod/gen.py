"""Stellar Ores, an original mod of the Event Horizon pack. The pictures are drawn and the recipes are written by this script and ore_art.py; nothing is copied from another mod.
Draws every texture and writes every model, blockstate, name, recipe, loot table, tag and world generation file into src/main/resources.
usage: python gen.py   (from stellarores-mod; needs Pillow and numpy). The list of materials is read from Mat.java."""
import json, math, os, re, shutil
import numpy as np
from PIL import Image
ID = 'stellarores'; R = 'src/main/resources/'; A = R + f'assets/{ID}/'; D = R + 'data/'
for d in (A, D): shutil.rmtree(d, ignore_errors=True)
def js(path, o): os.makedirs(os.path.dirname(path), exist_ok=True); open(path, 'w', encoding='utf-8', newline='\n').write(json.dumps(o, indent=1, ensure_ascii=False) + '\n')
def tex(n, a, anim=None):
    p = A + f'textures/{n}.png'; os.makedirs(os.path.dirname(p), exist_ok=True); Image.fromarray(np.clip(a, 0, 255).astype('uint8'), 'RGBA').save(p, optimize=True)
    if anim: js(p + '.mcmeta', {'animation': anim})
MATS = {m[0].lower(): (m[1], m[2], int(m[3])) for m in re.findall(r'([A-Z]+)\(Kind\.(\w+), "(\w*)", (\d)\)', open('src/main/java/com/daworld/stellarores/Mat.java', encoding='utf-8').read())}
def of(*k): return [m for m, v in MATS.items() if v[0] in k]
METAL, GEM, MINERAL, ALLOY, PARTS = of('METAL'), of('GEM'), of('MINERAL'), of('ALLOY'), of('PARTS'); ROCKS = [('s', '', 'stone'), ('s', 'deepslate_', 'deepslate'), ('n', 'nether_', 'netherrack'), ('e', 'end_', 'end_stone'), ('b', 'belt_', 'beltrock')]
ORES = {m: [(p + m + '_ore', r) for c, p, r in ROCKS if c in MATS[m][1]] for m in METAL + GEM + MINERAL}

# ================================================================ drawing
COL = dict(aluminum=(196, 210, 224), iridium=(222, 178, 246), lead=(104, 102, 148), nickel=(208, 196, 142), osmium=(132, 172, 220), platinum=(158, 226, 238), silver=(212, 222, 244), tin=(178, 204, 200), uranium=(112, 204, 74), zinc=(152, 194, 160),
 cinnabar=(214, 62, 44), fluorite=(150, 112, 236), peridot=(152, 214, 62), ruby=(232, 44, 84), sapphire=(56, 104, 236), salt=(244, 226, 226), sulfur=(244, 218, 66),
 brass=(236, 186, 74), bronze=(204, 124, 58), constantan=(214, 138, 108), electrum=(250, 226, 112), enderium=(34, 134, 128), invar=(174, 184, 166), lumium=(255, 232, 150), signalum=(240, 98, 40), steel=(106, 114, 132),
 iron=(214, 206, 200), gold=(252, 206, 60), copper=(226, 126, 84), netherite=(92, 80, 86), diamond=(98, 230, 226))
def pal(c):
    c = np.array(c, float); night = np.array((22, 16, 48.)); white = np.array((255, 255, 250.))
    return [c * .16 + night * .7, c * .45 + night * .4, c * .78 + night * .1, c, c * .5 + white * .5]
def ramp(c, v): p = np.array(pal(c)); v = np.clip(np.asarray(v, float), 0, 1) * 4; i = np.minimum(v.astype(int), 3); f = (v - i)[..., None]; return p[i] * (1 - f) + p[i + 1] * f
def seed(*k):
    h = 2166136261
    for ch in ' '.join(map(str, k)).encode(): h = (h ^ ch) * 16777619 & 0xFFFFFFFF
    return np.random.RandomState(h % 2**31)
Y, X = np.mgrid[0:16, 0:16]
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
def star(cx, cy, r): u, v = np.abs(X + .5 - cx), np.abs(Y + .5 - cy); return np.sqrt(u) + np.sqrt(v) <= math.sqrt(r)
def put(a, m, c, v, rim=.18):
    """a shape with light from the top left and a dark edge"""
    v = np.broadcast_to(np.asarray(v, float), (16, 16)).copy(); q = np.pad(m, 1)
    v[m & ~q[:-2, 1:-1]] += rim; v[m & ~q[1:-1, :-2]] += rim * .6; v[m & ~q[2:, 1:-1]] -= rim * 1.4; v[m & ~q[1:-1, 2:]] -= rim * 1.2
    a[m, :3] = ramp(c, v)[m]; a[m, 3] = 255; return a
def new(): return np.zeros((16, 16, 4))
def dot(a, x, y, c, k=1.): a[y, x] = (*(np.array(c, float) * (1 - k) + 255 * k), 255)

# the ores are in ore_art.py: a drawing for each
import sys; sys.path.insert(0, '.'); import ore_art
for m in ORES: v, g = ore_art.ore(m, COL[m]); [tex(f'block/{m}_in_{k}', ore_art.inrock(v, k)) for k in {k for _, k in ORES[m]}]; tex(f'block/{m}_glint', g, {'frametime': 2})

def block(m, raw=False):
    r = seed('block', m, raw); c = COL[m]
    if raw:
        v = .5 + (r.rand(16, 16) - .5) * .16; pts = r.rand(9, 2) * 16; d = np.stack([np.hypot((X - x + 8) % 16 - 8, (Y - y + 8) % 16 - 8) for x, y in pts]); near = np.sort(d, 0); v += (np.argmin(d, 0) % 4 - 1.5) * .09; v[near[1] - near[0] < 1.1] -= .28
    else:
        v = .56 + (r.rand(16, 16) - .5) * .05 - (X + Y - 15) * .008; v[0] += .2; v[:, 0] += .14; v[15] -= .26; v[:, 15] -= .2; f = (X == 2) | (X == 13) | (Y == 2) | (Y == 13); f &= (X >= 2) & (X <= 13) & (Y >= 2) & (Y <= 13); v[f] -= .16; g = np.roll(f, (1, 1), (0, 1)) & ~f; v[g & (X < 13) & (Y < 13)] += .1
        s = star(8, 8, 8.5); v[s] = .86; v[np.roll(s, (1, 1), (0, 1)) & ~s] -= .22
    a = new(); a[..., :3] = ramp(c, v); a[..., 3] = 255; return a
def gemblock(m):
    c = COL[m]; r = seed('gb', m); v = .5 + (((X // 4 + Y // 4) % 2) - .5) * .12 + (r.rand(16, 16) - .5) * .08; u = np.abs(X - 7.5) + np.abs(Y - 7.5); v += (np.where(u < 4, .24, 0) + np.where((u >= 7) & (u < 8.2), -.2, 0) + np.where((X - 7.5 + Y - 7.5 < 0) & (u < 8), .1, 0)); v[0] += .18; v[:, 0] += .12; v[15] -= .2; v[:, 15] -= .16
    a = new(); a[..., :3] = ramp(c, v); a[..., 3] = 255; return a
def raw(m): return ore_art.raw(m, COL[m])
def ingot(m):
    a = new(); c = COL[m]; put(a, poly((1, 11), (4, 6), (15, 6), (12, 11), (12, 14), (1, 14)), c, .4); put(a, poly((1, 11), (4, 6), (15, 6), (12, 11)), c, .7 - (Y - 8) * .02, .14); put(a, poly((12, 11), (15, 6), (15, 9), (12, 14)), c, .26, .06)
    for x, y, k in ((8, 8, .9), (7, 8, .35), (9, 8, .35), (8, 7, .35), (8, 9, .35)): dot(a, x, y, c, k)
    return a
def nugget(m): a = put(new(), star(8, 8.5, 6.4) | disc(8, 8.5, 2.9), COL[m], .62 - (X + Y - 16) * .04); dot(a, 7, 7, COL[m], .8); return a
# a low round heap, as the game draws its own dusts; the same as in links-mod/parts.py. 1 is the darkest shade and 5 the lightest
HEAP = '................ ................ ................ ......444....... ....4543343..... ...454344332.... ..34443533232... ..453434432321.. .3443243343221.. .44343432332121. .34234323223211. ..233432322121.. ...2232212211... .....212111..... ................ ................'.split()
def dust(m):
    r = seed('dust', m); a = new(); flip = r.rand() < .5
    for y, row in enumerate(HEAP):
        for x, ch in enumerate(row[::-1] if flip else row):
            if ch != '.': a[y, x] = (*ramp(COL[m], min(1, max(0, (int(ch) - 1) / 4 * .86 + .07 + (r.rand() - .5) * .3))), 255)
    return a
def plate(m):
    a = put(new(), poly((4, 1), (12, 1), (15, 4), (15, 12), (12, 15), (4, 15), (1, 12), (1, 4)), COL[m], .58 - (X + Y - 15) * .012, .2); s = star(8, 8, 7.6); sh = np.roll(s, (1, 1), (0, 1)) & ~s; a[sh, :3] = ramp(COL[m], .34); a[s, :3] = ramp(COL[m], .84)
    for x, y in ((3, 3), (12, 3), (3, 12), (12, 12)): a[y, x, :3] = ramp(COL[m], .2)
    return a
def rod(m): c = COL[m]; a = put(new(), bar(3.5, 12.5, 12.5, 3.5, 1.3), c, .52); put(a, disc(3.5, 12.5, 2.1), c, .62); put(a, disc(12.5, 3.5, 2.1), c, .78); dot(a, 12, 3, c, .8); return a
def gear(m):
    g = disc(8, 8, 5)
    for k in range(8): t = k * math.pi / 4; g |= bar(8, 8, 8 + 6.3 * math.cos(t), 8 + 6.3 * math.sin(t), 1.15)
    return put(new(), g & ~star(8, 8, 5) & ~disc(8, 8, 1.6), COL[m], .6 - (X + Y - 16) * .016)
def gem(m):
    c = COL[m]; k = GEM.index(m) if m in GEM else 0
    out = [((8, 1), (12, 5), (12, 11), (8, 15), (4, 11), (4, 5)), ((8, 1), (15, 8), (8, 15), (1, 8)), ((5, 2), (11, 2), (14, 5), (14, 11), (11, 14), (5, 14), (2, 11), (2, 5)), ((4, 3), (12, 3), (15, 7), (8, 15), (1, 7)), ((8, 1), (14, 4), (14, 12), (8, 15), (2, 12), (2, 4))][k]
    a = put(new(), poly(*out), c, .5 + (X - Y) * .01, .24); mid = tuple((8 + (x - 8) * .5, 8 + (y - 8) * .5) for x, y in out); q = poly(*mid); a[q, :3] = ramp(c, .74 - (X + Y - 16) * .03)[q]; dot(a, 6, 6, c, .85); dot(a, 7, 5, c, .5); return a
def lump(m): return ore_art.raw(m, COL[m])
FORMS = {'ingot': ingot, 'nugget': nugget, 'dust': dust, 'plate': plate, 'gear': gear, 'rod': rod}
def forms(m): k = MATS[m][0]; return ['ingot', 'nugget', 'dust', 'plate', 'gear', 'rod'] if k in ('METAL', 'ALLOY') else ['nugget', 'dust', 'plate', 'gear', 'rod'] if m in ('copper', 'netherite') else ['dust', 'plate', 'gear', 'rod'] if k == 'PARTS' else ['dust'] if k in ('GEM', 'DUST') else []
ITEMS, CUBES = ['star_hammer'], ['meteorite', 'star_heart']
for m in MATS:
    for f in forms(m): tex(f'item/{m}_{f}', FORMS[f](m)); ITEMS.append(f'{m}_{f}')
    if m in METAL: tex(f'item/raw_{m}', raw(m)); ITEMS.append('raw_' + m); tex(f'block/raw_{m}_block', block(m, True)); CUBES.append(f'raw_{m}_block')
    if m in METAL + ALLOY: tex(f'block/{m}_block', block(m)); CUBES.append(m + '_block')
    if m in GEM + MINERAL: tex(f'item/{m}', gem(m) if m in GEM else lump(m)); ITEMS.append(m); tex(f'block/{m}_block', gemblock(m)); CUBES.append(m + '_block')
# hammer, meteorite, star heart
a = put(new(), bar(2.5, 13.5, 10, 6, 1.1), (134, 92, 58), .5); put(a, poly((6, 3), (9, 0), (16, 7), (13, 10)), COL['steel'], .55); put(a, star(11, 5, 5.5), COL['electrum'], .8, .05); tex('item/star_hammer', a)
r = seed('met'); n = r.rand(16, 16); v = .3 + (n - .5) * .2
for _ in range(7): x, y, k = r.randint(16), r.randint(16), 1.2 + r.rand() * 1.4; d = np.hypot((X - x + 8) % 16 - 8, (Y - y + 8) % 16 - 8); v[d < k] -= .15; v[(d >= k) & (d < k + 1) & (Y > y)] += .12
a = new(); a[..., :3] = ramp((112, 98, 112), v); a[..., 3] = 255; [a.__setitem__((int(y), int(x)), (*c, 255)) for x, y, c in ((3, 4, (255, 170, 90)), (12, 9, (255, 140, 70)), (7, 13, (255, 190, 120)))]; tex('block/meteorite', a)
fr = []
for t in range(16):
    d = np.hypot(X - 7.5, Y - 7.5); ang = np.arctan2(Y - 7.5, X - 7.5); v = .95 - d * .055 + .1 * np.sin(ang * 4 + t * math.pi / 8 + d * .7); b = new(); b[..., :3] = ramp((255, 206, 110), v); b[..., 3] = 255; s = star(8, 8, 6 + 1.6 * math.sin(t * math.pi / 8)); b[s, :3] = (255, 255, 248); fr.append(b)
tex('block/star_heart', np.concatenate(fr), {'frametime': 3, 'interpolate': True})

# ================================================================ models
def b(n): return f'{ID}:block/{n}'
def cube(t, bright=False, faces='north south east west up down'): return {'from': [0, 0, 0], 'to': [16, 16, 16], **({'neoforge_data': {'block_light': 15, 'sky_light': 15}, 'shade': False} if bright else {}), 'faces': {f: {'texture': t if t != '#rock' or f not in ('up', 'down') else '#top', 'cullface': f} for f in faces.split()}}
def simple(n): js(A + f'blockstates/{n}.json', {'variants': {'': {'model': b(n)}}}); js(A + f'models/item/{n}.json', {'parent': b(n)})
js(A + 'models/block/ore.json', {'parent': 'minecraft:block/block', 'render_type': 'minecraft:cutout', 'elements': [cube('#rock'), cube('#vein'), cube('#glint', True)]})
# the rock is the game's own texture, so a resource pack changes it too; beltrock is drawn here, the same way IronStar draws it
def beltrock():
    def ns(k, *s):
        r = seed('n', *s).rand(k, k); x = np.arange(16) * k / 16; i = x.astype(int); f = x - i; f = f * f * (3 - 2 * f); j = (i + 1) % k; p = r[i][:, i] * (1 - f) + r[i][:, j] * f; q = r[j][:, i] * (1 - f) + r[j][:, j] * f; return p * (1 - f[:, None]) + q * f[:, None]
    return Image.open('../ironstar-mod/src/main/resources/assets/ironstar/textures/block/beltrock.png').convert('RGBA')
os.makedirs(A + 'textures/block', exist_ok=True); beltrock().save(A + 'textures/block/beltrock.png')
ROCK = {'stone': ('minecraft:block/stone',) * 2, 'deepslate': ('minecraft:block/deepslate', 'minecraft:block/deepslate_top'), 'netherrack': ('minecraft:block/netherrack',) * 2, 'end_stone': ('minecraft:block/end_stone',) * 2, 'beltrock': (b('beltrock'),) * 2}
for m, l in ORES.items():
    for n, k in l: js(A + f'models/block/{n}.json', {'parent': b('ore'), 'textures': {'particle': ROCK[k][0], 'rock': ROCK[k][0], 'top': ROCK[k][1], 'vein': b(f'{m}_in_{k}'), 'glint': b(m + '_glint')}}); simple(n)
for n in CUBES: js(A + f'models/block/{n}.json', {'parent': 'minecraft:block/cube_all', 'textures': {'all': b(n)}}); simple(n)
js(A + 'models/block/star_heart.json', {'parent': 'minecraft:block/block', 'textures': {'particle': b('star_heart'), 'all': b('star_heart')}, 'elements': [cube('#all', True)]})
for n in ITEMS: js(A + f'models/item/{n}.json', {'parent': 'minecraft:item/handheld' if n == 'star_hammer' else 'minecraft:item/generated', 'textures': {'layer0': f'{ID}:item/{n}'}})

# ================================================================ names
def cap(s): return s.replace('_', ' ').title()
L = {'itemGroup.stellarores': 'Stellar Ores', f'item.{ID}.star_hammer': 'Star Hammer', f'block.{ID}.star_heart': 'Star Heart', f'block.{ID}.meteorite': 'Meteorite'}
for m, l in ORES.items():
    for n, k in l: L[f'block.{ID}.{n}'] = cap(n)
for n in CUBES[2:]: L[f'block.{ID}.{n}'] = ('Block of Raw ' + cap(n[4:-6])) if n.startswith('raw_') else 'Block of ' + cap(n[:-6])
for n in ITEMS[1:]: L[f'item.{ID}.{n}'] = cap(n)
js(A + 'lang/en_us.json', L)

# ================================================================ tags
TG = {}
def tag(where, name, *v): [TG.setdefault((where, name), []).append(x) for x in v]
def both(name, *v): tag('item', name, *v); tag('block', name, *v)
def I(n): return f'{ID}:{n}'
GROUND = {'stone': 'stone', 'deepslate': 'deepslate', 'netherrack': 'netherrack', 'end_stone': 'end_stone'}
for m, l in ORES.items():
    both('c:ores', f'#c:ores/{m}'); both(f'c:ores/{m}', *[I(n) for n, _ in l])
    for n, k in l:
        if k in GROUND: both(f'c:ores_in_ground/{k}', I(n))
        tag('block', 'minecraft:mineable/pickaxe', I(n)); t = 2 if k == 'beltrock' or MATS[m][2] == 2 else MATS[m][2]; tag('block', f'minecraft:needs_{["stone", "iron", "diamond"][t]}_tool', I(n))
for m in MATS:
    for f in forms(m): tag('item', f'c:{f}s', f'#c:{f}s/{m}'); tag('item', f'c:{f}s/{m}', I(f'{m}_{f}'))
    if m in METAL: tag('item', 'c:raw_materials', f'#c:raw_materials/{m}'); tag('item', f'c:raw_materials/{m}', I('raw_' + m)); both('c:storage_blocks', f'#c:storage_blocks/raw_{m}'); both(f'c:storage_blocks/raw_{m}', I(f'raw_{m}_block'))
    if m in METAL + ALLOY + GEM + MINERAL: both('c:storage_blocks', f'#c:storage_blocks/{m}'); both(f'c:storage_blocks/{m}', I(m + '_block'))
    if m in GEM: tag('item', 'c:gems', f'#c:gems/{m}'); tag('item', f'c:gems/{m}', I(m))
    if m in MINERAL: tag('item', 'c:dusts', f'#c:dusts/{m}'); tag('item', f'c:dusts/{m}', I(m))
tag('item', 'c:items/salt', I('salt')); tag('item', 'c:tools/hammer', I('star_hammer')); tag('item', I('hammers'), I('star_hammer'), {'id': '#c:tools/hammer', 'required': False})
for n in CUBES: tag('block', 'minecraft:mineable/pickaxe', I(n)); tag('block', f'minecraft:needs_{"diamond" if n == "star_heart" else "stone"}_tool', I(n))
tag('block', 'minecraft:beacon_base_blocks', *[I(m + '_block') for m in METAL + ALLOY]); tag('item', 'minecraft:beacon_payment_items', *[I(m + '_ingot') for m in METAL + ALLOY])
tag('block', I('belt_ground'), {'id': 'ironstar:beltrock', 'required': False}); TG['worldgen/biome', I('belt')] = [{'id': 'ironstar:shattered_belt', 'required': False}]
for w in ('meadow', 'depths', 'nether', 'end'): TG['worldgen/biome', I('lost_' + w)] = [{'id': 'ironstar:lost_' + w, 'required': False}]
TG['worldgen/biome', I('fallen_stars')] = ['#minecraft:is_overworld']
for (w, n), v in TG.items(): ns, p = n.split(':'); js(D + f'{ns}/tags/{w}/{p}.json', {'values': list({json.dumps(x): x for x in v}.values())})

# ================================================================ loot
SILK = {'condition': 'minecraft:match_tool', 'predicate': {'predicates': {'minecraft:enchantments': [{'enchantments': 'minecraft:silk_touch', 'levels': {'min': 1}}]}}}
def loot(n, pools): js(D + f'{ID}/loot_table/blocks/{n}.json', {'type': 'minecraft:block', 'pools': pools, 'random_sequence': I('blocks/' + n)})
def self_(n): return [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': I(n)}], 'conditions': [{'condition': 'minecraft:survives_explosion'}]}]
RICH = {'stone': (1, 1), 'deepslate': (1, 1), 'netherrack': (1, 2), 'end_stone': (1, 2), 'beltrock': (2, 3)}
def rolls(lo, hi): return lo if lo == hi else {'type': 'minecraft:uniform', 'min': lo, 'max': hi}
for m, l in ORES.items():
    for n, k in l:
        lo, hi = RICH[k]; lo, hi = (lo, hi) if m in METAL + ['ruby', 'sapphire', 'peridot'] else (lo + 1, hi + 2)
        loot(n, [{'rolls': 1, 'entries': [{'type': 'minecraft:alternatives', 'children': [{'type': 'minecraft:item', 'name': I(n), 'conditions': [SILK]},
            {'type': 'minecraft:item', 'name': I('raw_' + m if m in METAL else m), 'functions': [{'function': 'minecraft:set_count', 'count': rolls(lo, hi)}, {'function': 'minecraft:apply_bonus', 'enchantment': 'minecraft:fortune', 'formula': 'minecraft:ore_drops'}, {'function': 'minecraft:explosion_decay'}]}]}]}])
for n in CUBES:
    if n != 'star_heart': loot(n, self_(n))
NOT = {'condition': 'minecraft:inverted', 'term': SILK}
loot('star_heart', [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': I('star_heart')}], 'conditions': [SILK]}] + [{'rolls': 1, 'conditions': [NOT], 'entries': [{'type': 'minecraft:item', 'name': I(x), 'functions': [{'function': 'minecraft:set_count', 'count': rolls(*c)}]}]} for x, c in (('raw_platinum', (2, 4)), ('raw_iridium', (1, 3)))])

# ================================================================ recipes
def rec(n, o, mod=None): p = D + f'{ID}/recipe/{n}.json'; assert not os.path.exists(p), n; js(p, {**({'neoforge:conditions': [{'type': 'neoforge:mod_loaded', 'modid': mod}]} if mod else {}), **o})
def it(n): return {'item': n if ':' in n else I(n)}
def tg(n): return {'tag': n if ':' in n else 'c:' + n}
def out(n, c=1): return {'id': n if ':' in n else I(n), 'count': c}
def shaped(n, pat, key, res, c=1): rec(n, {'type': 'minecraft:crafting_shaped', 'category': 'misc', 'pattern': pat, 'key': key, 'result': out(res, c)})
def shapeless(n, ing, res, c=1): rec(n, {'type': 'minecraft:crafting_shapeless', 'category': 'misc', 'ingredients': ing, 'result': out(res, c)})
def cook(n, ing, res, xp=.7, time=200):
    for k, t in (('smelting', time), ('blasting', time // 2)): rec(f'{k}/{n}', {'type': f'minecraft:{k}', 'category': 'misc', 'ingredient': ing, 'result': out(res), 'experience': xp, 'cookingtime': t})
def pack(big, small): shaped(f'{big}', ['###'] * 3, {'#': it(small)}, big); shapeless(f'{small}_from_{big}', [it(big)], small, 9)
HAM = tg(I('hammers'))
shaped('star_hammer', ['###', '#/#', ' / '], {'#': tg('ingots/iron'), '/': tg('rods/wooden')}, 'star_hammer')
for m in METAL + ALLOY + PARTS:
    ing = tg('ingots/' + m); shapeless(f'{m}_plate', [HAM, ing, ing], m + '_plate'); shapeless(f'{m}_dust', [HAM, ing], m + '_dust'); shapeless(f'{m}_rod', [HAM, tg('plates/' + m)], m + '_rod', 2); shaped(f'{m}_gear', [' # ', '#o#', ' # '], {'#': ing, 'o': tg('nuggets/iron')}, m + '_gear')
    got = m + '_ingot' if m not in PARTS else f'minecraft:{m}_ingot'; cook(f'{m}_ingot_from_dust', tg('dusts/' + m), got, .3)
    if m not in PARTS: pack(m + '_ingot', m + '_nugget'); pack(m + '_block', m + '_ingot')
    if m in ('copper', 'netherite'): shaped(m + '_ingot_from_nuggets', ['###'] * 3, {'#': tg('nuggets/' + m)}, f'minecraft:{m}_ingot'); shapeless(m + '_nugget', [it(f'minecraft:{m}_ingot')], m + '_nugget', 9)  # the game has none of its own
    if m in METAL: cook(f'{m}_ingot_from_raw', it('raw_' + m), got); cook(f'{m}_ingot_from_ore', [it(n) for n, _ in ORES[m]], got); pack(f'raw_{m}_block', 'raw_' + m)
for m in GEM + MINERAL: cook(m + '_from_ore', [it(n) for n, _ in ORES[m]], m); pack(m + '_block', m)
for m in GEM + ['diamond']: shapeless(m + '_dust', [HAM, tg('gems/' + m)], m + '_dust')
# alloys by hand, from dusts. The Alloy Fuser and other machines do it from ingots
def du(m, n=1): return [tg('dusts/' + m)] * n
MIX = {'brass': (du('copper') + du('zinc'), 2), 'bronze': (du('copper', 3) + du('tin'), 4), 'constantan': (du('copper') + du('nickel'), 2), 'electrum': (du('gold') + du('silver'), 2), 'invar': (du('iron', 2) + du('nickel'), 3),
 'enderium': (du('lead', 3) + du('platinum') + [tg('ender_pearls')] * 4, 4), 'lumium': (du('tin', 3) + du('silver') + [tg('dusts/glowstone')] * 4, 4), 'signalum': (du('copper', 3) + du('silver') + [tg('dusts/redstone')] * 4, 4)}
for m, (i, c) in MIX.items(): shapeless(m + '_dust_from_mixing', i, m + '_dust', c)
rec('blasting/steel_ingot', {'type': 'minecraft:blasting', 'category': 'misc', 'ingredient': it('steel_blend') if False else tg('dusts/steel'), 'result': out('steel_ingot'), 'experience': .3, 'cookingtime': 100}) if False else None
shapeless('steel_dust_from_mixing', du('iron') + [{'tag': 'minecraft:coals'}] * 4, 'steel_dust')

# --- machines of other mods: only what they do not bring for these materials themselves
def T_(k, n=1): return {'count': n, 'tag': 'c:' + k}
for m in ('iridium', 'nickel', 'platinum', 'zinc'):
    rec(f'compat/mekanism/{m}_dust_from_ore', {'type': 'mekanism:enriching', 'input': T_('ores/' + m), 'output': out(m + '_dust', 2)}, 'mekanism'); rec(f'compat/mekanism/{m}_dust_from_raw', {'type': 'mekanism:enriching', 'input': T_('raw_materials/' + m, 3), 'output': out(m + '_dust', 4)}, 'mekanism')
    rec(f'compat/mekanism/{m}_dust_from_raw_block', {'type': 'mekanism:enriching', 'input': T_('storage_blocks/raw_' + m), 'output': out(m + '_dust', 12)}, 'mekanism')
for m in ('iridium', 'nickel', 'platinum', 'zinc', 'brass', 'constantan', 'electrum', 'invar', 'enderium', 'lumium', 'signalum'): rec(f'compat/mekanism/{m}_dust', {'type': 'mekanism:crushing', 'input': T_('ingots/' + m), 'output': out(m + '_dust')}, 'mekanism')
for m, n in (('salt', 6), ('sulfur', 6), ('cinnabar', 4), ('ruby', 2), ('sapphire', 2), ('peridot', 2)): rec(f'compat/mekanism/{m}_from_ore', {'type': 'mekanism:enriching', 'input': T_('ores/' + m), 'output': out(m, n)}, 'mekanism')
for m in ('cinnabar', 'ruby', 'sapphire', 'peridot'): rec(f'compat/mekanism/{m}_dust', {'type': 'mekanism:crushing', 'input': T_('gems/' + m), 'output': out(m + '_dust')}, 'mekanism')
def ie(n, o): rec('compat/immersiveengineering/' + n, o, 'immersiveengineering')
def many(k, n): return tg(k) if n == 1 else {'basePredicate': tg(k), 'count': n}
for m in ('iridium', 'enderium', 'lumium', 'signalum'):
    ie(m + '_dust', {'type': 'immersiveengineering:crusher', 'energy': 3000, 'input': tg('ingots/' + m), 'result': tg('dusts/' + m)}); ie(m + '_ingot', {'type': 'immersiveengineering:arc_furnace', 'additives': [], 'energy': 51200, 'input': tg('dusts/' + m), 'results': [tg('ingots/' + m)], 'time': 100})
    for f, i, o in (('plate', 1, 1), ('gear', 4, 1), ('rod', 1, 2)): ie(f'{m}_{f}', {'type': 'immersiveengineering:metal_press', 'energy': 2400, 'input': many('ingots/' + m, i), 'mold': 'immersiveengineering:mold_' + f, 'result': many(f'{f}s/{m}', o)})
ie('iridium_dust_from_ore', {'type': 'immersiveengineering:crusher', 'energy': 6000, 'input': tg('ores/iridium'), 'result': many('dusts/iridium', 2)}); ie('iridium_dust_from_raw', {'type': 'immersiveengineering:crusher', 'energy': 6000, 'input': tg('raw_materials/iridium'), 'result': tg('dusts/iridium'), 'secondaries': [{'chance': .33333334, 'output': tg('dusts/iridium')}]})
ie('iridium_ingot_from_ore', {'type': 'immersiveengineering:arc_furnace', 'additives': [], 'energy': 102400, 'input': tg('ores/iridium'), 'results': [many('ingots/iridium', 2)], 'slag': tg('slag'), 'time': 200}); ie('iridium_ingot_from_raw', {'type': 'immersiveengineering:arc_furnace', 'additives': [], 'energy': 25600, 'input': tg('raw_materials/iridium'), 'results': [tg('ingots/iridium')], 'secondaries': [{'chance': .5, 'output': tg('ingots/iridium')}], 'time': 100})
for m, n in (('salt', 4), ('sulfur', 4), ('cinnabar', 3), ('ruby', 2), ('sapphire', 2), ('peridot', 2)): ie(m + '_from_ore', {'type': 'immersiveengineering:crusher', 'energy': 6000, 'input': tg('ores/' + m), 'result': {'item': I(m), 'count': n} if False else {'basePredicate': it(m), 'count': n}})
def cr(n, o): rec('compat/create/' + n, o, 'create')
for m in ('iridium', 'osmium', 'platinum', 'tin', 'bronze', 'invar', 'enderium', 'lumium', 'signalum'): cr(m + '_plate', {'type': 'create:pressing', 'ingredients': [tg('ingots/' + m)], 'results': [out(m + '_plate')]})
for m in METAL:
    if m in ('iridium', 'zinc'): continue
    c = it('create:crushed_raw_' + m); cr(m + '_washing', {'type': 'create:splashing', 'ingredients': [c], 'results': [out(m + '_nugget', 9)]})
    for k, t in (('smelting', 200), ('blasting', 100)): cr(f'{m}_{k}', {'type': f'minecraft:{k}', 'category': 'misc', 'ingredient': c, 'result': out(m + '_ingot'), 'experience': .1, 'cookingtime': t})
XP = {'id': 'create:experience_nugget', 'chance': .75}
cr('iridium_crushing', {'type': 'create:crushing', 'ingredients': [tg('ores/iridium')], 'processing_time': 400, 'results': [out('raw_iridium'), {**out('raw_iridium'), 'chance': .75}, XP]}); cr('zinc_crushing', {'type': 'create:crushing', 'ingredients': [[it(n) for n, _ in ORES['zinc']]], 'processing_time': 350, 'results': [out('create:crushed_raw_zinc'), {**out('create:crushed_raw_zinc'), 'chance': .75}, XP]})
for m, n in (('salt', 4), ('sulfur', 4), ('fluorite', 4), ('cinnabar', 3), ('ruby', 1), ('sapphire', 1), ('peridot', 1)): cr(m + '_crushing', {'type': 'create:crushing', 'ingredients': [[it(o) for o, _ in ORES[m]]], 'processing_time': 350, 'results': [out(m, n), {**out(m), 'chance': .75}, XP]})
def eio(n, o): rec('compat/enderio/' + n, {'type': 'enderio:sag_milling', 'energy': 2400, **o}, 'enderio')
def eo(n, k=1, ch=None): return {**({'chance': ch} if ch else {}), 'item': out(n, k)}
for m in ('iridium', 'nickel', 'platinum', 'silver', 'zinc'):
    eio(m + '_ore', {'input': tg('ores/' + m), 'outputs': [eo('raw_' + m), eo('raw_' + m, 1, .33), eo('minecraft:cobblestone', 1, .15)]}); eio('raw_' + m, {'input': tg('raw_materials/' + m), 'outputs': [eo(m + '_dust'), eo(m + '_dust', 1, .8)]})
for m in ('iridium', 'nickel', 'platinum', 'silver', 'zinc') + tuple(x for x in ALLOY): eio(m, {'bonus': 'none', 'input': tg('ingots/' + m), 'outputs': [eo(m + '_dust')]})
for m in GEM + MINERAL: eio(m + '_ore', {'input': tg('ores/' + m), 'outputs': [eo(m, 3 if m in MINERAL + ['cinnabar', 'fluorite'] else 1), eo(m, 1, .5), eo('minecraft:cobblestone', 1, .15)]})
def mi(n, i, o): rec('compat/modern_industrialization/' + n, {'type': 'modern_industrialization:macerator', 'duration': 200, 'eu': 2, 'item_inputs': [{'amount': 1, 'tag': 'c:' + i}], 'item_outputs': o}, 'modern_industrialization')
for m in ('aluminum', 'silver'): mi(m + '_ore', 'ores/' + m, [{'amount': 3, 'item': I('raw_' + m)}])
for m in ('aluminum', 'platinum'): mi('raw_' + m, 'raw_materials/' + m, [{'amount': 1, 'item': I(m + '_dust')}, {'amount': 1, 'item': I(m + '_dust'), 'probability': .5}])
for m in GEM + ['sulfur']: mi(m + '_ore', 'ores/' + m, [{'amount': 4 if m in ('cinnabar', 'fluorite', 'sulfur') else 2, 'item': I(m)}])
for m in ('zinc', 'brass', 'constantan', 'enderium', 'lumium', 'signalum'): mi(m + '_ingot', 'ingots/' + m, [{'amount': 1, 'item': I(m + '_dust')}])
for k in ('pulverizer', 'grinder'):
    for m in ('iridium', 'uranium'): rec(f'compat/oritech/{k}_{m}_ore', {'type': 'oritech:' + k, 'ingredients': [tg('ores/' + m)], 'results': [out('raw_' + m, 2)], **({'time': 150} if k == 'pulverizer' else {})}, 'oritech')
    rec(f'compat/oritech/{k}_raw_iridium', {'type': 'oritech:' + k, 'ingredients': [tg('raw_materials/iridium')], 'results': [out('iridium_dust', 2)], **({'time': 150} if k == 'pulverizer' else {})}, 'oritech')
PMW = 'productivemetalworks'
for m in METAL + ALLOY + PARTS:
    for f, mb in (('ingot', 90), ('nugget', 10), ('plate', 90), ('gear', 360), ('rod', 45)):
        if f in forms(m): rec(f'compat/{PMW}/{m}_{f}', {'type': PMW + ':item_casting', 'cast': it(f'{PMW}:{f}_cast'), 'consume_cast': False, 'fluid': {'amount': mb, 'tag': 'c:molten_' + m}, 'result': out(f'{m}_{f}')}, PMW)
    if m not in PARTS: rec(f'compat/{PMW}/{m}_block', {'type': PMW + ':block_casting', 'cast': [], 'consume_cast': False, 'fluid': {'amount': 810, 'tag': 'c:molten_' + m}, 'result': out(m + '_block')}, PMW)

# ================================================================ where the ores are
TARGET = {'stone': {'predicate_type': 'minecraft:tag_match', 'tag': 'minecraft:stone_ore_replaceables'}, 'deepslate': {'predicate_type': 'minecraft:tag_match', 'tag': 'minecraft:deepslate_ore_replaceables'}, 'netherrack': {'predicate_type': 'minecraft:tag_match', 'tag': 'minecraft:base_stone_nether'},
 'end_stone': {'predicate_type': 'minecraft:tag_match', 'tag': 'c:end_stones'}, 'beltrock': {'predicate_type': 'minecraft:tag_match', 'tag': I('belt_ground')}}
# per chunk: how many veins, how big, from where to where. Fewer but bigger away from home
OVER = dict(tin=(8, 9, -20, 112), zinc=(7, 9, -40, 90), aluminum=(7, 9, 0, 160), lead=(5, 8, -64, 40), nickel=(5, 8, -48, 56), silver=(4, 7, -64, 32), osmium=(5, 7, -64, 48), uranium=(3, 5, -64, 8), cinnabar=(3, 6, -32, 48), fluorite=(3, 7, -64, 32), peridot=(2, 4, -64, 24), ruby=(2, 4, -64, 16), sapphire=(2, 4, -64, 16), salt=(3, 10, 20, 90), sulfur=(4, 8, -64, 24))
NETHER = dict(tin=(6, 12), lead=(5, 12), nickel=(5, 12), uranium=(3, 8), cinnabar=(4, 9), ruby=(3, 6), sulfur=(7, 13)); END = dict(aluminum=(5, 13), zinc=(5, 13), silver=(4, 12), osmium=(4, 11), platinum=(2, 6), iridium=(1, 4), fluorite=(4, 10), peridot=(3, 7), sapphire=(3, 7)); BELT = dict(nickel=(20, 12), osmium=(26, 12), uranium=(14, 10), platinum=(30, 10), iridium=(18, 7))
ADD = {}
def place(where, m, n, size, lo, hi, shape, rocks, biomes):
    t = [{'target': TARGET[k], 'state': {'Name': I(o)}} for o, k in ORES[m] if k in rocks]; assert t, (where, m); i = f'{where}/{m}'
    js(D + f'{ID}/worldgen/configured_feature/{i}.json', {'type': 'minecraft:ore', 'config': {'size': size, 'discard_chance_on_air_exposure': 0, 'targets': t}})
    js(D + f'{ID}/worldgen/placed_feature/{i}.json', {'feature': I(i), 'placement': [{'type': 'minecraft:count', 'count': n}, {'type': 'minecraft:in_square'}, {'type': 'minecraft:height_range', 'height': {'type': 'minecraft:' + shape, 'min_inclusive': {'absolute': lo}, 'max_inclusive': {'absolute': hi}}}, {'type': 'minecraft:biome'}]})
    ADD.setdefault((where, biomes), []).append(I(i))
for m, v in OVER.items(): place('overworld', m, *v, 'trapezoid', ('stone', 'deepslate'), '#minecraft:is_overworld')
for m, v in NETHER.items(): place('nether', m, *v, 8, 118, 'uniform', ('netherrack',), '#minecraft:is_nether')
for m, v in END.items(): place('end', m, *v, 4, 72, 'uniform', ('end_stone',), '#minecraft:is_end')
for m, v in BELT.items(): place('belt', m, *v, 30, 165, 'uniform', ('beltrock',), '#' + I('belt'))
# IronStar's lost islands: pieces of other worlds that drift in the Belt, each with the ores of its world, and more of them than at home
LOST = {'lost_meadow': ('stone', dict(tin=(22, 10), zinc=(20, 10), aluminum=(20, 10), lead=(12, 8), nickel=(12, 8), silver=(8, 8), salt=(10, 11), peridot=(5, 5))),
 'lost_depths': ('deepslate', dict(lead=(14, 9), nickel=(14, 9), silver=(14, 8), osmium=(18, 8), uranium=(10, 7), cinnabar=(10, 7), fluorite=(10, 8), ruby=(7, 5), sapphire=(7, 5), sulfur=(12, 9))),
 'lost_nether': ('netherrack', dict(tin=(16, 12), lead=(14, 12), nickel=(14, 12), uranium=(8, 8), cinnabar=(12, 9), ruby=(8, 6), sulfur=(18, 13))),
 'lost_end': ('end_stone', dict(aluminum=(16, 13), zinc=(16, 13), silver=(12, 12), osmium=(14, 11), platinum=(10, 6), iridium=(5, 5), fluorite=(12, 10), peridot=(8, 7), sapphire=(8, 7)))}
for w, (rock, d) in LOST.items():
    for m, v in d.items(): place(w, m, round(v[0] * 1.6), v[1], 6, 166, 'uniform', (rock,), '#' + I(w))
for m, v in ORES.items():
    for k, d in (('s', OVER), ('n', NETHER), ('e', END), ('b', BELT)): assert (k in MATS[m][1]) == (m in d), (m, k)
for (w, bi), f in ADD.items(): js(D + f'{ID}/neoforge/biome_modifier/{w}.json', {'type': 'neoforge:add_features', 'biomes': bi, 'features': f, 'step': 'underground_ores'})
js(D + f'{ID}/worldgen/configured_feature/fallen_star.json', {'type': I('fallen_star'), 'config': {}})
js(D + f'{ID}/worldgen/placed_feature/fallen_star.json', {'feature': I('fallen_star'), 'placement': [{'type': 'minecraft:rarity_filter', 'chance': 260}, {'type': 'minecraft:in_square'}, {'type': 'minecraft:heightmap', 'heightmap': 'OCEAN_FLOOR_WG'}, {'type': 'minecraft:biome'}]})
js(D + f'{ID}/neoforge/biome_modifier/fallen_star.json', {'type': 'neoforge:add_features', 'biomes': '#' + I('fallen_stars'), 'features': I('fallen_star'), 'step': 'local_modifications'})
js(R + 'pack.mcmeta', {'pack': {'pack_format': 34, 'description': 'Stellar Ores'}}) if False else None
import guide; guide.guide(A, D, L, METAL, GEM, MINERAL, ALLOY, PARTS, MATS, ORES); js(A + 'lang/en_us.json', L)
os.makedirs(D + f'{ID}/structure', exist_ok=True); shutil.copy('dev/arena.nbt', D + f'{ID}/structure/arena.nbt')
print(len(ITEMS), 'items', len(CUBES) + sum(map(len, ORES.values())), 'blocks', sum(len(f) for _, _, f in os.walk(D + f'{ID}/recipe')), 'recipes')
