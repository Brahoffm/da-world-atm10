"""Writes the names, item views, tags, recipes and guide pages of Star Armory: python gen.py. The models come from design/export.html."""
import json, os, shutil
ID = 'stararmory'; here = os.path.dirname(os.path.abspath(__file__)); R = here + '/src/main/resources/'; A = R + f'assets/{ID}/'; D = R + 'data/'
for d in (A + 'models', A + 'lang', D): shutil.rmtree(d, ignore_errors=True)
def put(p, o): os.makedirs(os.path.dirname(p), exist_ok=True); json.dump(o, open(p, 'w', encoding='utf-8', newline='\n'), indent=1, ensure_ascii=False)
L = {f'{ID}.tab': 'Star Armory', f'{ID}.wide': 'Digs %s by %s', f'{ID}.asleep': 'The black hole sleeps in the Hollow Rift', f'{ID}.book.alone': 'It needs a mod with spells to read it', f'entity.{ID}.black_hole': 'Black Hole'}
SETS = dict(tide='Leviathan', belt='Worldeater', fault='Faultbreaker', omni='Black Hole'); ROBES = dict(tide='Tidecaller', belt='Starweaver', fault='Faultseer', omni='Black Hole')
PLATE = dict(helmet='Helmet', chestplate='Chestplate', leggings='Leggings', boots='Boots'); CLOTH = dict(hood='Hood', robe='Robe', skirt='Skirt', shoes='Shoes'); ARMS = 'weapon bow shield mace tool book'.split()
NAMED = {('tide', 'weapon'): 'Leviathan Trident', ('belt', 'weapon'): 'Worldeater Wheel Hammer', ('fault', 'weapon'): 'Faultbreaker Split Blade', ('omni', 'weapon'): 'Black Hole Blade'}
TOOL = dict(bow='Bow', shield='Shield', mace='Mace', tool='Universal Tool', book='Spell Book')
for s, n in SETS.items():
    for k, v in PLATE.items(): L[f'item.{ID}.{s}_{k}'] = f'{n} {v}'
    for k, v in CLOTH.items(): L[f'item.{ID}.{s}_{k}'] = f'{ROBES[s]} {v}'
    for k in ARMS: L[f'item.{ID}.{s}_{k}'] = NAMED.get((s, k)) or (f'{ROBES[s]} {TOOL[k]}' if k == 'book' else f'{n} {TOOL[k]}')
def lines(key, *t):
    for k, x in enumerate(t): L[f'{key}.{k}'] = x
MANA = dict(tide=(200, 20), belt=(350, 30), fault=(500, 40), omni=(1500, 100))
lines(f'{ID}.set.tide', 'Whole set:', 'Breathe, see and swim fast under water', 'Your hits push a wave through the monsters around')
lines(f'{ID}.set.belt', 'Whole set:', 'No fire and no knockback', 'What hurts you heats the core. At 40 damage it bursts')
lines(f'{ID}.set.fault', 'Whole set:', 'Landing cracks the ground instead of hurting you', 'Every fifth hit strikes twice')
lines(f'{ID}.set.omni', 'Whole set, armor or robes:', 'Nothing can hurt you, and you never go hungry', 'Fly freely, and the void carries you back', 'The powers of all three sets at once', 'Its protection sleeps in the Hollow Rift')
for s in ('tide', 'belt', 'fault'): lines(f'{ID}.set.{s}_robe', 'Whole set of robes:', f'+{MANA[s][0]} mana and +{MANA[s][1]}% spell power', *[L[f'{ID}.set.{s}.{k}'] for k in (1, 2)])
lines(f'{ID}.set.omni_robe', 'Whole set, armor or robes:', *[L[f'{ID}.set.omni.{k}'] for k in range(1, 4)], 'All four robes: spells cost no mana')
def tip(i, *t):
    for k, x in enumerate(t): L[f'item.{ID}.{i}.tip{k + 1}'] = x
tip('tide_weapon', 'Right-click: pull the monster you look at to you'); tip('belt_weapon', 'A pickaxe that digs up to 7 by 7', 'Sneak and right-click the air to change how wide'); tip('fault_weapon', 'Right-click: send a crack along the ground')
tip('omni_weapon', 'Right-click: open a black hole where you look', 'It drags monsters in and crushes them')
tip('tide_bow', 'Its arrows push a wave where they hit'); tip('belt_bow', 'Its arrows burst into flames'); tip('fault_bow', 'Its arrows strike a second time'); tip('omni_bow', 'Needs no arrows', 'Every 8 seconds a shot opens a small black hole')
tip('tide_shield', 'Blocking pushes monsters back'); tip('belt_shield', 'Blocking sets the monster on fire'); tip('fault_shield', 'Blocking gives part of the damage back'); tip('omni_shield', 'Blocking pushes back, burns, and gives double the damage back')
for s in SETS: tip(s + '_mace', 'The farther you fall, the harder it hits'); tip(s + '_tool', 'Pickaxe, axe, shovel and hoe in one', 'Sneak and right-click the air to change how wide', *(['Breaks what nothing else can'] if s == 'omni' else [])); tip(s + '_book', f'On your belt: +{MANA[s][0] // 2} mana and +{MANA[s][1] // 2}% spell power')

# ---- how each item is turned in each view; what fills the view is in client/GearItems.java
def view(r=(0, 0, 0), t=(0, 0, 0), s=1): return dict(rotation=list(r), translation=list(t), scale=[s] * 3)
BASE = dict(parent='builtin/entity', gui_light='front', textures=dict(particle='minecraft:block/netherite_block')); REST = dict(ground=view(t=(0, 2, 0), s=.5), fixed=view(r=(0, 180, 0)), head=view(r=(0, 180, 0), t=(0, 13, 7)))
HELD = dict(thirdperson_righthand=view((0, -90, 55), (0, 4, .5), .85), thirdperson_lefthand=view((0, 90, -55), (0, 4, .5), .85), firstperson_righthand=view((0, -60, 60), (0, 4.6, -1), .68), firstperson_lefthand=view((0, 60, -60), (0, 4.6, -1), .68))
BOW = dict(thirdperson_righthand=view((-80, 260, -40), (-1, -2, 2.5), .9), thirdperson_lefthand=view((-80, -280, 40), (-1, -2, 2.5), .9), firstperson_righthand=view((0, -90, 25), (1.13, 3.2, 1.13), .68), firstperson_lefthand=view((0, 90, -25), (1.13, 3.2, 1.13), .68))
SHIELD = dict(thirdperson_righthand=view((0, 90, 0), (10, 6, -4)), thirdperson_lefthand=view((0, 90, 0), (10, 6, 12)), firstperson_righthand=view((0, 180, 5), (-10, 2, -10), 1.25), firstperson_lefthand=view((0, 180, 5), (10, 0, -10), 1.25))
RAISED = dict(thirdperson_righthand=view((45, 155, 0), (-3.49, 11, -2)), thirdperson_lefthand=view((45, 155, 0), (11.51, 7, 2.5)), firstperson_righthand=view((0, 180, -5), (-15, 5, -11), 1.25), firstperson_lefthand=view((0, 180, -5), (5, 5, -11), 1.25))
CARRY = dict(thirdperson_righthand=view((0, 0, 0), (0, 3, 1), .55), thirdperson_lefthand=view((0, 0, 0), (0, 3, 1), .55), firstperson_righthand=view((0, -10, 5), (1.1, 3.2, 1.1), .6), firstperson_lefthand=view((0, 10, -5), (1.1, 3.2, 1.1), .6))
def model(i, hand, gui, **more): put(A + f'models/item/{i}.json', BASE | dict(display=REST | hand | dict(gui=gui)) | more)
for s in SETS:
    for k in (*PLATE, *CLOTH): model(f'{s}_{k}', CARRY, view((14, 28, 0)))
    for k in ('weapon', 'mace', 'tool'): model(f'{s}_{k}', HELD, view((0, 20, 0)))
    model(s + '_bow', BOW, view((0, 20, 0))); model(s + '_book', CARRY, view((0, 18, 0)))
    model(s + '_shield', SHIELD, view((8, 22, 0)), overrides=[dict(predicate=dict(blocking=1), model=f'{ID}:item/{s}_shield_raised')]); model(s + '_shield_raised', RAISED, view((8, 22, 0)))

# ---- tags
def tag(p, *v): f = D + p + '.json'; old = json.load(open(f))['values'] if os.path.exists(f) else []; put(f, dict(replace=False, values=old + list(v)))
def ours(*k, sets=SETS): return [f'{ID}:{s}_{q}' for s in sets for q in k]
for t, p, c in zip(('head', 'chest', 'leg', 'foot'), PLATE, CLOTH): tag(f'minecraft/tags/item/{t}_armor', *ours(p, c))
blades = ours('weapon', sets=('tide', 'fault', 'omni')); hammer = f'{ID}:belt_weapon'
tag('minecraft/tags/item/swords', *blades); tag('minecraft/tags/item/pickaxes', hammer, *ours('tool'))
for t in ('axes', 'shovels', 'hoes'): tag(f'minecraft/tags/item/{t}', *ours('tool'))
tag('minecraft/tags/item/enchantable/bow', *ours('bow')); tag('minecraft/tags/item/enchantable/mace', *ours('mace')); tag('minecraft/tags/item/enchantable/sharp_weapon', hammer); tag('minecraft/tags/item/enchantable/durability', *ours('bow', 'shield', 'mace', sets=('tide', 'belt', 'fault')))
tag('minecraft/tags/item/enchantable/vanishing', *ours('bow', 'shield', 'mace')); tag('c/tags/item/tools/shield', *ours('shield')); tag('c/tags/item/tools/bow', *ours('bow')); tag('c/tags/item/tools/mace', *ours('mace')); tag('c/tags/item/tools/melee_weapon', *blades, hammer, *ours('mace')); tag('c/tags/item/tools/mining_tool', hammer, *ours('tool')); tag('c/tags/item/tools/ranged_weapon', *ours('bow'))
tag('curios/tags/item/spellbook', *ours('book')); tag(f'{ID}/tags/block/mineable/all', *(f'#minecraft:mineable/{t}' for t in ('pickaxe', 'axe', 'shovel', 'hoe')))

# ---- recipes: the first three sets at IronStar's Parts Bench, the last one in Starwrought's Star Forge
S = 'ironstar:'; W = 'starwrought:'
METAL = dict(tide='tidesteel', belt='beltium', fault='faultsteel'); GEM = dict(tide='abyssite', belt='coreglass', fault='fault_shard'); RARE = dict(tide='abyssal_heart', belt='core_processor', fault='fault_processor')
# how much of the metal, the gem, and what else; the rare part is what makes it more than plates
NEED = dict(helmet=(5, 3, {}), chestplate=(8, 5, {'RARE': 1}), leggings=(7, 4, {}), boots=(4, 2, {}), hood=(2, 3, {'sealed_cloth': 5}), robe=(3, 5, {'sealed_cloth': 8, 'RARE': 1}), skirt=(2, 4, {'sealed_cloth': 7}), shoes=(1, 2, {'sealed_cloth': 4}),
            weapon=(8, 6, {'rod': 2, 'RARE': 1}), bow=(5, 3, {'minecraft:string': 3}), shield=(9, 4, {}), mace=(8, 4, {'rod': 1}), tool=(9, 5, {'rod': 2}), book=(3, 8, {'minecraft:book': 1, 'RARE': 1}))
MADE = []
for s in METAL:
    for k, (m, g, more) in NEED.items():
        i = [dict(tag=f'c:ingots/{METAL[s]}', count=m), dict(item=S + GEM[s], count=g)]
        for q, n in more.items(): i.append(dict(tag=f'c:rods/{METAL[s]}', count=n) if q == 'rod' else dict(item=S + RARE[s] if q == 'RARE' else q if ':' in q else S + q, count=n))
        if s == 'tide' and len(i) < 5: i.append(dict(item='minecraft:netherite_ingot', count=1))
        put(D + f'{ID}/recipe/{s}_{k}.json', dict(type='ironstar:bench', time=1, **{'in': i}, result=dict(id=f'{ID}:{s}_{k}', count=1))); MADE.append(f'{s}_{k}')
CORE = dict(helmet='voidwalker_crown', chestplate='cosmic_chestplate', leggings='cosmic_leggings', boots='cosmic_boots', weapon='starfall_blade', tool='the_unmaker')
for k in NEED:
    d = CORE.get(k, 'black_hole_singularity'); own = d in ('voidwalker_crown', 'the_unmaker')          # those two were made with a Cosmic Black Hole already: one to a piece
    put(D + f'{ID}/recipe/omni_{k}.json', dict(type='starwrought:forging', pattern=['VSKSV', 'SABCS', 'K O K', 'S D S', 'VSKSV'], key=dict(V=dict(item=W + 'void_alloy'), S=dict(item=W + 'stellar_alloy'), K=dict(item=W + 'star_core'), A=dict(item=f'{ID}:tide_{k}'), B=dict(item=f'{ID}:belt_{k}'), C=dict(item=f'{ID}:fault_{k}'),
        O=dict(item=W + ('rift_essence' if own else 'cosmic_black_hole')), D=dict(item=W + d)), result=dict(id=f'{ID}:omni_{k}', count=1), time=2400, power=833334)); MADE.append('omni_' + k)

import guide; guide.build(A, D, L, MADE)
put(A + 'lang/en_us.json', L)
# an empty picture for the game's own armor drawing: ours is drawn by client/GearLayer.java
import struct, zlib
def blank(p, w, h): os.makedirs(os.path.dirname(p), exist_ok=True); c = lambda t, d: struct.pack('>I', len(d)) + t + d + struct.pack('>I', zlib.crc32(t + d)); open(p, 'wb').write(b'\x89PNG\r\n\x1a\n' + c(b'IHDR', struct.pack('>IIBBBBB', w, h, 8, 6, 0, 0, 0)) + c(b'IDAT', zlib.compress((b'\0' * (w * 4 + 1)) * h, 9)) + c(b'IEND', b''))
for n in (1, 2): blank(A + f'textures/models/armor/blank_layer_{n}.png', 64, 32)
print(len(MADE), 'recipes,', len(L), 'texts')
