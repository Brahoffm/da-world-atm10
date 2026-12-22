"""Void Metal previews: the Void Ingot item (drawn on the netherite ingot's shape) and Silent Gear swords and katanas
tinted the way Silent Gear tints parts (grayscale part texture x material colour, highlight on top), next to the
pack's Uru Metal and Unobtainium. Writes previews/voidmetal/void_metal.png.
"""
import zipfile, io, os, random
from PIL import Image, ImageDraw

MODS = os.path.expanduser(r'~/curseforge/minecraft/Instances/All the Mods 10 - ATM10 (1)/mods/')
SG = zipfile.ZipFile(MODS + 'silent-gear-1.21.1-neoforge-4.2.7.jar')
VAN = zipfile.ZipFile(os.path.expanduser(r'~/curseforge/minecraft/Install/versions/1.21.1/1.21.1.jar'))
os.makedirs('previews/voidmetal', exist_ok=True)

def img(z, n): return Image.open(io.BytesIO(z.read(n))).convert('RGBA')
def hexc(h): h = h.lstrip('#')[-6:]; return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4))

VOID = '#3A1A66'
MATS = [('Uru Metal', '#0B2037'), ('Unobtainium', '#D152E3'), ('Void Metal', VOID)]

def tint(t, col):
    r, g, b = hexc(col); o = t.copy(); px = o.load()
    for y in range(o.height):
        for x in range(o.width):
            R, G, B, A = px[x, y]
            px[x, y] = (R * r // 255, G * g // 255, B * b // 255, A)
    return o

def gear(kind, col):
    base = 'assets/silentgear/textures/item/' + kind + '/'
    names = [n for n in SG.namelist() if n.startswith(base) and '/broken/' not in n]
    out = Image.new('RGBA', (16, 16))
    for part in ('rod_generic_hc', 'main_generic_hc', 'guard_generic_hc'):
        n = base + part + '.png'
        if n in names: out.alpha_composite(tint(img(SG, n), col))
    if base + '_highlight.png' in names: out.alpha_composite(img(SG, base + '_highlight.png'))
    return out

def void_ingot():
    """the netherite ingot's silhouette, recoloured: near-black body, violet rim light, glowing cracks"""
    src = img(VAN, 'assets/minecraft/textures/item/netherite_ingot.png'); px = src.load()
    o = Image.new('RGBA', (16, 16)); q = o.load()
    for y in range(16):
        for x in range(16):
            r, g, b, a = px[x, y]
            if a == 0: continue
            l = (r + g + b) / 3 / 255
            q[x, y] = (int(14 + 60 * l), int(6 + 22 * l), int(26 + 90 * l), 255)
    for (x, y) in [(2, 7), (3, 7), (4, 6), (5, 6), (6, 7), (7, 6), (8, 6), (9, 5), (10, 5), (11, 4), (12, 4)]:   # a jagged split across the top
        if q[x, y][3]: q[x, y] = (170, 90, 240, 255)
    for (x, y) in [(5, 6), (9, 5)]:
        if q[x, y][3]: q[x, y] = (245, 215, 255, 255)
    for (x, y) in [(4, 7), (8, 7), (10, 6), (12, 5)]:                       # violet glow bleeding from it
        if q[x, y][3]: q[x, y] = (90, 40, 150, 255)
    return o

S = 8
canvas = Image.new('RGBA', (560, 300), (34, 30, 40, 255))
d = ImageDraw.Draw(canvas)
ing = void_ingot().resize((16 * S, 16 * S), Image.NEAREST)
canvas.alpha_composite(ing, (24, 40))
d.text((24, 18), 'Void Ingot (new item)', fill=(224, 176, 255))
for i, (name, col) in enumerate(MATS):
    x = 200 + i * 120
    d.text((x, 18), name, fill=(230, 230, 230) if name != 'Void Metal' else (224, 176, 255))
    canvas.alpha_composite(gear('sword', col).resize((16 * 6, 16 * 6), Image.NEAREST), (x, 36))
    canvas.alpha_composite(gear('katana', col).resize((16 * 6, 16 * 6), Image.NEAREST), (x, 150))
d.text((200, 260), 'Silent Gear sword (top) and katana (bottom), tinted by each material colour', fill=(150, 150, 150))
canvas.save('previews/voidmetal/void_metal.png')
print('ok')
