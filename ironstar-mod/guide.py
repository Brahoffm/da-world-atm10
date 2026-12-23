"""The IronStar Guide: its chapters, pictures and recipe pages. Run inside gen.py just before the names are written.
On its own, "python guide.py" cuts the pictures out of the tours' screenshots in run/screenshots into guide_pics (kept in git).
In a text, *word* is shown in amber. A page is a text, or T(text, pic=, model=, items=), PARTS(plan) or STAGE(giant, n)."""
import json, os, re, sys, glob, shutil
PICS = {  # name: (screenshot, middle x, middle y, width), all as a share of the picture
 'pool': ('01_cave_pool', .47, .52, .75), 'scan': ('08_scanner_seep', .5, .5, .98), 'kiln': ('19_kiln', .44, .3, .55), 'rigs': ('42_overview', .5, .6, .7), 'drill': ('43_drill', .5, .62, .62), 'pump': ('45_pump_a', .5, .66, .62),
 'machines': ('53_machines', .5, .52, .8), 'works': ('73_row_one', .5, .52, .75), 'liquids': ('85_liquids', .55, .55, .85), 'reactor': ('105_grand_reactor', .56, .6, .75), 'gate': ('108_gate_open', .52, .62, .8), 'suits': ('122_sealed', .5, .62, .7),
 'lev1': ('206_stage1', .56, .42, .6), 'lev2': ('206_stage2', .56, .42, .6), 'lev3': ('206_stage3', .56, .3, .72), 'lev4': ('206_stage4', .55, .3, .72), 'lev': ('206h_all_rooms', .5, .42, .95), 'levnight': ('225_night', .5, .45, .9), 'walk': ('212_walkway', .5, .55, .95), 'dive': ('227_dive_suit', .5, .65, .8),
 'belt': ('300_land', .5, .5, .95), 'eat': ('321_with_planet', .5, .5, 1), 'eat1': ('310_stage1', .55, .5, .5), 'eat2': ('310_stage2', .55, .45, .5), 'eat3': ('310_stage3', .6, .45, .5), 'eat4': ('310_stage4', .58, .42, .55),
 'fau1': ('405_stage1', .56, .42, .8), 'fau2': ('405_stage2', .56, .42, .8), 'fau3': ('405_stage3', .56, .42, .8), 'fau4': ('405_stage4', .56, .42, .8), 'fau': ('409_all_rooms', .56, .4, .9), 'surge': ('415_surge', .56, .32, .75), 'valve': ('424_valve', .5, .6, .8)}
W, H = 448, 184
def cut():
    from PIL import Image
    os.makedirs('guide_pics', exist_ok=True)
    for n, (s, x, y, w) in PICS.items():
        im = Image.open(f'run/screenshots/sb_{s}.png').convert('RGB'); a, b = im.size; cw = a * w; ch = cw * H / W; l = min(max(0, a * x - cw / 2), a - cw); t = min(max(0, b * y - ch / 2), b - ch)
        im.crop((int(l), int(t), int(l + cw), int(t + ch))).resize((W, H), Image.LANCZOS).quantize(112, dither=Image.FLOYDSTEINBERG).save(f'guide_pics/{n}.png', optimize=True)

def T(t, pic=None, model=None, items=''): return dict(t=t, pic=pic, model=model, items=items.split())
def PARTS(plan): return dict(plan=plan)
def STAGE(g, n): return dict(stage=[g, n])
TABS = [('Start here', 'guide'), ('1. Prospector', 'rig_hammer'), ('2. Field', 'field_controller'), ('3. Works', 'works_controller'), ('4. Fissile', 'dusk_rod'), ('5. Leviathan', 'leviathan_controller'), ('6. Worldeater', 'worldeater_controller'), ('7. Faultbreaker', 'faultbreaker_controller')]
C = []
def ch(tab, id, title, icon, *pages, make=''): C.append((tab, id, title, icon, [T(p) if isinstance(p, str) else p for p in pages], make.split()))

# ================================================================ 0
ch(0, 'welcome', 'Welcome', 'guide',
 T('IronStar Industries takes you from one iron ingot and a pool of green liquid to three machines the size of ships.\n\nThis book follows the way there. The tabs above are the stages.', pic='lev'),
 'How to use this book\n\n*Click a chapter* on the left, turn pages with the arrows or the mouse wheel.\n\n*Search* at the bottom left looks through every chapter.\n\n*Click any item* in the book to see how it is made, right-click to see what it is used for (with JEI).\n\n*Drag a machine* to turn it.\n\n*Sneak and right-click* one of our machines with the book in your hand, and it opens at the page about it.', make='guide')
ch(0, 'road', 'The way ahead', 'core_sampler',
 'The first half\n\n*1. Prospector.* Find Seep, cook iron in it, set up a bench. No power yet.\n\n*2. Field.* The first power, the first circuit, and two rigs that bring up ore and oil.\n\n*3. Works.* Oil and gas split into useful parts, better metals and circuits, and super lava. The biggest stage.',
 'The second half\n\n*4. Fissile.* Duskium and reactors that run on cold. Ends at the Launch Gate.\n\n*5. Leviathan.* An oil platform out at sea.\n\n*6. Worldeater.* A digger in the Shattered Belt, a broken world of our own.\n\n*7. Faultbreaker.* It cracks the rock and brings up light.\n\nEach giant gives the one thing that the next one is built from.')
ch(0, 'first_hour', 'Your first hour', 'hand_scanner',
 T('1. Craft a *Hand Scanner* and set it to Seep.\n2. Walk to a bright chunk, find the pool, fill a bucket.\n3. Take *Bogsalt* and *Boglight* from its shore.\n4. Craft a *Seep Crucible*. Cook iron in Seep over coal: that is *Ferrotite*.\n5. Craft a *Rig Hammer* and a *Parts Bench*.\n6. Make a *Hand Crusher*, then Tar Resin and Seals.\n7. Make a *Field Kiln* and wall it with Bog Bricks.\n8. Join Ferrotite and Coke into *Rigsteel*. Stage 2 is open.', items='hand_scanner seep_bucket seep_crucible ferrotite_ingot rig_hammer parts_bench field_kiln rigsteel_ingot'))
ch(0, 'scanning', 'Finding things', 'survey_scanner',
 T('A scanner shades the chunks on its map that hold what you pick. Brighter means more.', pic='scan', items='hand_scanner survey_scanner survey_station signal_flag'),
 'You can pick from the list, or *any ore you carry*, also from other mods. A better scanner hears rarer things.\n\n*Hand Scanner:* 5 by 5 chunks. Seep, common ores, shallow oil.\n\n*Survey Scanner:* 9 by 9. Adds gas, Pressium and every ore, and tells how much is left.\n\n*Survey Station:* 33 by 33 from one spot. Also hears oil under the sea.\n\nOres show only in chunks somebody has been to. Hidden deposits show anywhere.',
 'Deposits lie under whole areas and are not blocks you can dig. A rig draws on what lies in its reach. They run low in the end, but never quite dry up.\n\nThe *Core Sampler* gives exact numbers for one chunk, the *Pressure Gauge* reads the deposits below you.\n\nA *Signal Flag* marks its chunk on everyone\'s scanner. Name it on an anvil first.', make='hand_scanner survey_scanner core_sampler pressure_gauge signal_flag')
ch(0, 'making', 'Making parts', 'parts_bench',
 T('Most parts come from the *Parts Bench*. Pick one from its list and it is made from what you carry. Plates, rods and wire also wear a *Rig Hammer* a little.\n\nEverything else is made in a machine. The recipe pages in this book name it under each recipe.\n\nThe Rig Hammer also turns machines, checks the walls of a Field Kiln, and makes the end of a pipe pull instead of push.\n\nThe *Auto Bench* of stage 3 makes parts by itself.', items='parts_bench rig_hammer auto_bench'), make='rig_hammer parts_bench')
ch(0, 'power', 'Power and lines', 'insulated_wire',
 T('Everything runs on *FE*, so generators and cables of other mods work as well.\n\n*Bare Wire* 120 FE a tick. It bites!\n*Insulated Wire* 2,000 FE a tick, safe to touch.\n*Nightcopper Cable* 200,000 FE a tick.\n\n*Hose* is cheap and slow, *Pipe* is faster, *High-Pressure Pipe* carries 4,000 mB a tick, gas and Coremelt too.\n\nA pipe pushes into what it touches. Use a *Rig Hammer* on an end to make it *pull* out of a tank instead.', items='bare_wire insulated_wire nightcopper_cable hose pipe high_pressure_pipe'),
 T('Handy helpers\n\n*Capacitor:* put one in a powered machine and it works twice as fast, for two and a half times the power.\n\n*Fluid Tank:* 16 buckets each. A full box of them, up to 5 by 5 by 8, becomes one big tank.\n\n*Conveyor:* takes items from behind it and puts them into what stands in front. Redstone stops it.\n\n*Flare Stack:* burns gas you have no use for.\n\n*Memory Card:* copies the redstone setting of one machine to another.', items='capacitor fluid_tank conveyor flare_stack memory_card'), make='bare_wire insulated_wire pipe hose fluid_tank conveyor capacitor')
ch(0, 'heat', 'The heat ladder', 'coremelt_bucket',
 T('Every hot or cold liquid has its heat. Hotter work needs a hotter liquid.', pic='liquids'),
 T('*10  Sunmelt.* Coremelt with Coreglass, after the Worldeater.\n*8  Coremelt,* the super lava. From a Melt Forge.\n*6  Tarfire.* Lava, Tar and Coke in a Field Kiln.\n*4  Lava.*\n*-6  Duskwater,* liquid cold. From stage 4.\n\nCoremelt melts ordinary buckets and tanks: use a *Melt Bucket* and a *Melt Tank*. In the open it cools to Tarfire, unless it stands on Cinder Brick or Corestone.\n\nTarfire burnt in a crucible or kiln doubles its speed.', items='sunmelt_bucket coremelt_bucket tarfire_bucket duskwater_bucket melt_bucket melt_tank'), make='tarfire_bucket')
ch(0, 'upgrades', 'Upgrades', 'speed_upgrade',
 T('Rigs take two upgrades, works take four. The same one can go in more than once.\n\n*Speed:* half again as fast, three quarters more power.\n*Thrift:* a fifth less power.\n*Yield:* a tenth more of what it makes.\n*Reach:* drills, pumps and surveys reach further.\n*Heat:* furnaces run faster, a Melt Generator gets more from its lava.\n*Silent:* no noise, and monsters near by lose interest.\n*Overclock:* three times as fast while Duskwater is piped in. Not for rigs.', items='speed_upgrade thrift_upgrade yield_upgrade reach_upgrade heat_upgrade silent_upgrade overclock_upgrade'), make='upgrade_blank speed_upgrade thrift_upgrade yield_upgrade reach_upgrade heat_upgrade silent_upgrade overclock_upgrade')

# ================================================================ 1
ch(1, 'seep', 'Seep', 'seep_bucket',
 T('A dark green liquid in small pools, in caves and swamps. It turns iron into our first metal.', pic='pool', items='seep_bucket bogsalt boglight tarstone'),
 'Set a Hand Scanner to *Seep* and follow it. A pool fills up again by itself, as long as you leave the *spring* under it alone.\n\n*Bogsalt* crystals grow round the pool and grow back. Crushed, they go into seals, acid and mud.\n\n*Boglight* is a glowing fungus from the same places, for lanterns and the Hard Hat.\n\n*Tarstone* is black rock at the surface. Cook it for Tar, and remember the place: shallow oil lies below.')
ch(1, 'crucible', 'Seep Crucible', 'seep_crucible',
 'One block that burns coal. Pour Seep or Tar in with a bucket or a Seep Flask.\n\nIt makes *Ferrotite* and *Seepcopper*, the first two metals, *Tar* from Tarstone, *Coke* from coal and Tar, and *Tar Resin* for boards and seals.\n\nCoke burns twice as long as coal.\n\nLater a *Heating Coil* in place of the fuel lets it run on power.', make='seep_crucible ferrotite_ingot seepcopper_ingot tar_bucket coke tar_resin seep_rubber bog_bricks')
ch(1, 'crusher', 'Hand Crusher', 'hand_crusher',
 'Put something in, then hold right-click with an empty hand to turn the crank.\n\nIt grinds metals and Bogsalt to dust. Raw ore gives *two dusts* instead of one ingot, so it doubles your ore from the first day.\n\nThe Powered Crusher of stage 2 does the same without the work.', make='hand_crusher bogsalt_dust ferrotite_dust')
ch(1, 'kiln', 'Field Kiln', 'field_kiln',
 T('It joins two metals into an alloy, or smelts two things at once.', pic='kiln', items='field_kiln bog_bricks rig_hammer'),
 'How to build it\n\nPlace the *Field Kiln*, then build a cube of 3 by 3 by 3 out of *Bog Bricks* behind it, with the kiln in the middle of the front at the bottom.\n\nLeave the middle and the hole in the top empty.\n\nUse a *Rig Hammer* on it to see where bricks are missing. Sneak while you do, and it places the ones you carry.\n\nThe first thing to make is *Rigsteel*, which opens stage 2.', make='field_kiln rigsteel_ingot seal')
ch(1, 'outfit', 'A prospector\'s kit', 'hard_hat',
 T('*Seep Flask:* four buckets of any liquid. Right-click to scoop, sneak and right-click to pour.\n\n*Hard Hat:* lights up the dark around you.\n\n*Rig Boots:* wade through Seep and mud at nearly full speed. They also keep off acid and the bite of Bare Wire.\n\n*Climbing Line:* fire it at a cliff or a ceiling and it unrolls to the ground.\n\n*Rig Lantern, Seepwood, Tarcrete:* to build with. Seepwood does not burn, and you walk faster on Tarcrete.', items='seep_flask hard_hat rig_boots climbing_line rig_lantern seepwood_planks tarcrete'), make='seep_flask hard_hat rig_boots climbing_line rig_lantern')

# ================================================================ 2
ch(2, 'generator', 'First power', 'burner_generator',
 T('The *Burner Generator* makes 60 FE a tick from any furnace fuel, Tar or crude oil. It powers what stands next to it, and charges tools put into it.', pic='machines'), T('A Core Drill needs 100 FE a tick and a Pumpjack 80, so plan for *two generators* for each rig.\n\n*Bare Wire* carries it over to the rig. It bites whoever touches it, so wear Rig Boots or put it out of reach. *Insulated Wire* is safe, and carries far more.\n\nCoke burns twice as long as coal, and once a Pumpjack runs, crude oil costs nothing.', items='burner_generator bare_wire capacitor'), make='burner_generator motor machine_casing bearing')
ch(2, 'valve', 'The first circuit', 'valve_board',
 'Circuits come in six steps, and each one is made from the one before.\n\nThe *Valve Board* is the first. Its Blank Board is Tar Resin and paper, and Vacuum Valves do the switching.\n\nWith it you make the *Field Controller*, the brain of both rigs.\n\nThe *Circuit Press* makes twice as many circuits from the same parts, and you need it for everything from stage 3 on.', make='blank_board vacuum_valve valve_board field_controller circuit_press chimegold_ingot chimegold_contact')
ch(2, 'core_drill', 'Core Drill', 'ferrotite_drill_head',
 T('Brings up ore from the rock under its chunk, without digging a hole. Put down a *Field Controller*, open it, and hand over the parts.', pic='drill'), PARTS('core_drill'),
 'What it needs\n\n*100 FE a tick,* a *drill head* and a liquid.\n\n*Water* is enough for ordinary ores, but heads wear fast.\n*Drilling Mud* makes a head last three times as long, and brings up *Pressium Ore*, *Deep Amber* and *Hushstone* as well.\n*Heavy Mud* holds back the deepest rock.\n*Bite Mud* gives twice the ore, and wears down every head that is not Saltsteel.\n\nOpen its window to see whether there is Pressium below.', make='ferrotite_drill_head drilling_mud_bucket')
ch(2, 'pumpjack', 'Pumpjack', 'crude_oil_bucket',
 T('Pumps up shallow oil from the chunks around it. Look for it with a scanner, or build where you found Tarstone.', pic='pump'), PARTS('pumpjack'),
 T('It runs on *80 FE a tick*. Opening the well takes *4 buckets of Drilling Mud*, once.\n\nEvery liquid has its own port:\n\nblack: *Crude Oil*\nwhite: *Natural Gas*\nblue: *Brine*\ngreen: a little *Seep*, so you never have to look for pools again.\n\nWhen one of the tanks is full, look at the others too. A Flare Stack gets rid of spare gas.', items='crude_oil_bucket natural_gas_bucket brine_bucket seep_bucket flare_stack'), make='pump_core')
ch(2, 'pressium', 'Pressium', 'pressium_ingot',
 T('A dense green metal, too deep to mine. The Core Drill brings up its ore when it runs on *Drilling Mud*. A Survey Scanner shows where there is some.\n\nCook the ore with *Bite*, our acid, and Coke in a Field Kiln.\n\nYour first Pressium opens *stage 3*.', items='pressium_ore bite_bucket coke pressium_ingot'), make='bite_bucket pressium_ingot')
ch(2, 'shop', 'The workshop', 'powered_crusher',
 'Five machines that stretch what you have\n\n*Powered Crusher:* two dusts from every raw ore.\n\n*Ore Washer:* two or three dusts, and sometimes something extra. It needs a Filter, which you clean by right-clicking on water.\n\n*Wire Mill:* four wires from every ingot.\n\n*Circuit Press:* twice the circuits.\n\n*Heating Coil:* runs a Seep Crucible or a Field Kiln on power.', make='powered_crusher wire_mill ore_washer filter heating_coil gearbox blackbrass_ingot')
ch(2, 'tools2', 'Tools of the field', 'powered_drill',
 T('*Powered Drill:* takes any drill head. Charge it in a Burner Generator. Sneak and right-click for 3 by 3.\n\n*Cutting Torch:* cuts metal blocks at once. *Sneak and right-click a rig* to pack it up without losing a single part.\n\n*Electric Winch:* hang it up and right-click to let the line down. Climb on and it pulls you up fast.\n\n*Muffler:* no block makes a sound within 8 blocks of it.', items='powered_drill cutting_torch electric_winch muffler'), make='powered_drill cutting_torch electric_winch muffler')

# ================================================================ 3
ch(3, 'works', 'The Works Controller', 'works_controller',
 T('One block, fourteen machines. Put it down, open it, pick a plan and hand over the parts.', pic='works'),
 'Before you build\n\nA *Hologram Projector* shows a plan where it would stand: blue where there is room, red where something is in the way. Right-click it for the next plan.\n\nMost works take four upgrades, and each liquid has a port of its own colour.\n\nA Cutting Torch packs any of them up again, with every part.', make='pressteel_ingot pressure_casing etched_board hum_chip pressure_circuit works_controller hologram_projector high_pressure_pipe')
ch(3, 'separator', 'Gas Separator', 'lift_gas_bucket', T('Splits gas, crude oil and brine into two parts each. It needs a clean *Filter*.', model='gas_separator', items='natural_gas_bucket lift_gas_bucket condensate_bucket'), PARTS('gas_separator'), make='lift_gas_bucket')
ch(3, 'still', 'Field Still', 'rig_fuel_bucket', T('Boils crude oil into *Rig Fuel* and Heavy Tar. It also makes *Clearseep*, *Rigplast* and *Litholite*.', model='field_still', items='rig_fuel_bucket clearseep_bucket rigplast litholite'), PARTS('field_still'), make='rig_fuel_bucket clearseep_bucket rigplast litholite boosted_rig_fuel_bucket')
ch(3, 'turbine', 'Gas Turbine', 'compressed_gas_bucket', T('Burns gas or fuel. Takes ten seconds to get up to speed.', model='gas_turbine'), PARTS('gas_turbine'),
 'Power from each fuel, in FE a tick\n\n*Natural Gas* 500\n*Rig Fuel* 1,000\n*Compressed Gas* 1,200\n*Boosted Rig Fuel* 1,500\n*Fault Fuel* 6,000 (stage 7)\n\nSo let a Pumpjack feed a turbine from the start, and squeeze the gas in a *Compressor* as soon as you can.\n\nA *Battery Bank* holds 4 million FE and keeps it when you pick it up. Right-click it with a *Dense Cell* for four times the room.', make='compressor compressed_gas_bucket battery_bank crystal_cell dense_cell')
ch(3, 'arc', 'Arc Kiln', 'cindersteel_ingot', T('Every Field Kiln recipe, eight at a time, and metals no other fire can join.', model='arc_kiln'), PARTS('arc_kiln'),
 T('The extra slot\n\nA pinch of one of these changes the whole batch:\n\n*Hum Dust:* a tenth more metal.\n\n*Litholite:* twice as fast, for more than twice the power.\n\n*Husk:* a third of the power, but slower.\n\nPlain smelting gets no bonus.', items='hum_dust litholite husk'), make='cindersteel_ingot bellsteel_ingot')
ch(3, 'forge', 'Melt Forge', 'coremelt_bucket', T('Turns Tarfire into *Coremelt*, the super lava. Emberglass and Corestone too.', model='melt_forge', items='coremelt_bucket emberglass corestone melt_tank'), PARTS('melt_forge'), make='cinder cinder_bricks coremelt_bucket emberglass corestone melt_tank melt_bucket')
ch(3, 'meltgen', 'Melt Generator', 'tarfire_bucket', T('Runs on anything molten, in FE a tick: *lava* 200, *Tarfire* 600, *Coremelt* 1,800.', model='melt_generator'), PARTS('melt_generator'))
ch(3, 'station', 'Survey Station', 'resonator', T('Surveys 33 by 33 chunks from one spot, and hears what lies *under the sea*.', model='survey_station'), PARTS('survey_station'), make='resonator')
ch(3, 'control', 'Control Room', 'pressure_circuit', T('Every machine of yours on one wall: see how it runs, switch it on or off.', model='control_room'), PARTS('control_room'))
ch(3, 'depot', 'Depot', 'hover_crate', T('216 slots and four tanks. Empties what stands at its *orange* side, fills what stands at the *green*.', model='depot'), PARTS('depot'))
ch(3, 'duskium', 'Duskium Separator', 'duskium', T('Spins *Duskium* out of its ore, and four dusts out of each raw metal.', model='duskium_separator', items='duskium_ore pitchstone duskium husk'), PARTS('duskium_separator'),
 'The way to Duskium\n\n1. Make a drill head with a *Pressium* tip.\n2. Run a Core Drill on *Heavy Mud*, where a Survey Scanner hears Duskium.\n3. It brings up *Duskium Ore* and *Pitchstone*. The ore turns to Husk while you carry it, but keeps in a chest.\n4. Spin the ore with *Bite Mud* in this machine.\n\nPitchstone cooks into *Pitch Uranium*, which counts as uranium in every mod.\n\nYour first Duskium opens *stage 4*.', make='heavy_mud_bucket bite_mud_bucket pressium_drill_head duskium pitch_uranium')
ch(3, 'heads', 'Drill heads', 'pressium_drill_head',
 T('A head is a *tip* on a *body*, and any tip goes on any body.\n\nTips\n*Ferrotite:* ordinary rock.\n*Pressium:* the deepest rock, in Heavy Mud.\n*Seep Diamond:* a quarter more ore, lasts twice as long.\n*Shadesteel:* twice as fast (stage 4).\n*Abyssite:* three times as fast (stage 5).\n*Coreglass:* four times as fast (stage 6).\n\nBodies\n*Rigsteel:* plain.\n*Saltsteel:* Bite Mud does not wear it.\n*Bellsteel:* now and then brings up something rare.'), make='pressium_drill_head seep_diamond saltsteel_ingot')
ch(3, 'comfort', 'Handy machines', 'auto_bench',
 T('*Auto Bench:* put in one of the part you want, then the materials. It keeps making more.\n\n*Recycler:* takes things apart and gives back most of what went in.\n\n*Lift Pad:* step on to float up 24 blocks, sneak to come down.\n\n*Hover Crate:* a chest that floats. Sneak and right-click to push it.', items='auto_bench recycler lift_pad hover_crate'),
 T('*Pipe Gun:* click a start and an end, and it lays the pipe or wire you carry.\n\n*Pipeline Pump:* empties a tank or a pool behind it.\n\n*Resonator:* hold it against an ore and the whole vein comes loose.', items='pipe_gun pipeline_pump resonator'), make='auto_bench recycler lift_pad hover_crate pipe_gun pipeline_pump memory_chip')

# ================================================================ 4
ch(4, 'cold', 'Living with Duskium', 'pressium_canister',
 T('Duskium drinks in heat. While you carry it, it *slows you down*, dims your sight and *fades to Husk*.\n\nA *Pressium Canister* on you stops the fading. A *Cold Locker* keeps it for good, and plain food in it grows back.\n\nThe whole *Sealed Suit* takes away the rest: no slowing, no dimming, air under water. You need it again for the Shattered Belt.', items='pressium_canister cold_locker radiation_meter sealed_hood sealed_jacket sealed_trousers sealed_boots'), make='pressium_canister sealed_cloth radiation_meter sealed_hood sealed_jacket sealed_trousers sealed_boots cold_locker')
ch(4, 'processor', 'Dusk Processor', 'dusk_processor',
 'The third circuit. It takes three new things:\n\n*Nightcopper,* from Seepcopper and Duskium in the Arc Kiln. It carries power without loss.\n\n*Dusk Wafers,* cut from Duskium with acid.\n\n*Nightsteel,* the walls of a reactor.\n\nNearly every machine of this stage asks for one, so make a stack.', make='nightcopper_ingot nightcopper_wire nightsteel_ingot dusk_wafer dusk_processor cold_core duskwater_bucket')
ch(4, 'rods', 'Fuel rods', 'dusk_rod', T('The *Rod Assembler* fills Rod Shells. What stands next to a rod in the reactor matters.', model='rod_assembler'), PARTS('rod_assembler'),
 'Power in FE a tick, and how long it lasts\n\n*Starter* 150, 40 minutes. Hardly gets cold.\n*Dusk* 400, 1 hour. 100 more for every Dusk Rod beside it, and colder.\n*Tar* 250, 3 hours. Calms the rods beside it.\n*Salt* 100, 1 hour. Makes Duskwater.\n*Chime* 300, 1 hour. One second in five its row gives three times the power.\n*Amber* 200, 90 minutes. Warms the reactor and calms its neighbours.\n\nA Powered Crusher gets the shell back out of a Spent Rod.', make='rod_shell starter_rod dusk_rod tar_rod salt_rod chime_rod amber_rod')
ch(4, 'reactor', 'Cold Reactor', 'reactor_controller',
 T('It gets *colder* as it runs, and gives more power the colder it is. At the bottom it freezes solid. It never explodes.', pic='reactor'),
 'How to run it\n\nPut in rods, and pipe in *something warm*: gas, lava, Tarfire or Coremelt. Set the amber mark, and it lets warmth in by itself whenever it gets colder than that.\n\nIt gives a quarter of its power when warm, all of it at *-120 degrees* and a quarter more from *-170* on. At *-200* it freezes.\n\nCoremelt warms best: a bucket does as much as eight buckets of lava.\n\nFrozen? A *Thermal Lance* thaws it. Start with Starter Rods to learn.',
 T('Nine rods.', model='cold_reactor'), PARTS('cold_reactor'), T('Twenty-five rods. Changes more slowly.', model='large_reactor'), PARTS('large_reactor'), T('Forty-nine rods, up to 45,000 FE a tick with Dusk Rods alone.', model='grand_reactor'), PARTS('grand_reactor'), make='reactor_controller heat_exchanger gloamglass husk_bricks thermal_lance gloam_battery')
ch(4, 'clash', 'Clash Generator', 'twinstone', T('Something molten on one side, *Duskwater* on the other. In FE a tick: lava 3,000, Tarfire 6,000, Coremelt 12,000.', model='clash_generator'), PARTS('clash_generator'), make='twinstone')
ch(4, 'beacon', 'Dusk Beacon', 'dusk_lens', T('While it has power, *no monster appears* by itself within 96 blocks. Spawners still work.', model='dusk_beacon'), PARTS('dusk_beacon'), make='dusk_lens')
ch(4, 'gear4', 'Shadesteel and suits', 'shadesteel_pickaxe',
 T('*Shadesteel* tools charge like the Powered Drill. Sneak and right-click: 3 by 3, or a whole tree with the axe.', pic='suits', items='shadesteel_pickaxe shadesteel_axe shadesteel_sword night_goggles ember_hood melt_lance'),
 '*Night Goggles:* see in the dark and through liquids. They work in the off hand too.\n\n*Ember Suit:* the whole set lets you swim in lava, even in Coremelt, on top of all the Sealed Suit does.\n\n*Melt Lance:* fill it with Coremelt and it melts a tunnel 3 wide, 3 high and 6 long. Ores come out smelted.\n\n*Gloam Lamp:* sheds darkness or violet light.', make='shadesteel_ingot shadesteel_pickaxe shadesteel_axe shadesteel_sword night_goggles ember_jacket melt_lance')
ch(4, 'gate', 'Launch Gate', 'boosted_rig_fuel_bucket',
 T('The way to the *Shattered Belt*. You need it for the Worldeater, not for the Leviathan.', pic='gate'), PARTS('launch_gate'),
 'Fill it with *50 million FE* and *64 buckets of Boosted Rig Fuel*, then open it. That is needed only once: the gate stays open.\n\nWalk through and you stand on a pad of your own. *Click the arrow* in the middle of the pad to go home.\n\nDo not go without a whole *Sealed Suit*: there is no air out there.')

# ================================================================ 5
ch(5, 'giants', 'How giants work', 'leviathan_controller',
 T('All three are built in the same way, and they *build themselves*.', pic='levnight'),
 'Building\n\n1. Hold the controller where it should stand. An outline shows the machine and whether it fits.\n2. Put it down, open it, hand over the parts of a stage. You can bring them bit by bit.\n3. The stage builds itself. There are four, and each one already does something.\n\nA *Cutting Torch*, sneaking, takes it all down again. Every part comes back.\n\nWhile it stands, its blocks cannot be broken.',
 'Running\n\n*Ports* at the foot take pipes and wires, but also a bucket in your hand.\n\n*Drill heads* wear out in three hours and come back blunt. Make them again on the Parts Bench for much less.\n\nIt works only while someone is near or its chunks are kept loaded. When a tank or its store is full, it waits.\n\n*Upgrades* fit here too.',
 'Rooms\n\nEach giant has *seven rooms*, added in nearly any order. Click a *+* in its window, then hand over the parts.\n\nEvery room has a console with two slots:\n\nA *circuit* sets how good the room is. It is never used up. The better the circuit, the better the room.\n\nA *supply* lasts an hour and counts as two circuit steps more. It comes out used, and a little material makes it fresh again.')
ch(5, 'site5', 'Finding a site', 'depth_sounder',
 T('It has to stand in an *ocean*, 8 to 60 deep under all four legs, at least 96 blocks from the next Leviathan.\n\nA *Survey Station* on the coast finds offshore oil. Then take a boat and use a *Depth Sounder* over the water: it tells how deep it is, how much oil is in reach, and whether the platform fits.\n\nBring food and a bed. This takes a while.', items='survey_station depth_sounder leviathan_controller'), make='depth_sounder leviathan_controller platform_frame')
ch(5, 'build5', 'Building the Leviathan', 'platform_frame', *[STAGE('leviathan', n) for n in range(1, 5)], make='steel_hull steel_truss deck_plating leg_casing mooring_line derrick_section drill_string blowout_preventer safety_rail rig_pipe')
ch(5, 'run5', 'Running the Leviathan', 'leviathan_drill_head',
 T('The ladder leads up to a walkway with six ports: oil, gas, brine, power, fuel and cargo.', pic='walk'),
 'From stage 1 it pumps *brine*. From stage 3 it drills: put in a *Leviathan Drill Head* and give it 2,000 FE a tick.\n\nOil comes at 60 mB a tick, finished at 100. Gas and *Abyssite* come along: one crystal a minute, finished four. One in a hundred brings an *Abyssal Heart*.\n\nThe *power house* burns Rig Fuel or its own gas for 6,000 FE a tick, finished 12,000. More than it needs, so let it sell the rest through the power port.', make='leviathan_drill_head')
ch(5, 'rooms5', 'Its rooms', 'sea_filter',
 T('*Pump:* more brine. (Legs)\n*Engine:* more power from the same fuel. (Decks)\n*Switch House:* everything takes less power. (Decks)\n*Bunk Room:* feeds and heals everyone on board, and you wake up here. (Decks)\n*Drill Floor:* more oil and gas. (Derrick)\n*Workshop:* drill heads last longer. (Bunk Room)\n*Control Room:* more Abyssite. (Workshop)\n\nIn brackets: what has to stand first.\n\nBelow: the supplies, in the same order.', items='sea_filter oil_cartridge power_fuse ration_crate mud_cartridge grinding_wheel sounding_tape'), make='sea_filter oil_cartridge power_fuse ration_crate mud_cartridge grinding_wheel sounding_tape')
ch(5, 'abyssite', 'Abyssite', 'abyssite',
 T('Deep-sea crystal. Only the Leviathan brings it up, and the Worldeater is built from it.', pic='dive', items='abyssite tidesteel_ingot abyssal_processor abyssal_heart dive_hood dive_jacket dive_trousers dive_boots'),
 '*Tidesteel* is Abyssite and Saltsteel, quenched in Duskwater in a Melt Forge.\n\n*Abyssal Processor:* the fourth circuit, and the best yet for a room.\n\n*Dive Suit:* all four pieces give air and sight under water. You swim far faster and dig as if on land. It is sealed too, so it also works in the Shattered Belt.', make='abyssite_dust tidesteel_ingot abyssal_processor dive_hood dive_jacket dive_trousers dive_boots')

# ================================================================ 6
ch(6, 'belt', 'The Shattered Belt', 'star_shard',
 T('A broken world: slabs of rock adrift under a cracked planet.', pic='belt', items='beltrock raw_beltium star_shard air_maker sealed_hood'),
 '*No air.* Wear a whole Sealed, Ember or Dive Suit, or stay near a powered *Air Maker* (10 blocks).\n\n*Little weight.* You jump far and land softly.\n\n*No monsters.* If you fall off, the pad pulls you back, with half your health.\n\n*Raw Beltium* is the ore here. *Star Shards* grow on top of the plates. You can mine both by hand, and you need both for the Worldeater.\n\n*Drift Boots* halve your weight anywhere, and no fall hurts.', make='air_maker star_dust beltium_ingot skysteel_ingot drift_boots')
ch(6, 'site6', 'Finding a site', 'seam_finder',
 T('The Worldeater is 71 long and 31 wide, and all its legs need ground. Look for a *wide plate*, at least 128 blocks from the next one.', pic='eat'), T('Use a *Seam Finder* where you stand. It tells how much ore is in reach, where the richest seam is, and whether the digger fits here.\n\nOne giant can dig a seam for a few hours at full speed. After that it goes on at a tenth. A *Reach Upgrade* lets it dig wider.', items='seam_finder worldeater_controller'), make='seam_finder worldeater_controller excavator_frame')
ch(6, 'build6', 'Building the Worldeater', 'excavator_frame', *[STAGE('worldeater', n) for n in range(1, 5)], make='boom_section digger_bucket wheel_hub plasma_jet plasma_hull star_lamp')
ch(6, 'run6', 'Running the Worldeater', 'bucket_teeth',
 T('It digs with *Bucket Teeth*, which last three hours. Digging takes 8,000 FE a tick, and 16,000 when finished.\n\nIts *reactor* holds two fuel rods and never freezes. Any rod gives *forty times* its usual power here.\n\nFinished, it brings up about nine items a second, and about two *Coreglass* a minute. Coreglass comes from nowhere else.\n\n*Its store has 27 slots and fills in about a minute.* Empty it through the ore port, or build the *Relay Room* and set *Relay Pads* at home.', items='bucket_teeth dusk_rod tidal_rod relay_pad coreglass'), make='bucket_teeth relay_pad')
ch(6, 'rooms6', 'Its rooms', 'signal_crystal',
 T('*Air Room:* air and your own weight on board.\n*Cooling Room:* more power from the same rods.\n*Sorting Room:* pick an ore, and it digs for that.\n*Crusher Room:* more ore, and dust if you like.\n*Tooth Shop:* Bucket Teeth last longer.\n*Relay Room:* sends the store to your Relay Pads, in any dimension.\n*Core Lens:* more Coreglass.\n\nBelow: the supplies, in the same order.', items='air_canister coolant_pack sorting_screen crusher_jaw weld_rods signal_crystal core_filter'), make='air_canister coolant_pack sorting_screen crusher_jaw weld_rods signal_crystal core_filter')
ch(6, 'coreglass', 'Coreglass', 'coreglass',
 T('Cooled light from the heart of a planet, and what the Faultbreaker is built from.\n\n*Core Processor:* the fifth circuit.\n\n*Sunmelt:* the hottest lava, heat 10. In a Melt Lance a bucket of it lasts twice as long.\n\n*Tidal Rod:* 350 FE a tick for eight hours.\n*Core Rod:* 1,200 FE a tick for an hour, and very cold.', items='coreglass core_processor sunmelt_bucket tidal_rod core_rod'), make='coreglass_dust core_processor sunmelt_bucket tidal_rod core_rod')

# ================================================================ 7
ch(7, 'site7', 'Finding a site', 'shale_sounder',
 T('It works in the *Overworld* and in the *Shattered Belt*, on open ground, 96 blocks from the next one.\n\nIt levels dirt, sand and stone by itself. Trees and buildings stop it.', pic='fau'), T('Use a *Shale Sounder* first. It tells what lies in reach, where the richest rock is, and whether the machine fits here.\n\nClear any trees, and leave open sky above: the tower is about 44 blocks tall.', items='shale_sounder faultbreaker_controller'),
 T('What it brings up\n\nIn the Overworld: *Shale Oil*, *Natural Gas* and *Lithium Brine*.\n\nIn the Shattered Belt: *Sunmelt*, *Nebula Gas* and *Duskwater*. There you can also feed it Duskwater in place of water, a quarter as much.\n\n*Faultlight* comes in both, three times as much in the Belt.', items='shale_oil_bucket natural_gas_bucket lithium_brine_bucket sunmelt_bucket nebula_gas_bucket duskwater_bucket faultlight_bucket'), make='shale_sounder faultbreaker_controller fault_casing')
ch(7, 'build7', 'Building the Faultbreaker', 'fault_casing', *[STAGE('faultbreaker', n) for n in range(1, 5)], make='pad_concrete frack_pump pressure_ring relief_valve')
ch(7, 'run7', 'Pressure and surges', 'perforator',
 T('Put in a *Perforator*, water and any sand. Then set the *pumps* in the window, from 0 to 100.', pic='surge'),
 'The rock never keeps still: the pressure moves *up to 14 either way* from what you set.\n\n*Below 50* the water is wasted.\n*From 50* the rock cracks, faster with more pressure.\n*At 90* the relief valve opens and it all has to wait a minute. Nothing breaks.\n\nSo *75 is safe*, and more is a gamble.\n\nAt 100% cracked comes the *surge*: half a minute of everything at ten times the speed. Then it starts again.',
 'Power\n\nThe pad takes 200 FE a tick, the tower 2,000, the pumps 5,000 and the finished machine *10,000*.\n\nThe first surge takes a while. *Fill its power store before you start*, it holds 20 million FE, or it may run dry halfway.\n\nThe *Boiler House* burns the machine\'s own gas and makes it feed itself.', make='perforator')
ch(7, 'rooms7', 'Its rooms', 'quake_roll',
 T('*Water Works:* uses less water.\n*Sand Shed:* uses less sand.\n*Boiler House:* power from its own gas.\n*Quake Room:* listens to the rock and keeps the pressure right by itself. Build this one first!\n*Surge Room:* longer surges, and lets one go early.\n*Husk Lab:* turns Husk back into Duskium.\n*Light Lab:* more Faultlight.\n\nBelow: the supplies, in the same order.', items='water_sieve sand_binder burner_tip quake_roll valve_spring waking_salt light_prism'), make='water_sieve sand_binder burner_tip quake_roll valve_spring waking_salt light_prism')
ch(7, 'faultlight', 'Faultlight', 'fault_shard',
 T('Light that sank into the rock when the world was young.\n\n*Faultsteel:* the best metal of all.\n*Fault Fuel:* the best fuel for a Gas Turbine.\n*Fault Rod:* 1,400 FE a tick, and twice that one second in five.\n*Fault Processor:* the sixth and last circuit. It fits the rooms of *all three giants*, and supplies last twice as long with it.', items='faultlight_bucket fault_shard faultsteel_ingot fault_fuel_bucket fault_rod fault_processor'), make='fault_shard faultsteel_ingot fault_fuel_bucket fault_rod lithium_salt lithium_cell fault_processor nebula_glass')
ch(7, 'catalysts', 'Catalysts', 'first_ember',
 T('Every giant has a violet slot. Put a rare item in, and the giant finds things it never would alone. *One is used up every ten minutes* of work, and it does not come back.\n\nFrom weak to strong: Star Shard, Coreglass, Abyssal Heart, and from our other mods *Void Alloy* and the *Void Ingot*.\n\nThey bring diamonds, emeralds and more. Point at the slot to see what yours can find, and how likely it is.', items='star_shard coreglass abyssal_heart starwrought:void_alloy dwquests:void_ingot'),
 T('Three things are found in no other way, about one for every twelve Void Ingots:\n\n*Drowned Moon,* in the Leviathan.\n*Planet Seed,* in the Worldeater.\n*First Ember,* in the Faultbreaker.\n\nTogether they make the *Genesis Upgrade*. It counts as two each of Speed, Thrift, Yield and Reach, and as one Silent. One fits in each machine.\n\nThis is the end of the road, for now.', items='drowned_moon planet_seed first_ember genesis_upgrade'), make='genesis_upgrade')

def build(A, D, L, NAME, ID='ironstar'):
    """writes guide.json and the pictures, and adds the texts to L"""
    find = {}
    for p in sorted(glob.glob(D + f'{ID}/recipe/**/*.json', recursive=True)):
        r = json.load(open(p, encoding='utf-8')); t = r['type'].split(':')[1]; q = os.path.relpath(p, D + f'{ID}/recipe').replace('\\', '/')[:-5]
        if t in ('stonecutting', 'smelting', 'blasting', 'smoking'): continue
        for n in [r.get('result', {}).get('id')] + [r[k]['id'] + '_bucket' for k in ('pours',) if r.get(k)]:
            if n: find.setdefault(n.split(':')[1] if n.startswith(ID) else n, []).append((q, r))
    made = {v.get('id') for l in find.values() for _, r in l for k in ('result', 'extra', 'pours', 'also') for v in [r.get(k)] if isinstance(v, dict)}; ids = {t.lower(): f'{ID}:{n}' for n, t in NAME.items()}
    for l in open('recipes.txt', encoding='utf-8'):                                      # gen.py leaves these three machines to the stage files, so a line for them could be forgotten
        q = [x.strip() for x in l.split('|')]
        if len(q) > 2 and q[1] in ('Field Still', 'Gas Separator', 'Duskium Separator'): o = re.sub(r' x\d+$', '', q[0]).lower(); assert {ids.get(o), ID + ':' + o.replace(' ', '_')} & made, 'nothing makes ' + q[0]
    many, missing, out, seen = [], [], [], set(); real = lambda i: i if ':' in i else f'{ID}:{i}'
    def pick(i):
        l = find.get(i)
        if not l: missing.append(i); return ''
        l = sorted(l, key=lambda x: ('used_' in json.dumps(x[1]), '/' not in x[0], i not in x[0].split('/')[-1], len(x[0])))
        if len(l) > 1: many.append(f'{i}: {l[0][0]} of {[x[0] for x in l]}')
        return f'{ID}:{l[0][0]}'
    for n, (t, _) in enumerate(TABS): L[f'ironstar.guide.tab.{n}'] = t
    for tab, id, title, icon, pages, make in C:
        assert id not in seen, id; seen.add(id); L[f'ironstar.guide.{id}'] = title; ps = []
        for k, p in enumerate(pages):
            q = {}
            if 't' in p: L[f'ironstar.guide.{id}.{k + 1}'] = p['t']; assert p['t'].count('*') % 2 == 0, (id, k); q['text'] = f'ironstar.guide.{id}.{k + 1}'
            for f in ('model', 'plan', 'stage'):
                if p.get(f): q[f] = p[f]
            if p.get('pic'): q['pic'] = p['pic']; assert os.path.exists(f"guide_pics/{p['pic']}.png"), p['pic']
            if p.get('items'): q['items'] = [real(i) for i in p['items']]; [sys.exit(f'guide: no item {i} in {id}') for i in p['items'] if ':' not in i and i not in NAME]
            ps.append(q)
        assert icon in NAME, icon; out.append(dict(id=id, tab=tab, icon=real(icon), pages=ps, make=[pick(i) for i in make]))
    if missing: sys.exit(f'guide: no recipe makes {missing}')
    json.dump({'tabs': [real(i) for _, i in TABS], 'chapters': out}, open('src/main/resources/guide.json', 'w', encoding='utf-8', newline='\n'), indent=1)
    os.makedirs(A + 'textures/gui/guide', exist_ok=True); used = {p.get('pic') for c in C for p in c[4]} | {f'{g}{n}' for g in ('lev', 'eat', 'fau') for n in range(1, 5)}
    for p in sorted(used - {None}): shutil.copy(f'guide_pics/{p}.png', A + 'textures/gui/guide/')
    L.update({'ironstar.guide.search': 'Search', 'ironstar.guide.none': 'Nothing found', 'ironstar.guide.jei': 'Click: how to make it. Right-click: what it is for', 'ironstar.guide.parts': 'What it takes', 'ironstar.guide.with': 'Plus the controller', 'ironstar.guide.size': '%s wide, %s deep, %s tall', 'ironstar.guide.stage': 'Stage %s: %s', 'ironstar.guide.make': 'How to make it', 'ironstar.guide.table': 'Crafting table', 'ironstar.guide.sneak': 'Sneak and right-click a machine to read about it'})
    print('guide:', len(out), 'chapters,', sum(len(c['pages']) for c in out), 'pages before recipes,', sum(len(c['make']) for c in out), 'recipes'); print('\n'.join(many))
if __name__ == '__main__': cut(); print(sum(os.path.getsize(p) for p in glob.glob('guide_pics/*')) // 1024, 'KB of pictures')
