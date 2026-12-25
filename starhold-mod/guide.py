"""The Starhold chapters of the Event Horizon Guide, the one book for all our mods (its window and item are in IronStar Industries). Run inside gen.py just before the names are written.
On its own, "python guide.py" cuts the pictures out of screenshots in guide_src (not kept) into guide_pics (kept in git). In a text, *word* is shown in amber."""
import json, os, shutil
PICS = {  # name: (screenshot, middle x, middle y, width), all as a share of the picture
 'silos': ('silos', .5, .5, .98), 'night': ('silos_night', .5, .5, .98), 'drums': ('drums', .55, .55, .9), 'rack': ('rack', .5, .62, .62), 'stands': ('stands', .6, .72, .7), 'lines': ('lines', .5, .52, .95), 'shuttle': ('line_near', .48, .48, .8), 'nightline': ('line_night', .55, .42, .8),
 'belts': ('belts', .5, .62, .85), 'climb': ('belt_near', .45, .45, .9), 'boxes': ('box_near', .6, .6, .8), 'steps': ('steps', .5, .62, 1)}
W, H, ID = 448, 184, 'starhold'; S = ID + ':'; I = 'ironstar:'
TIERS = ['rigsteel', 'pressteel', 'nightsteel', 'stellar', 'singularity']
def cut():
    from PIL import Image
    os.makedirs('guide_pics', exist_ok=True)
    for n, (s, x, y, w) in PICS.items():
        im = Image.open(f'guide_src/sh_{s}.png').convert('RGB'); a, b = im.size; cw = a * w; ch = cw * H / W; l = min(max(0, a * x - cw / 2), a - cw); t = min(max(0, b * y - ch / 2), b - ch)
        im.crop((int(l), int(t), int(l + cw), int(t + ch))).resize((W, H), Image.LANCZOS).save(f'guide_pics/{n}.png', optimize=True)

def T(t, pic=None, items='', **more): return dict(t=t, pic=pic, items=items.split(), **more)
TABS = [('Start here', 'pressteel_drum'), ('Drums and racks', 'drum_rack'), ('Silos', 'silo_controller'), ('Shuttle docks', 'rigsteel_dock'), ('Conveyors', 'rigsteel_belt')]
# the parts of a silo, as in Silo.java; a test holds the two against each other
SILOS = dict(plain=[('rigsteel_plate', 192), ('rigsteel_rod', 64), ('pipe', 16), (S + 'pressteel_drum', 4), ('pressure_gauge', 2)], gas=[('pressteel_plate', 160), ('rigsteel_rod', 64), ('pipe', 16), (S + 'pressteel_drum', 4), ('relief_valve', 4)],
             hot=[('nightsteel_plate', 96), ('cinder_bricks', 128), ('heat_exchanger', 4), (S + 'nightsteel_drum', 2), ('flare_stack', 1)], cold=[('nightsteel_plate', 128), ('gloamglass', 32), ('heat_exchanger', 4), (S + 'nightsteel_drum', 2), ('vacuum_valve', 4)])
def NEED(kind): return dict(silo=kind)
C = []
def ch(tab, id, title, icon, *pages, make='', blocks=''): C.append((tab, id, title, icon, [T(p) if isinstance(p, str) else p for p in pages], make.split(), blocks.split()))

# ================================================================ start
ch(0, 'welcome', 'What Starhold does', 'silo_controller',
 T('*Starhold* keeps what your machines make, and brings it where you need it: liquids, gas, items and power.\n\nIt is made from the metals of IronStar Industries. The last two steps also take Starwrought\'s alloys.', pic='silos'),
 'Where to begin\n\n*1.* With the first Rigsteel, make a *Drum* for each liquid. It keeps what is in it when you pick it up.\n\n*2.* Put two *Shuttle Docks* against two machines and link them with a *Dock Key*. Shuttles fly the goods across.\n\n*3.* Lay *Conveyors* where you want to see your items go by, or to ride along.\n\n*4.* Once a rig fills drums faster than you empty them, build a *Silo*.')
ch(0, 'steps', 'The five steps', 'singularity_belt',
 T('Drums, docks, belts and Flight Chips all come in the same five steps.', pic='steps'),
 T('*Rigsteel:* where it begins\n*Pressteel:* a good deal more\n*Nightsteel:* also stands any heat\n*Stellar:* needs Stellar Alloy and a Star Core\n*Singularity:* needs Void Alloy and a singularity\n\nYou never start over. Each step is made *from the one before*, and it can go right where the old one stands:\n\nRight-click a *placed drum* with an Upgrade Kit.\n\nRight-click a *placed dock or belt* with a better one. All its settings stay, and you get the old one back.', items='rigsteel_drum pressteel_drum nightsteel_drum stellar_drum singularity_drum'))
ch(0, 'moving', 'Dock, belt or pipe?', 'line_key',
 T('*Shuttle Docks* carry everything, even power, through the air and over any wall. Nothing to build in between. Best over a distance and for sorting by rules.\n\n*Conveyors* carry items only, and things or people that stand on them. Best inside a hall, and for looks.\n\n*IronStar\'s pipes* are cheap for a tank that stands near its machine.\n\nAll of them work with the chests, tanks and machines of other mods.', items='rigsteel_dock rigsteel_belt ironstar:pipe'))

# ================================================================ drums
ch(1, 'drums', 'Drums', 'rigsteel_drum',
 T('One drum, one liquid or gas. Its window shows what is in it and how full it is.', pic='drums'),
 'How much one holds\n\n*Rigsteel:* 32 buckets\n*Pressteel:* 128\n*Nightsteel:* 512\n*Stellar:* 2,048\n*Singularity:* 8,192\n\n*Right-click* with a bucket to fill or empty it, with an empty hand to read it.\n\n*Break it* and the liquid stays in it, so you can carry it home.\n\n*Lock it* with a sneak and right-click with an empty hand: it then takes only that liquid, even once it is empty.\n\nA comparator reads how full it is.',
 make='rigsteel_drum', blocks=' '.join(t + '_drum' for t in TIERS))
ch(1, 'kits', 'Upgrade Kits', 'pressteel_kit',
 T('A kit lifts a drum *one step*, with everything in it. Use it on a drum that stands somewhere, also on one in a rack.\n\nKits go in order: a Rigsteel Drum takes the Pressteel kit, that one the Nightsteel kit, and so on.\n\nThe *Stellar* kit has a second use: in the window of a silo it gives the silo four times the room.', items='pressteel_kit nightsteel_kit stellar_kit singularity_kit'), make='pressteel_kit nightsteel_kit stellar_kit singularity_kit')
ch(1, 'racks', 'Drum Racks', 'drum_rack',
 T('Holds one drum in each place. Racks that touch work as *one big tank with many liquids*, up to 256 of them.', pic='rack'),
 'Right-click with a drum to put it in, with an empty hand to take it out.\n\nA pipe or dock on *any* of the racks reaches all the drums.\n\nWhat comes in goes first to a drum that already has some of it, then to one that is *locked* to it, then to an empty one.\n\nSo lock one drum for each liquid that matters, and no other can take its place.', make='drum_rack')
ch(1, 'stands', 'Singularity Stand', 'singularity_stand',
 T('Shows off one *singularity* from Starwrought. Nothing else fits on it.', pic='stands'),
 'Right-click with a singularity to set it on the stand, with an empty hand to take it back.\n\nA comparator gives a full signal while one is there.\n\nSingularities are also what the last step of everything here is made with. Any of them will do.', make='singularity_stand')

# ================================================================ silos
ch(2, 'silos', 'Four silos', 'silo_controller',
 T('A silo is a tank the size of a house. There are four, each for another kind of liquid.', pic='night'),
 '*Silo:* 250,000 buckets of anything neither very hot nor very cold\n\n*Gas Sphere:* 500,000 buckets of any gas\n\n*Hot Silo:* 125,000 buckets of lava, Tarfire, Coremelt and the like\n\n*Cold Silo:* 125,000 buckets of Duskwater and other very cold liquids\n\nA *Stellar Upgrade Kit* in its window makes that four times as much.\n\nOne silo holds one liquid. The wrong kind won\'t go in, and the window says which silo it belongs in.', make='silo_controller', blocks='silo_controller silo_shell silo_frame silo_ladder')
ch(2, 'building', 'Building one', 'ironstar:rigsteel_plate',
 '*1.* Find room for 11 by 11 blocks, up to 17 high.\n\n*2.* Place the *Silo Controller* in the middle of the front. The silo goes up behind it, and a frame shows how much room it takes.\n\n*3.* Right-click it and pick one of the four.\n\n*4.* Carry the parts there and press *Bring parts*, as often as you like. Hoppers, belts and shuttles can bring them as well.\n\nWith the last part it builds itself, in about ten seconds. If something is in the way, flames show you where.')
for k, (kind, title, icon, what) in enumerate((('plain', 'Silo', 'ironstar:rigsteel_plate', 'For Seep, water, oil and everything your works makes from them. Holds *250,000 buckets*.'), ('gas', 'Gas Sphere', 'ironstar:relief_valve', 'For any gas, straight from the rig or out of a Gas Separator. Holds *500,000 buckets*.'),
    ('hot', 'Hot Silo', 'ironstar:flare_stack', 'For everything at 1000 K and above. The flare burns while there is something in it. Holds *125,000 buckets*.'), ('cold', 'Cold Silo', 'ironstar:vacuum_valve', 'For everything at 230 K and below. Holds *125,000 buckets*.'))):
    ch(2, 'silo_' + kind, title, icon, dict(t=what + '\n\nDrag it to turn it.', build=kind), NEED(kind))
ch(2, 'using', 'Using a silo', 'pressteel_drum',
 'Right-click a silo *anywhere* to open its window. The long window in its side shows how full it is from afar.\n\n*Filling and emptying:* put pipes, docks or tanks against any part of it. A bucket or drum works by hand.\n\n*Lock* keeps it for the liquid that is in it now, even once it has run dry.\n\n*Take down* folds it up. You get *every part back*, and the controller keeps the liquid, for the next place you put it.\n\nThere is a ladder up the front. A comparator at the controller reads how full it is.')

# ================================================================ docks
ch(3, 'docks', 'Shuttle Docks', 'rigsteel_dock',
 T('A dock sits against a machine, chest or tank. *Shuttles* fly from dock to dock with whatever there is to bring.', pic='lines'),
 '*1.* Put a dock against each of two machines.\n\n*2.* Right-click one with a *Dock Key*, then the other. They are linked.\n\n*3.* Right-click the dock where the goods are, and set it to *Take*.\n\nShuttles fly over anything in their way. They are only for show: goods leave one machine when the other has room for them, so *nothing is lost* if you break a dock.\n\nOne dock can have many links, and goods find their way on through docks in between.',
 'What one dock moves\n\n*Rigsteel:* 8 items or 10 buckets a second, 8,000 FE a tick\n\n*Pressteel:* 32 items, 40 buckets, 64,000 FE\n\n*Nightsteel:* 128 items, 160 buckets, 512,000 FE\n\n*Stellar:* 512 items, 640 buckets, 4 million FE\n\n*Singularity:* 4,096 items, 5,000 buckets, 32 million FE\n\nThe first two carry lava but nothing hotter. From Nightsteel on they carry *Tarfire and Coremelt* too.',
 make=' '.join(t + '_dock' for t in TIERS), blocks=' '.join(t + '_dock' for t in TIERS))
ch(3, 'key', 'The Dock Key', 'line_key',
 T('*Link two docks:* right-click one, then the other.\n\n*Part them:* do the same again.\n\n*Copy settings:* sneak and right-click a dock.\n\n*Paste them:* right-click other docks. Cards come out of your own pockets, so carry some.\n\n*Stop pasting:* sneak and right-click the air.\n\n*Turn a belt:* right-click it.', items='line_key'), make='line_key')
ch(3, 'window', 'Setting a dock', 'pressteel_dock',
 'Right-click a dock to open its window.\n\n*Open:* brings goods here, and takes what the machine pushes out by itself. New docks start like this.\n\n*Take:* pulls goods out of the machine.\n\n*Give:* only brings goods here.\n\n*Off:* nothing passes.\n\n*Items, Liquids, Power:* click one to keep it from passing here.\n\nThe word at the top right says how it goes: Working, Waiting, No room, Too hot, Stopped or No dock linked.')
ch(3, 'chips', 'Flight Chips', 'rigsteel_chip',
 T('How far shuttles can fly. Without a chip it is 12 blocks.', pic='shuttle'),
 T('*Rigsteel:* 32 blocks\n*Pressteel:* 96\n*Nightsteel:* 256\n*Stellar:* 1,024\n*Singularity:* anywhere in the same world\n\nRight-click a dock with a chip, or put it in the slot in its window.\n\nOf two linked docks *the better chip counts*, so one chip is enough for a pair.\n\nBoth ends must be in loaded chunks. For a far base, claim its chunks and keep them loaded.\n\nShuttles don\'t cross into other dimensions.', items='rigsteel_chip pressteel_chip nightsteel_chip stellar_chip singularity_chip'), make=' '.join(t + '_chip' for t in TIERS))
ch(3, 'cards', 'Cards', 'filter_card',
 T('Up to *four cards* go into each dock and change how it works.\n\n*Filter:* only what is on its list passes, or everything but that. A bucket stands for its liquid.\n\n*Speed:* adds the dock\'s full speed once more. The only card that fits in more than once.\n\n*Priority:* goods go to the highest number first. A dock without this card counts as 0.', items='filter_card speed_card priority_card share_card keep_card redstone_card'),
 '*Share:* takes turns between all the places goods can go. Without it, the nearest one is filled first.\n\n*Keep:* set to Take, it leaves this many of each item in the machine. Set to Give, it stops at this many.\n\n*Redstone:* works only with a signal, or only without one.', make='blank_card filter_card speed_card priority_card share_card keep_card redstone_card')
ch(3, 'ideas', 'Worked examples', 'keep_card',
 T('*A pump into a silo*\nDock on the pump: Take. Dock on the silo: leave it Open.\n\n*Power across a valley*\nDock on the generator, dock on the machine. Link them. Done.', pic='nightline'),
 '*Always 64 coal in a furnace*\nDock on the furnace: Give, with a Keep Card at 64. Dock on the coal chest: Take.\n\n*Never sell your last stack*\nDock on the chest: Take, with a Keep Card at 64.\n\n*Sort one chest into many*\nDock on the full chest: Take. On each sorted chest: Give, a Filter Card and a Priority Card at 1. One more chest without cards takes the rest.\n\n*Share a hot liquid among reactors*\nNightsteel Docks. On the tank: Take, with a Share Card.')

# ================================================================ belts
ch(4, 'belts', 'Conveyors', 'rigsteel_belt',
 T('Lay them in the direction you look. Curves and slopes come by themselves.', pic='climb'),
 'How much one moves in a second\n\n*Rigsteel:* 10 items\n*Pressteel:* 80\n*Nightsteel:* 320\n*Stellar:* 640\n*Singularity:* 1,280',
 '*Loading:* right-click with an item, drop things on it, or let a hopper or dock fill it. At its end it puts them into the chest or machine in front.\n\n*Slopes:* put the next belt one block higher or lower.\n\n*Riding:* stand on it. Faster belts carry you faster.\n\n*Stopping:* a redstone signal.\n\n*Turning:* right-click it with a Dock Key.',
 make=' '.join(t + '_belt' for t in TIERS), blocks=' '.join(t + '_belt' for t in TIERS))
ch(4, 'boxes', 'Splitter and Sorter', 'belt_sorter',
 T('Two boxes that sit in a line of belts and send items three ways.', pic='boxes'),
 '*Belt Splitter:* shares what comes in between left, ahead and right. Leave a side without a belt, and the others get its share.\n\n*Belt Sorter:* right-click it to open its two lists. What is on the first goes *left*, what is on the second goes *right*, and the rest goes *straight on*.\n\nClick an item onto a list. You keep it.\n\nFor a wall of sorted chests, put one Sorter after another in a long belt.', make='belt_splitter belt_sorter')

def build(A, D, L, info):
    """writes guide.json and the pictures, and adds the texts to L"""
    have = {k.split('.')[-1] for k in L if k.startswith(('block.', 'item.'))}; iron = json.load(open('../ironstar-mod/src/main/resources/assets/ironstar/lang/en_us.json', encoding='utf-8')); out = []; seen = set()
    def real(i):
        i = i if ':' in i else S + i; n, q = i.split(':'); assert q in have if n == ID else f'item.{n}.{q}' in iron or f'block.{n}.{q}' in iron, 'guide: no item ' + i; return i
    for n, (t, _) in enumerate(TABS): L[f'{ID}.guide.tab.{n}'] = t
    L[f'{ID}.guide.book'] = 'Starhold'
    for tab, id, title, icon, pages, make, blocks in C:
        assert id not in seen, id; seen.add(id); L[f'{ID}.guide.{id}'] = title; ps = []
        for k, p in enumerate(pages):
            q = {}
            if 't' in p: L[f'{ID}.guide.{id}.{k + 1}'] = p['t']; assert p['t'].count('*') % 2 == 0, (id, k); q['text'] = f'{ID}.guide.{id}.{k + 1}'
            if p.get('pic'): q['pic'] = S + p['pic']; assert p['pic'] in PICS
            if p.get('items'): q['items'] = [real(i) for i in p['items']]
            if 'silo' in p: q['need'] = [[S + 'silo_controller', 1]] + [[real(i if ':' in i else I + i), n] for i, n in SILOS[p['silo']]]; q['silo'] = p['silo']
            if 'build' in p: s = info[p['build']]; q['size'] = [11, s['tall'], 11]; q['build'] = [[c % 4 * 3 + 1, c // 16 * 3 + 1, c // 4 % 4 * 3 + 1, f'{S}silo_frame[facing=south,kind={p["build"]},part={c}]'] for c in s['parts']] + [[5, 0, 10, f'{S}silo_controller[facing=south]']]
            ps.append(q)
        for m in make: assert os.path.exists(D + f'{ID}/recipe/{m}.json'), m
        out.append(dict(id=S + id, name=f'{ID}.guide.{id}', tab=tab, icon=real(icon), blocks=[S + b for b in blocks], pages=ps, make=[S + m for m in make]))
    told = {m.split(':')[1] for c in out for m in c['make']}; left = {f[:-5] for f in os.listdir(D + f'{ID}/recipe')} - told; assert not left, f'guide: recipes in no chapter {left}'
    json.dump({'name': f'{ID}.guide.book', 'icon': S + 'nightsteel_dock', 'tabs': [{'name': f'{ID}.guide.tab.{n}', 'icon': real(i)} for n, (_, i) in enumerate(TABS)], 'chapters': out}, open(A + 'guide.json', 'w', encoding='utf-8', newline='\n'), indent=1)
    os.makedirs(A + 'textures/gui/guide', exist_ok=True); [shutil.copy(f'guide_pics/{n}.png', A + 'textures/gui/guide/') for n in PICS]; print('guide:', len(out), 'chapters')
if __name__ == '__main__': cut(); print(sum(os.path.getsize('guide_pics/' + f) for f in os.listdir('guide_pics')) // 1024, 'KB of pictures')
