"""The Stellar Ores chapters of the Event Horizon Guide, the one book for all our mods (its window and item are in IronStar Industries). Run inside gen.py after everything else is written.
On its own, "python guide.py" cuts the pictures out of screenshots in run/screenshots (not kept) into guide_pics (kept in git). In a text, *word* is shown in amber."""
import json, os, shutil
PICS = {'ores': ('ores', .4, .385, .56), 'night': ('ores_night', .4, .385, .56), 'star': ('star_day', .5, .56, .66), 'beam': ('star_far', .5, .5, .8), 'blocks': ('blocks', .5, .4, .62)}
W, H = 448, 184
def cut():
    from PIL import Image
    os.makedirs('guide_pics', exist_ok=True)
    for n, (s, x, y, w) in PICS.items():
        im = Image.open(f'run/screenshots/so_{s}.png').convert('RGB'); a, b = im.size; cw = a * w; ch = cw * H / W; l = min(max(0, a * x - cw / 2), a - cw); t = min(max(0, b * y - ch / 2), b - ch)
        im.crop((int(l), int(t), int(l + cw), int(t + ch))).resize((W, H), Image.LANCZOS).save(f'guide_pics/{n}.png', optimize=True)

def guide(A, D, L, METAL, GEM, MINERAL, ALLOY, PARTS, MATS, ORES):
    S = 'stellarores:'; G = 'stellarores.guide.'; out = []; TABS = [('Finding ores', 'end_iridium_ore'), ('Making parts', 'star_hammer'), ('Alloys', 'signalum_ingot')]
    for n, (t, _) in enumerate(TABS): L[f'{G}tab.{n}'] = t
    L[G + 'book'] = 'Stellar Ores'
    def ch(tab, id, title, icon, *pages, make=(), blocks=()):
        L[G + id] = title; ps = []
        for k, p in enumerate(pages):
            p = {'t': p} if isinstance(p, str) else p; key = f'{G}{id}.{k + 1}'; L[key] = p['t']; assert p['t'].count('*') % 2 == 0, id; q = {'text': key}
            if 'pic' in p: q['pic'] = S + p['pic']; assert p['pic'] in PICS
            if 'items' in p: q['items'] = [S + i for i in p['items']]
            ps.append(q)
        for m in make: assert os.path.exists(D + f'stellarores/recipe/{m}.json'), m
        out.append(dict(id=S + id, name=G + id, tab=tab, icon=S + icon, blocks=[S + b for b in blocks], pages=ps, make=[S + m for m in make]))
    def names(l): l = [m.capitalize() for m in l]; return ', '.join(l[:-1]) + ' and ' + l[-1]
    def where(c): return [m for m in ORES if c in MATS[m][1]]
    def rock(prefix): return [n for l in ORES.values() for n, _ in l if n.startswith(prefix)]
    home = [n for l in ORES.values() for n, k in l if k in ('stone', 'deepslate')]
    ch(0, 'start', 'Reading the rock', 'silver_ore', {'t': 'Every ore grows in its own way. *Silver* runs in veins, *lead* grows in heavy cubes, *cinnabar* sits red in pale quartz, and *uranium* glows out of black pitch. Once you know the shapes, you can tell them apart from far off.', 'pic': 'ores'},
       {'t': 'They catch the light in the dark, too, so a cave wall gives itself away before your torch reaches it.', 'pic': 'night'})
    ch(0, 'overworld', 'The Overworld', 'deepslate_silver_ore', {'t': f'Fifteen ores are under your feet:\n\n{names(where("s"))}.\n\n*High up:* aluminum, tin and zinc. Look in hills and shallow caves.\n\n*Deep down:* uranium, silver and the gems, in deepslate.', 'items': ['raw_aluminum', 'raw_tin', 'raw_lead', 'raw_silver', 'salt', 'sulfur']}, blocks=home)
    ch(0, 'nether', 'The Nether', 'nether_nickel_ore', {'t': f'Fewer kinds, but bigger veins, and most blocks give more:\n\n{names(where("n"))}.\n\nSulfur is everywhere here.', 'items': ['raw_nickel', 'raw_uranium', 'sulfur', 'ruby']}, blocks=rock('nether_'))
    ch(0, 'end', 'The End', 'end_platinum_ore', {'t': f'{names(where("e"))}.\n\nThis is the first place where *platinum* and *iridium* grow by themselves. Iridium is rare here. You need a diamond pickaxe for both.', 'items': ['raw_platinum', 'raw_iridium', 'raw_osmium', 'fluorite']}, blocks=rock('end_'))
    ch(0, 'belt', 'The Shattered Belt', 'belt_iridium_ore', {'t': f'The broken world that IronStar Industries can take you to. Its rock is full of {names(where("b"))}, and every block gives two or three.\n\nThis is where to go when you need platinum and iridium in bulk.', 'items': ['raw_platinum', 'raw_iridium', 'raw_osmium']}, blocks=rock('belt_'))
    ch(0, 'fallen_stars', 'Fallen stars', 'star_heart', {'t': 'Now and then a piece of the Shattered Belt comes down in the Overworld. It leaves a crater, and in the middle lies the star itself.', 'pic': 'star'},
       {'t': 'After dark, a thin golden light rises from it. You can see it from far away.', 'pic': 'beam'},
       {'t': 'The shell is meteorite, mixed with nickel, osmium, uranium, platinum and sometimes iridium. Inside is a *Star Heart*. Bring a diamond pickaxe: it holds platinum, iridium and, with Starwrought, some *Stardust*.\n\nIt is the earliest iridium you can get.', 'items': ['star_heart', 'meteorite', 'belt_iridium_ore', 'belt_platinum_ore']}, blocks=['star_heart', 'meteorite'])
    ch(1, 'hammer', 'The Star Hammer', 'star_hammer', 'With a *Star Hammer* you can make every part by hand, before you have a single machine. It stays in the crafting grid and wears down a little each time.\n\n*Plate:* hammer and two ingots.\n\n*Dust:* hammer and one ingot.\n\n*Two rods:* hammer and one plate.\n\n*Gear:* four ingots around an iron nugget. No hammer needed.\n\nMachines do it for less: one ingot makes one plate.', make=['star_hammer', 'tin_plate', 'tin_dust', 'tin_rod', 'tin_gear'])
    ch(1, 'more', 'More from every ore', 'osmium_dust', 'Smelting a raw metal gives one ingot. Send the ore through a crusher, mill or enrichment machine first, and it gives about two.\n\nAny machine from any mod will do: all of them know these ores.\n\nWith Starwrought, the *Star Sieve* finds most of these metals in plain cobblestone, and the *Meteor Drill* pulls up whatever grows in the world it stands in.')
    ch(1, 'blocks', 'Blocks', 'platinum_block', {'t': 'Nine ingots, gems or raw metals make a block. Blocks of metal can also carry a beacon.', 'pic': 'blocks'}, make=['tin_block', 'raw_tin_block', 'ruby_block'])
    ch(2, 'simple', 'Everyday alloys', 'bronze_ingot', '*Brass:* copper and zinc.\n\n*Bronze:* three copper and one tin.\n\n*Constantan:* copper and nickel.\n\n*Electrum:* gold and silver.\n\n*Invar:* two iron and one nickel.\n\n*Steel:* iron and coal.\n\nBy hand, mix the dusts and smelt them. The *Alloy Fuser* from Starwrought melts the ingots together, and needs half the coal for steel.', make=['brass_dust_from_mixing', 'bronze_dust_from_mixing', 'constantan_dust_from_mixing', 'electrum_dust_from_mixing', 'invar_dust_from_mixing', 'steel_dust_from_mixing'])
    ch(2, 'strange', 'Strange alloys', 'enderium_ingot', '*Lumium* shines: tin and silver with glowstone.\n\n*Signalum* hums: copper and silver with redstone.\n\n*Enderium* is never quite where you left it: lead and platinum with ender pearls.', make=['lumium_dust_from_mixing', 'signalum_dust_from_mixing', 'enderium_dust_from_mixing'])
    json.dump({'name': G + 'book', 'icon': S + 'end_iridium_ore', 'tabs': [{'name': f'{G}tab.{n}', 'icon': S + i} for n, (_, i) in enumerate(TABS)], 'chapters': out}, open(A + 'guide.json', 'w', encoding='utf-8', newline='\n'), indent=1)
    os.makedirs(A + 'textures/gui/guide', exist_ok=True); [shutil.copy(f'guide_pics/{n}.png', A + 'textures/gui/guide/') for n in PICS if os.path.exists(f'guide_pics/{n}.png')]; print('guide:', len(out), 'chapters')
if __name__ == '__main__': cut()
