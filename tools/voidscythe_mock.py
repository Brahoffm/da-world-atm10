"""Void Scythe design previews: the item sprite and storyboards of its skills."""
import math, random, os
from PIL import Image, ImageDraw, ImageFilter

OUT = 'previews/voidscythe'
os.makedirs(OUT, exist_ok=True)

def hexc(h):
    h = h.lstrip('#'); return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4))

# ---------------------------------------------------------------- the sprite (32x32, held like a sword)
def scythe_sprite():
    W = 32
    im = Image.new('RGBA', (W, W), (0, 0, 0, 0)); px = im.load()
    OUT_ = (20, 8, 34, 255)
    # snath: bottom-left to top-right
    a, b = (4, 29), (23, 6)
    n = 60
    for i in range(n + 1):
        t = i / n; x = a[0] + (b[0] - a[0]) * t; y = a[1] + (b[1] - a[1]) * t
        for dx, dy in ((0, 0), (1, 0)):
            X, Y = int(round(x)) + dx, int(round(y)) + dy
            band = int(t * 14) % 4 == 0
            px[X, Y] = (78, 40, 120, 255) if band else ((34, 22, 44, 255) if dx else (52, 34, 66, 255))
    # grip wraps and pommel
    for X, Y in ((4, 29), (5, 29), (4, 28)): px[X, Y] = (150, 90, 230, 255)
    # blade: a crescent from the top of the snath sweeping left and down
    cx, cy = 17.0, 15.5
    for y in range(W):
        for x in range(W):
            d1 = math.hypot(x + .5 - cx, y + .5 - cy)
            d2 = math.hypot(x + .5 - (cx + 1.5), y + .5 - (cy + 4.5))
            if d1 <= 13.2 and d2 >= 12.6 and y < 13 and x < 25:
                ang = math.atan2(y + .5 - cy, x + .5 - cx)
                if -math.pi * .98 < ang < -math.pi * .22:
                    edge = d1 > 12.0
                    shade = 18 + int(26 * (1 - (y / 13)))
                    px[x, y] = (200, 140, 255, 255) if edge else (shade, shade - 8, shade + 22, 255)
    # the crack along the blade
    for x, y in ((8, 6), (9, 5), (10, 6), (11, 5), (12, 4), (13, 4), (14, 5), (15, 4), (16, 3)):
        if px[x, y][3]: px[x, y] = (176, 96, 255, 255)
    for x, y in ((11, 5), (14, 5)): px[x, y] = (246, 226, 255, 255)
    # a black hole where the blade meets the snath, placed by hand so it reads at 32 px:
    # black core, a bright photon ring, and a white-hot disk crossing in front of it
    HOLE = ["...ooooo...",
            "..orrrrro..",
            ".orbbbbbro.",
            "orbbbbbbbro",
            "wwwwwwwwwww",
            "orbbbbbbbro",
            ".odbbbbbdo.",
            "..odddddo..",
            "...ooooo..."]
    COL = {'o': (70, 30, 120, 255), 'r': (206, 150, 255, 255), 'b': (0, 0, 0, 255),
           'w': (255, 236, 255, 255), 'd': (130, 70, 210, 255)}
    hx0, hy0 = 16, 4
    for j, row in enumerate(HOLE):
        for i, ch in enumerate(row):
            if ch != '.': px[hx0 + i, hy0 + j] = COL[ch]
    for X in (14, 15, 27): px[X, hy0 + 4] = (190, 120, 255, 255)   # the disk reaching past the ring
    # outline
    o = im.copy(); op = o.load()
    for y in range(W):
        for x in range(W):
            if not px[x, y][3] and any(0 <= x + dx < W and 0 <= y + dy < W and px[x + dx, y + dy][3]
                                         for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                op[x, y] = OUT_
    return o

# ---------------------------------------------------------------- storyboard drawing
S = 22
FW, FH = 440, 300
random.seed(3)

def proj(x, z, y, cx, cy):
    return cx + x * S - z * S * .35, cy + z * S * .45 - y * S * .9

BLOCKS = {
    'crying': ((30, 12, 46), (60, 22, 96), (140, 60, 230)),
    'void':   ((14, 10, 22), (26, 18, 40), (90, 50, 150)),
    'obsid':  ((20, 14, 30), (34, 24, 52), (70, 40, 110)),
}

def cube(d, x, z, y, cx, cy, kind='void', h=1.0, glow=True, alpha=255):
    side, top, spot = BLOCKS[kind]
    def P(px, pz, py): return proj(px, pz, py, cx, cy)
    x0, x1, z0, z1, y0, y1 = x - .5, x + .5, z - .5, z + .5, y, y + h
    front = [P(x0, z1, y0), P(x1, z1, y0), P(x1, z1, y1), P(x0, z1, y1)]
    right = [P(x1, z1, y0), P(x1, z0, y0), P(x1, z0, y1), P(x1, z1, y1)]
    topf = [P(x0, z1, y1), P(x1, z1, y1), P(x1, z0, y1), P(x0, z0, y1)]
    dark = tuple(max(0, c - 8) for c in side)
    d.polygon(right, fill=dark + (alpha,))
    d.polygon(front, fill=side + (alpha,))
    d.polygon(topf, fill=top + (alpha,))
    for _ in range(2):
        u, v = random.random(), random.random()
        sx = front[0][0] + (front[1][0] - front[0][0]) * u
        sy = front[0][1] + (front[3][1] - front[0][1]) * v
        d.rectangle([sx, sy, sx + 2, sy + 2], fill=spot + (alpha,))
    if glow:
        d.line(front[2:] + [front[2]], fill=(170, 110, 255, alpha), width=1)

def ground(d, cx, cy, r=7):
    pts = [proj(r * math.cos(a), r * math.sin(a), 0, cx, cy) for a in [i * math.pi / 30 for i in range(61)]]
    d.polygon(pts, fill=(34, 30, 40, 255))
    for rr in (2.5, 5, 7.5):
        p2 = [proj(rr * math.cos(a), rr * math.sin(a), 0, cx, cy) for a in [i * math.pi / 30 for i in range(61)]]
        d.line(p2, fill=(44, 40, 52, 255))

def figure(d, x, z, cx, cy, col, h=1.8, scythe=False):
    bx, by = proj(x, z, 0, cx, cy)
    w, hh = S * .5, S * h * .9
    d.rectangle([bx - w / 2, by - hh, bx + w / 2, by], fill=col)
    d.rectangle([bx - w / 2 - 1, by - hh - S * .55, bx + w / 2 + 1, by - hh], fill=tuple(min(255, c + 20) for c in col[:3]) + (255,))
    if scythe:
        d.line([bx + 6, by - 4, bx + 16, by - hh - 14], fill=(60, 40, 80), width=2)
        d.arc([bx - 4, by - hh - 24, bx + 26, by - hh + 6], 180, 290, fill=(190, 130, 255), width=3)

def spark(d, x, y, r=2, col=(200, 150, 255)):
    d.ellipse([x - r, y - r, x + r, y + r], fill=col + (255,))

def arrow(d, a, b, col=(230, 200, 255)):
    d.line([a, b], fill=col, width=2)
    ang = math.atan2(b[1] - a[1], b[0] - a[0])
    for s in (2.5, -2.5):
        d.line([b, (b[0] - 7 * math.cos(ang + s), b[1] - 7 * math.sin(ang + s))], fill=col, width=2)

ZOMB = (70, 110, 70, 255)

def frame_base(title):
    im = Image.new('RGBA', (FW, FH), (22, 18, 28, 255)); d = ImageDraw.Draw(im)
    d.text((10, 8), title, fill=(224, 176, 255))
    return im, d

def glow_layer(im, draw_fn, blur=6):
    g = Image.new('RGBA', im.size, (0, 0, 0, 0)); draw_fn(ImageDraw.Draw(g))
    im.alpha_composite(g.filter(ImageFilter.GaussianBlur(blur)))
    im.alpha_composite(g)

def harvest_frames():
    cx, cy = FW / 2, FH * .58
    ring = [(5.5 * math.cos(a), 5.5 * math.sin(a)) for a in [i * 2 * math.pi / 14 for i in range(14)]]
    mobs = [(3.8, -2.2), (-4.2, 1.4), (2.0, 3.6), (-2.0, -3.8)]
    frames = []
    for k, title in enumerate(['1. Right-click: void spikes erupt in a ring',
                               '2. The spikes rise and pull enemies inward',
                               '3. A giant block scythe sweeps 360 degrees',
                               '4. The spikes crumble into void dust']):
        im, d = frame_base(title); ground(d, cx, cy)
        hs = [0.6, 2.4, 2.4, 0][k]
        items = []
        for (x, z) in ring:
            if k < 3: items.append((z, 'spike', x, z))
        pull = [0, .25, .55, .55][k]
        for (x, z) in mobs: items.append((z * (1 - pull), 'mob', x * (1 - pull), z * (1 - pull)))
        items.append((0, 'player', 0, 0))
        for _, t, x, z in sorted(items):
            if t == 'spike':
                cube(d, x, z, 0, cx, cy, 'crying', h=hs * .5)
                if hs > 1: cube(d, x, z, hs * .5, cx, cy, 'void', h=hs * .5)
            elif t == 'mob':
                figure(d, x, z, cx, cy, ZOMB if k < 3 else (110, 60, 60, 255))
            else:
                figure(d, 0, 0, cx, cy, (40, 30, 60, 255), scythe=True)
        if k == 1:
            for (x, z) in mobs:
                arrow(d, proj(x * .9, z * .9, 1, cx, cy), proj(x * .45, z * .45, 1, cx, cy))
        if k == 2:
            def blade(g):
                a1 = math.pi * 1.15
                wedge = [proj(0, 0, 1.2, cx, cy)] + [proj(5 * math.cos(a1 - i * .08), 5 * math.sin(a1 - i * .08), 1.2, cx, cy) for i in range(40)]
                g.polygon(wedge, fill=(120, 60, 220, 70))
                for i in range(40):
                    a = a1 - i * .08
                    p = proj(5 * math.cos(a), 5 * math.sin(a), 1.2, cx, cy)
                    g.ellipse([p[0] - 3, p[1] - 3, p[0] + 3, p[1] + 3], fill=(200, 150, 255, int(255 * (1 - i / 40))))
                for j in range(7):
                    rr = 1 + j * .65
                    cube(g, rr * math.cos(a1), rr * math.sin(a1), 1.0, cx, cy, 'void', h=.55)
                for j, (dr, da) in enumerate(((4.8, .25), (4.4, .5), (3.9, .7))):
                    cube(g, dr * math.cos(a1 + da), dr * math.sin(a1 + da), 1.0, cx, cy, 'crying', h=.55)
            glow_layer(im, blade, 5)
            for (x, z) in mobs:
                p = proj(x * .45, z * .45, 1.3, cx, cy)
                d.text((p[0] - 10, p[1] - 22), '-225', fill=(255, 120, 160))
        if k == 3:
            def dust(g):
                for (x, z) in ring:
                    for _ in range(5):
                        p = proj(x + random.uniform(-.6, .6), z + random.uniform(-.6, .6), random.uniform(0, 2.2), cx, cy)
                        spark(g, *p, r=random.choice((1, 2)), col=random.choice([(170, 100, 255), (90, 50, 150), (240, 220, 255)]))
            glow_layer(im, dust, 3)
        frames.append(im)
    return frames

def rift_frames():
    frames = []
    for k, title in enumerate(['Sneak + right-click: Rift Step dash', 'The trail collapses inward and damages']):
        im, d = frame_base(title); cx, cy = 40, FH * .62
        ground(d, FW / 2, cy, 8) if False else None
        d.rectangle([0, cy - 20, FW, FH], fill=(34, 30, 40, 255))
        mobs = [(6, .2), (9, -.6)]
        trail = [(i * 1.0, 0) for i in range(2, 15)]
        for (x, z) in trail:
            if k == 0:
                cube(d, x, z, 0, cx, cy, 'void' if x % 2 else 'crying', h=.8, alpha=200)
            else:
                s = .45
                cube(d, x, z, .3, cx, cy, 'void', h=s, alpha=230)
        for (x, z) in mobs:
            figure(d, x, z, cx, cy, ZOMB if k == 0 else (110, 60, 60, 255))
            if k == 1:
                p = proj(x, z, 2.2, cx, cy); d.text((p[0] - 8, p[1] - 14), '-150', fill=(255, 120, 160))
        figure(d, 15.5 if k == 0 else 16, 0, cx, cy, (40, 30, 60, 255), scythe=True)
        def streak(g):
            if k == 0:
                for i in range(40):
                    x = random.uniform(1, 15); p = proj(x, random.uniform(-.4, .4), random.uniform(.3, 1.6), cx, cy)
                    g.line([p, (p[0] + 10, p[1])], fill=(170, 110, 255, 200), width=1)
            else:
                for (x, z) in trail:
                    for _ in range(3):
                        p = proj(x + random.uniform(-.7, .7), z, random.uniform(.2, 1.4), cx, cy)
                        q = proj(x, z, .5, cx, cy)
                        g.line([p, ((p[0] + q[0]) / 2, (p[1] + q[1]) / 2)], fill=(200, 150, 255, 220), width=1)
        glow_layer(im, streak, 3)
        frames.append(im)
    return frames

def kill_frame():
    im, d = frame_base('On kill: the soul is pulled into a void block that implodes')
    cx, cy = FW / 2, FH * .62
    ground(d, cx, cy)
    figure(d, -3, 0, cx, cy, (110, 60, 60, 255))
    def soul(g):
        for i in range(14):
            t = i / 14
            p = proj(-3 + 3 * t, 0, 1 + 1.6 * t, cx, cy)
            spark(g, *p, r=2, col=(150, 230, 255) if i % 2 else (200, 160, 255))
        cube(g, 0, 0, 2.4, cx, cy, 'void', h=.8)
        c = proj(0, 0, 2.8, cx, cy)
        for a in range(12):
            ang = a * math.pi / 6
            g.line([(c[0] + 26 * math.cos(ang), c[1] + 26 * math.sin(ang)), (c[0] + 12 * math.cos(ang), c[1] + 12 * math.sin(ang))],
                   fill=(200, 150, 255, 230), width=2)
    glow_layer(im, soul, 4)
    return im

if __name__ == '__main__':
    sp = scythe_sprite()
    sp.save(OUT + '/void_scythe.png')
    W, H = FW * 3 + 60, 50 + 300 + (FH + 20) * 3 + 20
    c = Image.new('RGBA', (W, H), (14, 12, 18, 255)); d = ImageDraw.Draw(c)
    d.text((20, 12), 'VOID SCYTHE  -  legendary, crafted from Void Ingots', fill=(224, 176, 255))
    # sprite close-up and at slot size
    d.rectangle([20, 36, 20 + 264, 36 + 264], fill=(22, 18, 28), outline=(90, 50, 140))
    c.alpha_composite(sp.resize((256, 256), Image.NEAREST), (24, 40))
    # in hand: the black hole drinks in void particles and glows
    d.rectangle([300, 36, 300 + 264, 36 + 264], fill=(22, 18, 28), outline=(90, 50, 140))
    hcx, hcy = 304 + 21.5 * 8, 40 + 8.5 * 8
    def swirl(g):
        rnd = random.Random(7)
        for arm in range(3):
            for i in range(26):
                t = i / 26
                ang = arm * 2 * math.pi / 3 + t * 3.6
                rr = 78 * (1 - t) + 16
                x, y = hcx + rr * math.cos(ang), hcy + rr * math.sin(ang) * .8
                col = rnd.choice([(170, 100, 255), (230, 200, 255), (110, 60, 200)])
                rad = 1 + 2 * (1 - t)
                g.ellipse([x - rad, y - rad, x + rad, y + rad], fill=col + (int(120 + 135 * t),))
        g.ellipse([hcx - 30, hcy - 30, hcx + 30, hcy + 30], outline=(150, 80, 255, 90), width=6)
    c.alpha_composite(sp.resize((256, 256), Image.NEAREST), (304, 40))
    sw = Image.new('RGBA', c.size, (0, 0, 0, 0)); swirl(ImageDraw.Draw(sw))
    sw = Image.alpha_composite(sw.filter(ImageFilter.GaussianBlur(3)), sw)
    box = Image.new('L', c.size, 0); ImageDraw.Draw(box).rectangle([301, 37, 563, 299], fill=255)
    sw.putalpha(Image.composite(sw.getchannel('A'), Image.new('L', c.size, 0), box))
    c.alpha_composite(sw)
    d.text((306, 304), 'in hand: void motes spiral into the black hole', fill=(150, 150, 150))
    for i, s in enumerate((32, 64)):
        c.alpha_composite(sp.resize((s, s), Image.NEAREST), (590 + i * 80, 236 - s))
    d.text((590, 244), 'inventory sizes', fill=(150, 150, 150))
    stats = ['Attack damage: 75 (Void + Uru katana ~57)',
             'Attack speed: same as the katana',
             'With buffs like your katana: ~250-335 (target ~300)',
             '',
             'Reap (passive): each swing cleaves a wide arc',
             'Void Harvest (right-click, ~20 s cooldown)',
             'Rift Step (sneak + right-click, ~10 s cooldown)',
             'Kills: soul pulled into an imploding void block']
    for i, s in enumerate(stats): d.text((780, 50 + i * 22), s, fill=(210, 210, 210) if s else None)
    y = 330
    for i, f in enumerate(harvest_frames() + rift_frames() + [kill_frame()]):
        c.alpha_composite(f, (20 + (i % 3) * (FW + 10), y + (i // 3) * (FH + 20)))
    c.save(OUT + '/void_scythe_design.png')
    print('ok')
