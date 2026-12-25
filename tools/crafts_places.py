"""Six tabs about going places: lands, things found on the way, the Nether, the End, other worlds, and space. Written like the others, see mod_quests.py.
A line says 'land <biomes> @icon', 'find <structures> @icon' or 'world <dimension> @icon'. Several are parted by commas and may hold a *: any one of them will do.
places.json holds what each world of the pack can really generate (written by the test mode "places"), and nothing else is allowed here."""
AT = {'ru': 'regions_unexplored', 'bw': 'biomeswevegone', 'mc': 'minecraft', 'rs': 'repurposed_structures', 'tt': 'towns_and_towers', 'ct': 'ctov', 'sy': 'structory', 'st': 'structory_towers', 'mo': 'mostructures', 'fo': 'formationsoverworld', 'fn': 'formationsnether', 'ex': 'explorify',
      'ca': 'cataclysm', 'is': 'irons_spellbooks', 'tf': 'twilightforest', 'ug': 'undergarden', 'bz': 'the_bumblezone', 'es': 'eternal_starlight', 'dd': 'deeperdarker', 'ae': 'aether', 'ad': 'ad_astra', 'ars': 'ars_nouveau', 'el': 'ars_elemental', 'as': 'astralsorcery', 'mi': 'minecolonies'}

LAND = ('lands', '&aLands', 'naturescompass:naturescompass', 'naturescompass:naturescompass =&aLands | Every quest here is a place to stand in. Go there, and it is done. The compass finds any land by its name. Places count in any order, so just walk.', [
    ('left', None, 25, [('minecraft:bread', 16)], """
        land mc:plains,mc:sunflower_plains @grass_block =&aOpen country | Where most stories start. Grass, a few flowers, and nowhere to hide.
        land mc:meadow @cornflower =Meadow | High up and full of bees.
        land mc:flower_forest,ru:flower_fields @allium =Too many flowers | Fill your bags. You will want the dye.
        land bw:prairie,ru:prairie @ru:barley =Prairie | Tall yellow grass to the horizon.
        land ru:barley_fields @wheat =Barley Fields | Nobody sowed it.
        land ru:poppy_fields,bw:rose_fields @poppy !big =A red field | Poppies or roses. Red as far as you can see.
        land bw:allium_shrubland @bw:pink_allium =Allium Shrubland | It smells of onions, a little.
        land bw:amaranth_grassland @bw:magenta_tulip =Amaranth Grassland | Purple all the way.
        land bw:coconino_meadow @bw:cyan_tulip =Coconino Meadow | A dry meadow with a thousand colours.
        land ru:clover_plains @short_grass =Clover Plains | Look for one with four leaves.
        land ru:pumpkin_fields,bw:pumpkin_valley @pumpkin =Pumpkins | No need to plant your own.
        land mc:savanna,mc:savanna_plateau,mc:windswept_savanna @acacia_log !big =Savanna | Flat trees, and horses.
        land bw:araucaria_savanna @bw:araucaria_sapling =Araucaria Savanna | Trees like umbrellas.
        land bw:baobab_savanna,ru:baobab_savanna @bw:baobab_sapling =Under a baobab | You could live inside one.
        land ru:steppe @dead_bush =Steppe | Wind, grass, and more wind."""),
    ('right', None, 25, [('minecraft:apple', 16)], """
        land mc:forest,mc:birch_forest @oak_sapling =&aWoods | Oak and birch. Bring an axe.
        land mc:old_growth_birch_forest @birch_log =Old birches | Twice as tall as the ones you know.
        land mc:dark_forest @dark_oak_sapling =Dark Forest | Dark enough for monsters at noon.
        land ru:silver_birch_forest @ru:silver_birch_sapling =Silver Birch Forest | White bark, yellow leaves.
        land ru:deciduous_forest,ru:cold_deciduous_forest @oak_leaves =Broad leaves | A forest as it should be.
        land ru:maple_forest,ru:autumnal_maple_forest,bw:maple_taiga @ru:maple_sapling !big =Autumn | It is always autumn under the maples.
        land bw:zelkova_forest @bw:brown_zelkova_sapling =Zelkova Forest | Brown and gold.
        land ru:golden_boreal_taiga @ru:golden_larch_sapling =Golden Boreal Taiga | Larches, just before they drop their needles.
        land bw:orchard,ru:orchard @apple =Orchard | Somebody's, once.
        land bw:temperate_grove,ru:temperate_grove @moss_block =Temperate Grove | Quiet, green, a little wet.
        land bw:ebony_woods @bw:ebony_sapling =Ebony Woods | The darkest wood there is.
        land bw:black_forest @dark_oak_log !big =Black Forest | Look for a clock that sings.
        land bw:forgotten_forest @vine =Forgotten Forest | You are the first in a long time.
        land bw:overgrowth_woodlands @azalea_leaves =Overgrowth Woodlands | Every inch has something growing on it.
        land bw:weeping_witch_forest @bw:witch_hazel_sapling =Weeping Witch Forest | Something here is sad, and has a broom.
        land bw:aspen_boreal @bw:aspen_sapling =Aspen Boreal | The leaves never stop moving."""),
    ('left', None, 25, [('minecraft:spruce_log', 32)], """
        land mc:taiga,ru:pine_taiga,ru:boreal_taiga @spruce_sapling =&aNorth | Needles underfoot, wolves, and berries that prick.
        land mc:old_growth_pine_taiga,mc:old_growth_spruce_taiga @podzol =Old giants | Trunks two blocks wide.
        land ru:redwoods,ru:sparse_redwoods,bw:redwood_thicket @ru:redwood_sapling !big =Redwoods | Look up. Keep looking up.
        land ru:blackwood_taiga @ru:blackwood_sapling =Blackwood Taiga | Spruce, but gloomy.
        land bw:coniferous_forest @bw:fir_sapling =Coniferous Forest | Fir after fir after fir.
        land bw:canadian_shield @granite =Canadian Shield | Bare old rock between the trees.
        land bw:cika_woods @bw:cika_sapling =Cika Woods | Orange trees in the cold.
        land ru:pine_slopes @ru:pine_sapling =Pine Slopes | Steep, and it smells good.
        land mc:snowy_plains,mc:snowy_taiga @snow_block !big =Snow | Leather boots keep you from sinking.
        land mc:ice_spikes @packed_ice =Ice Spikes | Rare, and very sharp.
        land mc:grove @powder_snow_bucket =Grove | The snow here swallows you. Mind your step.
        land ru:frozen_tundra,ru:icy_heights @blue_ice =Tundra | Nothing taller than your ankle.
        land bw:frosted_taiga,bw:frosted_coniferous_forest,ru:frozen_pine_taiga @snowball =Frosted woods | Every branch is white.
        land bw:crimson_tundra @bw:red_oak_sapling =Crimson Tundra | Red ground, white sky.
        land bw:shattered_glacier @ice =Shattered Glacier | It broke long ago, and is still falling."""),
    ('right', None, 25, [('minecraft:cactus', 8)], """
        land mc:desert @sand =&aDry places | Sand and husks. The old temples are worth the walk.
        land mc:badlands,mc:wooded_badlands @orange_terracotta =Badlands | Coloured clay, and more gold than elsewhere.
        land mc:eroded_badlands @red_sandstone =Eroded Badlands | Needles of clay.
        land bw:atacama_outback @bw:cracked_sand =Atacama Outback | The last rain is a story here.
        land bw:mojave_desert,ru:joshua_desert @ru:joshua_sapling !big =Joshua trees | Half tree, half cactus.
        land ru:saguaro_desert @cactus =Saguaro Desert | Cacti as tall as houses, arms and all.
        land bw:windswept_desert @bw:windswept_sand =Windswept Desert | The dunes have moved since yesterday.
        land bw:rugged_badlands,bw:sierra_badlands @terracotta =Far badlands | Rough country, even for badlands.
        land bw:red_rock_valley,bw:red_rock_peaks @red_sand !big =Red rock | Good for a film with horses.
        land ru:outback,ru:dry_bushland @ru:eucalyptus_sapling =Bush | Red ground and tough little trees.
        land ru:arid_mountains @bw:red_quicksand =Arid Mountains | Bring water, then bring more.
        land bw:ironwood_gour @bw:ironwood_sapling =Ironwood Gour | Rocks on thin legs of stone.
        land bw:firecracker_chaparral,ru:shrubland @dead_bush =Chaparral | Do not light a fire."""),
    ('left', None, 50, [('minecraft:melon_slice', 32)], """
        land mc:jungle,mc:sparse_jungle @jungle_sapling =&aHot and green | Hard to walk through, and full of parrots.
        land mc:bamboo_jungle,ru:bamboo_forest @bamboo =Bamboo | Pandas, if you are quiet.
        land ru:rainforest,ru:sparse_rainforest,bw:tropical_rainforest @ru:kapok_sapling =Rainforest | Three layers of leaves between you and the sun.
        land bw:jacaranda_jungle @bw:jacaranda_sapling =Jacaranda Jungle | A jungle in violet.
        land bw:fragment_jungle @mossy_cobblestone =Fragment Jungle | It hangs in pieces.
        land bw:crag_gardens @flowering_azalea !big =Crag Gardens | Gardens nobody planted, on cliffs nobody climbs.
        land ru:eucalyptus_forest @ru:eucalyptus_sapling =Eucalyptus Forest | Striped bark, and a smell like medicine.
        land ru:tropics,ru:tropical_river @ru:palm_sapling =Tropics | Palms at last.
        land bw:rainbow_beach @bw:pink_sand =Rainbow Beach | Lie down for a minute. You earned it.
        land bw:dacite_shore,bw:basalt_barrera @basalt =Dark shores | Where the coast is made of columns."""),
    ('right', None, 50, [('minecraft:slime_ball', 8)], """
        land mc:swamp @lily_pad =&aWet feet | Slimes when the moon is full, witches always.
        land mc:mangrove_swamp @mangrove_propagule =Mangrove Swamp | The trees stand on their toes.
        land bw:white_mangrove_marshes @bw:white_mangrove_sapling =White Mangrove Marshes | The same, in white.
        land bw:bayou,ru:bayou,ru:old_growth_bayou @ru:spanish_moss !big =Bayou | Moss hangs into the water. Something swims below it.
        land bw:cypress_swamplands,bw:cypress_wetlands @bw:cypress_sapling =Cypress swamps | Knees of wood stick out of the mud.
        land ru:marsh,ru:fen @ru:cattail =Marsh and fen | Reeds up to your chin.
        land ru:fungal_fen @brown_mushroom =Fungal Fen | Mushrooms instead of reeds.
        land bw:pale_bog @bw:pale_pumpkin =Pale Bog | All the colour has washed out.
        land ru:ancient_delta @clay =Ancient Delta | A river that could not decide.
        land ru:muddy_river,ru:cold_river @mud =Rivers | One is brown, one is cold.
        land ru:willow_forest @ru:willow_sapling =Willow Forest | Green curtains to walk through."""),
    ('left', None, 50, [('minecraft:emerald', 4)], """
        land mc:windswept_hills,mc:windswept_forest,mc:windswept_gravelly_hills @stone =&aHigh ground | Emeralds in the stone, llamas on top.
        land mc:stony_peaks @calcite =Stony Peaks | Bands of white, and no snow.
        land mc:jagged_peaks,mc:frozen_peaks @goat_horn !big =The roof of the world | As high as the land goes. Goats push.
        land mc:snowy_slopes @snow =Snowy Slopes | The way up, or the quick way down.
        land ru:highland_fields,ru:mauve_hills @ru:mauve_sapling =Highlands | Purple hills under a wide sky.
        land ru:chalk_cliffs @ru:chalk =Chalk Cliffs | White walls above the sea.
        land ru:towering_cliffs,ru:spires @pointed_dripstone =Towers of stone | Bring a way to fly, or a lot of ladders.
        land ru:rocky_meadow,ru:mountains @andesite =Mountains | Rock with a little grass on it.
        land bw:howling_peaks @bone_block =Howling Peaks | That is only the wind. Surely.
        land bw:dacite_ridges @tuff =Dacite Ridges | Grey teeth along the sky.
        land bw:lush_stacks @moss_carpet =Lush Stacks | Pillars, each with its own garden."""),
    ('right', None, 25, [('minecraft:cooked_cod', 16)], """
        land mc:beach,ru:grassy_beach,ru:gravel_beach @sandstone =&aThe sea | Every journey ends here, or needs a boat.
        land mc:snowy_beach,mc:stony_shore @gravel =Cold coasts | Not for swimming.
        land mc:ocean,mc:deep_ocean @water_bucket =Open sea | Watch for a monument below.
        land mc:warm_ocean @tube_coral =Warm Ocean | The only place where coral grows.
        land mc:lukewarm_ocean,mc:deep_lukewarm_ocean @tropical_fish =Lukewarm sea | Dolphins like it here. Follow one.
        land mc:cold_ocean,mc:deep_cold_ocean @salmon =Cold sea | Grey water and salmon.
        land mc:frozen_ocean,mc:deep_frozen_ocean @blue_ice !big =Frozen sea | Icebergs and polar bears. Mothers bite.
        land ru:rocky_reef @fire_coral =Rocky Reef | Sharp rocks full of life.
        land ru:hyacinth_deeps @sea_lantern =Hyacinth Deeps | The deep, and it glows.
        land bw:dead_sea @bone =Dead Sea | Nothing swims here twice.
        land mc:mushroom_fields @red_mushroom_block !big =Mushroom Fields | An island without a single monster. Bring a bowl for the cows."""),
    ('left', 'land_open_country', 50, [('minecraft:torch', 64)], """
        land mc:lush_caves @glow_berries =&aBelow | An azalea tree above shows the way down.
        land mc:dripstone_caves @dripstone_block =Dripstone Caves | Look where you fall.
        land ru:bioshroom_caves @glow_lichen =Bioshroom Caves | Mushrooms that light your way.
        land ru:prismachasm @ru:prismoss !big =Prismachasm | Crystals in every colour, deep down.
        land ru:redstone_caves @redstone_ore =Redstone Caves | It glows red when you touch the walls.
        land ru:scorching_caves @magma_block =Scorching Caves | The lava is nearer than you think.
        land mc:deep_dark @sculk_sensor !big =Deep Dark | Sneak. If you hear a heartbeat, it is not yours."""),
    ('right', 'land_woods', 100, [('ars_nouveau:source_gem', 8)], """
        land ars:archwood_forest @ars:blue_archwood_sapling =&aStrange woods | Trees in four colours, each full of magic.
        land el:blazing_forest @ars:red_archwood_sapling =Blazing Forest | Only the red ones. Warm.
        land el:cascading_forest @ars:blue_archwood_sapling =Cascading Forest | Only the blue ones. Damp.
        land el:flashing_forest @ars:purple_archwood_sapling =Flashing Forest | Only the purple ones. Your hair stands up.
        land el:flourishing_forest @ars:green_archwood_sapling =Flourishing Forest | Only the green ones. You can hear them grow.
        land integrateddynamics:meneglin @integrateddynamics:menril_sapling =Meneglin | Blue sap runs from these trees. Machines like it.
        land mc:cherry_grove,bw:sakura_grove @cherry_sapling !big =Pink rain | Petals fall all day.
        land bw:skyris_vale @bw:skyris_sapling =Skyris Vale | Blue leaves, and a sweet fruit.
        land bw:enchanted_tangle @bw:blue_enchanted_sapling =Enchanted Tangle | It was a wood before someone cast something.
        land ru:magnolia_woodland @ru:magnolia_sapling =Magnolia Woodland | White, pink and blue.
        land ru:alpha_grove @ru:alpha_sapling !big =Alpha Grove | The world as it looked at the very start.
        land ru:ashen_woodland @ru:ashen_sapling =Ashen Woodland | There was a fire. The embers are still warm."""),
    ])

FIND = ('finds', '&eFinds', 'explorerscompass:explorerscompass', 'explorerscompass:explorerscompass =&eFinds | Things others built, and left. Stand inside one and the quest is done. Many are guarded, all of them hold something. Any of a kind will do, whoever built it.', [
    ('left', None, 25, [('minecraft:emerald', 4)], """
        find mc:village_*,ct:*/village_*,tt:village_*,tt:exclusives/village_*,rs:village_*,bw:village/* @bell =&eVillages | Beds, food, and people to trade with. Ring the bell if you dare.
        find ct:*/village_desert*,tt:exclusives/village_iberian @sandstone_stairs =In the sand | Cool houses around a well.
        find ct:*/village_snowy*,ct:*/village_christmas,tt:village_snowy* @snow_block =In the snow | One kind keeps its lights up all year.
        find ct:*/village_jungle*,tt:village_jungle,tt:village_sparse_jungle,rs:village_jungle,rs:village_bamboo @jungle_planks =In the jungle | Some of them live up in the trees.
        find ct:*/village_mesa*,tt:village_badlands,tt:village_wooded_badlands,rs:village_badlands,bw:village/red_rock @terracotta =In the badlands | Built out of the hills they stand on.
        find ct:*/village_mountain*,rs:village_mountains,tt:village_grove,tt:village_meadow @cobblestone_stairs =In the mountains | The goats are not theirs.
        find ct:*/village_swamp*,tt:village_swamp,rs:village_swamp,bw:village/swamp @mangrove_planks !big =In the swamp | On stilts, wisely.
        find ct:*/village_beach,tt:village_beach,tt:village_ocean,rs:village_ocean @oak_boat =By the sea | Fish for dinner. Again.
        find ct:*/village_mushroom,tt:village_mushroom_fields,rs:village_mushroom @red_mushroom =Among mushrooms | The safest village there is.
        find ct:*/village_dark_forest,rs:village_dark_forest @dark_oak_planks =In the dark forest | They lock their doors, and they are right.
        find underground_villages:underground_village @lantern =Under the ground | They dug down, and stayed.
        find tt:exclusives/village_wandering_trader_camp @lead !big =Traders' camp | So this is where they go.
        find mo:villager_market @barrel =Market day | Stalls, and a crowd.
        find mo:villager_tower @bricks =Villager Tower | A village on top of itself.
        find bw:village/skyris,bw:village/salem,bw:village/pumpkin_patch,bw:village/forgotten @bw:skyris_sapling =Out of the way | Villages built from strange woods."""),
    ('right', None, 25, [('minecraft:torch', 32)], """
        find sy:ruin_grassy,sy:northern_ruin,sy:taiga_ruin_*,sy:dense_forest_ruin,sy:jungle_ruin,sy:swamp_ruin,ex:ruins,mc:trail_ruins,mvs:*ruin* @mossy_stone_bricks =&eRuins | Walls without a roof. Look under the rubble.
        find mc:trail_ruins @brush =Trail Ruins | Nearly all of it is buried. Bring a brush, not a shovel.
        find mc:ruined_portal*,rs:ruined_portal*,ars_additions:ruined_portal* @crying_obsidian =Ruined gate | Gold in the chest, and half the work for a gate of your own.
        find rs:ruins_land_* @cracked_stone_bricks =Old foundations | Someone had a large house here.
        find sy:graveyard,fo:graveyard,ex:mausoleum @skeleton_skull !big =Graves | Let them sleep.
        find sy:old_manor @bookshelf =Old Manor | Dust, books, and a noise upstairs.
        find sy:abandoned_chapel,mo:*_abandoned_church @white_stained_glass =Empty pews | A church without a village.
        find mvs:cathedral @red_stained_glass =Cathedral | How did they get the stones up there?
        find mvs:castle_ruins,mss:castle_ruin @stone_bricks =Castle ruins | The king has left.
        find sy:abandoned_camp,ex:campsite,fo:campsite,mvs:campsite,mvs:fire_camp,mvs:horse_campsite @campfire =Camp | The ashes are still warm.
        find sy:outcast_villager_*,villagesandpillages:village_witch @cauldron =Outcast | One villager who had enough of the others.
        find bw:prairie_house,bw:abandoned_prairie_house,ex:farmstead,mo:barn_house,mvs:barn @hay_block !big =Farms | A house, a field and a lot of hay.
        find ex:tavern,mo:tavern @barrel =Tavern | The beer is long gone. Check the cellar.
        find bw:aspen_manor_* @bw:aspen_sapling =Aspen Manor | A fine house among shivering trees.
        find mvs:windmill @white_wool =Windmill | It still turns.
        find mvs:railway @rail =Railway | The line goes nowhere. The rails are free."""),
    ('left', None, 50, [('minecraft:spyglass', 1)], """
        find st:* @ladder =&eTowers | Someone always wanted to see further.
        find st:lighthouse,mo:lighthouse @sea_lantern =Lighthouse | It leads ships home.
        find sy:firetower,st:small_firetower @smoker =Fire Tower | One person, one stool, a hundred miles of forest.
        find st:engineer_tower @piston =Engineer's Tower | He was onto something.
        find st:great_toadstool,mvs:large_mushroom @red_mushroom_block =Great Toadstool | A tower that grew.
        find ex:watchtower/* @stone_brick_wall !big =Watchtower | Nobody watches any more.
        find mo:ice_tower @packed_ice =Ice Tower | Slippery stairs.
        find mvs:cartographer_tower @cartography_table =Cartographer's Tower | Maps on every wall. Take one.
        find mvs:jungle_tower,mvs:red_tower,mvs:diorite_tower @polished_diorite =Three towers | One green, one red, one white. Any will do.
        find fo:witch_tower @purple_stained_glass =Witch Tower | She likes the view.
        find is:mountain_tower @is:arcane_essence !big =Mountain Tower | Wizards live as far up as they can.
        find is:pyromancer_tower @blaze_powder =Pyromancer Tower | You will smell it first.
        find apotheosis:tower_* @spawner =Tower of something | Each floor is worse than the one below. The chest is on top."""),
    ('right', None, 50, [('minecraft:iron_ingot', 16)], """
        find mc:mineshaft*,bettermineshafts:*,rs:mineshaft_* @rail =&eBelow | Old mines. Follow the rails, cut the webs.
        find betterdungeons:*,dungeoncrawl:dungeon @spawner =Dungeons | Small rooms with bad company.
        find betterdungeons:zombie_dungeon @rotten_flesh =Zombie Dungeon | A grave with stairs.
        find betterdungeons:skeleton_dungeon @bone =Skeleton Dungeon | Arrows from every side.
        find betterdungeons:spider_dungeon @cobweb =Spider Dungeon | A hole, a nest, and then a bigger nest.
        find dungeoncrawl:dungeon @mossy_cobblestone !big =The long way down | Floor after floor, and each is meaner.
        find mc:stronghold,betterstrongholds:stronghold @end_portal_frame =Stronghold | Throw an Eye of Ender and follow it. The library alone is worth it.
        find mc:trial_chambers @trial_key =Trial Chambers | Copper halls that test you. More friends, more monsters, more loot.
        find is:catacombs @is:scroll =Catacombs | Dead wizards, and what they knew.
        find ars_additions:arcane_library @bookshelf =Arcane Library | Hidden well, and still in order.
        find ars_additions:nexus_tower @ars:source_gem =Nexus Tower | It joins places that are far apart.
        find ars:*_wilden_den @ars:wilden_horn =Wilden den | Half beast, half spell. They hunt in packs.
        find mc:ancient_city @reinforced_deepslate !big =Ancient City | No running. No jumping. No talking.
        find rs:bastion_underground @gilded_blackstone =Sunken Bastion | Piglins, on the wrong side of the gate.
        find railcraft:geode @amethyst_shard =Geode | A hollow stone, full of crystals."""),
    ('left', None, 50, [('minecraft:gold_ingot', 8)], """
        find mc:desert_pyramid,betterdeserttemples:desert_temple @chiseled_sandstone =&eTemples | Do not step on the plate in the middle.
        find mc:jungle_pyramid,betterjungletemples:jungle_temple,mo:jungle_pyramid @tripwire_hook =Jungle Temple | Three levers and a lot of arrows.
        find rs:pyramid_* @cut_sandstone =Pyramids elsewhere | In the snow, in the sea, among flowers.
        find mo:big_pyramid,ex:badlands_pyramid @gold_block =Great Pyramid | They thought big.
        find mo:sphinx @smooth_sandstone =Sphinx | It asks nothing. Dig between the paws.
        find mo:moai @andesite =Moai | They look out to sea.
        find rs:temple_taiga,rs:temple_ocean @prismarine !big =Lost temples | Where nobody thought to look for one.
        find st:sacred_relic_temple,st:ancient_temple @decorated_pot =Relic Temple | Whatever was sacred, the box is still there.
        find fo:mesoamerican_temple,fo:large_temple,fo:small_temple @mossy_stone_brick_stairs =Stepped temples | Count the stairs.
        find ex:desert_shrine @candle =Desert Shrine | A light in the sand.
        find ca:cursed_pyramid @ca:desert_eye !big =Cursed Pyramid | The one with somebody still inside.
        find evilcraft:dark_temple @evilcraft:dark_gem =Dark Temple | A small stone roof in the woods. Blood was spilled here."""),
    ('right', None, 50, [('minecraft:heart_of_the_sea', 1)], """
        find mc:shipwreck* @oak_boat =&eAt sea | One chest holds a map. Read it.
        find mc:buried_treasure @heart_of_the_sea =X marks the spot | Follow the map to the cross, then dig.
        find mc:ocean_ruin_* @nautilus_shell =Sunken ruins | Drowned live here, and archaeologists should visit.
        find mc:monument,betteroceanmonuments:ocean_monument @prismarine_bricks !big =Ocean Monument | Three Elder Guardians, eight blocks of gold, and no air.
        find rs:monument_* @dark_prismarine =Monuments on land | Whoever built them had lost the sea.
        find mo:pirate_ship @black_banner =Pirate Ship | Still afloat. Knock first.
        find supplementaries:galleon @supplementaries:cannon =Galleon | Mind the cannons.
        find mi:ship @shield =Raiders' ship | They came by sea.
        find is:impaled_icebreaker @is:frozen_bone =Impaled Icebreaker | The ice won.
        find st:ocean_pillar,mvs:ocean_tower @prismarine_wall =Pillar in the sea | Something to hold on to.
        find rs:ancient_city_ocean @sculk !big =Drowned city | An Ancient City with the sea on top. Rare.
        find ca:sunken_city @ca:abyss_eye =Sunken City | Far down, and it is lived in."""),
    ('left', None, 100, [('minecraft:emerald', 16)], """
        find mc:pillager_outpost,ct:pillager_outpost_*,tt:pillager_outpost_*,tt:exclusives/pillager_outpost_*,rs:outpost_* @crossbow =&eRaiders | They see you before you see them. Free the golem, he will help.
        find st:pillager_lookout,mvs:small_pillager_tower @spruce_fence =Lookout | One tower, one bored guard.
        find mo:pillager_mines @iron_pickaxe =Pillager Mines | Somebody has to dig for them.
        find mo:pillager_factory @blast_furnace =Pillager Factory | So that is where the axes come from.
        find illagerwarship:warship @tnt =Warship | It hangs in the sky and does not mean well.
        find is:evoker_fort @totem_of_undying !big =Evoker Fort | Good spells, bad hosts.
        find mc:mansion,rs:mansion_* @dark_oak_door =Woodland Mansion | Far away and very large. Two Totems at least.
        find mi:barbarian_camp,mi:amazon_camp,mi:desert_camp @minecolonies:chiefsword =Raider camp | The ones who visit your colony live here. Visit back.
        find ca:abandoned_village,ca:desert_occupied_village @chiseled_stone_bricks =Nobody home | A village where something else moved in."""),
    ('right', None, 100, [('minecraft:ender_pearl', 8)], """
        find mo:air_balloon,mo:the_castle_in_the_sky,mvs:*floating_island* @feather =&eIn the air | Look up now and then.
        find mo:the_castle_in_the_sky @quartz_block =Castle in the sky | Someone lost their ground, not their castle.
        find mvs:*floating_island* @grass_block =Floating islands | A garden with a long way down.
        find ae2:meteorite @ae2:sky_stone_block !big =Meteorite | It fell long ago. The press inside starts a whole mod.
        find fo:meteor @magma_block =Fallen star | A small one. Still hot.
        find as:* @astralsorcery:marble_raw =Marble in the wild | Pale stone, set up to catch starlight.
        find as:obliteration @astralsorcery:sooty_marble_raw =Obliteration | Whatever it was, it is over.
        find as:moon_dial @clock =Moon Dial | It tells the time to those who wait for night.
        find el:starbuncle_shrine @ars:starbuncle_charm =Starbuncle Shrine | They built it for themselves. It is adorable.
        find es:portal_ruins_* @es:orb_of_prophecy =Starlit gate | A ruined ring. The orb wakes it.
        find xycraft_world:*_geyser @xycraft_world:xychorium_gem_blue =Geyser | Stand clear."""),
    ('left', None, 250, [('minecraft:golden_apple', 4)], """
        find ca:abandoned_temple,ca:abandoned_spire,ca:desert_temple,ca:desert_site @ca:ancient_metal_ingot =&eWhere the great ones sleep | Places left by whoever fought them last. Read what is written.
        find ca:ancient_factory @ca:mech_eye =Ancient Factory | It has gone on working all this time.
        find ca:frosted_prison @ca:monstrous_eye !big =Frosted Prison | Whoever is in there was put there for a reason.
        find ca:acropolis @ca:storm_eye =Acropolis | A storm stands over it, always.
        find ca:amethyst_nest @amethyst_cluster =Amethyst Nest | Do not wake the crab.
        find is:ice_spider_den @is:frozen_bone =Ice Spider Den | Large webs. Larger owner.
        find st:warped_greatsword @netherite_sword =The sword in the hill | Whose was it? How tall were they?
        find mo:killer_bunny_castle @carrot =Rabbit Castle | It is only a rabbit. Is it not?"""),
    ])

NETH = ('nether', '&cThe Nether', 'minecraft:netherrack', 'world minecraft:the_nether @minecraft:obsidian =&cThe Nether | Ten blocks of obsidian and a spark. One step here is eight above. Do not try to sleep.', [
    ('left', None, 50, [('minecraft:gold_nugget', 32)], """
        land mc:nether_wastes @netherrack =&cLands of fire | Red rock, red fog, and ghasts that cry.
        land mc:crimson_forest @crimson_nylium =Crimson Forest | Hoglins. Good meat, bad temper.
        land mc:warped_forest @warped_nylium =Warped Forest | Only Endermen live here. The safest place down here.
        land mc:soul_sand_valley @soul_sand !big =Soul Sand Valley | Bones of something enormous, and slow going.
        land mc:basalt_deltas @basalt =Basalt Deltas | The worst ground there is. Magma cubes love it.
        land ru:blackstone_basin @blackstone =Blackstone Basin | Dark, flat and wide.
        land ru:glistering_meadow @glowstone =Glistering Meadow | A meadow that shines.
        land ru:infernal_holt @ru:brimwood_sapling =Infernal Holt | A forest that is always about to burn.
        land ru:mycotoxic_undergrowth @ru:mycotoxic_moss =Mycotoxic Undergrowth | Do not breathe too deeply.
        land ru:redstone_abyss @redstone_block =Redstone Abyss | All that redstone, and lava below it."""),
    ('right', None, 100, [('minecraft:blaze_rod', 8)], """
        find mc:fortress,betterfortresses:fortress,rs:fortress_* @nether_bricks =&cStrongholds | Blazes for rods, wither skeletons for skulls. You need both.
        find mc:bastion_remnant @gilded_blackstone =Bastion Remnant | Wear gold, and do not touch the chests while they look.
        find mns:mega_fortress @red_nether_bricks !big =Mega Fortress | A fortress with a fortress on top.
        find mns:crimson_manor,mns:crimson_forge @crimson_planks =Crimson halls | Piglins of taste.
        find mns:crimson_library @bookshelf =Crimson Library | Who reads down here?
        find mns:warped_tower,mns:warped_dome,mns:warped_house @warped_planks =Warped halls | Blue wood and quiet neighbours.
        find fn:blackstone_castle @polished_blackstone_bricks =Blackstone Castle | Common, as castles go.
        find rs:stronghold_nether @end_stone_bricks =Stronghold, misplaced | Same halls, more fire.
        find rs:city_nether @blackstone_wall !big =City of the Nether | A whole city, and nobody friendly in it.
        find rs:village_crimson,rs:village_warped @gold_ingot =Piglins at home | Market prices, paid in gold."""),
    ('left', None, 100, [('minecraft:magma_cream', 8)], """
        find mc:nether_fossil,fn:rib_cage @bone_block =&cBones and stones | How large was that?
        find mns:giant_ribcage @bone =Giant Ribcage | You can walk through where its heart was.
        find mns:giant_skull,mns:sandy_skull @skeleton_skull =Giant Skull | It looks back.
        find fn:quartz_spikes,fn:ore_shard @nether_quartz_ore =Spikes | Ore that grew out of the floor.
        find mc:ruined_portal_nether,mns:ruined_portal @crying_obsidian =The other side | Every ruined gate has two ends.
        find mns:bridge_* @nether_brick_fence !big =Bridge | From nowhere to nowhere, over lava.
        find mns:grave_yard @soul_soil =Graveyard | Buried in the Nether. Think about that.
        find mns:soul_fire,mns:smoking_shrine,mns:shrine @soul_lantern =Shrine | Somebody prays to the fire.
        find fn:respawn_anchor_altar @respawn_anchor =Anchor altar | Take it home, but do not use it there.
        find mns:sword @golden_sword =The great sword | Left where it fell.
        find mns:train @minecart =Train | Mind the gap."""),
    ('right', None, 100, [('minecraft:gold_block', 2)], """
        find rs:temple_nether_* @chiseled_nether_bricks =&cOld powers | Small temples, each made of the land it stands in.
        find rs:pyramid_nether @chiseled_red_sandstone =Pyramid of the Nether | The trap is hotter here.
        find rs:shipwreck_* @crimson_door =Shipwreck | On a sea of lava. How?
        find rs:ruins_nether @cracked_nether_bricks =Ruins | They tried.
        find fn:checkerboard_temple @polished_blackstone =Checkerboard Temple | Your move.
        find betterdungeons:small_nether_dungeon @spawner =Small Nether Dungeon | Like the ones above, but it burns.
        find rs:outpost_* @crossbow =Outpost | They have a base here too.
        find st:nether/* @lodestone =Nether towers | Something to climb when the floor is lava."""),
    ('left', None, 250, [('minecraft:netherite_scrap', 2)], """
        find is:ancient_battleground @is:arcane_essence =&cDanger | A battle ended here, and nobody cleaned up.
        find is:citadel @is:ancient_knowledge_fragment =Citadel | Everything a wizard could want, and those who keep it.
        find hellish_trials:nether_trial @breeze_rod =Trials below | Trial Chambers, made for people who found the others easy.
        find ca:soul_black_smith @anvil =The Soul Smithy | A forge that burns blue.
        find ca:burning_arena @ca:flame_eye !big =Burning Arena | Ignis waits in the middle.
        find ex:black_spiral @black_concrete =Black Spiral | Follow it in. Then find your way out."""),
    ])

ENDS = ('the_end', '&dThe End', 'minecraft:end_stone', 'world minecraft:the_end @minecraft:ender_eye =&dThe End | Twelve eyes in a frame, deep in a stronghold. The dragon is only the beginning: small gates open to the islands beyond.', [
    ('left', None, 100, [('minecraft:chorus_fruit', 16)], """
        land mc:end_highlands @chorus_flower =&dOuter islands | Throw a pearl into the small gate. Then mind the gaps.
        land mc:small_end_islands @end_stone =Crumbs | Little islands. A long bridge between each.
        land nullscape:crystal_peaks @amethyst_block =Crystal Peaks | Mountains that catch the light, though there is none.
        land nullscape:shadowlands @black_concrete =Shadowlands | The dark part of a dark place.
        land nullscape:void_barrens @bedrock =Void Barrens | Nothing. A great deal of it."""),
    ('right', None, 250, [('minecraft:shulker_shell', 4)], """
        find mc:end_city @purpur_block =&dCities and ships | Shulkers guard it. If a ship floats beside it, the wings are aboard.
        find ex:end_shipwreck,rs:shipwreck_end @purpur_stairs =Wrecked | Ships that fell short.
        find mes:mega_ship* @purpur_pillar !big =Mega Ship | The big sister of the one you know.
        find mes:starlight_voyager @end_rod =Starlight Voyager | It still points somewhere.
        find mes:phantom_citadel @phantom_membrane =Phantom Citadel | They sleep by day. There is no day.
        find mes:enderkeep_courtyard,mes:enderwatch_tower @ender_pearl =Enderkeep | Endermen with a sense for building.
        find st:end/end_tower @shulker_box =End Tower | The view is mostly nothing.
        find rs:ancient_city_end @sculk_shrieker =Ancient City of the End | The quiet kind of trouble."""),
    ('left', None, 250, [('minecraft:ender_pearl', 16)], """
        find mes:mythic_garden,mes:enderbloom_grove,mes:placid_prairie @chorus_plant =&dGardens | Someone waters these.
        find mes:monolith @obsidian =Monolith | Smooth on every side. It hums.
        find mes:mystical_archway @end_stone_brick_wall =Mystical Archway | You can walk through. Nothing happens. Probably.
        find mes:astral_hideaway,mes:astral_meteorite @crying_obsidian =Astral finds | They fell further than most.
        find mes:manuscript_shrine @writable_book =Manuscript Shrine | A book on a stand, and no one to read it.
        find mes:ruined_pillar,mes:endscraps @end_stone_bricks !big =Leftovers | Old even by the End's reckoning.
        find nullscape:dragon_skeleton @dragon_head =Dragon Skeleton | So there were others.
        find nullscape:rift @ender_chest =Rift | A tear in the ground, with stars in it."""),
    ('right', None, 250, [('minecraft:end_crystal', 2)], """
        find rs:pyramid_end @end_stone_brick_stairs =&dFar from home | A pyramid. Here. Of course.
        find rs:stronghold_end @end_portal_frame =Stronghold of the End | Where would its gate lead?
        find rs:outpost_end @crossbow =Outpost of the End | How did the raiders get here?
        find rs:mineshaft_end @rail =Mineshaft of the End | They were looking for something. Did they find it?
        find ca:ruined_citadel @ca:void_eye !big =Ruined Citadel | The Ender Guardian does not like visitors.
        find startouched:ship_end @startouched:rift_forge =The ship out of the void | Not built here, and not by us. Someone aboard will talk to you."""),
    ])

WORL = ('worlds', '&3Other worlds', 'minecraft:ender_eye', 'tip @minecraft:ender_eye =&3Other worlds | Six more worlds lie behind gates, hives and frames. Each has a tab of its own for its treasures. This one is for walking through them.', [
    ('left', None, 100, [('minecraft:glow_berries', 16)], """
        world tf:twilight_forest @tf:twilight_portal_miniature_structure =&2The Twilight Forest | Flowers around a pool, and a diamond.
        land tf:forest,tf:dense_forest,tf:clearing @tf:twilight_oak_sapling =Under the evening sky | It never gets darker, and never lighter.
        land tf:firefly_forest @tf:firefly =Firefly Forest | Thousands of small lights.
        land tf:mushroom_forest,tf:dense_mushroom_forest @brown_mushroom_block =Mushroom Forest | Taller than the trees.
        land tf:enchanted_forest @tf:rainbow_oak_sapling =Enchanted Forest | Every leaf in another colour.
        land tf:spooky_forest @jack_o_lantern =Spooky Forest | Webs and lanterns, all year round.
        find tf:small_hollow_hill,tf:medium_hollow_hill,tf:large_hollow_hill @glowstone_dust !big =Hollow Hill | The hill is full of ore, and of those who dug it out.
        find tf:hollow_tree,tf:swamp_hollow_tree @tf:hollow_oak_sapling =Hollow Tree | Climb it from the inside.
        find tf:hedge_maze @tf:hedge =Hedge Maze | Always keep a hand on the left wall.
        find tf:quest_grove @tf:quest_ram_trophy =Quest Grove | A ram who lost his colours. Bring him all sixteen.
        find tf:naga_courtyard @tf:naga_trophy !big =Naga Courtyard | The first fight. Let it run into the walls.
        find tf:lich_tower @tf:lich_trophy =Lich Tower | Throw his own spells back at him.
        find tf:labyrinth @tf:minoshroom_trophy =Labyrinth | Under the swamp. Half bull, half mushroom.
        find tf:hydra_lair @tf:hydra_trophy =Hydra Lair | Aim for open mouths.
        find tf:knight_stronghold @tf:knight_phantom_trophy =Knights' Stronghold | They fought well. They still do.
        find tf:dark_tower @tf:ur_ghast_trophy =Dark Tower | Something floats at the very top.
        find tf:yeti_cave @tf:alpha_yeti_trophy =Yeti Cave | He throws ice, and then he throws you.
        find tf:aurora_palace @tf:snow_queen_trophy =Aurora Palace | The coldest welcome there is.
        find tf:troll_cave @tf:uberous_soil =Troll Caves | Large, slow, and fond of throwing blocks.
        find tf:final_castle @tf:castle_brick !big =Final Castle | At the end of everything here."""),
    ('right', None, 100, [('aether:ambrosium_shard', 16)], """
        world ae:the_aether @glowstone =&bThe Aether | Water in a glowstone gate. Step carefully: it is a long way down.
        land ae:skyroot_meadow @ae:aether_grass_block =Skyroot Meadow | Cows with wings. You will get used to it.
        land ae:skyroot_forest,ae:skyroot_grove,ae:skyroot_woodland @ae:skyroot_sapling =Skyroot woods | The trees up here have gold in them.
        find ae:large_aercloud @ae:cold_aercloud =A cloud to stand on | Soft. The blue ones bounce.
        find ae:bronze_dungeon @ae:bronze_dungeon_key !big =Bronze Dungeon | The Slider hates pickaxes. Use one.
        find ae:silver_dungeon @ae:silver_dungeon_key =Silver Dungeon | A palace in the clouds, and its queen.
        find ae:gold_dungeon @ae:gold_dungeon_key =Gold Dungeon | A ball of fire in a round room. Bring ice."""),
    ('left', None, 100, [('undergarden:underbeans', 8)], """
        world ug:undergarden @ug:catalyst =&2The Undergarden | Below the bottom of the world, something grows.
        land ug:smogstem_forest,ug:frosty_smogstem_forest @ug:smogstem_sapling =Smogstem Forest | Trees that smoke.
        land ug:wigglewood_forest @ug:wigglewood_sapling =Wigglewood Forest | No straight tree in it.
        land ug:gronglegrowth,ug:dense_forest @ug:grongle_sapling =Gronglegrowth | Thick, green, and hard to say.
        land ug:rogdorium_grove @ug:rogdorium =Rogdorium Grove | Crystals between the trees.
        land ug:blood_mushroom_bog,ug:indigo_mushroom_bog,ug:ink_mushroom_bog,ug:veil_mushroom_bog,ug:puff_mushroom_forest @ug:indigo_mushroom !big =Mushroom bogs | Red, blue, black, white or puffy. Choose one.
        land ug:frostfields,ug:icy_sea @ug:frozen_deepturf_block =Frostfields | Cold, for a place without a sky.
        land ug:ancient_sea,ug:dead_sea @ug:glitterkelp =Ancient Sea | Still water, and lights below.
        land ug:smog_spires,ug:barren_abyss,ug:depths,ug:infected_depths @ug:smog_vent =Smog Spires | Hold your breath.
        find ug:denizen_camp @ug:denizen_totem !big =Denizen Camp | The locals do not like you.
        find ug:depleted_mine,ug:forgotten_vestige @ug:depthrock_bricks =What they left | Mines run dry, and rooms run empty.
        find ug:catacombs @ug:forgotten_nugget =Catacombs | The Forgotten Guardian has not forgotten."""),
    ('right', None, 100, [('minecraft:honey_bottle', 16)], """
        world bz:the_bumblezone @honeycomb_block =&6The Bumblezone | A pearl, thrown at a hive.
        land bz:hive_wall,bz:hive_pillar @bz:filled_porous_honeycomb_block =Hive Wall | Wax from floor to ceiling.
        land bz:sugar_water_floor @bz:sugar_water_bucket =Sugar Water Floor | Sweet, and it heals your bees.
        land bz:pollinated_fields,bz:pollinated_pillar @bz:pile_of_pollen =Pollinated Fields | You will sneeze.
        land bz:floral_meadow @sunflower =Floral Meadow | What they dream of all winter.
        land bz:crystal_canyon @bz:honey_crystal =Crystal Canyon | Honey, gone hard over a thousand years.
        land bz:howling_constructs @bz:ancient_wax_bricks =Howling Constructs | Older than the bees.
        find bz:honey_cave_room,bz:honey_fountain,bz:goliath_honey_fountain @honey_block !big =Honey, running | Bring bottles. Do not get caught.
        find bz:bee_house,bz:honitel @bz:bee_bread =Guests | Yes, there is a hotel.
        find bz:hive_temple,bz:ancient_shrine @bz:honey_cocoon =Shrines of the hive | They believe in something large and striped.
        find bz:pirate_ship @bz:stinger_spear =Pirate bees | Arr. Buzz.
        find bz:cell_maze @bz:honeycomb_brood_block =Cell Maze | Every room has six sides.
        find bz:subway @minecart =Bee subway | Wings, and still they take the train.
        find bz:dance_floor @jukebox =Dance floor | It is how they tell each other the way.
        find bz:cannon_range,bz:candle_parkour,bz:battle_cubes @bz:crystal_cannon =Games | Aim, jump, or fight.
        find bz:hanging_garden,bz:phantasm_aviary,bz:gazebuzz_cluster @spore_blossom !big =High places | Things that hang where nothing should.
        find bz:throne_pillar @bz:royal_jelly_bottle =The throne | Her Majesty will see you. Bring gifts.
        find bz:sempiternal_sanctum_* @bz:essence_of_the_bees =Sempiternal Sanctum | Six colours, six trials. One is enough for this quest."""),
    ('left', None, 100, [('eternal_starlight:lunar_berries', 8)], """
        world es:starlight @es:orb_of_prophecy =&9Eternal Starlight | Through the ring the orb woke up.
        land es:starlight_forest,es:starlight_dense_forest @es:lunar_sapling =Starlight Forest | Blue leaves, and the stars never move.
        land es:starlight_permafrost_forest,es:starlight_taiga,es:permafrost_peaks @es:northland_sapling =Permafrost | Cold light.
        land es:dark_swamp @es:cradlewood_sapling =Dark Swamp | Something lives in the roots.
        land es:scarlet_forest @es:scarlet_sapling =Scarlet Forest | Red leaves on the ground, all year.
        land es:torreya_forest @es:torreya_sapling =Torreya Forest | Old trees with a gold shine.
        land es:crystallized_desert @es:crystallized_sand !big =Crystallized Desert | The sand cuts.
        land es:umbral_plains,es:glimmer_scrubland @es:starlight_flower =Umbral Plains | Wide, dark, and full of small lights.
        land es:starlit_sea,es:warm_shore,es:lush_shallow_sea,es:icy_sea @es:jinglestem_sapling =Starlit Sea | You can not tell where the sky ends.
        land es:the_abyss,es:spiral_kelp_forest @es:abyssal_fruit =The Abyss | Down, and further down.
        land es:solaris_isles,es:lucent_mycelium_isle @es:aureate_flower =Isles | Worth the swim.
        find es:golem_forge @es:golem_steel_ingot !big =Golem Forge | It made one golem too many.
        find es:cursed_garden @es:lunar_berries =Cursed Garden | The gardener is still at work.
        find es:stranghoul_den @es:chain_of_souls =Stranghoul Den | Whatever you hear, do not follow it."""),
    ('right', None, 250, [('minecraft:echo_shard', 4)], """
        world dd:otherside @dd:heart_of_the_deep =&3The Otherside | Behind the frame in the Ancient City. Everything here listens.
        land dd:echoing_forest @dd:echo_sapling =Echoing Forest | Trees that answer.
        land dd:blooming_caverns @dd:glowing_flowers =Blooming Caverns | Pretty. It bites.
        land dd:deeplands,dd:overcast_columns @dd:sculk_stone =Deeplands | Keep your feet quiet.
        find dd:ancient_temple @dd:soul_elytra !big =Ancient Temple | The Stalker keeps what is left of them."""),
    ])

STAR = ('space', '&9Space', 'ad_astra:tier_1_rocket', 'ad_astra:launch_pad =&9Space | A pad, a rocket and enough fuel. Wear a space suit, and mind the cold on the way.', [
    ('left', None, 250, [('ad_astra:cheese', 16)], """
        world ad:earth_orbit @ad:tier_1_rocket =&9Up | High enough to see the edge of the world. Build a station, if you like.
        world ad:moon @ad:moon_stone !big =The Moon | Small step, long jump.
        land ad:lunar_wastelands @ad:moon_sand =Lunar Wastelands | Your footprints will stay.
        find ad:lunarian_village @ad:cheese =Lunarian Village | They live here, and they trade.
        find ad:lunar_tower @ad:moon_cobblestone =Lunar Tower | Who built up, where there is no air?
        find ad:moon_dungeon @ad:desh_ingot =Moon Dungeon | Deep under the dust.
        world ad:mars @ad:mars_stone !big =Mars | Two rockets later. Red, dry and full of old riverbeds.
        land ad:martian_canyon_creek @ad:mars_sand =Martian Canyon | There was water here once.
        land ad:martian_polar_caps @ad:ice_shard =Martian Ice | There still is.
        find ad:mars_temple @ad:ostrum_ingot =Mars Temple | So we were not the first.
        world ad:venus @ad:venus_stone !big =Venus | Rain that burns, on ground that burns.
        land ad:infernal_venus_barrens @ad:venus_sand =Infernal Barrens | The part of Venus that is even worse.
        find ad:pygro_village @ad:calorite_ingot =Pygro Village | They like the heat.
        find ad:pygro_tower,ad:venus_bullet @ad:venus_cobblestone =Things on Venus | One was built, one fell.
        world ad:mercury @ad:mercury_stone =Mercury | Close to the sun. Do not look up.
        world ad:glacio @ad:glacio_stone !big =Glacio | Another star altogether. White, and very far from home.
        land ad:glacio_ice_peaks @ad:permafrost =Ice Peaks | The coldest place in this book."""),
    ('right', None, 500, [('ironstar:skysteel_ingot', 4)], """
        world ironstar:shattered_belt @ironstar:skysteel_ingot =&bThe Shattered Belt | What is left of a world. The World Eater feeds here.
        land ironstar:lost_meadow @ironstar:rig_hammer =Lost Meadow | Grass on a stone in the dark. It remembers being a field.
        land ironstar:lost_depths @deepslate =Lost Depths | The deep parts of that world, turned out to the stars.
        land ironstar:lost_nether @netherrack =Lost Nether | Even its Nether was torn loose.
        land ironstar:lost_end @end_stone =Lost End | And its End. Nobody was left out.
        find startouched:ship_belt @startouched:rift_forge !big =The ship in the Belt | It came out of the void and waits here. Go aboard and meet Oru.
        world dwquests:the_hollow @dwquests:void_ingot !big =The Hollow | Through the Hollow Rift. Nobody goes there twice for the view."""),
    ])

ALL = [LAND, FIND, NETH, ENDS, WORL, STAR]

import fnmatch, json, os, re
WHERE = json.load(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'places.json'), encoding='utf-8'))
TAGS = {}
def full(i): m, _, n = i.partition(':'); return f'{AT.get(m, m)}:{n}' if n else 'minecraft:' + i
def goal(kind, what, key):
    """'land|find|world <id or #tag>'. Several places become a tag, which Star Charts brings along"""
    if kind == 'world': assert full(what) in WHERE, what; return f'world {full(what)}'
    have = sorted({i for w in WHERE.values() for i in w['biomes' if kind == 'land' else 'structures']}); out = []
    for w in what.split(','): got = fnmatch.filter(have, full(w)); assert got, ('no such place', w); out += [g for g in got if g not in out]
    if len(out) == 1: return f'{kind} {out[0]}'
    TAGS[('biome' if kind == 'land' else 'structure', key)] = out; return f'{kind} #starcharts:{key}'
