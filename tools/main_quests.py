"""Chapters 3 and 4 of the main questline, our own: the road to a Cosmic Black Hole, and the eight things without end made from it.
our_quests.py writes them. Quests look as there; an item without a mod is Starwrought's. Never change an id once it is live."""
MAIN = '2084F3F6FB861C5B'
KINDS = {'matter': 'Matter', 'tidal': 'Tidal', 'light': 'Light', 'living': 'Living', 'soul': 'Soul'}

def cosmic():
    Q = {}; q = Q.__setitem__
    q('start', (0, -15, [], ['star_forge'], 500, [('void_alloy', 4)], '&dThe hardest thing there is', 'A &dCosmic Black Hole&r takes 81 parts and everything you have learned. Each road on this page brings one group of them. Walk them in any order. All of it comes together in a &6Star Forge&r.', 'gear', 'cosmic_black_hole'))
    # ---- top: the eight big machines and their relics
    M = [('drill', 'meteor_drill', 'fallen_core', 'about four hours'), ('dome', 'biodome', 'eternal_seed', 'about four hours'), ('salvage', 'salvage_beacon', 'drifter_compass', 'about an hour'), ('foundry', 'star_foundry', 'undying_ember', 'about four hours'),
         ('rift', 'rift_extractor', 'rift_shard', 'about ten minutes'), ('forge', 'star_forge', 'first_spark', 'about 50 minutes'), ('reactor', 'hollow_reactor', 'captured_horizon', 'about four hours'), ('press', 'singularity_press', 'folded_space', 'about four hours')]
    q('fast', (-7.5, -12, ['start'], [('speed_rune', 3)], 250, [('speed_rune', 1)], 'Hurry up', 'Every big machine leaves a relic after a long time at work. Speed Runes do more work in the same time, so the relic comes sooner too. Each machine takes three.'))
    for k, (n, m, r, t) in enumerate(M):
        x = -5.25 + 1.5 * k
        q('m_' + n, (x, -12, ['start'], [m], 250, [], None, {'forge': 'You have one already. It leaves a relic of its own, too.', 'reactor': 'Burns singularities and other matter for power. It works for its relic as long as it burns.', 'press': 'Works all through this chapter, so its relics come by themselves.'}.get(n, 'Build it and keep it busy. Only time at work counts.')))
        q('r_' + n, (x, -10.5, ['m_' + n], [r], 1000, [], None, f'Its first comes after {t} of work without runes. ' * bool(t) + 'Point at the circle in the machine\\\'s window to see how far it is.'))
        q('f_' + n, (x, -9, ['r_' + n], [(r, 4)], 2000, [], None, 'Four of them go into the last recipe. A second machine halves the wait.'))
    q('relics', (0, -5, ['f_' + n for n, *_ in M], [(r, 4) for _, _, r, _ in M], 5000, [('minecraft:nether_star', 2)], '&6Work remembered', 'Four relics of each of the eight big machines. 32 of the 81 parts.', 'big', 'first_spark'))
    # ---- left: five kinds of singularity, plain to 5x
    q('press', (-19, 0, ['start'], ['singularity_press'], 250, [], '&bFive at the top', 'You need one 5x of every kind, and many of 3x for the Black Holes. That is the longest road here, so let the presses run from the first day.', 'gear', 'matter_singularity_5'))
    FEED = {'matter': ('compressed_cobblestone_4', None, 'Compressed blocks count for all that is inside, so a press fills much faster.'), 'tidal': ('rune_hatch', 'Liquids by pipe', 'Set into a press, a Rune Hatch lets a pipe pour liquids in.'), 'light': ('star_cell', 'Pure power', 'Switch a press to power, and all you give it becomes Light. Or feed it spent fuel.'),
            'living': ('biodome', 'A garden that never sleeps', 'Crops, wood and food count as Living. A Biodome brings them day and night.'), 'soul': ('soul_lantern', None, 'Catches the souls of all that dies within 16 blocks. Set it in your mob farm.')}
    for row, (k, name) in enumerate(KINDS.items()):
        y = -3 + 1.5 * row; i, t, text = FEED[k]; q(k + '_feed', (-17.5, y, ['press'], [i], 100, [], t, text))
        for s in range(6):
            n = f'{k}_singularity' + (f'_{s}' if s else '')
            q(f'{k}{s}', (-16 + 1.5 * s, y, [f'{k}{s - 1}' if s else k + '_feed'], [n], [250, 500, 750, 1000, 2000, 4000][s], [], None, ['128,000 points in one press, and at least 51% of them of this kind.', 'Five plain ones in a press. Or set the press to 1x and feed it the full amount.', 'Five of 1x. 25 plain ones are in here.', 'Five of 2x. A Black Hole takes one 3x of each kind, so keep making these.', 'Five of 3x. Burned in a Hollow Reactor it would be a waste. Hold on to it.', f'Five of 4x: 3,125 plain ones in one. The last recipe takes one 5x {name}.'][s], 'big' if s == 5 else ''))
    q('fives', (-5, 0, [k + '5' for k in KINDS], [k + '_singularity_5' for k in KINDS], 5000, [('minecraft:nether_star', 2)], '&bAll five skies', 'One 5x of every kind.', 'big', 'light_singularity_5'))
    # ---- right: the bosses and the Black Holes
    q('gate', (18, 0, ['start'], 'check', 0, [], '&5Back into the Hollow', 'The Black Holes take 20 relics from each boss of the &5Hollow Rift&r. You need not wait for Monday: a &dCall&r wakes the boss you want, as often as you like. Tick this once you know the way in.', 'gear', 'minecraft:crying_obsidian'))
    q('looting', (18, -1.5, ['gate'], 'check', 0, [], '&6Twice the spoils', 'Looting works on the bosses. Each level on the weapon in your hand is a 20% chance of a second relic, so Looting V always brings two. Tick this once your weapon has it.', '', 'minecraft:enchanted_book'))
    for row, (b, r, c, t) in enumerate((('unmade', 'unmade_heart', 'a Matter Singularity, 16 Void Matter and 8 Eyes of Ender', 'Cut down its eight tentacles, then both arms, then strike the eye.'), ('devourer', 'devourer_fang', 'a Tidal Singularity, 16 Void Matter and 4 Shulker Shells', 'Only its head can be hurt. Get off the glowing line before it bursts out.'), ('echo', 'echo_mirror', 'a Soul Singularity, 16 Void Matter and 4 Echo Shards', 'Jump the rings, and do not hit it while it guards.'))):
        y = -1.5 + 1.5 * row
        q('call_' + b, (16.5, y, ['gate'], ['dwquests:call_' + b], 500, [], None, f'Fused from {c}. Use it on the arena in the Rift, and the boss wakes ten seconds later.'))
        q('r_' + b, (15, y, ['call_' + b], [r], 1000, [('minecraft:golden_apple', 4)], None, t + ' Everyone who fought gets a relic, a Hollow Mark and a Sigil.'))
        q('f_' + b, (13.5, y, ['r_' + b], [(r, 5)], 2000, [('minecraft:enchanted_golden_apple', 1)], None, 'Enough for a Black Hole 1x. The whole recipe takes four times as many.'))
    B = ['unmade', 'devourer', 'echo']
    q('hole', (11.5, 0, ['r_' + b for b in B], ['black_hole_singularity'], 2000, [('rift_essence', 1)], None, 'One relic of each boss and one 3x of each kind, in the Star Forge. Ten minutes of work.', 'big'))
    q('hole5', (10, 0, ['hole'] + ['f_' + b for b in B], [('black_hole_singularity', 5)], 3000, [], 'Five of them', 'Put all five in a Singularity Press.'))
    q('one', (8.5, 0, ['hole5'], ['black_hole_singularity_1'], 5000, [('rift_essence', 2)], None, 'Five Black Holes in one. One of four.', 'big'))
    q('two', (7, 0, ['one'], [('black_hole_singularity_1', 2)], 5000, [('rift_essence', 2)], 'Halfway there', 'Ten Black Holes gone into these. Ten to go.'))
    q('four', (5, 0, ['two'], [('black_hole_singularity_1', 4)], 10000, [('minecraft:enchanted_golden_apple', 2)], '&5The dark between', 'Four Black Holes 1x: 20 Black Holes, and 20 relics of every boss.', 'big', 'black_hole_singularity_1'))
    # ---- top right: void metal and cores
    q('marks', (17, -8, ['start'], [('dwquests:hollow_mark', 6)], 500, [], None, 'Two for each Void Ingot. Every boss you call back leaves one, and the Hollow Merchant gives one for each gift you bring.'))
    q('seals', (15.5, -8, ['marks'], [('dwquests:hollow_seal', 3)], 500, [], None, 'The Hollow Merchant sells them for 8 &6Sigils&r each.'))
    q('ingots', (14, -8, ['seals'], [('dwquests:void_ingot', 3)], 3000, [('minecraft:echo_shard', 8)], None, 'Two Marks, a Seal, Rift Essence and more for each, in the Star Forge.', 'big'))
    q('alloy', (17, -6.5, ['start'], [('void_alloy', 12)], 500, [('void_matter', 8)], None, 'Every Black Hole takes twelve. Give your Void Collectors Speed and Fortune Runes.'))
    q('crystal', (15.5, -6.5, ['alloy'], [('void_crystal', 9)], 500, [('void_matter', 8)], None, 'Every Black Hole takes nine.'))
    q('cores', (14, -6.5, ['crystal'], [('star_core', 8)], 1000, [], None, 'Eight for the last recipe, and four for every Black Hole.'))
    q('void', (5, -5, ['ingots', 'cores'], [('dwquests:void_ingot', 3), ('star_core', 8)], 3000, [('minecraft:nether_star', 1)], '&5Void and starlight', 'Three Void Ingots and eight Star Cores, laid aside for the last recipe.', 'big', 'dwquests:void_ingot'))
    # ---- bottom: one treasure from each of twelve other mods
    P = [('draconic', ['draconicevolution:awakened_core', 'Fusion crafting turns Draconium into something that is awake.'], [('draconicevolution:large_chaos_frag', 2), 'Break the Chaos Crystal far out in the End. The Chaos Guardian will object. One of its shards comes apart into nine of these.'], ['draconicevolution:chaotic_core', 'Fusion crafting with draconic injectors.']),
         ('mekanism', ['mekanism:pellet_polonium', 'Made from the nuclear waste of a Fission Reactor.'], ['mekanism:sps_casing', 'The Supercritical Phase Shifter turns polonium into antimatter. It takes a great deal of power.'], ['mekanism:pellet_antimatter', 'Crystallize 1,000 mB of antimatter.']),
         ('industrial', [('modern_industrialization:quantum_circuit', 8), 'The last circuit of the electric age.'], ['modern_industrialization:singularity', 'An Implosion Compressor, the densest ball of metal there is, and 64 nukes.'], ['modern_industrialization:quantum_upgrade', 'Put together in an Assembler, with a little UU Matter.']),
         ('powah', ['powah:energizing_orb', 'Set Energizing Rods around it.'], ['powah:blazing_crystal_block', 'Nine Blazing Crystals.'], ['powah:crystal_nitro', 'A Nether Star, two blocks of redstone and a block of Blazing Crystal in the orb. It takes 20 million FE.']),
         ('advanced', [('advanced_ae:quantum_processor', 4), 'Pressed in an Inscriber like any other processor.'], [('ae2:cell_component_256k', 3), 'The largest of the plain storage parts.'], ['advanced_ae:quantum_storage_component', 'All of it on one crafting table.']),
         ('mystical', ['mysticalagriculture:awakening_altar', 'Four pedestals and four essence vessels stand around it.'], [('mysticalagriculture:cognizant_dust', 4), 'Kill the Wither or the Ender Dragon with an Essence Weapon that has Mystical Enlightenment.'], ['mysticalagriculture:awakened_supremium_essence', 'Awaken a block of Supremium on the altar, then take it apart.']),
         ('arcane', ['forbidden_arcanus:hephaestus_forge_tier_3', 'The ritual needs a Hephaestus Forge of tier 3.'], ['forbidden_arcanus:stellarite_piece', 'One is enough.'], ['forbidden_arcanus:eternal_stella', 'Made by a ritual in the forge, for aureal, blood and a soul.']),
         ('dire', ['justdirethings:gooblock_tier4', 'The fourth and hungriest goo.'], ['justdirethings:raw_eclipsealloy', 'Let the goo spread over a Block of Netherite, then mine what is left.'], ['justdirethings:eclipsealloy_ingot', 'Smelt it.']),
         ('deep', None, [('minecraft:echo_shard', 4), 'Look in the chests of an Ancient City. Walk softly.'], ['deeperdarker:heart_of_the_deep', 'Or do not walk softly: only the Warden has one.']),
         ('citadel', None, ['cataclysm:void_eye', 'Throw it in the End, and it shows the way to a Ruined Citadel.'], ['cataclysm:void_core', 'The Ender Golem in the citadel carries it.']),
         ('oritech', ['oritech:fluxite', 'Point an Oritech laser at an Amethyst Cluster.'], [('oritech:superconductor', 4), 'Put together in an Oritech Assembler.'], ['oritech:overcharged_crystal', 'Made on a crafting table from what you have, an Advanced Battery and a block of amethyst.']),
         ('ars', ['ars_nouveau:ritual_wilden_summon', 'Burned in a Ritual Brazier, it calls the Wilden.'], [['ars_nouveau:wilden_spike', 'ars_nouveau:wilden_horn', 'ars_nouveau:wilden_wing'], 'Add one of each to the ritual, and the Wilden Chimera comes. It breaks blocks, so do it away from home.'], ['ars_nouveau:wilden_tribute', 'Only the Wilden Chimera has one.'])]
    last = []
    for k, (n, *steps) in enumerate(P):
        x = -8.25 + 1.5 * k; up = 'start'
        for s, (y, st) in enumerate(zip((12, 10.5, 9), steps)):
            if not st: continue
            i, text = st; many = isinstance(i, list); key = f'{n}{s + 1}'
            q(key, (x, y, [up], i if many else [i], [250, 500, 2000][s], [], 'Spike, horn and wing' if many else None, text, 'big' if s == 2 else '')); up = key
        last.append(up)
    q('parts', (0, 5, last, [p[3][0] for p in P], 5000, [('minecraft:nether_star', 2)], '&6From every corner', 'One treasure from each of twelve other roads.', 'big', 'draconicevolution:chaotic_core'))
    # ---- bottom left: the three giants
    q('catalyst', (-18.5, 8, ['start'], [('void_alloy', 8)], 250, [], '&6Bait for giants', 'Each giant of IronStar Industries has a violet slot for a catalyst. It uses one up every ten minutes of work. Void Alloy works. A &5Void Ingot&r works best, and finds what you are after about once in twelve.', 'gear', 'ironstar:rig_hammer'))
    for row, (n, i, t) in enumerate((('leviathan', 'drowned_moon', 'The &6Leviathan&r stands in deep ocean. Finish all its stages and give it catalysts.'), ('worldeater', 'planet_seed', 'The &6Worldeater&r digs in the Shattered Belt. Finish all its stages and give it catalysts.'), ('faultbreaker', 'first_ember', 'The &6Faultbreaker&r cracks the ground open. Finish all its stages and give it catalysts.'))):
        y = 6.5 + 1.5 * row; q(n, (-16.5, y, ['catalyst'], 'adv:ironstar:' + n, 1000, [], None, t, '', f'ironstar:{n}_controller')); q(i, (-15, y, [n], ['ironstar:' + i], 3000, [('minecraft:diamond_block', 2)], None, 'Very rare, and found nowhere else. Leave the giant running with a catalyst in its slot.', 'big'))
    for row, (n, t) in enumerate((('shadesteel', 'Nightsteel, Bellsteel and Rigsteel dust in an Arc Kiln.'), ('faultsteel', 'Skysteel, Shadesteel and Faultlight in a Melt Forge.'))):
        y = 11 + 1.5 * row; q(n, (-16.5, y, ['start'], [f'ironstar:{n}_ingot'], 250, [], None, t)); q(n + '6', (-15, y, [n], [(f'ironstar:{n}_block', 6)], 1000, [], None, 'Six blocks, 54 ingots.'))
    q('giants', (-5, 5, ['drowned_moon', 'planet_seed', 'first_ember', 'shadesteel6', 'faultsteel6'], ['ironstar:drowned_moon', 'ironstar:planet_seed', 'ironstar:first_ember', ('ironstar:shadesteel_block', 6), ('ironstar:faultsteel_block', 6)], 5000, [('minecraft:netherite_ingot', 4)], '&6What the giants found', 'A moon, a seed, an ember, and the steel to hold them.', 'big', 'ironstar:planet_seed'))
    # ---- bottom right: Oru's star and the drum
    q('ship', (18.5, 6.5, ['start'], 'adv:startouched:aboard', 500, [], '&dThe ship again', 'The heart of the recipe is a star only the Sereth can make. A Rift Compass shows the way to their ship.', 'gear', 'startouched:rift_compass'))
    q('awake', (17, 6.5, ['ship'], 'adv:startouched:awakened', 2000, [], '&dA friend of the Sereth', 'Oru makes the star only for someone who has awakened a weapon. Their quests are in the Star Touched chapter.', '', 'startouched:violet_plate'))
    q('sereth1', (17, 8, ['awake'], [('rift_essence', 8)], 500, [], None, 'For Oru. Put boss relics or Nether Stars through a Rift Extractor.')); q('sereth2', (17, 9.5, ['awake'], [('star_core', 16)], 500, [], None, 'For Oru.')); q('sereth3', (17, 11, ['awake'], [('soul', 256)], 500, [], None, 'For Oru. Soul Lanterns catch them.'))
    q('sereth', (15, 8, ['sereth1', 'sereth2', 'sereth3'], ['startouched:star_of_the_sereth'], 5000, [('minecraft:nether_star', 2)], None, 'Bring it all to Oru and ask for a &bStar of the Sereth&r. It goes in the very middle.', 'big'))
    q('drum1', (15, 11, ['start'], ['starhold:rigsteel_drum'], 100, [], None, 'It starts as a small drum.')); q('drum2', (13.5, 11, ['drum1'], ['starhold:singularity_kit'], 1000, [], None, 'The last of four kits. Each turns a placed drum into the next size.')); q('drum', (12, 11, ['drum2'], ['starhold:singularity_drum'], 2000, [], None, 'Holds 8,192 buckets, and soon a whole sky.', 'big'))
    q('heart', (5, 5, ['sereth', 'drum'], ['startouched:star_of_the_sereth', 'starhold:singularity_drum'], 5000, [('minecraft:enchanted_golden_apple', 1)], '&bA star, and something to hold it', 'The heart of the recipe.', 'big', 'startouched:star_of_the_sereth'))
    # ---- the middle
    ends = ['relics', 'fives', 'four', 'void', 'parts', 'giants', 'heart']
    q('power', (-5, -5, ['start'], [('star_cell', 4)], 1000, [], '&eTwenty billion', 'The last recipe takes 20 minutes and 20 billion FE, more than 800,000 every tick. Have a reactor with high singularities running, and good cables.', 'big', 'hollow_reactor'))
    q('cosmic', (0, 0, ends + ['power'], ['cosmic_black_hole'], 25000, [('rift_essence', 4), ('minecraft:enchanted_golden_apple', 4)], '&d&lThe Cosmic Black Hole', 'You made it. There is nothing harder in this world. One whole Cosmic Black Hole becomes one thing without end: go on to &dChapter 4&r and choose well.', 'huge'))
    return Q

def creative():
    Q = {}; q = Q.__setitem__
    q('start', (0, 0, [], ['cosmic_black_hole'], 1000, [], '&dOne sky, one wish', 'Each of these eight takes &done whole Cosmic Black Hole&r and a few parts, in the Star Forge. Take your time to choose the first. It will change how you play.', 'huge'))
    kinds = [k + '_singularity' for k in KINDS]
    A = {  # side: (dx, dy) out from the middle, then the parts, the item, and what to do with it
     'cell': ((0, -1), [(('star_cell', 4), 'For the Endless Cell.'), (('light_singularity', 4), 'For the Endless Cell. Plain ones will do.')], ('endless_cell', '&eEndless Cell', 'Power for whatever touches it, and it never runs out.'),
        [('&eEverything on', 'Put a cable against it and send it through your whole base. Tick this once your machines run on it.', 'minecraft:redstone_lamp'), ('Always charged', 'Right-click it with a tool or a battery to fill it. Tick this once you have.', 'minecraft:lightning_rod')]),
     'drum': ((1, -1), [(('star_glass', 4), 'For the Endless Drum.'), (('tidal_singularity', 4), 'For the Endless Drum. Plain ones will do.')], ('endless_drum', '&9Endless Drum', 'Holds one liquid for ever.'),
        [('&9Pour it in', 'Right-click it with a full bucket or tank. Pipes can take as much of that liquid as they carry. Tick this once it holds something.', 'minecraft:water_bucket'), ('A change of taste', 'Sneak and right-click with an empty hand to empty it. Tick this once you have tried.', 'minecraft:bucket')]),
     'crate': ((1, 0), [(('compressed_stardust_1', 4), 'For the Boundless Crate.'), (('matter_singularity', 4), 'For the Boundless Crate. Plain ones will do.')], ('boundless_crate', '&6Boundless Crate', 'Gives 64 a second of one item, to you, to pipes and to what touches it.'),
        [('&6More of the same', 'Right-click it with the item you want. Tick this once it holds something.', 'minecraft:diamond_block'), ('Not for sale', 'It refuses singularities, relics, the hard parts of the last recipes, and anything enchanted or filled. Tick this once you have read it.', 'minecraft:barrier')]),
     'rune': ((1, 1), [(('speed_rune', 4), 'For the Timeless Rune.'), (('void_crystal', 4), 'For the Timeless Rune.')], ('timeless_rune', '&dTimeless Rune', 'Machines of Starwrought and IronStar Industries within 8 blocks finish each job at once.'),
        [('&dNo time at all', 'Right-click it to see how many machines it reaches. A Singularity Press runs ten times as fast. Tick this once it stands among your machines.', 'minecraft:clock'), ('Patience', 'Relics keep their own time, however fast the machine is. Tick this once you have read it.', 'first_spark')]),
     'perfect': ((0, 1), [(kinds, 'For the Perfect Singularity: one of every kind.')], ('perfect_singularity', '&bPerfect Singularity', 'Counts as a 5x of any kind in the Rift Forge, and is never used up.'),
        [('&bTurn it', 'Right-click to turn it from kind to kind. Tick this once you have seen all five.', 'minecraft:amethyst_shard'), ('Stars for everyone', 'Lay it in the Rift Forge beside a weapon. Every star is a 5x now. Tick this once a weapon has one.', 'startouched:rift_forge')]),
     'crown': ((-1, 1), [('cosmic_helmet', 'For the Voidwalker\\\'s Crown.'), ([('star_core', 5), ('void_alloy', 9)], 'For the Voidwalker\\\'s Crown.')], ('voidwalker_crown', '&5Voidwalker\\\'s Crown', 'Nothing hurts you while you wear it.'),
        [('&5Step off the edge', 'Jump into the void. The Crown carries you back to where you last stood. Tick this once you dare.', 'minecraft:ender_pearl'), ('It sleeps', 'In the Hollow Rift the Crown does nothing. The bosses still want a fair fight. Tick this once you have read it.', 'minecraft:crying_obsidian')]),
     'unmaker': ((-1, 0), [('worldbreaker', 'For the Unmaker.'), ([('rift_essence', 2), ('void_crystal', 2)], 'For the Unmaker.')], ('the_unmaker', '&cThe Unmaker', 'Breaks anything in one hit.'),
        [('&cEven that', 'Break a piece of bedrock. Tick this once it is gone.', 'minecraft:bedrock'), ('Good neighbours', 'It breaks nothing in land that others have claimed. Tick this once you have read it.', 'minecraft:oak_door')]),
     'key': ((-1, -1), [([('void_crystal', 3), ('void_alloy', 2)], 'For the Horizon Key.'), ('minecraft:ender_pearl', 'For the Horizon Key.')], ('horizon_key', '&3Horizon Key', 'Takes you to any place you have marked, in any world.'),
        [('&3Mark it', 'Right-click with it, give the place a name and press Mark here. It remembers twelve. Tick this once you have marked your home.', 'minecraft:filled_map'), ('There and back', 'Mark a second place, in another world if you like, and go back and forth. Tick this once you have.', 'minecraft:compass')])}
    for n, ((dx, dy), parts, (item, title, text), uses) in A.items():
        far = .75 if dx and dy else 1; at = lambda r, side=0: (round((dx * r * far - dy * side) * 4) / 4, round((dy * r * far + dx * side) * 4) / 4); up = []
        for k, (want, t) in enumerate(parts):
            w = want if isinstance(want, list) else [want]; q(f'{n}_part{k + 1}', (*at(4, 0 if len(parts) == 1 else .85 if k else -.85), ['start'], w, 500, [], 'One of every kind' if len(w) > 2 else 'Two more parts' if len(w) == 2 else None, t)); up.append(f'{n}_part{k + 1}')
        q(n, (*at(6.5), up, [item], 10000, [('minecraft:enchanted_golden_apple', 2)], title, text, 'gear'))
        for k, (t, d, icon) in enumerate(uses): q(f'{n}_use{k + 1}', (*at(8.75 + 1.5 * k), [f'{n}_use{k}' if k else n], 'check', 0, [], t, d, '', icon))
    q('all', (0, 12.5, list(A), [a[2][0] for a in A.values()], 100000, [('minecraft:nether_star', 16)], '&d&lNothing left to wish for', 'All eight. Eight Cosmic Black Holes. Whoever sees this has done everything there is to do, for now.', 'huge', 'cosmic_black_hole'))
    return Q

def chapters(write):
    return [write('cosmic_black_hole', '&aChapter 3&r: &dThe Cosmic Black Hole', 'cosmic_black_hole', cosmic(), 2, group=MAIN, base='starwrought'), write('without_end', '&aChapter 4&r: &dThings without end', 'endless_cell', creative(), 3, group=MAIN, base='starwrought')]
