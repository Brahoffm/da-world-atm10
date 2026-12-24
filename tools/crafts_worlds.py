"""Chapters about other worlds and great fights. How a line is read stands in mod_quests.py. (mod, title, icon, first quest, parts)"""
SUIT = '{helmet,chestplate,leggings,boots}'
TWI = ('twilightforest', '&2The Twilight Forest', 'twilightforest:naga_trophy', 'minecraft:diamond =&2The Twilight Forest | Two by two water, twelve flowers around it, and a diamond thrown in. It is always evening there. Each fight opens the way to the next.', [
    ('right', None, 50, [('twilightforest:magic_beans', 1)], """
        any twilight_oak_sapling twilight_oak_log canopy_log mangrove_log @twilight_oak_sapling =&2Under the trees | Trees far too tall for any forest you know.
        raven_feather | From a raven, or a wild one's nest.
        magic_map_focus | A feather, a torchberry and glowstone.
        magic_map !big | Shows every place worth finding. Do this first.
        torchberries | They hang under hollow hills.
        any liveroot root_strand @liveroot =Liveroot | Dig between the roots of a big tree.
        ironwood_ingot x4 | Liveroot, raw iron and a bit of gold.
        any ironwood_{sword,pickaxe,axe,shovel,hoe,helmet,chestplate,leggings,boots} @ironwood_pickaxe =Ironwood | It comes enchanted.
        steeleaf_ingot x4 | Leaves as hard as iron, in chests of the maze and the hills.
        any steeleaf_{sword,pickaxe,axe,shovel,hoe,helmet,chestplate,leggings,boots} @steeleaf_pickaxe =Steeleaf | Digs more out of things.
        moonworm_queen | Spits light.
        ore_magnet | Pulls ore out of the ground.
        transformation_powder | Turns creatures of here into those of there."""),
    ('left', None, 250, [('twilightforest:charm_of_life_1', 1)], """
        naga_scale x4 !big =&2The long way down | The Naga lives in a walled court. Let it run into a wall, then hit.
        any naga_chestplate naga_leggings @naga_chestplate =Scale mail | Green and hard.
        lich_trophy !big | At the top of the tower. Send his own bolts back to him, then his minions, then him.
        any twilight_scepter lifedrain_scepter zombie_scepter fortification_scepter @twilight_scepter =A sceptre | He leaves one of four.
        meef_stroganoff !big | Behind a wall of the labyrinth, under the swamp, stands the Minoshroom. Eat this, and the fire swamp lets you in.
        mazebreaker_pickaxe | In a hidden room of the labyrinth. Nothing else breaks its walls so fast.
        fiery_blood !big | The Hydra. Hit the heads when their mouths are open.
        fiery_ingot x2 | Iron and that blood.
        any fiery_{sword,pickaxe,helmet,chestplate,leggings,boots} @fiery_pickaxe =Fiery | It smelts what it digs."""),
    ('right', 'lich_trophy', 250, [('twilightforest:charm_of_keeping_1', 1)], """
        armor_shard x9 =&2The dark forest | Goblin knights wear it, in a stronghold below. Lay a trophy on the pedestal to get in.
        armor_shard_cluster | Nine of them.
        knightmetal_ingot x4 | Out of the fire.
        any knightmetal_{sword,pickaxe,axe,helmet,chestplate,leggings,boots,shield} @knightmetal_sword =Knightmetal | Cuts deeper through armour.
        block_and_chain | Swing it.
        any phantom_helmet phantom_chestplate @phantom_helmet !big =Phantom armour | Six ghosts of knights guard it. It stays with you when you die.
        tower_key | From a mini-boss of the dark tower.
        carminite x4 | Its red heart.
        carminite_reactor | Stand back.
        fiery_tears !big | The Ur-Ghast floats above the tower. Lure small ghasts to the traps on the roof."""),
    ('left', 'lich_trophy', 250, [('twilightforest:charm_of_life_1', 1)], """
        alpha_yeti_fur !big =&2The snow | The Alpha Yeti sits in a cave under the snow. Let him throw himself against the wall.
        any yeti_{helmet,chestplate,leggings,boots} @yeti_chestplate =Yeti armour | Who hits you gets cold.
        arctic_fur x4 | From smaller ones.
        any arctic_{helmet,chestplate,leggings,boots} @arctic_chestplate =Arctic armour | Warm, and you may dye it.
        ice_bomb | Ten steps of winter.
        snow_queen_trophy !big | In the palace, at the very top. Break the ice she stands on.
        any triple_bow seeker_bow ender_bow ice_bow @triple_bow !big =A bow of hers | Three at once, or arrows that turn, or one that swaps you with whom you hit."""),
    ('right', 'meef_stroganoff', 500, [('twilightforest:magic_beans', 1)], """
        magic_beans !big =&2Above the clouds | A troll keeps them. Plant them in the soil he guards.
        uberous_soil | Whatever you plant here grows large.
        giant_pickaxe !big | A giant's own. It digs sixty-four blocks at once.
        giant_sword | Twice as long as you.
        lamp_of_cinders !big | In the troll caves. It burns away the thorns.
        moss_soup =The castle | Behind the thorns stands a castle. Nobody has come to the end of it yet.
        quest_ram_trophy <^ !big =The questing ram | He wants wool in all sixteen colours. Give it to him.
        crumble_horn | Breaks walls with a note.
        peacock_feather_fan | A gust that lifts you."""),
    ('left', 'ironwood_ingot', 250, [('twilightforest:twilight_oak_sapling', 2)], """
        uncrafting_table !big =&2Odds and ends | Takes things apart again, for levels.
        any time_sapling time_log_core @time_log_core =Tree of time | Everything near it goes faster.
        any transformation_sapling transformation_log_core @transformation_log_core =Tree of change | It turns the land to twilight.
        any mining_sapling mining_log_core @mining_log_core =Tree of mines | Pulls ore to itself.
        any sorting_sapling sorting_log_core @sorting_log_core =Tree of order | Puts things where more of them lie.
        any charm_of_life_1 charm_of_life_2 @charm_of_life_1 =Charm of life | You die, and then you don't.
        any charm_of_keeping_1 charm_of_keeping_2 charm_of_keeping_3 @charm_of_keeping_1 =Charm of keeping | You die, but your things stay.
        travellers_goggles | Something for a long road.
        firefly_jar | A jar full of light.
        hydra_chop !big | One bite fills you up."""),
])
AET = ('aether', '&bThe Aether', 'aether:golden_feather', 'minecraft:glowstone x14 =&bThe Aether | Build a gate of glowstone like one to the Nether, and pour water in. Mind the edge.', [
    ('right', None, 50, [('aether:healing_stone', 2)], """
        any skyroot_log golden_oak_log @skyroot_log x16 =&bHigh ground | Wood that gives twice as much to a Skyroot axe.
        any skyroot_{pickaxe,axe,sword,shovel,hoe} @skyroot_pickaxe =Skyroot tools | Loot falls double from a sword of it.
        holystone x16 | Stone of the islands.
        any holystone_{pickaxe,axe,sword,shovel,hoe} @holystone_pickaxe =Holystone tools | They find ambrosium now and then.
        ambrosium_shard x8 | Light you can eat.
        zanite_gemstone x8 !big | The more worn a Zanite tool is, the faster it digs.
        any zanite_{pickaxe,axe,sword,shovel,hoe} @zanite_pickaxe =Zanite tools | Do not mend them.
        any zanite_{helmet,chestplate,leggings,boots,gloves} @zanite_chestplate =Zanite armour | The more worn, the harder.
        altar !big | Mends and changes things, for ambrosium.
        healing_stone | Holystone, changed.
        enchanted_gravitite x4 !big | It falls up. Change it on the altar.
        any gravitite_{pickaxe,axe,sword,shovel,hoe} @gravitite_pickaxe =Gravitite tools | Make blocks float away.
        any gravitite_{helmet,chestplate,leggings,boots,gloves} @gravitite_chestplate !big =Gravitite armour | Wear all of it, and you jump over houses.
        freezer | Makes ice, with icestone.
        incubator | Hatches a Moa. Feed the young one, and it lets you ride."""),
    ('left', None, 100, [('aether:golden_parachute', 1)], """
        any cold_aercloud blue_aercloud golden_aercloud @cold_aercloud x4 =&bClouds and creatures | Stand on them. Blue ones throw you up.
        any cold_parachute golden_parachute @golden_parachute !big =Parachute | Never go without one.
        swet_ball | From a Swet. It eats people.
        swet_cape | They leave you alone.
        aechor_petal | Moas love it.
        poison_dart | A dart in a skyroot bucket of poison.
        any golden_dart_shooter poison_dart_shooter enchanted_dart_shooter @golden_dart_shooter =Dart shooter | Blow.
        golden_amber | From golden oaks.
        gravitite_ore | It lies at the bottom of islands.
        quicksoil | It is quick."""),
    ('right', 'zanite_gemstone', 250, [('aether:silver_dungeon_key', 1)], """
        any bronze_dungeon_key treasure_doorway_carved_stone @bronze_dungeon_key !big =&bThree dungeons | The Slider moves when it is hit. Take a pickaxe to it, not a sword.
        any phoenix_bow flaming_sword lightning_knife hammer_of_kingbdogz valkyrie_lance sentry_boots shield_of_repulsion cloud_staff @hammer_of_kingbdogz =Bronze loot | One of the strange things from his chest.
        victory_medal x10 | Beat the Valkyries of the temple in the clouds.
        silver_dungeon_key !big | Then their queen will fight you.
        any valkyrie_{helmet,chestplate,leggings,boots,gloves,cape} golden_feather holy_sword regeneration_stone invisibility_cloak @golden_feather =Silver loot | Fall like a feather, or do not be seen.
        gold_dungeon_key !big | The Sun Spirit hates ice. Send his ice crystals back to him.
        any phoenix_{helmet,chestplate,leggings,boots,gloves} life_shard vampire_blade pig_slayer @life_shard =Golden loot | More hearts, or armour of fire.
        sun_altar !big | Move the sun."""),
])
UND = ('undergarden', '&2The Undergarden', 'undergarden:utherium_crystal', 'catalyst =&2The Undergarden | Use it on a gate of stone bricks. Below everything lies a garden, and it is dark and damp.', [
    ('right', None, 50, [('undergarden:cloggrum_ingot', 2)], """
        depthrock x16 =&2What grows below | Its stone.
        any underbeans droopvine_item blisterberry @droopvine_item x4 =Things to eat | Not the red ones.
        ditchbulb | It glows.
        ditchbulb_paste | For torches.
        shard_torch x4 | Hurts the rot around it.
        any smogstem_log wigglewood_log grongle_log @smogstem_log x8 =Wood | Three kinds of tree.
        any {blood,ink,indigo,veil}_mushroom @indigo_mushroom =Mushrooms | For a soup.
        twistytwig | For bits and pieces.
        slingshot !big | Shoots pebbles, blisterbombs and more.
        blisterbomb | Boom.
        infuser !big | Runs on shards of Utherium and Rogdorium. It changes things."""),
    ('left', None, 100, [('undergarden:utheric_shard', 4)], """
        cloggrum_ingot x4 =&2Metals | Slow and strong.
        any cloggrum_{pickaxe,axe,shovel,sword,hoe,battleaxe,shield} @cloggrum_battleaxe =Cloggrum tools | The battle axe throws them back.
        any cloggrum_{helmet,chestplate,leggings,boots} @cloggrum_boots =Cloggrum armour | You do not sink in the goo.
        froststeel_ingot x4 | From the cold part.
        any froststeel_{pickaxe,axe,shovel,sword,hoe} @froststeel_sword =Froststeel tools | They slow whom you hit.
        any froststeel_{helmet,chestplate,leggings,boots} @froststeel_chestplate =Froststeel armour | Firm on your feet.
        utherium_crystal x4 !big | The red one. It hates the rot.
        any utherium_{pickaxe,axe,shovel,sword,hoe} @utherium_sword =Utherium tools | Much worse for rotten things.
        any utherium_{helmet,chestplate,leggings,boots} @utherium_chestplate =Utherium armour | So it is worn against them.
        regalium_crystal x2 | The folk down there trade for it."""),
    ('right', 'utherium_crystal', 500, [('undergarden:utherium_crystal', 4)], """
        forgotten_ingot x2 !big =&2The Forgotten | The Forgotten Guardian sleeps in the catacombs. He leaves this.
        forgotten_upgrade_smithing_template | You need it to work the metal.
        any forgotten_{pickaxe,axe,shovel,sword,hoe,battleaxe} @forgotten_battleaxe !big =Forgotten tools | The best of this world, on things from it.
        any denizen_mask ancient_{helmet,chestplate,leggings} @denizen_mask =From the old folk | They wore it.
        rogdorium | Blue. It heals.
        mogmoss | A Mog has it on its back.
        gloomper_leg | It tastes better than it looks."""),
])
DEE = ('deeperdarker', '&3Deeper and Darker', 'deeperdarker:heart_of_the_deep', 'heart_of_the_deep =&3Deeper and Darker | A Warden has it. In the middle of an Ancient City stands a frame of reinforced deepslate. Use the heart on it.', [
    ('right', None, 250, [('deeperdarker:warden_carapace', 1)], """
        echo_soil x8 =&3The Otherside | Sculk, as far as you can see. Walk softly.
        any echo_log blooming_stem @echo_log x8 =Echo wood | Grey and quiet.
        gloomslate x16 | Its stone.
        sculk_bone x4 | From what crawls there.
        grime_ball x4 | Sticky.
        bloom_berries | From the bright parts.
        gleam_gel | It shines.
        lite x4 | A light and hard thing.
        resonarium x4 | It hums.
        resonarium_plate | Beaten flat.
        resonarium_upgrade_smithing_template !big | From a chest in the temple.
        any resonarium_{pickaxe,axe,shovel,sword,hoe,helmet,chestplate,leggings,boots} @resonarium_pickaxe =Resonarium | Better than diamond."""),
    ('left', None, 500, [('deeperdarker:soul_dust', 4)], """
        warden_carapace x4 !big =&3The Warden's own | What it was wearing.
        reinforced_echo_shard x2 | Echo shards, made to last.
        warden_upgrade_smithing_template | Without it there is no armour.
        any warden_{helmet,chestplate,leggings,boots} @warden_chestplate !big =Warden armour | See in the dark, and make no sound.
        any warden_{pickaxe,axe,shovel,sword,hoe} @warden_sword =Warden tools | On top of netherite.
        soul_dust x4 | What souls leave.
        soul_crystal | What it becomes.
        soul_elytra !big | Wings that need no rocket every time.
        sculk_transmitter | Opens a chest from far away.
        sonorous_staff !big | Shouts like it does.
        ancient_compass | Points to where they lived."""),
])
STA = ('eternal_starlight', '&9Eternal Starlight', 'eternal_starlight:starcore', 'orb_of_prophecy =&9Eternal Starlight | It leads you to a ruined gate. Beyond it is a land where the night never ends, and every light is alive.', [
    ('right', None, 100, [('minecraft:emerald', 4)], """
        any lunar_log northland_log banyin_log scarlet_log torreya_log @lunar_log x8 =&9A land of night | Every wood has its own colour.
        grimstone x16 | Stone, up high.
        voidstone x8 | Stone, further down.
        starlight_flower | It shines on its own.
        lunar_berries | They hang in caves.
        crinoa_seeds | Grain that likes the moon.
        glowing_mushroom | For light.
        lunaris_cactus_fruit | Mind the spikes.
        seeking_eye !big | Leads you to those who guard this land.
        book =Tablet | It tells their story."""),
    ('left', None, 100, [('eternal_starlight:aethersent_ingot', 2)], """
        thermal_springstone_ingot x4 =&9Metals of the night | Warm to the touch.
        any thermal_springstone_{sword,pickaxe,axe,hoe,shovel,scythe,hammer,helmet,chestplate,leggings,boots} @thermal_springstone_hammer =Springstone | Burns whom it hits.
        glacite_shard x4 | Cold instead.
        any glacite_{sword,pickaxe,axe,hoe,shovel,scythe,helmet,chestplate,leggings,boots,shield} @glacite_sword =Glacite | Freezes whom it hits.
        starlit_diamond x2 | A diamond that saw the stars.
        any starlit_diamond_{sword,pickaxe,axe,hoe,shovel,helmet,chestplate,leggings,boots} @starlit_diamond_pickaxe =Starlit diamond | Good all round.
        deepsilver_ingot x4 | From below.
        any deepsilver_{sword,pickaxe,axe,hoe,shovel,sickle,helmet,chestplate,leggings,boots} @deepsilver_sickle =Deepsilver | Light and sharp.
        malarite x2 | Green, and not healthy.
        any malarite_{sword,pickaxe,axe,hoe,shovel,sickle,spear} @malarite_spear =Malarite | Poison on the tip.
        amaramber_ingot x2 | Amber that hardened.
        aethersent_ingot x4 !big | It fell from the sky. Watch for a meteor.
        any starfall_longbow rage_of_stars @starfall_longbow !big =Starfall | Stars come down where it hits.
        unrealium_ingot x2 | Hardly there at all."""),
    ('right', 'seeking_eye', 500, [('eternal_starlight:starcore', 1)], """
        any golem_steel_ingot oxidized_golem_steel_ingot @golem_steel_ingot x4 !big =&9Those who guard | The Starlight Golem stands in its forge.
        energy_block | It drew its power from these.
        any energy_sword golem_steel_greatsword mechanical_crossbow energy_boomerang @energy_sword =Arms of the forge | They hum.
        alloy_furnace | Its furnace still works.
        any tenacious_petal tenacious_vine @tenacious_petal !big =The Lunar Monstrosity | A flower with a mouth, in a garden under a dome.
        any petal_scythe wand_of_teleportation wilted_crossbow @petal_scythe =Arms of the garden | They grew there.
        any moonring_bow moonring_greatsword crescent_spear @moonring_greatsword =Arms of the moon | Round and sharp.
        starcore !big | The heart of a star.
        blossom_of_stars | A flower that eats night."""),
])
BUM = ('the_bumblezone', '&6The Bumblezone', 'the_bumblezone:essence_of_the_bees', 'minecraft:ender_pearl =&6The Bumblezone | Throw it at a hive, and you are inside. A world of honey, and of bees who do not like thieves.', [
    ('right', None, 50, [('the_bumblezone:pollen_puff', 8)], """
        any porous_honeycomb_block filled_porous_honeycomb_block @filled_porous_honeycomb_block x8 =&6Inside the hive | The walls. Leave the full ones alone, or bring something for them.
        pollen_puff x8 | Throw it at flowers or bees.
        pile_of_pollen | You sink in it.
        sugar_water_bottle | Bees heal by it.
        bee_bread | Feed it to them, and they protect you.
        honey_crystal x4 | Under the honey.
        honey_crystal_shards x4 | Broken.
        honey_crystal_shield | It gets stronger as you wear it out.
        royal_jelly_bottle | For a queen.
        honey_cocoon | A box that keeps things dry.
        super_candle | Its light does more than shine.
        potion_candle | Brews the air around it.
        bee_soup | Different each time."""),
    ('left', None, 100, [('the_bumblezone:bee_stinger', 4)], """
        bee_stinger x4 =&6Bee gear | One bee died for each.
        stinger_spear !big | Throw it.
        bee_cannon | Put bees in, and let them out fast.
        crystal_cannon | The same with crystals.
        flower_headwear | They think you are a flower.
        any stingless_bee_helmet_1 stingless_bee_helmet_2 @stingless_bee_helmet_1 =Stingless helmet | Shows bees through walls, and one may sit on it.
        any bumble_bee_chestplate_1 bumble_bee_chestplate_2 @bumble_bee_chestplate_1 =Bumble chestplate | Flies a little.
        any honey_bee_leggings_1 honey_bee_leggings_2 @honey_bee_leggings_1 =Honey leggings | Collect pollen as you walk.
        any carpenter_bee_boots_1 carpenter_bee_boots_2 @carpenter_bee_boots_1 =Carpenter boots | Dig down with your feet.
        buzzing_briefcase | Fourteen bees at the office."""),
    ('right', 'royal_jelly_bottle', 500, [('the_bumblezone:royal_jelly_bottle', 2)], """
        honey_compass !big =&6The queen's wish | Leads you to a maze, or to her throne.
        crystalline_flower | Feed it, and it teaches you enchantments.
        essence_of_the_bees !big | Do all the queen asks. Then the bees take you for one of theirs.
        any essence_{raging,knowing,calming,life,radiance,continuity} @essence_life !big =The six rooms | In the sanctum, six trials of six colours. Each gives a power."""),
])
CAT = ('cataclysm', "&4L_Ender's Cataclysm", 'cataclysm:the_incinerator', "mechanical_fusion_anvil =&4L_Ender's Cataclysm | Eight great fights in eight great ruins. An eye shows the way to each. Go well armed, and go with friends.", [
    ('right', None, 500, [('minecraft:golden_apple', 4)], """
        mech_eye =&4Eight eyes | Leads to an old factory.
        witherite_ingot x2 !big | The Harbinger, half Wither and half machine.
        monstrous_eye <^ | Leads down into the Nether.
        monstrous_horn !big | The Netherite Monstrosity. It heals itself with lava.
        void_eye <^ | Leads to a citadel in the End.
        gauntlet_of_guard !big | The Ender Guardian. Mind his fists.
        flame_eye <^ | Leads to an arena of fire.
        ignitium_ingot x2 !big | Ignis. Break his shield, and don't fight him with one of your own.
        abyss_eye <^ | Leads under the sea.
        tidal_claws !big | The Leviathan. Bring a sacrifice to its altar.
        desert_eye <^ | Leads to a pyramid.
        remnant_skull !big | The Ancient Remnant. It was a pet once.
        cursed_eye <^ | Leads to a prison in the ice.
        cursium_ingot x2 !big | Maledictus, who cannot leave.
        storm_eye <^ | Leads to a temple in the sea.
        essence_of_the_storm !big | Scylla, daughter of thunder."""),
    ('left', 'ignitium_ingot', 500, [('cataclysm:burning_ashes', 1)], """
        ignitium_upgrade_smithing_template !big =&4What they leave | It works both metals into netherite.
        any ignitium_{helmet,chestplate,leggings,boots} @ignitium_chestplate =Ignitium armour | Burns who touches you.
        ignitium_elytra_chestplate !big | With wings.
        any cursium_{helmet,chestplate,leggings,boots} @cursium_chestplate =Cursium armour | Slip through a blow like a ghost.
        the_incinerator !big | A sword that opens the ground in fire.
        bulwark_of_the_flame | A shield that charges.
        gauntlet_of_bulwark | Rams through a crowd.
        the_annihilator | A curse at the end of a handle.
        soul_render | Reaps in a ring.
        cursed_bow | Its arrows look for someone."""),
    ('right', 'witherite_ingot', 500, [('cataclysm:void_scatter_arrow', 8)], """
        wither_assault_shoulder_weapon !big =&4Heavy arms | On your shoulder. Rockets, and worse.
        void_assault_shoulder_weapon | The same with void.
        laser_gatling | It runs on redstone.
        meat_shredder | It is what it says.
        void_core | Runes break out of the ground.
        void_forge !big | A hammer as large as you.
        infernal_forge | A hammer that eats armour.
        gauntlet_of_maelstrom | Pulls all of them in."""),
    ('left', 'mech_eye', 250, [('minecraft:golden_apple', 4)], """
        ancient_metal_ingot x2 =&4On the way | The Koboletons hoard it.
        any khopesh athame @khopesh =Old blades | Curved, and quick.
        coral_chunk x4 | From the Deeplings.
        any coral_spear coral_bardiche @coral_bardiche =Coral arms | Best in water.
        amethyst_crab_shell | From the crab of the caves.
        bloom_stone_pauldrons !big | Its shell on your shoulders.
        blessed_amethyst_crab_meat | A feast.
        any monstrous_helm bone_reptile_helmet bone_reptile_chestplate @monstrous_helm =Worn trophies | Do not ask who wore it before.
        sandstorm_in_a_bottle | Open it, and you are the storm.
        sticky_gloves | You lose nothing any more.
        necklace_of_the_desert | He will remember you, and come along."""),
])
ICE = ('iceandfire', '&cIce and Fire', 'iceandfire:dragonegg_red', 'manuscript x3 =&cIce and Fire | Pages of an old book. They lie in chests, and in graves.', [
    ('right', None, 100, [('iceandfire:manuscript', 3)], """
        lectern =&cThe bestiary | Lay pages on it, and learn.
        bestiary !big | All of what lives out there.
        silver_ingot x4 | Best against what is dead.
        any silver_{sword,pickaxe,axe,shovel,hoe} @silver_sword =Silver tools | For ghosts and worse.
        sapphire_gem | From the cold hills.
        any fire_lily frost_lily lightning_lily @fire_lily =Dragon lilies | They grow where dragons sleep.
        blindfold | A Gorgon looks at you. Better if you do not look back.
        earplugs | A Siren sings. Better if you do not hear."""),
    ('left', None, 100, [('iceandfire:pixie_dust', 4)], """
        pixie_dust x2 =&cSmall and large | Catch a pixie in a jar. It will not thank you.
        pixie_wand | They follow it.
        hippogryph_egg | Throw it at your feet. Half horse, half eagle.
        any {iron,gold,diamond,netherite}_hippogryph_armor @gold_hippogryph_armor =Armour for it | It likes that.
        cyclops_eye !big | He keeps sheep. Dress as one.
        gorgon_head !big | Her head still works.
        siren_tear | A pearl with sadness in it.
        siren_flute | They love you, for a while.
        hydra_heart !big | Nine heads. Burn the stumps.
        cockatrice_scepter | Its look, on a stick.
        any troll_leather_forest troll_leather_frost troll_leather_mountain @troll_leather_forest =Troll leather | They turn to stone by day.
        any troll_weapon_axe troll_weapon_hammer troll_weapon_column troll_weapon_trunk @troll_weapon_hammer =Troll's club | Borrowed.
        stymphalian_bird_feather x4 | Feathers of bronze.
        amphithere_feather x4 | A serpent with wings.
        shiny_scales | From a Hippocampus. You breathe under water.
        any sea_serpent_scales_bronze sea_serpent_scales_deepblue sea_serpent_scales_teal @sea_serpent_scales_deepblue x4 !big =Sea Serpent | It jumps over ships.
        tide_trident | A tooth of it on a staff.
        any deathworm_egg deathworm_egg_giant @deathworm_egg =Death worm | Ride it with a rod."""),
    ('right', 'bestiary', 500, [('iceandfire:dragonbone', 4)], """
        dragonbone x8 !big =&cDragons | Small ones in nests, old ones in caves full of gold.
        any dragonscales_{red,green,bronze,gray,blue,white,sapphire,silver,electric,amethyst,copper,black} @dragonscales_red x8 =Dragon scales | Use shears, or a sword, on a dead one.
        any armor_{red,green,bronze,gray,blue,white,sapphire,silver,electric,amethyst,copper,black}_{helmet,chestplate,leggings,boots} @armor_red_chestplate =Dragon scale armour | In its colour.
        any dragonbone_{sword,pickaxe,axe,shovel,hoe,bow} @dragonbone_sword =Dragon bone tools | Light and hard.
        any dragonegg_{red,green,bronze,gray,blue,white,sapphire,silver,electric,amethyst,copper,black} @dragonegg_red !big =Dragon egg | An old mother has one. Fire hatches one kind, ice another, a storm the third.
        dragon_meal x4 | It grows by this.
        dragon_stick | Tells it to stay, or to come.
        dragon_horn | Carries it.
        dragon_flute | Calls it down.
        any dragonarmor_{iron,gold,diamond,copper,silver,netherite}_{head,neck,body,tail} @dragonarmor_diamond_head =Armour for a dragon | Head, neck, body and tail.
        any summoning_crystal_fire summoning_crystal_ice summoning_crystal_lightning @summoning_crystal_fire =Calling crystal | It comes, wherever it is."""),
    ('left', 'dragonegg_red_any', 1000, [('iceandfire:dragonbone', 16)], """
        any fire_dragon_blood ice_dragon_blood lightning_dragon_blood @fire_dragon_blood =&cDragonsteel | Take it in a bottle, before it is gone.
        any dragonforge_fire_core_disabled dragonforge_ice_core_disabled dragonforge_lightning_core_disabled @dragonforge_fire_core_disabled !big =Dragonforge | Three by three by three. A grown dragon breathes into it.
        any dragonforge_fire_input dragonforge_ice_input dragonforge_lightning_input @dragonforge_fire_input =Aperture | It breathes in here.
        any dragonsteel_fire_ingot dragonsteel_ice_ingot dragonsteel_lightning_ingot @dragonsteel_fire_ingot !big =Dragonsteel | Iron and blood, in dragon breath.
        any dragonsteel_{fire,ice,lightning}_{sword,pickaxe,axe,shovel,hoe} @dragonsteel_fire_sword =Dragonsteel tools | Nothing here is harder.
        any dragonsteel_{fire,ice,lightning}_{helmet,chestplate,leggings,boots} @dragonsteel_fire_chestplate =Dragonsteel armour | Nor here.
        any dragonarmor_dragon_steel_{fire,ice,lightning}_{head,neck,body,tail} @dragonarmor_dragon_steel_fire_head !big =And for the dragon | Now nobody stops you."""),
    ('right', 'silver_ingot', 250, [('iceandfire:ectoplasm', 2)], """
        ectoplasm x2 =&cThe dead | Ghosts rise in graveyards by night.
        ghost_ingot | Silver and that.
        ghost_sword !big | It throws itself.
        dread_shard x4 | From a mausoleum in the snow.
        any dread_sword dread_knight_sword lich_staff @lich_staff =Arms of the dread | Cold hands held them.
        dread_key | It opens what should be shut."""),
])
ADA = ('ad_astra', '&9Ad Astra', 'ad_astra:tier_4_rocket', 'steel_ingot x8 =&9Ad Astra | Five worlds and a rocket for each. Take air with you.', [
    ('right', None, 50, [('ad_astra:iron_plate', 8)], """
        coal_generator =&9Getting ready | The first power.
        etrionic_blast_furnace !big | Makes steel.
        compressor | Makes plates.
        iron_plate x4 | Iron, flat.
        steel_plate x4 | Steel, flat.
        iron_rod x2 | Iron, long.
        wrench | For pipes and lights.
        etrionic_capacitor | A battery.
        energizer | A larger one, that fills your things.
        solar_panel | It likes other worlds.
        fuel_refinery !big | Crude oil becomes fuel.
        water_pump | For the next one.
        oxygen_loader !big | Turns water to air, and fills tanks.
        gas_tank | Carry it."""),
    ('left', None, 100, [('ad_astra:steel_plate', 8)], """
        nasa_workbench !big =&9Rockets | Rockets are made here.
        rocket_nose_cone | The tip.
        rocket_fin x4 | Four of them.
        fan | For the engine.
        engine_frame | Around it.
        steel_engine | The first engine.
        steel_tank x2 | Fuel.
        launch_pad x9 | Three by three.
        any space_helmet space_suit space_pants space_boots @space_suit !big =Space suit | All four, and the suit full of air.
        tier_1_rocket !big | To the Moon.
        tier_1_rover | Drive there.
        ti_69 | Tells you what the air is like."""),
    ('right', 'tier_1_rocket', 250, [('ad_astra:desh_ingot', 4)], """
        moon_stone x8 =&9The Moon | You were here.
        cheese | So it is true.
        ice_shard x4 | Water, of a kind.
        desh_ingot x4 !big | The Moon's metal.
        desh_plate | Flat.
        desh_engine | The next engine.
        desh_tank | The next tank.
        oxygen_distributor | Air for a whole room. Close the doors.
        any airlock steel_sliding_door iron_sliding_door @airlock =Airlock | And they shut by themselves.
        gravity_normalizer | Stand as you do at home.
        tier_2_rocket !big | To Mars."""),
    ('left', 'tier_2_rocket', 500, [('ad_astra:ostrum_ingot', 4)], """
        mars_stone x8 =&9Mars and beyond | Red all over.
        ostrum_ingot x4 !big | The metal of Mars.
        ostrum_plate | Flat.
        ostrum_engine | Stronger.
        ostrum_tank | Larger.
        any netherite_space_helmet netherite_space_suit netherite_space_pants netherite_space_boots @netherite_space_suit !big =Netherite space suit | Venus and Mercury are hot.
        cryo_freezer | Makes a colder fuel.
        tier_3_rocket !big | To Venus and Mercury.
        calorite_ingot x4 !big | The metal of Venus.
        calorite_plate | Flat.
        calorite_engine | The strongest.
        calorite_tank | The largest.
        any jet_suit jet_suit_helmet jet_suit_pants jet_suit_boots @jet_suit !big =Jet suit | Fly, here and anywhere.
        tier_4_rocket !big | To another sun. Glacio is waiting."""),
])
AUR = ('auroral', '&bAuroral', 'auroral:aurora_shard', 'aurora_shard =&bAuroral | Look up on a cold clear night. Something falls.', [
    ('right', None, 100, [('auroral:hot_cocoa', 2)], """
        aurora_bloom =&bNorthern lights | It opens under them.
        glow_leek | You can eat it.
        candied_glow_leek | Or you can do it right.
        any hot_cocoa frosted_cookies roasted_snowball sugared_roasted_snowball @hot_cocoa =For cold hands | Sit down a while.
        cold_brewing_stand !big | Brews without fire.
        aurora_ender_shard | It fell in the End."""),
    ('left', None, 250, [('auroral:shimmerweave_fabric', 2)], """
        unrefined_shimmersteel =&bShimmersteel | Not yet ready.
        shimmersteel_ingot x2 !big | Ready.
        shimmersteel_upgrade_smithing_template | You need one.
        any shimmersteel_{sword,pickaxe,axe,shovel,hoe,bow} shimmer_spear @shimmersteel_sword =Shimmersteel tools | They hold a little of the sky.
        shimmerweave_fabric x2 | Woven light.
        any shimmerweave_goggles shimmerweave_tunic shimmerweave_leggings shimmerweave_skates @shimmerweave_skates !big =Shimmerweave | Skate over ice, and stay warm."""),
])
HOS = ('hostilenetworks', '&cHostile Neural Networks', 'hostilenetworks:deep_learner', 'deep_learner =&cHostile Neural Networks | Monsters, worked out by a machine. No swords, no spawners.', [
    ('right', None, 100, [('hostilenetworks:prediction_matrix', 8)], """
        blank_data_model =&cLearning | Use it on a creature.
        data_model | Put it in the learner, keep it with you, and fight. It learns with every kill.
        sim_chamber !big | It plays the fight, again and again. That costs power.
        prediction_matrix x8 | It needs one each time.
        any overworld_prediction nether_prediction end_prediction twilight_prediction @overworld_prediction =General predictions | From each world, stuff for more matrices and learners.
        prediction | And one of the creature itself.
        loot_fabricator !big | Choose what it would have dropped.
        fab_directive | Tells it which thing to make."""),
])
def mods(k): return f"any item_{k}_{{damage,speed,aoe,energy,jump}} @item_{k}_damage"
DRA = ('draconicevolution', '&5Draconic Evolution', 'draconicevolution:awakened_draconium_ingot', 'draconium_dust x8 =&5Draconic Evolution | A purple ore from the End, and some below your feet. Few things are stronger than what it leads to.', [
    ('right', None, 250, [('draconicevolution:draconium_ingot', 8)], """
        draconium_ingot x8 =&5Draconium | Smelted.
        draconium_core x4 | Diamond, gold and Draconium.
        crafting_core !big | In the middle of a fusion.
        basic_crafting_injector x4 | Around it, facing in. One thing on each, and power.
        wyvern_core x2 !big | A Nether Star goes in.
        wyvern_crafting_injector x4 | For the next tier.
        dragon_heart !big | The dragon leaves one, each time.
        awakened_draconium_ingot x4 !big | A fusion of the heart, cores and blocks of Draconium.
        awakened_core | The next core.
        awakened_crafting_injector x4 | For the tier above.
        any small_chaos_frag medium_chaos_frag large_chaos_frag chaos_shard @chaos_shard !big =Chaos | A guardian waits very far out in the End. He is the hardest fight in the mod.
        chaotic_core !big | The last one.
        chaotic_crafting_injector x4 | For what comes after."""),
    ('left', 'wyvern_core', 500, [('draconicevolution:item_draconium_energy', 1)], """
        module_core x4 =&5Gear and modules | A blank for modules.
        any wyvern_{sword,pickaxe,axe,shovel,hoe,bow} @wyvern_pickaxe =Wyvern tools | They run on power, and take modules in a grid.
        wyvern_chestpiece !big | A shield around you.
        wyvern_capacitor | Carries power for all of it.
        """ + mods('draconium') + """ =First modules | Damage, speed, reach, power or a higher jump.
        """ + mods('wyvern') + """ =Wyvern modules | Better.
        any item_wyvern_shield_capacity item_wyvern_shield_control item_wyvern_shield_recovery @item_wyvern_shield_control =Shield modules | One controls it, one makes it larger, one brings it back sooner.
        item_wyvern_flight !big | Fly.
        item_wyvern_undying | It wakes you up when you should be dead.
        any draconic_{sword,pickaxe,axe,shovel,hoe,bow,staff} @draconic_staff !big =Draconic tools | The staff is all of them in one.
        draconic_chestpiece !big | A larger grid.
        draconic_capacitor | More power.
        """ + mods('draconic') + """ =Draconic modules | Better again.
        any chaotic_{sword,pickaxe,axe,shovel,hoe,bow,staff} @chaotic_staff !big =Chaotic tools | There is nothing above this.
        chaotic_chestpiece !big | Nor this.
        chaotic_capacitor | Nor this.
        """ + mods('chaotic') + """ =Chaotic modules | Nor these."""),
    ('right', 'draconium_core', 500, [('draconicevolution:draconium_ingot', 16)], """
        energy_core !big =&5Power | A ball of power. From a few blocks to a small moon.
        energy_core_stabilizer x4 | Four around it.
        energy_pylon | Glass on top, and power goes in or out.
        particle_generator | For the great ones, four of these and more.
        crystal_binder <^ | Links crystals.
        any basic_relay_crystal basic_io_crystal basic_wireless_crystal @basic_io_crystal =Crystals | Power through the air.
        any wyvern_relay_crystal wyvern_io_crystal wyvern_wireless_crystal @wyvern_io_crystal =Wyvern crystals | More of it.
        any draconic_relay_crystal draconic_io_crystal draconic_wireless_crystal @draconic_io_crystal =Draconic crystals | Most of it.
        flux_gate x2 <^ | Lets through exactly as much as you say.
        reactor_prt_stab_frame | For the next one.
        reactor_stabilizer x4 !big | Four around the core.
        reactor_injector | One below.
        reactor_core !big | More power than anything, and a crater when you look away. Build it far from home."""),
    ('left', 'draconium_ingot', 100, [('draconicevolution:draconium_dust', 16)], """
        dislocator =&5Useful things | Takes you back to one place.
        advanced_dislocator !big | To many.
        any player_dislocator_unbound p2p_dislocator_unbound @p2p_dislocator_unbound =Bound dislocators | To a person, or in pairs.
        dislocator_pedestal | On a stand, for all.
        dislocator_receptacle !big | In a frame, as a gate.
        magnet <^ | Pulls things to you.
        advanced_magnet | From far away.
        draconium_chest | Large, and it smelts.
        grinder !big | Kills what stands before it.
        disenchanter | Takes an enchantment off, onto a book.
        celestial_manipulator !big | Sun or rain, as you wish.
        entity_detector | Who goes there?
        rain_sensor | Is it raining?
        potentiometer | A redstone dial.
        fluid_gate | For liquids.
        infused_obsidian | For its portals.
        energy_transfuser | Fills things."""),
])
ALL = [TWI, AET, UND, DEE, STA, BUM, CAT, ICE, ADA, AUR, HOS, DRA]
