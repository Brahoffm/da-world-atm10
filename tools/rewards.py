"""Rewards by chance and by choice.
A pouch gives one thing at random, a crate gives three, a pick lets you choose one. No mark: common; ~ uncommon; ! rare.
Never in here: creative things, black holes and singularities, boss relics, sigils, anything made by the ATM team."""

# tab: name, items. The materials a tab is about, so that a lucky pull helps with the next quest
POUCH = {
    'create': ('Clockwork pouch', 'create:andesite_alloy*16 create:shaft*16 create:cogwheel*8 create:belt_connector*4 create:zinc_ingot*16 create:brass_ingot*8 ~create:electron_tube*4 ~create:brass_casing*4 ~create:sturdy_sheet*2 !create:precision_mechanism*2'),
    'ae2': ('Fluix pouch', 'ae2:certus_quartz_crystal*16 ae2:fluix_crystal*8 ae2:silicon*8 ae2:sky_stone_block*16 ae2:quartz_fiber*4 ae2:fluix_glass_cable*16 ~ae2:logic_processor*4 ~ae2:calculation_processor*4 ~ae2:engineering_processor*4 !ae2:item_storage_cell_4k*1'),
    'mekanism': ('Alloy pouch', 'mekanism:ingot_osmium*16 mekanism:alloy_infused*8 mekanism:basic_control_circuit*4 mekanism:ingot_steel*16 mekanism:enriched_redstone*8 mekanism:basic_universal_cable*8 ~mekanism:advanced_control_circuit*2 ~mekanism:alloy_reinforced*4 ~mekanism:upgrade_speed*2 !mekanism:elite_control_circuit*2'),
    'immersiveengineering': ('Engineer\'s pouch', 'immersiveengineering:coal_coke*16 immersiveengineering:treated_wood_horizontal*32 immersiveengineering:hemp_fiber*16 immersiveengineering:component_iron*4 immersiveengineering:wirecoil_copper*8 immersiveengineering:cokebrick*16 ~immersiveengineering:component_steel*4 ~immersiveengineering:wirecoil_electrum*8 ~immersiveengineering:light_engineering*2 !immersiveengineering:heavy_engineering*2'),
    'powah': ('Charged pouch', 'powah:dielectric_paste*16 powah:uraninite*8 powah:dielectric_rod*8 powah:dielectric_casing*4 powah:capacitor_basic*2 powah:steel_energized*4 ~powah:capacitor_basic_large*2 ~powah:dry_ice*4 ~powah:ender_core*1 !powah:crystal_blazing*2'),
    'oritech': ('Workshop pouch', 'oritech:machine_plating_block*8 oritech:energy_pipe*8 oritech:item_pipe*8 oritech:plastic_sheet*4 oritech:magnetic_coil*2 oritech:motor*1 ~oritech:machine_core_2*2 ~oritech:carbon_fibre_strands*4 ~oritech:adamant_ingot*2 !oritech:machine_speed_addon*1'),
    'pneumaticcraft': ('Pressure pouch', 'pneumaticcraft:reinforced_stone*32 pneumaticcraft:pressure_tube*8 pneumaticcraft:ingot_iron_compressed*8 pneumaticcraft:plastic*4 pneumaticcraft:pressure_chamber_wall*8 pneumaticcraft:heat_pipe*4 ~pneumaticcraft:capacitor*4 ~pneumaticcraft:transistor*4 ~pneumaticcraft:speed_upgrade*2 !pneumaticcraft:printed_circuit_board*2'),
    'industrialforegoing': ('Plastic pouch', 'industrialforegoing:plastic*16 industrialforegoing:dryrubber*8 industrialforegoing:fertilizer*16 industrialforegoing:conveyor*8 minecraft:slime_ball*8 ~industrialforegoing:machine_frame_pity*1 ~industrialforegoing:pink_slime_ingot*2 !industrialforegoing:machine_frame_simple*1'),
    'refinedstorage': ('Grid pouch', 'refinedstorage:quartz_enriched_iron*16 refinedstorage:processor_binding*8 refinedstorage:cable*8 refinedstorage:basic_processor*2 ae2:silicon*8 ~refinedstorage:improved_processor*2 ~refinedstorage:machine_casing*2 ~refinedstorage:1k_storage_part*1 !refinedstorage:4k_storage_part*1'),
    'enderio': ('Conduit pouch', 'enderio:conduit_binder*8 enderio:conductive_alloy_ingot*4 enderio:pulsating_alloy_ingot*4 enderio:energetic_alloy_ingot*2 enderio:grains_of_infinity*8 enderio:basic_capacitor*2 ~enderio:dark_steel_ingot*4 ~enderio:soularium_ingot*4 ~enderio:vibrant_alloy_ingot*2 !enderio:double_layer_capacitor*1'),
    'modern_industrialization': ('Factory pouch', 'modern_industrialization:coke*16 modern_industrialization:bronze_ingot*16 modern_industrialization:steel_ingot*8 modern_industrialization:rubber_sheet*8 modern_industrialization:fire_clay_brick*16 ~modern_industrialization:analog_circuit*2 ~modern_industrialization:motor*1 ~modern_industrialization:inductor*2 !modern_industrialization:electronic_circuit*1'),
    'ars_nouveau': ('Source pouch', 'ars_nouveau:source_gem*8 ars_nouveau:magebloom_fiber*8 ars_nouveau:sourceberry_bush*8 ars_nouveau:blank_parchment*4 ars_nouveau:warp_scroll*1 ~ars_nouveau:blank_thread*2 ~ars_nouveau:manipulation_essence*2 ~ars_nouveau:abjuration_essence*2 ~ars_nouveau:conjuration_essence*2 !ars_nouveau:wilden_horn*2'),
    'irons_spellbooks': ('Ink pouch', 'irons_spellbooks:arcane_essence*16 irons_spellbooks:common_ink*2 irons_spellbooks:magic_cloth*2 irons_spellbooks:hogskin*2 minecraft:paper*16 ~irons_spellbooks:uncommon_ink*2 ~irons_spellbooks:arcane_ingot*1 ~irons_spellbooks:cinder_essence*2 !irons_spellbooks:rare_ink*1'),
    'occultism': ('Whispering pouch', 'occultism:datura_seeds*4 occultism:tallow*8 occultism:otherstone*8 occultism:otherworld_log*8 occultism:chalk_white*1 ~occultism:spirit_attuned_gem*2 ~occultism:book_of_binding_empty*1 !occultism:iesnium_ingot*2'),
    'mysticalagriculture': ('Seed pouch', 'mysticalagriculture:inferium_essence*32 mysticalagriculture:prosperity_shard*8 mysticalagriculture:prudentium_essence*8 mysticalagriculture:soulium_dust*8 ~mysticalagriculture:tertium_essence*8 ~mysticalagriculture:prosperity_seed_base*2 ~mysticalagriculture:mystical_fertilizer*2 !mysticalagriculture:imperium_essence*4'),
    'forbidden_arcanus': ('Aureal pouch', 'forbidden_arcanus:arcane_crystal*4 forbidden_arcanus:arcane_crystal_dust*8 forbidden_arcanus:darkstone*32 forbidden_arcanus:mundabitur_dust*4 ~forbidden_arcanus:deorum_ingot*2 ~forbidden_arcanus:rune*2 !forbidden_arcanus:obsidiansteel_ingot*1'),
    'evilcraft': ('Blood pouch', 'evilcraft:dark_gem*4 evilcraft:hardened_blood_shard*4 evilcraft:undead_sapling*2 ~evilcraft:dark_power_gem*1 ~evilcraft:blood_infusion_core*1 !evilcraft:garmonbozia*1'),
    'naturesaura': ('Aura pouch', 'naturesaura:gold_leaf*8 naturesaura:gold_powder*8 naturesaura:infused_iron*4 naturesaura:infused_stone*16 ~naturesaura:token_joy*1 ~naturesaura:calling_spirit*2 !naturesaura:sky_ingot*1'),
    'neovitae': ('Rune pouch', 'neovitae:rune_blank*4 neovitae:tabula_rasa*4 neovitae:ritual_stone*4 neovitae:throwing_dagger*8 ~neovitae:tabula_robur*2 !neovitae:ingot_hellforged*1'),
    'twilightforest': ('Twilight pouch', 'twilightforest:ironwood_ingot*4 twilightforest:steeleaf_ingot*4 twilightforest:torchberries*16 twilightforest:naga_scale*2 ~twilightforest:charm_of_life_1*1 ~twilightforest:charm_of_keeping_1*1 ~twilightforest:armor_shard*9 !twilightforest:carminite*2'),
    'aether': ('Cloud pouch', 'aether:ambrosium_shard*16 aether:zanite_gemstone*4 aether:golden_amber*8 aether:healing_stone*1 ~aether:enchanted_gravitite*1 ~aether:golden_parachute*1 !aether:life_shard*1'),
    'undergarden': ('Deep pouch', 'undergarden:cloggrum_ingot*4 undergarden:underbeans*16 undergarden:shard_torch*16 undergarden:depthrock_pebble*32 ~undergarden:froststeel_ingot*4 ~undergarden:utherium_crystal*2 !undergarden:regalium_crystal*1'),
    'eternal_starlight': ('Starlit pouch', 'eternal_starlight:thermal_springstone_ingot*4 eternal_starlight:glacite_shard*4 eternal_starlight:deepsilver_ingot*4 minecraft:golden_carrot*8 ~eternal_starlight:aethersent_ingot*2 ~eternal_starlight:malarite*2 !eternal_starlight:starlit_diamond*1'),
    'the_bumblezone': ('Sticky pouch', 'the_bumblezone:pollen_puff*16 the_bumblezone:honey_crystal_shards*8 the_bumblezone:carvable_wax*16 the_bumblezone:bee_stinger*4 minecraft:honey_bottle*4 ~the_bumblezone:honey_crystal*4 ~the_bumblezone:bee_bread*4 !the_bumblezone:royal_jelly_bottle*1'),
    'ad_astra': ('Launch pouch', 'ad_astra:iron_plate*8 ad_astra:steel_plate*8 ad_astra:oxygen_bucket*1 ad_astra:rocket_fin*2 ~ad_astra:desh_ingot*4 ~ad_astra:steel_tank*1 !ad_astra:ostrum_ingot*2'),
    'draconicevolution': ('Draconic pouch', 'draconicevolution:draconium_dust*8 draconicevolution:draconium_ingot*4 minecraft:diamond*4 minecraft:obsidian*32 ~draconicevolution:draconium_core*1 ~draconicevolution:module_core*1 !draconicevolution:item_draconium_energy*1'),
    'justdirethings': ('Goo pouch', 'justdirethings:ferricore_ingot*4 justdirethings:coal_t1*4 minecraft:slime_ball*8 minecraft:redstone_block*4 ~justdirethings:blazegold_ingot*2 ~justdirethings:upgrade_blank*2 ~justdirethings:coal_t2*4 !justdirethings:celestigem*1'),
    'bigreactors': ('Reactor pouch', 'bigreactors:graphite_ingot*8 bigreactors:yellorium_ingot*8 bigreactors:basic_reactorcasing*8 bigreactors:basic_reactorglass*4 ~bigreactors:cyanite_ingot*4 ~bigreactors:basic_reactorfuelrod*2 !bigreactors:blutonium_ingot*2'),
    'railcraft': ('Railway pouch', 'railcraft:standard_rail*16 railcraft:wooden_tie*8 railcraft:coal_coke*8 railcraft:reinforced_track*16 minecraft:powered_rail*16 ~railcraft:signal_lamp*2 ~railcraft:high_speed_track*16 !railcraft:electric_track*16'),
    'actuallyadditions': ('Crystal pouch', 'actuallyadditions:restonia_crystal*8 actuallyadditions:black_quartz*8 actuallyadditions:canola_seeds*8 actuallyadditions:coffee_beans*8 ~actuallyadditions:palis_crystal*4 ~actuallyadditions:drill_core*1 !actuallyadditions:diamatine_crystal*2'),
    'integrateddynamics': ('Logic pouch', 'integrateddynamics:cable*8 integrateddynamics:crystalized_menril_chunk*4 integrateddynamics:menril_log*8 ~integrateddynamics:variable*8 ~integrateddynamics:logic_director*2 !integrateddynamics:crystalized_chorus_chunk*4'),
    'rftoolsbase': ('Dimensional pouch', 'rftoolsbase:dimensionalshard*8 rftoolsbase:machine_frame*1 minecraft:redstone_block*2 minecraft:ender_pearl*4 ~rftoolsbase:infused_enderpearl*1 !rftoolsbase:infused_diamond*1'),
    'fluxnetworks': ('Power pouch', 'fluxnetworks:flux_dust*8 minecraft:redstone_block*4 minecraft:coal_block*4 pipez:energy_pipe*8 minecraft:copper_block*4 ~fluxnetworks:flux_core*1 ~generatorgalore:iron_generator*1 !generatorgalore:gold_generator*1'),
    'productivebees': ('Beekeeper\'s pouch', 'productivebees:honey_treat*8 productivebees:wax*8 productivebees:bee_cage*4 minecraft:honeycomb*16 ~productivebees:sturdy_bee_cage*1 ~comb_productivebees:iron*8 ~comb_productivebees:redstone*8 !comb_productivebees:diamond*4'),
    'productivetrees': ('Orchard pouch', 'minecraft:bone_meal*32 minecraft:oak_sapling*4 minecraft:cherry_sapling*4 minecraft:apple*16 productivetrees:roasted_coffee_bean*8 productivetrees:sawdust*16 ~minecraft:golden_apple*1 ~minecraft:honey_bottle*4 !minecraft:sniffer_egg*1'),
    'productivemetalworks': ('Foundry pouch', 'productivemetalworks:fire_brick*16 productivemetalworks:fire_clay*16 minecraft:raw_iron*16 minecraft:raw_copper*16 ~minecraft:raw_gold*16 ~minecraft:lava_bucket*1 !minecraft:netherite_scrap*1'),
    'silentgear': ('Smith\'s pouch', 'silentgear:blueprint_paper*4 silentgear:crimson_iron_ingot*4 silentgear:azure_silver_ingot*4 silentgear:netherwood_charcoal*8 ~silentgear:blaze_gold_ingot*2 ~silentgear:bort*4 !silentgear:crimson_steel_ingot*1'),
    'modularrouters': ('Pipe pouch', 'pipez:item_pipe*16 pipez:fluid_pipe*16 pipez:energy_pipe*16 modularrouters:blank_module*4 laserio:logic_chip*4 xnet:netcable_blue*8 ~modularrouters:blank_upgrade*4 ~laserio:laser_node*1 ~pipez:improved_upgrade*1 !pipez:advanced_upgrade*1'),
    'farmersdelight': ('Picnic pouch', 'farmersdelight:tomato*8 farmersdelight:onion*8 farmersdelight:cabbage*8 farmersdelight:rice*8 farmersdelight:hamburger*4 farmersdelight:canvas*4 ~farmersdelight:rich_soil*4 ~farmersdelight:pasta_with_meatballs*2 ~farmersdelight:apple_pie*2 !farmersdelight:roast_chicken_block*1'),
    'iceandfire': ('Dragon pouch', 'iceandfire:manuscript*2 iceandfire:dragonbone*4 iceandfire:dragon_meal*4 minecraft:arrow*32 ~iceandfire:pixie_dust*2 ~iceandfire:dread_shard*2 !iceandfire:amphithere_feather*2'),
    'apotheosis': ('Gem pouch', 'apotheosis:gem_dust*8 minecraft:lapis_lazuli*32 minecraft:experience_bottle*16 minecraft:book*8 ~apotheosis:mysterious_scrap_metal*4 ~apotheosis:timeworn_fabric*4 ~apotheosis:luminous_crystal_shard*2 !apotheosis:arcane_sands*2'),
    'astralsorcery': ('Starlight pouch', 'astralsorcery:aquamarine*8 astralsorcery:parchment*4 minecraft:glowstone_dust*16 ~astralsorcery:resonating_gem*1 ~astralsorcery:marble_raw*32 !minecraft:amethyst_block*8'),
    'minecolonies': ('Settler\'s pouch', 'minecraft:bread*32 minecraft:oak_log*64 minecraft:stone_bricks*64 minecraft:torch*64 minecraft:cooked_beef*16 ~minecraft:iron_ingot*16 ~minecraft:emerald*4 !minecraft:diamond*2'),
    'building': ('Builder\'s pouch', 'minecraft:stone_bricks*64 minecraft:oak_planks*64 minecraft:glass*64 minecraft:white_concrete*64 minecraft:lantern*16 framedblocks:framed_cube*32 ~minecraft:sea_lantern*16 ~minecraft:quartz_block*32 !minecraft:shroomlight*32')}
POUCH['ars_elemental'] = POUCH['ars_nouveau']; POUCH['createaddition'] = POUCH['create']; POUCH['extradisks'] = POUCH['refinedstorage']; POUCH['mekmm'] = POUCH['mekanism']; POUCH['handcrafted'] = POUCH['building']; POUCH['supplementaries'] = POUCH['building']

# for tabs without one, and for hard quests: three sizes
TIER = {
    'stardust': ('Stardust', 'minecraft:iron_ingot*16 minecraft:copper_ingot*32 minecraft:coal*32 minecraft:redstone*16 minecraft:golden_carrot*8 minecraft:torch*64 minecraft:arrow*32 ~minecraft:gold_ingot*8 ~minecraft:experience_bottle*4 ~minecraft:ender_pearl*2 !minecraft:diamond*2'),
    'comet': ('Comet dust', 'minecraft:gold_ingot*16 minecraft:lapis_lazuli*32 minecraft:redstone_block*4 minecraft:experience_bottle*8 minecraft:ender_pearl*4 minecraft:blaze_rod*4 minecraft:quartz*32 ~minecraft:diamond*3 ~minecraft:emerald*8 ~minecraft:golden_apple*2 !minecraft:netherite_scrap*1'),
    'nova': ('Nova dust', 'minecraft:diamond*6 minecraft:emerald*16 minecraft:gold_block*4 minecraft:experience_bottle*32 minecraft:ender_eye*8 minecraft:netherite_scrap*2 ~minecraft:diamond_block*1 ~minecraft:shulker_shell*2 ~minecraft:totem_of_undying*1 ~minecraft:echo_shard*4 !minecraft:netherite_ingot*2 !minecraft:enchanted_golden_apple*1'),
    'star1': ('Star parts', 'starwrought:stardust*8 ironstar:rigsteel_ingot*4 ironstar:rigsteel_plate*4 ironstar:bellsteel_ingot*4 starwrought:star_alloy*2 ~starwrought:sun_crystal*1 ~starwrought:copper_frame*2 ~starhold:blank_card*2 !starwrought:thrift_rune*1'),
    'star2': ('Bright star parts', 'starwrought:star_alloy*8 ironstar:rigsteel_plate*16 ironstar:beltium_ingot*4 starwrought:sun_crystal*2 starhold:blank_card*4 ~starwrought:fortune_rune*1 ~ironstar:abyssite*4 ~starwrought:void_matter*2 !starwrought:void_crystal*1')}
CRATE = {
    'bounty1': ('Hunter\'s crate', 'minecraft:arrow*32 minecraft:golden_carrot*16 minecraft:iron_ingot*16 minecraft:experience_bottle*8 minecraft:gunpowder*16 minecraft:bone*32 minecraft:string*32 ~minecraft:golden_apple*1 ~minecraft:diamond*2 ~minecraft:ender_pearl*8 !minecraft:saddle*1'),
    'bounty2': ('Slayer\'s crate', 'minecraft:golden_apple*4 minecraft:experience_bottle*32 minecraft:diamond*4 minecraft:blaze_rod*16 minecraft:spectral_arrow*32 minecraft:ender_pearl*16 ~minecraft:netherite_scrap*2 ~minecraft:totem_of_undying*1 ~minecraft:wither_skeleton_skull*1 !minecraft:enchanted_golden_apple*1 !minecraft:netherite_ingot*2'),
    'trip1': ('Traveler\'s crate', 'minecraft:bread*16 minecraft:torch*64 minecraft:map*2 minecraft:emerald*4 minecraft:rail*32 minecraft:cooked_beef*16 waystones:warp_dust*4 ~minecraft:ender_pearl*4 ~minecraft:spyglass*1 ~minecraft:name_tag*1 ~minecraft:lead*2 !minecraft:saddle*1'),
    'trip2': ('Explorer\'s crate', 'minecraft:golden_carrot*32 minecraft:emerald*16 minecraft:ender_pearl*16 minecraft:firework_rocket*32 minecraft:diamond*4 waystones:warp_dust*16 ~minecraft:golden_apple*4 ~minecraft:shulker_shell*2 ~minecraft:echo_shard*4 ~minecraft:recovery_compass*1 !minecraft:totem_of_undying*1 !minecraft:heart_of_the_sea*1')}

# one of these, and you say which
PICK = {
    'tech': ('machines', ['create:brass_ingot*16 mekanism:ingot_steel*16 immersiveengineering:component_iron*8 powah:capacitor_basic*4 mekanism:basic_control_circuit*4 minecraft:redstone_block*8',
        'create:precision_mechanism*2 mekanism:advanced_control_circuit*4 ae2:engineering_processor*8 powah:steel_energized*16 enderio:dark_steel_ingot*8 pneumaticcraft:printed_circuit_board*2',
        'mekanism:elite_control_circuit*4 ae2:item_storage_cell_16k*1 powah:crystal_niotic*4 mekanism:upgrade_speed*8 oritech:superconductor*8 minecraft:netherite_ingot*2']),
    'magic': ('magic', ['ars_nouveau:source_gem*16 irons_spellbooks:arcane_essence*32 occultism:tallow*16 forbidden_arcanus:arcane_crystal*8 minecraft:experience_bottle*16 minecraft:amethyst_shard*32',
        'irons_spellbooks:arcane_ingot*4 ars_nouveau:wilden_horn*4 forbidden_arcanus:deorum_ingot*8 occultism:iesnium_ingot*4 naturesaura:infused_iron*32 minecraft:experience_bottle*32',
        'irons_spellbooks:epic_ink*1 ars_nouveau:source_gem_block*16 naturesaura:sky_ingot*4 forbidden_arcanus:obsidiansteel_ingot*4 minecraft:enchanted_golden_apple*1 minecraft:netherite_ingot*2']),
    'farm': ('the farm', ['minecraft:bone_meal*64 mysticalagriculture:inferium_essence*32 productivebees:honey_treat*16 farmersdelight:rich_soil*8 minecraft:golden_carrot*16 minecraft:hay_block*16',
        'mysticalagriculture:prudentium_essence*32 productivebees:sturdy_bee_cage*4 mysticalagriculture:prosperity_seed_base*4 minecraft:golden_apple*4 industrialforegoing:fertilizer*64 minecraft:slime_block*8',
        'mysticalagriculture:tertium_essence*32 mysticalagriculture:imperium_essence*16 comb_productivebees:diamond*16 comb_productivebees:emerald*16 minecraft:enchanted_golden_apple*1 minecraft:netherite_scrap*6']),
    'world': ('the road', ['minecraft:golden_carrot*16 minecraft:arrow*64 minecraft:ender_pearl*8 waystones:warp_dust*8 minecraft:torch*64 minecraft:iron_ingot*32',
        'minecraft:golden_apple*4 minecraft:firework_rocket*64 minecraft:diamond*6 minecraft:ender_pearl*16 minecraft:experience_bottle*32 waystones:warp_scroll*2',
        'minecraft:totem_of_undying*1 minecraft:netherite_ingot*2 minecraft:shulker_shell*4 minecraft:enchanted_golden_apple*1 minecraft:experience_bottle*64 minecraft:diamond*16']),
    'home': ('home', ['minecraft:oak_log*64 minecraft:stone_bricks*64 minecraft:glass*64 minecraft:chest*8 minecraft:lantern*16 minecraft:white_wool*64',
        'minecraft:quartz_block*32 minecraft:sea_lantern*32 sophisticatedbackpacks:upgrade_base*4 pipez:universal_pipe*16 minecraft:bookshelf*32 minecraft:diamond*6',
        'minecraft:beacon*1 minecraft:shulker_box*1 minecraft:netherite_ingot*2 minecraft:diamond_block*2 sophisticatedstorage:diamond_barrel*1 minecraft:sea_lantern*64']),
    'star': ('the stars', ['starwrought:stardust*16 ironstar:rigsteel_ingot*16 ironstar:bellsteel_ingot*8 starwrought:star_alloy*4 starhold:blank_card*4',
        'starwrought:star_alloy*16 ironstar:rigsteel_plate*32 starwrought:sun_crystal*4 ironstar:beltium_ingot*8 starwrought:thrift_rune*1 starwrought:fortune_rune*1',
        'starwrought:void_matter*4 starwrought:void_crystal*2 ironstar:abyssite*8 minecraft:nether_star*1 minecraft:netherite_ingot*3'])}
SIZE = ['Small pick', 'Good pick', 'Grand pick']

THEME = {w: t for t, l in dict(
    tech='create ae2 mekanism immersiveengineering powah oritech pneumaticcraft industrialforegoing refinedstorage enderio modern_industrialization justdirethings bigreactors railcraft xycraft_machines actuallyadditions integrateddynamics rftoolsbase computercraft fluxnetworks envirocore productivemetalworks modularrouters stevescarts createaddition megacells extradisks mekmm redstonepen hostilenetworks draconicevolution ironfurnaces compactmachines buildinggadgets2',
    magic='ars_nouveau irons_spellbooks occultism forbidden_arcanus evilcraft theurgy naturesaura mahoutsukai neovitae rootsclassic astralsorcery apotheosis ars_elemental tombstone artifacts',
    farm='mysticalagriculture productivebees productivetrees farmersdelight mysticalagradditions cookingforblockheads mob_grinding_utils the_bumblezone',
    home='sophisticatedstorage functionalstorage minecolonies securitycraft supplementaries handcrafted building sophisticatedbackpacks pylons waystones').items() for w in l.split()}

def place(tab, key, q):
    """what this quest gets besides its fixed rewards: [('random'|'loot'|'choice', table)]. A quest that only wants to be read gets nothing."""
    want, xp, gifts, look = q[3], q[4], q[5], q[8] if len(q) > 8 else ''
    if want == 'check' or look == 'huge': return []
    kind, _, mod = tab.partition('_'); size = 0 if xp <= 100 else 1 if xp <= 300 else 2; out = []
    if kind not in ('craft', 'start', 'explore'):       # our own mods and the main road
        if look in ('gear', 'big'): out.append(('random', 'nova' if xp >= 2000 else 'star2' if xp >= 500 else 'star1' if tab != 'first_light' else 'stardust' if xp <= 50 else 'comet'))
        if gifts and tab != 'first_light' and xp >= 250: out.append(('choice', f'pick_star{2 if xp >= 1000 else 1}'))
        return out
    if kind == 'explore':
        if look == 'big': out.append(('loot', 'trip2' if xp >= 250 else 'trip1'))
        if gifts and look != 'big': out.append(('choice', f'pick_world{size}'))
        return out
    if mod == 'bounties': return [('loot', 'bounty2' if xp >= 500 else 'bounty1')] if look == 'big' else []
    if look == 'big': out.append(('random', 'nova' if xp >= 500 else f'pouch_{mod}' if mod in POUCH else 'comet' if xp >= 250 else 'stardust'))
    if gifts: out.append(('choice', f'pick_{THEME.get(mod, "world")}{size}'))
    return out

def tables():
    """name: (title, how many, [(item, count, weight)])"""
    def read(s):
        out = []
        for w in s.split():
            weight = {'~': 4, '!': 1}.get(w[0], 10); i, n = w.lstrip('~!').split('*'); out.append((i.replace('comb_', 'comb '), int(n), weight))
        return out
    T = {}
    for n, (t, s) in TIER.items(): T[n] = (t, 1, read(s))
    seen = {}
    for m, (t, s) in POUCH.items(): T[f'pouch_{m}'] = (t, 1, read(s))
    for n, (t, s) in CRATE.items(): T[n] = (t, 3, read(s))
    for m, (t, sizes) in PICK.items():
        for n, s in enumerate(sizes): T[f'pick_{m}{n}'] = (f'{SIZE[n]}: {t}', 1, [(i, c, 1) for i, c, _ in read(s)])
    return T
