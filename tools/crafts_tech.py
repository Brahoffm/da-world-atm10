"""Chapters about the large machine mods. How a line is read stands in mod_quests.py. (mod, title, icon, first quest, parts)"""
T4 = '{basic,advanced,elite,ultimate}'
MEK = ('mekanism', '&aMekanism', 'mekanism:ultimate_control_circuit', 'metallurgic_infuser =&aMekanism | Gases, lasers and very large numbers. It begins with osmium and this machine, which presses one material into another.', [
    ('right', None, 50, [('mekanism:alloy_infused', 8)], """
        any #c:ingots/osmium @ingot_osmium x8 =&aFirst metals | A pale blue ore, all over the underground.
        any #c:ingots/steel @ingot_steel x8 =Steel | Iron, infused with carbon twice over, then smelted.
        basic_control_circuit x4 | Osmium with redstone.
        steel_casing x2 !big | The body of nearly every machine here.
        alloy_infused x8 | Copper with redstone.
        energy_tablet x2 | Power you can hold.
        advanced_control_circuit x2 | The second of four.
        alloy_reinforced x4 | Infused Alloy with diamond.
        elite_control_circuit x2 | The third.
        any #c:ingots/refined_obsidian @ingot_refined_obsidian x2 =Refined Obsidian | Obsidian Dust with diamond, under an Osmium Compressor.
        alloy_atomic x2 | Reinforced Alloy with refined obsidian.
        ultimate_control_circuit x2 !big | The last. The largest machines ask for many.
        any #c:ingots/refined_glowstone @ingot_refined_glowstone =Refined Glowstone | Glowstone dust under an Osmium Compressor.
        teleportation_core | An Ender Pearl, atomic alloy, diamonds and gold."""),
    ('left', 'steel_casing', 100, [('mekanism:upgrade_speed', 2)], """
        enrichment_chamber =&aTwo for one | Two dusts from every ore.
        crusher | Grinds ingots to dust, and dust to finer things.
        energized_smelter | A furnace on power.
        purification_chamber !big | Three for one. It wants oxygen.
        chemical_injection_chamber !big | Four for one, with hydrogen chloride.
        chemical_dissolution_chamber | The start of five for one: sulfuric acid turns ore to slurry.
        chemical_washer | Washes the slurry with water.
        chemical_crystallizer !big | And crystals fall out of it. Five for one.
        combiner | Goes the other way: dust and stone become ore again.
        osmium_compressor | Presses osmium into other things.
        precision_sawmill | Six planks from every log, and sawdust.
        any basic_{smelting,enriching,crushing,compressing,combining,purifying,injecting,infusing,sawing}_factory @basic_smelting_factory <^ =Factories | One machine that does the work of three. Use an installer on a machine to make it one.
        any advanced_{smelting,enriching,crushing,compressing,combining,purifying,injecting,infusing,sawing}_factory @advanced_smelting_factory =Five at once | An advanced one.
        any elite_{smelting,enriching,crushing,compressing,combining,purifying,injecting,infusing,sawing}_factory @elite_smelting_factory =Seven at once | An elite one.
        any ultimate_{smelting,enriching,crushing,compressing,combining,purifying,injecting,infusing,sawing}_factory @ultimate_smelting_factory !big =Nine at once | The ultimate one.
        any {basic,advanced,elite,ultimate}_tier_installer @basic_tier_installer =No need to rebuild | Raises a machine, tank, cube or bin by one tier where it stands."""),
    ('right', 'alloy_infused', 50, [('mekanism:upgrade_energy', 4)], """
        upgrade_speed x8 =&aBetter machines | Up to eight in a machine. It works much faster, and wants much more power.
        upgrade_energy x8 | Uses less, and stores more.
        upgrade_filter | A pump with this takes heavy water out of water.
        upgrade_muffling | Hush.
        upgrade_chemical | Uses less gas.
        upgrade_stone_generator | For the Digital Miner and the Combiner: stone from nothing.
        configurator !big | Sets what each side of a block does, and takes blocks down.
        configuration_card | Copies the settings of one machine to another.
        network_reader | Tells you all about a cable, tube or pipe.
        gauge_dropper | Takes liquid or gas out of a tank on a screen.
        dictionary | Shows the tags of a thing.
        oredictionificator | Turns one mod's metal into another's.
        security_desk | Decide who may use what is yours."""),
    ('left', 'alloy_infused', 50, [('mekanism:basic_universal_cable', 32)], """
        basic_universal_cable x8 =&aLines | Carries power. The other three tiers carry far more.
        basic_logistical_transporter x8 | Carries things. Use a Configurator on an end to make it pull.
        basic_mechanical_pipe x8 | Carries liquids.
        basic_pressurized_tube x8 | Carries gases.
        basic_thermodynamic_conductor x4 | Carries heat.
        restrictive_transporter x2 | Things go this way only if there is no other.
        diversion_transporter x2 | Opens and shuts by redstone.
        logistical_sorter !big | Sorts out of a chest by name, tag or mod, and paints what it sends.
        any advanced_{universal_cable,logistical_transporter,mechanical_pipe,pressurized_tube,thermodynamic_conductor} @advanced_universal_cable =Thicker lines | Use an alloy on a line to raise it where it lies.
        any elite_{universal_cable,logistical_transporter,mechanical_pipe,pressurized_tube,thermodynamic_conductor} @elite_universal_cable =Thicker still | Reinforced Alloy does it.
        any ultimate_{universal_cable,logistical_transporter,mechanical_pipe,pressurized_tube,thermodynamic_conductor} @ultimate_universal_cable !big =The thickest | Atomic Alloy does it."""),
    ('right', 'energy_tablet', 50, [('mekanism:energy_tablet', 4)], """
        any {basic,advanced,elite,ultimate}_energy_cube @basic_energy_cube =&aRoom for all of it | Stores power. Set which sides give and which take.
        any {basic,advanced,elite,ultimate}_fluid_tank @basic_fluid_tank =Tanks | Carry it like a bucket, if you switch its mode.
        any {basic,advanced,elite,ultimate}_chemical_tank @basic_chemical_tank =Gas tanks | For anything lighter than water.
        any {basic,advanced,elite,ultimate}_bin @basic_bin =Bins | A great deal of one thing. Hit it to take some out.
        personal_chest | Only you can open it, even from your hand.
        personal_barrel | The same as a barrel.
        dynamic_tank x8 !big | Build a hollow box up to 18 wide. The larger, the more it holds.
        dynamic_valve x2 | The way in and out.
        structural_glass x4 | Windows for every large build in Mekanism.
        cardboard_box | Pick up a whole machine with all inside, and set it down somewhere else.
        induction_casing x8 !big | The same kind of box, for power.
        induction_port x2 | In and out.
        any {basic,advanced,elite,ultimate}_induction_cell @basic_induction_cell =Cells | Decide how much it stores.
        any {basic,advanced,elite,ultimate}_induction_provider @basic_induction_provider =Providers | Decide how fast it gives.
        ultimate_energy_cube <basic_energy_cube_any !big | The largest of the four."""),
    ('left', 'energy_tablet', 100, [('mekanism:bio_fuel', 64)], """
        mekanismgenerators:heat_generator =&aPower | Burns anything, and gains a little from lava around it.
        mekanismgenerators:wind_generator | The higher it stands, the more it gives.
        mekanismgenerators:solar_generator | Quiet and free, as long as it is day.
        mekanismgenerators:advanced_solar_generator | Follows the sun.
        bio_fuel x16 | Plants, crushed.
        mekanismgenerators:bio_generator | Burns plants.
        mekanismgenerators:gas_burning_generator !big | Burns hydrogen, and ethene far better.
        fuelwood_heater <^ | Makes heat out of whatever burns.
        resistive_heater | Makes heat out of power.
        superheating_element x4 | The hot plate inside a boiler.
        boiler_casing x8 !big | Heat and water in, steam out.
        boiler_valve x2 | The way in and out.
        pressure_disperser x4 | Divides steam from water, in boilers and turbines.
        mekanismgenerators:turbine_casing x8 !big | Steam in, power out.
        mekanismgenerators:turbine_rotor | Stack them up in the middle. Two blades go on each.
        mekanismgenerators:turbine_blade x2 | More blades, more power.
        mekanismgenerators:rotational_complex | On top of the rotors.
        mekanismgenerators:electromagnetic_coil x2 | Above the complex. One for every four blades or so.
        mekanismgenerators:turbine_vent x4 | Lets the used steam out.
        mekanismgenerators:turbine_valve x2 | Steam in and power out.
        mekanismgenerators:saturating_condenser x2 | Turns the steam back to water."""),
    ('right', 'steel_casing', 100, [('mekanism:basic_pressurized_tube', 32)], """
        electrolytic_separator =&aGases | Splits water into hydrogen and oxygen, brine into sodium and chlorine.
        electric_pump | Drinks from a lake below it.
        rotary_condensentrator | Turns gas to liquid, and back.
        chemical_oxidizer | Turns sulfur and such into gas.
        chemical_infuser | Joins two gases.
        pressurized_reaction_chamber !big | A thing, a liquid and a gas become something else. Plastic starts here.
        any #c:gems/fluorite @fluorite_gem x4 =Fluorite | From an ore deep down.
        any #c:dusts/sulfur @dust_sulfur x4 =Sulfur | For acids.
        substrate x4 | Bio Fuel, water and hydrogen, in the reaction chamber.
        hdpe_pellet x4 | From ethene and substrate.
        hdpe_sheet x4 !big | Light, strong plastic.
        thermal_evaporation_block x8 <^ | A tower that dries water to brine, and brine to lithium. The sun helps.
        thermal_evaporation_controller | One, near the foot of the tower.
        thermal_evaporation_valve x2 | In and out.
        solar_neutron_activator !big | Changes gases by sunlight.
        isotopic_centrifuge | Divides one uranium from another.
        fluidic_plenisher | Fills a hole with liquid, all the way.
        nutritional_liquifier | Turns food to paste, for a Canteen or a MekaSuit.
        canteen | Drink your dinner."""),
    ('left', 'elite_control_circuit', 250, [('mekanism:hazmat_mask', 1), ('mekanism:hazmat_gown', 1), ('mekanism:hazmat_pants', 1), ('mekanism:hazmat_boots', 1)], """
        any hazmat_{mask,gown,pants,boots} @hazmat_gown =&aDangerous things | Wear all four before you touch anything that glows.
        geiger_counter | Shows how bad it is here.
        dosimeter | Shows how much of it is in you.
        mekanismgenerators:fission_reactor_casing x8 !big | A box of fuel rods. Cool it with water or sodium. Too hot, and there will be no base.
        mekanismgenerators:fission_fuel_assembly x4 | Rods in the middle, stacked up.
        mekanismgenerators:control_rod_assembly | On top of each stack.
        mekanismgenerators:fission_reactor_port x4 | Fuel and coolant in, steam and waste out.
        mekanismgenerators:fission_reactor_logic_adapter !big | Have it shut the reactor off when it grows hot. Do not go without.
        mekanismgenerators:reactor_glass x4 | A window you may want to look through.
        radioactive_waste_barrel | Waste fades away in it, very slowly.
        pellet_plutonium | Waste through a centrifuge, then with water and fluorite dust.
        pellet_polonium !big | Waste in sunlight, then with fluorite dust and water.
        reprocessed_fissile_fragment | Plutonium turned back to fuel.
        sps_casing x8 !big | The great ring. It turns polonium into antimatter with a great deal of power.
        sps_port x3 | In and out.
        supercharged_coil x2 | Feeds power into it from the side.
        pellet_antimatter !big | The rarest thing in Mekanism.
        antiprotonic_nucleosynthesizer !big | Turns one thing into another with antimatter."""),
    ('right', 'elite_control_circuit', 250, [('mekanism:pellet_polonium', 2)], """
        laser =&aLight and stars | Digs, burns, and carries power as a beam.
        laser_amplifier | Stores the light of many lasers, and lets it go at once.
        laser_tractor_beam | Digs, and catches what falls.
        mekanismgenerators:hohlraum | A tiny gold shell. Fill it with fuel and it lights a star.
        mekanismgenerators:fusion_reactor_frame x8 !big | A round cage, for a star.
        mekanismgenerators:fusion_reactor_controller | On top, in the middle.
        mekanismgenerators:fusion_reactor_port x4 | Deuterium and tritium in, power out.
        mekanismgenerators:laser_focus_matrix | The spot where the lasers meet. Heat it to 100 million degrees.
        mekanismgenerators:fusion_reactor_logic_adapter | For redstone."""),
    ('left', 'teleportation_core', 250, [('mekanism:teleportation_core', 1)], """
        teleporter =&aFar and wide | Build a gate with frames. Name it, and go.
        teleporter_frame x9 | The gate.
        portable_teleporter | Go to a gate from anywhere.
        quantum_entangloporter !big | Moves things, liquids, gas, heat and power between two places. No line at all.
        qio_drive_array <^ !big | A store with no cables. All blocks with the same frequency share it.
        qio_drive_base | The first drive.
        qio_dashboard | See and take what is stored, with a crafting window.
        qio_importer | Puts in.
        qio_exporter | Takes out.
        qio_redstone_adapter | Gives a signal by how much there is.
        portable_qio_dashboard | All of it, in your pocket.
        qio_drive_hyper_dense | More room.
        qio_drive_time_dilating | More still.
        qio_drive_supermassive !big | Sixteen billion things.
        dimensional_stabilizer <^ | Keeps the chunks around it loaded.
        digital_miner !big | Tell it what you want, and it takes that out of the ground without a hole. """),
    ('right', 'energy_tablet', 100, [('mekanism:energy_tablet', 2)], """
        any scuba_mask @scuba_mask =&aFor yourself | With a tank, you breathe under water and in bad air.
        scuba_tank | Fill it with oxygen.
        jetpack !big | Fill it with hydrogen, and up you go.
        jetpack_armored | Up you go, in armour.
        free_runners | No fall hurts you while they are charged.
        free_runners_armored | The same, in armour.
        electric_bow | No arrows are lost. It can shoot fire.
        flamethrower | Burns hydrogen. Smelts blocks and things as well.
        atomic_disassembler !big | One tool for all blocks. It can dig a whole vein.
        hdpe_elytra | Wings that last much longer.
        chargepad | Stand on it to charge all you wear.
        seismic_vibrator <^ | Shakes the ground.
        seismic_reader | Reads what lies below, near a Vibrator.
        robit !big | A small friend. He picks things up, and carries a workshop.
        modification_station <robit | Puts modules into a MekaSuit.
        module_base | An empty module. Each kind does something else.
        mekasuit_helmet !big | The best armour in Mekanism.
        mekasuit_bodyarmor | Flight, shields, and arms that heal.
        mekasuit_pants | Speed, and power from what falls on you.
        mekasuit_boots | Jump over a house, land like a feather.
        meka_tool !big | One tool, with any module you like in it."""),
    ('left', 'basic_control_circuit', 25, [('mekanism:pigment_mixer', 1)], """
        formulaic_assemblicator =&aOdds and ends | Crafts one recipe again and again.
        crafting_formula | The recipe for it.
        industrial_alarm | Loud, red and turning.
        pigment_extractor | Gets the colour out of dyes and flowers.
        pigment_mixer | Mixes two colours.
        painting_machine | Paints anything in any colour.
        salt x4 | From the bed of a river, or from brine."""),
])
IE = ('immersiveengineering', '&6Immersive Engineering', 'immersiveengineering:hammer', 'hammer =&6Immersive Engineering | Large machines that look the part. Build them block by block, then hit the right spot with this hammer and they come to life.', [
    ('right', None, 25, [('immersiveengineering:coal_coke', 16)], """
        manual =&6By the book | Shows every large machine, layer by layer. Keep it at hand.
        wirecutter | Cuts wires, and sheets into wire.
        screwdriver | Turns connectors, and sets the small switches.
        voltmeter | Shows power, and measures distance between two connectors.
        cokebrick x27 =Coke Oven | Three by three by three. Coal and time become coke and creosote.
        coal_coke x8 | Burns twice as long as coal.
        treated_wood_horizontal x16 !big | Planks in creosote. It never rots, and all machines stand on it.
        crate | A chest that keeps its load when you carry it.
        any blastbrick blastbrick_reinforced @blastbrick x27 !big =Blast Furnace | Iron and coke become steel, and slag.
        any #c:ingots/steel @ingot_steel x8 =Steel | At last.
        blastbrick_reinforced x27 | Steel around the bricks. This one can be fed by belts.
        blastfurnace_preheater x2 !big | One on each side, and it works much faster."""),
    ('left', None, 25, [('immersiveengineering:hemp_fiber', 32)], """
        seed =&6Hemp | Break tall grass for it. It grows two blocks high.
        hemp_fiber x9 | For rope and cloth.
        hemp_fabric x4 | For sails, balloons and grips.
        windmill_blade | A quarter of a windmill, or less.
        windmill | Sits on a Dynamo, out in the open.
        windmill_sail x8 | Sails make it catch more wind.
        waterwheel_segment x4 | Wood for the wheel.
        watermill | Water beside it, or falling past. Up to three in a row.
        dynamo !big | Turns their turning into power.
        thermoelectric_generator <^ | Power from hot on one side and cold on the other. Uranium and blue ice do well."""),
    ('right', 'treated_wood_horizontal', 50, [('immersiveengineering:wirecoil_copper', 16)], """
        wirecoil_copper x4 =&6Wires | Low voltage. Use it on one connector, then on the next.
        connector_lv x4 | Puts power into a machine, or takes it out.
        connector_lv_relay x2 | Carries wire on, without a machine.
        capacitor_lv | Stores power. Use the hammer to set the sides.
        wirecoil_electrum x4 | Medium voltage. It hurts when you touch it.
        connector_mv x2 | For electrum.
        connector_mv_relay | For electrum.
        capacitor_mv | Stores ten times as much.
        wirecoil_steel x4 | High voltage. It reaches far, and kills.
        connector_hv x2 | For steel.
        connector_hv_relay | For steel.
        capacitor_hv !big | Stores the most.
        transformer | Between copper and electrum.
        transformer_hv | Between electrum and steel.
        current_transformer | Counts the power passing through.
        breaker_switch | Pull the lever, and the line is dead.
        redstone_breaker | The same, by redstone.
        wirecoil_electrum_ins <wirecoil_electrum x2 =Safe to touch | Copper and electrum come insulated too.
        razor_wire | Hurts, and more so with power in it.
        tesla_coil !big | Lightning for everyone nearby. Wear Faraday armour.
        any armor_faraday_{helmet,chestplate,leggings,boots} @armor_faraday_chestplate =Safe inside | All four, and lightning goes around you."""),
    ('left', 'treated_wood_horizontal', 50, [('immersiveengineering:component_iron', 8)], """
        component_iron x4 =&6Parts | Copper and iron sheets.
        component_steel x4 | Copper and steel.
        basic_engineering x2 | The simplest machine block.
        light_engineering x4 !big | Most machines are built around these.
        heavy_engineering x2 | For those that push hard.
        rs_engineering x2 | The side with the controls.
        generator x2 | For those that make power.
        radiator x4 | For those that grow hot.
        coil_lv x2 | Wire, wound up.
        coil_mv x2 | More of it.
        coil_hv | The most.
        workbench !big | Turns blueprints into parts, and puts upgrades in tools.
        blueprint | A plan. There are several, for parts, moulds and cartridges.
        light_bulb | Glass, paper and copper wire.
        electron_tube x2 | Glass, nickel and redstone.
        component_electronic x2 | For anything that thinks.
        circuit_board x2 | Plastic and copper.
        component_electronic_adv | For anything that thinks fast.
        circuit_table | Makes small logic boards.
        logic_unit | Runs them, over bundled wires.
        toolbox | Carries tools and wire, and stands where you put it."""),
    ('right', 'light_engineering', 100, [('immersiveengineering:mold_plate', 1)], """
        conveyor_basic x8 =&6On the move | Moves things, animals and you. Many kinds follow from this one.
        conveyor_redstone | Stops by redstone.
        any conveyor_{vertical,splitter,dropper,extract} @conveyor_splitter =All kinds of belts | Up a wall, split in two, down a hole, out of a chest.
        hatch | A small door for things.
        sorter | Sends each thing out of the side you choose.
        item_batcher | Lets a recipe through only when it is complete.
        any chute_{iron,steel,aluminum,copper} @chute_iron x2 =Straight down | Sheet metal, and gravity.
        turntable | Turns what is on it, a quarter each time.
        fluid_pipe x8 | One kind of pipe for all liquids.
        fluid_pump | Moves far more with power. It drinks from a pool below.
        fluid_placer | Pours a liquid out into the world.
        fluid_sorter | Sends each liquid where it belongs.
        pipe_valve | One way only, or shut by redstone.
        wooden_barrel | Twelve buckets.
        metal_barrel | For hot liquids too.
        jerrycan | Ten buckets in one hand.
        reinforced_crate | A blast does not touch it."""),
    ('left', 'heavy_engineering', 100, [('immersiveengineering:component_steel', 8)], """
        mold_plate =&6Large machines | For the Metal Press: five blocks of conveyor, piston and steel, and it makes sheets.
        mold_rod | Makes rods in the press.
        mold_wire | Makes wire.
        mold_gear | Makes gears.
        any mold_{bullet_casing,packing_4,packing_9,unpacking} @mold_packing_9 =More moulds | Casings, and packing or unpacking of blocks.
        steel_scaffolding_standard x16 !big | Machines stand in it. The manual shows a Crusher, a Sawmill and an Arc Furnace.
        slab_steel_scaffolding_standard x4 =Low and strong | For the Bottling Machine, Mixer and Assembler.
        sawblade | Goes into the Sawmill, or in your hands.
        graphite_electrode x3 !big | Three light the Arc Furnace. It makes alloys, and recycles tools.
        furnace_heater | Heats furnaces beside it with power.
        cloche !big | Grows one crop under glass, with a lamp and water.
        fertilizer x4 | Saltpeter, slag and sulfur.
        charging_station | Charges tools and packs.
        sample_drill <steel_scaffolding_standard | Shows what lies under the land here. An Excavator digs it out, without end.
        survey_tools | A cheaper way to find out.
        any storage_steel sheetmetal_steel @sheetmetal_steel x16 =Sheet metal | For Silos, Tanks, Diesel Generators and the rest.
        ersatz_leather <^ | Cloth and plastic resin. No cow was harmed."""),
    ('right', 'component_electronic', 50, [('immersiveengineering:wirecoil_redstone', 8)], """
        wirecoil_redstone x4 =&6Signals | Carries 16 colours of redstone in one thin line.
        connector_redstone x2 | Each has a colour, and gives or takes.
        connector_probe | Reads how full a machine is.
        connector_bundled | Joins with the bundled cables of other mods.
        redstone_switchboard | Swaps one colour for another.
        redstone_state_cell | Remembers on and off.
        redstone_timer | A beat you can set.
        machine_interface | Reads all sorts of things from a machine.
        siren | Everyone should know.
        connector_structural x2 | Ropes and steel cables, for the looks and for the Skyhook.
        wirecoil_structure_rope x2 | Strong rope.
        skyhook !big | Slide along any wire, high above your base.
        any toolupgrade_skyhook_{insulation,mace,slope} @toolupgrade_skyhook_slope =A better hook | Climb, hit hard, or touch live wires.
        electromagnet <^ | Pulls things and monsters.
        floodlight | Lights up all you point it at.
        cagelamp | A small lamp with a cage.
        fluorescent_tube | Shines near a Tesla Coil. Or hit someone with it."""),
    ('left', 'workbench', 100, [('immersiveengineering:drillhead_iron', 1)], """
        wooden_grip =&6Tools | For everything with a handle.
        drill !big | Digs three by three, and runs on biodiesel.
        drillhead_iron | A head for it.
        drillhead_steel | A better head.
        any toolupgrade_drill_{capacity,damage,fortune,lube,waterproof} @toolupgrade_drill_damage =A better drill | Faster, larger, under water, or more from every ore.
        buzzsaw <wooden_grip | Fells whole trees.
        grindingdisk | Turns it against metal.
        rockcutter | Turns it against stone, with Silk Touch.
        toolupgrade_buzzsaw_spareblades | Carry two more.
        revolver <wooden_grip !big | Eight shots.
        any gunpart_{barrel,drum,hammer} @gunpart_barrel =By chance | Each part is a little different, and villagers sell the good ones.
        empty_casing x8 | Pressed out of copper.
        bullet_casull x8 | The plain shot.
        any bullet_{armor_piercing,silver,he,homing,potion,flare,buckshot,dragons_breath,wolfpack,firework} @bullet_homing =Special shots | Silver for the undead, fire for the rest. Ten kinds.
        speedloader | Eight at once.
        any toolupgrade_revolver_{bayonet,electro,magazine} @toolupgrade_revolver_magazine =A better revolver | More shots, a blade, or sparks.
        railgun <wooden_grip !big | Throws iron rods through anything.
        any toolupgrade_railgun_{capacitors,scope} @toolupgrade_railgun_scope =A better Railgun | See further, or shoot sooner.
        chemthrower <wooden_grip | Sprays any liquid. Some burn.
        any toolupgrade_chemthrower_{focus,multitank} @toolupgrade_chemthrower_focus =A better sprayer | Narrower, or three liquids at once.
        shield <wooden_grip | Steel in front of you.
        any toolupgrade_shield_{flash,magnet,shock} @toolupgrade_shield_shock =A better shield | Light, sparks, or a pull that brings it to your hand.
        powerpack <^ | Power for what you hold, on your back.
        any toolupgrade_powerpack_{antenna,induction,magnet,tesla} @toolupgrade_powerpack_antenna =A better pack | Charge from a wire above you, and more.
        glider | Jump off something high.
        maintenance_kit | Change tools without a workbench.
        turret_gun | A revolver that aims by itself.
        turret_chem | A sprayer that does."""),
])
P7 = '{starter,basic,hardened,blazing,niotic,spirited,nitro}'
def tiers(what, each): return '\n'.join(f'        {what}_{t}{" !big" if t == "nitro" else ""} | {x}' for t, x in zip(('basic', 'hardened', 'blazing', 'niotic', 'spirited', 'nitro'), each))
POWAH = ('powah', '&cPowah', 'powah:energizing_orb', 'dielectric_paste x8 =&cPowah | Coal, clay and lava. All of Powah is about power: making it, storing it, and moving it. Every block comes in seven tiers.', [
    ('right', None, 25, [('powah:dielectric_paste', 16)], """
        book =&cThe start | Its own small manual.
        dielectric_rod x4 | Iron bars and paste.
        dielectric_casing x2 | The body of every block.
        capacitor_basic_tiny x2 | For the starter tier.
        capacitor_basic x2 | For the basic tier.
        capacitor_basic_large x2 | For all that follow.
        wrench | Sets sides, and links rods to an orb."""),
    ('left', 'dielectric_casing', 100, [('powah:steel_energized', 8)], """
        energizing_orb !big =&cThe orb | Lay things in it. Rods around it shoot power into them.
        energizing_rod_starter x2 | Up to four blocks away. Link it with a wrench.
        steel_energized x4 | Iron and gold.
        crystal_blazing x2 | A blaze rod.
        crystal_niotic x2 | A diamond.
        crystal_spirited x2 | An emerald.
        crystal_nitro !big | A Nether Star, two blocks of redstone and a Blazing Crystal block.
        ender_core x2 <^ | An Eye of Ender with casing and paste rods.
        dry_ice x4 | Two blue ice.
        charged_snowball | Throw it. It calls lightning.
        uraninite x4 | From its ore. An ore in the orb gives more."""),
    ('right', 'capacitor_basic_large', 100, [('powah:capacitor_basic_large', 2)], """
        capacitor_hardened x2 =&cSix steps up | Energized Steel inside. The next tier of all blocks starts with its capacitor.
        capacitor_blazing x2 | With a Blazing Crystal.
        capacitor_niotic x2 | With a Niotic one.
        capacitor_spirited x2 | With a Spirited one.
        capacitor_nitro x2 !big | With a Nitro one. That is the last."""),
    ('left', 'dielectric_casing', 100, [('minecraft:coal_block', 16)], '        furnator_starter =&cFurnators | Burn coal, wood, anything.\n' + tiers('furnator', ['Three times the coal, three times the power.', 'Give it blocks of coal.', 'Hot.', 'Hotter.', 'Very hot.', 'Hardly any fire is worth this one.'])),
    ('right', 'dielectric_casing', 100, [('minecraft:lava_bucket', 1)], '        magmator_starter =&cMagmators | Drink lava, and other hot liquids.\n' + tiers('magmator', ['Pipe it in from the Nether.', 'A Crucible helps.', 'It wants a stream now.', 'A river.', 'A sea.', 'The Nether will miss it.'])),
    ('left', 'dielectric_casing', 100, [('powah:dry_ice', 8)], '        thermo_generator_starter =&cThermo Generators | Something hot below, something cold inside. It never uses up the heat.\n' + tiers('thermo_generator', ['Magma or lava below, water inside.', 'The colder the liquid, the better.', 'A block of Blazing Crystal is hot.', 'A block of Uraninite is hotter.', 'Dry Ice beside cools it more.', 'Quiet, and it runs for ever.'])),
    ('right', 'dielectric_casing', 100, [('powah:photoelectric_pane', 4)], """
        photoelectric_pane x2 =&cSunlight | Lapis under glass.
        solar_panel_starter | Needs a clear sky.\n""" + tiers('solar_panel', ['A little more.', 'A roof of them adds up.', 'Bright.', 'Brighter.', 'Brighter still.', 'A lens of the Ender kind lets it see the sun through a roof.']) + """
        lens_of_ender | Use it on a panel, and it needs no sky."""),
    ('left', 'uraninite', 250, [('powah:uraninite', 32)], '        reactor_starter x36 =&cReactors | 36 blocks build one, three by three and four high. Uraninite, coal, redstone and something cold.\n' + tiers('reactor', ['Use one tier on the next lower to raise it where it stands.', 'It uses its fuel better when it is cold.', 'Coal makes it hot, redstone makes it strong.', 'Dry Ice keeps it cool.', 'Nearly there.', 'Among the strongest you can build.']).replace(' |', ' x36 |')),
    ('right', 'dielectric_casing', 50, [('powah:energy_cable_basic', 16)], '        energy_cable_starter x4 =&cCables | Use a wrench to set each end.\n' + tiers('energy_cable', ['Thicker.', 'Thicker still.', 'For the first reactors.', 'For large ones.', 'Hardly ever full.', 'Never full.'])),
    ('left', 'dielectric_casing', 50, [('powah:battery_basic', 1)], '        energy_cell_starter =&cCells | Store power, and keep it when you move them.\n' + tiers('energy_cell', ['Four times as much.', 'And more.', 'And more.', 'And more.', 'And more.', 'A lake of it.']) + """
        battery_starter <^ | A battery for your pocket. It charges what you carry.
        any battery_{basic,hardened,blazing,niotic,spirited} @battery_hardened =Better batteries | Each tier holds more.
        battery_nitro !big | Holds more than most rooms."""),
    ('right', 'ender_core', 100, [('powah:ender_core', 2)], """
        ender_cell_starter =&cWithout a cable | A store that is in many places at once. All with the same channel share it.
        any ender_cell_{basic,hardened,blazing,niotic,spirited} @ender_cell_hardened =More channels | Better ones hold more and know more channels.
        ender_cell_nitro !big | The best of them.
        ender_gate_starter <^ | A thin plate that does the same against a machine.
        any ender_gate_{basic,hardened,blazing,niotic,spirited} @ender_gate_hardened =Faster gates | More at a time.
        ender_gate_nitro !big | The best of them.
        blank_card <^ | For the next one.
        binding_card | Binds it to a player.
        binding_card_dim | This one works in all dimensions.
        aerial_pearl | A pearl in bars. A zombie gives it something.
        player_aerial_pearl | It knows people now.
        player_transmitter_starter | Charges what a player wears, wherever they are.
        any player_transmitter_{basic,hardened,blazing,niotic,spirited} @player_transmitter_hardened =Stronger transmitters | More power, more cards.
        player_transmitter_nitro !big | The best of them.
        energy_hopper_starter <energy_cell_starter | Charges what lies in a chest beside it.
        any energy_hopper_{basic,hardened,blazing,niotic,spirited,nitro} @energy_hopper_hardened =Faster hoppers | Up to nitro.
        energy_discharger_starter <energy_cell_starter | Gets the power out of batteries and tools.
        any energy_discharger_{basic,hardened,blazing,niotic,spirited,nitro} @energy_discharger_hardened =Faster dischargers | Up to nitro."""),
])
ORI = ('oritech', '&3Oritech', 'oritech:laser_arm_block', 'basic_generator_block =&3Oritech | Machines that move while they work. They grow with add-ons, and lasers do the hard part.', [
    ('right', None, 50, [('oritech:machine_plating_block', 16)], """
        wrench =&3The first line | Sets pipes, and picks machines up.
        any machine_plating_block iron_plating_block nickel_plating_block @machine_plating_block x4 =Plating | Steel over stone. In nearly every machine.
        machine_core_1 x4 | Machines larger than one block have empty spots. Fill them with cores.
        machine_core_2 x4 | Better cores let you add more add-ons.
        powered_furnace_block | Smelts on power.
        pulverizer_block !big | Two dusts from an ore.
        fragment_forge_block | Clumps and gems on the side. More from every ore.
        magnetic_coil x2 | Iron, wound up.
        motor x2 | In whatever turns.
        foundry_block !big | Melts two metals into one.
        centrifuge_block | Spins things apart. With a Fluid Add-on it can wash.
        assembler_block | Four things in, one fine part out.
        cooler_block | Freezes liquids to ingots and ice.
        atomic_forge_block !big | Needs no cable, but a laser."""),
    ('left', None, 50, [('oritech:energy_pipe', 16)], """
        energy_pipe x8 =&3Lines | Carries power.
        fluid_pipe x8 | Carries liquids.
        item_pipe x8 | Carries things. Use a wrench on an end to pull.
        transparent_item_pipe | See them go by.
        any framed_{energy_pipe,fluid_pipe,item_pipe} @framed_item_pipe =Framed | Pipes you can walk on.
        any {energy,fluid,item}_pipe_duct_block @item_pipe_duct_block =In the wall | Pipes that are a whole block.
        item_filter_block | Only what is on the list.
        pipe_booster_block | Makes a pipe faster.
        superconductor x4 !big | Power without any limit worth naming.
        power_pole_block | Carries power far, over the air.
        small_storage_block | A battery you can carry.
        large_storage_block !big | A very large battery.
        small_tank_block | A tank you can carry.
        charger_block | Fills tools with power or fuel."""),
    ('right', 'magnetic_coil', 100, [('oritech:plastic_sheet', 8)], """
        lava_generator_block =&3Power | Drinks lava.
        bio_generator_block | Burns plants and biomass.
        fuel_generator_block | Burns what a refinery makes.
        steam_engine_block | Steam in, power out. A Boiler Add-on makes other generators give steam.
        steam_boiler_addon | This one.
        big_solar_panel_block !big | Follows the sun. The better its cores, the more it gives.
        basic_battery <^ | A small battery.
        advanced_battery | A better one.
        still_oil_bucket <^ =Oil | Pools of it lie in the desert, and deep down.
        pump_block | Drinks a lake or an oil well dry.
        refinery_block !big | Divides oil into its parts.
        refinery_module_block x2 | Set them on top, for more parts at once.
        plastic_sheet x4 | A light, bright sheet.
        carbon_fibre_strands x4 | Strong thread.
        silicon x4 | For circuits.
        processing_unit x2 | A small brain.
        advanced_computing_engine | A large one."""),
    ('left', 'assembler_block', 100, [('oritech:adamant_ingot', 4)], """
        electrum_ingot x4 =&3Metals | Gold and silver, or gold and redstone, in the Foundry.
        adamant_ingot x4 | Nickel and diamond.
        biosteel_ingot x4 | Iron and living matter.
        energite_ingot x4 | Nickel and Fluxite.
        duratium_ingot x4 !big | Adamant and netherite. It hardly ever breaks.
        fluxite x4 <^ | Shine a laser on budding amethyst, and gather what grows.
        flux_gate x2 | A door for power.
        enderic_compound x4 | Dust of the End.
        enderic_lens x2 | It bends light.
        dubios_container | Something is in it. Do not ask.
        ion_thruster | Pushes, with light.
        prometheum_ingot !big | The metal of the last machines.
        heisenberg_compensator x2 !big | So you know both where it is and how fast.
        overcharged_crystal | A crystal with too much in it."""),
    ('right', 'machine_core_2', 100, [('oritech:machine_speed_addon', 2)], """
        machine_speed_addon x2 =&3Add-ons | Set it on one of the free spots of a machine. Faster, for more power.
        machine_efficiency_addon | Uses less.
        machine_capacitor_addon | Holds more power.
        machine_acceptor_addon | Takes in power faster, also from the side.
        machine_yield_addon !big | More comes out.
        machine_fluid_addon | For machines that can use a liquid.
        machine_inventory_proxy_addon | Lets a pipe reach one slot.
        machine_redstone_addon | Turns it on and off, and tells you how it is doing.
        machine_extender x2 | More spots for more add-ons.
        capacitor_addon_extender | An extender with a battery in it.
        machine_processing_addon | A second chamber works beside the first.
        machine_burst_addon | Saves up, then works very fast for a while.
        crop_filter_addon <^ | Only ripe crops.
        machine_silk_touch_addon | Blocks come out whole.
        quarry_addon | Turns a laser or destroyer into a quarry.
        machine_hunter_addon | The laser looks for animals and monsters.
        machine_ultimate_addon !big | Speed and thrift in one.
        shrinker_block | Presses add-ons into one small block."""),
    ('left', 'machine_core_2', 100, [('oritech:machine_core_3', 4)], """
        machine_core_3 x4 =&3Better cores | Improved.
        machine_core_4 x4 | Advanced.
        machine_core_5 x4 | Elite.
        machine_core_6 x4 | Ultra.
        machine_core_7 x4 !big | Ultimate. The most add-ons a machine can have.
        laser_arm_block <^ !big | The heart of Oritech. It digs, charges machines, grows crystals and fights.
        target_designator | Points the laser at a place.
        machine_frame_block x16 | Build a square of it, and the next three work inside.
        placer_block | Plants and sets blocks.
        destroyer_block | Reaps and breaks.
        fertilizer_block | Waters and feeds the field.
        treefeller_block | Fells the tree in front of it.
        deep_drill_block !big | Stands on a bedrock node, and digs there for ever.
        drone_port_block | Two ports, and a drone flies your goods between them.
        unstable_container | A box that may hold a black hole. Or not."""),
    ('right', 'laser_arm_block', 250, [('oritech:superconductor', 8)], """
        enchanter_block =&3Souls | Enchants what you want, for a price.
        enchantment_catalyst_block | Lifts an enchantment above its limit.
        spawner_controller_block !big | Makes monsters out of the souls it gathers.
        spawner_cage_block x4 | The cage around it.
        accelerator_controller <^ !big | A ring of guides and motors. Shoot two things at each other and see.
        accelerator_ring x8 | The way around.
        accelerator_motor x2 | Each pushes a little more.
        accelerator_sensor | Tells how fast it goes.
        particle_collector_block | Catches what flies off, as power."""),
    ('left', 'processing_unit', 250, [('oritech:reactor_vent', 4)], """
        reactor_controller =&3The reactor | One in the wall. A box, as large as you like.
        reactor_wall x16 | The box.
        reactor_rod x2 | One rod. Rods beside each other help each other, and grow hotter.
        reactor_double_rod | Two in one.
        reactor_quad_rod !big | Four in one.
        reactor_vent x4 | Lets heat out.
        reactor_heat_pipe x4 | Leads it to a vent.
        reactor_condenser | Takes up heat, and needs ice.
        reactor_reflector x2 | Makes the rod beside it work harder.
        reactor_fuel_port x2 | Above each rod.
        reactor_absorber_port | Feeds the absorbers.
        reactor_energy_port !big | The way out.
        reactor_redstone_port | Turn it off when it gets hot."""),
    ('right', 'motor', 100, [('oritech:unholy_intelligence', 1)], """
        hand_drill =&3For yourself | Digs fast, on power.
        chainsaw | Fells trees, and more.
        electric_mace !big | Fall on something with it.
        promethium_pickaxe !big | Three by three, silk or not. Never wears out.
        promethium_axe | The same, for trees.
        exo_helmet <^ | Powered armour.
        exo_chestplate !big | With a jetpack version.
        exo_leggings | Runs with you.
        exo_boots | No more falling.
        jetpack | Fuel or power, up it goes.
        augment_application_block <^ !big | Sit down, and become a little more than you were.
        simple_augment_station | The first research.
        advanced_augment_station | Better research.
        arcane_augment_station | Strange research."""),
])
PNC = ('pneumaticcraft', '&7PneumaticCraft', 'pneumaticcraft:pressure_gauge', 'any #c:ingots/compressed_iron @ingot_iron_compressed x16 =&7PneumaticCraft | Blow up iron on the ground, and it comes back harder. Here nothing runs on power: it all runs on air under pressure.', [
    ('right', None, 50, [('pneumaticcraft:pressure_tube', 16)], """
        pressure_tube x8 =&7Under pressure | Carries air. Too much of it, and the tube bursts.
        air_compressor | Burns coal and presses air.
        manual_compressor | Your own legs do the work.
        pressure_gauge | How much is in there?
        manometer | Hold it and point it at a machine: pressure, heat and more.
        pneumatic_wrench !big | Turns and takes down everything. Fill it with air first.
        reinforced_stone x16 | Stone and compressed iron. No blast breaks it.
        any reinforced_pressure_tube advanced_pressure_tube @reinforced_pressure_tube x4 =Stronger tubes | Reinforced ones hold ten bar, advanced ones twenty.
        liquid_compressor | Burns liquid fuel, and gives more.
        advanced_air_compressor !big | For high pressure. It grows hot, so cool it.
        advanced_liquid_compressor | High pressure from liquid fuel.
        electrostatic_compressor | Waits for lightning.
        solar_compressor | Presses air by sunlight.
        thermal_compressor | Hot on one side, cold on the other.
        flux_compressor | Turns power into air.
        pneumatic_dynamo | Turns air into power."""),
    ('left', 'pressure_tube', 100, [('pneumaticcraft:reinforced_stone', 32)], """
        pressure_chamber_wall x16 =&7Pressure Chamber | A hollow box, three to five wide. Under pressure, what lies in it changes.
        pressure_chamber_glass x4 | See what happens.
        pressure_chamber_valve | The way in for the air.
        pressure_chamber_interface x2 | Passes things in and out without losing pressure.
        compressed_iron_block x2 | In the chamber, no blast needed.
        any #pneumaticcraft:plastic_sheets plastic @plastic x8 !big =Plastic | From oil, in the end. The next lines show how.
        vacuum_pump | Takes the air out. Some recipes want less than nothing.
        etching_tank | A bath of acid for circuit boards.
        uv_light_box | Light prints a circuit on a blank board.
        empty_pcb | A blank board.
        unassembled_pcb | After light and acid.
        capacitor x4 | Made in the chamber.
        transistor x4 | Made in the chamber.
        printed_circuit_board x2 !big | The brain of all the rest."""),
    ('right', 'pressure_tube', 100, [('pneumaticcraft:small_tank', 2)], """
        gas_lift =&7Oil | Set it over an oil lake, with Drill Pipes below, and it drinks the lake up.
        drill_pipe x16 | One for each block down.
        seismic_sensor | Finds oil below you. Listen.
        refinery | Heat the oil, and it comes apart.
        refinery_output x4 !big | Two to four on top of each other. With four: diesel, kerosene, gasoline and gas.
        thermopneumatic_processing_plant !big | Heat, pressure and a liquid. Makes plastic, lubricant and better fuel.
        fluid_mixer | Stirs two liquids together.
        kerosene_lamp | A large, warm light.
        any {small,medium,large,huge}_tank @medium_tank =Tanks | Stack them, and they join.
        liquid_hopper | A hopper for liquids.
        heat_pipe x4 <^ | Leads heat from here to there.
        heat_sink x2 | Lets it out into the air. Vortex Tubes blow on it.
        vortex_tube | Air goes in, hot comes out on one side and cold on the other.
        thermal_lagging x4 | Keeps the heat in."""),
    ('left', 'pneumatic_wrench', 50, [('pneumaticcraft:pressure_tube', 16)], """
        safety_tube_module =&7On the tube | Lets air out before it bursts.
        pressure_gauge_module | Shows the pressure, and gives a signal.
        flow_detector_module | Turns as the air goes by.
        air_grate_module | Pushes things away, or pulls them in.
        regulator_tube_module | Lets only so much through.
        charging_module | Fills tools in the chest before it.
        redstone_module | Sixteen signals through one tube.
        thermostat_module | Watches the heat.
        logistics_module | Moves goods between chests, with frames on them.
        vacuum_module | Makes a little vacuum.
        module_expansion_card | Lets a module do its best."""),
    ('right', 'pneumatic_wrench', 50, [('pneumaticcraft:air_canister', 2)], """
        omnidirectional_hopper =&7Goods | Pulls and pushes to any side, up as well.
        elevator_base x4 | Up to four by four, and you ride on it.
        elevator_frame x8 | Beside it, all the way up.
        elevator_caller | Name the floors.
        charging_station !big | Fills your tools with air, and puts upgrades in them.
        air_cannon | Shoots things to a chest far away.
        reinforced_chest | No blast opens it.
        smart_chest !big | Sorts, pulls in, pushes out, and closes slots.
        display_table | Shows one thing nicely.
        aphorism_tile | Write as much as fits.
        vacuum_trap | Catches monsters for a spawner of your own.
        spawner_extractor | Takes the core out of a spawner.
        pressurized_spawner | Uses that core, and air.
        tag_workbench | Finds and copies tags.
        universal_sensor !big | Notices players, monsters, weather and much more.
        security_station | Locks everything around it. It can be hacked, too.
        sentry_turret | Guards your door."""),
    ('left', 'printed_circuit_board', 250, [('pneumaticcraft:programming_puzzle', 64)], """
        programmer !big =&7Drones | Lay puzzle pieces side by side, and a drone does what they say.
        programming_puzzle x32 | Each step needs one.
        drone !big | It flies, digs, builds, fights and carries.
        programmable_controller | A drone that never leaves home.
        gps_tool | Remembers a spot.
        gps_area_tool | Remembers a whole area.
        logistics_drone <drone | Carries goods between frames, with no program.
        harvesting_drone | Reaps and plants the field around it.
        guard_drone | Fights what comes near.
        collector_drone | Picks up what lies about.
        amadron_tablet !big | A shop that delivers by drone. Anyone can sell there.
        drone_interface | Lets a computer steer a drone.
        remote | Your own buttons on a screen, for all your drones."""),
    ('right', 'printed_circuit_board', 250, [('pneumaticcraft:printed_circuit_board', 2)], """
        assembly_controller =&7Assembly | Arms and lasers, working together on one table.
        assembly_platform | The table.
        assembly_io_unit_import | Brings things in.
        assembly_io_unit_export | Takes them out.
        assembly_drill | Drills.
        assembly_laser | Cuts.
        any assembly_program_{drill,laser,drill_laser} @assembly_program_drill_laser !big =Programs | Put one in the controller."""),
    ('left', 'printed_circuit_board', 250, [('pneumaticcraft:speed_upgrade', 2)], """
        compressed_iron_chestplate =&7What to wear | Hard, and heavy enough to keep you standing.
        pneumatic_helmet !big | Shows things, monsters, places and pressure. Everything else is an upgrade.
        pneumatic_chestplate | Holds the air for the rest.
        pneumatic_leggings | Run faster, jump higher.
        pneumatic_boots | Fly, stomp and climb.
        speed_upgrade x4 <^ =Upgrades | Faster. Fits in nearly everything.
        volume_upgrade x4 | More air.
        range_upgrade | Reaches further.
        dispenser_upgrade | Lets a machine push things out.
        item_life_upgrade | What it digs stays longer. In boots or tools, it mends them with air.
        security_upgrade | No machine bursts with this in it.
        entity_tracker_upgrade | See monsters through walls.
        coordinate_tracker_upgrade | A line on the ground to where you want to go.
        search_upgrade | Lights up a thing you look for, in every chest.
        jet_boots_upgrade_1 !big | Fly on air. There are five of these.
        jumping_upgrade_1 | Four of these.
        magnet_upgrade | Things come to you.
        scuba_upgrade | Breathe under water.
        night_vision_upgrade | See in the dark.
        armor_upgrade | Harder.
        charging_upgrade | Fills your tools from your chest.
        flippers_upgrade | Swim like a fish.
        stomp_upgrade | Kick with a bang."""),
    ('right', 'charging_station', 100, [('pneumaticcraft:air_canister', 1)], """
        air_canister =&7Tools | Carries air.
        reinforced_air_canister | Carries more.
        jackhammer !big | Digs lines and squares. It wants a drill bit.
        any drill_bit_{iron,compressed_iron,diamond,netherite} @drill_bit_diamond =Drill bits | The better the bit, the harder the stone and the larger the hole.
        vortex_cannon | Shoots a ring of air. Look down and fly.
        minigun !big | Loud.
        gun_ammo | And hungry.
        any gun_ammo_{ap,explosive,freezing,incendiary,weighted} @gun_ammo_incendiary =Special ammo | Fire, ice, blast, or straight through.
        micromissiles | They look for their target.
        camo_applicator | Makes tubes look like the wall behind them.
        logistics_configurator | Sets and removes frames.
        transfer_gadget | Moves things between two chests side by side.
        memory_stick | Stores your levels.
        bandage | Hold still for a moment.
        sourdough_bread | Something to eat, in the end."""),
])
IFO = ('industrialforegoing', '&dIndustrial Foregoing', 'industrialforegoing:pink_slime', 'fluid_extractor =&dIndustrial Foregoing | A tree, a machine and some pink slime. In the end, farms of every kind that run without you.', [
    ('right', None, 50, [('industrialforegoing:plastic', 16)], """
        latex_processing_unit =&dPlastic | Latex from the Extractor and water become rubber.
        tinydryrubber x9 | Nine make one large piece.
        dryrubber x4 | Smelt it.
        plastic x16 !big | For nearly all machines.
        machine_frame_pity x2 | The simplest of four frames.
        dissolution_chamber !big | Eight things and a liquid become one. The better frames are made in it.
        machine_frame_simple x2 | With latex.
        machine_frame_advanced x2 | With Pink Slime.
        machine_frame_supreme !big | With ether gas.
        pink_slime | Drip from a Slaughter Factory, thickened in the chamber.
        pink_slime_ingot x4 | Iron in Pink Slime.
        conveyor x8 <^ | A flat belt. Upgrades change what it does.
        any conveyor_{extraction,insertion,detection,bouncing,dropping,blinking,splitting}_upgrade @conveyor_extraction_upgrade =On the belt | Pull, push, notice, throw, drop or jump.
        any {item,fluid,world}_transporter_type @item_transporter_type =Transporters | Thin plates that send goods on, from side to side.
        straw | Drink a puddle.
        machine_settings_copier | Copies settings."""),
    ('left', 'machine_frame_pity', 100, [('industrialforegoing:fertilizer', 32)], """
        plant_sower =&dField work | Plants what you give it. Each spot can have its own seed.
        plant_gatherer !big | Reaps crops, fells trees and takes the sap.
        plant_fertilizer | Feeds the field.
        hydroponic_bed | A single plant, that grows very fast on ether.
        sewage_composter | Makes fertiliser of what animals leave.
        sewer | Gathers what they leave.
        sludge_refiner | What a gatherer leaves, washed out: sand, clay and more.
        spores_recreator | Grows mushrooms.
        water_condensator | Water from water around it.
        marine_fisher | Fishes for you.
        dye_mixer | Mixes any colour.
        simulated_hydroponic_bed !big | The plant only thinks it grows. The fruit is real.
        hydroponic_simulation_processor | Teach it one plant."""),
    ('right', 'machine_frame_simple', 100, [('minecraft:golden_carrot', 16)], """
        animal_rancher =&dAnimals and monsters | Shears, milks and takes ink.
        animal_feeder | Feeds them, and there will be more.
        animal_baby_separator | Moves the small ones out, or the large ones.
        mob_crusher !big | Hits like a player, so you get everything, and the experience as a liquid.
        mob_slaughter_factory | Turns them into liquid meat and pink slime.
        mob_duplicator !big | Makes more of the one you caught.
        mob_imprisonment_tool | Catch one in it.
        mob_detector | Counts them.
        stasis_chamber | They cannot move, and nothing hurts them. A Wither, for one.
        wither_builder !big | Three skulls and four sand, put together for you.
        meat_feeder | Never eat again."""),
    ('left', 'machine_frame_pity', 100, [('industrialforegoing:biofuel_bucket', 1)], """
        pitiful_generator =&dPower | A little better than nothing.
        bioreactor | Turns plants into Biofuel. The more kinds, the better.
        biofuel_generator !big | Burns it.
        mycelial_furnace <^ | A Mycelial Generator burns one kind of thing. This one takes fuel.
        mycelial_slimey | Slime and milk.
        mycelial_culinary | Food.
        mycelial_potion | Potions.
        mycelial_disenchantment | Enchanted things.
        mycelial_ender | Pearls.
        mycelial_explosive | TNT.
        mycelial_frosty | Ice and snow.
        mycelial_halitosis | Dragon's breath.
        mycelial_magma | Lava and redstone.
        mycelial_pink | All that is pink.
        mycelial_netherstar | Nether Stars.
        mycelial_death | What the undead leave.
        mycelial_rocket | Fireworks.
        mycelial_crimed | Red things of the Nether.
        mycelial_meatallurgic | Meat and metal.
        mycelial_reactor !big | All of them running at once wake this one."""),
    ('right', 'machine_frame_advanced', 250, [('industrialforegoing:white_laser_lens', 1)], """
        laser_drill x4 =&dOut of thin air | Points at a Laser Base, up to four at once.
        ore_laser_base !big | Ores out of nothing. How deep it stands and in which land matters.
        fluid_laser_base | Liquids. Over a Wither in stasis, ether gas.
        any {white,orange,magenta,light_blue,yellow,lime,pink,gray,light_gray,cyan,purple,blue,brown,green,red,black}_laser_lens @white_laser_lens =Lenses | Each colour makes some ores more likely.
        material_stonework_factory <^ | Water and lava, and whatever comes of stone.
        fluid_collector | Picks up liquids.
        fluid_placer | Sets them down.
        block_breaker | Breaks what is before it.
        block_placer | Sets a block before it.
        resourceful_furnace | Smelts, and keeps the experience.
        potion_brewer | Brews all bottles in a row.
        washing_factory !big | Ore and meat. The first step to more from every ore.
        fermentation_station | Let it stand a while. Two, three, four or five for one.
        fluid_sieving_machine | And out it comes."""),
    ('left', 'machine_frame_advanced', 250, [('minecraft:experience_bottle', 32)], """
        enchantment_extractor =&dMagic, by machine | Moves an enchantment to a book.
        enchantment_applicator | Joins books and things.
        enchantment_sorter | The enchanted to one side, the plain to the other.
        enchantment_factory | Enchants by itself.
        infinity_charger <^ | Charges the next ones.
        infinity_drill !big | It grows with power, with no end. Tier upon tier, wider and wider.
        infinity_saw | For trees.
        infinity_hammer | For monsters. It takes heads.
        infinity_trident | For the sea.
        infinity_launcher | Shoots plungers. Really.
        infinity_backpack | A place for all of it.
        infinity_nuke !big | Do not."""),
])
RS = ('refinedstorage', '&9Refined Storage', 'refinedstorage:controller', 'quartz_enriched_iron x16 =&9Refined Storage | Iron and quartz. All you own on a few disks, reached from one grid. No channels to count, only power.', [
    ('right', None, 50, [('refinedstorage:quartz_enriched_iron', 16)], """
        silicon x8 =&9Parts | Quartz, smelted.
        processor_binding x4 | String and slime.
        basic_processor x2 | Iron, silicon, redstone and binding, smelted.
        improved_processor x2 | With gold.
        advanced_processor x2 | With a diamond.
        quartz_enriched_copper x4 | For cables.
        machine_casing x2 | The body of every block.
        construction_core x2 | Puts things out.
        destruction_core x2 | Takes things in.
        wrench | Turns blocks and takes them down.
        configuration_card | Copies settings."""),
    ('left', 'machine_casing', 100, [('refinedstorage:1k_storage_disk', 1)], """
        controller !big =&9The network | One for each network. Give it power.
        cable x16 | Joins everything.
        disk_drive | Holds eight disks.
        grid | All you own, in one window.
        crafting_grid !big | With a crafting table. JEI fills it for you.
        portable_grid | One disk, and a grid in your hand.
        storage_monitor | Shows how much there is of one thing. Hit it to take some.
        relay | Passes on only what you allow to another network."""),
    ('right', 'disk_drive', 100, [('refinedstorage:storage_housing', 4)], """
        storage_housing =&9Room | The shell of a disk.
        1k_storage_part | A thousand things.
        1k_storage_disk | Any thousand things.
        4k_storage_part | Three of the last one.
        4k_storage_disk | Four thousand.
        16k_storage_part | And again.
        16k_storage_disk | Sixteen thousand.
        64k_storage_part | And again.
        64k_storage_disk !big | Sixty-four thousand.
        any {1k,4k,16k,64k}_storage_block @4k_storage_block =As a block | Needs no Disk Drive.
        64b_fluid_storage_disk <^ | 64 buckets.
        256b_fluid_storage_disk | 256.
        1024b_fluid_storage_disk | 1,024.
        4096b_fluid_storage_disk !big | 4,096."""),
    ('left', 'controller', 100, [('refinedstorage:upgrade', 4)], """
        importer =&9In and out | Pulls things in.
        exporter | Pushes things out.
        external_storage !big | Makes any chest or tank part of the network.
        interface | Keeps on hand what you ask for, and takes in what you put there.
        constructor | Sets blocks, or drops things.
        destructor | Breaks blocks, or picks things up.
        detector | A signal when there is more or less than you say.
        disk_interface | Fills and empties disks, very fast.
        upgrade x4 <^ | The plain card.
        speed_upgrade | Works faster.
        stack_upgrade | A whole stack at a time.
        regulator_upgrade | Keeps an exact number there.
        any {fortune_1,fortune_2,fortune_3,silk_touch}_upgrade @fortune_3_upgrade =For the Destructor | Fortune, or Silk Touch.
        autocrafting_upgrade | If there is none, have it made.
        range_upgrade | For the wireless transmitter."""),
    ('right', 'crafting_grid', 250, [('refinedstorage:pattern', 16)], """
        pattern_grid !big =&9Made for you | Writes recipes onto patterns.
        pattern x8 | One for each recipe.
        autocrafter | Holds nine patterns, and hands the parts to the machine before it.
        autocrafter_manager | All patterns in one window.
        autocrafting_monitor | Shows what is being made.
        wireless_autocrafting_monitor | From anywhere."""),
    ('left', 'grid', 250, [('minecraft:ender_pearl', 8)], """
        wireless_transmitter =&9From afar | Reaches grids in your hand.
        wireless_grid !big | Your store, in your pocket.
        network_transmitter <^ | Sends the network somewhere else, any distance and any dimension.
        network_card | Tells it where.
        network_receiver !big | Set this one there.
        security_manager <^ | Who may do what?
        security_card | One for a friend.
        fallback_security_card | One for everybody else."""),
])
EIO = ('enderio', '&aEnder IO', 'enderio:travel_anchor', 'any #c:dusts/grains_of_infinity @grains_of_infinity x8 =&aEnder IO | Set fire to bedrock, and wait. The dust that is left is the beginning of all of this.', [
    ('right', None, 50, [('enderio:conduit_binder', 16)], """
        stirling_generator =&aFirst machines | Burns anything.
        sag_mill !big | Grinds ore. Put a ball in, and it does better.
        alloy_smelter | Three things in, one alloy out.
        yeta_wrench | Turns machines, and sets conduits.
        conduit_binder_composite x4 | Gravel, sand and clay.
        conduit_binder x8 | Smelted.
        void_chassis | The body of a machine.
        basic_capacitor | A machine wants one to run.
        double_layer_capacitor | Faster.
        octadic_capacitor !big | Faster still.
        silicon x4 | From sand, in the mill.
        crafter | One recipe, again and again.
        painting_machine | Makes one block look like another.
        wired_charger | Charges what you wear and hold."""),
    ('left', 'alloy_smelter', 50, [('enderio:dark_steel_ingot', 4)], """
        redstone_alloy_ingot x4 =&aAlloys | Redstone and silicon.
        conductive_alloy_ingot x4 | Iron with redstone and copper.
        energetic_alloy_ingot x4 | Gold, redstone and glowstone.
        vibrant_alloy_ingot x4 !big | Energetic Alloy and an Ender Pearl.
        pulsating_alloy_ingot x4 | Iron and an Ender Pearl.
        dark_steel_ingot x4 !big | Iron, coal and obsidian.
        soularium_ingot x4 | Gold and soul sand.
        end_steel_ingot x4 !big | Dark steel, End Stone and obsidian.
        pulsating_crystal <^ | A diamond in Pulsating Alloy.
        vibrant_crystal | An emerald in Vibrant Alloy.
        any {iron_gear,energized_gear,vibrant_gear,dark_bimetal_gear} @vibrant_gear =Gears | Each machine asks for one."""),
    ('right', 'conduit_binder', 100, [('enderio:conduit_binder', 32)], """
        conduit x8 =&aConduits | Power, things, liquids and signals, all in one block. Lay one kind over another.
        conduit_probe | Copies the settings of one end to another.
        conduit_facade | Hides them behind any block.
        any hardened_conduit_facade transparent_conduit_facade transparent_hardened_conduit_facade @hardened_conduit_facade =Better walls | Hard, or clear, or both.
        basic_item_filter <^ | Only these.
        advanced_item_filter | Looks closer.
        limited_item_filter | Only so many.
        basic_fluid_filter | Only this liquid.
        redstone_filter_base | For signals.
        any redstone_{and,or,not,nand,nor,xor,xnor,toggle,counting,sensor,timer}_filter @redstone_and_filter =Logic | And, or, not, and more, inside a conduit."""),
    ('left', 'void_chassis', 100, [('enderio:basic_capacitor', 2)], """
        basic_capacitor_bank =&aPower | Set them side by side, and they join.
        advanced_capacitor_bank | More.
        vibrant_capacitor_bank !big | Much more.
        photovoltaic_composite | For the panels.
        energetic_photovoltaic_module <^ | Sunlight.
        pulsating_photovoltaic_module | More of it.
        vibrant_photovoltaic_module !big | The most.
        vat <^ | Brews fuel and sunshine out of plants and water.
        fluid_tank | Fills and empties buckets, too.
        pressurized_fluid_tank | Holds more.
        drain | Drinks a lake.
        niard | A drain, turned around.
        wireless_charger | Charges everyone around it.
        any wireless_charger_antenna wireless_charger_antenna_advanced @wireless_charger_antenna =Antennas | It reaches further."""),
    ('right', 'soularium_ingot', 250, [('enderio:soul_vial', 4)], """
        soul_vial =&aSouls | Use it on a creature, and it is in the bottle.
        ensouled_chassis | A machine with somebody in it.
        soul_binder !big | Puts a soul into a thing.
        slice_and_splice | Cuts heads up, and sews them to other things.
        broken_spawner | What is left when you break one.
        powered_spawner !big | Bind a soul to it. It runs on power, day and night.
        soul_engine | Burns what is near to that soul.
        ender_crystal <soul_binder | A Vibrant Crystal with an Enderman in it.
        prescient_crystal | With a Shulker.
        weather_crystal | Both together.
        xp_obelisk <ensouled_chassis | Stores your levels.
        xp_vacuum | Gathers the green ones.
        attractor_obelisk | Calls monsters.
        aversion_obelisk | Keeps them from appearing.
        inhibitor_obelisk | Nobody teleports here.
        relocator_obelisk | They appear here, and not there.
        weather_obelisk !big | Rain, sun or storm, as you like."""),
    ('left', 'dark_steel_ingot', 100, [('minecraft:ender_pearl', 8)], """
        travel_anchor x2 =&aGoing places | Stand on one, look at another, jump.
        staff_of_travelling !big | Carry the anchor in your hand, and step through the air.
        staff_of_levity | Straight up.
        dark_steel_sword | Takes heads from Endermen and others.
        glider_wing | One of two.
        glider | Jump off something.
        electromagnet | Everything comes to you.
        experience_rod | Moves levels between you and a tank.
        coordinate_selector | Remembers a place.
        cold_fire_igniter | Fire that wants no fuel.
        enderios | Breakfast. You may land somewhere else.
        impulse_hopper <^ | Moves goods by numbers, very fast.
        vacuum_chest | Gathers all that lies around.
        enchanter !big | Makes the exact book you want.
        farming_station !big | Plants, reaps and fells. Give it tools."""),
])
MI = ('modern_industrialization', '&7Modern Industrialization', 'modern_industrialization:quantum_circuit', 'forge_hammer =&7Modern Industrialization | A small workshop today, a fusion reactor in the end. It is the longest road of all the machine mods, and every step needs the one before.', [
    ('right', None, 50, [('modern_industrialization:coke', 16)], """
        guidebook =&7Steam | Shows how each large machine is built.
        iron_hammer | Hits faster than the empty hand. Better ones follow.
        fire_clay_brick x16 | Clay and brick dust.
        bronze_machine_casing x2 | Copper and tin make bronze.
        bronze_boiler !big | Coal and water become steam.
        bronze_furnace | Runs on steam.
        bronze_macerator | Grinds ore.
        bronze_compressor | Makes plates.
        bronze_mixer | Mixes dusts, as for bronze.
        bronze_cutting_machine | Cuts rods and bolts.
        bronze_water_pump | Water without a bucket.
        any extended_industrialization:bronze_{bending_machine,composter,solar_boiler,waste_collector} @extended_industrialization:bronze_solar_boiler =More steam machines | Steam by sunlight, curved plates and more.
        coke_oven !big | Bricks in a cube. Coal becomes coke.
        steam_blast_furnace !big | Fire clay bricks, 3 by 3 and 4 high. Iron and coke become steel.
        steam_mining_drill | Digs three by three. Fill it with water and coal.
        wrench | Turns machines and shapes pipes."""),
    ('left', 'steam_blast_furnace', 100, [('modern_industrialization:steel_ingot', 16)], """
        steel_machine_casing x2 =&7Steel | Twice the speed.
        steel_upgrade | Turns any bronze machine into a steel one.
        steel_boiler | More steam.
        steel_macerator | Faster.
        steel_compressor | Faster.
        steel_wiremill !big | Wire. Nothing electric without it.
        steel_packer | Puts parts together.
        steel_unpacker | Takes them apart.
        any extended_industrialization:steel_{alloy_smelter,canning_machine,brewery,honey_extractor,bending_machine,composter} @extended_industrialization:steel_alloy_smelter =More of steel | An Alloy Smelter saves much mixing.
        any extended_industrialization:steam_farmer @extended_industrialization:steam_farmer | A field that reaps itself.
        steam_quarry !big | A drill in it, steam, and ore comes up from nothing.
        any {copper,bronze,gold,steel,aluminum,stainless_steel,titanium}_drill @steel_drill =Drills | For a quarry. Better ones find better ore.
        large_steam_boiler !big | A house full of steam.
        any extended_industrialization:large_steam_{furnace,macerator} @extended_industrialization:large_steam_macerator =Large, on steam | Many at a time.
        any bronze_{item_input,item_output,fluid_input,fluid_output}_hatch steel_{item_input,item_output,fluid_input,fluid_output}_hatch @steel_item_input_hatch =Hatches | The doors of a large machine. Any tier fits."""),
    ('right', 'steel_wiremill', 100, [('modern_industrialization:analog_circuit', 2)], """
        rubber_sheet x8 =&7First power | Keeps the sparks in. Rubber trees are not needed: coal and a chemical reactor do it later.
        inductor x2 | Wire around a rod.
        resistor x2 | Paper, wire and coal.
        capacitor x2 | Two plates.
        analog_circuit x4 !big | The first of five.
        steel_rod_magnetic x2 | Made by a Polarizer, or by redstone.
        motor x2 | In all that turns.
        pump x2 | In all that drinks.
        piston x2 | In all that pushes.
        conveyor x2 | In all that moves.
        robot_arm x2 | In all that thinks where to put it.
        redstone_battery | Stores a little.
        basic_machine_hull !big | Low voltage. All machines of this tier start with it.
        lv_steam_turbine | Steam becomes power.
        lv_storage_unit | A battery.
        polarizer | Makes magnets.
        assembler !big | Puts parts together for far less. Build this first.
        lv_diesel_generator | Burns liquid fuel.
        any {lv,mv,hv}_steam_turbine @mv_steam_turbine =Larger turbines | One for each voltage.
        any extended_industrialization:{lv,mv,hv}_solar_panel @extended_industrialization:lv_solar_panel =Panels | A cell, water and the sun."""),
    ('left', 'basic_machine_hull', 100, [('modern_industrialization:basic_upgrade', 4)], """
        electric_furnace =&7Electric machines | The longer it runs, the faster it gets.
        electric_macerator | Three dusts for one ore, and extra.
        electric_compressor | Plates.
        electric_mixer | Dusts.
        electric_wiremill | Wire.
        electric_cutting_machine | Rods and wafers. It wants water, or lubricant.
        electric_packer | Together.
        electric_unpacker | Apart.
        electric_water_pump | Water.
        any extended_industrialization:electric_{alloy_smelter,bending_machine,canning_machine,brewery,composter,honey_extractor,waste_collector} @extended_industrialization:electric_alloy_smelter =And more of them | The steel ones, on power.
        extended_industrialization:electric_farmer | A large field.
        centrifuge | Spins things apart.
        electrolyzer !big | Splits water, salts and dusts.
        chemical_reactor !big | Acids, rubber and plastic.
        distillery | One thing out of a mixture.
        basic_upgrade x4 | Lets a machine draw more power, so it runs faster. Better ones follow.
        extended_industrialization:machine_config_card =Settings | Copies them from one machine to another.
        trash_can | Gone.
        configurable_chest | A chest and a tank with rules."""),
    ('right', 'assembler', 250, [('modern_industrialization:electronic_circuit', 2)], """
        diode x2 =&7The electronic age | Lets power go one way.
        transistor x2 | A switch without a lever.
        silicon_wafer x2 | Cut from a block.
        electronic_circuit x4 !big | The second of five.
        cupronickel_coil x16 | For the next one.
        electric_blast_furnace !big | Aluminium, stainless steel and much more. Better coils melt more.
        advanced_machine_casing x2 | Aluminium.
        advanced_machine_hull | Medium voltage.
        large_motor x2 | A larger motor.
        large_pump x2 | A larger pump.
        electric_quarry !big | The Steam Quarry, on power.
        oil_drilling_rig !big | Oil from nothing.
        distillation_tower | All parts of oil at once. Each floor gives one.
        vacuum_freezer !big | Cools hot ingots.
        mv_diesel_generator | More from diesel.
        any {lv_mv,mv_hv,hv_ev}_transformer @lv_mv_transformer =Transformers | From one voltage to the next.
        advanced_upgrade x4 | More power still."""),
    ('left', 'distillation_tower', 250, [('modern_industrialization:digital_circuit', 1)], """
        op_amp x2 =&7The digital age | Makes a weak signal strong.
        and_gate x2 | Both.
        or_gate x2 | One or the other.
        not_gate x2 | The opposite.
        digital_circuit x2 !big | The third of five.
        clean_stainless_steel_machine_casing x4 | It never rusts.
        turbo_machine_hull | High voltage.
        turbo_upgrade x4 | More power still.
        hv_diesel_generator | For strong fuel.
        large_diesel_generator !big | A whole engine room.
        large_steam_turbine !big | For a sea of steam.
        heat_exchanger | Heat goes from one liquid to another.
        pressurizer | Water under pressure takes far more heat.
        high_pressure_large_steam_boiler | Steam under pressure.
        kanthal_coil x16 !big | Hotter: titanium, and the next age.
        extended_industrialization:processing_array | Sixty-four machines in one.
        any extended_industrialization:large_electric_{furnace,macerator} @extended_industrialization:large_electric_furnace =Large, on power | Many at a time."""),
    ('right', 'kanthal_coil', 500, [('modern_industrialization:processing_unit', 1)], """
        arithmetic_logic_unit x2 =&7The nuclear age | Counts.
        random_access_memory x2 | Remembers for now.
        memory_management_unit x2 | Remembers where.
        processing_unit x2 !big | The fourth of five.
        highly_advanced_machine_hull | Very high voltage.
        highly_advanced_upgrade x4 | More power still.
        nuclear_casing x16 | For the walls of a reactor.
        nuclear_reactor !big | Rods and water. It cannot blow up here, but it can melt its rods.
        nuclear_item_hatch x4 | Holds a rod.
        nuclear_fluid_hatch x4 | Holds water, or heavy water.
        any {uranium,le_uranium,he_uranium,le_mox,he_mox}_fuel_rod @uranium_fuel_rod =Fuel rods | How rich the fuel is decides how hot it burns.
        large_heat_exchanger | For so much steam.
        cooling_cell | Keeps things cold.
        implosion_compressor !big | Presses with TNT.
        industrial_tnt x4 | For that.
        blastproof_casing x4 | It takes a great deal."""),
    ('left', 'nuclear_reactor', 1000, [('modern_industrialization:quantum_circuit', 1)], """
        qubit x2 =&7The quantum age | Yes, no and both.
        quantum_circuit x2 !big | The fifth of five.
        superconductor_coil x4 | Power without loss.
        fusion_chamber x4 | The middle of a star.
        fusion_reactor !big | Two light gases become one, and a great deal of power.
        plasma_turbine !big | Turns helium plasma into power.
        quantum_machine_hull | The highest voltage.
        quantum_upgrade !big | A machine with this knows no limit.
        superconductor_storage_unit | Stores what a star gives.
        singularity !big | A very dense thing, pressed out of denser ones. Not one of ours.
        mixed_ingot_iridium x4 | For what you wear.
        quantum_sword | Nothing lives through it.
        any quantum_{helmet,chestplate,leggings,boots} @quantum_chestplate !big =Quantum armour | Wear all four, and nothing can hurt you."""),
    ('right', 'motor', 100, [('modern_industrialization:diesel_bucket', 1)], """
        diesel_mining_drill =&7For yourself | Any fuel will do.
        diesel_chainsaw | For trees.
        diesel_jetpack !big | Up.
        rubber_helmet | Safe from sparks.
        rubber_boots | They bounce.
        portable_storage_unit | A battery for your pocket.
        extended_industrialization:electric_mining_drill | No more fuel.
        extended_industrialization:electric_chainsaw | The same.
        extended_industrialization:ultimate_laser_drill !big | A beam.
        any extended_industrialization:nano_{helmet,chestplate,leggings,boots} @extended_industrialization:nano_chestplate =Nano armour | It runs on power, and each piece does something of its own.
        extended_industrialization:nano_gravichestplate !big | You fly.
        gravichestplate | So does this one.
        extended_industrialization:nano_saber | It hums."""),
    ('left', 'electronic_circuit', 250, [('extended_industrialization:copper_tesla_winding', 4)], """
        extended_industrialization:tesla_coil =&7Tesla | A small coil that sends power through the air.
        extended_industrialization:tesla_receiver | Takes it in.
        extended_industrialization:tesla_calibrator | Tells a receiver which tower is its own.
        extended_industrialization:copper_tesla_winding x4 | The rings of a tower. Other metals reach further.
        extended_industrialization:tesla_tower !big | A tall tower, and no wires anywhere.
        extended_industrialization:tesla_handheld_receiver | Charges what you carry.
        extended_industrialization:tesla_interdimensional_upgrade !big | Even in another world.
        extended_industrialization:machine_chainer <^ | Joins machines in a row, so one pipe feeds them all.
        extended_industrialization:machine_chainer_relay | Around a corner.
        extended_industrialization:universal_transformer | From any voltage to any other.
        extended_industrialization:electric_beacon | A beacon on power."""),
])
ALL = [MEK, IE, POWAH, ORI, PNC, IFO, RS, EIO, MI]
