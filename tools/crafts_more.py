"""More for the tabs that had too little: family trees of bees and of trees, every seed, and many small things on their own.
MORE holds parts to add to a tab, CUT the lines they take the place of. mod_quests.py puts them in. Written like the rest, see there."""
import re

def family(rows, xp, gift, limit=13):
    """rows: (key, what it comes from, line). Whoever has many children gets a part of their own, so that it all grows like a tree"""
    kids = {}; line = {k: l for k, _, l in rows}; out = []; assert len(line) == len(rows), [k for k in line if [r[0] for r in rows].count(k) > 1]
    for k, up, _ in rows: kids.setdefault(up, []).append(k)
    order = {k: n for n, (k, _, _) in enumerate(rows)}; roots = [u for u in kids if u not in line]; parent = {k: u for k, u, _ in rows}; heads = set()
    def size(k):
        n = 1 + sum(size(c) for c in kids.get(k, []))
        if n > limit or (parent[k] in roots and n > 3): heads.add(k); return 0
        return n
    for r in roots:
        for k in kids[r]: size(k)
        rest = [k for k in kids[r] if k not in heads]
        if rest: heads.add(rest[0]); parent.update({k: rest[0] for k in rest[1:]}); [kids.setdefault(rest[0], []).append(k) for k in rest[1:]]; kids[r] = [k for k in kids[r] if k not in rest[1:]]
    def walk(k): yield k; yield from (x for c in kids.get(k, []) if c not in heads for x in walk(c))
    todo = [k for r in roots for k in kids[r]]
    while todo:                                                             # parents before their children
        k = todo.pop(0); part = list(walk(k)); todo += [c for p in part for c in kids.get(p, []) if c in heads and c != k]
        text = [line[p] if p == k else line[p].replace(' | ', ' | ', 1) if parent[p] == k and k in rows else mark(line[p], parent[p]) for p in part]
        out.append(('right', parent[k], xp, [gift], '\n'.join(text)))
    assert sum(len(p[4].split('\n')) for p in out) == len(rows); return out
def mark(l, up): head, words = l.split(' | ', 1); what, t = (head.split(' =', 1) + [None])[:2]; return f'{what} <{up}' + (f' ={t}' if t else '') + ' | ' + words
def table(text): return [[c.strip() for c in l.split('|')] for l in text.strip().split('\n')]

# ---- bees: kind | comes from | how, and what for. In this pack the foundry pours alloys over a bee's spawn egg
BEES = """
crystalline | nests | Moves into a Nether Quartz Nest in the Nether. Quartz, and the mother of nearly every metal.
gold | nests | Moves into a Nether Gold Nest in the Nether. Or cross a Crystalline Bee with a Mason Bee.
glowing | nests | Moves into a Glowstone Nest in the Nether.
magmatic | nests | Moves into a Nether Brick Nest in the Nether. Handle with care.
slimy | nests | Moves into a Slimy Nest in a swamp. Slime, without the bouncing.
ender | nests | Moves into an End Stone Nest in the End. Pearls. It likes to teleport out of the hive.
draconic | nests | Moves into an Obsidian Nest in the End. In the End it needs no flower at all.
salty | nests | Give salt dust to a plain bee.
frosty | nests | Give a Sweat Bee, from a Snow Nest, something frozen. Ice does it.
tea | nests | A Leafcutter Bee and a bucket of water. What did you expect?
sculk | nests | Give Sculk to a Digger Bee. It hears you.
prismarine | nests | Not on land. Go fishing in a deep ocean.
plastic | nests | Cross a Resin Bee with a Lumber Bee.
silky | nests | Cross a Reed Bee with a Resin Bee. String, by the hive.
silicon | nests | Cross a Nomad Bee with a Reed Bee. Nomads sneak into the nests of Ashy Mining Bees.
iron | crystalline | Cross a Crystalline Bee with an Ashy Mining Bee. The same pair can also give copper, tin and aluminium.
copper | crystalline | Crystalline and Ashy Mining Bee again. Which one you get is luck.
tin | crystalline | Crystalline and Ashy Mining Bee.
aluminum | crystalline | Crystalline and Ashy Mining Bee.
iridium | crystalline | Crystalline and Neon Cuckoo Bee. Cuckoos sneak into the nests of Blue Banded Bees.
menril | crystalline | Crystalline and Neon Cuckoo Bee too.
prosperity | crystalline | Give a Crystalline Bee a Block of Prosperity.
black_quartz | crystalline | Give a Crystalline Bee a Block of Black Quartz.
lead | iron | Cross an Iron Bee with a Blue Banded Bee.
silver | iron | Cross an Iron Bee with a Mason Bee.
nickel | iron | Cross an Iron Bee with a Sweat Bee.
zinc | iron | Cross an Iron Bee with a Sweat Bee too.
osmium | iron | Cross an Iron Bee with a Neon Cuckoo Bee.
uraninite | iron | Cross an Iron Bee with a CreeBee. Stand back.
radioactive | iron | Cross an Iron Bee with a CreeBee. Stand further back.
quartz_enriched_iron | iron | Cross an Iron Bee with a Crystalline Bee.
steel | iron | Pour molten steel over the spawn egg of an Iron Bee, or of a Coal Bee, in the foundry.
cloggrum | iron | Give an Iron Bee a Block of Cloggrum from the Undergarden.
ferricore | iron | Give an Iron Bee a block of Primogel Goo, the first goo of Just Dire Things.
infused_iron | iron | Lay its spawn egg on the Natural Altar of Nature's Aura.
compressed_iron | iron | Put its spawn egg under pressure, in PneumaticCraft's chamber.
energized_steel | iron | Two Iron and two Gold Bees, energized with Powah.
sky_steel | spacial | Drop its spawn egg into lava, with a block of Sky Steel.
antimony | lead | Cross a Lead Bee with a Tin or a Silver Bee.
bronze | copper | Pour molten bronze over the spawn egg of a Copper or a Tin Bee.
brass | copper | Pour molten brass over the spawn egg of a Copper or a Zinc Bee.
constantan | copper | Pour molten constantan over the spawn egg of a Copper or a Nickel Bee.
signalum | copper | Pour molten signalum over the spawn egg of a Copper or a Silver Bee.
sky_bronze | copper | Drop its spawn egg into lava, with charged Certus Quartz and Sky Stone.
lumium | tin | Pour molten lumium over the spawn egg of a Tin or a Silver Bee.
invar | nickel | Pour molten invar over the spawn egg of a Nickel or an Iron Bee.
adamant | nickel | Fuse it with a Diamond Bee in Oritech's foundry.
electrum | silver | Pour molten electrum over the spawn egg of a Silver or a Gold Bee.
iesnium | silver | Throw its spawn egg into Occultism's spirit fire.
refined_glowstone | osmium | Cross an Osmium Bee with a Glowing Bee.
refined_obsidian | osmium | Cross an Osmium Bee with an Obsidian Bee.
sky_osmium | osmium | Drop its spawn egg into lava, with charged Certus Quartz and Sky Stone.
uranite_crystal | radioactive | Give a Radioactive Bee plutonium dust from Oritech.
cyanite | radioactive | Give a Radioactive Bee a Block of Cyanite.
blutonium | cyanite | Feed the spawn egg of a Cyanite Bee to a Radioactive Bee.
magentite | blutonium | Give a Blutonium Bee a Block of Magentite.
ludicrite | blutonium | Feed the spawn egg of a Blutonium Bee to a Cyanite Bee.
ridiculite | ludicrite | Feed the spawn egg of a Magentite Bee to a Ludicrite Bee.
inanite | ridiculite | Feed the spawn egg of a Ludicrite Bee to a Ridiculite Bee.
insanite | inanite | Feed the spawn egg of a Ridiculite Bee to an Inanite Bee. You have gone too far.
blazegold | gold | Give a Gold Bee a block of Blazebloom Goo, the second of Just Dire Things.
regalium | gold | Give a Gold Bee the disc Gloomper Anthem. Stoneborn trade it, in the Undergarden.
tainted_gold | gold | Lay its spawn egg on the Natural Altar of Nature's Aura, with a catalyst for the Nether.
redstone | glowing | Cross a Glowing Bee with a Chocolate Mining Bee. Watch it, it gets out.
lapis | redstone | Cross a Redstone Bee with a Blue Banded Bee.
cinnabar | redstone | Cross a Redstone Bee with a Sweat Bee.
redstone_crystal | redstone | Drop its spawn egg into water, with redstone, a Fluix Crystal and glowstone dust.
redstone_alloy | redstone | Smelt it together with a Silicon Bee, in Ender IO's alloy smelter.
energetic_alloy | redstone | A Redstone, a Gold and a Glowing Bee, in the alloy smelter.
vibrant_alloy | energetic_alloy | An Energetic Alloy and an Ender Bee, in the alloy smelter.
coal | magmatic | Cross a Magmatic Bee with a Leafcutter Bee.
lava | magmatic | Give a Magmatic Bee a bucket of lava.
blazing | magmatic | Cross a Magmatic Bee with a Nomad Bee. Blaze powder.
breeze | magmatic | Cross a Magmatic Bee with a Water Bee, which you fish out of rivers.
sulfur | coal | Cross a Coal Bee with a Magmatic Bee.
niter | coal | Cross a Coal Bee with a CreeBee.
tungsten | coal | Cross a Coal Bee with an Ender Bee.
graphite | coal | Give a Coal Bee a block of graphite.
hop_graphite | coal | Squeeze its spawn egg, in Immersive Engineering's squeezer.
amaramber | coal | Give a Coal Bee Raw Amaramber from the Eternal Starlight.
monazite | sulfur | Give a Sulfur Bee a Block of Monazite.
thermal | amaramber | Cross an Amaramber Bee with a Lava Bee.
deepsilver | amaramber | Cross an Amaramber Bee with an Iron Bee.
obsidian | lava | Cross a Lava Bee with a Water Bee. It makes sense, if you think about it.
starcore | lava | Give a Lava Bee a Starcore from the Eternal Starlight.
strange_matter | lava | Give a Lava Bee a bucket of Oritech's Strange Matter. Do not spill.
sheol_fire | lava | Give a Lava Bee a bucket of Oritech's Sheol Fire.
sulfuric_acid | lava | Give a Lava Bee a bucket of Oritech's sulfuric acid. It does not mind.
prometheum | strange_matter | Its spawn egg and two Overcharged Crystals, in Oritech's atomic forge.
malarite | obsidian | Give an Obsidian Bee Malarite from the Eternal Starlight.
dark_steel | obsidian | An Obsidian and an Iron Bee with coal dust, in the alloy smelter.
end_steel | dark_steel | A Dark Steel and an Obsidian Bee with end stone, in the alloy smelter.
flux | obsidian | Feed the spawn egg of a Redstone Bee to an Obsidian Bee.
infinity | blazing | Feed the spawn egg of an Obsidian Bee to a BlazBee.
crimson_iron | blazing | Cross a BlazBee with an Iron Bee.
azure_silver | crimson_iron | Cross a Crimson Iron Bee with an Ender Bee.
benitoite_crystal | blazing | Give a BlazBee Benitoite Ore.
blazing_crystal | energized_steel | Energized Steel and BlazBees, energized with Powah.
pink_slimy | slimy | Give a Slimy Bee pink slime from Industrial Foregoing.
ether_gas | pink_slimy | Give a Pink Slimy Bee a bucket of Ether Gas.
diamond | lapis | Cross a Lapis Bee with an Ender Bee. The one everybody wants.
emerald | diamond | Cross a Diamond Bee with a Slimy Bee.
titanium | diamond | Cross a Diamond Bee with an Iron Bee.
netherite | diamond | Give a Diamond Bee a Block of Netherite. Worth it.
arcane_crystal | diamond | Give a Diamond Bee a Block of Arcane Crystal.
dark_gem | diamond | Give a Diamond Bee a block of EvilCraft's dark gems.
starlit_diamond | diamond | Give a Diamond Bee a Starlit Diamond.
celestigem | diamond | Give a Diamond Bee a block of the third goo of Just Dire Things.
arcane_essence | diamond | A diamond and Arcane Essence around its spawn egg.
dimensional_shard | diamond | Give a Diamond Bee an Infused Diamond from RFTools.
amethyst | diamond | Any gem turns a Diamond Bee into a bee of its own kind. Give it a block of amethyst.
ruby | diamond | A Diamond Bee and a block of ruby.
sapphire | diamond | A Diamond Bee and a block of sapphire.
peridot | diamond | A Diamond Bee and a block of peridot.
topaz | diamond | A Diamond Bee and a block of topaz.
aquamarine | diamond | A Diamond Bee and a block of aquamarine.
moonstone | diamond | A Diamond Bee and a block of moonstone.
opal | diamond | A Diamond Bee and a block of opal.
onyx | diamond | A Diamond Bee and a block of onyx.
fluorite | diamond | A Diamond Bee and a block of fluorite.
citrine | diamond | A Diamond Bee and a block of citrine.
garnet | diamond | A Diamond Bee and a block of garnet.
rune | arcane_crystal | Give an Arcanus Bee a block of runes.
experience | emerald | Cross an Emerald Bee with a Lapis Bee. Levels, for the picking.
super_experience | experience | Give an Experience Bee a Super Enchanting Template.
niotic_crystal | blazing_crystal | Blazing Crystal and Diamond Bees, energized with Powah.
spirited_crystal | niotic_crystal | Niotic Crystal and Emerald Bees, energized with Powah.
nitro_crystal | spirited_crystal | Spirited Crystal and Redstone Bees, energized with Powah. A great deal of power.
uru_metal | netherite | Pour molten Uru over the spawn egg of an Ancient Bee.
eclipsealloy | netherite | Give an Ancient Bee a block of the fourth goo of Just Dire Things.
spacial | ender | Cross an Ender Bee with a Crystalline Bee. Its combs give Certus Quartz.
platinum | ender | Cross an Ender Bee with a Gold Bee.
fluix | spacial | Give a Spatial Bee a Fluix Pearl.
entro | fluix | Drop its spawn egg into water, with fluix dust and Entro Dust.
pulsating_alloy | ender | An Ender and an Iron Bee, in the alloy smelter.
enderium | platinum | Pour molten enderium over the spawn egg of a Platinum, a Diamond or a Lead Bee.
fluxite | platinum | Grind its spawn egg in Oritech's grinder.
duratium | platinum | Fuse it with an Ancient Bee in Oritech's foundry.
energite | fluxite | Fuse it with a Nickel Bee in Oritech's foundry.
draconium | draconic | Fusion crafting around its spawn egg, with Draconium Cores and dust.
fire_dragonsteel | draconic | A Draconic Bee in a dragon forge, with the blood of a fire dragon.
ice_dragonsteel | draconic | The same, with the blood of an ice dragon.
lightning_dragonsteel | draconic | The same, with the blood of a lightning dragon.
awakened | draconium | Fusion crafting again, with Awakened Cores.
chaos | awakened | And again, with Chaotic Cores. This is the end of the line.
anglesite_crystal | draconic | Give a Draconic Bee Anglesite Ore.
froststeel | frosty | Cross a Frosty Bee with a Cloggrum Bee.
glacite | frosty | Give a Frosty Bee Glacite from the Eternal Starlight.
inferium | prosperity | Infuse its spawn egg on the Infusion Altar. Mystical Agriculture, on wings.
prudentium | inferium | Infuse an Inferium Bee.
tertium | prudentium | Infuse a Prudentium Bee.
imperium | tertium | Infuse a Tertium Bee.
supremium | imperium | Infuse an Imperium Bee.
insanium | supremium | Infuse a Supremium Bee.
awakened_supremium | supremium | Take a Supremium Bee to the Awakening Altar, with all four elements.
"""
ODD = {'aluminum': 'Aluminium Bee', 'prosperity': 'ProsperiBee', 'blazing': 'BlazBee', 'breeze': 'BreezBee', 'hop_graphite': 'HOP Graphite Bee', 'flux': 'Flux Dust Bee', 'infinity': 'Bee of Infinity', 'benitoite_crystal': 'Benitoite Bee', 'netherite': 'Ancient Bee',
       'arcane_crystal': 'Arcanus Bee', 'dimensional_shard': 'Dimensional Bee', 'ruby': 'RuBee', 'eclipsealloy': 'Eclipse Alloy Bee', 'spacial': 'Spatial Bee', 'anglesite_crystal': 'Anglesite Bee'}
def bees():
    name = lambda b: ODD.get(b) or ' '.join(w.capitalize() for w in b.split('_')) + ' Bee'
    return family([('bee_' + b, 'nether_quartz_nest_any' if up == 'nests' else 'bee_' + up, f'bee {b} ={"&6" if up == "nests" else ""}{name(b)} | {words}') for b, up, words in table(BEES)], 150, ('productivebees:honey_treat', 4))

# ---- trees: name = one parent + the other | a word about it. No pair: where it is found
V = {'oak': 'Oak', 'birch': 'Birch', 'spruce': 'Spruce', 'jungle': 'Jungle', 'acacia': 'Acacia', 'dark_oak': 'Dark Oak', 'mangrove': 'Mangrove', 'cherry': 'Cherry Blossom', 'azalea': 'Flowering Azalea'}
TREES = """
silver_lime = oak + birch | The best start: a dozen others come from it.
beech = oak + birch | Gives beechnuts.
european_larch = spruce + birch | The first of the needle trees.
teak = dark_oak + jungle | The way into the south.
cacao = jungle + cherry | For cocoa.
red_delicious_apple = cherry + oak | Dark Oak will do as well. The first apple.
walnut = silver_lime + cherry | Gives walnuts.
wild_cherry = silver_lime + cherry | Half of all fruit begins here.
ash = silver_lime + spruce | A pale, hard wood.
white_willow = silver_lime + oak | Or Birch. It likes to stand by water.
dogwood = silver_lime + cherry | Mostly to look at.
red_maple = silver_lime + european_larch | Autumn, all year.
elm = ash + silver_lime | Tall and shady.
whitebeam = ash + birch | White under its leaves.
hornbeam = ash + whitebeam | A good hedge.
alder = beech + birch | It does not mind wet feet.
aspen = beech + alder | It trembles in the wind.
pecan = beech + birch | Gives pecans.
rowan = aspen + alder | Red berries.
elderberry = aspen + alder | Berries for syrup.
hazel = aspen + beech | Gives hazelnuts.
great_sallow = white_willow + aspen | Big, and soft.
hawthorn = rowan + beech | Gives haws. Mind the thorns.
holly = alder + rowan | For the holidays.
boxwood = holly + alder | Cut it into any shape you like.
white_poplar = white_willow + oak | Birch or Silver Lime do as well.
sour_cherry = white_willow + cherry | For cake, not for eating.
citron = silver_lime + sour_cherry | The first of the citrus fruit.
bull_pine = european_larch + spruce | Straight as a mast.
yew = european_larch + spruce | Old, dark, and good for bows.
balsam_fir = alder + european_larch | It smells of winter.
lawson_cypress = bull_pine + spruce | Narrow and green.
loblolly_pine = bull_pine + spruce | Quick to grow.
silver_fir = balsam_fir + bull_pine | A proper holiday tree.
sequoia = european_larch + bull_pine | Leave room above. A lot of room.
cedar = silver_fir + european_larch | Moths hate it.
douglas_fir = silver_fir + spruce | Builders love it.
western_hemlock = bull_pine + silver_fir | Not the poisonous one.
juniper = elderberry + silver_fir | Gives juniper berries.
monkey_puzzle = western_hemlock + jungle | No monkey has solved it.
cork_oak = lawson_cypress + oak | Its bark is cork.
sugar_maple = european_larch + red_maple | For syrup.
sweetgum = european_larch + sugar_maple | Leaves like stars.
rubber_tree = sweetgum + loblolly_pine | Tap it for rubber.
sycamore_fig = ash + sugar_maple | Gives figs.
breadfruit = sycamore_fig + sugar_maple | Tastes of bread, more or less.
cempedak = sycamore_fig + breadfruit | Sweet, and smells of it.
jackfruit = cempedak + breadfruit | The largest fruit that grows on a tree.
padauk = red_maple + jungle | Orange wood.
granny_smith_apple = red_delicious_apple + cherry | The green one.
golden_delicious_apple = red_delicious_apple + granny_smith_apple | The yellow one. Not that kind of golden apple.
beliy_naliv_apple = golden_delicious_apple + granny_smith_apple | The white one.
prairie_crabapple = red_delicious_apple + birch | Small and wild.
sand_pear = red_delicious_apple + azalea | Crisp.
cultivated_pear = red_delicious_apple + sand_pear | Soft, for about one day.
sweet_crabapple = red_delicious_apple + sugar_maple | Sweeter than it looks.
flowering_crabapple = sweet_crabapple + azalea | For its flowers.
butternut = walnut + wild_cherry | Gives butternuts.
sweet_chestnut = walnut + wild_cherry | Silver Lime does as well. Roast them.
olive = alder + wild_cherry | For oil.
plum = citron + wild_cherry | Stone fruit begins here.
pomelo = citron + wild_cherry | The big one.
key_lime = citron + wild_cherry | The small one.
finger_lime = citron + key_lime | The odd one.
lemon = pomelo + citron | When life gives you some.
lime = pomelo + key_lime | Green and sour.
mandarin = pomelo + wild_cherry | Easy to peel.
orange = mandarin + pomelo | Everybody knows it.
grapefruit = pomelo + orange | Bitter.
kumquat = mandarin + wild_cherry | Eat it with the peel.
satsuma = mandarin + kumquat | No pips.
tangerine = mandarin + kumquat | A few pips.
buddhas_hand = mandarin + citron | It has fingers.
cherry_plum = plum + cherry | Both at once.
blackthorn = plum + red_delicious_apple | Gives sloes.
almond = plum + walnut | Gives almonds.
peach = plum + sweet_chestnut | Furry.
apricot = plum + peach | Not furry.
nectarine = plum + peach | A peach without the fur.
balsa = teak + acacia | The lightest wood of all.
kapok = teak + jungle | A giant.
ipe = teak + dark_oak | So hard it blunts the saw.
cashew = teak + mangrove | Gives cashews.
blue_mahoe = teak + balsa | Wood with a blue sheen.
iroko = balsa + teak | Good for boats.
aquilaria = teak + ipe | Smells of temples.
cocobolo = balsa + dark_oak | Dark, with stripes.
rose_gum = balsa + azalea | Pink bark.
black_locust = balsa + silver_lime | Never rots.
wenge = balsa + cocobolo | Nearly black.
rainbow_gum = balsa + rose_gum | Its bark has every colour.
socotra_dragon = wenge + cocobolo | Its sap is red.
grandidiers_baobab = balsa + wenge | A tree upside down.
avocado = wenge + oak | Ripe for five minutes.
ginkgo = wenge + silver_lime | Older than the dinosaurs.
candlenut = ginkgo + hazel | They burn like candles.
copoazu = cacao + candlenut | A cousin of cocoa.
carob = sweet_chestnut + copoazu | Almost chocolate.
brazil_nut = beech + cacao | A tall tree. Look up.
banana = balsa + cacao | Needs no introduction.
plantain = banana + teak | A banana to cook with.
red_banana = banana + kapok | Sweeter.
papaya = wild_cherry + cacao | Orange inside.
date_palm = papaya + cacao | Gives dates.
coconut = brazil_nut + balsa | Mind your head.
pandanus = walnut + coconut | Gives hala fruit.
salak = pandanus + coconut | A fruit in snakeskin.
ceylon_ebony = kapok + dark_oak | Black wood.
yellow_meranti = ceylon_ebony + kapok | Yellow wood.
zebrano = white_poplar + ceylon_ebony | Striped wood.
black_cherry = ceylon_ebony + sour_cherry | Dark ones.
purple_crepe_myrtle = ceylon_ebony + cherry | Flowers like paper.
asai_palm = date_palm + black_cherry | Purple berries.
persimmon = ceylon_ebony + purple_crepe_myrtle | Wait until it is soft.
myrtle_ebony = ceylon_ebony + persimmon | Wood for pianos.
pomegranate = holly + purple_crepe_myrtle | Count the seeds.
coffea = black_cherry + cacao | Coffee. Finally.
mahogany = yellow_meranti + kapok | For good furniture.
swamp_gum = yellow_meranti + rose_gum | As tall as a tower.
greenheart = mahogany + kapok | Sinks in water.
brazilwood = teak + mahogany | Red dye comes from it.
rosewood = mahogany + teak | It smells of roses when you cut it.
old_fustic = red_maple + mahogany | Yellow dye comes from it.
sandalwood = brazilwood + mahogany | For oil and incense.
purpleheart = brazilwood + kapok | Purple all the way through.
pink_ivory = brazilwood + rose_gum | Pink all the way through.
logwood = kapok + rosewood | Blue dye comes from it.
cinnamon = rosewood + teak | Take the bark.
osage_orange = kapok + old_fustic | Nobody eats it.
clove = coffea + teak | Little nails.
nutmeg = teak + clove | A little is enough.
allspice = teak + clove | One berry that tastes of four spices.
star_anise = clove + allspice | Eight points.
mango = orange + mangrove | Sticky fingers.
star_fruit = mango + star_anise | Cut it across.
sugar_apple = pecan + wild_cherry | Tastes of custard.
soursop = sugar_apple + banana | It has spikes.
pistachio = almond + cashew | Hard to stop.
copper_beech < beech | One Beech in twenty turns out like this.
purple_blackthorn < blackthorn | One Blackthorn in twenty.
white_ipe < ipe | One Ipe in twenty.
pink_ipe < white_ipe | One White Ipe in twenty.
purple_ipe < pink_ipe | One Pink Ipe in twenty.
red_crepe_myrtle < purple_crepe_myrtle | One Purple Crepe Myrtle in twenty.
tuscarora_crepe_myrtle < red_crepe_myrtle | One Red Crepe Myrtle in twenty.
moonlight_magic_crepe_myrtle < tuscarora_crepe_myrtle | One Tuscarora in twenty. The last of its line.
soul_tree < odd | Now and then in the treasure of an End City.
black_ember < odd | In the treasure of a bastion.
blue_yonder < odd | In the treasure of a shipwreck.
firecracker < odd | In the chests of an Ancient City.
flickering_sun < odd | In the chests of a desert pyramid.
brown_amber < odd | Brush for it in cold ocean ruins.
cave_dweller = black_ember + soul_tree | It wants no sun.
foggy_blast = cave_dweller + soul_tree | You hear it before you see it.
water_wonder = blue_yonder + soul_tree | It drips.
rippling_willow = blue_yonder + flickering_sun | It never stands quite still.
slimy_delight = rippling_willow + soul_tree | Do not lean on it.
time_traveller = blue_yonder + rippling_willow | It was here before you planted it.
thunder_bolt = firecracker + flickering_sun | Keep away from it in a storm.
sparkle_cherry = firecracker + soul_tree | Its cherries fizz.
purple_spiral = blue_yonder + firecracker | Round and round.
night_fuchsia = purple_spiral + sparkle_cherry | The last, and the loveliest.
"""
def trees():
    rows = []; pair = {}; nice = lambda t: V.get(t) or ' '.join(w.capitalize() for w in t.split('_')).replace('Buddhas', "Buddha's").replace('Grandidiers', "Grandidier's")
    for left, words in table(TREES):
        m = re.match(r'(\w+) (?:= (\w+) \+ (\w+)|< (\w+))$', left); assert m, left; pair[m[1]] = (m[2], m[3], m[4], words)
    def deep(t): a, b, one, _ = pair[t]; return 1 + max([deep(p) for p in (a, b, one) if p in pair] or [0])
    for t, (a, b, one, words) in pair.items():
        up = one or max((p for p in (a, b) if p in pair), key=deep, default=None); up = {'odd': 'tip_trees_that_should_not_be', None: 'pollen'}.get(up) or up + '_sapling'
        rows.append((t + '_sapling', up, f'{t}_sapling | ' + ('' if one else f'{nice(a)} and {nice(b)}. ') + words))
    return family(rows, 100, ('minecraft:bone_meal', 8))

# ---- seeds, by the essence they want
def seeds(text): return '\n'.join(f'{k}_seeds | {w}' for k, w in table(text))
SEED = {
'inferium': ('inferium_farmland', 50, """
    wood | Logs, without the axe.
    stone | Stone of every sort.
    dirt | Yes, dirt. And grass, clay and mud.
    ice | Ice that does not melt on the way home.
    deepslate | The deep, by the handful."""),
'prudentium': ('prudentium_farmland', 100, """
    nature | Flowers, vines, cactus and all that grows.
    dye | Every colour.
    nether | Netherrack and what grows on it.
    coal | Never dig for fuel again.
    coral | A reef at home.
    honey | Bees were not asked.
    amethyst | It does not chime.
    rubber | For cables.
    silicon | For circuits.
    sulfur | For gunpowder, and worse.
    aluminum | Light metal.
    saltpeter | Mix it with sulfur. Carefully.
    grains_of_infinity | Without burning bedrock.
    marble | For columns.
    limestone | For houses.
    menril | Blue sap.
    kivi | XyCraft's pale stone.
    unexplored_wood | It takes the shape of any other wood."""),
'tertium': ('tertium_farmland', 150, """
    iron | The one to start with.
    copper | There is never enough.
    nether_quartz | Without the Ghasts.
    glowstone | Without the ceiling.
    redstone | Red dust from green leaves.
    obsidian | No lava needed.
    prismarine | The guardians need not know.
    sculk | It listens to you water it.
    tin | Half of bronze.
    bronze | And the whole of it.
    zinc | Half of brass.
    brass | Create will be pleased.
    silver | Werewolves will not.
    lead | Heavy ears.
    graphite | For reactors and pencils.
    copper_alloy | Ender IO's first.
    redstone_alloy | Ender IO's second.
    conductive_alloy | Ender IO's third.
    steeleaf | From the Twilight Forest, without the forest.
    ironwood | Metal that grew on a tree anyway.
    aquamarine | Blue as water.
    sky_stone | It fell once. Now it grows.
    certus_quartz | For all of AE2.
    quartz_enriched_iron | For Refined Storage.
    azure_silver | For Silent Gear.
    crimson_iron | The red one, for the same.
    black_quartz | For Actually Additions.
    darkstone | Dark stone, what else.
    xychorium_gem | Five colours, one plant."""),
'imperium': ('imperium_farmland', 250, """
    gold | It looks like wheat until you bite it.
    lapis_lazuli | For the enchanter.
    end | End Stone and Chorus, close to home.
    experience | Levels, by the row.
    steel | Skip the coke oven.
    nickel | For invar and constantan.
    constantan | Coils and heaters.
    electrum | Good wire.
    invar | Does not mind the heat.
    uranium | Wear gloves.
    ruby | Red.
    sapphire | Blue.
    peridot | Green.
    soulium | Metal with someone in it.
    hop_graphite | For Immersive Engineering's best.
    soularium | Half soul, half gold.
    dark_steel | No obsidian was harmed.
    pulsating_alloy | It beats.
    energetic_alloy | It hums.
    osmium | For Mekanism.
    fluorite | For Mekanism's reactors.
    refined_glowstone | For Mekanism's lights.
    refined_obsidian | For Mekanism's armour.
    knightmetal | Knights not included.
    fiery_ingot | From the Hydra, without the Hydra.
    starmetal | Sown under the stars.
    compressed_iron | It grows under pressure.
    fluix | Skip the water.
    energized_steel | For Powah.
    blazing_crystal | For Powah, hotter."""),
'supremium': ('supremium_farmland', 500, """
    diamond | The one you came for.
    emerald | Villagers will love you.
    netherite | You need not go down there again.
    platinum | Rare no more.
    iridium | For Modern Industrialization, and for quantum things.
    enderium | It is hard to pick: it moves.
    vibrant_alloy | Ender IO's brightest.
    end_steel | Ender IO's hardest.
    rock_crystal | For Astral Sorcery.
    draconium | Dragons are watching.
    yellorium | For the reactor.
    cyanite | What the reactor leaves, without the reactor.
    niotic_crystal | For Powah, blue.
    spirited_crystal | For Powah, green.
    uraninite | For Powah's reactor.
    sky_steel | From lava, or from here.
    entro | For the fast half of AE2."""),
}
BEASTS = """
    pig | Pork.
    chicken | Feathers, eggs and dinner.
    cow | Beef and leather.
    sheep | Wool and mutton.
    rabbit | A foot, now and then.
    squid | Ink.
    fish | No rod needed.
    slime | It wobbles in the wind.
    turtle | Slow growing.
    armadillo | Scutes for your wolf.
    zombie | It groans when you pick it.
    skeleton | Bones and arrows.
    creeper | Quiet. Too quiet.
    spider | String and eyes.
    phantom | Sleep well.
    breeze | Hold on to your hat.
    blaze | Rods. Mind your fingers.
    ghast | Tears.
    enderman | Do not look at it.
    wither_skeleton | Skulls, in the end."""
AUGMENTS = """
        any {haste_i,haste_ii,haste_iii}_augment @haste_iii_augment <unattuned_augment =Haste | For the pickaxe: it digs faster.
        any {strength_i,strength_ii,strength_iii}_augment @strength_iii_augment <unattuned_augment =Strength | For the sword: it hits harder.
        any {luck_i,luck_ii,luck_iii}_augment @luck_iii_augment <unattuned_augment =Luck | More from every ore and every monster.
        any {speed_ii,speed_iii}_augment @speed_iii_augment <unattuned_augment =Running | For the boots.
        any {jump_boost_ii,jump_boost_iii}_augment @jump_boost_iii_augment <unattuned_augment =Jumping | For the boots too.
        any {mining_aoe_ii,mining_aoe_iii,mining_aoe_iv}_augment @mining_aoe_iv_augment <unattuned_augment =Larger holes | Up to nine blocks wide.
        any {attack_aoe_ii,attack_aoe_iii}_augment @attack_aoe_iii_augment <unattuned_augment =Wider blows | Hits all who stand near.
        any {tilling_aoe_i,tilling_aoe_ii,tilling_aoe_iii,tilling_aoe_iv}_augment @tilling_aoe_iv_augment <unattuned_augment =A field at a time | For the hoe.
        any {pathing_aoe_i,pathing_aoe_ii,pathing_aoe_iii,pathing_aoe_iv}_augment @pathing_aoe_iv_augment <unattuned_augment =A road at a time | For the shovel.
        any {absorption_ii,absorption_iii,absorption_iv,absorption_v}_augment @absorption_v_augment <unattuned_augment =Golden hearts | They come back by themselves.
        any {health_boost_ii,health_boost_iii,health_boost_iv,health_boost_v}_augment @health_boost_v_augment <unattuned_augment =Red hearts | And these stay.
        fire_resistance_augment <unattuned_augment | Lava is only warm.
        slow_falling_augment <unattuned_augment | Down like a feather.
        any {poison,wither,hunger,slowness,weakness,blindness,nausea,mining_fatigue}_resistance_augment @wither_resistance_augment <unattuned_augment =Never ill | One for each thing that can ail you."""
def sprout(name, title, up, xp, text, icon=None):
    icon = icon or table(text)[0][0]
    lines = [f'{k}_seeds | {w}' for k, w in table(text)]; k, w = lines[0].split(' | '); lines[0] = f'{k} ={title} | {w}'
    return ('left', up, xp, [(f'mysticalagriculture:{name}_essence', 8)], '\n'.join(lines))

# ---- Draconic Evolution: what each kind of module does, then the kinds of each step
MODULE = dict(energy='Room for more power.', speed='Digs and runs faster.', damage='Hits harder.', aoe='A wider hole, and a wider blow.', jump='Jumps higher.', auto_feed='Eats for you.', mining_stability='Dig as fast in the air or under water.', junk_filter='Throws away what you do not want.', ender_collection='What you dig goes straight into your Ender Chest.',
    tree_harvest='The whole tree, at once.', auto_fire='The bow shoots by itself.', night_vision='See in the dark.', aqua_adapt='Breathe and dig under water.', hill_step='Walk up blocks.', energy_link='Charges from an Energy Core, wherever you are.', shield_control='Without it there is no shield.', shield_capacity='A larger shield.',
    large_shield_capacity='A much larger shield, in one block of four.', shield_recovery='The shield comes back sooner.', flight='Fly.', undying='It wakes you up when you should be dead.', proj_velocity='Arrows fly faster.', proj_accuracy='Arrows fly straighter.', proj_grav_comp='Arrows do not drop.', proj_penetration='Arrows go through.',
    proj_damage='Arrows hit harder.', proj_anti_immune='Arrows hurt even those who think they cannot be hurt.')
KINDS = {'draconium': 'energy damage speed aoe jump auto_feed', 'wyvern': 'energy damage speed aoe jump shield_control shield_capacity large_shield_capacity shield_recovery flight undying auto_feed mining_stability junk_filter ender_collection tree_harvest auto_fire night_vision aqua_adapt hill_step energy_link proj_velocity proj_accuracy proj_grav_comp proj_penetration proj_damage',
    'draconic': 'energy damage speed aoe jump shield_control shield_capacity large_shield_capacity shield_recovery flight undying auto_feed ender_collection tree_harvest energy_link proj_velocity proj_accuracy proj_grav_comp proj_penetration proj_damage proj_anti_immune',
    'chaotic': 'energy damage speed aoe jump shield_control shield_capacity large_shield_capacity shield_recovery flight undying tree_harvest energy_link proj_velocity proj_accuracy proj_grav_comp proj_penetration proj_damage'}
def modules():
    out = []; before = {'wyvern': 'draconium', 'draconic': 'wyvern', 'chaotic': 'draconic'}; core = dict(draconium='module_core', wyvern='wyvern_chestpiece', draconic='draconic_chestpiece', chaotic='chaotic_chestpiece')
    for n, (t, kinds) in enumerate(KINDS.items()):
        lines = [f'item_{t}_{k}' + (' !gear' if not i else '') + (f' =&5{t.capitalize()} modules' if not i else '') + f' | {MODULE[k]}' + (' Modules go into armour and tools: use the thing, and lay them in its grid.' if n == 0 and not i else '') for i, k in enumerate(kinds.split())]
        out.append(('left' if n % 2 else 'right', core[t], (100, 250, 500, 1000)[n], [('draconicevolution:draconium_dust', 16)], '\n'.join(lines)))
    return out

UPGRADE = {'For digging': ('template_ferricore', """
        upgrade_hammer | Digs three by three, and more with better metal.
        upgrade_treefeller | The whole tree.
        upgrade_leafbreaker | And its leaves.
        upgrade_lawnmower | Clears the grass around you.
        upgrade_oreminer | The whole vein.
        upgrade_skysweeper | Sand and gravel come down all at once.
        upgrade_instabreak | No waiting. It takes power."""), 'For seeing': ('template_ferricore', """
        upgrade_orescanner | Tells you where ore is.
        upgrade_orexray | Shows it through the stone.
        upgrade_mobscanner | Shows who is there.
        upgrade_glowing | And makes them glow."""), 'What falls': ('template_ferricore', """
        upgrade_smelter | Ore comes out smelted.
        upgrade_smoker | Meat comes out cooked.
        upgrade_dropteleport | All of it goes straight into a chest."""), 'For moving': ('template_blazegold', """
        upgrade_walkspeed | Walk faster.
        upgrade_runspeed | Run faster.
        upgrade_swimspeed | Swim faster.
        upgrade_jumpboost | Jump higher.
        upgrade_stepheight | Walk up blocks.
        upgrade_elytra | Wings in your chestplate.
        upgrade_flight !big | No wings needed."""), 'For staying alive': ('template_celestigem', """
        upgrade_nightvision | See in the dark.
        upgrade_waterbreathing | Breathe down there.
        upgrade_extinguish | Puts you out.
        upgrade_lavaimmunity | Swim in it.
        upgrade_negatefalldamage | Fall as far as you like.
        upgrade_debuffremover | Takes off what ails you.
        upgrade_decoy | They hit someone else.
        upgrade_phase | Walk through a wall.
        upgrade_invulnerability | Nothing hurts, for a moment.
        upgrade_deathprotection !big | Death will have to wait.
        upgrade_time_protection | Time will have to wait."""), 'For the fight': ('template_blazegold', """
        upgrade_stupefy | They forget what they were doing.
        upgrade_mindfog | They cannot see you from far away.
        upgrade_groundstomp | Pushes them all away.
        upgrade_earthquake | Slows everyone around you.
        upgrade_cauterizewounds | Heals you, and it burns.
        upgrade_noai | They stand still for good."""), 'For the bow': ('bow_ferricore', """
        upgrade_homing | Arrows find their way.
        upgrade_potionarrow | Arrows carry a potion, from a canister.
        upgrade_splash | It bursts where it lands.
        upgrade_lingering | It stays where it lands.
        upgrade_epicarrow | One arrow for a whole crowd.""")}
def upgrades():
    out = []
    for n, (t, (up, text)) in enumerate(UPGRADE.items()):
        first, rest = text.strip().split('\n')[0], text.strip().split('\n')[1:]; what, words = first.split(' | ')
        out.append(('left' if n % 2 else 'right', up, 150, [('justdirethings:upgrade_blank', 2)], '\n'.join([f'{what} =&a{t} | {words}'] + rest)))
    return out

A = """
    cloud_in_a_bottle | Jump again in the air.
    bunny_hoppers | Higher jumps, softer landings.
    rooted_boots | Walk on grass, and you are never hungry.
    running_shoes | Run faster, and up steps.
    aqua_dashers | Run over water.
    strider_shoes | Sneak on lava.
    snowshoes | You do not sink in.
    steadfast_spikes | Nothing pushes you.
    flippers | Swim faster.
    kitty_slippers | Creepers keep away. You hiss.
""", """
    feral_claws | Hit faster.
    power_glove | Hit harder.
    fire_gauntlet | They burn.
    withered_bracelet | They wither.
    vampiric_glove | They heal you.
    golden_hook | They give more experience.
    pocket_piston | They fly.
    digging_claws | Dig faster, even with bare hands.
    pickaxe_heater | Ore comes out smelted.
""", """
    cross_necklace | A longer moment before the next hit.
    panic_necklace | Get hurt, get going.
    shock_pendant | Lightning for whoever hits you.
    flame_pendant | Fire for whoever hits you.
    thorn_pendant | Thorns for whoever hits you.
    scarf_of_invisibility | Nobody sees you.
    lucky_scarf | More from every ore.
    charm_of_sinking | Walk on the sea floor.
    charm_of_shrinking | Mind the step.
""", """
    night_vision_goggles | See in the dark.
    villager_hat | Better prices.
    superstitious_hat | More from every monster.
    cowboy_hat | Your horse runs faster.
    anglers_hat | Better luck with the rod.
    snorkel | A little more air.
    plastic_drinking_hat | Drink faster.
    novelty_drinking_hat | The same, with a joke on it.
""", """
    crystal_heart !big | More hearts.
    helium_flamingo | Swim through the air for a while.
    obsidian_skull | Fire hurts once, then not for a time.
    universal_attractor | Things come to you.
    antidote_vessel | Bad effects pass quickly.
    chorus_totem | Instead of dying, you are somewhere else.
    warp_drive | Ender Pearls cost no pearl, only hunger.
    onion_ring | Eat, and dig faster.
    umbrella | Falls slowly, and stops arrows.
    everlasting_beef | Bite after bite.
    eternal_steak !big | The same, cooked.
    whoopee_cushion | Never mind.
"""
def artifacts():
    heads = ['&dFor your feet', '&dFor your hands', '&dFor your neck', '&dFor your head', '&dAnd the rest']; out = []
    for n, (t, text) in enumerate(zip(heads, A)):
        L = [l.strip() for l in text.strip().split('\n')]; what, words = L[0].split(' | '); L[0] = f'{what} ={t} | {words}' + (' Artifacts lie in the chests of campsites deep underground, and in mimics that look like one.' if not n else '')
        out.append(('right' if n % 2 else 'left', None, 150, [('minecraft:golden_apple', 1)], '\n'.join(L)))
    return out
RELICS = """
        relics:reflective_necklace =&dRelics to wear | Keeps part of a blow, and sends it back when you strike. Relics gain levels as you use them: hold the key it shows to look inside.
        relics:jellyfish_necklace | More hearts and quick healing, as long as you are wet.
        relics:hunting_belt | Your pets hit harder. Room for more charms too.
        relics:kinetic_belt | Hold jump to drift.
        relics:leafy_mantle | Walk through leaves, and heal there.
        relics:midnight_mantle | Strong at full moon, tough at new moon.
        relics:ghostly_mantle | Leaves a mist that chokes whoever follows.
        relics:glitchy_mantle | They often miss you.
        relics:roller_skate | The longer you run, the faster you go. And you slide.
        relics:springy_boot | Bounce.
        relics:cut_glass_boot | Holds liquids, and walks on them.
        relics:piglin_mask | Piglins take you for a friend, and trade better.
        relics:chef_hat | They drop meatballs.
        relics:ring_of_the_seven_deadly_sins !big | Seven gifts, and each has its price."""
RELICS2 = """
        relics:astral_satchel =&dRelics to use | A room among the stars, in a bag.
        relics:chorus_staff | One step, and you are over there.
        relics:clot_of_time !big | Hold it, and go back the way you came.
        relics:rider_flute | Your horse lives in it, and heals there.
        relics:shield_of_retaliation | Raise it at the right moment, and nothing happens to you.
        relics:sphere_of_self_sacrifice | Give a third of your health. Get twice that back.
        relics:experience_disperser | When one relic learns, the others learn too.
        relics:pet_bone | What is left of a good friend."""
NEST = """
        stone_nest =&6A nest for each | Put a nest down in the right place, wait, or use a treat on it. Mason and Digger Bees like stone.
        sand_nest | Ashy and Chocolate Mining Bees, in the desert.
        gravel_nest | The same two, by a river or on a beach. Digger Bees too.
        coarse_dirt_nest | Leafcutter Bees, and mining bees.
        sugar_cane_nest | Reed and Mason Bees.
        snow_nest | Sweat Bees. It has to be cold.
        slimy_nest | Slimy Bees, in a swamp.
        any oak_wood_nest birch_wood_nest spruce_wood_nest jungle_wood_nest dark_oak_wood_nest acacia_wood_nest cherry_wood_nest mangrove_wood_nest @oak_wood_nest =A hole in a tree | Carpenter Bees, Blue Banded Bees in acacia, cherry and dark oak, Resin Bees in spruce.
        any nether_quartz_nest nether_gold_nest glowstone_nest soul_sand_nest nether_brick_nest end_stone_nest obsidian_nest @nether_quartz_nest !big =Nests far away | These only fill in the Nether or in the End. What moves in is the start of every tree of bees.
        honeycomb_ghostly <nether_quartz_nest_any =Ghostly Bee | Moves into a Soul Sand Nest in the Nether.
        honeycomb_powdery | Give TNT to a plain bee. The CreeBee brings gunpowder, and a temper."""
HIVE = """
        productivelib:upgrade_productivity <^ =&6What a hive can do | More from every comb. Up to four in a hive.
        productivelib:upgrade_productivity_2 | More.
        productivelib:upgrade_productivity_3 !big | Much more, and the bees need not fly out.
        productivelib:upgrade_productivity_4 !big | Everything: more, without flying, and whole blocks. The dearest of the four.
        productivelib:upgrade_time <^ | Bees spend less time inside.
        productivelib:upgrade_block <^ | Whole blocks of comb.
        productivelib:upgrade_simulator <^ | The bees stay in. Leave their flower in front of the hive.
        productivelib:upgrade_entity_filter <^ | Only these bees."""
BIGHIVE = """
        modularbees:modular_beehive_feeder =&6More for the large hive | Flowers go in here.
        modularbees:modular_beehive_stacker | More combs at a time.
        modularbees:modular_dragon_hive | Dragon breath, from Draconic Bees.
        modularbees:modular_centrifuge_import | Combs go in.
        modularbees:modular_centrifuge_export | What was in them comes out.
        modularbees:modular_centrifuge_heater | Whole blocks of comb at once.
        modularbees:modular_centrifuge_gearbox | More at a time.
        modularbees:modular_centrifuge_overclocker | Faster.
        modularbees:me_beehive_export | Straight into your AE2 network."""
WOODS = """
        pollen_sifter <pollen =&2What trees are good for | Shakes pollen out of leaves.
        any walnut hazelnut almond pecan cashew chestnut pistachio brazil_nut @hazelnut x8 =Nuts | A handful.
        any lemon lime orange mandarin grapefruit pomelo @lemon x8 =Citrus fruit | A full basket.
        roasted_coffee_bean x8 | One more tree, one more hour awake.
        rubber | From the Rubber Tree.
        cork | From the Cork Oak.
        maple_syrup | From the Sugar Maple.
        sandalwood_oil | A drop will do.
        planet_peach | From the Blue Yonder. Nobody knows which planet.
        any fustic haematoxylin @fustic =Dye from wood | Yellow from Old Fustic, blue from Logwood."""
STARS = [('left', None, 150, [('eternal_starlight:aethersent_ingot', 2)], """
        accumulator =&9Handy things of the night | It gathers what is in the air.
        crystalborn_catalyst | Runs on crystals and a signal.
        energy_transmitter | Sends power to the golems' machines.
        etheric_eye | Takes you up to the surface.
        jingling_pickle | It rings.
        eternal_ice | It never melts.
        torreya_campfire | It smells of the forest.
        lunar_mosaic | A floor of moons.
        any blue_starlight_crystal_shard red_starlight_crystal_shard @blue_starlight_crystal_shard x4 =Starlight crystals | Blue ones and red ones, in the Crystallized Desert.
        any blue_starlight_crystal_lantern red_starlight_crystal_lantern @red_starlight_crystal_lantern =Crystal lanterns | Light from a crystal.
        amaramber_lantern | Light from a drop of amber.
        thioquartz_shard | It lies under the sea of Ether."""),
    ('right', None, 150, [('minecraft:golden_carrot', 8)], """
        crinoa_porridge =&9Supper by starlight | Breakfast, in a land without mornings.
        crinoa_ball | For the road.
        bouldershroom_stew | Climb up any wall for a while.
        pungency_stew | A Stranghoul works a day for it.
        silver_pungency_fruit | You feel nothing. For now.
        jinglestem_sandwich | It crunches.
        cooked_aurora_deer_steak | The deer gave its horns as well.
        rookfish_skewer | Three on a stick.
        shadow_escargot | Slow food.
        shadow_snail_pie | More slow food."""),
    ('left', 'thermal_springstone_ingot', 250, [('eternal_starlight:thermal_springstone_ingot', 4)], """
        starfire_upgrade_smithing_template =&9Better metals | For weapons of Thermal Springstone.
        any starfire_{axe,crossbow,hammer,hoe,scythe,shovel} @starfire_scythe !big =Starfire arms | Help the Starfire Birds to breed, and they leave you Starfire. What you hit spreads its pain to those beside it.
        flowglaze_upgrade_smithing_template <flowglaze | For arms and tools of Glacite.
        flowglaze <^ | Throw Starfire at sand.
        any flowglaze_{sword,axe,bow,hoe,pickaxe,scythe,shield,shovel} @flowglaze_bow <flowglaze_upgrade_smithing_template =Flowglaze arms | Every further blow hits harder.
        pungency_fruit_upgrade_smithing_template <^ | For the axe or spear of Malarite.
        any pungency_fruit_axe pungency_fruit_spear @pungency_fruit_spear <pungency_fruit_upgrade_smithing_template =Pungent arms | They cry.
        any unrealium_{sword,pickaxe,axe,hoe,shovel,sickle,crossbow} @unrealium_sword <^ =Unrealium arms | Light as nothing.
        any amaramber_{sword,pickaxe,axe,hoe,shovel,sickle} @amaramber_axe <^ =Amaramber tools | A little sticky."""),
    ('right', None, 200, [('minecraft:arrow', 32)], """
        dagger_of_hunger =&9Strange weapons | Feed it. It bites the harder for it.
        chain_of_souls | Pulls them, or you.
        soulit_spectator | It watches, then it goes off.
        crystal_crossbow | Shoots crystals.
        galactic_quiver | Room for many arrows.
        any glacite_arrow malarite_arrow amaramber_arrow aethersent_arrow thioquartz_arrow voracious_arrow air_sac_arrow spiral_arrow @aethersent_arrow x8 =Eight kinds of arrow | One for each mood.
        frozen_bomb | Throw it.
        tear_bomb | Cry, all of you.
        sonar_bomb | Loud.
        aetherstrike_rocket !big | Calls down a shower of meteors.
        underminer | The deeper you are, the faster it digs."""),
    ('left', None, 150, [('minecraft:experience_bottle', 8)], """
        any air_sac_mask air_sac_boots @air_sac_mask =&9Clothes for the dark | For the sea of the night.
        any alchemist_mask alchemist_robe @alchemist_mask =The alchemist | Do not breathe in.
        butterfly_wings_amulet | Eats away their armour.
        any lunar_mat starlit_painting @starlit_painting =For the wall | A window to where you were."""),
    ('right', 'seeking_eye', 1000, [('eternal_starlight:starcore', 1)], """
        tip @orb_of_prophecy =&9The Gatekeeper | He stands at the gate and tests you. No hard feelings. Tick this once he lets you pass.
        kill eternal_starlight:permafrost @glacite_shard x1 !big =The Permafrost | A cold thing, in a cold forest.
        kill eternal_starlight:starlight_golem @golem_steel_ingot x1 !big =The Starlight Golem | Put out the energy blocks around it first. A Frozen Tube helps.
        kill eternal_starlight:lunar_monstrosity @tenacious_petal x1 !big =The Lunar Monstrosity, beaten | Set it on fire.
        kill eternal_starlight:creteor @aethersent_ingot x3 =Creteors | They ride down on the meteors.
        kill eternal_starlight:lonestar_skeleton @minecraft:bone x10 =Lonestar Skeletons | They shoot straight.
        kill eternal_starlight:nightfall_spider @minecraft:string x10 =Nightfall Spiders | Eight eyes, no sleep."""),
]
GARDEN = [('left', None, 100, [('undergarden:underbeans', 8)], """
        gloomgourd_seeds =&2A garden down there | Plant it in the dark.
        carved_gloomgourd | Set it on a Forgotten Block, and you have a helper.
        gloomgourd_pie | A holiday, underground.
        roasted_underbeans | A snack for the way.
        any bloody_stew inky_stew indigo_stew veiled_stew @indigo_stew =Four stews | One from each mushroom. Three of them are a bad idea.
        cooked_gwibling | A small fish with a large mouth.
        dweller_steak | A Dweller goes a long way.
        slop_bowl | It is what it looks like.
        glitterkelp | It glows under water.
        underbean_on_a_stick | Steers a Dweller. Slowly."""),
    ('right', None, 150, [('undergarden:cloggrum_ingot', 4)], """
        any raw_cloggrum raw_froststeel @raw_cloggrum x8 =&2From the rock | Both want a furnace.
        regalium_block | Pay with it, or show off.
        rogdorium_block | A whole block of the blue.
        utherium_block | A whole block of the red.
        any cloggrum_lantern gloom_o_lantern shard_o_lantern @shard_o_lantern =Lanterns | One of them hurts the rot.
        sediment_glass x4 | Sand is something else here, and so is the glass.
        goo_ball x4 | A Scintling was here.
        depthrock_bed | You can sleep down there, on stone.
        any mogmoss_rug blue_mogmoss_rug @mogmoss_rug =Mogmoss rug | Soft, green and a little alive."""),
    ('left', 'slingshot', 150, [('undergarden:depthrock_pebble', 32)], """
        depthrock_pebble x16 =&2For the slingshot | Plain, and good.
        gronglet x4 | It sticks, and it stings.
        rotten_blisterberry x4 | It bursts. Aim far away.
        utheric_gronglet | It infects them.
        rogdoric_gronglet | It heals them. Who would do that?
        boomgourd | Not for the slingshot. Light it and go.
        spear | Throw it, fetch it, throw it."""),
    ('right', None, 250, [('undergarden:utherium_crystal', 2)], """
        kill undergarden:rotling @utheric_shard x10 =&2Against the rot | The small ones come in crowds.
        kill undergarden:rotwalker @utheric_shard x10 =Rotwalkers | The usual kind.
        kill undergarden:rotbeast @utheric_shard x5 =Rotbeasts | The large kind.
        kill undergarden:rotbelcher @utheric_shard x3 =Rotbelchers | Keep your distance.
        kill undergarden:nargoyle @depthrock x5 =Nargoyles | They looked like stone.
        kill undergarden:muncher @depthrock x5 =Munchers | They eat rock, and you are softer.
        kill undergarden:brute @brute_tusk x5 =Brutes | Leave them alone, and they leave you alone.
        kill undergarden:gloomper @gloomper_leg x3 =Gloompers | Hold your nose.
        kill undergarden:forgotten @cloggrum_battleaxe x10 =The Forgotten ones | They guard the catacombs, and drop their axes.
        kill undergarden:forgotten_guardian @forgotten_nugget x1 !big =The Forgotten Guardian | He runs you down. Step aside at the last moment."""),
    ('left', None, 150, [('minecraft:experience_bottle', 8)], """
        any music_disc_mammoth music_disc_limax_maximus music_disc_relict music_disc_gloomper_anthem music_disc_gloomper_secret @music_disc_mammoth =&2Songs of the garden | Five discs. One is for sale, one is a secret.
        denizen_totem | The Denizens dance around it.
        crumbling_catalyst | It crumbled, but it might still work."""),
]
HONEY = [('left', None, 100, [('the_bumblezone:honey_crystal_shards', 8)], """
        any super_candle super_candle_{black,blue,brown,cyan,gray,green,light_blue,light_gray,lime,magenta,orange,pink,purple,red,white,yellow} @super_candle_yellow x4 =&6Building with wax | A candle as thick as an arm.
        carvable_wax x8 | Use shears on it: seven patterns.
        ancient_wax_diamond | Old wax, from old halls.
        luminescent_wax_channel | It shines, and carries essence.
        luminescent_wax_corner | Around the corner.
        luminescent_wax_node | Where they meet.
        any string_curtain_{black,blue,brown,cyan,gray,green,light_blue,light_gray,lime,magenta,orange,pink,purple,red,white,yellow} @string_curtain_yellow =String curtain | Bees do not fly through it. Use string to make it longer.
        royal_jelly_block | Fit for a queen.
        glistering_honey_crystal | Brews a potion of luck."""),
    ('right', None, 100, [('the_bumblezone:pollen_puff', 16)], """
        sticky_honey_residue =&6Sticky things | Honey, smelted down. Nobody walks past it quickly.
        sticky_honey_redstone | Gives a signal when someone sticks to it.
        honey_web | A net of honey.
        redstone_honey_web | And one with a signal.
        any sugar_infused_stone sugar_infused_cobblestone @sugar_infused_cobblestone x8 =Sweet stone | Cool lava with sugar water.
        dirt_pellet x8 | A Rootmin throws them. Hit one back.
        pile_of_pollen_suspicious | Brush it."""),
    ('left', None, 250, [('the_bumblezone:royal_jelly_bottle', 1)], """
        any music_disc_{honey_bee_rat_faced_boy,bee_laxing_with_the_hom_bees,la_bee_da_loca,bee_ware_of_the_temple,rivers_of_honey_moserao,string_like_a_bee,hive_speed_beepop,beenna_box,perzzona_hive} @music_disc_la_bee_da_loca =&6Songs of the hive | Any disc of theirs. The jokes are free.
        any banner_pattern_{arrows,bee,eyes,honeycombs,peace,pluses,sun,swords} @banner_pattern_bee =On your banner | Eight patterns with bees.
        kill the_bumblezone:honey_slime @minecraft:honey_block x5 =Honey Slimes | Or use a bottle on one, and nobody gets hurt.
        kill the_bumblezone:rootmin @dirt_pellet x3 =Rootmins | A flower that throws dirt."""),
    ('right', 'essence_life_any', 1000, [('the_bumblezone:royal_jelly_bottle', 2)], """
        essence_raging =&6All six | Red: beat them in the order it shows, and hit harder.
        essence_knowing | Purple: see through walls who is there.
        essence_calming | Blue: nobody is angry with you.
        essence_life | Green: you heal those near you, and plants grow.
        essence_radiance | Yellow: strong in the sun.
        essence_continuity !big | White, and the last. Instead of dying, you wake at home."""),
]
SHELVES = """
        apothic_enchanting:infused_hellshelf x4 <apothic_enchanting:hellshelf =&dThe shelves, one by one | You enchant a shelf to make it.
        apothic_enchanting:infused_seashelf x4 <apothic_enchanting:seashelf | The same, by the sea.
        apothic_enchanting:blazing_hellshelf <^ | More power, and more chaos.
        apothic_enchanting:glowing_hellshelf <^ | More power, and more order.
        apothic_enchanting:crystal_seashelf <apothic_enchanting:infused_seashelf | Prismarine in the wood.
        apothic_enchanting:heart_seashelf <apothic_enchanting:infused_seashelf | The heart of the sea, in a shelf.
        apothic_enchanting:dormant_deepshelf <^ | It sleeps. Enchant it.
        apothic_enchanting:deepshelf <apothic_enchanting:dormant_deepshelf | It woke up.
        apothic_enchanting:echoing_deepshelf <apothic_enchanting:deepshelf | You hear it twice.
        apothic_enchanting:soul_touched_deepshelf <apothic_enchanting:deepshelf | It hears you.
        apothic_enchanting:echoing_sculkshelf <apothic_enchanting:echoing_deepshelf | Wants a tendril of the Warden.
        apothic_enchanting:soul_touched_sculkshelf <apothic_enchanting:soul_touched_deepshelf | So does this one.
        apothic_enchanting:endshelf <apothic_enchanting:deepshelf | Dragon breath in the wood.
        apothic_enchanting:pearl_endshelf <apothic_enchanting:endshelf | More order.
        apothic_enchanting:draconic_endshelf <apothic_enchanting:endshelf | The top. Nothing gives more Eterna."""
SHELVES2 = """
        apothic_enchanting:beeshelf <^ =&dOdd shelves | A great deal of chaos, and no power at all.
        apothic_enchanting:melonshelf | Less power. That is useful too, when a recipe wants an exact number.
        apothic_enchanting:stoneshelf | Less of everything.
        apothic_enchanting:geode_shelf | It keeps things steady.
        apothic_enchanting:sightshelf | Shows one more of what you will get.
        apothic_enchanting:sightshelf_t2 | Shows two more.
        apothic_enchanting:filtering_shelf | Put a book in, and that one never comes up.
        apothic_enchanting:treasure_shelf !big | Now the table gives treasure enchantments too."""
TOMES = """
        apothic_enchanting:helmet_tome =&dA book for each | A book that takes only what fits a helmet. So nothing is wasted.
        apothic_enchanting:chestplate_tome | For the chest.
        apothic_enchanting:leggings_tome | For the legs.
        apothic_enchanting:boots_tome | For the feet.
        apothic_enchanting:weapon_tome | For the sword.
        apothic_enchanting:bow_tome | For the bow.
        apothic_enchanting:pickaxe_tome | For the pickaxe.
        apothic_enchanting:fishing_tome | For the rod.
        apothic_enchanting:other_tome | For whatever is left.
        apothic_enchanting:scrap_tome <^ | Takes some enchantments off a thing. The thing is gone.
        apothic_enchanting:improved_scrap_tome <apothic_enchanting:scrap_tome | Takes them all.
        apothic_enchanting:extraction_tome <apothic_enchanting:improved_scrap_tome !big | Takes them all, and the thing is only worn."""
CURIOS = """
        apothic_enchanting:prismatic_web =&dFrom the enchanter's drawer | Takes a curse off, on an anvil.
        apothic_enchanting:inert_trident | Enchant it, and it wakes.
        apothic_enchanting:infused_breath x3 | Dragon breath, with more in it.
        apothic_enchanting:warden_tendril | Pull it off the Warden.
        apothic_enchanting:flimsy_ender_lead | Holds an animal. Once.
        apothic_enchanting:ender_lead | Holds nearly anyone.
        apothic_enchanting:occult_ender_lead !big | And puts them into a spawner."""
GOO = """
        ferricore_block =&aBlocks and bows | Nine in one.
        bow_ferricore | A bow of goo metal. Upgrades go in here too.
        bow_blazegold | Faster.
        bow_celestigem | Faster still, on power.
        bow_eclipsealloy !big | The last.
        template_blazegold | From Ferricore to Blazegold, and nothing is lost.
        template_celestigem | From Blazegold to Celestigem.
        template_eclipsealloy | And to the last."""
GOO2 = """
        droppert1 <^ =&aMore machines | Drops things in front of it.
        sensort1 | Gives a signal when a block is there.
        fluidplacert2 | Pours over a whole area.
        fluidcollectort2 | Drains a whole lake.
        polymorphic_wand_v2 !big | Turns one creature into another, and you choose which.
        time_crystal_block | A block of time."""
DRACO = [('left', 'energy_core', 500, [('draconicevolution:draconium_ingot', 8)], """
        wyvern_energy_core =&5Cores and links | The heart of a capacitor.
        draconic_energy_core | A stronger heart.
        chaotic_energy_core !big | The strongest.
        dislocation_inhibitor | Magnets leave things alone near it.
        entity_detector_advanced | Tells exactly who is there.
        generator | Burns coal. Everybody starts small."""),
    ('right', None, 1000, [('draconicevolution:draconium_ingot', 16)], """
        kill minecraft:ender_dragon @dragon_heart x3 =&5Dragon hunting | Call her back with End Crystals. Each leaves a heart.
        kill draconicevolution:draconic_guardian @chaos_shard x1 !big =The Chaos Guardian | He guards the crystal, ten thousand blocks out in the End. Come in Draconic armour, or not at all."""),
]
MINE = [('left', 'prudentium_essence', 100, [('mysticalagriculture:prosperity_shard', 8)], """
        any prosperity_ingot prosperity_gemstone @prosperity_ingot =&6Metal and gems | Iron, or a diamond, with shards around it.
        any inferium_ingot inferium_gemstone @inferium_ingot =Inferium metal | The first step.
        any prudentium_ingot prudentium_gemstone @prudentium_ingot =Prudentium metal | The second.
        any tertium_ingot tertium_gemstone @tertium_ingot =Tertium metal | The third.
        any imperium_ingot imperium_gemstone @imperium_ingot =Imperium metal | The fourth.
        any supremium_ingot supremium_gemstone @supremium_ingot !big =Supremium metal | The fifth.
        any soulium_ingot soulium_gemstone @soulium_ingot =Soulium metal | Someone lives in it.
        any {inferium,prudentium,tertium,imperium,supremium}_staff @supremium_staff =Staffs | Armour can hold what a staff does.""")]

MORE = {
    'productivebees': [('right', None, 100, [('productivebees:honey_treat', 8)], NEST), ('left', 'advanced_oak_beehive_any', 150, [('productivebees:honey_treat', 8)], HIVE)] + bees() + [('left', 'modularbees:modular_beehive_core', 250, [('productivebees:wax', 16)], BIGHIVE)],
    'productivetrees': [('right', None, 250, [('minecraft:bone_meal', 16)], '\n        tip @soul_tree_sapling =Trees that should not be | Six trees that no crossing gives. Old chests far away hold them, and from those six come the strangest of all.')] + trees() + [('left', None, 100, [('minecraft:bone_meal', 16)], WOODS)],
    'mysticalagriculture': [sprout(n, f'&6{n.capitalize()} seeds', up, xp, t) for n, (up, xp, t) in SEED.items()] + [sprout('soulium', '&6Beasts on a stalk', 'soulium_seed_base', 250, BEASTS)[:3] + ([('mysticalagriculture:soulium_dust', 16)], sprout('soulium', '&6Beasts on a stalk', None, 250, BEASTS)[4])] + MINE,
    'draconicevolution': modules() + DRACO,
    'justdirethings': upgrades() + [('left', 'ferricore_ingot', 150, [('justdirethings:ferricore_ingot', 4)], GOO), ('right', 'clickert1', 150, [('minecraft:redstone_block', 2)], GOO2)],
    'artifacts': artifacts() + [('right', None, 150, [('minecraft:experience_bottle', 8)], RELICS), ('left', None, 150, [('minecraft:experience_bottle', 8)], RELICS2)],
    'eternal_starlight': STARS, 'undergarden': GARDEN, 'the_bumblezone': HONEY,
    'apotheosis': [('right', None, 100, [('minecraft:lapis_lazuli', 32)], SHELVES), ('left', 'apothic_enchanting:hellshelf', 100, [('minecraft:lapis_lazuli', 32)], SHELVES2), ('right', 'apothic_enchanting:library', 100, [('minecraft:book', 16)], TOMES), ('left', None, 150, [('minecraft:experience_bottle', 16)], CURIOS)],
}
# lines that said the same in one breath
CUT = {'productivebees': ['=Nests |', '=Far nests |', '=More combs |', '=More upgrades |'], 'productivetrees': ['=Common trees |', '=Nut trees |', '=Citrus trees |', '=Stone fruit |', '=From the south |', '=Spice trees |', '=Fine woods |', '=Trees that should not be |'],
    'mysticalagriculture': ['=The first of them |', '=Gems on a stalk |', '=Netherite on a stalk |', '=Beasts on a stalk |', '=Worse things on a stalk |'],
    'draconicevolution': ['=First modules |', '=Wyvern modules |', '=Shield modules |', 'item_wyvern_flight !big', 'item_wyvern_undying |', '=Draconic modules |', '=Chaotic modules |'],
    'justdirethings': ['=For digging |', '=For seeing |', '=For what falls |', '=For moving |', '=For staying alive |', '=For the bow |'],
    'artifacts': ['=&dArtifacts |', '=For your hands |', '=For your neck |', '=For your head |', '=For your belt |', '=For your pocket |', '=&dRelics |', '=More relics |'],
    'apotheosis': ['=Infused |', '=Better still |', '=From the deep |', '=From the End |', '=Odd shelves |', '=Choosy shelves |', '=Tomes |', '=Tomes for one kind |']}
import crafts_first
assert not set(MORE) & set(crafts_first.MORE); MORE |= crafts_first.MORE; CUT |= crafts_first.CUT
def grow(mod, parts):
    if mod not in MORE: return parts
    cut = CUT.get(mod, []); used = set(); out = []
    for side, on, xp, gifts, lines in parts:
        keep = []
        for l in lines.strip('\n').split('\n'):
            hit = [c for c in cut if c in l]; used.update(hit)
            if not hit: keep.append(l)
        if keep: out.append((side, on, xp, gifts, '\n'.join(keep)))
    assert used == set(cut), set(cut) - used; return out + MORE[mod]
