"""Original art by Da World Inc.: the ores of Stellar Ores, drawn by hand at the game's own pixel size. Every ore has its own way of growing: a few pieces of it, and the places where they sit in the rock.
In a drawing 1 is the darkest shade and 5 the lightest, a letter is one of the ore's extra colours and a dot is bare rock. The light comes from the top left, as on the game's own ores;
instead of an outline the rock itself is darkened where a piece sinks into it. ore(name) gives (picture, frames of light); used by gen.py."""
import math
import numpy as np
N, FRAMES = 16, 24
def seed(*k):
    h = 2166136261
    for ch in ' '.join(map(str, k)).encode(): h = (h ^ ch) * 16777619 & 0xFFFFFFFF
    return np.random.RandomState(h % 2**31)
# five shades from shadow to light, each turning a little in hue; then the extra colours
PAL = dict(
 aluminum='4c586e 7688a0 a3b5c6 cfdce6 f6fcff', iridium='43346e 7c66b8 b594e2 efb4e4 fff2d6 a=86dcee b=6f8fe6', lead='1f1d36 35345a 53547f 7b7fab b0b7da', nickel='4a3c22 7c683a b09c5c ddd08e fff9d2',
 osmium='233a62 3d639a 6396cd 9accf0 e2f7ff', platinum='26566c 4590a6 7cc6d2 bcf0f0 ffffff', silver='434a70 7480aa aab6d6 dde6f8 ffffff', tin='43565a 6d8686 9cb5b0 cbded6 f8fff8',
 uranium='0d1f1a 17492a 36a034 86ea46 e6ffa0', zinc='2e4c46 4d7a6a 7bab90 b0d8b8 eafbe2', cinnabar='430c1e 861a26 c8322a f26c40 ffbe86 a=ece2d8 b=b3a49e', fluorite='38226e 6238b4 9468ea b8a4ff f4f0ff a=6ce0dc b=3fa6c8',
 peridot='26440f 48791a 7fb82a bcea4e f8ffb8', ruby='4a082c 920f40 dc2450 ff6c7e ffd0cc', sapphire='121c58 1c3ba2 2e66e4 68a8ff d0ecff', salt='86687a bd9aa8 e4c8d0 f8eaec ffffff', sulfur='68420e a87616 e0b426 fbe450 fffcc0')
def colours(name):
    p = PAL[name].split(); f = lambda h: tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)); return {**{str(i + 1): f(h) for i, h in enumerate(p[:5])}, **{h[0]: f(h[2:]) for h in p[5:]}}
# name: (pieces, where each one goes: piece, x, y). What runs out on one side comes in on the other
ART = dict(
 # thin leaves, one over the other
 aluminum=(['..4555/.45543/344332/2221..', '.4554/34432/221..', '455/332', '..455/.4432/3321.'], [(0, 1, 1), (1, 9, 2), (0, 7, 7), (3, 1, 8), (2, 3, 13), (1, 10, 12), (2, 13, 6)]),
 # square terraces that step inwards, each in another colour
 iridium=(['555554/5aaaa3/5a4433/5a4b23/533221/432211', '55554/5aa43/5a433/54321/33211', '554/5a3/431', '54/31'], [(0, 1, 1), (1, 9, 8), (2, 10, 2), (2, 3, 10), (3, 13, 5), (3, 7, 14), (3, 14, 14), (3, 7, 7)]),
 # heavy cubes, grown into each other
 lead=(['.5554./.444355/.44443/.33332/.22221', '55554/44432/44432/33321/.1111', '5554/4432/3321', '554/431/221'], [(1, 1, 2), (2, 5, 5), (1, 9, 9), (2, 11, 1), (2, 2, 11), (3, 13, 6), (3, 6, 13)]),
 # tufts of fine golden needles
 nickel=(['..5..5../.4..4..5/3..54.4./..543.53/.43.54../3..43.../..32....', '..5.5/.4.4./3.54./.43.5/32.4.', '.5.5/4.4./.43./32..', '5./.4', '.5/4.'], [(0, 1, 1), (1, 10, 3), (0, 7, 8), (1, 1, 9), (2, 11, 0), (2, 5, 13), (4, 0, 7), (3, 14, 14), (4, 13, 8)]),
 # flat six-sided plates, overlapping like scales
 osmium=(['.4555./453344/433332/.2221.', '..455./.45344/443332/.2221.', '.45./4432/.21.', '45/32'], [(0, 2, 1), (1, 5, 4), (0, 9, 9), (1, 1, 10), (2, 11, 2), (3, 13, 6), (2, 6, 14), (3, 1, 6), (2, 13, 13)]),
 # drops of bright metal that ran together
 platinum=(['.445./45543/45433/34332/.221.', '.44./4553/4432/.21.', '45/32', '4'], [(0, 2, 1), (1, 6, 4), (2, 9, 2), (0, 9, 8), (1, 6, 11), (1, 1, 9), (1, 12, 1), (2, 14, 6), (3, 5, 9), (2, 3, 14), (2, 13, 14)]),
 # thin veins that branch and break off
 silver=(['.......45/.....454./4..4543./344432../.2332454/...2.2344/.......23', '....45/..4543/44432./.3244./...23.', '..45/453./32..', '45/2.', '4'], [(0, 1, 1), (1, 9, 8), (2, 11, 2), (2, 2, 9), (2, 5, 12), (3, 12, 14), (4, 0, 12), (4, 14, 6), (4, 8, 10)]),
 # rounded lumps with rings in them
 tin=(['.4454./453334/435543/434332/.32221', '.445./45334/43543/33332/.221.', '.45/432/.21', '43'], [(0, 1, 1), (1, 9, 4), (1, 2, 8), (0, 8, 10), (2, 11, 0), (2, 14, 13), (2, 4, 13), (3, 7, 7), (3, 0, 6)]),
 # black pitch, split by cracks that glow
 uranium=(['..2222./.211145/2114543/2144311/1543111/.31111.', '.2222/21145/14543/54311/.111.', '.222/2145/1431/.11.', '.45/143/11.', '22/11'], [(0, 1, 1), (1, 9, 3), (1, 1, 9), (0, 7, 9), (2, 11, 0), (3, 13, 13), (3, 5, 13), (4, 14, 8), (4, 6, 7)]),
 # sharp splinters, standing on end
 zinc=(['...5/..554/..543/.5543/.5432/54432/43321/.211.', '5../54./543/5432/4321/.21.', '..5/.54/543/432/21.'], [(0, 1, 1), (1, 7, 2), (0, 10, 7), (2, 5, 9), (2, 13, 1), (1, 1, 11), (2, 8, 13)]),
 # red crystals in a bed of pale quartz
 cinnabar=(['.aa45.a./ab4543ab/b445332b/.b3322b./..b21...', 'a45a./4543b/b332b/.b1..', 'a5./43b/.b.', 'a4', 'a'], [(0, 1, 1), (1, 10, 3), (1, 1, 8), (0, 7, 9), (2, 11, 14), (2, 3, 13), (3, 6, 7), (3, 14, 8), (4, 0, 6), (4, 13, 1)]),
 # see-through eight-sided crystals, violet outside and sea green within
 fluorite=(['...5.../..553../.55433./554a332/5 4aab322/.43b221/..3221./...1...', '...5.../..553../.55a33./54aab32/.43b22./..321../...1...', '..5../.543./54a32/.432./..1..', '.5./532/.1.'], [(1, 1, 1), (1, 8, 8), (2, 10, 1), (2, 2, 10), (3, 13, 6), (3, 7, 14)]),
 # beds of glassy round grains
 peridot=(['..454..../.45432.45/.44321454/4532.4432/44321.321/.321..21.', '.45./4543/4432/.211', '45/42'], [(0, 1, 1), (1, 11, 2), (1, 7, 7), (1, 10, 10), (1, 5, 11), (2, 13, 7), (2, 2, 9), (2, 14, 14), (2, 3, 14)]),
 # jagged crystals breaking out of the rock
 ruby=(['....5..../5...54.../54..543.5/543.54354/.54354343/.54354332/..5343321/...432211', '..5../5.54./54543/.5433/.4322/..21.', '5../54./543/.32'], [(0, 1, 1), (1, 10, 8), (2, 11, 2), (2, 2, 11), (2, 7, 12)]),
 # long clear columns, lying across each other
 sapphire=(['......55/.....554/....5543/...55432/..55432./.55432../55432.../4332..../.21.....', '55..../5543../.45543/..3432/....21', '..55/.554/5543/432./.1..'], [(0, 1, 1), (1, 9, 8), (2, 11, 2), (2, 4, 11), (2, 0, 13)]),
 # a crust of small white and pink cubes
 salt=(['.555.55/.544354/5554332/54435554/53325443/33215332/..553221/..431...', '555.55/544543/533432/335554/..5443/..3332', '55/43', '555/543/332'], [(0, 1, 1), (1, 9, 8), (3, 11, 2), (3, 2, 11), (2, 7, 14), (2, 14, 6)]),
 # a crumbling yellow crust, full of holes
 sulfur=(['..455../.454453/45344432/44432143/3443443./.214332./..322...', '.455./454343/442143/334432/.2322.', '454/4432/.21', '54/32', '4'], [(0, 1, 1), (1, 9, 8), (2, 11, 2), (2, 2, 10), (3, 6, 13), (4, 9, 1), (4, 14, 6), (4, 6, 9), (4, 13, 14), (4, 1, 14)]))
MIRROR = ('iridium', 'osmium', 'tin', 'fluorite', 'ruby', 'sulfur', 'cinnabar', 'platinum')   # the same places seen in a mirror, so that not all ores are laid out alike. The light stays where it is
SHINE = dict(uranium=1.)   # how much of the ore glows by itself, all the time
def drawing(name):
    g = np.full((N, N), '.')
    for k, x, y in ART[name][1]:
        rows = ART[name][0][k].replace(' ', '').split('/'); x = N - x - max(map(len, rows)) if name in MIRROR else x
        for j, row in enumerate(rows):
            for i, ch in enumerate(row):
                if ch != '.': g[(y + j) % N, (x + i) % N] = ch
    return g
def ore(name, c=None):
    g = drawing(name); p = colours(name); m = g != '.'; a = np.zeros((N, N, 4)); r = seed('light', name)
    for k, q in p.items(): a[g == k] = (*q, 255 if name == 'uranium' else {'1': 165, '2': 225, 'b': 215}.get(k, 255))   # the shaded side melts into the rock
    # the hollow in the rock: deep below and to the right, faint above and to the left
    dark = np.zeros((N, N)); s = lambda y, x: np.roll(m, (y, x), (0, 1)); dark = np.maximum(dark, s(1, 1) * 84); dark = np.maximum(dark, s(1, 0) * 96); dark = np.maximum(dark, s(0, 1) * 70); dark = np.maximum(dark, (s(-1, 0) | s(0, -1)) * 34); dark = np.where(s(2, 1) & (dark == 0), 18, dark)
    a[..., 3] = np.where(m, a[..., 3], dark); a[~m, :3] = (12, 10, 20); out = []
    when = r.rand(N, N); top = g == '5'
    for t in range(FRAMES):
        d = np.abs((t / FRAMES - when + .5) % 1 - .5); k = np.clip(1 - d * 6, 0, 1) * top
        if name in SHINE: w = .5 + .5 * np.cos(2 * math.pi * (t / FRAMES - np.add.outer(np.arange(N), np.arange(N)) / 32)); k = np.where(np.isin(g, ('4', '5')), 1, np.where(g == '3', w, 0))
        f = np.zeros((N, N, 4)); f[..., :3] = a[..., :3] if name in SHINE else a[..., :3] * .6 + 102; f[..., 3] = np.where((k > .35) & m, 255, 0); out.append(f)
    return a, np.concatenate(out)
# how each rock looks on average. The game draws these faces either whole or not at all, never half see-through, so the shadows are mixed with the rock's colour here
ROCKS = dict(stone=(126, 126, 126), deepslate=(80, 80, 83), netherrack=(98, 39, 39), end_stone=(220, 223, 160), beltrock=(85, 74, 101))
def inrock(a, rock):
    k = a[..., 3:] / 255; r = seed('rock', rock).rand(N, N, 1) * .12 + .94; o = np.zeros((N, N, 4)); o[..., :3] = a[..., :3] * k + np.array(ROCKS[rock]) * r * (1 - k); o[..., 3] = np.where(a[..., 3] > 45, 255, 0); return o
def raw(name, c=None):
    """a piece of it in the hand: a lump with broken faces, each catching the light its own way"""
    r = seed('piece', name, 3); p = colours(name); y, x = np.mgrid[0:16, 0:16] + .5; n = 7; turn = r.rand() * 6; edge = np.zeros((16, 16)); ang = np.arctan2(y - 8, x - 8)
    edge = 5.9 + .75 * np.sin(ang * 2 + turn) + .6 * np.sin(ang * 3 + turn * 2) + .35 * np.sin(ang * 5 + turn * 3); m = np.hypot(x - 8, (y - 8) * 1.1) < edge
    pts = np.array([(8 + math.cos(turn + i * 2 * math.pi / n) * 4.6, 8 + math.sin(turn + i * 2 * math.pi / n) * 4.2) for i in range(n)] + [(7.4 + r.rand(), 7.2 + r.rand())]); d = np.stack([np.hypot(x - q, y - w) for q, w in pts]); i = d.argmin(0); s = np.sort(d, 0)
    face = np.array([3.1 - ((q - 8) + (w - 8)) * .22 + (r.rand() - .5) * .9 for q, w in pts]); face[-1] = 3.9; v = face[i] - ((x - pts[i, 0]) + (y - pts[i, 1])) * .16; up = i != np.roll(i, (1, 0), (0, 1)); left = i != np.roll(i, (0, 1), (0, 1)); v += (up | left) * .8; q = np.pad(m, 1); rim = m & ~(q[:-2, 1:-1] & q[2:, 1:-1] & q[1:-1, :-2] & q[1:-1, 2:])
    v = np.where(rim & (x + y > 15), 1, np.where(rim, np.minimum(v, 3) - .8, v)); k = np.clip(np.round(v), 1, 5).astype(int); a = np.zeros((16, 16, 4))
    for j in range(1, 6): a[m & (k == j)] = (*p[str(j)], 255)
    a[rim & (x + y > 15), :3] *= .8; g = drawing(name); g = np.roll(g, (r.randint(16), r.randint(16)), (0, 1)); inside = m & ~rim
    for j in p:
        if j in 'ab' or name == 'uranium' and j in '45': a[inside & (g == j)] = (*p[j], 255)
    if name == 'uranium': a[inside & np.isin(g, ('1', '2'))] = (*p['1'], 255)
    return a
ALL = ART
