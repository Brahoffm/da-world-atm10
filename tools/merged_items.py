"""By Event Horizon. Which parts the merge settings of next-pack turn into one shared version, for our_quests.py: a quest that asks for one mod's steel then takes any steel.
usage: python tools/merged_items.py <dump.json of a pack that ran, written by PackCheck of stellarores-mod> <its mods folder>   (from the repo root). Writes tools/merged_items.json: item -> [tag, name]"""
import glob, json, re, sys, zipfile
G = json.load(open(sys.argv[1], encoding='utf-8'))['tags']; C = 'next-pack/config/almostunified/'; A = json.load(open(C + 'unification/materials.json', encoding='utf-8')); mats = json.load(open(C + 'placeholders.json', encoding='utf-8'))['material']
keep = set(A['ignored_items']); out = {}
for t in sorted({t.replace('{material}', m) for t in A['tags'] for m in mats}):
    if 'ores' in t: continue
    items = [i for i in G.get(t, []) if i not in keep]
    if len({i.split(':')[0] for i in items}) > 1:
        for i in items: out.setdefault(i, t)
names = {}
for f in glob.glob(sys.argv[2] + '/*.jar'):
    z = zipfile.ZipFile(f)
    for n in z.namelist():
        if re.fullmatch(r'assets/\w+/lang/en_us\.json', n):
            try: names.update(json.loads(z.read(n).decode('utf-8-sig')))
            except Exception as e: print('skipped', n, e)
gone = [i for i in out if not i.startswith('minecraft:') and not any(f'{k}.{i.replace(":", ".")}' in names for k in ('item', 'block'))]
json.dump({i: [t, next((names[f'{k}.{i.replace(":", ".")}'] for k in ('item', 'block') if f'{k}.{i.replace(":", ".")}' in names), '')] for i, t in sorted(out.items()) if not i.startswith('minecraft:')}, open('tools/merged_items.json', 'w', encoding='utf-8', newline='\n'), indent=0, ensure_ascii=False)
print(len(out), 'items in shared versions; without a name:', gone[:10])
