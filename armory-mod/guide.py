"""The Star Armory chapters of the Da World Guide, the one book for all our mods (its window and item are in IronStar Industries). Run inside gen.py. In a text, *word* is shown in amber."""
import json
ID = 'stararmory'; S = ID + ':'; W = 'starwrought:'; I = 'ironstar:'
TABS = [('The three sets', 'tide_helmet'), ('Spell gear', 'belt_book'), ('The black hole', 'omni_helmet')]
C = []
def ch(tab, id, title, icon, *pages, make=''): C.append((tab, id, title, icon, pages, make.split()))
def arms(s): return ' '.join(f'{s}_{k}' for k in ('weapon', 'bow', 'shield', 'mace', 'tool'))
def plate(s): return ' '.join(f'{s}_{k}' for k in ('helmet', 'chestplate', 'leggings', 'boots'))
def cloth(s): return ' '.join(f'{s}_{k}' for k in ('hood', 'robe', 'skirt', 'shoes', 'book'))
ch(0, 'welcome', 'Star Armory', 'fault_helmet',
 ('Each of the three giants brings up a metal that nothing else does. Here it becomes *armor, weapons, tools* and *spell gear*.\n\nEverything is made at the *Parts Bench*, and mended with its own metal on an anvil.', 'tide_helmet belt_helmet fault_helmet'),
 ('*1.* Leviathan: Tidesteel\n*2.* Worldeater: Beltium\n*3.* Faultbreaker: Faultsteel\n\nEach is stronger than the one before. You can skip one, but the *black hole set* wants all three.\n\nWear *all four pieces* for what a set can do. The powers strike monsters only: never players, pets or villagers.', ''))
ch(0, 'tide', 'Leviathan armor', 'tide_chestplate',
 ('Out of Tidesteel and Abyssite, with an *Abyssal Heart* in the chest.\n\nThe whole set: *breathe, see and swim fast* under water. Once a second your hit pushes a *wave* through the monsters around.', plate('tide')), make=plate('tide'))
ch(0, 'tide_arms', 'Leviathan weapons', 'tide_weapon',
 ('*Trident:* right-click pulls the monster you look at to you, from up to 24 blocks away.\n\n*Bow:* arrows push a wave.\n*Shield:* blocking pushes monsters back.\n*Mace:* the farther you fall, the harder it hits.', 'tide_weapon tide_bow tide_shield tide_mace'),
 ('*Universal Tool:* pickaxe, axe, shovel and hoe in one. Sneak and right-click the air: it digs one block or *3 by 3*.\n\nHold sneak while digging to take a single block.', 'tide_tool'), make=arms('tide'))
ch(0, 'belt', 'Worldeater armor', 'belt_chestplate',
 ('Out of Beltium and Coreglass.\n\nThe whole set: *no fire and no knockback*. What hurts you *heats the core*. At 40 damage it bursts, burns every monster within 6 blocks, and starts over.', plate('belt')), make=plate('belt'))
ch(0, 'belt_arms', 'Worldeater weapons', 'belt_weapon',
 ('*Wheel Hammer:* slow and heavy, and a pickaxe that digs up to *7 by 7*. Sneak and right-click the air to change how wide.\n\n*Bow:* arrows burst into flames.\n*Shield:* blocking burns the monster.', 'belt_weapon belt_bow belt_shield'),
 ('*Mace:* the farther you fall, the harder it hits.\n\n*Universal Tool:* digs up to *5 by 5*.', 'belt_mace belt_tool'), make=arms('belt'))
ch(0, 'fault', 'Faultbreaker armor', 'fault_chestplate',
 ('Out of Faultsteel and Fault Shards. The strongest of the three.\n\nThe whole set: a fall never hurts you. Landing *cracks the ground* and throws monsters up. *Every fifth hit strikes twice.*', plate('fault')), make=plate('fault'))
ch(0, 'fault_arms', 'Faultbreaker weapons', 'fault_weapon',
 ('*Split Blade:* right-click sends a crack *16 blocks* along the ground. It follows steps up and down.\n\n*Bow:* arrows strike a second time.\n*Shield:* blocking gives part of the damage back.', 'fault_weapon fault_bow fault_shield'),
 ('*Mace:* the farther you fall, the harder it hits.\n\n*Universal Tool:* digs up to *5 by 5*.', 'fault_mace fault_tool'), make=arms('fault'))
ch(1, 'robes', 'Robes and spell books', 'tide_robe',
 ('Robes protect less than armor, but they feed your *spells*, and they carry the same powers as the armor of their set.\n\nThey work with *Iron\'s Spells* and *Ars Nouveau* at the same time.', 'tide_robe belt_robe fault_robe'),
 ('Four robes give\n\n*Tidecaller:* +200 mana, +20% power\n*Starweaver:* +350 mana, +30% power\n*Faultseer:* +500 mana, +40% power\n\nThe *spell book* of the set, worn on your belt, adds half as much again. It holds 13, 14 or 15 spells for Iron\'s Spells.', 'tide_book belt_book fault_book'))
for s, n in (('tide', 'Tidecaller'), ('belt', 'Starweaver'), ('fault', 'Faultseer')): ch(1, s + '_robes', n, s + '_hood', (f'Mostly Sealed Cloth, with a little of the metal, and more of the gem than armor takes.\n\nThe floating stone over the book is a small singularity. It grows with every set.', cloth(s)), make=cloth(s))
ch(2, 'hole', 'The black hole set', 'omni_chestplate',
 ('All three sets, melted into one around a *Cosmic Black Hole*.\n\nEach piece takes the same piece of all three sets, and *one Cosmic Black Hole*. The *Voidwalker\'s Crown* and *The Unmaker* already have theirs inside: they become the helmet and the tool.', W + 'cosmic_black_hole omni_helmet omni_tool'),
 ('Made in the *Star Forge*. It never wears out.\n\nEnchantments do *not* carry over from the gear that goes in, so take them off first.', W + 'star_forge'), make='')
ch(2, 'hole_armor', 'Wearing a black hole', 'omni_helmet',
 ('All four pieces, armor or robes or some of each:\n\n*Nothing can hurt you.*\n*Fly* freely.\nNever go hungry.\nThe void carries you back.\nAll three set powers at once.', plate('omni')),
 ('With all four *robes*, spells cost *no mana* at all.\n\nIn the *Hollow Rift* its protection sleeps, and no black hole opens. The bosses there have to be beaten.', cloth('omni')), make=plate('omni') + ' ' + cloth('omni'))
ch(2, 'hole_arms', 'Black hole weapons', 'omni_weapon',
 ('*Blade:* right-click opens a *black hole* where you look, every 15 seconds. It drags monsters in from 11 blocks around and crushes them.\n\n*Bow:* needs no arrows. Every 8 seconds a shot opens a smaller one.', 'omni_weapon omni_bow'),
 ('*Shield:* does what all three do, and gives double the damage back.\n\n*Universal Tool:* breaks *anything*, up to 7 by 7. What nothing else can break it takes one at a time.\n\nBlack holes never touch a block, and claimed land stays safe.', 'omni_shield omni_mace omni_tool'), make=arms('omni'))
def build(A, D, L, made):
    out = []; have = {k.split('.', 2)[2] for k in L if k.startswith(f'item.{ID}.') and '.tip' not in k}
    def real(i): i = i if ':' in i else S + i; n, q = i.split(':'); assert n != ID or q in have, i; return i
    for n, (t, _) in enumerate(TABS): L[f'{ID}.guide.tab.{n}'] = t
    L[f'{ID}.guide.book'] = 'Star Armory'
    for tab, id, title, icon, pages, make in C:
        L[f'{ID}.guide.{id}'] = title; ps = []
        for k, (t, items) in enumerate(pages):
            assert t.count('*') % 2 == 0, (id, k); assert len(t) < 420, (id, k, len(t)); L[f'{ID}.guide.{id}.{k + 1}'] = t; q = {'text': f'{ID}.guide.{id}.{k + 1}'}
            if items: q['items'] = [real(i) for i in items.split()]
            ps.append(q)
        assert set(make) <= set(made); out.append(dict(id=S + id, name=f'{ID}.guide.{id}', tab=tab, icon=real(icon), blocks=[], pages=ps, make=[S + m for m in make]))
    left = set(made) - {m.split(':')[1] for c in out for m in c['make']}; assert not left, left
    json.dump({'name': f'{ID}.guide.book', 'icon': S + 'fault_helmet', 'tabs': [{'name': f'{ID}.guide.tab.{n}', 'icon': real(i)} for n, (_, i) in enumerate(TABS)], 'chapters': out}, open(A + 'guide.json', 'w', encoding='utf-8', newline='\n'), indent=1); print('guide:', len(out), 'chapters')
