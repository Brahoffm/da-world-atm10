"""Starwrought's quest chapter for FTB Quests: our own file, next to the pack's chapters, never one of theirs.
Run from the repo root. Writes server/config/ftbquests/quests/chapters/starwrought.snbt and .../lang/en_us/chapters/starwrought.snbt.
The pack's FTB Quests Lang Splitter merges the second one into the names by itself when the server starts."""
import hashlib, json, os
OUT = 'server/config/ftbquests/quests/'; M = 'starwrought:'; TECH = '2B51AC12041E3F89'          # the pack's Tech group
LANG = json.load(open('machines-mod/src/main/resources/assets/starwrought/lang/en_us.json', encoding='utf-8'))
def uid(s): return f'{int(hashlib.sha256(("starwrought/" + s).encode()).hexdigest()[:16], 16) & 0x7FFFFFFFFFFFFFFF | 0x1000000000000000:016X}'
def item(i): return i if ':' in i else M + i
def known(i):
    i = item(i); n = i.split(':')[1]
    assert not i.startswith(M) or f'item.starwrought.{n}' in LANG or f'block.starwrought.{n}' in LANG, i
    return i

# id: (x, y, needs, items wanted, xp, rewards, title or None, text[, look])
Q = {
 'start': (0, 0, [], ['machine_guide'], 10, [('minecraft:gravel', 32)], '&6Starting out', 'Craft a &6Starwrought Guide&r from a book and two copper ingots. It explains every machine, in the same order as these quests.', 'gear'),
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

 'collector': (0, 10, ['core', 'circuit'], ['void_collector'], 250, [('void_matter', 4), ('dwquests:hollow_guide', 1)], '&dVery late game', 'The &dVoid Collector&r pulls Void Matter out of nothing. It is slow, so start early, and give it Speed and Fortune Runes.', 'gear'),
 'valloy': (2, 10, ['collector'], [('void_alloy', 4)], 250, [('void_matter', 8)], None, 'Void Matter, Stellar Alloy and netherite, fused.'),
 'vcasing': (4, 10, ['valloy'], [('void_casing', 8)], 250, [('void_crystal', 1)], 'Void blocks', 'The last and strongest set of blocks.'),
 'press': (4, 8.5, ['valloy'], ['singularity_press'], 250, [('compressed_cobblestone_4', 1)], None, 'Crushes thousands of one material into a singularity. Compressed blocks count for everything in them.'),
 'singularity': (6, 8.5, ['press'], ['iron_singularity'], 500, [('minecraft:diamond_block', 1)], 'The first singularity', 'One down, nineteen to go.'),
 'heart': (4, 11.5, ['collector'], ['unmade_heart'], 500, [('minecraft:golden_apple', 4)], None, 'Beat &dthe Unmade&r in the Hollow Rift. Everyone who is there when it dies gets one.'),
 'fang': (4, 12.5, ['collector'], ['devourer_fang'], 500, [('minecraft:golden_apple', 4)], None, 'Beat &dthe Devourer&r in the Hollow Rift. Everyone who is there when it dies gets one.'),
 'mirror': (4, 13.5, ['collector'], ['echo_mirror'], 500, [('minecraft:golden_apple', 4)], None, 'Beat &dthe Echo&r in the Hollow Rift. Everyone who is there when it dies gets one.'),
 'rift': (6, 11.5, ['vcasing'], ['rift_extractor'], 500, [('minecraft:nether_star', 1)], None, 'Turns the relics of the Rift bosses into &dRift Essence&r and more. A Nether Star works too, but rarely gives Essence.', 'big'),
 'essence': (8, 11.5, ['rift'], [('rift_essence', 4)], 500, [('rift_essence', 1)], None, 'What is left when a boss of the Rift comes undone.'),
 'forge': (6, 10, ['vcasing'], ['star_forge'], 500, [('void_alloy', 4)], None, 'A crafting table of 9 by 9. The recipe pages show every pattern, and the + there fills it in.', 'big'),
 'reactor': (10, 11.5, ['essence', 'singularity'], ['hollow_reactor'], 1000, [('void_matter', 32)], None, 'Burns matter for power, up to a singularity. It takes two minutes to reach full strength.', 'big'),
 'cosmic': (10, 10, ['forge', 'essence', 'singularity'], ['cosmic_singularity'], 2000, [('rift_essence', 2)], None, 'All twenty singularities in one. The heart of all cosmic gear.', 'big'),
 'blade': (12, 9, ['cosmic'], ['starfall_blade'], 2000, [('minecraft:enchanted_golden_apple', 1)], None, 'Calls stars down on monsters, and never on players or pets.'),
 'breaker': (12, 10, ['cosmic'], ['worldbreaker'], 2000, [('minecraft:enchanted_golden_apple', 1)], None, 'Digs 3 by 3 through anything.'),
 'seal': (8, 13, ['collector'], ['dwquests:hollow_seal'], 250, [('minecraft:echo_shard', 4)], None, 'The Hollow Merchant sells it for 8 &6Sigils&r. Bring him what he seeks, and beat the weekly boss, to earn them.'),
 'voidingot': (10, 13, ['seal', 'essence', 'forge'], ['dwquests:void_ingot'], 1000, [('void_alloy', 4)], None, 'Forged in the Star Forge, with a Hollow Seal, two Hollow Marks and Rift Essence. The strongest metal there is.', 'big'),
 'scythe': (12, 13, ['voidingot', 'cosmic', 'heart', 'fang', 'mirror'], ['dwquests:void_scythe'], 5000, [('minecraft:nether_star', 3)], '&5The Void Scythe', 'Six Void Ingots, a relic of every Rift boss and a Cosmic Singularity. Keep one of each relic for it.', 'big'),
 'armour': (12, 11, ['cosmic'], ['cosmic_helmet', 'cosmic_chestplate', 'cosmic_leggings', 'cosmic_boots'], 5000, [('minecraft:nether_star', 3)], '&dStarwrought', 'All four pieces of cosmic armour. There is nothing left to build, only things to do with it.', 'big'),
}

def stack(i): return f'{{ count: 1, id: "{known(i)}" }}'
def main():
    ids = set(); c = ['{', '\tdefault_hide_dependency_lines: false', '\tdefault_quest_shape: ""', '\tfilename: "starwrought"', f'\tgroup: "{TECH}"', f'\ticon: {{ id: "{M}star_sieve" }}', f'\tid: "{uid("chapter")}"', '\torder_index: 99', '\tquest_links: [ ]', '\tquests: [']
    L = {f'chapter.{uid("chapter")}.title': '"Starwrought"'}
    def new(s): u = uid(s); assert u not in ids, s; ids.add(u); return u
    new('chapter')
    for k, q in Q.items():
        x, y, needs, want, xp, gifts, title, text = q[:8]; look = q[8] if len(q) > 8 else ''; assert all(n in Q for n in needs), k
        u = new(k); c.append('\t\t{')
        if needs: c.append('\t\t\tdependencies: [' + ' '.join(f'"{uid(n)}"' for n in needs) + ']')
        c.append(f'\t\t\tid: "{u}"'); c.append('\t\t\trewards: [')
        for n, (i, count) in enumerate(gifts): c.append(f'\t\t\t\t{{ count: {count}, id: "{new(k + "/gift" + str(n))}", item: {stack(i)}, type: "item" }}')
        c.append(f'\t\t\t\t{{ id: "{new(k + "/xp")}", type: "xp", xp: {xp} }}'); c.append('\t\t\t]')
        if look: c.append(f'\t\t\tshape: "{"gear" if look == "gear" else "hexagon"}"'); c.append(f'\t\t\tsize: {1.6 if look == "gear" else 1.3}d')
        c.append('\t\t\ttasks: [')
        for n, w in enumerate(want):
            i, count = w if isinstance(w, tuple) else (w, 1); c.append(f'\t\t\t\t{{ {f"count: {count}L, " if count > 1 else ""}id: "{new(k + "/task" + str(n))}", item: {stack(i)}, type: "item" }}')
        c.append('\t\t\t]'); c.append(f'\t\t\tx: {float(x)}d'); c.append(f'\t\t\ty: {float(y)}d'); c.append('\t\t}')
        L[f'quest.{u}.quest_desc'] = '["' + text.replace("\\'", "'").replace('"', '\\"') + '"]'
        if title: L[f'quest.{u}.title'] = f'"{title}"'
    c += ['\t]', '}']
    for p, t in {'chapters/starwrought.snbt': c, 'lang/en_us/chapters/starwrought.snbt': ['{'] + [f'\t{k}: {v}' for k, v in sorted(L.items())] + ['}']}.items():
        os.makedirs(os.path.dirname(OUT + p), exist_ok=True); open(OUT + p, 'w', encoding='utf-8', newline='\n').write('\n'.join(t) + '\n')
    print(len(Q), 'quests,', len(ids), 'ids; chapter', uid('chapter'))
if __name__ == '__main__': main()
