"""Chapters about the magic mods. How a line is read stands in mod_quests.py. (mod, title, icon, first quest, parts)"""
ARS = ('ars_nouveau', '&dArs Nouveau', 'ars_nouveau:archmage_spell_book', 'novice_spell_book =&dArs Nouveau | Write your own spells: a form, then an effect, then as much more as you like. Press C to open the book.', [
    ('right', None, 50, [('ars_nouveau:source_gem', 8)], """
        worn_notebook =&dSource | The whole mod in one tattered book.
        imbuement_chamber !big | Fills lapis or amethyst with Source. It needs nothing but time.
        source_gem x8 | The first of what it makes.
        source_jar x2 | Source, in a jar. Everything within a few blocks drinks from it.
        agronomic_sourcelink | Gives Source as crops grow around it.
        vitalic_sourcelink | Gives it when animals are born, or things die.
        volcanic_sourcelink | Burns fuel, best of all archwood.
        mycelial_sourcelink | Eats food.
        alchemical_sourcelink | Drinks potions.
        relay x2 !big | Sends Source on. Set the way with a Dominion Wand.
        relay_splitter | To many places at once.
        relay_warp | To a far one.
        relay_collector | Gathers potions and more.
        relay_deposit | And puts it down.
        dominion_wand | Links jars, relays and creatures."""),
    ('left', 'source_gem', 100, [('ars_nouveau:magebloom_fiber', 8)], """
        arcane_core =&dThe Apparatus | The heart of it.
        enchanting_apparatus !big | On top of the core.
        arcane_pedestal x8 | Up to eight around it, one thing on each.
        magebloom_crop | The first thing to make there.
        magebloom_fiber x8 | Soft thread for robes.
        any {air,earth,fire,water}_essence @fire_essence =Four essences | Air, earth, fire and water.
        any {abjuration,conjuration,manipulation}_essence @conjuration_essence =Three more | For shields, for calling, for moving.
        blank_parchment x4 | For scrolls.
        scribes_table !big | Learn new glyphs here, for levels and a few things. It also writes a spell on a scroll.
        spell_parchment | A spell on paper.
        apprentice_spell_book !big | The second tier of glyphs.
        archmage_spell_book !big | The third. It wants a Nether Star and more."""),
    ('right', 'magebloom_fiber', 100, [('ars_nouveau:blank_thread', 4)], """
        arcanist_hood =&dWhat a mage wears | Light, medium or heavy. Each piece has slots for threads.
        any sorcerer_{hood,robes,leggings,boots} @sorcerer_robes =Sorcerer | Light, and full of magic.
        any arcanist_{robes,leggings,boots} @arcanist_robes =Arcanist | In the middle.
        any battlemage_{hood,robes,leggings,boots} @battlemage_robes =Battlemage | Heavy.
        alteration_table !big | Sews threads into armour.
        blank_thread x4 | An empty thread.
        any thread_{starbuncle,whirlisprig,wixie,drygmy,amethyst_golem,magic_capacity,spellpower,repairing,undying,warding,feather,gliding,heights,high_step,chilling,kindling,immolation,life_drain,depths} @thread_magic_capacity =Threads | Each does something of its own. There are nineteen.
        ring_of_potential <^ | An empty ring.
        ring_of_lesser_discount | Spells cost less.
        ring_of_greater_discount | Less still.
        amulet_of_mana_boost | More mana.
        amulet_of_mana_regen | It comes back sooner.
        belt_of_levitation | Fall slowly.
        belt_of_unstable_gifts | A new surprise each time.
        jump_ring | Up you go.
        alchemists_crown | Throws a potion when you want one."""),
    ('left', 'enchanting_apparatus', 100, [('ars_nouveau:sourceberry_bush', 8)], """
        ritual_brazier !big =&dRituals | Lay a tablet in it, and light it.
        any ritual_{sunrise,moonfall,cloudshaping,overgrowth,harvest,binding,burrowing,challenge,disintegration,fertility,gravity,containment,restoration,scrying,warping,wilden_summon,flight,awakening,animal_summon} @ritual_awakening =Tablets | Dig, grow, fly, change the weather. Archwood and an essence make most of them.
        brazier_relay | Lets a ritual reach another place.
        ritual_flight | Fly, as long as it burns.
        ritual_warping | Everyone near goes to where a scroll points.
        ritual_awakening | Wakes a tree, or a cluster of amethyst.
        ritual_wilden_summon !big | Calls what no one should call. The Chimera drops what the third book needs.
        ritual_scrying | See ores through stone."""),
    ('right', 'conjuration_essence_any', 100, [('ars_nouveau:source_gem', 16)], """
        starbuncle_charm !big =&dFriends | Give a wild one a gold nugget. It carries your things from chest to chest.
        whirlisprig_charm | Loves a garden, and gives flowers and seeds for it.
        drygmy_charm !big | Takes what animals drop, and hurts none of them.
        wixie_charm | Brews potions, and crafts what is missing.
        amethyst_golem_charm | Tends amethyst.
        bookwyrm_charm | Lives in the lectern and brings what you ask.
        alakarkinos_charm | A crab that finds old things in sand.
        starbuncle_shades | For the cool ones.
        wixie_hat | For the rest.
        storage_lectern <^ !big | A store. Link chests to it, and see them all in one window.
        repository | Fill its shelves.
        repository_controller | Finds what is on them.
        allow_scroll | Only these.
        deny_scroll | Not these.
        mimic_scroll | Only what is in that chest."""),
    ('left', 'enchanting_apparatus', 100, [('ars_nouveau:warp_scroll', 2)], """
        basic_spell_turret =&dSpells without a mage | Casts by redstone.
        spell_turret | Uses less.
        timer_spell_turret | Again and again.
        rotating_spell_turret | Points where you like.
        spell_prism | Bends a flying spell.
        spell_sensor | Notices a spell.
        warp_scroll <^ !big | Remembers a place. Throw one into a portal frame full of Source, and it opens.
        stable_warp_scroll | Does not burn up.
        scryers_oculus | Look somewhere else.
        scryers_crystal | Through this one.
        potion_jar <^ | Potions, by the bucket.
        potion_melder !big | Two potions into one.
        potion_diffuser | Fills a room with it.
        potion_flask | Eight sips.
        splash_flask_cannon | Throws them.
        planarium | A small world on a table, with your real one in it."""),
    ('right', 'enchanting_apparatus', 100, [('ars_nouveau:source_gem', 16)], """
        enchanters_sword =&dTools | Write a spell on it, and it casts on every hit.
        enchanters_shield | Mends itself, and gives you mana when you block.
        enchanters_gauntlet | Casts where you touch.
        enchanters_eye | Casts where you look.
        enchanters_mirror | Casts on you, for less.
        enchanters_fishing_rod | Pulls more than fish.
        spell_bow !big | Shoots spells.
        spell_crossbow | Three at a time.
        any {amplify,pierce,split}_arrow @split_arrow x4 =Arrows | Stronger, deeper or more of them.
        wand | A spell that needs no book.
        shapers_focus !big | Blocks from a spell carry it on.
        summon_focus | What you call is stronger, and casts too.
        void_jar | Eats what you do not want, and gives mana for it.
        jar_of_light | Carry the sun.
        runic_chalk | Draw a rune. Whoever steps on it gets the spell.
        experience_gem x4 | A level in your pocket.
        source_berry_pie | For lunch."""),
])
IRON = ('irons_spellbooks', "&5Iron's Spells", 'irons_spellbooks:netherite_spell_book', "inscription_table =&5Iron's Spells 'n Spellbooks | Find scrolls, or write them, and bind them to a book. Nine schools of magic, and no two mages are the same.", [
    ('right', None, 50, [('irons_spellbooks:arcane_essence', 8)], """
        arcane_essence x8 =&5Books | Dropped by mages, and found in their towers.
        any copper_spell_book iron_spell_book @iron_spell_book =First book | Five spells or so. Wear it, and hold V to choose one.
        gold_spell_book | More room.
        diamond_spell_book !big | More again.
        any netherite_spell_book dragonskin_spell_book @netherite_spell_book !big =A great book | From very old things.
        any {druidic,ice,villager,rotten,blaze,cursed_doll}_spell_book @druidic_spell_book =A book with a will | Each makes one school of magic stronger."""),
    ('left', None, 100, [('irons_spellbooks:common_ink', 4)], """
        scroll_forge =&5Scrolls | Ink, paper and a focus become a spell. The better the ink, the better the spell.
        common_ink x2 | A spell of the lowest kind.
        uncommon_ink x2 | Better.
        rare_ink | Better.
        epic_ink | Better.
        legendary_ink !big | The best there is.
        scroll | Read it once, or bind it to your book.
        alchemist_cauldron !big | Boils ink out of old scrolls, and brews with it.
        any blood_vial ice_venom_vial @blood_vial =From living things | Blood from one, venom from another.
        any {oakskin,invisibility,evasion}_elixir @oakskin_elixir =Elixirs | Tough, unseen or quick.
        any greater_{oakskin,invisibility,evasion}_elixir greater_healing_potion @greater_oakskin_elixir !big =Greater elixirs | They last, or do more."""),
    ('right', 'arcane_essence', 100, [('irons_spellbooks:arcane_ingot', 2)], """
        arcane_ingot x2 =&5The anvil | Copper soaked in essence.
        arcane_anvil !big | Raises scrolls, puts spells into swords, and uses upgrade orbs.
        blank_rune | Stone that will hold a sign.
        any {fire,ice,lightning,holy,blood,evocation,ender,nature,arcane,cooldown,protection}_rune @fire_rune =Runes | One for each school, and some more.
        upgrade_orb !big | Empty.
        any {fire,ice,lightning,holy,blood,evocation,ender,nature,mana,cooldown,protection}_upgrade_orb @fire_upgrade_orb =Filled orbs | Put up to three on one piece.
        shriving_stone | Takes all of it off again.
        lesser_spell_slot_upgrade | Room for one more spell."""),
    ('left', 'arcane_essence', 100, [('irons_spellbooks:magic_cloth', 4)], """
        magic_cloth x4 =&5Robes | Wool and essence.
        any wizard_{helmet,chestplate,leggings,boots} wandering_magician_{helmet,chestplate,leggings,boots} @wizard_chestplate =A first robe | More mana.
        any pyromancer_{helmet,chestplate,leggings,boots} @pyromancer_chestplate =Fire | For fire spells.
        any cryomancer_{helmet,chestplate,leggings,boots} @cryomancer_chestplate =Ice | For ice.
        any electromancer_{helmet,chestplate,leggings,boots} @electromancer_chestplate =Lightning | For lightning.
        any priest_{helmet,chestplate,leggings,boots} @priest_chestplate =Holy | For holy spells.
        any cultist_{helmet,chestplate,leggings,boots} @cultist_chestplate =Blood | For blood.
        any archevoker_{helmet,chestplate,leggings,boots} @archevoker_chestplate =Evocation | For calling and force.
        any shadowwalker_{helmet,chestplate,leggings,boots} @shadowwalker_chestplate =Ender | For stepping through space.
        any plagued_{helmet,chestplate,leggings,boots} @plagued_chestplate =Nature | For poison and roots.
        any netherite_mage_{helmet,chestplate,leggings,boots} @netherite_mage_chestplate !big =Battlemage | Netherite, and magic with it."""),
    ('right', 'arcane_ingot', 100, [('irons_spellbooks:mithril_scrap', 2)], """
        any irons_spellbooks:raw_mithril mithril_scrap @mithril_scrap =&5Mithril | A rare ore, deep down.
        mithril_ingot | Light and hard.
        weapon_parts | Handle, guard and all.
        any spellbreaker amethyst_rapier boreal_blade twilight_gale legionnaire_flamberge hellrazor @spellbreaker !big =Blades | Each comes with a spell in it.
        any {graybeard,ice,pyrium,blood}_staff artificer_cane @graybeard_staff =Staffs | Hold one, and your spells are stronger.
        mana_ring | More mana.
        cooldown_ring | Spells are ready sooner.
        cast_time_ring | They go off sooner.
        any {fireward,frostward,poisonward,emerald_stoneplate,expulsion,visibility}_ring @fireward_ring =More rings | Against fire, frost or poison, and others.
        any heavy_chain_necklace concentration_amulet amethyst_resonance_charm @concentration_amulet =Around the neck | One lets no hit break your spell.
        any conjurers_talisman greater_conjurers_talisman @conjurers_talisman =Talisman | What you call is stronger."""),
    ('left', 'scroll_forge', 250, [('irons_spellbooks:arcane_essence', 32)], """
        wayward_compass =&5Into the dark | Points to the catacombs of a dead king.
        portal_frame x2 | Two frames, and you walk from one to the other.
        pedestal | For show, and for some rituals.
        firefly_jar | A warm small light.
        eldritch_manuscript !big | Old, and not meant for you. It teaches a spell nobody else knows."""),
])
OCC = ('occultism', '&5Occultism', 'occultism:book_of_binding_empty', 'any occultism:dictionary_of_spirits @dictionary_of_spirits =&5Occultism | Call spirits, and give them work. This book tells you how, step by step: a chalk circle, a few bowls, and the right name.', [
    ('right', None, 50, [('occultism:datura_seeds', 4)], """
        datura_seeds x2 =&5The other side | Break grass for them. Eat the fruit, and you see what others do not.
        spirit_torch | Light it, and drop things in the fire it leaves.
        otherworld_log x8 =Otherworld wood | Oaks that are not oaks, under the Third Eye.
        otherstone x8 | Andesite in spirit fire.
        spirit_attuned_gem x2 | A diamond in spirit fire.
        otherworld_ashes | What burns down to white.
        purified_ink | Black dye in spirit fire.
        awakened_feather | A feather in spirit fire.
        taboo_book !big | A book in spirit fire.
        butcher_knife | For tallow.
        tallow x4 | For candles.
        large_candle x4 =Candles | Around every circle."""),
    ('left', None, 100, [('occultism:chalk_white', 1)], """
        chalk_white_impure =&5Circles | Clean it in spirit fire.
        chalk_white | Draws the lines.
        chalk_gold | For the stronger marks.
        chalk_purple | Next.
        chalk_red !big | It takes the essence of an Afrit.
        any chalk_{black,blue,brown,cyan,gray,green,light_blue,light_gray,lime,magenta,orange,pink} @chalk_green =More colours | Each stands for something.
        brush | Wipes it all away.
        sacrificial_bowl x4 | Lay what they want in these.
        golden_sacrificial_bowl !big | In the middle. Use the book on it to begin.
        divination_rod | Finds ore of the Otherworld.
        lenses | Cut glass.
        infused_lenses | With a spirit in it.
        otherworld_goggles !big | See the Otherworld all the time."""),
    ('right', 'taboo_book', 100, [('occultism:book_of_binding_empty', 1)], """
        book_of_binding_empty =&5Names | A book without a name in it.
        book_of_binding_foliot | The smallest of them.
        book_of_binding_bound_foliot | Craft it once more with ink, and it has a name.
        book_of_binding_djinni | Cleverer.
        book_of_binding_bound_djinni | With a name.
        book_of_binding_afrit !big | Fire and pride.
        book_of_binding_marid !big | The strongest. Be polite.
        any book_of_calling_foliot_{lumberjack,cleaner,farmer,transport_items} @book_of_calling_foliot_lumberjack =Helpers | Fells trees, cleans up, farms or carries.
        book_of_calling_djinni_manage_machine | Runs a machine for you.
        soul_gem !big | Carries a creature.
        fragile_soul_gem | Carries one, once.
        familiar_ring | Your familiar comes along, and helps.
        trinity_gem | Three in one."""),
    ('left', 'book_of_binding_bound_foliot', 250, [('occultism:iesnium_ingot', 2)], """
        miner_foliot_unspecialized !big =&5Digging elsewhere | A spirit in a lamp. He digs where you are not.
        dimensional_mineshaft | He needs a door.
        miner_djinni_ores | Brings only ore.
        miner_afrit_deeps | Brings ore from deep down.
        miner_marid_master !big | Brings the rarest.
        miner_ancient_eldritch | Do not ask what he is.
        magic_lamp_empty <^ | The lamp.
        iesnium_ingot x4 | A metal only spirits find.
        iesnium_pickaxe !big | Digs what other tools cannot.
        infused_pickaxe | The first to reach the Otherworld's ore.
        iesnium_anvil | It does not break.
        spirit_grindstone | A finer mill."""),
    ('right', 'book_of_binding_bound_djinni', 250, [('occultism:storage_remote', 1)], """
        dimensional_matrix !big =&5A store beyond | A crystal with a room in it.
        storage_controller_base | The foot.
        storage_controller | All your things, in one window.
        storage_stabilizer_tier1 | More room. Set it so that it looks at the matrix.
        storage_stabilizer_tier2 | More.
        storage_stabilizer_tier3 | More.
        storage_stabilizer_tier4 !big | The most, for a long time.
        storage_stabilizer_tier5 | More still.
        storage_controller_stabilized | All in one block.
        stable_wormhole | A window to it, on a wall somewhere else.
        storage_remote !big | A window to it, in your hand.
        satchel <^ | Far larger than it looks.
        ender_satchel | Shows your Ender Chest.
        any ritual_satchel_t1 ritual_satchel_t2 @ritual_satchel_t1 =Circle in a bag | Draws the whole circle for you."""),
    ('left', 'golden_sacrificial_bowl', 250, [('occultism:tallow', 16)], """
        any otherstone_tablet knowledge_tablet @knowledge_tablet =&5Strange tools | Keeps what you know.
        true_sight_staff | See what hides.
        vitality_compass | Points to the living.
        research_fragment_dust | Pieces of what someone knew.
        witherite_dust | Ground wither.
        dragonyst_dust | Ground dragon.
        dimensional_battlefield | They fight there, and you get what falls.
        dimensional_extractor !big | Pulls things out of nowhere.
        entity_wormhole | For creatures.
        chalk_rainbow | All colours.
        chalk_void !big | No colour at all.
        celestial_chalice | From above.
        eldritch_chalice | From below."""),
])
TOOL = '{sword,pickaxe,shovel,axe,hoe,bow,crossbow,shears,fishing_rod,sickle,scythe}'; SUIT = '{helmet,chestplate,leggings,boots}'
def essence(k, look, text, farm, tool): return f"""
        {k}_essence x16{look} | {text}
        {k}_farmland x4 | {farm}
        {k}_growth_accelerator x2 | Under the field. The better it is, the deeper it works.
        any {k}_{TOOL} @{k}_pickaxe =Tools of {k.title()} | {tool}
        any {k}_{SUIT} @{k}_chestplate =Armour of {k.title()} | Each tier has more room for augments.
        {k}_watering_can | Waters more at once."""
MYS = ('mysticalagriculture', '&6Mystical Agriculture', 'mysticalagriculture:master_infusion_crystal', 'any #c:gems/prosperity prosperity_shard @prosperity_shard x8 =&6Mystical Agriculture | Grow metal, monsters and stars in a field. It begins with two ores, and ends with never needing an ore again.', [
    ('right', None, 50, [('mysticalagriculture:inferium_essence', 32)], essence('inferium', ' =&6Inferium', 'From its ore, and from monsters now and then.', 'Better soil gives more.', 'Better than iron.').strip('\n') + """
        inferium_seeds | Essence, from a field.
        any mysticalagriculture:fertilized_essence mystical_fertilizer @mystical_fertilizer =Fertiliser | Makes any plant ripe at once.
        infusion_crystal !big | Four lower essences and this make one higher. It wears out.
        master_infusion_crystal !big | This one never does."""),
    ('left', 'infusion_crystal', 100, [('mysticalagriculture:prudentium_essence', 16)], essence('prudentium', ' =&6Prudentium', 'Four Inferium.', 'Better.', 'Better than diamond.').strip('\n')),
    ('right', 'prudentium_essence', 250, [('mysticalagriculture:tertium_essence', 16)], essence('tertium', ' =&6Tertium', 'Four Prudentium.', 'Better.', 'Better again.').strip('\n')),
    ('left', 'tertium_essence', 500, [('mysticalagriculture:imperium_essence', 16)], essence('imperium', ' =&6Imperium', 'Four Tertium.', 'Better.', 'Better than netherite.').strip('\n')),
    ('right', 'imperium_essence', 1000, [('mysticalagriculture:supremium_essence', 16)], essence('supremium', ' !big =&6Supremium', 'Four Imperium.', 'The best soil there is.', 'Nearly the best there is.').strip('\n')),
    ('left', None, 100, [('mysticalagriculture:prosperity_seed_base', 4)], """
        prosperity_seed_base =&6Seeds | A seed that could be anything.
        infusion_altar !big | In the middle.
        infusion_pedestal x8 | Eight around it. Metal and essence on them, the seed in the middle.
        any {iron,coal,copper,gold,redstone,lapis_lazuli,nether_quartz,nether,dirt,stone,wood,water,fire}_seeds @iron_seeds !big =The first of them | Iron, coal, wood, stone: whichever you need most.
        any {diamond,emerald}_seeds @diamond_seeds =Gems on a stalk | For Imperium and up.
        any netherite_seeds @netherite_seeds !big =Netherite on a stalk | You need not go down there again.
        any {air,earth,water,fire,nature,dye,nether,coral,honey,prismarine,end}_agglomeratio @nature_agglomeratio x4 =Agglomeratio | A lump of many things, for the simple seeds.
        seed_reprocessor <^ | Turns spare seeds back to essence.
        harvester !big | Reaps the field."""),
    ('right', 'prosperity_seed_base', 100, [('mysticalagriculture:soulium_dust', 16)], """
        soulstone x8 =&6Souls | Lies in soul sand valleys.
        soulium_dust x4 | From its ore, down there.
        soulium_dagger !big | Kill with it, and a Soul Jar fills.
        soul_jar x2 | One kind of soul in each.
        soul_extractor | Gets souls out of what monsters drop.
        soulium_seed_base | For seeds of monsters.
        any {zombie,skeleton,creeper,spider,cow,pig,chicken,sheep,squid,fish,slime,rabbit,turtle}_seeds @zombie_seeds =Beasts on a stalk | Grow what they drop.
        any {blaze,ghast,enderman,wither_skeleton}_seeds @enderman_seeds !big =Worse things on a stalk | Pearls, rods, tears and skulls.
        soulium_spawner | Makes them out of essence.
        experience_capsule | Carries levels.
        blank_skull | It could be anyone's."""),
    ('left', 'supremium_essence', 1000, [('mysticalagriculture:supremium_essence', 16)], """
        essence_vessel x4 =&6Awakened | Holds the four elements for the altar.
        awakening_altar | A greater altar.
        awakening_pedestal x4 | Four, and four vessels between them.
        awakened_supremium_essence x4 !big | It woke up.
        awakened_supremium_growth_accelerator | The strongest.
        any awakened_supremium_{helmet,chestplate,leggings,boots} @awakened_supremium_chestplate !big =Awakened armour | Wear all four."""),
    ('right', 'inferium_essence', 100, [('mysticalagriculture:unattuned_augment', 2)], """
        tinkering_table =&6Machines and augments | Puts augments into tools and armour.
        unattuned_augment | It does nothing yet.
        any {speed_i,jump_boost_i,night_vision,flight,step_assist,absorption_i,health_boost_i,mining_aoe_i,attack_aoe_i,no_fall_damage,water_breathing}_augment @flight_augment !big =Augments | Speed, sight, more hearts, larger holes. One lets you fly.
        machine_frame <^ | For the machines of this mod.
        furnace | Faster with every upgrade.
        upgrade_base | For the five below.
        any {inferium,prudentium,tertium,imperium,supremium}_upgrade @tertium_upgrade =Upgrades | A higher one does it all better.
        enchanter !big | Enchants with essence, and you choose.
        watering_can <^ | Things grow while you walk around with it."""),
])
FOR = ('forbidden_arcanus', '&eForbidden & Arcanus', 'forbidden_arcanus:eternal_stella', 'arcane_crystal x4 =&eForbidden & Arcanus | An ore that glows, a gold that thinks, and a forge that listens. Much in later chapters needs what is made here.', [
    ('right', None, 100, [('forbidden_arcanus:arcane_crystal_dust', 8)], """
        arcane_crystal_dust x8 =&eDust and gold | Crush a crystal.
        mundabitur_dust x4 !big | Use it on things to change them. It turns a blast furnace into a Clibano, and lights the forge.
        deorum_ingot x4 !big | Gold, crystal dust and coal.
        darkstone x16 | Black stone from deep below.
        polished_darkstone x8 | Smooth.
        arcane_polished_darkstone x8 | With a line of gold.
        darkstone_pedestal x4 | One thing on each, for the forge.
        magic_wand | Points at things.
        rune x4 | From its ore, near the bottom of the world.
        arcane_bone_meal | Grows even what does not want to.
        wax | Honey and slime. It protects.
        test_tube | For blood.
        utrem_jar | Holds a liquid, on a shelf."""),
    ('left', 'darkstone', 250, [('forbidden_arcanus:obsidiansteel_ingot', 2)], """
        clibano_core !big =&eThe Clibano | A furnace three by three by three. It melts two things at once.
        obsidiansteel_ingot x4 | Metal and obsidian, melted together in a Clibano.
        any soul corrupt_soul enchanted_soul @soul x4 =Souls | Shake them out of soul sand. A Clibano burns hotter with them.
        soul_extractor | Takes them out of the sand.
        dark_nether_star !big | A star that swallows light.
        stellarite_piece | From a very rare ore.
        dark_matter | Wood that burned wrong.
        corrupti_dust | It spoils things.
        any iron_blacksmith_gavel golden_blacksmith_gavel diamond_blacksmith_gavel netherite_blacksmith_gavel @diamond_blacksmith_gavel =Gavels | Works a block of stone into what is inside."""),
    ('right', 'mundabitur_dust', 500, [('forbidden_arcanus:aureal_bottle', 2)], """
        hephaestus_forge_tier_1 =&eThe forge | A smithing table on a circle of darkstone, touched with the dust. It takes aureal, souls, blood and levels.
        aureal_bottle | A sip of light.
        spectral_eye_amulet | See in the dark.
        quantum_core | It is and it is not.
        quantum_injector | For the next ones.
        quantum_catcher !big | Catches any creature.
        boss_catcher | Even those.
        eternal_stella !big | Set it on a tool with a smithing template, and it never breaks again.
        any {sea,whirlwind,smelter,terrastomp}_prism @smelter_prism =Prisms | Each puts a power into a tool.
        apply_modifier_smithing_template | What you need to do so.
        soul_binding_crystal | It stays with you when you die.
        ferrognetic_mixture | It pulls."""),
    ('left', 'deorum_ingot', 500, [('forbidden_arcanus:arcane_crystal', 8)], """
        any draco_arcanus_{helmet,chestplate,leggings,boots} @draco_arcanus_chestplate !big =&eDragons | Armour of golden scales.
        dragon_scale | The dragon drops them.
        silver_dragon_scale | With crystal dust.
        golden_dragon_scale | With Deorum.
        aquatic_dragon_scale | With prismarine.
        any draco_arcanus_{sword,pickaxe,axe,shovel,hoe,scepter,staff} @draco_arcanus_sword =Dragon arms | A blade, a tool or a staff.
        any draco_arcanus_arrow boom_arrow @boom_arrow x8 =Arrows | One breathes, one bangs.
        any obsidian_skull eternal_obsidian_skull @obsidian_skull !big =Obsidian Skull | Fire does not touch you.
        bat_soup | Someone had to try."""),
])
EVIL = ('evilcraft', '&4EvilCraft', 'evilcraft:dark_power_gem', 'dark_gem x4 =&4EvilCraft | From a dark ore deep down. All of this runs on blood. Not yours, if you are careful.', [
    ('right', None, 50, [('evilcraft:dark_gem', 4)], """
        origins_of_darkness =&4Blood | The book of the mod. It wants to be read.
        blood_extractor !big | Fills when you kill something, or when you let it bite you.
        dark_spike | For the next one.
        spiked_plate | Monsters walk on it, and bleed.
        sanguinary_pedestal_0 | Drinks up the blood on the floor.
        sanguinary_pedestal_1 | Drinks more of it.
        dark_tank | Holds blood, or anything. The more tanks you craft into one, the larger it is.
        hardened_blood | It dries when it does not rain.
        hardened_blood_shard x4 | Flint and steel on it.
        blood_infusion_core | The heart of a machine.
        blood_infuser !big | Soaks things in blood.
        blood_chest | Mends your tools with blood.
        colossal_blood_chest !big | A very large one.
        entangled_chalice | Two cups with the same blood in them."""),
    ('left', 'blood_infuser', 100, [('evilcraft:dark_power_gem', 2)], """
        dark_power_gem x2 =&4Dark power | A Dark Gem, soaked.
        undead_sapling =Undead tree | It grows by itself, and is not pleased.
        blood_orb_empty | An orb, empty.
        blood_orb_filled | An orb, full.
        bowl_of_promises_empty | A bowl.
        any bowl_of_promises_tier{0,1,2,3} @bowl_of_promises_tier1 =Bowls | Soaked over and over.
        any promise_tier_{1,2,3} promise_speed_0 promise_efficiency_0 @promise_tier_1 !big =Promises | Upgrades: larger, faster, thriftier.
        any promise_acceptor_{iron,gold,diamond} @promise_acceptor_gold =Acceptors | More room for them.
        blook | A blook.
        blood_waxed_coal | Burns long.
        blood_potash | Feeds plants, somehow.
        purifier <^ | Takes a curse, or an enchantment, off a thing.
        exalted_crafter !big | A workshop and a chest in your hand.
        exalted_crafter_empowered | With the chest of the End."""),
    ('right', 'dark_power_gem', 250, [('evilcraft:garmonbozia', 1)], """
        weather_container =&4Storm and spirits | Carries weather.
        any environmental_accumulator sanguinary_environmental_accumulator @sanguinary_environmental_accumulator !big =The Accumulator | An old altar takes the weather. With blood you make your own.
        biome_extract | A land in a bottle.
        lightning_grenade | Throw it.
        lightning_bomb | Run.
        inverted_potentia | Power, turned inside out.
        inverted_potentia_empowered | With a storm in it.
        mace_of_distortion | Pushes everything away.
        garmonbozia !big | Pain and sorrow.
        mace_of_destruction | Worse.
        vengeance_ring <^ | Spirits come for you. You wanted that.
        vengeance_focus | Holds a spirit still.
        box_of_eternal_closure !big | And locks it up.
        spirit_furnace | Cooks it, and out falls what it once dropped.
        spirit_reanimator | Turns it back to life.
        vengeance_pickaxe | Digs well. They hear it."""),
    ('left', 'dark_power_gem', 100, [('evilcraft:blood_orb_filled', 1)], """
        broom_part =&4For yourself | Sticks and brushes, of many things.
        broom !big | Fly on blood. What it is made of matters.
        blood_pearl_of_teleportation | A pearl that comes back, and costs no health.
        kineticator | Pulls things to you.
        kineticator_repelling | Pushes them away.
        invigorating_pendant | Heals you, for blood.
        primed_pendant | Gives you a potion, as long as it lasts.
        effortless_ring | Run, jump and climb.
        necromancer_staff | They fight for you now.
        sceptre_of_thunder | Rain, and more.
        vein_sword !big | Takes much more from what it kills.
        spikey_claws | Cut yourself, if you must.
        darkened_apple | Not for you. Feed it to something else.
        eternal_water | Water without an end."""),
])
THE = ('theurgy', '&6Theurgy', 'theurgy:mercury_crystal', 'minecraft:copper_ingot x8 =&6Theurgy | Every thing is sulfur, salt and mercury. Take them apart, and put them together as something else.', [
    ('right', None, 50, [('theurgy:mercury_shard', 8)], """
        divination_rod_t1 =&6Finding | Use it on an ore, and it shows you more of that kind.
        divination_rod_t2 | For harder ones.
        divination_rod_t3 | For diamonds and such.
        divination_rod_t4 !big | For all of them.
        any sulfur_attuned_divination_rod_{abundant,common,rare,precious} amethyst_divination_rod @sulfur_attuned_divination_rod_rare =Tuned rods | Finds a kind you do not have, from its sulfur."""),
    ('left', None, 100, [('minecraft:coal_block', 4)], """
        pyromantic_brazier x3 =&6The three parts | Fire below. Each of the next sits on one.
        calcination_oven !big | Burns a thing down to its salt.
        liquefaction_cauldron !big | Boils it down to its sulfur.
        distiller !big | Drives off the mercury.
        sal_ammoniac_tank | For the liquid that dissolves.
        sal_ammoniac_accumulator | Makes it out of water and crystal.
        sal_ammoniac_crystal x4 | It speeds that up.
        mercury_shard x8 | Out of any stone.
        incubator | And together again.
        incubator_mercury_vessel | One beside it.
        incubator_salt_vessel | Two beside it.
        incubator_sulfur_vessel !big | Three. One sulfur makes one ingot, and ore gives more sulfur than ingots."""),
    ('right', 'incubator', 250, [('theurgy:mercury_crystal', 4)], """
        fermentation_vat =&6One into another | Turns sulfur to niter.
        fermentation_starter | It goes faster with this.
        digestion_vat | Turns niter to another sulfur.
        purified_gold x2 | For that.
        reformation_source_pedestal =Reformation | Where the first thing lies.
        reformation_target_pedestal | What it shall be.
        reformation_result_pedestal !big | And there it is. Iron to copper, or better.
        sulfuric_flux_emitter | Gives mercury power to the three of them.
        mercury_catalyst <^ | Mercury becomes flux.
        caloric_flux_emitter !big | And flux becomes heat. No more coal.
        mercury_crystal x2 | Nine shards."""),
    ('left', 'incubator', 100, [('theurgy:copper_wire', 16)], """
        mercurial_wand =&6By itself | Sets inserters and extractors.
        copper_wire x8 | Between them.
        logistics_connector_node x2 | Where wires meet.
        logistics_item_extractor | Out of here.
        logistics_item_inserter | Into there.
        logistics_fluid_extractor | The same, for liquids.
        logistics_fluid_inserter | And in again.
        list_filter | Only these.
        attribute_filter !big | Only such."""),
])
NAT = ('naturesaura', "&2Nature's Aura", 'naturesaura:token_joy', "gold_fiber x4 =&2Nature's Aura | The land has a breath of its own. You can use it, but give some back, or it will turn grey.", [
    ('right', None, 50, [('naturesaura:gold_fiber', 8)], """
        any ancient_log ancient_sapling @ancient_sapling =&2Aura | Put fibre on the leaves of a tree, and it turns gold and old.
        gold_leaf x4 | Pick the leaves when they shine.
        gold_powder x8 | Ground. Draw with it on the floor.
        wood_stand x8 | Eight of them, around a sapling. When it grows, the ritual is done.
        nature_altar !big | The first ritual makes it. Build gold bricks and wood around it.
        infused_iron x4 | Iron, on the altar.
        infused_stone x8 | Stone, on the altar.
        eye !big | Shows how much aura is here. Carry it with you.
        eye_improved | Shows much more.
        bottle_two_the_rebottling | Bottles the air. Every dimension has its own.
        aura_cache | Carries aura, and mends what you hold.
        aura_trove | Carries far more.
        range_visualizer | Shows how far a block reaches.
        aura_detector | Gives a signal."""),
    ('left', 'nature_altar', 100, [('naturesaura:token_joy', 1)], """
        flower_generator =&2Giving back | Eats flowers, gives aura. Bring many kinds.
        oak_generator | A great tree grows, and gives of itself.
        moss_generator | Eats moss from stone.
        firework_generator | Loves fireworks.
        projectile_generator | Shoot at it.
        slime_split_generator | Watches slimes fall apart.
        chorus_generator | Fells the plants of the End.
        generator_limit_remover !big | Lets the makers give more than the land would allow.
        lower_limiter | Keeps you from taking too much.
        field_creator | Two of them, and a wall between."""),
    ('right', 'nature_altar', 100, [('naturesaura:infused_iron', 8)], """
        token_joy =&2Moods | A ritual of the forest, for all four.
        token_anger | With fire.
        token_fear | With bones.
        token_sorrow | With tears.
        offering_table !big | Lay a thing on it, flowers around it, and call.
        calling_spirit x4 | The call.
        tainted_gold x4 | Gold on the altar, in the Nether.
        sky_ingot x2 !big | It fell from the sky.
        token_euphoria | More than joy.
        token_rage | More than anger.
        token_terror | More than fear.
        token_grief !big | More than sorrow.
        depth_ingot x2 | From much further down.
        clock_hand !big | One of the hands of time."""),
    ('left', 'infused_iron', 100, [('naturesaura:gold_powder', 16)], """
        crushing_catalyst =&2Helpful blocks | Set it by the altar, and it crushes.
        conversion_catalyst | Or it changes one thing into another.
        furnace_heater | Heats a furnace with nothing but air.
        blast_furnace_booster | More from every ore.
        placer | Sets blocks where frames show what.
        hopper_upgrade | A hopper above sees further.
        grated_chute | A hopper with a list.
        pickup_stopper | Leave that alone.
        item_distributor | One here, one there.
        ender_crate | A name on it, and it is the same crate everywhere.
        auto_crafter | Lay out a recipe in the air around it.
        rf_converter !big | Aura becomes power.
        powder_placer | Draws and lifts powder by redstone.
        aura_timer | Counts in aura.
        spawn_lamp <^ | No monsters near it.
        animal_spawner !big | Births any creature.
        animal_container | They stay inside this ring.
        chunk_loader | It keeps an eye on the place.
        snow_creator | Winter, just here.
        weather_changer | Clear, rain or storm.
        any dimension_rail_{overworld,nether,end} @dimension_rail_nether =Rails between worlds | A cart rides over it, and is gone."""),
    ('right', 'infused_iron', 100, [('naturesaura:gold_powder', 16)], """
        any infused_iron_{pickaxe,axe,shovel,sword,hoe} @infused_iron_pickaxe =&2To hold and to wear | Each does something for plants.
        any infused_iron_{helmet,chest,pants,shoes} @infused_iron_chest =Botanist's armour | Mends in good air.
        any sky_{pickaxe,axe,shovel,sword,hoe} @sky_sword =Skyseeker's tools | Light as air.
        any sky_{helmet,chest,pants,shoes} @sky_chest !big =Skyseeker's armour | All four, and you walk faster.
        any depth_{pickaxe,axe,shovel,sword,hoe} @depth_pickaxe =Soulstrider's tools | Heavy and old.
        any depth_{helmet,chest,pants,shoes} @depth_chest !big =Soulstrider's armour | The best here.
        color_changer <^ | Paint, again and again.
        shockwave_creator | Jump, and sneak.
        farming_stencil | A field in one go.
        cave_finder | Lights up dark places.
        loot_finder | Finds chests.
        netherite_finder | Finds what lies in the Nether.
        light_staff | Throws light.
        fortress_finder | To a fortress.
        end_city_finder | To a city in the End.
        outpost_finder | To an outpost.
        break_prevention | A tool with this stops just before it breaks.
        death_ring !big | Once, it saves you.
        pet_reviver | Your friend comes home."""),
])
MAH = ('mahoutsukai', '&cMahou Tsukai', 'mahoutsukai:attuned_diamond', 'guidebook =&cMahou Tsukai | Circles drawn in powder and paid for with your own blood. This book holds them all.', [
    ('right', None, 50, [('mahoutsukai:powdered_iron', 8)], """
        hammer =&cPowders | Crushes the soft ones.
        powdered_iron x4 | For the simplest circle.
        powdered_quartz x4 | Next.
        pestle | Half of a tool.
        mortar | The other half.
        mortar_and_pestle | For the hard ones.
        powdered_gold x4 | Gold.
        powdered_ender x4 | A pearl.
        powdered_emerald x4 | An emerald.
        powdered_diamond x4 | A diamond.
        powdered_eye x4 !big | An Eye of Ender. For the largest circles."""),
    ('left', None, 100, [('mahoutsukai:spell_cloth', 2)], """
        dagger =&cBlood and cloth | It cuts you, and what you cut on becomes yours.
        spell_cloth x4 | Draw on it, and carry the spell with you.
        attuner | Tunes a gem.
        attuned_diamond | It holds a spell now.
        attuned_emerald | So does this one.
        fae_essence =Fae essence | The small folk leave it behind.
        faecake | They like this.
        mana_circuit !big | Stores mana for you.
        mana_circuit_magitech | Turns power into mana.
        kodoku | Shut poisonous things in a jar. One is left.
        mystic_code !big | A robe that casts.
        mystic_code_first_sorcery | A better one.
        fog_projector | Fog.
        mahoujin_projector | A turning circle of light, for the looks."""),
])
VIT = ('neovitae', '&4Neo Vitae', 'neovitae:blood_orb_archmage', 'ara_vitae =&4Neo Vitae | An altar that drinks. Give it your blood, or someone else\'s, and it gives back more than you would think.', [
    ('right', None, 100, [('neovitae:rune_blank', 8)], """
        guide_book =&4The altar | How it all works.
        blood_orb_weak | A diamond. It ties the altar to you.
        tabula_rasa x4 | Stone, soaked.
        rune_blank x8 | Eight around the altar make it grow.
        blood_orb_apprentice !big | Second altar. An emerald.
        tabula_robur x2 | Stronger.
        throwing_dagger x4 =Blades to throw | A syringe on one brings the blood home.
        any rune_{speed,capacity,sacrifice,sacrifice_self,dislocation,orb,acceleration,charging,efficiency,capacity_augmented} @rune_speed x4 =Runes | Faster, larger, or more from each drop.
        blood_orb_magician !big | Third altar.
        tabula_animata | It moves a little.
        blood_orb_master !big | Fourth altar.
        tabula_spiritus | It breathes.
        any rune_2_{speed,capacity,sacrifice,sacrifice_self,dislocation,orb,acceleration,charging,efficiency,capacity_augmented} @rune_2_speed =Reinforced runes | Twice as good.
        blood_orb_archmage !big | Fifth altar.
        blood_orb_transcendent !big | Sixth, and last.
        incense_altar <^ | Calm yourself beside it, and one cut gives much more."""),
    ('left', 'blood_orb_weak', 100, [('neovitae:hellfire_forge', 1)], """
        hellfire_forge !big =&4Spirits | Runs on the will of dead things.
        spiritus_gem_petty | Holds a little spirit. Fill it with a sentient sword.
        spiritus_gem_lesser | Holds more.
        spiritus_gem_common | More again.
        spiritus_gem_greater !big | A great deal.
        vas_maleficum | Fills the air with it.
        crystallarium_maleficum | Grows crystals from the air.
        spira_infernalis | Leads it on.
        any spiritus_{ruina,nihilum,invictus,vindicta}_crystal @spiritus_ruina_crystal =Four tempers | Each makes your tools something else.
        ingot_hellforged x2 !big | From the ore of another place.
        blood_tank | For liquids.
        routing_conduit <^ x4 =Routing | Pipes of will.
        input_routing_node | In.
        output_routing_node | Out.
        omni_routing_node | Both.
        master_routing_node !big | One runs them all.
        master_core | More at a time.
        master_core_speed | Sooner."""),
    ('right', 'tabula_robur', 250, [('neovitae:ritual_stone', 16)], """
        ritual_stone x8 =&4Rituals | Laid out in a pattern.
        master_ritual_stone !big | In the middle. An activation crystal wakes it.
        activation_crystal_weak | For most.
        activation_crystal_awakened | For the great ones.
        activation_crystal_divinus | For anything.
        air_scribe_tool | Draws the sign of air on a stone.
        earth_scribe_tool | Of earth.
        fire_scribe_tool | Of fire.
        deus_scribe_tool | Of the one nobody names.
        imperfect_ritual_stone | One stone, a block on top, and something small happens.
        ritual_anchor | Holds the place.
        teleposer <^ !big | Swaps two places, blocks and all.
        blood_pearl | For that.
        enhanced_teleposer_focus | A larger piece at once.
        mine_entrance_key !big | A door to the demon's mines."""),
    ('left', 'tabula_rasa', 100, [('neovitae:arcane_scribe_tool', 1)], """
        any reagent_{water,lava,void,growth,air,sight,binding,fast_miner,magnetism,blood_light,frost,holding,phantom_bridge,suppression,teleposition} @reagent_growth =&4The table | Up to six things and some blood become one. There is a reagent for every sigil.
        arcane_scribe_tool | Draws circles on the floor.
        any sigil_{water,lava,void,green_grove,air,fast_miner,magnetism,blood_light,frost,holding,phantom_bridge,suppression,teleposition,necromancy,bound_treasures,divination,seer} @sigil_divination !big =Sigils | Water without a bucket, a leap, a light, a magnet. Each use costs blood.
        lava_crystal | A furnace that burns you.
        plant_oil | Out of beets and such.
        weak_tau | A strange plant.
        strong_tau | A stranger one. It eats what comes near.
        alchemy_flask !big | A potion of your own mixing.
        any alchemy_flask_throwable alchemy_flask_lingering @alchemy_flask_throwable =To throw | Splash, or a cloud.
        any {melee,holy_water,hidden_knowledge,quick_draw,looting,fortune,bow_power,bow_velocity}_anointment @melee_anointment =Oils | Rub one on a blade or bow. It lasts for a while.
        any shaped_charge deforester_charge veinmine_charge fungal_charge @shaped_charge =Charges | For stone, for trees, for a whole vein.
        amethyst_throwing_dagger x4 | Throw it.
        any furnacecell_primitive primitive_hydration_cell primitive_crystalline_resonator @furnacecell_primitive =Tools of the forge | For the great table.
        athanor <^ !big | Crushes and cuts ore for more.
        sanguine_crafter | Crafts by blood.
        experience_tome | Keeps levels."""),
    ('right', 'blood_orb_magician', 500, [('neovitae:ingot_hellforged', 2)], """
        any sentient_{helmet,plate,leggings,boots} @sentient_plate !big =&4Sentient armour | It learns from what you do and what is done to you.
        any sentient_{sword,axe,pickaxe,shovel,scythe} @sentient_sword =Sentient tools | They live on will.
        training_bracelet | Decides what it may learn.
        bottled_spite | It is angry.
        lex_vitae | The law of it."""),
])
ALL = [ARS, IRON, OCC, MYS, FOR, EVIL, THE, NAT, MAH, VIT]
