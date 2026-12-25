"""Starwrought - writes the mod's textures, models, blockstates, names, recipes, loot and tags into machines-mod.
usage: python tools/machines_art.py   (from the repository folder; needs Pillow and numpy)"""
import sys, os, json, math, random, tempfile, shutil
sys.argv = [sys.argv[0], tempfile.mkdtemp()]
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import numpy as np
from PIL import Image
from machines_mock import TEX, GLY, T, mul, rect
ID = 'starwrought'; ROOT = 'machines-mod/src/main/resources/'; A = ROOT + f'assets/{ID}/'; D = ROOT + f'data/{ID}/'
def save(path, a):
    os.makedirs(os.path.dirname(path), exist_ok=True); Image.fromarray(np.clip(a, 0, 255).astype('uint8'), 'RGBA').save(path)
def js(path, o):
    os.makedirs(os.path.dirname(path), exist_ok=True); open(path, 'w', encoding='utf-8', newline='\n').write(json.dumps(o, indent=2, ensure_ascii=False) + '\n')

# ---- textures. A texture with glowing pixels also gets an _e layer with only those
GLOWS = set()  # names that glow all over start with !
def block_tex(name, a):
    save(A + f'textures/block/{name}.png', a[..., :4])
    if (a[..., 4] > .5).any() and not (a[..., 4] > .5).all():
        e = a.copy(); e[..., 3] = np.where(a[..., 4] > .5, 255, 0); save(A + f'textures/block/{name}_e.png', e[..., :4]); GLOWS.add(name)
    elif (a[..., 4] > .5).all(): GLOWS.add('!' + name)
for n in ('case', 'frame', 'lamp', 'vent', 'coil', 'ctrl', 'port', 'trim', 'dark', 'plate', 'glow', 'glass', 'crys'): block_tex(n, TEX[n + '1'])
def tn(n, t): return n if t == 1 else f'{n}{t}'                               # the same texture in the colours of stage 2 and 3
for t in (2, 3):
    for n in ('case', 'frame', 'lamp', 'vent', 'coil', 'ctrl', 'port', 'trim', 'dark', 'plate', 'glow', 'crys') + (('glass',) if t == 2 else ()): block_tex(tn(n, t), TEX[f'{n}{t}'])
    for i in range(6): block_tex(f'rune{t}_{i}', TEX[f'gl{t}{i}']); save(A + f'textures/fx/rune{t}_{i}.png', TEX[f'gl{t}{i}'][..., :4])
for t in (1, 2, 3):
    for n, s in (('sigil', 'sigil'), ('crystal', 'crys'), ('trim', 'trim'), ('glow', 'glow'), ('case', 'case'), ('coil', 'coil')): save(A + f'textures/fx/{tn(n, t)}.png', TEX[f'{s}{t}'][..., :4])
a = TEX['glass2'].copy(); a[a[..., 3] < 100, 3] = 0; a[a[..., 3] > 0, 3] = 255; block_tex('pane2', a)              # clear glass for small machines: see-through glass would hide the spell circles above it
for n in ('molten', 'void'): save(A + f'textures/fx/{n}.png', TEX[n][..., :4])
def picture(name, n, f):
    a = np.zeros((n, n, 4))
    for y in range(n):
        for x in range(n): u, v = (x + .5) / n * 2 - 1, (y + .5) / n * 2 - 1; a[y, x] = f(math.hypot(u, v), math.atan2(v, u))
    save(A + f'textures/fx/{name}.png', a)
def swirl(q, a):                                                             # the rift: arms winding in to a bright rim
    k = .5 + .5 * math.sin(a * 3 + q * 11 + math.sin(q * 17 + a * 5) * .8); return (70 + 150 * k, 20 + 95 * k * k, 150 + 105 * k, 0 if q > 1 else 235)
def disc(q, a):                                                              # what falls into the black hole: white hot inside, purple outside
    if q > 1 or q < .3: return (0, 0, 0, 0)
    k = (q - .3) / .7; w = .72 + .28 * math.sin(a * 2 + q * 24 + math.sin(a * 5) * .6); h = (255, 244, 205), (255, 160, 60), (178, 84, 255); c = [h[0][i] + (h[1][i] - h[0][i]) * k * 2.5 if k < .4 else h[1][i] + (h[2][i] - h[1][i]) * (k - .4) / .6 for i in range(3)]; return (*[v * (.7 + .3 * w) for v in c], 255 * w * min(1, (1 - k) * 2.2))
picture('portal', 64, swirl); picture('soul', 16, lambda q, a: (*((255, 226, 226) if q < .35 else (255, 112, 124) if q < .75 else (190, 40, 66)), 255)); picture('disc', 96, disc)
a = np.zeros((64, 64, 4)); a[...] = (24, 17, 40, 255); a[::7] = a[:, ::7] = (124, 84, 214, 255); a[:1] = a[-1:] = (236, 192, 82, 255); a[:, :1] = a[:, -1:] = (236, 192, 82, 255); save(A + 'textures/fx/grid.png', a)
# for the press: plain white, something hot and cracked, and a ring of light; both are white and get their colour in the game
save(A + 'textures/fx/white.png', np.full((4, 4, 4), 255.)); r = np.random.default_rng(5); y, x = np.mgrid[:32, :32]; c = r.integers(0, 32, (11, 2)); d = np.sort(np.stack([np.hypot((y - p + 16) % 32 - 16, (x - q + 16) % 32 - 16) for p, q in c]), 0); k = d[1] - d[0]; a = np.full((32, 32, 4), 255.); a[..., :3] = np.where(k < 1.3, 255, np.where(k < 2.4, 175, 78 + r.integers(-14, 15, (32, 32))))[..., None]; save(A + 'textures/fx/lump.png', a)
q = np.hypot(*np.meshgrid(np.arange(96) - 47.5, np.arange(96) - 47.5)) / 47.5; a = np.full((96, 96, 4), 255.); a[..., 3] = 255 * np.clip(np.where(q < .9, np.clip((q - .5) / .4, 0, 1) ** 2, 1 - (q - .9) / .1), 0, 1); save(A + 'textures/fx/wave.png', a)
for n in ('molten', 'rock', 'gauge', 'pipe'): block_tex(n, TEX[n])
for i in range(6): block_tex(f'rune{i}', TEX[f'gl1{i}'])
for n, s in (('steel_', 'steel'), ('star_', 'star'), ('portal_', 'portal'), ('void_', 'void'), ('grid_', 'grid')): block_tex(n, TEX[s])
for n, s in (('sigil', 'sigil1'), ('crystal', 'crys1'), ('steel', 'steel'), ('trim', 'trim1'), ('star', 'star'), ('glow', 'glow1')): save(A + f'textures/fx/{n}.png', TEX[s][..., :4])
for i in range(6): save(A + f'textures/fx/rune{i}.png', TEX[f'gl1{i}'][..., :4])
r = np.random.RandomState(5); a = np.zeros((16, 16, 5)); a[..., :3] = (226, 176, 92); a[..., 3] = 255; a[..., :3] += r.randint(-26, 27, (16, 16, 1))
for _ in range(22): y, x = r.randint(0, 16, 2); a[y, x, :3] = (255, 244, 196); a[y, x, 4] = 1
block_tex('stardust_block', a)
# the hatch, once for each port setting, and the grey plate that single machines tint
PORT = {'any': (138, 144, 168), 'input': (74, 168, 255), 'output': (255, 154, 60), 'power': (92, 224, 138), 'off': (58, 63, 88)}
for n, c, t in ((n, c, t) for n, c in PORT.items() for t in (1, 2, 3)):
    a = TEX[f'port{t}'].copy(); lum = a[..., :3].max(-1, keepdims=True) / max(1, a[..., :3][a[..., 4] > .5].max())
    a[..., :3] = np.where(a[..., 4:5] > .5, np.array(c) * np.clip(lum * 1.05, .55, 1.1), a[..., :3])
    a[0, :, :3] = a[15, :, :3] = np.array(c) * .8; a[:, 0, :3] = a[:, 15, :3] = np.array(c) * .8; a[1:15, 1, :3] *= .8
    block_tex(tn('hatch', t) + '_' + n, a)
a = np.zeros((16, 16, 4)); a[..., :3] = 255; a[..., 3] = 255; a[:2] = a[14:] = (70, 70, 80, 255); a[:, :2] = a[:, 14:] = (70, 70, 80, 255); a[6:10, 5:11] = (40, 40, 50, 255); save(A + 'textures/fx/port.png', a)
# the kiln's solar panels: dark blue cells in a copper grid, brighter towards one corner
a = np.zeros((16, 16, 5)); a[..., 3] = 255
for y in range(16):
    for x in range(16): a[y, x, :3] = (190, 112, 58) if x in (0, 15) or y in (0, 15) else (70, 96, 150) if x % 5 == 0 or y % 5 == 0 else np.array((26, 44, 104)) + (16 - y + x) * np.array((1.2, 2.2, 3.4))
block_tex('solar', a)
# compressed blocks: a dark frame that closes in, with one lit pip a tier, laid over the material's own texture
for t in range(1, 5):
    a = np.zeros((16, 16, 5)); a[..., 3] = 26 * t; a[..., :3] = (14, 12, 26)
    for k in range(1 + t // 2): a[k, k:16 - k] = a[15 - k, k:16 - k] = a[k:16 - k, k] = a[k:16 - k, 15 - k] = (*((62, 56, 84) if k == 0 else (30, 26, 46)), 255, 0)
    for i, (x, y) in enumerate(((1, 1), (13, 13), (13, 1), (1, 13))):
        if i < t: a[y:y + 2, x:x + 2] = (*T[1]['l'], 255, 1)
    block_tex(f'compressed_{t}', a)

def item(name, rows, pal):
    a = np.zeros((16, 16, 4))
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch in pal: a[y, x] = (*pal[ch], 255)
    save(A + f'textures/item/{name}.png', a); js(A + f'models/item/{name}.json', {'parent': 'item/generated', 'textures': {'layer0': f'{ID}:item/{name}'}})
def mini(name, sh, k, scale, rt, t=1, extra=()):
    """the item of a multiblock: the finished machine, k sixteenths a block"""
    n = len(sh[0]); wd = len(sh[0][0]); c_ = lambda *l: tuple(tn(i, t) for i in l); T_ = dict(F=c_('frame'), C=c_('case', 'plate'), K=c_('case', 'plate'), L=c_('lamp', 'plate'), W=c_('lamp', 'plate'), V=c_('vent', 'case'), G=c_('glass'), S=('minecraft:block/moss_block',), N=c_('case', 'plate', 'ctrl')); m = Model(tn('case', t), rt); o = 8 - n * k / 2; ox = 8 - wd * k / 2
    at = lambda y, z, x: sh[y][z][x] if 0 <= y < len(sh) and 0 <= z < n and 0 <= x < wd else ' '
    for y in range(len(sh)):
        for z in range(n):
            for x in range(wd):
                c = at(y, z, x); X, Y, Z = ox + (wd - 1 - x) * k, y * k, o + (n - 1 - z) * k
                if c == 'P': m.box(X + k / 4, Y, Z + k / 4, k / 2, k, k / 2, tn('coil', t), fit=True)
                elif c == 'X':
                    for dx, dz, h in ((0, 0, 1), (.22, 0, .6), (-.22, 0, .65), (0, .22, .55), (0, -.22, .6)): m.box(X + k * (.4 + dx), Y, Z + k * (.4 + dz), k * .2, k * h, k * .2, tn('crys', t), fit=True)
                elif c in T_:
                    tt = (*T_[c], None, None); side = {'up': (y + 1, z, x), 'down': (y - 1, z, x), 'south': (y, z - 1, x), 'north': (y, z + 1, x), 'east': (y, z, x - 1), 'west': (y, z, x + 1)}
                    tex = {f: (tt[1] or tt[0]) if f in ('up', 'down') else (tt[2] or tt[0]) if f == 'south' else tt[0] for f in side}
                    show = {f: tex[f] for f, p in side.items() if not ((q := at(*p)) in T_ and (q != 'G' or c == 'G'))}
                    if show: m.raw((X, Y, Z), (X + k, Y + k, Z + k), show, fit=True)
                    gl = {f: v + '_e' for f, v in show.items() if v in GLOWS}
                    if gl: m.raw((X - .02, Y - .02, Z - .02), (X + k + .02, Y + k + .02, Z + k + .02), gl, True, fit=True)
    for bx in extra: m.box(*[v * k + (8 - 0 if i == 0 else o if i == 2 else 0) if i < 3 else v * k for i, v in enumerate(bx[:6])], bx[6], fit=True)
    m.o['display'] = {'gui': {'rotation': [30, 45, 0], 'scale': [scale] * 3}}; js(A + f'models/item/{name}.json', m.o)

item('stardust', ['', '', '.......w', '......wYw....', '.......w...w', '....o.....wYw', '...oYo.....w', '..oYYYo.o', '.oYYwYYoYo', '.oYwYYYYYYo', 'oYYYYYoYwYYo', 'oYyYYyYYYYYyo', '.oyyYYYyYYyyo', '..ooyyyyyyoo', '....oooooo'], {'o': (150, 88, 34), 'Y': (250, 200, 92), 'y': (214, 146, 58), 'w': (255, 248, 214)})
item('machine_guide', ['', '..oooooooooo', '.oLllllllllCo', '.oLllllllllCpo', '.oLllyyyyllCpo', '.oLlylllylylpo', '.oLylyyyylyCpo', '.oLylywwylyCpo', '.oLylywwylyCpo', '.oLylyyyylyCpo', '.oLlylllylylpo', '.oLllyyyyllCpo', '.oLllllllllCpo', '.oCCCCCCCCCCpo', '..oppppppppppo', '...oooooooooo'], {'o': (24, 20, 40), 'L': (214, 126, 64), 'l': (44, 38, 84), 'C': (150, 84, 44), 'p': (232, 222, 196), 'y': (255, 190, 84), 'w': (255, 250, 220)})
item('star_alloy', ['', '', '', '', '........oooooo', '......oohHHHHho', '....oohHHHwHHhdo', '..oohHHwHHhhdddo', '.ohHHHHHhhdddddo', '.odhhhhdddsddoo', '.oddddddsddoo', '..oddsddooo', '...oooooo'], {'o': (70, 42, 40), 'H': (246, 190, 120), 'h': (222, 146, 84), 'd': (168, 96, 62), 'w': (255, 250, 220), 's': (255, 214, 110)})
STONE = ['', '....oooooooo', '...oHHHHHHHHo', '..oHhhhhhhhhdo', '..oHhhhhhhhhdo', '..oHhhhhhhhhdo', '..oHhhhhhhhhdo', '..oHhhhhhhhhdo', '..oHhhhhhhhhdo', '..oHhhhhhhhhdo', '..oHhhhhhhhhdo', '..oHhhhhhhhhdo', '..oHhhhhhhhhdo', '...oddddddddo', '....oooooooo']
for name, g, c in (('speed_rune', 0, (255, 150, 60)), ('thrift_rune', 5, (110, 226, 140)), ('fortune_rune', 3, (120, 200, 255))):
    item(name, STONE, {'o': (24, 22, 36), 'H': (104, 106, 124), 'h': (62, 62, 80), 'd': (40, 40, 56)})
    p = A + f'textures/item/{name}.png'; a = np.array(Image.open(p)).astype(float)
    for y, row in enumerate(GLY[g].split('/')):
        for x, ch in enumerate(row):
            if ch == 'X': a[4 + y, 5 + x] = (*c, 255); 
    save(p, a)

def alike(name, src, pal):                                                    # another item's picture in other colours: old colour -> new colour
    a = np.array(Image.open(A + f'textures/item/{src}.png')).astype(float); o = a.copy()
    for k, v in pal.items(): o[(a[..., :3] == k).all(-1) & (a[..., 3] > 0), :3] = v
    save(A + f'textures/item/{name}.png', o); js(A + f'models/item/{name}.json', {'parent': 'item/generated', 'textures': {'layer0': f'{ID}:item/{name}'}})
ING = [(70, 42, 40), (246, 190, 120), (222, 146, 84), (168, 96, 62), (255, 250, 220), (255, 214, 110)]
alike('stellar_alloy', 'star_alloy', dict(zip(ING, [(14, 20, 54), (96, 128, 226), (58, 84, 180), (34, 50, 122), (236, 250, 255), (90, 228, 255)])))
alike('void_alloy', 'star_alloy', dict(zip(ING, [(10, 4, 20), (92, 62, 142), (58, 36, 98), (32, 18, 58), (244, 214, 255), (198, 110, 255)])))
item('rune_circuit', ['', '..gggggggggg', '.gnnnnnnnnnng', '.gncccnnnncng', '.gncnnnnnnccg', '.gnnnnccnnnng', '.gnncnccncnng', '.gncccccccnng', '.gnncnccncnng', '.gnnnnccnnnng', '.gccnnnnnncng', '.gncnnnncccng', '.gnnnnnnnnnng', '..gggggggggg'], {'g': (236, 192, 82), 'n': (28, 36, 84), 'c': (90, 228, 255)})
item('star_core', ['', '.......y', '......yYy', '...bbbyYybbb', '..bccyYwYyccb', '..bcyYwwwYycb', '..byYwwwwwYyb', '.yyYwwwwwwwYyy', 'yYYwwwwwwwwwYYy', '.yyYwwwwwwwYyy', '..byYwwwwwYyb', '..bcyYwwwYycb', '..bccyYwYyccb', '...bbbyYybbb', '......yYy', '.......y'], {'b': (40, 58, 140), 'c': (90, 228, 255), 'y': (255, 176, 66), 'Y': (255, 222, 122), 'w': (255, 252, 232)})
item('void_matter', ['', '', '......pp', '....ppvvpp', '...pvvvvvvp', '..pvvVVVVvvp...s', '..pvVkkkkVvp', '.pvvVkkkkVvvp', '.pvvVkkkkVvvp', '..pvVkkkkVvp', '..pvvVVVVvvp', 's..pvvvvvvp', '....ppvvpp', '......pp...s'], {'p': (186, 104, 255), 'v': (84, 36, 140), 'V': (46, 18, 84), 'k': (8, 2, 16), 's': (226, 180, 255)})
item('unmade_heart', ['', '...ooo...ooo', '..orrro.orrro', '.orRRRrorRRRro', '.orRwRRrRRRRro', '.orRRRRRRvRRro', '.orRRvRRRvRRro', '..orRRvRvRRro', '..orRRRvRRRro', '...orRRvRRro', '....orRvRro', '.....orRro.p', '......oro...p', '.p.....o...p', '..p........'], {'o': (30, 8, 34), 'r': (112, 26, 92), 'R': (176, 44, 128), 'v': (206, 124, 255), 'w': (255, 214, 250), 'p': (186, 104, 255)})
item('devourer_fang', ['', '..ggggg', '.gGGGGGg', '.gGpGpGgg', '..gGGGGiig', '...ggIIIiig', '....gIIIIiig', '.....gIIIiig', '.....gIIIIig', '......gIIIig', '......gIIIig', '.......gIIig', '.......gIIg', '........gIg', '........gp', '.........p'], {'g': (54, 36, 40), 'G': (160, 118, 58), 'I': (244, 234, 214), 'i': (188, 170, 160), 'p': (186, 104, 255)})
item('echo_mirror', ['', '....gggggg', '..ggmmmmmmgg', '..gmMMMkmmmg', '.gmMMMMkmmmmg', '.gmMMMkkmmmmg', '.gmmMMkmkmmmg', '.gmmmmkmmkmmg', '.gmmmkkmmmkmg', '..gmmkmmmmmg', '..ggmkmmmmgg', '....gggggg', '......gg', '......gG', '......gG', '......gg'], {'g': (120, 86, 40), 'G': (206, 164, 80), 'm': (96, 120, 196), 'M': (206, 230, 255), 'k': (20, 12, 40)})
item('rift_essence', ['', '.......p', '......pp', '......pPp', '.....pPPp', '..p..pPPpp', '..pp.pPwPPp', '..pPppPwwPp', '.pPPPPwwwPPp', '.pPPwwwwwwPp', '.pPwwwkkwwPp', '.pPwwkkkkwPp', '..pPwwkkwwp', '..ppPwwwwPp', '....pppppp'], {'p': (120, 50, 200), 'P': (190, 104, 255), 'w': (246, 216, 255), 'k': (24, 8, 44)})
# singularities: a black core with a ring in the material's colour turning round it, drawn over 12 frames
SING = dict(cobblestone=(150, 150, 154), coal=(86, 88, 100), copper=(232, 126, 84), iron=(226, 226, 230), gold=(255, 214, 70), redstone=(240, 44, 34), lapis=(54, 96, 222), quartz=(246, 238, 230), diamond=(92, 240, 230), emerald=(48, 226, 112),
            netherite=(120, 96, 104), stardust=(255, 190, 84), osmium=(150, 196, 220), tin=(208, 222, 234), lead=(110, 104, 150), uranium=(140, 226, 70), zinc=(182, 214, 180), aluminum=(218, 206, 214), nickel=(220, 212, 160), silver=(214, 230, 246))
def singularity(name, col, big=False):
    F = 12; a = np.zeros((32 * F, 32, 4)); c = np.array(col, float); rnd = random.Random(name)
    for f in range(F):
        for y in range(32):
            for x in range(32):
                u, v = x - 15.5, y - 15.5; uu, vv = u * .94 + v * .34, -u * .34 + v * .94; q = math.hypot(uu, vv * 2.7); r0 = math.hypot(u, v); core = 6.6 if big else 5.8
                ang = math.atan2(vv * 2.7, uu); w = .62 + .38 * math.sin(ang * 3 - f / F * math.tau * 1 + q * .5); col_ = c
                if big: h = (ang / math.tau + .5 + f / F) % 1; col_ = np.array([128 + 127 * math.cos(math.tau * (h + k / 3)) for k in range(3)]) * .6 + 100
                p = None
                if 8.6 < q < 15.6: k = 1 - abs(q - 11) / 5; p = np.clip(col_ * (.55 + .75 * w * max(.25, k)) + 90 * max(0, k - .55), 0, 255)
                if r0 < core and not (p is not None and vv > 0): p = np.array((7, 3, 14.)) if r0 < core - 1.1 else col_ * .55 + 30
                elif p is None and r0 < core + 1.6: p = col_ * .8 + 50
                if p is not None: a[f * 32 + y, x] = (*np.clip(p, 0, 255), 255)
    n = f'{name}_singularity'; save(A + f'textures/item/{n}.png', a); js(A + f'textures/item/{n}.png.mcmeta', {'animation': {'frametime': 2, 'interpolate': True}}); js(A + f'models/item/{n}.json', {'parent': 'item/generated', 'textures': {'layer0': f'{ID}:item/{n}'}})
for n, c in SING.items(): singularity(n, c)
singularity('cosmic', (255, 255, 255), True)
# the five kinds and their steps, the Black Hole, and the last of them all: see singularities.py
import singularities as sg
def animated(n, draw): save(A + f'textures/item/{n}.png', sg.strip(draw)); js(A + f'textures/item/{n}.png.mcmeta', {'animation': {'frametime': 3}}); js(A + f'models/item/{n}.json', {'parent': 'item/generated', 'textures': {'layer0': f'{ID}:item/{n}'}})
KINDS = ('matter', 'tidal', 'light', 'living', 'soul')
def kind(k, step): return f'{k}_singularity' + (f'_{step}' if step else '')
for k in KINDS:
    for st in range(6): animated(kind(k, st), lambda f: sg.frame(k, st, f))
for st in (0, 1): animated(kind('black_hole', st), lambda f: sg.frame('hole', st, f))
animated('cosmic_black_hole', sg.cosmic)
import creative_art as ca
WONDERS = dict(endless_cell='cell', endless_drum='drum', boundless_crate='crate', timeless_rune='rune', perfect_singularity='perfect', voidwalker_crown='crown', the_unmaker='unmaker', horizon_key='key')
for n, i in WONDERS.items(): animated(n, ca.framed(i))
item('soul', ['', '.......r', '......rR', '...r..rRr', '...rr.rRRr', '....rrRRRr', '...rRRwwRRr', '..rRRwwwwRRr', '..rRwwwwwwRr', '..rRwkwwkwRr', '..rRwkwwkwRr', '..rRwwwwwwRr', '...rRwkkwRr', '....rRRRRr', '.....rrrr'], {'r': (150, 26, 44), 'R': (240, 72, 88), 'w': (255, 214, 214), 'k': (40, 4, 14)})
# what the big machines make on the side
RELICS = dict(
 fallen_core=(['', '.....oooooo', '...oorrrrrroo', '..orrRRrryrrro', '.orrRRryyYrrrro', '.orRRrryYwYyrro', '.orrryYwwwYrrro', 'orrryYwwwwwYyrro', 'orrRryYwwwYyrrro', '.orRRryYwYyrRro', '.orrRrryYyrRRro', '.orrrrrryrrRrro', '..orrRrrrrrrro', '...oorrrrrroo', '.....oooooo'], {'o': (28, 20, 24), 'r': (84, 66, 66), 'R': (124, 100, 94), 'y': (214, 82, 30), 'Y': (255, 170, 60), 'w': (255, 246, 206)}),
 eternal_seed=(['', '........gg', '..gg...gGg', '.gGGg.gGg', '..gGGgGg', '...ggGg', '....oooooo', '...oyYYYyyo', '..oyYwwYYyyo', '..oYwwYYYyyo', '..oYwYYYYyyo', '..oyYYYYyybo', '..obyYYyybbo', '...obyyybbo', '....oobboo', '......oo'], {'o': (48, 32, 16), 'y': (190, 140, 52), 'Y': (246, 206, 96), 'w': (255, 250, 214), 'b': (126, 84, 34), 'g': (40, 122, 44), 'G': (130, 226, 92)}),
 drifter_compass=(['.......oo', '......oGGo', '....ooGooGoo', '...oGGGGGGGGo', '..oGnnnncnnnGo', '.oGnnnnncnnnnGo', '.oGnnnncCcnnnGo', 'oGnnnnncCcnnnnGo', 'oGnccccwwwwccnGo', '.oGnnnnrRrnnnGo', '.oGnnnnrRrnnnGo', '.oGnnnnnrnnnnGo', '..oGnnnnrnnnGo', '...oGGGGGGGGo', '....oooooooo'], {'o': (52, 32, 14), 'G': (222, 176, 82), 'n': (22, 34, 78), 'c': (70, 170, 226), 'C': (200, 246, 255), 'w': (255, 255, 255), 'r': (170, 34, 40), 'R': (255, 104, 88)}),
 undying_ember=(['.......r', '......rr..r', '..r...rRr.r', '..rr.rRRrrr', '...rrRYRRRr', '..rRRYYYYRRr', '..rRYYwwYYRr', '.rRRYwwwwYRRr', '.rRYYwwwwYYRr', '.rRYwwwwwwYRr', '.rRYYwwwwYYRr', 'oorRRYYYYRRroo', 'okkorrrrrrokko', '.okkkkkkkkkko', '..oooooooooo'], {'o': (18, 14, 22), 'k': (62, 54, 66), 'r': (176, 38, 16), 'R': (246, 108, 26), 'Y': (255, 200, 70), 'w': (255, 252, 226)}),
 rift_shard=(['', '..........pp', '.........pPp', '........pPwp', '...p...pPwPp', '..pPp.pPwwp', '..pPp.pPwPp', '..pwPppwwPp', '...pwPPwkPp', '...pPwwkkPp', '....pPwkwPp', '....pPwwPp', '.....pPwPp', '.....pPPp', '......pp'], {'p': (74, 26, 140), 'P': (176, 92, 255), 'w': (244, 222, 255), 'k': (12, 2, 28)}),
 first_spark=(['.......y', '.......y', '.......Y', '...b...Y...b', '....c..Y..c', '.....cYwYc', '......wwww', 'yyYYYwwwwwYYYyy', '......wwww', '.....cYwYc', '....c..Y..c', '...b...Y...b', '.......Y', '.......y', '.......y'], {'y': (255, 170, 60), 'Y': (255, 226, 130), 'w': (255, 255, 250), 'c': (120, 216, 255), 'b': (54, 96, 220)}),
 captured_horizon=(['...oooooooooo', '..oGGGGGGGGGGo', '..oooooooooooo', '...g........g', '...g..pppp..g', '...g.pkkkkp.g', '.yyYpkkkkkkpYyy', 'yYwwwwwwwwwwwwYy', '.yyYpkkkkkkpYyy', '...g.pkkkkp.g', '...g..pppp..g', '...g........g', '..oooooooooooo', '..oGGGGGGGGGGo', '...oooooooooo'], {'o': (52, 32, 14), 'G': (222, 176, 82), 'g': (150, 150, 196), 'p': (186, 104, 255), 'k': (4, 0, 10), 'y': (255, 128, 50), 'Y': (255, 206, 110), 'w': (255, 250, 236)}),
 folded_space=(['', '..oooooooooooo', '..oGGGGGGGGGGo', '...oooooooooo', '.....bbbbbb', '...bbcCCCCcbb', '..bcCpPPPPpCcb', '.bcCpPwwwwPpCcb', '..bcCpPPPPpCcb', '...bbcCCCCcbb', '.....bbbbbb', '...oooooooooo', '..oGGGGGGGGGGo', '..oooooooooooo'], {'o': (52, 32, 14), 'G': (222, 176, 82), 'b': (28, 22, 88), 'c': (54, 110, 226), 'C': (120, 216, 255), 'p': (110, 44, 200), 'P': (200, 130, 255), 'w': (255, 250, 255)}))
for n, (rows_, pal) in RELICS.items(): item(n, rows_, pal)
# the cosmic gear
PAL = {'o': (12, 6, 24), 'd': (44, 24, 78), 'v': (84, 48, 142), 'p': (186, 104, 255), 'w': (250, 226, 255), 'g': (150, 112, 48), 'G': (236, 192, 82), 'y': (255, 236, 160), 'c': (90, 228, 255)}
item('starfall_blade', ['.............ooo', '............opwo', '...........opwpo', '..........opwvo', '.........opwvo', '........opwvo', '.......opwvo', '..oo..opwvo', '..oGoopwvo', '...oGywvo', '...ooGyo', '..odoGGGo', '.ogdo.oGGo', 'oGgo...ooo', 'ocGo', '.oo'], PAL)
item('worldbreaker', ['...ooooooo', '..oGpppppGoo', '..oGvvvvvvGGo', '...oooooGvvGgo', '........ogGvpGo', '.......odgoGvpo', '......odgo.oGpo', '.....odgo..oGpo', '....odgo...oGpo', '...odgo....oGpo', '..odgo......oGo', '.odgo.......oo', 'oGgo', 'ocGo', '.oo'], PAL)
item('cosmic_helmet', ['', '', '...oooooooooo', '..oGGGGccGGGGo', '..ovvvvGGvvvvo', '.oGvpvvvvvvpvGo', '.oGvvvvvvvvvvGo', '.oGvoooooooovGo', '.oGvo......ovGo', '.oGvo......ovGo', '.oGdo......odGo', '..ooo......ooo'], PAL)
item('cosmic_chestplate', ['', '.oooo......oooo', 'oGGGGo....oGGGGo', 'oGvvvGooooGvvvGo', 'oGvpvvGGGGvvpvGo', 'oGvvvvvccvvvvvGo', '.oovvvpccpvvvoo', '...oGvvppvvGo', '...oGvvvvvvGo', '...oGvpvvpvGo', '...oGvvvvvvGo', '...oGdvvvvdGo', '...oGGGGGGGGo', '....oooooooo'], PAL)
item('cosmic_leggings', ['', '...oooooooooo', '..oGGGGccGGGGo', '..oGvvvvvvvvGo', '..oGvpvvvvpvGo', '..oGvvvoovvvGo', '..oGvvo..ovvGo', '..oGvvo..ovvGo', '..oGpvo..ovpGo', '..oGvvo..ovvGo', '..oGvvo..ovvGo', '..oGdvo..ovdGo', '..oGGGo..oGGGo', '...ooo....ooo'], PAL)
item('cosmic_boots', ['', '', '', '..oooo....oooo', '..oGGo....oGGo', '..ovvo....ovvo', '..ovpo....opvo', '..ovvo....ovvo', '..ovvo....ovvo', '.oGvvo....ovvGo', 'oGGvvo....ovvGGo', 'ocGGGo....oGGGco', '.oooo......oooo'], PAL)
for n in ('starfall_blade', 'worldbreaker'): p = A + f'models/item/{n}.json'; o = json.load(open(p)); o['parent'] = 'item/handheld'; js(p, o)
def worn(name, parts):                                                       # each part: x, y, width, height, depth of a box on the 64x32 skin, and the rows of it that are armoured
    a = np.zeros((32, 64, 4)); r = np.random.RandomState(5)
    def face(x, y, w, h, y0, y1, seed):
        for j in range(max(0, y0), min(h, y1)):
            for i in range(w):
                c = np.array((52, 30, 92)) + r.randint(-9, 10)
                if i in (0, w - 1) or j in (y0, y1 - 1): c = np.array((206, 160, 76)) * (1.1 if j == y0 else .85)
                elif (i * 2 + seed) % w == j % w or j == (y0 + y1) // 2 and abs(i - w / 2 + .5) < 1.6: c = np.array((198, 116, 255))
                a[y + j, x + i] = (*np.clip(c, 0, 255), 255)
    for x, y, w, h, d, y0, y1 in parts:
        for k, (fx, fw) in enumerate(((x, d), (x + d, w), (x + d + w, d), (x + 2 * d + w, w))): face(fx, y + d, fw, h, y0, y1, k)
        if y0 == 0: face(x + d, y, w, d, 0, d, 1)
        if y1 >= h: face(x + d + w, y, w, d, 0, d, 2)
    save(A + f'textures/models/armor/{name}.png', a)
worn('cosmic_layer_1', [(0, 0, 8, 8, 8, 0, 6), (16, 16, 8, 12, 4, 0, 12), (40, 16, 4, 12, 4, 0, 7), (0, 16, 4, 12, 4, 7, 12)]); worn('cosmic_layer_2', [(16, 16, 8, 12, 4, 8, 12), (0, 16, 4, 12, 4, 0, 9)])
p = A + 'textures/models/armor/cosmic_layer_1.png'; a = np.array(Image.open(p)); a[11:14, 9:15] = 0; Image.fromarray(a).save(p)       # open at the face

a = np.array(Image.open(A + 'textures/models/armor/cosmic_layer_1.png')) * 0                  # the Voidwalker's Crown is drawn in space (CrownLayer); nothing on the flat layer
save(A + 'textures/models/armor/voidwalker_crown.png', a)

# ---- models
FULL = {'block_light': 15, 'sky_light': 15}
def tx(n): return n if ':' in n else f'{ID}:block/{n}'
class Model:
    def __init__(s, particle, rt='minecraft:cutout'): s.o = {'parent': 'minecraft:block/block', 'render_type': rt, 'textures': {'particle': tx(particle)}, 'elements': []}
    def ref(s, n): k = n.split('/')[-1].replace(':', '_'); s.o['textures'][k] = tx(n); return '#' + k
    def raw(s, f, t, faces, glow=False, rot=None, fit=False, cull=False, shade=True):
        x0, y0, z0 = f; x1, y1, z1 = t; c = lambda v: max(0, min(16, round(v, 2)))
        uv = {'up': [c(x0), c(z0), c(x1), c(z1)], 'down': [c(x0), c(z0), c(x1), c(z1)], 'south': [c(x0), c(16 - y1), c(x1), c(16 - y0)], 'north': [c(16 - x1), c(16 - y1), c(16 - x0), c(16 - y0)],
              'east': [c(16 - z1), c(16 - y1), c(16 - z0), c(16 - y0)], 'west': [c(z0), c(16 - y1), c(z1), c(16 - y0)]}
        e = {'from': [round(v, 3) for v in f], 'to': [round(v, 3) for v in t], 'faces': {k: {'texture': s.ref(n), 'uv': [0, 0, 16, 16] if fit else uv[k], **({'cullface': k} if cull else {})} for k, n in faces.items()}}
        if glow: e['neoforge_data'] = FULL; e['shade'] = False
        if rot: e['rotation'] = {'origin': rot[0], 'axis': rot[1], 'angle': rot[2]}
        s.o['elements'].append(e)
    def box(s, x, y, z, w, h, d, side, top=None, front=None, fit=False, rot=None, cull=False):
        n = {'up': top or side, 'down': top or side, 'south': front or side, 'north': side, 'east': side, 'west': side}
        s.raw((x, y, z), (x + w, y + h, z + d), n, all('!' + v in GLOWS for v in n.values()), rot, fit, cull)
        g = {k: v + '_e' for k, v in n.items() if v in GLOWS}
        if g: q = .02; s.raw((x - q, y - q, z - q), (x + w + q, y + h + q, z + d + q), g, True, rot, fit, cull)
        return s
    def decal(s, i, face, x, y, size, off=0, t=1):
        q = 16.05 + off
        s.raw(*(((x, y, q), (x + size, y + size, q)) if face == 'south' else ((q, y, x), (q, y + size, x + size))), {face: i if isinstance(i, str) else f'rune{i % 6}' if t == 1 else f'rune{t}_{i % 6}'}, True, None, True)
    def done(s, name): js(A + f'models/block/{name}.json', s.o); js(A + f'models/item/{name}.json', {'parent': f'{ID}:block/{name}'})
def cube(name, side, top=None, front=None, rt='minecraft:cutout'): Model(side, rt).box(0, 0, 0, 16, 16, 16, side, top, front, cull=True).done(name)
def state(name, facing=False):
    if facing:                                                                # the inventory shows a block's north and east; ours have their front to the south
        p = A + f'models/item/{name}.json'; o = json.load(open(p)); o['display'] = {'gui': {'rotation': [30, 45, 0], 'scale': [.625] * 3}}; js(p, o)
    js(A + f'blockstates/{name}.json', {'variants': {f'facing={f}': {'model': f'{ID}:block/{name}', **({'y': y} if y else {})} for f, y in (('south', 0), ('west', 90), ('north', 180), ('east', 270))} if facing else {'': {'model': f'{ID}:block/{name}'}}})
def base(m, t=1): m.box(0, 0, 0, 16, 3, 16, tn('dark', t), tn('plate', t)).box(0, 3, 0, 16, 1, 16, tn('trim', t))
def posts(m, y, h, w=1.6, t=1):
    for x in (.1, 15.9 - w):
        for z in (.1, 15.9 - w): m.box(x, y, z, w, h, w, tn('trim', t))
def pipe(m, pts, w):
    for p, q in zip(pts, pts[1:]): lo = [min(i, j) - w / 2 for i, j in zip(p, q)]; m.box(*lo, *[abs(i - j) + w for i, j in zip(p, q)], 'pipe')
    for p in pts: m.box(*[v - w * .7 for v in p], *[w * 1.4] * 3, 'trim')

for n, *t in (('copper_frame', 'frame'), ('copper_casing', 'case', 'plate'), ('copper_lamp', 'lamp', 'plate'), ('copper_vent', 'vent', 'case'), ('stardust_block', 'stardust_block')): cube(n, *t); state(n)
for h, t in (('rune_hatch', 1), ('stellar_hatch', 2), ('void_hatch', 3)):
    for n in PORT: cube(f'{h}_{n}', tn('hatch', t) + '_' + n); os.remove(A + f'models/item/{h}_{n}.json')
    js(A + f'blockstates/{h}.json', {'variants': {f'port={n}': {'model': f'{ID}:block/{h}_{n}'} for n in PORT}}); js(A + f'models/item/{h}.json', {'parent': f'{ID}:block/{h}_any'})
for p, t in (('stellar', 2), ('void', 3)):
    for n, *x in ((f'{p}_frame', 'frame'), (f'{p}_casing', 'case', 'plate'), (f'{p}_lamp', 'lamp', 'plate'), (f'{p}_vent', 'vent', 'case')): cube(n, *[tn(i, t) for i in x]); state(n)
    Model(tn('coil', t)).box(4, 0, 4, 8, 16, 8, tn('coil', t), tn('trim', t)).done(f'{p}_pillar'); state(f'{p}_pillar')
cube('star_glass', 'glass2', rt='minecraft:translucent'); state('star_glass')
for n, t in (('salvage_beacon', 2), ('star_foundry', 2), ('rift_extractor', 3), ('star_forge', 3), ('hollow_reactor', 3), ('singularity_press', 3)): cube(n, tn('case', t), tn('plate', t), tn('ctrl', t)); state(n, True)
cube('dome_glass', 'glass', rt='minecraft:translucent'); state('dome_glass')
for n in ('meteor_drill', 'biodome'): cube(n, 'case', 'plate', 'ctrl'); state(n, True)
Model('coil').box(4, 0, 4, 8, 16, 8, 'coil', 'trim').done('copper_pillar'); state('copper_pillar')
for name, c in (('sun_crystal', 'crys'), ('sky_crystal', 'crys2'), ('void_crystal', 'crys3')):
  m = Model(c)
  for x, z, h, w, ax, an in ((8, 8, 13, 3.2, 'y', 45), (5.4, 8, 8.5, 2.6, 'z', 22.5), (10.6, 8, 9.5, 2.6, 'z', -22.5), (8, 5.4, 7.5, 2.4, 'x', -22.5), (8, 10.6, 8, 2.4, 'x', 22.5)):
    m.box(x - w / 2, 0, z - w / 2, w, h, w, c, rot=([x, 0, z], ax, an)); q = w * .55; m.box(x - q / 2, h, z - q / 2, q, 1.6, q, c, rot=([x, 0, z], ax, an))
  m.done(name); state(name)

DRILL = ['FNF C.C FCF', 'P_P _._ P_P', 'P_P _._ P_P', 'FLF LCL FLF', '___ _V_ ___', '___ _X_ ___']; WALL = 'PGGGP G___G G___G G___G PGGGP'
DOME = ['FCNCF CSSSC LSSSL CSSSC FCLCF', WALL, WALL, 'X___X _GGG_ _GGG_ _GGG_ X___X', '_____ _____ __L__ _____ _____']
rows = lambda sh: [l.replace('_', ' ').split(' ') if '_' not in l else [r.replace('_', ' ') for r in l.split(' ')] for l in sh]
mini('meteor_drill', rows(DRILL), 16 / 6, .78, 'minecraft:cutout'); mini('biodome', rows(DOME), 16 / 5, .66, 'minecraft:translucent')

m = Model('case'); base(m); m.box(2, 4, 2, 12, 4, 12, 'case'); m.raw((2, 4, 14.02), (14, 8, 14.02), {'south': 'ctrl'}, fit=True); m.raw((2, 4, 14.04), (14, 8, 14.04), {'south': 'ctrl_e'}, True, fit=True)
posts(m, 4, 11); m.box(1, 11, 1, 14, 2, 14, 'coil', 'dark').box(3, 12.4, 3, 10, 1, 10, 'rock').box(5, 8, 5, 6, 3, 6, 'dark'); pipe(m, [(14.8, 5, 5), (14.8, 9.5, 5), (14.8, 9.5, 11), (14.8, 5, 11)], 1.2)
for i in range(4): m.decal(i, 'south', 2 + i * 3.2, .2, 2.6); m.decal(i + 2, 'east', 2 + i * 3.2, .2, 2.6)
m.done('star_sieve'); state('star_sieve', True)

m = Model('case'); base(m); m.box(1, 4, 1, 14, 8, 14, 'vent', 'case', 'case').box(4, 5, 14.6, 8, 5, 1, 'trim').box(5, 6, 15, 6, 3, .8, 'molten').box(3, 12, 3, 10, 1, 10, 'trim').box(4, 13, 4, 8, 1.2, 8, 'dark')
for x0, z0, x1, z1, o, ax, an in ((.6, 4, 4, 12, [4, 13, 8], 'z', -22.5), (12, 4, 15.4, 12, [12, 13, 8], 'z', 22.5), (4, .6, 12, 4, [8, 13, 4], 'x', 22.5), (4, 12, 12, 15.4, [8, 13, 12], 'x', -22.5)):
    m.box(x0, 13, z0, x1 - x0, .7, z1 - z0, 'trim', 'solar', fit=True, rot=(o, ax, an))
for i in range(3): m.decal(i + 3, 'south', 2 + i * 4.4, .1, 2.7); m.decal(i, 'east', 2 + i * 4.4, .1, 2.7)
m.decal('gauge', 'south', 1.4, 6.6, 2.4, -1); m.decal(1, 'south', 12.3, 6.6, 2.4, -1)
m.done('solar_kiln'); state('solar_kiln', True)

# ---- the mid and late machines; their moving parts are in MachineRenderer
def feet(m, t, n, first=0):                                                      # runes along the base
    for i in range(n): m.decal(i + first, 'south', 2 + i * (4.4 if n == 3 else 3.2), .1, 2.7, t=t); m.decal(i + first + 2, 'east', 2 + i * (4.4 if n == 3 else 3.2), .1, 2.7, t=t)
m = Model('case2'); base(m, 2); m.box(2, 4, 2, 12, 10, 12, 'pane2', fit=True).box(5.4, 4, 5.4, 5.2, .5, 5.2, 'trim2'); posts(m, 4, 10, t=2)
m.box(0, 13.6, 0, 16, 1.6, 16, 'case2', 'port2').box(6, 15.2, 6, 4, .8, 4, 'trim2'); feet(m, 2, 3); m.decal('gauge', 'south', 6.2, .1, 3.2, .3); m.done('star_cell'); state('star_cell', True)
m = Model('case2'); base(m, 2); m.box(1, 4, 1, 14, 3, 14, 'case2', 'plate2', 'vent2'); posts(m, 7, 6, t=2); m.box(2, 7, 2, 12, 6, 12, 'pane2', fit=True).box(0, 13, 0, 16, 2, 16, 'case2', 'port2').box(5, 4.4, 14.6, 6, 2.2, 1, 'glow2')
for i in range(4): m.decal(i, 'south', 1.2 + i * 3.6, 13.1, 1.8, t=2); m.decal(i + 1, 'east', 1.2 + i * 3.6, 13.1, 1.8, t=2)
for z in (4, 11): pipe(m, [(15.3, 5, z), (15.3, 11.5, z)], 1.1)
m.decal('gauge', 'south', 1.4, 4.2, 2.6, -.9); feet(m, 2, 3, 1); m.done('alloy_fuser'); state('alloy_fuser', True)
m = Model('case3'); base(m, 3); m.box(3, 4, 3, 10, 2, 10, 'case3', 'plate3')
for x in (0, 13):
    for z in (0, 13): m.box(x, 4, z, 3, 8, 3, 'coil3', 'trim3').box(x + .5, 12, z + .5, 2, 2, 2, 'glow3')
feet(m, 3, 3); m.done('void_collector'); state('void_collector', True)
m = Model('case3'); base(m, 3); m.box(4, 4, 4, 8, .6, 8, 'trim3', 'glow3'); posts(m, 4, 8, 2, t=3)                      # the soul in its middle is drawn by MachineRenderer
m.box(0, 12, 0, 16, 1.6, 16, 'case3', 'plate3').box(3, 13.6, 3, 10, 1.4, 10, 'trim3').box(6, 15, 6, 4, 1, 4, 'glow3')
for i in range(4): m.decal(i, 'south', 1.2 + i * 3.6, 11.9, 1.8, t=3); m.decal(i + 1, 'east', 1.2 + i * 3.6, 11.9, 1.8, t=3)
feet(m, 3, 3, 2); m.done('soul_lantern'); state('soul_lantern', True)

G2 = ' ..... '
def cage(c, mid): e = c + '     ' + c; return [e, G2, G2, mid, G2, G2, e]
SALVAGE = [['FNF', 'LCL', 'FLF'], ['X  ', ' P ', '  X'], ['   ', ' P ', '   '], ['   ', ' P ', '   '], ['   ', ' L ', '   ']]
FOUNDRY = [['FCNCF', 'CVCVC', 'CCVCC', 'CVCVC', 'FCCCF'], ['FCGCF', 'C...C', 'G...G', 'C...C', 'FCGCF'], ['F   F', ' ... ', ' ... ', ' ... ', 'F   F'], ['V   V', '     ', '     ', '     ', 'V   V'], ['     ', '     ', '     ', '     ', 'V    ']]
RIFT = [['CLNLC', 'FCCCF', 'FCCCF'], ['X   X', 'P...P', '     '], ['     ', 'P...P', '     '], ['     ', 'L...L', '     '], ['     '] * 3, ['     '] * 3]
FORGE = [['FCNCF', 'CLCLC', 'LCLCL', 'CLCLC', 'FCLCF'], ['P   P', ' KKK ', ' KKK ', ' KKK ', 'P   P'], ['P   P', '     ', '     ', '     ', 'P   P'], ['X   X', '     ', '     ', '     ', 'X   X'], ['     '] * 5]
REACTOR = [['FCCNCCF', 'CKKKKKC', 'LKVKVKL', 'CKKKKKC', 'LKVKVKL', 'CKKKKKC', 'FCLCLCF'], cage('K', ' ..P.. '), cage('K', G2), cage('W', G2), cage('K', G2), cage('K', G2), ['FCLCLCF', 'C     C', 'L     L', 'C     C', 'L     L', 'C     C', 'FCLCLCF']]
PEN = ['P     P', *[G2] * 5, 'P     P']
PRESS = [['FCLNLCF', 'CKKKKKC', 'LKVWVKL', 'CKWKWKC', 'LKVWVKL', 'CKKKKKC', 'FCLCLCF'], ['P     P', G2, ' .KKK. ', ' .KVK. ', ' .KKK. ', G2, 'P     P'], PEN, PEN, PEN, ['F     F', ' K   K ', '  KWK  ', '  WFW  ', '  KWK  ', ' K   K ', 'F     F'], ['X     X', *['       '] * 5, 'X     X']]
# the renderer's parts, roughly: x from the middle, y, z from the back, in blocks
ring = [(16 / 8 * math.cos(a) - .22, 3.3 + 2 * math.sin(a) - .22, 1.1, .44, .44, .8, 'trim3' if i % 4 == 0 else 'case3') for i in range(16) for a in [i / 16 * math.tau]]
mini('salvage_beacon', SALVAGE, 16 / 5, .92, 'minecraft:cutout', 2, [(-.55, 2.1, .95, 1.1, .3, 1.1, 'trim2')] + [(1.35 * math.cos(a) - .15, 2.9, 1.5 + 1.35 * math.sin(a) - .15, .3, .22, .3, 'glow2' if i % 4 == 0 else 'trim2') for i in range(16) for a in [i / 16 * math.tau]] + [(-.2, 5.1, 1.3, .4, .5, .4, 'glow2')])
mini('star_foundry', FOUNDRY, 16 / 5, .68, 'minecraft:translucent', 2, [(-1.5, 1, 1, 3, .95, 3, 'molten'), (-.6, 2.4, 1.9, 1.2, 1.2, 1.2, 'star_')])
mini('rift_extractor', RIFT, 16 / 6, .82, 'minecraft:cutout', 3, ring + [(-1.4, 1.9, 1.45, 2.8, 2.8, .1, 'portal_'), (-1.75, 2.5, 1.46, 3.5, 1.6, .08, 'portal_'), (-.8, 1.55, 1.46, 1.6, 3.5, .08, 'portal_')])
mini('star_forge', FORGE, 16 / 5, .68, 'minecraft:cutout', 3, [(-1.5, 2, 1, 3, .16, 3, 'grid_'), (-.45, 3, 2.05, .9, .9, .9, 'star_')])
mini('hollow_reactor', REACTOR, 16 / 7, .66, 'minecraft:cutout', 3, [(-1, 2.5, 2.5, 2, 2, 2, 'void_'), (-1.9, 3.42, 1.6, 3.8, .16, 3.8, 'glow3')])
mini('singularity_press', PRESS, 16 / 7, .66, 'minecraft:cutout', 3, [(-1.4, 4, 2.1, 2.8, .4, 2.8, 'trim3'), (-.4, 4.4, 3.1, .8, .6, .8, 'steel_'), (-.6, 2.3, 2.9, 1.2, 1.2, 1.2, 'void_'), (-1.3, 2.82, 2.2, 2.6, .14, 2.6, 'glow3')])

UNDER = {'cobblestone': 'minecraft:block/cobblestone', 'iron': 'minecraft:block/iron_block', 'copper': 'minecraft:block/copper_block', 'gold': 'minecraft:block/gold_block', 'stardust': 'stardust_block'}
for mat, u in UNDER.items():
    for t in range(1, 5):
        n = f'compressed_{mat}_{t}'; m = Model(u); f = lambda k: {s: k for s in ('up', 'down', 'north', 'south', 'east', 'west')}
        m.raw((0, 0, 0), (16, 16, 16), f(u), cull=True); m.o['render_type'] = 'minecraft:translucent'
        m.raw((0, 0, 0), (16, 16, 16), f(f'compressed_{t}'), cull=True); m.raw((0, 0, 0), (16, 16, 16), f(f'compressed_{t}_e'), True, cull=True); m.done(n); state(n)

shutil.rmtree(D + 'recipe/pressing', True)
if os.path.exists(D + 'recipe/forging/cosmic_singularity.json'): os.remove(D + 'recipe/forging/cosmic_singularity.json')

# ---- names
TIER = ['', 'Double ', 'Triple ', 'Quadruple ']
# the four blocks without end: a frame of the last stage, open in the middle, where WonderRenderer draws what moves. In the inventory they show their moving picture
def wonder_block(n, build):
    m = Model(tn('case', 3)); build(m); q = A + f'models/item/{n}.json'; keep = json.load(open(q)); m.done(n); js(q, keep); state(n)
def b_cell(m): base(m, 3); posts(m, 4, 9, 2.4, 3); m.box(0, 13, 0, 16, 1, 16, tn('trim', 3)).box(1, 14, 1, 14, 2, 14, tn('plate', 3))
def b_drum(m): m.box(1, 0, 1, 14, 2, 14, tn('dark', 3), tn('plate', 3)).box(.5, 2, .5, 15, 1, 15, tn('trim', 3)); [m.box(x, 3, z, 1.4, 11, 1.4, tn('trim', 3)) for x in (1, 13.6) for z in (1, 13.6)]; m.box(.5, 14, .5, 15, 1.2, 1.6, tn('trim', 3)).box(.5, 14, 13.9, 15, 1.2, 1.6, tn('trim', 3)).box(.5, 14, 2.1, 1.6, 1.2, 11.8, tn('trim', 3)).box(13.9, 14, 2.1, 1.6, 1.2, 11.8, tn('trim', 3))
def b_crate(m): m.box(0, 0, 0, 16, 9, 16, tn('case', 3), tn('plate', 3)); [m.box(x, 0, z, 2, 11, 2, tn('trim', 3)) for x in (-.1, 14.1) for z in (-.1, 14.1)]; m.box(2, 9, 2, 12, 1, 12, tn('trim', 3), tn('dark', 3))
def b_rune(m): m.box(1, 0, 1, 14, 2, 14, tn('dark', 3), tn('plate', 3)).box(3, 2, 3, 10, 1, 10, tn('trim', 3)).box(5, 3, 5, 6, 2, 6, tn('case', 3))
for n, b in (('endless_cell', b_cell), ('endless_drum', b_drum), ('boundless_crate', b_crate), ('timeless_rune', b_rune)): wonder_block(n, b)

L = {'itemGroup.starwrought': 'Starwrought'}
for k, v in dict(copper_frame='Copper Rune Frame', copper_casing='Copper Casing', copper_lamp='Copper Lamp Casing', copper_vent='Copper Vent', copper_pillar='Copper Coil Pillar', dome_glass='Dome Glass', sun_crystal='Sun Crystal', rune_hatch='Rune Hatch',
                 star_sieve='Star Sieve', solar_kiln='Solar Kiln', meteor_drill='Meteor Drill', biodome='Biodome', stardust_block='Block of Stardust').items(): L[f'block.{ID}.{k}'] = v
for mat in UNDER:
    for t in range(1, 5): L[f'block.{ID}.compressed_{mat}_{t}'] = f'{TIER[t - 1]}Compressed {mat.capitalize()}'
for k, v in dict(stardust='Stardust', star_alloy='Star Alloy Ingot', speed_rune='Speed Rune', thrift_rune='Thrift Rune', fortune_rune='Fortune Rune', machine_guide='Starwrought Guide').items(): L[f'item.{ID}.{k}'] = v
for p, w in (('stellar', 'Stellar'), ('void', 'Void')):
    for k, v in dict(frame='Rune Frame', casing='Casing', lamp='Lamp Casing', vent='Vent', pillar='Coil Pillar', hatch='Rune Hatch').items(): L[f'block.{ID}.{p}_{k}'] = f'{w} {v}'
for k, v in dict(star_glass='Star Glass', sky_crystal='Sky Crystal', void_crystal='Void Crystal', star_cell='Star Cell', alloy_fuser='Alloy Fuser', salvage_beacon='Salvage Beacon', star_foundry='Star Foundry',
                 void_collector='Void Collector', singularity_press='Singularity Press', soul_lantern='Soul Lantern', rift_extractor='Rift Extractor', star_forge='Star Forge', hollow_reactor='Hollow Reactor').items(): L[f'block.{ID}.{k}'] = v
for k, v in dict(stellar_alloy='Stellar Alloy Ingot', rune_circuit='Rune Circuit', star_core='Star Core', void_matter='Void Matter', void_alloy='Void Alloy Ingot', unmade_heart='Heart of the Unmade', devourer_fang='Fang of the Devourer', echo_mirror='Broken Mirror of the Echo', rift_essence='Rift Essence',
                 cosmic_singularity='Cosmic Singularity', starfall_blade='Starfall Blade', worldbreaker='Worldbreaker', cosmic_helmet='Cosmic Helmet', cosmic_chestplate='Cosmic Chestplate', cosmic_leggings='Cosmic Leggings', cosmic_boots='Cosmic Boots').items(): L[f'item.{ID}.{k}'] = v
for k in SING: L[f'item.{ID}.{k}_singularity'] = f'{k.capitalize()} Singularity'
for k in KINDS:
    L[f'{ID}.kind.{k}'] = k.capitalize()
    for st in range(6): L[f'item.{ID}.{kind(k, st)}'] = f'{k.capitalize()} Singularity' + (f' {st}x' if st else '')
L.update({f'item.{ID}.black_hole_singularity': 'Black Hole', f'item.{ID}.black_hole_singularity_1': 'Black Hole 1x', f'item.{ID}.cosmic_black_hole': 'Cosmic Black Hole', f'item.{ID}.cosmic_black_hole.tip': 'The hardest thing there is to make. A whole one becomes one thing without end', f'item.{ID}.soul': 'Soul'})
for k, (n, m) in dict(fallen_core=('Fallen Core', 'Meteor Drill'), eternal_seed=('Eternal Seed', 'Biodome'), drifter_compass=("Drifter's Compass", 'Salvage Beacon'), undying_ember=('Undying Ember', 'Star Foundry'), rift_shard=('Rift Shard', 'Rift Extractor'), first_spark=('First Spark', 'Star Forge'), captured_horizon=('Captured Horizon', 'Hollow Reactor'), folded_space=('Folded Space', 'Singularity Press')).items():
    L[f'item.{ID}.{k}'] = n; L[f'item.{ID}.{k}.tip'] = f'A {m} makes one after working for a very long time'
L.update({f'{ID}.singularity.old': 'From before. It still works, but no more can be made.', f'{ID}.singularity.holds': 'Holds %s points, mostly %s', f'{ID}.singularity.next': '%s of these in a Singularity Press make the next step',
    f'{ID}.worth': 'Press: %s %s', f'{ID}.worth.all': 'The whole stack: %s', f'{ID}.worth.none': 'Press: does not take this', f'{ID}.step': 'Makes: %s', f'{ID}.step.plain': 'plain', f'{ID}.step.tip': 'Which step to make. Right-click to go back.', f'{ID}.step.needs': 'Takes %s points',
    f'{ID}.feed.on': 'Presses power', f'{ID}.feed.off': 'Keeps power', f'{ID}.feed.tip': 'Whether its power is pressed into Light', f'{ID}.tank': '%s of %s buckets', f'{ID}.tank.empty': 'No liquid. Use a bucket on the controller, or a pipe on a hatch.',
    f'{ID}.mix': 'The kind with 51% of the points decides', f'{ID}.mix.points': '%s points inside', f'{ID}.mix.waits': 'Pressing the last thing for another %s', f'{ID}.caught': '%s souls caught', f'{ID}.relic_next': 'Next %s: %s',
    f'{ID}.status.mixed': 'Too mixed', f'tag.item.{ID}.never_pressed': 'Too precious to press', f'tag.item.{ID}.black_holes': 'Black Holes', f'tag.item.{ID}.kinds': 'Singularities of the five kinds', f'tag.item.{ID}.living': 'Counts as Living', f'tag.item.{ID}.rift_bosses': 'Relics of the Rift bosses', f'{ID}.status.press_idle': 'Waiting for more', f'{ID}.status.lantern_idle': 'Listening', f'{ID}.status.lantern_working': 'Caught a soul', f'{ID}.status.lantern_full': 'Full of souls',
    f'{ID}.jei.relics': 'Relics of the big machines', f'{ID}.jei.relic': 'One for every %s minutes of work', f'{ID}.jei.press.step': '5 of the step before', f'{ID}.jei.press.matter': 'Any block or item. 51% decides.', f'{ID}.jei.press.tidal': 'Any liquid. 51% decides.',
    f'{ID}.jei.press.light': 'Spent fuel, or power: %s FE a point', f'{ID}.jei.press.living': 'Anything that grows. 51% decides.', f'{ID}.jei.press.soul': 'Caught by a Soul Lantern'})
L.update({f'block.{ID}.endless_cell': 'Endless Cell', f'block.{ID}.endless_drum': 'Endless Drum', f'block.{ID}.boundless_crate': 'Boundless Crate', f'block.{ID}.timeless_rune': 'Timeless Rune', f'item.{ID}.perfect_singularity': 'Perfect Singularity', f'item.{ID}.voidwalker_crown': "Voidwalker's Crown", f'item.{ID}.the_unmaker': 'The Unmaker', f'item.{ID}.horizon_key': 'Horizon Key',
    f'item.{ID}.endless_cell.tip1': 'Power without end, for whatever touches it', f'item.{ID}.endless_cell.tip2': 'Use a battery or a tool on it to charge that', f'item.{ID}.endless_drum.tip1': 'Show it a liquid once: it never runs dry again', f'item.{ID}.endless_drum.tip2': 'Fills buckets, pipes and whatever touches it',
    f'item.{ID}.boundless_crate.tip1': 'Show it an item once: 64 of it every second, for ever', f'item.{ID}.boundless_crate.tip2': 'Not the rarest things of all', f'item.{ID}.timeless_rune.tip1': 'Our machines within 8 blocks finish their work at once', f'item.{ID}.timeless_rune.tip2': 'Relics still take their time, and a press is ten times as fast',
    f'item.{ID}.perfect_singularity.tip1': 'Counts as a 5x in the Rift Forge, which gives it back', f'item.{ID}.perfect_singularity.tip2': 'Right-click to turn it to another kind', f'item.{ID}.voidwalker_crown.tip1': 'Nothing can hurt you', f'item.{ID}.voidwalker_crown.tip2': 'Fall into the void, and it carries you back', f'item.{ID}.voidwalker_crown.tip3': 'It sleeps in the Hollow Rift',
    f'item.{ID}.the_unmaker.tip1': 'Breaks anything in one hit, even bedrock', f'item.{ID}.the_unmaker.tip2': 'Not in land that others have claimed', f'item.{ID}.horizon_key.tip': 'Right-click: mark this place, or go to one you marked',
    f'{ID}.wonder.charged': 'Charged', f'{ID}.wonder.holds': 'Without end: %s', f'{ID}.wonder.cell': 'Power without end', f'{ID}.wonder.drum': 'Use a bucket or a tank on it to choose the liquid', f'{ID}.wonder.crate': 'Use an item on it to choose what it holds', f'{ID}.wonder.crate.wait': 'It gives 64 a second. A moment more', f'{ID}.wonder.crate.never': 'Even this crate can\'t hold that', f'{ID}.wonder.crate.plain': 'It only holds plain things, with nothing in or on them', f'{ID}.wonder.rune': 'Machines it hurries: %s, within %s blocks',
    f'{ID}.perfect.now': 'Now: %s', f'{ID}.crown.back': 'The void carries you back', f'{ID}.key.go': 'Go', f'{ID}.key.forget': 'Forget this place', f'{ID}.key.mark': 'Mark here', f'{ID}.key.name': 'Name this place', f'{ID}.key.none': 'No places yet', f'{ID}.key.full': 'It remembers no more than 12 places', f'{ID}.key.hollow': 'Nothing stays marked in the Hollow', f'{ID}.key.marked': 'Marked: %s', f'{ID}.key.gone': 'That world is gone', f'{ID}.key.there': '%s',
    f'tag.item.{ID}.never_copied': 'Too rare for a Boundless Crate',
    f'{ID}.guide.wonders': 'Things without end', f'{ID}.guide.wonders.1': 'The *Cosmic Black Hole* is the hardest thing there is to make. Each of these takes a whole one.\n\nIt needs all you have built: four relics of each big machine, four Black Holes 1x, a 5x of every kind, and rare parts from all over the pack.\n\nIn its middle sits a *Star of the Sereth*. Oru makes one when your weapon is awake.',
    f'{ID}.guide.wonders.2': '*Endless Cell:* power for whatever touches it.\n\n*Endless Drum:* use a full bucket or tank on it, and it holds that liquid for ever.\n\n*Boundless Crate:* use an item on it. It gives 64 a second, to you, to pipes and to what touches it. Sneak and right-click to empty it. It can\'t hold singularities, relics or other parts of the last recipes.',
    f'{ID}.guide.wonders.3': '*Timeless Rune:* machines of Starwrought and IronStar Industries within 8 blocks finish each job at once. Relics keep their time, and a Singularity Press works ten times as fast.\n\n*Perfect Singularity:* a 5x of any kind for the Rift Forge, which never uses it up. Right-click to turn it.',
    f'{ID}.guide.wonders.4': '*Voidwalker\'s Crown:* nothing hurts you, and the void carries you back. In the Hollow Rift it sleeps.\n\n*The Unmaker:* breaks anything in one hit, even bedrock.\n\n*Horizon Key:* marks up to 12 places and takes you to them, from any world.'})
L.update({f'item.{ID}.starfall_blade.tip1': 'Right-click: stars fall on every monster within 12 blocks', f'item.{ID}.worldbreaker.tip1': 'Pickaxe, axe, shovel and hoe in one', f'item.{ID}.worldbreaker.tip2': 'Breaks 3 by 3. Sneak to break one block.',
    f'item.{ID}.cosmic_helmet.tip1': 'See in the dark and breathe under water', f'item.{ID}.cosmic_chestplate.tip1': 'Fly, and 10 extra hearts', f'item.{ID}.cosmic_leggings.tip1': 'Run 35% faster and step up whole blocks', f'item.{ID}.cosmic_boots.tip1': 'No fall damage and higher jumps',
    f'{ID}.cosmic_set': 'All four: healing, no hunger, and no fire, poison or wither', f'{ID}.stored': 'Holds %s FE', f'{ID}.holds': 'Holds %s for %s', f'{ID}.relic': 'You take the %s from what is left of it.',
    f'{ID}.cells': 'Joined cells: %s', f'{ID}.makes': '%s FE a tick', f'{ID}.clear': 'Shift-click: throw away what is inside', f'{ID}.status.cell_working': 'Holding power', f'{ID}.status.cell_idle': 'Empty', f'{ID}.status.reactor_full': 'Full of power', f'{ID}.status.reactor_idle': 'Waiting for matter', f'{ID}.status.forge_idle': 'Waiting for a pattern',
    f'block.{ID}.star_cell.input': 'Charges a tool or battery put in here', f'block.{ID}.alloy_fuser.input': 'What to melt together. One slot for each kind.', f'block.{ID}.salvage_beacon.input': 'Filter: only items like the ones here are collected. Empty collects everything.',
    f'block.{ID}.star_foundry.input': 'Anything a furnace or an Alloy Fuser takes', f'block.{ID}.singularity_press.input': 'Anything that stacks. Point at an item to see what it counts for.', f'block.{ID}.rift_extractor.input': 'Relics of the Rift bosses, or a Nether Star',
    f'block.{ID}.star_forge.input': 'The pattern. Pipes only add to places that already hold something.', f'block.{ID}.hollow_reactor.input': 'Matter to burn. It gets stronger the longer it runs without a break.',
    **{f'{ID}.port.{p}.cell': t for p, t in (('any', 'Power in and out'), ('input', 'Power in'), ('output', 'Pushes power out'), ('power', 'Power in'), ('off', 'Nothing passes'))},
    **{f'{ID}.port.{p}.reactor': t for p, t in (('any', 'Takes matter. Cables can take power out.'), ('input', 'Takes matter'), ('output', 'Pushes power and relics out'), ('power', 'Pushes power out'), ('off', 'Nothing passes'))},
    f'{ID}.jei.collecting': 'Void Collector', f'{ID}.jei.extracting': 'Rift Extractor', f'{ID}.jei.fusing': 'Fusing', f'{ID}.jei.pressing': 'Singularity Press', f'{ID}.jei.fueling': 'Hollow Reactor', f'{ID}.jei.forging': 'Star Forge',
    f'{ID}.jei.needs': 'Needs %s', f'{ID}.jei.worth': 'Counts for %s', f'{ID}.jei.power': '%s FE a tick', f'{ID}.jei.total': '%s FE in all', f'{ID}.guide.more': 'Scroll for more'})
L.update({f'item.{ID}.speed_rune.tip': 'Machines take 35% less time but use 60% more power', f'item.{ID}.thrift_rune.tip': 'Machines use 30% less power', f'item.{ID}.fortune_rune.tip': '25% chance to double each result. Not for the Solar Kiln.',
    f'block.{ID}.star_sieve.input': 'Cobblestone, gravel, sand and the like', f'block.{ID}.solar_kiln.input': 'Anything a furnace smelts. Each slot has its own result slot.', f'block.{ID}.meteor_drill.input': 'Focus: an ore here comes up 4 times as often. It is not used up.',
    f'block.{ID}.biodome.input': 'Seeds or saplings. They stay planted.', f'{ID}.runes': 'Rune slot: Speed, Thrift or Fortune', f'{ID}.runes_kiln': 'Rune slot: Speed or Thrift',
    f'{ID}.energy': 'Power: %s / %s FE', f'{ID}.cost': 'Uses %s FE a tick while working', f'{ID}.sun': 'Makes %s FE a tick by day, under open sky', f'{ID}.built': '%s is complete!', f'{ID}.missing': 'Still needed: %s', f'{ID}.blocked': '%s blocks are in the way (glowing cubes show places that must stay empty)',
    f'{ID}.build_hint': 'Sneak and right-click with an empty hand to place these from your inventory.', f'{ID}.status.working': 'Working', f'{ID}.status.slow': 'Working slowly: no power', f'{ID}.status.idle': 'Waiting for items', f'{ID}.status.full': 'Results are full', f'{ID}.status.no_power': 'Needs power', f'{ID}.status.not_built': 'Not finished building',
    f'{ID}.jei.sifting': 'Star Sieve', f'{ID}.jei.drilling': 'Meteor Drill', f'{ID}.jei.growing': 'Biodome', f'{ID}.jei.chance': 'Chance: %s', f'{ID}.jei.amount': 'Amount: %s to %s', f'{ID}.jei.where': 'In %s', f'{ID}.jei.kept': 'Seeds are kept', f'{ID}.jei.rolls': '%s rolls',
    f'{ID}.dim.the_nether': 'the Nether', f'{ID}.dim.the_end': 'the End', f'{ID}.dim.other': 'the Overworld and more',
    f'{ID}.sides': 'Sides', f'{ID}.sides.no_hatch': 'Swap a casing for a Rune Hatch to connect pipes and cables.', f'{ID}.side.is': '%s: %s', f'{ID}.side.front_of': 'Front of the %s', f'{ID}.port.set': 'Rune Hatch: %s',
    **{f'{ID}.side.{k}': k.capitalize() for k in ('front', 'back', 'left', 'right', 'top', 'bottom')},
    f'{ID}.port.any': 'Everything', f'{ID}.port.any.tip': 'Takes items and power. Pipes can take results out.', f'{ID}.port.input': 'Input', f'{ID}.port.input.tip': 'Takes items in', f'{ID}.port.output': 'Output', f'{ID}.port.output.tip': 'Pushes results into the block next to it',
    f'{ID}.port.power': 'Power', f'{ID}.port.power.tip': 'Takes power only', f'{ID}.port.off': 'Off', f'{ID}.port.off.tip': 'Nothing passes'})
G = {'start': ('Getting started', ['Every machine here runs on Stardust.\n\n1. Craft a Star Sieve. It needs no power to start.\n\n2. Feed it cobblestone, gravel or sand. It shakes out ores and Stardust.\n\n3. Craft Stardust with iron and copper into Star Alloy. Nearly everything else is made from it.\n\n4. Move on to the Solar Kiln, then the big machines.', 'This book follows the way ahead, in three parts.\n\nStarting out: Star Alloy and copper machines that find, smelt and grow things for you.\n\nMid game: the Alloy Fuser, Stellar Alloy, stored power, and big machines that sort and smelt in bulk.\n\nVery late game: Void Alloy, singularities, relics of the Rift bosses, the Star Forge and its cosmic gear.']),
 'star_sieve': ('Star Sieve', ['Turns cobblestone, deepslate, gravel, sand, netherrack and soul sand into ores and Stardust. Without power it runs four times slower. Compressed Cobblestone goes through faster than loose.']),
 'solar_kiln': ('Solar Kiln', ['Smelts four things at once, each into its own slot. By day, under open sky, it makes some of its own power. It takes Speed and Thrift Runes, but not Fortune.']),
 'multiblocks': ('Building big', ['Place the machine\'s controller, the block with the screen, facing you.\n\nRight-click it: a hologram shows every missing block, and the chat lists them.\n\nSneak and right-click with an empty hand to place the blocks from your inventory.\n\nIt rings when it is complete.', 'Any casing can be a Copper Casing, Lamp Casing, Vent or Rune Hatch. Mix them as you like.\n\nBig machines only connect through Rune Hatches, so build in at least one for power. See the chapter Sides and hatches.\n\nIf a block goes missing the machine stops, but keeps its items.']),
 'meteor_drill': ('Meteor Drill', ['Pulls ores out of the ground without digging a hole. The Overworld, Nether and End each give different ones. Put an ore in the focus slot and it comes up four times as often; it is not used up.']),
 'biodome': ('Biodome', ['Grows up to four different crops or trees at once and keeps the seeds. Its beds can be dirt, grass or farmland. It needs no water and no light.']),
 'sides': ('Sides and hatches', ['Open a machine and click the coloured squares at its left edge. Click a side to change it, right-click to go back.\n\nE  Everything: items in, results out by pipe, and power\nI  Input: items in\nO  Output: pushes results into the next block\nP  Power only\n-  Off', 'Big machines use Rune Hatches instead of sides. Swap any casing for one, then set it in the same panel, or sneak and right-click the hatch with an empty hand.\n\nThe colour on the machine shows the setting.\n\nA good start for a Meteor Drill: one hatch on Power with a cable, one on Output with a chest beside it.']),
 'runes': ('Runes', ['Each machine has three rune slots, on the right of its window. The same rune can go in more than once.\n\nSpeed: 35% less time, 60% more power\n\nThrift: 30% less power\n\nFortune: a 25% chance to double each result. The Solar Kiln does not take it.']),
 'compressed': ('Compressed blocks', ['Store more in less space, in four steps.\n\nThe first step binds eight blocks around one Stardust. Every step after that is nine of the one before.\n\nBlocks of Stardust need no binding: nine at every step.\n\nPut one in a crafting grid to unpack it. The Stardust used to bind it is not given back.'])}
G['multiblocks'][1][1] = G['multiblocks'][1][1].replace('Any casing can be a Copper Casing, Lamp Casing, Vent or Rune Hatch. Mix them as you like.', 'Any casing can be a Casing, Lamp Casing, Vent or Rune Hatch. Mix them as you like, as long as they are of the same set: copper early, stellar in the middle, void late.')
G['compressed'][1][0] += '\n\nThe Singularity Press takes them, too.'
G.update({
 'stellar': ('The next step', ['With Star Alloy and a few machines running, you are ready for this. The Alloy Fuser opens up everything that follows.\n\n1. Craft an Alloy Fuser from Star Alloy.\n\n2. Fuse Stellar Alloy, Rune Circuits and Star Cores.\n\n3. Turn Copper Casings into Stellar Casings, and build the Salvage Beacon and the Star Foundry.']),
 'beyond': ('Into the void', ['The last stretch, and the longest.\n\n1. A Void Collector gathers Void Matter. Fuse it into Void Alloy, for the last set of blocks.\n\n2. Press singularities of all five kinds, and beat the bosses of the Hollow Rift for their relics.\n\n3. Build the Star Forge, and make a Black Hole.\n\n4. Forge the cosmic gear.\n\n5. And last of all, the Cosmic Black Hole.']),
 'alloy_fuser': ('Alloy Fuser', ['Melts up to three things together. Each kind gets one slot, so a pipe full of one metal cannot block the others. It also makes bronze, brass, steel and other alloys. Takes Speed and Thrift Runes.']),
 'star_cell': ('Star Cell', ['Stores 5 million FE. Cells that touch act as one, up to 64. A side on Output pushes power out. Put a tool or battery in its slot to charge it. A cell keeps its power when you pick it up.']),
 'salvage_beacon': ('Salvage Beacon', ['Gathers dropped items within 16 blocks. Put items in the left slots to collect only those. With chests on several Output hatches it sorts: a kind goes to the chest that already has some.']),
 'star_foundry': ('Star Foundry', ['Does the work of a furnace and an Alloy Fuser in bulk. Every 5 seconds it makes up to 8 alloys and smelts up to 16 items from each of its nine slots. An item may fill three slots at most.']),
 'void_collector': ('Void Collector', ['Pulls Void Matter out of nothing: one every 30 seconds, and twice as fast in the End. All it needs is power. Speed and Fortune Runes help a lot here.']),
 'singularity_press': ('Singularity Press', ['Presses 128,000 points of anything into one singularity. The kind with 51% of the points decides which. Without one, nothing is lost: feed it more. Hatches take items, liquids and power. It presses 100 points a tick; Speed Runes help.']),
 'soul_lantern': ('Soul Lantern', ['Catches the souls of all that dies within 16 blocks, whoever kills it. Mobs from spawners have fewer. It needs no power, and pushes souls into a chest or a press\'s hatch beside it.']),
 'void_ingot': ('The Void Ingot', ['The strongest metal for Silent Gear.\n\nThe Hollow Merchant sells Hollow Seals for sigils, and gives a Hollow Mark for each gift you bring him.\n\nEach ingot takes a Seal, two Marks and Rift Essence, from a relic of a Rift boss.']),
 'rift_extractor': ('Rift Extractor', ['When a boss of the Hollow Rift dies, everyone there gets its relic. Looting can bring a second one. Each relic becomes Rift Essence, Void Matter, netherite and more. A Nether Star works too, but rarely gives Essence.']),
 'star_forge': ('Star Forge', ['A crafting table of 9 by 9 that starts by itself once a pattern is complete. The recipe pages show every pattern; the + there fills it in for you. Pipes only add to places that already hold something.']),
 'hollow_reactor': ('Hollow Reactor', ['Feed it matter: Void Matter, compressed cobblestone, even singularities. It starts at a quarter of its strength and is at full after two minutes. Hatches on Power push the energy out.']),
 'singularities': ('Singularities', ['Matter: blocks and items\n\nTidal: liquids, by pipe or bucket\n\nLight: spent fuel, or power once you switch the press to it\n\nLiving: crops, wood, food\n\nSoul: what a Soul Lantern catches\n\nOpen a press and point at any item to see what it counts for.', 'Each kind goes on from plain to 1x, 2x, 3x, 4x and 5x. Every step takes five times as much.\n\nFive of one step in a press make one of the next. Or set the press to a step and feed it the full amount.\n\nThey burn in the Hollow Reactor, higher steps longer and stronger.', 'Black Hole: all five kinds at 3x, with a relic of each Rift boss. Five make a Black Hole 1x.\n\nCosmic Black Hole: four Black Holes 1x, four relics of every big machine, and much more. A big machine makes a relic after a very long time at work. Point at the circle in its window to see how far it is.']),
 'cosmic': ('Cosmic gear', ['Forged in the Star Forge. It never wears out and fire cannot burn it.\n\nThe Starfall Blade calls stars down on monsters, never on players or pets.\n\nThe Worldbreaker digs 3 by 3 through anything.\n\nEach piece of armour does something of its own. All four together also heal you, feed you, and keep fire, poison and wither away.'])})
for k, (t, ps) in G.items():
    L[f'{ID}.guide.{k}'] = t
    for i, p in enumerate(ps): L[f'{ID}.guide.{k}.{i + 1}'] = p
L.update({f'{ID}.guide.stage.1': 'Starting out', f'{ID}.guide.stage.2': 'Mid game', f'{ID}.guide.stage.3': 'Very late game', f'{ID}.guide.whole': 'Whole machine', f'{ID}.guide.layer': 'Layer %s of %s', f'{ID}.guide.needs': 'Blocks', f'{ID}.guide.needs_layer': 'This layer', f'{ID}.guide.jei': 'Click for its recipe', f'item.{ID}.machine_guide.tip': 'How to build and use every machine'})
js(A + 'lang/en_us.json', L)

# ---- crafting. Nothing here comes from the ATM team's mods
def res(n, c=1): return {'id': n if ':' in n else f'{ID}:{n}', 'count': c}
def ing(n): return {'tag': n[1:]} if n[0] == '#' else {'item': n if ':' in n else (f'{ID}:{n}' if n in OURS else f'minecraft:{n}')}
OURS = {k.split('.')[2] for k in L if k.startswith(('block.', 'item.'))}
def shaped(n, rows, key, c=1): js(D + f'recipe/{n}.json', {'type': 'minecraft:crafting_shaped', 'category': 'misc', 'pattern': rows, 'key': {k: ing(v) for k, v in key.items()}, 'result': res(n, c)})
def shapeless(n, out, items, c=1): js(D + f'recipe/{n}.json', {'type': 'minecraft:crafting_shapeless', 'category': 'misc', 'ingredients': [ing(i) for i in items], 'result': res(out, c)})
I, C, G = '#c:ingots/iron', '#c:ingots/copper', '#c:ingots/gold'
shaped('star_sieve', ['CSC', 'CRC', 'BHB'], dict(C=C, S='iron_bars', R='redstone', B='#c:cobblestones', H='hopper'))
shapeless('star_alloy', 'star_alloy', [I, C, 'stardust', 'stardust'], 2)
shaped('solar_kiln', ['GDG', 'AFA', 'CXC'], dict(G='#c:glass_blocks', D='daylight_detector', A='star_alloy', F='furnace', C=C, X='sun_crystal'))
shaped('sun_crystal', [' S ', 'SAS', ' G '], dict(S='stardust', A='amethyst_cluster', G='glowstone'))
shaped('sun_crystal_from_shards', ['SHS', 'HGH', 'SHS'], dict(S='stardust', H='amethyst_shard', G='glowstone')); 
p = D + 'recipe/sun_crystal_from_shards.json'; o = json.load(open(p)); o['result'] = res('sun_crystal'); js(p, o)
shaped('copper_casing', ['CSC', 'SAS', 'CSC'], dict(C=C, S='smooth_stone', A='star_alloy'), 4)
shaped('copper_frame', [' A ', 'SCS', ' A '], dict(A='star_alloy', S='stardust', C='copper_casing'), 2)
shaped('copper_lamp', [' G ', 'GCG', ' G '], dict(G='glowstone_dust', C='copper_casing')); shaped('copper_vent', ['BBB', 'BCB', 'BBB'], dict(B='iron_bars', C='copper_casing'))
shaped('copper_pillar', ['C', 'A', 'C'], dict(C='#c:storage_blocks/copper', A='star_alloy'), 4); shaped('dome_glass', ['GGG', 'GSG', 'GGG'], dict(G='#c:glass_blocks', S='stardust'), 8)
shaped('rune_hatch', ['RSR', 'HCH', 'RSR'], dict(R='redstone', S='stardust', H='hopper', C='copper_casing'))
shaped('meteor_drill', ['AXA', 'PCP', 'ARA'], dict(A='star_alloy', X='sun_crystal', P='diamond_pickaxe', C='copper_casing', R='#c:storage_blocks/redstone'))
shaped('biodome', ['AXA', 'WCW', 'ABA'], dict(A='star_alloy', X='sun_crystal', W='water_bucket', C='copper_casing', B='composter'))
shapeless('machine_guide', 'machine_guide', ['book', C, C]) # one ingot makes Iron's Jewelry's guide
for n, m in (('speed_rune', 'sugar'), ('thrift_rune', 'lapis_lazuli'), ('fortune_rune', 'emerald')): shaped(n, ['SMS', 'MTM', 'SMS'], dict(S='stardust', M=m, T='polished_deepslate'))
A2, V3 = 'stellar_alloy', 'void_alloy'
shaped('alloy_fuser', ['GXG', 'AFA', 'CPC'], dict(G='dome_glass', X='sun_crystal', A='star_alloy', F='blast_furnace', C='copper_casing', P='copper_pillar'))
shaped('star_glass', ['GGG', 'GAG', 'GGG'], dict(G='dome_glass', A=A2), 8); shaped('sky_crystal', [' S ', 'LXL', ' S '], dict(S='stardust', L='lapis_lazuli', X='sun_crystal')); shaped('void_crystal', [' M ', 'MXM', ' M '], dict(M='void_matter', X='sky_crystal'))
for p, was, al, mid in (('stellar', 'copper', A2, 'rune_circuit'), ('void', 'stellar', V3, 'rune_circuit')):
    shaped(f'{p}_casing', ['CAC', 'ORO', 'CAC'], dict(C=f'{was}_casing', A=al, O='gold_ingot' if p == 'stellar' else 'crying_obsidian', R=mid), 4)
    shaped(f'{p}_frame', [' A ', 'SCS', ' A '], dict(A=al, S='stardust', C=f'{p}_casing'), 2); shaped(f'{p}_lamp', [' G ', 'GCG', ' G '], dict(G='glowstone_dust', C=f'{p}_casing')); shaped(f'{p}_vent', ['BBB', 'BCB', 'BBB'], dict(B='iron_bars', C=f'{p}_casing'))
    shaped(f'{p}_hatch', ['RSR', 'HCH', 'RSR'], dict(R='redstone', S='stardust', H='hopper', C=f'{p}_casing'))
shaped('stellar_pillar', ['P', 'A', 'P'], dict(P='copper_pillar', A=A2), 2); shaped('void_pillar', ['P', 'A', 'P'], dict(P='stellar_pillar', A=V3), 2)
shaped('star_cell', ['ARA', 'GEG', 'ARA'], dict(A=A2, R='rune_circuit', G='star_glass', E='#c:storage_blocks/redstone'))
shaped('salvage_beacon', ['AXA', 'HCH', 'ARA'], dict(A=A2, X='sky_crystal', H='hopper', C='stellar_casing', R='rune_circuit')); shaped('star_foundry', ['AKA', 'BCB', 'ARA'], dict(A=A2, K='star_core', B='blast_furnace', C='stellar_casing', R='rune_circuit'))
shaped('void_collector', ['AXA', 'OKO', 'ERE'], dict(A=A2, X='sky_crystal', O='crying_obsidian', K='star_core', E='ender_eye', R='rune_circuit')); shaped('singularity_press', ['PXP', 'ACA', 'AKA'], dict(P='piston', X='void_crystal', A=V3, C='void_casing', K='star_core'))
shaped('rift_extractor', ['AXA', 'ECE', 'AKA'], dict(A=V3, X='void_crystal', E='ender_eye', C='void_casing', K='star_core')); shaped('star_forge', ['AXA', 'TCT', 'AKA'], dict(A=V3, X='void_crystal', T='crafting_table', C='void_casing', K='star_core'))
shaped('soul_lantern', ['AXA', 'GSG', 'ARA'], dict(A=V3, X='void_crystal', G='star_glass', S='minecraft:soul_lantern', R='rune_circuit'))
shaped('hollow_reactor', ['IEG', 'KCK', 'RED'], dict(I='matter_singularity', G='tidal_singularity', R='light_singularity', D='living_singularity', E='rift_essence', K='star_core', C='void_casing'))
# with IronStar Industries in the pack the bigger machines are built from its parts; the file with _alone is what they take without it. The old guide can only be made without it: its Event Horizon Guide has it all
def only(n, on, o): return {'neoforge:conditions': [{'type': 'neoforge:mod_loaded', 'modid': 'ironstar'} if on else {'type': 'neoforge:not', 'value': {'type': 'neoforge:mod_loaded', 'modid': 'ironstar'}}], **o}
def linked(n, **key): p = D + f'recipe/{n}.json'; o = json.load(open(p, encoding='utf-8')); js(D + f'recipe/{n}_alone.json', only(n, False, o)); js(p, only(n, True, {**o, 'key': {**o['key'], **{k: ing(v) for k, v in key.items()}}}))
linked('meteor_drill', P='ironstar:ferrotite_drill_head'); linked('stellar_casing', O='#c:plates/rigsteel'); linked('star_cell', E='ironstar:crystal_cell'); linked('salvage_beacon', H='ironstar:filter'); linked('star_foundry', B='ironstar:heating_coil')
linked('void_collector', R='ironstar:pressure_circuit'); linked('singularity_press', P='ironstar:hydraulic_piston'); linked('star_forge', T='ironstar:parts_bench')
p = D + 'recipe/machine_guide.json'; js(p, only('machine_guide', False, json.load(open(p, encoding='utf-8'))))

# fusing: what melts together, how long it takes in ticks, and FE for each of them
def part(i, n=1): return {'item': ing(i), **({'n': n} if n > 1 else {})}
def make(kind, n, parts, out=None, count=1, **o): js(D + f'recipe/{kind}/{n}.json', {'type': f'{ID}:{kind}', 'in': [part(*p) for p in parts], **({'result': out.split('|') if '|' in out else out if ':' in out else f'{ID}:{out}' if out in OURS else f'minecraft:{out}'} if out else {}), **({'count': count} if count > 1 else {}), **o})
make('fusing', 'stellar_alloy', [('star_alloy', 2), (G, 2), ('#c:gems/diamond', 1)], 'stellar_alloy', 2, time=200, power=200); make('fusing', 'rune_circuit', [('redstone', 4), ('quartz', 2), ('star_alloy', 1)], 'rune_circuit', 2, time=160, power=160)
make('fusing', 'star_core', [('stardust_block', 2), ('sun_crystal', 2), ('blaze_powder', 8)], 'star_core', time=400, power=400); make('fusing', 'void_alloy', [('void_matter', 4), ('stellar_alloy', 2), ('#c:ingots/netherite', 1)], 'void_alloy', 2, time=600, power=1000)
make('fusing', 'star_alloy', [('stardust', 2), (I, 1), (C, 1)], 'star_alloy', 2, time=60, power=80); make('fusing', 'netherite', [('netherite_scrap', 4), (G, 4)], 'netherite_ingot', time=200, power=200)
make('fusing', 'steel', [(I, 1), ('#minecraft:coals', 2)], 'stellarores:steel_ingot|mekanism:ingot_steel', time=100, power=120); make('fusing', 'bronze', [(C, 3), ('#c:ingots/tin', 1)], 'stellarores:bronze_ingot|mekanism:ingot_bronze', 4, time=100, power=120); make('fusing', 'brass', [(C, 1), ('#c:ingots/zinc', 1)], 'stellarores:brass_ingot|create:brass_ingot', 2, time=100, power=120)
make('fusing', 'electrum', [(G, 1), ('#c:ingots/silver', 1)], 'stellarores:electrum_ingot|immersiveengineering:ingot_electrum', 2, time=100, power=120); make('fusing', 'constantan', [(C, 1), ('#c:ingots/nickel', 1)], 'stellarores:constantan_ingot|immersiveengineering:ingot_constantan', 2, time=100, power=120)
make('fusing', 'invar', [(I, 2), ('#c:ingots/nickel', 1)], 'stellarores:invar_ingot', 3, time=100, power=120); make('fusing', 'enderium', [('#c:ingots/lead', 3), ('#c:ingots/platinum', 1), ('ender_pearl', 4)], 'stellarores:enderium_ingot', 4, time=240, power=240)
make('fusing', 'lumium', [('#c:ingots/tin', 3), ('#c:ingots/silver', 1), ('glowstone_dust', 4)], 'stellarores:lumium_ingot', 4, time=160, power=160); make('fusing', 'signalum', [(C, 3), ('#c:ingots/silver', 1), ('redstone', 4)], 'stellarores:signalum_ingot', 4, time=160, power=160)

# what things count for in the Singularity Press: a kind, and points. Anything not named here is a point of Matter, half a point of Living if it grows or can be eaten, or a point of Tidal a bucket.
# Later lines win over earlier ones. Other mods' things go through tags of our own, so that a missing mod is no error
WORTH, FLUIDS, SOULS = {}, {}, {}
def own_tag(kind_, n, ids): js(D + f'tags/{kind_}/{n}.json', {'values': [i if ':' in i and i.split(':')[0].strip('#') in ('minecraft', ID, 'c') and kind_ == 'item' and i[0] != '#' else {'id': i, 'required': False} for i in ids]}); return f'#{ID}:{n}'
def worth(k, n, *ids):
    for i in ids: WORTH[i if ':' in i else f'{ID}:{i}' if i in OURS else f'minecraft:{i}'] = {'kind': k, 'points': n}
own_tag('item', 'living', ['#minecraft:logs', '#minecraft:saplings', '#minecraft:leaves', '#minecraft:flowers', '#c:crops', '#c:seeds', '#c:mushrooms', '#c:foods', *('minecraft:' + i for i in 'wheat wheat_seeds melon_seeds pumpkin_seeds beetroot_seeds sugar_cane bamboo cactus kelp dried_kelp vine lily_pad pumpkin melon nether_wart cocoa_beans brown_mushroom red_mushroom crimson_fungus warped_fungus short_grass fern moss_block seagrass sea_pickle weeping_vines twisting_vines egg honeycomb'.split())])
worth('matter', 1, '#c:ingots'); worth('matter', .1, '#c:nuggets'); worth('matter', .25, '#minecraft:planks', 'stick'); worth('matter', .5, '#minecraft:slabs'); worth('matter', .1, '#minecraft:wooden_slabs'); worth('matter', .3, '#c:glass_panes')
worth('living', .1, own_tag('item', 'worth/essence', ['#mysticalagriculture:essences'])); worth('light', 1000, own_tag('item', 'worth/spent_fuel', ['ironstar:spent_rod', 'mekanism:pellet_plutonium', 'mekanism:pellet_polonium'])); worth('light', 100, own_tag('item', 'worth/spent_ingot', ['bigreactors:cyanite_ingot']))
worth('matter', 2, 'gold_ingot', 'star_alloy'); worth('matter', 4, 'quartz_block'); worth('matter', 8, 'diamond', 'emerald'); worth('matter', 10, 'stellar_alloy'); worth('matter', 20, 'netherite_scrap', 'ancient_debris'); worth('matter', 50, 'void_matter'); worth('matter', 100, 'netherite_ingot', 'void_alloy'); worth('matter', 200, 'star_core'); worth('matter', 1000, 'nether_star')
worth('soul', 1, 'soul'); worth('living', .5, 'dried_kelp_block')
for mat, one in (('cobblestone', 8), ('iron', 72), ('copper', 72), ('gold', 144), ('stardust', 81)):
    for t in range(1, 5): worth('matter', one * 9 ** (t - 1), f'compressed_{mat}_{t}')
WORTH.pop('minecraft:dried_kelp_block')
FLUIDS['minecraft:water'] = {'kind': 'tidal', 'points': .25}; FLUIDS['minecraft:lava'] = {'kind': 'tidal', 'points': 2}; FLUIDS[own_tag('fluid', 'worth/rich', ['ironstar:coremelt', 'ironstar:faultlight'])] = {'kind': 'tidal', 'points': 10}
# souls in a kill; 4 for everything else, and a quarter of it for mobs out of a spawner
SOULS['#c:bosses'] = 400; SOULS[own_tag('entity_type', 'rift_bosses', ['dwquests:unmade', 'dwquests:devourer', 'dwquests:echo'])] = 2000
for n, l in ((1, 'slime magma_cube silverfish endermite vex bat cod salmon tropical_fish'), (20, 'evoker piglin_brute'), (40, 'ravager iron_golem'), (200, 'elder_guardian'), (500, 'warden'), (1000, 'wither'), (2000, 'ender_dragon')):
    for i in l.split(): SOULS[f'minecraft:{i}'] = n
js(D + 'data_maps/item/worth.json', {'values': WORTH}); js(D + 'data_maps/fluid/worth.json', {'values': FLUIDS}); js(D + 'data_maps/entity_type/souls.json', {'values': SOULS})
js(D + 'tags/item/never_pressed.json', {'values': [f'{ID}:{i}' for i in ('black_hole_singularity', 'black_hole_singularity_1', 'cosmic_black_hole', 'cosmic_singularity', 'unmade_heart', 'devourer_fang', 'echo_mirror', 'rift_essence', 'machine_guide', *RELICS, *WONDERS)]})
js(D + 'tags/item/black_holes.json', {'values': [f'{ID}:black_hole_singularity', f'{ID}:cosmic_singularity']})

# fuel for the Hollow Reactor: ticks each one burns, and FE a tick at full strength
for n, i, t, p in (('void_matter', 'void_matter', 400, 100_000), ('stardust_block', 'stardust_block', 100, 20_000), ('cobblestone_2', 'compressed_cobblestone_2', 100, 15_000), ('cobblestone_3', 'compressed_cobblestone_3', 300, 50_000), ('cobblestone_4', 'compressed_cobblestone_4', 900, 160_000),
                   ('nether_star', 'nether_star', 1200, 400_000), ('singularity', f'#{ID}:singularities', 12_000, 1_500_000), ('cosmic_singularity', 'cosmic_singularity', 72_000, 10_000_000), ('black_hole', 'black_hole_singularity', 144_000, 80_000_000),
                   *((kind(k, st), kind(k, st), (2_400 if k == 'light' else 12_000) * 2 ** st, int((208_000 if k == 'light' else 1_500_000) * 2.5 ** st)) for k in KINDS for st in range(6))): make('fueling', n, [(i, 1)], time=t, power=p)

# the Star Forge's patterns
def forge(n, rows, key, time=600, power=20_000):
    assert len(rows) <= 9 and all(len(x) == len(rows[0]) for x in rows), n
    js(D + f'recipe/forging/{n}.json', {'type': f'{ID}:forging', 'pattern': rows, 'key': {k: ing(v) for k, v in key.items()}, 'result': res(n), 'time': time, 'power': power})
gear = dict(V=V3, S=A2, C=f'#{ID}:black_holes', E='rift_essence', K='star_core', X='void_crystal')
def gearup(n, rows): forge(n, rows, {k: v for k, v in gear.items() if any(k in x for x in rows)})
KEY5 = dict(zip('abcde', (kind(k, 3) for k in KINDS)))
forge('black_hole_singularity', ['VV  K  VV', 'V  XaX  V', ' X     X ', ' b  h  c ', 'K  fEm  K', ' X     X ', '  d X e  ', 'V  X X  V', 'VV  K  VV'], dict(V=V3, K='star_core', X='void_crystal', E='rift_essence', h='unmade_heart', f='devourer_fang', m='echo_mirror', **KEY5), 12_000, 833_334)
forge('black_hole_singularity_1', ['H H', ' H ', 'H H'], dict(H='black_hole_singularity'), 2_400, 833_334)
# the hardest recipe there is, ring by ring from the outside: four relics of each of the eight big machines; rare parts of twelve other mods between our own hard metals; a 5x of each kind, Void Ingots and Star Cores;
# Black Holes 1x in the corners between the relics of the three giants and a Singularity Drum; and a Star of the Sereth in the middle. Without those mods, the _alone file makes it from our own things
def ring(r): a, b = 4 - r, 4 + r; return [(4, 4)] if r == 0 else [(x, a) for x in range(a, b)] + [(b, y) for y in range(a, b)] + [(x, b) for x in range(b, a, -1)] + [(a, y) for y in range(b, a, -1)]
OTHERS = dict(i='draconicevolution:chaotic_core', j='mekanism:pellet_antimatter', k='modern_industrialization:quantum_upgrade', l='powah:crystal_nitro', m='advanced_ae:quantum_storage_component', n='mysticalagriculture:awakened_supremium_essence', o='forbidden_arcanus:eternal_stella', p='justdirethings:eclipsealloy_ingot', q='deeperdarker:heart_of_the_deep', r='cataclysm:void_core', s='oritech:overcharged_crystal', t='ars_nouveau:wilden_tribute')
def cosmic(name, r3, r2, r1, mid, key, cond):
    g = {}
    for r, w in ((4, 'abcdefgh' * 4), (3, r3), (2, r2), (1, r1), (0, mid)):
        assert len(w) == max(1, 8 * r), (name, r, len(w)); g.update(zip(ring(r), w))
    used = set(g.values()); rows = [''.join(g[x, y] for x in range(9)) for y in range(9)]
    js(D + f'recipe/forging/{name}.json', {'neoforge:conditions': cond, 'type': f'{ID}:forging', 'pattern': rows, 'key': {k: ing(v) for k, v in key.items() if k in used}, 'result': res('cosmic_black_hole'), 'time': 24_000, 'power': 833_334})
ALL_MODS = [{'type': 'neoforge:mod_loaded', 'modid': m} for m in sorted({v.split(':')[0] for v in OTHERS.values()} | {'ironstar', 'starhold', 'startouched', 'dwquests'})]
mine = {**dict(zip('abcdefgh', RELICS)), **dict(zip('12345', (kind(k, 5) for k in KINDS))), 'H': 'black_hole_singularity_1', 'K': 'star_core', 'V': V3, 'X': 'void_crystal', 'E': 'rift_essence'}
cosmic('cosmic_black_hole', ''.join(o + 'FS'[n % 2] for n, o in enumerate(OTHERS)), '1K2KVK3K4K5KVKVK'.replace('V', 'v'), 'HMHPHBHD', 'Z', {**mine, **OTHERS, 'F': 'ironstar:faultsteel_block', 'S': 'ironstar:shadesteel_block', 'v': 'dwquests:void_ingot', 'M': 'ironstar:drowned_moon', 'P': 'ironstar:planet_seed', 'B': 'ironstar:first_ember', 'D': 'starhold:singularity_drum', 'Z': 'startouched:star_of_the_sereth'}, [{'type': 'neoforge:and', 'values': ALL_MODS}])
cosmic('cosmic_black_hole_alone', 'XV' * 12, '1K2KVK3K4K5KVKVK', 'HEHEHEHE', 'K', mine, [{'type': 'neoforge:not', 'value': {'type': 'neoforge:and', 'values': ALL_MODS}}])
# one whole Cosmic Black Hole for each of these
def wonder(n, rows, **key): forge(n, rows, dict(O='cosmic_black_hole', **key), 2_400, 833_334)
wonder('endless_cell', ['LCL', 'COC', 'LCL'], L=kind('light', 0), C='star_cell'); wonder('endless_drum', ['TGT', 'GOG', 'TGT'], T=kind('tidal', 0), G='star_glass'); wonder('boundless_crate', ['MBM', 'BOB', 'MBM'], M=kind('matter', 0), B='compressed_stardust_1')
wonder('timeless_rune', ['XSX', 'SOS', 'XSX'], X='void_crystal', S='speed_rune'); wonder('perfect_singularity', [' a ', 'bOc', 'd e'], **dict(zip('abcde', (kind(k, 0) for k in KINDS)))); wonder('voidwalker_crown', ['K K K', 'VKVKV', 'VOHOV'.replace('OHO', 'VHV'), ' VOV '], K='star_core', V=V3, H='cosmic_helmet')
wonder('the_unmaker', ['EXE', ' OB', 'X  '], E='rift_essence', X='void_crystal', B='worldbreaker'); wonder('horizon_key', [' X ', 'XOX', ' VP', '  V'], X='void_crystal', V=V3, P='ender_pearl')
gearup('starfall_blade', ['      VVV', '     VXSV', '    VXSXV', '   VXSXV ', 'E VXSXV  ', 'EEXSXV   ', ' ECKV    ', ' SEE     ', 'S   EE   '])
gearup('worldbreaker', ['  VVVVVV ', ' VSSXXSSV', 'V    CXSV', '    SKXSV', '   SES VV', '  SES  VV', ' SES   V ', 'SES      ', 'ES       '])
gearup('cosmic_helmet', [' VVVVVVV ', 'VSSXCXSSV', 'VSEEKEESV', 'VS     SV', 'VS     SV', 'VV     VV'])
gearup('cosmic_chestplate', ['VVV   VVV', 'VSXV VXSV', 'VSSSVSSSV', 'VVSXCXSVV', '  VEKEV  ', '  VSXSV  ', '  VSESV  ', '  VSXSV  ', '  VVVVV  '])
gearup('cosmic_leggings', ['VVVVVVVVV', 'VSXECEXSV', 'VSSSKSSSV', 'VSXVVVXSV', 'VSSV VSSV', 'VSXV VXSV', 'VSSV VSSV', 'VVVV VVVV'])
gearup('cosmic_boots', ['VVV   VVV', 'VSV   VSV', 'VXV   VXV', 'VSV E VSV', 'VXVECEVXV', 'VSSVKVSSV', 'VVVV VVVV'])
def pack(small, big, bound=False):
    # All the Compressed owns the plain 3x3 of the vanilla blocks, so those are bound around a Stardust instead: 8 in, 8 out
    s = big; js(D + f'recipe/{s}.json', {'type': 'minecraft:crafting_shaped', 'category': 'building', 'pattern': ['###', '#S#', '###'] if bound else ['###'] * 3, 'key': {'#': ing(small), **({'S': ing('stardust')} if bound else {})}, 'result': res(big)})
    js(D + f'recipe/{s}_unpack.json', {'type': 'minecraft:crafting_shapeless', 'category': 'building', 'ingredients': [ing(big)], 'result': res(ing(small)['item'], 8 if bound else 9)})
pack('stardust', 'stardust_block')
for mat, first in (('cobblestone', 'cobblestone'), ('iron', 'iron_block'), ('copper', 'copper_block'), ('gold', 'gold_block'), ('stardust', 'stardust_block')):
    for t in range(1, 5): pack(first if t == 1 else f'compressed_{mat}_{t - 1}', f'compressed_{mat}_{t}', t == 1 and mat != 'stardust')

# ---- machine recipes. Metals come from Mekanism, Immersive Engineering, Create and AE2; a missing mod's drops are skipped
def drop(i, c, lo=1, hi=1): return {'item': i.split('|') if '|' in i else i if ':' in i else (f'{ID}:{i}' if i in OURS else f'minecraft:{i}'), 'chance': c, **({'min': lo} if lo > 1 else {}), **({'max': hi} if hi > 1 else {})}
def sift(n, i, drops, time=60, rolls=1): js(D + f'recipe/sifting/{n}.json', {'type': f'{ID}:sifting', 'ingredient': ing(i), 'time': time, **({'rolls': rolls} if rolls > 1 else {}), 'drops': [drop(*d) for d in drops]})
COB = [('stardust', .25), ('raw_copper', .12), ('raw_iron', .12), ('coal', .10), ('stellarores:raw_tin|mekanism:raw_tin', .06), ('stellarores:raw_lead|mekanism:raw_lead', .04), ('stellarores:raw_zinc|create:raw_zinc', .06), ('stellarores:raw_aluminum|immersiveengineering:raw_aluminum', .05), ('stellarores:raw_nickel|immersiveengineering:raw_nickel', .03), ('stellarores:raw_silver|immersiveengineering:raw_silver', .03)]
DEEP = [('stardust', .35), ('raw_iron', .12), ('raw_gold', .08), ('redstone', .12, 1, 3), ('lapis_lazuli', .06, 1, 3), ('diamond', .01), ('stellarores:raw_osmium|mekanism:raw_osmium', .08), ('stellarores:fluorite|mekanism:fluorite_gem', .04), ('stellarores:raw_uranium|mekanism:raw_uranium', .02), ('stellarores:sulfur', .05, 1, 2), ('stellarores:cinnabar', .03), ('stellarores:ruby', .008), ('stellarores:sapphire', .008), ('stellarores:peridot', .008)]
sift('cobblestone', 'cobblestone', COB); sift('cobbled_deepslate', 'cobbled_deepslate', DEEP, 80)
sift('gravel', 'gravel', [('stardust', .25), ('flint', .35), ('raw_iron', .15), ('raw_copper', .15), ('raw_gold', .05), ('coal', .12), ('ae2:certus_quartz_crystal', .05)]); sift('sand', 'sand', [('stardust', .35), ('raw_gold', .04), ('redstone', .10), ('ae2:certus_quartz_crystal', .08), ('amethyst_shard', .04)])
sift('netherrack', 'netherrack', [('stardust', .2), ('quartz', .22), ('gold_nugget', .25, 1, 4), ('glowstone_dust', .12), ('blaze_powder', .02)]); sift('soul_sand', 'soul_sand', [('stardust', .3), ('quartz', .25), ('bone', .15), ('ghast_tear', .015)], 80)
sift('compressed_cobblestone', 'compressed_cobblestone_1', COB, 240, 8)                          # eight cobblestone in half the time
W = lambda *d: [drop(i, w, lo, hi) for i, w, lo, hi in d]
def drill(n, drops, dim=None, time=100): js(D + f'recipe/drilling/{n}.json', {'type': f'{ID}:drilling', **({'dimension': dim} if dim else {}), 'time': time, 'drops': drops})
drill('overworld', W(('coal', 14, 1, 3), ('raw_iron', 16, 1, 3), ('raw_copper', 16, 2, 4), ('raw_gold', 6, 1, 2), ('redstone', 8, 2, 5), ('lapis_lazuli', 5, 2, 5), ('diamond', 1.2, 1, 1), ('emerald', .8, 1, 1), ('stardust', 8, 1, 2), ('amethyst_shard', 3, 1, 3),
    ('stellarores:raw_osmium|mekanism:raw_osmium', 7, 1, 3), ('stellarores:raw_tin|mekanism:raw_tin', 7, 1, 3), ('stellarores:raw_lead|mekanism:raw_lead', 5, 1, 2), ('stellarores:fluorite|mekanism:fluorite_gem', 3, 1, 3), ('stellarores:raw_uranium|mekanism:raw_uranium', 2, 1, 1), ('stellarores:raw_zinc|create:raw_zinc', 6, 1, 3), ('stellarores:raw_aluminum|immersiveengineering:raw_aluminum', 7, 1, 3), ('stellarores:raw_nickel|immersiveengineering:raw_nickel', 4, 1, 2), ('stellarores:raw_silver|immersiveengineering:raw_silver', 4, 1, 2), ('ae2:certus_quartz_crystal', 4, 1, 3), ('stellarores:salt', 4, 2, 4), ('stellarores:sulfur', 4, 2, 4), ('stellarores:cinnabar', 2, 1, 3), ('stellarores:ruby', .8, 1, 1), ('stellarores:sapphire', .8, 1, 1), ('stellarores:peridot', .8, 1, 1)))
drill('nether', W(('quartz', 30, 2, 5), ('gold_nugget', 24, 3, 9), ('glowstone_dust', 14, 2, 4), ('magma_block', 8, 1, 2), ('stardust', 8, 1, 2), ('ancient_debris', .3, 1, 1), ('stellarores:raw_tin', 8, 2, 4), ('stellarores:raw_lead', 6, 2, 4), ('stellarores:raw_nickel', 6, 2, 4), ('stellarores:raw_uranium', 2, 1, 2), ('stellarores:sulfur', 9, 2, 5), ('stellarores:cinnabar', 4, 2, 4), ('stellarores:ruby', 2, 1, 1)), 'minecraft:the_nether'); drill('end', W(('end_stone', 40, 2, 4), ('chorus_fruit', 14, 1, 3), ('stardust', 18, 2, 4), ('ender_pearl', 3, 1, 1), ('stellarores:raw_aluminum', 7, 2, 4), ('stellarores:raw_zinc', 7, 2, 4), ('stellarores:raw_silver', 5, 2, 4), ('stellarores:raw_osmium', 5, 2, 4), ('stellarores:raw_platinum', 1.5, 1, 2), ('stellarores:raw_iridium', .5, 1, 1), ('stellarores:fluorite', 4, 2, 4), ('stellarores:sapphire', 1.5, 1, 1), ('stellarores:peridot', 1.5, 1, 1)), 'minecraft:the_end')
drill('belt', W(('ironstar:beltrock', 34, 2, 4), ('stardust', 14, 1, 3), ('ironstar:raw_beltium', 8, 1, 2), ('stellarores:raw_nickel', 10, 2, 4), ('stellarores:raw_osmium', 10, 2, 4), ('stellarores:raw_uranium', 5, 1, 3), ('stellarores:raw_platinum', 6, 1, 3), ('stellarores:raw_iridium', 3, 1, 2)), 'ironstar:shattered_belt')
def roll(kind, n, i, time, drops, dim=None): js(D + f'recipe/{kind}/{n}.json', {'type': f'{ID}:{kind}', **({'ingredient': ing(i)} if i else {}), **({'dimension': dim} if dim else {}), 'time': time, 'drops': [drop(*d) for d in drops]})
roll('collecting', 'anywhere', None, 600, [('void_matter', 1)]); roll('collecting', 'end', None, 300, [('void_matter', 1)], 'minecraft:the_end')
RIFT_ = [('rift_essence', 1, 6, 9), ('void_matter', 1, 24, 48), ('netherite_scrap', 1, 4, 8)]
roll('extracting', 'unmade_heart', 'unmade_heart', 1200, RIFT_ + [('nether_star', .5), ('totem_of_undying', .5), ('enchanted_golden_apple', .4), ('experience_bottle', 1, 16, 32)])
roll('extracting', 'devourer_fang', 'devourer_fang', 1200, RIFT_ + [('nether_star', .5), ('shulker_shell', .8, 2, 6), ('dragon_breath', 1, 8, 16), ('trident', .3)]); roll('extracting', 'echo_mirror', 'echo_mirror', 1200, RIFT_ + [('nether_star', .5), ('echo_shard', 1, 4, 12), ('heart_of_the_sea', .4), ('disc_fragment_5', .5, 1, 3)])
roll('extracting', 'nether_star', 'nether_star', 1200, [('rift_essence', .25), ('void_matter', 1, 4, 8), ('netherite_scrap', .5, 1, 2)])
def grow(n, seed, plant, *drops, time=200): js(D + f'recipe/growing/{n}.json', {'type': f'{ID}:growing', 'ingredient': ing(seed), 'time': time, 'plant': f'minecraft:{plant}', 'drops': [drop(*d) for d in drops]})
grow('wheat', 'wheat_seeds', 'wheat', ('wheat', 1, 2, 3), ('wheat_seeds', .4)); grow('carrot', 'carrot', 'carrots', ('carrot', 1, 2, 4)); grow('potato', 'potato', 'potatoes', ('potato', 1, 2, 4), ('poisonous_potato', .02)); grow('beetroot', 'beetroot_seeds', 'beetroots', ('beetroot', 1, 1, 3), ('beetroot_seeds', .4))
grow('melon', 'melon_seeds', 'melon', ('melon_slice', 1, 3, 7)); grow('pumpkin', 'pumpkin_seeds', 'pumpkin', ('pumpkin', 1)); grow('sugar_cane', 'sugar_cane', 'sugar_cane', ('sugar_cane', 1, 2, 4)); grow('bamboo', 'bamboo', 'bamboo', ('bamboo', 1, 3, 6)); grow('cactus', 'cactus', 'cactus', ('cactus', 1, 1, 3))
grow('nether_wart', 'nether_wart', 'nether_wart', ('nether_wart', 1, 2, 3)); grow('berries', 'sweet_berries', 'sweet_berry_bush', ('sweet_berries', 1, 2, 4)); grow('brown_mushroom', 'brown_mushroom', 'brown_mushroom', ('brown_mushroom', 1, 1, 2)); grow('red_mushroom', 'red_mushroom', 'red_mushroom', ('red_mushroom', 1, 1, 2))
for w in ('oak', 'spruce', 'birch', 'jungle', 'acacia', 'dark_oak', 'cherry', 'mangrove'):
    s = 'mangrove_propagule' if w == 'mangrove' else w + '_sapling'; grow(w, s, s, (w + '_log', 1, 4, 7), (s, .3), ('stick', .5, 1, 3), *([('apple', .15)] if w in ('oak', 'dark_oak') else []), time=300)

# ---- loot and tags
BL = [k.split('.')[2] for k in L if k.startswith('block.') and k.count('.') == 2]
may = lambda *n: [{'id': i, 'required': False} for i in n]
js(D + 'tags/item/never_copied.json', {'values': [f'#{ID}:kinds', f'#{ID}:singularities', f'#{ID}:never_pressed', *(f'{ID}:{i}' for i in ('star_core', 'soul')),
    *may(*OTHERS.values(), *(f'dwquests:{i}' for i in ('void_ingot', 'hollow_mark', 'hollow_seal', 'emptiness', 'call_unmade', 'call_devourer', 'call_echo')), *(f'ironstar:{i}' for i in ('faultsteel_block', 'shadesteel_block', 'faultsteel_ingot', 'shadesteel_ingot', 'drowned_moon', 'planet_seed', 'first_ember')), 'starhold:singularity_drum', 'startouched:star_of_the_sereth', 'startouched:rift_forge', 'startouched:rift_compass',
         'allthetweaks:atm_star', 'allthetweaks:patrick_star', 'allthetweaks:atm_star_shard'), *(f'minecraft:{i}' for i in ('bedrock', 'command_block', 'chain_command_block', 'repeating_command_block', 'structure_block', 'structure_void', 'jigsaw', 'barrier', 'light', 'debug_stick', 'spawner', 'trial_spawner', 'vault', 'end_portal_frame', 'reinforced_deepslate', 'player_head'))]})
js(D + 'tags/block/never_unmade.json', {'values': [f'minecraft:{i}' for i in ('command_block', 'chain_command_block', 'repeating_command_block', 'structure_block', 'jigsaw', 'barrier', 'light', 'end_portal', 'end_gateway', 'nether_portal', 'moving_piston')]})
STORES = {'star_cell': 'stored', 'singularity_press': 'mix'}                       # these keep what's in them when they're picked up
for b in BL: js(D + f'loot_table/blocks/{b}.json', {'type': 'minecraft:block', 'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': f'{ID}:{b}', **({'functions': [{'function': 'minecraft:copy_components', 'source': 'block_entity', 'include': [f'{ID}:{STORES[b]}']}]} if b in STORES else {})}], 'conditions': [{'condition': 'minecraft:survives_explosion'}]}]})
full = lambda l: {'values': [f'{ID}:{b}' for b in l]}
js(ROOT + 'data/minecraft/tags/block/mineable/pickaxe.json', full(BL)); js(D + 'tags/block/copper_casings.json', full(['copper_casing', 'copper_lamp', 'copper_vent', 'rune_hatch']))
for p in ('stellar', 'void'): js(D + f'tags/block/{p}_casings.json', full([f'{p}_casing', f'{p}_lamp', f'{p}_vent', f'{p}_hatch']))
js(D + 'tags/item/singularities.json', full([f'{k}_singularity' for k in SING])); js(D + 'tags/item/kinds.json', full([kind(k, st) for k in KINDS for st in range(6)])); js(D + 'tags/block/mineable/cosmic.json', {'values': [f'#minecraft:mineable/{t}' for t in ('pickaxe', 'axe', 'shovel', 'hoe')]})
MC = ROOT + 'data/minecraft/tags/item/'
for t, v in (('swords', 'starfall_blade'), ('pickaxes', 'worldbreaker'), ('axes', 'worldbreaker'), ('shovels', 'worldbreaker'), ('head_armor', 'cosmic_helmet voidwalker_crown'), ('chest_armor', 'cosmic_chestplate'), ('leg_armor', 'cosmic_leggings'), ('foot_armor', 'cosmic_boots')): js(MC + t + '.json', full(v.split()))
for n in ('stellar_alloy', 'void_alloy'): js(ROOT + f'data/c/tags/item/ingots/{n}.json', full([n]))
js(ROOT + 'data/c/tags/item/ingots/star_alloy.json', full(['star_alloy'])); js(ROOT + 'data/c/tags/item/ingots.json', {'values': [f'#c:ingots/{n}' for n in ('star_alloy', 'stellar_alloy', 'void_alloy')]}); js(ROOT + 'data/c/tags/item/dusts/stardust.json', full(['stardust'])); js(ROOT + 'data/c/tags/item/dusts.json', {'values': ['#c:dusts/stardust']})
print(len(BL), 'blocks', sum(len(f) for _, _, f in os.walk(ROOT)), 'files')
