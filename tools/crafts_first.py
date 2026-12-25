"""First steps: a welcome page, tips, and tabs for backpacks, furnaces, kitchens, graves, small rooms and pylons.
MORE and CUT work like those in crafts_more: parts added to tabs that exist, and lines that moved out of them."""
B = 'sophisticatedbackpacks:'

WEL = ('welcome', '&bWelcome', 'minecraft:compass', 'tip @minecraft:compass =&bWelcome | This book is a map, not a list of chores. Every square is something you can make, find or learn. Start where you like, and come back when you are lost. A quest with a tick box only wants to be read.', [
    ('right', None, 25, [('minecraft:bread', 16)], """
        tip @minecraft:book =&bThis book | Click a square to read it. The line shows what comes before. Finished ones turn bright.
        tip @minecraft:chest !big =Take your rewards | A finished quest holds something for you. Click the reward, or take all of them at once with the button in the corner.
        tip @minecraft:crafting_table =Nothing to hand in | Have the thing in your pockets once, and the quest knows. You keep it.
        tip @minecraft:player_head <tip_take_your_rewards =Play together | A party shares its quests: what one finishes is done for all. The party button is at the top left of your inventory.
        tip @minecraft:spyglass <^ =Find a quest | Ctrl and F searches the whole book. Tab goes to the next page, Space back to the middle.
        tip @minecraft:map <tip_find_a_quest =Pin it | Pin a quest from its own page, and it stays on your screen while you work."""),
    ('left', None, 25, [('minecraft:torch', 32)], """
        tip @minecraft:oak_log =&bYour first day | Wood, stone, food, a bed. The oldest advice is still right. Chapter 1 goes through it with you.
        tip @minecraft:white_bed !big =Sleep | Your bed is where you wake after a fall. Until you have one, a sleeping bag gets you through the night.
        tip @minecraft:cooked_beef =Eat | Digging many blocks at once makes you hungry fast. Carry more food than you think you need.
        tip @minecraft:oak_door <tip_sleep =Settle down | Find a flat place with room to grow. Machines take more of it than houses do.
        tip @minecraft:filled_map <tip_settle_down !big =Claim it | Open the big map with M, choose claims, and draw over the squares of land you live on. Then nobody else can break what stands there."""),
    ('right', 'tip_this_book', 25, [('minecraft:experience_bottle', 4)], """
        tip @minecraft:nether_star !big =&bWhere it all leads | Four chapters, one road. The Main Questline in the list on the left has them all.
        tip @minecraft:diamond_pickaxe =Chapter 1 | From wood to diamonds, and through the first gate.
        tip @minecraft:netherite_ingot =Chapter 2 | Real power, real storage, and the End.
        tip @starwrought:black_hole_singularity !big =Chapter 3 | Our own road through the stars. At its end is a Cosmic Black Hole, and nothing in this world is harder to make.
        tip @minecraft:command_block =Chapter 4 | One Cosmic Black Hole, one creative item. Take your time."""),
    ('left', 'tip_your_first_day', 25, [('minecraft:book', 4)], """
        tip @minecraft:bookshelf !big =&bPick a road | You do not need every mod. Take one for power, one for storage and one for fun, and let the rest wait.
        tip @minecraft:redstone =I like machines | Create if you want to see it turn. Immersive Engineering for heavy industry. Mekanism if you want it quick and strong.
        tip @minecraft:amethyst_shard <^ =I like magic | Ars Nouveau for spells you put together. Iron's Spells for a fight. Occultism if you do not mind the company.
        tip @minecraft:wheat <^ =I like a quiet farm | Mystical Agriculture, Productive Bees, Productive Trees. Sooner or later all of them grow diamonds.
        tip @minecraft:iron_sword <^ =I like a fight | See Bounties, then the Twilight Forest, then whatever still frightens you.
        tip @minecraft:bricks <^ =I like to build | Building tips has a tab of its own. So do furniture and color.
        tip @minecraft:rail <^ =I like to look around | The exploring tabs list the lands, ruins and worlds that are really out there."""),
    ('right', None, 25, [('ironstar:rig_hammer', 1)], """
        tip @ironstar:rig_hammer !big =&bOur own mods | Made for Event Horizon, and found nowhere else. They stand right below this section, in the list on the left.
        tip @ironstar:abyssal_heart =IronStar Industries | Star-forged industry: scan for ore, burn strange fuels, build three giants.
        tip @starwrought:star_sieve <^ =Starwrought | Pressed matter and starlight, up to the black hole.
        tip @starhold:silo_controller <^ =Starhold | Silos as tall as houses, and shuttles that carry between them.
        tip @dwquests:void_ingot <^ =Hollow Void | A Rift, three weekly bosses, and a Merchant who winks.
        tip @startouched:rift_forge <^ =Star Touched | A wreck that is not from here, and a forge that takes the weapon you already have.
        tip @minecraft:writable_book <tip_our_own_mods !big =The Event Horizon Guide | One book for all of them. A book and an iron nugget make it."""),
])

TIP = ('tips', '&eTips and tricks', 'minecraft:lantern', 'tip @minecraft:lantern =&eTips and tricks | Small things nobody tells you. Read, try, tick.', [
    ('right', None, 25, [('minecraft:paper', 8)], """
        tip @minecraft:knowledge_book =&eHow do I make this? | The list at the right side of your inventory holds every item there is. Point at one and press R for how it is made.
        tip @minecraft:crafting_table !big =What is it good for? | Press U instead, and you see everything it goes into.
        tip @minecraft:hopper =The plus | In a recipe, the small plus puts the ingredients on the bench for you. Hold Shift for as many as will fit.
        tip @minecraft:gold_nugget <^ =Remember this one | Press A over an item, and it stays on the left side until you press A again.
        tip @minecraft:name_tag <^ !big =One mod only | Type @ and a mod's name into the search bar: @create shows only Create.
        tip @minecraft:barrier <tip_one_mod_only =Not this | A minus leaves a word out: ingot -gold.
        tip @minecraft:glass_pane <tip_one_mod_only =Too much on the screen? | Ctrl and O hides the list, and brings it back."""),
    ('left', None, 25, [('minecraft:chest', 4)], """
        tip @minecraft:chest =&eYour hands and pockets | Most of the work is moving things about. It can be quicker.
        tip @minecraft:iron_ingot =Drag | Hold the button and draw over slots to share a stack out. With Shift, everything you pass over jumps across. The mouse wheel moves things one at a time.
        tip @minecraft:lava_bucket <^ !big =The trash slot | Beside your inventory is one slot that throws things away. The last one can still be taken back. T hides it.
        tip @minecraft:ender_chest <^ =Sort it | The middle button sorts a backpack or one of the better chests.
        any crafting_on_a_stick:crafting_table crafting_on_a_stick:smithing_table crafting_on_a_stick:stonecutter @crafting_on_a_stick:crafting_table =A bench in your pocket | A crafting table on a stick. It opens anywhere.
        toolbelt:belt !big =Tool belt | Your tools hang on it, out of the way. Hold its key and choose one from the ring.
        toolbelt:pouch | One more place on the belt.
        utilityvest:leather_utility_vest <toolbelt:belt | Whole hotbars, worn on your chest. Save the one you build with, load the one you fight with. X fills up what you used.
        utilityvest:iron_utility_vest | Room for more. It goes on through gold and diamond.
        utilityvest:netherite_utility_vest !big | The largest."""),
    ('right', 'tip_how_do_i_make_this', 25, [('minecraft:iron_pickaxe', 1)], """
        tip @minecraft:iron_pickaxe !big =&eA whole vein at once | Hold the Ultimine key and break one block. Up to sixty-four like it go together. The key is in Controls under FTB Ultimine, and you want one your thumb finds.
        tip @minecraft:target =Another shape | With the key held, the up and down arrows change the shape: tunnels, stairs, squares.
        tip @minecraft:iron_hoe <^ =Not only stone | It fells trees, reaps fields, tills earth and strips logs, all the same way.
        tip @minecraft:apple <^ =It makes you hungry | Every block costs food. That is the price.
        any simplemagnets:basicmagnet simplemagnets:advancedmagnet @simplemagnets:basicmagnet !big =A magnet | Everything within five blocks comes to you. H turns it off.
        simplemagnets:advancedmagnet | Up to eleven blocks, and you can tell it what to leave.
        any simplemagnets:basic_demagnetization_coil simplemagnets:advanced_demagnetization_coil @simplemagnets:basic_demagnetization_coil =Not here | Magnets leave things alone around it. Put one beside machines that drop items on the floor."""),
    ('left', 'tip_your_hands_and_pockets', 25, [('minecraft:ender_pearl', 4)], """
        tip @minecraft:ender_pearl =&eGetting home | Type these in the chat, with the slash.
        tip @minecraft:red_bed !big =/sethome and /home | Stand where you live and set it. You have one, so choose well.
        tip @minecraft:recovery_compass <^ =/back | Takes you to where you were before. After a fall, too.
        tip @minecraft:beacon <^ =/spawn | Where everyone began.
        tip @minecraft:player_head <tip_sethome_and_home =/tpa and a name | Asks a friend if you may come. They have to say yes.
        tip @minecraft:compass <tip_back =/rtp | Somewhere far away that nobody picked. Good for finding new land. Once in ten minutes, and never in the End."""),
    ('right', None, 25, [('minecraft:glow_berries', 16)], """
        tip @minecraft:spyglass =&eLook closer | There is more on your screen than you think.
        tip @minecraft:oak_sign =What am I looking at? | The box at the top names the block, the mod it is from, and what it is doing right now.
        tip @minecraft:filled_map !big =The map | M opens it. Right-click to leave a mark, and give it a name.
        tip @minecraft:amethyst_shard <^ =Zoom | Hold Z.
        tip @minecraft:experience_bottle <^ !big =Skill trees | K opens them. You earn points as you play: fighting, digging, moving, farming and power each have a tree.
        tip @minecraft:clock <tip_the_map =Leave the lights on | On the claim map, Shift and a click keep a square of land awake while you are far away. Machines there go on working. Use few of them, for the server feels every one."""),
    ('left', None, 50, [('minecraft:redstone', 16)], """
        any trashcans:item_trash_can trashcans:liquid_trash_can trashcans:energy_trash_can trashcans:ultimate_trash_can @trashcans:item_trash_can =&eBlocks worth knowing | One block that eats what you do not want. There is one for items, one for liquids and gases, and one for power.
        trashcans:ultimate_trash_can | All three in one.
        multipiston:multipistonblock <^ !big | A piston for many blocks at once. You choose which side they go in and which they come out. Good for hidden doors.
        torchmaster:megatorch <^ | One torch, and no monsters in a very large circle.
        torchmaster:frozen_pearl <torchmaster:megatorch | It takes away the lights a feral flare lantern left behind.
        rangedpumps:pump <^ !big | Empties lakes, and lava seas too, a little further out each time. It wants power and a pipe, and it puts stone where the liquid was.
        shrink:shrinking_device <^ | Makes you very small, and big again. Small enough for a gap one block high.
        tip @shrink:shrinking_device =In a bottle | Shrink an animal instead, and a glass bottle picks it up."""),
    ('right', 'tip_look_closer', 25, [('minecraft:emerald', 2)], """
        tip @minecraft:observer !big =&eWhen it does not work | Nine times out of ten it is one of these.
        tip @minecraft:redstone_torch =The wrong side | Most machines have a page for their sides. Something has to be set to go in, and something else to come out.
        tip @minecraft:lever <^ =Redstone | A machine can wait for a signal, or stop for one. Look for the small torch on its page.
        tip @minecraft:lightning_rod <^ =No power | Look at the bar. If it is empty, follow the cable back.
        tip @minecraft:crafter <^ =Full | A machine with nowhere to put things stops. Empty it, or put a trash can behind it.
        tip @minecraft:writable_book <^ =Read its book | Many mods have a guide of their own, and it was written by the people who made it."""),
])

BAC = ('sophisticatedbackpacks', '&6Backpacks', B + 'netherite_backpack', B + 'backpack =&6Backpacks | Wear it on your back and press B. Everything in it stays with you, and it can learn dozens of tricks.', [
    ('right', None, 50, [(B + 'upgrade_base', 1)], """
        sophisticatedbackpacks:copper_backpack =&6Larger ones | Put metal around the old one. What is inside stays inside.
        sophisticatedbackpacks:iron_backpack | More room, and more places for upgrades.
        sophisticatedbackpacks:gold_backpack | More again.
        sophisticatedbackpacks:diamond_backpack !big | Room for days.
        sophisticatedbackpacks:netherite_backpack !big | The largest. At a smithing table.
        tip @minecraft:cyan_dye <^ =Make it yours | A backpack and two dyes: one for the leather, one for the trim.
        tip @sophisticatedbackpacks:backpack <^ =Put it down | Sneak and click, and it stands on the ground like a chest. Pipes can use it there."""),
    ('left', None, 50, [('minecraft:leather', 8)], """
        sophisticatedbackpacks:upgrade_base x2 !big =&6Upgrades | Leather, string and iron. Every trick starts from one.
        sophisticatedbackpacks:pickup_upgrade | What you pick up goes straight into the backpack.
        sophisticatedbackpacks:magnet_upgrade <pickup_upgrade | Pulls things in from around you.
        sophisticatedbackpacks:advanced_magnet_upgrade <magnet_upgrade | From further away, and you can say exactly what.
        sophisticatedbackpacks:advanced_pickup_upgrade <pickup_upgrade | Sort by item, by mod or by tag.
        sophisticatedbackpacks:feeding_upgrade <^ !big | Food in the backpack feeds you. You never eat by hand again.
        sophisticatedbackpacks:advanced_feeding_upgrade <feeding_upgrade | Decide how hungry you have to be first.
        sophisticatedbackpacks:sleeping_upgrade <^ | A sleeping bag that folds out of it."""),
    ('right', 'upgrade_base', 100, [('minecraft:chest', 4)], """
        sophisticatedbackpacks:deposit_upgrade !big =&6In and out | Sneak and click a chest with the backpack, and it empties into it.
        sophisticatedbackpacks:advanced_deposit_upgrade | Only what belongs there.
        sophisticatedbackpacks:restock_upgrade <^ | The other way: it fills itself from the chest.
        sophisticatedbackpacks:advanced_restock_upgrade | Only what you need.
        sophisticatedbackpacks:refill_upgrade <^ !big | Keeps the stacks in your pockets full while you build.
        sophisticatedbackpacks:advanced_refill_upgrade | Also gives you a block from the backpack when you pick it with the middle button.
        sophisticatedbackpacks:filter_upgrade <^ | Says what pipes may put in or take out.
        sophisticatedbackpacks:advanced_filter_upgrade | Says it more exactly."""),
    ('left', 'upgrade_base', 100, [('minecraft:cobblestone', 64)], """
        sophisticatedbackpacks:void_upgrade !big =&6Tidy | Throws away what you choose. Be careful what you choose.
        sophisticatedbackpacks:advanced_void_upgrade | Can throw away only what is too much.
        sophisticatedbackpacks:compacting_upgrade <^ | Presses four into one.
        sophisticatedbackpacks:advanced_compacting_upgrade !big | Nine into one, too. Ingots become blocks while you walk."""),
    ('right', 'copper_backpack', 150, [('minecraft:copper_block', 4)], """
        sophisticatedbackpacks:stack_upgrade_starter_tier =&6More in each slot | Half as much again.
        sophisticatedbackpacks:stack_upgrade_tier_1 | Twice as much in every slot.
        sophisticatedbackpacks:stack_upgrade_tier_2 | Four times.
        sophisticatedbackpacks:stack_upgrade_tier_3 !big | Eight times.
        sophisticatedbackpacks:stack_upgrade_tier_4 !big | Sixteen times. And two of them multiply.
        any sophisticatedbackpacks:stack_downgrade_tier_1 sophisticatedbackpacks:stack_downgrade_tier_2 sophisticatedbackpacks:stack_downgrade_tier_3 @sophisticatedbackpacks:stack_downgrade_tier_1 <^ =Less in each slot | Yes, really. For when you want a little of everything."""),
    ('left', 'upgrade_base', 100, [('minecraft:coal', 32)], """
        sophisticatedbackpacks:crafting_upgrade !big =&6A workshop on your back | A crafting table on its own page.
        sophisticatedbackpacks:stonecutter_upgrade | A stonecutter.
        sophisticatedbackpacks:smithing_upgrade | A smithing table.
        sophisticatedbackpacks:anvil_upgrade | An anvil.
        sophisticatedbackpacks:smelting_upgrade <^ | A furnace. It burns while you walk.
        sophisticatedbackpacks:auto_smelting_upgrade !big | Takes the ore from the backpack by itself, and puts the ingots back.
        any sophisticatedbackpacks:blasting_upgrade sophisticatedbackpacks:auto_blasting_upgrade @sophisticatedbackpacks:blasting_upgrade <smelting_upgrade =For ore | Quicker, for ore and metal only.
        any sophisticatedbackpacks:smoking_upgrade sophisticatedbackpacks:auto_smoking_upgrade @sophisticatedbackpacks:smoking_upgrade <smelting_upgrade =For food | Quicker, for food only.
        any sophisticatedbackpacks:chipped/mason_table_upgrade sophisticatedbackpacks:chipped/carpenters_table_upgrade sophisticatedbackpacks:chipped/glassblower_upgrade sophisticatedbackpacks:chipped/loom_table_upgrade sophisticatedbackpacks:chipped/botanist_workbench_upgrade sophisticatedbackpacks:chipped/alchemy_bench_upgrade sophisticatedbackpacks:chipped/tinkering_table_upgrade @sophisticatedbackpacks:chipped/mason_table_upgrade <^ =A bench for each trade | All seven of Chipped's benches fit in, one page each."""),
    ('right', 'upgrade_base', 150, [('minecraft:experience_bottle', 8)], """
        sophisticatedbackpacks:tank_upgrade !big =&6Liquids, power and more | A tank at the side of it.
        sophisticatedbackpacks:pump_upgrade | Moves liquid between the tank and the blocks beside it.
        sophisticatedbackpacks:advanced_pump_upgrade | Also from the world around you, and into the bucket you hold.
        sophisticatedbackpacks:xp_pump_upgrade !big | Keeps your levels in the tank, where a fall cannot take them.
        sophisticatedbackpacks:battery_upgrade <^ | It takes some of the room, and keeps power there instead.
        sophisticatedbackpacks:jukebox_upgrade <^ | Music.
        sophisticatedbackpacks:advanced_jukebox_upgrade | A whole evening of it."""),
    ('left', 'gold_backpack', 150, [('minecraft:ender_pearl', 8)], """
        sophisticatedbackpacks:tool_swapper_upgrade !big =&6For the field | Hit a tree and you hold the axe. Hit stone and you hold the pickaxe.
        sophisticatedbackpacks:advanced_tool_swapper_upgrade | And you say which tool for what.
        sophisticatedbackpacks:alchemy_upgrade <^ | Drinks your potions for you when it is time.
        sophisticatedbackpacks:advanced_alchemy_upgrade | You decide when that is.
        sophisticatedbackpacks:mob_catcher_upgrade <^ | An animal in a backpack. It does not mind.
        sophisticatedbackpacks:advanced_mob_catcher_upgrade | Monsters, too."""),
    ('right', 'diamond_backpack', 500, [('minecraft:nether_star', 1)], """
        sophisticatedbackpacks:inception_upgrade !big =&6The best two | Backpacks in backpacks. It costs a Nether Star.
        sophisticatedbackpacks:everlasting_upgrade !big | It cannot burn, vanish or fall out of the world. Neither can what is inside."""),
])

F = 'ironfurnaces:'
FUR = ('ironfurnaces', '&7Furnaces', F + 'netherite_furnace', 'minecraft:furnace =&7Furnaces | Ten seconds for one ingot. You can do better.', [
    ('right', None, 50, [('minecraft:coal', 32)], """
        copper_furnace =&7Faster ones | Nine seconds. A start.
        iron_furnace !big | Eight seconds.
        silver_furnace | Seven. You can skip it.
        gold_furnace <iron_furnace | Six seconds.
        diamond_furnace !big | Four seconds.
        emerald_furnace | Two seconds.
        crystal_furnace <diamond_furnace | Two seconds as well, for Eyes of Ender instead of emeralds. It makes a little more power.
        obsidian_furnace <emerald_furnace !big | One second.
        netherite_furnace !big | Four ingots in a second."""),
    ('left', None, 50, [('minecraft:iron_ingot', 8)], """
        upgrade_iron =&7Upgrades | Sneak and click a furnace that stands already. It keeps everything in it, and you save the furnace.
        upgrade_gold | From iron to gold.
        upgrade_diamond | From gold to diamond.
        upgrade_emerald | From diamond to emerald.
        upgrade_obsidian !big | From emerald to obsidian.
        upgrade_netherite !big | From obsidian to netherite."""),
    ('right', 'iron_furnace', 100, [('minecraft:redstone', 16)], """
        augment_blasting =&7Augments | Turns it into a blast furnace. Only ore and metal, and faster.
        augment_smoking | Turns it into a smoker. Only food, and faster.
        augment_speed <^ !big | Half the time, twice the fuel.
        augment_fuel | Fuel lasts twice as long. A quarter slower.
        augment_factory <^ !big | Now it is a factory: many things at once, on power instead of coal.
        augment_generator <^ | It smelts nothing any more. It burns fuel and makes power.
        tip @ironfurnaces:augment_generator =How much power? | Iron makes 40 a tick, gold 160, diamond 240, obsidian 500, netherite 1,000."""),
    ('left', 'diamond_furnace', 150, [('minecraft:redstone_block', 2)], """
        heater !big =&7No more coal | Give this block power. It heats furnaces far away.
        item_heater | Put it into the heater once, so that it knows where to ask. Then put it in the furnace where the coal goes."""),
    ('right', 'netherite_furnace', 1000, [('minecraft:diamond_block', 1)], """
        rainbow_plating !big =&7All of them at once | One furnace of each kind goes in.
        rainbow_core !big | A netherite furnace behind colored glass.
        million_furnace !big | The Rainbow Furnace. With one of every furnace linked to it, it makes 50,000 a tick."""),
])

C = 'cookingforblockheads:'
CAB = '{oak,spruce,birch,dark_oak,cherry}'
KIT = ('cookingforblockheads', '&aThe kitchen', C + 'cooking_table', C + 'recipe_book =&aThe kitchen | Cooking for Blockheads: a book that knows what you can cook from what you have, and a kitchen that does it.', [
    ('right', None, 50, [('minecraft:apple', 16)], f"""
        cookingforblockheads:crafting_book =&aThe book | This one also cooks: click a dish, and it is made from your pockets.
        cookingforblockheads:cooking_table !big | The heart of a kitchen. Everything that touches it belongs to it.
        any cookingforblockheads:white_fridge #cookingforblockheads:fridges @cookingforblockheads:white_fridge =A fridge | What is in it counts as yours. Two on top of each other make a tall one.
        any cookingforblockheads:white_counter {C}{{gray,black,brown,red,blue,green}}_counter @cookingforblockheads:white_counter <cooking_table =Counters | A place to work, and a chest inside.
        any cookingforblockheads:white_cabinet {C}{{gray,black,brown,red,blue,green}}_cabinet @cookingforblockheads:white_cabinet =Cabinets | For the wall above.
        any cookingforblockheads:white_oven #cookingforblockheads:ovens @cookingforblockheads:white_oven <cooking_table !big =An oven | Now the book can bake and roast as well. It cooks nine things at a time.
        cookingforblockheads:no_filter_edition <^ | The other book. It shows every dish there is, even those you cannot make yet."""),
    ('left', None, 50, [('minecraft:milk_bucket', 1)], f"""
        any cookingforblockheads:sink {C}{{white,gray,black,brown,red,blue}}_sink @cookingforblockheads:sink !big =&aWater, milk and the rest | A sink gives water to every recipe, and it never runs dry.
        cookingforblockheads:milk_jar | Milk for the kitchen.
        cookingforblockheads:cow_jar !big | Milk that never ends. Stand a cow on the jar and let an anvil fall. She is fine.
        cookingforblockheads:tool_rack <^ | Knives and pots on the wall. Recipes find them there.
        any cookingforblockheads:spice_rack cookingforblockheads:fruit_basket @cookingforblockheads:spice_rack =Spices and fruit | Small shelves. The kitchen looks into them, too.
        cookingforblockheads:cutting_board | For recipes that ask for a cutting board.
        cookingforblockheads:toaster <^ | Bread goes in. Toast comes out."""),
    ('right', 'white_oven_any', 100, [('minecraft:snow_block', 8)], f"""
        cookingforblockheads:heating_unit !big =&aA better kitchen | Put it in the oven, and it runs on power, not coal.
        cookingforblockheads:ice_unit | Put it in the fridge, for snow and ice.
        cookingforblockheads:preservation_chamber | Put it in the fridge, and the last of each thing stays. Never plant from nothing again.
        any cookingforblockheads:white_connector cookingforblockheads:connector {C}{{gray,black,brown,red,blue}}_connector @cookingforblockheads:connector <^ =Around the corner | Fills the corner, and joins both sides.
        any cookingforblockheads:black_kitchen_floor {C}{{white,gray,brown,red,blue}}_kitchen_floor @cookingforblockheads:black_kitchen_floor =The floor | It joins kitchen blocks that stand apart."""),
    ('left', 'milk_jar', 50, [('minecraft:oak_planks', 32)], f"""
        any storagedelight:{CAB}_drawer @storagedelight:oak_drawer =&aCupboards of wood | Storage Delight: drawers in every wood, and they really open.
        any storagedelight:{CAB}_drawer_with_books @storagedelight:oak_drawer_with_books =Cookbooks | A drawer with a shelf of books above it.
        any storagedelight:{CAB}_cabinet_with_glass_doors @storagedelight:oak_cabinet_with_glass_doors <^ !big =Glass doors | For the good plates.
        any storagedelight:{CAB}_single_door_cabinet @storagedelight:oak_single_door_cabinet =A tall one | For the brooms.
        any storagedelight:{CAB}_cabinet_with_stone_bricks_countertop storagedelight:{CAB}_cabinet_with_polished_andesite_countertop @storagedelight:oak_cabinet_with_stone_bricks_countertop <^ =A worktop | With a top of stone."""),
])

T = 'tombstone:'
GRA = ('tombstone', '&8Graves', T + 'decorative_tombstone', 'tip @tombstone:decorative_tombstone =&8Graves | When you fall, everything you had goes into a grave on that spot. Nothing is lost, and it does not run out of time.', [
    ('right', None, 50, [('minecraft:torch', 32)], """
        tip @tombstone:grave_key !big =&8After a fall | You wake with a Grave Key. Hold it, and it shows you the way.
        tip @minecraft:chest =Take it back | Sneak on the grave, or click it. Everything goes back where it was, armor too.
        tip @minecraft:ender_eye <^ =The quick way | Put an Ender Pearl to the key on a crafting table. Now hold the button, and it takes you straight there.
        tip @minecraft:iron_sword <^ =Go prepared | Whatever killed you may still be there. Take a sword and something to eat."""),
    ('left', None, 100, [('minecraft:bone', 16)], """
        tombstone:grave_dust x8 !big =&8Grave magic | The dead drop it, now and then.
        any tombstone:dark_marble tombstone:white_marble tombstone:blue_marble tombstone:green_marble tombstone:carmin_marble @tombstone:dark_marble x4 =Grave marble | Dust and stone.
        any tombstone:decorative_grave_simple tombstone:decorative_grave_normal tombstone:decorative_grave_cross tombstone:decorative_tombstone tombstone:decorative_grave_original @tombstone:decorative_grave_cross !big =A grave for nobody | Put it up outside and wait. Some night, a soul will come and haunt it.
        tip @minecraft:soul_lantern =The soul | You will see it over the stone. Click it with one of the things in this tab, and it wakes. Do not ask too much of one grave: it can turn on you.
        tombstone:grave_plate <^ | With a name on it, from an anvil and an iron ingot."""),
    ('right', 'decorative_grave_cross_any', 150, [('tombstone:grave_dust', 4)], """
        tombstone:strange_tablet !big =&8Tablets | Marble and dust. Every tablet starts here, and a soul has to wake it.
        tombstone:tablet_of_home | Takes you to your bed.
        tombstone:tablet_of_recall !big | Takes you to a grave you chose. Sneak beside the grave to change it.
        tombstone:tablet_of_assistance <^ | Takes you to a friend. Write the name on it with an anvil and some dust.
        tombstone:tablet_of_guard <^ | A ghost of a wolf watches this place for a while.
        tombstone:tablet_of_cupidity <^ | It takes you somewhere rich. Few came back. Do not go in your good armor."""),
    ('left', 'grave_dust', 150, [('tombstone:grave_dust', 4)], """
        tombstone:strange_scroll !big =&8Scrolls | Paper and dust. Add one thing, and it becomes a spell. A soul has to wake these, too.
        tombstone:scroll_of_knowledge !big | Holds your levels, for later or for a friend. A little is lost on the way.
        tombstone:scroll_of_preservation | Your good potions stay with you when you fall.
        tombstone:scroll_of_feather_fall <^ | You land softly for a long time.
        tombstone:scroll_of_aquatic_life | You can breathe down there.
        tombstone:scroll_of_true_sight <^ | You see in the dark, under water, and what is invisible.
        tombstone:scroll_of_reach | Longer arms.
        tombstone:scroll_of_purification <^ | Washes off what is bad for you.
        any tombstone:scroll_of_frost_resistance tombstone:scroll_of_lightning_resistance tombstone:scroll_of_mercy tombstone:scroll_of_unstable_intangibility @tombstone:scroll_of_frost_resistance =And others | One for each kind of trouble."""),
    ('right', 'grave_dust', 150, [('minecraft:book', 4)], """
        tombstone:book_of_repairing !big =&8Books | Hold the book in your other hand and the tool in this one, and click a soul. The tool is whole again.
        tombstone:book_of_disenchantment !big | Takes enchantments off, and gives them to you as books.
        tombstone:book_of_recycling <^ | Takes a thing apart, and gives back what it was made of.
        tombstone:book_of_magic_impregnation <^ | Enchants what you hold, or makes its magic stronger.
        tombstone:book_of_soulbound <^ !big | The thing stays with you when you fall.
        tombstone:book_of_scribe <strange_scroll | Copies a scroll."""),
    ('left', 'grave_dust', 250, [('minecraft:totem_of_undying', 1)], """
        tombstone:voodoo_poppet !big =&8Odd things | Wake it with a soul, and it takes your next death for you.
        tombstone:ankh_of_prayer <^ | Pray near a grave, and you learn about death. What you learn buys perks.
        tombstone:book_of_oblivion | Forget them all, and choose again.
        any tombstone:dust_of_vanishing tombstone:dust_of_frost tombstone:smoke_ball @tombstone:dust_of_vanishing <^ =A quick way out | They blink, and you are a few steps back.
        tombstone:fishing_rod_of_misadventure <^ | It catches trouble. Some of it is worth having.
        tombstone:impregnated_diamond <^ | A diamond full of dust.
        tombstone:receptacle_of_familiar !big | Your dog died. It does not have to stay that way.
        tombstone:bone_needle | Says which kind of creature it is for."""),
])

M = 'compactmachines:'
ROO = ('compactmachines', '&dRooms in a box', M + 'new_machine', 'any wall minecraft:polished_deepslate @wall x8 =&dRooms in a box | Compact Machines: a whole room inside one block. Put your machines in there, and carry pipes through the wall.', [
    ('right', None, 150, [('minecraft:ender_pearl', 8)], """
        shrinking_module =&dMake one | An Eye of Ender and a sticky piston.
        enlarging_module | The same, the other way round.
        personal_shrinking_device !big | Click a machine with it, and you are inside. Use it again in there, and you are out.
        new_machine <enlarging_module !big | Eight walls and something precious in the middle. The better that is, the larger the room. JEI shows them all."""),
    ('left', 'new_machine', 150, [('minecraft:glowstone', 16)], """
        tip @compactmachines:wall !big =&dHow large? | What you put in the middle decides. The walls and the two modules stay the same.
        tip @minecraft:copper_ingot =Tiny | A copper ingot. Three blocks each way.
        tip @minecraft:iron_ingot =Small | An iron ingot. Five blocks each way.
        tip @minecraft:gold_ingot =Normal | A gold ingot. Seven.
        tip @minecraft:diamond =Large | A diamond. Nine.
        tip @minecraft:obsidian =Giant | Obsidian. Eleven, and cheaper than the last one.
        tip @minecraft:netherite_ingot !big =Colossal | A netherite ingot. Thirteen.
        tip @minecraft:diamond_hoe <^ =With a field | A diamond hoe. Grass on the floor, 21 blocks each way and 11 high. Bring lamps.
        tip @minecraft:nether_star <tip_with_a_field !big =The largest | A Nether Star. 45 blocks each way: a house for your whole factory.
        tip @minecraft:glowstone <^ =Light it | It is dark in there. Glowstone in the ceiling costs no floor."""),
    ('right', 'new_machine', 250, [('minecraft:redstone_block', 4)], """
        tip @minecraft:observer !big =&dWhat to put in | Anything that is loud, ugly or large, and that you need only once.
        tip @minecraft:blast_furnace =A smelter | Ore in on one side, ingots out on the other. Nobody has to know what goes on inside.
        tip @minecraft:spawner <^ =A place for monsters | Dark, small and shut. They cannot get out.
        tip @minecraft:crafter <^ =One box, one job | Build a line once and make it work. Then it moves with you like any other block."""),
])

P = 'pylons:'
PYL = ('pylons', '&5Pylons', P + 'infusion_pylon', 'minecraft:polished_blackstone x8 =&5Pylons | Five pillars. Each does one thing, and does it for as long as it stands.', [
    ('right', None, 100, [('minecraft:blaze_powder', 8)], """
        infusion_pylon !big =&5For you | It gives you a potion's effect that does not end, however far you go.
        potion_filter | This says which. Click with it while the effect is on you, and it soaks it up. Do it again until it is full.
        tip @minecraft:brewing_stand =Longer potions | The filter counts seconds. A potion with redstone fills it much sooner."""),
    ('left', None, 100, [('minecraft:ender_pearl', 4)], """
        expulsion_pylon !big =&5Against others | Other players cannot stay near it.
        player_filter | Except these. Click your friends with it.
        interdiction_pylon <^ !big | Monsters do not appear near it.
        mob_filter | Only these monsters, then. Click one with it.
        lifeless_filter <interdiction_pylon !big | Nothing at all appears by itself, over 25 squares of land each way."""),
    ('right', 'infusion_pylon', 150, [('minecraft:bone_meal', 32)], """
        harvester_pylon !big =&5For your home | Reaps the field around it and plants it again. Put it in the water, or right above.
        tip @minecraft:hopper =Where does it go? | Put a chest beside it, or a hopper.
        protection_pylon <^ !big | It stops your own hand: you cannot break or hit by accident what you told it to guard.
        block_filter | These blocks. Click one with it."""),
])

ALL = [WEL, TIP, BAC, FUR, KIT, GRA, ROO, PYL]
FD = 'farmersdelight:'
MORE = {
    'fluxnetworks': [
        ('left', None, 50, [('minecraft:redstone', 32)], """
        tip @minecraft:redstone_torch !big =&dWhat is power? | Almost every machine here speaks the same language. Some call it FE and some RF, and it is one thing. Cables from one mod feed machines from another.
        tip @minecraft:clock =A tick | Power is counted for each tick, and a second has twenty of them. Forty a tick is 800 a second.
        tip @minecraft:copper_block =A little in store | A generator that has nowhere to put its power wastes the fuel. Put a battery between.
        tip @minecraft:lightning_rod <^ =The other kinds | Create turns shafts, Modern Industrialization has its own EU, Applied Energistics counts in AE. Their tabs say how to change one into another.
        tip @minecraft:comparator <^ !big =How much do I need? | Look at the machine: it says what it takes a tick. Add them up, and build for twice that."""),
        ('right', 'tip_what_is_power', 100, [('minecraft:coal_block', 4)], """
        any immersiveengineering:watermill immersiveengineering:windmill immersiveengineering:dynamo @immersiveengineering:watermill !big =&dA first generator | Water and wind cost nothing. Immersive Engineering's wheels turn day and night.
        any powah:furnator_starter powah:furnator_basic @powah:furnator_starter =From fire | Powah's Furnator burns coal, and it has six bigger brothers.
        any mekanismgenerators:heat_generator @mekanismgenerators:heat_generator =From heat | Mekanism's sits beside lava, and warms itself.
        any mekanismgenerators:solar_generator powah:solar_panel_starter @mekanismgenerators:solar_generator <^ =From the sun | Little, but for ever. It wants to see the sky.
        any mekanismgenerators:wind_generator @mekanismgenerators:wind_generator !big =From the wind | The higher it stands, the more it makes.
        any mekanismgenerators:bio_generator @mekanismgenerators:bio_generator <^ =From the farm | What you did not eat, it burns.
        any mekanismgenerators:gas_burning_generator @mekanismgenerators:gas_burning_generator !big =From gas | Ethylene, from crops. For many it is the first real power."""),
        ('left', 'tip_a_little_in_store', 150, [('minecraft:redstone_block', 4)], """
        any mekanism:basic_energy_cube mekanism:advanced_energy_cube @mekanism:basic_energy_cube !big =&dKeep it | Mekanism's Energy Cube. It keeps its power when you pick it up.
        any powah:energy_cell_starter powah:energy_cell_basic @powah:energy_cell_starter =A cell | Powah's. It goes up in seven steps.
        any immersiveengineering:capacitor_lv immersiveengineering:capacitor_mv immersiveengineering:capacitor_hv @immersiveengineering:capacitor_lv <^ =A capacitor | Immersive Engineering's. Three sizes, one for each wire.
        any pipez:energy_pipe mekanism:basic_universal_cable powah:energy_cable_starter @pipez:energy_pipe x8 <^ !big =Move it | A cable. Each kind has a limit, and the machine at the far end gets the least.""") ,
        ('right', 'generatorgalore:emerald_generator', 1000, [('minecraft:lapis_block', 4)], """
        dysoncubeproject:beam x16 !big =&dAround the sun | The Dyson Cube Project. You are going to put mirrors around the sun. All of it.
        dysoncubeproject:beam_package | Beams, packed for the trip.
        dysoncubeproject:solar_sail x16 <^ | Copper, glass and lapis. Each one hangs on a beam up there.
        dysoncubeproject:solar_sail_package | Sails, packed for the trip.
        dysoncubeproject:em_railejector_controller <^ !big | A rail as long as a house. Give it packages and power, and it shoots them at the sun.
        dysoncubeproject:ray_receiver_controller !big | The dish that catches what comes back. The more sails up there, the more you get, and friends can share one sphere.""")],
    'modularrouters': [
        ('left', None, 50, [('minecraft:hopper', 2)], """
        tip @minecraft:hopper !big =&aHow pipes think | Something pushes, something pulls, and the pipe only joins them. If nothing moves, nobody is pulling.
        tip @minecraft:chest =In and out | Most pipes put things into every chest they touch. Taking out is what you have to tell them.
        tip @minecraft:name_tag =Filters | A filter lets some things through, or holds some things back. One wrong setting there is behind most full pipes.
        tip @minecraft:compass <^ =Which one gets it first? | The nearest, the farthest, or each in turn. In turn feeds a row of machines evenly.
        tip @minecraft:trapped_chest <^ !big =Leave a way out | Send what fits nowhere into one last chest. Then the line never stops."""),
        ('right', 'item_pipe_any', 100, [('pipez:wrench', 1)], """
        any pipez:gas_pipe @pipez:gas_pipe !big =&aMore for Pipez | For Mekanism's gases.
        pipez:filter_destination_tool | Click a chest with it, and a filter sends its things there and nowhere else."""),
        ('left', 'laserio:logic_chip', 150, [('laserio:logic_chip', 4)], """
        laserio:card_holder !big =&aMore for LaserIO | Keeps your cards together.
        laserio:card_cloner | Copies the settings of one card to the next.
        laserio:card_chemical <^ | For chemicals.
        laserio:filter_nbt | For things that differ only on the inside.""")],
    'sophisticatedstorage': [
        ('right', None, 50, [('minecraft:chest', 4)], """
        tip @minecraft:chest !big =&6One place for each thing | Start with ten chests and a sign on every one. You will thank yourself in a week.
        tip @minecraft:item_frame =A chest for the rest | One chest by the door takes everything. Sort it later.
        tip @minecraft:barrel <^ =When is it time? | When you run past the same chests three times. Then build a controller, or go for one of the big storage mods.
        tip @sophisticatedbackpacks:backpack <^ =And on the way? | Backpacks have a tab of their own."""),
        ('left', 'controller', 150, [('minecraft:redstone', 16)], """
        pocketstorage:psu_1 !big =&6A store in your pocket | Give it one of each, and it picks up the same kind for you. What is too much is thrown away.
        pocketstorage:psu_2 | More of each.
        pocketstorage:psu_3 | More again.
        pocketstorage:psu_4 !big | The largest, for a Nether Star."""),
        ('right', 'controller', 150, [('minecraft:ender_pearl', 8)], """
        dimstorage:dim_core =&6The same chest, twice | Dimensional Storage. Diamond, iron and redstone.
        dimstorage:solid_dim_core | Iron all around it.
        dimstorage:dimensional_chest !big | Give two of them the same number, and they are one chest, in any world.
        dimstorage:dimensional_tank | The same for liquids.
        dimstorage:dimensional_tablet <dimstorage:solid_dim_core | That chest, in your hand.""")],
    'farmersdelight': [
        ('left', 'cooking_pot', 100, [(FD + 'cooked_rice', 8)], """
        cooked_rice =&aFrom the pot | Rice and a bowl. It goes with everything.
        bone_broth !big | Bones have one more use.
        beef_stew <bone_broth | Meat, carrot, potato.
        chicken_soup | For when you are ill.
        vegetable_soup <bone_broth | Whatever the field gives.
        fish_stew <bone_broth | Catch it first.
        pumpkin_soup | For autumn.
        noodle_soup <bone_broth !big | Pasta, egg, pork and kelp.
        fried_rice <cooked_rice | What to do with the rest of the rice.
        mushroom_rice | From the forest.
        dumplings <^ !big | One is never enough.
        cabbage_rolls | Roll them tight.
        stuffed_potato | With meat and milk.
        ratatouille <^ | Onion, tomato, beetroot. No meat.
        pasta_with_meatballs <^ !big | Sit down for it.
        pasta_with_mutton_chop | Sunday.
        squid_ink_pasta | It turns your teeth black.
        glow_berry_custard <^ | It glows a little.
        hot_cocoa | It washes off what ails you."""),
        ('right', 'cutting_board', 50, [(FD + 'tomato', 8)], """
        minced_beef =&aCut and put together | Beef under the knife.
        beef_patty | Fry it.
        hamburger !big | Bun, patty, salad, tomato, onion.
        bacon <^ | Pork under the knife.
        bacon_sandwich | Fried first, please.
        bacon_and_eggs <bacon !big | Good morning.
        chicken_cuts <^ | One chicken, two cuts.
        chicken_sandwich | For the mine.
        any cod_slice salmon_slice @salmon_slice <^ =Fish, cut | Raw is fine. You will see.
        any cod_roll salmon_roll kelp_roll @salmon_roll =Rolls | With rice.
        rice_roll_medley_block !big | A whole tray of them.
        mixed_salad <^ | You should eat more of these.
        fruit_salad | And these."""),
        ('right', 'stove', 100, [('minecraft:sugar', 16)], """
        pie_crust !big =&aSomething sweet | Every pie starts here.
        apple_pie | The oldest one.
        chocolate_pie | Four people, or you.
        sweet_berry_cheesecake | Mind the thorns.
        any honey_cookie sweet_berry_cookie @honey_cookie <^ =Cookies | Hide the tin.
        any apple_cider melon_juice @apple_cider <^ =To drink | Hot in winter, cold in summer.
        melon_popsicle | On a stick."""),
        ('left', 'straw', 50, [('minecraft:string', 16)], """
        canvas =&aFrom straw | Four of them, woven.
        any canvas_rug tatami full_tatami_mat @full_tatami_mat =Something for the floor | Shoes off.
        rope x8 <^ | Climb it, or ring a bell from far below.
        safety_net !big | You bounce. Put it where you always fall.
        any dog_food horse_feed @dog_food <^ =Not for you | Your wolf fights better on it, and your horse runs better.""")]}
CUT = {'sophisticatedstorage': ['sophisticatedbackpacks:'], 'farmersdelight': ['cookingforblockheads:', '=A warm soup |', '=On a plate |', '=In the hand |'], 'mob_grinding_utils': ['pylons:'], 'fluxnetworks': [' ironfurnaces:']}
