"""The Star Touched chapters of the Event Horizon Guide, the one book for all our mods (its window and item are in IronStar Industries). Run inside gen.py. In a text, *word* is shown in amber."""
import json, os
import texts
ID = 'startouched'; S = ID + ':'; W = 'starwrought:'
TABS = [('The ship', 'rift_compass'), ('The Rift Forge', 'rift_forge'), ('Powers', W + 'light_singularity')]
C = []
def T(t, items='', **more): return dict(t=t, items=items.split(), **more)
def ch(tab, id, title, icon, *pages, make='', blocks=''): C.append((tab, id, title, icon, [T(p) if isinstance(p, str) else p for p in pages], make.split(), blocks.split()))
ch(0, 'welcome', 'Star Touched', 'rift_compass',
 'Something has torn its way out of the void: a ship that no one here built.\n\nIn it stands the *Rift Forge*. It fuses *singularities* into weapons you already have, from any mod, and makes them *Star Touched*.\n\nEach singularity adds a star, a power you pick, and a look.',
 '*1.* Press your first singularity in Starwrought\'s Singularity Press.\n\n*2.* Make a *Rift Compass* and go to the End or the Shattered Belt.\n\n*3.* Step aboard, and speak with *Oru*.\n\n*4.* Give your weapon its first star.\n\n*5.* Go on to five stars, and let Oru awaken it.')
ch(0, 'finding', 'Finding a ship', 'rift_compass',
 T('Ships hang over the *Shattered Belt*, and over the outer islands of the *End*, far from the dragon.\n\nHold a *Rift Compass* and right-click. It tells you how far the nearest ship is, and its needle points there.\n\nShips are only found where no one has been before.', items='rift_compass'),
 'Within *200 blocks*, right-click again and the compass takes you aboard. No bridge needed.\n\nUse it on the ship to go back to where you stood.\n\nThe ship keeps air and weight in the Shattered Belt, so you can take off your helmet there. If you fall off over the End, it catches you.', make='rift_compass')
ch(0, 'oru', 'Oru', W + 'black_hole_singularity',
 T('The last of the *Sereth*, who built the ship. Right-click to talk.\n\nOru walks you through your first weapon in five steps, with a reward for each, and can show you the way to the forge.', who=S + 'keeper', tall=5.2, up=0),
 'What Oru asks\n\n*1.* Give a weapon its first star.\n\n*2.* Bring down 20 monsters with it.\n\n*3.* Give one weapon three stars.\n\n*4.* Give one weapon five stars.\n\n*5.* Bring a Black Hole, and let Oru awaken it.\n\nAt the end you get a *Rift Forge of your own*. From then on Oru also makes a *Star of the Sereth*, the heart of a Cosmic Black Hole, for 8 Rift Essence, 16 Star Cores and 256 Souls. Ask as often as you like.')
ch(0, 'hull', 'The ship\'s skin', 'violet_plate',
 T('The hull is grown from scales, bone and living light. You can take blocks of it home, or make them yourself. It takes a diamond pickaxe or better.\n\nMonsters never appear on any of it.', items='umbral_plate dusk_plate tide_plate violet_plate inner_shell pale_bone vein heartvein rift_edge floor_vein rift_veil'),
 make='umbral_plate dusk_plate tide_plate violet_plate inner_shell pale_bone vein heartvein rift_edge floor_vein rift_veil', blocks='umbral_plate dusk_plate tide_plate violet_plate inner_shell pale_bone vein heartvein rift_edge floor_vein rift_veil')
ch(1, 'forge', 'Using the forge', 'rift_forge',
 T('Right-click it. Lay in your weapon, a singularity, and what the star asks for. Pick one of the *four powers* on the left, then press *Fuse*.\n\nThe window shows what the weapon will become before you decide.\n\nWhat you leave in the window comes back to you when you close it.', items='rift_forge'),
 'The forge draws *power* from the rift by itself: 20,000 FE a tick on the ship, 2,000 at home. Cables make it quicker.\n\nThe forge on the ship can\'t be broken or taken. *Oru gives you one of your own* once your first weapon is awake.', blocks='rift_forge')
ch(1, 'stars', 'Five stars', W + 'star_core',
 'Each star gives a weapon\n\n*+8%* of its own damage\n*+2%* attack speed\n*+4%* chance of a critical hit\n\nSo a stronger weapon also gains more. Bows and other weapons that shoot hit harder too.',
 T('What a star costs beside its singularity\n\n*1:* 1 million FE\n*2:* 3 million FE\n*3:* 8 million FE, metal and void\n*4:* 20 million FE, more of both\n*5:* 50 million FE, metal, void and *a relic of a Rift boss*\n\nThe forge shows exactly what it wants.', items=f'{W}unmade_heart {W}devourer_fang {W}echo_mirror'), make='star/1 star/2 star/3 star/4 star/5')
ch(1, 'awaken', 'Awakening', W + 'black_hole_singularity',
 T('A weapon with five stars still sleeps. Hold it in your hand, bring a *Black Hole*, and ask *Oru* to wake it.', items=W + 'black_hole_singularity'),
 'An awakened weapon\n\n*+60%* of its own damage, in place of 40%\n\n*Every power* one level higher\n\n*Never breaks*\n\n*Event Horizon:* sneak and right-click to open a black hole. It drags monsters in for four seconds, then bursts. With a bow, every 20 seconds a shot opens one where it hits.')
ch(2, 'powers', 'How powers work', W + 'matter_singularity',
 'Each of the five kinds offers *four powers*. You pick one for each star. Pick it again, and it grows a level.\n\nFive times the same, or five different ones: both work.\n\nThe power you picked *most* decides how the weapon looks. Between two, the newer one.',
 'A plain singularity gives *1 level*. Every step adds a fifth: a 5x gives *2 levels*. So five stars of 5x reach level 10, and 11 once awakened.\n\nPowers strike *monsters only*: never other players, pets or villagers.\n\nPoint at a singularity to read what it would do.')
GROUPS = [('Matter powers', 'cobblestone iron netherite lead'), ('Tidal powers', 'osmium tin zinc nickel'), ('Light powers', 'copper redstone stardust diamond'), ('Living powers', 'emerald aluminum gold quartz'), ('Soul powers', 'coal lapis uranium silver')]
def build(A, D, L):
    seen = []
    for n, (t, l) in enumerate(GROUPS):
        kind = t.split()[0].lower(); l = l.split(); seen += l; pages = []
        for i in range(0, len(l), 2): pages.append(T('\n\n'.join(f'*{texts.POWERS[k][0]}* ({k})\n' + texts.POWERS[k][1].replace('%%', '%').replace('%s', '#') for k in l[i:i + 2]), items=' '.join(f'{W}{kind}_singularity' + (f'_{q}' if q else '') for q in ((0, 1, 2) if i == 0 else (3, 4, 5)))))
        ch(2, f'powers{n + 1}', t, f'{W}{kind}_singularity', *pages)
    assert sorted(seen) == sorted(texts.POWERS); fill(); out = []; have = {k.split('.', 2)[2] for k in L if k.startswith((f'block.{ID}.', f'item.{ID}.'))}
    def real(i): i = i if ':' in i else S + i; n, q = i.split(':'); assert n != ID or q in have, i; return i
    for n, (t, _) in enumerate(TABS): L[f'{ID}.guide.tab.{n}'] = t
    L[f'{ID}.guide.book'] = 'Star Touched'
    for tab, id, title, icon, pages, make, blocks in C:
        L[f'{ID}.guide.{id}'] = title; ps = []
        for k, p in enumerate(pages):
            assert p['t'].count('*') % 2 == 0, (id, k); L[f'{ID}.guide.{id}.{k + 1}'] = p['t']; q = {'text': f'{ID}.guide.{id}.{k + 1}'}
            if p.get('items'): q['items'] = [real(i) for i in p['items']]
            if p.get('who'): q |= {'who': p['who'], 'tall': p['tall']}
            ps.append(q)
        for m in make: assert os.path.exists(D + f'{ID}/recipe/{m}.json'), m
        out.append(dict(id=S + id, name=f'{ID}.guide.{id}', tab=tab, icon=real(icon), blocks=[S + b for b in blocks], pages=ps, make=[S + m for m in make]))
    told = {m.split(':')[1] for c in out for m in c['make']}; all_ = {os.path.relpath(os.path.join(d, f), D + f'{ID}/recipe').replace('\\', '/')[:-5] for d, _, fs in os.walk(D + f'{ID}/recipe') for f in fs}; left = {f for f in all_ if not f.endswith('_alone')} - told; assert not left, f'guide: recipes in no chapter {left}'
    json.dump({'name': f'{ID}.guide.book', 'icon': S + 'rift_forge', 'tabs': [{'name': f'{ID}.guide.tab.{n}', 'icon': real(i)} for n, (_, i) in enumerate(TABS)], 'chapters': out}, open(A + 'guide.json', 'w', encoding='utf-8', newline='\n'), indent=1); print('guide:', len(out), 'chapters')
def fill():
    """puts the numbers of level 1 into the texts of the powers"""
    import re; src = open('src/main/java/com/daworld/startouched/power/Power.java', encoding='utf-8').read(); per = {m[0].lower(): [('0' if v.strip()[0] == '.' else '') + v.strip() for v in m[1].split(',')] for m in re.findall(r'\b([A-Z]+)\(0x[0-9A-F]{6}, Motif\.[A-Z]+, ([^)]*)\)', src)}; per['stardust'] = ['9']; per['osmium'] = ['3']; per['copper'] = ['1']
    for c in C:
        if c[1].startswith('powers') and c[1] != 'powers':
            for p in c[4]:
                parts = p['t'].split('\n\n')
                for i, b in enumerate(parts):
                    k = b[b.index('(') + 1:b.index(')')].lower(); v = iter(per[k]); parts[i] = re.sub('#', lambda m: next(v), b).replace(f' ({k})', '')
                p['t'] = '\n\n'.join(parts)
