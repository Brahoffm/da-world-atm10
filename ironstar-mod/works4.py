"""The seven multiblocks of stage 4. Run by stage4.py; the helpers are in works.py. The three reactors are one shape in three sizes."""
def spot(cx, cz, r, a): return cx + r * math.cos(a), cz + r * math.sin(a)
def assembler():
    l = []; desk(l, 16); foot(l, 48, 48, 16); c = (24, 30); drum(l, *c, 17, 3, 6, 'e'); drum(l, *c, 15, 6, 11, 'P'); drum(l, *c, 17, 11, 13, 'n')
    for x in (1, 41): B(l, x, 3, 26, x + 6, 6, 47, 'h'); B(l, x + 1, 6, 36, x + 5, 40, 42, 's'); B(l, x + .5, 20, 35.5, x + 5.5, 24, 42.5, 'o'); chain(l, (x + 3, 38, 37), (x + (9 if x < 9 else -3), 43, 33), 2.4, 'w', 5)
    B(l, 1, 40, 28, 47, 45, 43, 'n', down='D'); B(l, 0, 41, 27, 48, 44, 28, 'h'); B(l, 16, 45, 31, 32, 47, 41, 'v'); drum(l, 24, 45, 2.6, 3, 34, 'k')                                        # the bridge
    for x in (4, 38): B(l, x, 6, 16, x + 6, 17, 24, 'P', up='d'); B(l, x + 1, 17, 17, x + 5, 18, 23, 'x')                                                                        # bins for shells and fuel
    ro = []; drum(ro, *c, 3.4, 13, 22, 'e'); drum(ro, *c, 2, 22, 27, 'w')
    for k in range(6): x, z = spot(*c, 10, k * math.pi / 3); drum(ro, x, z, 2.9, 13, 15, 'k'); B(ro, x - 1.3, 15, z - 1.3, x + 1.3, 26, z + 1.3, ('J', 'U', 'n')[k % 3]); B(ro, x - 1.7, 24.5, z - 1.7, x + 1.7, 26.5, z + 1.7, 'w')
    pr = []; drum(pr, 24, 30, 4.6, 33, 37, 'o'); drum(pr, 24, 30, 2.6, 37, 42, 'w'); [B(pr, 24 + dx - 1.2, 30, 30 - 1.2, 24 + dx + 1.2, 34, 31.2, 'k') for dx in (-9, 9)]; B(pr, 13, 34, 28.8, 35, 36, 31.2, 'n')
    lit = []; ring(lit, *c, 17.3, 11.6, 12.4, 'J')
    return l, [(ro, 'spin', 'y', (24, 0, 30), 3), (pr, 'bob', 'y', (0, 0, 0), 12), (lit, 'lit', 'y', (0, 0, 0), 0)]
def clash():
    l = []; desk(l, 48); foot(l, 112, 112, 48); B(l, 6, 3, 18, 106, 6, 108, 'u')
    for x, t, r, p in ((22, 'K', 'o', 'C'), (90, 'n', 'k', 'z')):                            # fire lies on the left, cold on the right
        roll(l, 'z', x, 28, 18, 24, 100, t); [roll(l, 'z', x, 28, 19, z, z + 4, r) for z in (28, 60, 92)]; roll(l, 'z', x, 28, 13.5, 22, 24, r); roll(l, 'z', x, 28, 11, 21.4, 22, 'd')
        for z in (34, 82): B(l, x - 14, 6, z, x + 14, 13, z + 7, 's'); B(l, x - 15, 6, z - 1, x + 15, 8, z + 8, 'h')
        for z in (44, 78): drum(l, x, z, 5, 45, 52, p); drum(l, x, z, 6, 52, 54, r); drum(l, x, z, 2.4, 54, 60, 'w')
        a = x + 14 if x < 56 else x - 14; b = 41 if x < 56 else 71; roll(l, 'x', 30, 62, 9, min(a, b), max(a, b), 'R'); chain(l, (x, 60, 78), (x, 72, 78), 3, 'A', 6); chain(l, (x, 72, 78), (56 + (x - 56) * .28, 72, 78), 3, 'A'); chain(l, (56 + (x - 56) * .28, 72, 78), (56 + (x - 56) * .2, 60, 72), 3, 'A', 8)
    c = (56, 62); drum(l, *c, 20, 6, 13, 'e'); drum(l, *c, 21, 9, 11, 'o'); drum(l, *c, 16, 13, 45, 'm'); drum(l, *c, 20, 45, 49, 'e'); drum(l, *c, 17, 49, 53, 'n')
    for k in range(8): x, z = spot(*c, 17, k * math.pi / 4 + .39); B(l, x - 1.6, 13, z - 1.6, x + 1.6, 45, z + 1.6, 'n')
    drum(l, *c, 12, 53, 65, 'k'); [drum(l, *c, 12.8, y, y + 1.5, 'e') for y in (55, 61)]
    for x in (49, 63): drum(l, x, 101, 5, 3, 66, 'W'); [drum(l, x, 101, 5.8, y, y + 2, 'o') for y in (18, 38, 58)]; drum(l, x, 101, 6.4, 66, 70, 'v')
    for x0, x1, z0, z1 in ((0, 9, 52, 60), (103, 112, 52, 60), (52, 60, 106, 112)): B(l, x0, 3, z0, x1, 11, z1, 'g'); B(l, max(0, x0 - 1), 3, z0 - 1, min(112, x1 + 1), 5, min(112, z1 + 1), 'D')
    fl = []; ring(fl, *c, 20, 68, 72, 'X'); drum(fl, *c, 4, 65, 75, 'o'); [chain(fl, (56 - 15 * math.cos(a), 70, 62 - 15 * math.sin(a)), (56 + 15 * math.cos(a), 70, 62 + 15 * math.sin(a)), 2.6, 's') for a in (0, math.pi / 3, 2 * math.pi / 3)]
    sw = [[], []]
    for k in range(34):
        for s, t in ((0, 'N'), (1, 'y')): x, z = spot(*c, 8.5 * math.sin(math.pi * (k + 3) / 40) + 2, k * .33 + s * math.pi); B(sw[0], x - 2, 14 + k * .88, z - 2, x + 2, 15.6 + k * .88, z + 2, t)
    lit = []; [roll(lit, 'z', x, 28, 10.4, 20.9, 21.4, t) for x, t in ((22, 'N'), (90, 'J'))]; drum(lit, *c, 3, 13.2, 44.8, 'J')
    return l, [(fl, 'spin', 'y', (56, 0, 62), 16), (sw[0], 'spin', 'y', (56, 0, 62), 9), (lit, 'lit', 'y', (0, 0, 0), 0)]
def beacon():
    l = []; desk(l, 16); foot(l, 48, 48, 16); c = (24, 30); drum(l, *c, 12, 3, 7, 'n'); drum(l, *c, 13, 7, 9, 'e'); drum(l, *c, 5, 9, 31, 'k'); [drum(l, *c, 6, y, y + 2, 'e') for y in (13, 20, 27)]
    for x, z in ((5, 17), (43, 17), (24, 46)): chain(l, (x, 5, z), (24 + (x - 24) * .36, 34, 30 + (z - 30) * .36), 3.6, 'e', 13); B(l, x - 4, 3, z - 3 if z < 40 else z - 5, x + 4, 6, z + 5 if z < 40 else z + 2, 'T')
    drum(l, *c, 9, 32, 34, 'n'); ring(l, *c, 11, 34, 37, 'e'); drum(l, *c, 4, 34, 38, 'g')
    ga, gb, le = [], [], []
    for k in range(28): a = k * math.pi / 14; B(ga, 24 + 15 * math.cos(a) - 1.7, 57 + 15 * math.sin(a) - 1.7, 28.6, 24 + 15 * math.cos(a) + 1.7, 57 + 15 * math.sin(a) + 1.7, 31.4, 'e' if k % 7 else 'T'); B(gb, 24 + 18.5 * math.cos(a) - 1.8, 55.8, 30 + 13.5 * math.sin(a) - 1.8, 24 + 18.5 * math.cos(a) + 1.8, 58.2, 30 + 13.5 * math.sin(a) + 1.8, 'n' if k % 7 else 'k')
    for k in range(-5, 6): r = 9.6 - abs(k) * 1.6; drum(le, *c, max(1, r), 57 + k * 2 - 1, 57 + k * 2 + 1, 'U' if k % 2 else 'd')
    lit = []; drum(lit, *c, 1.4, 38, 47, 'J'); drum(lit, *c, 5.4, 36.5, 38.4, 'J')
    return l, [(ga, 'spin', 'y', (24, 0, 30), 4), (gb, 'sway', 'x', (24, 57, 30), 2), (le, 'spin', 'y', (24, 0, 30), -7), (lit, 'lit', 'y', (0, 0, 0), 0)]
def gate():
    l = []; desk(l, 48); B(l, 0, 0, 14, 112, 15, 40, 'u'); B(l, 14, 15, 14, 98, 16, 40, 'n', up='v'); B(l, 0, 0, 40, 112, 8, 48, 'u', up='v'); B(l, 0, 0, 3, 48, 8, 14, 'u', up='v'); B(l, 64, 0, 3, 112, 8, 14, 'u', up='v')
    for side in (0, 1):
        f = (lambda a, b: (a, b)) if not side else (lambda a, b: (112 - b, 112 - a)); put = lambda a, b, y0, y1, z0, z1, t, **o: B(l, f(a, b)[0], y0, z0, f(a, b)[1], y1, z1, t, **o)
        put(1, 16, 15, 24, 11, 40, 'e'); put(2, 13, 24, 90, 14, 34, 'e'); put(3, 11, 28, 86, 13, 14, 'T'); put(13, 16, 24, 96, 17, 31, 'n'); put(0, 15, 90, 97, 12, 37, 'e')
        for y in (34, 54, 74): put(1, 15, y, y + 5, 12.4, 35, 'k'); put(15, 18, y - 1, y + 6, 20, 28, 'M')
        for a, b, y in ((16, 30, 88), (16, 25, 80), (16, 21, 72)): put(a, b, y, y + 8, 17, 31, 'n')
        for a, b, y in ((16, 26, 16), (16, 20, 24)): put(a, b, y, y + 8, 17, 31, 'n')
        x = 8 if not side else 104; drum(l, x, 41, 6.4, 8, 84, 'W'); [drum(l, x, 41, 7, y, y + 3, 'o') for y in (12, 44, 78)]; put(6, 10, 18, 42, 47.4, 47.9, 'f'); drum(l, x, 41, 3, 84, 92, 'A')
    B(l, 0, 97, 13, 112, 107, 36, 'e'); B(l, 16, 95, 17, 96, 97, 31, 'n'); B(l, 10, 99, 12, 102, 104, 13, 'T'); B(l, 30, 107, 15, 82, 110, 34, 'n', up='v'); roll(l, 'z', 56, 101, 10, 9, 37, 'o'); roll(l, 'z', 56, 101, 7, 8, 9, 'd')
    for x in (22, 88): drum(l, x, 25, 5, 107, 112, 'k')
    ve = []; B(ve, 16, 16, 23.6, 96, 96, 24.4, 'p'); lit = []; roll(lit, 'z', 56, 101, 6, 7.4, 8, 'J')
    for side in (0, 1):
        for y in (34, 54, 74): x0, x1 = (18, 18.6) if not side else (93.4, 94); B(lit, x0, y, 21, x1, y + 5, 27, 'J')
    sh = []
    for k in range(10): a = k * math.pi / 5; x, y = 56 + 33 * math.cos(a), 56 + 33 * math.sin(a); B(sh, x - 2.4, y - 2.4, 21, x + 2.4, y + 2.4, 27, 'U' if k % 2 else 'e')
    return l, [(ve, 'lit', 'y', (0, 0, 0), 0), (lit, 'lit', 'y', (0, 0, 0), 0), (sh, 'spin', 'z', (56, 56, 24), 1.5)]
def reactor(n):
    def make():
        l = []; W = (n + 2) * 16; s = W / 80; o = (n + 2) // 2 * 16; cx, cz = W / 2, (W + 13) / 2; R = (W - 13) / 2 - .5; Y0, Y1 = 22 * s, 58 * s; r0 = rng('ice', n); mid = o + 8; c = (cx, cz)
        desk(l, o); foot(l, W, W, o); drum(l, *c, R, 3, 9 * s, 'u'); drum(l, *c, R * .96, 9 * s, 16 * s, 'u'); drum(l, *c, R, 16 * s, 18.5 * s, 'n'); drum(l, *c, R * .88, 18.5 * s, Y0, 'e')
        drum(l, *c, R * .8, Y0, Y1, 'm'); drum(l, *c, R * .76, Y0, Y0 + 1, 'z'); drum(l, *c, R * .85, Y1, 62 * s, 'n'); drum(l, *c, R * .7, 62 * s, 67 * s, 'e'); drum(l, *c, R * .5, 67 * s, 71 * s, 'n'); drum(l, *c, R * .52, 68.5 * s, 69.5 * s, 'o')
        for k in range(8):                                                                   # ribs that lean in over the crown
            for j in range(13): t = j / 12; x, z = spot(*c, R * (.96 - .46 * t ** 4), k * math.pi / 4 + .3927); w = (2.9 - .8 * t) * s; y = 13 * s + 57 * s * t; B(l, x - w, y, z - w, x + w, y + 5 * s, z + w, 'n' if j % 4 else 'k')
        for x in (8 * s, W - 8 * s):                                                         # four coolers in the corners
            for z in (13 + 7 * s, W - 7.5 * s):
                drum(l, x, z, 6 * s, 3, 40 * s, 'k'); [drum(l, x, z, 6.8 * s, y * s, y * s + 2 * s, 'e') for y in (5, 16, 27, 38)]; drum(l, x, z, 4 * s, 40 * s, 44 * s, 'v'); q = [(x, 44 * s, z), (x + (cx - x) * .2, 56 * s, z + (cz - z) * .2), (x + (cx - x) * .5, 65 * s, z + (cz - z) * .5)]; [chain(l, a, b, 3 * s, 'A') for a, b in zip(q, q[1:])]
        g = 1.2 * R / n; at = [(cx + (i - (n - 1) / 2) * g, cz + (j - (n - 1) / 2) * g) for i in range(n) for j in range(n)]; ro, lit, bob, top, ice = [], [], [], [], []
        for x, z in at: w = g * .2; B(l, x - w, Y0 + 1, z - w, x + w, Y1, z + w, 'd'); w = g * .32; B(l, x - w, Y0 + 1, z - w, x + w, Y0 + 5 * s, z + w, 'w'); B(l, x - w, Y1 - 4 * s, z - w, x + w, Y1, z + w, 'w')
        for k, (x, z) in enumerate(at): w = g * .24; B(lit, x - w, Y0 + 5 * s, z - w, x + w, Y1 - 4 * s, z + w, 'J' if k % 2 else 'U')
        ring(lit, *c, R * .71, 63.6 * s, 65.2 * s, 'J')
        for k in range(6): x, z = spot(*c, R * .3, k * math.pi / 3); B(bob, x - 1.6 * s, 70 * s, z - 1.6 * s, x + 1.6 * s, 76 * s, z + 1.6 * s, 'w'); B(bob, x - 2.6 * s, 74 * s, z - 2.6 * s, x + 2.6 * s, 76.4 * s, z + 2.6 * s, 'o')
        drum(top, *c, R * .13, 71 * s, 78 * s, 'k'); [chain(top, (*spot(cx, 0, 0, a)[:1], 77 * s, cz), (cx + R * .46 * math.cos(a), 77 * s, cz + R * .46 * math.sin(a)), 2.2 * s, 'X') for a in (k * math.pi / 2 for k in range(4))]
        drum(ice, *c, R * .83, Y0, Y0 + 9 * s, 'z'); drum(ice, *c, R * .88, Y1 - 1, 63 * s, 'z')
        for k in range(22): x, z = spot(*c, R * .86, k * 2 * math.pi / 22); h = (5 + r0.rand() * 20) * s; w = (1.1 + r0.rand() * 1.3) * s; B(ice, x - w, Y1 - h, z - w, x + w, Y1, z + w, 'z'); B(ice, x - w * .5, Y1 - h - 4 * s, z - w * .5, x + w * .5, Y1 - h, z + w * .5, 'z')
        for k in range(20): x, z = spot(*c, R * (.92 + r0.rand() * .12), k * 2 * math.pi / 20 + .1); h = (6 + r0.rand() * 14) * s; w = (2 + r0.rand() * 2.4) * s; B(ice, x - w, 3, z - w, x + w, h, z + w, 'z'); B(ice, x - w * .55, h, z - w * .55, x + w * .55, h + 6 * s, z + w * .55, 'z')
        port(l, 0, W, mid, 'j'); B(l, W - 10, 3, mid - 4, W, 11, mid + 4, 'g'); B(l, W - 11, 3, mid - 5, W - .5, 5, mid + 5, 'D'); B(l, mid - 4, 3, W - 8, mid + 4, 11, W, 'g'); B(l, mid - 5, 3, W - 8, mid + 5, 5, W - .5, 'D')
        return l, [(lit, 'lit', 'y', (0, 0, 0), 0), (bob, 'bob', 'y', (0, 0, 0), 5), (top, 'spin', 'y', (cx, 0, cz), 6), (ice, 'ice', 'y', (0, 0, 0), 0)]
    return make
def sized(n, night, glass, husk, ex, water): w = n + 2; m = w // 2; return reactor(n), (w, w, w), {'b': [(0, 0, m)], 'power': [(w - 1, 0, m), (m, 0, w - 1)]}, {'nightsteel_ingot': night, 'gloamglass': glass, 'husk_bricks': husk, 'heat_exchanger': ex, 'duskwater_bucket': water}
WORKS3.update(rod_assembler=(assembler, (3, 3, 3), {}, {'dusk_processor': 1, 'pressure_casing': 8, 'hydraulic_piston': 4, 'nightsteel_ingot': 8}), clash_generator=(clash, (7, 7, 5), {'power': [(0, 0, 3), (6, 0, 3), (3, 0, 6)]}, {'dusk_processor': 2, 'heat_exchanger': 8, 'melt_tank': 8, 'twinstone': 32, 'gloamglass': 16}),
 dusk_beacon=(beacon, (3, 3, 5), {}, {'dusk_lens': 2, 'shadesteel_ingot': 6, 'cold_core': 1, 'memory_chip': 2}), launch_gate=(gate, (7, 3, 7), {}, {'dusk_processor': 4, 'shadesteel_ingot': 32, 'dusk_lens': 8, 'twinstone': 64, 'cold_core': 2}),
 cold_reactor=sized(3, 24, 16, 32, 4, 1), large_reactor=sized(5, 48, 32, 64, 8, 2), grand_reactor=sized(7, 96, 64, 128, 16, 4))
