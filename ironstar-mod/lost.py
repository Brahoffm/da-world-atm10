"""The lost islands of the Shattered Belt: pieces of every world, each with that world's ore. Used by stage6.py.
Original work by Event Horizon. All rights reserved. The land, the lists and the amounts are our own; ores of other mods are only named here and stay theirs.

Two slow noises say what lies where. Near zero of the first is the Belt's own rock; on either side the second one picks the world.
Along the lines between them a rift is cut, so that an island is all of one kind."""
def O(ore, count, size): return {'ore': ore, 'count': count, 'size': size}
def mc(s): return ['minecraft:' + k for k in s.split()]
def pair(ns, n, count, size, deep='deepslate_{}'): return [('stone', f'{ns}:{n}', count, size), ('deepslate', f'{ns}:' + deep.format(n), count, size)]

EDGE = .11          # how wide the Belt's own rock runs
LOST = {            # rock, top, below the top, underside
 'lost_meadow': ('stone', 'grass_block', 'dirt', None),
 'lost_depths': ('deepslate', 'cobbled_deepslate', 'tuff', 'ironstar:hot_crust'),
 'lost_nether': ('netherrack', 'crimson_nylium', None, 'magma_block'),
 'lost_end': ('end_stone', None, None, None)}
BELT_BIOMES = ['shattered_belt', *LOST]
LOST_GROUND = mc('stone deepslate cobbled_deepslate tuff granite diorite andesite gravel dirt grass_block netherrack crimson_nylium magma_block glowstone end_stone')
MI, MA, XY = 'modern_industrialization', 'mysticalagriculture', 'xycraft_world'
RICH = 1.7      # and a vein smaller than 4 hardly ever leaves anything
# how many veins would lie in a chunk of solid rock from bottom to top, and how big. The Belt is about a third rock
VEINS = [
 ('stone', 'minecraft:coal_ore', 30, 16), ('stone', 'minecraft:iron_ore', 32, 11), ('stone', 'minecraft:copper_ore', 24, 13), ('stone', 'minecraft:lapis_ore', 9, 8), ('stone', 'minecraft:emerald_ore', 12, 3), ('stone', 'minecraft:gold_ore', 8, 9),
 ('deepslate', 'minecraft:deepslate_iron_ore', 14, 11), ('deepslate', 'minecraft:deepslate_gold_ore', 18, 10), ('deepslate', 'minecraft:deepslate_redstone_ore', 24, 9), ('deepslate', 'minecraft:deepslate_lapis_ore', 10, 8), ('deepslate', 'minecraft:deepslate_diamond_ore', 12, 7),
 ('netherrack', 'minecraft:nether_quartz_ore', 36, 14), ('netherrack', 'minecraft:nether_gold_ore', 24, 11), ('netherrack', 'minecraft:ancient_debris', 4, 3), ('netherrack', 'minecraft:glowstone', 6, 14),
 # other mods, left out where they are not there. Metals that Stellar Ores has are not here
 *pair(MI, 'antimony_ore', 7, 8), *pair(MI, 'lignite_coal_ore', 6, 14), ('deepslate', f'{MI}:deepslate_monazite_ore', 5, 5), ('stone', f'{MI}:monazite_ore', 3, 5), ('deepslate', f'{MI}:deepslate_tungsten_ore', 8, 6), ('stone', f'{MI}:tungsten_ore', 3, 5), ('stone', f'{MI}:titanium_ore', 7, 7),
 *pair(MA, 'inferium_ore', 14, 9), *pair(MA, 'prosperity_ore', 8, 8), ('stone', f'{MA}:soulium_ore', 4, 6), ('netherrack', 'mysticalagradditions:nether_inferium_ore', 14, 10), ('netherrack', 'mysticalagradditions:nether_prosperity_ore', 8, 9), ('end_stone', 'mysticalagradditions:end_inferium_ore', 14, 11), ('end_stone', 'mysticalagradditions:end_prosperity_ore', 8, 10),
 *pair('powah', 'uraninite_ore', 6, 7), *pair('bigreactors', 'yellorite_ore', 8, 8), *pair('irons_spellbooks', 'mithril_ore', 2.5, 3), *pair('forbidden_arcanus', 'arcane_crystal_ore', 3, 4), ('stone', 'forbidden_arcanus:runic_stone', 1.5, 3), ('deepslate', 'forbidden_arcanus:runic_deepslate', 1.5, 3), ('netherrack', 'forbidden_arcanus:stella_arcanum', 1.5, 3),
 *pair('theurgy', 'sal_ammoniac_ore', 4, 7), ('stone', 'evilcraft:dark_ore', 4, 5), ('deepslate', 'evilcraft:dark_ore_deepslate', 4, 5), ('stone', 'actuallyadditions:black_quartz_ore', 7, 7), ('stone', 'railcraft:saltpeter_ore', 4, 8), ('netherrack', 'railcraft:firestone_ore', 1.5, 2),
 *[v for c in ('blue', 'red', 'green', 'dark', 'light') for v in (('stone', f'{XY}:xychorium_ore_stone_{c}', 2.5, 5), ('deepslate', f'{XY}:xychorium_ore_deepslate_{c}', 2.5, 5))],
 ('stone', 'draconicevolution:overworld_draconium_ore', 1.5, 4), ('deepslate', 'draconicevolution:deepslate_draconium_ore', 2.5, 5), ('netherrack', 'draconicevolution:nether_draconium_ore', 3, 6), ('end_stone', 'draconicevolution:end_draconium_ore', 7, 9),
 ('stone', 'rftoolsbase:dimensionalshard_overworld', 3, 5), ('netherrack', 'rftoolsbase:dimensionalshard_nether', 4, 6), ('end_stone', 'rftoolsbase:dimensionalshard_end', 6, 7),
 ('netherrack', 'silentgear:crimson_iron_ore', 9, 7), ('end_stone', 'silentgear:azure_silver_ore', 9, 7), ('stone', 'silentgear:bort_ore', 2, 3), ('deepslate', 'silentgear:deepslate_bort_ore', 4, 4), ('netherrack', 'occultism:iesnium_ore', 2, 3),
 ('deepslate', 'ad_astra:deepslate_desh_ore', 3, 6), ('deepslate', 'ad_astra:deepslate_ostrum_ore', 2, 5), ('deepslate', 'ad_astra:deepslate_calorite_ore', 1.5, 4)]
# what the Worldeater brings up on each: the game's own with a weight, then lists of what Stellar Ores and other mods add, common and rare
ST = lambda s: ['stellarores:' + k for k in s.split()]
SEAMS = {
 'lost_meadow': ([('raw_iron', 26, 3, 6), ('raw_copper', 22, 4, 8), ('coal', 14, 3, 6), ('raw_gold', 6, 2, 4), ('lapis_lazuli', 8, 3, 6), ('emerald', 4, 1, 2)], ST('raw_tin raw_zinc raw_aluminum raw_lead raw_nickel raw_silver salt') + [f'{MI}:raw_antimony', f'{MA}:inferium_essence', 'bigreactors:raw_yellorium', 'actuallyadditions:black_quartz'], ST('peridot') + [f'{MI}:raw_titanium', f'{MA}:prosperity_shard', f'{MA}:soulium_dust', 'theurgy:sal_ammoniac_crystal', 'evilcraft:dark_gem', 'irons_spellbooks:raw_mithril', *[f'{XY}:xychorium_gem_{c}' for c in ('blue', 'red', 'green', 'dark', 'light')]]),
 'lost_depths': ([('raw_iron', 14, 3, 6), ('raw_gold', 14, 2, 5), ('redstone', 20, 4, 8), ('lapis_lazuli', 8, 3, 6), ('diamond', 8, 1, 3)], ST('raw_lead raw_nickel raw_silver raw_osmium fluorite sulfur cinnabar') + [f'{MI}:raw_antimony', f'{MI}:raw_tungsten', 'powah:uraninite_raw', 'bigreactors:raw_yellorium', f'{MA}:inferium_essence'], ST('raw_uranium ruby sapphire peridot') + [f'{MI}:monazite_dust', f'{MA}:prosperity_shard', 'forbidden_arcanus:arcane_crystal', 'irons_spellbooks:raw_mithril', 'silentgear:bort', 'evilcraft:dark_gem', 'ad_astra:raw_desh', 'ad_astra:raw_ostrum', 'ad_astra:raw_calorite', 'draconicevolution:draconium_dust']),
 'lost_nether': ([('quartz', 30, 4, 8), ('raw_gold', 22, 3, 6), ('ancient_debris', 2, 1, 1), ('glowstone_dust', 10, 3, 6)], ST('raw_tin raw_lead raw_nickel cinnabar sulfur') + ['silentgear:raw_crimson_iron', f'{MA}:inferium_essence'], ST('raw_uranium ruby') + ['rftoolsbase:dimensionalshard', f'{MA}:prosperity_shard', 'draconicevolution:draconium_dust', 'occultism:raw_iesnium']),
 'lost_end': ([('raw_iron', 8, 2, 4), ('raw_gold', 8, 2, 4), ('ender_pearl', 5, 1, 2)], ST('raw_aluminum raw_zinc raw_silver raw_osmium fluorite') + ['silentgear:raw_azure_silver', f'{MA}:inferium_essence'], ST('raw_platinum raw_iridium peridot sapphire') + ['rftoolsbase:dimensionalshard', f'{MA}:prosperity_shard', 'draconicevolution:draconium_dust'])}
OWN_ROCK = ST('raw_nickel raw_osmium raw_uranium raw_platinum raw_iridium')
PICKS = list(dict.fromkeys(OWN_ROCK + [i for _, c, r in SEAMS.values() for i in c + r]))

def lost_land(N, add, mul, low):
    a, b = N('belt_kind'), N('belt_kind_two'); ab = lambda x: {'type': 'minecraft:abs', 'argument': x}; clamp = lambda x, lo, hi: {'type': 'minecraft:clamp', 'input': x, 'min': lo, 'max': hi}
    # how near a line is, 0 on it: |a| = EDGE everywhere, and b = 0 outside the band. Close to one the plates thin out to nothing
    line = low(ab(add(ab(a), -EDGE)), add(ab(b), clamp(mul(4, add(EDGE, mul(-1, ab(a)))), 0, 1))); rift = clamp(add(mul(2600, line), -80), -80, 0)
    # here and there a plate has a deep heart, up to 50 blocks more, only where it is thick already
    heart = lambda thick, most: mul(clamp(mul(1 / most, thick), 0, 1), clamp(mul(170, add(N('belt_heart'), 0)), 0, 50))
    block = lambda n: {'type': 'minecraft:block', 'result_state': {'Name': n if ':' in n else 'minecraft:' + n, **({'Properties': {'snowy': 'false'}} if n == 'grass_block' else {'Properties': {'axis': 'y'}} if n == 'deepslate' else {})}}
    at = lambda s, d, st: {'type': 'minecraft:condition', 'if_true': {'type': 'minecraft:stone_depth', 'offset': d, 'surface_type': s, 'add_surface_depth': False, 'secondary_depth_range': 0}, 'then_run': block(st)}
    rule = [{'type': 'minecraft:condition', 'if_true': {'type': 'minecraft:biome', 'biome_is': ['ironstar:' + k]}, 'then_run': {'type': 'minecraft:sequence', 'sequence': [*([at('floor', 0, top)] if top else []), *([at('floor', 3, sub)] if sub else []), *([at('ceiling', 1, under)] if under else []), block(rock)]}} for k, (rock, top, sub, under) in LOST.items()]
    return rift, heart, rule
def lost_biomes(ID):
    any_ = [-2, 2]; p = lambda t, v: {'temperature': t, 'humidity': v, 'continentalness': any_, 'erosion': any_, 'depth': any_, 'weirdness': any_, 'offset': 0}; hi, lo, up, down = [EDGE, 2], [-2, -EDGE], [0, 2], [-2, 0]
    return {'type': 'minecraft:multi_noise', 'biomes': [{'biome': f'{ID}:{b}', 'parameters': q} for b, q in (('shattered_belt', p([-EDGE, EDGE], any_)), ('lost_meadow', p(hi, up)), ('lost_depths', p(hi, down)), ('lost_nether', p(lo, up)), ('lost_end', p(lo, down)))]}
def lost_seams(js, WG, D, ID, steps):
    look = {'lost_meadow': (0x223A5C, 0x0C1830, 'white_ash'), 'lost_depths': (0x141822, 0x080A12, 'white_ash'), 'lost_nether': (0x3A0E14, 0x160608, 'crimson_spore'), 'lost_end': (0x2A2038, 0x100A1A, 'portal')}
    deco = {'lost_meadow': ['patch_grass_plain', 'flower_default'], 'lost_nether': ['crimson_forest_vegetation'], 'lost_end': [f'{ID}:lost_chorus']}
    js(WG + 'placed_feature/lost_chorus.json', {'feature': 'minecraft:chorus_plant', 'placement': [{'type': 'minecraft:rarity_filter', 'chance': 2}, {'type': 'minecraft:in_square'}, {'type': 'minecraft:heightmap', 'heightmap': 'MOTION_BLOCKING'}, {'type': 'minecraft:biome'}]})
    for k, (rock, *_) in LOST.items():
        js(WG + f'configured_feature/{k}_ores.json', {'type': f'{ID}:lost_ores', 'config': {'rock': 'minecraft:' + rock, 'low': 6, 'high': 166, 'veins': [O(o, round(c * RICH, 1), max(s, 4)) for r, o, c, s in VEINS if r == rock]}}); js(WG + f'placed_feature/{k}_ores.json', {'feature': f'{ID}:{k}_ores', 'placement': []})
        st = [list(s) for s in steps]; st[6] = [f'{ID}:{k}_ores']; st[9] = [d if ':' in d else 'minecraft:' + d for d in deco.get(k, [])] + st[9]; fog, sky, dust = look[k]
        js(WG + f'biome/{k}.json', {'carvers': {}, 'downfall': .5, 'temperature': .7, 'has_precipitation': False, 'features': st, 'spawn_costs': {}, 'spawners': {}, 'effects': {'fog_color': fog, 'sky_color': sky, 'water_color': 0x6A5AC8, 'water_fog_color': fog, 'particle': {'options': {'type': 'minecraft:' + dust}, 'probability': .004}}})
        own = SEAMS[k][0]; count = lambda a, z: [{'function': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': a, 'max': z}}]
        e = lambda i, w, a, z: {'type': 'minecraft:item', 'name': i if ':' in i else 'minecraft:' + i, 'weight': w, 'functions': count(a, z)}; t = lambda n, w, a, z: {'type': 'minecraft:tag', 'name': f'{ID}:{n}', 'expand': True, 'weight': w, 'functions': count(a, z)}
        js(D + f'{ID}/loot_table/worldeater/seam_{k}.json', {'type': 'minecraft:chest', 'pools': [{'rolls': 1, 'entries': [*(e(*o) for o in own), e(f'{ID}:raw_beltium', 3, 1, 2), e(f'{ID}:star_shard', 3, 1, 2), t(f'seam/{k}', 7, 2, 5), t(f'seam/{k}_rare', 2, 1, 2)]}]})
def lost_tags(tag, ID):
    opt = lambda l: ({'id': i, 'required': False} for i in l)
    for k, (_, common, rare) in SEAMS.items(): tag('item', f'{ID}:seam/{k}', *opt(common)); tag('item', f'{ID}:seam/{k}_rare', *opt(rare))
    tag('item', f'{ID}:seam/own_rock', *opt(OWN_ROCK)); tag('item', f'{ID}:worldeater_picks', 'minecraft:glowstone_dust', 'minecraft:ender_pearl', *opt(PICKS))
