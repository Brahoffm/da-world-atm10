"""Chapters about power, storage, farming, tools and add-ons. How a line is read stands in mod_quests.py. (mod, title, icon, first quest, parts)"""
SUIT = '{helmet,chestplate,leggings,boots}'; TOOLS = '{sword,pickaxe,axe,shovel,hoe}'; WOOD = '{oak,spruce,birch,jungle,acacia,dark_oak,mangrove,cherry,crimson,warped}'
def tier(k, no, text, tools, suit, coal): return f"""
        gooblock_tier{no} !big =&aGoo, tier {no} | {text}
        {k} x4 | What it turns into.
        any {k.replace('_ingot', '')}_{TOOLS} @{k.replace('_ingot', '')}_pickaxe =Tools | {tools}
        any {k.replace('_ingot', '')}_{SUIT} @{k.replace('_ingot', '')}_chestplate =Armour | {suit}
        coal_t{no} x4 | {coal}
        goosoil_tier{no} <^ | Things grow faster on it."""
JDT = ('justdirethings', '&aJust Dire Things', 'justdirethings:gooblock_tier4', 'minecraft:slime_ball x4 =&aJust Dire Things | Goo that spreads into metal and makes it better. Feed it, and set blocks of metal against it.', [
    ('right', None, 50, [('justdirethings:ferricore_ingot', 2)], tier('ferricore_ingot', 1, 'It eats sugar and rotten flesh. Set iron beside it.', 'They run without power, and take upgrades.', 'It takes upgrades too.', 'Burns longer than coal.').strip('\n')),
    ('left', 'gooblock_tier1', 100, [('justdirethings:blazegold_ingot', 2)], tier('blazegold_ingot', 2, 'It eats Nether wart and magma cream. Set gold beside it.', 'They smelt what they dig.', 'Lava is only warm.', 'Longer still.').strip('\n')),
    ('right', 'gooblock_tier2', 250, [('justdirethings:celestigem', 2)], tier('celestigem', 3, 'It eats things of the End. Set diamond beside it.', 'These run on power.', 'So does this. You can fly in it.', 'Longer still.').strip('\n')),
    ('left', 'gooblock_tier3', 500, [('justdirethings:eclipsealloy_ingot', 2)], tier('eclipsealloy_ingot', 4, 'It eats what lives where the Warden does. Set netherite beside it.', 'They walk through walls, if you like.', 'The best of the mod.', 'The longest.').strip('\n')),
    ('right', 'gooblock_tier1', 100, [('justdirethings:upgrade_blank', 4)], """
        ferricore_wrench =&aMachines | For the machines of the mod.
        clickert1 | Clicks for you.
        clickert2 !big | In a whole field, with a filter.
        blockbreakert1 | Breaks.
        blockbreakert2 | A whole field.
        blockplacert1 | Places.
        blockplacert2 | A whole field.
        blockswappert1 | Swaps two places.
        blockswappert2 | Swaps two halls. They may be worlds apart.
        droppert2 | Drops where you say.
        sensort2 | Sees what is in a block.
        fluidplacert1 | Pours.
        fluidcollectort1 | And scoops.
        itemcollector | Gathers what lies around.
        generatort1 <^ | Power out of coal, and the better kinds of it.
        generatorfluidt1 | Power out of refined goo fuel.
        energytransmitter | Power to all around it.
        experienceholder | Your levels, in a block.
        inventory_holder | Remembers how your pockets were.
        playeraccessor !big | A pipe to your pockets.
        machinesettingscopier | The same again, over there."""),
    ('left', 'gooblock_tier2', 250, [('justdirethings:time_crystal', 2)], """
        pocket_generator =&aIn your hand | Charges your tools as you go.
        fuel_canister | Coal for a furnace, by the hundred.
        fluid_canister | Water for the day.
        potion_canister | Potions for the armour.
        creaturecatcher | Catch, and let go.
        totem_of_death_recall | Back to where it went wrong.
        voidshift_wand | Step forward through things.
        blazejet_wand | Up you go.
        eclipsegate_wand | Makes a wall not be there for a moment.
        polymorphic_wand !big | One creature into another.
        polymorphic_catalyst | For the liquid that does it.
        time_crystal x2 <^ | Grows in the End. Bring the seed home.
        time_wand !big | Time runs faster where you point.
        paradoxmachine !big | Puts back what was there before.
        portal_fluid_catalyst | For portals.
        portalgun !big | Two holes, one hallway.
        portalgun_v2 | With a list of places."""),
    ('right', 'blazegold_ingot', 100, [('justdirethings:upgrade_blank', 4)], """
        template_ferricore =&aUpgrades | Moves enchantments to the next metal.
        upgrade_blank x4 | Nothing on it.
        any upgrade_{hammer,treefeller,leafbreaker,lawnmower,oreminer,skysweeper,instabreak} @upgrade_hammer =For digging | Whole trees, veins or walls.
        any upgrade_{orescanner,orexray,mobscanner,glowing} @upgrade_orexray =For seeing | Ore through stone.
        any upgrade_{smelter,smoker,dropteleport} @upgrade_smelter =For what falls | Smelted, or straight into a chest.
        any upgrade_{walkspeed,runspeed,swimspeed,jumpboost,stepheight,flight,elytra} @upgrade_flight !big =For moving | Faster, higher, or in the air.
        any upgrade_{nightvision,waterbreathing,lavaimmunity,extinguish,negatefalldamage,debuffremover,deathprotection,invulnerability,phase,decoy,time_protection} @upgrade_deathprotection =For staying alive | Death will have to wait.
        any upgrade_{homing,potionarrow,epicarrow,splash,lingering} @upgrade_homing =For the bow | They find their way."""),
])
BIG = ('bigreactors', '&eExtreme Reactors', 'bigreactors:reinforced_reactorcontroller', 'yellorium_ingot x8 =&eExtreme Reactors | Reactors as large as a house, and turbines larger than that.', [
    ('right', None, 100, [('bigreactors:yellorium_ingot', 8)], """
        graphite_ingot x8 =&eA first reactor | Coal, smelted. It is in nearly all of it.
        wrench | You will want one.
        basic_reactorcasing x16 | The box. Every edge has to be of this.
        basic_reactorglass x8 | See inside. You want to.
        basic_reactorcontroller !big | One of these. It runs the show.
        basic_reactorfuelrod x4 | Columns from floor to ceiling.
        basic_reactorcontrolrod | On top of each. Down means slower.
        basic_reactorsolidaccessport x2 | Yellorium in, Cyanite out.
        any basic_reactorpowertapfe_passive basic_reactorpowertapfe_active @basic_reactorpowertapfe_passive !big =Power tap | Here it comes out.
        basic_reactorredstoneport | Switch it from afar.
        basic_reactorchargingportfe | Charges what you put in."""),
    ('left', None, 100, [('bigreactors:cyanite_ingot', 8)], """
        cyanite_ingot x4 =&eBetter fuel | The ash of a reactor.
        reprocessorcasing x8 | A tall narrow machine.
        reprocessorcontroller | Its head.
        reprocessorwasteinjector | Cyanite goes in at the top.
        reprocessorfluidinjector | Water at the side.
        reprocessorpowerport | Power.
        reprocessorcollector | At the bottom.
        reprocessoroutputport | And out.
        blutonium_ingot x4 !big | Burns better.
        fluidizercasing x8 <^ | Melts fuel, for reactors that drink it.
        fluidizercontroller | Its head.
        fluidizersolidinjector | Solid in.
        fluidizeroutputport | Liquid out.
        magentite_ingot x2 !big | Blutonium and more.
        ridiculite_ingot | The strongest fuels are mixed in a Fluidizer."""),
    ('right', 'basic_reactorcontroller', 250, [('bigreactors:reinforced_reactorcasing', 8)], """
        reinforced_reactorcasing x16 =&eA large reactor | Steel in it. It may be much larger.
        reinforced_reactorglass x8 | Glass that holds.
        reinforced_reactorcontroller !big | The head.
        reinforced_reactorfuelrod x4 | Rods.
        reinforced_reactorcontrolrod | And what holds them back.
        reinforced_reactorsolidaccessport | Fuel.
        any reinforced_reactorfluidport_forge_passive reinforced_reactorfluidport_forge_active @reinforced_reactorfluidport_forge_active x2 !big =Coolant port | Water in, steam out. That is for turbines.
        reinforced_reactorcomputerport | Let a program run it.
        any anglesite_crystal benitoite_crystal @benitoite_crystal =Two crystals | From the End and the Nether.
        ludicrite_ingot x2 !big | For the coil of a turbine. Nothing spins better."""),
    ('left', 'basic_reactorcontroller', 250, [('bigreactors:graphite_ingot', 16)], """
        basic_turbinecasing x16 =&eTurbines | Another box.
        basic_turbineglass x8 | It is nice to look at.
        basic_turbinecontroller !big | The head.
        basic_turbinerotorbearing | One at each end.
        basic_turbinerotorshaft x4 | From end to end.
        basic_turbinerotorblade x8 | Out from the shaft. Around the rest of it goes a coil of metal.
        any basic_turbinefluidport_forge_passive basic_turbinefluidport_forge_active @basic_turbinefluidport_forge_passive =Steam port | Steam in, water out.
        any basic_turbinepowertapfe_passive basic_turbinepowertapfe_active @basic_turbinepowertapfe_active !big =Power tap | Hold it at 1800 turns.
        reinforced_turbinecasing x16 | A larger one.
        reinforced_turbinecontroller !big | Its head.
        reinforced_turbinerotorblade x8 | Longer blades.
        energizercasing <^ x16 | A battery of many blocks.
        energizercontroller | Its head.
        energizercell x4 !big | What it holds.
        any energizerpowerport_fe energizerpowerport_fe_active @energizerpowerport_fe =Power port | In, or out."""),
])
RAI = ('railcraft', '&6Railcraft', 'railcraft:steam_locomotive', "steel_ingot x4 =&6Railcraft | Rails, engines, steam and signals. Here a railway is work, and worth it.", [
    ('right', None, 50, [('railcraft:standard_rail', 16)], """
        manual_rolling_machine !big =&6Making rails | Rolls metal by hand.
        standard_rail x8 | Half of a track.
        wooden_tie x4 | Creosote and wood.
        wooden_railbed x4 | What it lies on.
        any strap_iron_track iron_booster_track @strap_iron_track x16 =Strap iron | Cheap, and slow.
        reinforced_track x16 | Faster, and it stands a bang.
        high_speed_track x16 !big | Very fast. Slow down for curves.
        electric_track x16 | For electric engines.
        track_parts | For the special ones.
        any iron_{coupler,launcher,detector,locking,gated,one_way,embarking,disembarking,junction,whistle}_track @iron_coupler_track =Special tracks | Couple, launch, stop, turn around. There are more than twenty.
        any iron_turnout_track iron_wye_track @iron_turnout_track =Switches | Here the way splits.
        any switch_track_lever switch_track_motor switch_track_router @switch_track_motor =Switch stands | By hand, by redstone or by name.
        elevator_track | Straight up.
        iron_spike_maul | Turns a track into another shape."""),
    ('left', None, 100, [('railcraft:coal_coke', 8)], """
        coke_oven_bricks x26 =&6Coke and steel | Three by three by three, hollow.
        coal_coke x4 | Out of it, with creosote.
        blast_furnace_bricks x34 !big | Three by three by four. Iron and coke make steel.
        crusher | Two by three by two. It crushes, for power.
        powered_rolling_machine | Rolls by itself.
        steam_oven !big | Smelts nine at once, by steam.
        any steel_{helmet,chestplate,leggings,boots,sword,pickaxe,axe,shovel,hoe} @steel_pickaxe =Steel gear | Hard and heavy.
        any iron_crowbar steel_crowbar diamond_crowbar @steel_crowbar =Crowbar | It links carts. Every railwayman has one."""),
    ('right', 'standard_rail', 250, [('railcraft:standard_rail', 32)], """
        steam_locomotive !big =&6Engines and carts | Water, coal, and a whistle.
        electric_locomotive | Silent. It takes power from the track.
        goggles | They show how tracks and signals talk.
        any tank_minecart energy_minecart world_spike_minecart void_chest_minecart @tank_minecart =Carts | For liquids, for power, or to keep the way loaded.
        track_layer !big | Lays track before it.
        track_remover | Takes it up behind.
        track_relayer | Swaps one for another.
        tunnel_bore !big | Eats through a mountain.
        iron_tunnel_bore_head | It wears down.
        overalls | So you look the part."""),
    ('left', 'steel_ingot', 100, [('railcraft:signal_lamp', 2)], """
        signal_lamp =&6Signals | For the signals.
        block_signal x2 | One train to a block. Link pairs with a tuner.
        signal_tuner | This one.
        signal_block_surveyor | And this one, between two signals.
        distant_signal !big | Tells what the next one shows.
        any dual_block_signal dual_distant_signal token_signal @dual_block_signal =More signals | Two lamps, or for a crossing.
        signal_controller_box | From redstone.
        signal_receiver_box | To redstone.
        any item_loader fluid_loader @item_loader !big =Loaders | Fill a train as it stands.
        any item_unloader fluid_unloader @item_unloader =Unloaders | And empty it.
        any item_detector train_detector tank_detector player_detector locomotive_detector @train_detector =Detectors | What just went by?
        cart_dispenser | Puts carts on the track."""),
    ('right', 'steam_oven', 250, [('railcraft:coal_coke', 16)], """
        any solid_fueled_firebox fluid_fueled_firebox @solid_fueled_firebox x4 =&6Steam | Under a boiler.
        low_pressure_steam_boiler_tank x4 | Above it.
        high_pressure_steam_boiler_tank x4 | Better, if it is hot.
        hobbyist_steam_engine | A small one.
        commercial_steam_engine | A middle one.
        industrial_steam_engine !big | A large one.
        steam_turbine !big | The largest.
        turbine_rotor | It turns, and wears out.
        water_tank_siding x26 | A tank that fills when it rains.
        any world_spike personal_world_spike @world_spike =World spike | It keeps the place awake."""),
])
XYC = ('xycraft_machines', '&bXyCraft', 'xycraft_machines:fabricator', 'aluminum_wrench =&bXyCraft | Crystals in five colours, and machines that build themselves together.', [
    ('right', None, 100, [('xycraft_machines:resin_ball', 8)], """
        stake =&bThe start | Knock it into a tree, and resin comes out.
        resin_ball x8 | Sticky.
        resin_block | Nine of them.
        polymer_resin x4 | Cooked down.
        foil x4 | Thin metal.
        machine_base x4 !big | Under every machine.
        charger | Fills things with power.
        flare_rod | Light in the dark.
        any light_field illumination_field @light_field =Fields of light | No torches, and still no dark.
        ignition_plate | Step on it. Or do not."""),
    ('left', 'machine_base', 100, [('xycraft_machines:foil', 8)], """
        extractor =&bMachines | Pulls liquid out of an endless source.
        hydro_pump !big | Water, and no end of it.
        collector | Gathers what lies about.
        planter | Sows.
        fabricator !big | Crafts, again and again.
        isolator | Splits a thing into what it is made of.
        buffer | A chest in between.
        void_container | A chest without a floor.
        fluid_void | A drain without a pipe.
        soaryn_box | You will see."""),
    ('right', 'machine_base', 150, [('xycraft_machines:port_item', 4)], """
        valve =&bLarge tanks | One valve, and any box of blocks holds liquid.
        port_fluid x4 | Liquid in and out.
        port_item x4 | Items in and out.
        port_energy x4 | Power in and out.
        port_chemical x4 | And gases.
        pipe_energy x6 | Carries the power there.
        hover_pylon !big | Fly, near this.
        hover_pack !big | Fly, anywhere."""),
])
ACT = ('actuallyadditions', '&cActually Additions', 'actuallyadditions:empowered_void_crystal', 'booklet =&cActually Additions | Six crystals, a laser, coffee, and many good ideas.', [
    ('right', None, 50, [('actuallyadditions:restonia_crystal', 4)], """
        atomic_reconstructor !big =&cCrystals | A laser that changes what lies before it.
        restonia_crystal x4 | Redstone.
        palis_crystal | Lapis.
        diamatine_crystal | Diamond.
        void_crystal | Coal.
        emeradic_crystal | Emerald.
        enori_crystal | Iron.
        display_stand x4 | Four, around the next one.
        empowerer !big | Crystals with more in them.
        any empowered_{restonia,palis,diamatine,void,emeradic,enori}_crystal @empowered_diamatine_crystal =Empowered crystals | Each wants four other things.
        lens | A bare lens for the laser.
        any lens_of_color lens_of_detonation lens_of_certain_death lens_of_disenchanting lens_of_the_miner lens_of_the_killer @lens_of_the_miner !big =Lenses | One paints, one bangs, one digs ore out of plain stone."""),
    ('left', None, 100, [('actuallyadditions:canola_seeds', 4)], """
        any coal_generator leaf_generator bio_reactor @coal_generator =&cPower | From coal, leaves or food.
        canola | A yellow field.
        canola_press | Squeeze it.
        fermenting_barrel | Let it rest.
        crystallized_canola_seed | Drop it in that oil.
        empowered_canola_seed | Then this one in the next.
        oil_generator !big | The better the oil, the more power.
        heat_collector | Lava all around gives a little.
        energizer | Charges what you carry.
        any single_battery double_battery triple_battery quadruple_battery quintuple_battery @triple_battery =Batteries | One to five.
        battery_box | Hang one on the net.
        any laser_relay laser_relay_advanced laser_relay_extreme @laser_relay x2 =Laser relays | Power by light.
        laser_wrench | Links them.
        laser_relay_fluids | Liquids by light.
        laser_relay_item !big | A whole store by light.
        item_interface | A door to it."""),
    ('right', 'restonia_crystal', 100, [('actuallyadditions:coffee_beans', 8)], """
        iron_casing =&cMachines | The base.
        crusher | Two out of one.
        crusher_double | Two at a time.
        powered_furnace | Two furnaces.
        breaker | Breaks.
        placer | Places.
        long_range_breaker | Breaks a row.
        ranged_collector | Gathers.
        farmer !big | Sows and reaps.
        feeder | Breeds, if you fill it.
        greenhouse_glass | Things below it grow faster.
        lava_factory_casing x4 | For the next one.
        lava_factory_controller | Makes lava from power.
        vertical_digger !big | Digs a shaft, and all that is in it.
        phantom_itemface <^ | Here is a chest that stands over there.
        phantom_connector | Link them so.
        phantom_booster | From further off.
        player_interface | And this one stands on you.
        coffee_machine <^ | Coffee makes you quick.
        coffee_cup | A good morning."""),
    ('left', 'restonia_crystal', 100, [('actuallyadditions:drill_core', 1)], """
        drill_core =&cFor you | The heart of a drill.
        any drill_{light_blue,red,blue,green,black,gray,orange,purple} @drill_light_blue =Drill | Digs for power.
        any drill_upgrade_{speed,silk_touch,fortune,three_by_three,five_by_five,block_placing} @drill_upgrade_three_by_three !big =Drill upgrades | Faster, wider, kinder.
        any wooden_aiot stone_aiot iron_aiot gold_aiot diamond_aiot netherite_aiot @diamond_aiot =All in one | Five tools on one stick.
        travelers_sack | Another pocket.
        void_sack | A pocket with a hole.
        crafter_on_a_stick | A workbench to go.
        any leaf_blower advanced_leaf_blower @leaf_blower =Leaf blower | Off with them.
        teleport_staff !big | Where you look.
        handheld_filler | From here to there.
        ring_of_magnetizing | Come here.
        ring_of_growth | Grow.
        bats_wing x2 | From bats, now and then.
        wings_of_the_bats !big | Fly.
        worm | Good soil, for free."""),
])
INT = ('integrateddynamics', '&aIntegrated Dynamics', 'integrateddynamics:logic_programmer', 'menril_sapling =&aIntegrated Dynamics | From a blue tree comes a net that reads the world, thinks about it, and does something.', [
    ('right', None, 50, [('integrateddynamics:cable', 8)], """
        menril_log x8 =&aThe blue tree | Its sap runs out by itself.
        squeezer | Jump on it.
        drying_basin | Let it dry.
        crystalized_menril_chunk x4 !big | Dried sap.
        mechanical_squeezer | For power.
        mechanical_drying_basin | For power.
        menril_berries | You see in the dark.
        crystalized_chorus_chunk x2 | The same with chorus.
        cable x8 | The net.
        wrench | Turns and takes off.
        energy_battery | Feeds it.
        coal_generator | Feeds that."""),
    ('left', 'cable', 100, [('integrateddynamics:variable', 8)], """
        variable x4 =&aThinking | A card with a value on it.
        logic_programmer !big | Write a card here.
        portable_logic_programmer | Or on the way.
        variablestore | Cards live here.
        labeller | Name them, before you go mad.
        proxy | One card stands for whatever lies in here.
        materializer | Freezes a value.
        delay | Remembers the past.
        any part_block_reader part_inventory_reader part_entity_reader part_world_reader part_fluid_reader part_redstone_reader part_network_reader part_machine_reader part_extradimensional_reader part_audio_reader @part_inventory_reader !big =Readers | Of blocks, chests, creatures, light or sound.
        any part_redstone_writer part_inventory_writer part_effect_writer part_audio_writer part_machine_writer @part_redstone_writer =Writers | If this, then that.
        any part_display_panel part_static_light_panel part_dynamic_light_panel @part_display_panel =Panels | Show it on the wall."""),
    ('right', 'cable', 250, [('integrateddynamics:cable', 16)], """
        any integratedtunnels:part_interface_item integratedtunnels:part_interface_fluid integratedtunnels:part_interface_energy @integratedtunnels:part_interface_item x2 =&aMoving things | A chest on the net.
        any integratedtunnels:part_importer_item integratedtunnels:part_importer_fluid integratedtunnels:part_importer_energy @integratedtunnels:part_importer_item =Importers | In.
        any integratedtunnels:part_exporter_item integratedtunnels:part_exporter_fluid integratedtunnels:part_exporter_energy @integratedtunnels:part_exporter_item !big =Exporters | Out, but only what a card allows.
        any integratedtunnels:part_importer_world_item integratedtunnels:part_importer_world_block integratedtunnels:part_importer_world_fluid @integratedtunnels:part_importer_world_block =From the world | Breaks blocks, picks things up.
        any integratedtunnels:part_exporter_world_item integratedtunnels:part_exporter_world_block integratedtunnels:part_exporter_world_fluid @integratedtunnels:part_exporter_world_block =Into the world | And puts them down.
        integratedtunnels:part_player_simulator !big | Clicks as if you were there.
        any part_connector_mono_directional part_connector_omni_directional @part_connector_omni_directional =Connectors | One net in two places."""),
])
RFT = ('rftoolsbase', '&bRFTools', 'rftoolsbase:machine_infuser', 'dimensionalshard x4 =&bRFTools | Screens, crafters, shields, builders, teleporters. All run on power, and all are better with shards.', [
    ('right', None, 50, [('rftoolsbase:dimensionalshard', 8)], """
        machine_frame x4 =&bThe base | Every machine starts here.
        machine_infuser !big | Shards make machines faster and thriftier.
        smartwrench | Links what must be linked.
        manual | It is all in here.
        rftoolspower:coalgenerator | A first bit of power.
        rftoolspower:blazing_generator | From rods that spin.
        rftoolspower:blazing_agitator | Makes them spin.
        rftoolspower:blazing_infuser | And lasts them longer.
        rftoolspower:endergenic !big | Throws pearls in a ring. Miss one and it is gone, catch it well and it pays.
        rftoolspower:pearl_injector | Begins it.
        rftoolspower:ender_monitor | Watches it.
        any rftoolspower:cell1 rftoolspower:cell2 rftoolspower:cell3 @rftoolspower:cell2 =Power cells | Set many side by side.
        any rftoolspower:dimensionalcell_simple rftoolspower:dimensionalcell rftoolspower:dimensionalcell_advanced @rftoolspower:dimensionalcell !big =Dimensional cells | One store, wherever they stand."""),
    ('left', None, 100, [('rftoolsbase:infused_diamond', 1)], """
        any rftoolsutility:crafter1 rftoolsutility:crafter2 rftoolsutility:crafter3 @rftoolsutility:crafter3 !big =&bMachines | Crafts up to eight recipes, one from another.
        rftoolsutility:screen x2 | Shows what you ask.
        any rftoolsutility:text_module rftoolsutility:energy_module rftoolsutility:inventory_module rftoolsutility:clock_module rftoolsutility:fluid_module @rftoolsutility:text_module =Screen modules | Text, power, chests, tanks or time.
        rftoolsutility:screen_controller | Power for all screens near.
        rftoolsutility:tank | A tank.
        rftoolsutility:matter_beamer | Things by beam.
        rftoolsutility:spawner !big | Makes monsters from their matter.
        rftoolsutility:syringe | You need a bit of one.
        rftoolsutility:environmental_controller !big | A dome of effects.
        any rftoolsutility:regeneration_module rftoolsutility:speed_module rftoolsutility:flight_module rftoolsutility:peaceful_module rftoolsutility:haste_module @rftoolsutility:flight_module =Effect modules | Heal, run, fly, or no monsters.
        any rftoolsutility:sequencer rftoolsutility:logic rftoolsutility:timer rftoolsutility:counter rftoolsutility:sensor @rftoolsutility:logic <^ =Redstone | Count, wait and decide.
        rftoolsutility:redstone_transmitter | Redstone without a wire.
        rftoolsutility:redstone_receiver | Over here."""),
    ('right', 'machine_infuser', 250, [('rftoolsbase:infused_enderpearl', 2)], """
        rftoolsutility:matter_transmitter !big =&bGoing places | From here.
        rftoolsutility:matter_receiver | To there.
        rftoolsutility:dialing_device | Choose which.
        rftoolsutility:destination_analyzer | Is it safe?
        rftoolsutility:matter_booster | If it is not.
        any rftoolsutility:charged_porter rftoolsutility:advanced_charged_porter @rftoolsutility:charged_porter =Porter | From your hand.
        rftoolsstorage:storage_scanner <^ !big | Finds and takes, from all chests near.
        rftoolsstorage:modular_storage | A chest that takes a module.
        any rftoolsstorage:storage_module0 rftoolsstorage:storage_module1 rftoolsstorage:storage_module2 rftoolsstorage:storage_module3 @rftoolsstorage:storage_module2 =Storage modules | A hundred stacks and up.
        tablet | Take it with you."""),
    ('left', 'machine_infuser', 250, [('rftoolsbase:dimensionalshard', 16)], """
        rftoolsbuilder:builder !big =&bBuilding | Copies, moves, digs.
        rftoolsbuilder:shape_card_def | Tells it the shape.
        any rftoolsbuilder:shape_card_quarry rftoolsbuilder:shape_card_quarry_silk rftoolsbuilder:shape_card_quarry_fortune @rftoolsbuilder:shape_card_quarry !big =Quarry cards | Now it digs.
        any rftoolsbuilder:shape_card_pump rftoolsbuilder:shape_card_liquid rftoolsbuilder:shape_card_void @rftoolsbuilder:shape_card_pump =More cards | Pump, pour or clear.
        rftoolsbuilder:composer | Puts shapes together.
        rftoolsbuilder:scanner | Takes a shape off something real.
        rftoolsbuilder:projector | Shows it, in light.
        any rftoolsbuilder:shield_block1 rftoolsbuilder:shield_block2 rftoolsbuilder:shield_block3 rftoolsbuilder:shield_block4 @rftoolsbuilder:shield_block2 !big =Shields | Walls only some can pass. They can hurt the rest.
        rftoolsbuilder:mover <^ | A lift, and more: rooms that travel.
        rftoolsbuilder:vehicle_builder | Makes one of them."""),
])
COM = ('computercraft', '&eComputers', 'computercraft:computer_advanced', 'computer_normal =&eComputers | Write a program in Lua. Type "help" and go from there.', [
    ('right', None, 50, [('minecraft:redstone', 16)], """
        monitor_normal x4 =&eComputers and turtles | Set many side by side.
        disk_drive | For disks.
        disk | Carry a program.
        wireless_modem_normal | Talk to others.
        wired_modem | Or by cable.
        cable x8 | This one. Chests can hang on it, too.
        speaker | Music, or a voice.
        printer | On paper.
        redstone_relay | More sides for redstone.
        computer_advanced !big | In colour, with a mouse.
        monitor_advanced x4 | You can touch it.
        any pocket_computer_normal pocket_computer_advanced @pocket_computer_advanced =Pocket computer | On the way.
        turtle_normal !big | A computer that walks and digs.
        turtle_advanced | More room for fuel."""),
    ('left', None, 100, [('advancedperipherals:peripheral_casing', 1)], """
        advancedperipherals:peripheral_casing =&eMore to talk to | The base.
        advancedperipherals:chat_box | It reads the chat, and answers.
        advancedperipherals:player_detector | Who is it?
        advancedperipherals:environment_detector | Weather, light, moon.
        advancedperipherals:inventory_manager | Into your pockets.
        advancedperipherals:energy_detector | How much runs through.
        advancedperipherals:geo_scanner !big | What lies below.
        advancedperipherals:nbt_storage | Remembers.
        any advancedperipherals:me_bridge advancedperipherals:rs_bridge @advancedperipherals:me_bridge !big =Bridge to a store | Let a program ask for things, or have them made.
        advancedperipherals:weak_automata_core <^ | A turtle with a soul.
        any advancedperipherals:end_automata_core advancedperipherals:husbandry_automata_core @advancedperipherals:end_automata_core !big =Stronger cores | One jumps through space, one minds animals.
        advancedperipherals:chunk_controller | It never sleeps.
        advancedperipherals:smart_glasses | See what the program says."""),
])
POW = ('fluxnetworks', '&dPower and furnaces', 'fluxnetworks:flux_core', 'minecraft:furnace =&dPower and furnaces | Many small mods that make power, move it, and burn things with it.', [
    ('right', None, 50, [('generatorgalore:copper_generator', 1)], """
        generatorgalore:copper_generator =&dGenerators | Coal, and it is enough for a start.
        generatorgalore:iron_generator | Better.
        generatorgalore:gold_generator | Better.
        generatorgalore:diamond_generator !big | Better.
        generatorgalore:emerald_generator | It takes emeralds, too.
        generatorgalore:netherite_generator | And debris.
        generatorgalore:netherstar_generator !big | It burns Nether Stars.
        generatorgalore:culinary_generator <^ | Eats what you cook.
        generatorgalore:potion_generator | Drinks.
        generatorgalore:honey_generator | Has a sweet tooth.
        generatorgalore:magmatic_generator | Lava.
        generatorgalore:ender_generator | Pearls.
        generatorgalore:enchantment_generator | Books with enchantments.
        generatorgalore:halitosis_generator !big | The breath of a dragon.
        any generatorgalore:{copper,iron,gold,diamond}_generator_8x @generatorgalore:gold_generator_8x =Eight in one | Less room."""),
    ('left', None, 50, [('ironfurnaces:upgrade_iron', 1)], """
        ironfurnaces:iron_furnace =&dFurnaces | Faster than stone.
        ironfurnaces:gold_furnace | Faster.
        ironfurnaces:diamond_furnace !big | Faster.
        ironfurnaces:emerald_furnace | Faster.
        ironfurnaces:obsidian_furnace | Faster.
        ironfurnaces:crystal_furnace | Faster.
        ironfurnaces:netherite_furnace !big | Fast.
        any ironfurnaces:upgrade_iron ironfurnaces:upgrade_gold ironfurnaces:upgrade_diamond @ironfurnaces:upgrade_iron <^ =Upgrades | Turns one into the next where it stands.
        any ironfurnaces:augment_blasting ironfurnaces:augment_smoking @ironfurnaces:augment_blasting =For ore or food | Twice as fast at that, and nothing else.
        any ironfurnaces:augment_speed ironfurnaces:augment_fuel @ironfurnaces:augment_speed =Speed or thrift | Pick one.
        ironfurnaces:augment_factory !big | Six at once, by power.
        ironfurnaces:augment_generator | It makes power now.
        ironfurnaces:heater | Heat by power, from afar.
        ironfurnaces:rainbow_core | For the best of them.
        ironfurnaces:million_furnace !big | All of them, together."""),
    ('right', 'generatorgalore:iron_generator', 100, [('fluxnetworks:flux_dust', 16)], """
        flux_dust x8 =&dFlux Networks | Throw redstone on obsidian over bedrock, and hit it. Or craft it.
        flux_core x2 | With an Eye of Ender.
        flux_block | For the rest.
        flux_plug !big | Power goes in here.
        flux_point !big | And comes out here, in any world.
        flux_controller | Makes it wireless, to all you carry.
        any basic_flux_storage herculean_flux_storage gargantuan_flux_storage @basic_flux_storage =Storage | Some, much or very much.
        flux_configurator | Copies settings."""),
])
ENV = ('envirocore', '&bEnvironmental Tech', 'envirocore:litherite_crystal', 'litherite_crystal =&bEnvironmental Tech | Machines that dig in the void below the world. They stand on bedrock level, and they want a lot of power.', [
    ('right', None, 250, [('envirocore:litherite_crystal', 2)], """
        litherite_powder x2 =&bCrystals | Ground.
        litherite x4 | A plate of it.
        litherite_frame x8 | The legs of the machine.
        litherite_interconnect | It joins things.
        envirotech:litherite_void_miner_ccu !big | The first miner. Build it as it shows you.
        erodium_crystal !big | The first miner finds these.
        envirotech:erodium_void_miner_ccu | The second.
        kyronite_crystal | Next.
        envirotech:kyronite_void_miner_ccu | The third.
        pladium_crystal | Next.
        envirotech:pladium_void_miner_ccu !big | The fourth.
        ionite_crystal | Next.
        envirotech:ionite_void_miner_ccu | The fifth.
        aethium_crystal !big | The sixth crystal.
        envirotech:aethium_void_miner_ccu !big | And its miner."""),
])
BEE = ('productivebees', '&6Productive Bees', 'productivebees:heated_centrifuge', 'bee_cage x4 =&6Productive Bees | Bees that make copper, diamonds, and stranger things. Catch one, and be kind.', [
    ('right', None, 50, [('productivebees:honey_treat', 8)], """
        honey_treat x4 =&6Keeping bees | Makes them friends, tames nests, and breeds.
        sturdy_bee_cage | This one you can use again.
        nest_locator | Finds nests.
        any stone_nest sand_nest snow_nest gravel_nest coarse_dirt_nest sugar_cane_nest slimy_nest @stone_nest =Nests | Put one down with a treat, and someone moves in.
        any nether_quartz_nest nether_gold_nest glowstone_nest soul_sand_nest nether_brick_nest end_stone_nest obsidian_nest @glowstone_nest =Far nests | From the Nether and the End.
        any advanced_oak_beehive advanced_birch_beehive advanced_spruce_beehive @advanced_oak_beehive !big =Advanced beehive | Holds bees, combs and upgrades.
        any expansion_box_oak expansion_box_birch expansion_box_spruce @expansion_box_oak =Expansion box | Room for two more bees.
        feeder | Flowers and slabs for them. Some want a block of what they make.
        breeding_chamber !big | Two different bees may give a third."""),
    ('left', None, 100, [('productivebees:wax', 8)], """
        centrifuge =&6Combs | Spins combs apart.
        configurable_honeycomb x4 | Any comb of a metal or gem.
        wax x4 | What stays behind.
        powered_centrifuge !big | Faster, for power.
        heated_centrifuge !big | Faster still, and whole blocks of comb.
        bottler | Honey into bottles.
        honey_generator | Honey into power.
        catcher | Catches bees in cages.
        any productivelib:upgrade_productivity productivelib:upgrade_productivity_2 productivelib:upgrade_productivity_3 productivelib:upgrade_productivity_4 @productivelib:upgrade_productivity <^ =More combs | For the hive.
        any productivelib:upgrade_time productivelib:upgrade_block productivelib:upgrade_simulator @productivelib:upgrade_simulator !big =More upgrades | Sooner, or whole blocks, or bees that work without flying out."""),
    ('right', 'breeding_chamber', 250, [('productivebees:honey_treat', 8)], """
        gene_bottle =&6Genes | A bee in a bottle.
        gene x2 | What it was made of.
        gene_indexer !big | Sorts them.
        incubator | Raises a bee from an egg.
        treat_on_a_stick | They follow you.
        bee_bomb | Never mind.
        inactive_dragon_egg | Something sleeps in it.
        dragon_egg_hive !big | It woke up."""),
    ('left', 'heated_centrifuge', 250, [('productivebees:wax', 16)], """
        modularbees:modular_beehive_core !big =&6A hive as large as a house | One hive, many bees.
        modularbees:modular_beehive_part x8 | Its walls.
        modularbees:modular_beehive_alveary | More bees.
        modularbees:modular_beehive_overclocker | Faster.
        modularbees:modular_treater | Feeds them treats.
        modularbees:modular_export | Combs go out here.
        any modularbees:royal_treat modularbees:ender_treat modularbees:soul_treat @modularbees:royal_treat =Better treats | They notice.
        modularbees:modular_centrifuge_core !big | A centrifuge of that size.
        modularbees:modular_centrifuge_part x8 | Its walls.
        any modularbees:electrode_copper modularbees:electrode_iron modularbees:electrode_gold modularbees:electrode_netherite @modularbees:electrode_gold =Electrodes | They heat it."""),
])
TREE = ('productivetrees', '&2Productive Trees', 'productivetrees:time_traveller_display', 'minecraft:oak_sapling =&2Productive Trees | Near two hundred trees. Bees carry pollen from one to the next, and a new one comes of it.', [
    ('right', None, 50, [('minecraft:bone_meal', 16)], """
        pollen =&2Cross them | A bee has it, or a sieve.
        upgrade_pollen_sieve | Or let a hive gather it.
        any elm_sapling ash_sapling beech_sapling alder_sapling aspen_sapling @elm_sapling =Common trees | These come first.
        any walnut_sapling sweet_chestnut_sapling hazel_sapling almond_sapling pecan_sapling cashew_sapling @hazel_sapling =Nut trees | Shake well.
        any lemon_sapling lime_sapling mandarin_sapling orange_sapling grapefruit_sapling @lemon_sapling =Citrus trees | Sour ones.
        any apricot_sapling peach_sapling plum_sapling cherry_plum_sapling nectarine_sapling @apricot_sapling =Stone fruit | Sweet ones.
        any banana_sapling coconut_sapling mango_sapling papaya_sapling avocado_sapling @banana_sapling =From the south | They like it warm.
        any cinnamon_sapling clove_sapling nutmeg_sapling star_anise_sapling cacao_sapling coffea_sapling @cinnamon_sapling =Spice trees | They smell good."""),
    ('left', None, 100, [('minecraft:bone_meal', 16)], """
        stripper =&2Working wood | Takes off bark.
        sawmill !big | More planks from each log.
        time_traveller_display !big | Shows a tree in all its ages.
        sawdust x4 | Do not throw it away.
        any mahogany_sapling teak_sapling rosewood_sapling purpleheart_sapling @mahogany_sapling =Fine woods | For fine houses.
        any foggy_blast_sapling black_ember_sapling cave_dweller_sapling blue_yonder_sapling @cave_dweller_sapling !big =Trees that should not be | Nobody planted the first one."""),
])
MET = ('productivemetalworks', '&cProductive Metalworks', 'productivemetalworks:black_foundry_controller', 'fire_clay x8 =&cProductive Metalworks | A foundry of fire bricks: melt, mix and cast.', [
    ('right', None, 50, [('productivemetalworks:fire_brick', 16)], """
        fire_brick x8 =&cThe foundry | Fire Clay, burnt.
        any black_fire_bricks white_fire_bricks @black_fire_bricks x16 =Walls | A floor and walls, as large as you like.
        any black_foundry_controller white_foundry_controller @black_foundry_controller !big =Controller | Its head.
        any black_foundry_tank white_foundry_tank @black_foundry_tank =Tank | Lava for the heat.
        any black_foundry_drain white_foundry_drain @black_foundry_drain =Drain | Where it comes out.
        any black_foundry_window white_foundry_window @black_foundry_window =Window | A look inside.
        foundry_tap | On the drain. Click.
        casting_table !big | Under it, for ingots.
        casting_basin | For blocks.
        ingot_cast | Pour gold over an ingot.
        any gem_cast plate_cast rod_cast gear_cast @gear_cast =More casts | Gems, plates, rods and gears.
        any liquid_heating_coil powered_heating_coil high_powered_heating_coil @powered_heating_coil !big =Heating coils | Hotter, by power.
        meat_ingot | Do not ask what fell in."""),
    ('left', None, 100, [('productivemetalworks:fire_brick', 16)], """
        any sgearmetalworks:{pickaxe,axe,shovel,sword,hoe,hammer,katana,spear,dagger}_cast @sgearmetalworks:pickaxe_cast =&cCast your tools | Tool heads of Silent Gear, straight from the foundry.
        any sgearmetalworks:{helmet,chestplate,leggings,boots,shield}_cast @sgearmetalworks:chestplate_cast =Cast your armour | And plates.
        any sgearmetalworks:{ring,bracelet,necklace}_cast @sgearmetalworks:ring_cast =Cast your rings | And finer things."""),
])
GEAR = ('silentgear', '&bSilent Gear', 'silentgear:blueprint_paper', 'blueprint_paper x4 =&bSilent Gear | Make your own tools out of parts, and every part out of whatever you like. Our Void Metal and Void Uru work here, too.', [
    ('right', None, 50, [('silentgear:blueprint_paper', 8)], """
        crude_hammer =&bBlueprints | For a start.
        any {pickaxe,axe,shovel,sword,hoe,hammer,rod}_{blueprint,template} @pickaxe_template x2 =Blueprint | One shape on each. A template is used up, a blueprint is not.
        blueprint_book | Holds all of them.
        any pickaxe_head axe_head shovel_head sword_blade hoe_head @pickaxe_head =A head | The metal decides nearly all.
        rod | The handle.
        any tip binding grip coating cord fletching lining @binding =Extras | Tip, binding, grip, coating.
        any silentgear:{pickaxe,axe,shovel,sword,hoe} @silentgear:pickaxe !big =A first tool | Hold Ctrl to see what it is made of.
        any paxel hammer excavator mattock saw sickle prospector_hammer shears @hammer =Work tools | Larger holes, whole trees.
        any katana machete spear knife dagger mace trident @katana =Blades | Quick, long or heavy.
        any bow crossbow slingshot arrow @bow =For far away | Limbs and a cord.
        any silentgear:{helmet,chestplate,leggings,boots,shield,elytra} @silentgear:chestplate =To wear | Plates and a lining.
        any ring bracelet necklace @ring =Curios | They do small good things."""),
    ('left', None, 100, [('silentgear:crimson_iron_ingot', 4)], """
        any flax_seeds fluffy_seeds @flax_seeds =&bMaterials | Fibre for cords and linings.
        netherwood_charcoal x4 | Burns long.
        bort x4 | A poor diamond, good for coats.
        crimson_iron_ingot x4 | From the Nether.
        azure_silver_ingot x4 | From the End.
        blaze_gold_ingot x4 | Gold with a rod in it.
        alloy_forge !big | Mix up to four metals, and get some of each.
        alloy_ingot | Your own metal.
        crimson_steel_ingot x2 | Better.
        azure_electrum_ingot x2 | Better, and quick.
        tyrian_steel_ingot x2 !big | Both of them, and netherite.
        any recrystallizer refabricator metal_press @recrystallizer =More mixers | For gems, for cloth, for sheets.
        super_mixer !big | Mixes anything with anything."""),
    ('right', None, 250, [('silentgear:advanced_upgrade_base', 1)], """
        material_grader =&bMake it better | Two of the same are not the same. It tells you.
        glowing_dust | It looks harder with this.
        starlight_charger !big | Fills a metal with stars, by night.
        starmetal_dust | For that.
        salvager | Takes gear apart again.
        any crude_repair_kit sturdy_repair_kit crimson_repair_kit azure_repair_kit @sturdy_repair_kit =Repair kit | Mend it on the way.
        upgrade_base | For the ones below.
        any spoon_upgrade magnetic_upgrade wide_plate_upgrade road_maker_upgrade @magnetic_upgrade =Upgrades | A spoon, a magnet, a wide plate.
        mod_kit | Takes a part off again."""),
    ('left', 'alloy_forge', 100, [('silentgems:chaos_essence', 1)], """
        any silentgems:ruby #c:gems/ruby #c:gems/sapphire #c:gems/topaz @silentgems:ruby =&bSilent's Gems | Gems in every colour, in every world.
        silentgems:chaos_essence | It moves by itself.
        any silentgems:topaz_glowrose silentgems:sapphire_glowrose silentgems:peridot_glowrose silentgems:ruby_glowrose @silentgems:ruby_glowrose =Glowrose | A light that grows.
        silentgems:teleporter_linker | Links two places.
        silentgems:teleporter_anchor !big | One of them.
        any silentgems:summon_kitty silentgems:summon_puppy @silentgems:summon_kitty =A friend | Meow."""),
])
SOP = ('sophisticatedstorage', '&6Sophisticated storage', 'sophisticatedbackpacks:netherite_backpack', 'minecraft:chest =&6Sophisticated storage | Chests, barrels and backpacks that grow with you, and learn tricks.', [
    ('right', None, 50, [('sophisticatedbackpacks:upgrade_base', 2)], """
        sophisticatedbackpacks:backpack =&6On your back | Press B.
        sophisticatedbackpacks:copper_backpack | Larger.
        sophisticatedbackpacks:iron_backpack | Larger.
        sophisticatedbackpacks:gold_backpack | Larger.
        sophisticatedbackpacks:diamond_backpack !big | Larger.
        sophisticatedbackpacks:netherite_backpack !big | The largest. It does not burn.
        sophisticatedbackpacks:upgrade_base x2 <^ | For all upgrades.
        any sophisticatedbackpacks:pickup_upgrade sophisticatedbackpacks:advanced_pickup_upgrade @sophisticatedbackpacks:pickup_upgrade =Pickup | Straight into it.
        any sophisticatedbackpacks:magnet_upgrade sophisticatedbackpacks:advanced_magnet_upgrade @sophisticatedbackpacks:magnet_upgrade =Magnet | From further off.
        any sophisticatedbackpacks:feeding_upgrade sophisticatedbackpacks:advanced_feeding_upgrade @sophisticatedbackpacks:feeding_upgrade =Feeding | You never eat again.
        any sophisticatedbackpacks:void_upgrade sophisticatedbackpacks:compacting_upgrade sophisticatedbackpacks:filter_upgrade @sophisticatedbackpacks:void_upgrade =Tidy | Throw away, press together, or keep out.
        any sophisticatedbackpacks:deposit_upgrade sophisticatedbackpacks:restock_upgrade sophisticatedbackpacks:refill_upgrade @sophisticatedbackpacks:deposit_upgrade =Unpack | One click on a chest.
        any sophisticatedbackpacks:crafting_upgrade sophisticatedbackpacks:smelting_upgrade sophisticatedbackpacks:stonecutter_upgrade sophisticatedbackpacks:anvil_upgrade @sophisticatedbackpacks:crafting_upgrade =Workshop | A bench, a furnace, an anvil.
        any sophisticatedbackpacks:stack_upgrade_tier_1 sophisticatedbackpacks:stack_upgrade_tier_2 sophisticatedbackpacks:stack_upgrade_tier_3 sophisticatedbackpacks:stack_upgrade_tier_4 @sophisticatedbackpacks:stack_upgrade_tier_2 !big =Stacks | Many times as much in each slot.
        any sophisticatedbackpacks:tank_upgrade sophisticatedbackpacks:battery_upgrade sophisticatedbackpacks:pump_upgrade @sophisticatedbackpacks:tank_upgrade =Tank and battery | Liquids and power, too.
        sophisticatedbackpacks:inception_upgrade | Backpacks in backpacks.
        sophisticatedbackpacks:everlasting_upgrade !big | It cannot be lost."""),
    ('left', None, 50, [('sophisticatedstorage:upgrade_base', 2)], """
        any chest barrel @barrel =&6In your base | Dye them, stack them, name them.
        any copper_chest copper_barrel @copper_barrel =Copper | Larger.
        any iron_chest iron_barrel @iron_barrel =Iron | Larger.
        any gold_chest gold_barrel @gold_barrel =Gold | Larger.
        any diamond_chest diamond_barrel @diamond_barrel !big =Diamond | Larger.
        any netherite_chest netherite_barrel @netherite_barrel !big =Netherite | The largest.
        any basic_to_iron_tier_upgrade basic_to_gold_tier_upgrade basic_to_diamond_tier_upgrade iron_to_diamond_tier_upgrade basic_tier_upgrade @basic_to_iron_tier_upgrade <^ =Tier upgrade | On a chest that is full already.
        any limited_barrel_1 limited_barrel_2 limited_barrel_3 limited_barrel_4 limited_iron_barrel_1 @limited_barrel_1 =Limited barrel | One to four kinds, and you see how much.
        any shulker_box iron_shulker_box diamond_shulker_box netherite_shulker_box @iron_shulker_box =Shulker boxes | Pack and go.
        packing_tape | Move a full chest.
        controller !big | All near it as one store.
        any storage_input storage_output storage_io @storage_io =Ports | Pipes go here.
        any tank iron_tank diamond_tank @iron_tank =Tanks | The same for liquids.
        any pickup_upgrade filter_upgrade void_upgrade compacting_upgrade magnet_upgrade hopper_upgrade @hopper_upgrade =Upgrades | The same tricks as a backpack.
        any stack_upgrade_tier_1 stack_upgrade_tier_2 stack_upgrade_tier_3 stack_upgrade_tier_4 stack_upgrade_tier_5 @stack_upgrade_tier_3 !big =Stack upgrades | Many times as much."""),
])
FUN = ('functionalstorage', '&eDrawers', 'functionalstorage:storage_controller', f'any {WOOD}_1 @oak_1 =&eDrawers | One kind of thing, and you see it from outside.', [
    ('right', None, 50, [('functionalstorage:copper_upgrade', 1)], f"""
        any {WOOD}_2 @oak_2 =&eMore of them | Two kinds.
        any {WOOD}_4 @oak_4 | Four kinds.
        any framed_1 framed_2 framed_4 @framed_1 =Framed | It looks like whatever you like.
        any compacting_drawer simple_compacting_drawer @compacting_drawer !big =Compacting drawer | Nugget, ingot and block are one.
        ender_drawer | The same drawer, somewhere else.
        any fluid_1 fluid_2 fluid_4 @fluid_1 =Fluid drawer | For liquids.
        armory_cabinet !big | Everything that does not stack.
        storage_controller !big | All of them as one.
        controller_extension | One more door to it.
        linking_tool | Ties them to it.
        configuration_tool | Lock them, and more."""),
    ('left', None, 100, [('functionalstorage:copper_upgrade', 1)], """
        copper_upgrade =&eUpgrades | Eight times as much.
        gold_upgrade | Sixteen times.
        diamond_upgrade | Twenty-four times.
        netherite_upgrade !big | Thirty-two times.
        void_upgrade | What is too much is gone.
        redstone_upgrade | How full is it?
        collector_upgrade | Picks up.
        puller_upgrade | Pulls.
        pusher_upgrade | Pushes."""),
])
FUN[4][0] = (FUN[4][0][0], None, 50, FUN[4][0][3], FUN[4][0][4].replace('@oak_4 |', '@oak_4 =Four in one |'))
LOG = ('modularrouters', '&aPipes and routers', 'modularrouters:modular_router', 'minecraft:hopper =&aPipes and routers | From here to there: eight mods, eight ways. Take the one you like.', [
    ('right', None, 50, [('modularrouters:blank_module', 4)], """
        modular_router =&aModular Routers | One block that does what its modules say.
        blank_module x2 | For modules.
        blank_upgrade x2 | For upgrades.
        any puller_module_1 puller_module_2 vacuum_module @puller_module_1 =In | Pulls, or picks up.
        any sender_module_1 sender_module_2 sender_module_3 distributor_module player_module @sender_module_3 !big =Out | Near, far, or to another world. Or into your pockets.
        any breaker_module placer_module extruder_module_1 activator_module flinger_module @extruder_module_1 =Hands | Break, place, click, throw, build a bridge.
        any fluid_module energy_output_module @fluid_module =Other stuff | Liquids and power.
        any speed_upgrade stack_upgrade redstone_augment @speed_upgrade =Upgrades | Faster, or more at once.
        any bulk_item_filter mod_filter tag_filter regex_filter inspection_filter @bulk_item_filter =Filters | Only these."""),
    ('left', None, 50, [('pipez:basic_upgrade', 1)], """
        any pipez:item_pipe pipez:fluid_pipe pipez:energy_pipe @pipez:item_pipe x8 =&aPipez | Plain pipes.
        pipez:universal_pipe x4 | All three in one.
        pipez:wrench | Sneak and click to make an end pull.
        any pipez:basic_upgrade pipez:improved_upgrade pipez:advanced_upgrade pipez:ultimate_upgrade @pipez:improved_upgrade =Upgrades | Faster.
        pipez:infinity_upgrade !big | As fast as can be.
        any moderndynamics:item_pipe moderndynamics:fluid_pipe @moderndynamics:fluid_pipe x8 <^ =Modern Dynamics | Watch things glide along.
        any moderndynamics:extractor moderndynamics:attractor moderndynamics:filter @moderndynamics:extractor =Attachments | Pull, draw or sort.
        any moderndynamics:lv_cable moderndynamics:mv_cable moderndynamics:hv_cable @moderndynamics:lv_cable =Cables | Three strengths, and more."""),
    ('right', 'modular_router', 100, [('laserio:logic_chip', 4)], """
        laserio:logic_chip x4 =&aLaserIO | The base.
        laserio:laser_wrench | Links nodes.
        laserio:laser_node x2 !big | Up to nine cards on each side.
        laserio:laser_connector | A bend in the light.
        laserio:laser_connector_advanced | To another world.
        any laserio:card_item laserio:card_fluid laserio:card_energy laserio:card_redstone @laserio:card_item x2 =Cards | Items, liquids, power or redstone.
        any laserio:filter_basic laserio:filter_count laserio:filter_tag laserio:filter_mod @laserio:filter_basic =Filters | How many of what.
        any laserio:overclocker_card laserio:overclocker_node @laserio:overclocker_card =Overclockers | Faster."""),
    ('left', 'pipez:universal_pipe', 100, [('xnet:netcable_blue', 8)], """
        xnet:controller !big =&aXNet | One net, eight channels.
        any xnet:netcable_{blue,red,green,yellow} @xnet:netcable_blue x8 =Net cable | In four colours.
        any xnet:connector_{blue,red,green,yellow} xnet:advanced_connector_blue @xnet:connector_blue x2 =Connectors | On the machine.
        xnet:router | Between two nets.
        xnet:antenna | Without a cable.
        sfm:manager <^ !big =Super Factory Manager | Say it in words: every second, take from a, put in b.
        sfm:cable x8 | Ties it together.
        sfm:labelgun | Names the chests.
        sfm:disk | Holds the words.
        logisticsnetworks:logistics_node x2 <^ =Logistics Networks | Nodes on machines, no cable at all.
        logisticsnetworks:wrench | Sets them.
        any logisticsnetworks:small_filter logisticsnetworks:medium_filter logisticsnetworks:big_filter @logisticsnetworks:small_filter =Filters | Small to big.
        any logisticsnetworks:iron_upgrade logisticsnetworks:gold_upgrade logisticsnetworks:diamond_upgrade logisticsnetworks:netherite_upgrade logisticsnetworks:dimensional_upgrade @logisticsnetworks:diamond_upgrade =Upgrades | Faster, and across worlds.
        any enderstorage:ender_chest enderstorage:ender_tank enderstorage:ender_pouch @enderstorage:ender_chest !big <^ =Ender Storage | Three colours on the lid. Same colours, same chest."""),
])
FAR = ('farmersdelight', '&aFarming and food', 'farmersdelight:cooking_pot', 'minecraft:wheat x8 =&aFarming and food | You eat every day. It may as well be good.', [
    ('right', None, 50, [('farmersdelight:rich_soil', 4)], f"""
        any flint_knife iron_knife diamond_knife golden_knife @iron_knife =&aFarmer's Delight | Cut grass for straw, and much more.
        straw x4 | For ropes, mats and canvas.
        cutting_board | Lay it down, use a knife.
        stove | Six pans at once.
        cooking_pot !big | On the stove. Bowls beside it.
        skillet | Fries, and it hits hard.
        any cabbage tomato onion rice @tomato x4 =From the field | Four new plants, out in the wild.
        organic_compost | It takes time.
        rich_soil x2 !big | Plants grow on their own here.
        any beef_stew chicken_soup vegetable_soup fish_stew pumpkin_soup noodle_soup @beef_stew =A warm soup | It keeps you well for minutes.
        any hamburger bacon_sandwich egg_sandwich chicken_sandwich mutton_wrap @hamburger =In the hand | On the way.
        any pasta_with_meatballs steak_and_potatoes ratatouille grilled_salmon roasted_mutton_chops @pasta_with_meatballs =On a plate | Sit down for it.
        any roast_chicken_block honey_glazed_ham_block stuffed_pumpkin_block shepherds_pie_block @roast_chicken_block !big =A feast | For the whole table."""),
    ('left', None, 50, [('pamhc2foodcore:doughitem', 4)], """
        any pamhc2crops:aridgarden pamhc2crops:frostgarden pamhc2crops:shadedgarden pamhc2crops:soggygarden pamhc2crops:tropicalgarden pamhc2crops:windygarden @pamhc2crops:windygarden =&aPam's HarvestCraft | Gardens stand in the wild. Break them for seeds.
        any pamhc2crops:strawberryitem pamhc2crops:cornitem pamhc2crops:lettuceitem pamhc2crops:garlicitem pamhc2crops:blueberryitem pamhc2crops:peanutitem @pamhc2crops:strawberryitem x4 =Eighty crops | Some you know.
        any pamhc2trees:orangeitem pamhc2trees:lemonitem pamhc2trees:bananaitem pamhc2trees:cherryitem pamhc2trees:walnutitem @pamhc2trees:orangeitem x4 =Fifty trees | Click the fruit, leave the tree.
        any pamhc2foodcore:cuttingboarditem pamhc2foodcore:grinderitem pamhc2foodcore:juiceritem pamhc2foodcore:bakewareitem pamhc2foodcore:mixingbowlitem @pamhc2foodcore:grinderitem =Kitchen tools | They stay when you craft.
        any pamhc2foodcore:doughitem pamhc2foodcore:flouritem pamhc2foodcore:butteritem pamhc2foodcore:cheeseitem @pamhc2foodcore:doughitem =The basics | Flour, dough, butter, cheese.
        any pamhc2foodcore:icecreamitem pamhc2foodcore:chocolatedonutitem pamhc2foodcore:cheesecakeitem pamhc2foodcore:carrotcakeitem @pamhc2foodcore:cheesecakeitem =Sweet | One more.
        any pamhc2foodcore:epicbaconitem pamhc2foodcore:hotdogitem pamhc2foodcore:chickendinneritem pamhc2foodcore:meatloafitem pamhc2foodcore:macncheeseitem @pamhc2foodcore:chickendinneritem !big =Dinner | It is ready."""),
    ('right', 'iron_knife_any', 50, [('minecraft:bone_meal', 16)], """
        cookingforblockheads:recipe_book =&aCooking for Blockheads | What can I cook with what I have?
        cookingforblockheads:cooking_table !big | A kitchen, with this in the middle.
        any cookingforblockheads:white_oven #cookingforblockheads:ovens @cookingforblockheads:white_oven =Oven | It cooks nine things.
        any cookingforblockheads:white_fridge #cookingforblockheads:fridges @cookingforblockheads:white_fridge =Fridge | Everything in it counts.
        any cookingforblockheads:sink cookingforblockheads:counter cookingforblockheads:cabinet @cookingforblockheads:sink =The rest of it | Sinks, counters, cabinets.
        any cookingforblockheads:milk_jar cookingforblockheads:cow_jar @cookingforblockheads:cow_jar =Milk | An anvil fell on a cow. She is fine.
        farmingforblockheads:market <^ !big =Market | Buys nothing, sells every seed.
        any botanypots:terracotta_botany_pot botanypots:terracotta_hopper_botany_pot @botanypots:terracotta_botany_pot =Botany Pots | A field in one pot. On a hopper it empties itself.
        any sushigocrafting:rice_cooker sushigocrafting:roller sushigocrafting:cutting_board @sushigocrafting:roller <^ =Sushi Go Crafting | Rice, seaweed, fish.
        any sushigocrafting:salmon_maki sushigocrafting:tuna_maki sushigocrafting:salmon_nigiri sushigocrafting:tuna_nigiri sushigocrafting:onigiri @sushigocrafting:salmon_maki !big =Sushi | Fold it well, and it is worth more."""),
    ('left', 'minecraft:wheat', 50, [('aquaculture:worm', 4)], """
        any aquaculture:iron_fishing_rod aquaculture:gold_fishing_rod aquaculture:diamond_fishing_rod @aquaculture:iron_fishing_rod =&aAquaculture | A rod that takes hook, line and bait.
        aquaculture:worm x4 | They bite sooner.
        aquaculture:worm_farm | More worms.
        any aquaculture:iron_hook aquaculture:gold_hook aquaculture:diamond_hook aquaculture:double_hook aquaculture:light_hook aquaculture:heavy_hook @aquaculture:gold_hook =Hooks | Each for something.
        aquaculture:tackle_box | All in one box.
        any aquaculture:atlantic_cod aquaculture:tuna aquaculture:catfish aquaculture:rainbow_trout aquaculture:piranha aquaculture:carp aquaculture:perch @aquaculture:tuna =Fish | Each water has its own.
        any aquaculture:iron_fillet_knife aquaculture:diamond_fillet_knife aquaculture:stone_fillet_knife @aquaculture:iron_fillet_knife =Fillet knife | Cut it up.
        any aquaculture:box aquaculture:lockbox aquaculture:treasure_chest aquaculture:message_in_a_bottle @aquaculture:treasure_chest =What was that? | Not a fish.
        aquaculture:neptunium_ingot !big | Metal of the sea.
        any aquaculture:neptunium_{helmet,chestplate,leggings,boots,sword,pickaxe,axe,bow,fishing_rod} @aquaculture:neptunium_chestplate !big =Neptunium gear | Best under water."""),
])
COL = ('minecolonies', '&eMineColonies', 'minecolonies:blockhuttownhall', 'any structurize:sceptergold supplychestdeployer @structurize:sceptergold =&eMineColonies | Found a town. The people build it, you bring what they lack.', [
    ('right', None, 50, [('minecraft:bread', 16)], """
        any supplychestdeployer supplycampdeployer @supplychestdeployer !big =&eA town | A ship by the water, or a camp. You get one.
        blockhuttownhall !big | Here it begins.
        blockhutbuilder | The first one you need. He needs a lot.
        clipboard | What do they want now?
        blockhutcitizen | A bed for everyone.
        blockhuttavern | More come, if it is nice here.
        blockhutfarmer | Bread.
        blockhutlumberjack | Wood.
        blockhutminer | Stone.
        blockhutfisherman | Fish.
        blockhutwarehouse !big | One store for all.
        blockhutdeliveryman | He carries it.
        blockhutcook | A warm meal.
        blockhutbaker | Better bread."""),
    ('left', None, 100, [('minecraft:cooked_beef', 16)], """
        blockhutguardtower =&eA city | They will come for you. Be ready.
        blockhutbarracks !big | Many guards.
        any blockhutarchery blockhutcombatacademy @blockhutcombatacademy =Training | They get better.
        blockhuthospital | They get well.
        blockhutschool | For the children.
        blockhutlibrary | For everyone.
        blockhutuniversity !big | Research makes the whole town better.
        any blockhutblacksmith blockhutsawmill blockhutstonemason blockhutfletcher blockhutglassblower blockhutdyer blockhutmechanic @blockhutblacksmith =Crafts | Teach them recipes, and they make things for the rest.
        any blockhutsmeltery blockhutstonesmeltery blockhutcrusher blockhutsifter blockhutconcretemixer @blockhutsmeltery =Works | Smelt, crush and sift.
        any blockhutcowboy blockhutshepherd blockhutswineherder blockhutchickenherder blockhutbeekeeper blockhutrabbithutch @blockhutcowboy =Herders | Someone has to.
        any blockhutplantation blockhutflorist blockhutcomposter @blockhutplantation =Gardeners | Cane, flowers, soil.
        blockhutenchanter | Books, and scrolls for you.
        blockhutnetherworker !big | He goes, so that you need not.
        blockhutmysticalsite | It pleases them.
        any scroll_tp scroll_area_tp scroll_guard_help @scroll_tp =Scrolls | Home, or help."""),
])
SEC = ('securitycraft', '&cSecurity', 'securitycraft:laser_block', 'minecraft:iron_door =&cSecurity | Keep what is yours. On this server, ask before you aim anything at a neighbour.', [
    ('right', None, 50, [('securitycraft:universal_block_reinforcer_lvl1', 1)], """
        any universal_block_reinforcer_lvl1 universal_block_reinforcer_lvl2 universal_block_reinforcer_lvl3 @universal_block_reinforcer_lvl1 !big =&cSecurityCraft | Walls nobody breaks but you.
        keypad | A code.
        keycard_reader | A card.
        any keycard_lv1 keycard_lv2 keycard_lv3 keycard_lv4 keycard_lv5 @keycard_lv1 =Keycards | Five levels.
        retinal_scanner | It knows your eyes.
        any door_indestructible_iron_item keypad_door_item scanner_door_item @keypad_door_item =Doors | They hold.
        security_camera !big | Look through it.
        camera_monitor =Camera monitor | On this.
        laser_block x2 | A beam between two. Someone breaks it, and you know.
        inventory_scanner | What are you carrying?
        alarm | Loud.
        sentry !big | It shoots. Tell it at whom.
        any claymore bouncing_betty stone_mine @claymore =Mines | Mind your step.
        username_logger | Who was here?
        universal_owner_changer | Give it to someone.
        universal_block_remover | Take it back."""),
    ('left', None, 250, [('mffs:battery', 1)], """
        mffs:focus_matrix x4 =&cForce fields | Steel, redstone and diamond.
        mffs:coercion_deriver !big | Makes Fortron out of power.
        mffs:fortron_capacitor | Holds it.
        mffs:projector !big | Throws the field.
        any mffs:cube_mode mffs:sphere_mode mffs:tube_mode mffs:pyramid_mode mffs:cylinder_mode @mffs:sphere_mode =Shapes | A box, a ball, a tube.
        any mffs:scale_module mffs:translation_module mffs:rotation_module mffs:speed_module mffs:capacity_module @mffs:scale_module =Size and place | Larger, over there, turned.
        any mffs:camouflage_module mffs:shock_module mffs:fusion_module mffs:dome_module mffs:sponge_module mffs:disintegration_module mffs:glow_module @mffs:shock_module =Kinds | It hides, shocks, joins or dries.
        mffs:biometric_identifier | Who may pass.
        mffs:id_card | Your name on a card.
        mffs:interdiction_matrix !big | Rules for all inside.
        any mffs:anti_hostile_module mffs:anti_spawn_module mffs:warn_module mffs:confiscation_module @mffs:anti_spawn_module =Rules | No monsters, no weapons.
        mffs:remote_controller | On and off, from afar."""),
])
CART = ('stevescarts', "&6Steve's Carts", 'stevescarts:blockcartassembler', 'blockcartassembler =&6Steve\'s Carts | Build a cart out of modules, and send it off to work.', [
    ('right', None, 50, [('stevescarts:component_simple_pcb', 2)], """
        any module_wooden_hull module_standard_hull module_reinforced_hull module_galgadorian_hull @module_standard_hull =&6A cart | The hull decides how much fits.
        any component_wooden_wheels component_iron_wheels component_reinforced_wheels component_galgadorian_wheels @component_iron_wheels =Wheels | Under it.
        any module_tiny_coal_engine module_coal_engine @module_coal_engine =Coal engine | It goes.
        any module_basic_solar_engine module_solar_engine module_compact_solar_engine @module_solar_engine !big =Solar engine | It goes for free.
        any module_side_chests module_top_chest module_front_chest module_internal_storage @module_side_chests =Chests | It carries.
        module_seat | It carries you.
        any module_side_tanks module_top_sctank module_front_sctank module_internal_sctank module_open_sctank @module_side_tanks =Tanks | It carries liquid.
        component_simple_pcb x2 | For everything clever.
        component_advanced_pcb !big | For everything cleverer.
        reinforced_metal x2 | Stabilised, and smelted.
        galgadorian_metal | The best metal."""),
    ('left', None, 100, [('stevescarts:reinforced_metal', 1)], """
        any module_basic_drill module_iron_drill module_hardened_drill module_galgadorian_drill @module_iron_drill !big =&6Work | A miner on wheels.
        any module_railer module_large_railer @module_railer =Railer | It lays its own track.
        any module_bridge_builder module_torch_placer module_track_remover @module_bridge_builder =Road works | Bridges, torches, and clearing up.
        any module_basic_farmer module_galgadorian_farmer @module_basic_farmer !big =Farmer | Sows and reaps along the line.
        any module_basic_wood_cutter module_hardened_wood_cutter @module_basic_wood_cutter =Woodcutter | Fells, and plants again.
        any module_hydrator module_fertilizer @module_hydrator =For the field | Water and bone meal.
        any module_shooter module_advanced_shooter @module_shooter =Shooter | It defends itself.
        any module_cleaning_machine module_liquid_cleaner @module_cleaning_machine =Cleaner | Nothing stays lying.
        any module_crafter module_smelter module_advanced_crafter module_advanced_smelter module_milker @module_crafter =On board | Craft, smelt or milk as it goes.
        blockcargomanager <^ !big | Loads and unloads at the station.
        blockliquidmanager | The same for liquids.
        blockdistributor | Shares things out.
        blockjunction | Send it another way.
        blockadvdetector | It stops here, until it is done.
        blockactivator | Switches modules as it passes.
        any upgrade_batteries upgrade_power_crystal upgrade_experienced_assembler upgrade_cart_modifier upgrade_cart_deployer @upgrade_cart_modifier =Assembler upgrades | Set them on the assembler. One lets you change a cart you have."""),
])
MOB = ('mob_grinding_utils', '&4Mobs at work', 'mob_grinding_utils:saw', 'minecraft:rotten_flesh x16 =&4Mobs at work | Let them come, and let machines do the rest.', [
    ('right', None, 50, [('mob_grinding_utils:fan_upgrade_width', 1)], """
        fan =&4Mob Grinding Utils | Blows them along.
        spikes | It hurts, and counts as you.
        saw !big | It hurts more.
        any saw_upgrade_sharpness saw_upgrade_looting saw_upgrade_fire saw_upgrade_beheading saw_upgrade_smite @saw_upgrade_looting =Saw upgrades | Sharper, or more loot.
        entity_conveyor x8 | They ride.
        absorption_hopper !big | Things and levels, straight in.
        tank | For levels.
        xp_tap | Turn it on.
        tank_sink | Stand on it to put yours in.
        any dreadful_dirt delightful_dirt @dreadful_dirt !big =Strange dirt | They grow on it.
        any wither_muffler dragon_muffler @wither_muffler =Mufflers | Shush.
        ender_inhibitor_on | No jumping away.
        mob_swab | Take a bit of one, and feed it to a chicken.
        entity_spawner | From the egg.
        xpsolidifier | Levels you can chew."""),
    ('left', None, 100, [('minecraft:emerald', 8)], """
        any pylons:infusion_pylon pylons:expulsion_pylon pylons:interdiction_pylon pylons:harvester_pylon pylons:protection_pylon @pylons:infusion_pylon =&4Pylons | Effects while you are gone, no visitors, no monsters, or a field that reaps itself.
        any pylons:potion_filter pylons:mob_filter pylons:player_filter @pylons:potion_filter =Filters | Tell it what.
        easy_villagers:villager <^ !big =Easy Villagers | Sneak and click, and carry one.
        easy_villagers:trader | Look at what they sell.
        easy_villagers:auto_trader !big | It trades by itself.
        easy_villagers:farmer | One block, one farmer.
        easy_villagers:breeder | Beds and bread.
        easy_villagers:incubator | They grow up faster.
        easy_villagers:converter | Bite, then cure. Cheaper trades.
        easy_villagers:iron_farm !big | Iron, and a scream."""),
])
TRA = ('waystones', '&bGetting around', 'waystones:warp_stone', 'any waystone mossy_waystone sandy_waystone blackstone_waystone deepslate_waystone end_stone_waystone @waystone =&bGetting around | You have walked far enough.', [
    ('right', None, 50, [('waystones:warp_dust', 8)], """
        warp_dust x4 =&bWaystones | Pearl and purple.
        warp_scroll | To any of them, once.
        return_scroll | To the last one.
        bound_scroll | To one and the same.
        warp_stone !big | Again and again, if you wait a little.
        warp_plate x2 | Step on it.
        attuned_shard | Tells it where to.
        any #waystones:sharestones @waystones:black_sharestone !big =Sharestone | All of one colour know each other.
        any {black,white,red,blue,green,yellow}_portstone @black_portstone =Portstone | Only leads away."""),
    ('left', None, 100, [('ironjetpacks:strap', 1)], """
        any tempad:tempad tempad:time_twister @tempad:tempad !big =&bOther ways | A door to any place you saved.
        any tempad:chronomark tempad:timedoor_projector @tempad:timedoor_projector =Time doors | They stay open.
        ironjetpacks:strap <^ | For jetpacks.
        ironjetpacks:thruster x2 | Two of them.
        ironjetpacks:jetpack !big | Of wood first. Then of better things.
        any elevatorid:elevator_white #elevatorid:elevators @elevatorid:elevator_white x2 <^ =Elevator | Jump up, sneak down.
        any explorerscompass:explorerscompass naturescompass:naturescompass @naturescompass:naturescompass <^ !big =Two compasses | One finds lands, one finds buildings.
        any #comforts:sleeping_bags comforts:sleeping_bag_red @comforts:sleeping_bag_red =Sleeping bag | It does not move your bed.
        any #comforts:hammocks comforts:hammock_red @comforts:hammock_red =Hammock | Sleep the day away."""),
])
BUI = ('buildinggadgets2', '&bBuild and dig', 'buildinggadgets2:gadget_building', 'minecraft:scaffolding x8 =&bBuild and dig | Large things, with small effort.', [
    ('right', None, 50, [('minecraft:cobblestone', 64)], """
        gadget_building =&bBuilding Gadgets | Rows, walls, floors.
        gadget_exchanging | This for that.
        gadget_copy_paste !big | The same house twice.
        gadget_cut_paste | The same house, over there.
        gadget_destruction | And no house at all. It can be undone.
        template_manager | Keep a plan, share a plan.
        any constructionstick:wooden_stick constructionstick:copper_stick constructionstick:iron_stick constructionstick:diamond_stick constructionstick:netherite_stick @constructionstick:iron_stick <^ =Construction Stick | Goes on with the wall you look at.
        any constructionstick:template_angel constructionstick:template_destruction constructionstick:template_replacement constructionstick:template_battery @constructionstick:template_angel =Stick upgrades | In the air, back again, or by power.
        utilitarian:angel_block <^ | It stays where you put it, with nothing below.
        any crafting_on_a_stick:crafting_table crafting_on_a_stick:anvil crafting_on_a_stick:smithing_table crafting_on_a_stick:stonecutter @crafting_on_a_stick:crafting_table =On a stick | Workshops to go."""),
    ('left', None, 100, [('mininggadgets:upgrade_empty', 2)], """
        any mininggadgets:mininggadget mininggadgets:mininggadget_simple mininggadgets:mininggadget_fancy @mininggadgets:mininggadget !big =&bMining Gadgets | A laser. Point it at a mountain.
        mininggadgets:modificationtable | Change it here.
        mininggadgets:upgrade_empty x2 | Nothing yet.
        any mininggadgets:upgrade_size_1 mininggadgets:upgrade_size_2 mininggadgets:upgrade_size_3 @mininggadgets:upgrade_size_2 =Size | A larger hole.
        any mininggadgets:upgrade_efficiency_1 mininggadgets:upgrade_efficiency_3 mininggadgets:upgrade_efficiency_5 @mininggadgets:upgrade_efficiency_3 =Efficiency | Sooner.
        any mininggadgets:upgrade_silk mininggadgets:upgrade_fortune_1 mininggadgets:upgrade_fortune_3 @mininggadgets:upgrade_fortune_3 =Silk or fortune | Not both.
        any mininggadgets:upgrade_magnet mininggadgets:upgrade_void_junk mininggadgets:upgrade_light_placer mininggadgets:upgrade_freezing @mininggadgets:upgrade_magnet =And more | Bring it here, drop the junk, leave a light.
        any mininggadgets:upgrade_battery_1 mininggadgets:upgrade_battery_2 mininggadgets:upgrade_battery_3 @mininggadgets:upgrade_battery_1 =Battery | It lasts."""),
    ('right', 'mininggadget_any', 250, [('minecraft:diamond', 2)], """
        quarryplus:marker x3 =&bQuarryPlus | Three in a corner mark a field.
        any quarryplus:quarry quarryplus:solid_fuel_quarry @quarryplus:quarry !big =Quarry | Digs it to the bottom.
        any quarryplus:adv_quarry quarryplus:chunk_marker @quarryplus:adv_quarry !big =Large quarry | Digs it at once.
        any quarryplus:adv_pump quarryplus:exp_module quarryplus:pump_module @quarryplus:adv_pump =Pumps | Seas and levels.
        quarryplus:status_checker | What is it doing?"""),
])
SUP = ('supplementaries', '&6Supplementaries', 'supplementaries:cannon', 'any way_sign_oak way_sign_spruce way_sign_birch way_sign_dark_oak @way_sign_oak =&6Supplementaries | A hundred small things a world should have.', [
    ('right', None, 50, [('supplementaries:rope', 8)], """
        jar =&6Around the house | Cookies, fish, or a slime.
        rope x8 | Slide down. Ring a bell with it.
        sack | A shulker box for farmers. Too many make you slow.
        safe | With a key.
        item_shelf | One thing on a shelf.
        pedestal | One thing on a pillar.
        notice_board | Pin it here.
        blackboard | Draw on it.
        clock_block | What time is it?
        globe !big | Where are we?
        hourglass | It runs, and tells redstone.
        lunch_basket | Food for the way.
        statue | It holds what you give it.
        present | For someone."""),
    ('left', None, 50, [('supplementaries:bomb', 2)], """
        any faucet turn_table @faucet =&6Clever things | Turn it, and it flows. Jars, cauldrons, hives.
        turn_table | Turns what is before it.
        spring_launcher | Boing.
        bellows | Blows fire, and pushes.
        pulley_block | Up and down with a rope.
        cog_block | Redstone that turns.
        wind_vane | The wind tells the weather.
        crystal_display | A number.
        speaker_block | It says what you wrote.
        cage !big | Take an animal with you.
        quiver | Many arrows, one slot.
        slingshot | Shoot blocks.
        bubble_blower | Walk on bubbles.
        bomb | Throw it.
        cannon !big | Sit down, aim, light it.
        cannonball x4 | For that.
        flute | Your animals come."""),
])
TRI = ('artifacts', '&dTrinkets', 'artifacts:crystal_heart', 'minecraft:gold_nugget x9 =&dTrinkets | Things you wear, find, or should not have picked up. Open the slots beside your inventory.', [
    ('right', None, 100, [('minecraft:golden_apple', 2)], """
        any cloud_in_a_bottle bunny_hoppers rooted_boots running_shoes aqua_dashers snowshoes steadfast_spikes flippers strider_shoes @cloud_in_a_bottle =&dArtifacts | Chests in campsites, or a mimic, hold them. For your feet.
        any feral_claws power_glove fire_gauntlet digging_claws golden_hook vampiric_glove pocket_piston @feral_claws =For your hands | Quicker or harder.
        any cross_necklace panic_necklace shock_pendant flame_pendant thorn_pendant scarf_of_invisibility lucky_scarf charm_of_sinking @cross_necklace =For your neck | It strikes back.
        any night_vision_goggles villager_hat superstitious_hat snorkel cowboy_hat plastic_drinking_hat anglers_hat @villager_hat =For your head | A hat is a hat.
        any crystal_heart helium_flamingo obsidian_skull universal_attractor antidote_vessel chorus_totem warp_drive onion_ring @crystal_heart !big =For your belt | More hearts, or a flamingo.
        any umbrella everlasting_beef eternal_steak whoopee_cushion @umbrella =For your pocket | It never rains, it never ends."""),
    ('left', None, 100, [('minecraft:experience_bottle', 8)], """
        any relics:reflective_necklace relics:jellyfish_necklace relics:hunting_belt relics:leafy_mantle relics:midnight_mantle relics:roller_skate relics:springy_boot @relics:midnight_mantle !big =&dRelics | They level up with you.
        any relics:chorus_staff relics:rider_flute relics:astral_satchel relics:shield_of_retaliation relics:chef_hat relics:pet_bone @relics:astral_satchel =More relics | Each has something to choose.
        bhc:wither_bone <^ =Baubley Heart Canisters | From a skeleton in the Nether.
        any bhc:red_heart bhc:yellow_heart bhc:green_heart bhc:blue_heart @bhc:red_heart =Hearts | From monsters and bosses.
        bhc:canister | Something to put them in.
        any bhc:red_heart_canister bhc:yellow_heart_canister bhc:green_heart_canister bhc:blue_heart_canister @bhc:red_heart_canister =Heart canisters | Up to ten of each colour.
        bhc:heart_amulet !big | Wear them."""),
    ('right', 'cloud_in_a_bottle_any', 100, [('irons_jewelry:ruby', 1)], """
        irons_jewelry:jewelcrafting_station !big =&dJewellery | Rings and chains of your own.
        any irons_jewelry:ruby irons_jewelry:sapphire irons_jewelry:topaz irons_jewelry:moonstone irons_jewelry:peridot irons_jewelry:onyx irons_jewelry:garnet @irons_jewelry:ruby =Stones | Each stands for something.
        irons_jewelry:recipe | A pattern. Learn it.
        any irons_jewelry:ring irons_jewelry:necklace @irons_jewelry:ring !big =A piece of your own | Metal and stone decide what it does."""),
    ('left', 'minecraft:gold_nugget', 100, [('reliquary:mob_charm_fragment', 2)], """
        any reliquary:rib_bone reliquary:zombie_heart reliquary:catalyzing_gland reliquary:chelicerae reliquary:slime_pearl reliquary:bat_wing @reliquary:zombie_heart =&dReliquary | Bits of monsters.
        reliquary:alkahestry_altar | Sun and redstone become glowstone.
        any reliquary:sojourner_staff reliquary:ender_staff reliquary:pyromancer_staff reliquary:serpent_staff reliquary:glacial_staff @reliquary:ender_staff !big =Staffs | Light, pearls, fire, serpents, ice.
        any reliquary:midas_touchstone reliquary:infernal_claws reliquary:kraken_shell reliquary:angelic_feather reliquary:phoenix_down @reliquary:phoenix_down =Charms | Mend, swim, fall softly, wake again.
        any reliquary:void_tear reliquary:infernal_tear @reliquary:void_tear =Tears | One holds stacks without end.
        reliquary:handgun !big | Six barrels of trouble.
        any reliquary:magicbane reliquary:mercy_cross reliquary:rending_gale reliquary:harvest_rod reliquary:ice_magus_rod reliquary:rod_of_lyssa @reliquary:rending_gale =Arms and rods | One rides the wind.
        any reliquary:fortune_coin reliquary:hero_medallion reliquary:emperor_chalice reliquary:infernal_chalice @reliquary:fortune_coin =And more | A coin that draws, a cup that never ends.
        reliquary:apothecary_cauldron | Mix bits into potions.
        reliquary:mob_charm | They look past you.
        reliquary:mob_charm_belt !big | All of them do."""),
])
ROO = ('rootsclassic', '&2Roots Classic', 'rootsclassic:crystal_staff', 'pestle =&2Roots Classic | Old plant magic. Break leaves, cut bark, and listen.', [
    ('right', None, 50, [('rootsclassic:spell_powder', 4)], """
        any old_root verdant_sprig dragons_eye infernal_bulb @old_root =&2From the woods | Grass, leaves, chorus and Nether wart give them.
        any oak_bark spruce_bark birch_bark jungle_bark acacia_bark dark_oak_bark @oak_bark =Bark | With a knife.
        bark_knife | This knife.
        mortar !big | Grind five things together.
        spell_powder | Throw it, or bind it.
        staff !big | A spell in a stick.
        growth_powder | Things grow.
        any healing_poultice rooty_stew fruit_salad @healing_poultice =For you | It helps.
        any nightshade blackcurrant redcurrant whitecurrant elderberry @elderberry =Berries | One of them is not for you."""),
    ('left', 'mortar', 100, [('rootsclassic:old_root', 4)], """
        altar !big =&2Rituals | Lay out things, and set stones and fires around.
        brazier x2 | Burn an offering.
        mundane_standing_stone x4 | Around the altar.
        attuned_standing_stone x2 | With more in it.
        imbuer | Makes staffs.
        any radiant_daisy flare_orchid midnight_bloom @radiant_daisy =Strange flowers | Light, fire and night.
        any living_{pickaxe,axe,sword,hoe,shovel} @living_pickaxe =Living tools | They heal.
        any sylvan_hood sylvan_robe sylvan_tunic sylvan_boots wildwood_mask wildwood_plate wildwood_leggings wildwood_boots @sylvan_robe =Robes | For healers, or for hunters.
        crystal_staff !big | Four spells in one.
        any vacuum_standing_stone repulsor_standing_stone accelerator_standing_stone grower_standing_stone healer_standing_stone entangler_standing_stone igniter_standing_stone @healer_standing_stone =Standing stones | Pull, push, heal, grow.
        engraved_blade | A sword with signs on it."""),
])
AST = ('astralsorcery', '&1Astral Sorcery', 'astralsorcery:altar_radiance', 'tome =&1Astral Sorcery | Look up at night. This magic has only light, crystal, and patience.', [
    ('right', None, 50, [('astralsorcery:aquamarine', 4)], """
        wand =&1Starlight | Use it on a table in a shrine or outside by night.
        aquamarine x4 | From sand by the water.
        lightwell !big | Melts crystals to liquid starlight.
        altar_illumination | The first altar.
        illumination_wand | It leaves lights.
        resonating_gem x2 | Aquamarine in starlight.
        altar_resonance !big | The second altar.
        lens x2 | Bends the light.
        prism | Splits it.
        linking_tool | Says where to.
        infuser !big | Pour starlight over a thing.
        attunement_altar !big | Crystals learn a constellation here. So do you.
        altar_luminance | The third altar.
        altar_radiance !big | The last."""),
    ('left', None, 100, [('astralsorcery:parchment', 4)], """
        astrolabe =&1Under the stars | Look for constellations.
        constellation_paper | One you know.
        chisel | Splits a crystal.
        glass_lens | For lenses with a trick.
        any architect_wand exchange_wand blink_wand grappling_wand @blink_wand =Wands | Build, swap, blink or swing.
        cave_illuminator | Light in all caves near.
        tree_beacon | Trees give without being cut.
        chalice | Holds a liquid, and pours it by light.
        celestial_gateway !big | From one gate to any other."""),
])
APO = ('apotheosis', '&dApotheosis', 'apotheosis:reforging_table', 'minecraft:enchanting_table =&dApotheosis | Better enchanting, better loot, better monsters.', [
    ('right', None, 50, [('apothic_enchanting:basic_bookshelf', 2)], """
        apothic_enchanting:hellshelf x4 =&dEnchanting | Shelves of the Nether. Three numbers count now: Eterna, Quanta and Arcana.
        apothic_enchanting:seashelf x4 | Shelves of the sea.
        any apothic_enchanting:infused_hellshelf apothic_enchanting:infused_seashelf @apothic_enchanting:infused_hellshelf x2 =Infused | You enchant the shelf.
        any apothic_enchanting:blazing_hellshelf apothic_enchanting:glowing_hellshelf apothic_enchanting:crystal_seashelf apothic_enchanting:heart_seashelf @apothic_enchanting:blazing_hellshelf =Better still | For the next step.
        any apothic_enchanting:deepshelf apothic_enchanting:echoing_deepshelf apothic_enchanting:soul_touched_deepshelf @apothic_enchanting:deepshelf !big =From the deep | Sculk in the wood.
        any apothic_enchanting:endshelf apothic_enchanting:pearl_endshelf apothic_enchanting:draconic_endshelf @apothic_enchanting:draconic_endshelf !big =From the End | The last of them.
        any apothic_enchanting:sightshelf apothic_enchanting:sightshelf_t2 apothic_enchanting:stoneshelf apothic_enchanting:beeshelf apothic_enchanting:melonshelf @apothic_enchanting:sightshelf <^ =Odd shelves | See more of what you get, or less of a number.
        any apothic_enchanting:filtering_shelf apothic_enchanting:treasure_shelf @apothic_enchanting:treasure_shelf =Choosy shelves | Not this one. Yes to treasure.
        apothic_enchanting:library !big | Put books in, take levels out.
        apothic_enchanting:ender_library | Up to the very top.
        any apothic_enchanting:scrap_tome apothic_enchanting:improved_scrap_tome apothic_enchanting:extraction_tome @apothic_enchanting:extraction_tome =Tomes | Take enchantments off a thing.
        any apothic_enchanting:weapon_tome apothic_enchanting:pickaxe_tome apothic_enchanting:helmet_tome apothic_enchanting:bow_tome @apothic_enchanting:weapon_tome =Tomes for one kind | Only enchantments for that."""),
    ('left', None, 100, [('apotheosis:gem_dust', 8)], """
        salvaging_table =&dAffixes and gems | Take loot apart.
        mysterious_scrap_metal x4 =Common | From common loot.
        timeworn_fabric x4 | From uncommon.
        luminous_crystal_shard x4 | From rare.
        arcane_sands x4 | From epic.
        godforged_pearl !big | From mythic.
        gem_dust x4 <^ | Crushed gems.
        any simple_reforging_table reforging_table @reforging_table !big =Reforging | Roll again.
        augmenting_table | Change one line.
        gem_cutting_table !big | Three of a kind make a better one.
        any gem_case ender_gem_case @gem_case =Gem case | Keep them tidy.
        sigil_of_socketing | One more hole for a gem.
        any sigil_of_withdrawal sigil_of_rebirth sigil_of_enhancement sigil_of_unnaming sigil_of_malice sigil_of_supremacy @sigil_of_supremacy =Sigils | Gem out, roll again, better, or cursed.
        potion_charm | A potion that lasts."""),
    ('right', 'apothic_enchanting:hellshelf', 250, [('apotheosis:gem_dust', 16)], """
        spawner_chain !big =&dSpawners | Silk touch takes a spawner along. Runes change what it does.
        any spawner_rune infused_spawner_rune @spawner_rune =Runes | Use things on a spawner to change it.
        any redstone_control_spawner_rune ignore_light_spawner_rune ignore_players_spawner_rune ignore_conditions_spawner_rune no_ai_spawner_rune echoing_spawner_rune @ignore_players_spawner_rune =What they do | Without you, in the light, or many at once."""),
])
ARA = ('ars_elemental', '&dArs Nouveau: more', 'ars_elemental:fire_focus', 'ars_nouveau:source_gem x4 =&dArs Nouveau: more | Six mods that go further with it.', [
    ('right', None, 100, [('ars_elemental:mark_of_mastery', 1)], """
        any lesser_fire_focus lesser_water_focus lesser_air_focus lesser_earth_focus @lesser_fire_focus =&dArs Elemental | One element is yours.
        any fire_focus water_focus air_focus earth_focus @fire_focus !big =Greater focus | Much stronger in one, weaker in the rest.
        any fire_hat fire_robes fire_leggings fire_boots aqua_hat aqua_robes air_hat air_robes earth_hat earth_robes @fire_hat =Robes of an element | You stand fire, water, falls or poison.
        any fire_bangle water_bangle air_bangle earth_bangle summon_bangle anima_bangle @fire_bangle =Bangles | Your blows burn, soak, push or root.
        any siren_charm firenando_charm flashjack_charm @firenando_charm =Friends | One swims, one burns.
        any fire_turret water_turret air_turret earth_turret @fire_turret =Turrets | For one element.
        any homing_prism_lens arc_prism_lens piercing_prism_lens rainbow_prism_lens acceleration_prism_lens @homing_prism_lens =Lenses | For a prism.
        advanced_prism | It turns by itself.
        anima_essence | Of life and death.
        necrotic_focus !big | They rise for you.
        spell_mirror | Send it back."""),
    ('left', None, 100, [('ars_nouveau:source_gem', 16)], """
        any ars_elemancy:tempest_focus ars_elemancy:cinder_focus ars_elemancy:vapor_focus ars_elemancy:mire_focus ars_elemancy:lava_focus ars_elemancy:silt_focus @ars_elemancy:tempest_focus =&dArs Elemancy | Two elements in one.
        ars_elemancy:elemancer_focus !big | All four.
        any ars_elemancy:elemancer_hat ars_elemancy:elemancer_robes ars_elemancy:elemancer_leggings ars_elemancy:elemancer_boots @ars_elemancy:elemancer_robes =Elemancer's robes | To match.
        ars_additions:ender_source_jar <^ =Ars Additions | One jar in two places.
        ars_additions:warp_index | A crafting book for scrolls.
        any ars_additions:wayfinder ars_additions:handy_haversack @ars_additions:handy_haversack =Haversack | Straight into that chest.
        any ars_additions:undying_charm ars_additions:fall_prevention_charm ars_additions:void_protection_charm ars_additions:fire_resistance_charm @ars_additions:undying_charm =Charms | Each saves you from something.
        ars_additions:warp_nexus !big | All your places at once.
        not_enough_glyphs:spell_binder <^ | Twenty-five spells in one book.
        ars_controle:warping_spell_prism | A spell comes out over there.
        ars_controle:remote | Set things from afar."""),
    ('right', 'ars_nouveau:source_gem', 100, [('ars_nouveau:source_gem', 16)], """
        ars_technica:runic_spanner =&dArs Technica | Magic meets gears.
        ars_technica:source_motor !big | It turns by Source.
        ars_technica:transmutation_focus | Presses, cuts and smelts by spell.
        any ars_technica:technomancer_helmet ars_technica:technomancer_chestplate ars_technica:technomancer_leggings ars_technica:technomancer_boots @ars_technica:technomancer_chestplate =Technomancer | It has goggles built in.
        starbunclemania:fluid_jar | For any liquid.
        any starbunclemania:star_hat starbunclemania:star_balloon starbunclemania:star_battery starbunclemania:star_bin starbunclemania:star_miner starbunclemania:star_saddle starbunclemania:star_sword @starbunclemania:star_hat !big =Dress it up | With a tank, a battery or a sword.
        starbunclemania:source_condenser | Source to liquid.
        arseng:source_acceptor <^ =Ars Énergistique | Source in your store.
        arseng:me_source_jar !big | All of it, in one jar."""),
])
CRA = ('createaddition', '&6Create: more', 'createaddition:electric_motor', 'create:andesite_alloy x8 =&6Create: more | Seven mods that build on Create.', [
    ('right', None, 100, [('createaddition:copper_wire', 8)], """
        rolling_mill =&6Crafts & Additions | Rolls wires and rods.
        any copper_wire iron_wire gold_wire electrum_wire @copper_wire x4 =Wire | Thin.
        spool | To wind it on.
        any copper_spool gold_spool electrum_spool @copper_spool x2 =Spools | For long cables.
        connector x2 | Between these.
        capacitor | For the two below.
        alternator !big | Turning into power.
        electric_motor !big | Power into turning.
        modular_accumulator | A battery that grows.
        portable_energy_interface | Power for a moving thing.
        tesla_coil | Charges, and does not like you.
        any seed_oil_bucket bioethanol_bucket biomass @biomass =Fuel from the field | For the burner.
        straw | Let the blaze drink it.
        digital_adapter | Let a computer drive."""),
    ('left', None, 250, [('minecraft:experience_bottle', 16)], """
        create_enchantment_industry:mechanical_grindstone =&6Enchantment Industry | Grinds enchantments off, and keeps the levels.
        create_enchantment_industry:grindstone_drain | Drains them.
        create_enchantment_industry:printer !big | Copies books, by liquid levels.
        create_enchantment_industry:enchanting_template | What to put on.
        create_enchantment_industry:blaze_enchanter !big | A learned blaze.
        create_enchantment_industry:super_enchanting_template | Beyond the top.
        create_enchantment_industry:blaze_forger | Joins two.
        create_enchantment_industry:experience_hatch | Yours, in and out.
        create_dragons_plus:fluid_hatch <^ | By hand.
        create_hypertube:hypertube_entrance x2 <^ !big =Hypertubes | Jump in.
        create_hypertube:hypertube x8 | It bends.
        create_hypertube:hypertube_accelerator | Faster."""),
    ('right', 'create:andesite_alloy', 100, [('create:brass_ingot', 8)], """
        any copycats:copycat_block copycats:copycat_slope copycats:copycat_slice copycats:copycat_board copycats:copycat_beam copycats:copycat_layer copycats:copycat_vertical_step @copycats:copycat_slope x4 =&6Looks | Any shape of any block.
        any copycats:copycat_shaft copycats:copycat_cogwheel copycats:copycat_fluid_pipe @copycats:copycat_cogwheel =Hidden works | A shaft in a wall.
        any bellsandwhistles:metro_casing bellsandwhistles:headlight bellsandwhistles:station_platform bellsandwhistles:brass_pilot bellsandwhistles:brass_grab_rails @bellsandwhistles:headlight !big =For trains | Lights, steps and rails to hold on to.
        create_aquatic_ambitions:prismarine_alloy x2 <^ =Aquatic Ambitions | From the sea.
        create_aquatic_ambitions:mechanical_conduit !big | A conduit that turns things."""),
])
AEA = ('megacells', '&bAE2: more', 'megacells:cell_component_256m', 'ae2:fluix_crystal x4 =&bAE2: more | Seven mods for a store that is never large enough.', [
    ('right', None, 250, [('megacells:sky_steel_ingot', 4)], """
        sky_steel_ingot x4 =&bMEGA Cells | Iron, Sky Stone and lava.
        accumulation_processor_press | Lost, like the rest. This one you can make.
        accumulation_processor x4 | For all of it.
        cell_component_1m | A million.
        cell_component_4m | Four.
        cell_component_16m | Sixteen.
        cell_component_64m !big | Sixty-four.
        cell_component_256m !big | Two hundred and fifty-six.
        any item_storage_cell_1m item_storage_cell_4m item_storage_cell_16m item_storage_cell_64m item_storage_cell_256m @item_storage_cell_16m =Item cells | For things.
        any fluid_storage_cell_1m fluid_storage_cell_4m fluid_storage_cell_16m fluid_storage_cell_64m fluid_storage_cell_256m @fluid_storage_cell_16m =Fluid cells | For liquids.
        bulk_item_cell !big | One kind, and no end.
        compression_card | Nuggets, ingots and blocks count together.
        any mega_interface mega_pattern_provider @mega_pattern_provider =Large ports | Twice the room.
        any 1m_crafting_storage 4m_crafting_storage 16m_crafting_storage 64m_crafting_storage 256m_crafting_storage @16m_crafting_storage =Crafting storage | For large orders.
        mega_crafting_accelerator | Four at once."""),
    ('left', None, 250, [('extendedae:entro_crystal', 4)], """
        extendedae:entro_crystal x4 =&bExtended AE | It grows on Fluix, if you seed it.
        extendedae:machine_frame | For its machines.
        extendedae:ex_pattern_provider !big | Thirty-six patterns.
        extendedae:ex_interface | Thirty-six slots.
        extendedae:ex_drive | Twenty cells.
        extendedae:ex_inscriber | Four presses.
        extendedae:ex_charger | Four crystals.
        extendedae:ex_molecular_assembler | Eight crafts.
        extendedae:crystal_assembler | Circuits by the dozen.
        extendedae:circuit_cutter !big | Whole blocks of silicon.
        extendedae:wireless_connect x2 | One net, no cable.
        any extendedae:tag_storage_bus extendedae:mod_storage_bus extendedae:precise_storage_bus @extendedae:tag_storage_bus =Clever buses | By tag, by mod, by number.
        any extendedae:assembler_matrix_frame extendedae:assembler_matrix_crafter extendedae:assembler_matrix_pattern @extendedae:assembler_matrix_frame x8 !big =Assembler matrix | A crafting hall in one block.
        any extendedae:infinity_water_cell extendedae:infinity_cobblestone_cell @extendedae:infinity_water_cell =Infinity cell | Water without end."""),
    ('right', 'ae2:fluix_crystal', 500, [('advanced_ae:quantum_alloy', 2)], """
        advanced_ae:reaction_chamber !big =&bAdvanced AE | Makes many things for a lot of power.
        advanced_ae:shattered_singularity x2 | A black hole, broken.
        advanced_ae:quantum_infused_dust x4 | With that in it.
        advanced_ae:quantum_alloy x2 | A metal of it.
        advanced_ae:quantum_processor x4 | A circuit of it.
        any advanced_ae:adv_pattern_provider advanced_ae:small_adv_pattern_provider @advanced_ae:adv_pattern_provider =Advanced provider | Each thing to its own side.
        advanced_ae:quantum_structure x8 | A box for the next.
        advanced_ae:quantum_core !big | One computer, as many jobs as you like.
        any advanced_ae:quantum_storage_128 advanced_ae:quantum_storage_256 @advanced_ae:quantum_storage_256 =Quantum storage | Inside it.
        advanced_ae:quantum_accelerator | Inside it.
        advanced_ae:quantum_crafter | Keeps things in stock.
        any advanced_ae:quantum_helmet advanced_ae:quantum_chestplate advanced_ae:quantum_leggings advanced_ae:quantum_boots @advanced_ae:quantum_chestplate !big =Quantum armour | It runs on your net.
        any advanced_ae:flight_card advanced_ae:strength_card advanced_ae:regeneration_card advanced_ae:walk_speed_card advanced_ae:magnet_card advanced_ae:auto_feeding_card @advanced_ae:flight_card =Armour cards | Fly, hit, heal."""),
    ('left', 'extendedae:entro_crystal', 250, [('appflux:charged_redstone', 4)], """
        appflux:charged_redstone x4 =&bPower and more | Redstone from a charger.
        appflux:energy_processor x2 | A circuit for power.
        any appflux:fe_1k_cell appflux:fe_4k_cell appflux:fe_16k_cell appflux:fe_64k_cell appflux:fe_256k_cell appflux:fe_1m_cell @appflux:fe_16k_cell !big =Power cells | Your power, in the store.
        appflux:flux_accessor | In and out.
        appflux:induction_card | A provider that feeds its machine.
        ae2wtlib:wireless_universal_terminal <^ !big =Wireless terminals | All of them in one.
        ae2wtlib:quantum_bridge_card | From any world.
        any ae2wtlib:magnet_card ae2wtlib:wireless_pattern_encoding_terminal @ae2wtlib:magnet_card =More for it | A magnet into the store.
        any expandedae:exp_pattern_provider expandedae:exp_io_port @expandedae:exp_pattern_provider <^ =ExpandedAE | Larger once more.
        any expandedae:exp_crafting_accelerator_4 expandedae:exp_crafting_accelerator_16 expandedae:exp_crafting_accelerator_64 expandedae:exp_crafting_accelerator_256 @expandedae:exp_crafting_accelerator_16 =Accelerators | Up to a million at once.
        any enderdrives:ender_disk_1k enderdrives:ender_disk_4k enderdrives:ender_disk_16k enderdrives:ender_disk_64k enderdrives:ender_disk_256k @enderdrives:ender_disk_4k <^ =EnderDrives | The same disk in two drives.
        any appmek:chemical_storage_cell_1k appmek:chemical_storage_cell_4k appmek:chemical_storage_cell_16k appmek:chemical_storage_cell_64k @appmek:chemical_storage_cell_4k <^ =Applied Mekanistics | For gases and slurries.
        any industrialization_overdrive:me_item_input_hatch industrialization_overdrive:me_item_output_hatch industrialization_overdrive:multi_processing_array @industrialization_overdrive:multi_processing_array <^ =Industrialization Overdrive | Large machines straight on the net."""),
])
RSA = ('extradisks', '&bRefined Storage: more', 'extradisks:infinite_item_storage_disk', 'any refinedstorage:quartz_enriched_iron =- | -', [
    ('right', None, 250, [('extradisks:withering_processor', 1)], """
        withering_processor =&bExtra Disks | A circuit with a star in it.
        advanced_storage_housing | Around the large ones.
        any 256k_item_storage_disk 1024k_item_storage_disk 4096k_item_storage_disk @1024k_item_storage_disk =Large disks | From a quarter of a million.
        any 16384k_item_storage_disk 65536k_item_storage_disk 262144k_item_storage_disk 1048576k_item_storage_disk @65536k_item_storage_disk !big =Larger disks | To a billion.
        infinite_item_storage_disk !big | And without end.
        any 16384b_fluid_storage_disk 65536b_fluid_storage_disk 262144b_fluid_storage_disk 1048576b_fluid_storage_disk @65536b_fluid_storage_disk <^ =Fluid disks | For seas.
        any 65536b_chemical_storage_disk 262144b_chemical_storage_disk 1048576b_chemical_storage_disk @65536b_chemical_storage_disk =Chemical disks | For gases."""),
    ('left', None, 250, [('refinedstorage:quartz_enriched_iron', 16)], """
        extrastorage:neural_processor =&bExtra Storage | One circuit more.
        any extrastorage:iron_crafter extrastorage:gold_crafter extrastorage:diamond_crafter extrastorage:netherite_crafter @extrastorage:gold_crafter !big =Crafters | More patterns, and faster.
        any extrastorage:advanced_importer extrastorage:advanced_exporter @extrastorage:advanced_importer =Better ports | More at a time.
        any cabletiers:elite_importer cabletiers:elite_exporter cabletiers:elite_constructor cabletiers:elite_destructor cabletiers:elite_disk_interface @cabletiers:elite_importer <^ =Elite | Cable Tiers: faster.
        any cabletiers:ultra_importer cabletiers:ultra_exporter cabletiers:ultra_constructor cabletiers:ultra_destructor cabletiers:ultra_disk_interface @cabletiers:ultra_importer =Ultra | Faster.
        any cabletiers:mega_importer cabletiers:mega_exporter cabletiers:mega_constructor cabletiers:mega_destructor cabletiers:mega_disk_interface @cabletiers:mega_importer !big =Mega | As fast as it gets.
        refinedtypes:network_energizer <^ =Refined Types | Power out of the store.
        any refinedtypes:64k_energy_storage_disk refinedtypes:256k_energy_storage_disk refinedtypes:1024k_energy_storage_disk @refinedtypes:256k_energy_storage_disk =Energy disks | Power in it.
        any refinedtypes:64b_source_storage_disk refinedtypes:256b_source_storage_disk refinedtypes:1024b_source_storage_disk @refinedtypes:256b_source_storage_disk =Source disks | Magic in it.
        any refinedtypes:1k_soul_storage_disk refinedtypes:8k_soul_storage_disk refinedtypes:64k_soul_storage_disk @refinedtypes:8k_soul_storage_disk =Soul disks | Souls in it."""),
])
RSA = RSA[:3] + ('refinedstorage:quartz_enriched_iron x8 =&bRefined Storage: more | Four mods for when a disk is full.', RSA[4])
RED = ('redstonepen', '&4Redstone', 'little_big_redstone:redstone_circuit_board', 'minecraft:redstone x16 =&4Redstone | Three mods for those who like it small and clever.', [
    ('right', None, 50, [('minecraft:redstone', 16)], """
        any quill pen @quill =&4Redstone Pen | Draw tracks, thin and exact, on any side of a block.
        any relay inverted_relay bistable_relay pulse_relay bridge_relay @relay =Relays | Pass it on, turn it round, remember it.
        control_box !big | Write what it shall do, in words.
        remote | Press a button over there.
        little_big_redstone:redstone_circuit_board !big <^ =Little Big Redstone | A whole machine in one block.
        little_big_redstone:redstone_bit x4 | For the parts.
        any little_big_redstone:and_gate little_big_redstone:or_gate little_big_redstone:not_gate little_big_redstone:xor_gate @little_big_redstone:and_gate =Gates | And, or, not.
        any little_big_redstone:sequencer little_big_redstone:selector little_big_redstone:comparator little_big_redstone:calculator little_big_redstone:randomizer @little_big_redstone:sequencer =Cleverer parts | Count, choose, compare."""),
    ('left', None, 50, [('minecraft:redstone', 16)], """
        morered:soldering_table !big =&4More Red | Makes gates.
        morered:stone_plate x4 | Under each.
        any morered:and_gate morered:or_gate morered:nor_gate morered:xor_gate morered:latch morered:pulse_gate morered:diode @morered:latch =Gates | One block each.
        morered:redwire_post x2 | Wires through the air.
        morered:redwire_spool | Link them.
        any morered:bundled_network_cable morered:bundled_cable_post @morered:bundled_network_cable x4 =Bundled cable | Sixteen in one.
        morered:hexidecrubrometer | How strong is it?"""),
])
MOR = ('mekmm', '&aMekanism: more', 'mekmm:large_wind_generator', 'mekanism:steel_casing =&aMekanism: more | More Machine: more kinds of factory, larger tanks, and very large machines.', [
    ('right', None, 250, [('mekanism:advanced_control_circuit', 4)], """
        cnc_stamper =&aMore Machine | Stamps one thing out of another.
        presser | Presses things flat.
        any basic_oxidizing_factory basic_dissolving_factory basic_washing_factory basic_crystallizing_factory basic_centrifuging_factory basic_pressurised_reacting_factory @basic_washing_factory <^ =More factories | For the machines that had none.
        any elite_oxidizing_factory elite_dissolving_factory elite_washing_factory elite_crystallizing_factory ultimate_oxidizing_factory ultimate_dissolving_factory ultimate_washing_factory ultimate_crystallizing_factory @ultimate_crystallizing_factory !big =The best of them | Nine at once."""),
    ('left', None, 250, [('mekanism:elite_control_circuit', 2)], """
        basic_mid_chemical_tank =&aLarge tanks | Holds far more than the plain one.
        any advanced_mid_chemical_tank elite_mid_chemical_tank ultimate_mid_chemical_tank @elite_mid_chemical_tank =Better mid tanks | And more again.
        any basic_max_chemical_tank advanced_max_chemical_tank elite_max_chemical_tank ultimate_max_chemical_tank @ultimate_max_chemical_tank !big =Max tanks | As much as there is."""),
    ('right', 'cnc_stamper', 500, [('mekanism:ultimate_control_circuit', 1)], """
        large_rotary_condensentrator =&aVery large machines | Gas to liquid and back, by the lake.
        large_electrolytic_separator | Water apart, at speed.
        large_chemical_infuser | Two gases into one.
        large_pigment_mixer | Paint by the barrel.
        large_solar_neutron_activator !big | The sun, put to work.
        large_antiprotonic_nucleosynthesizer !big | The last machine, but larger."""),
    ('left', 'cnc_stamper', 500, [('mekanism:ultimate_control_circuit', 1)], """
        large_heat_generator =&aVery large power | Burns hotter.
        large_gas_burning_generator | Drinks ethene.
        large_wind_generator !big | See it from afar.
        wireless_transmission_station !big | Sends power without a cable.
        wireless_charging_station | Fills what you carry."""),
])
INS = ('mysticalagradditions', '&5Mystical Agriculture: more', 'mysticalagradditions:insanium_essence', 'mysticalagriculture:supremium_essence x4 =&5Mystical Agriculture: more | There is one tier above the last.', [
    ('right', None, 1000, [('mysticalagradditions:insanium_essence', 4)], """
        insanium_essence x4 !big =&5Insanium | Four Supremium, again.
        insanium_ingot | A metal of it.
        insanium_gemstone | A gem of it.
        insanium_farmland | The best soil.
        nether_star_crux !big | Under a plant that gives Nether Stars.
        dragon_egg_crux | Under one that gives eggs.
        any nitro_crystal_crux awakened_draconium_crux neutronium_crux @nitro_crystal_crux =More cruxes | Under stranger ones."""),
    ('left', None, 250, [('mysticalagradditions:nether_star_shard', 3)], """
        nether_star_shard x3 =&5Odds and ends | A piece of a star.
        withering_soul | For Wither skulls.
        any inferium_coal prudentium_coal tertium_coal imperium_coal supremium_coal insanium_coal @tertium_coal =Essence coal | Burns long, longer, longest.
        any inferium_apple prudentium_apple tertium_apple imperium_apple supremium_apple insanium_apple @tertium_apple =Essence apples | Good for you.
        any inferium_paxel prudentium_paxel tertium_paxel imperium_paxel supremium_paxel awakened_supremium_paxel @supremium_paxel !big =Paxels | Pickaxe, axe and shovel."""),
])
DEC = ('handcrafted', '&eA nice place', 'handcrafted:oak_chair', 'minecraft:crafting_table =&eA nice place | Furniture, blocks and lights from many mods. One of each will do, the rest is up to you.', [
    ('right', None, 50, [('minecraft:oak_log', 32)], f"""
        any {WOOD}_chair {WOOD}_bench {WOOD}_couch @oak_couch =&eFurniture | Handcrafted: sit down.
        any {WOOD}_table {WOOD}_desk {WOOD}_side_table @oak_table =Tables | Lay a cloth on it.
        any {WOOD}_shelf {WOOD}_cupboard {WOOD}_drawer @oak_shelf =Shelves | For things.
        any refurbished_furniture:light_fridge refurbished_furniture:dark_fridge refurbished_furniture:light_microwave refurbished_furniture:light_stove refurbished_furniture:light_toaster refurbished_furniture:dark_stove @refurbished_furniture:light_fridge <^ !big =Refurbished Furniture | A kitchen with a plug.
        any refurbished_furniture:light_electricity_generator refurbished_furniture:dark_electricity_generator @refurbished_furniture:light_electricity_generator =Its generator | It needs power, its own kind.
        any refurbished_furniture:oak_mail_box refurbished_furniture:post_box refurbished_furniture:doorbell @refurbished_furniture:post_box =Post | Send someone a letter.
        any bibliocraft:oak_bookcase bibliocraft:oak_label bibliocraft:oak_shelf bibliocraft:oak_potion_shelf bibliocraft:oak_tool_rack bibliocraft:oak_grandfather_clock @bibliocraft:oak_bookcase <^ =BiblioCraft | Show your books, tools and potions.
        any bibliocraft:printing_table bibliocraft:iron_printing_table @bibliocraft:printing_table !big =Printing table | Print books, and join enchanted ones.
        any mcwfurnitures:oak_desk mcwfurnitures:oak_drawer mcwfurnitures:oak_bookshelf mcwfurnitures:oak_wardrobe mcwfurnitures:oak_modern_wardrobe @mcwfurnitures:oak_desk <^ =Macaw's Furniture | Even more of it.
        any farmersdelight:oak_cabinet storagedelight:oak_drawer storagedelight:glass_oak_cabinet @storagedelight:oak_drawer =Cabinets | They hold things, too."""),
    ('left', None, 50, [('minecraft:stone', 64)], """
        any chipped:botanist_workbench chipped:carpenters_table chipped:glassblower chipped:mason_table chipped:loom_table chipped:tinkering_table chipped:alchemy_bench @chipped:mason_table =&eBlocks | Chipped: a thousand looks for blocks you know.
        rechiseled:chisel | Rechiseled: the same with one tool.
        any framedblocks:framed_cube framedblocks:framed_slope framedblocks:framed_panel @framedblocks:framed_cube x4 !big =Framed Blocks | A hundred shapes. Click one with any block.
        framedblocks:framing_saw | Cuts all of them.
        domum_ornamentum:architectscutter | Two blocks in one: timber frames, roofs, doors.
        any dyenamics:amber_wool dyenamics:peach_wool dyenamics:mint_wool dyenamics:navy_wool dyenamics:lavender_wool dyenamics:honey_wool @dyenamics:peach_wool <^ =Dyenamics | Eighteen new colours.
        any connectedglass:borderless_glass connectedglass:clear_glass connectedglass:tinted_borderless_glass @connectedglass:borderless_glass x4 =Glass | Without a line in it.
        any everythingcopper:copper_ladder everythingcopper:copper_rail everythingcopper:copper_hopper everythingcopper:copper_anvil @everythingcopper:copper_anvil =Everything Copper | It turns green."""),
    ('right', 'oak_couch_any', 50, [('minecraft:glowstone', 16)], """
        any mcwroofs:oak_roof mcwroofs:oak_planks_roof mcwroofs:andesite_roof mcwroofs:stone_roof @mcwroofs:oak_roof x4 =&eOn the outside | Macaw's Roofs: a roof over your head.
        any mcwwindows:oak_window mcwwindows:oak_plank_window mcwwindows:oak_shutter mcwwindows:oak_blinds @mcwwindows:oak_window =Windows | A look outside.
        any mcwdoors:oak_modern_door mcwdoors:oak_barn_door mcwdoors:garage_white_door mcwdoors:oak_japanese_door @mcwdoors:oak_barn_door =Doors | Or a garage.
        any mcwtrpdoors:oak_barn_trapdoor mcwtrpdoors:oak_glass_trapdoor mcwtrpdoors:oak_cottage_trapdoor @mcwtrpdoors:oak_barn_trapdoor =Trapdoors | Of course.
        any mcwfences:oak_picket_fence mcwfences:oak_highley_gate mcwfences:modern_stone_brick_wall mcwfences:oak_horse_fence @mcwfences:oak_picket_fence x4 =Fences | Good ones make good neighbours.
        any mcwbridges:oak_log_bridge_middle mcwbridges:rope_oak_bridge mcwbridges:stone_brick_bridge mcwbridges:iron_bridge @mcwbridges:rope_oak_bridge x4 !big =Bridges | Mind the gap.
        any mcwpaths:stone_flagstone mcwpaths:brick_running_bond mcwpaths:gravel_path_block @mcwpaths:stone_flagstone x4 =Paths | To your door.
        any mcwstairs:oak_loft_stairs mcwstairs:oak_compact_stairs mcwstairs:oak_skyline_stairs mcwstairs:oak_bulk_stairs @mcwstairs:oak_loft_stairs =Stairs | With a railing.
        any mcwlights:oak_tiki_torch mcwlights:wall_lantern mcwlights:iron_chandelier mcwlights:garden_light mcwlights:classic_street_lamp @mcwlights:iron_chandelier <^ =Lights | Macaw's Lights.
        any simplylight:illuminant_block simplylight:lamp_post simplylight:wall_lamp @simplylight:wall_lamp =Simply Light | Plain and bright.
        any additional_lights:al_lamp_oak_planks additional_lights:fire_pit_l_stone_bricks additional_lights:standing_torch_l_stone_bricks @additional_lights:standing_torch_l_stone_bricks =Additional Lights | Fires and torches."""),
])
ALL = [JDT, BIG, RAI, XYC, ACT, INT, RFT, COM, POW, ENV, BEE, TREE, MET, GEAR, SOP, FUN, LOG, FAR, COL, SEC, CART, MOB, TRA, BUI, SUP, TRI, ROO, AST, APO, ARA, CRA, AEA, RSA, MOR, INS, RED, DEC]
