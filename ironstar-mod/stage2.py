"""Stage 2 of gen.py, run inside it: textures(), models(), recipes(), tags(), world() and texts() are called at the matching places there."""
M2 = ['chimegold', 'blackbrass', 'pressium']; METALS += M2
PAL.update(chimegold=[(92, 44, 40), (156, 82, 62), (216, 138, 88), (246, 192, 124), (255, 236, 188)], blackbrass=[(16, 14, 12), (42, 36, 26), (78, 66, 40), (130, 108, 58), (212, 182, 104)], pressium=[(8, 34, 32), (18, 70, 62), (38, 116, 98), (84, 172, 140), (186, 238, 206)],
 hush=[(26, 34, 40), (44, 58, 66), (66, 84, 92), (90, 110, 116), (126, 148, 150)], cinder=[(12, 10, 14), (28, 24, 32), (50, 44, 56), (84, 74, 90), (150, 138, 156)], quartz=[(92, 40, 92), (158, 78, 150), (214, 128, 196), (244, 184, 226), (255, 236, 250)], deep=[(74, 26, 6), (142, 60, 12), (210, 108, 24), (246, 164, 58), (255, 224, 146)],
 bite=[(78, 92, 8), (132, 152, 16), (186, 206, 38), (222, 236, 92), (248, 255, 186)], dmud=[(42, 32, 24), (68, 54, 40), (94, 76, 58), (120, 100, 78), (150, 130, 104)], crude=[(8, 6, 6), (22, 15, 12), (42, 28, 20), (72, 48, 30), (128, 92, 54)], gas=[(150, 170, 172), (180, 198, 200), (206, 220, 222), (226, 236, 238), (246, 252, 252)],
 varnish=[(58, 26, 8), (104, 52, 14), (150, 84, 26), (194, 124, 48), (236, 190, 116)], brine=[(30, 84, 104), (56, 126, 146), (92, 168, 184), (140, 206, 214), (214, 244, 244)], tarfire=[(176, 40, 4), (232, 92, 10), (255, 150, 30), (255, 208, 92), (255, 250, 214)], board=[(30, 34, 20), (54, 62, 32), (84, 92, 48), (118, 126, 72), (170, 176, 116)], hum=[(84, 52, 96), (132, 92, 146), (176, 136, 188), (212, 178, 220), (244, 224, 248)])
LIQ2 = {'bite': 'Bite', 'drilling_mud': 'Drilling Mud', 'crude_oil': 'Crude Oil', 'natural_gas': 'Natural Gas', 'brine': 'Brine', 'amber_varnish': 'Amber Varnish', 'tarfire': 'Tarfire'}
LPAL = {'bite': 'bite', 'drilling_mud': 'dmud', 'crude_oil': 'crude', 'natural_gas': 'gas', 'brine': 'brine', 'amber_varnish': 'varnish', 'tarfire': 'tarfire'}

def lines(v, ys, d=-.2):
    for y in ys: v[y] += d
    return v
def textures():
    liquid('bite', 'bite', .25, .95, 205, 2); liquid('drilling_mud', 'dmud', .2, .8, 255, 5); liquid('crude_oil', 'crude', .08, .9, 255, 5); liquid('natural_gas', 'gas', .1, .9, 90, 3); liquid('brine', 'brine', .15, .8, 170, 2); liquid('amber_varnish', 'varnish', .25, .85, 215, 5); liquid('tarfire', 'tarfire', .12, 1, 255, 4)
    # stones
    v = .42 + (noise(16, 4, 'h1') - .5) * .34 + np.sin(Y * .8 + noise(16, 4, 'h2') * 4) * .09 + grain('hs', .08); stones('hushstone', 'hushstone', 'hush', v, smooth(v))
    b = bricks('cinder'); v = b + grain('cb', .14); stones('cinder_bricks', 'cinder_brick', 'cinder', v, smooth(.46 + (noise(16, 5, 'cp') - .5) * .3))
    v = .3 + noise(16, 5, 'cc') * .3 + grain('ccr', .16); a = solid('cinder', v); q = np.abs(noise(16, 4, 'cv') - .5) < .045; a[q, :3] = ramp('tarfire', .35 + grain('cq', .3))[q]; btex('cinder_crust', a)
    a = np.zeros((16, 16, 4)); a[..., :3] = ramp('deep', .72 + (noise(16, 4, 'ag') - .5) * .3); a[..., 3] = 120; e = np.minimum(np.minimum(X, 15 - X), np.minimum(Y, 15 - Y)) == 0; a[e, :3] = ramp('deep', .55); a[e, 3] = 215
    for k in range(5): a[3 + k, 8 - k, :3] = 255, 246, 214; a[3 + k, 8 - k, 3] = 200
    btex('amberglass', a)
    a = np.zeros((16, 16, 4))
    for cx, top, w, sl in ((8, 0, 3, 0), (4, 6, 2, -.12), (12, 5, 2, .14), (2, 11, 1, -.1), (14, 11, 1, .1)):
        for y in range(top, 16):
            ww = min(w, (y - top) + 1) * .62; c = cx - sl * (15 - y) * -1
            for x in range(16):
                if abs(x - c) <= ww: a[y, x, :3] = ramp('quartz', .86 - .5 * (x > c + .2) - (y - top) * .018 + (.2 if y == top else 0)); a[y, x, 3] = 255
    btex('singing_quartz_cluster', a)
    # machines share these
    def pl(p, seed, base=.46, seam=(), rv=True, bev=.18):
        v = plate('', base, seed); bevel(v, 0, 0, 16, 16, bev, bev + .04); lines(v, seam)
        if rv:
            for x, y in ((1, 1), (14, 1), (1, 14), (14, 14)): v[y, x] += .26
        return solid(p, v)
    a = pl('rigsteel', 'mc', .4); v = plate('', .34, 'mc2'); a[3:13, 3:13] = solid('rigsteel', v)[3:13, 3:13]
    for k in range(3, 13): a[k, k, :3] = a[k, 15 - k, :3] = ramp('ferrotite', .6); a[k, min(12, k + 1), :3] = ramp('ferrotite', .4)
    btex('machine_casing', a)
    btex('m_steel', pl('rigsteel', 'ms', .42)); btex('m_iron', pl('ferrotite', 'mi', .46)); btex('m_dark', pl('tar', 'md', .4, rv=False)); btex('m_brass', pl('blackbrass', 'mb', .62, rv=False, bev=.12)); btex('m_copper', solid('copper', plate('', .5, 'mcu') + (Y % 2) * .16 - .06)); btex('m_chime', pl('chimegold', 'mch', .6, rv=False, bev=.12))
    v = plate('', .56, 'mo'); lines(v, (0,), .2); lines(v, (15,), -.25); btex('m_orange', solid('orange', v)); a = solid('orange', plate('', .6, 'hz')); q = (X + Y) % 8 < 4; a[q, :3] = ramp('tar', .34 + grain('hz', .1))[q]; btex('m_hazard', a)
    v = np.full((16, 16), .24); v[::3] = .62; v[2::3] = .1; v[:, 0] = v[:, 15] = .5; btex('m_vent', solid('rigsteel', v)); btex('m_rubber', solid('rubber', plate('', .3, 'mr') + (X % 4 == 0) * .1)); btex('m_bright', solid('rigsteel', plate('', .78, 'mbr') + (X % 5 == 2) * .1))
    v = np.full((16, 16), .16) + (Y % 4 < 2) * .44; btex('m_thread', solid('rigsteel', v + grain('mt', .08)))
    for on in (0, 1):
        a = solid('tar', np.full((16, 16), .2)); a[1:15, 1:15] = solid('screen', np.full((16, 16), .16 if on else .06))[1:15, 1:15]
        if on:
            for x in range(2, 14): y = int(8 + 3.4 * math.sin(x * .9)); a[y, x, :3] = PAL['screen'][4]; a[min(14, y + 1), x, :3] = PAL['screen'][3]
            a[12, 2:9, :3] = PAL['screen'][3]
        a[0, :, :3] = a[:, 0, :3] = ramp('rigsteel', .6); btex('m_screen' + ('_on' if on else ''), a)
        b = pl('rigsteel', 'cf', .4); b[2:9, 2:14] = np.asarray(Image.fromarray(a.astype('uint8'), 'RGBA').resize((12, 7), Image.NEAREST), float); 
        for k, (x, c) in enumerate(((3, (255, 110, 60)), (6, (250, 200, 80)), (9, (120, 230, 130)))): b[11:13, x:x + 2, :3] = c if on or k == 0 else (70, 66, 60)
        b[11:14, 12:14, :3] = ramp('orange', .6); btex('controller_front' + ('_on' if on else ''), b)
        b = pl('ferrotite', 'gf', .42); btex('generator_front' + ('_on' if on else ''), fire(b, 3, 6, 13, 14, on)); b[2:4, 4:12, :3] = ramp('orange', .6); btex('generator_front' + ('_on' if on else ''), b)
        g = np.zeros((16, 16, 4)); g[...] = (*((124, 224, 138) if on else (110, 40, 34)), 255); g[0, :, :3] *= 1.15; btex('m_light' + ('_on' if on else ''), g)
        c = solid('board', plate('', .45, 'pb')); 
        for y in (3, 7, 11): c[y, 2:14, :3] = ramp('copper', .7)
        c[2:6, 4:7, :3] = ramp('tar', .4); c[8:12, 9:12, :3] = ramp('glass', .7 if not on else 1); btex('m_board' + ('_on' if on else ''), c)
        d = solid('brine', .5 + np.sin(X * .9 + Y * .5) * .2); d[np.hypot(X - 7.5, Y - 7.5) > 7, :3] = ramp('rigsteel', .5); btex('m_drum' + ('_on' if on else ''), d)
    v = np.full((16, 16), .2); v[(X + Y) % 6 < 3] = .46; r2 = np.hypot(X - 7.5, Y - 7.5); a = solid('hush', plate('', .42, 'mu') + np.cos(r2 * 1.6) * .22); btex('muffler', a)
    # the tank: a frame with a sight glass on every side
    a = np.zeros((16, 16, 4)); fr = solid('rigsteel', plate('', .46, 'tk') + (np.minimum(np.minimum(X, 15 - X), np.minimum(Y, 15 - Y)) == 0) * .16); e = np.minimum(np.minimum(X, 15 - X), np.minimum(Y, 15 - Y)) < 2; a[e] = fr[e]
    for x, y in ((1, 1), (14, 1), (1, 14), (14, 14)): a[y, x, :3] = PAL['orange'][3]
    for k in range(4): a[3 + k, 6 - k] = (230, 246, 248, 255)
    btex('fluid_tank', a)
    # a belt that runs
    f = 8; a = np.zeros((16 * f, 16, 4))
    for k in range(f): v = .3 + ((Y + k * 2) % 8 < 2) * .2 + ((Y + k * 2) % 8 == 2) * -.12 + grain('cv', .06); b = solid('rubber', v); b[:, :2] = b[:, 14:] = solid('rigsteel', plate('', .5, 'cve'))[:, :2]; a[k * 16:(k + 1) * 16] = b
    btex('conveyor', a, frames=1, time=1, blend=False)
    # lines
    btex('pipe', solid('ferrotite', plate('', .5, 'pi') + np.where((X == 5) | (Y == 5), .2, 0) - np.where((X == 10) | (Y == 10), .16, 0))); btex('pipe_ring', pl('ferrotite', 'pr', .66, rv=False)); btex('hose', solid('rubber', .4 + ((X + Y) % 3 == 0) * .18 + grain('ho', .08))); btex('bare_wire', solid('seepcopper', .6 + ((X + Y) % 3 == 0) * -.24)); btex('insulated_wire', solid('deep', .46 + ((X + Y) % 4 == 0) * .22 + grain('iw', .08))); btex('pull_end', pl('orange', 'pe', .62, rv=False)); btex('winch_rope', solid('leather', .5 + ((X + Y) % 4 < 2) * .2))

    # ---- items
    P = Pic; n = lambda s, a=.08: grain(s, a)
    itex('singing_quartz', P().add(poly((6, 15), (4, 5), (7, 0), (10, 5), (10, 15)), 'quartz', .7 - (X > 7) * .24).add(poly((10, 15), (11, 8), (13, 6), (14, 14)), 'quartz', .5).add(poly((2, 14), (2, 9), (4, 8), (6, 15)), 'quartz', .6).a)
    p = P().add(poly((1, 10), (4, 4), (10, 2), (15, 7), (13, 13), (5, 15)), 'hush', .4 + n('po', .3)); [p.add(disc(x, y, r), 'pressium', .72, .2) for x, y, r in ((6, 7, 2), (11, 6, 1.6), (9.5, 11, 2.1), (4.5, 11.5, 1.2))]; itex('pressium_ore', p.a)
    itex('deep_amber', P().add(poly((3, 12), (2, 6), (7, 1), (13, 4), (14, 11), (8, 15)), 'deep', .62 - (X + Y - 14) * .03 + n('da')).px([(8, 8), (9, 8), (8, 9), (7, 9), (10, 7), (6, 10)], (60, 24, 8)).px([(5, 5), (6, 4)], (255, 246, 214)).a)
    itex('hum_dust', heap(0, 'hum', 'hd')); itex('cinder', P().add(poly((2, 10), (4, 4), (9, 2), (14, 6), (13, 12), (7, 14)), 'cinder', .44 + (rng('ci').rand(16, 16) - .5) * .5).px([(6, 7), (7, 8), (10, 6), (9, 11), (5, 10)], PAL['tarfire'][2]).a)
    itex('chimegold_contact', P().add(bar(3, 12, 8, 7, 1.1), 'chimegold', .56).add(disc(10.5, 5, 3.2), 'chimegold', .72).add(disc(10.5, 5, 1), 'chimegold', 1, flat=True).a)
    b = P().add(disc(8, 8, 6.6) & ~disc(8, 8, 2.2), 'rigsteel', .5); b.a[(np.abs(np.hypot(X - 7.5, Y - 7.5) - 4.3) < .9), :3] = ramp('tar', .2); [b.px([(round(7.5 + 4.3 * math.cos(k * math.pi / 4)), round(7.5 + 4.3 * math.sin(k * math.pi / 4)))], PAL['rigsteel'][4]) for k in range(8)]; itex('bearing', b.a)
    itex('vacuum_valve', P().add(poly((5, 3), (7, 1), (9, 1), (11, 3), (11, 11), (5, 11)), 'glass', .6).add(poly((7, 4), (9, 4), (9, 10), (7, 10)), 'orange', .8, .1).add(poly((4, 11), (12, 11), (12, 13), (4, 13)), 'rigsteel', .5).px([(5, 13), (5, 14), (7, 13), (7, 14), (8, 14), (10, 13), (10, 14)], PAL['chimegold'][3]).a)
    bd = poly((1, 4), (13, 1), (15, 12), (3, 15)); itex('blank_board', P().add(bd, 'board', .5 + n('bb')).px([(3, 5), (12, 3), (13, 11), (4, 13)], PAL['copper'][3]).a)
    p = P().add(bd, 'board', .46 + n('bb')); [p.px([(x, y)], PAL['copper'][3]) for x, y in ((4, 7), (5, 7), (6, 7), (4, 8), (4, 9), (4, 10), (5, 11), (6, 11), (10, 9), (11, 9), (12, 9), (12, 8), (9, 11), (10, 11), (11, 11))]; p.add(disc(7, 6, 1.6), 'glass', .8, .2).add(disc(11, 5.5, 1.6), 'glass', .8, .2).add(disc(8.5, 9.8, 1.4), 'orange', .8, .2); itex('valve_board', p.a)
    itex('motor', P().add(poly((2, 4), (11, 4), (11, 13), (2, 13)), 'orange', .5 - (X % 3 == 0) * .16).add(poly((11, 6), (13, 6), (13, 11), (11, 11)), 'rigsteel', .5).add(poly((13, 8), (16, 8), (16, 9), (13, 9)), 'rigsteel', .8, .1).add(poly((3, 13), (10, 13), (10, 15), (3, 15)), 'rigsteel', .35).add(poly((4, 2), (8, 2), (8, 4), (4, 4)), 'tar', .6).a)
    itex('seismic_sensor', P().add(poly((3, 3), (13, 3), (13, 8), (3, 8)), 'ferrotite', .5).add(disc(8, 5.5, 1.9), 'quartz', .8).add(poly((6, 8), (10, 8), (8, 16)), 'rigsteel', .6).px([(1, 4), (1, 5), (1, 6), (14, 4), (14, 5), (14, 6), (0, 3), (0, 7), (15, 3), (15, 7)], PAL['chimegold'][3]).a)
    itex('pump_core', P().add(poly((3, 6), (12, 6), (12, 14), (3, 14)), 'ferrotite', .5).add(poly((6, 0), (9, 0), (9, 6), (6, 6)), 'rigsteel', .75, .15).add(poly((4, 0), (11, 0), (11, 2), (4, 2)), 'rigsteel', .5).add(poly((12, 8), (16, 8), (16, 11), (12, 11)), 'ferrotite', .62).add(poly((3, 9), (12, 9), (12, 10), (3, 10)), 'orange', .6, flat=True).a)
    g = lambda cx, cy, r, t: disc(cx, cy, r) | np.any([bar(cx, cy, cx + (r + 1.2) * math.cos(k * 2 * math.pi / t), cy + (r + 1.2) * math.sin(k * 2 * math.pi / t), .8) for k in range(t)], axis=0)
    itex('gearbox', P().add(poly((1, 2), (15, 2), (15, 14), (1, 14)), 'rigsteel', .4).add(g(5.8, 8, 3, 8) & (X > 1) & (Y > 2), 'blackbrass', .72, .2).add(g(11.4, 6.5, 1.8, 6) & (X < 14), 'blackbrass', .9, .2).px([(5, 7), (5, 8), (6, 7), (6, 8), (11, 6)], PAL['tar'][1]).a)
    itex('capacitor', P().add(poly((4, 2), (12, 2), (12, 11), (4, 11)), 'deep', .44 - (X - 8) * .04).add(poly((4, 2), (12, 2), (12, 4), (4, 4)), 'rigsteel', .75, .1).add(poly((4, 7), (12, 7), (12, 8), (4, 8)), 'tar', .3, flat=True).px([(6, k) for k in range(11, 15)] + [(9, k) for k in range(11, 15)], PAL['chimegold'][3]).a)
    w = np.zeros((16, 16), bool)
    for k in range(4): w |= np.abs(np.hypot((X - 7.5) / 1.5, Y - 3.6 - k * 2.9) - 2.7) < .62
    itex('heating_coil', P().add(w, 'tarfire', .5 + ((X + Y) % 4 == 0) * .3).add(bar(2, 1, 2, 14, .7), 'blackbrass', .6).a)
    p = P().add(poly((5, 0), (11, 0), (11, 4), (5, 4)), 'rigsteel', .5).add(poly((3, 4), (13, 4), (12, 9), (8, 16), (4, 9)), 'ferrotite', .56); p.px([(4, 6), (5, 7), (6, 8), (8, 6), (9, 7), (10, 8), (6, 11), (7, 12), (11, 5)], PAL['ferrotite'][4]); itex('ferrotite_drill_head', p.a)
    p = P().add(poly((2, 2), (14, 2), (14, 14), (2, 14)), 'rigsteel', .5); v = np.where((X % 3 == 0) | (Y % 3 == 0), .55, .85); p.a[4:12, 4:12, :3] = ramp('hum', v)[4:12, 4:12]; itex('filter', p.a)
    p = P().add(disc(8, 7, 6.6), 'ferrotite', .5).add(disc(8, 7, 5), 'salt', .8, flat=True).add(poly((6, 13), (10, 13), (10, 16), (6, 16)), 'chimegold', .6).px([(8, 6), (9, 5), (10, 4), (7, 7)], (190, 40, 24)).px([(4, 7), (5, 4), (8, 3), (11, 7)], PAL['tar'][1]); itex('pressure_gauge', p.a)
    p = P().add(bar(4, 15, 5, 10, 1.7), 'leather', .5).add(poly((1, 2), (15, 2), (15, 10), (12, 12), (3, 12), (1, 10)), 'rigsteel', .46 + n('sv')).add(poly((3, 4), (12, 4), (12, 10), (3, 10)), 'screen', .26, flat=True).add(poly((4, 0), (6, 0), (6, 2), (4, 2)), 'chimegold', .7).add(disc(12, 1.4, 1.6), 'quartz', .8)
    for k, (x, y) in enumerate(((4, 8), (5, 7), (6, 8), (7, 5), (8, 6), (9, 8), (10, 7), (11, 5))): p.px([(x, y)], PAL['screen'][4 if k % 3 == 0 else 3])
    itex('survey_scanner', p.px([(13, 5), (13, 7)], PAL['orange'][3]).a)
    itex('powered_drill', P().add(poly((4, 5), (11, 5), (11, 10), (4, 10)), 'orange', .56).add(poly((4, 10), (8, 10), (6, 16), (2, 16)), 'tar', .6).add(poly((11, 4), (12, 4), (12, 11), (11, 11)), 'rigsteel', .5).add(poly((12, 5), (14, 6), (16, 7.6), (14, 9), (12, 10)), 'ferrotite', .66).add(poly((1, 6), (4, 6), (4, 9), (1, 9)), 'rigsteel', .4).px([(6, 6), (7, 6), (8, 6)], PAL['orange'][4]).a[:, ::-1])
    itex('cutting_torch', P().add(bar(4, 13, 10, 7, 1.2), 'chimegold', .55).add(bar(10, 7, 12.5, 6.5, 1), 'rigsteel', .6).add(bar(2, 9.5, 5.5, 13.5, 1.1), 'tar', .5).add(poly((12, 5), (16, 2), (15, 6), (13, 8)), 'brine', .9, .1).px([(13, 6), (14, 5)], (255, 255, 255)).a)
    for k in LIQ2: itex(k + '_bucket', P().add(poly((2, 5), (14, 5), (12, 15), (4, 15)), 'iron', .62 - (X - 7) * .045).add((((X - 7.5) / 5.6) ** 2 + ((Y - 4.5) / 2.2) ** 2) <= 1.15, 'iron', .8, .3).add((((X - 7.5) / 4.6) ** 2 + ((Y - 4.6) / 1.5) ** 2) <= 1, LPAL[k], .68 + ((X + Y) % 4 == 0) * .2, flat=True).a)

FLAT2 = 'singing_quartz pressium_ore deep_amber hum_dust cinder chimegold_contact bearing vacuum_valve blank_board valve_board motor seismic_sensor pump_core gearbox capacitor heating_coil ferrotite_drill_head filter pressure_gauge survey_scanner'.split()
T2 = {k: rl('m_' + n) for k, n in dict(s='steel', i='iron', d='dark', b='brass', c='copper', g='chime', o='orange', h='hazard', v='vent', r='rubber', w='bright', t='thread').items()} if 'rl' in globals() else {}
def boxes(n, els, lit={}, tex={}, block='minecraft:block/block', **more):
    """a machine from boxes; lit: textures that change while it runs"""
    t = {'particle': rl('m_steel'), **T2, **tex}
    for on in ('', '_on') if lit else ('',): model(n + on, {'parent': block, **more, 'textures': {**t, **{k: rl(v + on) for k, v in lit.items()}}, 'elements': els})
def full(t): return {'uv': [0, 0, 16, 16], 'texture': '#' + t}
def models():
    global T2; T2 = {k: rl('m_' + n) for k, n in dict(s='steel', i='iron', d='dark', b='brass', c='copper', g='chime', o='orange', h='hazard', v='vent', r='rubber', w='bright', t='thread').items()}
    for n in ('machine_casing', 'cinder_crust', 'muffler'): cube(n)
    cube('amberglass'); o = json.load(open(A + 'models/block/amberglass.json')); o['render_type'] = 'minecraft:translucent'; model('amberglass', o)
    cube('fluid_tank'); o = json.load(open(A + 'models/block/fluid_tank.json')); o.update(CUT); model('fluid_tank', o)
    n = 'singing_quartz_cluster'; model(n, {'parent': 'minecraft:block/cross', **CUT, 'textures': {'cross': rl(n)}}); state(n, {'variants': {'': {'model': rl(n)}}}); imodel(n, {'parent': 'minecraft:item/generated', 'textures': {'layer0': rl(n)}})
    for k, t in LIQ2.items(): model(k, {'textures': {'particle': rl(k + '_still')}}); state(k, {'variants': {'': {'model': rl(k)}}}); NAME[k] = t; NAME[k + '_bucket'] = t + ' Bucket'; DROP[k] = None; imodel(k + '_bucket', {'parent': 'minecraft:item/generated', 'textures': {'layer0': rl(k + '_bucket', 'item')}})
    for i in FLAT2: imodel(i, {'parent': 'minecraft:item/generated', 'textures': {'layer0': rl(i, 'item')}}); NAME[i] = i.replace('_', ' ').title()
    for i in ('powered_drill', 'cutting_torch'): imodel(i, {'parent': 'minecraft:item/handheld', 'textures': {'layer0': rl(i, 'item')}}); NAME[i] = i.replace('_', ' ').title()
    # generator: a firebox with a wound coil lying on top, and a stack
    boxes('burner_generator', [el([0, 0, 0], [16, 2, 16], 's'), el([1, 2, 1], [15, 9, 15], 'i', north=full('F')), el([0, 9, 0], [16, 10, 16], 's'), el([2, 10, 2], [4, 15, 11], 's'), el([12, 10, 2], [14, 15, 11], 's'), el([4, 10.5, 3], [12, 15.5, 10], 'c'), el([5, 10, 2.5], [11, 16, 10.5], 'c'), el([1, 12, 5.5], [2, 14, 7.5], 'w'), el([14, 12, 5.5], [15, 14, 7.5], 'w'), el([10, 10, 12], [14, 16, 15], 'd', up='v'), el([2, 10, 12], [8, 12, 15], 'o')], {'F': 'generator_front'}); turned('burner_generator', True)
    # crusher: a funnel over two toothed drums
    boxes('powered_crusher', [el([0, 0, 0], [16, 3, 16], 's'), el([1, 3, 3], [15, 9, 13], 'i'), el([2, 3.5, 2], [14, 8.5, 3], 'v'), el([0, 9, 1], [16, 11, 15], 'h', up='d'), el([0, 11, 0], [16, 16, 2], 'o', south='s'), el([0, 11, 14], [16, 16, 16], 'o', north='s'), el([0, 11, 2], [2, 16, 14], 'o', 'east west up', east='s'), el([14, 11, 2], [16, 16, 14], 'o', 'east west up', west='s'), el([2, 11, 4], [14, 13, 7], 't'), el([2, 11, 9], [14, 13, 12], 't'), el([1, 3, 13], [15, 8, 16], 'd', south='v'), el([12, 4, 1.5], [13.5, 5.5, 2], 'L')], {'L': 'm_light'}); turned('powered_crusher', True)
    # wire mill: a spool on each side and the drawing die between
    boxes('wire_mill', [el([0, 0, 0], [16, 3, 16], 's'), el([1, 3, 10], [15, 13, 15], 'i', north='v'), el([1, 5, 2], [2, 13, 10], 'b'), el([5, 5, 2], [6, 13, 10], 'b'), el([2, 6, 3], [5, 12, 9], 'c'), el([10, 5, 2], [11, 13, 10], 'b'), el([14, 5, 2], [15, 13, 10], 'b'), el([11, 6, 3], [14, 12, 9], 'g'), el([1.5, 3, 5], [5.5, 5, 7], 's'), el([10.5, 3, 5], [14.5, 5, 7], 's'), el([7, 3, 3], [9, 11, 9], 'o'), el([6, 8.5, 5.5], [10, 9.5, 6.5], 'c'), el([0, 13, 9], [16, 15, 16], 's', up='h'), el([7.25, 11, 4], [8.75, 12, 5.5], 'L')], {'L': 'm_light'}); turned('wire_mill', True)
    # press: a bed with a board on it, four posts and a heavy head
    boxes('circuit_press', [el([0, 0, 0], [16, 5, 16], 's', north='v'), el([2, 5, 2], [14, 6, 14], 'd', up='B'), el([0, 5, 0], [2, 13, 2], 'w'), el([14, 5, 0], [16, 13, 2], 'w'), el([0, 5, 14], [2, 13, 16], 'w'), el([14, 5, 14], [16, 13, 16], 'w'), el([3, 9, 3], [13, 10, 13], 'g'), el([4, 10, 4], [12, 13, 12], 'i'), el([0, 13, 0], [16, 16, 16], 'o', up='s', down='s'), el([5, 13.5, -.5], [11, 15.5, 0], 'S', north=full('S'))], {'B': 'm_board', 'S': 'm_screen'}); turned('circuit_press', True)
    # washer: a drum lying in a trough
    boxes('ore_washer', [el([0, 0, 0], [16, 4, 16], 's'), el([0, 4, 0], [2, 9, 16], 'i'), el([14, 4, 0], [16, 9, 16], 'i'), el([4, 4, 1], [12, 15, 15], 'i', north=full('D'), south=full('D')), el([2.5, 6, 1], [13.5, 13, 15], 'i', north={'uv': [0, 3, 16, 13], 'texture': '#D'}, south={'uv': [0, 3, 16, 13], 'texture': '#D'}), el([3, 5, 3], [13, 14, 4.5], 'o'), el([3, 5, 11.5], [13, 14, 13], 'o'), el([6, 14, 6], [10, 16, 10], 'c'), el([2, 1, -.4], [5, 3, 0], 'L')], {'D': 'm_drum', 'L': 'm_light'}); turned('ore_washer', True)
    boxes('electric_winch', [el([0, 14, 0], [16, 16, 16], 's', down='v'), el([0, 0, 1], [2, 14, 15], 'i'), el([14, 0, 1], [16, 14, 15], 'i'), el([2, 4, 4], [14, 12, 12], 'R'), el([3, 3, 5], [13, 13, 11], 'R'), el([2, 2, 2], [3, 14, 14], 'b'), el([13, 2, 2], [14, 14, 14], 'b'), el([7.25, 0, 7.25], [8.75, 3, 8.75], 'R'), el([0, 0, 0], [2, 2, 16], 'h'), el([14, 0, 0], [16, 2, 16], 'h')], tex={'R': rl('winch_rope')}); turned('electric_winch')
    boxes('conveyor', [el([0, 0, 0], [16, 3, 16], 's', west='h', east='h'), {'from': [0, 3, 0], 'to': [16, 4, 16], 'faces': {'up': full('B'), 'north': {'uv': [0, 0, 16, 1], 'texture': '#B'}, 'south': {'uv': [0, 0, 16, 1], 'texture': '#B'}, 'east': {'uv': [0, 0, 1, 16], 'texture': '#s'}, 'west': {'uv': [0, 0, 1, 16], 'texture': '#s'}}}], tex={'B': rl('conveyor')}); turned('conveyor')
    # lines: a middle, six arms, and an orange collar on an arm that pulls
    ROT = {'north': {}, 'east': {'y': 90}, 'south': {'y': 180}, 'west': {'y': 270}, 'up': {'x': 270}, 'down': {'x': 90}}
    for n, w in (('bare_wire', 1), ('insulated_wire', 2), ('pipe', 3), ('hose', 2.5)):
        a, b = 8 - w, 8 + w; t = {'particle': rl(n), 'p': rl(n), 'q': rl('pipe_ring'), 'e': rl('pull_end'), 'c': rl('m_chime')}; ring = {'pipe': 'q', 'hose': 'q', 'insulated_wire': 'c', 'bare_wire': 'c'}[n]
        mid = [el([a, a, a], [b, b, b], 'p')]; k = .75; mid += [el([a - k, a - k, a - k], [b + k, b + k, b + k], ring)] if n in ('pipe', 'bare_wire') else []
        model(n + '_mid', {'parent': 'minecraft:block/block', 'textures': t, 'elements': mid}); model(n + '_arm', {'parent': 'minecraft:block/block', 'textures': t, 'elements': [el([a, a, 0], [b, b, a], 'p', 'east west up down')]}); r = 1.2
        model(n + '_pull', {'parent': 'minecraft:block/block', 'textures': t, 'elements': [el([a, a, 0], [b, b, a], 'p', 'east west up down'), el([a - r, a - r, 0], [b + r, b + r, 3], 'e')]})
        state(n, {'multipart': [{'apply': {'model': rl(n + '_mid')}}] + [{'when': {d: e}, 'apply': {'model': rl(f'{n}_{m}'), **q}} for d, q in ROT.items() for e, m in (('join', 'arm'), ('pull', 'pull'))]})
        imodel(n, {'parent': 'minecraft:block/block', 'textures': t, 'elements': mid + [el([a, a, 0], [b, b, a], 'p', 'north east west up down'), el([a, a, b], [b, b, 16], 'p', 'south east west up down')]})
    # the controller on its own
    cab = [el([1, 0, 2], [15, 13, 16], 's', north=full('F')), el([0, 13, 1], [16, 16, 16], 'i', up='v'), el([0, 0, 1], [16, 2, 16], 'h'), el([2, 16, 11], [3, 22, 12], 'w'), el([1.5, 22, 10.5], [3.5, 24, 12.5], 'L')]
    boxes('field_controller', cab, {'F': 'controller_front', 'L': 'm_light'}); rigs()
    NAME.update(singing_quartz_cluster='Singing Quartz Cluster', machine_casing='Machine Casing', cinder_crust='Cinder Crust', amberglass='Amberglass', bare_wire='Bare Wire', insulated_wire='Insulated Wire', pipe='Pipe', hose='Hose', burner_generator='Burner Generator', powered_crusher='Powered Crusher', wire_mill='Wire Mill', circuit_press='Circuit Press', ore_washer='Ore Washer', fluid_tank='Fluid Tank', muffler='Muffler', conveyor='Conveyor', electric_winch='Electric Winch', field_controller='Field Controller', rig_shell='Rig')
    for n in 'singing_quartz_cluster machine_casing cinder_crust bare_wire insulated_wire pipe hose burner_generator powered_crusher wire_mill circuit_press ore_washer fluid_tank muffler conveyor electric_winch field_controller rig_shell'.split(): TOOL[n] = 'pickaxe'
    DROP.update(rig_shell=None, singing_quartz_cluster='quartz', cinder_crust='cinder', amberglass='self')

# ---- the two rigs. Sizes in sixteenths from the front left corner; the controller sits in the middle of the front, at the bottom. RigArt.java turns the moving parts
def cut(big, cx, cy, cz, size=16):
    o = []
    for a, b, t, own in big:
        c0 = (cx, cy, cz); lo = [max(a[k], c0[k]) for k in range(3)]; hi = [min(b[k], c0[k] + size) for k in range(3)]
        if any(hi[k] - lo[k] < 1e-6 for k in range(3)): continue
        faces = [d for d, (k, e) in AX.items() if (hi if e else lo)[k] == (b if e else a)[k]]; x, y = [lo[k] - c0[k] for k in range(3)], [hi[k] - c0[k] for k in range(3)]; f = {}
        for d in faces:                                                                      # the picture runs on over the cuts
            k = AX[d][0]; g = lambda v: v % 16 if v % 16 or v == 0 else 16; u, w = {0: (2, 1), 1: (0, 2), 2: (0, 1)}[k]; r = own.get(d, t)
            if isinstance(r, dict): f[d] = r; continue
            span = lambda q: ((lambda s, n: (s % 16, s % 16 + n) if s % 16 + n <= 16 else (0, min(16, n)))(lo[q] , hi[q] - lo[q])); (u0, u1), (w0, w1) = span(u), span(w)
            f[d] = {'uv': [u0, 16 - w1, u1, 16 - w0] if w == 1 else [u0, w0, u1, w1], 'texture': '#' + r}
        if f: o.append({'from': [round(v, 3) for v in x], 'to': [round(v, 3) for v in y], 'faces': f})
    return o
def rigs():
    out = {}; TX = {'particle': rl('m_steel'), **T2, 'S': rl('m_screen'), 'q': rl('pipe'), 'O': rl('crude_oil_still'), 'G': rl('m_bright'), 'B': rl('brine_still'), 'E': rl('seep_still'), 'D': rl('drilling_mud_still')}
    def B(l, x0, y0, z0, x1, y1, z1, t, **own): l.append(((x0, y0, z0), (x1, y1, z1), t, own))
    def slope(l, x0, x1, y0, y1, za, zb, th, t, step=3, ax='z'):
        """a leaning beam, in steps"""
        n = max(1, round((y1 - y0) / step))
        for k in range(n):
            c = za + (zb - za) * (k + .5) / n; y = y0 + (y1 - y0) * k / n; yy = y0 + (y1 - y0) * (k + 1) / n
            B(l, x0, y, c - th / 2, x1, yy, c + th / 2, t) if ax == 'z' else B(l, c - th / 2, y, x0, c + th / 2, yy, x1, t)
    def cabinet(l, on): B(l, 17, 2, 1, 31, 14, 12, 's', north=full('F')); B(l, 16, 0, 0, 32, 2, 12, 'h'); B(l, 16, 14, 0, 32, 16, 12, 'i', up='v'); B(l, 27, 16, 8, 28, 20, 9, 'w'); B(l, 26.5, 20, 7.5, 28.5, 22, 9.5, 'L')
    # ---- Core Drill, 3x3x5: a leaning mast round a drive that rides on two rails
    d = []; B(d, 0, 0, 12, 48, 4, 48, 's', up='v'); B(d, 0, 0, 2, 14, 4, 12, 's', up='v'); B(d, 34, 0, 2, 48, 4, 12, 's', up='v'); cabinet(d, 0)
    for x in (3, 41):
        for z in (5, 41):
            tx, tz = (13, 31)[x > 20], (13, 31)[z > 20]; B(d, x - 2, 4, z - 2, x + 6, 6, z + 6, 'o')
            for k in range(17): t = k / 16; cx, cz = x + (tx - x) * t, z + (tz - z) * t; B(d, cx, 6 + k * 4, cz, cx + 4, 10 + k * 4, cz + 4, 'i' if k % 8 else 'o')
    for y in (20, 38, 56):                                                                   # rings round the mast
        t = (y - 6) / 68; lo, hi = 3 + 10 * t, 45 - 10 * t; B(d, lo + 4, y, lo + .8, hi - 4, y + 2, lo + 2.8, 's'); B(d, lo + 4, y, hi - 2.8, hi - 4, y + 2, hi - .8, 's'); B(d, lo + .8, y, lo + 4, lo + 2.8, y + 2, hi - 4, 's'); B(d, hi - 2.8, y, lo + 4, hi - .8, y + 2, hi - 4, 's')
    B(d, 11, 74, 11, 37, 78, 37, 's', down='v'); B(d, 16, 78, 16, 32, 80, 32, 'h'); B(d, 15, 10, 22.5, 17, 74, 25.5, 'w'); B(d, 31, 10, 22.5, 33, 74, 25.5, 'w'); B(d, 14, 8, 21, 18, 10, 27, 's'); B(d, 30, 8, 21, 34, 10, 27, 's')
    B(d, 19, 4, 19, 29, 9, 29, 'i', up='d'); B(d, 18, 4, 18, 30, 6, 30, 'o')                  # the collar the rod goes down through
    B(d, 14, 4, 37, 34, 16, 47, 'i', south='v'); B(d, 15, 16, 38, 33, 16.6, 46, 'D'); B(d, 14, 16, 37, 34, 18, 38.5, 'o'); B(d, 14, 16, 45.5, 34, 18, 47, 'o'); B(d, 14, 16, 38.5, 15.5, 18, 45.5, 'o'); B(d, 32.5, 16, 38.5, 34, 18, 45.5, 'o'); B(d, 22, 6, 30, 26, 9, 37, 'q')                                      # mud pit
    B(d, 38, 4, 18, 48, 6, 30, 's'); B(d, 38, 6, 18, 48, 10, 19.5, 'h'); B(d, 38, 6, 28.5, 48, 10, 30, 'h'); B(d, 30, 5, 21, 40, 8, 27, 's'); B(d, 0, 4, 19, 6, 12, 29, 'c', west='v'); B(d, 1, 12, 21, 5, 14, 27, 'g')
    rail = []; B(rail, 15, 57, 19, 33, 66, 29, 'o', north='h'); B(rail, 18, 66, 20.5, 30, 72, 27.5, 'c', up='v'); B(rail, 13.5, 59, 21.5, 15, 64, 26.5, 's'); B(rail, 33, 59, 21.5, 34.5, 64, 26.5, 's'); B(rail, 21, 53, 21, 27, 57, 27, 'b')
    rod = []; B(rod, 22, 9, 22, 26, 53, 26, 't'); [B(rod, *((20.5, 12 + k * 5, 22.8, 27.5, 13.4 + k * 5, 25.2) if k % 2 else (22.8, 12 + k * 5, 20.5, 25.2, 13.4 + k * 5, 27.5)), 'w') for k in range(8)]; B(rod, 20.5, -9, 20.5, 27.5, 9, 27.5, 'i')
    # ---- Pumpjack, 3x7x5: a walking beam on an A-frame, a crank at the back, the well at the front
    j = []; cabinet(j, 0); B(j, 9, 0, 32, 14, 5, 111, 's'); B(j, 34, 0, 32, 39, 5, 111, 's')
    for z in (34, 52, 68, 82, 104): B(j, 14, 1, z, 34, 4, z + 5, 'i')
    B(j, 18, 0, 18, 30, 6, 30, 's'); B(j, 20, 6, 20, 28, 16, 28, 'i'); B(j, 18, 10, 18, 30, 13, 30, 'o'); B(j, 21, 16, 21, 27, 22, 27, 'b'); B(j, 14, 8, 22, 20, 11, 26, 'q'); B(j, 11, 0, 21, 14, 14, 27, 'i'); B(j, 28, 8, 22.5, 36, 11, 25.5, 'q'); B(j, 34, 7, 21, 37, 12, 27, 'g')         # the well head
    B(j, 11, 1, 27, 13, 4, 34, 'q')
    for x0, x1 in ((10, 13), (35, 38)): slope(j, x0, x1, 5, 56, 45, 56, 4, 'o'); slope(j, x0, x1, 5, 56, 71, 60, 4, 'o'); B(j, x0, 28, 52, x1, 30, 64, 's'); B(j, x0, 14, 48, x1, 16, 68, 's')
    B(j, 9, 56, 52, 39, 59, 64, 's'); B(j, 14, 59, 55, 19, 64, 61, 'b'); B(j, 29, 59, 55, 34, 64, 61, 'b'); B(j, 13, 28, 53, 35, 30, 55, 's')
    for y in range(8, 56, 5): t = (y - 5) / 51; B(j, 19, y, 44 + 11 * t, 29, y + 1, 45 + 11 * t, 'w')                                                  # rungs up the front
    slope(j, 18, 19, 5, 56, 44.5, 55.5, 1.6, 'w', 4); slope(j, 29, 30, 5, 56, 44.5, 55.5, 1.6, 'w', 4)
    B(j, 15, 5, 86, 33, 22, 102, 'i', north='v'); B(j, 13, 5, 84, 35, 8, 104, 's'); B(j, 17, 22, 89, 31, 33, 99, 's', up='h'); B(j, 33, 26, 92, 34, 30, 96, 'b'); B(j, 14, 26, 92, 15, 30, 96, 'b'); B(j, 15, 26, 92, 33, 30, 96, 'w')                                                            # gearbox with the crank's axle
    B(j, 17, 5, 104, 31, 16, 111, 'c', south='v'); B(j, 16, 5, 103, 32, 7, 112, 's'); B(j, 14, 8, 98, 16, 18, 110, 'h')
    for k, (x0, x1, z, t) in enumerate(((0, 9, 100, 'O'), (0, 9, 84, 'G'), (39, 48, 100, 'B'), (39, 48, 84, 'E'))):                  # ports: oil, gas, brine, seep
        B(j, x0, 5, z + 1, x1, 11, z + 7, 'q'); B(j, 9 if x0 == 0 else 33, 5, z + 2.5, 15 if x0 == 0 else 39, 7.6, z + 5.5, 'q'); B(j, x0 + (0 if x0 == 0 else 7), 4, z, x1 - (7 if x0 == 0 else 0), 12, z + 8, 's'); B(j, x0 + (2.5 if x0 == 0 else 4), 4.4, z + .4, x1 - (4 if x0 == 0 else 2.5), 11.6, z + 7.6, t); B(j, x0 + 2, 0, z + 2, x1 - 2, 5, z + 6, 'i')
    for x0 in (3, 44):                                                                       # a rail round the crank
        for z in (76, 92, 110): B(j, x0, 0 if z != 92 else 12, z, x0 + 1, 22, z + 1, 'h')
        B(j, x0, 21, 76, x0 + 1, 22, 111, 'o'); B(j, x0, 16, 76, x0 + 1, 17, 111, 'o')
    beam = []; B(beam, 20, 60, 30, 28, 68, 99, 'o', west='o'); B(beam, 19, 59, 30, 29, 60, 99, 's'); B(beam, 19, 68, 30, 29, 69, 99, 's'); B(beam, 18, 58, 54, 30, 66, 62, 's'); B(beam, 13, 60, 56, 35, 64, 60, 'w'); B(beam, 9, 61, 92, 39, 64, 96, 'w')
    for y0, y1, z0 in ((76, 79, 24), (72, 76, 21), (66, 72, 19), (58, 66, 18), (54, 58, 19), (51, 54, 21)): B(beam, 19, y0, z0, 29, y1, 31, 'h' if y0 in (66, 58) else 'o')
    crank = []; [B(crank, x, 25.5, 90, x + 3, 30.5, 106, 's') for x in (10, 35)]; [B(crank, x, 21, 74, x + 3, 35, 86, 'o') for x in (10, 35)]; [B(crank, x, 23, 86, x + 3, 33, 90, 'h') for x in (10, 35)]; B(crank, 8, 27, 103, 13, 29, 105, 'w'); B(crank, 35, 27, 103, 40, 29, 105, 'w')
    arms = []; [B(arms, x, -1.5, -1.3, x + 1.6, 35.5, 1.3, 'w') for x in (8, 38.4)]
    jr = []; B(jr, 23.2, 0, 23.2, 24.8, 40, 24.8, 'w'); B(jr, 21, 36, 21, 27, 38, 27, 'b'); B(jr, 22, 38, 19, 22.6, 48, 19.6, 'w'); B(jr, 25.4, 38, 19, 26, 48, 19.6, 'w'); B(jr, 21, 37, 18, 27, 38.5, 22, 'b')
    first = 0; RS, KS = {}, {}
    def parts(n): row = next(r for r in RIGROW if r[0] == n); return {f'{ID}:{RIGID[x]}': c for x, c in row[1].items()}
    for n, name, big, w, dp, h, ports, moving in (('core_drill', 'Core Drill', d, 3, 3, 5, {}, {'drill_drive': rail, 'drill_rod': rod}), ('pumpjack', 'Pumpjack', j, 3, 7, 5, {18: 1, 15: 2, 20: 3, 17: 4}, {'jack_beam': beam, 'jack_crank': crank, 'jack_arms': arms, 'jack_rod': jr})):
        sh = {}
        for c in range(w * dp * h):
            x, y, z = c % w * 16, c // (w * dp) * 16, c // w % dp * 16; e = cut(big, x, y, z)
            if not e and c != 1: continue
            sh[str(c)] = [[*(round(v, 2) for v in b['from']), *(round(v, 2) for v in b['to'])] for b in e]
            if c == 1:
                for on in ('', '_on'): model(f'field_controller_{n}{on}', {'parent': 'minecraft:block/block', 'textures': {**TX, 'F': rl('controller_front' + on), 'L': rl('m_light' + on)}, 'elements': e})
                for f, t in FACE:
                    for on in ('', '_on'): KS[f'facing={f},lit={"true" if on else "false"},rig={n}'] = {'model': rl(f'field_controller_{n}{on}'), **({'y': t} if t else {})}
                continue
            model(f'{n}_{c}', {'parent': 'minecraft:block/block', 'textures': {**TX, 'L': rl('m_light_on')}, 'elements': e})
            for f, t in FACE: RS[f'facing={f},part={first + c}'] = {'model': rl(f'{n}_{c}'), **({'y': t} if t else {})}
        out[n] = {'wide': w, 'deep': dp, 'tall': h, 'first': first, 'parts': parts(name), 'ports': {str(k): v for k, v in ports.items()}, 'shapes': sh}; first += w * dp * h
        for m, big2 in moving.items():
            l = []
            for y in range(-16, 112, 32):
                for z in range(-16, 112, 32):
                    for x in (0, 32):
                        e = cut(big2, x, y, z, 32)
                        if e: k = f'{m}_{len(l)}'; model(k, {'parent': 'minecraft:block/block', 'textures': TX, 'elements': e}); l.append([k, x, y, z])
            out.setdefault('moving', {})[m] = l
    model('rig_none', {'textures': {'particle': rl('m_steel')}, 'elements': []})
    for f, t in FACE:
        for on in ('', '_on'): KS[f'facing={f},lit={"true" if on else "false"},rig=none'] = {'model': rl('field_controller' + on), **({'y': t} if t else {})}
        for q in range(first): RS.setdefault(f'facing={f},part={q}', {'model': rl('rig_none')})
    state('rig_shell', {'variants': RS}); state('field_controller', {'variants': KS}); imodel('field_controller', {'parent': rl('field_controller')}); assert first == 150
    open(R + 'rigs.json', 'w', newline='\n').write(json.dumps(out) + '\n')
RIGID = {'Motor': 'motor', 'Ferrotite Drill Head': 'ferrotite_drill_head', 'Rigsteel Rod': 'rigsteel_rod', 'Machine Casing': 'machine_casing', 'Pump Core': 'pump_core', 'Pipe': 'pipe'}
RIGROW = [('Core Drill', {'Machine Casing': 6, 'Rigsteel Rod': 12, 'Motor': 2}), ('Pumpjack', {'Machine Casing': 8, 'Rigsteel Rod': 16, 'Pump Core': 2, 'Pipe': 12, 'Ferrotite Drill Head': 1})]

LIQID = {'Water': 'minecraft:water', 'Lava': 'minecraft:lava', 'Seep': f'{ID}:seep', 'Tar': f'{ID}:tar', 'Mud': f'{ID}:drilling_mud', **{t: f'{ID}:{k}' for k, t in LIQ2.items() if k != 'drilling_mud'}}
AMOUNT2 = {'Bearing': {'Ferrotite Dust': 2}, 'Machine Casing': {'Rigsteel Plate': 4, 'Ferrotite Rod': 2}, 'Vacuum Valve': {'Seepcopper Wire': 2}, 'Blank Board': {'Paper': 2}, 'Valve Board': {'Vacuum Valve': 2, 'Redstone': 2, 'Seepcopper Wire': 2}, 'Motor': {'Seepcopper Wire': 6, 'Iron': 2}, 'Ferrotite Drill Head': {'Ferrotite': 5}, 'Field Controller': {'Valve Board': 2, 'Redstone': 4}, 'Pressure Gauge': {'Glass': 1, 'Ferrotite Plate': 2},
 'Bite': {'Bogsalt Dust': 2, 'Water': 500, 'Seep': 500, '': 1000}, 'Chimegold': {'Gold': 2}, 'Seismic Sensor': {'Chimegold Contact': 2, 'Ferrotite Plate': 2}, 'Mud': {'Clay': 2, 'Water': 1000, '': 1000}, 'Pump Core': {'Seal': 2, 'Pipe': 2}, 'Fluid Tank': {'Rigsteel Plate': 2, 'Glass': 4}, 'Cutting Torch': {'Pipe': 2, 'Rigsteel Rod': 2, 'Coke': 4, 'Blaze Powder': 2}, 'Powered Drill': {'Motor': 2, 'Leather': 2}, 'Circuit Press': {'Chimegold Contact': 4, 'Valve Board': 2, 'Rigsteel Plate': 4},
 'Pressium': {'Bite': 125}, 'Blackbrass': {'Tar': 125}, 'Blackbrass Gear': {'Blackbrass': 6}, 'Gearbox': {'Blackbrass Gear': 2, 'Bearing': 2, 'Rigsteel Plate': 2}, 'Amber Varnish': {'Tar': 250, 'Bite': 250, '': 500}, 'Insulated Wire': {'Seepcopper Wire': 4, 'Amber Varnish': 50}, 'Amberglass': {'Glass': 2}, 'Muffler': {'Hushstone': 4, 'Rigsteel Plate': 2}, 'Capacitor': {'Tar Paper': 2, 'Chimegold Contact': 2}, 'Heating Coil': {'Blackbrass Wire': 8, 'Quartz': 2}, 'Ore Washer': {'Hose': 4},
 'Electric Winch': {'Climbing Line': 16}, 'Tarfire': {'Lava': 1000, 'Tar': 500, 'Coke': 2, '': 1000}, 'Cinder': {'Tarfire': 250, 'Water': 250}, 'Cinder Brick': {'Cinder': 2, 'Clay': 2}, 'Survey Scanner': {'Seismic Sensor': 2, 'Amethyst': 2}, 'Bare Wire': {'Seepcopper Wire': 4}, 'Hose': {'Seep Rubber': 2}, 'Burner Generator': {'Seepcopper Rod': 2}}
AMOUNT.update(AMOUNT2) if 'AMOUNT' in globals() else None
def recipes():
    def wet(n, a): return {'fluid': LIQID[n], 'amount': a}
    def mk(kind, name, ins, res=None, n=1, t=200, liq=(), extra=None, chance=None, pours=None): rec(f'{kind}/{name}', {'type': f'{ID}:{kind}', 'time': t, 'in': [{**i, 'count': c} for i, c in ins], **({'liquids': [wet(*q) for q in liq]} if liq else {}), **({'result': out(res, n)} if res else {}), **({'extra': out(*extra), 'chance': chance} if extra else {})})
    W = WHAT
    for m in METALS:
        if m != 'chimegold': mk('wire_mill', m + '_wire', [(W[m.capitalize()], 1)], m + '_wire', 4, 60)
    mk('circuit_press', 'valve_board', [(I('blank_board'), 1), (I('vacuum_valve'), 2), (W['Redstone'], 2), (W['Seepcopper Wire'], 2)], 'valve_board', 2, 160); mk('circuit_press', 'vacuum_valve', [(W['Glass'], 1), (W['Seepcopper Wire'], 2), (W['Ferrotite Plate'], 1)], 'vacuum_valve', 4, 120); mk('circuit_press', 'blank_board', [(I('tar_resin'), 1), (W['Paper'], 2), (W['Seepcopper'], 1)], 'blank_board', 4, 120); mk('circuit_press', 'capacitor', [(I('tar_paper'), 2), (W['Seepcopper Plate'], 1), (I('chimegold_contact'), 2)], 'capacitor', 4, 160)
    mk('powered_crusher', 'pressium_dust', [(I('pressium_ore'), 1)], 'pressium_dust', 1, 160, extra=('pressium_dust', 1), chance=.5); mk('powered_crusher', 'blaze_powder', [(I('minecraft:blaze_rod'), 1)], 'minecraft:blaze_powder', 4, 80); mk('powered_crusher', 'bogsalt_dust_from_cluster', [(I('bogsalt_cluster'), 1)], 'bogsalt_dust', 6, 80); mk('powered_crusher', 'flint', [(I('minecraft:flint'), 1)], 'minecraft:gunpowder', 1, 200, extra=('minecraft:gunpowder', 1), chance=.1) if False else None
    for m, ex, c in (('iron', 'gold_dust', .1), ('copper', 'gold_dust', .15), ('gold', 'copper_dust', .5)):
        raw = Tg(f'c:raw_materials/{m}'); mk('ore_washer', f'{m}_in_brine', [(raw, 1)], m + '_dust', 2, 120, [('Brine', 200)], (ex, 1), c); mk('ore_washer', f'{m}_in_bite', [(raw, 1)], m + '_dust', 3, 160, [('Bite', 200)], (ex, 1), c)
    mk('ore_washer', 'pressium', [(I('pressium_ore'), 1)], 'pressium_dust', 2, 200, [('Bite', 250)], ('singing_quartz', 1), .1); mk('ore_washer', 'gravel', [(W['Gravel'], 1)], 'minecraft:flint', 1, 80, [('Water', 250)], ('iron_dust', 1), .1); mk('ore_washer', 'sand', [(W['Sand'], 1)], 'bogsalt_dust', 1, 80, [('Brine', 250)], ('minecraft:clay_ball', 1), .25)
    shapeless('singing_quartz_cluster', [I('singing_quartz')] * 4, 'singing_quartz_cluster')
WHAT2 = {'Gold': {'tag': 'c:ingots/gold'}, 'Quartz': {'tag': 'c:gems/quartz'}, 'Blaze Powder': {'item': 'minecraft:blaze_powder'}}

def drops(b, k, e):
    ench = lambda mul: {'function': 'minecraft:apply_bonus', 'enchantment': 'minecraft:fortune', 'formula': 'minecraft:uniform_bonus_count', 'parameters': {'bonusMultiplier': mul}}
    if k == 'quartz': return {'type': 'minecraft:alternatives', 'children': [{**e, 'conditions': [SILK]}, {'type': 'minecraft:item', 'name': f'{ID}:singing_quartz', 'functions': [{'function': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': 1, 'max': 3}}, ench(1), {'function': 'minecraft:explosion_decay'}]}]}
    if k == 'cinder': return {'type': 'minecraft:alternatives', 'children': [{**e, 'conditions': [SILK]}, {'type': 'minecraft:item', 'name': f'{ID}:cinder', 'functions': [{'function': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': 1, 'max': 3}}, {'function': 'minecraft:explosion_decay'}]}]}
def tags2():
    tag('item', 'c:gems/singing_quartz', 'singing_quartz'); tag('item', 'c:gems/deep_amber', 'deep_amber'); tag('item', 'c:gems', '#c:gems/singing_quartz', '#c:gems/deep_amber'); tag('item', 'c:raw_materials/pressium', 'pressium_ore'); tag('item', 'c:raw_materials', '#c:raw_materials/pressium'); tag('item', 'c:dusts/hum', 'hum_dust'); tag('item', 'c:dusts', '#c:dusts/hum'); tag('item', f'{ID}:drill_heads', 'ferrotite_drill_head'); tag('item', 'c:buckets', *(k + '_bucket' for k in LIQ2))
    for t in ('hushstone', 'cinder_brick'): both('minecraft:stairs', t + '_stairs'); both('minecraft:slabs', t + '_slab'); both('minecraft:walls', t + '_wall')
    both('c:glass_blocks', 'amberglass'); tag('block', 'minecraft:impermeable', 'amberglass'); hs = [b for b in BLOCKS if 'hushstone' in b]; tag('block', 'minecraft:dampens_vibrations', *hs); tag('block', 'minecraft:occludes_vibration_signals', *hs)
    tag('fluid', 'c:crude_oil', 'crude_oil', 'flowing_crude_oil'); tag('fluid', 'c:oil', 'crude_oil', 'flowing_crude_oil'); tag('fluid', 'c:natural_gas', 'natural_gas', 'flowing_natural_gas'); tag('fluid', 'c:gaseous', 'natural_gas', 'flowing_natural_gas'); tag('fluid', 'c:brine', 'brine', 'flowing_brine'); tag('fluid', f'{ID}:drilling_mud', 'drilling_mud', 'flowing_drilling_mud')
    tag('block', f'{ID}:torch_cuts', *('#c:storage_blocks/' + m for m in ('iron', 'copper', 'gold')), *('minecraft:' + b for b in 'iron_bars iron_door iron_trapdoor chain hopper cauldron anvil chipped_anvil damaged_anvil heavy_weighted_pressure_plate light_weighted_pressure_plate'.split()), *(f'{m}_{s}' for m in METALS for s in 'block panel tile lamp grate beam stairs slab catwalk railing hatch'.split()), 'machine_casing', 'pipe', 'fluid_tank', 'conveyor')
    tag('item', 'minecraft:enchantable/mining', 'cutting_torch'); tag('item', 'minecraft:enchantable/durability', 'cutting_torch', 'ferrotite_drill_head'); tag('block', f'{ID}:scan/hand', 'singing_quartz_cluster')
    ext = [{'id': i, 'required': False} for i in 'mekanism:raw_osmium mekanism:raw_tin mekanism:raw_lead mekanism:raw_uranium create:raw_zinc immersiveengineering:raw_aluminum immersiveengineering:raw_silver immersiveengineering:raw_nickel'.split()]; tag('item', f'{ID}:core_drill_extras', *ext)
FUEL2 = {f'{ID}:tarfire_bucket': {'burn_time': 30000}, f'{ID}:crude_oil_bucket': {'burn_time': 4000}, f'{ID}:natural_gas_bucket': {'burn_time': 3000}}
def world():
    n = 'singing_quartz'; st = {'Name': f'{ID}:singing_quartz_cluster'}
    js(WG + f'configured_feature/{n}.json', {'type': 'minecraft:random_patch', 'config': {'tries': 28, 'xz_spread': 4, 'y_spread': 2, 'feature': {'feature': {'type': 'minecraft:simple_block', 'config': {'to_place': {'type': 'minecraft:simple_state_provider', 'state': st}}}, 'placement': [{'type': 'minecraft:block_predicate_filter', 'predicate': {'type': 'minecraft:all_of', 'predicates': [{'type': 'minecraft:matching_blocks', 'blocks': ['minecraft:air', 'minecraft:cave_air']}, {'type': 'minecraft:would_survive', 'state': st}]}}]}}})
    js(WG + f'placed_feature/{n}.json', {'feature': f'{ID}:{n}', 'placement': [{'type': 'minecraft:count', 'count': 4}, SQ, {'type': 'minecraft:height_range', 'height': {'type': 'minecraft:uniform', 'min_inclusive': {'above_bottom': 6}, 'max_inclusive': {'absolute': 0}}}, {'type': 'minecraft:environment_scan', 'direction_of_search': 'down', 'max_steps': 12, 'target_condition': {'type': 'minecraft:solid'}, 'allowed_search_condition': {'type': 'minecraft:matching_blocks', 'blocks': ['minecraft:air', 'minecraft:cave_air']}}, {'type': 'minecraft:random_offset', 'xz_spread': 0, 'y_spread': 1}, BIO]})
    js(D + f'{ID}/neoforge/biome_modifier/{n}.json', {'type': 'neoforge:add_features', 'biomes': '#minecraft:is_overworld', 'features': f'{ID}:{n}', 'step': 'underground_decoration'})
    js(D + f'{ID}/{ID}/deposit/natural_gas.json', {'biomes': '#minecraft:is_overworld', 'spacing': 16, 'chance': .6, 'smallest': 1.8, 'largest': 4.6, 'least': 500, 'most': 3500, 'depth': 8}); js(D + f'{ID}/{ID}/deposit/pressium.json', {'biomes': '#minecraft:is_overworld', 'spacing': 11, 'chance': .7, 'smallest': 1.4, 'largest': 3.4, 'least': 250, 'most': 1400, 'depth': -56})
    def e(i, w, lo, hi): return {'type': 'minecraft:item', 'name': i if ':' in i else f'{ID}:{i}', 'weight': w, 'functions': [{'function': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': lo, 'max': hi}}]}
    base = [e('minecraft:cobbled_deepslate', 10, 2, 5), e('minecraft:raw_iron', 10, 1, 3), e('minecraft:raw_copper', 8, 2, 4), e('minecraft:coal', 8, 2, 4), e('minecraft:redstone', 5, 2, 5), e('minecraft:lapis_lazuli', 3, 2, 4), e('minecraft:raw_gold', 4, 1, 2), {'type': 'minecraft:tag', 'name': f'{ID}:core_drill_extras', 'expand': True, 'weight': 1}]
    for n, rolls, more in (('water', 1, []), ('mud', 2, [e('deep_amber', 7, 1, 2), e('hushstone', 8, 2, 4), e('singing_quartz', 3, 1, 2), e('minecraft:diamond', 1, 1, 1)])): js(D + f'{ID}/loot_table/core_drill/{n}.json', {'type': 'minecraft:chest', 'pools': [{'rolls': rolls, 'entries': base + more}]})
ADV2 = [('casing', 'rigsteel', 'machine_casing', 'Room for a Machine', 'Make a Machine Casing', ['machine_casing']), ('circuit', 'casing', 'valve_board', 'It Glows, So It Works', 'Make a Valve Board, the first circuit', ['valve_board']), ('power', 'circuit', 'burner_generator', 'Warm Hum', 'Make a Burner Generator', ['burner_generator']), ('crush', 'power', 'powered_crusher', 'No More Cranking', 'Make a Powered Crusher', ['powered_crusher']),
 ('quartz', 'power', 'singing_quartz', 'Did You Hear That?', 'Find Singing Quartz in the deep caves', ['singing_quartz']), ('chimegold', 'quartz', 'chimegold_ingot', 'Rings True', 'Join gold and Singing Quartz into Chimegold', ['chimegold_ingot']), ('survey', 'chimegold', 'survey_scanner', 'The Bigger Picture', 'Make a Survey Scanner', ['survey_scanner']), ('controller', 'power', 'field_controller', 'Pick a Plan', 'Make a Field Controller. Put it down and open it', ['field_controller']),
 ('mud', 'controller', 'drilling_mud_bucket', 'Mostly Mud', 'Mix Drilling Mud in the Field Kiln', ['drilling_mud_bucket']), ('amber', 'mud', 'deep_amber', 'From the Deep', 'Bring up Deep Amber with a Core Drill', ['deep_amber']), ('blackbrass', 'chimegold', 'blackbrass_ingot', 'Slippery Customer', 'Make Blackbrass', ['blackbrass_ingot']), ('wire', 'amber', 'insulated_wire', 'Safe to Touch', 'Coat wire in Amber Varnish', ['insulated_wire']), ('crude', 'mud', 'crude_oil_bucket', 'Nodding Donkey', 'Raise a Pumpjack over shallow oil and fill a bucket', ['crude_oil_bucket']),
 ('washer', 'crude', 'ore_washer', 'Rinse and Repeat', 'Make an Ore Washer', ['ore_washer']), ('tarfire', 'chimegold', 'tarfire_bucket', 'Hotter Than Lava', 'Cook lava, Tar and Coke into Tarfire', ['tarfire_bucket']), ('press', 'crude', 'circuit_press', 'Mass Production', 'Make a Circuit Press', ['circuit_press']), ('pressium', 'amber', 'pressium_ingot', 'Under Pressure', 'Smelt Pressium and open the way to stage 3', ['pressium_ingot'])]
TIP2 = {'burner_generator': '60 FE/t from any furnace fuel, Tar or oil. Powers what stands next to it, and charges tools', 'powered_crusher': 'Does what the Hand Crusher does, and more. A Capacitor makes it twice as fast', 'wire_mill': 'Four wires from every ingot', 'circuit_press': 'Twice the circuits from the same parts', 'ore_washer': 'Two or three dusts from a raw ore, sometimes with something extra. Needs a Filter', 'field_controller': 'Put it down and open it to raise a Core Drill or a Pumpjack behind it',
 'fluid_tank': '16 buckets each. A full box of them, up to 5x5x8, becomes one tank', 'pipe': 'A Rig Hammer on an end makes it pull instead of push', 'hose': 'Cheaper than a pipe, and slower', 'bare_wire': 'Carries 120 FE/t. It bites, unless you wear Rig Boots', 'insulated_wire': 'Carries 2,000 FE/t and is safe to touch', 'conveyor': 'Takes items from behind and puts them in what stands in front. Redstone stops it', 'electric_winch': 'Hang it up, right-click to let the line down, then climb: it pulls you up fast', 'muffler': 'No block makes a sound within 8 blocks of it', 'hushstone': 'Swallows footsteps and vibrations',
 'survey_scanner': 'Nine chunks across. Hears every ore, gas and Pressium, and tells how much is left', 'pressure_gauge': 'Reads tanks and machines. On the ground it reads the deposits below', 'powered_drill': 'Charge it in a Burner Generator. Sneak and right-click for 3x3', 'cutting_torch': 'Cuts metal blocks at once. Sneak and right-click a rig to pack it up without losing parts', 'filter': 'For the Ore Washer. Right-click on water to clean it', 'heating_coil': 'In place of fuel, runs a crucible or kiln on power', 'capacitor': 'In a powered machine: twice as fast for two and a half times the power',
 'ferrotite_drill_head': 'For the Core Drill. Drilling Mud makes it last three times as long', 'singing_quartz_cluster': 'Hums when there is ore within four blocks', 'singing_quartz': 'Grows in the deepest caves', 'pressium_ore': 'Too deep to mine. The Core Drill brings it up', 'deep_amber': 'The Core Drill brings it up with Drilling Mud', 'tarfire_bucket': 'Heat 6. Doubles the speed of a crucible or kiln that burns it', 'bite_bucket': 'Acid. Rig Boots keep it off', 'natural_gas_bucket': 'Escapes when poured out', 'machine_casing': 'The body of most machines'}
TEXT2 = {**{f'fluid_type.{ID}.{k}': t for k, t in LIQ2.items()}, 'ironstar.energy': '%s / %s FE', 'ironstar.duct.push': 'This end pushes again', 'ironstar.duct.pull': 'This end now pulls', 'ironstar.winch.room': 'No room below to let the line down', 'ironstar.drill.wide': 'Drills 3x3', 'ironstar.drill.one': 'Drills one block', 'ironstar.gauge.tank': '%s: %s / %s mB', 'ironstar.gauge.deposit': '%s: %s left, %s%% full', 'ironstar.gauge.none': 'No deposit under this chunk',
 'ironstar.deposit.shallow_oil': 'Shallow oil (buckets)', 'ironstar.deposit.natural_gas': 'Natural gas (buckets)', 'ironstar.deposit.pressium': 'Pressium ore', 'ironstar.target.gas': 'Natural gas', 'ironstar.target.pressium': 'Pressium', 'ironstar.target.redstone': 'Redstone', 'ironstar.target.lapis': 'Lapis', 'ironstar.target.diamond': 'Diamond', 'ironstar.scan.size': 'About %s left',
 'ironstar.status.no_power': 'Needs power', 'ironstar.status.no_filter': 'Needs a clean Filter', 'ironstar.status.no_liquid': 'Needs liquid', 'ironstar.status.no_head': 'Needs a drill head', 'ironstar.status.paused': 'Stopped by redstone', 'ironstar.status.raising': 'Going up...', 'ironstar.status.dry': 'Nothing below', 'ironstar.status.no_parts': 'Needs parts', 'ironstar.slot.boost': 'Capacitor, for twice the speed', 'ironstar.slot.filter': 'Filter', 'ironstar.slot.burn': 'Fuel, or pour in Tar or oil', 'ironstar.slot.charge': 'A tool to charge',
 'ironstar.rig.core_drill': 'Core Drill', 'ironstar.rig.pumpjack': 'Pumpjack', 'ironstar.rig.build': 'Raise it', 'ironstar.rig.have': '%s: you have %s of %s', 'ironstar.rig.protected': "You can't build here", 'ironstar.rig.blocked': '%s blocks are in the way. The sparks show where', 'ironstar.rig.parts': 'Some parts are missing', 'ironstar.rig.head': 'Drill head', 'ironstar.rig.feed.drill': 'Water, or Drilling Mud for the good things', 'ironstar.rig.feed.pump': 'Opening the well takes 4 buckets of Drilling Mud', 'ironstar.rig.opened': 'The well is open; no more mud needed',
 'ironstar.rig.tank.0': 'Water or Drilling Mud', 'ironstar.rig.tank.1': 'Crude Oil', 'ironstar.rig.tank.2': 'Natural Gas', 'ironstar.rig.tank.3': 'Brine', 'ironstar.rig.tank.4': 'Seep', 'ironstar.rig.port.1': 'Comes out of the black port', 'ironstar.rig.port.2': 'Comes out of the white port', 'ironstar.rig.port.3': 'Comes out of the blue port', 'ironstar.rig.port.4': 'Comes out of the green port', 'ironstar.rig.pressium': 'Pressium below: about %s', 'ironstar.rig.no_pressium': 'No Pressium under this chunk', 'ironstar.rig.oil': 'Oil: %s buckets, %s%%', 'ironstar.rig.no_oil': 'No oil in reach',
 'ironstar.jei.powered_crusher': 'Powered Crusher', 'ironstar.jei.wire_mill': 'Wire Mill', 'ironstar.jei.circuit_press': 'Circuit Press', 'ironstar.jei.ore_washer': 'Ore Washer', 'ironstar.jei.chance': '%s%% of the time',
 'ironstar.found.singing_quartz': 'Pink crystals on the floor of caves below height 0. A cluster set down hums when there is ore within four blocks.', 'ironstar.found.pressium_ore': 'Brought up by a Core Drill that runs on Drilling Mud, in chunks with Pressium below. Find them with a Survey Scanner.', 'ironstar.found.deep_amber': 'Brought up by a Core Drill that runs on Drilling Mud.', 'ironstar.found.hushstone': 'Brought up by a Core Drill that runs on Drilling Mud.', 'ironstar.found.crude_oil_bucket': 'Pumped up by a Pumpjack. It reaches the oil under its own chunk and the eight round it.', 'ironstar.found.natural_gas_bucket': 'Comes up with the oil of a Pumpjack, four times as much where there is a gas deposit.', 'ironstar.found.brine_bucket': 'Comes up with the oil of a Pumpjack.', 'ironstar.found.cinder': 'Tarfire cooled with water, in the Field Kiln or out in the open.',
 'ironstar.found.field_controller': 'Put it down with room behind it and open it. Carry the parts of the rig you pick and it goes up by itself: a Core Drill is 3 wide, 3 deep and 5 high, a Pumpjack 3 wide, 7 deep and 5 high.', 'ironstar.found.fluid_tank': 'Holds 16 buckets. Place more of them against it: once they fill a whole box, they join into one tank. The largest is 5 wide, 5 deep and 8 high.'}
