"""Four tabs that go across all mods: armour, tools, weapons, bounties, and tips for building. Written like the others, see mod_quests.py."""
import re
KIND = dict(std='helmet chestplate leggings boots', robe='hood robes leggings boots', hat='hat robes leggings boots', light='cap tunic pants shoes', aura='helmet chest pants shoes', suit='helmet bodyarmor pants boots', sent='helmet plate leggings boots',
            space='helmet suit pants boots', star='hood cape bottoms boots', sylvan='hood robe tunic boots')

def sets(text):
    """'mod:name [kind] marks =Title | text' stands for the whole set, with the chest piece as its picture"""
    out = []
    for l in text.strip().split('\n'):
        m = re.match(r'(\w+:\w+)(?: (\w+))?((?: [!<+]\S+)*) =(.+)$', l.strip())
        if not m: out.append(l.strip()); continue
        name, kind, marks, rest = m.groups(); p = KIND[kind or 'std'].split(); each = [f'{name}_{x}' for x in p]
        if name.endswith('jet_suit'): each[1] = name
        out.append(f'set {" ".join(each)} @{each[2 if kind == "sylvan" else 1]}{marks} ={rest}')
    return '\n'.join(out)

ARM = ('armor', '&bArmor', 'minecraft:diamond_chestplate', 'minecraft:leather_chestplate =&bArmor | Every full set in the pack that you can get. Each quest wants all four parts at once, on you or in your bags. Wear what you like best, collect the rest.', [
    ('right', None, 50, [('minecraft:leather', 8)], sets("""
        minecraft:leather =&bThe first ones | Light, cheap, and you can dye it.
        minecraft:chainmail =Chainmail | Nobody makes it. Villagers sell it, zombies wear it.
        minecraft:golden =Gold | Weak, but it takes enchantments well, and piglins leave you alone.
        minecraft:iron !big =Iron | Good enough for your first nights.
        minecraft:diamond !big =Diamond | Good enough for the Nether.
        minecraft:netherite !big =Netherite | Smith it from diamond with an upgrade template. It does not burn in lava.
        everythingcopper:copper <minecraft_iron_chestplate_set =Copper | It goes green on you.
        create:cardboard <minecraft_leather_chestplate_set =Cardboard | Sneak, and you are just another box.""")),
    ('left', None, 100, [('mekanism:ingot_steel', 8)], sets("""
        railcraft:steel =&bMetals | Steel, the plain way.
        mekanismtools:bronze =Bronze | Copper and tin.
        mekanismtools:lapis_lazuli =Lapis lazuli | Blue, and good to enchant.
        mekanismtools:osmium =Osmium | Heavy.
        mekanismtools:steel =Steel | Mekanism's own cut.
        mekanismtools:refined_glowstone !big =Refined glowstone | You will be seen.
        mekanismtools:refined_obsidian !big =Refined obsidian | Hardly anything goes through it.
        immersiveengineering:armor_faraday <railcraft_steel_chestplate_set =Faraday suit | Current runs around you, not through you.
        pneumaticcraft:compressed_iron <railcraft_steel_chestplate_set =Compressed iron | Iron that has been through an explosion.""")),
    ('left', 'mekanismtools_steel_chestplate_set', 250, [('minecraft:diamond', 4)], sets("""
        pneumaticcraft:pneumatic =&bPowered suits | Runs on pressure. Upgrades make it whatever you need.
        justdirethings:ferricore =Ferricore | The first of four. Each can learn abilities.
        justdirethings:blazegold =Blazegold | The second.
        justdirethings:celestigem !big =Celestigem | The third. From here on they hold power.
        justdirethings:eclipsealloy !big =Eclipse Alloy | The last of the four.
        oritech:exo <pneumaticcraft_pneumatic_chestplate_set =Exo suit | Oritech's, and it needs charge.
        extended_industrialization:nano !big <pneumaticcraft_pneumatic_chestplate_set =Nano suit | Modern Industrialization, extended.
        modern_industrialization:quantum !big =Quantum armor | One part stops a quarter of all harm. You can do that sum.
        extended_industrialization:nano_quantum !big =Nano-quantum suit | Both at once.
        advanced_ae:quantum !big <pneumaticcraft_pneumatic_chestplate_set =Advanced AE quantum | It holds modules, and knows your ME system.
        mekanism:mekasuit suit !big <pneumaticcraft_pneumatic_chestplate_set =MekaSuit | Empty it is nothing. Fill it with modules.""")),
    ('left', 'pneumaticcraft_pneumatic_chestplate_set', 250, [('ad_astra:oxygen_bucket', 1)], sets("""
        ad_astra:space space =&bFor space | Fill it with oxygen before you go.
        ad_astra:netherite_space space !big =Netherite space suit | For the places where the ground is hot.
        ad_astra:jet_suit space !big =Jet suit | Air to breathe, and a way up.""")),
    ('right', None, 150, [('minecraft:lapis_lazuli', 16)], sets("""
        ars_nouveau:sorcerer robe =&bFor mages | Ars Nouveau, light: the most mana, the least cover.
        ars_nouveau:arcanist robe =Arcanist | A bit of both.
        ars_nouveau:battlemage robe =Battlemage | For mages who stand in front.
        ars_elemental:fire hat !big =Fire mage | Ars Elemental: made from Ars Nouveau's, each for one school.
        ars_elemental:aqua hat <ars_elemental_fire_robes_set =Water mage | For the school of water.
        ars_elemental:air hat <ars_elemental_fire_robes_set =Air mage | For the school of air.
        ars_elemental:earth hat <ars_elemental_fire_robes_set =Earth mage | For the school of earth.
        ars_technica:artificer light <^ =Artificer | Half mage, half engineer.
        ars_technica:technomancer <^ =Technomancer | A little more engineer.
        ars_technica:machinaguard <^ =Machinaguard | Brass, and spells behind it.""")),
    ('right', 'ars_elemental_fire_robes_set', 250, [('minecraft:diamond', 4)], sets("""
        ars_elemancy:lava hat =&bTwo schools | Ars Elemancy joins them: fire and earth.
        ars_elemancy:cinder hat =Cinder | Fire and air.
        ars_elemancy:vapor hat =Vapor | Fire and water.
        ars_elemancy:tempest hat =Tempest | Water and air.
        ars_elemancy:mire hat =Mire | Water and earth.
        ars_elemancy:silt hat =Silt | Air and earth.
        ars_elemancy:elemancer hat !big =Elemancer | All four.""")),
    ('right', 'ars_nouveau_sorcerer_robes_set', 200, [('irons_spellbooks:arcane_essence', 16)], sets("""
        irons_spellbooks:wandering_magician =&bIron's robes | Where every wizard starts.
        irons_spellbooks:pumpkin =Pumpkin | Not only for autumn.
        irons_spellbooks:wizard =Wizard | The one from the pictures.
        irons_spellbooks:pyromancer !big =Pyromancer | More for fire.
        irons_spellbooks:cryomancer =Cryomancer | More for ice.
        irons_spellbooks:electromancer =Electromancer | More for lightning.
        irons_spellbooks:archevoker =Archevoker | More for evocation.
        irons_spellbooks:priest =Priest | More for holy magic.
        irons_spellbooks:cultist =Cultist | More for blood.
        irons_spellbooks:shadowwalker =Shadow-walker | More for the magic of the End.
        irons_spellbooks:plagued =Plagued | More for nature. It smells.
        irons_spellbooks:netherite_mage !big =Netherite battlemage | Mana, and netherite around it.""")),
    ('left', 'ars_nouveau_arcanist_robes_set', 200, [('minecraft:gold_ingot', 8)], sets("""
        naturesaura:infused_iron aura =&bOther arts | Nature's Aura: iron that a tree has blessed.
        naturesaura:sky aura !big =Sky | Nature's Aura again, from the End.
        naturesaura:depth aura !big =Depth | And from far below.
        rootsclassic:sylvan sylvan <^ =Sylvan | Roots Classic. Bark and leaves.
        neovitae:sentient sent !big <^ =Sentient | Neo Vitae. It lives, and it is hungry.""")),
    ('right', 'naturesaura_infused_iron_chest_set', 200, [('mysticalagriculture:inferium_essence', 16)], sets("""
        mysticalagriculture:inferium =&bFrom the field | Mystical Agriculture grows armor in five steps, and each is made from the last. All take augments.
        mysticalagriculture:prudentium =Prudentium | The second.
        mysticalagriculture:tertium =Tertium | The third.
        mysticalagriculture:imperium =Imperium | The fourth.
        mysticalagriculture:supremium !big =Supremium | The fifth.
        mysticalagriculture:awakened_supremium !big =Awakened Supremium | One more, for those who can't stop. Wear all of it.""")),
    ('right', 'minecraft_iron_chestplate_set', 150, [('minecraft:iron_ingot', 16)], sets("""
        twilightforest:ironwood =&bThe Twilight Forest | Roots, iron and a little gold.
        twilightforest:steeleaf =Steeleaf | Leaves, harder than they look.
        twilightforest:arctic =Arctic | Warm fur.
        twilightforest:knightmetal !big =Knightmetal | From the knights below the stronghold.
        twilightforest:fiery !big =Fiery | Blood of the hydra. Whoever hits you burns.
        twilightforest:yeti !big =Yeti | Off the Alpha Yeti. Whoever hits you freezes.
        set twilightforest:naga_{chestplate,leggings} @twilightforest:naga_chestplate <^ =Naga | Only two parts, there is no more snake.
        set twilightforest:phantom_{helmet,chestplate} @twilightforest:phantom_chestplate !big <twilightforest_knightmetal_chestplate_set =Phantom | Only two parts, and they stay with you when you die.""")),
    ('left', 'minecraft_iron_chestplate_set', 150, [('minecraft:iron_ingot', 16)], sets("""
        aether:zanite =&bThe Aether | It protects better the more it is worn down.
        aether:gravitite =Gravitite | Jump higher in the full set.
        aether:valkyrie !big =Valkyrie | Found in silver dungeons. It carries you.
        aether:neptune =Neptune | Walks well under water.
        aether:phoenix !big =Phoenix | Fire does nothing to you.""")),
    ('right', 'minecraft_diamond_chestplate_set', 150, [('minecraft:diamond', 3)], sets("""
        undergarden:cloggrum =&bOther worlds | The Undergarden's plain metal.
        undergarden:froststeel =Froststeel | The Undergarden, but cold.
        undergarden:utherium !big =Utherium | The Undergarden's best.
        deeperdarker:resonarium <^ =Resonarium | From the Otherside.
        deeperdarker:warden !big =Warden | Netherite, and what a Warden leaves behind.
        aquaculture:neptunium <^ =Neptunium | You fish for it. Good for swimmers.""")),
    ('left', 'minecraft_diamond_chestplate_set', 150, [('minecraft:diamond', 3)], sets("""
        eternal_starlight:thermal_springstone =&bEternal Starlight | From hot springs.
        eternal_starlight:glacite =Glacite | From the cold.
        eternal_starlight:deepsilver =Deepsilver | From below.
        set eternal_starlight:amaramber_{mask,chestplate} @eternal_starlight:amaramber_chestplate =Amaramber | From sap. A mask and a chestplate, no more than that.
        eternal_starlight:aethersent star !big =Aethersent | From falling stars.
        eternal_starlight:starlit_diamond !big =Starlit diamond | Diamonds, lit from inside.
        eternal_starlight:unrealium !big =Unrealium | Are you sure it is there?""")),
    ('right', 'minecraft_netherite_chestplate_set', 300, [('minecraft:netherite_scrap', 1)], sets("""
        cataclysm:ignitium !big =&bFrom the great bosses | Out of Ignis. Lava is a bath to you.
        cataclysm:cursium !big =Cursium | Out of Maledictus.""")),
    ('left', 'minecraft_chainmail_chestplate_set', 250, [('iceandfire:dragonbone', 4)], sets("""
        iceandfire:armor_silver_metal =&bIce and Fire | Silver. The dead don't like it.
        iceandfire:sheep =Sheep | Fools a cyclops.
        iceandfire:forest_troll_leather =Forest troll | A troll, tanned.
        iceandfire:frost_troll_leather =Frost troll | A cold troll, tanned.
        iceandfire:mountain_troll_leather =Mountain troll | A large troll, tanned.
        iceandfire:deathworm_yellow =Yellow deathworm | From the desert.
        iceandfire:deathworm_white =White deathworm | From another desert.
        iceandfire:deathworm_red =Red deathworm | The rare one.""")),
    ('left', 'iceandfire_armor_silver_metal_chestplate_set', 300, [('iceandfire:dragonbone', 4)], sets("""
        iceandfire:armor_red =&bDragon scales | A set for each color of dragon. This one flew over warm lands and breathed fire.
        iceandfire:armor_bronze =Bronze scales | Fire.
        iceandfire:armor_green =Green scales | Fire.
        iceandfire:armor_gray =Gray scales | Fire.
        iceandfire:armor_blue =Blue scales | Ice.
        iceandfire:armor_white =White scales | Ice.
        iceandfire:armor_sapphire =Sapphire scales | Ice.
        iceandfire:armor_silver =Silver scales | Ice.
        iceandfire:armor_electric =Electric scales | Lightning.
        iceandfire:armor_amethyst =Amethyst scales | Lightning.
        iceandfire:armor_copper =Copper scales | Lightning.
        iceandfire:armor_black =Black scales | Lightning.
        iceandfire:dragonsteel_fire !big =Fire dragonsteel | Iron and a dragon's blood, in a forge that a dragon heats.
        iceandfire:dragonsteel_ice !big =Ice dragonsteel | The same, with the other breath.
        iceandfire:dragonsteel_lightning !big =Lightning dragonsteel | And with the third.""")),
    ('left', 'iceandfire_sheep_chestplate_set', 250, [('minecraft:prismarine_shard', 16)], sets("""
        iceandfire:tide_blue =&bSea serpents | Seven colors of serpent, seven sets. Good in water, all of them.
        iceandfire:tide_bronze =Bronze serpent | It shone.
        iceandfire:tide_deepblue =Deep blue serpent | You saw it late.
        iceandfire:tide_green =Green serpent | You took it for weed.
        iceandfire:tide_purple =Purple serpent | Hard to miss.
        iceandfire:tide_red =Red serpent | A bad sign at sea.
        iceandfire:tide_teal =Teal serpent | The last of the seven.""")),
    ('right', 'cataclysm_ignitium_chestplate_set', 1000, [('minecraft:netherite_ingot', 2)], sets("""
        starwrought:cosmic !big =&5Cosmic | Our own, and the last word in armor. See the Starwrought tab.""")),
])

TOO = ('toolbox', '&eTools', 'minecraft:diamond_pickaxe', 'minecraft:wooden_pickaxe =&eTools | What to dig with, from wood to a drill as long as you are. Weapons have a tab of their own.', [
    ('right', None, 50, [('minecraft:torch', 32)], """
        minecraft:stone_pickaxe =&ePickaxes | Three cobblestone, and you never look back.
        minecraft:iron_pickaxe !big | Gets you diamonds.
        minecraft:diamond_pickaxe !big | Gets you obsidian.
        minecraft:netherite_pickaxe !big | Fast, and safe in lava.
        minecraft:golden_pickaxe <minecraft:stone_pickaxe | Very fast, very briefly.
        everythingcopper:copper_pickaxe <minecraft:stone_pickaxe | Between stone and iron.
        ae2:nether_quartz_pickaxe <minecraft:iron_pickaxe | About as good as iron.
        ae2:certus_quartz_pickaxe <minecraft:iron_pickaxe | About as good as iron, and you grow it.
        ae2:fluix_pickaxe <ae2:certus_quartz_pickaxe | Comes with fortune in it.
        aquaculture:neptunium_pickaxe <minecraft:diamond_pickaxe | As quick under water as above."""),
    ('left', None, 100, [('minecraft:iron_ingot', 8)], """
        railcraft:steel_pickaxe =&eMetals | Steel, the plain way.
        mekanismtools:bronze_pickaxe | It holds longer than iron.
        mekanismtools:lapis_lazuli_pickaxe | Enchant it.
        mekanismtools:osmium_pickaxe | Slow and strong.
        mekanismtools:steel_pickaxe | Mekanism's own cut.
        mekanismtools:refined_glowstone_pickaxe !big | The quick one.
        mekanismtools:refined_obsidian_pickaxe !big | The one that lasts.
        ironstar:shadesteel_pickaxe <^ | From our own IronStar Industries.
        iceandfire:silver_pickaxe <^ | Pretty.
        oritech:promethium_pickaxe !big <mekanismtools:steel_pickaxe | It never breaks."""),
    ('left', 'mekanismtools:steel_pickaxe', 150, [('minecraft:iron_ingot', 16)], """
        any mekanismtools:{wood,stone,gold}_paxel @mekanismtools:stone_paxel =&ePaxels | Pickaxe, axe and shovel in one.
        mekanismtools:iron_paxel | One place in your bar instead of three.
        mekanismtools:bronze_paxel | Copper, tin, and three jobs.
        mekanismtools:osmium_paxel | The heavy one.
        mekanismtools:lapis_lazuli_paxel | The blue one.
        mekanismtools:steel_paxel | The steady one.
        mekanismtools:diamond_paxel !big | The one you keep.
        mekanismtools:netherite_paxel !big | The one you keep longer.
        mekanismtools:refined_glowstone_paxel | The quick one.
        mekanismtools:refined_obsidian_paxel !big | The one your children keep."""),
    ('right', 'minecraft:iron_pickaxe', 150, [('minecraft:redstone', 16)], """
        justdirethings:ferricore_pickaxe =&eTools that learn | Just Dire Things. Put abilities in at its table, switch them on and off as you like.
        justdirethings:blazegold_pickaxe | It can smelt as it digs.
        justdirethings:celestigem_pickaxe !big | It runs on power now.
        justdirethings:celestigem_paxel <justdirethings:celestigem_pickaxe | All in one.
        justdirethings:eclipsealloy_pickaxe !big | The best of the four.
        justdirethings:eclipsealloy_paxel !big | All in one, again."""),
    ('right', 'minecraft:diamond_pickaxe', 150, [('mysticalagriculture:inferium_essence', 16)], """
        mysticalagriculture:inferium_pickaxe =&eFrom the field | Mystical Agriculture. Each is made from the last, and all take augments.
        mysticalagriculture:prudentium_pickaxe | The second.
        mysticalagriculture:tertium_pickaxe | The third.
        mysticalagriculture:imperium_pickaxe | The fourth.
        mysticalagriculture:supremium_pickaxe !big | The fifth.
        mysticalagriculture:awakened_supremium_pickaxe !big | And the one after.
        any mysticalagradditions:{inferium,prudentium,tertium,imperium,supremium,awakened_supremium}_paxel @mysticalagradditions:supremium_paxel <mysticalagriculture:supremium_pickaxe =An essence paxel | Three tools, one field."""),
    ('right', 'minecraft:stone_pickaxe', 100, [('minecraft:gold_ingot', 8)], """
        naturesaura:infused_iron_pickaxe =&eMagic ones | Nature's Aura: blessed iron.
        naturesaura:sky_pickaxe | From the End.
        naturesaura:depth_pickaxe !big | From far below.
        rootsclassic:living_pickaxe <^ | Roots Classic. It heals itself.
        occultism:infused_pickaxe <^ | Occultism. It can break what hides otherworldly ore.
        occultism:iesnium_pickaxe !big | The same, but it lasts.
        astralsorcery:crystal_pickaxe <^ | Astral Sorcery. Your crystal decides how good it is.
        evilcraft:vengeance_pickaxe <^ | EvilCraft. Fortune, at a price.
        neovitae:sentient_pickaxe !big <^ | Neo Vitae. The more it has eaten, the better it digs."""),
    ('left', 'minecraft:iron_pickaxe', 100, [('minecraft:iron_ingot', 16)], """
        twilightforest:ironwood_pickaxe =&eFrom other worlds | The Twilight Forest.
        twilightforest:steeleaf_pickaxe | It comes with fortune.
        twilightforest:knightmetal_pickaxe | For thick walls.
        twilightforest:fiery_pickaxe !big | It smelts what it digs.
        twilightforest:mazebreaker_pickaxe !big | For the walls of the maze, and nothing else holds it up.
        twilightforest:giant_pickaxe !big | For giants. It wants giant blocks.
        aether:holystone_pickaxe <^ | The Aether. Now and then you find ambrosium with it.
        aether:zanite_pickaxe | It gets quicker as it wears down.
        aether:gravitite_pickaxe | Use it on a block, and the block falls up.
        aether:valkyrie_pickaxe !big | Long arms."""),
    ('left', 'minecraft:diamond_pickaxe', 100, [('minecraft:diamond', 2)], """
        undergarden:cloggrum_pickaxe =&eFrom further worlds | The Undergarden.
        undergarden:froststeel_pickaxe | Cold in the hand.
        undergarden:utherium_pickaxe | Red, and quick.
        undergarden:forgotten_pickaxe !big | Someone left it there. Its guardian minds.
        deeperdarker:resonarium_pickaxe <^ | The Otherside.
        deeperdarker:warden_pickaxe !big | It is quiet down there now.
        eternal_starlight:thermal_springstone_pickaxe <^ | Eternal Starlight, the warm one.
        eternal_starlight:glacite_pickaxe | The cold one.
        eternal_starlight:deepsilver_pickaxe | The deep one.
        eternal_starlight:starfire_pickaxe !big | The burning one.
        auroral:shimmersteel_pickaxe <^ | Auroral. It shimmers."""),
    ('left', 'minecraft:netherite_pickaxe', 250, [('iceandfire:dragonbone', 4)], """
        iceandfire:dragonbone_pickaxe =&eDragons and chaos | A dragon's bone, sharpened.
        iceandfire:dragonsteel_fire_pickaxe !big | Fire.
        iceandfire:dragonsteel_ice_pickaxe !big <^ | Ice.
        iceandfire:dragonsteel_lightning_pickaxe !big <^ | Lightning.
        cataclysm:black_steel_pickaxe <^ | L_Ender's Cataclysm.
        draconicevolution:wyvern_pickaxe !big <^ | Draconic Evolution. Fit it with modules.
        draconicevolution:draconic_pickaxe !big | The middle one.
        draconicevolution:chaotic_pickaxe !big | There is no next one."""),
    ('right', 'minecraft:netherite_pickaxe', 250, [('minecraft:redstone_block', 8)], """
        modern_industrialization:steam_mining_drill =&eDrills | Water, coal and noise.
        modern_industrialization:diesel_mining_drill !big | Fuel it. It takes three by three.
        extended_industrialization:electric_mining_drill !big | The clean one.
        immersiveengineering:drill <^ | Immersive Engineering. Give it a head and some biodiesel.
        oritech:hand_drill <^ | Oritech's, on power.
        pneumaticcraft:jackhammer <^ | PneumaticCraft's, on air. Choose the shape of the hole.
        ironstar:powered_drill !big <^ | IronStar's own.
        starwrought:meteor_drill !big | Made from what fell from the sky.
        industrialforegoing:infinity_drill !big <^ | Industrial Foregoing. Feed it power, it grows without end.
        any mininggadgets:mininggadget mininggadgets:mininggadget_simple mininggadgets:mininggadget_fancy @mininggadgets:mininggadget !big <^ =A Mining Gadget | Not a drill, a beam."""),
    ('right', 'modern_industrialization:steam_mining_drill', 100, [('minecraft:oak_log', 32)], """
        any minecraft:{iron,diamond,netherite}_axe @minecraft:iron_axe =&eFor wood | An ordinary axe.
        modern_industrialization:diesel_chainsaw | The whole tree.
        extended_industrialization:electric_chainsaw | The whole tree, politely.
        oritech:chainsaw | Oritech's.
        any mysticalagriculture:{inferium,prudentium,tertium,imperium,supremium,awakened_supremium,diamond}_sickle @mysticalagriculture:diamond_sickle <^ =A sickle | For leaves and grass, by the armful.
        any mysticalagriculture:{inferium,prudentium,tertium,imperium,supremium,awakened_supremium,diamond}_scythe @mysticalagriculture:diamond_scythe =A field scythe | For ripe crops, by the row."""),
    ('left', 'railcraft:steel_pickaxe', 100, [('minecraft:iron_ingot', 8)], """
        create:wrench =&eWrenches | You will need more than one. Create's turns things, and picks them up.
        immersiveengineering:hammer | Immersive Engineering raises whole buildings with this.
        ae2:certus_quartz_wrench | Applied Energistics.
        any mekanism:configurator @mekanism:configurator =Configurator | Mekanism. Decides which side does what.
        enderio:yeta_wrench | Ender IO.
        pneumaticcraft:pneumatic_wrench | PneumaticCraft, on air.
        modern_industrialization:wrench | Modern Industrialization.
        powah:wrench | Powah.
        integrateddynamics:wrench | Integrated Dynamics.
        rftoolsbase:smartwrench | RFTools.
        xycraft_machines:aluminum_wrench | XyCraft.
        oritech:wrench | Oritech."""),
])

WEA = ('weapons', '&cWeapons', 'minecraft:diamond_sword', 'minecraft:wooden_sword =&cWeapons | Blades, bows and staffs from every corner of the pack.', [
    ('right', None, 50, [('minecraft:arrow', 32)], """
        minecraft:stone_sword =&cBlades | A little better.
        minecraft:iron_sword !big | Now you can fight.
        minecraft:diamond_sword !big | Now they should worry.
        minecraft:netherite_sword !big | Now they run.
        minecraft:golden_sword <minecraft:stone_sword | For show.
        everythingcopper:copper_sword <minecraft:stone_sword | Between stone and iron.
        ae2:nether_quartz_sword <minecraft:iron_sword | Sharp stone.
        ae2:certus_quartz_sword <minecraft:iron_sword | Sharp, clear stone.
        ae2:fluix_sword <ae2:certus_quartz_sword | It comes with looting.
        aquaculture:neptunium_sword <minecraft:diamond_sword | Out of the sea."""),
    ('left', None, 100, [('minecraft:arrow', 32)], """
        minecraft:bow =&cFrom afar | Stick, string, distance.
        minecraft:crossbow | Slower, and harder.
        any minecraft:shield mekanismtools:{bronze,osmium,steel}_shield @minecraft:shield <^ =A shield | Hold it up.
        minecraft:trident !big <^ | The drowned have them. Kill enough of those.
        minecraft:mace !big <^ | Jump off something first.
        any mysticalagriculture:{inferium,prudentium,tertium,imperium,supremium,awakened_supremium}_bow @mysticalagriculture:inferium_bow <minecraft:bow =An essence bow | From the field.
        any mysticalagriculture:{inferium,prudentium,tertium,imperium,supremium,awakened_supremium}_crossbow @mysticalagriculture:inferium_crossbow <minecraft:crossbow =An essence crossbow | From the field, too.
        mekanism:electric_bow !big <minecraft:bow | It shoots power, not only arrows.
        aquaculture:neptunium_bow <minecraft:bow | It shoots straight under water.
        auroral:shimmersteel_bow <minecraft:bow | Auroral's."""),
    ('right', 'minecraft:iron_sword', 100, [('minecraft:iron_ingot', 8)], """
        mekanismtools:bronze_sword =&cMetals | Copper and tin.
        mekanismtools:lapis_lazuli_sword | Enchant it.
        mekanismtools:osmium_sword | Heavy.
        mekanismtools:steel_sword | Honest.
        railcraft:steel_sword | Just as honest.
        mekanismtools:refined_glowstone_sword !big | Quick.
        mekanismtools:refined_obsidian_sword !big | Final.
        ironstar:shadesteel_sword <^ | From IronStar Industries.
        iceandfire:silver_sword <^ | Bad for the undead.
        enderio:dark_steel_sword !big <^ | Ender IO. Give it power, and heads roll."""),
    ('right', 'minecraft:diamond_sword', 150, [('mysticalagriculture:inferium_essence', 16)], """
        mysticalagriculture:inferium_sword =&cFrom the field | Each one is made from the last.
        mysticalagriculture:prudentium_sword | The second.
        mysticalagriculture:tertium_sword | The third.
        mysticalagriculture:imperium_sword | The fourth.
        mysticalagriculture:supremium_sword !big | The fifth.
        mysticalagriculture:awakened_supremium_sword !big | And beyond.
        mysticalagriculture:soulium_dagger <^ | Kill with it to fill a soul jar.
        any mysticalagriculture:{passive,hostile}_soulium_dagger @mysticalagriculture:hostile_soulium_dagger =A chosen dagger | More souls, of one kind."""),
    ('left', 'minecraft:bow', 150, [('minecraft:redstone', 16)], """
        justdirethings:ferricore_sword =&cWith power | Just Dire Things. It learns.
        justdirethings:blazegold_sword | It learns, and it is warm.
        justdirethings:celestigem_sword !big | On power.
        justdirethings:eclipsealloy_sword !big | The best of the four.
        extended_industrialization:nano_saber !big <^ | Hum it goes.
        modern_industrialization:quantum_sword !big | One hit. Any mob, that is all.
        extended_industrialization:nano_quantum_saber !big | One hit, in style.
        oritech:electric_mace <^ | A mace with a cable, so to speak.
        pneumaticcraft:minigun !big <^ | Air and a great deal of ammunition.
        immersiveengineering:railgun !big <^ | It throws rods, very hard."""),
    ('left', 'minecraft:stone_sword', 100, [('minecraft:gold_ingot', 8)], """
        ars_nouveau:enchanters_sword =&cFor mages | Write a spell on it. Every hit casts it.
        ars_nouveau:spell_bow | Every arrow does.
        ars_nouveau:spell_crossbow | Every bolt does.
        ars_nouveau:enchanters_shield | A shield that mends itself with mana.
        naturesaura:infused_iron_sword <^ | Nature's Aura.
        naturesaura:sky_sword | From the End.
        naturesaura:depth_sword !big | From below.
        rootsclassic:living_sword <^ | Roots Classic. It grows back.
        rootsclassic:engraved_blade !big | With runes in it.
        evilcraft:vein_sword <^ | EvilCraft. It takes blood.
        neovitae:sentient_sword !big <^ | Neo Vitae. It wants to be used.
        astralsorcery:crystal_sword <^ | Astral Sorcery. As sharp as its crystal."""),
    ('left', 'ars_nouveau:enchanters_sword', 200, [('irons_spellbooks:arcane_essence', 16)], """
        irons_spellbooks:amethyst_rapier =&cIron's weapons | Thin and quick.
        irons_spellbooks:spellbreaker !big | It breaks spells, and whoever casts them.
        irons_spellbooks:autoloader_crossbow !big | It loads itself.
        irons_spellbooks:graybeard_staff <^ | A first staff.
        irons_spellbooks:ice_staff | For cold spells.
        irons_spellbooks:blood_staff !big | For red ones.
        irons_spellbooks:pyrium_staff !big | For hot ones."""),
    ('right', 'minecraft:stone_sword', 150, [('minecraft:iron_ingot', 16)], """
        twilightforest:ironwood_sword =&cThe Twilight Forest | A root with an edge.
        twilightforest:steeleaf_sword | It comes with looting.
        twilightforest:knightmetal_sword | Good against armor.
        twilightforest:fiery_sword !big | It burns them.
        twilightforest:ice_sword !big | It slows them.
        twilightforest:giant_sword !big | It is taller than you.
        twilightforest:glass_sword | One hit. Make it count.
        twilightforest:triple_bow !big <^ | Three arrows.
        twilightforest:seeker_bow !big | They find their way.
        twilightforest:ice_bow | It freezes.
        twilightforest:ender_bow | You and your target change places."""),
    ('right', 'twilightforest:ironwood_sword', 150, [('minecraft:gold_ingot', 16)], """
        aether:holystone_sword =&cThe Aether | It drops ambrosium at times.
        aether:zanite_sword | The older, the sharper.
        aether:gravitite_sword | It throws them up.
        aether:flaming_sword !big | Found, not made.
        aether:lightning_sword !big | Found, not made.
        aether:holy_sword !big | The undead can't bear it.
        aether:vampire_blade !big | What they lose, you gain.
        aether:phoenix_bow !big <^ | Every arrow burns."""),
    ('left', 'minecraft:iron_sword', 150, [('minecraft:diamond', 3)], """
        undergarden:cloggrum_sword =&cFurther worlds | The Undergarden.
        undergarden:froststeel_sword | It slows them.
        undergarden:utherium_sword | For things that rot.
        undergarden:forgotten_sword !big | From the forgotten ones.
        undergarden:forgotten_battleaxe !big | From the greatest of them.
        deeperdarker:resonarium_sword <^ | The Otherside.
        deeperdarker:warden_sword !big | It has heard everything.
        deeperdarker:sonorous_staff !big | It says it all back.
        the_bumblezone:stinger_spear <^ | The Bumblezone. Throw it."""),
    ('left', 'undergarden:cloggrum_sword', 200, [('minecraft:diamond', 3)], """
        eternal_starlight:thermal_springstone_sword =&cEternal Starlight | Warm.
        eternal_starlight:glacite_sword | Cold.
        eternal_starlight:deepsilver_sword | Deep.
        eternal_starlight:starfire_sword !big | Burning.
        eternal_starlight:energy_sword !big | Light, held together.
        eternal_starlight:crystal_greatsword !big | Two hands.
        eternal_starlight:moonring_greatsword !big | Two hands and a moon.
        eternal_starlight:starfall_longbow !big <^ | It brings something down.
        eternal_starlight:moonring_bow | It goes round.
        eternal_starlight:mechanical_crossbow | It clicks.
        eternal_starlight:petal_scythe <^ | It smells nice.
        eternal_starlight:crescent_spear | It comes back, in a way."""),
    ('right', 'minecraft:netherite_sword', 300, [('minecraft:netherite_scrap', 1)], """
        iceandfire:dragonbone_sword =&cDragons and legends | Light and hard.
        iceandfire:dragonsteel_fire_sword !big | It sets them alight.
        iceandfire:dragonsteel_ice_sword !big <^ | It freezes them.
        iceandfire:dragonsteel_lightning_sword !big <^ | It calls a storm.
        iceandfire:dragonbone_bow !big <^ | For dragons, against dragons.
        iceandfire:ghost_sword <^ | It sends a ghost of itself.
        iceandfire:tide_trident !big <^ | From a sea serpent.
        any iceandfire:stymphalian_bird_dagger iceandfire:hippogryph_sword @iceandfire:stymphalian_bird_dagger <^ =Claws and feathers | From things with wings.
        cataclysm:black_steel_sword <^ | L_Ender's Cataclysm. The great ones are in its own tab.
        cataclysm:cursed_bow !big | It hits again."""),
    ('right', 'iceandfire:dragonbone_sword', 500, [('minecraft:netherite_ingot', 1)], """
        draconicevolution:wyvern_sword =&cThe last ones | Draconic Evolution. Fit it with modules.
        draconicevolution:wyvern_bow | For what flies.
        draconicevolution:draconic_sword !big | One step on.
        draconicevolution:draconic_bow | One step on.
        draconicevolution:chaotic_sword !big | The end of that road.
        draconicevolution:chaotic_bow !big | The end of that one.
        draconicevolution:chaotic_staff !big | Sword, pickaxe and shovel, and nothing left standing.
        starwrought:starfall_blade !big <^ | Our own. Make it Star Touched, and it goes further than any of these.
        industrialforegoing:infinity_trident !big <^ | Industrial Foregoing. It grows with its power."""),
])

def hunt(who, icon, name, tiers, words, gift, xp=1):
    """the same prey three times, more each time"""
    out = []
    for n, (count, t) in enumerate(zip(tiers, words)):
        i, c = gift.split('*'); out.append(f'        kill {who} @{icon} x{count}{("", "", " !big")[n]}{"" if n else " <^"} +{i}*{int(c) * (1, 2, 5)[n]} ={name}{("", ": more", ": the lot")[n]} | {t}')
    return '\n'.join(out)
egg = lambda i: i + '_spawn_egg'
def easy(name, who, words, gift, tiers=(10, 40, 120)): return hunt('minecraft:' + who, egg('minecraft:' + who), name, tiers, words, gift)
def pack(mod, names, count, gift, text, hat=''):
    """one quest for each of a mod's many kinds"""
    return '\n'.join(f'        kill {mod}:{n}{hat} @{mod}:{n}{hat}_spawn_egg x{count} <^ +{gift} ={t} | {text}' for n, t in (x.split('=') for x in names.split(',')))

CREEP = 'badlands=Badlands creeper,bamboo=Bamboo creeper,beach=Beach creeper,birch=Birch creeper,cave=Cave creeper,dark_oak=Dark oak creeper,desert=Desert creeper,dripstone=Dripstone creeper,hills=Hills creeper,jungle=Jungle creeper,mushroom=Mushroom creeper,ocean=Ocean creeper,savannah=Savanna creeper,snowy=Snowy creeper,spruce=Spruce creeper,swamp=Swamp creeper'
ENDER = 'badlands=Badlands Enderman,cave=Cave Enderman,coral=Coral Enderman,crimson_forest=Crimson Enderman,dark_oak=Dark oak Enderman,desert=Desert Enderman,end=End Enderman,end_islands=Island Enderman,flower_fields=Flower Enderman,ice_spikes=Ice spike Enderman,mushroom_fields=Mushroom Enderman,nether_wastes=Nether Enderman,savanna=Savanna Enderman,snowy=Snowy Enderman,soulsand_valley=Soul Enderman,swamp=Swamp Enderman,warped_forest=Warped Enderman,windswept_hills=Windswept Enderman'
BOU = ('bounties', '&cBounties', 'minecraft:target', 'tip @minecraft:target =&cBounties | Someone pays for every one of these. The kill has to be yours, or a teammate\'s: machines earn nothing here. Every bounty is paid once.', [
    ('left', None, 25, [('minecraft:golden_apple', 1)], '\n'.join([
        easy('Zombies', 'zombie', ['It starts with ten.', 'You know the way by now.', 'The village sleeps well.'], 'minecraft:iron_ingot*4'),
        easy('Husks', 'husk', ['Zombies, dried. Look in the desert.', 'Bring something to eat.', 'The desert is yours.'], 'minecraft:gold_ingot*3', (5, 20, 60)),
        easy('Drowned', 'drowned', ['Zombies, wet.', 'Mind the tridents.', 'The sea is yours.'], 'minecraft:copper_ingot*8', (5, 20, 60)),
        '\n'.join(f'        kill variantsandventures:{n} @variantsandventures:{n}_spawn_egg x10 <kill_minecraft_husk_5 +minecraft:iron_ingot*8 ={n.capitalize()} | {t}' for n, t in (('gelid', 'A zombie from the snow.'), ('thicket', 'A zombie from the jungle.')))]).strip()),
    ('right', None, 25, [('minecraft:golden_apple', 1)], '\n'.join([
        easy('Skeletons', 'skeleton', ['Get close, or get cover.', 'Bones for the garden.', 'Not a rattle left.'], 'minecraft:arrow*16'),
        easy('Strays', 'stray', ['Skeletons from the snow. Their arrows slow you.', 'Dress warmly.', 'Even the snow is quiet.'], 'minecraft:arrow*16', (5, 20, 60)),
        easy('Bogged', 'bogged', ['Skeletons from the swamp. Their arrows are poisoned.', 'Bring milk.', 'The swamp smells better.'], 'minecraft:slime_ball*4', (5, 20, 60)),
        '\n'.join(f'        kill variantsandventures:{n} @variantsandventures:{n}_spawn_egg x10 <kill_minecraft_stray_5 +minecraft:arrow*32 ={n.capitalize()} | {t}' for n, t in (('murk', 'A skeleton that lay in the water.'), ('verdant', 'A skeleton the jungle grew over.')))]).strip()),
    ('right', None, 25, [('minecraft:tnt', 8)], '\n'.join([
        easy('Creepers', 'creeper', ['Hit, step back, hit.', 'Your walls thank you.', 'Silence, and no hole in the floor.'], 'minecraft:gunpowder*6'), pack('creeperoverhaul', CREEP, 5, 'minecraft:gunpowder*8', 'Its name tells you where to look.', '_creeper')]).strip()),
    ('left', None, 25, [('minecraft:ender_eye', 4)], '\n'.join([
        easy('Endermen', 'enderman', ['Look at their feet.', 'Fight under a low roof.', 'You can look up again.'], 'minecraft:ender_pearl*2', (5, 25, 80)), pack('endermanoverhaul', ENDER, 3, 'minecraft:ender_pearl*3', 'Its name tells you where to look.', '_enderman')]).strip()),
    ('right', 'kill_minecraft_skeleton_10', 25, [('minecraft:cobweb', 8)], '\n'.join([
        easy('Spiders', 'spider', ['They climb.', 'By day they only look at you.', 'Dust everywhere, but no webs.'], 'minecraft:string*8'),
        easy('Cave spiders', 'cave_spider', ['Small and poisonous. Look in old mines.', 'Break the spawner last.', 'The mine is open again.'], 'minecraft:spider_eye*4', (5, 25, 80)),
        easy('Slimes', 'slime', ['In swamps by night, or deep in certain chunks.', 'Many small ones count, too.', 'The floor is clean.'], 'minecraft:slime_ball*4', (10, 40, 120)),
        easy('Silverfish', 'silverfish', ['They live in the stone of strongholds.', 'Do not hit them slowly.', 'Only stone in the stone.'], 'minecraft:iron_nugget*16', (5, 20, 60))]).strip()),
    ('left', 'kill_minecraft_zombie_10', 50, [('minecraft:emerald', 8)], '\n'.join([
        easy('Pillagers', 'pillager', ['They fly a flag, you can\'t miss it.', 'The tower first.', 'No more flags.'], 'minecraft:emerald*2', (5, 25, 80)),
        easy('Vindicators', 'vindicator', ['The one with the axe.', 'Keep a door between you.', 'All axes down.'], 'minecraft:emerald*3', (3, 12, 40)),
        easy('Evokers', 'evoker', ['He drops a totem.', 'And another.', 'You will not need so many.'], 'minecraft:emerald*4', (1, 5, 15)),
        easy('Witches', 'witch', ['She drinks when you hit her. Hit faster.', 'Stand close, she throws badly.', 'The hut is for sale.'], 'minecraft:glowstone_dust*6', (3, 12, 40)),
        '        kill minecraft:ravager @minecraft:ravager_spawn_egg x3 !big <^ +minecraft:saddle*1 =Ravagers | They come with a raid. You came with a plan.']).strip()),
    ('right', 'kill_minecraft_creeper_10', 50, [('minecraft:magma_cream', 8)], '\n'.join([
        easy('Blazes', 'blaze', ['Snowballs hurt them.', 'Stand in a corner.', 'The fortress is dark.'], 'minecraft:blaze_rod*2', (5, 25, 80)),
        easy('Wither skeletons', 'wither_skeleton', ['Keep them two blocks low, they can\'t follow.', 'Three skulls, was it?', 'More skulls than you will ever need.'], 'minecraft:coal_block*2', (5, 25, 100)),
        easy('Magma cubes', 'magma_cube', ['They jump, you duck.', 'Try the basalt.', 'It is a little cooler now.'], 'minecraft:magma_cream*3', (5, 25, 80)),
        easy('Ghasts', 'ghast', ['Send it back to them.', 'And again.', 'No more crying.'], 'minecraft:ghast_tear*1', (1, 5, 15)),
        easy('Hoglins', 'hoglin', ['Dinner, but it fights.', 'They fear warped fungus.', 'Dinner for the village.'], 'minecraft:cooked_porkchop*8', (3, 15, 50)),
        '        kill minecraft:piglin_brute @minecraft:piglin_brute_spawn_egg x3 !big <^ +minecraft:gold_block*2 =Piglin brutes | Gold does not calm them.']).strip()),
    ('left', 'kill_minecraft_enderman_5', 50, [('minecraft:shulker_shell', 2)], '\n'.join([
        easy('Shulkers', 'shulker', ['Mind your head.', 'Bring a bow.', 'More boxes than things.'], 'minecraft:shulker_shell*1', (3, 12, 40)),
        easy('Endermites', 'endermite', ['Throw pearls until one crawls out.', 'You throw a lot.', 'All that, for a mite.'], 'minecraft:ender_pearl*2', (1, 3, 10)),
        easy('Phantoms', 'phantom', ['Do not sleep for three nights.', 'You look tired.', 'Go to bed.'], 'minecraft:phantom_membrane*2', (3, 12, 40)),
        easy('Guardians', 'guardian', ['Break their line of sight.', 'Sponge is nice, too.', 'The temple is yours.'], 'minecraft:prismarine_crystals*8', (5, 25, 80)),
        easy('Breezes', 'breeze', ['Arrows do nothing. Walk up to it.', 'They live in trial chambers.', 'No wind.'], 'minecraft:wind_charge*8', (3, 10, 30))]).strip()),
    ('right', 'kill_minecraft_wither_skeleton_5', 500, [('minecraft:netherite_scrap', 2)], """
        kill minecraft:elder_guardian @minecraft:elder_guardian_spawn_egg x1 +minecraft:sponge*4 =&cThe old bosses | An Elder Guardian. He makes your arms tired.
        kill minecraft:wither @minecraft:wither_skeleton_skull x1 !big +minecraft:diamond*8 =The Wither | Underground, please.
        kill minecraft:warden @minecraft:warden_spawn_egg x1 !big +minecraft:diamond*8 =The Warden | You could also just walk away.
        kill minecraft:ender_dragon @minecraft:dragon_head x1 !big +minecraft:diamond*16 =The Ender Dragon | The crystals first."""),
    ('left', 'kill_minecraft_warden_1', 500, [('minecraft:diamond', 8)], """
        kill twilightforest:naga @twilightforest:naga_spawn_egg x1 +minecraft:diamond*2 =&cThe Twilight Forest | The Naga. Let it run into something.
        kill twilightforest:lich @twilightforest:lich_spawn_egg x1 !big +minecraft:diamond*3 =The Lich | Send his own shots back at him.
        kill twilightforest:minoshroom @twilightforest:minoshroom_spawn_egg x1 <^ +minecraft:diamond*3 =The Minoshroom | At the bottom of the maze.
        kill twilightforest:hydra @twilightforest:hydra_spawn_egg x1 !big +minecraft:diamond*5 =The Hydra | Hit into the open mouth.
        kill twilightforest:knight_phantom @twilightforest:knight_phantom_spawn_egg x6 <^ +minecraft:diamond*3 =The Knight Phantoms | All six.
        kill twilightforest:ur_ghast @twilightforest:ur_ghast_spawn_egg x1 !big +minecraft:diamond*5 =The Ur-Ghast | Bring the traps to life.
        kill twilightforest:alpha_yeti @twilightforest:alpha_yeti_spawn_egg x1 <^ +minecraft:diamond*3 =The Alpha Yeti | He throws you. Come back.
        kill twilightforest:snow_queen @twilightforest:snow_queen_spawn_egg x1 !big +minecraft:diamond*5 =The Snow Queen | At the top of a very tall palace."""),
    ('left', 'kill_twilightforest_naga_1', 500, [('minecraft:diamond', 8)], """
        kill aether:slider @aether:slider_spawn_egg x1 +minecraft:gold_block*2 =&cOther worlds | The Slider, in the Aether. Only a pickaxe hurts it.
        kill aether:valkyrie_queen @aether:valkyrie_queen_spawn_egg x1 !big +minecraft:gold_block*4 =The Valkyrie Queen | Ten medals first, she is strict about that.
        kill aether:sun_spirit @aether:sun_spirit_spawn_egg x1 !big +minecraft:gold_block*6 =The Sun Spirit | Hit his ice back at him.
        kill undergarden:forgotten_guardian @undergarden:forgotten_guardian_spawn_egg x1 !big <^ +minecraft:diamond*4 =The Forgotten Guardian | It has waited a long time, in the Undergarden.
        kill eternal_starlight:starlight_golem @eternal_starlight:starlight_golem_spawn_egg x1 !big <^ +minecraft:diamond*4 =The Starlight Golem | Cut its power first.
        kill eternal_starlight:lunar_monstrosity @eternal_starlight:lunar_monstrosity_spawn_egg x1 !big +minecraft:diamond*6 =The Lunar Monstrosity | A flower, in a way.
        kill ars_nouveau:wilden_boss @ars_nouveau:wilden_tribute x1 !big <^ +minecraft:diamond*4 =The Wilden Chimera | Ars Nouveau. You have to call it.
        kill irons_spellbooks:dead_king @irons_spellbooks:dead_king_corpse_spawn_egg x1 !big <^ +minecraft:diamond*4 =The Dead King | Iron's Spells. He sits in his catacombs, and gets up twice.
        kill irons_spellbooks:fire_boss @irons_spellbooks:fire_rune x1 !big +minecraft:diamond*6 =The knight of fire | Iron's Spells, and it is hot in there."""),
    ('right', 'kill_minecraft_wither_1', 750, [('minecraft:netherite_ingot', 1)], """
        kill cataclysm:ender_guardian @cataclysm:ender_guardian_spawn_egg x1 +minecraft:diamond*6 =&cL_Ender's Cataclysm | The Ender Guardian. Bring good armor to all of these.
        kill cataclysm:netherite_monstrosity @cataclysm:netherite_monstrosity_spawn_egg x1 !big <^ +minecraft:diamond*8 =The Netherite Monstrosity | Slow. It only needs one hit.
        kill cataclysm:ignis @cataclysm:ignis_spawn_egg x1 !big <^ +minecraft:diamond*10 =Ignis | He heals when he hits you.
        kill cataclysm:the_harbinger @cataclysm:the_harbinger_spawn_egg x1 !big <^ +minecraft:diamond*8 =The Harbinger | Half Wither, half machine.
        kill cataclysm:the_leviathan @cataclysm:the_leviathan_spawn_egg x1 !big <^ +minecraft:diamond*10 =The Leviathan | It has the water, you have the air.
        kill cataclysm:ancient_remnant @cataclysm:ancient_remnant_spawn_egg x1 !big <^ +minecraft:diamond*10 =The Ancient Remnant | Under a pyramid, for good reason.
        kill cataclysm:maledictus @cataclysm:maledictus_spawn_egg x1 !big <^ +minecraft:diamond*10 =Maledictus | Watch him, he comes from behind.
        kill cataclysm:scylla @cataclysm:scylla_spawn_egg x1 !big <^ +minecraft:diamond*10 =Scylla | Storm and sea."""),
    ('right', 'kill_minecraft_ender_dragon_1', 750, [('iceandfire:dragonbone', 8)], """
        kill iceandfire:cyclops @iceandfire:cyclops_eye x1 +minecraft:diamond*3 =&cBeasts of legend | A cyclops. He counts his sheep.
        kill iceandfire:troll @iceandfire:troll_tusk x3 +minecraft:diamond*3 =Trolls | Wait for the sun.
        kill iceandfire:gorgon @iceandfire:gorgon_head x1 !big <^ +minecraft:diamond*5 =The Gorgon | Do not look.
        kill iceandfire:sea_serpent @iceandfire:sea_serpent_fang x1 !big <^ +minecraft:diamond*5 =A sea serpent | It jumps. Be on land.
        kill iceandfire:hydra @iceandfire:hydra_fang x1 !big <^ +minecraft:diamond*5 =The other hydra | Burn the necks.
        kill iceandfire:fire_dragon @iceandfire:fire_dragon_heart x1 !big <^ +minecraft:diamond*8 =A fire dragon | The young ones count, too.
        kill iceandfire:ice_dragon @iceandfire:ice_dragon_heart x1 !big <^ +minecraft:diamond*8 =An ice dragon | It nests in the cold.
        kill iceandfire:lightning_dragon @iceandfire:lightning_dragon_heart x1 !big <^ +minecraft:diamond*8 =A lightning dragon | Take off the metal."""),
    ('right', 'kill_cataclysm_ender_guardian_1', 1500, [('minecraft:netherite_ingot', 4)], """
        kill dwquests:unmade @starwrought:matter_singularity x1 +minecraft:diamond_block*2 =&5The Hollow Rift | The Unmade. Our own three wait behind the portal at spawn.
        kill dwquests:devourer @starwrought:tidal_singularity x1 !big <^ +minecraft:diamond_block*2 =The Devourer | Stay off its teeth.
        kill dwquests:echo @starwrought:soul_singularity x1 !big <^ +minecraft:diamond_block*2 =The Echo | It fights the way you do.
        kill draconicevolution:draconic_guardian @draconicevolution:dragon_heart x1 !big <^ +minecraft:nether_star*4 =The Draconic Guardian | Draconic Evolution's, at the middle of chaos."""),
])
W = '{oak,spruce,birch,dark_oak,cherry}'
TIP = ('building', '&aBuilding tips', 'minecraft:bricks', 'tip @minecraft:bricks =&aBuilding tips | How to make a base you like coming home to. Ticks are advice: read, try, tick. The rest are blocks worth knowing, and one of each is enough.', [
    ('left', None, 25, [('minecraft:oak_log', 32)], """
        tip @minecraft:map =&aBefore you start | Look at the place first. A house that follows the hill looks better than a hill cut flat for a house.
        tip @minecraft:oak_sign =Give it a job | Decide what each room is for before you build it. Storage, machines, magic, a bed. The rooms tell you how large the house must be.
        tip @minecraft:paper !big =Draw it small | Lay the outline on the ground in wool or dirt and walk through it. Moving a line of dirt is cheap, moving a wall is not.
        tip @minecraft:stick =Leave room | Machines, cables and pipes want space. Leave a floor of two or three blocks under the machine hall, and you will thank yourself later.
        tip @minecraft:clock =Build in turns | Shape first, then roof, then windows, then details. Who starts with the details never finishes the roof."""),
    ('left', None, 25, [('minecraft:stone_bricks', 64)], """
        tip @minecraft:stone_bricks =&aShape | A box is a box, whatever it is made of. Put two or three boxes of different size and height together, and it is a house.
        tip @minecraft:oak_log !big =Depth | Pull the frame one block out, and set the wall behind it. Shadows do half the work.
        tip @minecraft:oak_stairs =Break the line | Stairs, slabs and walls along a flat side stop it from looking flat. A few, not all over.
        tip @minecraft:spruce_trapdoor =Small things | Trapdoors as shutters, buttons as knobs, walls as posts, a barrel as a crate. Look at what a block looks like, not at what it is called.
        tip @minecraft:mossy_stone_bricks !big =Wear and tear | Mix a few cracked and mossy ones in, more at the bottom than at the top. New walls look made, old ones look lived in.
        tip @minecraft:brick_wall =Round things | A circle is long lines on the sides and short ones on the corners: 5, 2, 1, 1, 2, 5. Look one up, nobody does it by heart."""),
    ('right', None, 25, [('minecraft:white_dye', 8)], """
        tip @minecraft:cyan_dye =&aColor | Take three blocks: one for most of it, one for the frame, one for the odd spot. More than five, and it gets loud.
        tip @minecraft:deepslate_bricks !big =Light and dark | Dark below, light above looks steady. The other way round looks as if it might fall on you.
        tip @minecraft:gray_concrete =From one to the next | Blend with neighbors: stone, andesite, gravel, cobblestone. Scatter them where they meet.
        any dyenamics:{amber,peach,mint,navy,lavender,honey,rose,wine}_wool @dyenamics:mint_wool x8 =More colors | Dyenamics brings the ones between the sixteen. Wool, concrete, glass, beds and candles.
        any dyenamics:{amber,peach,mint,navy,lavender,honey,rose,wine}_dye @dyenamics:navy_dye =Mix them | Two ordinary dyes, most of the time."""),
    ('right', None, 50, [('rechiseled:chisel', 1)], """
        any chisel:chisel rechiseled:chisel chipped:chisel @chisel:chisel =&aChisels | One block, a hundred faces. Hold a chisel, choose a look, and swap the ones in the wall in place.
        rechiseled:chisel | Its blocks often join up into one large picture. Lay a whole wall and see.
        chipped:mason_table !big | Chipped has a bench for each trade. This one does stone.
        chipped:carpenters_table | Wood: planks, logs, crates, doors.
        chipped:glassblower | Glass with frames, shapes and patterns.
        chipped:loom_table | Wool and carpet.
        chipped:botanist_workbench | Plants, leaves, mushrooms, vines.
        chipped:alchemy_bench | Froglights and other glowing things.
        chipped:tinkering_table | Lanterns, chains, bars, redstone lamps.
        minecraft:stonecutter <^ | The plain one. It wastes nothing, a crafting table does."""),
    ('right', 'chisel_any', 50, [('framedblocks:framed_cube', 32)], """
        any framedblocks:{framed_cube,framed_slope,framed_slab,framed_stairs} @framedblocks:framed_cube x8 =&aFramed blocks | A shape without a skin. Click it with any block, and it wears that one.
        framedblocks:framing_saw !big | All the shapes, in one table. Slopes, corners, half slabs, pillars, prisms.
        framedblocks:framed_hammer | Changes how they join.
        framedblocks:framed_wrench | Turns them after you have placed them.
        framedblocks:framed_blueprint | Takes one down in memory, skin and all, and sets it again.
        tip @framedblocks:framed_slope =Roofs that slope | Framed slopes with roof tiles on them look softer than stairs. Try a prism on the ridge.
        minecraft:glowstone_dust <^ | Click a framed block with it, and it glows.
        domum_ornamentum:architectscutter <^ | The other way: choose two blocks, and get one timber frame, shingle or door out of both."""),
    ('left', 'tip_shape', 50, [('minecraft:oak_planks', 64)], f"""
        any mcwroofs:{W}_roof mcwroofs:{{stone,bricks,thatch}}_roof @mcwroofs:bricks_roof x8 =&aRoofs | Macaw's. They come steep, flat and for the attic, and they fit each other.
        tip @mcwroofs:oak_steep_roof =Which roof | Steep for towers and cold lands, flat for warm ones. Let it hang over the wall by one block.
        mcwroofs:rain_gutter | Yes, really. And it looks right.
        any mcwwindows:{W}_window mcwwindows:{W}_plank_window @mcwwindows:oak_window !big =Windows | Two high at least, and the same height all round.
        any mcwwindows:{W}_shutter mcwwindows:{W}_blinds @mcwwindows:oak_shutter =Shutters and blinds | They move.
        any mcwwindows:{W}_curtain_rod mcwwindows:white_curtain @mcwwindows:white_curtain =Curtains | They move, too.
        any mcwwindows:{W}_log_parapet @mcwwindows:oak_log_parapet =Window sills | For the flowers."""),
    ('left', 'bricks_roof_any', 50, [('minecraft:iron_ingot', 8)], f"""
        any mcwdoors:{W}_barn_door mcwdoors:oak_cottage_door mcwdoors:{W}_japanese_door mcwdoors:{W}_glass_door @mcwdoors:oak_cottage_door =&aWays in | A door says what kind of house it is.
        any mcwdoors:garage_{{white,silver,black}}_door @mcwdoors:garage_white_door =A garage | For large doors, to large machines.
        any mcwdoors:iron_portcullis mcwdoors:wooden_portcullis @mcwdoors:iron_portcullis !big =A portcullis | It is a castle now.
        any mcwtrpdoors:{W}_barn_trapdoor mcwtrpdoors:{W}_glass_trapdoor @mcwtrpdoors:oak_glass_trapdoor =Trapdoors | They match the doors.
        any mcwfences:{W}_picket_fence mcwfences:{W}_highley_gate @mcwfences:oak_picket_fence x8 <^ =A fence | A garden without one is a field.
        any mcwfences:{W}_hedge mcwfences:azalea_hedge @mcwfences:oak_hedge x8 =A hedge | A fence that is green.
        any mcwpaths:{{stone,brick,andesite,granite}}_flagstone mcwpaths:gravel_path_block @mcwpaths:stone_flagstone x8 !big <^ =A path | From the gate to the door. Let it bend a little.
        any mcwbridges:rope_{W}_bridge mcwbridges:iron_bridge mcwbridges:brick_bridge @mcwbridges:rope_oak_bridge x8 =A bridge | Over the water you dug, so that you need one."""),
    ('right', None, 50, [('minecraft:glowstone', 16)], """
        tip @minecraft:lantern =&aLight | Nothing is born where there is any light at all. So light for the look, and hide the rest.
        any minecraft:{ochre,verdant,pearlescent}_froglight @minecraft:pearlescent_froglight =Under the carpet | A bright block with a carpet or a slab of glass on it lights the room, and nobody sees how.
        torchmaster:megatorch !big | No monster appears near it, in a large circle. Then all your lamps are only for looks.
        torchmaster:feral_flare_lantern | Puts light in every dark corner around it by itself.
        torchmaster:dreadlamp | Like the megatorch, but for animals.
        any simplylight:{lamp_post,wall_lamp,edge_light,rodlamp,lightbulb} @simplylight:lamp_post <^ =Plain lamps | Simply Light: thin, clean and bright.
        any mcwlights:{iron,copper,golden}_chandelier @mcwlights:golden_chandelier !big =A chandelier | For a high hall. A low one, and you hit your head.
        any mcwlights:classic_street_lamp mcwlights:double_street_lamp @mcwlights:classic_street_lamp =Street lamps | For the path.
        any mcwlights:{garden_light,thin_garden_light,round_garden_light,tower_garden_light} @mcwlights:garden_light =Garden lights | For beside the path.
        any xycraft_world:lamp_{cube,flush,pillar,lantern}_white @xycraft_world:lamp_cube_white <^ =Colored lamps | XyCraft: every color, and they really glow."""),
    ('left', 'oak_window_any', 50, [('minecraft:glass', 64)], """
        any connectedglass:{borderless,clear,scratched}_glass @connectedglass:borderless_glass x8 =&aGlass | One large pane, no lines between.
        any glassential:glass_ethereal glassential:glass_ghostly @glassential:glass_ethereal !big =Glass you walk through | Keeps monsters out and lets you in, or the other way round.
        glassential:one_way_glass | You see them. They see a wall.
        glassential:glass_light | Glass, and a lamp.
        glassential:tinted_glass_door | Even the door.
        any mekanism:structural_glass mekanismgenerators:reactor_glass bigreactors:basic_reactorglass @mekanism:structural_glass <^ =Glass for machines | Multiblocks have their own. It looks good in an ordinary window, too."""),
    ('right', 'tip_color', 50, [('minecraft:bone_meal', 32)], """
        naturescompass:naturescompass =&aNew woods | Looks for the biome you want. Many biomes, many trees.
        any biomeswevegone:{ebony,fir,cika,palm,maple,aspen,baobab,pine,holly}_log @biomeswevegone:maple_log x8 !big =Woods from far away | Oh The Biomes We've Gone: from nearly white to nearly black.
        any regions_unexplored:{palm,pine,larch,maple,mauve,kapok,alpha,baobab,joshua}_log @regions_unexplored:mauve_log x8 =Stranger woods | Regions Unexplored. Some of them are blue.
        any ars_nouveau:{blue,red,purple,green}_archwood_log @ars_nouveau:purple_archwood_log x8 =Archwood | Ars Nouveau's trees come in four colors.
        any biomeswevegone:dacite regions_unexplored:argillite regions_unexplored:chalk @biomeswevegone:dacite x8 <^ =New stones | Whole cliffs of them, and all take a chisel."""),
    ('left', 'tip_before_you_start', 100, [('buildinggadgets2:construction_paste', 32)], """
        buildinggadgets2:gadget_building =&aBy the hundred | Fifteen blocks at a click. Take it as soon as you can.
        buildinggadgets2:gadget_exchanging | Changed your mind about the wall? Swap it.
        buildinggadgets2:gadget_copy_paste !big | The second tower is free.
        buildinggadgets2:gadget_cut_paste | One to the left.
        buildinggadgets2:gadget_destruction | And undo is on the same tool.
        charginggadgets:charging_station <^ | They run on power. Put this next to your bed.
        any constructionstick:{wooden,copper,iron,diamond,netherite}_stick @constructionstick:iron_stick <^ =A construction stick | The small brother, and no power needed.
        minecraft:scaffolding <^ x16 | Climb inside, sneak to go down, knock out the lowest to take all of it."""),
    ('right', 'tip_light', 50, [('minecraft:white_wool', 16)], f"""
        any handcrafted:{W}_table handcrafted:{W}_chair handcrafted:{W}_couch @handcrafted:oak_couch =&aInside | Furnish in groups: a couch, a table, a lamp. Not one thing along each wall.
        tip @minecraft:white_carpet =Floors | A rug in the middle makes a large room small enough to like. So does a lower ceiling.
        any mcwfurnitures:{W}_desk mcwfurnitures:{W}_bookshelf mcwfurnitures:{W}_wardrobe @mcwfurnitures:oak_desk !big =An office | For all the plans.
        any cookingforblockheads:cooking_table refurbished_furniture:light_fridge @refurbished_furniture:light_fridge =A kitchen | It can really cook, not only look like it.
        any supplementaries:{{pedestal,item_shelf,hourglass,globe,statue}} @supplementaries:globe =Odds and ends | Shelves that hold things, a globe that turns.
        any supplementaries:flower_box supplementaries:planter minecraft:flower_pot @supplementaries:planter =Something green | Every room, one plant.
        any handcrafted:{{fox,bear,goat,wolf,creeper,skeleton}}_trophy @handcrafted:fox_trophy =Trophies | You have fought enough for them. See the bounties.
        any mcwholidays:{{garland,snowman,pine_top,wooden_sled}} @mcwholidays:garland !big =A holiday | Once a year, go all in."""),
    ('right', 'tip_leave_room', 50, [('mcwfences:oak_hedge', 16)], """
        tip @minecraft:shears =&aOutside | Plant bushes where wall and ground meet. That hard line is what makes a house look dropped there.
        any chipped:watering_can minecraft:bone_meal @minecraft:bone_meal =Grass and flowers | A little bone meal and it is a garden.
        tip @minecraft:oak_sapling !big =A tree of your own | Build one big tree by hand: a trunk that leans, branches, leaves in clouds. It holds the whole yard together.
        tip @minecraft:water_bucket =Water | A pond with uneven edges, gravel and clay on the floor, a lily pad. Never a square one.
        minecraft:campfire | A smoking chimney. Hay under it makes the smoke go higher.
        tip @minecraft:spyglass !big =Step back | Go far away and look at it from there, by day and by night. You will see at once what is missing.""")
])
ALL = [ARM, TOO, WEA, BOU, TIP]
