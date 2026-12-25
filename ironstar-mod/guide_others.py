"""The chapters of the Event Horizon Guide about Starwrought and Hollow Void. Most of their texts are in those mods' own language files; only what reads differently in the one book is written here."""
import json
OWN = {}
def text(t): k = f'ironstar.guide.o.{len(OWN)}'; OWN[k] = t; return {'text': k}
def book(name, icon, tabs, chapters): return {'name': name, 'icon': icon, 'tabs': [{'name': n, 'icon': i} for n, i in tabs], 'chapters': chapters}

# ================================================================ Starwrought
W = 'starwrought:'; G = 'starwrought.guide.'
def sw(tab, id, icon, texts=1, *make, machine=False, big=False, first=None, **more):
    """a small machine is shown whole over its text; a big one has a page with its layers as well"""
    pages = [first if first and k == 1 else {'text': f'{G}{id}.{k}'} for k in range(1, texts + 1)]
    if machine: pages[0] = {'scene': W + id, **more, **pages[0]}
    if big: pages.append({'layers': W + id, **more})
    return {'id': W + id, 'name': G + id, 'tab': tab, 'icon': icon if ':' in icon else W + icon, 'pages': pages, 'make': [m if ':' in m else W + m for m in make]}
def small(tab, id, *make, **more): return sw(tab, id, id, 1, *make, machine=True, **more)
def big(tab, id, *make, **more): return sw(tab, id, id, 1, *make, machine=True, big=True, **more)
def mc(*n): return ['minecraft:' + i for i in n]
def starwrought():
    return book('ironstar.guide.book.starwrought', W + 'star_core', [(G + 'stage.1', W + 'star_alloy'), (G + 'stage.2', W + 'stellar_alloy'), (G + 'stage.3', W + 'void_alloy')], [
        sw(0, 'start', 'stardust', 2, 'star_sieve', 'star_alloy', 'sun_crystal', 'stardust_block'),
        small(0, 'star_sieve', 'star_sieve', show=mc('cobblestone')), small(0, 'solar_kiln', 'solar_kiln', 'sun_crystal'),
        sw(0, 'compressed', 'compressed_iron_1', 1, 'compressed_iron_1', 'compressed_iron_2', 'compressed_stardust_1'),
        sw(0, 'multiblocks', 'copper_casing', 2, 'copper_casing', 'copper_frame', 'copper_lamp', 'copper_vent', 'copper_pillar', 'dome_glass', 'rune_hatch'), sw(0, 'sides', 'rune_hatch', 2, 'rune_hatch'),
        big(0, 'meteor_drill', 'meteor_drill'), big(0, 'biodome', 'biodome', show=mc('wheat_seeds', 'oak_sapling', 'carrot', 'cherry_sapling')), sw(0, 'runes', 'speed_rune', 1, 'speed_rune', 'thrift_rune', 'fortune_rune'),
        sw(1, 'stellar', 'stellar_alloy', 1, 'fusing/stellar_alloy', 'fusing/rune_circuit', 'fusing/star_core', 'stellar_casing'),
        small(1, 'alloy_fuser', 'alloy_fuser', 'fusing/stellar_alloy', show=mc('gold_ingot', 'diamond') + [W + 'star_alloy']), small(1, 'star_cell', 'star_cell', 'star_glass'),
        big(1, 'salvage_beacon', 'salvage_beacon', 'sky_crystal'), big(1, 'star_foundry', 'star_foundry', 'stellar_pillar'),
        sw(2, 'beyond', 'void_alloy', 1, 'fusing/void_alloy', 'void_casing'), small(2, 'void_collector', 'void_collector', 'void_crystal'), big(2, 'singularity_press', 'singularity_press', show=mc('iron_block')), small(2, 'soul_lantern', 'soul_lantern'),
        sw(2, 'singularities', 'light_singularity_2', 3, 'forging/black_hole_singularity', 'forging/black_hole_singularity_1', 'forging/cosmic_black_hole'), big(2, 'rift_extractor', 'rift_extractor', 'void_pillar', show=[W + 'unmade_heart']), big(2, 'star_forge', 'star_forge', pattern=W + 'forging/starfall_blade'),
        big(2, 'hollow_reactor', 'hollow_reactor', show=[W + 'void_matter']), sw(2, 'cosmic', 'starfall_blade', 1, 'forging/starfall_blade', 'forging/worldbreaker', 'forging/cosmic_helmet', 'forging/cosmic_chestplate', 'forging/cosmic_leggings', 'forging/cosmic_boots'),
        sw(2, 'wonders', 'cosmic_black_hole', 4, 'forging/cosmic_black_hole', *('forging/' + w for w in 'endless_cell endless_drum boundless_crate timeless_rune perfect_singularity voidwalker_crown the_unmaker horizon_key'.split()))])

# ================================================================ Hollow Void
H = 'dwquests:'; J = 'dwquests.guide.'
def hv(tab, id, icon, texts, *make, who=None, first=None, wares=False):
    pages = [first if first and k == 1 else {'text': f'{J}{id}.{k}'} for k in range(1, texts + 1)]
    if who: pages[0] = {**who, **pages[0]}
    if wares: pages.append({'wares': True})
    return {'id': H + id, 'name': J + id, 'tab': tab, 'icon': icon if ':' in icon else H + icon, 'pages': pages, 'make': [H + m for m in make]}
def who(id, tall, up=0, pose=False): return {'who': H + id, 'tall': tall, 'up': up, **({'pose': True} if pose else {})}
def hollow():
    return book('ironstar.guide.book.dwquests', H + 'void_ingot', [(J + 'stage.1', 'minecraft:ender_eye'), (J + 'stage.2', 'minecraft:crying_obsidian'), (J + 'stage.3', H + 'void_ingot')], [
        hv(0, 'start', 'hollow_guide', 2, first=text('Before the first block was placed, there was only the Hollow. This part of the book is about what came out of it.\n\n1. Find the Hollow Merchant at spawn, and bring him what he seeks.\n\n2. Beat the week\'s boss in the Hollow Rift.\n\n3. Spend the Sigils you earn on his wares.\n\n4. Forge the Void Metal.')),
        hv(0, 'merchant', 'minecraft:ender_eye', 1, who=who('hollow_merchant', 2.9, .1)), hv(0, 'sigils', 'hollow_mark', 1), hv(0, 'wares', 'minecraft:chest', 1, wares=True),
        hv(1, 'rift', 'minecraft:crying_obsidian', 2), hv(1, 'unmade', 'minecraft:ender_pearl', 2, who=who('unmade', 21, 0, True)), hv(1, 'devourer', 'minecraft:dragon_head', 2, who=who('devourer', 9, 0, True)), hv(1, 'echo', 'minecraft:echo_shard', 2, who=who('echo', 8.8, 1.1)),
        hv(1, 'calls', 'call_unmade', 2, 'fusing/call_unmade', 'fusing/call_devourer', 'fusing/call_echo'),
        hv(2, 'voidrend', 'minecraft:enchanted_book', 2),
        hv(2, 'metal', 'void_ingot', 1, 'forging/void_ingot', first=text('The strongest metal for Silent Gear.\n\nA Void Ingot is made in the *Star Forge*, a big machine of Starwrought. The chapters under that bookmark show how to get there.\n\nEach ingot takes two Hollow Marks, a Hollow Seal, Rift Essence, a Star Core, Void Alloy and echo shards.\n\nThe Merchant sells the Seal for 8 Sigils.'))])

def build(A, L):
    OWN.clear(); sizes = []; known = {}
    for m, p in (('starwrought', '../machines-mod/src/main/resources/'), ('dwquests', '../mod/src/main/resources/')): known[m] = p, json.load(open(f'{p}assets/{m}/lang/en_us.json', encoding='utf-8'))
    import os
    for f, b, m in (('guide_starwrought', starwrought(), 'starwrought'), ('guide_hollow', hollow(), 'dwquests')):
        path, lang = known[m]; names = {**lang, **OWN}
        def item(i): n, q = i.split(':'); assert n not in known or any(f'{k}.{n}.{q}' in known[n][1] for k in ('item', 'block')), 'no item ' + i
        [item(i) for i in [b['icon']] + [t['icon'] for t in b['tabs']]]
        for c in b['chapters']:
            item(c['icon']); assert c['name'] in names, c['name']
            for p in c['pages']: assert 'text' not in p or p['text'] in names, p; [item(i) for i in p.get('show', []) + [p[k] for k in ('scene', 'layers') if k in p]]
            for r in c['make'] + [p['pattern'] for p in c['pages'] if 'pattern' in p]: assert os.path.exists(f"{path}data/{m}/recipe/{r.split(':')[1]}.json"), 'no recipe ' + r
        json.dump(b, open(A + f + '.json', 'w', encoding='utf-8', newline='\n'), indent=1); sizes.append(f"{f} {len(b['chapters'])}")
    L.update(OWN); L.update({'ironstar.guide.book.starwrought': 'Starwrought', 'ironstar.guide.book.dwquests': 'Hollow Void'}); print('guide, other mods:', ', '.join(sizes))
