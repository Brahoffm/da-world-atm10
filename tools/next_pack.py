"""By Event Horizon. Settings for the next pack, the one without the ATM team's mods, where Stellar Ores is the only source of its metals and gems. Writes next-pack/.
usage: python tools/next_pack.py <mods folder>   (from the repo root). Not for the server as it is now: there it would leave holes where AllTheOres' things are.
A few recipes name their own ingot or dust in places the unifier does not look. "gradlew runServer -PdwPack=<pack folder>" in stellarores-mod finds them and writes leftovers.json there;
python tools/next_pack.py <mods folder> <leftovers.json>   adds them to tools/next_pack_leftovers.json (kept), and from then on those recipes are rewritten to give and take ours."""
import collections, glob, json, os, re, shutil, sys, zipfile
OUT = 'next-pack/'; OURS = ('stellarores', 'starlinks', 'starcharts', 'stararmory', 'ironstar', 'starwrought', 'starhold', 'dwquests', 'startouched'); ATM = ('allthemodium', 'alltheores', 'allthetweaks', 'potionsmaster', 'atmcompat', 'allthecompressed')
METALS = 'aluminum iridium lead nickel osmium platinum silver tin uranium zinc cinnabar fluorite peridot ruby sapphire salt sulfur'.split()
ORE = re.compile(r'^(?!.*(azure|block|glowrose|cluster))(?=.*(^|_)ore(_|$)).*(^|_)(' + '|'.join(METALS) + r')(_|$)')
def js(p, o): os.makedirs(os.path.dirname(OUT + p), exist_ok=True); open(OUT + p, 'w', encoding='utf-8', newline='\n').write(json.dumps(o, indent=2) + '\n')
KEPT = 'tools/next_pack_leftovers.json'; left = json.load(open(KEPT, encoding='utf-8')) if os.path.exists(KEPT) else {'swap': {}, 'recipes': {}, 'texts': {}}
# things that carry a metal's tag but are something of their own, and so stay
OWN = ('oritech:biosteel_ingot', 'oritech:biosteel_dust', 'oritech:biosteel_block', 'ironstar:pitch_uranium', 'silentgear:diamond_shard',
       # Extreme Reactors' fuel: tagged as uranium, but its ore, ingots and liquid belong to its own fuel system
       'bigreactors:yellorite_ore', 'bigreactors:deepslate_yellorite_ore', 'bigreactors:raw_yellorium', 'bigreactors:raw_yellorium_block', 'bigreactors:yellorium_ingot', 'bigreactors:yellorium_dust', 'bigreactors:yellorium_nugget', 'bigreactors:yellorium_block')
if len(sys.argv) > 2:
    new = json.load(open(sys.argv[2], encoding='utf-8'))
    for k in ('swap', 'recipes', 'texts'): left.setdefault(k, {}).update({a: b for a, b in new[k].items() if a not in left.get(k, {})})
    left['swap'] = {k: v for k, v in sorted(left['swap'].items()) if k not in OWN}; left['recipes'] = {k: v for k, v in sorted(left['recipes'].items()) if set(v.split()) - set(OWN)}
    used = {i for v in left['recipes'].values() for i in v.split()}; left['swap'] = {k: v for k, v in left['swap'].items() if k in used}
    jar = {f'{m[1]}:{m[2]}' for p in glob.glob(sys.argv[1] + '/*.jar') for n in zipfile.ZipFile(p).namelist() if (m := re.fullmatch(r'data/(\w+)/recipe/(.+)\.json', n))}
    left['texts'] = {k: v for k, v in sorted(left['texts'].items()) if k in left['recipes'] and k not in jar}  # made while the game loads, so they are in no file
    json.dump(left, open(KEPT, 'w', encoding='utf-8', newline='\n'), indent=1)
SWAP = left['swap']; done = set()
def swapped(o): return {k: swapped(v) for k, v in o.items()} if isinstance(o, dict) else [swapped(v) for v in o] if isinstance(o, list) else SWAP.get(o, o) if isinstance(o, str) else o
shutil.rmtree(OUT + 'kubejs/data', ignore_errors=True); off = collections.defaultdict(list)
for p in sorted(glob.glob(sys.argv[1] + '/*.jar')):
    if os.path.basename(p).lower().startswith(ATM): continue
    z = zipfile.ZipFile(p); names = set(z.namelist())
    def places(f):
        """the ores of ours that a placed feature puts down, and whether it puts down only those"""
        q = f"data/{f.split(':')[0]}/worldgen/placed_feature/{f.split(':')[1]}.json"
        if f[0] == '#' or q not in names: return False
        g = json.loads(z.read(q)).get('feature'); k = None if not isinstance(g, str) else f"data/{g.split(':')[0]}/worldgen/configured_feature/{g.split(':')[1]}.json"
        t = json.dumps(g) if k is None else z.read(k).decode() if k in names else ''; b = set(re.findall(r'"Name":\s*"\w+:(\w+)"', t)); return bool(b) and all(ORE.match(x) for x in b)
    for n in sorted(names):
        q = re.fullmatch(r'data/(\w+)/recipe/(.+)\.json', n)
        if q and f'{q[1]}:{q[2]}' in left['recipes'] and 'heat_properties' not in n: d = json.loads(z.read(n)); e = swapped(d); done.add(f'{q[1]}:{q[2]}'); e != d and js('kubejs/' + n, e); continue
        m = re.fullmatch(r'data/(\w+)/neoforge/biome_modifier/(.+)\.json', n)
        if not m or m[1] in OURS: continue
        d = json.loads(z.read(n)); fs = d.get('features') or []; fs = [fs] if isinstance(fs, str) else fs
        if d.get('type') != 'neoforge:add_features': continue
        keep = [f for f in fs if not places(f)]
        if len(keep) == len(fs): continue
        off[m[1]].append(m[2] if not keep else f'{m[2]} ({len(fs) - len(keep)} of {len(fs)})'); js(f'kubejs/{n}', {**d, 'features': keep} if keep else {'type': 'neoforge:none'})
for k, d in left['texts'].items(): done.add(k); js(f"kubejs/data/{k.replace(':', '/recipe/', 1)}.json", swapped(d))
# IronStar's drills and diggers name the raw metals of other mods; here they bring up ours
for n in ('core_drill_extras', 'worldeater_picks'):
    v = json.load(open(f'ironstar-mod/src/main/resources/data/ironstar/tags/item/{n}.json', encoding='utf-8'))['values']; own = ('osmium', 'tin', 'lead', 'uranium', 'zinc', 'aluminum', 'silver', 'nickel')
    v = [{**x, 'id': 'stellarores:' + x['id'].split(':')[1]} if isinstance(x, dict) and re.fullmatch('(mekanism|create|immersiveengineering):raw_(%s)' % '|'.join(own), x['id']) else x for x in v]
    js(f'kubejs/data/ironstar/tags/item/{n}.json', {'replace': True, 'values': list({json.dumps(x): x for x in v}.values())})
print('recipes rewritten:', len(done), 'of', len(left['recipes']), sorted(set(left['recipes']) - done)[:20])
js('config/almostunified/unification/materials.json', {
 'mod_priorities': ['minecraft', 'stellarores', 'ironstar', 'starwrought', 'mekanism', 'immersiveengineering', 'create', 'modern_industrialization', 'enderio', 'ae2', 'occultism', 'oritech', 'industrialforegoing', 'pneumaticcraft'], 'priority_overrides': {},
 'stone_variants': ['stone', 'deepslate', 'nether', 'end', 'belt', 'andesite', 'diorite', 'granite', 'tuff'],
 'tags': [f'c:{f}/{{material}}' for f in 'ingots nuggets dusts plates gears rods gems raw_materials ores storage_blocks tiny_dusts wires clumps crystals dirty_dusts shards'.split()] + ['c:storage_blocks/raw_{material}', 'c:silicon'],
 'ignored_tags': [], 'ignored_items': ['pneumaticcraft:plastic', *OWN], 'ignored_recipe_types': ['cucumber:shaped_tag'], 'ignored_recipe_ids': [], 'recipe_viewer_hiding': True, 'loot_unification': True, 'ignored_loot_tables': []})
# seeds of our own for things Mystical Agriculture has none for; the mod works out the recipe from what the seed is made of
for n, (name, tier, of, colour) in {'azure_silver': ('Azure Silver', 3, '#c:ingots/azure_silver', 'B7C6F5'), 'black_quartz': ('Black Quartz', 3, '#c:gems/black_quartz', '26242B'), 'crimson_iron': ('Crimson Iron', 3, '#c:ingots/crimson_iron', 'E8597B'), 'darkstone': ('Darkstone', 3, 'forbidden_arcanus:darkstone', '2A2836'),
        'entro': ('Entro', 5, '#c:gems/entro', '6FD3C9'), 'kivi': ('Kivi', 2, 'xycraft_world:kivi', '63605C'), 'sky_steel': ('Sky Steel', 5, '#c:ingots/sky_steel', '3A4048'), 'unexplored_wood': ('Unexplored Wood', 2, '#regions_unexplored:logs', 'B08A3C'), 'xychorium_gem': ('Xychorium', 3, '#c:gems/xychorium', '5FA8E8')}.items():
    rock = 'gem' in n or 'quartz' in n; js(f'config/mysticalcustomization/crops/{n}.json', {'name': name, 'type': 'mysticalagriculture:resource', 'tier': f'mysticalagriculture:{tier}', 'ingredient': {'tag': of[1:]} if of[0] == '#' else {'item': of}, 'color': '#' + colour,
        'textures': {'flower': 'mysticalagriculture:block/flower_' + ('rock' if rock else 'ingot'), 'essence': 'mysticalagriculture:item/essence_' + ('quartz' if rock else 'ingot')}})
for m, l in off.items(): print(m, l)
# Mekanism Covers draws see-through covers by a part of Sodium that newer versions no longer have: with this left on, the game crashes as soon as a world opens
js('config/mekanismcovers.json', {'disableAdvancedCoverRendering': True, 'enableShaderCompatibleRendering': True})
import subprocess, sys; subprocess.run([sys.executable, 'tools/next_ours.py'], check=True)
