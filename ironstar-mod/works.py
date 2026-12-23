"""The ten multiblocks of stage 3: shapes, models, ports, parts and works.json. Run by stage3.py.
Sizes in sixteenths from the front left corner. B() is a box; cut() (stage2.py) slices the whole into cells."""
def B(l, x0, y0, z0, x1, y1, z1, t, **own): l.append(((x0, y0, z0), (x1, y1, z1), t, own))
def drum(l, cx, cz, r, y0, y1, t, **own):
    """an eight-sided upright cylinder in strips that don't overlap"""
    c, m = r * .41, r * .74
    B(l, cx - r, y0, cz - c, cx + r, y1, cz + c, t, **own)
    for a, b, w in ((c, m, m), (m, r, c)): B(l, cx - w, y0, cz - b, cx + w, y1, cz - a, t, **own); B(l, cx - w, y0, cz + a, cx + w, y1, cz + b, t, **own)
def roll(l, ax, u, v, r, a0, a1, t):
    """the same lying down; ax x: u is y, v is z; ax z: u is x, v is y"""
    c, m = r * .41, r * .74
    for p0, p1, q0, q1 in ((-r, r, -c, c), (-m, m, -m, -c), (-m, m, c, m), (-c, c, -r, -m), (-c, c, m, r)): B(l, a0, u + p0, v + q0, a1, u + p1, v + q1, t) if ax == 'x' else B(l, u + p0, v + q0, a0, u + p1, v + q1, a1, t)
def ring(l, cx, cz, r, y0, y1, t, **own):
    """a hollow one, wall about a quarter of r"""
    c, m = r * .41, r * .74
    for s in (-1, 1):
        a, b = sorted((s * m, s * r)); B(l, cx - c, y0, cz + a, cx + c, y1, cz + b, t, **own); B(l, cx + a, y0, cz - c, cx + b, y1, cz + c, t, **own)
        for q in (-1, 1): (x0, x1), (z0, z1) = sorted((s * c, s * m)), sorted((q * c, q * m)); B(l, cx + x0, y0, cz + z0, cx + x1, y1, cz + z1, t, **own)
def chain(l, p, q, w, t, n=None):
    """a slanted bar from p to q, in cubes"""
    n = n or max(2, round(max(abs(q[k] - p[k]) for k in range(3)) / (w * .75)))
    for k in range(n + 1): x, y, z = (p[i] + (q[i] - p[i]) * k / n for i in range(3)); B(l, x - w / 2, y - w / 2, z - w / 2, x + w / 2, y + w / 2, z + w / 2, t)
def desk(l, o):
    B(l, o + 1, 0, 1, o + 15, 2, 13, 'h'); B(l, o + 2, 2, 3, o + 14, 13, 12, 'P', north=full('F')); B(l, o + 1, 2, 2, o + 2, 14, 13, 'o'); B(l, o + 14, 2, 2, o + 15, 14, 13, 'o'); B(l, o + 1, 14, 2, o + 15, 15, 13, 'D'); B(l, o + 2, 13, 2, o + 14, 14, 12, 's')
    for x in (3, 11): B(l, o + x, 15, 5, o + x + 2, 16, 7, 'L')
def DESK(o): l = []; desk(l, o); return cut(l, 0, 0, 0)
def port(l, side, w, z, t, y=3):
    """a flanged pipe end at the left (0) or right (1), low enough for a pipe on the ground"""
    f = (lambda a, b: (a, b)) if not side else (lambda a, b: (w - b, w - a)); x0, x1 = f(2, 10); B(l, x0, y, z - 4, x1, y + 8, z + 4, 'A'); x0, x1 = f(.5, 2); B(l, x0, y - 2, z - 6, x1, y + 10, z + 6, t); x0, x1 = f(0, .5); B(l, x0, y + 1, z - 3, x1, y + 7, z + 3, 'd')
def foot(l, w, d, o): B(l, 0, 0, 13, w, 3, d, 's', up='v'); B(l, 0, 0, 3, o, 3, 13, 's', up='v'); B(l, o + 16, 0, 3, w, 3, 13, 's', up='v')

def separator():
    l = []; desk(l, 16); foot(l, 48, 48, 16)
    for x in (1, 43):
        for z in (14, 43): B(l, x, 3, z, x + 4, 12, z + 4, 'o'); B(l, x, 12, z, x + 4, 84, z + 4, 's')
    for y in (33, 64): B(l, 1, y, 14, 47, y + 2, 47, 'v'); B(l, 0, y - .5, 13, 48, y + 2.5, 14, 'h')
    drum(l, 24, 31, 13, 3, 26, 'P'); drum(l, 24, 31, 14, 8, 10, 'R'); drum(l, 24, 31, 14, 20, 22, 'R'); drum(l, 24, 31, 9, 26, 31, 'P')
    B(l, 17, 17, 9, 31, 28, 18, 'o', north='v'); B(l, 22, 28, 11, 26, 30, 14, 'w')            # the filter box
    for x in (13, 35):                                                                      # two cyclones over the pot
        for k in range(7): drum(l, x, 31, 3.4 + k * .95, 35 + k * 3.4, 38.4 + k * 3.4, 'W')
        drum(l, x, 31, 10, 58.8, 63, 'M'); drum(l, x, 31, 6, 66, 78, 'c'); drum(l, x, 31, 7, 70, 72, 'b'); drum(l, x, 31, 3, 78, 83, 'A')
    roll(l, 'x', 82, 31, 3, 13, 35, 'A'); drum(l, 24, 31, 8, 79, 87, 'P'); drum(l, 24, 31, 5, 87, 91, 'M'); B(l, 23, 91, 30, 25, 94, 32, 'w')
    port(l, 0, 48, 31, 'a'); port(l, 1, 48, 31, 'j')
    fan = []; [chain(fan, (24, 94, 31), (24 + 12 * math.cos(a), 94, 31 + 12 * math.sin(a)), 2.2, 'X') for a in (k * math.pi / 3 for k in range(6))]; B(fan, 22, 93, 29, 26, 96, 33, 'o')
    lit = []; [B(lit, x0, 13, z0, x1, 18, z1, 'J') for x0, x1, z0, z1 in ((20, 28, 17.6, 18.2), (10.6, 11.2, 27, 35), (36.8, 37.4, 27, 35))]
    return l, [(fan, 'spin', 'y', (24, 0, 31), 9), (lit, 'lit', 'y', (0, 0, 0), 0)]
def still():
    l = []; desk(l, 16); foot(l, 48, 48, 16); B(l, 7, 3, 14, 41, 12, 47, 'Y')
    for x in (9, 35): B(l, x, 4.5, 13.4, x + 4, 10, 14.4, 'd')
    for y0, y1, r in ((12, 15, 14), (15, 19, 16), (19, 27, 16.6), (27, 30, 15.5), (30, 33, 13), (33, 36, 10), (36, 40, 8)): drum(l, 24, 31, r, y0, y1, 'c')
    drum(l, 24, 31, 16.99, 22, 24, 'b'); drum(l, 24, 31, 6, 40, 100, 'P')
    for k in range(5): y = 43 + k * 11; drum(l, 24, 31, 9.5, y, y + 5, 'c'); drum(l, 24, 31, 10.2, y + 2, y + 3, 'b')
    drum(l, 24, 31, 4, 100, 107, 'c'); roll(l, 'x', 106, 31, 3, 24, 43, 'c'); drum(l, 41, 31, 3, 66, 109, 'c'); drum(l, 41, 31, 6.6, 34, 66, 'W'); [drum(l, 41, 31, 7, y, y + 2, 'R') for y in (36, 49, 62)]; drum(l, 41, 31, 2.4, 9, 34, 'c')          # the swan's neck and the cooler
    B(l, 3, 38, 28, 9, 82, 34, 'G'); B(l, 4.6, 39, 29.6, 7.4, 66, 32.4, 'f'); [B(l, 2.5, y, 27.5, 18.5, y + 2, 34.5, 's') for y in (36, 82)]                                                                                                    # the sight glass
    B(l, 13, 60, 18, 35, 61, 25, 'v'); [B(l, x, 61, 18, x + 1, 68, 19, 'o') for x in (13, 23.5, 34)]; B(l, 13, 67, 18, 35, 68, 19, 'o')
    port(l, 0, 48, 31, 'a'); port(l, 1, 48, 31, 'j')
    fl = []; B(fl, 3.8, 66, 28.8, 8.2, 69, 33.2, 'o'); lit = []; [B(lit, x, 5, 13.1, x + 4, 9.6, 13.7, 'V') for x in (9, 35)]; [B(lit, x, 5, z, x + .6, 9.6, z + 5, 'V') for x in (6.6, 40.8) for z in (18, 38)]
    return l, [(fl, 'bob', 'y', (0, 0, 0), 4), (lit, 'lit', 'y', (0, 0, 0), 0)]
def turbine():
    l = []; desk(l, 16); foot(l, 48, 48, 16); c = (24, 30)
    for sx in (-1, 1):
        for sz in (-1, 1): chain(l, (24 + sx * 21, 4, 30 + sz * 15.5), (24 + sx * 11, 46, 30 + sz * 11), 4, 'o', 12)
    for y0, y1, r in ((7, 10, 16), (10, 13, 14.5), (13, 17, 13), (17, 22, 11.5)): drum(l, *c, r, y0, y1, 'K')
    drum(l, *c, 10, 22, 44, 'P')
    for k in range(6): a = k * math.pi / 3 + .52; drum(l, 24 + 11 * math.cos(a), 30 + 11 * math.sin(a), 3.2, 24, 41, 'c')
    for y0, y1, r, t in ((44, 47, 12.5, 'R'), (47, 53, 11.5, 'W'), (53, 55, 13, 'M'), (55, 61, 12.5, 'W'), (61, 63, 14.5, 'M'), (63, 69, 14, 'W'), (69, 72, 16, 'R')): drum(l, *c, r, y0, y1, t)
    ring(l, *c, 17.5, 72, 84, 'P'); ring(l, *c, 18, 84, 87, 'o'); B(l, 30, 24, 40, 40, 38, 47, 'P', south='v'); B(l, 8, 24, 40, 18, 38, 47, 'P', south='v')
    for x0, x1, z0, z1 in ((0, 8, 26, 34), (40, 48, 26, 34), (20, 28, 42, 48)): B(l, x0, 3, z0, x1, 9, z1, 'D'); B(l, max(x0, 1), 5, z0 + 2 if x0 != 20 else z0, min(x1, 47), 11, z1 - 2 if x0 != 20 else 47, 'g')
    fan = []; [chain(fan, (24, 78, 30), (24 + 12 * math.cos(a), 78 + 1.5, 30 + 12 * math.sin(a)), 2.6, 'X') for a in (k * math.pi / 4 for k in range(8))]; [drum(fan, 24, 30, r, y, y + 2, 'o' if k == 1 else 'w') for k, (y, r) in enumerate(((76, 4), (78, 4), (80, 3), (82, 1.6)))]
    lit = []; drum(lit, *c, 10.4, 29, 34, 'V'); drum(lit, *c, 12.5, 6.4, 7, 'V')
    return l, [(fan, 'spin', 'y', (24, 0, 30), 24), (lit, 'lit', 'y', (0, 0, 0), 0)]
def station():
    l = []; desk(l, 16); foot(l, 48, 48, 16); drum(l, 24, 30, 5, 3, 20, 'P'); drum(l, 24, 30, 3.4, 20, 58, 'W'); [drum(l, 24, 30, 4.4, y, y + 2, 'o') for y in (20, 34, 48)]; drum(l, 24, 30, 6, 55, 59, 'M')
    for x, z in ((6, 17), (42, 17), (24, 46)): chain(l, (x, 4, z), (24 + (x - 24) * .1, 46, 30 + (z - 30) * .1), 3, 's', 14); B(l, x - 3, 3, z - 2 if z < 40 else z - 4, x + 3, 5, z + 4 if z < 40 else z + 2, 'h')
    B(l, 2, 3, 30, 14, 15, 46, 'P', west='v'); B(l, 3, 15, 31, 13, 16, 45, 'O'); B(l, 3, 16, 43, 4, 34, 44, 'w'); B(l, 1.5, 34, 41.5, 5.5, 36, 45.5, 'g')                                                         # a recorder with an aerial
    for z in (31, 44): B(l, 38, 3, z, 40, 34, z + 2, 's')
    B(l, 36, 32, 30, 46, 35, 47, 'h'); B(l, 36, 3, 32, 47, 5, 45, 'K')
    th = []; B(th, 40, 14, 37, 43, 32, 40, 'w'); B(th, 36.5, 9, 34, 46.5, 18, 43, 'o')         # the weight that thumps the ground
    dish = []                                                                              # a curved dish on edge, with its horn on a boom
    for k in range(-5, 6):
        x = k * 3.8; z = 31 - abs(k) ** 1.7 * .62; h = 9.5 - abs(k) * 1.05; B(dish, 24 + x - 1.95, 68 - h, z, 24 + x + 1.95, 68 + h, z + 3.4, 'W'); B(dish, 24 + x - 1.95, 67, z + 3.4, 24 + x + 1.95, 69, z + 5, 'o')
    B(dish, 22, 59, 28, 26, 66, 33, 'P'); chain(dish, (24, 62, 28), (24, 68, 15), 1.6, 'w', 9); B(dish, 22, 66, 12, 26, 70, 16, 'g'); lit = []; B(lit, 23, 78, 31, 25, 80, 33, 'V'); B(lit, 22.5, 66.5, 16, 25.5, 69.5, 16.6, 'J')
    return l, [(dish, 'spin', 'y', (24, 0, 30), 1.6), (th, 'bob', 'y', (0, 0, 0), 14), (lit, 'spin', 'y', (24, 0, 30), 1.6)]
def room():
    l = []; desk(l, 32); B(l, 0, 0, 13, 80, 2, 48, 's', up='v'); B(l, 0, 0, 2, 32, 2, 13, 's', up='h'); B(l, 48, 0, 2, 80, 2, 13, 's', up='h')
    for o in (16, 48): B(l, o + 1, 2, 5, o + 15, 11, 13, 'P'); B(l, o + 1, 11, 4, o + 15, 13, 14, 'D', up='O'); B(l, o + 3, 13, 11, o + 13, 14, 13, 'o')       # the wings of the desk
    B(l, 0, 2, 42, 80, 40, 48, 'P'); B(l, 3, 8, 41, 77, 38, 42, 'D')
    for x in (0, 76): B(l, x, 2, 38, x + 4, 40, 42, 'o'); B(l, x, 2, 4, x + 4, 40, 8, 's'); B(l, x + 1, 2, 8, x + 3, 14, 38, 'W') if x else None; B(l, x + 1.5, 14, 8, x + 2.5, 40, 38, 'G') if x else None
    B(l, 0, 40, 2, 80, 43, 48, 'P', down='D', up='s'); B(l, 0, 39, 1, 80, 44, 2, 'h'); [B(l, x, 39, 14, x + 10, 40, 30, 'J') for x in (14, 56)]; B(l, 8, 43, 30, 24, 45, 44, 'D', up='v')
    B(l, 58, 43, 36, 60, 48, 38, 'w'); B(l, 66, 43, 24, 74, 46, 36, 'W'); B(l, 2, 2, 14, 10, 24, 22, 'K', south='v', east='v') if False else None
    lit = []
    for x, y, w, h, t in ((5, 24, 22, 12, 'O'), (29, 20, 22, 16, 'J'), (53, 24, 22, 12, 'O'), (5, 10, 14, 12, 'J'), (21, 10, 6, 12, 'V'), (53, 10, 6, 12, 'V'), (61, 10, 14, 12, 'J'), (29, 10, 22, 8, 'O')): B(lit, x, y, 40.6, x + w, y + h, 40.9, t, north=full(t)); B(l, x, y, 40.9, x + w, y + h, 41, 'd')
    return l, [(lit, 'lit', 'y', (0, 0, 0), 0)]
def depot():
    l = []; desk(l, 32); B(l, 0, 0, 13, 80, 2, 80, 's', up='v'); B(l, 2, 0, 3, 32, 2, 13, 'h'); B(l, 48, 0, 3, 78, 2, 13, 'h')
    for x in (4, 70):
        for z in (14, 72): B(l, x, 2, z, x + 6, 10, z + 6, 'h'); B(l, x, 10, z, x + 6, 56, z + 6, 's')
        B(l, x, 56, 10, x + 6, 61, 80, 'o'); B(l, x + 1, 61, 10, x + 5, 62, 80, 'w')
    B(l, 10, 57, 74, 70, 61, 78, 's'); B(l, 2, 61.5, 46, 78, 63, 80, 'P', down='D'); [B(l, x, 63, 46, x + 2, 64, 80, 's') for x in (10, 30, 48, 68)]
    for y, t in ((14, 'W'), (38, 'P')): roll(l, 'x', y, 66, 10.5, 12, 68, t); [roll(l, 'x', y, 66, 11.4, x, x + 3, 'R') for x in (16, 38, 61)]; [B(l, x, y - 12, 62, x + 4, y - 9, 70, 's') for x in (18, 58)]
    B(l, 12, 25, 63, 68, 27.5, 69, 's')
    for k, (x, z, h) in enumerate(((14, 26, 2), (30, 24, 1), (52, 26, 2), (15, 41, 1), (33, 42, 1), (53, 42, 2))):                                                                                                                  # what is in store
        for y in range(h): B(l, x + (k + y) % 2, 2 + y * 13, z, x + 13 + (k + y) % 2, 14.6 + y * 13, z + 13, ('x', 'Z', 'P')[(k + y * 2) % 3])
    for side, t in ((0, 'o'), (1, 'l')):                                                    # the two docks
        f = (lambda a, b: (a, b)) if not side else (lambda a, b: (80 - b, 80 - a))
        for z in (18, 38, 58): x0, x1 = f(0, 4); B(l, x0, 2, z - 1, x1, 30, z + 3, t)
        x0, x1 = f(0, 4); B(l, x0, 30, 17, x1, 34, 61, t); x0, x1 = f(1.5, 3); B(l, x0, 14, 21, x1, 30, 58, 'v'); x0, x1 = f(0, 12); B(l, x0, 2, 21, x1, 4, 58, 'r')
    br = []; B(br, 6, 58, 32, 74, 61, 40, 's'); B(br, 34, 53, 31, 46, 58, 41, 'o'); hook = []; B(hook, 39.3, 38, 35.3, 40.7, 54, 36.7, 'r'); B(hook, 37, 35, 33, 43, 39, 39, 'h'); B(hook, 33, 23, 29, 47, 35, 43, 'x', up='Z')
    return l, [(br, 'none', 'y', (0, 0, 0), 0), (hook, 'sway', 'z', (40, 54, 36), 1.5)]
def spinner():
    l = []; desk(l, 16); foot(l, 48, 48, 16); c = (24, 30); ring(l, *c, 17.5, 3, 15, 'W'); ring(l, *c, 18, 15, 17, 'M'); drum(l, *c, 13, 3, 7, 'D')
    for x in (2, 42):
        for z in (14, 43): B(l, x, 3, z, x + 4, 50, z + 4, 's'); B(l, x - .5, 20, z - .5, x + 4.5, 24, z + 4.5, 'o')
    B(l, 2, 50, 14, 46, 53, 47, 'P', down='D'); B(l, 0, 49, 13, 48, 53, 14, 'h'); drum(l, *c, 9, 53, 60, 'o'); drum(l, *c, 9.6, 55, 57, 'Q'); drum(l, *c, 6, 60, 63, 'v'); B(l, 37, 53, 36, 45, 60, 45, 'P', south='v')
    for x in (3, 44): B(l, x, 26, 18, x + 1, 27, 43, 'o'); B(l, x, 34, 18, x + 1, 35, 43, 'o')
    ro = []; drum(ro, *c, 2.6, 7, 50, 'w'); B(ro, 11, 38, 28, 37, 41, 32, 's'); B(ro, 22, 38, 17, 26, 41, 28, 's'); B(ro, 22, 38, 32, 26, 41, 43, 's'); drum(ro, *c, 5, 36, 43, 'M')
    for dx, dz in ((10.5, 0), (-10.5, 0), (0, 10.5), (0, -10.5)): drum(ro, 24 + dx, 30 + dz, 3.9, 19, 38, 'P'); drum(ro, 24 + dx, 30 + dz, 4.1, 24, 32, 'U'); drum(ro, 24 + dx, 30 + dz, 3, 16, 19, 'K')
    lit = []; drum(lit, *c, 12.6, 7, 8, 'U')
    return l, [(ro, 'spin', 'y', (24, 0, 30), 21), (lit, 'lit', 'y', (0, 0, 0), 0)]
def arckiln():
    l = []; desk(l, 32); foot(l, 80, 80, 32); c = (40, 45)
    for y0, y1, r, t in ((3, 8, 31, 'K'), (8, 22, 30, 'Y'), (22, 25, 31, 'K'), (25, 34, 28.5, 'Y'), (34, 37, 29.5, 'K'), (37, 40, 24, 'P'), (40, 42, 17, 'D')): drum(l, *c, r, y0, y1, t)
    B(l, 28, 17, 11, 52, 32, 20, 'K'); B(l, 26, 31, 9, 54, 34, 20, 'R'); B(l, 30, 19, 10.6, 50, 30, 11, 'd'); [B(l, 29.5 + k * 5, 18, 10, 31 + k * 5, 31, 10.6, 's') for k in range(5)]                                                         # the mouth and its grate
    P3 = ((40, 34), (30, 52), (50, 52))
    for x, z in P3: drum(l, x, z, 5.4, 40, 45, 'M'); drum(l, x, z, 6, 69, 73, 'g')
    for x in (3, 69):
        B(l, x, 3, 60, x + 8, 73, 72, 's', south='v'); B(l, x - 1, 3, 59, x + 9, 8, 73, 'h')
        for y in (14, 29, 44): roll(l, 'z', x + 4, y + 5, 5.6, 52, 60, 'Q'); B(l, x + 3, y + 4, 50.5, x + 5, y + 6, 52, 'g')
    B(l, 3, 73, 47, 77, 78, 57, 'o'); B(l, 3, 73, 57, 11, 78, 72, 'o'); B(l, 69, 73, 57, 77, 78, 72, 'o'); B(l, 36, 73, 29, 44, 78, 47, 'o'); B(l, 35, 72.5, 28, 45, 79, 30, 'h')
    for s in (-1, 1): chain(l, (40 + s * 14, 71, 52), (40 + s * 29, 58, 56), 2, 'r', 12)
    port(l, 0, 80, 40, 'a')
    el3 = []; [drum(el3, x, z, 3.8, 41, 69, 'd') for x, z in P3]; [drum(el3, x, z, 4.2, y, y + 1.4, 'K') for x, z in P3 for y in (50, 60)]
    lit = []; B(lit, 30, 19, 10.2, 50, 30, 10.7, 'V'); zig = lambda a, b, s: [chain(lit, tuple(p), tuple(q), 1.1, 'J') for p, q in zip(s, s[1:])]; r = rng('arc')
    for i in range(3):
        (x0, z0), (x1, z1) = P3[i], P3[(i + 1) % 3]
        for y in (47, 55): zig(0, 0, [(x0 + (x1 - x0) * k / 5, y + (r.rand() * 5 - 2.5 if 0 < k < 5 else 0), z0 + (z1 - z0) * k / 5 + (r.rand() * 3 - 1.5 if 0 < k < 5 else 0)) for k in range(6)])
    drum(lit, *c, 13, 42, 42.6, 'V')
    return l, [(el3, 'bob', 'y', (0, 0, 0), 5), (lit, 'lit', 'y', (0, 0, 0), 0)]
def meltforge():
    l = []; desk(l, 32); foot(l, 80, 80, 32); c = (40, 45); drum(l, *c, 31, 3, 10, 'C'); ring(l, *c, 30, 10, 22, 'C'); ring(l, *c, 31, 22, 25, 'K'); drum(l, *c, 21.8, 10, 18, 'B')
    for k in range(8): a = k * math.pi / 4 + .39; drum(l, 40 + 30.5 * math.cos(a), 45 + 28.5 * math.sin(a), 2, 6, 24, 'Q') if math.sin(a) > -.8 else None
    for sx in (-1, 1):
        for sz in (-1, 1):                                                                   # four claws that lean in over the pool
            p = [(33 - 25 * t ** 2.6, 3 + 50 * t ** .8) for t in (k / 13 for k in range(14))]
            for k, (r, y) in enumerate(p): w = 5 - k * .16; x, z = 40 + sx * r, 45 + sz * min(r, 30); B(l, x - w, y - (0 if k == 0 else 2.6), z - w, x + w, y + 3.4, z + w, 'K' if k % 5 else 'o')
            B(l, 40 + sx * 33 - 6, 3, 45 + sz * 28 - 6, 40 + sx * 33 + 6, 7, 45 + sz * 28 + 6, 'h')
    drum(l, *c, 13, 52, 58, 'K'); drum(l, *c, 14, 54, 56, 'o'); drum(l, *c, 8, 58, 63, 'P'); drum(l, *c, 5, 46, 52, 'M'); B(l, 2, 3, 38, 12, 13, 54, 'P', west='v') if False else None
    port(l, 0, 80, 40, 'a'); lit = []; drum(lit, *c, 21.6, 18, 19.2, 'N'); drum(lit, *c, 2.6, 19, 46, 'N'); drum(lit, *c, 5, 19.2, 20.4, 'N')
    return l, [(lit, 'lit', 'y', (0, 0, 0), 0)]
def meltgen():
    l = []; desk(l, 16); foot(l, 48, 48, 16); c = (20, 31); drum(l, *c, 14, 3, 9, 'C'); drum(l, *c, 15, 9, 12, 'K'); drum(l, *c, 11, 12, 54, 'G'); drum(l, *c, 7.6, 12, 54, 'B'); [drum(l, *c, 12, y, y + 3, 'K') for y in (25, 39)]; drum(l, *c, 15, 54, 58, 'K'); drum(l, *c, 12, 58, 61, 'P')
    for a in (.785, 2.356, 3.927, 5.498): x, z = 20 + 13.4 * math.cos(a), 31 + 13.4 * math.sin(a); B(l, x - 1.5, 12, z - 1.5, x + 1.5, 54, z + 1.5, 'o'); drum(l, 20 + 7 * math.cos(a), 31 + 7 * math.sin(a), 3.4, 61, 70, 'M')
    B(l, 37, 3, 28, 39, 32, 34, 's'); B(l, 45, 3, 28, 47, 32, 34, 's'); B(l, 31, 28.5, 29.5, 48, 31.5, 32.5, 'w'); B(l, 33, 24, 24, 37, 37, 38, 'P'); B(l, 36, 3, 40, 47, 14, 47, 'Q', south='v')
    for x0, x1, z0, z1 in ((0, 6, 27, 35), (42, 48, 20, 27), (16, 24, 44, 48)): B(l, x0, 3, z0, x1, 11, z1, 'g'); B(l, max(0, x0 - 1), 3, z0 - 1, min(48, x1 + 1), 5, min(48, z1 + 1), 'D')
    wh = []
    for k in range(20): a = k * math.pi / 10; y, z = 30 + 12.6 * math.sin(a), 31 + 12.6 * math.cos(a); B(wh, 40.5, y - 2.2, z - 2.2, 43.5, y + 2.2, z + 2.2, 'M' if k % 5 else 'o')
    for a in (0, math.pi / 3, 2 * math.pi / 3): chain(wh, (42, 30 - 11 * math.sin(a), 31 - 11 * math.cos(a)), (42, 30 + 11 * math.sin(a), 31 + 11 * math.cos(a)), 2, 's')
    B(wh, 39.6, 27.4, 28.4, 44.4, 32.6, 33.6, 'b')
    rods = [[], []]
    for k, a in enumerate((.785, 2.356, 3.927, 5.498)): x, z = 20 + 7 * math.cos(a), 31 + 7 * math.sin(a); B(rods[k % 2], x - 1.4, 68, z - 1.4, x + 1.4, 75, z + 1.4, 'w'); B(rods[k % 2], x - 3, 73, z - 3, x + 3, 76, z + 3, 'o')
    lit = []; drum(lit, *c, 8.2, 12.2, 53.8, 'N')
    return l, [(wh, 'spin', 'x', (42, 30, 31), 11), (rods[0], 'bob', 'y', (0, 0, 0), 11), (rods[1], 'bob', 'y', (0, 0, 0), -11), (lit, 'lit', 'y', (0, 0, 0), 0)]

AB = {'a': [(0, 0, 1)], 'b': [(2, 0, 1)]}; PW = {'power': [(0, 0, 1), (2, 0, 1), (1, 0, 2)]}
WORKS3 = {'gas_separator': (separator, (3, 3, 6), AB, {'pressure_casing': 8, 'high_pressure_pipe': 12, 'fluid_tank': 4, 'filter': 2}), 'field_still': (still, (3, 3, 7), AB, {'pressure_casing': 8, 'high_pressure_pipe': 12, 'heating_coil': 6, 'filter': 2}),
 'gas_turbine': (turbine, (3, 3, 6), PW, {'pressure_casing': 10, 'gearbox': 4, 'high_pressure_pipe': 8, 'capacitor': 6}), 'survey_station': (station, (3, 3, 5), {}, {'survey_scanner': 1, 'resonator': 2, 'hydraulic_piston': 4}),
 'control_room': (room, (5, 3, 3), {}, {'pressure_circuit': 8, 'hologram_projector': 2, 'saltsteel_ingot': 16}), 'depot': (depot, (5, 5, 4), {'load': [(0, 0, 1), (0, 0, 2), (0, 0, 3)], 'unload': [(4, 0, 1), (4, 0, 2), (4, 0, 3)]}, {'pressteel_plate': 24, 'hydraulic_piston': 6, 'fluid_tank': 8}),
 'duskium_separator': (spinner, (3, 3, 4), {}, {'pressure_casing': 8, 'saltsteel_ingot': 12, 'motor': 4, 'compressor': 1}), 'arc_kiln': (arckiln, (5, 5, 5), {'a': [(0, 0, 2)]}, {'heating_coil': 12, 'pressure_casing': 12, 'capacitor': 8, 'bog_bricks': 32}),
 'melt_forge': (meltforge, (5, 5, 4), {'a': [(0, 0, 2)]}, {'cinder_bricks': 48, 'cindersteel_ingot': 16, 'heating_coil': 8, 'high_pressure_pipe': 8}), 'melt_generator': (meltgen, (3, 3, 5), PW, {'melt_tank': 4, 'gearbox': 4, 'capacitor': 8, 'cindersteel_ingot': 12})}
WRONG = []
def works():
    T2.update(T4); out = {}; TX = {'particle': rl('m_press'), **T2, 'S': rl('m_screen'), 'q': rl('pipe'), 'f': rl('rig_fuel_still'), 'L': rl('m_lens')}; base = {'parent': 'minecraft:block/block', **CUT}
    def put(n, tex, e): used = {f['texture'][1:] for b in e for f in b['faces'].values()}; model(n, {**base, 'textures': {k: v for k, v in tex.items() if k in used or k == 'particle'}, 'elements': e})
    seen = {}
    def once(n, e): k = json.dumps(e); seen.get(k) or (put(n, TX, e), seen.update({k: n})); return seen[k]                       # cells that look the same share a model
    for n, (make, (w, dp, h), ports, parts) in WORKS3.items():
        big, moving = make(); sh, KS, RS, mv = {}, {}, {}, []; core = w // 2; bad = [b for b in big if min(b[0]) < -1e-6 or b[1][0] > w * 16 + 1e-6 or b[1][1] > h * 16 + 1e-6 or b[1][2] > dp * 16 + 1e-6]; bad and (print('OUT', n, [(tuple(round(v,1) for v in b[0]+b[1]), b[2]) for b in bad[:8]]), WRONG.append(n))
        for c in range(w * dp * h):
            e = cut(big, c % w * 16, c // (w * dp) * 16, c // w % dp * 16)
            if e: sh[str(c)] = [[*(round(v, 2) for v in b['from']), *(round(v, 2) for v in b['to'])] for b in e]
            if c == core:
                for on in ('', '_on'):
                    put(n + on, {**TX, 'F': rl(('reactor' if n.endswith('_reactor') else 'works') + '_front' + on), 'L': rl('m_lens' + on)}, e)
                    for f, t in FACE: KS[f'facing={f},lit={"true" if on else "false"}'] = {'model': rl(n + on), **({'y': t} if t else {})}
            of = once(f'{n}_{c}', e) if e and c != core else 'rig_none'
            for f, t in FACE: RS[f'facing={f},part={c}'] = {'model': rl(of), **({'y': t} if t else {})}
        for k, (l, how, ax, piv, sp) in enumerate(moving):
            ps = []
            for y in range(0, 160, 32):
                for z in range(-16, 144, 32):
                    for x in range(-16, 144, 32):
                        e = cut(l, x, y, z, 32)
                        if e: m = f'{n}_m{k}_{len(ps)}'; put(m, TX, e); ps.append([m, x, y, z])
            mv.append({'pieces': ps, 'how': how, 'axis': ax, 'pivot': list(piv), 'speed': sp})
        cell = lambda p: str(p[0] + p[2] * w + p[1] * w * dp); po = {cell(p): r for r, l in ports.items() for p in l}; assert all(k in sh for k in po), n
        out[n] = {'wide': w, 'deep': dp, 'tall': h, 'parts': {f'{ID}:{k}': v for k, v in parts.items()}, 'ports': po, 'shapes': sh, 'moving': mv}
        state(n, {'variants': KS}); state(n + '_shell', {'variants': RS}); NAME[n] = NAME[n + '_shell'] = n.replace('_', ' ').title(); TOOL[n] = TOOL[n + '_shell'] = 'pickaxe'; DROP[n] = 'reactor_controller' if n.endswith('_reactor') else 'works_controller'; DROP[n + '_shell'] = None
    assert not WRONG
    open(R + 'works.json', 'w', newline='\n').write(json.dumps(out) + '\n')
