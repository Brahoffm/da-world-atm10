"""The earliest place each item of the next pack can come from, worked out from every recipe. Original work by Da World Inc.
usage: python reach.py <pack folder>   (needs where.json and dump.json, which PackCheck of stellarores-mod writes there)
Steps: 0 Overworld, 1 Nether, 2 End, 3 other dimensions, 4 only the Shattered Belt, - no way found."""
import json, sys, os, collections, heapq
P = sys.argv[1]; W = json.load(open(P + '/where.json', encoding='utf-8')); D = json.load(open(P + '/dump.json', encoding='utf-8'))
STEP = lambda d: 0 if d == 'minecraft:overworld' else 1 if d == 'minecraft:the_nether' else 2 if d == 'minecraft:the_end' else 4 if 'belt' in d else 3
OUT = ('result', 'results', 'output', 'outputs', 'item_output', 'itemoutput', 'item_outputs', 'primary', 'secondary', 'secondaries', 'main_output', 'secondary_output', 'byproducts', 'byproduct', 'output_item', 'itemoutputs', 'fluid_outputs', 'fluidoutputs', 'fluid_output', 'chemical_output', 'result_item', 'products', 'transform_to', 'slag', 'dust', 'drops')
SKIP = ('type', 'category', 'group', 'neoforge:conditions', 'conditions', 'components', 'show_notification')
tags = D['tags']; items = {i for v in tags.values() for i in v}
def outs(j, to):
    if isinstance(j, str): to.append(j)
    elif isinstance(j, list): [outs(x, to) for x in j]
    elif isinstance(j, dict):
        for k in ('id', 'item', 'tag', 'fluid', 'chemical', 'stack', 'result', 'output', 'ingredient', 'basePredicate', 'base_ingredient', 'value', 'block', 'itemStack', 'items'):
            if k in j: outs('#' + j[k] if k == 'tag' and isinstance(j[k], str) else j[k], to)
def ins(j, to):
    """each entry of `to` is one need: a list of things of which any one will do"""
    if isinstance(j, str):
        if ':' in j and ' ' not in j: to.append([j])
    elif isinstance(j, list):
        if j and all(isinstance(x, dict) and set(x) <= {'item', 'tag', 'type'} for x in j) and len(j) > 1 and LISTS: to.append([('#' + x['tag']) if 'tag' in x else x.get('item', '') for x in j])
        else: [ins(x, to) for x in j]
    elif isinstance(j, dict):
        for k, v in j.items():
            if k in SKIP: continue
            if k in ('tag', 'fluid_tag') and isinstance(v, str): to.append(['#' + v])
            else: ins(v, to)
SIDE = ('productivebees', 'mysticalagriculture', 'mysticalagradditions', 'mysticalcustomization', 'theurgy', 'replication', 'occultism', 'ironstar', 'starwrought', 'projecte', 'justdirethings', 'oritech:deep_drill', 'productivetrees')   # other ways to get ore, all of them later
rec = []; by = collections.defaultdict(list)
for rid, j in D['recipes'].items():
    if not isinstance(j, dict): continue
    o, i = [], []; typ = j.get('type', '')
    if typ.startswith(SIDE) or rid.startswith(('productivebees', 'theurgy', 'mysticalagriculture:seed', 'mysticalagriculture:essence')): continue
    for k, v in j.items():
        if k in SKIP: continue
        if k.lower() in OUT: outs(v, o)
        else:
            LISTS = k not in ('ingredients', 'inputs', 'item_inputs'); ins(v, i)
    o = [x for x in o if isinstance(x, str) and ':' in x]; i = [m for m in ([x for x in n if isinstance(x, str) and x] for n in i) if m]
    if o: rec.append((rid, typ, o, i))
made = {x for r in rec for x in r[2]} | {i for r in rec for x in r[2] if x[0] == '#' for i in tags.get(x[1:], ())}
step, why = {}, {}
for b in set(W['can']) | set(D['drops']) | set(W['met49']):
    ds = {STEP(d) for d in list(W['can'].get(b, {})) + list(W['met49'].get(b, {}))}
    for q in [b] + D['drops'].get(b, []):
        if ds and min(ds) < step.get(q, 9): step[q] = min(ds); why[q] = 'ore ' + b
ore_things = set(D['drops']) | {q for v in D['drops'].values() for q in v}
BASIC = ('minecraft:',)
HARD = ('c:ingots/', 'c:raw_materials/', 'c:dusts/', 'c:gems/', 'c:nuggets/', 'c:storage_blocks/', 'c:ores'); hard = {i for t, v in tags.items() if t.startswith(HARD) for i in v}
FOUND = {'ae2:ender_dust', 'immersiveengineering:dust_wood', 'irons_jewelry:moonstone', 'irons_jewelry:onyx', 'supplementaries:ash', 'enderio:powdered_obsidian', 'mekanism:salt'}   # made in the world or found in chests, not by a recipe
free = [i for i in items if i not in made and i not in step and i not in D['drops'] and (i not in hard or i in FOUND)]
for i in free: step[i] = 0; why[i] = 'no recipe'
for i in items:
    if i.startswith(BASIC) and i not in step and not any(w in i for w in ('netherite', 'elytra')): step[i] = 0; why[i] = 'game'
tagstep = {}
def tag_step(t):
    if t not in tags and 'molten' in t: return min((step.get(i, 9) for i in made if i.split(':')[1] == t.split('/')[-1].split(':')[-1] or i.split(':')[1] == 'molten_' + t.split('/')[-1]), default=9)   # a liquid metal
    return min((step.get(i, 9) for i in tags.get(t, ())), default=0 if t not in tags else 9)
cache = {}
def need(x):
    if x[0] == '#':
        if x not in cache: cache[x] = tag_step(x[1:])
        return cache[x]
    return step.get(x, 9 if x in items or x in made else 0)
changed = True; rounds = 0
while changed and rounds < 60:
    changed = False; rounds += 1; cache.clear()
    for rid, typ, o, i in rec:
        s = max((min((need(x) for x in n if x), default=0) for n in i), default=0)
        if s >= 9: continue
        for x in o:
            for q in (tags.get(x[1:], ()) if x[0] == '#' else (x,)):
                if s < step.get(q, 9): step[q] = s; why[q] = rid; changed = True
print(len(rec), 'recipes with a result,', len(items), 'items in tags,', rounds, 'rounds')
mat = lambda i: any(t.startswith(('c:ingots/', 'c:gems/', 'c:raw_materials/', 'c:dusts/')) for t in T[i]); T = collections.defaultdict(list)
for t, v in tags.items(): [T[i].append(t) for i in v]
uses = collections.Counter(); usesby = collections.defaultdict(set)
for rid, typ, o, i in rec:
    for n in i:
        for x in {q for y in n if y for q in (tags.get(y[1:], ()) if y[0] == '#' else (y,))}: uses[x] += 1; usesby[x].add(rid.split(':')[0])
def show(name, f, k=70):
    r = sorted((i for i in items if mat(i) and f(i)), key=lambda i: -uses[i]); print('\n##', name, len(r))
    for i in r[:k]: print(f'  {i}  used in {uses[i]} ({", ".join(sorted(usesby[i])[:4])})  {why.get(i, "")}')
show('no way found', lambda i: step.get(i, 9) >= 9 and uses[i] and i not in D['drops'], 120); show('only the Belt', lambda i: step.get(i) == 4); show('needs the End', lambda i: step.get(i) == 2, 60); show('needs another dimension', lambda i: step.get(i) == 3, 40)
show('no ore and no recipe, taken as found somewhere', lambda i: why.get(i) == 'no recipe', 90)
json.dump({'step': step, 'why': why}, open(P + '/reach.json', 'w'))
NAMES = ['', 'Nether', 'End', 'other dimension', 'the Belt', '', '', '', '', 'NO WAY']
print('\n## whole materials that are not from the Overworld'); seen = collections.defaultdict(dict)
for t in tags:
    for p in ('c:ingots/', 'c:gems/', 'c:raw_materials/', 'c:dusts/'):
        if t.startswith(p) and tag_step(t): seen[t[len(p):]][p[2:-1]] = tag_step(t)
for m, d in sorted(seen.items()):
    u = sum(uses[i] for p in d for i in tags[f'c:{p}/{m}'])
    if u: print('  ', m, {p: NAMES[s] for p, s in d.items()}, 'used', u)
def way(i, depth=0, done=()):
    if depth > 5 or i in done: return
    print('   ' + '  ' * depth + i, NAMES[step.get(i, 9)] or 'Overworld', '<-', why.get(i))
    for rid, typ, o, n in rec:
        if rid == why.get(i):
            for q in n[:5]:
                b = min(((need(x), x) for x in q), default=(0, ''))[1]
                if b[:1] == '#': b = min(tags.get(b[1:], [b]), key=lambda k: step.get(k, 9))
                if b in items or b in made: way(b, depth + 1, done + (i,))
for i in ('modern_industrialization:titanium_ingot', 'mysticalagriculture:soulium_dust', 'mysticalagriculture:soulium_ingot', 'stellarores:platinum_ingot', 'stellarores:iridium_ingot', 'modern_industrialization:tungsten_ingot'): print(); way(i)
print('\n## recipes that ask by name for a thing nobody can make'); c = collections.defaultdict(list)
OWN = ('ironstar:', 'starwrought:', 'eternal_starlight:', 'undergarden:', 'justdirethings:')
for rid, typ, o, i in rec:
    for n in i:
        if len(n) == 1 and n[0][0] != '#' and n[0] in hard and step.get(n[0], 9) >= 9 and n[0] not in D['drops'] and not n[0].startswith(OWN): c[n[0]].append(rid + ' -> ' + o[0])
for k, v in sorted(c.items(), key=lambda q: -len(q[1])): print('  ', k, len(v), v[:3])
