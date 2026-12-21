"""Writes the Void Scythe's 3D item model and its animated textures into the player pack.
The parts come from tools/voidscythe_3d_mock.py (ELEMENTS), so the game shows what the mockup shows.
Run from the repo root:  python tools/make_voidscythe_model.py"""
import json, math, os
from PIL import Image

src = open(os.path.join('tools', 'voidscythe_3d_mock.py'), encoding='utf8').read()
exec(src.split('# ---------------------------------------------------------------- textures (animated)')[0])

A = os.path.join('player-pack', 'installer', 'kubejs', 'assets', 'dwquests')
TEX, MOD = os.path.join(A, 'textures', 'item'), os.path.join(A, 'models', 'item')
os.makedirs(TEX, exist_ok=True); os.makedirs(MOD, exist_ok=True)

# ---- textures ----
SWATCH = [(40, 26, 52), (118, 64, 190), (60, 34, 96), (150, 100, 230), (30, 18, 44), (104, 62, 160), (56, 32, 86), (2, 1, 4), (44, 26, 70)]
def solid_tex():
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for k, c in enumerate(SWATCH):
        x, y = (k % 4) * 4, (k // 4) * 4
        for i in range(4):
            for j in range(4): im.putpixel((x + i, y + j), c + (255,))
    im.save(os.path.join(TEX, 'void_scythe_solid.png'))
def swatch_uv(col):
    k = SWATCH.index(tuple(col)); x, y = (k % 4) * 4, (k // 4) * 4
    return [x + 1, y + 1, x + 3, y + 3]

def animated(name, size, frames, pixel, frametime=2):
    im = Image.new('RGBA', (size, size * frames), (0, 0, 0, 0))
    for f in range(frames):
        for y in range(size):
            for x in range(size):
                c = pixel(f, frames, (x + .5) / size, (y + .5) / size)
                if c: im.putpixel((x, f * size + y), c)
    im.save(os.path.join(TEX, name + '.png'))
    json.dump({'animation': {'frametime': frametime, 'interpolate': True}}, open(os.path.join(TEX, name + '.png.mcmeta'), 'w'))

def blade_px(f, n, u, v):                      # dark metal, a jagged crack whose glow pulses along the blade
    ph = f / n * 2 * math.pi
    crack = 0.5 + 0.17 * math.sin(u * 9) + 0.08 * math.sin(u * 23)
    if abs(v - crack) < 0.07:
        w = 0.5 + 0.5 * math.sin(ph - u * 4)
        return (int(140 + 115 * w), int(60 + 160 * w), 255, 255)
    return (int(44 + 30 * (1 - v)), int(26 + 16 * (1 - v)), int(70 + 44 * (1 - v)), 255)
def edge_px(f, n, u, v):
    w = 0.6 + 0.4 * math.sin(f / n * 2 * math.pi - u * 4)
    return (int(180 + 75 * w), int(110 + 130 * w), 255, 255)
def disk_px(f, n, u, v):                       # three bright arms that turn once per cycle
    du, dv = u * 2 - 1, v * 2 - 1; r, a = math.hypot(du, dv), math.atan2(dv, du)
    if r > 1 or r < 0.34: return None
    streak = 0.5 + 0.5 * math.cos(3 * (a - f / n * 2 * math.pi) + r * 7)
    heat = max(0, 1 - (r - 0.34) / 0.66) ** 1.3
    k = min(1, 0.3 + streak * 0.5 + heat * 0.7)
    al = min(1, 0.25 + 0.75 * k) * (1 - max(0, (r - 0.8) / 0.2))
    return (int((120 + 120 * heat) * k), int((40 + 170 * heat * (0.3 + 0.7 * streak)) * k), int((200 + 55 * heat) * k), int(255 * al))
def ring_px(f, n, u, v):
    du, dv = u * 2 - 1, v * 2 - 1; r = math.hypot(du, dv)
    p = 0.7 + 0.3 * math.sin(f / n * 2 * math.pi)
    if 0.62 < r < 0.78: return (int(215 * p), int(165 * p), 255, 255)
    if 0.78 <= r < 0.97: return (130, 60, 220, int(140 * p * (1 - (r - 0.78) / 0.19)))
    return None

# ---- the model ----
FACE = {'front': 'south', 'back': 'north', 'left': 'west', 'right': 'east', 'up': 'up', 'down': 'down'}
GLOW = {'block_light': 15, 'sky_light': 15}
def r4(v): return round(v, 4)
def element(e):
    frm, to, look = list(map(r4, e['from'])), list(map(r4, e['to'])), e['look']
    long_y = (to[1] - frm[1]) > (to[0] - frm[0]) + 1e-6
    faces = {}
    for f, mc in FACE.items():
        face = None
        if isinstance(look[0], str):
            kind = look[0]
            if kind == 'disk':
                if f in ('up', 'down'): face = {'texture': '#disk', 'uv': [0, 0, 16, 16]}
            elif kind == 'ring':
                if f in ('front', 'back'): face = {'texture': '#ring', 'uv': [0, 0, 16, 16]}
            elif kind == 'edge':
                face = {'texture': '#edge', 'uv': [0, 0, 16, 16]}
            elif kind == 'blade':
                face = {'texture': '#blade', 'uv': [0, 0, 16, 16]} if f in ('front', 'back') else {'texture': '#solid', 'uv': swatch_uv((44, 26, 70))}
        else:
            face = {'texture': '#solid', 'uv': swatch_uv(look)}
        if face is None: continue
        if long_y and f in ('front', 'back') and face['texture'] in ('#blade', '#edge'): face['rotation'] = 90
        if e['glow']: face['neoforge_data'] = dict(GLOW)
        faces[mc] = face
    out = {'from': frm, 'to': to, 'faces': faces}
    if e['rot']:
        ax, ang, o = e['rot']
        out['rotation'] = {'origin': list(map(r4, o)), 'axis': ax, 'angle': ang}
    if e['glow']: out['shade'] = False; out['neoforge_data'] = dict(GLOW)
    return out

model = {
    'render_type': 'minecraft:translucent',
    'gui_light': 'front',
    'textures': {'particle': 'dwquests:item/void_scythe_solid', 'solid': 'dwquests:item/void_scythe_solid',
                 'blade': 'dwquests:item/void_scythe_blade', 'edge': 'dwquests:item/void_scythe_edge',
                 'disk': 'dwquests:item/void_scythe_disk', 'ring': 'dwquests:item/void_scythe_ring'},
    'elements': [element(e) for e in ELEMENTS],
    # the grip (about (2, 4) on the snath) sits where a sword's handle does, so this starts from the vanilla handheld placement
    'display': {
        'thirdperson_righthand': {'rotation': [0, -90, 55], 'translation': [0, 4.0, 0.5], 'scale': [0.85, 0.85, 0.85]},
        'thirdperson_lefthand': {'rotation': [0, 90, -55], 'translation': [0, 4.0, 0.5], 'scale': [0.85, 0.85, 0.85]},
        'firstperson_righthand': {'rotation': [0, -90, 25], 'translation': [1.13, 3.2, 1.13], 'scale': [0.55, 0.55, 0.55]},
        'firstperson_lefthand': {'rotation': [0, 90, -25], 'translation': [1.13, 3.2, 1.13], 'scale': [0.55, 0.55, 0.55]},
        'gui': {'rotation': [0, 0, 0], 'translation': [-1.1, -2.9, 0], 'scale': [0.45, 0.45, 0.45]},
        'ground': {'rotation': [0, 0, 0], 'translation': [0, 2, 0], 'scale': [0.35, 0.35, 0.35]},
        'fixed': {'rotation': [0, 180, 0], 'translation': [1.1, -2.9, 0], 'scale': [0.45, 0.45, 0.45]},
        'head': {'rotation': [0, 180, 0], 'translation': [0, 13, 7], 'scale': [0.6, 0.6, 0.6]}}}

if __name__ == '__main__':
    solid_tex()
    animated('void_scythe_blade', 16, 16, blade_px)
    animated('void_scythe_edge', 16, 16, edge_px)
    animated('void_scythe_disk', 32, 16, disk_px)
    animated('void_scythe_ring', 32, 12, ring_px, frametime=3)
    json.dump(model, open(os.path.join(MOD, 'void_scythe_3d.json'), 'w'), indent=1)
    # the item's own model only points at the 3D one, whichever of the two KubeJS ends up using
    json.dump({'parent': 'dwquests:item/void_scythe_3d'}, open(os.path.join(MOD, 'void_scythe.json'), 'w'), indent=1)
    bad = [e for e in model['elements'] if 'rotation' in e and e['rotation']['angle'] not in (-45, -22.5, 0, 22.5, 45)]
    print(len(model['elements']), 'elements,', len(bad), 'bad angles')
