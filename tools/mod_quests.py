"""Chapters about the other mods in the pack, one mod each, with every working part in it. Our own words throughout.
our_quests.py writes them. A chapter is a list of parts. A part: 'left' or 'right' (no longer used), the quest it hangs on (None: by its recipe), xp each, gifts at its end, and its lines:
    item [xCOUNT] [!gear|!big] [<OTHER] [=Title] | text
A quest hangs on the one it is made from (tools/quest_flow.py), else on the last !big one of its part, or on OTHER ('<^' is the part's first line). 'any a b #tag' takes one of several, and needs '@icon' and a title; {a,b}_x stands for a_x b_x. 'set a b @icon' wants all of them, 'kill who @icon xCOUNT' is a hunt, 'land|find|world <where> @icon' is a place to stand in (crafts_places.py), 'tip @icon' only a tick, 'bee <kind>' the comb of that bee; +item*COUNT is a gift of that one quest. An id is the item's own name, so never change one once it is live."""
import re
import crafts_places, quest_flow
GROUP_NAME = '&eEvent Horizon: every craft'

def lay(mod, start, parts):
    """a tab from plain lines: the first quest, then its parts; quest_flow says what hangs on what and where it stands"""
    Q = {}; own = {}; line = re.compile(r'^((?:any|set|kill|tip|land|find|world) .*?@\S+|bee \S+|\S+)((?: x\d+| ![a-z]+| <\S+| \+\S+)*)(?: =(.+?))? \| (.+)$')
    def spread(w): m = re.match(r'(.*)\{(.+?)\}(.*)', w); return [x for part in m[2].split(',') for x in spread(m[1] + part + m[3])] if m else [w]
    def add(text, xp, gifts, look=''):
        m = line.match(text.strip()); assert m, text; what, marks, title, words = m.groups(); count = re.search(r' x(\d+)', marks); look = (re.search(r' !(\w+)', marks) or [0, look])[1]
        more = [(g.split('*')[0], int((g.split('*') + [1])[1])) for g in re.findall(r' \+(\S+)', marks)]; text = 0
        full = lambda i: i if ':' in i or i[0] == '#' else f'{mod}:{i}'; icon = None
        if what.startswith('any '): *each, icon = what.split()[1:]; each = [x for w in each for x in spread(w)]; icon = full(icon[1:]); item = 'any ' + ' '.join(map(full, each)); key = icon.split(':')[1] + '_any'
        elif what.startswith('set '): *each, icon = what.split()[1:]; icon = full(icon[1:]); text = [full(x) for w in each for x in spread(w)]; key = icon.replace(mod + ':', '').replace(':', '_') + '_set'
        elif what.startswith('kill '): _, who, icon = what.split(); icon = full(icon[1:]); item = 'kill ' + full(who); key = 'kill_' + full(who).replace(':', '_') + '_' + count[1]
        elif what.split()[0] in ('land', 'find', 'world'): kind, where, icon = what.split(); icon = crafts_places.full(icon[1:]); key = kind + '_' + re.sub('[^a-z0-9]+', '_', re.sub('&.', '', title).lower()).strip('_'); item = 'place ' + crafts_places.goal(kind, where, key)
        elif what.startswith('bee '): b = what.split()[1]; icon = item = 'comb productivebees:' + b; key = 'bee_' + b       # the comb of that bee
        elif what.startswith('tip '): icon = full(what.split('@')[1]); text = 'check'; key = 'tip_' + re.sub('[^a-z0-9]+', '_', re.sub('&.', '', title).lower()).strip('_')
        else:
            item = full(what); key = item.replace(mod + ':', '')
            if item in quest_flow.DATA['shared']: t, name = quest_flow.DATA['shared'][item]; icon = item; item = f'any {item} #{t}'; title = title or name; words += ' Any mod\'s will do.'
        assert key not in Q, key; Q[key] = (0, 0, [], text or [(item, int(count[1])) if count else item], xp, gifts + more, title, words, look, *([icon] if icon else [])); h = re.search(r' <(\S+)', marks); return key, h and h[1]
    first, _ = add(start, 25, [], 'huge'); every = []
    for side, on, xp, gifts, lines in parts:
        lines = lines.strip().split('\n'); part = []
        for n, l in enumerate(lines):
            k, h = add(l, xp, gifts if n == len(lines) - 1 else [], '' if n else 'gear'); part.append(k)
            if h and n: own[k] = part[0] if h == '^' else h
        if on: own[part[0]] = on
        every.append(part)
    for k, h in own.items(): assert h in Q, (k, h)
    up = quest_flow.link(every, Q, own, first); at = quest_flow.place(every, up, first)
    return {k: (*at[k], [up[k]] if k in up else [], *q[3:]) for k, q in Q.items()}

def create():
    return lay('create', 'andesite_alloy x8 =&6Create | Andesite with a little zinc or iron. Nearly everything in Create starts here, and nothing in it needs cables: it all runs on things that turn. Hold W over any part to see it at work.', [
    ('right', None, 25, [('create:shaft', 16)], """
        shaft x8 =&eThings that turn | Carries rotation in a straight line. Sneak and use a wrench to pick parts up again.
        cogwheel x4 | Meshes with its neighbour, and turns it the other way.
        large_cogwheel x2 | A large one beside a small one doubles the speed, or halves it.
        andesite_casing x4 | Use andesite alloy on a stripped log. No crafting table needed.
        gearbox | Sends rotation around a corner, four ways at once.
        encased_chain_drive x2 | Blocks of this in a row all turn together.
        clutch | Redstone stops everything behind it.
        gearshift | Redstone turns everything behind it around.
        chain_conveyor x2 | Chains carry rotation across a gap, and packages too. Sneak to ride one with a wrench in hand.
        adjustable_chain_gearshift | A chain drive that changes speed with the strength of a redstone signal.
        any create:wooden_bracket create:metal_bracket @wooden_bracket =Brackets | Only for the looks: holds shafts, cogs and pipes in place.
        metal_girder x4 | A strong beam for building.
        rotation_speed_controller !big | Set the exact speed you want for the large cogwheel on top. Needs a Precision Mechanism.
        sequenced_gearshift !big | A little program: turn so far, wait, turn back."""),
    ('left', None, 50, [('create:white_sail', 16)], """
        hand_crank =&ePower | Hold use to turn it. Good for the first sheet of iron, and it makes you hungry.
        wrench | Turns parts around, and takes them down.
        goggles !big | Wear them. Every machine now shows its speed, stress and contents.
        water_wheel | Flowing water turns it. Any planks change its look.
        large_water_wheel | Slower, and much stronger.
        windmill_bearing | Put sails on it and use it. The more sails, the more power.
        white_sail x8 | Eight is the least a windmill needs.
        speedometer | How fast is it turning?
        stressometer | How much can the line still carry? Too much load, and all of it stops.
        steam_engine !big | Sits on a tank of water with fire below. The strongest of all, and it grows with the size of the boiler.
        flywheel | Heavy, round and handsome."""),
    ('right', 'andesite_casing', 50, [('create:brass_ingot', 8)], """
        millstone =&eWork for the wheels | Grinds wheat, ore and flowers.
        depot | A table for one thing. Presses and spouts work on what lies there.
        mechanical_press | Presses plates out of ingots, on a depot or a belt. Over a basin it packs things together.
        basin | The bowl that mixers and presses work over.
        mechanical_mixer | Stirs whatever is in the basin below.
        encased_fan | Blow through water to wash, through fire to smoke, through lava to smelt, through soul fire to haunt.
        mechanical_saw | Cuts logs and stone. Pointing sideways it fells whole trees.
        empty_blaze_burner | Use it on a blaze to catch one.
        blaze_burner !big | Feed him, and the basin above grows hot enough for brass.
        blaze_cake | His favourite. With it he burns blue, for the hottest recipes.
        deployer | Does what your hand does: uses, places and hits.
        mechanical_crafter x9 | Join them into one large crafting table, larger than three by three.
        crushing_wheel x2 !big | Two, turning towards each other. The best way with ore, and with whatever falls between."""),
    ('left', None, 50, [('create:precision_mechanism', 2)], """
        iron_sheet x4 =&eFine parts | Iron, under a press.
        any #c:ingots/zinc @zinc_ingot x8 =Zinc | Its ore looks a little green, and lies all over the underground.
        brass_ingot x8 | Copper and zinc, mixed hot. The second half of Create is made of brass.
        brass_sheet x4 | Brass, under a press.
        brass_casing x4 | Use a brass ingot on a stripped log.
        copper_casing x2 | The same with copper. Used for everything that holds a liquid.
        sand_paper | Hold it, with a stone to polish in your other hand.
        rose_quartz | Quartz and eight redstone.
        polished_rose_quartz | Rose Quartz, polished with Sand Paper.
        electron_tube x4 | The brain of the clever parts.
        precision_mechanism !big | A gold sheet on a belt, passing the same deployers five times: a small cog, a large cog, an iron nugget. Sometimes it goes wrong.
        powdered_obsidian | Obsidian, crushed.
        sturdy_sheet !big | Powdered Obsidian, filled with lava and pressed. For trains, which must not bend."""),
    ('right', 'depot', 50, [('create:belt_connector', 4)], """
        belt_connector =&eThings on the move | Use it on two shafts, up to 20 blocks apart. Things ride along, and so do you.
        andesite_funnel x2 | Puts things onto a belt, or takes them off into a chest.
        andesite_tunnel | Set it over a belt. Side by side they share things out.
        chute x2 | Things fall down it. A fan below blows them up again.
        item_vault x2 | A large store, built from many blocks. Only machines can open it.
        item_hatch | Use it to drop all you carry into the store behind it, apart from your hotbar.
        portable_storage_interface x2 | One stands still and one rides on a contraption. They unload as they pass.
        weighted_ejector | Throws things, and people, to a spot you choose.
        brass_funnel | With a filter, and a set number at a time.
        brass_tunnel | Sorts and splits a belt by filters.
        smart_chute | A chute with a filter.
        filter =Filters | A list of things to let through, or to keep out. Set it by using it in the air.
        attribute_filter | Goes by what a thing is like: can be eaten, is enchanted, comes from this mod.
        content_observer | Gives a signal when the right thing passes.
        stockpile_switch | Gives a signal when a store is as full as you say.
        mechanical_arm !big | Takes from here and puts there, over anything between. Pick the places before you set it down."""),
    ('left', 'copper_casing', 50, [('create:fluid_pipe', 16)], """
        fluid_pipe x8 =&eLiquids | Use a wrench on one to make a window.
        mechanical_pump | Gives the pipe a direction. Faster turning reaches further.
        fluid_tank x4 | Join them up to three wide and 32 high.
        any #create:valve_handles @copper_valve_handle =By hand | A little wheel for a little turn.
        fluid_valve | Opens and shuts a pipe as it turns.
        smart_fluid_pipe | Lets only one liquid through.
        item_drain | Empties buckets and bottles into the tank beside it.
        spout !big | Fills whatever stops below it.
        hose_pulley | Lowers a hose to drink a lake, or to fill a hole. A very large lake never runs dry.
        portable_fluid_interface x2 | For liquids on a contraption.
        steam_whistle | Sits on a boiler and sings. Make it longer for a deeper note."""),
    ('right', 'andesite_casing', 100, [('create:super_glue', 1)], """
        super_glue =&eContraptions | Glue blocks together, and they move as one. Mark two corners to glue all between.
        mechanical_piston | Pushes a whole building, if you like.
        piston_extension_pole x4 | As far as the poles behind it are long.
        sticky_mechanical_piston | This one pulls it back.
        rope_pulley | Lowers and lifts what hangs from its rope.
        mechanical_bearing !big | Turns everything glued to its face. Drills, doors, windows.
        clockwork_bearing | Turns with the time of day. Build a real clock.
        gantry_shaft x4 | A rail for the next one.
        gantry_carriage | Rides along the shaft, with all you glued to it.
        linear_chassis x2 | Holds on to a row of blocks, without glue.
        radial_chassis | Holds on to blocks around it.
        sticker | Lets go and grabs again with redstone.
        turntable | Spins whoever stands on it.
        mechanical_drill <mechanical_bearing =Hands of a machine | Digs what it is moved against. It also works standing still.
        mechanical_harvester | Reaps ripe crops and plants them again.
        mechanical_plough | Tills, and clears snow and rails out of the way.
        mechanical_roller | Paves a road as it passes.
        any #create:seats @red_seat =Take a seat | Ride along. Monsters and villagers can sit too.
        contraption_controls | Switches single tools on a moving machine on and off.
        elevator_pulley !big | A real lift with floors. Set a Redstone Contact at each stop.
        redstone_contact x2 | Two of them, face to face, give a signal.
        cart_assembler <mechanical_bearing =On rails | Turns your build into a minecart's load.
        controller_rail | Decides how fast carts go, by redstone.
        minecart_coupling | Use it on two carts to join them.
        nozzle | Set it before a fan, and it blows all around."""),
    ('left', 'electron_tube', 50, [('minecraft:redstone_block', 2)], """
        analog_lever =&eSignals | One lever, fifteen strengths.
        powered_latch | One side turns it on, another turns it off.
        powered_toggle_latch | On, off, on, off.
        pulse_repeater | Passes a signal on later. Up to an hour later.
        pulse_extender | Makes a short signal long.
        pulse_timer | A signal again and again, as often as you set.
        transmitter | Half a radio.
        redstone_link x2 !big | Redstone without wires. Two that carry the same two items hear each other.
        linked_controller | Six keys for your links. Walk, jump and sneak work them.
        nixie_tube x2 | Shows how strong a signal is, or your own words.
        rose_quartz_lamp | Lights up when touched. Only one in a group stays lit.
        display_board x2 | A turning board of letters, as in an old station.
        display_link !big | Sends what a machine knows to a board, sign or tube.
        desk_bell | Ding.
        cuckoo_clock | Calls at noon and at night."""),
    ('right', 'item_vault', 100, [('create:cardboard', 32)], """
        pulp =&eParcels | Paper, bamboo or saplings, mixed with water.
        cardboard x8 | Pulp, pressed.
        packager | Set it on any store. It packs what is ordered into parcels, and unpacks what arrives.
        package_frogport x2 !big | Catches parcels off a chain with its tongue. Name it, and mail finds its way.
        any #create:postboxes @white_postbox =Postbox | The same for trains.
        package_filter | Sorts parcels by the name on them.
        repackager | Puts an order back together when it comes in several parcels.
        stock_link x2 | Tells the network what is in a store.
        stock_ticker !big | Seat someone beside it, and order anything you own from the list.
        redstone_requester | Sends the same order each time it gets a signal.
        any #create:table_cloths @white_table_cloth =Open for business | Set out your goods and name a price.
        factory_gauge x2 !big | Watches how much there is of a thing, and orders more. Join gauges, and the factory runs itself.
        cardboard_helmet =The box | Wear all of it and sneak, and you are just a box.
        cardboard_sword | Hurts nobody, but sends them flying."""),
    ('left', 'sturdy_sheet', 100, [('create:track', 64), ('create:schedule', 2)], """
        railway_casing x4 =&eTrains | Brass Casing, with a Sturdy Sheet used on it.
        track x32 | Use one, then use the next up to 32 blocks away. They bend and climb by themselves.
        track_station !big | Set it on the track. Here you put trains together.
        controls | Sit behind them and drive.
        schedule | Give it to whoever sits in front, a blaze or a villager, and he drives for you.
        track_signal x2 | Keeps two trains out of one stretch.
        track_observer | Gives a signal while a train goes over it."""),
    ('right', 'goggles', 100, [('minecraft:golden_carrot', 16)], """
        any #create:toolboxes @brown_toolbox =&eFor yourself | Stays full of your tools, and hands them to you when you are near. It keeps all inside when you carry it off.
        clipboard | Lists to tick off. It also copies the settings of a part to another.
        crafting_blueprint | A recipe on the wall. Use it to craft without a table.
        placard | Shows a thing, and gives a signal when you bring the same.
        tree_fertilizer | Grows a tree where there is hardly any room for it.
        extendo_grip | A longer arm. One in each hand reaches further still.
        potato_cannon !big | Shoots what you grew. Every vegetable flies in its own way.
        copper_backtank | Fill it with air by turning it. It lasts a long time under water.
        copper_diving_helmet | Breathe from the tank.
        copper_diving_boots | Walk along the bottom of the sea.
        netherite_backtank <copper_backtank | Netherite, on a smithing table.
        netherite_diving_helmet !big | A full suit of netherite with this lets you walk through lava.
        netherite_diving_boots | Walk on the bottom of a lake of fire.
        peculiar_bell <brown_toolbox_any | It rings, and nothing happens.
        haunted_bell | Hang the first one in the breath of soul fire. This one shows where monsters could appear."""),
    ('left', 'goggles', 50, [('minecraft:lapis_lazuli', 16)], """
        schematic_table =&eBuild it twice | Loads plans from your computer.
        empty_schematic | A sheet for a plan.
        schematic_and_quill | Mark two corners, and save what stands between.
        schematicannon !big | Give it a plan, gunpowder and the blocks, and it shoots the whole building into place.
        framed_glass x4 | Panes without lines between them. The stonecutter makes many kinds.
        copycat_panel x2 =Copycats | Use any block on one, and it looks the same.
        copycat_step x2 | A small step that can look like anything."""),
    ('right', 'spout', 25, [('create:builders_tea', 4)], """
        dough =&eIn the kitchen | Flour, washed by a fan. Or flour and water, mixed.
        bar_of_chocolate | Milk, sugar and cocoa over a flame, then pressed.
        chocolate_glazed_berries | Berries under a spout of chocolate.
        honeyed_apple | An apple under a spout of honey.
        sweet_roll | Bread under a spout of milk.
        builders_tea | Leaves, milk and hot water. Work goes faster after it."""),
    ])

def ae2():
    return lay('ae2', 'charger =&bApplied Energistics | Everything you own, in one place and in one window. It begins with a crystal, and this machine to charge it.', [
    ('right', None, 50, [('ae2:certus_quartz_crystal', 16)], """
        certus_quartz_crystal x8 =&bCrystals | Grows on the budding blocks inside a meteorite. Two for one: throw a charged crystal and Certus Dust into water together.
        guide | A book, charged. It explains the whole mod, better than any quest can.
        crank | Set it on the Charger and turn it, until you have power.
        meteorite_compass !big | A charged compass. It points to the nearest meteorite.
        sky_stone_block x8 | What meteorites are made of. Bring a good pickaxe.
        charged_certus_quartz_crystal x4 | Straight out of the Charger.
        fluix_crystal x8 | Drop a charged crystal, redstone and Nether Quartz into water, and wait a moment.
        any flawed_budding_quartz chipped_budding_quartz damaged_budding_quartz @flawed_budding_quartz =Grow your own | Charge a quartz block: throw it into water with a charged crystal. It wears down as it grows, and the same trick mends it.
        growth_accelerator x2 !big | Set some around the budding block and give them power. Crystals shoot up.
        flawless_budding_quartz !big | It never wears out. The Crystal Fixer from ExtendedAE makes one."""),
    ('left', None, 50, [('ae2:silicon', 16)], """
        inscriber =&bCircuits | Presses, stamps and grinds. You will want four.
        any logic_processor_press calculation_processor_press engineering_processor_press silicon_press @logic_processor_press =The heart of a meteorite | A hidden box in the middle holds the presses. There are four kinds. A block of iron makes a copy of any you own.
        certus_quartz_dust x4 | A crystal, ground in the Inscriber.
        silicon x4 | Certus Dust, smelted.
        printed_silicon | Silicon under the Silicon Press.
        printed_logic_processor =Printed circuits | Gold under the Logic Press.
        logic_processor x4 | A printed circuit above, printed silicon below, redstone in the middle.
        printed_calculation_processor | A Certus crystal under the Calculation Press.
        calculation_processor x4 | For stores and terminals.
        printed_engineering_processor | A diamond under the Engineering Press.
        engineering_processor x4 !big | For the large machines.
        fluix_dust <^ | Fluix, ground.
        ender_dust | An ender pearl, ground.
        sky_dust | Sky Stone, ground. Smelt it to get the stone back.
        formation_core <logic_processor x2 =Two cores | Turns what is stored into things again.
        annihilation_core x2 | Turns things into what can be stored."""),
    ('right', 'fluix_crystal', 50, [('ae2:fluix_glass_cable', 32)], """
        quartz_glass x4 =&bA network | Clear, and nothing in AE2 works without it.
        quartz_fiber x2 | Shares power between two networks, but nothing else.
        fluix_glass_cable x8 | Carries power and eight channels. Nearly every device uses one channel.
        fluix_covered_cable | The same, with a wool coat.
        fluix_smart_cable | Shows how many of its channels are in use.
        fluix_covered_dense_cable | Carries 32 channels.
        fluix_smart_dense_cable | Carries 32, and shows them.
        any #c:tools/wrench @certus_quartz_wrench =Wrench | Turns devices, and takes them down.
        cable_anchor x4 | Keeps two cables beside each other apart. The cutting knife makes them from metal.
        certus_quartz_cutting_knife | Cuts anchors, and names things without a level.
        toggle_bus | A switch in the line.
        inverted_toggle_bus | On when the signal is off.
        network_tool !big | Use it on any device to see what the network holds, uses and costs. It carries your cards too.
        memory_card | Copies the settings of one device to the next."""),
    ('left', 'engineering_processor', 100, [('ae2:energy_cell', 2)], """
        energy_acceptor =&bPower | Takes power from any cable of any other mod.
        energy_cell | Keeps a little for busy moments.
        vibration_chamber | Burns coal into power for the network.
        dense_energy_cell !big | Holds eight times as much.
        crystal_resonance_generator | A little power out of nothing. Only one in each network.
        controller x2 !big | Without one, a network has eight channels. With it, 32 on every side. Join up to seven in a line."""),
    ('right', 'quartz_glass', 100, [('ae2:item_storage_cell_4k', 1)], """
        drive =&bStorage | Room for ten cells.
        chest | Room for one cell, with its own screen.
        item_cell_housing | The shell of a cell. You get it back when you take a cell apart.
        cell_component_1k | About a thousand bytes. Each kind of thing takes a few, and each eight things take one more.
        item_storage_cell_1k !big | Up to 63 kinds of things.
        cell_component_4k | Three of the last one make the next.
        item_storage_cell_4k | Four times the room.
        cell_component_16k | And again.
        item_storage_cell_16k | Still 63 kinds.
        cell_component_64k | And again.
        item_storage_cell_64k | Half a million of one thing.
        cell_component_256k | The largest here. MEGA Cells go on from this one.
        item_storage_cell_256k !big | Two million of one thing.
        fluid_cell_housing <item_cell_housing | A shell for liquids.
        any fluid_storage_cell_1k fluid_storage_cell_4k fluid_storage_cell_16k fluid_storage_cell_64k fluid_storage_cell_256k @fluid_storage_cell_1k =Liquids | Buckets are not needed any more.
        any portable_item_cell_1k portable_item_cell_4k portable_item_cell_16k portable_item_cell_64k portable_item_cell_256k @portable_item_cell_1k <item_storage_cell_1k =A store for your pocket | Open it anywhere. Charge it now and then.
        any portable_fluid_cell_1k portable_fluid_cell_4k portable_fluid_cell_16k portable_fluid_cell_64k portable_fluid_cell_256k @portable_fluid_cell_1k =A lake for your pocket | The same for liquids.
        cell_workbench <item_storage_cell_1k | Tells a cell what it may hold, and gives it cards.
        view_cell | Set one in a terminal to show only what you choose.
        io_port | Moves everything between a cell and the network, very fast."""),
    ('left', 'formation_core', 100, [('ae2:blank_pattern', 16)], """
        any dark_monitor semi_dark_monitor monitor @semi_dark_monitor =&bWindows | A bright panel, and the body of every terminal.
        terminal | All that is stored. Type to search.
        crafting_terminal !big | The same, with a crafting table in it. JEI can fill it for you.
        level_emitter | Gives a signal when there is more or less of a thing than you say.
        energy_level_emitter | The same for the power that is left.
        storage_monitor | Shows one thing and how much there is of it.
        conversion_monitor | Use it to put that thing in, or to take it out.
        light_detector <^ | Gives a signal when light falls on it.
        quartz_fixture | A small light of quartz."""),
    ('right', 'formation_core', 100, [('ae2:speed_card', 2)], """
        interface =&bIn and out | A door to the network. It keeps on hand what you ask for, and takes in all else.
        import_bus | Pulls things out of a chest or machine.
        export_bus | Pushes things into one.
        storage_bus !big | Makes any chest, drawer or tank part of the network. Set a priority to fill it first.
        annihilation_plane | Breaks the block in front of it, and stores that. Enchant it for Silk Touch or Fortune.
        formation_plane | Places blocks, or drops them.
        basic_card <^ =Cards | The first base for upgrades.
        redstone_card | The device waits for a signal.
        capacity_card | More room for filters.
        crafting_card | If there is none, have it made.
        void_card | A full cell destroys what comes too much. Set the cell to one kind first.
        advanced_card | The second base.
        speed_card x4 !big | More at a time. Fits in buses, Inscribers, assemblers and more.
        fuzzy_card | Does not mind if a tool is worn.
        inverter_card | Everything but what is on the list.
        equal_distribution_card | Every kind in a cell gets the same room.
        energy_card | More power in things you carry."""),
    ('left', 'crafting_terminal', 250, [('ae2:crafting_accelerator', 1)], """
        pattern_encoding_terminal =&bMade while you wait | Writes recipes onto patterns.
        blank_pattern x8 | One for each recipe. Clear a written one by sneaking and using it.
        pattern_provider !big | Hands the parts of a recipe to the machine beside it. Any machine of any mod will do.
        molecular_assembler | Crafts what a crafting table can. Set it against a provider.
        crafting_unit x4 | The plain block of a crafting computer. Build it as a solid box.
        1k_crafting_storage | A computer needs at least one block of memory.
        4k_crafting_storage | Larger orders want more of it.
        16k_crafting_storage | Enough for most things.
        64k_crafting_storage | Enough for a reactor.
        256k_crafting_storage !big | Enough for a Star Forge.
        crafting_accelerator x2 | Works on one more step at the same time.
        crafting_monitor | Shows what is being made.
        pattern_access_terminal | All patterns in all providers, in one window."""),
    ('right', 'engineering_processor', 250, [('ae2:wireless_booster', 8)], """
        fluix_pearl =&bNo strings attached | An ender pearl, wrapped in Fluix.
        wireless_receiver | An ear for the network.
        wireless_access_point !big | Reach the network from around here. Link your terminal in it first.
        wireless_booster x8 | Set them into the access point to reach further.
        wireless_terminal | Your store, in your hand.
        wireless_crafting_terminal !big | With the crafting table.
        me_p2p_tunnel x2 <^ =Tunnels | One cable that carries many. Link two ends with a Memory Card.
        any item_p2p_tunnel fluid_p2p_tunnel fe_p2p_tunnel redstone_p2p_tunnel light_p2p_tunnel @item_p2p_tunnel =Something else in the tunnel | Use a hopper, bucket, redstone or torch on a tunnel, and it carries that from then on."""),
    ('left', 'dense_energy_cell', 500, [('minecraft:ender_pearl', 16)], """
        condenser =&bThe far side | Destroys what you put in. With a storage component on top, it makes something of it.
        matter_ball x4 | 256 things, pressed into one.
        singularity !big | 256,000 things, pressed into one. It wants at least a 64k component on top. Not one of ours, but a relative.
        quantum_entangled_singularity x2 !big | Drop a singularity and Ender Dust, and blow them up together. You get a pair.
        quantum_ring x16 | Eight around each Link Chamber.
        quantum_link x2 !big | One of the pair in each, and two networks are one. Any distance, any dimension. Both ends must stay loaded.
        spatial_pylon x8 <^ =Space itself | Mark out a box with these along its edges.
        spatial_io_port | Swaps the space in the box for what is in the cell.
        spatial_cell_component_2 | Two blocks each way.
        spatial_storage_cell_2 | A small room in your pocket.
        spatial_cell_component_16 | Sixteen each way.
        spatial_storage_cell_16 | A house in your pocket.
        spatial_cell_component_128 | As large as it gets, and it wants a great deal of power.
        spatial_storage_cell_128 !big | A village in your pocket.
        spatial_anchor | Keeps every chunk with your cables in it loaded."""),
    ('right', 'charged_certus_quartz_crystal', 50, [('ae2:matter_ball', 16)], """
        charged_staff =&bTools and toys | A stick that bites.
        entropy_manipulator | Heats what you use it on. Sneak to cool it.
        color_applicator | Paints cables, wool and glass. A snowball cleans them again.
        matter_cannon !big | Shoots Matter Balls, or nuggets. Heavier metal hits harder.
        fluix_upgrade_smithing_template | Turns quartz tools into Fluix ones.
        any fluix_pickaxe fluix_axe fluix_shovel fluix_hoe fluix_sword @fluix_pickaxe =Fluix tools | Better than the quartz ones, and they come with a little magic.
        tiny_tnt x4 | Small, and still not a toy.
        sky_stone_tank | Holds 16 buckets, and looks good doing it.
        any sky_stone_chest smooth_sky_stone_chest @sky_stone_chest =Old chests | The kind a meteorite hides. No cat can sit it shut.
        quartz_vibrant_glass x4 | Glass that shines."""),
    ])

CHAPTERS = [('craft_create', '&6Create', 'create:cogwheel', create), ('craft_ae2', '&bApplied Energistics', 'ae2:controller', ae2)]
def every():
    import crafts_tech, crafts_magic, crafts_worlds, crafts_rest, crafts_lists, crafts_more, crafts_first
    tab = lambda every: [(f'craft_{m}', title, icon, lambda m=m, start=start, parts=parts: lay(m, start, crafts_more.grow(m, parts))) for m, title, icon, start, parts in every]
    return CHAPTERS + tab(crafts_tech.ALL + crafts_magic.ALL + crafts_worlds.ALL + crafts_rest.ALL + crafts_lists.ALL)
PLACES = '&aEvent Horizon: every place'
def places(write, group):
    return [write(f'explore_{m}', title, icon, lay(m, start, parts), n, {f'chapter_group.{group}.title': f'"{PLACES}"'} if not n else None, group=group, base='starwrought') for n, (m, title, icon, start, parts) in enumerate(crafts_places.ALL)]
FIRST = '&bEvent Horizon: first steps'
def firsts(write, group):
    import crafts_first
    return [write(f'start_{m}', title, icon, lay(m, start, parts), n, {f'chapter_group.{group}.title': f'"{FIRST}"'} if not n else None, group=group, base='starwrought') for n, (m, title, icon, start, parts) in enumerate(crafts_first.ALL)]
def chapters(write, group):
    return [write(f, title, icon, make(), n, {f'chapter_group.{group}.title': f'"{GROUP_NAME}"'} if not n else None, group=group, base='starwrought') for n, (f, title, icon, make) in enumerate(every())]
