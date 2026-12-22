"""Writes the Void Scythe's GeckoLib model for the Hollow Void mod (the energy blade, dark-saber style):
  - the snath, collar and butt spike from the approved 3D item model (tools/voidscythe_3d_mock.py)
  - the blade from tools/blade_v3.py: a black core, a flickering white-violet edge and a translucent violet halo
  - the black hole: its core and photon ring, five thin particle rings that each tumble on their own axis like a
    gyroscope, and seven tendrils that whip out now and then
  - crackling arcs that flash along the blade's edge
plus the animation, a 256x128 texture atlas (16 frames: the edge hums, the specks orbit and fall inward) and its
glowmask. The orb's glow is dimmed in game by Harvest's cooldown (client/VoidScytheRenderer).
Run from the repo root:  python tools/make_scythe_geo.py"""
import json, math, os, random, sys
from PIL import Image

src = open(os.path.join('tools', 'voidscythe_3d_mock.py'), encoding='utf8').read()
body_src = src.split('# ---------------------------------------------------------------- textures (animated)')[0]
exec(body_src.split('# the blade:')[0])                                    # the snath, its bands, butt spike, collar
exec('# the black hole' + body_src.split('# the black hole at the joint')[1])   # core, disk, photon ring
spec = {'math': math, 'Image': Image, 'json': json, 'os': os}
exec(open(os.path.join('tools', 'make_voidscythe_model.py'), encoding='utf8').read().split('# ---- the model ----')[0]
     .split('# ---- textures ----')[1], spec)
ring_px = spec['ring_px']
ELEMENTS = [e for e in ELEMENTS if e['look'] != ('disk',)]                 # the solid disk gives way to particle rings
sys.path.insert(0, 'tools')
import blade_v3 as B
ELEMENTS += B.parts()

A = os.path.join('mod', 'src', 'main', 'resources', 'assets', 'dwquests')
for d in ('geo/item', 'animations/item', 'textures/item', 'models/item'): os.makedirs(os.path.join(A, d), exist_ok=True)
def r4(v): return round(v, 4)
J = [r4(JOINT[0] - 8), r4(JOINT[1] - 8), 0]

# ---------------------------------------------------------------- the atlas
TW, TH, FRAMES = 256, 128, 16
TEND_CORE, TEND_EDGE, ARC = (12, 6, 20), (170, 90, 255), (235, 215, 255)
solid = sorted({tuple(e['look']) for e in ELEMENTS if not isinstance(e['look'][0], str) and e['look'] not in (B.HALO1, B.HALO2)}
               | {TEND_CORE, TEND_EDGE, ARC})
assert len(solid) <= 16, solid
CELL = {c: ((k % 4) * 4, (k // 4) * 4) for k, c in enumerate(solid)}
for b in range(B.NBAND):
    CELL[('ew', b)] = (16 + (b % 4) * 4, (b // 4) * 4); CELL[('ev', b)] = (32 + (b % 4) * 4, (b // 4) * 4)
CELL[B.HALO1] = (48, 0); CELL[B.HALO2] = (52, 0)
GLOW_SOLID = {TEND_EDGE, ARC, (150, 100, 230)}
PHOTON = (32, 32, 32)                                           # the photon ring's texture region
NRING = 5
RINGPOS = [(128, 0), (192, 0), (128, 64), (192, 64), (64, 64)]  # 64x64 each
RINGS = [(0.5, 1.0, 14, 1), (0.57, 0.9, 16, -1), (0.64, 0.8, 18, 1), (0.71, 0.68, 20, -1), (0.78, 0.56, 22, 1)]  # radius, brightness, specks, turns/cycle

atlas = Image.new('RGBA', (TW, TH * FRAMES), (0, 0, 0, 0)); glow = Image.new('RGBA', (TW, TH * FRAMES), (0, 0, 0, 0))
def fill(x0, y0, w, h, f, c, g=False):
    for i in range(w):
        for j in range(h):
            atlas.putpixel((x0 + i, f * TH + y0 + j), c)
            if g: glow.putpixel((x0 + i, f * TH + y0 + j), c)
for f in range(FRAMES):
    for c, (x, y) in CELL.items():
        if isinstance(c[0], str): continue
        if c == B.HALO1: fill(x, y, 4, 4, f, c + (120,), True)
        elif c == B.HALO2: fill(x, y, 4, 4, f, c + (60,), True)
        else: fill(x, y, 4, 4, f, c + (255,), c in GLOW_SOLID)
    for b in range(B.NBAND):
        w, v = B.edge_colours(f, FRAMES, b)
        fill(*CELL[('ew', b)], 4, 4, f, w + (255,), True); fill(*CELL[('ev', b)], 4, 4, f, v + (255,), True)
    x0, y0, n = PHOTON
    for y in range(n):
        for x in range(n):
            c = ring_px(f, FRAMES, (x + .5) / n, (y + .5) / n)
            if c: atlas.putpixel((x0 + x, f * TH + y0 + y), c); glow.putpixel((x0 + x, f * TH + y0 + y), c)
    # the particle rings: specks orbiting, each falling inward and curling as it goes, then a fresh one outside
    tm = f / FRAMES
    for k, (rad, br, count, turns) in enumerate(RINGS):
        rx, ry = RINGPOS[k]; S = 64
        hot = 1 - (rad - 0.5) / 0.3
        c = (int((160 + 95 * hot) * br), int((80 + 160 * hot) * br), int(255 * br))
        for a in range(720):                                      # the faint trail
            t = a / 720 * 2 * math.pi
            px, py = int((1 + rad * math.cos(t)) * S / 2), int((1 + rad * math.sin(t)) * S / 2)
            atlas.putpixel((rx + px, f * TH + ry + py), c + (90,)); glow.putpixel((rx + px, f * TH + ry + py), c + (90,))
        for i in range(count):
            p = (tm + i / count * 3) % 1
            rr = rad + 0.05 - 0.1 * p
            aa = i / count * 2 * math.pi + turns * tm * 2 * math.pi + p * 0.9
            cx, cy = (1 + rr * math.cos(aa)) * S / 2, (1 + rr * math.sin(aa)) * S / 2
            k2 = 0.7 + 0.5 * p
            cc = tuple(min(255, int(ch * k2)) for ch in c) + (255,)
            for dx in (-1, 0, 1):
                for dy in (-1, 0, 1):
                    if abs(dx) + abs(dy) > 1: continue
                    atlas.putpixel((rx + int(cx) + dx, f * TH + ry + int(cy) + dy), cc); glow.putpixel((rx + int(cx) + dx, f * TH + ry + int(cy) + dy), cc)
T = os.path.join(A, 'textures', 'item')
atlas.save(os.path.join(T, 'void_scythe_geo.png')); glow.save(os.path.join(T, 'void_scythe_geo_glowmask.png'))
for n_ in ('void_scythe_geo.png', 'void_scythe_geo_glowmask.png'):
    json.dump({'animation': {'frametime': 2, 'interpolate': True, 'width': TW, 'height': TH}}, open(os.path.join(T, n_ + '.mcmeta'), 'w'))

# ---------------------------------------------------------------- geometry
def face_uvs(look):
    faces = {}
    for jf in ('north', 'south', 'east', 'west', 'up', 'down'):
        if look[0] == 'ring':
            if jf in ('north', 'south'): faces[jf] = {'uv': [PHOTON[0], PHOTON[1]], 'uv_size': [PHOTON[2], PHOTON[2]]}
        elif look[0] == 'pr':
            if jf in ('up', 'down'): faces[jf] = {'uv': list(RINGPOS[look[1]]), 'uv_size': [64, 64]}
        else:
            cx, cy = CELL[tuple(look)]; faces[jf] = {'uv': [cx + 1, cy + 1], 'uv_size': [2, 2]}
    return faces
def cube(e):
    frm, to = e['from'], e['to']
    c = {'origin': [r4(frm[0] - 8), r4(frm[1] - 8), r4(frm[2] - 8)], 'size': [r4(to[0] - frm[0]), r4(to[1] - frm[1]), r4(to[2] - frm[2])],
         'uv': face_uvs(e['look'])}
    if e['rot']:
        ax, ang, o = e['rot']
        c['pivot'] = [r4(o[0] - 8), r4(o[1] - 8), r4(o[2] - 8)]
        c['rotation'] = [-ang if ax == 'x' else 0, ang if ax == 'y' else 0, -ang if ax == 'z' else 0]
    return c

body = [e for e in ELEMENTS if e['look'] not in (('ring',), (2, 1, 4))]
core = [e for e in ELEMENTS if e['look'] == (2, 1, 4)]
photon = [e for e in ELEMENTS if e['look'] == ('ring',)]
bones = [
    {'name': 'scythe', 'pivot': [0, 0, 0]},
    {'name': 'body', 'parent': 'scythe', 'pivot': [0, 0, 0], 'cubes': [cube(e) for e in body]},
    {'name': 'hole', 'parent': 'scythe', 'pivot': J},
    {'name': 'core', 'parent': 'hole', 'pivot': J, 'cubes': [cube(e) for e in core]},
    {'name': 'ring', 'parent': 'hole', 'pivot': J, 'cubes': [cube(e) for e in photon]},
]
# five particle rings: each a flat square (its texture draws the ring), on a tilt bone and a tumble bone
GYRO = [((45, 0, 0), 0, 1), ((-60, 0, 30), 1, -1), ((0, 40, 70), 0, 1), ((20, -30, 0), 1, 2), ((0, 0, -50), 2, -1)]  # tilt, tumble axis, turns per 6 s
RR = 7.0
for k in range(NRING):
    tilt, _, _ = GYRO[k]
    bones.append({'name': 'gyro%d' % k, 'parent': 'hole', 'pivot': J, 'rotation': list(tilt)})
    sq = {'from': (JOINT[0] - RR, JOINT[1] - 0.02 + 0.01 * k, 8 - RR), 'to': (JOINT[0] + RR, JOINT[1] + 0.02 + 0.01 * k, 8 + RR), 'rot': None, 'look': ('pr', k)}
    bones.append({'name': 'tumble%d' % k, 'parent': 'gyro%d' % k, 'pivot': J, 'cubes': [cube(sq)]})

# tendrils: chains of segment bones lying along +x from the hole, each turned to its own heading
TENDRILS = [(15, 45, 0.2, 1, 1.0), (300, -40, 1.0, -1, 0.85), (70, 60, 1.75, -1, 0.9), (335, -60, 2.5, 1, 1.1),
            (255, 50, 3.3, 1, 0.8), (40, -70, 4.1, -1, 1.0), (320, 25, 4.9, 1, 0.95)]   # heading, tilt, start (s), curl, length
NSEG, LSEG = 7, 2.9
for ti, (head, tilt, start, sense, ln) in enumerate(TENDRILS):
    bones.append({'name': 't%d' % ti, 'parent': 'hole', 'pivot': J, 'rotation': [0, tilt, -head]})
    parent = 't%d' % ti
    for k in range(NSEG):
        s_ = (k + 0.5) / NSEG; r = 1.05 * (1 - s_) ** 0.8 + 0.22
        L = LSEG * ln; px = J[0] + 1.2 + k * L
        tip = k == NSEG - 1
        cubes = [cube({'from': (px + 8, J[1] + 8 - r, 8 - r * 1.4), 'to': (px + 8 + L + 0.3, J[1] + 8 + r, 8 + r * 1.4), 'rot': None,
                       'look': (240, 225, 255) if False else (ARC if tip else TEND_CORE)})]
        if not tip:
            cubes.append(cube({'from': (px + 8, J[1] + 8 - r * 1.25, 8 - r * 0.45), 'to': (px + 8 + L + 0.3, J[1] + 8 + r * 1.25, 8 + r * 0.45),
                               'rot': None, 'look': TEND_EDGE}))
        name = 't%d_%d' % (ti, k)
        bones.append({'name': name, 'parent': parent, 'pivot': [r4(px), J[1], 0], 'cubes': cubes})
        parent = name

# crackling arcs: short zig-zags off the blade's edge, each flashing a few times per loop
rnd = random.Random(5)
ARCS = []
for a in range(8):
    pts = B.arcs(a * 13 + 1, n=1)
    cubes = [cube({'from': (x - 0.28, y - 0.28, 7.72), 'to': (x + 0.28, y + 0.28, 8.28), 'rot': None, 'look': ARC}) for (x, y) in pts]
    x0, y0 = pts[0]
    bones.append({'name': 'arc%d' % a, 'parent': 'scythe', 'pivot': [r4(x0 - 8), r4(y0 - 8), 0], 'cubes': cubes})
    ARCS.append(sorted(rnd.uniform(0, 5.8) for _ in range(4)))

geo = {'format_version': '1.12.0', 'minecraft:geometry': [{
    'description': {'identifier': 'geometry.void_scythe', 'texture_width': TW, 'texture_height': TH,
                    'visible_bounds_width': 5, 'visible_bounds_height': 5, 'visible_bounds_offset': [0, 1, 0]},
    'bones': bones}]}
json.dump(geo, open(os.path.join(A, 'geo', 'item', 'void_scythe.geo.json'), 'w'), indent=1)

# ---------------------------------------------------------------- animation (6 s loop)
LOOP = 6.0
def kf(pairs): return {('%.2f' % t): v for t, v in pairs}
HIDE = [0.01, 0.01, 0.01]
idle = {'core': {'rotation': {'0.0': [0, 0, 0], '6.0': [0, 540, 0]}},
        'ring': {'scale': kf([(q * 0.5, [1.08, 1.08, 1] if q % 2 else [1, 1, 1]) for q in range(13)])}}
AX = ['x', 'y', 'z']
for k, (tilt, ax, turns) in enumerate(GYRO):
    v = [0, 0, 0]; v[ax] = 360 * turns
    idle['tumble%d' % k] = {'rotation': {'0.0': [0, 0, 0], '6.0': v}}
for ti, (head, tilt, start, sense, ln) in enumerate(TENDRILS):
    out, held, back = start + 0.12, start + 1.0, start + 1.15
    idle['t%d' % ti] = {'scale': kf([(0, HIDE), (start, HIDE), (out, [1.18, 1.18, 1.18]), (out + 0.1, [1, 1, 1]), (held, [1, 1, 1]), (back, HIDE), (LOOP, HIDE)])}
    for k in range(NSEG):
        frames = [(0, [0, 0, 0]), (start, [0, 0, 0])]
        tt = start + 0.05
        while tt < back:
            e = min(1, (tt - start) / 0.12) * (1 if tt < held else 1 + (tt - held) / 0.15 * 0.8)
            ph = 2 * math.pi * (2.2 * (tt - start) - k / NSEG)
            z = sense * (6 + 9 * k / NSEG) * e + 22 * math.sin(ph) * (0.4 + 0.6 * k / NSEG)
            y = 18 * math.cos(ph * 1.3 + ti) * (0.3 + 0.7 * k / NSEG)
            frames.append((tt, [0, round(y, 1), round(z, 1)]))
            tt += 0.07
        frames += [(back, [0, 0, sense * 40]), (back + 0.01, [0, 0, 0]), (LOOP, [0, 0, 0])]
        idle['t%d_%d' % (ti, k)] = {'rotation': kf(frames)}
for a, times in enumerate(ARCS):
    seq = [(0, HIDE)]
    for t0 in times:
        seq += [(t0, HIDE), (t0 + 0.02, [1, 1, 1]), (t0 + 0.08, [1.1, 1.1, 1.1]), (t0 + 0.12, HIDE)]
    idle['arc%d' % a] = {'scale': kf(seq + [(LOOP, HIDE)])}
anim = {'format_version': '1.8.0', 'animations': {
    'animation.void_scythe.idle': {'loop': True, 'animation_length': LOOP, 'bones': idle},
    'animation.void_scythe.skill': {'loop': False, 'animation_length': 0.75, 'bones': {
        **{'tumble%d' % k: {'rotation': {'0.0': [0, 0, 0], '0.75': [0, 720 * (1 if k % 2 else -1), 0]}} for k in range(NRING)},
        'hole': {'scale': {'0.0': [1, 1, 1], '0.15': [1.45, 1.45, 1.45], '0.75': [1, 1, 1]}}}}}}
json.dump(anim, open(os.path.join(A, 'animations', 'item', 'void_scythe.animation.json'), 'w'), indent=1)

# the item model only carries the in-hand placement (tuned for the 3D model players already approved)
old = json.load(open(os.path.join('player-pack', 'installer', 'kubejs', 'assets', 'dwquests', 'models', 'item', 'void_scythe_3d.json')))
disp = old['display']
# Both holds are the sword-style ones turned 180 degrees about the snath, so the blade juts out from the top
# and its tip hooks down like a reaper's scythe instead of arching up at the sky.
disp['thirdperson_righthand'] = {'rotation': [-84.87, 90, 119.87], 'translation': [0, 4.0, 0.5], 'scale': [0.85, 0.85, 0.85]}
disp['thirdperson_lefthand'] = {'rotation': [142.66, -90, -72.34], 'translation': [0, 4.0, 0.5], 'scale': [0.85, 0.85, 0.85]}
# First person: Minecraft's sword hold (handle in the hand, head forward and up), turned 180 degrees about the snath so the blade hangs down.
disp['firstperson_righthand'] = {'rotation': [25, -90, 40], 'translation': [1.13, 3.2, 1.13], 'scale': [0.5, 0.5, 0.5], 'right_rotation': [180, 0, 90]}
disp['firstperson_lefthand'] = {'rotation': [25, 90, -40], 'translation': [1.13, 3.2, 1.13], 'scale': [0.5, 0.5, 0.5], 'right_rotation': [180, 0, 90]}
# third person, like a reaper: the snath angled up and out from the hand, the blade hanging down from its top
# (NeoForge's right_rotation turns the model in its own plane, after the hold above)
disp['thirdperson_righthand']['right_rotation'] = [0, 0, -40]
disp['thirdperson_lefthand']['right_rotation'] = [0, 0, -40]
json.dump({'parent': 'builtin/entity', 'gui_light': 'front', 'display': disp},
          open(os.path.join(A, 'models', 'item', 'void_scythe.json'), 'w'), indent=1)
print(len(body), 'body cubes,', NRING, 'particle rings,', len(TENDRILS), 'tendrils,', len(ARCS), 'arcs;', FRAMES, 'frames')
