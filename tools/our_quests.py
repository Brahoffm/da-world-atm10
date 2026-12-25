"""Our own quest chapters for FTB Quests, in a section of their own at the top of the quest book: IronStar Industries, Starhold, Starwrought, Hollow Void, Star Touched, Star Armory, Stellar Ores.
Chapters 3 and 4 of the main questline are in main_quests.py.
Run from the repo root. Writes them into the Star Charts mod (charts-mod).
The mod adds them to the quest book when a world starts, and again whenever one of them has changed here; see StarCharts.java."""
import glob, hashlib, json, os
OUT = 'charts-mod/src/main/resources/starcharts/'      # the Star Charts mod puts them into the quest book
def names(mod, folder): return {'.'.join(k.split('.')[1:]) for k in json.load(open(f'{folder}/src/main/resources/assets/{mod}/lang/en_us.json', encoding='utf-8')) if k.startswith(('item.', 'block.'))}
KNOWN = {m: names(m, f) for m, f in (('ironstar', 'ironstar-mod'), ('starhold', 'starhold-mod'), ('starwrought', 'machines-mod'), ('dwquests', 'mod'), ('startouched', 'startouched-mod'), ('stararmory', 'armory-mod'), ('stellarores', 'stellarores-mod'))}
SHARED = json.load(open('tools/merged_items.json', encoding='utf-8')); SWAPPED = []      # see merged_items.py
def uid(s): return f'{int(hashlib.sha256(s.encode()).hexdigest()[:16], 16) & 0x7FFFFFFFFFFFFFFF | 0x1000000000000000:016X}'
GROUP = uid('daworld/group'); PACK_GROUPS = '2084F3F6FB861C5B 15E5B587D291A4AA 1AC60211DE7427FC 3D4E23B1100491AB 6614EE2378B8AFB9 2B51AC12041E3F89 6700DB960E16A321 49AECADBA9E79A3B 02FE661031A105D8 5A4775CCD6D26C80'.split()

# id: (x, y, needs, items wanted, xp, rewards, title or None, text[, look[, icon]]). Wanted can also be "check" (ticked by hand, no reward) or "adv:<advancement>"
STARWROUGHT = {
 'start': (0, 0, [], ['ironstar:guide'], 10, [('minecraft:gravel', 32)], '&6Starting out', 'Craft an &6Event Horizon Guide&r from a book and an iron nugget. Its Starwrought bookmark explains every machine, in the same order as these quests.', 'gear'),
 'sieve': (2, 0, ['start'], ['star_sieve'], 25, [('stardust', 4)], None, 'Shakes ores and &6Stardust&r out of cobblestone, gravel or sand. It works without power, only slower.', 'big'),
 'stardust': (4, 0, ['sieve'], [('stardust', 16)], 25, [('minecraft:copper_ingot', 8), ('minecraft:iron_ingot', 8)], None, 'Everything here starts with Stardust. Keep the sieve running.'),
 'compressed': (4, -1.5, ['stardust'], ['compressed_cobblestone_1'], 25, [('stardust', 4)], 'Compressed blocks', 'Eight blocks around one Stardust. The sieve gets through compressed cobblestone faster than loose.'),
 'alloy': (6, 0, ['stardust'], [('star_alloy', 8)], 50, [('sun_crystal', 1)], None, 'Iron, copper and two Stardust make two ingots. Nearly every early machine needs them.'),
 'kiln': (8, -1.5, ['alloy'], ['solar_kiln'], 50, [('minecraft:coal_block', 2)], None, 'Smelts four things at once, and makes some of its own power by day.'),
 'rune': (8, 1.5, ['alloy'], ['speed_rune'], 50, [('thrift_rune', 1)], 'Runes', 'Runes make a machine faster, cheaper to run or luckier. Each machine has room for three.'),
 'casing': (8, 0, ['alloy'], [('copper_casing', 8)], 50, [('copper_frame', 2)], 'Building big', 'Big machines are built from casings, frames and lamps. Place the machine\\\'s controller and right-click it: a hologram shows what goes where.'),
 'hatch': (10, 0, ['casing'], ['rune_hatch'], 50, [('rune_hatch', 1)], None, 'Swap a casing for a Rune Hatch to connect pipes and cables. Every big machine that needs power needs one.'),
 'drill': (12, -1, ['hatch'], ['meteor_drill'], 100, [('fortune_rune', 1)], None, 'Pulls ores out of the ground without digging a hole. Each dimension gives different ones.', 'big'),
 'dome': (12, 1, ['hatch'], ['biodome'], 100, [('minecraft:bone_meal', 32)], None, 'Grows four crops or trees at once, and keeps the seeds.', 'big'),

 'fuser': (0, 5, ['casing'], ['alloy_fuser'], 100, [('star_alloy', 8)], '&bMid game', 'The &bAlloy Fuser&r melts up to three things together. It opens up everything that follows.', 'gear'),
 'stellar': (2, 5, ['fuser'], [('stellar_alloy', 8)], 100, [('minecraft:diamond', 2)], None, 'Star Alloy, gold and a diamond, fused.'),
 'circuit': (2, 6.5, ['fuser'], [('rune_circuit', 4)], 100, [('minecraft:redstone_block', 2)], None, 'Redstone, quartz and Star Alloy, fused.'),
 'core': (2, 3.5, ['fuser'], ['star_core'], 100, [('minecraft:blaze_powder', 8)], None, 'A tiny star that never goes out. The strongest machines are built around one.'),
 'cell': (4, 6.5, ['stellar', 'circuit'], ['star_cell'], 100, [('star_glass', 4)], None, 'Stores 5 million FE. Put cells side by side and they act as one.'),
 'scasing': (4, 5, ['stellar', 'circuit'], [('stellar_casing', 8)], 100, [('stellar_frame', 2)], 'Stellar blocks', 'Turn Copper Casings into Stellar Casings, for the next two big machines.'),
 'salvage': (6, 5, ['scasing'], ['salvage_beacon'], 250, [('minecraft:ender_pearl', 8)], None, 'Gathers dropped items within 16 blocks, and sorts them into chests.', 'big'),
 'foundry': (6, 3.5, ['scasing', 'core'], ['star_foundry'], 250, [('speed_rune', 2)], None, 'Smelts and fuses in bulk.', 'big'),

 'collector': (0, 10, ['core', 'circuit'], ['void_collector'], 250, [('void_matter', 4), ('void_crystal', 1)], '&dVery late game', 'The &dVoid Collector&r pulls Void Matter out of nothing. It is slow, so start early, and give it Speed and Fortune Runes.', 'gear'),
 'valloy': (2, 10, ['collector'], [('void_alloy', 4)], 250, [('void_matter', 8)], None, 'Void Matter, Stellar Alloy and netherite, fused.'),
 'vcasing': (4, 10, ['valloy'], [('void_casing', 8)], 250, [('void_crystal', 1)], 'Void blocks', 'The last and strongest set of blocks.'),
 'press': (4, 8.5, ['vcasing'], ['singularity_press'], 250, [('compressed_cobblestone_4', 1)], None, 'Crushes 128,000 points of almost anything into one singularity. What makes up 51% of it decides the kind. Point at an item in its window to see what it counts for.', 'big'),
 'singularity': (6, 8.5, ['press'], ['matter_singularity'], 500, [('minecraft:diamond_block', 1)], 'The first singularity', 'Made of blocks and items. Five of one step make the next, from plain up to 5x.'),
 'tidal': (7.5, 8.5, ['press'], ['tidal_singularity'], 500, [('minecraft:diamond_block', 1)], None, 'Made of liquids, by pipe or by bucket.'),
 'light': (9, 8.5, ['press'], ['light_singularity'], 500, [('minecraft:diamond_block', 1)], None, 'Made of spent fuel, or of plain power once you switch the press to it.'),
 'lantern': (4, 7.5, ['press'], ['soul_lantern'], 250, [('soul', 16)], None, 'Catches the souls of all that dies within 16 blocks. Put one in your mob farm.'),
 'soul': (6, 7.5, ['lantern'], ['soul_singularity'], 500, [('minecraft:diamond_block', 1)], None, 'Made of the souls a Soul Lantern catches.'),
 'living': (7.5, 7.5, ['press'], ['living_singularity'], 500, [('minecraft:diamond_block', 1)], None, 'Made of crops, wood and food.'),
 'heart': (4, 11.5, ['collector'], ['unmade_heart'], 500, [('minecraft:golden_apple', 4)], None, 'Beat &dthe Unmade&r in the Hollow Rift. Everyone who is there when it dies gets one.'),
 'fang': (4, 12.5, ['collector'], ['devourer_fang'], 500, [('minecraft:golden_apple', 4)], None, 'Beat &dthe Devourer&r in the Hollow Rift. Everyone who is there when it dies gets one.'),
 'mirror': (4, 13.5, ['collector'], ['echo_mirror'], 500, [('minecraft:golden_apple', 4)], None, 'Beat &dthe Echo&r in the Hollow Rift. Everyone who is there when it dies gets one.'),
 'rift': (6, 11.5, ['vcasing'], ['rift_extractor'], 500, [('minecraft:nether_star', 1)], None, 'Turns the relics of the Rift bosses into &dRift Essence&r and more. A Nether Star works too, but rarely gives Essence.', 'big'),
 'essence': (8, 11.5, ['rift'], [('rift_essence', 4)], 500, [('rift_essence', 1)], None, 'What is left when a boss of the Rift comes undone.'),
 'forge': (6, 10, ['vcasing'], ['star_forge'], 500, [('void_alloy', 4)], None, 'A crafting table of 9 by 9. The recipe pages show every pattern, and the + there fills it in.', 'big'),
 'reactor': (10, 11.5, ['essence', 'singularity'], ['hollow_reactor'], 1000, [('void_matter', 32)], None, 'Burns matter for power, up to a singularity. It takes two minutes to reach full strength.', 'big'),
 'cosmic': (10, 10, ['forge', 'essence', 'singularity', 'tidal', 'light', 'living', 'soul'], ['black_hole_singularity'], 2000, [('rift_essence', 2)], None, 'All five kinds at 3x, and a relic of each Rift boss, in the Star Forge. The heart of all cosmic gear.', 'big'),
 'blade': (12, 9, ['cosmic'], ['starfall_blade'], 2000, [('minecraft:enchanted_golden_apple', 1)], None, 'Calls stars down on monsters, and never on players or pets.'),
 'breaker': (12, 10, ['cosmic'], ['worldbreaker'], 2000, [('minecraft:enchanted_golden_apple', 1)], None, 'Digs 3 by 3 through anything.'),
 'seal': (8, 13, ['collector'], ['dwquests:hollow_seal'], 250, [('minecraft:echo_shard', 4)], None, 'The Hollow Merchant sells it for 8 &6Sigils&r. Bring him what he seeks, and beat the weekly boss, to earn them.'),
 'voidingot': (10, 13, ['seal', 'essence', 'forge'], ['dwquests:void_ingot'], 1000, [('void_alloy', 4)], None, 'Forged in the Star Forge, with a Hollow Seal, two Hollow Marks and Rift Essence. The strongest metal there is.', 'big'),
 'armour': (12, 11, ['cosmic'], ['cosmic_helmet', 'cosmic_chestplate', 'cosmic_leggings', 'cosmic_boots'], 5000, [('minecraft:nether_star', 3)], '&dStarwrought', 'All four pieces of cosmic armour. Only one thing is left to build now.', 'big'),
 'hole1': (12, 7.5, ['cosmic'], ['black_hole_singularity_1'], 3000, [('rift_essence', 4)], None, 'Five Black Holes in one. The last recipe wants four of these.', 'big'),
 'fallen_core': (16, 7.5, ['drill'], ['fallen_core'], 1000, [('rift_essence', 1)], None, 'The Meteor Drill makes one after about 4 hours of work, sooner with Speed Runes. Point at the circle in its window to see how far it is. The last quest wants four.'),
 'eternal_seed': (16, 8.5, ['dome'], ['eternal_seed'], 1000, [('rift_essence', 1)], None, 'The Biodome makes one after about 4 hours of work, sooner with Speed Runes. Point at the circle in its window to see how far it is. The last quest wants four.'),
 'drifter_compass': (16, 9.5, ['salvage'], ['drifter_compass'], 1000, [('rift_essence', 1)], None, 'The Salvage Beacon makes one after about an hour of work, sooner with Speed Runes. Point at the circle in its window to see how far it is. The last quest wants four.'),
 'undying_ember': (16, 10.5, ['foundry'], ['undying_ember'], 1000, [('rift_essence', 1)], None, 'The Star Foundry makes one after about 4 hours of work, sooner with Speed Runes. Point at the circle in its window to see how far it is. The last quest wants four.'),
 'rift_shard': (16, 11.5, ['rift'], ['rift_shard'], 1000, [('rift_essence', 1)], None, 'The Rift Extractor makes one after about ten extractions of work, sooner with Speed Runes. Point at the circle in its window to see how far it is. The last quest wants four.'),
 'first_spark': (16, 12.5, ['forge'], ['first_spark'], 1000, [('rift_essence', 1)], None, 'The Star Forge makes one after about 50 minutes of work, sooner with Speed Runes. Point at the circle in its window to see how far it is. The last quest wants four.'),
 'captured_horizon': (16, 13.5, ['reactor'], ['captured_horizon'], 1000, [('rift_essence', 1)], None, 'The Hollow Reactor makes one after about 4 hours of work, sooner with Speed Runes. Point at the circle in its window to see how far it is. The last quest wants four.'),
 'folded_space': (16, 14.5, ['press'], ['folded_space'], 1000, [('rift_essence', 1)], None, 'The Singularity Press makes one after about 4 hours of work, sooner with Speed Runes. Point at the circle in its window to see how far it is. The last quest wants four.'),
 'last': (18.5, 11, ['hole1', 'fallen_core', 'eternal_seed', 'drifter_compass', 'undying_ember', 'rift_shard', 'first_spark', 'captured_horizon', 'folded_space'], ['cosmic_black_hole'], 10000, [('minecraft:enchanted_golden_apple', 8)], '&dCosmic Black Hole', 'Four Black Holes 1x, four relics of each of the eight big machines, and much more. Chapter 3 shows every road to it. Each one becomes a thing without end.', 'gear'),
}

STARHOLD = {
 'start': (0, 0, [], ['ironstar:rigsteel_ingot'], 25, [('ironstar:rigsteel_ingot', 4)], '&bStarhold', 'Keeps what your machines make, and brings it where you need it. It all starts with &6Rigsteel&r from IronStar Industries. The Event Horizon Guide explains every part under the Starhold bookmark.', 'gear', 'silo_controller'),
 'drum': (2, 0, ['start'], ['rigsteel_drum'], 50, [('ironstar:rigsteel_ingot', 4)], '&6Drums', 'Holds 32 buckets of one liquid or gas. Break it and the liquid stays inside.'),
 'rack': (4, 1.5, ['drum'], ['drum_rack'], 50, [], None, 'Holds one drum in each place. Racks that touch work as one big tank with many liquids.'),
 'kit2': (4, 0, ['drum'], ['pressteel_kit'], 100, [], None, 'Use it on a placed Rigsteel Drum: four times the room, and nothing is lost.'),
 'kit3': (6, 0, ['kit2'], ['nightsteel_kit'], 250, [], None, 'Turns a Pressteel Drum into a Nightsteel Drum: 512 buckets, and it stands any heat.'),
 'kit4': (8, 0, ['kit3'], ['stellar_kit'], 500, [], None, 'For drums, or for a silo: in its window it gives four times the room.'),
 'kit5': (10, 0, ['kit4'], ['singularity_kit'], 1000, [('minecraft:diamond_block', 1)], None, 'The last step: 8,192 buckets in one drum.', 'big'),
 'stand': (8, 1.5, ['kit3'], ['singularity_stand'], 100, [], None, 'Shows off a singularity from Starwrought.'),

 'silo': (6, -1.5, ['kit2'], ['silo_controller'], 250, [('ironstar:rigsteel_plate', 16)], '&6Silos', 'Place it, right-click it and pick one of four silos. Bring the parts and it builds itself. Holds 125,000 to 500,000 buckets.', 'gear'),

 'dock': (2, 5, ['start'], [('rigsteel_dock', 2)], 100, [], '&6Shuttle docks', 'Put one against each of two machines. Shuttles fly items, liquids, gas and power between them.'),
 'key': (4, 5, ['dock'], ['line_key'], 50, [], None, 'Right-click one dock, then the other, and they are linked. Then set the first one to Take.', 'big'),
 'chip': (6, 6.5, ['key'], ['rigsteel_chip'], 50, [], None, 'Without a chip shuttles fly 12 blocks. With this one, 32.'),
 'chip2': (8, 6.5, ['chip'], ['pressteel_chip'], 100, [], None, 'As far as 96 blocks. The better chip of two linked docks counts.'),
 'chip3': (10, 6.5, ['chip2'], ['nightsteel_chip'], 250, [], None, 'As far as 256 blocks.'),
 'chip4': (12, 6.5, ['chip3'], ['stellar_chip'], 500, [], None, 'As far as 1,024 blocks. Keep the chunks at both ends loaded.'),
 'chip5': (14, 6.5, ['chip4'], ['singularity_chip'], 1000, [], None, 'Anywhere in the same world.', 'big'),
 'dock2': (6, 5, ['key'], ['pressteel_dock'], 100, [], None, 'Four times as fast. Right-click a placed dock with it to swap them; every setting stays.'),
 'dock3': (8, 5, ['dock2'], ['nightsteel_dock'], 250, [], None, 'Also carries Tarfire and Coremelt.'),
 'dock4': (10, 5, ['dock3'], ['stellar_dock'], 500, [], None, '512 items or 640 buckets a second.'),
 'dock5': (12, 5, ['dock4'], ['singularity_dock'], 1000, [('minecraft:nether_star', 1)], None, '4,096 items or 5,000 buckets a second.', 'big'),
 'card': (6, 3.5, ['key'], ['blank_card'], 25, [('blank_card', 1)], 'Cards', 'Up to four go into each dock and change how it works.'),
 'filter': (8, 3.5, ['card'], ['filter_card'], 50, [], None, 'Only what is on its list passes, or everything but that.'),
 'cards': (10, 3.5, ['filter'], ['speed_card', 'priority_card', 'share_card', 'keep_card', 'redstone_card'], 250, [('blank_card', 4)], 'A full deck', 'One of every other card: Speed, Priority, Share, Keep and Redstone.', 'big', 'speed_card'),

 'belt': (2, 10, ['start'], [('rigsteel_belt', 8)], 50, [('rigsteel_belt', 8)], '&6Conveyors', 'Lay them in the direction you look. Curves and slopes come by themselves, and you can ride along.'),
 'splitter': (4, 11.5, ['belt'], ['belt_splitter'], 50, [], None, 'Shares what comes in between left, ahead and right.'),
 'sorter': (6, 11.5, ['splitter'], ['belt_sorter'], 100, [], None, 'What is on its first list goes left, on its second list right, and the rest straight on.'),
 'belt2': (4, 10, ['belt'], ['pressteel_belt'], 100, [], None, '80 items a second. Right-click a placed belt with it to swap them.'),
 'belt3': (6, 10, ['belt2'], ['nightsteel_belt'], 250, [], None, '320 items a second.'),
 'belt4': (8, 10, ['belt3'], ['stellar_belt'], 500, [], None, '640 items a second.'),
 'belt5': (10, 10, ['belt4'], ['singularity_belt'], 1000, [], None, '1,280 items a second. Hold on.', 'big'),
}

HOLLOW = {
 'start': (0, 0, [], ['ironstar:guide'], 10, [('minecraft:torch', 16)], '&dHollow Void', 'Before the first block was placed, there was only the Hollow. The &6Event Horizon Guide&r tells the rest, under the Hollow Void bookmark. Craft it from a book and an iron nugget.', 'gear', 'dwquests:hollow_mark'),
 'merchant': (2, 0, ['start'], 'check', 0, [], '&5The Hollow Merchant', 'He comes every other day to one of the four hubs at spawn, and leaves at midnight. &6/hollow&r says whether he is here today. Tick this once you have met him.', 'big', 'minecraft:ender_eye'),
 'mark': (4, 0, ['merchant'], ['hollow_mark'], 100, [('minecraft:ender_pearl', 4)], None, 'Bring him what he seeks. Each gift earns a Mark, a skill point and 1 to 3 Hollow Sigils. Keep the Marks.'),
 'seal': (6, 0, ['mark'], ['hollow_seal'], 250, [('minecraft:echo_shard', 4)], None, 'He sells it for 8 &6Sigils&r. The void metal needs one for each ingot.'),
 'emptiness': (6, 1.5, ['mark'], ['emptiness'], 500, [], None, 'A blade from the Merchant, for 22 &6Sigils&r.'),
 'voidrend': (8, 1.5, ['emptiness'], 'check', 0, [], '&5Voidrend', 'A sword enchantment only he sells. Hits charge it, and when it is full your next swing sends out a void slash. Tick this once you have it.', '', 'minecraft:enchanted_book'),
 'mantle': (10, 1.5, ['voidrend'], 'check', 0, [], '&5The Void Mantle', 'Tendrils, a crown and nothing but looks, for 100 &6Sigils&r. &6/hollow mantle&r shows or hides it. Tick this once you wear it.', 'big', 'minecraft:black_dye'),

 'rift': (2, 5, ['start'], 'check', 0, [], '&5The Hollow Rift', 'A gate of void stands on a ledge past the west edge of the spawn island. Walk into its swirl. A different boss waits there each week. Bring friends, and tick this once you have crossed.', 'gear', 'minecraft:crying_obsidian'),
 'unmade': (4, 3.5, ['rift'], ['starwrought:unmade_heart'], 500, [('minecraft:golden_apple', 4)], '&dThe Unmade', 'Cut down its eight tentacles and it rises. Kill both arms before you hit the eye. Everyone who is there when it dies gets its heart.', 'big'),
 'devourer': (4, 5, ['rift'], ['starwrought:devourer_fang'], 500, [('minecraft:golden_apple', 4)], '&dThe Devourer', 'Only its head can be hurt. Get off the glowing line before it bursts out of the floor. Everyone who is there when it dies gets a fang.', 'big'),
 'echo': (4, 6.5, ['rift'], ['starwrought:echo_mirror'], 500, [('minecraft:golden_apple', 4)], '&dThe Echo', 'Jump the rings, and do not hit it while it guards. Everyone who is there when it dies gets its mirror.', 'big'),

 'ingot': (8, 0, ['seal'], ['void_ingot'], 1000, [('minecraft:echo_shard', 8)], None, 'Made in Starwrought\'s &6Star Forge&r, from two Marks, a Seal, Rift Essence and more. The strongest metal for Silent Gear.', 'big'),
}

TOUCHED = {
 'start': (0, 0, [], ['ironstar:guide'], 10, [('minecraft:golden_carrot', 8)], '&dStar Touched', 'A ship that no one here built hangs in the void. Its forge fuses singularities into the weapons you already have. The &6Event Horizon Guide&r has its chapters.', 'gear', 'rift_forge'),
 'press': (2, -1.5, ['start'], ['starwrought:singularity_press'], 250, [], None, 'Every star is a singularity. Make them in Starwrought\'s Singularity Press.'),
 'compass': (2, 0, ['start'], ['rift_compass'], 250, [('minecraft:ender_pearl', 8)], None, 'Hold it and right-click in the &6End&r or the &6Shattered Belt&r. It points to the nearest ship. Within 200 blocks it takes you aboard.'),
 'aboard': (4, 0, ['compass'], 'adv:startouched:aboard', 500, [('minecraft:golden_apple', 2)], '&bOut of the void', 'Step aboard. The compass takes you back again too.', 'big', 'rift_veil'),
 'oru': (6, 0, ['aboard'], 'adv:startouched:met', 250, [], '&bThe last of the Sereth', 'Speak with Oru, beside the forge. They walk you through your first weapon and reward each step.', '', 'violet_plate'),
 'one': (8, 0, ['oru', 'press'], 'adv:startouched:first_star', 500, [('starwrought:void_matter', 4)], '&dThe first star', 'Lay a weapon and a singularity in the Rift Forge. Each kind offers four powers. The one you pick decides the look too.', 'big', 'starwrought:light_singularity'),
 'three': (10, 0, ['one'], 'adv:startouched:three_stars', 1000, [('starwrought:void_crystal', 2)], '&dConstellation', 'Three stars on one weapon. From the third on, the forge asks for metal and void as well.', '', 'starwrought:matter_singularity_1'),
 'relic': (10, 1.5, ['one'], 'check', 0, [], '&5A relic of the Rift', 'The fifth star wants a relic of one of the three bosses in the &5Hollow Rift&r. Any of them will do. Tick this once you have one.', '', 'starwrought:unmade_heart'),
 'five': (12, 0, ['three', 'relic'], 'adv:startouched:five_stars', 2000, [('starwrought:rift_essence', 1)], '&dFull sky', 'All five stars on one weapon.', 'big', 'starwrought:soul_singularity_3'),
 'awake': (14, 0, ['five'], 'adv:startouched:awakened', 5000, [('minecraft:nether_star', 2)], '&6Awakened', 'Bring Oru the weapon and a &6Black Hole&r. It never breaks again, every power grows, and it can open a black hole.', 'gear', 'starwrought:black_hole_singularity'),
 'home': (16, 0, ['awake'], ['rift_forge'], 1000, [], None, 'Oru gives you a forge of your own. Set it up at home and feed it power.'),
}

ARMORY = {
 'start': (0, 0, [], ['ironstar:guide'], 10, [('minecraft:golden_carrot', 8)], '&bStar Armory', 'Each giant brings up a metal that nothing else does. The &6Parts Bench&r turns it into armor, weapons and spell gear. The &6Event Horizon Guide&r says what every piece can do.', 'gear', 'fault_helmet'),
 'tide_metal': (2.5, -6, ['start'], [('ironstar:tidesteel_ingot', 24)], 250, [('minecraft:netherite_scrap', 2)], None, 'The metal of the Leviathan. A whole set of armor takes 24.', 'big'),
 'tide_chest': (5, -7, ['tide_metal'], ['tide_chestplate'], 500, [('ironstar:abyssal_heart', 1)], None, 'The piece with the rare part in it, so start here.', ''),
 'tide_armor': (7.5, -7.5, ['tide_chest'], ['tide_helmet', 'tide_chestplate', 'tide_leggings', 'tide_boots'], 1000, [('minecraft:diamond_block', 2)], '&bTidesteel armor', 'Breathe, see and swim fast under water. Every hit pushes a wave through the monsters around.', 'big', 'tide_helmet'),
 'tide_weapon': (5, -5.25, ['tide_metal'], ['tide_weapon'], 500, [('minecraft:experience_bottle', 16)], None, 'Right-click pulls the monster you look at to you.', 'big'),
 'tide_bow': (7, -5.75, ['tide_weapon'], ['tide_bow'], 250, [('minecraft:arrow', 64)], None, 'Its arrows push a wave where they hit.', ''),
 'tide_shield': (8.25, -5.25, ['tide_weapon'], ['tide_shield'], 250, [('minecraft:golden_apple', 2)], None, 'Blocking pushes monsters back.', ''),
 'tide_mace': (7, -4.75, ['tide_weapon'], ['tide_mace'], 250, [('minecraft:wind_charge', 16)], None, 'The farther you fall, the harder it hits.', ''),
 'tide_tool': (5, -3.75, ['tide_metal'], ['tide_tool'], 250, [('minecraft:experience_bottle', 16)], None, 'Pickaxe, axe, shovel and hoe in one.', ''),
 'tide_robe': (2.5, -3.75, ['tide_metal'], ['tide_hood', 'tide_robe', 'tide_skirt', 'tide_shoes'], 1000, [('ironstar:sealed_cloth', 8)], '&bTidecaller robes', 'They feed your spells, and carry the same powers as the armor. They work with both spell mods at once.', 'big', 'tide_hood'),
 'tide_book': (3.75, -2.9, ['tide_robe'], ['tide_book'], 500, [('minecraft:lapis_block', 4)], None, 'Worn on your belt it adds half as much again as the robes.', ''),
 'belt_metal': (2.5, 0, ['start'], [('ironstar:beltium_ingot', 24)], 500, [('minecraft:netherite_scrap', 2)], None, 'The metal of the Worldeater. A whole set of armor takes 24.', 'big'),
 'belt_chest': (5, -1, ['belt_metal'], ['belt_chestplate'], 1000, [('ironstar:core_processor', 1)], None, 'The piece with the rare part in it, so start here.', ''),
 'belt_armor': (7.5, -1.5, ['belt_chest'], ['belt_helmet', 'belt_chestplate', 'belt_leggings', 'belt_boots'], 2000, [('minecraft:diamond_block', 2)], '&6Beltium armor', 'No fire and no knockback. What hurts you heats the core until it bursts.', 'big', 'belt_helmet'),
 'belt_weapon': (5, 0.75, ['belt_metal'], ['belt_weapon'], 1000, [('minecraft:experience_bottle', 16)], None, 'A hammer that is also a pickaxe, up to 7 by 7. Sneak and right-click the air to change how wide.', 'big'),
 'belt_bow': (7, 0.25, ['belt_weapon'], ['belt_bow'], 500, [('minecraft:arrow', 64)], None, 'Its arrows burst into flames.', ''),
 'belt_shield': (8.25, 0.75, ['belt_weapon'], ['belt_shield'], 500, [('minecraft:golden_apple', 2)], None, 'Blocking sets the monster on fire.', ''),
 'belt_mace': (7, 1.25, ['belt_weapon'], ['belt_mace'], 500, [('minecraft:wind_charge', 16)], None, 'The farther you fall, the harder it hits.', ''),
 'belt_tool': (5, 2.25, ['belt_metal'], ['belt_tool'], 500, [('minecraft:experience_bottle', 16)], None, 'Pickaxe, axe, shovel and hoe in one.', ''),
 'belt_robe': (2.5, 2.25, ['belt_metal'], ['belt_hood', 'belt_robe', 'belt_skirt', 'belt_shoes'], 2000, [('ironstar:sealed_cloth', 8)], '&6Starweaver robes', 'They feed your spells, and carry the same powers as the armor. They work with both spell mods at once.', 'big', 'belt_hood'),
 'belt_book': (3.75, 3.1, ['belt_robe'], ['belt_book'], 1000, [('minecraft:lapis_block', 4)], None, 'Worn on your belt it adds half as much again as the robes.', ''),
 'fault_metal': (2.5, 6, ['start'], [('ironstar:faultsteel_ingot', 24)], 750, [('minecraft:netherite_scrap', 2)], None, 'The metal of the Faultbreaker. A whole set of armor takes 24.', 'big'),
 'fault_chest': (5, 5, ['fault_metal'], ['fault_chestplate'], 1500, [('ironstar:fault_processor', 1)], None, 'The piece with the rare part in it, so start here.', ''),
 'fault_armor': (7.5, 4.5, ['fault_chest'], ['fault_helmet', 'fault_chestplate', 'fault_leggings', 'fault_boots'], 3000, [('minecraft:diamond_block', 2)], '&aFaultsteel armor', 'Landing cracks the ground instead of hurting you, and every fifth hit strikes twice.', 'big', 'fault_helmet'),
 'fault_weapon': (5, 6.75, ['fault_metal'], ['fault_weapon'], 1500, [('minecraft:experience_bottle', 16)], None, 'Right-click sends a crack along the ground.', 'big'),
 'fault_bow': (7, 6.25, ['fault_weapon'], ['fault_bow'], 750, [('minecraft:arrow', 64)], None, 'Its arrows strike a second time.', ''),
 'fault_shield': (8.25, 6.75, ['fault_weapon'], ['fault_shield'], 750, [('minecraft:golden_apple', 2)], None, 'Blocking gives part of the damage back.', ''),
 'fault_mace': (7, 7.25, ['fault_weapon'], ['fault_mace'], 750, [('minecraft:wind_charge', 16)], None, 'The farther you fall, the harder it hits.', ''),
 'fault_tool': (5, 8.25, ['fault_metal'], ['fault_tool'], 750, [('minecraft:experience_bottle', 16)], None, 'Pickaxe, axe, shovel and hoe in one.', ''),
 'fault_robe': (2.5, 8.25, ['fault_metal'], ['fault_hood', 'fault_robe', 'fault_skirt', 'fault_shoes'], 3000, [('ironstar:sealed_cloth', 8)], '&aFaultseer robes', 'They feed your spells, and carry the same powers as the armor. They work with both spell mods at once.', 'big', 'fault_hood'),
 'fault_book': (3.75, 9.1, ['fault_robe'], ['fault_book'], 1500, [('minecraft:lapis_block', 4)], None, 'Worn on your belt it adds half as much again as the robes.', ''),
 'hole': (12, 0, ['tide_armor', 'belt_armor', 'fault_armor'], ['starwrought:cosmic_black_hole'], 5000, [], '&5One to a piece', "Each piece of the last set melts the same piece of all three sets around a &5Cosmic Black Hole&r. The Voidwalker's Crown and The Unmaker already have theirs inside.", 'gear'),
 'omni_chest': (14.5, -1, ['hole'], ['omni_chestplate'], 10000, [('minecraft:nether_star', 2)], None, 'Six loops of light turn behind whoever wears it.', 'big'),
 'omni_helmet': (15.5, -3, ['omni_chest'], ['omni_helmet'], 10000, [('minecraft:nether_star', 2)], None, "The Voidwalker's Crown goes into this one.", ''),
 'omni_legs': (17, -2, ['omni_chest'], ['omni_leggings'], 10000, [('minecraft:nether_star', 2)], None, 'Two more to go.', ''),
 'omni_boots': (17, 0, ['omni_chest'], ['omni_boots'], 10000, [('minecraft:nether_star', 2)], None, 'The last step.', ''),
 'omni': (20, -1.5, ['omni_helmet', 'omni_legs', 'omni_boots'], ['omni_helmet', 'omni_chestplate', 'omni_leggings', 'omni_boots'], 50000, [('starwrought:star_core', 8)], '&dWearing a black hole', 'Nothing can hurt you. You fly, you never go hungry, and you have the powers of all three sets. Only in the Hollow Rift its protection sleeps.', 'huge', 'omni_helmet'),
 'omni_weapon': (14.5, 2, ['hole'], ['omni_weapon'], 10000, [('minecraft:nether_star', 2)], None, 'Right-click opens a black hole where you look. It drags monsters in and crushes them.', 'big'),
 'omni_bow': (16.25, 1.5, ['omni_weapon'], ['omni_bow'], 5000, [], None, 'It needs no arrows.', ''),
 'omni_shield': (17.5, 2.5, ['omni_weapon'], ['omni_shield'], 5000, [], None, 'Pushes back, burns, and gives double the damage back.', ''),
 'omni_mace': (16.25, 3.25, ['omni_weapon'], ['omni_mace'], 5000, [], None, 'The farther you fall, the harder it hits. You can fly now, so fall far.', ''),
 'omni_tool': (12.5, 3, ['hole'], ['omni_tool'], 10000, [], None, 'The Unmaker goes into it. It breaks anything, up to 7 by 7.', ''),
 'omni_robe': (14.5, 5, ['hole'], ['omni_hood', 'omni_robe', 'omni_skirt', 'omni_shoes'], 50000, [('starwrought:star_core', 8)], '&dSpells without end', 'With all four robes your spells cost no mana at all.', 'big', 'omni_hood'),
 'omni_book': (17, 5, ['omni_robe'], ['omni_book'], 10000, [], None, 'A black hole you can read.', ''),
}

# ---- IronStar: one quest for each of the mod's own advancements, a row of them for each stage
STAGES = [('root', '&6Stage 1: by hand', 25), ('casing', '&6Stage 2: drilling', 50), ('pressteel', '&6Stage 3: the works', 100), ('canister', '&6Stage 4: cold power', 250), ('platform_frame', '&6Stage 5: the Leviathan', 500), ('belt', '&6Stage 6: the Worldeater', 1000), ('fault_start', '&6Stage 7: the Faultbreaker', 2000)]
GIFTS = {'seep': [('bogsalt', 4)], 'crucible': [('minecraft:coal', 16)], 'ferrotite': [('ferrotite_ingot', 4)], 'bench': [('ferrotite_ingot', 8)], 'kiln': [('bog_bricks', 16)], 'rigsteel': [('rigsteel_ingot', 8)], 'power': [('minecraft:coal_block', 4)], 'pressium': [('pressium_ingot', 4)], 'pressteel': [('pressteel_ingot', 4)], 'works': [('machine_casing', 2)],
 'duskium': [('duskium', 2)], 'canister': [('minecraft:golden_carrot', 16)], 'reactor': [('minecraft:diamond', 4)], 'shadesteel': [('shadesteel_ingot', 2)], 'gate_open': [('minecraft:golden_apple', 2)], 'leviathan': [('minecraft:diamond_block', 2)], 'heart': [('minecraft:totem_of_undying', 1)], 'belt': [('minecraft:golden_carrot', 32)], 'worldeater': [('minecraft:netherite_ingot', 2)], 'faultbreaker': [('minecraft:nether_star', 2)], 'genesis': [('minecraft:enchanted_golden_apple', 2)]}
MORE = {'leviathan': 'Any player who stands on it when it is done gets this. The Event Horizon Guide shows all four stages.'}
def ironstar():
    lang = json.load(open('ironstar-mod/src/main/resources/assets/ironstar/lang/en_us.json', encoding='utf-8')); A = {}
    for f in sorted(glob.glob('ironstar-mod/src/main/resources/data/ironstar/advancement/*.json')): A[os.path.basename(f)[:-5]] = json.load(open(f, encoding='utf-8'))
    up = {n: a.get('parent', ':').split(':')[1] for n, a in A.items()}; first = {s[0]: k for k, s in enumerate(STAGES)}
    def stage(n): return first[n] if n in first else stage(up[n])
    kids = {n: [m for m in A if up[m] == n and m not in first] for n in A}
    def deep(n): return 1 + max(map(deep, kids[n]), default=0)
    at = {}
    def lay(n, x, y):                                       # the longest way on goes straight, the others below it; returns the next free row
        at[n] = x, y; free = y + 1.5
        for k, m in enumerate(sorted(kids[n], key=lambda m: (-deep(m), m))): free = max(free, lay(m, x + 1.75, y if k == 0 else free))
        return free
    y = 0; Q = {'book': (0, 0, [], ['guide'], 10, [('minecraft:bread', 8)], '&6IronStar Industries', 'From one iron ingot and a pool of green liquid to three machines the size of ships. Craft the &6Event Horizon Guide&r from a book and an iron nugget: it goes with these quests, stage by stage.', 'gear')}
    X = [1.75, 1.75, 1.75, 25.75, 25.75, 49.75, 49.75]     # three columns: by hand to the works, the cold and the sea, the belt and the fault
    for k, (s, _, _) in enumerate(STAGES): y = lay(s, X[k], 0 if k and X[k] != X[k - 1] else y) + 1.5
    for n in sorted(at, key=lambda n: (stage(n), at[n])):
        a, k = A[n], stage(n); code = 'opened' in a['criteria']; goal = a['display']['frame'] == 'goal'; t = lang[f'advancement.ironstar.{n}']; text = lang[f'advancement.ironstar.{n}.text'] + '.'
        if n in first: text = f'{STAGES[k][1]}&r\\n\\n{text}'
        Q[n] = (*at[n], [up[n] or 'book'], 'adv:ironstar:' + n if code else list(a['criteria']), STAGES[k][2] * (2 if goal else 1), GIFTS.get(n, []), t, text, 'gear' if n in first else 'big' if goal else '', a['display']['icon']['id'])
    assert set(GIFTS) <= set(Q) and len(at) == len(A); return Q

def pictures(images, new):
    """images behind the quests: (texture, x, y, width, height)"""
    if not images: return []
    out = ['\timages: [']
    for n, (t, x, y, w, h) in enumerate(images): out += ['\t\t{', f'\t\t\theight: {float(h)}d', f'\t\t\tid: "{new("image" + str(n))}"', f'\t\t\timage: "{t}"', '\t\t\torder: -1', '\t\t\trotation: 0.0d', f'\t\t\twidth: {float(w)}d', f'\t\t\tx: {float(x)}d', f'\t\t\ty: {float(y)}d', '\t\t}']
    return out + ['\t]']

import rewards
TABLES = rewards.tables(); GIVEN = {}
def write_tables():
    """reward_tables/<name>.snbt, their titles in lang/, and tables.txt with a stamp for each"""
    import hashlib, shutil
    shutil.rmtree(OUT + 'reward_tables', ignore_errors=True); os.makedirs(OUT + 'reward_tables'); L = {}; index = []
    used = [t for t in TABLES if any(t == u for _, u in GIVEN)]
    for n, t in enumerate(used):
        title, size, items = TABLES[t]; me = uid('daworld/reward/' + t); L[f'reward_table.{me}.title'] = '"' + title + '"'; c = ['{', f'\tid: "{me}"', f'\tloot_size: {size}', f'\torder_index: {200 + n}', '\trewards: [']
        for i, count, weight in items:
            what = f'{{ components: {{ "productivebees:bee_type": "{i[5:]}" }}, count: 1, id: "productivebees:configurable_honeycomb" }}' if i.startswith('comb ') else f'{{ count: 1, id: "{i}" }}'
            c.append(f'\t\t{{ count: {count}, id: "{uid("daworld/reward/" + t + "/" + i)}", item: {what}{"" if weight == 1 else ", weight: " + str(float(weight)) + "f"} }}')
        text = '\n'.join(c + ['\t]', '\tuse_title: true', '}']) + '\n'; open(f'{OUT}reward_tables/starcharts_{t}.snbt', 'w', encoding='utf-8', newline='\n').write(text); index.append(f'starcharts_{t} {hashlib.sha1((text + title).encode()).hexdigest()[:12]}')
    open(OUT + 'lang/reward_tables.snbt', 'w', encoding='utf-8', newline='\n').write('\n'.join(['{'] + [f'\t{k}: {v}' for k, v in sorted(L.items())] + ['}']) + '\n')
    open(OUT + 'tables.txt', 'w', encoding='utf-8', newline='\n').write('\n'.join(index) + '\n')
    print('reward tables:', len(used), 'of', len(TABLES), {k: sum(v for (a, _), v in GIVEN.items() if a == k) for k in ('random', 'loot', 'choice')}, 'unused:', [t for t in TABLES if t not in used])

def write(mod, title, icon, Q, order, extra=None, group=GROUP, base=None, images=()):
    base = base or mod; ids = set(); P = mod + '/'
    def item(i):
        i = i if ':' in i else f'{base}:{i}'; m, n = i.split(':'); assert m not in KNOWN or f'{m}.{n}' in KNOWN[m], i; return i
    def stack(i):
        if i.startswith('comb '): return f'{{ components: {{ "productivebees:bee_type": "{i[5:]}" }}, count: 1, id: "productivebees:configurable_honeycomb" }}'
        return f'{{ count: 1, id: "{item(i)}" }}'
    def new(s): u = uid(P + s); assert u not in ids, s; ids.add(u); return u
    c = ['{', *(['\tprogression_mode: "flexible"'] if mod.startswith(('explore_', 'start_')) else []), f'\tautofocus_id: "{uid(P + next(iter(Q)))}"', '\tdefault_hide_dependency_lines: false', '\tdefault_quest_shape: ""', f'\tfilename: "{mod}"', f'\tgroup: "{group}"', f'\ticon: {{ id: "{item(icon)}" }}', f'\tid: "{new("chapter")}"', *pictures(images, new), f'\torder_index: {order}', '\tquest_links: [ ]', '\tquests: [']
    L = {f'chapter.{uid(P + "chapter")}.title': f'"{title}"', **(extra or {})}; spots = set()
    for k, q in Q.items():
        x, y, needs, want, xp, gifts, name, text = q[:8]; look = q[8] if len(q) > 8 else ''; icon = q[9] if len(q) > 9 else None; assert all(n in Q for n in needs), k; assert (x, y) not in spots, ('two in one place', k); spots.add((x, y))
        # parts that several mods share: any of them will do, since every recipe gives the one shared version
        if isinstance(want, list):
            def shared(w):
                i, count = w if isinstance(w, tuple) else (w, 1); whole = i if ':' in i else f'{base}:{i}'
                if i.startswith('any '): return ('any ' + ' '.join('#' + SHARED[a][0] if a in SHARED and a.split(':')[0] not in KNOWN and '#' + SHARED[a][0] not in i.split() else a for a in i.split()[1:]), count)
                return ('any #' + SHARED[whole][0], count) if whole in SHARED and whole.split(':')[0] not in KNOWN else w
            was = want; want = [shared(w) for w in was]
            for w, v in zip(was, want):
                if w != v:
                    i = w[0] if isinstance(w, tuple) else w
                    if not i.startswith('any '): whole = i if ':' in i else f'{base}:{i}'; icon = icon or whole; name = name or SHARED[whole][1]; assert name, whole; SWAPPED.append((mod, k))
        u = new(k); c.append('\t\t{')
        if needs: c.append('\t\t\tdependencies: [' + ' '.join(f'"{uid(P + n)}"' for n in needs) + ']')
        if not mod.startswith(('craft_', 'explore_', 'start_', 'stararmory')) and any(abs(Q[n][1] - y) > 5 or abs(Q[n][0] - x) > 9 for n in needs): c.append('\t\t\thide_dependency_lines: true')
        if icon: c.append(f'\t\t\ticon: {stack(icon) if icon.startswith("comb ") else chr(123) + " id: " + chr(34) + item(icon) + chr(34) + " " + chr(125)}')
        c.append(f'\t\t\tid: "{u}"'); c.append('\t\t\trewards: [')
        for n, (i, count) in enumerate(gifts): c.append(f'\t\t\t\t{{ count: {count}, id: "{new(k + "/gift" + str(n))}", item: {stack(i)}, type: "item" }}')
        if xp: c.append(f'\t\t\t\t{{ id: "{new(k + "/xp")}", type: "xp", xp: {xp} }}')
        for kind, t in rewards.place(mod, k, q):      # by chance or by choice; the table is in reward_tables/
            assert t in TABLES, t; GIVEN[kind, t] = GIVEN.get((kind, t), 0) + 1
            c.append(f'\t\t\t\t{{ {"exclude_from_claim_all: true, " if kind != "random" else ""}id: "{new(k + "/" + kind)}", table_id: {int(uid("daworld/reward/" + t), 16)}L, type: "{kind}" }}')
        c.append('\t\t\t]')
        if look: c.append(f'\t\t\tshape: "{"gear" if look in ("gear", "huge") else "hexagon"}"'); c.append(f'\t\t\tsize: {dict(gear=1.6, huge=3.0).get(look, 1.3)}d')
        c.append('\t\t\ttasks: [')
        if want == 'check': c.append(f'\t\t\t\t{{ id: "{new(k + "/task0")}", type: "checkmark" }}')
        elif isinstance(want, str): c.append(f'\t\t\t\t{{ advancement: "{want[4:]}", criterion: "", id: "{new(k + "/task0")}", type: "advancement" }}')
        else:
            for n, w in enumerate(want):
                i, count = w if isinstance(w, tuple) else (w, 1)
                if i.startswith('place '):
                    assert icon and name, k; _, kind, where = i.split(); t = dict(land='biome', find='structure', world='dimension')[kind]; c.append(f'\t\t\t\t{{ {t}: "{where}", id: "{new(k + "/task" + str(n))}", type: "{t}" }}'); continue
                if i.startswith('kill '):
                    assert icon and name, k; c.append(f'\t\t\t\t{{ entity: "{i[5:]}", id: "{new(k + "/task" + str(n))}", type: "kill", value: {count}L }}'); continue
                if i.startswith('any '):      # one of several: "any <item> <item> #<tag>"
                    each = [f'item_tag({a[1:]})' if a[0] == '#' else f'item({item(a)})' for a in i.split()[1:]]; f = each[0] if len(each) == 1 else 'or(' + ''.join(each) + ')'; assert name and icon, k
                    c.append(f'\t\t\t\t{{ {f"count: {count}L, " if count > 1 else ""}id: "{new(k + "/task" + str(n))}", item: {{ components: {{ "ftbfiltersystem:filter": "{f}" }}, count: 1, id: "ftbfiltersystem:smart_filter" }}, type: "item" }}'); continue
                c.append(f'\t\t\t\t{{ {f"count: {count}L, " if count > 1 else ""}id: "{new(k + "/task" + str(n))}", item: {stack(i)}, {"match_components: " + chr(34) + "fuzzy" + chr(34) + ", " if i.startswith("comb ") else ""}type: "item" }}')
        c.append('\t\t\t]'); c.append(f'\t\t\tx: {float(x)}d'); c.append(f'\t\t\ty: {float(y)}d'); c.append('\t\t}')
        L[f'quest.{u}.quest_desc'] = '[' + ' '.join('"' + t.replace("\\'", "'").replace('"', '\\"') + '"' for t in text.split('\\n')) + ']'
        if name: L[f'quest.{u}.title'] = '"' + name.replace('"', '\\"') + '"'
    c += ['\t]', '}']
    for p, t in {f'chapters/{mod}.snbt': c, f'lang/{mod}.snbt': ['{'] + [f'\t{k}: {v}' for k, v in sorted(L.items())] + ['}']}.items():
        os.makedirs(os.path.dirname(OUT + p), exist_ok=True); open(OUT + p, 'w', encoding='utf-8', newline='\n').write('\n'.join(t) + '\n')
    print(title + ':', len(Q), 'quests,', len(ids), 'ids; chapter', uid(P + 'chapter')); return ids

STELLAR = {
 'start': (0, 0, [], ['star_hammer'], 25, [('raw_tin', 8)], '&6Star Hammer', 'Three things from one tool: plates, dusts and rods, all by hand. It stays in the crafting grid and wears down slowly.', 'gear'),
 'tin': (2, -1.5, ['start'], [('raw_tin', 16)], 25, [('minecraft:raw_copper', 16)], None, 'Look for rounded lumps with rings in them, in hills and shallow caves.'),
 'zinc': (2, 0, ['start'], [('raw_zinc', 16)], 25, [('minecraft:raw_copper', 16)], None, 'Pale green splinters, standing on end.'),
 'aluminum': (2, 1.5, ['start'], [('raw_aluminum', 16)], 25, [('aluminum_plate', 4)], None, 'Thin pale leaves, stacked like torn foil. The higher you look, the more there is.'),
 'bronze': (4, -1.5, ['tin'], [('bronze_ingot', 16)], 50, [('bronze_gear', 2)], None, 'Three copper and one tin. Mix the dusts by hand, or let a machine melt the ingots.'),
 'brass': (4, 0, ['zinc'], [('brass_ingot', 16)], 50, [('brass_gear', 2)], None, 'Copper and zinc.'),
 'steel': (4, 1.5, ['start'], [('steel_ingot', 16)], 50, [('minecraft:coal_block', 4)], None, 'Iron and a lot of coal.'),
 'lead': (6, -3, ['start'], [('raw_lead', 16)], 50, [('lead_plate', 4)], None, 'Heavy dark cubes, deep down.'),
 'nickel': (6, -1.5, ['start'], [('raw_nickel', 16)], 50, [('invar_ingot', 6)], None, 'Sprays of fine golden needles.'),
 'silver': (6, 0, ['start'], [('raw_silver', 16)], 50, [('electrum_ingot', 6)], None, 'Smooth veins that branch through the rock like lightning.'),
 'osmium': (6, 1.5, ['start'], [('raw_osmium', 16)], 50, [('osmium_plate', 4)], None, 'Flat blue plates with six sides, lying over each other like scales.'),
 'uranium': (6, 3, ['start'], [('raw_uranium', 8)], 75, [('lead_ingot', 8)], None, 'Black pitch, with seams that glow. You will see it before it sees you.'),
 'gems': (8, 3, ['osmium'], ['ruby', 'sapphire', 'peridot'], 75, [('fluorite', 4)], 'Three stones', 'Ruby breaks out in jagged clusters, sapphire in long columns, and peridot in round glassy grains.'),
 'star': (8, 0, ['silver'], ['star_heart'], 150, [('raw_iridium', 2)], '&eA fallen star', 'After dark, look for a thin golden light on the horizon. Bring a diamond pickaxe and &eSilk Touch&r: without it, the Star Heart breaks into what it is made of.', 'big'),
 'nether': (10, -1.5, ['nickel'], [('nether_nickel_ore', 1)], 75, [('minecraft:gold_ingot', 8)], '&cBelow', 'The Nether has fewer ores, in bigger veins. Take one block along whole, with Silk Touch.'),
 'platinum': (10, 0, ['star'], [('raw_platinum', 16)], 150, [('platinum_plate', 4)], None, 'Drops of bright metal that ran together. It grows in the End and in the Shattered Belt.'),
 'iridium': (12, 0, ['platinum'], [('raw_iridium', 16)], 250, [('iridium_gear', 1)], '&dIridium', 'Square terraces that step inwards, each in another colour. Rare in the End, common in the Shattered Belt.', 'big'),
 'lumium': (12, -1.5, ['silver'], [('lumium_ingot', 8)], 100, [('minecraft:glowstone', 8)], None, 'Tin, silver and glowstone.'),
 'signalum': (12, -3, ['silver'], [('signalum_ingot', 8)], 100, [('minecraft:redstone_block', 4)], None, 'Copper, silver and redstone.'),
 'enderium': (14, 0, ['platinum'], [('enderium_ingot', 8)], 200, [('minecraft:ender_pearl', 8)], '&3Enderium', 'Lead, platinum and ender pearls. The hardest of the alloys.', 'gear'),
}

def main():
    import main_quests, mod_quests
    crafts = uid('daworld/group/crafts'); places = uid('daworld/group/places'); firsts = uid('daworld/group/firsts')
    all = [write('ironstar', 'IronStar Industries', 'rig_hammer', ironstar(), 0, {f'chapter_group.{GROUP}.title': '"&bEvent Horizon"'}), write('starhold', 'Starhold', 'silo_controller', STARHOLD, 1), write('starwrought', 'Starwrought', 'star_sieve', STARWROUGHT, 2), write('dwquests', 'Hollow Void', 'void_ingot', HOLLOW, 3), write('startouched', 'Star Touched', 'rift_forge', TOUCHED, 4), write('stararmory', 'Star Armory', 'fault_helmet', ARMORY, 5), write('stellarores', 'Stellar Ores', 'end_iridium_ore', STELLAR, 6), *main_quests.chapters(write), *mod_quests.chapters(write, crafts), *mod_quests.places(write, places), *mod_quests.firsts(write, firsts)]
    print('quests that take any version of a shared part:', len(SWAPPED))
    assert len(set().union(*all)) == sum(map(len, all)); write_tables()
    # which tabs there are, with a stamp that changes when a tab does, and our groups with their places
    import hashlib
    names = sorted(f[:-5] for f in os.listdir(OUT + 'chapters')); assert len(names) == len(all), 'an old tab lies about'
    stamp = lambda n: hashlib.sha1(b''.join(open(f'{OUT}{d}/{n}.snbt', 'rb').read() for d in ('chapters', 'lang'))).hexdigest()[:12]
    open(OUT + 'index.txt', 'w', encoding='utf-8', newline='\n').write(''.join(f'{n} {stamp(n)}\n' for n in names))
    open(OUT + 'groups.txt', 'w', encoding='utf-8', newline='\n').write(f'{firsts} 0 {mod_quests.FIRST}\n{GROUP} 1 &bEvent Horizon\n{PACK_GROUPS[0]} 2 Main Questline\n{crafts} 3 {mod_quests.GROUP_NAME}\n{places} 4 {mod_quests.PLACES}\n')
    # several places in one quest: a tag each. A mod that is not there does no harm
    import shutil, crafts_places
    T = 'charts-mod/src/main/resources/data/starcharts/tags/worldgen/'; shutil.rmtree(T, ignore_errors=True)
    for (kind, key), ids in crafts_places.TAGS.items(): os.makedirs(T + kind, exist_ok=True); json.dump({'values': [{'id': i, 'required': False} for i in ids]}, open(f'{T}{kind}/{key}.json', 'w', encoding='utf-8', newline='\n'), indent=1)
if __name__ == '__main__': main()
