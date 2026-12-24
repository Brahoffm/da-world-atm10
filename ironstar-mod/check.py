"""Compares the code with every generated file: nothing registered without a model, name, loot table and texture, and nothing named in a file that doesn't exist.
usage: python check.py   (after gen.py)"""
import json, os, re, sys, zipfile, glob
R = 'src/main/resources/'; A = R + 'assets/ironstar/'; D = R + 'data/'; bad = []
src = open('src/main/java/com/daworld/ironstar/Reg.java', encoding='utf-8').read(); src3 = open('src/main/java/com/daworld/ironstar/Reg3.java', encoding='utf-8').read() + open('src/main/java/com/daworld/ironstar/Reg4.java', encoding='utf-8').read() + open('src/main/java/com/daworld/ironstar/Reg5.java', encoding='utf-8').read() + open('src/main/java/com/daworld/ironstar/Reg6.java', encoding='utf-8').read() + open('src/main/java/com/daworld/ironstar/Reg7.java', encoding='utf-8').read(); WK = list(json.load(open(R + 'works.json'))); java = '\n'.join(open(f, encoding='utf-8').read() for f in glob.glob('src/main/java/**/*.java', recursive=True))
jar = zipfile.ZipFile(next(p for p in sys.argv[1:] + [__import__('os').path.expanduser('~/.starbore-build/moddev/artifacts/neoforge-21.1.268-client-extra-aka-minecraft-resources.jar')] if os.path.exists(p))); van = set(jar.namelist())
# ---- what the code registers
M = re.search(r'METALS = \{(.*?)\}', src)[1].replace('"', '').split(', '); F = re.search(r'FORMS = \{(.*?)\}', src)[1].replace('"', '').split(', '); ST = re.findall(r'\{"(\w+)", "(\w+)"\}', re.search(r'STONES = \{(.*)\};', src)[1])
blocks = set(re.findall(r'(?:block|BLOCKS\.register)\("(\w+)"[,)]', src + src3)) | set(WK) | {w + '_shell' for w in WK} | {m + s for m in M for s in re.findall(r'block\(m \+ "(\w+)"', src)} | {b for b, _ in ST} | {p + r for _, r in ST for p in ('polished_', 'cracked_')} | {r + s for _, r in ST for s in ('_stairs', '_slab', '_wall')}
H5 = 'white orange yellow teal red dark steel'.split(); blocks |= {c + '_hull' + s for c in H5 for s in ('', '_stairs', '_slab')} | {c + '_truss' for c in ('steel', 'orange', 'yellow')}; NOLOOT5 = {'leviathan_port', 'leviathan_terminal', 'leviathan_socket', 'worldeater_port', 'worldeater_terminal', 'worldeater_socket', 'return_pad', 'faultbreaker_port', 'faultbreaker_terminal', 'faultbreaker_socket'}
liquids = set(re.findall(r'= (?:Reg\.)?liquid\("(\w+)", (?:Reg\.)?wet', src + src3)); noitem = NOLOOT5 | set(re.findall(r'BLOCKS\.register\("(\w+)"', src)) | set(WK) | {w + '_shell' for w in WK}; blocks |= liquids
items = (blocks - noitem - liquids) | set(re.findall(r'(?:item|ITEMS\.registerItem|ITEMS\.registerSimpleItem)\("(\w+)"', src + src3)) | {u + '_upgrade' for u in 'speed thrift yield reach heat silent overclock genesis'.split()} | ({f'{b}{t}_drill_head' for b in ('', 'saltsteel_', 'bellsteel_') for t in ('ferrotite', 'pressium', 'seep_diamond', 'shadesteel', 'abyssite', 'coreglass')}) | set('starter_rod dusk_rod tar_rod salt_rod chime_rod amber_rod tidal_rod core_rod fault_rod'.split()) | {'shadesteel_' + t for t in 'pickaxe axe shovel hoe sword'.split()} | {f'{s}_{p}' for s in ('sealed', 'ember', 'dive') for p in ('hood', 'jacket', 'trousers', 'boots')} | {f'{m}_{f}' for m in M for f in F} | {u + k for u in ('', 'used_') for k in 'sea_filter oil_cartridge power_fuse mud_cartridge grinding_wheel ration_crate sounding_tape'.split()} | {l + '_bucket' for l in liquids}
items.discard('used_'); items |= {u + k for k in 'air_canister coolant_pack sorting_screen crusher_jaw weld_rods signal_crystal core_filter water_sieve sand_binder burner_tip quake_roll valve_spring waking_salt light_prism'.split() for u in ('', 'used_')}
kinds = set(re.findall(r'(?:CRUCIBLE|BENCH|CRUSHER|KILN|GRINDER|WIRE|PRESS|WASHER|COMPRESSOR|SEPARATOR|STILL|SPIN|ARC|MELT|RODS)\("(\w+)"\)', java))
def ls(p): return {os.path.relpath(f, p).replace('\\', '/')[:-5] for f in glob.glob(p + '**/*.json', recursive=True)}
def same(a, b, what):
    for x in sorted(a - b): bad.append(f'{what}: {x} missing')
    for x in sorted(b - a): bad.append(f'{what}: {x} is extra')
same(blocks, ls(A + 'blockstates/'), 'blockstate'); same(items, ls(A + 'models/item/'), 'item model'); same(blocks - liquids - NOLOOT5 - {'hat_glow', 'rig_shell'} - {w + '_shell' for w in WK}, ls(D + 'ironstar/loot_table/blocks/'), 'loot')
lang = json.load(open(A + 'lang/en_us.json', encoding='utf-8'))
for b in blocks:
    if f'block.ironstar.{b}' not in lang: bad.append('name: block ' + b)
for i in items - blocks:
    if f'item.ironstar.{i}' not in lang and f'block.ironstar.{i}' not in lang: bad.append('name: item ' + i)
for k in set(re.findall(r'"(ironstar\.[a-z_.]+[a-z])"', java)): 
    if k not in lang and k != 'ironstar.showcase': bad.append('text: ' + k)
for k in set(re.findall(r'Ui\.tr\("([a-z_.]+[a-z])"', java)):
    if 'ironstar.' + k not in lang: bad.append('text: ironstar.' + k)
for s in re.search(r'enum Status \{(.*?)\}', java)[1].split(','):
    if f'ironstar.status.{s.strip().lower()}' not in lang: bad.append('text: status ' + s)
# ---- models and textures
used = set()
def there(kind, r):
    ns, p = r.split(':') if ':' in r else ('minecraft', r); ext = 'json' if kind == 'models' else 'png'
    return os.path.exists(f'{R}assets/{ns}/{kind}/{p}.{ext}') if ns == 'ironstar' else f'assets/{ns}/{kind}/{p}.{ext}' in van or p.startswith('builtin/')
def tex(o):
    """all texture keys a model ends up with"""
    t = {}
    if 'parent' in o and ':' in o['parent'] or 'parent' in o:
        ns, p = o['parent'].split(':') if ':' in o['parent'] else ('minecraft', o['parent'])
        q = f'{R}assets/{ns}/models/{p}.json'
        if ns == 'ironstar': t = tex(json.load(open(q))) if os.path.exists(q) else {}
        elif f'assets/minecraft/models/{p}.json' in van: t = tex(json.loads(jar.read(f'assets/minecraft/models/{p}.json')))
    t = dict(t); t.update(o.get('textures', {})); 
    if 'elements' in o: t['__faces'] = {f['texture'] for e in o['elements'] for f in e['faces'].values()}
    return t
for f in glob.glob(A + 'models/**/*.json', recursive=True):
    o = json.load(open(f)); n = os.path.basename(f)
    if 'parent' in o and not there('models', o['parent']): bad.append(f'{n}: parent {o["parent"]}')
    t = tex(o); 
    for k, v in t.items():
        if k == '__faces': continue
        if v[0] == '#':
            if v[1:] not in t: bad.append(f'{n}: {k} -> {v} leads nowhere')
        elif not there('textures', v): bad.append(f'{n}: texture {v}')
        else: used.add(v)
    for v in t.get('__faces', ()):
        if v[1:] not in t: bad.append(f'{n}: face {v} has no texture')
    for e in o.get('elements', []):
        if any(not -16 <= c <= 32 for c in e['from'] + e['to']) or any(a > b for a, b in zip(e['from'], e['to'])): bad.append(f'{n}: box {e["from"]} {e["to"]}')
for f in glob.glob(A + 'blockstates/*.json'):
    for m in re.findall(r'"model": "([^"]+)"', open(f).read()):
        if not there('models', m): bad.append(f'{os.path.basename(f)}: model {m}')
for f in glob.glob(A + 'textures/*/*.png'):
    n = 'ironstar:' + os.path.relpath(f, A + 'textures').replace('\\', '/')[:-4]
    if n not in used and not re.search(r'_(still|flow)$|:environment/', n): bad.append('unused texture ' + n)
# ---- data: every id of ours that a file names, and every vanilla one
SW = json.load(open('../machines-mod/src/main/resources/assets/starwrought/lang/en_us.json', encoding='utf-8'))
known = lambda i: i[9:] in items if i.startswith('ironstar:') else any(f'{k}.starwrought.{i[12:]}' in SW for k in ('item', 'block')) if i.startswith('starwrought:') else f'assets/minecraft/models/item/{i[10:]}.json' in van
tags = {(p.split('/')[2], p.split('/')[0] + ':' + '/'.join(p.split('/')[3:])[:-5]) for p in (os.path.relpath(f, D).replace('\\', '/') for f in glob.glob(D + '**/tags/**/*.json', recursive=True))}
nf = zipfile.ZipFile(next(iter(glob.glob(__import__('os').path.expanduser('~/.gradle/caches/modules-2/files-2.1/net.neoforged/neoforge/21.1.268/*/neoforge-21.1.268-universal.jar'))))).namelist(); mc = [n for n in van if n.startswith('data/')]
for n in nf + mc:
    m = re.match(r'data/([^/]+)/tags/([^/]+)/(.*)\.json$', n)
    if m: tags.add((m[2], f'{m[1]}:{m[3]}'))
makes, recipes = set(), 0
for f in glob.glob(D + 'ironstar/recipe/**/*.json', recursive=True):
    o = json.load(open(f)); recipes += 1; n = os.path.relpath(f, D + 'ironstar/recipe')
    if o['type'].startswith('ironstar:') and o['type'][9:] not in kinds: bad.append(f'{n}: type')
    if 'extra' in o: makes.add(o['extra']['id'])
    if 'result' in o: makes.add(o['result']['id']); known(o['result']['id']) or bad.append(f'{n}: makes {o["result"]["id"]}')
    for i in re.findall(r'"item": "([^"]+)"', json.dumps(o)): known(i) or bad.append(f'{n}: needs {i}')
    for t in re.findall(r'"tag": "([^"]+)"', json.dumps(o)): ('item', t) in tags or bad.append(f'{n}: needs #{t}')
    if o['type'] == 'minecraft:crafting_shaped' and (set(''.join(o['pattern'])) - {' '}) != set(o['key']): bad.append(f'{n}: pattern and key differ')
for f in glob.glob(D + '**/tags/**/*.json', recursive=True):
    p = os.path.relpath(f, D).replace('\\', '/'); kind = p.split('/')[2]
    if kind in ('damage_type', 'worldgen'): continue
    for v in json.load(open(f))['values']:
        if isinstance(v, dict): continue
        if v[0] == '#': (kind, v[1:]) in tags or bad.append(f'{p}: {v}')
        elif v.startswith('ironstar:') and v[9:] not in {'item': items, 'block': blocks, 'fluid': liquids | {'flowing_' + l for l in liquids}}[kind]: bad.append(f'{p}: {v}')
found = {'ironstar:' + x for x in 'tarstone boglight bogsalt_cluster bogsalt seep_bucket seep_spring tar_bucket amber_varnish_bucket bite_bucket brine_bucket cinder_crust crude_oil_bucket deep_amber drilling_mud_bucket hushstone natural_gas_bucket pressium_ore singing_quartz tarfire_bucket coremelt_bucket pitchstone duskium_ore spent_rod duskwater_bucket abyssite abyssal_heart used_sea_filter used_oil_cartridge used_power_fuse used_mud_cartridge used_grinding_wheel used_ration_crate used_sounding_tape used_leviathan_drill_head beltrock belt_dust hot_crust beltium_ore star_shard_cluster raw_beltium star_shard coreglass used_bucket_teeth used_air_canister used_coolant_pack used_sorting_screen used_crusher_jaw used_weld_rods used_signal_crystal used_core_filter sunmelt_bucket used_perforator used_water_sieve used_sand_binder used_burner_tip used_quake_roll used_valve_spring used_waking_salt used_light_prism shale_oil_bucket lithium_brine_bucket nebula_gas_bucket faultlight_bucket fault_fuel_bucket drowned_moon planet_seed first_ember'.split()} | {f'ironstar:{l}_bucket' for l in liquids if l in open('stage3.py').read()}
for i in sorted(items): f'ironstar:{i}' in makes | found or bad.append('no way to get ' + i)
# ---- two recipes for the same things in one machine
seen = {}
for f in glob.glob('src/main/resources/data/ironstar/recipe/**/*.json', recursive=True):
    r = json.load(open(f, encoding='utf-8'))
    if not r['type'].startswith('ironstar:') or r['type'].endswith('bench'): continue
    k = (r['type'].replace('powered_crusher', 'crusher'), json.dumps(sorted([json.dumps({q: v for q, v in i.items() if q != 'count'}, sort_keys=True) for i in r.get('in', [])])), json.dumps(sorted(q.get('fluid', q.get('tag')) for q in r.get('liquids', []))))
    if k in seen: bad.append('same ingredients: ' + f + ' and ' + seen[k])
    seen[k] = f
for part in json.load(open(R + 'leviathan.json'))['parts'] + json.load(open(R + 'worldeater.json'))['parts'] + json.load(open(R + 'faultbreaker.json'))['parts']:
    for i in part: known(i) or bad.append('platform part ' + i)
# ---- the design's list
want = set(); st = 0
for l in open('recipes.txt', encoding='utf-8'):
    if l.startswith('=='): st = int(l.split()[1])
    elif st in (1, 2, 3, 4, 5, 6, 7) and '|' in l and l[0] not in '#@': want.add(re.sub(r' x\d+$', '', l.split('|')[0].strip()))
names = set(lang.values()) | {'Bog Brick', 'Cinder Brick', 'Seepwood', 'Ferrotite', 'Seepcopper', 'Rigsteel', 'Chimegold', 'Blackbrass', 'Pressium', 'Mud', 'Pressteel', 'Saltsteel', 'Bellsteel', 'Cindersteel', 'Nightcopper', 'Nightsteel', 'Shadesteel', 'Husk Brick', 'Sealed Suit', 'Ember Suit', 'Shadesteel Toolset', 'Tidesteel', 'Dive Suit', 'Beltium', 'Skysteel', 'Faultsteel'}
for w in sorted(want - names): bad.append('in the design but not in the mod: ' + w)
print(len(blocks), 'blocks', len(items), 'items', recipes, 'recipes', len(want), 'design entries'); print('\n'.join(bad) or 'all good'); sys.exit(bool(bad))
